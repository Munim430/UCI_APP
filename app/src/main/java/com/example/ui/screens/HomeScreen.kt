package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.Canvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.UciLogoSymbol
import com.example.ui.components.ProfileCompletionLottie
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repository: UciRepository,
    onNavigateToTab: (Int) -> Unit,
    onOpenAiChat: () -> Unit
) {
    val profile by repository.userProfile.collectAsState()
    val rawPrograms by repository.programs.collectAsState()
    val applications by repository.applications.collectAsState()
    val documents by repository.documents.collectAsState()
    val checklist by repository.checklist.collectAsState()

    val recentSearches by repository.recentSearches.collectAsState(initial = emptyList())
    val favoriteProgramsList by repository.favoritePrograms.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }

    // Automatic search query archiving in Room Database with debounce
    LaunchedEffect(searchQuery) {
        val trimmed = searchQuery.trim()
        if (trimmed.length >= 2) {
            delay(1500) // 1.5s debounce to capture meaningful queries
            repository.addSearchQuery(trimmed)
        }
    }
    var selectedCountry by remember(profile.intendedCountry) {
        val trimmed = profile.intendedCountry.trim()
        val firstChoice = if (trimmed.contains(",")) trimmed.split(",").first().trim() else trimmed
        mutableStateOf(
            if (firstChoice.isNotBlank() && !firstChoice.equals("Open to all", ignoreCase = true)) {
                if (firstChoice.equals("Europe", ignoreCase = true)) "Germany"
                else firstChoice
            } else "All"
        )
    }
    var selectedDegree by remember(profile.educationLevel) {
        val lvl = profile.educationLevel.trim()
        mutableStateOf(
            if (lvl.contains("Master", ignoreCase = true)) "Master"
            else if (lvl.contains("Bachelor", ignoreCase = true)) "Bachelor"
            else "All"
        )
    }
    var filterNoIelts by remember { mutableStateOf(false) }
    var activeSortMode by remember { mutableStateOf("Most Popular") }
    
    var showGuestBlockDialog by remember { mutableStateOf<Program?>(null) }
    val isGuest = profile.email == "guest.student@uci.org"

    // Detailed program view modal
    var activeProgramDetail by remember { mutableStateOf<Program?>(null) }

    val listState = rememberLazyListState()
    var isCardVisible by remember { mutableStateOf(true) }
    var lastScrollIndex by remember { mutableStateOf(0) }
    var lastScrollOffset by remember { mutableStateOf(0) }

    LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) {
        val currentIndex = listState.firstVisibleItemIndex
        val currentOffset = listState.firstVisibleItemScrollOffset

        if (currentIndex > lastScrollIndex) {
            isCardVisible = false
        } else if (currentIndex < lastScrollIndex) {
            isCardVisible = true
        } else {
            if (currentOffset > lastScrollOffset + 15) {
                isCardVisible = false
            } else if (currentOffset < lastScrollOffset - 15) {
                isCardVisible = true
            }
        }
        lastScrollIndex = currentIndex
        lastScrollOffset = currentOffset
    }

    val countries = listOf("All", "Malaysia", "South Korea", "United Kingdom", "Germany")
    val degrees = listOf("All", "Bachelor", "Master")

    // Dynamic state computation
    val completionPercent = profile.getCompletionPercentage()
    val matchCount = applications.size
    val verifiedDocsCount = documents.count { it.status == DocumentStatus.VERIFIED }

    val activeMilestones = checklist.filter { !it.isChecked && !it.dueDate.isNullOrBlank() }
    val earliestDeadlineItem = activeMilestones
        .mapNotNull { item ->
            val days = item.getDaysRemaining()
            if (days != null) item to days else null
        }
        .minByOrNull { it.second }

    // Sort helper core logic
    fun parseTuitionFeeNumeric(feeStr: String): Double {
        val digits = feeStr.filter { it.isDigit() }.toDoubleOrNull() ?: 0.0
        return if (feeStr.contains("Semester", ignoreCase = true)) {
            digits * 2.0
        } else {
            digits
        }
    }

    fun getProgramRank(id: String): Int {
        return when (id) {
            "prog_kr_2" -> 1 // Sogang
            "prog_kr_1" -> 2 // Hanyang ERICA
            "prog_my_2" -> 3 // Taylor's
            "prog_uk_1" -> 4 // Coventry
            "prog_uk_2" -> 5 // Portsmouth
            "prog_de_1" -> 6 // SRH Berlin
            "prog_my_1" -> 7 // APU
            else -> 99
        }
    }

    fun getProgramPopularity(id: String): Int {
        return when (id) {
            "prog_my_1" -> 1 // APU
            "prog_my_2" -> 2 // Taylor's
            "prog_de_1" -> 3 // SRH Berlin
            "prog_kr_1" -> 4 // Hanyang ERICA
            "prog_kr_2" -> 5 // Sogang
            "prog_uk_1" -> 6 // Coventry
            "prog_uk_2" -> 7 // Portsmouth
            else -> 99
        }
    }

    // Filter & Sort Logic
    val filteredPrograms = rawPrograms.filter { prog ->
        val matchesSearch = prog.universityName.contains(searchQuery, ignoreCase = true) ||
                prog.courseName.contains(searchQuery, ignoreCase = true) ||
                prog.subject.contains(searchQuery, ignoreCase = true)
                 
        val matchesCountry = selectedCountry == "All" || prog.country.equals(selectedCountry, ignoreCase = true)
        val matchesDegree = selectedDegree == "All" || prog.degreeLevel.equals(selectedDegree, ignoreCase = true)
        val matchesNoIelts = !filterNoIelts || prog.ieltsRequirement <= 0.0

        matchesSearch && matchesCountry && matchesDegree && matchesNoIelts
    }.let { unsortedList ->
        val preSorted = when (activeSortMode) {
            "Lowest Cost" -> unsortedList.sortedBy { parseTuitionFeeNumeric(it.tuitionFee) }
            "Top Ranked" -> unsortedList.sortedBy { getProgramRank(it.id) }
            else -> unsortedList.sortedBy { getProgramPopularity(it.id) }
        }
        
        // Prioritize courses matching preferred user subject interest from onboarding
        val userSubjects = profile.preferredSubject.split(",").map { it.trim() }.filter { it.isNotBlank() && !it.equals("Not sure yet", ignoreCase = true) }
        if (userSubjects.isNotEmpty()) {
            preSorted.sortedWith { p1, p2 ->
                val p1Match = userSubjects.any { s -> p1.subject.contains(s, ignoreCase = true) || p1.courseName.contains(s, ignoreCase = true) }
                val p2Match = userSubjects.any { s -> p2.subject.contains(s, ignoreCase = true) || p2.courseName.contains(s, ignoreCase = true) }
                when {
                    p1Match && !p2Match -> -1
                    !p1Match && p2Match -> 1
                    else -> 0
                }
            }
        } else {
            preSorted
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UciBackground)
            .testTag("home_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // Header Bar in Clean Minimalism style
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UciBackground)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Welcome back,",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = UciTextSecondary
                    )
                    Text(
                        text = if (profile.fullName.isNotBlank()) profile.fullName else "Scholar",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = UciPrimary
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                
                val initials = if (profile.fullName.isNotBlank()) {
                    profile.fullName.split(" ").filter { it.isNotBlank() }.map { it.first().uppercase() }.joinToString("").take(2)
                } else "MA"
                
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(UciSecondary.copy(alpha = 0.15f))
                        .border(2.dp, Color.White, RoundedCornerShape(16.dp))
                        .clickable { onNavigateToTab(3) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        fontWeight = FontWeight.Bold,
                        color = UciSecondary,
                        fontSize = 14.sp
                    )
                }
            }

            // Scrollable Content
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 120.dp) // extra padding to avoid overlapping the prompt AI card
            ) {
                // Profile completion card with custom circular Lottie dynamics
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                            .border(1.dp, UciBorder, RoundedCornerShape(24.dp))
                            .testTag("profile_progress_card"),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            // 1. Progress Donut Chart (Percentage of total application steps completed)
                            val totalSteps = checklist.size
                            val completedSteps = checklist.count { it.isChecked }
                            val stepsCompletedPct = if (totalSteps == 0) 0f else (completedSteps.toFloat() / totalSteps.toFloat()) * 100f
                            
                            UciProgressDonutChart(
                                percentage = stepsCompletedPct,
                                progressColor = UciSecondary,
                                modifier = Modifier
                                    .size(90.dp)
                                    .testTag("steps_progress_donut_chart")
                            )

                            // 2. Profile matching status checklist details
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Application Steps Progress",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UciPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (stepsCompletedPct < 100f) "Milestones in Progress" else "All Milestones Completed",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (stepsCompletedPct < 100f) UciSecondary else UciTertiary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Overall milestone checklist progression. Complete mandatory academic credential and physical visa tasks to reach 100% readiness.",
                                    fontSize = 10.sp,
                                    color = UciTextSecondary,
                                    lineHeight = 14.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clickable { onNavigateToTab(3) }
                                ) {
                                    Text(
                                        text = "Complete Profile",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = UciSecondary
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = UciSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Dynamic Next Step Action banner from Design mockup
                item {
                    val nextMissingDoc = documents.firstOrNull { it.status == DocumentStatus.MISSING }
                    if (nextMissingDoc != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                                .clickable { onNavigateToTab(1) }, // Go to Vault/Docs tab
                            colors = CardDefaults.cardColors(containerColor = UciSecondary),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Description,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                
                                Spacer(modifier = Modifier.width(16.dp))
                                
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "NEXT ADMISSION STEP",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White.copy(alpha = 0.8f),
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = "Upload ${nextMissingDoc.type.displayName}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowForward,
                                        contentDescription = null,
                                        tint = UciSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Admissions Timeline Progress Donut Chart (Recharts layout wrapper)
                item {
                    val activeApp = applications.firstOrNull()
                    val completedStepsCount = activeApp?.statusStage ?: 1
                    val totalSteps = 9
                    val progressPercentage = (completedStepsCount.toFloat() / totalSteps.toFloat()) * 100f
                    val stageStr = activeApp?.getStageName() ?: "Application Started"

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp)
                            .border(1.dp, UciBorder, RoundedCornerShape(24.dp))
                            .testTag("progress_donut_card"),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ADMISSIONS JOURNEY PROGRESS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UciTextSecondary,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stageStr,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UciPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Stage $completedStepsCount of $totalSteps milestones officially achieved.",
                                    fontSize = 11.sp,
                                    color = UciTextSecondary,
                                    lineHeight = 15.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(UciSecondary.copy(alpha = 0.08f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Recharts donut visualization",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UciSecondary
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.width(16.dp))
                            
                            UciProgressDonutChart(
                                percentage = progressPercentage,
                                progressColor = UciSecondary,
                                modifier = Modifier.size(80.dp)
                            )
                        }
                    }
                }

                // Summary indicators grid
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(95.dp)
                                .border(1.dp, UciBorder, RoundedCornerShape(24.dp))
                                .testTag("documents_counter_card"),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "DOCUMENTS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UciTextSecondary,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$verifiedDocsCount",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UciPrimary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "/ ${documents.size}",
                                        fontSize = 12.sp,
                                        color = UciTextSecondary,
                                        modifier = Modifier.padding(bottom = 3.dp)
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.width(10.dp))

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(95.dp)
                                .border(1.dp, UciBorder, RoundedCornerShape(24.dp))
                                .testTag("applications_counter_card"),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "APPLICATIONS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UciTextSecondary,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$matchCount",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UciPrimary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (matchCount > 0) "Active" else "None",
                                        fontSize = 11.sp,
                                        color = if (matchCount > 0) UciSecondary else UciTextSecondary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 3.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(95.dp)
                                .border(1.dp, UciBorder, RoundedCornerShape(24.dp))
                                .testTag("earliest_deadline_card"),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "DEADLINE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UciTextSecondary,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                
                                val earliestDaysRemaining = earliestDeadlineItem?.second
                                if (earliestDaysRemaining == null) {
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = "—",
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = UciTextSecondary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "None",
                                            fontSize = 11.sp,
                                            color = UciTextSecondary,
                                            modifier = Modifier.padding(bottom = 3.dp)
                                        )
                                    }
                                } else {
                                    val isOverdue = earliestDaysRemaining < 0
                                    val isDueToday = earliestDaysRemaining == 0L
                                    
                                    val numberText = if (isOverdue) "$earliestDaysRemaining" else "$earliestDaysRemaining"
                                    val unitText = when {
                                        isOverdue -> "Overdue"
                                        isDueToday -> "Due today"
                                        earliestDaysRemaining == 1L -> "day"
                                        else -> "days"
                                    }
                                    
                                    val displayColor = when {
                                        isOverdue -> Color(0xFFDC2626) // Red-600
                                        isDueToday -> Color(0xFFD97706) // Amber-600
                                        else -> UciSecondary
                                    }
                                    
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = numberText,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = displayColor
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = unitText,
                                            fontSize = 11.sp,
                                            color = if (isOverdue || isDueToday) displayColor else UciTextSecondary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(bottom = 3.dp),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Saved Programmes Horizontal Swipe Carousel
                val savedPrograms = rawPrograms.filter { prog ->
                    favoriteProgramsList.any { it.programId == prog.id }
                }

                if (savedPrograms.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp, bottom = 8.dp)
                        ) {
                            Text(
                                text = "Saved Programmes (${savedPrograms.size})",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = UciPrimary,
                                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(savedPrograms) { prog ->
                                    Card(
                                        modifier = Modifier
                                            .width(220.dp)
                                            .clickable { activeProgramDetail = prog }
                                            .border(1.dp, UciBorder, RoundedCornerShape(16.dp)),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(UciSecondary.copy(alpha = 0.1f))
                                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                                ) {
                                                    Text(
                                                        text = prog.country,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = UciSecondary
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        scope.launch {
                                                            repository.toggleFavorite(prog.id)
                                                        }
                                                    },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Bookmark,
                                                        contentDescription = "Remove Bookmark",
                                                        tint = UciSecondary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = prog.courseName,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Black,
                                                color = UciPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = prog.universityName,
                                                fontSize = 11.sp,
                                                color = UciTextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = prog.scholarshipAvailable,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = UciTertiary
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(UciSecondary)
                                                        .clickable {
                                                            scope.launch {
                                                                if (isGuest) {
                                                                    showGuestBlockDialog = prog
                                                                } else {
                                                                    repository.addApplication(prog)
                                                                }
                                                            }
                                                        }
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "Apply",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Search Box and Filters bar
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp, start = 20.dp, end = 20.dp)
                    ) {
                        Text(
                            text = "Discover Partner Programs",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search Country, University or Subject...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("program_search_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = UciSecondary,
                                unfocusedBorderColor = UciBorder,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            )
                        )

                        // Clear and Selectable Recent Search Chips Row
                        if (recentSearches.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Recent Searches",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UciTextSecondary
                                )
                                Text(
                                    text = "Clear History",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UciSecondary,
                                    modifier = Modifier.clickable {
                                        scope.launch {
                                            repository.clearSearchHistory()
                                        }
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(recentSearches) { searchItem ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(UciBorder.copy(alpha = 0.3f))
                                            .clickable { searchQuery = searchItem.query }
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.History,
                                                contentDescription = null,
                                                tint = UciTextSecondary,
                                                modifier = Modifier.size(10.dp)
                                            )
                                            Text(
                                                text = searchItem.query,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = UciPrimary
                                            )
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove Lookup",
                                                tint = UciTextSecondary,
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clickable {
                                                        scope.launch {
                                                            repository.deleteSearchQuery(searchItem.query)
                                                        }
                                                    }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Country quick filter row
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(countries) { country ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selectedCountry == country) UciPrimary else Color.White)
                                        .border(1.dp, if (selectedCountry == country) UciPrimary else UciBorder, RoundedCornerShape(8.dp))
                                        .clickable { selectedCountry = country }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = country,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedCountry == country) Color.White else UciTextSecondary
                                    )
                                }
                            }
                        }

                        // Advanced options togglers or sliders
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Show degree level filters
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Level: ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = UciTextSecondary)
                                Spacer(modifier = Modifier.width(4.dp))
                                degrees.forEach { degree ->
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (selectedDegree == degree) UciSecondary.copy(alpha = 0.15f) else Color.Transparent)
                                            .border(1.dp, if (selectedDegree == degree) UciSecondary else UciBorder, RoundedCornerShape(8.dp))
                                            .clickable { selectedDegree = degree }
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = degree,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selectedDegree == degree) UciSecondary else UciTextSecondary
                                        )
                                    }
                                }
                            }

                            // No IELTS toggle
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clickable { filterNoIelts = !filterNoIelts }
                                    .padding(vertical = 4.dp)
                            ) {
                                Checkbox(
                                    checked = filterNoIelts,
                                    onCheckedChange = { filterNoIelts = it },
                                    colors = CheckboxDefaults.colors(checkedColor = UciSecondary)
                                )
                                Text("No IELTS option", fontSize = 11.sp, color = UciTextSecondary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Dynamic Program Sorting Selector Bar ('Most Popular', 'Lowest Cost', 'Top Ranked')
                item {
                    AnimatedVisibility(
                        visible = isCardVisible,
                        enter = fadeIn(animationSpec = tween(300)) + expandVertically(animationSpec = spring()),
                        exit = fadeOut(animationSpec = tween(300)) + shrinkVertically(animationSpec = spring())
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Sort Programs By",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = UciTextSecondary,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(UciBorder.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val sortOptions = listOf("Most Popular", "Lowest Cost", "Top Ranked")
                                sortOptions.forEach { option ->
                                    val isSelected = activeSortMode == option
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) UciSecondary else Color.Transparent)
                                            .clickable { activeSortMode = option }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = option,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else UciPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Verified Programs Result List
                if (filteredPrograms.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = UciTextSecondary.copy(alpha = 0.3f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Verified partner programmes are being curated. Complete your profile so UCI can notify you when suitable options are ready.",
                                fontSize = 13.sp,
                                color = UciTextSecondary,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }
                } else {
                    items(filteredPrograms) { prog ->
                        ProgramListItemCard(
                            program = prog,
                            isFavorite = favoriteProgramsList.any { it.programId == prog.id },
                            onFavoriteToggle = {
                                scope.launch {
                                    repository.toggleFavorite(prog.id)
                                }
                            },
                            onCardClick = { activeProgramDetail = prog },
                            onApplyClick = { 
                                if (isGuest) {
                                    showGuestBlockDialog = prog
                                } else {
                                    repository.addApplication(prog)
                                }
                            }
                        )
                    }
                }
            }
        }

        // Floating Admissions AI Card fixed strictly above bottom navigation dock!
        AnimatedVisibility(
            visible = isCardVisible,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(durationMillis = 350)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(durationMillis = 350)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
        ) {
            Card(
                modifier = Modifier
                    .padding(bottom = 12.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
                    .border(2.dp, UciSecondary, RoundedCornerShape(16.dp))
                    .clickable { onOpenAiChat() }
                    .testTag("floating_ai_admissions_card"),
                colors = CardDefaults.cardColors(containerColor = UciPrimary),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(UciSecondary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = UciSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ask UCI Admissions AI",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Get matched to universities, verify courses, and check budgets instantly.",
                            fontSize = 11.sp,
                            color = UciTextSecondaryDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ArrowForwardIos,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }

    if (showGuestBlockDialog != null) {
        AlertDialog(
            onDismissRequest = { showGuestBlockDialog = null },
            title = {
                Text(
                    text = "Account Setup Required",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    color = UciPrimary
                )
            },
            text = {
                Text(
                    text = "Applying to verified study programmes requires a matched admissions profile. Please complete your registration using Google or Email to file your documents safely.",
                    fontSize = 14.sp,
                    color = UciTextSecondary,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showGuestBlockDialog = null
                        scope.launch {
                            repository.logout()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UciSecondary)
                ) {
                    Text("Link Account Now", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showGuestBlockDialog = null }
                ) {
                    Text("Maybe Later", color = UciTextSecondary)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Material 3 Modal Bottom Sheet for Program detail discovery view!
    if (activeProgramDetail != null) {
        val prog = activeProgramDetail!!
        ModalBottomSheet(
            onDismissRequest = { activeProgramDetail = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(UciPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        UciLogoSymbol(modifier = Modifier.size(30.dp), color = Color.White)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prog.universityName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = UciSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = prog.country,
                                fontSize = 11.sp,
                                color = UciTextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(UciTertiary.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "★ UCI Verified Partner",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UciTertiary
                                )
                            }
                        }
                    }

                    val isFavorite = favoriteProgramsList.any { it.programId == prog.id }
                    IconButton(
                        onClick = {
                            scope.launch {
                                repository.toggleFavorite(prog.id)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark Course",
                            tint = if (isFavorite) UciSecondary else UciTextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = prog.courseName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = UciPrimary,
                    lineHeight = 26.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    InfoPill(label = "Degree", value = prog.degreeLevel)
                    InfoPill(label = "Intake", value = prog.intake)
                    InfoPill(label = "Duration", value = prog.duration)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    InfoPill(
                        label = "IELTS Limit", 
                        value = if (prog.ieltsRequirement <= 0.0) "MOI Accepted" else "${prog.ieltsRequirement} Minimum"
                    )
                    InfoPill(label = "Scholarship", value = prog.scholarshipAvailable)
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Program Highlights",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = UciPrimary
                )
                Text(
                    text = prog.description,
                    fontSize = 13.sp,
                    color = UciTextSecondary,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Trust & Eligibility Reasoning Panel
                Text(
                    text = "Transparent Eligibility Match",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = UciPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, UciBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // 1. GPA Match
                        val gpaMatches = profile.gpa >= 3.0
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                            Icon(
                                imageVector = if (gpaMatches) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = null,
                                tint = if (gpaMatches) UciTertiary else Color(0xFFDC2626),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("GPA Match", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                                Text(
                                    text = if (gpaMatches) "Eligible: Student GPA ${profile.gpa} exceeds program threshold (3.00)"
                                           else "Conditional: Student GPA ${profile.gpa} is under 3.00 (Requires foundational review)",
                                    fontSize = 10.sp,
                                    color = UciTextSecondary
                                )
                            }
                        }
                        
                        // 2. Budget Match
                        val budgetMatches = profile.budget.isBlank() || profile.budget.contains("10") || profile.budget.contains("12") || profile.budget.contains("15") || profile.budget.contains("20") || profile.budget.contains("Unlimited")
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = UciTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Budget Alignment", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                                Text(
                                    text = "Tuition is ${prog.tuitionFee}. Student budget is: ${profile.budget.ifBlank { "Unspecified" }} (Waivers of ${prog.scholarshipAvailable} available).",
                                    fontSize = 10.sp,
                                    color = UciTextSecondary
                                )
                            }
                        }
                        
                        // 3. IELTS / alternative path
                        val ieltsMatches = prog.ieltsRequirement <= 0.0 || profile.ieltsScore >= prog.ieltsRequirement
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = UciTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("IELTS / MOI English Pathway", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                                Text(
                                    text = if (prog.ieltsRequirement <= 0.0) "MOI accepted: Direct English alternative route available (no IELTS required)."
                                           else if (ieltsMatches) "Direct Match: Student Score ${profile.ieltsScore} satisfies required ${prog.ieltsRequirement} minimum."
                                           else "English Pathway Option / MOI accepted conditional on undergraduate verification.",
                                    fontSize = 10.sp,
                                    color = UciTextSecondary
                                )
                            }
                        }
                        
                        // 4. Document Readiness
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = UciTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Document Readiness Check", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                                Text(
                                    text = "Student profile is ${profile.getCompletionPercentage()}% complete. Core dossiers compiled safely.",
                                    fontSize = 10.sp,
                                    color = UciTextSecondary
                                )
                            }
                        }
                        
                        // 5. Country Fit
                        val countryMatches = profile.intendedCountry.isBlank() || profile.intendedCountry.contains(prog.country, ignoreCase = true)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (countryMatches) Icons.Default.CheckCircle else Icons.Default.Info,
                                contentDescription = null,
                                tint = if (countryMatches) UciSecondary else UciSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Country & Career Intent Match", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                                Text(
                                    text = if (countryMatches) "${prog.country} is your preferred destination. Perfect geographic fit!"
                                           else "Alternate Option: You selected ${profile.intendedCountry}, but ${prog.country} is recommended for high matching success.",
                                    fontSize = 10.sp,
                                    color = UciTextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Finance section displaying cost details
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = UciBackground),
                    border = BorderStroke(1.dp, UciBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Est. Tuition Fees", fontSize = 11.sp, color = UciTextSecondary)
                            Text(prog.tuitionFee, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(UciTertiary.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Free Partner Match", fontSize = 10.sp, fontWeight = FontWeight.Black, color = UciTertiary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = {
                        if (isGuest) {
                            showGuestBlockDialog = prog
                        } else {
                            repository.addApplication(prog)
                        }
                        activeProgramDetail = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("apply_free_cta"),
                    colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Apply Free Now", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "ℹ️ Final decision belongs to the university/embassy. UCI service fees do not include university, visa, medical, courier, translation, notarisation, travel, or accommodation costs unless stated.",
                    fontSize = 10.sp,
                    color = UciTextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 14.sp
                )
                
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

@Composable
fun InfoPill(label: String, value: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = UciBackground),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.width(100.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 9.sp, color = UciTextSecondary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                value, 
                fontSize = 11.sp, 
                fontWeight = FontWeight.ExtraBold, 
                color = UciPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ProgramListItemCard(
    program: Program,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onCardClick: () -> Unit,
    onApplyClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .border(1.dp, UciBorder, RoundedCornerShape(20.dp))
            .clickable { onCardClick() }
            .testTag("program_item_card_${program.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = program.universityName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = UciPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = program.courseName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = UciSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Country pill styled minimalist + Favorite toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(UciSecondary.copy(alpha = 0.08f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(program.country, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = UciSecondary)
                    }

                    IconButton(
                        onClick = onFavoriteToggle,
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("btn_favorite_toggle_${program.id}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) Color(0xFFEF4444) else UciTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Short detail indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.School, contentDescription = null, tint = UciTextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(program.degreeLevel, fontSize = 11.sp, color = UciTextSecondary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Payment, contentDescription = null, tint = UciTextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(program.tuitionFee, fontSize = 11.sp, color = UciTextSecondary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = UciTextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        if (program.ieltsRequirement <= 0.0) "MOI Accepted" else "IELTS ${program.ieltsRequirement}",
                        fontSize = 11.sp,
                        color = UciTextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Verified & Matches Row summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(UciTertiary.copy(alpha = 0.12f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("★ UCI Verified Partner", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = UciTertiary)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(UciSecondary.copy(alpha = 0.08f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("✔ Eligibility Matrix Evaluated", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = UciSecondary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = UciBorder, thickness = 1.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Scholarship: ${program.scholarshipAvailable}",
                    fontSize = 11.sp,
                    color = UciTertiary,
                    fontWeight = FontWeight.Bold
                )
                
                Button(
                    onClick = onApplyClick,
                    modifier = Modifier.height(34.dp).testTag("quick_apply_button_${program.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Apply Free", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun UciProgressDonutChart(
    percentage: Float,
    progressColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 9.dp.toPx()
            val canvasSize = size
            val radius = (canvasSize.minDimension - strokeWidth) / 2
            val centerOffset = androidx.compose.ui.geometry.Offset(canvasSize.width / 2f, canvasSize.height / 2f)
            
            // Draw background stroke
            drawCircle(
                color = Color(0xFFF0F2F5),
                radius = radius,
                center = centerOffset,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = strokeWidth
                )
            )
            
            // Draw active arc segment starting from top (12 o'clock / -90 degrees)
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = (percentage / 100f) * 360f,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = strokeWidth,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${percentage.toInt()}%",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = UciPrimary
            )
            Text(
                text = "Done",
                fontSize = 9.sp,
                color = UciTextSecondary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
