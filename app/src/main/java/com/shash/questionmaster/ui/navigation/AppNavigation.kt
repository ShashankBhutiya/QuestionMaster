package com.shash.questionmaster.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shash.questionmaster.ui.screens.HomeScreen
import com.shash.questionmaster.ui.screens.PaperSelectionScreen
import com.shash.questionmaster.ui.screens.QuizScreen
import com.shash.questionmaster.ui.screens.SubjectScreen
import com.shash.questionmaster.ui.viewmodel.MainViewModel

@Composable
fun AppNavigation(viewModel: MainViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(
                onExamSelected = { exam ->
                    viewModel.selectExam(exam)
                    navController.navigate(Screen.Subject.route)
                }
            )
        }
        composable(Screen.Subject.route) {
            val exam by viewModel.selectedExam.collectAsState()
            SubjectScreen(
                examName = exam ?: "Exam",
                onSubjectSelected = { subject ->
                    viewModel.selectSubject(subject)
                    navController.navigate(Screen.PaperSelection.route)
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.PaperSelection.route) {
            val availablePapers by viewModel.availablePapers.collectAsState()
            val isLoading by viewModel.isLoading.collectAsState()
            val context = androidx.compose.ui.platform.LocalContext.current

            PaperSelectionScreen(
                availablePapers = availablePapers,
                isLoading = isLoading,
                onPaperSelected = { date -> viewModel.selectPaper(date) },
                onLimitSet = { limit -> viewModel.setQuestionLimit(limit) },
                onStart = {
                    val activity = context as? android.app.Activity
                    if (activity != null) {
                        com.shash.questionmaster.utils.AdManager.showInterstitial(activity) {
                            viewModel.startQuiz()
                            navController.navigate(Screen.Quiz.route)
                        }
                    } else {
                        viewModel.startQuiz()
                        navController.navigate(Screen.Quiz.route)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Quiz.route) {
            val questions by viewModel.questions.collectAsState()
            val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsState()
            val quizState by viewModel.quizState.collectAsState()
            val isLoading by viewModel.isLoading.collectAsState()
            val reportResult by viewModel.reportResult.collectAsState()
            
            QuizScreen(
                questions = questions,
                currentQuestionIndex = currentQuestionIndex,
                quizState = quizState,
                isLoading = isLoading,
                reportResult = reportResult,
                onSelectOption = { idx, opt -> viewModel.selectOption(idx, opt) },
                onEnterAnswer = { idx, ans -> viewModel.enterAnswer(idx, ans) },
                onCheckAnswer = { idx, q -> viewModel.checkAnswer(idx, q) },
                onNext = { viewModel.nextQuestion() },
                onPrev = { viewModel.prevQuestion() },
                onSubmitReport = { qId, type, desc -> viewModel.submitReport(qId, type, desc) },
                onClearReportResult = { viewModel.clearReportResult() },
                onExit = { 
                    navController.popBackStack(Screen.PaperSelection.route, inclusive = false) 
                }
            )
        }
    }
}
