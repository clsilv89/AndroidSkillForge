package com.caiosilva.skillforge.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caiosilva.skillforge.core.data.repository.ProgressRepository
import com.caiosilva.skillforge.core.model.Category
import com.caiosilva.skillforge.core.model.Difficulty
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val challengeDataSource: ChallengeDataSource,
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow<Difficulty?>(null)
    val selectedFilter: StateFlow<Difficulty?> = _selectedFilter

    val uiState: StateFlow<HomeUiState> = combine(
        progressRepository.getAllProgress(),
        _selectedFilter,
    ) { progressList, filter ->
        val categories = challengeDataSource.getAllCategories()
        val progressMap = progressList.associateBy { it.challengeId }

        val categoryStates = categories.map { category ->
            val challenges = if (filter != null) {
                category.challenges.filter { it.difficulty == filter }
            } else {
                category.challenges
            }
            val completedCount = challenges.count { progressMap[it.id]?.isCompleted == true }
            val totalCount = challenges.size
            CategoryUiState(
                category = category.copy(challenges = challenges),
                completedCount = completedCount,
                totalCount = totalCount,
                progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f,
            )
        }

        val totalChallenges = categoryStates.sumOf { it.totalCount }
        val totalCompleted = categoryStates.sumOf { it.completedCount }

        HomeUiState.Success(
            categories = categoryStates,
            globalProgress = if (totalChallenges > 0) totalCompleted.toFloat() / totalChallenges else 0f,
            totalChallenges = totalChallenges,
            totalCompleted = totalCompleted,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState.Loading,
    )

    fun setFilter(difficulty: Difficulty?) {
        _selectedFilter.value = difficulty
    }
}

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(
        val categories: List<CategoryUiState>,
        val globalProgress: Float,
        val totalChallenges: Int,
        val totalCompleted: Int,
    ) : HomeUiState
}

data class CategoryUiState(
    val category: Category,
    val completedCount: Int,
    val totalCount: Int,
    val progress: Float,
)
