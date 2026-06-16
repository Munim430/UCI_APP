package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    repository: UciRepository
) {
    val allPrograms by repository.programs.collectAsState()
    val favoriteProgramsList by repository.favoritePrograms.collectAsState(initial = emptyList())
    val applications by repository.applications.collectAsState()
    val scope = rememberCoroutineScope()

    // Detailed program view modal
    var activeProgramDetail by remember { mutableStateOf<Program?>(null) }

    // Map favorite IDs to full Program objects
    val favoritedPrograms = allPrograms.filter { prog ->
        favoriteProgramsList.any { it.programId == prog.id }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UciBackground)
            .testTag("favorites_screen")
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
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEF4444).copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Curated Tracks",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = UciPrimary
                    )
                    Text(
                        text = "Your bookmarked universities and academic routes",
                        fontSize = 11.sp,
                        color = UciTextSecondary
                    )
                }
            }

            if (favoritedPrograms.isEmpty()) {
                // Empty state placeholder following frontend guidelines
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = "No bookmarks",
                            tint = UciBorder,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No saved programs yet",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = UciPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Explore educational tracks on the Home screen and tap the heart icon to start pinning programs to your personal roadmap.",
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            color = UciTextSecondary,
                            lineHeight = 18.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    item {
                        Text(
                            text = "Your Saved Shortlist (${favoritedPrograms.size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciTextSecondary,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp)
                        )
                    }

                    items(favoritedPrograms, key = { it.id }) { prog ->
                        val isApplied = applications.any { it.programId == prog.id }
                        
                        // Render full ProgramListItemCard customized
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 8.dp)
                                .border(1.dp, UciBorder, RoundedCornerShape(20.dp))
                                .clickable { activeProgramDetail = prog }
                                .testTag("favorite_item_card_${prog.id}"),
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
                                            text = prog.universityName,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = UciPrimary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = prog.courseName,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Black,
                                            color = UciSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    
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
                                            Text(prog.country, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = UciSecondary)
                                        }

                                        IconButton(
                                            onClick = {
                                                scope.launch {
                                                    repository.toggleFavorite(prog.id)
                                                }
                                            },
                                            modifier = Modifier
                                                .size(28.dp)
                                                .testTag("btn_fav_remove_${prog.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Favorite,
                                                contentDescription = "Remove Favorite",
                                                tint = Color(0xFFEF4444),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.School, contentDescription = null, tint = UciTextSecondary, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(prog.degreeLevel, fontSize = 11.sp, color = UciTextSecondary)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Payment, contentDescription = null, tint = UciTextSecondary, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(prog.tuitionFee, fontSize = 11.sp, color = UciTextSecondary)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Language, contentDescription = null, tint = UciTextSecondary, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            if (prog.ieltsRequirement <= 0.0) "MOI Accepted" else "IELTS ${prog.ieltsRequirement}",
                                            fontSize = 11.sp,
                                            color = UciTextSecondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = UciBorder, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Avg matching rate: 94%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UciTertiary
                                    )
                                    
                                    if (isApplied) {
                                        Button(
                                            onClick = { },
                                            enabled = false,
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                disabledContainerColor = UciBorder.copy(alpha = 0.5f),
                                                disabledContentColor = UciTextSecondary
                                            ),
                                            modifier = Modifier.height(36.dp)
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Applied", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Button(
                                            onClick = {
                                                repository.addApplication(prog)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                                            modifier = Modifier
                                                .height(36.dp)
                                                .testTag("apply_favorite_btn_${prog.id}")
                                        ) {
                                            Text("Apply Now", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Program detail dialog definition
        if (activeProgramDetail != null) {
            val prog = activeProgramDetail!!
            val isAlreadyApplied = applications.any { it.programId == prog.id }
            val isFav = favoriteProgramsList.any { it.programId == prog.id }

            AlertDialog(
                onDismissRequest = { activeProgramDetail = null },
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Course Curriculum Info",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciPrimary
                        )
                        IconButton(
                            onClick = {
                                scope.launch {
                                    repository.toggleFavorite(prog.id)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFav) Color(0xFFEF4444) else UciTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = prog.universityName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = UciTextSecondary
                        )
                        Text(
                            text = prog.courseName,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = UciSecondary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Tags
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            DetailTagItem(label = prog.country, icon = Icons.Default.Place)
                            DetailTagItem(label = "IELTS ${prog.ieltsRequirement}", icon = Icons.Default.Language)
                            DetailTagItem(label = prog.degreeLevel, icon = Icons.Default.School)
                        }

                        LabeledValueRow(label = "Study Tuition", value = prog.tuitionFee)
                        LabeledValueRow(label = "Intake Dates", value = prog.intake)
                        LabeledValueRow(label = "Academic Sector", value = prog.subject)

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Pre-Matching Requirements",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = UciPrimary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Card(
                            colors = CardDefaults.cardColors(containerColor = UciBackground),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                RequirementBullet(text = "Completion of Senior Secondary high school credentials")
                                RequirementBullet(text = "Verified score of IELTS ${prog.ieltsRequirement} or structural English MOI letter")
                                RequirementBullet(text = "Valid passport scan uploaded to secure Academic Vault")
                            }
                        }
                    }
                },
                confirmButton = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { activeProgramDetail = null }) {
                            Text("Dismiss", color = UciTextSecondary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (isAlreadyApplied) {
                            Button(
                                onClick = {},
                                enabled = false,
                                colors = ButtonDefaults.buttonColors(
                                    disabledContainerColor = UciBorder,
                                    disabledContentColor = UciTextSecondary
                                )
                            ) {
                                Text("Applied")
                            }
                        } else {
                            Button(
                                onClick = {
                                    repository.addApplication(prog)
                                    activeProgramDetail = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = UciSecondary)
                            ) {
                                Text("Apply now")
                            }
                        }
                    }
                },
                containerColor = Color.White
            )
        }
    }
}

@Composable
private fun RequirementBullet(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text("• ", fontWeight = FontWeight.Bold, color = UciSecondary)
        Text(text, fontSize = 11.sp, color = UciPrimary, lineHeight = 16.sp)
    }
}

@Composable
private fun DetailTagItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(UciSecondary.copy(alpha = 0.08f))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = UciSecondary, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = UciSecondary)
        }
    }
}

@Composable
private fun LabeledValueRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(label, fontSize = 10.sp, color = UciTextSecondary, fontWeight = FontWeight.Bold)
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
