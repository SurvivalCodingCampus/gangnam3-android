package com.suwonsmartapp.recipeapp.recipe.data.datasources

import com.suwonsmartapp.recipeapp.core.network.Response
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.models.RecipesResponseDto
import kotlinx.serialization.json.Json

class FakeBookmarkDataSource(
    private val statusCode: StatusCode = StatusCode.Ok,
    // 북마크한 레시피 (id 1, 3, 5)
    private val bookmarksJson: String = """
        {
            "recipes": [
                {
                    "category": "Indian",
                    "id": 1,
                    "name": "Traditional spare ribs baked",
                    "image": "https://cdn.pixabay.com/photo/2017/11/10/15/04/steak-2936531_1280.jpg",
                    "chef": "Chef John",
                    "time": "20 min",
                    "rating": 4.0,
                    "reviewCount": 13000,
                    "serve": 1,
                    "chefImage": "https://randomuser.me/api/portraits/men/32.jpg",
                    "chefLocation": "Lagos, Nigeria",
                    "ingredients": [
                        {
                            "ingredient": {
                                "id": 3,
                                "name": "Pork",
                                "image": "https://cdn.pixabay.com/photo/2019/12/20/14/44/meat-4708596_1280.jpg"
                            },
                            "amount": 500
                        },
                        {
                            "ingredient": {
                                "id": 9,
                                "name": "Onion",
                                "image": "https://cdn.pixabay.com/photo/2013/02/21/19/14/onion-bulbs-84722_1280.jpg"
                            },
                            "amount": 50
                        },
                        {
                            "ingredient": {
                                "id": 8,
                                "name": "Pepper",
                                "image": "https://cdn.pixabay.com/photo/2016/03/05/22/31/pepper-1239308_1280.jpg"
                            },
                            "amount": 10
                        },
                        {
                            "ingredient": {
                                "id": 1,
                                "name": "Tomato",
                                "image": "https://cdn.pixabay.com/photo/2017/10/06/17/17/tomato-2823826_1280.jpg"
                            },
                            "amount": 100
                        }
                    ]
                },
                {
                    "id": 3,
                    "category": "Chinese",
                    "name": "Spicy fried rice mix chicken bali",
                    "image": "https://cdn.pixabay.com/photo/2019/09/07/19/02/spanish-paella-4459519_1280.jpg",
                    "chef": "Spicy Nelly",
                    "time": "20 min",
                    "rating": 4.0,
                    "reviewCount": 860,
                    "serve": 1,
                    "chefImage": "https://randomuser.me/api/portraits/women/44.jpg",
                    "chefLocation": "Bali, Indonesia",
                    "ingredients": [
                        {
                            "ingredient": {
                                "id": 6,
                                "name": "Chicken",
                                "image": "https://cdn.pixabay.com/photo/2010/12/10/08/chicken-1140_1280.jpg"
                            },
                            "amount": 200
                        },
                        {
                            "ingredient": {
                                "id": 4,
                                "name": "Rice",
                                "image": "https://cdn.pixabay.com/photo/2016/02/29/05/46/brown-rice-1228099_1280.jpg"
                            },
                            "amount": 150
                        },
                        {
                            "ingredient": {
                                "id": 1,
                                "name": "Tomato",
                                "image": "https://cdn.pixabay.com/photo/2017/10/06/17/17/tomato-2823826_1280.jpg"
                            },
                            "amount": 100
                        }
                    ]
                },
                {
                    "id": 5,
                    "category": "American",
                    "name": "Grilled salmon with avocado salsa",
                    "image": "https://cdn.pixabay.com/photo/2014/11/05/15/57/salmon-518032_1280.jpg",
                    "chef": "Alice Johnson",
                    "time": "25 min",
                    "rating": 4.5,
                    "reviewCount": 1500,
                    "serve": 2,
                    "chefImage": "https://randomuser.me/api/portraits/women/21.jpg",
                    "chefLocation": "New York, USA",
                    "ingredients": [
                        {
                            "ingredient": {
                                "id": 5,
                                "name": "Avocado",
                                "image": "https://cdn.pixabay.com/photo/2020/01/02/01/43/avocado-4734786_1280.jpg"
                            },
                            "amount": 150
                        },
                        {
                            "ingredient": {
                                "id": 8,
                                "name": "Pepper",
                                "image": "https://cdn.pixabay.com/photo/2016/03/05/22/31/pepper-1239308_1280.jpg"
                            },
                            "amount": 5
                        }
                    ]
                }
            ]
        }
    """.trimIndent(),
    // 서버에 저장된 북마크 id (추가/삭제하면 바뀜)
    initialBookmarkIds: Set<Long> = setOf(1L, 3L, 5L),
) : BookmarkDataSource {
    private val bookmarkIds = initialBookmarkIds.toMutableSet()

    override suspend fun getBookmarkedRecipes(
        category: String?,
    ): Response<RecipesResponseDto> {
        if (!statusCode.isSuccess()) {
            return Response(statusCode = statusCode, body = null)
        }

        val response = Json.decodeFromString<RecipesResponseDto>(bookmarksJson)

        // 북마크 해제된 레시피는 빼고, 카테고리로 걸러서 내려주는 것처럼 흉내
        val filteredRecipes = response.recipes.filter { recipe ->
            recipe.id != null && recipe.id in bookmarkIds &&
                (category == null || recipe.category.equals(category, ignoreCase = true))
        }

        return Response(
            statusCode = statusCode,
            body = response.copy(recipes = filteredRecipes),
        )
    }

    override suspend fun getBookmarkIds(): Response<List<Long>> {
        if (!statusCode.isSuccess()) {
            return Response(statusCode = statusCode, body = null)
        }
        return Response(statusCode = statusCode, body = bookmarkIds.toList())
    }

    override suspend fun addBookmark(recipeId: Long): Response<Unit> {
        if (!statusCode.isSuccess()) {
            return Response(statusCode = statusCode, body = null)
        }
        bookmarkIds += recipeId
        return Response(statusCode = statusCode, body = Unit)
    }

    override suspend fun removeBookmark(recipeId: Long): Response<Unit> {
        if (!statusCode.isSuccess()) {
            return Response(statusCode = statusCode, body = null)
        }
        bookmarkIds -= recipeId
        return Response(statusCode = statusCode, body = Unit)
    }
}
