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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UciRepository
import com.example.data.UserProfile
import com.example.ui.components.UciLogoFull
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingWizardScreen(
    repository: UciRepository,
    onComplete: () -> Unit,
    onExit: () -> Unit
) {
    val initialProfile by repository.userProfile.collectAsState()
    
    // Page index: 0 = Initial Welcome Screen, 1 = Bio Info, 2 = Academic Profile, 3 = Admissions Goals
    var currentPage by remember { mutableStateOf(0) }
    
    // Form States
    var fullName by remember { mutableStateOf(initialProfile.fullName) }
    var phone by remember { mutableStateOf(initialProfile.phone) }
    var address by remember { mutableStateOf(initialProfile.address) }
    var dob by remember { mutableStateOf(initialProfile.dob) }
    var educationLevel by remember { mutableStateOf(initialProfile.educationLevel) }
    
    var gpaStr by remember { mutableStateOf(if (initialProfile.gpa > 0) initialProfile.gpa.toString() else "") }
    var gpaScaleStr by remember { mutableStateOf(initialProfile.gpaScale.toString()) }
    var ieltsStr by remember { mutableStateOf(if (initialProfile.ieltsScore > 0) initialProfile.ieltsScore.toString() else "") }
    var topikStr by remember { mutableStateOf(if (initialProfile.topikLevel > 0) initialProfile.topikLevel.toString() else "") }
    
    var intendedCountry by remember { mutableStateOf(initialProfile.intendedCountry) }
    var intendedIntake by remember { mutableStateOf(initialProfile.intendedIntake) }
    var preferredSubject by remember { mutableStateOf(initialProfile.preferredSubject) }
    var budget by remember { mutableStateOf(initialProfile.budget) }
    var passportStatus by remember { mutableStateOf(initialProfile.passportStatus) }

    // Live completion tracker
    val currentCompletionPercentage = remember(
        fullName, phone, address, dob, educationLevel, gpaStr,
        intendedCountry, intendedIntake, preferredSubject, budget, passportStatus
    ) {
        var filled = 0
        var total = 0
        fun check(field: String) {
            total++
            if (field.isNotBlank() && field != "0.0" && field != "0" && field != "No Passport") filled++
        }
        
        check(fullName)
        check(phone)
        check(address)
        check(dob)
        check(educationLevel)
        check(intendedCountry)
        check(intendedIntake)
        check(preferredSubject)
        check(budget)
        
        total++
        val gpaVal = gpaStr.toDoubleOrNull() ?: 0.0
        if (gpaVal > 0.0) filled++
        
        total++
        if (passportStatus != "No Passport" && passportStatus.isNotBlank()) filled++
        
        if (total == 0) 0 else (filled * 100) / total
    }

    // Direct Sync Save Actions
    val saveAction = {
        val updated = initialProfile.copy(
            fullName = fullName,
            phone = phone,
            address = address,
            dob = dob,
            educationLevel = educationLevel,
            gpa = gpaStr.toDoubleOrNull() ?: 0.0,
            gpaScale = gpaScaleStr.toDoubleOrNull() ?: 4.0,
            ieltsScore = ieltsStr.toDoubleOrNull() ?: 0.0,
            topikLevel = topikStr.toIntOrNull() ?: 0,
            intendedCountry = intendedCountry,
            intendedIntake = intendedIntake,
            preferredSubject = preferredSubject,
            budget = budget,
            passportStatus = passportStatus
        )
        repository.updateProfile(updated)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UciBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("onboarding_wizard_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // Header Bar showing live metrics
            if (currentPage > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Scholar Setup Wizard",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciPrimary
                        )
                        Text(
                            text = "Step $currentPage of 3: " + when(currentPage) {
                                1 -> "Identity"
                                2 -> "Credentials"
                                else -> "Goals"
                            },
                            fontSize = 12.sp,
                            color = UciTextSecondary
                        )
                    }
                    
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "$currentCompletionPercentage% Filled",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = UciSecondary
                        )
                        Box(
                            modifier = Modifier
                                .width(90.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(UciBorder)
                                .padding(top = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(currentCompletionPercentage / 100f)
                                    .background(UciSecondary, RoundedCornerShape(3.dp))
                            )
                        }
                    }
                }
                
                LinearProgressIndicator(
                    progress = { currentPage / 3f },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = UciSecondary,
                    trackColor = UciBorder
                )
            }
            
            // Content Screen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                AnimatedContent(
                    targetState = currentPage,
                    transitionSpec = {
                        if (targetState > initialState) {
                            slideInHorizontally { width -> width } + fadeIn() togetherWith
                                    slideOutHorizontally { width -> -width } + fadeOut()
                        } else {
                            slideInHorizontally { width -> -width } + fadeIn() togetherWith
                                    slideOutHorizontally { width -> width } + fadeOut()
                        }
                    }
                ) { page ->
                    when (page) {
                        0 -> OnboardingWelcomeView(
                            onStart = { currentPage = 1 }
                        )
                        1 -> OnboardingStepIdentity(
                            fullName = fullName,
                            onFullNameChange = { fullName = it },
                            phone = phone,
                            onPhoneChange = { phone = it },
                            email = initialProfile.email,
                            address = address,
                            onAddressChange = { address = it },
                            dob = dob,
                            onDobChange = { dob = it }
                        )
                        2 -> OnboardingStepCredentials(
                            educationLevel = educationLevel,
                            onEducationLevelChange = { educationLevel = it },
                            gpaStr = gpaStr,
                            onGpaChange = { gpaStr = it },
                            gpaScaleStr = gpaScaleStr,
                            onGpaScaleChange = { gpaScaleStr = it },
                            ieltsStr = ieltsStr,
                            onIeltsChange = { ieltsStr = it },
                            topikStr = topikStr,
                            onTopikChange = { topikStr = it }
                        )
                        3 -> OnboardingStepGoals(
                            intendedCountry = intendedCountry,
                            onCountryChange = { intendedCountry = it },
                            intendedIntake = intendedIntake,
                            onIntakeChange = { intendedIntake = it },
                            preferredSubject = preferredSubject,
                            onSubjectChange = { preferredSubject = it },
                            budget = budget,
                            onBudgetChange = { budget = it },
                            passportStatus = passportStatus,
                            onPassportChange = { passportStatus = it }
                        )
                    }
                }
            }
            
            // Bottom Action Controls
            if (currentPage > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentPage == 1) {
                        // Save & Exit for partial save capability
                        OutlinedButton(
                            onClick = {
                                saveAction()
                                onExit()
                            },
                            border = BorderStroke(1.dp, UciBorder),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save & Exit", fontSize = 13.sp, color = UciTextSecondary)
                        }
                    } else {
                        // Back navigation
                        OutlinedButton(
                            onClick = { currentPage-- },
                            border = BorderStroke(1.dp, UciBorder),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Back", fontSize = 13.sp, color = UciPrimary)
                        }
                    }
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (currentPage < 3) {
                            Button(
                                onClick = {
                                    saveAction() // Partial save on every step
                                    currentPage++
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Next Step", fontSize = 13.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        } else {
                            Button(
                                onClick = {
                                    saveAction()
                                    onComplete()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Complete Enrollment", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingWelcomeView(onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(130.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(UciSecondary.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            UciLogoFull(
                logoSize = 100.dp,
                isDarkText = true
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "Welcome to Universal Collegiate Index",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = UciPrimary,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Let's build your unified admissions profile to match verified partner universities, check document eligibility, and consult with academic counselors.",
            fontSize = 13.sp,
            color = UciTextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        
        Spacer(modifier = Modifier.height(40.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, UciBorder),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Onboarding Guide",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = UciSecondary
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Badge, contentDescription = null, tint = UciPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("1. Confirm Identity Details", fontSize = 12.sp, color = UciTextSecondary)
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.School, contentDescription = null, tint = UciPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("2. Add GPAs & Language Scores", fontSize = 12.sp, color = UciTextSecondary)
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Explore, contentDescription = null, tint = UciPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("3. Choose Countries & Targets", fontSize = 12.sp, color = UciTextSecondary)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Button(
            onClick = onStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("start_wizard_button"),
            colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Launch Scholar Profile Setup", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Default.RocketLaunch, contentDescription = null)
        }
    }
}

@Composable
fun OnboardingStepIdentity(
    fullName: String,
    onFullNameChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    email: String,
    address: String,
    onAddressChange: (String) -> Unit,
    dob: String,
    onDobChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Personal Identity Detail",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = UciPrimary
        )
        Text(
            text = "Provide essential candidate information as presented in academic registries.",
            fontSize = 12.sp,
            color = UciTextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        OutlinedTextField(
            value = fullName,
            onValueChange = onFullNameChange,
            label = { Text("Candidate Full Name") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = UciSecondary) },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).testTag("onboarding_name_input"),
            shape = RoundedCornerShape(12.dp)
        )
        
        OutlinedTextField(
            value = phone,
            onValueChange = onPhoneChange,
            label = { Text("Contact Phone Number") },
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = UciSecondary) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp)
        )
        
        OutlinedTextField(
            value = email,
            onValueChange = {},
            label = { Text("Email (Locked)") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color.Gray) },
            enabled = false,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp)
        )
        
        OutlinedTextField(
            value = dob,
            onValueChange = onDobChange,
            label = { Text("Date of Birth (YYYY-MM-DD)") },
            leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = UciSecondary) },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp)
        )
        
        OutlinedTextField(
            value = address,
            onValueChange = onAddressChange,
            label = { Text("Mailing Address") },
            leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, tint = UciSecondary) },
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
fun OnboardingStepCredentials(
    educationLevel: String,
    onEducationLevelChange: (String) -> Unit,
    gpaStr: String,
    onGpaChange: (String) -> Unit,
    gpaScaleStr: String,
    onGpaScaleChange: (String) -> Unit,
    ieltsStr: String,
    onIeltsChange: (String) -> Unit,
    topikStr: String,
    onTopikChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Academic Score Cards",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = UciPrimary
        )
        Text(
            text = "Tell us about your highest qualification details and key exam records.",
            fontSize = 12.sp,
            color = UciTextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        Text("Current Education Level", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = UciPrimary, modifier = Modifier.padding(bottom = 8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val levels = listOf("HSC/A-Level", "Bachelor", "Master", "Diploma")
            levels.forEach { lvl ->
                val isSelected = educationLevel == lvl
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) UciSecondary.copy(alpha = 0.1f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (isSelected) UciSecondary else UciBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onEducationLevelChange(lvl) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(lvl, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSelected) UciSecondary else UciPrimary)
                }
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = gpaStr,
                onValueChange = onGpaChange,
                label = { Text("GPA/CGPA") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f).testTag("onboarding_gpa_input"),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = gpaScaleStr,
                onValueChange = onGpaScaleChange,
                label = { Text("Scale (e.g. 4.0/5.0)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = ieltsStr,
                onValueChange = onIeltsChange,
                label = { Text("IELTS (Optional)") },
                placeholder = { Text("e.g. 6.5") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = topikStr,
                onValueChange = onTopikChange,
                label = { Text("TOPIK level (Korean)") },
                placeholder = { Text("0 to 6") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            )
        }
        
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(UciAccent.copy(alpha = 0.08f))
                .padding(12.dp)
        ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = UciAccent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                "You can matching programs with Medium of Instruction (MOI) certificates if you don't have an IELTS score.",
                fontSize = 11.sp,
                color = UciTextSecondary,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun OnboardingStepGoals(
    intendedCountry: String,
    onCountryChange: (String) -> Unit,
    intendedIntake: String,
    onIntakeChange: (String) -> Unit,
    preferredSubject: String,
    onSubjectChange: (String) -> Unit,
    budget: String,
    onBudgetChange: (String) -> Unit,
    passportStatus: String,
    onPassportChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Admissions & Intake goals",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = UciPrimary
        )
        Text(
            text = "Select your matching interests to locate partner placement vacancies.",
            fontSize = 12.sp,
            color = UciTextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        Text("Target Intended Country", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = UciPrimary, modifier = Modifier.padding(bottom = 8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val countries = listOf("Malaysia", "South Korea", "Germany", "United Kingdom")
            countries.forEach { country ->
                val isSelected = intendedCountry == country
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) UciSecondary.copy(alpha = 0.1f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (isSelected) UciSecondary else UciBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onCountryChange(country) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (country == "United Kingdom") "UK" else country,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) UciSecondary else UciPrimary
                    )
                }
            }
        }

        OutlinedTextField(
            value = preferredSubject,
            onValueChange = onSubjectChange,
            label = { Text("Preferred Subject / Department") },
            placeholder = { Text("e.g. Computer Science, Business") },
            leadingIcon = { Icon(Icons.Default.MenuBook, contentDescription = null, tint = UciSecondary) },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = intendedIntake,
            onValueChange = onIntakeChange,
            label = { Text("Intended Intake (e.g. September 2026)") },
            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = UciSecondary) },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = budget,
            onValueChange = onBudgetChange,
            label = { Text("Estimated Yearly Budget") },
            placeholder = { Text("e.g. Below ৳8,00,000") },
            leadingIcon = { Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = UciSecondary) },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp)
        )

        Text("Passport Readiness Status", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = UciPrimary, modifier = Modifier.padding(bottom = 8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val statusOpts = listOf("No Passport", "In Process", "Ready")
            statusOpts.forEach { status ->
                val isSelected = passportStatus == status
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) UciSecondary.copy(alpha = 0.1f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (isSelected) UciSecondary else UciBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onPassportChange(status) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        status,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) UciSecondary else UciPrimary
                    )
                }
            }
        }
    }
}
