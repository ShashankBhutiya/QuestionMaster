package com.shash.questionmaster.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shash.questionmaster.data.model.Question
import com.shash.questionmaster.data.model.QuestionType
import com.shash.questionmaster.data.repository.QuestionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class QuestionState(
    val selectedOption: String? = null,
    val enteredAnswer: String? = null,
    val isChecked: Boolean = false,
    val isCorrect: Boolean = false
)

class MainViewModel : ViewModel() {
    private val repository = QuestionRepository()

    private val _selectedExam = MutableStateFlow<String?>(null)
    val selectedExam = _selectedExam.asStateFlow()

    private val _selectedSubject = MutableStateFlow<String?>(null)
    val selectedSubject = _selectedSubject.asStateFlow()

    private val _availablePapers = MutableStateFlow<List<String>>(emptyList())
    val availablePapers = _availablePapers.asStateFlow()

    private val _selectedPaperDate = MutableStateFlow<String?>(null)
    val selectedPaperDate = _selectedPaperDate.asStateFlow()

    private val _questionLimit = MutableStateFlow(10)
    val questionLimit = _questionLimit.asStateFlow()

    private val _questions = MutableStateFlow<List<Question>>(emptyList())
    val questions = _questions.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex = _currentQuestionIndex.asStateFlow()

    private val _quizState = MutableStateFlow<Map<Int, QuestionState>>(emptyMap())
    val quizState = _quizState.asStateFlow()

    private val _isUpdateRequired = MutableStateFlow(false)
    val isUpdateRequired = _isUpdateRequired.asStateFlow()

    private val _updateUrl = MutableStateFlow<String?>(null)
    val updateUrl = _updateUrl.asStateFlow()

    private val _isInitializing = MutableStateFlow(true)
    val isInitializing = _isInitializing.asStateFlow()

    init {
        checkAppVersion()
    }

    private fun checkAppVersion() {
        // OPTIMIZATION: Start initialization immediately without blocking UI
        _isInitializing.value = false
        
        viewModelScope.launch {
            try {
                val latestVersion = repository.getLatestAppVersion()
                if (latestVersion != null && latestVersion.forceUpdate) {
                    val currentVersionCode = com.shash.questionmaster.BuildConfig.VERSION_CODE 
                    if (currentVersionCode < latestVersion.latestVersionCode) {
                        // If update is critical, we can show it even after user landed on Home
                        _isUpdateRequired.value = true
                        _updateUrl.value = latestVersion.updateUrl
                    }
                }
            } catch (e: Exception) {
                // Ignore network errors
            }
        }
    }

    fun selectExam(exam: String) {
        _selectedExam.value = exam
        _selectedSubject.value = null
        _selectedPaperDate.value = null
        _availablePapers.value = emptyList()
    }

    fun selectSubject(subject: String) {
        _selectedSubject.value = subject
        fetchPapers()
    }

    private fun fetchPapers() {
        val exam = _selectedExam.value ?: return
        val subject = _selectedSubject.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            _availablePapers.value = repository.getAvailablePapers(exam, subject)
            _isLoading.value = false
        }
    }

    fun selectPaper(date: String) {
        _selectedPaperDate.value = date
    }

    fun setQuestionLimit(limit: Int) {
        _questionLimit.value = limit
    }

    fun startQuiz() {
        val exam = _selectedExam.value ?: return
        val subject = _selectedSubject.value ?: return
        val date = _selectedPaperDate.value ?: return
        val limit = _questionLimit.value

        viewModelScope.launch {
            _isLoading.value = true
            _questions.value = repository.getQuestions(exam, subject, date, limit)
            _currentQuestionIndex.value = 0
            _quizState.value = emptyMap()
            _isLoading.value = false
        }
    }

    fun selectOption(questionIndex: Int, option: String) {
        val current = _quizState.value[questionIndex] ?: QuestionState()
        if (!current.isChecked) {
            _quizState.value += (questionIndex to current.copy(selectedOption = option))
        }
    }

    fun enterAnswer(questionIndex: Int, answer: String) {
        val current = _quizState.value[questionIndex] ?: QuestionState()
        if (!current.isChecked) {
            _quizState.value += (questionIndex to current.copy(enteredAnswer = answer))
        }
    }

    fun checkAnswer(questionIndex: Int, question: Question) {
        val current = _quizState.value[questionIndex] ?: return
        if (current.isChecked) return

        val isCorrect = if (question.type == QuestionType.MCQ) {
            val selected = current.selectedOption?.trim() ?: ""
            val correct = question.correctOption?.trim() ?: ""
            // Check if exact match or if selected starts with correct (e.g. selected "(A) 21", correct "(A)")
            // Also handle numeric index cases if mismatched formats occur (e.g. correct "1" vs selected "(1)")
            
            selected.equals(correct, ignoreCase = true) || 
            selected.startsWith(correct, ignoreCase = true) ||
            (correct.startsWith("(") && selected.contains(correct))
        } else {
            try {
                val userVal = current.enteredAnswer?.toDoubleOrNull()
                val correctVal = question.correctAnswer
                if (userVal != null && correctVal != null) {
                    Math.abs(userVal - correctVal) < 0.01 // Tolerance
                } else false
            } catch (e: Exception) {
                false
            }
        }

        _quizState.value += (questionIndex to current.copy(isChecked = true, isCorrect = isCorrect))
    }

    fun nextQuestion() {
        if (_currentQuestionIndex.value < _questions.value.size - 1) {
            _currentQuestionIndex.value++
        }
    }

    fun prevQuestion() {
        if (_currentQuestionIndex.value > 0) {
            _currentQuestionIndex.value--
        }
    }

    private val _reportResult = MutableStateFlow<Boolean?>(null)
    val reportResult = _reportResult.asStateFlow()

    fun clearReportResult() {
        _reportResult.value = null
    }

    fun submitReport(questionId: Long, issueType: String, description: String) {
        viewModelScope.launch {
            val report = com.shash.questionmaster.data.model.Report(
                questionId = questionId,
                issueType = issueType,
                description = description
            )
            val success = repository.submitReport(report)
            _reportResult.value = success
        }
    }
}
