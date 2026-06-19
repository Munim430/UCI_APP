package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UciRepository
import com.example.ui.components.UciLogoFull
import com.example.ui.components.UciLogoTile
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun OnboardingScreen(
    onNavigateToLogin: () -> Unit,
    onDirectAuth: () -> Unit,
    repository: UciRepository
) {
    // 5-step interactive onboarding state:
    // 0 = Splash/Welcome
    // 1 = Destination Intent
    // 2 = Study Level
    // 3 = Subject Interest
    // 4 = Account Choice (Save progress)
    var currentStep by remember { mutableStateOf(0) }
    
    // User selections
    var selectedCountries by remember { mutableStateOf(emptySet<String>()) }
    var selectedStudyLevel by remember { mutableStateOf("") }
    var selectedSubjects by remember { mutableStateOf(emptySet<String>()) }
    
    // Auth inputs for email selection
    var showEmailInputs by remember { mutableStateOf(false) }
    var inlineEmail by remember { mutableStateOf("") }
    var inlinePassword by remember { mutableStateOf("") }
    var inlineIsSignUp by remember { mutableStateOf(true) }
    var inlineErrorMsg by remember { mutableStateOf<String?>(null) }
    
    val coroutineScope = rememberCoroutineScope()
    val isInlineLoading by repository.isLoading.collectAsState()

    // Helper to finish onboarding and save data
    val completeOnboarding = { emailToUse: String, isGuestMode: Boolean ->
        coroutineScope.launch {
            // 1. Perform register/sign-in auth with online Supabase routing
            val loginSuccess = if (isGuestMode) {
                repository.login(emailToUse, "")
            } else {
                if (inlineIsSignUp && emailToUse != "munimm247@gmail.com") {
                    repository.register(
                        email = emailToUse,
                        password = inlinePassword,
                        fullName = emailToUse.substringBefore("@").replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }
                    )
                } else {
                    repository.login(emailToUse, if (emailToUse == "munimm247@gmail.com") "0" else inlinePassword)
                }
            }
            
            if (loginSuccess) {
                // 2. Fetch existing profile or create new, then merge selections
                val currentProfile = repository.userProfile.value
                val updatedProfile = currentProfile.copy(
                    fullName = if (isGuestMode) "Guest Scholar" else if (emailToUse == "munimm247@gmail.com") "Munim Ahmed" else currentProfile.fullName.ifBlank { emailToUse.substringBefore("@") },
                    intendedCountry = if (selectedCountries.isEmpty()) "Open to all" else selectedCountries.joinToString(", "),
                    educationLevel = selectedStudyLevel.ifBlank { "Bachelor's" },
                    preferredSubject = if (selectedSubjects.isEmpty()) "Not sure yet" else selectedSubjects.joinToString(", "),
                    phone = if (isGuestMode) "" else "+8801700000000",
                    passportStatus = if (selectedCountries.contains("Korea") || selectedCountries.contains("Germany")) "Ready" else "No Passport"
                )
                repository.updateProfile(updatedProfile)
                repository.triggerSuccessAnimationEvent("Admissions Profile Created!\nMatch Vacancies Loaded.")
            } else {
                inlineErrorMsg = repository.error.value ?: "Authentication failed. Please check credentials or network."
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (currentStep == 0) UciPrimary else UciBackground)
            .testTag("onboarding_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // STEP PROGRESS BAR (Only visible for interactive questions)
            if (currentStep in 1..4) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GUIDED ADMISSIONS JOURNEY",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (currentStep == 4) UciSecondary else UciTextSecondary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            repeat(4) { indicatorIdx ->
                                val stepActive = indicatorIdx + 1 <= currentStep
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (stepActive) UciSecondary else UciBorder)
                                )
                            }
                        }
                    }
                    
                    if (currentStep in 1..3) {
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "Skip",
                            fontSize = 13.sp,
                            color = UciTextSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable {
                                    // Default bypass rules for skipping
                                    if (currentStep == 1) selectedCountries = setOf("Open to all")
                                    if (currentStep == 2) selectedStudyLevel = "Bachelor’s"
                                    if (currentStep == 3) selectedSubjects = setOf("Not sure yet")
                                    currentStep++
                                }
                                .padding(8.dp)
                                .testTag("onboarding_skip_button")
                        )
                    }
                }
            }

            // CARDS SLIDE ANIMATION BLOCK
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        if (targetState > initialState) {
                            slideInHorizontally { width -> width } + fadeIn() togetherWith
                                    slideOutHorizontally { width -> -width } + fadeOut()
                        } else {
                            slideInHorizontally { width -> -width } + fadeIn() togetherWith
                                    slideOutHorizontally { width -> width } + fadeOut()
                        }
                    }
                ) { step ->
                    when (step) {
                        0 -> OnboardingStepWelcome(onGetStarted = { currentStep = 1 })
                        1 -> OnboardingStepDestinations(
                            selected = selectedCountries,
                            onToggle = { country ->
                                if (country == "Open to all") {
                                    selectedCountries = setOf("Open to all")
                                } else {
                                    val next = selectedCountries.toMutableSet()
                                    next.remove("Open to all")
                                    if (country in next) next.remove(country) else next.add(country)
                                    selectedCountries = next
                                }
                            },
                            onContinue = { currentStep = 2 }
                        )
                        2 -> OnboardingStepStudyLevel(
                            selected = selectedStudyLevel,
                            onSelect = { selectedStudyLevel = it },
                            onContinue = { currentStep = 3 }
                        )
                        3 -> OnboardingStepSubjects(
                            selected = selectedSubjects,
                            onToggle = { subject ->
                                if (subject == "Not sure yet") {
                                    selectedSubjects = setOf("Not sure yet")
                                } else {
                                    val next = selectedSubjects.toMutableSet()
                                    next.remove("Not sure yet")
                                    if (subject in next) next.remove(subject) else next.add(subject)
                                    selectedSubjects = next
                                }
                            },
                            onContinue = { currentStep = 4 }
                        )
                        4 -> OnboardingStepAccountChoice(
                            showEmailInputs = showEmailInputs,
                            onToggleEmail = { showEmailInputs = !showEmailInputs },
                            inlineEmail = inlineEmail,
                            onEmailChange = { inlineEmail = it },
                            inlinePassword = inlinePassword,
                            onPasswordChange = { inlinePassword = it },
                            inlineIsSignUp = inlineIsSignUp,
                            onToggleSignUp = { inlineIsSignUp = !inlineIsSignUp },
                            inlineErrorMsg = inlineErrorMsg,
                            isInlineLoading = isInlineLoading,
                            onContinueWithGoogle = {
                                completeOnboarding("munimm247@gmail.com", false)
                            },
                            onContinueWithEmail = {
                                if (inlineEmail.isNotBlank()) {
                                    completeOnboarding(inlineEmail, false)
                                } else {
                                    inlineErrorMsg = "Please enter an email address."
                                }
                            },
                            onMaybeLater = {
                                completeOnboarding("guest.student@uci.org", true)
                            },
                            onBackToSteps = {
                                currentStep = 3
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingStepWelcome(onGetStarted: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(UciPrimary, Color(0xFF1E293B), Color(0xFF0F172A))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            
            // Centered premium black and white logo
            UciLogoFull(
                modifier = Modifier.padding(vertical = 16.dp),
                isDarkText = false,
                logoSize = 136.dp
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Universal Collegiate Index",
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White.copy(alpha = 0.7f),
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(6.dp))
            
            Text(
                text = "“Get in. Get Ahead. Go far.”",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "Study abroad with clear steps and real support.",
                fontSize = 14.sp,
                color = UciTextSecondaryDark,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            Button(
                onClick = onGetStarted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("onboarding_start_button"),
                colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Get Started",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun OnboardingStepDestinations(
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onContinue: () -> Unit
) {
    val countries = listOf("Europe", "Korea", "Malaysia", "Canada", "UK", "USA", "Open to all")
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Where do you want to study?",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = UciPrimary,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = "Select one or more targets. Selecting 'Open to all' will clear other choices.",
            fontSize = 13.sp,
            color = UciTextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            countries.forEach { country ->
                val isSelected = selected.contains(country)
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(country) }
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) UciSecondary else UciBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .testTag("onboarding_dest_card_${country.lowercase().replace(" ", "_")}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) UciSecondary.copy(alpha = 0.05f) else Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when (country) {
                                    "Europe", "Germany" -> Icons.Default.Public
                                    "Korea" -> Icons.Default.Map
                                    "Malaysia" -> Icons.Default.Map
                                    "Canada" -> Icons.Default.Flag
                                    "UK" -> Icons.Default.Language
                                    "USA" -> Icons.Default.TravelExplore
                                    else -> Icons.Default.AllInclusive
                                },
                                contentDescription = null,
                                tint = if (isSelected) UciSecondary else UciTextSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = country,
                                fontSize = 16.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) UciPrimary else UciTextMain
                            )
                        }
                        
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { onToggle(country) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = UciSecondary,
                                uncheckedColor = UciBorder
                            )
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onContinue,
            enabled = selected.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("onboarding_dest_continue"),
            colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Continue", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Default.ArrowForward, contentDescription = null)
        }
    }
}

@Composable
fun OnboardingStepStudyLevel(
    selected: String,
    onSelect: (String) -> Unit,
    onContinue: () -> Unit
) {
    val levels = listOf("HSC / A-Level", "Diploma", "Bachelor’s", "Master’s")
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "What is your study level?",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = UciPrimary,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = "Pick your highest qualification level to filter matched course standards.",
            fontSize = 13.sp,
            color = UciTextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            levels.forEach { lvl ->
                val isSelected = selected == lvl
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(lvl) }
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) UciSecondary else UciBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .testTag("onboarding_education_card_${lvl.lowercase().replace(" ", "_").replace("’", "")}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) UciSecondary.copy(alpha = 0.05f) else Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when (lvl) {
                                    "HSC / A-Level" -> Icons.Default.School
                                    "Diploma" -> Icons.Default.Badge
                                    "Bachelor’s" -> Icons.Default.WorkspacePremium
                                    else -> Icons.Default.AutoAwesome
                                },
                                contentDescription = null,
                                tint = if (isSelected) UciSecondary else UciTextSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = lvl,
                                fontSize = 16.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) UciPrimary else UciTextMain
                            )
                        }
                        
                        RadioButton(
                            selected = isSelected,
                            onClick = { onSelect(lvl) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = UciSecondary,
                                unselectedColor = UciBorder
                            )
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onContinue,
            enabled = selected.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("onboarding_edu_continue"),
            colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Continue", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Default.ArrowForward, contentDescription = null)
        }
    }
}

@Composable
fun OnboardingStepSubjects(
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onContinue: () -> Unit
) {
    val subjects = listOf("Business", "IT", "Engineering", "Nursing", "Hospitality", "Agriculture", "Other", "Not sure yet")
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "What do you want to study?",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = UciPrimary,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = "Choose your fields of interest. Selecting 'Not sure yet' clears other interests.",
            fontSize = 13.sp,
            color = UciTextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            subjects.forEach { subj ->
                val isSelected = selected.contains(subj)
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(subj) }
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) UciSecondary else UciBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .testTag("onboarding_subject_card_${subj.lowercase().replace(" ", "_")}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) UciSecondary.copy(alpha = 0.05f) else Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when (subj) {
                                    "Business" -> Icons.Default.BusinessCenter
                                    "IT" -> Icons.Default.Computer
                                    "Engineering" -> Icons.Default.Build
                                    "Nursing" -> Icons.Default.LocalHospital
                                    "Hospitality" -> Icons.Default.Bed
                                    "Agriculture" -> Icons.Default.Agriculture
                                    "Not sure yet" -> Icons.Default.HelpCenter
                                    else -> Icons.Default.Category
                                },
                                contentDescription = null,
                                tint = if (isSelected) UciSecondary else UciTextSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = subj,
                                fontSize = 16.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) UciPrimary else UciTextMain
                            )
                        }
                        
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { onToggle(subj) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = UciSecondary,
                                uncheckedColor = UciBorder
                            )
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onContinue,
            enabled = selected.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("onboarding_subjects_continue"),
            colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Complete Choices", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Default.Check, contentDescription = null)
        }
    }
}

@Composable
fun OnboardingStepAccountChoice(
    showEmailInputs: Boolean,
    onToggleEmail: () -> Unit,
    inlineEmail: String,
    onEmailChange: (String) -> Unit,
    inlinePassword: String,
    onPasswordChange: (String) -> Unit,
    inlineIsSignUp: Boolean,
    onToggleSignUp: () -> Unit,
    inlineErrorMsg: String?,
    isInlineLoading: Boolean,
    onContinueWithGoogle: () -> Unit,
    onContinueWithEmail: () -> Unit,
    onMaybeLater: () -> Unit,
    onBackToSteps: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Save your progress",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = UciPrimary,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = "Secure your matched destinations and start checking your eligibility factors with your unified admissions profile.",
            fontSize = 13.sp,
            color = UciTextSecondary,
            lineHeight = 20.sp,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        if (inlineErrorMsg != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = inlineErrorMsg,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        
        // Google Sign-In Primary Button
        Button(
            onClick = onContinueWithGoogle,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("google_login_button"),
            colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text("Continue with Google", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Email Sign-In Option
        OutlinedButton(
            onClick = onToggleEmail,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("onboarding_email_auth_button"),
            border = BorderStroke(1.dp, UciBorder),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = UciPrimary)
        ) {
            Icon(
                imageVector = Icons.Default.MailOutline,
                contentDescription = null,
                tint = UciTextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = if (showEmailInputs) "Collapse Email Setup" else "Continue with Email",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        
        // Accordion for inline Email Setup
        AnimatedVisibility(visible = showEmailInputs) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .border(1.dp, UciBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (inlineIsSignUp) "Create Scholar Credentials" else "Admissions Desk Sign In",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = UciPrimary
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    OutlinedTextField(
                        value = inlineEmail,
                        onValueChange = onEmailChange,
                        label = { Text("Email Address") },
                        placeholder = { Text("your.name@student.com") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                    
                    OutlinedTextField(
                        value = inlinePassword,
                        onValueChange = onPasswordChange,
                        label = { Text("Enter Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    
                    Button(
                        onClick = onContinueWithEmail,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isInlineLoading
                    ) {
                        if (isInlineLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                        } else {
                            Text(
                                text = if (inlineIsSignUp) "Sign Up & Save Profile" else "Sign In & Load Profile",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = if (inlineIsSignUp) "Already have an account? Log in" else "Need an account? Sign up",
                        fontSize = 11.sp,
                        color = UciSecondary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleSignUp() }
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = UciBorder)
            Text(
                text = "OR EXPLORE FIRST",
                modifier = Modifier.padding(horizontal = 16.dp),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = UciTextSecondary
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = UciBorder)
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Maybe Later (Guest Mode) Button
        OutlinedButton(
            onClick = onMaybeLater,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("byepass_login_button"),
            border = BorderStroke(1.dp, UciBorder),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = UciTextSecondary)
        ) {
            Text("Maybe later", fontSize = 14.sp, fontWeight = FontWeight.Normal)
        }
        
        Spacer(modifier = Modifier.height(40.dp))
        
        // Back navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onBackToSteps() }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = UciTextSecondary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Back to Subject Interest", fontSize = 13.sp, color = UciTextSecondary, fontWeight = FontWeight.Medium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onNavigateBack: () -> Unit,
    onAuthSuccess: () -> Unit,
    repository: UciRepository
) {
    var email by remember { mutableStateFlowOf("") }
    var password by remember { mutableStateFlowOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    
    val isLoading by repository.isLoading.collectAsState()
    val errorMsg by repository.error.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UciBackground)
            .testTag("login_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("login_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Go Back",
                        tint = UciPrimary
                    )
                }
                Text(
                    text = "Sign In",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = UciPrimary
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            UciLogoTile(
                modifier = Modifier.padding(bottom = 16.dp),
                size = 80.dp
            )
            
            Text(
                text = "Access Your Admissions Desk",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = UciPrimary,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = "Enter email and password to begin matching",
                fontSize = 13.sp,
                color = UciTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            // Test visual-access credentials card (Mandatory founder visibility)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .border(1.dp, UciAccent.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = UciAccent.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = UciAccent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Admin Visual Test Account:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciPrimary
                        )
                        Text(
                            text = "Email: munimm247@gmail.com\nPassword: 0",
                            fontSize = 12.sp,
                            color = UciTextSecondary,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            if (errorMsg != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = errorMsg ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // Input Fields
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                placeholder = { Text("example@gmail.com") },
                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("login_email_input"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = UciSecondary,
                    unfocusedBorderColor = UciBorder
                )
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(
                            imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (isPasswordVisible) "Hide Password" else "Show Password"
                        )
                    }
                },
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .testTag("login_password_input"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = UciSecondary,
                    unfocusedBorderColor = UciBorder
                )
            )

            Button(
                onClick = {
                    focusManager.clearFocus()
                    if (email.isBlank()) {
                        return@Button
                    }
                    coroutineScope.launch {
                        val success = repository.login(email, password)
                        if (success) {
                            onAuthSuccess()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("login_submit_button"),
                colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                shape = RoundedCornerShape(16.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Verify & Continue", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            // Social Auth option
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = UciBorder)
                Text(
                    text = "OR CONTINUES WITH",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = UciTextSecondary
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = UciBorder)
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = {
                    // Simulate Google Sign-In with test accounts
                    coroutineScope.launch {
                        val success = repository.login("munimm247@gmail.com", "0")
                        if (success) {
                            onAuthSuccess()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("google_login_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = UciPrimary),
                border = BorderStroke(1.dp, UciBorder)
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = UciSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text("Continue with Google", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(40.dp))
            
            Text(
                text = "Universal Collegiate Index System — Bangladesh Edition\nBuild 2026.1.1",
                textAlign = TextAlign.Center,
                fontSize = 11.sp,
                color = UciTextSecondary,
                lineHeight = 16.sp
            )
        }
    }
}

// Helper to keep stateFlow readable
private fun mutableStateFlowOf(value: String): MutableState<String> {
    return mutableStateOf(value)
}
