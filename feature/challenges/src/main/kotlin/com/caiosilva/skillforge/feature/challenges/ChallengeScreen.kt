package com.caiosilva.skillforge.feature.challenges

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.caiosilva.skillforge.core.model.ValidationType
import com.caiosilva.skillforge.feature.challenges.tabs.ChallengeTab
import com.caiosilva.skillforge.feature.challenges.tabs.QuizTab
import com.caiosilva.skillforge.feature.challenges.tabs.ResultsTab
import com.caiosilva.skillforge.feature.challenges.tabs.TheoryTab
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeScreen(
    challengeId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChallengeViewModel = hiltViewModel(),
) {
    LaunchedEffect(challengeId) {
        viewModel.loadChallenge(challengeId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val quizAnswers by viewModel.quizAnswers.collectAsStateWithLifecycle()
    val checklistState by viewModel.checklistState.collectAsStateWithLifecycle()
    val validationResult by viewModel.validationResult.collectAsStateWithLifecycle()
    val userCode by viewModel.userCode.collectAsStateWithLifecycle()
    val isValidating by viewModel.isValidating.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    val title = (uiState as? ChallengeUiState.Success)?.challenge?.title ?: ""
                    Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        when (val state = uiState) {
            is ChallengeUiState.Loading -> {
                Text("Loading...", modifier = Modifier.padding(padding))
            }

            is ChallengeUiState.Error -> {
                Text(state.message, modifier = Modifier.padding(padding))
            }

            is ChallengeUiState.Success -> {
                val challenge = state.challenge
                val hasQuiz = hasQuizValidation(challenge.validationType)
                val tabs = buildList {
                    add("Theory")
                    add("Challenge")
                    if (hasQuiz) add("Quiz")
                    add("Results")
                }
                val pagerState = rememberPagerState(pageCount = { tabs.size })

                // Auto-navigate to Results + Snackbar on validation events
                LaunchedEffect(Unit) {
                    viewModel.validationEvent.collect { event ->
                        when (event) {
                            is ValidationEvent.NavigateToResults -> {
                                val resultsIndex = tabs.indexOf("Results")
                                if (resultsIndex >= 0) {
                                    pagerState.animateScrollToPage(resultsIndex)
                                }
                            }
                            is ValidationEvent.ShowSnackbar -> {
                                snackbarHostState.showSnackbar(event.message)
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                ) {
                    TabRow(selectedTabIndex = pagerState.currentPage) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = pagerState.currentPage == index,
                                onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                                text = {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                            )
                        }
                    }

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                    ) { page ->
                        val tabName = tabs[page]
                        when (tabName) {
                            "Theory" -> TheoryTab(challenge = challenge)
                            "Challenge" -> ChallengeTab(
                                challenge = challenge,
                                checklistState = checklistState,
                                userCode = userCode,
                                isValidating = isValidating,
                                onChecklistToggle = viewModel::toggleChecklist,
                                onUserCodeChange = viewModel::updateUserCode,
                                onValidate = viewModel::validate,
                            )
                            "Quiz" -> QuizTab(
                                challenge = challenge,
                                answers = quizAnswers,
                                onAnswer = viewModel::answerQuiz,
                            )
                            "Results" -> ResultsTab(
                                validationResult = validationResult,
                                validationType = challenge.validationType,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun hasQuizValidation(type: ValidationType): Boolean = when (type) {
    is ValidationType.Quiz -> true
    is ValidationType.Combined -> type.types.any { hasQuizValidation(it) }
    else -> false
}
