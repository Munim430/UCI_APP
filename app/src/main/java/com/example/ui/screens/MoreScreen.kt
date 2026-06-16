package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UciNotification
import com.example.data.UciRepository
import com.example.data.UserProfile
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(
    repository: UciRepository,
    onNavigateToSetupGrant: () -> Unit,
    onLogout: () -> Unit
) {
    val profile by repository.userProfile.collectAsState()
    val notifications by repository.notifications.collectAsState()

    // Screen sub-navigation state
    // "menu" -> Main menu, "profile" -> Profile editor, "pricing" -> Commercial plan matching details, "notifications" -> Notifications subscreen, "trust_center" -> Trust center info screen
    var subScreen by remember { mutableStateOf("menu") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UciBackground)
            .testTag("more_screen")
    ) {
        when (subScreen) {
            "menu" -> MoreMainMenu(
                repository = repository,
                profile = profile,
                unreadNotificationCount = notifications.count { !it.isRead },
                onNavigateToProfile = { subScreen = "profile" },
                onNavigateToPricing = { subScreen = "pricing" },
                onNavigateToNotifications = { 
                    subScreen = "notifications"
                    repository.markAllNotificationsRead()
                },
                onNavigateToTrustCenter = { subScreen = "trust_center" },
                onNavigateToSetupGrant = onNavigateToSetupGrant,
                onLogout = onLogout
            )
            "profile" -> ProfileEditorSubScreen(
                profile = profile,
                onBack = { subScreen = "menu" },
                onSave = { updated ->
                    repository.updateProfile(updated)
                    subScreen = "menu"
                }
            )
            "pricing" -> CommercialPricingSubScreen(
                onBack = { subScreen = "menu" }
            )
            "notifications" -> NotificationsSubScreen(
                notifications = notifications,
                onBack = { subScreen = "menu" }
            )
            "trust_center" -> TrustCenterSubScreen(
                onBack = { subScreen = "menu" }
            )
        }
    }
}

// ==========================================
// 1. MORE MAIN MENU VIEW
// ==========================================

@Composable
fun MoreMainMenu(
    repository: UciRepository,
    profile: UserProfile,
    unreadNotificationCount: Int,
    onNavigateToProfile: () -> Unit,
    onNavigateToPricing: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToTrustCenter: () -> Unit,
    onNavigateToSetupGrant: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        
        // Header Banner with Profile Detail in Clean Minimalism style
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(UciBackground)
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(UciSecondary.copy(alpha = 0.15f))
                        .border(2.dp, Color.White, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (profile.fullName.isNotBlank()) profile.fullName.take(1).uppercase() else "S",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = UciSecondary
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = if (profile.fullName.isNotBlank()) profile.fullName else "Scholar",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = UciPrimary
                    )
                    Text(
                        text = profile.email,
                        fontSize = 12.sp,
                        color = UciTextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(UciSecondary.copy(alpha = 0.1f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Completion Score: ${profile.getCompletionPercentage()}%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main grid options styled as Figma task tiles
        Text(
            text = "Academic Settings & Actions",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = UciTextSecondary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
        )

        MenuListRowItem(
            icon = Icons.Default.Person,
            color = UciSecondary,
            title = "Personal Admission Profile",
            subtitle = "Modify academic score cards, passport, and budget settings",
            onClick = onNavigateToProfile,
            tag = "btn_nav_profile"
        )

        MenuListRowItem(
            icon = Icons.Default.Wallet,
            color = UciAccent,
            title = "Official Admissions Pricing",
            subtitle = "Check partner matching index and premium consultancy plans",
            onClick = onNavigateToPricing,
            tag = "btn_nav_pricing"
        )

        MenuListRowItem(
            icon = Icons.Default.Notifications,
            color = UciSecondary,
            title = "Official App Notifications",
            subtitle = "In-app updates regarding document checking",
            badgeCount = unreadNotificationCount,
            onClick = onNavigateToNotifications,
            tag = "btn_nav_notifications"
        )

        MenuListRowItem(
            icon = Icons.Default.CardGiftcard,
            color = UciTertiary,
            title = "Explore Study Setup Grant",
            subtitle = "Conditional student finance estimations",
            onClick = onNavigateToSetupGrant,
            tag = "btn_nav_setup_grant"
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "App & Push Notifications",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = UciTextSecondary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
        )

        val notificationsEnabled by repository.notificationsEnabled.collectAsState()

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 6.dp)
                .border(1.dp, UciBorder, RoundedCornerShape(20.dp))
                .testTag("notifications_preference_card"),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(UciSecondary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        val iconRes = if (notificationsEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff
                        Icon(
                            imageVector = iconRes,
                            contentDescription = null,
                            tint = UciSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Push Notifications",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciPrimary
                        )
                        Text(
                            text = "Receive instant alerts on document validation & status updates",
                            fontSize = 11.sp,
                            color = UciTextSecondary,
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = { repository.setNotificationsEnabled(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = UciSecondary,
                        uncheckedThumbColor = Color.LightGray,
                        uncheckedTrackColor = UciBorder
                    ),
                    modifier = Modifier.testTag("push_notifications_switch")
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "UCI Security & Trust Center",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = UciTextSecondary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
        )

        MenuListRowItem(
            icon = Icons.Default.Shield,
            color = UciTertiary,
            title = "Admissions Trust Center",
            subtitle = "See how UCI verifies universities, audits documents, and secures privacy",
            onClick = onNavigateToTrustCenter,
            tag = "btn_nav_trust_center"
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Your Assigned Senior Counselor",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = UciTextSecondary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
        )

        // Human Counselor Accountability Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 6.dp)
                .border(1.dp, UciBorder, RoundedCornerShape(20.dp))
                .testTag("counselor_accountability_card"),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Profile Photo Initial Circle Placeholder
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(UciSecondary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("MR", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = UciSecondary)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mohammad Rahman",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciPrimary
                        )
                        Text(
                            text = "Senior Admissions Officer • Dhaka Desk",
                            fontSize = 11.sp,
                            color = UciTextSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(UciTertiary.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Assigned",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciTertiary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(14.dp))
                
                HorizontalDivider(color = UciBorder, thickness = 1.dp)
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = UciTextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Working Hours: Sat - Thu, 10:00 AM - 6:00 PM (GMT+6)",
                        fontSize = 11.sp,
                        color = UciTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = null,
                        tint = UciTextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ticket Ref ID: UCI-DHK-48290-ADM",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = UciSecondary
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { /* call action launcher */ },
                        modifier = Modifier.weight(1f).height(40.dp).testTag("btn_counselor_call"),
                        colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Voice Call", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                    
                    Button(
                        onClick = { /* WhatsApp chat action */ },
                        modifier = Modifier.weight(1f).height(40.dp).testTag("btn_counselor_whatsapp"),
                        colors = ButtonDefaults.buttonColors(containerColor = UciTertiary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp Chat", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        MenuListRowItem(
            icon = Icons.Default.Lock,
            color = Color.LightGray,
            title = "Privacy and Security Policy",
            subtitle = "Symmetric data credentials vault terms",
            onClick = { },
            tag = "btn_privacy"
        )

        Spacer(modifier = Modifier.height(24.dp))

        var showLogoutConfirm by remember { mutableStateOf(false) }

        if (showLogoutConfirm) {
            AlertDialog(
                onDismissRequest = { showLogoutConfirm = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Logout Session", fontWeight = FontWeight.Bold, color = UciPrimary)
                    }
                },
                text = {
                    Text("Are you sure you want to log out of your UCI scholar advisor session? This will safely pack your encrypted data vault.", color = UciPrimary)
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showLogoutConfirm = false
                            onLogout()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Logout", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutConfirm = false }) {
                        Text("Cancel", color = UciTextSecondary)
                    }
                },
                containerColor = Color.White
            )
        }

        Button(
            onClick = { showLogoutConfirm = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(50.dp)
                .testTag("btn_logout_action"),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = MaterialTheme.colorScheme.error),
            border = BorderStroke(1.dp, UciBorder),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.ExitToApp, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Logout Session", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun MenuListRowItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    title: String,
    subtitle: String,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        }
        
        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
            Text(subtitle, fontSize = 11.sp, color = UciTextSecondary, lineHeight = 14.sp, modifier = Modifier.padding(top = 2.dp))
        }

        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error),
                contentAlignment = Alignment.Center
            ) {
                Text(badgeCount.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = UciBorder, modifier = Modifier.size(20.dp))
    }
}

// ==========================================
// 2. GUIDED PROFILE FLOW EDITOR VIEW
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditorSubScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var fullName by remember { mutableStateOf(profile.fullName) }
    var phone by remember { mutableStateOf(profile.phone) }
    var address by remember { mutableStateOf(profile.address) }
    var dob by remember { mutableStateOf(profile.dob) }
    var edLevel by remember { mutableStateOf(profile.educationLevel) }
    var gpaText by remember { mutableStateOf(profile.gpa.toString()) }
    var gpaScaleText by remember { mutableStateOf(profile.gpaScale.toString()) }
    var country by remember { mutableStateOf(profile.intendedCountry) }
    var intake by remember { mutableStateOf(profile.intendedIntake) }
    var preferredSubject by remember { mutableStateOf(profile.preferredSubject) }
    var budget by remember { mutableStateOf(profile.budget) }
    var ieltsText by remember { mutableStateOf(profile.ieltsScore.toString()) }
    var topikText by remember { mutableStateOf(profile.topikLevel.toString()) }
    var passportStatus by remember { mutableStateOf(profile.passportStatus) }

    val countryOptions = listOf("Malaysia", "South Korea", "United Kingdom", "Germany")
    val intakeOptions = listOf("September 2026", "October 2026", "March 2027")
    val passportDropdown = listOf("No Passport", "In Process", "Ready")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study Profile Details", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("profile_editor_back_btn")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = UciPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(UciBackground)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            
            Text(
                text = "Academic & Personal Profile Dossier",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = UciPrimary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Text(
                text = "These fields calculate matching scores. Double check spelling against passport files.",
                fontSize = 11.sp,
                color = UciTextSecondary,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Fields inputs
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("field_full_name"),
                singleLine = true
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("field_phone"),
                singleLine = true
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Mailing Address") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = dob,
                onValueChange = { dob = it },
                label = { Text("Date of Birth (YYYY-MM-DD)") },
                placeholder = { Text("e.g. 2005-08-15") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                singleLine = true
            )

            // Education level
            OutlinedTextField(
                value = edLevel,
                onValueChange = { edLevel = it },
                label = { Text("Highest Certificate (HSC, SSC, Honors)") },
                placeholder = { Text("e.g. HSC (Higher Secondary)") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                singleLine = true
            )

            // Grading score cards
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                OutlinedTextField(
                    value = gpaText,
                    onValueChange = { gpaText = it },
                    label = { Text("GPA/CGPA") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = gpaScaleText,
                    onValueChange = { gpaScaleText = it },
                    label = { Text("Scale (e.g., 5.0 or 4.0)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                    singleLine = true
                )
            }

            // Submissions settings
            OutlinedTextField(
                value = country,
                onValueChange = { country = it },
                label = { Text("Intended Country") },
                placeholder = { Text("Malaysia, South Korea, UK, Germany") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = intake,
                onValueChange = { intake = it },
                label = { Text("Preferred Intake") },
                placeholder = { Text("September 2026") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = preferredSubject,
                onValueChange = { preferredSubject = it },
                label = { Text("Preferred Course Area") },
                placeholder = { Text("Computer Science, Business Administration") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = budget,
                onValueChange = { budget = it },
                label = { Text("Yearly Tuition Budget Constraint") },
                placeholder = { Text("e.g. ৳6 Lakhs / Year") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                singleLine = true
            )

            // Test scores
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                OutlinedTextField(
                    value = ieltsText,
                    onValueChange = { ieltsText = it },
                    label = { Text("IELTS Academic") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = topikText,
                    onValueChange = { topikText = it },
                    label = { Text("TOPIK Level") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = passportStatus,
                onValueChange = { passportStatus = it },
                label = { Text("Passport Status") },
                placeholder = { Text("Ready / In Process / No Passport") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                singleLine = true
            )

            Button(
                onClick = {
                    val gpaVal = gpaText.toDoubleOrNull() ?: 0.0
                    val scaleVal = gpaScaleText.toDoubleOrNull() ?: 4.0
                    val ieltsVal = ieltsText.toDoubleOrNull() ?: 0.0
                    val topikVal = topikText.toIntOrNull() ?: 0

                    val updated = UserProfile(
                        email = profile.email,
                        fullName = fullName,
                        phone = phone,
                        address = address,
                        dob = dob,
                        educationLevel = edLevel,
                        gpa = gpaVal,
                        gpaScale = scaleVal,
                        intendedCountry = country,
                        intendedIntake = intake,
                        preferredSubject = preferredSubject,
                        budget = budget,
                        ieltsScore = ieltsVal,
                        topikLevel = topikVal,
                        passportStatus = passportStatus
                    )
                    onSave(updated)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("profile_save_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Profile Credentials", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// ==========================================
// 3. COMMERCIAL PRICING MATCH PANEL
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommercialPricingSubScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("University Pricing Catalog", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("pricing_back_btn")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = UciPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(UciBackground)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            
            Text(
                text = "Universal Collegiate Index Fees",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = UciPrimary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            
            Text(
                text = "We maintain an authorized pricing structure for Bangladeshi students with absolute transparency.",
                fontSize = 11.sp,
                color = UciTextSecondary,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Pricing Plans cards representing the pricing structure
            PricingPlanCard(
                title = "Free Partner Matching",
                price = "৳0 Free",
                desc = "We apply matching procedures for pre-verified partner colleges in Korea, Germany, and Malaysia entirely free, funded by university commissions.",
                isTopOption = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            PricingPlanCard(
                title = "Full Assessment Protocol",
                price = "৳2,000",
                desc = "Includes meticulous checks, academic conversions, credential indexing, and customized portfolio files ready for counselor reviews."
            )

            Spacer(modifier = Modifier.height(12.dp))

            PricingPlanCard(
                title = "Application Processing Only",
                price = "৳8,000",
                desc = "Dossier formatting, application dispatching, system setups, and dispatch checks for non-partner universities globally."
            )

            Spacer(modifier = Modifier.height(12.dp))

            PricingPlanCard(
                title = "Full VIP Counseling Service",
                price = "৳50,000",
                desc = "End-to-end support including essay guides, visa counseling, bank support documents indexing, travel bookings, and support grant filing."
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Mandatory comprehensive disclaimers cards
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, UciBorder, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Exclusions & Disclosures",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = UciPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• UCI counseling fees strictly exclude external university application fees, national student visa charges, medical clearances, notarisation translation, travel, and boarding.\n" +
                               "• University admission approvals are subject to official registrar assessments and are NEVER guaranteed.\n" +
                               "• Embassies hold absolute jurisdiction over student visa approvals. UCI makes no success guarantees.\n" +
                               "• Study Setup Grants are conditional on qualifying university arrival milestones.",
                        fontSize = 11.sp,
                        color = UciTextSecondary,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun PricingPlanCard(title: String, price: String, desc: String, isTopOption: Boolean = false) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isTopOption) 2.dp else 1.dp,
                color = if (isTopOption) UciSecondary else UciBorder,
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isTopOption) UciSecondary.copy(alpha = 0.02f) else Color.White
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                Text(price, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = UciSecondary)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(desc, fontSize = 11.sp, color = UciTextSecondary, lineHeight = 15.sp)
        }
    }
}

// ==========================================
// 4. NOTIFICATIONS SUB-SCREEN VIEW
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSubScreen(
    notifications: List<UciNotification>,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Activity Log Notifications", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = UciPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(UciBackground)
        ) {
            if (notifications.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = UciBorder, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No Notifications", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = UciTextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notifications) { noti ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, UciBorder, RoundedCornerShape(10.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(noti.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                                    Text(noti.timestamp, fontSize = 9.sp, color = UciTextSecondary)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(noti.message, fontSize = 11.sp, color = UciTextSecondary, lineHeight = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. OFFICIAL ADMISSIONS TRUST CENTER VIEW
// ==========================================

@Composable
fun TrustCenterSubScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UciBackground)
            .statusBarsPadding()
    ) {
        // High-polish header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, UciBorder, CircleShape)
                    .testTag("btn_back_trust_center")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = UciPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "UCI Trust Center",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = UciPrimary
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = "Building Academic Integrity & Student Security",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = UciSecondary,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Section 1: University Verification
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, UciBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = UciTertiary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Government-Verified Partners", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "UCI represents ONLY government-approved higher education partners in Malaysia, South Korea, UK, and Germany. We run periodic validations against the official Ministry of Education list in each nation.",
                        fontSize = 11.sp,
                        color = UciTextSecondary,
                        lineHeight = 16.sp
                    )
                }
            }

            // Section 2: Rigorous Document Review
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, UciBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = UciSecondary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("3-Phase Secure Document Review", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Phase 1: Local on-device ML Kit Quality Filters analyze image blur and rotation immediately.\n" +
                               "• Phase 2: Dynamic OCR Classifiers extract identity metadata and credentials values safely.\n" +
                               "• Phase 3: Official UCI Registrar and Bangladesh desk officers audit seals, apostilles, and family certificates prior to university transmission.",
                        fontSize = 11.sp,
                        color = UciTextSecondary,
                        lineHeight = 16.sp
                    )
                }
            }

            // Section 3: Safe Guarantees & Clarifications
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, UciBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = UciAccent, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sovereign Admission Guarantees", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• What UCI Guarantees: Direct academic routing, verified university fees schedules, strict GDPR data storage, and prompt 9-stage tracking status transparency.\n" +
                               "• What UCI Cannot Guarantee: Final registrar admission decisions or sovereign embassy visa yields. Ultimate authority remains with target institutions and immigration departments.",
                        fontSize = 11.sp,
                        color = UciTextSecondary,
                        lineHeight = 16.sp
                    )
                }
            }

            // Section 4: Contact and Support Channels
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                border = BorderStroke(1.dp, UciBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Academic Assurance Support Desk", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Hotlines: +880 1712-345678 (Dhaka Office Desk, Sat - Thu)", fontSize = 11.sp, color = UciTextSecondary)
                    Text("• Core Email: trust@uci-admissions.org", fontSize = 11.sp, color = UciTextSecondary)
                    Text("• Location: UCI Trust & Compliance Council, Level 5, Dhaka, Bangladesh", fontSize = 11.sp, color = UciTextSecondary)
                }
            }
        }
    }
}
