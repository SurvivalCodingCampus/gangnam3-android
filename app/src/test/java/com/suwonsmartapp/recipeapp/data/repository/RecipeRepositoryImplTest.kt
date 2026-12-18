package com.suwonsmartapp.recipeapp.data.repository

import com.sun.net.httpserver.HttpServer
import com.suwonsmartapp.recipeapp.domain.model.RecipeCategory
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.net.InetSocketAddress

class RecipeRepositoryImplTest {

    private lateinit var server: HttpServer
    private lateinit var repository: RecipeRepositoryImpl

    @Before
    fun setUp() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/recipes") { exchange ->
            val path = exchange.requestURI.path
            val (status, body) = when (path) {
                "/recipes" -> 200 to """
                    {
                      "recipes": [
                        {
                          "id": 1,
                          "category": "Indian",
                          "name": "Traditional spare ribs baked",
                          "image": "https://example.com/ribs.jpg",
                          "chef": "Chef John",
                          "time": "20 min",
                          "rating": 4.0,
                          "ingredients": [
                            {
                              "ingredient": {
                                "id": 3,
                                "name": "Pork",
                                "image": "https://example.com/pork.jpg"
                              },
                              "amount": 500
                            }
                          ]
                        }
                      ]
                    }
                """.trimIndent()

                "/recipes/1" -> 200 to """
                    {
                      "id": 1,
                      "category": "Indian",
                      "name": "Traditional spare ribs baked",
                      "image": "https://example.com/ribs.jpg",
                      "chef": "Chef John",
                      "time": "20 min",
                      "rating": 4.0,
                      "ingredients": []
                    }
                """.trimIndent()

                else -> 404 to "{}"
            }

            val bytes = body.toByteArray()
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(status, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        repository = RecipeRepositoryImpl(baseUrl = "http://127.0.0.1:${server.address.port}")
    }

    @After
    fun tearDown() {
        server.stop(0)
    }

    @Test
    fun `getRecipes는 서버의 레시피 목록을 도메인 모델로 반환한다`() = runTest {
        val recipes = repository.getRecipes()

        assertEquals(1, recipes.size)
        val recipe = recipes.first()
        assertEquals("1", recipe.id)
        assertEquals("Traditional spare ribs baked", recipe.title)
        assertEquals(RecipeCategory.INDIAN, recipe.category)
        assertEquals("Chef John", recipe.chef.name)
        assertEquals(20, recipe.cookingTimeMinutes)
        assertEquals(4.0, recipe.rating, 0.0)
        assertEquals(1, recipe.ingredients.size)
        assertEquals("Pork", recipe.ingredients.first().name)
        assertEquals(500, recipe.ingredients.first().grams)
    }

    @Test
    fun `getRecipe는 해당 ID의 레시피를 반환한다`() = runTest {
        val recipe = repository.getRecipe("1")

        assertNotNull(recipe)
        assertEquals("1", recipe?.id)
        assertEquals("Traditional spare ribs baked", recipe?.title)
    }

    @Test
    fun `getRecipe는 존재하지 않는 ID일 때 null을 반환한다`() = runTest {
        val recipe = repository.getRecipe("999")

        assertNull(recipe)
    }
}
