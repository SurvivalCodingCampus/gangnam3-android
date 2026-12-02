package com.example.gangnam3.data.repository

import com.example.gangnam3.domain.model.ProcedureStep
import com.example.gangnam3.domain.repository.ProcedureRepository

class ProcedureRepositoryImpl : ProcedureRepository {
    override suspend fun getProceduresByRecipeId(recipeId: Int): List<ProcedureStep> {
        val sampleText = "Lorem Ipsum tempor incididunt ut labore et dolore,in voluptate velit esse cillum dolore eu fugiat nulla pariatur?"
        return listOf(
            ProcedureStep(
                stepNumber = 1,
                title = "Step 1",
                description = sampleText
            ),
            ProcedureStep(
                stepNumber = 2,
                title = "Step 2",
                description = "$sampleText\nTempor incididunt ut labore et dolore,in voluptate velit esse cillum dolore eu fugiat nulla pariatur?"
            ),
            ProcedureStep(
                stepNumber = 3,
                title = "Step 3",
                description = sampleText
            )
        )
    }
}