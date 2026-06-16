package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NetworkClient
import com.example.data.UciRepository
import com.example.ui.screens.AppShell
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.UciBackground
import com.example.ui.theme.UciPrimary
import com.example.ui.theme.UciSecondary
import com.example.ui.theme.UciTextSecondary

class MainActivity : ComponentActivity() {
    private lateinit var repository: UciRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        repository = UciRepository(applicationContext)

        setContent {
            MyApplicationTheme {
                var isOnline by remember { mutableStateOf(NetworkClient.isInternetAvailable(applicationContext)) }
                val currentUser by repository.currentUserEmail.collectAsState()
                
                // Track current onboarding/auth stack screen ("onboarding", "login", "app")
                var currentAuthScreen by remember { 
                    mutableStateOf(if (currentUser != null) "app" else "onboarding") 
                }

                // Synchronize auth state changes
                LaunchedEffect(currentUser) {
                    currentAuthScreen = if (currentUser != null) "app" else "onboarding"
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!isOnline) {
                        NoInternetScreen(onRetry = {
                            isOnline = NetworkClient.isInternetAvailable(applicationContext)
                        })
                    } else {
                        AnimatedContent(
                            targetState = currentAuthScreen,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            }
                        ) { screenState ->
                            when (screenState) {
                                "onboarding" -> OnboardingScreen(
                                    onNavigateToLogin = { currentAuthScreen = "login" },
                                    onDirectAuth = {
                                        // Skip direct bypass, require formal test logins
                                        currentAuthScreen = "login"
                                    },
                                    repository = repository
                                )
                                "login" -> LoginScreen(
                                    onNavigateBack = { currentAuthScreen = "onboarding" },
                                    onAuthSuccess = { currentAuthScreen = "app" },
                                    repository = repository
                                )
                                "app" -> AppShell(
                                    repository = repository,
                                    onLogout = {
                                        repository.logout()
                                        currentAuthScreen = "onboarding"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoInternetScreen(onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UciBackground)
            .padding(24.dp)
            .testTag("no_internet_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CloudOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(40.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Connection Offline",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = UciPrimary,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "UCI requires internet access to connect safely with admissions registers, verify documents, and matching verified programs. Check your Wi-Fi or mobile data.",
                fontSize = 14.sp,
                color = UciTextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("retry_internet_button"),
                colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Try Again", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
