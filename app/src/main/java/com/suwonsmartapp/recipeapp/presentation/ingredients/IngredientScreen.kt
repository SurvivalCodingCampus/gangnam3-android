package com.suwonsmartapp.recipeapp.presentation.ingredients

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.suwonsmartapp.recipeapp.RecipeApplication
import com.suwonsmartapp.recipeapp.domain.model.Recipe
import com.suwonsmartapp.recipeapp.presentation.component.items.IngredientItem
import com.suwonsmartapp.recipeapp.ui.AppColors
import com.suwonsmartapp.recipeapp.ui.AppTextStyles
import kotlinx.coroutines.CancellationException

@Composable
fun IngredientRoot(recipeId: String, onBackClick: () -> Unit) {
    val repository = (LocalContext.current.applicationContext as RecipeApplication).recipeRepository
    val recipes by produceState<List<Recipe>?>(initialValue = null, repository, recipeId) {
        value = try {
            repository.getRecipes()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // 서버 연결 실패 시 크래시 대신 빈 목록으로 처리
            emptyList()
        }
    }

    IngredientScreen(
        recipe = recipes?.firstOrNull { it.id == recipeId },
        isLoading = recipes == null,
        onBackClick = onBackClick,
    )
}

@Composable
fun IngredientScreen(
    recipe: Recipe?,
    isLoading: Boolean,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 30.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로")
            }
            Text(text = "재료", style = AppTextStyles.normalTextBold)
        }

        when {
            isLoading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            recipe == null -> Text("레시피를 찾을 수 없습니다.")
            else -> {
                Text(text = recipe.title, style = AppTextStyles.normalTextBold)
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "${recipe.ingredients.size} Items",
                    modifier = Modifier.align(Alignment.End),
                    color = AppColors.gray3,
                    style = AppTextStyles.smallerTextRegular,
                )
                Spacer(modifier = Modifier.height(20.dp))
                if (recipe.ingredients.isEmpty()) {
                    Text("등록된 재료가 없습니다.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(recipe.ingredients) { ingredient ->
                            IngredientItem(ingredient = ingredient)
                        }
                    }
                }
            }
        }
    }
}
