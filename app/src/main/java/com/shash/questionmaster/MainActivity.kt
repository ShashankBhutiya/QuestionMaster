package com.shash.questionmaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import com.shash.questionmaster.ui.navigation.AppNavigation
import com.shash.questionmaster.ui.theme.QuestionMasterTheme
import com.shash.questionmaster.ui.viewmodel.MainViewModel
import com.google.android.gms.ads.MobileAds

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.view.View
import android.view.animation.AnticipateInterpolator
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        
        // Create explicit CoroutineScope for initialization
        CoroutineScope(Dispatchers.IO).launch {
            MobileAds.initialize(this@MainActivity) {}
        }
        
        // Delay heavy ad loading to ensure UI renders first (avoids "20s splash" issue)
        CoroutineScope(Dispatchers.Main).launch {
             kotlinx.coroutines.delay(2000) // Wait for app to settle
             com.shash.questionmaster.utils.AdManager.loadInterstitial(this@MainActivity)
        }
        enableEdgeToEdge()
        setContent {
            QuestionMasterTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val viewModel: MainViewModel = viewModel()
                    val isUpdateRequired by viewModel.isUpdateRequired.collectAsState()
                    val updateUrl by viewModel.updateUrl.collectAsState()
                    val isInitializing by viewModel.isInitializing.collectAsState()

                    Box(modifier = Modifier.padding(innerPadding)) {
                        if (isInitializing) {
                            LoadingScreen()
                        } else if (isUpdateRequired) {
                            UpdateRequiredScreen(onUpdateClick = {
                                updateUrl?.let { url ->
                                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                                    startActivity(intent)
                                }
                            })
                        } else {
                           AppNavigation(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UpdateRequiredScreen(onUpdateClick: () -> Unit) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        androidx.compose.material3.Text(
            text = "Update Required",
            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
        androidx.compose.material3.Text(
            text = "A new version of the app is available. Please update to continue using the app.",
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))
        androidx.compose.material3.Button(onClick = onUpdateClick) {
            androidx.compose.material3.Text("Update Now")
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        androidx.compose.foundation.layout.Column(
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            // App Name Logo Text
            androidx.compose.material3.Text(
                text = "PYQ Master",
                style = androidx.compose.material3.MaterialTheme.typography.displaySmall,
                color = androidx.compose.material3.MaterialTheme.colorScheme.primary
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(32.dp))
            
            // Loading Bar
            androidx.compose.material3.LinearProgressIndicator(
                modifier = Modifier.width(200.dp),
                color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                trackColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
            )
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
            androidx.compose.material3.Text(
                text = "Loading...",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
