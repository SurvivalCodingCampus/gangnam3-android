package com.example.gangnam3.domain.repository

import com.example.gangnam3.domain.model.ProcedureStep

interface ProcedureRepository {
    suspend fun getProceduresByRecipeId(recipeId: Int): List<ProcedureStep>
}