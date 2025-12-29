package com.shash.questionmaster.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shash.questionmaster.ui.components.AdBanner


@Composable
fun HomeScreen(onExamSelected: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("PYQ Master", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(48.dp))
        Text("Select Exam", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { onExamSelected("JEE") },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Text("JEE")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { onExamSelected("NEET") },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Text("NEET")
        }
        Spacer(modifier = Modifier.weight(1f))
        AdBanner()
    }
}

@Composable
fun SubjectScreen(examName: String, onSubjectSelected: (String) -> Unit, onBack: () -> Unit) {
    val subjects = if (examName == "JEE") listOf("Physics", "Chemistry", "Mathematics") else listOf("Physics", "Chemistry", "Biology")

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Select Subject for $examName", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(24.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(subjects) { subject ->
                Button(onClick = { onSubjectSelected(subject) }, modifier = Modifier.fillMaxWidth()) {
                    Text(subject)
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
        Spacer(modifier = Modifier.height(8.dp))
        AdBanner()
    }
}

@Composable
fun PaperSelectionScreen(
    availablePapers: List<String>,
    isLoading: Boolean,
    onPaperSelected: (String) -> Unit,
    onLimitSet: (Int) -> Unit,
    onStart: () -> Unit,
    onBack: () -> Unit
) {
    var selectedDate by remember { mutableStateOf<String?>(null) }
    var limitStr by remember { mutableStateOf("10") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Select Paper", style = MaterialTheme.typography.headlineSmall)
        
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
             Spacer(modifier = Modifier.height(16.dp))
             Text("Available Dates:")
             LazyColumn(modifier = Modifier.weight(1f)) {
                 items(availablePapers) { date ->
                     val isSelected = date == selectedDate
                     Button(
                         onClick = { 
                             selectedDate = date 
                             onPaperSelected(date)
                         },
                         colors = ButtonDefaults.buttonColors(
                             containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                             contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                         ),
                         modifier = Modifier.fillMaxWidth()
                     ) {
                         Text(date)
                     }
                 }
             }
             
             Spacer(modifier = Modifier.height(16.dp))
             OutlinedTextField(
                 value = limitStr,
                 onValueChange = { 
                     limitStr = it
                     it.toIntOrNull()?.let { num -> onLimitSet(num) }
                 },
                 label = { Text("Number of Questions") },
                 modifier = Modifier.fillMaxWidth()
             )
             
             Spacer(modifier = Modifier.height(16.dp))
             Button(
                 onClick = onStart, 
                 enabled = selectedDate != null,
                 modifier = Modifier.fillMaxWidth()
             ) {
                 Text("Start Quiz")
             }
             Spacer(modifier = Modifier.height(8.dp))
             OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                 Text("Back")
             }
             Spacer(modifier = Modifier.height(8.dp))
             AdBanner()
        }
    }
}
