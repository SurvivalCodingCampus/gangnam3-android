package com.suwonsmartapp.recipeapp.recipe.data.datasources

import com.suwonsmartapp.recipeapp.core.network.Response
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import com.suwonsmartapp.recipeapp.recipe.data.models.ProceduresResponseDto
import kotlinx.serialization.json.Json

class FakeProcedureDataSource(
    private val statusCode: StatusCode = StatusCode.Ok,
    // 레시피 4번(Ttekbokki)은 조리 순서 없음 → 빈 목록 확인용
    private val proceduresJson: String = """
        {
            "procedures": [
                { "recipeId": 1, "step": 1, "content": "Preheat the oven to 180°C. Pat the pork ribs dry and remove the membrane from the back." },
                { "recipeId": 1, "step": 2, "content": "Mix chopped onion, pepper and crushed tomato, then rub the mixture all over the ribs." },
                { "recipeId": 1, "step": 3, "content": "Wrap the ribs in foil and bake for 1 hour until tender." },
                { "recipeId": 1, "step": 4, "content": "Unwrap, brush with the remaining sauce and bake 15 more minutes until caramelized." },
                { "recipeId": 2, "step": 1, "content": "Season the chicken with pepper and leave it for 20 minutes." },
                { "recipeId": 2, "step": 2, "content": "Wash the rice and cook it with a pinch of salt and spices." },
                { "recipeId": 2, "step": 3, "content": "Roast the chicken at 200°C for 35 minutes, turning once halfway." },
                { "recipeId": 3, "step": 1, "content": "Cut the chicken into small pieces and fry until golden." },
                { "recipeId": 3, "step": 2, "content": "Add chopped tomato and cooked rice, then stir-fry over high heat." },
                { "recipeId": 3, "step": 3, "content": "Season with chili sauce and serve hot." },
                { "recipeId": 5, "step": 1, "content": "Dice the avocado and mix with pepper and lime juice to make the salsa." },
                { "recipeId": 5, "step": 2, "content": "Grill the salmon for 4 minutes on each side." },
                { "recipeId": 5, "step": 3, "content": "Top the salmon with the avocado salsa and serve." },
                { "recipeId": 6, "step": 1, "content": "Sear the beef on all sides in a very hot pan." },
                { "recipeId": 6, "step": 2, "content": "Cook the chopped onion until soft and spread it over the beef." },
                { "recipeId": 6, "step": 3, "content": "Wrap in puff pastry and bake at 200°C for 35 minutes." }
            ]
        }
    """.trimIndent(),
) : ProcedureDataSource {
    override suspend fun getProcedures(recipeId: Long): Response<ProceduresResponseDto> {
        if (!statusCode.isSuccess()) {
            return Response(statusCode = statusCode, body = null)
        }

        val response = Json.decodeFromString<ProceduresResponseDto>(proceduresJson)

        // 서버가 recipeId로 걸러서 내려주는 것처럼 흉내
        return Response(
            statusCode = statusCode,
            body = response.copy(
                procedures = response.procedures.filter { it.recipeId == recipeId },
            ),
        )
    }
}
