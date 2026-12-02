package com.suwonsmartapp.recipeapp.recipe.data.datasources

import com.suwonsmartapp.recipeapp.core.network.Response
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.models.RecipesResponseDto
import kotlinx.serialization.json.Json

class FakeRecipeDataSource(
    private val statusCode: StatusCode = StatusCode.Ok,
    private val recipesJson: String = """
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
                    "id": 2,
                    "category": "Asian",
                    "name": "Spice roasted chicken with flavored rice",
                    "image": "https://cdn.pixabay.com/photo/2018/12/04/16/49/tandoori-3856045_1280.jpg",
                    "chef": "Mark Kelvin",
                    "time": "20 min",
                    "rating": 4.0,
                    "reviewCount": 2400,
                    "serve": 2,
                    "chefImage": "https://randomuser.me/api/portraits/men/45.jpg",
                    "chefLocation": "London, UK",
                    "ingredients": [
                        {
                            "ingredient": {
                                "id": 6,
                                "name": "Chicken",
                                "image": "https://cdn.pixabay.com/photo/2010/12/10/08/chicken-1140_1280.jpg"
                            },
                            "amount": 300
                        },
                        {
                            "ingredient": {
                                "id": 4,
                                "name": "Rice",
                                "image": "https://cdn.pixabay.com/photo/2016/02/29/05/46/brown-rice-1228099_1280.jpg"
                            },
                            "amount": 200
                        },
                        {
                            "ingredient": {
                                "id": 8,
                                "name": "Pepper",
                                "image": "https://cdn.pixabay.com/photo/2016/03/05/22/31/pepper-1239308_1280.jpg"
                            },
                            "amount": 5
                        },
                        {
                            "ingredient": {
                                "id": 3,
                                "name": "Pork",
                                "image": "https://cdn.pixabay.com/photo/2019/12/20/14/44/meat-4708596_1280.jpg"
                            },
                            "amount": 500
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
                    "category": "Japanese",
                    "id": 4,
                    "name": "Ttekbokki",
                    "image": "https://cdn.pixabay.com/photo/2017/07/27/16/48/toppokki-2545943_1280.jpg",
                    "chef": "Kim Dahee",
                    "time": "30 min",
                    "rating": 5.0,
                    "reviewCount": 5200,
                    "serve": 2,
                    "chefImage": "https://randomuser.me/api/portraits/women/68.jpg",
                    "chefLocation": "Seoul, Korea",
                    "ingredients": []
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
                },
                {
                    "id": 6,
                    "category": "British",
                    "name": "Beef Wellington",
                    "image": "https://cdn.pixabay.com/photo/2019/10/22/10/11/beef-wellington-4568239_1280.jpg",
                    "chef": "Gordon Ramsay",
                    "time": "45 min",
                    "rating": 5.0,
                    "reviewCount": 32000,
                    "serve": 4,
                    "chefImage": "https://randomuser.me/api/portraits/men/75.jpg",
                    "chefLocation": "London, UK",
                    "ingredients": [
                        {
                            "ingredient": {
                                "id": 2,
                                "name": "Beef",
                                "image": "https://cdn.pixabay.com/photo/2016/01/21/18/08/meet-1154341_1280.png"
                            },
                            "amount": 500
                        },
                        {
                            "ingredient": {
                                "id": 9,
                                "name": "Onion",
                                "image": "https://cdn.pixabay.com/photo/2013/02/21/19/14/onion-bulbs-84722_1280.jpg"
                            },
                            "amount": 100
                        }
                    ]
                },
                {
                    "id": 7,
                    "category": "Italian",
                    "name": "Classic Margherita Pizza",
                    "image": "https://cdn.pixabay.com/photo/2019/05/15/18/56/pizza-4205701_1280.jpg",
                    "chef": "Mario Batali",
                    "time": "15 min",
                    "rating": 4.3,
                    "reviewCount": 7800,
                    "serve": 2,
                    "chefImage": "https://randomuser.me/api/portraits/men/11.jpg",
                    "chefLocation": "Naples, Italy",
                    "ingredients": [
                        {
                            "ingredient": {
                                "id": 1,
                                "name": "Tomato",
                                "image": "https://cdn.pixabay.com/photo/2017/10/06/17/17/tomato-2823826_1280.jpg"
                            },
                            "amount": 200
                        }
                    ]
                },
                {
                    "id": 8,
                    "category": "Japanese",
                    "name": "Sushi Platter",
                    "image": "https://cdn.pixabay.com/photo/2017/10/15/11/41/sushi-2853382_1280.jpg",
                    "chef": "Jiro Ono",
                    "time": "60 min",
                    "rating": 4.8,
                    "reviewCount": 21000,
                    "serve": 1,
                    "chefImage": "https://randomuser.me/api/portraits/men/86.jpg",
                    "chefLocation": "Tokyo, Japan",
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
                            "amount": 100
                        }
                    ]
                },
                {
                    "id": 9,
                    "category": "French",
                    "name": "French Onion Soup",
                    "image": "https://cdn.pixabay.com/photo/2016/03/03/16/19/food-1234483_1280.jpg",
                    "chef": "Julia Child",
                    "time": "40 min",
                    "rating": 4.6,
                    "reviewCount": 950,
                    "serve": 4,
                    "chefImage": "https://randomuser.me/api/portraits/women/90.jpg",
                    "chefLocation": "Paris, France",
                    "ingredients": [
                        {
                            "ingredient": {
                                "id": 9,
                                "name": "Onion",
                                "image": "https://cdn.pixabay.com/photo/2013/02/21/19/14/onion-bulbs-84722_1280.jpg"
                            },
                            "amount": 300
                        }
                    ]
                },
                {
                    "id": 10,
                    "category": "French",
                    "name": "Chocolate Lava Cake",
                    "image": "https://cdn.pixabay.com/photo/2016/11/22/18/52/cake-1850011_1280.jpg",
                    "chef": "Paul Hollywood",
                    "time": "30 min",
                    "rating": 4.9,
                    "reviewCount": 4300,
                    "serve": 6,
                    "chefImage": "https://randomuser.me/api/portraits/men/52.jpg",
                    "chefLocation": "London, UK",
                    "ingredients": [
                        {
                            "ingredient": {
                                "id": 7,
                                "name": "Sugar",
                                "image": "https://cdn.pixabay.com/photo/2014/11/28/19/10/lump-sugar-549096_1280.jpg"
                            },
                            "amount": 100
                        }
                    ]
                }
            ]
        }
    """.trimIndent()
) : RecipeDataSource {
    override suspend fun getRecipes(
        query: String?,
        rate: Int?,
        category: String?,
        sort: String?,
    ): Response<RecipesResponseDto> {
        if (!statusCode.isSuccess()) {
            return Response(statusCode = statusCode, body = null)
        }

        val response = Json.decodeFromString<RecipesResponseDto>(recipesJson)

        // 서버가 쿼리를 보고 걸러서 내려주는 것처럼 흉내
        val filteredRecipes = response.recipes.filter { recipe ->
            val matchesQuery = query == null ||
                recipe.name.orEmpty().contains(query, ignoreCase = true)
            val rating = recipe.rating ?: 0.0
            // 4면 4.0 이상 5.0 미만 (5면 5.0만)
            val matchesRate = rate == null || (rating >= rate && rating < rate + 1)
            val matchesCategory = category == null ||
                recipe.category.equals(category, ignoreCase = true)

            matchesQuery && matchesRate && matchesCategory
        }

        // 날짜 정보가 없어서 id 순서로 newest/oldest 처리
        val sortedRecipes = when (sort) {
            "newest" -> filteredRecipes.sortedByDescending { it.id }
            "oldest" -> filteredRecipes.sortedBy { it.id }
            "popularity" -> filteredRecipes.sortedByDescending { it.rating }
            else -> filteredRecipes
        }

        return Response(
            statusCode = statusCode,
            body = response.copy(recipes = sortedRecipes),
        )
    }
}
