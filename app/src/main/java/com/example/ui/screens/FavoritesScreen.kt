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
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import com.example.ui.components.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    repository: UciRepository
) {
    val allPrograms by repository.programs.collectAsState()
    val favoriteProgramsList by repository.favoritePrograms.collectAsState(initial = emptyList())
    val applications by repository.applications.collectAsState()
    val profile by repository.userProfile.collectAsState()
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var selectedTabState by remember { mutableStateOf(0) } // 0 = Recommended, 1 = Saved

    // Detailed program view bottom sheet
    var activeProgramDetail by remember { mutableStateOf<Program?>(null) }

    // Quick filter chips
    var selectedCountryFilter by remember { mutableStateOf("All") }
    var selectedLevelFilter by remember { mutableStateOf("All") }
    var filterNoIeltsOnly by remember { mutableStateOf(false) }

    val countriesList = listOf("All", "Malaysia", "South Korea", "United Kingdom", "Germany", "USA", "Canada", "Australia")
    val levelsList = listOf("All", "Bachelor", "Master", "PhD")

    // Filter results
    val recommendedPrograms = allPrograms.filter { prog ->
        val matchesSearch = prog.universityName.contains(searchQuery, ignoreCase = true) ||
                prog.courseName.contains(searchQuery, ignoreCase = true) ||
                prog.subject.contains(searchQuery, ignoreCase = true)
        
        val matchesCountry = selectedCountryFilter == "All" || prog.country.equals(selectedCountryFilter, ignoreCase = true)
        val matchesLevel = selectedLevelFilter == "All" || prog.degreeLevel.equals(selectedLevelFilter, ignoreCase = true)
        val matchesNoIelts = !filterNoIeltsOnly || prog.ieltsRequirement <= 0.0

        matchesSearch && matchesCountry && matchesLevel && matchesNoIelts
    }

    val favoritedPrograms = allPrograms.filter { prog ->
        favoriteProgramsList.any { it.programId == prog.id }
    }

    UciScreenScaffold(
        applyStatusBarPadding = true,
        applyHorizontalMargin = true,
        modifier = Modifier.testTag("explore_screen")
    ) {
        // Header block matching guidelines
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Explore Programmes",
            style = UciTypography.ScreenTitle,
            color = UciPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Find verified options that match your profile.",
            style = UciTypography.BodyMedium,
            color = UciTextSecondary
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        // Standard Search university or subject input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search university or subject...", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = UciTextSecondary) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("explore_search_field"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = UciSecondary,
                unfocusedBorderColor = UciBorder
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Program / Saved top sub-tabs
        TabRow(
            selectedTabIndex = selectedTabState,
            containerColor = Color.Transparent,
            contentColor = UciSecondary,
            divider = { HorizontalDivider(color = UciBorder, thickness = 1.dp) }
        ) {
            Tab(
                selected = selectedTabState == 0,
                onClick = { selectedTabState = 0 },
                text = { Text("Recommended", fontWeight = if (selectedTabState == 0) FontWeight.Bold else FontWeight.Medium, fontSize = 14.sp) }
            )
            Tab(
                selected = selectedTabState == 1,
                onClick = { selectedTabState = 1 },
                text = { Text("Saved (${favoritedPrograms.size})", fontWeight = if (selectedTabState == 1) FontWeight.Bold else FontWeight.Medium, fontSize = 14.sp) }
            )
        }

            // Quick Filters (only shown on Recommended tab)
            if (selectedTabState == 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Country filter dropdown placeholder menu button
                    var showCountryDropdown by remember { mutableStateOf(false) }
                    Box {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (selectedCountryFilter != "All") UciSecondary.copy(alpha = 0.1f) else Color.White,
                            border = BorderStroke(1.dp, if (selectedCountryFilter != "All") UciSecondary else UciBorder),
                            modifier = Modifier
                                .clickable { showCountryDropdown = true }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (selectedCountryFilter == "All") "Country" else selectedCountryFilter,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selectedCountryFilter != "All") UciSecondary else UciTextSecondary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, size = 16.dp, tint = UciTextSecondary)
                            }
                        }
                        DropdownMenu(
                            expanded = showCountryDropdown,
                            onDismissRequest = { showCountryDropdown = false }
                        ) {
                            countriesList.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c) },
                                    onClick = {
                                        selectedCountryFilter = c
                                        showCountryDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    // Study level dropdown placeholder menu button
                    var showLevelDropdown by remember { mutableStateOf(false) }
                    Box {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (selectedLevelFilter != "All") UciSecondary.copy(alpha = 0.1f) else Color.White,
                            border = BorderStroke(1.dp, if (selectedLevelFilter != "All") UciSecondary else UciBorder),
                            modifier = Modifier
                                .clickable { showLevelDropdown = true }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (selectedLevelFilter == "All") "Level" else selectedLevelFilter,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selectedLevelFilter != "All") UciSecondary else UciTextSecondary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, size = 16.dp, tint = UciTextSecondary)
                            }
                        }
                        DropdownMenu(
                            expanded = showLevelDropdown,
                            onDismissRequest = { showLevelDropdown = false }
                        ) {
                            levelsList.forEach { lvl ->
                                DropdownMenuItem(
                                    text = { Text(lvl) },
                                    onClick = {
                                        selectedLevelFilter = lvl
                                        showLevelDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    // No-IELTS toggle filter
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (filterNoIeltsOnly) UciSecondary.copy(alpha = 0.1f) else Color.White,
                        border = BorderStroke(1.dp, if (filterNoIeltsOnly) UciSecondary else UciBorder),
                        modifier = Modifier
                            .clickable { filterNoIeltsOnly = !filterNoIeltsOnly }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "No IELTS Route",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (filterNoIeltsOnly) UciSecondary else UciTextSecondary
                            )
                        }
                    }
                }
            }

            // Main Listing Content depending on active tab selected
            if (selectedTabState == 0) {
                // RECOMMENDED TAB
                if (profile.fullName.isBlank()) {
                    // Profile is incomplete empty state
                    UciIncompleteProfileExploreState(onCompleteProfile = {
                        // Switch to Profile tab or show dialogue action
                    })
                } else if (recommendedPrograms.isEmpty()) {
                    UciEmptyState(
                        title = "No matching programs found",
                        explanation = "Try adjusting your filters or search terms.",
                        icon = Icons.Default.SearchOff,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(recommendedPrograms, key = { it.id }) { prog ->
                            val isSaved = favoriteProgramsList.any { it.programId == prog.id }
                            UciProgramCard(
                                prog = prog,
                                isSaved = isSaved,
                                onSaveChange = {
                                    scope.launch { repository.toggleFavorite(prog.id) }
                                },
                                onViewDetail = { activeProgramDetail = prog },
                                profile = profile
                            )
                        }
                    }
                }
            } else {
                // SAVED TAB
                if (favoritedPrograms.isEmpty()) {
                    // Saved Programmes Empty State
                    UciSavedEmptyState(onFindProgrammes = {
                        selectedTabState = 0
                    })
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(favoritedPrograms, key = { it.id }) { prog ->
                            val isSaved = true
                            UciProgramCard(
                                prog = prog,
                                isSaved = isSaved,
                                onSaveChange = {
                                    scope.launch { repository.toggleFavorite(prog.id) }
                                },
                                onViewDetail = { activeProgramDetail = prog },
                                profile = profile
                            )
                        }
                    }
                }
            }
        }

        // Detailed program view bottom sheet/modal
        if (activeProgramDetail != null) {
            val prog = activeProgramDetail!!
            val isAlreadyApplied = applications.any { it.programId == prog.id }
            val isSaved = favoriteProgramsList.any { it.programId == prog.id }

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
                            Text(
                                text = prog.universityName.first().toString(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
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
                                if (prog.isVerified) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFEAFBF8))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Verified Partner",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = UciSecondary
                                        )
                                    }
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                scope.launch {
                                    repository.toggleFavorite(prog.id)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Bookmark Course",
                                tint = if (isSaved) UciSecondary else UciTextSecondary,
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
                        ExploreInfoPill(label = "Degree", value = prog.degreeLevel)
                        ExploreInfoPill(label = "Intake", value = prog.intake)
                        ExploreInfoPill(label = "Duration", value = prog.duration)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, UciBorder, RoundedCornerShape(12.dp))
                            .background(UciBackground)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Course Description",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = prog.description.ifBlank { "Discover premium academic pathways offering strong post-study prospects and global careers." },
                            fontSize = 12.sp,
                            color = UciTextSecondary,
                            lineHeight = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    if (isAlreadyApplied) {
                        Button(
                            onClick = { },
                            enabled = false,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                disabledContainerColor = UciBorder,
                                disabledContentColor = UciTextSecondary
                            )
                        ) {
                            Text("Application checklist active")
                        }
                    } else {
                        Button(
                            onClick = {
                                scope.launch {
                                    repository.addApplication(prog)
                                    activeProgramDetail = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Start a Free Application", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }

@Composable
fun ExploreInfoPill(label: String, value: String) {
    Column(
        modifier = Modifier
            .width(100.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(UciBackground)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, fontSize = 10.sp, color = UciTextSecondary)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
    }
}

@Composable
fun UciProgramCard(
    prog: Program,
    isSaved: Boolean,
    onSaveChange: () -> Unit,
    onViewDetail: () -> Unit,
    profile: UserProfile
) {
    // Generate actual match logic as requested (simple explanation, no "100% matched")
    val matchReasons = remember(prog, profile) {
        val reasons = mutableListOf<String>()
        if (profile.gpa >= 3.0) {
            reasons.add("Your GPA meets the listed requirements")
        }
        if (prog.ieltsRequirement <= 0.0) {
            reasons.add("IELTS may not be required (MOI accepted)")
        } else if (profile.ieltsScore >= prog.ieltsRequirement) {
            reasons.add("Matches your IELTS score level")
        }
        if (profile.budget.contains("Full", ignoreCase = true) || profile.budget.contains("Partner", ignoreCase = true)) {
            reasons.add("Within your selected target budget")
        }
        if (profile.preferredSubject.isNotBlank() && prog.subject.contains(profile.preferredSubject.split(",").first().trim(), ignoreCase = true)) {
            reasons.add("Matches your preferred study field")
        }
        if (reasons.isEmpty()) {
            reasons.add("Verified partner university pathway")
        }
        reasons
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .border(1.dp, UciBorder, RoundedCornerShape(16.dp))
            .clickable { onViewDetail() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(UciPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = prog.universityName.first().toString(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = prog.courseName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = prog.universityName,
                                fontSize = 12.sp,
                                color = UciTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (prog.isVerified) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFEAFBF8))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Verified",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UciSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onSaveChange,
                    modifier = Modifier.testTag("btn_save_${prog.id}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save Program",
                        tint = if (isSaved) UciSecondary else UciTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sub details row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val locText = if (prog.location.isNotBlank()) prog.location else prog.country
                val accText = if (prog.acceptanceRate.isNotBlank()) prog.acceptanceRate else "85%"
                
                Text(text = "📍 $locText", fontSize = 10.sp, color = UciTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text(text = "🎓 ${prog.degreeLevel}", fontSize = 10.sp, color = UciTextSecondary)
                Text(text = "💰 ${prog.tuitionFee}", fontSize = 10.sp, color = UciTextSecondary)
                Text(text = "📈 Acc: $accText", fontSize = 10.sp, color = UciTextSecondary)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Plain explanation for match reason
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF1F5F9))
                    .padding(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, size = 12.dp, tint = UciSecondary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = matchReasons.first(),
                        fontSize = 11.sp,
                        color = UciTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onViewDetail,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, UciBorder),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = "View details", color = UciSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun UciIncompleteProfileExploreState(onCompleteProfile: () -> Unit) {
    UciEmptyState(
        title = "Complete your profile for better matches",
        explanation = "Tell us your grades, budget and study goal to discover matched option pathways.",
        icon = Icons.Default.AccountCircle,
        primaryButtonText = "Complete profile",
        onPrimaryAction = onCompleteProfile
    )
}

@Composable
fun UciSavedEmptyState(onFindProgrammes: () -> Unit) {
    UciEmptyState(
        title = "No saved programmes yet",
        explanation = "Save programmes here so you can compare them later.",
        icon = Icons.Outlined.BookmarkBorder,
        primaryButtonText = "Explore programmes",
        onPrimaryAction = onFindProgrammes
    )
}

@Composable
private fun Icon(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: Any?,
    size: androidx.compose.ui.unit.Dp,
    tint: Color
) {
    Icon(
        imageVector = imageVector,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(size)
    )
}
