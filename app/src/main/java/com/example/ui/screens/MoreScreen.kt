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
import com.example.data.ChecklistItem
import androidx.compose.ui.text.style.TextDecoration
import com.example.ui.theme.*
import androidx.compose.ui.text.TextStyle
import kotlinx.coroutines.launch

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
                onNavigateToResources = { subScreen = "resources" },
                onNavigateToRoadmap = { subScreen = "roadmap" },
                onNavigateToAdminPayments = { subScreen = "admin_payments" },
                onNavigateToSetupGrant = onNavigateToSetupGrant,
                onNavigateToTasks = { subScreen = "tasks" },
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
                repository = repository,
                onBack = { subScreen = "menu" }
            )
            "notifications" -> NotificationsSubScreen(
                notifications = notifications,
                onBack = { subScreen = "menu" }
            )
            "trust_center" -> TrustCenterSubScreen(
                onBack = { subScreen = "menu" }
            )
            "resources" -> BangladeshiVisaScholarshipGuide(
                onBack = { subScreen = "menu" }
            )
            "roadmap" -> InteractiveAdmissionsRoadmap(
                repository = repository,
                onBack = { subScreen = "menu" }
            )
            "admin_payments" -> AdminPaymentsDashboard(
                repository = repository,
                onBack = { subScreen = "menu" }
            )
            "tasks" -> TaskChecklistManagerSubScreen(
                repository = repository,
                onBack = { subScreen = "menu" }
            )
        }
    }
}

// ==========================================
// 1. MORE MAIN MENU VIEW (REORGANIZED ADMISSIONS PANELS)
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
    onNavigateToResources: () -> Unit,
    onNavigateToRoadmap: () -> Unit,
    onNavigateToAdminPayments: () -> Unit,
    onNavigateToSetupGrant: () -> Unit,
    onNavigateToTasks: () -> Unit,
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
                .background(UciSurface)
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

        // SECTION A: ACCOUNT
        Text(
            text = "Account",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = UciTextSecondary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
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
            icon = Icons.Default.AssignmentTurnedIn,
            color = UciSecondary,
            title = "Task & Milestone Manager",
            subtitle = "Manage custom tasks, admissions checklist, and deadline reminders",
            onClick = onNavigateToTasks,
            tag = "btn_nav_tasks"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // SECTION B: APPLICATIONS AND PAYMENTS
        Text(
            text = "Applications and Payments",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = UciTextSecondary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
        )

        if (profile.email.equals("munimm247@gmail.com", ignoreCase = true)) {
            MenuListRowItem(
                icon = Icons.Default.SupervisorAccount,
                color = UciAccent,
                title = "Payment Verification Dashboard (Admin)",
                subtitle = "Approve, reject, or request correction with transaction details",
                onClick = onNavigateToAdminPayments,
                tag = "btn_nav_admin_payments"
            )
        }

        MenuListRowItem(
            icon = Icons.Default.Wallet,
            color = UciAccent,
            title = "Official Admissions Pricing & Packages",
            subtitle = "Check partner matching index and premium consultancy plans",
            onClick = onNavigateToPricing,
            tag = "btn_nav_pricing"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // SECTION C: HELP & ADVISORY
        Text(
            text = "Help & Advisory",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = UciTextSecondary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
        )

        MenuListRowItem(
            icon = Icons.Default.List,
            color = UciPrimary,
            title = "Interactive Admissions Roadmap",
            subtitle = "Track milestones for document checking, tests, & visa scheduling",
            onClick = onNavigateToRoadmap,
            tag = "btn_nav_interactive_roadmap"
        )

        MenuListRowItem(
            icon = Icons.Default.MenuBook,
            color = UciTertiary,
            title = "BD Visa & Scholarship Guide",
            subtitle = "Centralized student visa guidelines & dynamic BD scholarship links",
            onClick = onNavigateToResources,
            tag = "btn_nav_bd_resources"
        )

        MenuListRowItem(
            icon = Icons.Default.CardGiftcard,
            color = UciTertiary,
            title = "Explore Study Setup Grant",
            subtitle = "Conditional student finance estimations",
            onClick = onNavigateToSetupGrant,
            tag = "btn_nav_setup_grant"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Assigned Counselor Accountability Section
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
                        onClick = { /* Call action */ },
                        modifier = Modifier.weight(1f).height(40.dp).testTag("btn_counselor_call"),
                        colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Voice Call", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                    
                    Button(
                        onClick = { /* Whatsapp Action */ },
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

        Spacer(modifier = Modifier.height(16.dp))

        // SECTION D: TRUST AND LEGAL
        Text(
            text = "Trust and Legal",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = UciTextSecondary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
        )

        MenuListRowItem(
            icon = Icons.Default.Shield,
            color = UciTertiary,
            title = "Admissions Trust Center",
            subtitle = "See how UCI verifies universities, audits documents, and secures privacy",
            onClick = onNavigateToTrustCenter,
            tag = "btn_nav_trust_center"
        )

        MenuListRowItem(
            icon = Icons.Default.Lock,
            color = Color.LightGray,
            title = "Privacy and Security Policy",
            subtitle = "Symmetric data credentials vault terms",
            onClick = { },
            tag = "btn_privacy"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // SECTION E: APP DETAILS
        Text(
            text = "App Information",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = UciTextSecondary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 6.dp)
                .border(1.dp, UciBorder, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "App Version: 1.0.2 (Production)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = UciPrimary
                )
                Text(
                    text = "Secure local sandbox compliance engine active.",
                    fontSize = 11.sp,
                    color = UciTextSecondary
                )
            }
        }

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
fun CommercialPricingSubScreen(repository: UciRepository, onBack: () -> Unit) {
    val coroutineScope = rememberCoroutineScope()
    val payments by repository.paymentSubmissions.collectAsState()
    
    var selectedPackageId by remember { mutableStateOf("assessment") } // "assessment", "processing", "vip"
    var paymentMethod by remember { mutableStateOf("bKash") } // "bKash", "Nagad"
    var senderPhone by remember { mutableStateOf("") }
    var txId by remember { mutableStateOf("") }
    var screenshotPath by remember { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }

    val packageAmountMap = mapOf(
        "assessment" to "2000",
        "processing" to "8000",
        "vip" to "50000"
    )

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

            // ================== STUDENT PAYMENTS REGISTRY ==================
            if (payments.isNotEmpty()) {
                Text(
                    text = "My Submitted Payments Status",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = UciPrimary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                payments.forEach { sub ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, UciBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Pkg: ${sub.package_id.uppercase()}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UciPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            when (sub.status) {
                                                "Pending verification" -> UciAccent.copy(alpha = 0.12f)
                                                "Approved" -> Color(0xFFDCFCE7)
                                                "Rejected" -> Color(0xFFFEE2E2)
                                                else -> Color(0xFFFEF9C3)
                                            }
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = sub.status,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (sub.status) {
                                            "Pending verification" -> UciAccent
                                            "Approved" -> Color(0xFF15803D)
                                            "Rejected" -> Color(0xFFB91C1C)
                                            else -> Color(0xFF854D0E)
                                        }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Amount: ${sub.amount} BDT via ${sub.payment_method}", fontSize = 11.sp, color = UciTextSecondary)
                            Text("TxID: ${sub.transaction_id} | Phone: ${sub.sender_phone}", fontSize = 11.sp, color = UciTextSecondary)
                            if (sub.admin_note.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "UCI Note: ${sub.admin_note}",
                                    fontSize = 11.sp,
                                    color = UciAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Button to toggle payment submit form
            if (!showForm) {
                Button(
                    onClick = { showForm = true },
                    colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_show_payment_form"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Submit Mobile Payment Verification Proof", color = Color.White, fontWeight = FontWeight.Bold)
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, UciBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "bKash / Nagad Manual Submission",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Please Send Money to UCI Merchant/Personal Wallet: 01700-000000, and copy fill the details below:",
                            fontSize = 10.sp,
                            color = UciTextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Package Dropdown/Selector
                        Text("1. Select Purchased Service:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("assessment" to "৳2K", "processing" to "৳8K", "vip" to "৳50K").forEach { (pkgId, priceText) ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selectedPackageId == pkgId) UciPrimary else Color(0xFFF1F5F9))
                                        .clickable { selectedPackageId = pkgId }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${pkgId.uppercase()} ($priceText)",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedPackageId == pkgId) Color.White else UciTextSecondary
                                    )
                                }
                            }
                        }

                        // Gateway
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("2. Payment Gateway Mode:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("bKash", "Nagad").forEach { gateway ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (paymentMethod == gateway) UciSecondary else Color(0xFFF1F5F9))
                                        .clickable { paymentMethod = gateway }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = gateway,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (paymentMethod == gateway) Color.White else UciTextSecondary
                                    )
                                }
                            }
                        }

                        // Sender phone number
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = senderPhone,
                            onValueChange = { senderPhone = it },
                            label = { Text("Sender Mobile (e.g., 017xxxxxxxx)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("txt_payment_sender_phone"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = UciSecondary,
                                focusedLabelColor = UciSecondary
                            ),
                            textStyle = TextStyle(fontSize = 12.sp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                        )

                        // TxID
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = txId,
                            onValueChange = { txId = it },
                            label = { Text("Bkash/Nagad Transaction ID (TxID)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("txt_payment_txid"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = UciSecondary,
                                focusedLabelColor = UciSecondary
                            ),
                            textStyle = TextStyle(fontSize = 12.sp)
                        )

                        // Screenshot simulation path
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = screenshotPath,
                            onValueChange = { screenshotPath = it },
                            label = { Text("Simulated Screenshot Path / Tx Image name") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("txt_payment_screenshot"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = UciSecondary,
                                focusedLabelColor = UciSecondary
                            ),
                            textStyle = TextStyle(fontSize = 12.sp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (senderPhone.isNotBlank() && txId.isNotBlank()) {
                                    coroutineScope.launch {
                                        val amt = packageAmountMap[selectedPackageId] ?: "2000"
                                        val success = repository.submitPayment(
                                            packageId = selectedPackageId,
                                            method = paymentMethod,
                                            phone = senderPhone,
                                            txId = txId,
                                            amount = amt,
                                            screenshot = if (screenshotPath.isBlank()) "screenshot_sample.png" else screenshotPath
                                        )
                                        if (success) {
                                            showForm = false
                                            senderPhone = ""
                                            txId = ""
                                            screenshotPath = ""
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_submit_payment_proof"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Submit to UCI Registry", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showForm = false },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, UciBorder),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Cancel", color = UciTextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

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

// ==========================================
// BANGLADESHI VISA & SCHOLARSHIP RESOURCES
// ==========================================
@Composable
fun BangladeshiVisaScholarshipGuide(
    onBack: () -> Unit
) {
    var activeTab by remember { mutableStateOf("visa") } // "visa", "scholarships"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UciBackground)
            .statusBarsPadding()
    ) {
        // App bar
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
                    .testTag("btn_back_resources")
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
                text = "BD Visa & Scholarships Details",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = UciPrimary
            )
        }

        // Segmented control buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .background(Color.White, RoundedCornerShape(12.dp))
                .border(1.dp, UciBorder, RoundedCornerShape(12.dp))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (activeTab == "visa") UciPrimary else Color.Transparent)
                    .clickable { activeTab = "visa" }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Embassy Visa Guides",
                    color = if (activeTab == "visa") Color.White else UciTextSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (activeTab == "scholarships") UciPrimary else Color.Transparent)
                    .clickable { activeTab = "scholarships" }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "BD Targeted Scholarships",
                    color = if (activeTab == "scholarships") Color.White else UciTextSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 24.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
        ) {
            if (activeTab == "visa") {
                item {
                    Text(
                        text = "Official Embassy Visa Requirements for Bangladesh",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = UciPrimary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                item {
                    VisaResourceCard(
                        country = "United States of America (USA) - F1 Visa",
                        steps = "1. Active I-20 Form from a SEVP-approved school.\n" +
                                "2. SEVIS I-901 Fee Payment receipt ($350 USD).\n" +
                                "3. DS-160 Confirmation Page.\n" +
                                "4. Interview slot scheduled at the US Embassy in Dhaka (Madani Avenue).\n" +
                                "5. Proof of robust financial solvency (Liquid sponsor funds covering tuition + accommodation).",
                        trustedUrl = "https://ustraveldocs.com/bd/"
                    )
                }

                item {
                    VisaResourceCard(
                        country = "Germany - Student Visa & Blocked Account",
                        steps = "1. Blocked Account (Sperrkonto) containing €11,900 EUR at Fintiba, Coracle, or Expatrio.\n" +
                                "2. Attestation of HSC and Bachelor certificates from BD Education Board & Ministry of Foreign Affairs (MoFA).\n" +
                                "3. German Embassy slot reservation via VFS Dhaka.\n" +
                                "4. Formal admission letter or applicant verification notice.\n" +
                                "5. Basic German language proof or English certificate.",
                        trustedUrl = "https://dhaka.diplo.de/bd-en"
                    )
                }

                item {
                    VisaResourceCard(
                        country = "United Kingdom (UK) - Student Route",
                        steps = "1. Confirmation of Acceptance for Studies (CAS) from university sponsor.\n" +
                                "2. Approved Tuberculosis (TB) Test Certificate from IOM Bangladesh clinic.\n" +
                                "3. Sponsoring account holding tuition fee balance + UK living funds for consecutive 28 days.\n" +
                                "4. IHS (Immigration Health Surcharge) receipt booking.\n" +
                                "5. Academic certificates and IELTS SELT scorecard.",
                        trustedUrl = "https://www.gov.uk/student-visa"
                    )
                }

                item {
                    VisaResourceCard(
                        country = "Australia - Subclass 500 Student Visa",
                        steps = "1. Confirmation of Enrolment (CoE) from verified CRICOS educational partner.\n" +
                                "2. Genuine Student (GS) statement matching home country ties.\n" +
                                "3. Overseas Student Health Cover (OSHC) active insurance policy.\n" +
                                "4. Proof of liquid assets cover for BD sponsors (Parents/First blood relations).\n" +
                                "5. Academic IELTS or PTE Academic results.",
                        trustedUrl = "https://immi.homeaffairs.gov.au"
                    )
                }
            } else {
                item {
                    Text(
                        text = "Elite Scholarships Open to Bangladeshi Students",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = UciPrimary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                item {
                    ScholarshipResourceCard(
                        title = "Erasmus Mundus Joint Master Degrees (EMJMD)",
                        eligibility = "Open to all Bangladeshi honors graduates. Covers full tuition, flight costs, health insurance, and offering €1,400 monthly allowance.",
                        guide = "Apply to maximum 3 programs between October and March. Requires 2 letters of recommendation, CV in Europass format, and strong statement of goals.",
                        siteName = "Official EACEA Portal",
                        url = "https://erasmus-plus.ec.europa.eu/"
                    )
                }

                item {
                    ScholarshipResourceCard(
                        title = "DAAD EPOS Postgraduate Scholarship (Germany)",
                        eligibility = "BD graduates with at least 2 years of professional work experience in development/research sektors.",
                        guide = "Covers flight tickets, tuition exemptions, insurance, and €934 monthly master's stipend. Applications close early September/October depending on chosen course.",
                        siteName = "DAAD Bangladesh Council Desk",
                        url = "https://www.daad.de/en/"
                    )
                }

                item {
                    ScholarshipResourceCard(
                        title = "Commonwealth Scholarship (UK Master & PhD)",
                        eligibility = "High academic rank of honors graduates nominated by Bangladesh UGC (University Grants Commission).",
                        guide = "Offers return airfare, tuition waivers, and £1,300 monthly maintenance. Nominations usually announced in UGC websites in late August - October annually.",
                        siteName = "UGC BD Nominations Board",
                        url = "https://ugc.gov.bd"
                    )
                }

                item {
                    ScholarshipResourceCard(
                        title = "Global Korea Scholarship (GKS - Graduate)",
                        eligibility = "BD students applying for Masters or PhD in Korean universities. Minimum GPA 80% equivalent required.",
                        guide = "Complete 1-year mandatory Korean language program prior to degree. Covers tickets, tuition, and standard settlement/monthly allowances.",
                        siteName = "NIIED Korean Gov Desk",
                        url = "https://www.studyinkorea.go.kr"
                    )
                }
            }
        }
    }
}

@Composable
fun VisaResourceCard(
    country: String,
    steps: String,
    trustedUrl: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, UciBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = country,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = UciPrimary
            )
            Divider(color = UciBorder, modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = steps,
                fontSize = 11.sp,
                color = UciTextSecondary,
                lineHeight = 16.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(UciSecondary.copy(alpha = 0.08f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(14.dp), tint = UciSecondary)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Official Embassy site: $trustedUrl",
                    fontSize = 10.sp,
                    color = UciSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ScholarshipResourceCard(
    title: String,
    eligibility: String,
    guide: String,
    siteName: String,
    url: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, UciBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.School, contentDescription = null, tint = UciTertiary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = UciPrimary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Eligibility: $eligibility",
                fontSize = 11.sp,
                color = UciTextSecondary,
                lineHeight = 15.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "To Apply: $guide",
                fontSize = 11.sp,
                color = UciTextSecondary,
                lineHeight = 15.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(UciTertiary.copy(alpha = 0.08f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Launch, contentDescription = null, modifier = Modifier.size(12.dp), tint = UciTertiary)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$siteName: $url",
                    fontSize = 9.sp,
                    color = UciTertiary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ==========================================
// INTERACTIVE ADMISSIONS ROADMAP
// ==========================================
class RoadmapStepItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val phase: String
)

@Composable
fun InteractiveAdmissionsRoadmap(
    repository: UciRepository,
    onBack: () -> Unit
) {
    val profile by repository.userProfile.collectAsState()
    val completedStepsSet = remember(profile.completedRoadmapSteps) {
        profile.completedRoadmapSteps.split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toSet()
    }

    val steps = listOf(
        RoadmapStepItem(
            id = "step_doc_prep",
            title = "Document Preparation & Board Legalizations",
            subtitle = "HSC Certs and College Marksheets Apostille Attestations",
            description = "To apply abroad, you must attest board marksheets from BISE (Dhaka/etc.), secure MoFA signature, and authenticate passport validity for at least 1 year with 6 pages empty.",
            phase = "Phase 1: Documents"
        ),
        RoadmapStepItem(
            id = "step_eng_test",
            title = "International Language Assessment Trials",
            subtitle = "IELTS Academic or TOPIK registrations",
            description = "Book your IELTS Academic seat (at British Council or IDP BD) or TOPIK exam. Minimum targeting criteria is 6.0 standard or Level 4.",
            phase = "Phase 2: Language"
        ),
        RoadmapStepItem(
            id = "step_match_uni",
            title = "University Application Matching & Curations",
            subtitle = "Review admissions eligibility in matched partner institutions",
            description = "Select programs aligned with your score cards. Use home country ties to compile letters of motivation/statements of purpose (SOP).",
            phase = "Phase 3: Applications"
        ),
        RoadmapStepItem(
            id = "step_dep_blocked",
            title = "German sperrkonto / Tuition Deposit Placement",
            subtitle = "Sponsor solvency proof and deposit receipts",
            description = "If Germany, complete blockers account deposits. For UK, deposit partial tuition for CAS eligibility.",
            phase = "Phase 4: Finance"
        ),
        RoadmapStepItem(
            id = "step_visa_schedule",
            title = "Dhaka Embassy Visa Slot Reservations",
            subtitle = "Scheduling interview appointments and TB test",
            description = "Book tuberculosis medical certificates (via IOM Bangladesh). File booking forms with German embassy, VFS global UK, or US scheduling sites.",
            phase = "Phase 5: Visa Approval"
        )
    )

    val progressPercent = if (steps.isEmpty()) 0 else (completedStepsSet.size * 100 / steps.size)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UciBackground)
            .statusBarsPadding()
    ) {
        // App bar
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
                    .testTag("btn_back_roadmap")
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
                text = "My Admissions Roadmap",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = UciPrimary
            )
        }

        // Live dynamic progress banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = UciSecondary.copy(alpha = 0.04f)),
            border = BorderStroke(1.dp, UciSecondary.copy(alpha = 0.2f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Roadmap Completion",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = UciPrimary
                    )
                    Text(
                        text = "$progressPercent%",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = UciSecondary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                
                // ProgressBar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.LightGray.copy(alpha = 0.3f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction = progressPercent / 100f)
                            .background(UciSecondary)
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "A complete profile with document stamps speeds up visa approvals at the Dhaka Embassies.",
                    fontSize = 10.sp,
                    color = UciTextSecondary
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 24.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp)
        ) {
            items(steps) { step ->
                val isCompleted = completedStepsSet.contains(step.id)
                RoadmapTimelineStepCard(
                    step = step,
                    isCompleted = isCompleted,
                    onToggleCompleteness = {
                        repository.toggleRoadmapStep(step.id)
                    }
                )
            }
        }
    }
}

@Composable
fun RoadmapTimelineStepCard(
    step: RoadmapStepItem,
    isCompleted: Boolean,
    onToggleCompleteness: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) Color(0xFFF0FDF4) else Color.White
        ),
        border = BorderStroke(1.dp, if (isCompleted) Color(0xFFBBF7D0) else UciBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isCompleted) Color(0xFFDCFCE7) else Color(0xFFF1F5F9))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = step.phase,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompleted) Color(0xFF15803D) else UciTextSecondary
                    )
                }

                Switch(
                    checked = isCompleted,
                    onCheckedChange = { onToggleCompleteness() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF22C55E)
                    ),
                    modifier = Modifier.testTag("switch_roadmap_${step.id}")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = step.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isCompleted) Color(0xFF14532D) else UciPrimary
            )
            Text(
                text = step.subtitle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = UciSecondary,
                modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
            )
            Text(
                text = step.description,
                fontSize = 11.sp,
                color = UciTextSecondary,
                lineHeight = 15.sp
            )
        }
    }
}

// ==========================================
// ADMIN PAYMENTS VERIFICATION PORTAL
// ==========================================
@Composable
fun AdminPaymentsDashboard(
    repository: UciRepository,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val allSubmissions by repository.allUserPaymentSubmissions.collectAsState()
    var selectedSubmission by remember { mutableStateOf<com.example.data.PaymentSubmission?>(null) }
    var noteText by remember { mutableStateOf("") }
    
    // Sort so Pending stands at the top
    val sortedList = remember(allSubmissions) {
        allSubmissions.sortedBy { if (it.status == "Pending verification") 0 else 1 }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UciBackground)
            .statusBarsPadding()
    ) {
        // App bar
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
                    .testTag("btn_back_admin_payments")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = UciAccent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Manual Payments Control Desk",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = UciPrimary
            )
        }

        if (selectedSubmission == null) {
            // Display pending verification list
            if (sortedList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Receipt, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(50.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No manual student payments submitted yet.", fontSize = 12.sp, color = UciTextSecondary)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 24.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    item {
                        Text(
                            text = "Student Submission Registry (${sortedList.size} records)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciTextSecondary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    items(sortedList) { sub ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .clickable {
                                    selectedSubmission = sub
                                    noteText = sub.admin_note
                                },
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, if (sub.status == "Pending verification") UciAccent else UciBorder),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = sub.student_id,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UciPrimary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                when (sub.status) {
                                                    "Pending verification" -> UciAccent.copy(alpha = 0.12f)
                                                    "Approved" -> Color(0xFFDCFCE7)
                                                    "Rejected" -> Color(0xFFFEE2E2)
                                                    else -> Color(0xFFFEF9C3)
                                                }
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = sub.status,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (sub.status) {
                                                "Pending verification" -> UciAccent
                                                "Approved" -> Color(0xFF15803D)
                                                "Rejected" -> Color(0xFFB91C1C)
                                                else -> Color(0xFF854D0E)
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Package Tier: ${sub.package_id.uppercase()}",
                                    fontSize = 11.sp,
                                    color = UciSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Amount Paid: ${sub.amount} BDT via ${sub.payment_method}",
                                    fontSize = 11.sp,
                                    color = UciTextSecondary
                                )
                                Text(
                                    text = "TxID: ${sub.transaction_id} | Phone: ${sub.sender_phone}",
                                    fontSize = 11.sp,
                                    color = UciTextSecondary
                                )
                                Text(
                                    text = "Submitted: ${sub.submitted_at}",
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Audit detail for specific transaction
            val sub = selectedSubmission!!
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, UciBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Audit Transaction Details", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                        Divider(color = UciBorder, modifier = Modifier.padding(vertical = 12.dp))
                        
                        RowAndLabel("Student Email", sub.student_id)
                        RowAndLabel("Package Selected", sub.package_id.uppercase())
                        RowAndLabel("Submitted At", sub.submitted_at)
                        RowAndLabel("Payment Mode", sub.payment_method)
                        RowAndLabel("Sender Phone Number", sub.sender_phone)
                        RowAndLabel("Transaction reference ID", sub.transaction_id)
                        RowAndLabel("Declared Amount Sent", "${sub.amount} BDT")
                        RowAndLabel("Current Status", sub.status)
                        
                        if (sub.screenshot_path.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Proof Screenshot Attachment Tag:", fontSize = 11.sp, color = UciTextSecondary, fontWeight = FontWeight.Bold)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.LightGray.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Image, contentDescription = null, tint = UciSecondary, modifier = Modifier.size(32.dp))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = sub.screenshot_path, fontSize = 10.sp, color = UciTextSecondary)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action controls Form
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, UciBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Admin Action & Notes", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Textfield for admin note
                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            label = { Text("Correction Reason / Approval Reference Note") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("txt_admin_opinion_note"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = UciSecondary,
                                focusedLabelColor = UciSecondary
                            ),
                            textStyle = TextStyle(fontSize = 12.sp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Actions buttons
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        val success = repository.verifyPaymentSubmission(sub.id, "Approved", noteText)
                                        if (success) {
                                            selectedSubmission = null
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_admin_approve"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Approve", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        val success = repository.verifyPaymentSubmission(sub.id, "Correction required", noteText)
                                        if (success) {
                                            selectedSubmission = null
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEAB308)),
                                modifier = Modifier
                                    .weight(12f / 10f) // proportional size
                                    .testTag("btn_admin_correct"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Need Correction", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        val success = repository.verifyPaymentSubmission(sub.id, "Rejected", noteText)
                                        if (success) {
                                            selectedSubmission = null
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_admin_reject"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Reject", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { selectedSubmission = null },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, UciBorder),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Cancel Audit", color = UciTextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RowAndLabel(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 10.sp, color = UciTextSecondary, fontWeight = FontWeight.Medium)
        Text(text = value, fontSize = 11.sp, color = UciPrimary, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskChecklistManagerSubScreen(
    repository: UciRepository,
    onBack: () -> Unit
) {
    val checklist by repository.checklist.collectAsState()
    val isInlineLoading by repository.isLoading.collectAsState()
    
    var showAddDialog by remember { mutableStateOf(false) }
    var taskTitle by remember { mutableStateOf("") }
    var taskDesc by remember { mutableStateOf("") }
    var taskCategory by remember { mutableStateOf("Documents") }
    var taskDueDate by remember { mutableStateOf("") }

    val categories = listOf("Documents", "Admissions Check", "Visa Prep", "Language Tests")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Task & Milestone Manager", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("tasks_back_btn")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = UciPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = UciSecondary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_custom_task_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
            }
        },
        containerColor = UciBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // 1. Progression Stats Card
            val total = checklist.size
            val completed = checklist.count { it.isChecked }
            val percent = if (total == 0) 0f else (completed.toFloat() / total.toFloat()) * 100f

            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, UciBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UciProgressDonutChart(
                        percentage = percent,
                        progressColor = UciSecondary,
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Milestone Execution Progress", fontWeight = FontWeight.Bold, color = UciPrimary, fontSize = 14.sp)
                        Text("$completed of $total steps completed (100% verified)", color = UciTextSecondary, fontSize = 11.sp)
                        LinearProgressIndicator(
                            progress = percent / 100f,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(4.dp)),
                            color = UciSecondary,
                            trackColor = UciBorder
                        )
                    }
                }
            }

            // 2. Language Score Snapshot Booster Panel
            val profile by repository.userProfile.collectAsState()
            var ieltsEdit by remember { mutableStateOf(profile.ieltsScore.toString()) }
            var topikEdit by remember { mutableStateOf(profile.topikLevel.toString()) }
            var isScoreFormVisible by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, UciBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("📝 Language Proficiency Scores", fontWeight = FontWeight.Bold, color = UciPrimary, fontSize = 13.sp)
                        }
                        IconButton(onClick = { isScoreFormVisible = !isScoreFormVisible }) {
                            Icon(
                                imageVector = if (isScoreFormVisible) Icons.Default.ExpandLess else Icons.Default.Edit,
                                contentDescription = "Edit Scores",
                                tint = UciSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (!isScoreFormVisible) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            Column {
                                Text("IELTS ACADEMIC", fontSize = 9.sp, color = UciTextSecondary)
                                Text("${profile.ieltsScore} Band", fontSize = 15.sp, fontWeight = FontWeight.Black, color = UciPrimary)
                            }
                            Column {
                                Text("TOPIK LEVEL", fontSize = 9.sp, color = UciTextSecondary)
                                Text("Level ${profile.topikLevel}", fontSize = 15.sp, fontWeight = FontWeight.Black, color = UciPrimary)
                            }
                            Column {
                                val textQual = if (profile.ieltsScore >= 6.0 || profile.topikLevel >= 3) "Matches Partner Universities" else "Boost Score to Qualify"
                                Text("THRESHOLD EVALUATION", fontSize = 9.sp, color = UciTextSecondary)
                                Text(textQual, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (profile.ieltsScore >= 6.0 || profile.topikLevel >= 3) Color(0xFF10B981) else Color(0xFFF59E0B))
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = ieltsEdit,
                                onValueChange = { ieltsEdit = it },
                                label = { Text("IELTS Score", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f).padding(end = 6.dp),
                                textStyle = TextStyle(fontSize = 13.sp),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = topikEdit,
                                onValueChange = { topikEdit = it },
                                label = { Text("TOPIK Lvl", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                                textStyle = TextStyle(fontSize = 13.sp),
                                singleLine = true
                            )
                            Button(
                                onClick = {
                                    val dIelts = ieltsEdit.toDoubleOrNull() ?: 0.0
                                    val iTopik = topikEdit.toIntOrNull() ?: 0
                                    repository.updateLanguageScores(dIelts, iTopik)
                                    isScoreFormVisible = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.padding(start = 6.dp)
                            ) {
                                Text("Save", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // 3. Checklist Items
            if (checklist.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No Checklist Tasks Created", fontWeight = FontWeight.Bold, color = UciPrimary)
                        Text("Press the + button to create a custom task", color = UciTextSecondary, fontSize = 12.sp)
                    }
                }
            } else {
                Text(
                    text = "YOUR MILESTONES & APPLICATION STEPS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = UciTextSecondary,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f).testTag("checklist_scroll_panel"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(checklist) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, UciBorder, RoundedCornerShape(12.dp))
                                .testTag("checklist_item_card_${item.id}"),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.isChecked,
                                    onCheckedChange = { repository.toggleChecklistItem(item.id) },
                                    modifier = Modifier.testTag("checkbox_${item.id}"),
                                    colors = CheckboxDefaults.colors(checkedColor = UciSecondary)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = item.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = if (item.isChecked) UciTextSecondary else UciPrimary,
                                            textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFFE2E8F0))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(item.category, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                                        }
                                    }
                                    if (item.description.isNotBlank()) {
                                        Text(
                                            text = item.description,
                                            fontSize = 11.sp,
                                            color = UciTextSecondary,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                    if (!item.dueDate.isNullOrBlank()) {
                                        Text(
                                            text = "⏰ Reminder Deadline: ${item.dueDate}",
                                            fontSize = 10.sp,
                                            color = Color(0xFFEF4444),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }
                                
                                if (item.id.startsWith("custom_")) {
                                    IconButton(
                                        onClick = { repository.deleteChecklistItem(item.id) },
                                        modifier = Modifier.testTag("delete_task_${item.id}")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Custom Task", tint = Color(0xFFEF4444), modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }

        // Add Task dialog overlay
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Add Custom Milestone Task", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = taskTitle,
                            onValueChange = { taskTitle = it },
                            label = { Text("Task Title *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = taskDesc,
                            onValueChange = { taskDesc = it },
                            label = { Text("Description") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Category: ", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = UciPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            categories.forEach { cat ->
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 2.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (taskCategory == cat) UciSecondary else Color(0xFFF1F5F9))
                                        .clickable { taskCategory = cat }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = cat.substringBefore(" "),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (taskCategory == cat) Color.White else UciPrimary
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = taskDueDate,
                            onValueChange = { taskDueDate = it },
                            label = { Text("Reminder Deadline (e.g. Oct 15, 2026)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (taskTitle.isNotBlank()) {
                                repository.addCustomChecklistItem(
                                    title = taskTitle,
                                    description = taskDesc,
                                    category = taskCategory,
                                    dueDate = if (taskDueDate.isNotBlank()) taskDueDate else null
                                )
                                showAddDialog = false
                                taskTitle = ""
                                taskDesc = ""
                                taskDueDate = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = UciSecondary)
                    ) {
                        Text("Add Task")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel", color = UciTextSecondary)
                    }
                }
            )
        }
    }
}

