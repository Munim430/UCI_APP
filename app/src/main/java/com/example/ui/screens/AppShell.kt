package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UciRepository
import com.example.ui.theme.*
import com.example.ui.components.SuccessLottieAnimation

@Composable
fun AppShell(
    repository: UciRepository,
    onLogout: () -> Unit
) {
    // Current primary navigation tab in bottom bar (0 = Home, 1 = Documents, 2 = My Application, 3 = More)
    var selectedTab by remember { mutableStateOf(0) }
    
    // Stack inner detail navigation (e.g. "main" -> main bottom bar, "chat" -> Admissions ai chat subscreen, "setup_grant" -> Setup support grant detail panel)
    var activeSubScreen by remember { mutableStateOf("main") }

    val profile by repository.userProfile.collectAsState()
    var skipOnboardingForSession by remember { mutableStateOf(false) }

    val needsOnboarding = profile.fullName.isBlank() && !skipOnboardingForSession
    val currentSubScreenState = if (needsOnboarding) "onboarding_wizard" else activeSubScreen

    val successEvent by repository.successAnimationEvent.collectAsState()
    
    LaunchedEffect(successEvent) {
        if (successEvent != null) {
            kotlinx.coroutines.delay(3500)
            repository.clearSuccessAnimationEvent()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = currentSubScreenState,
            transitionSpec = {
                if (targetState == "chat" || targetState == "setup_grant" || targetState == "onboarding_wizard") {
                    slideInVertically { height -> height } + fadeIn() togetherWith
                            slideOutVertically { height -> -height } + fadeOut()
                } else {
                    slideInVertically { height -> -height } + fadeIn() togetherWith
                            slideOutVertically { height -> height } + fadeOut()
                }
            }
        ) { targetScreen ->
            when (targetScreen) {
                "onboarding_wizard" -> OnboardingWizardScreen(
                    repository = repository,
                    onComplete = { skipOnboardingForSession = true },
                    onExit = { skipOnboardingForSession = true }
                )
                "main" -> MainScaffold(
                    repository = repository,
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    onOpenAiChat = { activeSubScreen = "chat" },
                    onOpenSetupGrant = { activeSubScreen = "setup_grant" },
                    onLogout = onLogout
                )
                "chat" -> AdmissionsChatScreen(
                    repository = repository,
                    onBack = { activeSubScreen = "main" }
                )
                "setup_grant" -> SetupGrantScreen(
                    onBack = { activeSubScreen = "main" }
                )
            }
        }
    }
}

@Composable
fun MainScaffold(
    repository: UciRepository,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onOpenAiChat: () -> Unit,
    onOpenSetupGrant: () -> Unit,
    onLogout: () -> Unit
) {
    val successEvent by repository.successAnimationEvent.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .testTag("app_bottom_nav")
            ) {
                 NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { onTabSelected(0) },
                    icon = { iconHolder(selectedTab == 0, Icons.Filled.Home, Icons.Outlined.Home, "Home") },
                    label = { Text("Home", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UciSecondary,
                        selectedTextColor = UciSecondary,
                        indicatorColor = UciSecondary.copy(alpha = 0.1f),
                        unselectedIconColor = UciTextSecondary,
                        unselectedTextColor = UciTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_item_home")
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { onTabSelected(1) },
                    icon = { iconHolder(selectedTab == 1, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "Favorites") },
                    label = { Text("Curated", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UciSecondary,
                        selectedTextColor = UciSecondary,
                        indicatorColor = UciSecondary.copy(alpha = 0.1f),
                        unselectedIconColor = UciTextSecondary,
                        unselectedTextColor = UciTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_item_favorites")
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { onTabSelected(2) },
                    icon = { iconHolder(selectedTab == 2, Icons.Filled.FolderOpen, Icons.Outlined.Folder, "Documents") },
                    label = { Text("Documents", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UciSecondary,
                        selectedTextColor = UciSecondary,
                        indicatorColor = UciSecondary.copy(alpha = 0.1f),
                        unselectedIconColor = UciTextSecondary,
                        unselectedTextColor = UciTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_item_documents")
                )

                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { onTabSelected(3) },
                    icon = { iconHolder(selectedTab == 3, Icons.Filled.AssignmentTurnedIn, Icons.Outlined.Assignment, "Applications") },
                    label = { Text("My Application", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UciSecondary,
                        selectedTextColor = UciSecondary,
                        indicatorColor = UciSecondary.copy(alpha = 0.1f),
                        unselectedIconColor = UciTextSecondary,
                        unselectedTextColor = UciTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_item_applications")
                )

                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { onTabSelected(4) },
                    icon = { iconHolder(selectedTab == 4, Icons.Filled.MenuOpen, Icons.Outlined.Menu, "More") },
                    label = { Text("More", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UciSecondary,
                        selectedTextColor = UciSecondary,
                        indicatorColor = UciSecondary.copy(alpha = 0.1f),
                        unselectedIconColor = UciTextSecondary,
                        unselectedTextColor = UciTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_item_more")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(
                    repository = repository,
                    onNavigateToTab = onTabSelected,
                    onOpenAiChat = onOpenAiChat
                )
                1 -> FavoritesScreen(
                    repository = repository
                )
                2 -> DocumentsScreen(
                    repository = repository
                )
                3 -> ApplicationsScreen(
                    repository = repository
                )
                4 -> MoreScreen(
                    repository = repository,
                    onNavigateToSetupGrant = onOpenSetupGrant,
                    onLogout = onLogout
                )
            }
        }
    }

        // Beautiful glassmorphic custom floating overlay for lottie checkmark animations
        AnimatedVisibility(
            visible = successEvent != null,
            enter = fadeIn() + scaleIn(initialScale = 0.8f),
            exit = fadeOut() + scaleOut(targetScale = 0.8f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            successEvent?.let { message ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                        .clickable { repository.clearSuccessAnimationEvent() },
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .width(280.dp)
                            .padding(24.dp)
                            .clickable(enabled = false) { }
                            .testTag("success_lottie_overlay"),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            SuccessLottieAnimation(size = 72.dp)
                            
                            Spacer(modifier = Modifier.height(18.dp))
                            
                            Text(
                                text = "Action Completed!",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = UciTertiary,
                                textAlign = TextAlign.Center
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = message,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = UciPrimary,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text(
                                text = "Tap outside to dismiss",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = UciTextSecondary.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun iconHolder(
    isselected: Boolean,
    filledIcon: androidx.compose.ui.graphics.vector.ImageVector,
    outlineIcon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String
) {
    Icon(
        imageVector = if (isselected) filledIcon else outlineIcon,
        contentDescription = desc
    )
}
