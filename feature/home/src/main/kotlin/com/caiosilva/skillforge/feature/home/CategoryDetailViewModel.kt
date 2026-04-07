package com.caiosilva.skillforge.feature.home

import androidx.lifecycle.ViewModel
import com.caiosilva.skillforge.core.data.repository.ProgressRepository
import com.caiosilva.skillforge.core.model.Challenge
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class CategoryDetailViewModel @Inject constructor(
    private val challengeDataSource: ChallengeDataSource,
    private val progressRepository: ProgressRepository,
) : ViewModel() {

    fun getCategory(categoryId: String): Flow<CategoryDetailUiState> {
        val category = challengeDataSource.getCategoryById(categoryId)
            ?: return kotlinx.coroutines.flow.flowOf(CategoryDetailUiState.Loading)

        return progressRepository.getAllProgress().map { progressList ->
            val progressMap = progressList.associateBy { it.challengeId }
            CategoryDetailUiState.Success(
                categoryTitle = category.title,
                categoryDescription = category.description,
                challenges = category.challenges.map { challenge ->
                    val progress = progressMap[challenge.id]
                    ChallengeWithProgress(
                        challenge = challenge,
                        isCompleted = progress?.isCompleted == true,
                        score = progress?.score ?: 0,
                    )
                },
            )
        }
    }
}

sealed interface CategoryDetailUiState {
    data object Loading : CategoryDetailUiState
    data class Success(
        val categoryTitle: String,
        val categoryDescription: String,
        val challenges: List<ChallengeWithProgress>,
    ) : CategoryDetailUiState
}

data class ChallengeWithProgress(
    val challenge: Challenge,
    val isCompleted: Boolean,
    val score: Int,
)
