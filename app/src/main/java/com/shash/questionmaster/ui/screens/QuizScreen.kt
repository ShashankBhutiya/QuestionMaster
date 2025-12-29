package com.shash.questionmaster.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.shash.questionmaster.data.model.Question
import com.shash.questionmaster.data.model.QuestionType
import com.shash.questionmaster.ui.viewmodel.QuestionState
import com.shash.questionmaster.ui.components.LatexText
import com.shash.questionmaster.ui.components.verticalScrollbar
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

@Composable
fun QuizScreen(
    questions: List<Question>,
    currentQuestionIndex: Int,
    quizState: Map<Int, QuestionState>,
    isLoading: Boolean,
    reportResult: Boolean?,
    onSelectOption: (Int, String) -> Unit,
    onEnterAnswer: (Int, String) -> Unit,
    onCheckAnswer: (Int, Question) -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSubmitReport: (Long, String, String) -> Unit,
    onClearReportResult: () -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    var showReportDialog by remember { mutableStateOf(false) }
    
    // Report Form State
    var selectedIssueType by remember { mutableStateOf("Question Issue") }
    var description by remember { mutableStateOf("") }
    val issueTypes = listOf("Question Issue", "Option Issue", "Solution Issue", "UI/UX Issue", "Other")

    // Handle Report Result
    LaunchedEffect(reportResult) {
        if (reportResult == true) {
            Toast.makeText(context, "Feedback taken successfully", Toast.LENGTH_SHORT).show()
            showReportDialog = false
            description = ""
            selectedIssueType = "Question Issue"
            onClearReportResult()
        } else if (reportResult == false) {
             Toast.makeText(context, "Failed to submit feedback", Toast.LENGTH_SHORT).show()
             onClearReportResult()
        }
    }

    if (isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
             CircularProgressIndicator()
        }
        return
    }

    val currentQuestion = questions.getOrNull(currentQuestionIndex)
    if (currentQuestion == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No questions found or Quiz Error")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onExit) { Text("Go Back") }
        }
        return
    }

    val state = quizState[currentQuestionIndex] ?: QuestionState()

    // Report Dialog
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report Issue") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text("Select Issue Type:", style = MaterialTheme.typography.labelLarge)
                    issueTypes.forEach { type ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedIssueType = type }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = (selectedIssueType == type),
                                onClick = { selectedIssueType = type }
                            )
                            Text(text = type, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSubmitReport(currentQuestion.id, selectedIssueType, description)
                    }
                ) {
                    Text("Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Q ${currentQuestionIndex + 1}/${questions.size}", style = MaterialTheme.typography.titleLarge)
            Row {
                IconButton(onClick = { showReportDialog = true }) {
                    Icon(Icons.Default.Warning, contentDescription = "Report", tint = Color.Gray)
                }
                IconButton(onClick = onExit) { 
                    Icon(Icons.Default.Close, contentDescription = "Exit") 
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        val scrollState = rememberScrollState()
        Column(modifier = Modifier
            .weight(1f)
            .verticalScrollbar(scrollState)
            .verticalScroll(scrollState)
        ) {
            // Question Content
            LatexText(
                text = currentQuestion.question, 
                fontSize = MaterialTheme.typography.bodyLarge.fontSize
            )
            
            currentQuestion.questionImage?.let { url ->
                Spacer(modifier = Modifier.height(8.dp))
                AsyncImage(
                    model = url, 
                    contentDescription = "Question Image", 
                    modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Input / Options
            if (currentQuestion.type == QuestionType.MCQ) {
                currentQuestion.options?.forEach { option ->
                    val isSelected = state.selectedOption == option
                    // Correct logic for highlighting
                    val isCorrectOption = state.isChecked && option == currentQuestion.correctOption
                    // If checked, and this was selected, and it's wrong (not the correct option)
                    val isWrongSelection = state.isChecked && isSelected && !state.isCorrect
                    
                    val cardColor = when {
                        isCorrectOption -> Color.Green.copy(alpha = 0.2f)
                        isWrongSelection -> Color.Red.copy(alpha = 0.2f)
                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surface
                    }
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable(enabled = !state.isChecked) { onSelectOption(currentQuestionIndex, option) },
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                             RadioButton(
                                 selected = isSelected, 
                                 onClick = null // Handled by Card click
                             )
                             LatexText(
                                 text = option, 
                                 modifier = Modifier.padding(start = 8.dp)
                             )
                        }
                    }
                }
                 currentQuestion.optionImage?.let { url ->
                      Spacer(modifier = Modifier.height(8.dp))
                      AsyncImage(model = url, contentDescription = "Options Image", modifier = Modifier.fillMaxWidth())
                 }
            } else {
                // Numerical
                OutlinedTextField(
                    value = state.enteredAnswer ?: "",
                    onValueChange = { onEnterAnswer(currentQuestionIndex, it) },
                    label = { Text("Enter Answer") },
                    enabled = !state.isChecked,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Check Button & Solution
            if (!state.isChecked) {
                Button(
                    onClick = { onCheckAnswer(currentQuestionIndex, currentQuestion) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = (currentQuestion.type == QuestionType.MCQ && state.selectedOption != null) || 
                              (currentQuestion.type == QuestionType.NUMERICAL && !state.enteredAnswer.isNullOrBlank())
                ) {
                    Text("Check")
                }
            } else {
                // Result
                Card(
                     colors = CardDefaults.cardColors(
                         containerColor = if (state.isCorrect) Color.Green.copy(alpha = 0.1f) else Color.Red.copy(alpha = 0.1f)
                     ),
                     modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = if (state.isCorrect) "Correct Answer!" else "Wrong Answer!",
                            color = if (state.isCorrect) Color(0xFF006400) else Color.Red,
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (!state.isCorrect) {
                             Text("Correct Answer: ${currentQuestion.correctOption ?: currentQuestion.correctAnswer}")
                        }
                    }
                }
                
                // Solution
                if (currentQuestion.solutionText != null || currentQuestion.explanationImage != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Solution:", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    currentQuestion.solutionText?.let { LatexText(it) }
                    currentQuestion.explanationImage?.let { url ->
                        Spacer(modifier = Modifier.height(8.dp))
                        AsyncImage(model = url, contentDescription = "Solution Image", modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
        
        // Navigation Buttons
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp), 
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = onPrev, enabled = currentQuestionIndex > 0) { Text("Previous") }
            Button(onClick = onNext, enabled = currentQuestionIndex < questions.size - 1) { Text("Next") }
        }
        Spacer(modifier = Modifier.height(8.dp))
        com.shash.questionmaster.ui.components.AdBanner()
    }
}
