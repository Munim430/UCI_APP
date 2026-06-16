package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Application
import com.example.data.UciRepository
import com.example.ui.components.UciLogoSymbol
import com.example.ui.components.ApplicationTrackerLottie
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplicationsScreen(
    repository: UciRepository
) {
    val applications by repository.applications.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UciBackground)
            .testTag("applications_screen")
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
                        .background(UciSecondary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Assignment,
                        contentDescription = null,
                        tint = UciSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "My Admissions Tracker",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = UciPrimary
                    )
                    Text(
                        text = "9-stage real-time vertical application workflow",
                        fontSize = 11.sp,
                        color = UciTextSecondary
                    )
                }
            }

            val currentUserEmail by repository.currentUserEmail.collectAsState()
            if (currentUserEmail == "guest.student@uci.org") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .border(1.dp, UciSecondary.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = UciSecondary.copy(alpha = 0.05f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = UciSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Guest Active — Account Required",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = UciPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Link your account to track real-time admissions milestones, submit documents, and secure counselor assignments.",
                                fontSize = 11.sp,
                                color = UciTextSecondary,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            if (applications.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.HourglassBottom,
                        contentDescription = null,
                        tint = UciTextSecondary.copy(alpha = 0.3f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No active applications, matching index empty",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UciPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Browse pre-verified partner programs in the Discover panel and press 'Apply Free' to establish your tracking timeline.",
                        fontSize = 12.sp,
                        color = UciTextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(applications) { app ->
                        ApplicationTrackerItemCard(app = app)
                    }
                }
            }
        }
    }
}

@Composable
fun ApplicationTrackerItemCard(app: Application) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, UciBorder, RoundedCornerShape(24.dp))
            .testTag("application_tracker_card_${app.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // University info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.universityName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = UciPrimary
                    )
                    Text(
                        text = "${app.courseName} — ${app.country}",
                        fontSize = 12.sp,
                        color = UciSecondary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stage progress status card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = UciBackground),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Matching Current Stage: ${app.getStageName()}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciPrimary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(UciAccent.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "Stage ${app.statusStage} of 9",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = UciAccent
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = app.getStageDescription(),
                        fontSize = 11.sp,
                        color = UciTextSecondary,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    HorizontalDivider(color = UciBorder, thickness = 1.dp)
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Last updated", fontSize = 9.sp, color = UciTextSecondary, fontWeight = FontWeight.Bold)
                            Text(app.lastUpdate, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Next action item", fontSize = 9.sp, color = UciTextSecondary, fontWeight = FontWeight.Bold)
                            Text(app.nextAction, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UciSecondary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Pathao-style vertical 9-stage tracker timeline
            Text(
                text = "Academic Tracking Lifecycle",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = UciPrimary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Dynamic stages array
            val stages = listOf(
                "Application started",
                "Documents checked",
                "Assessment prepared",
                "University application prepared",
                "Submitted",
                "Waiting for result",
                "Offer received",
                "Visa file started",
                "Final decision"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp)
            ) {
                stages.forEachIndexed { index, name ->
                    val stageNum = index + 1
                    val isCompleted = stageNum < app.statusStage
                    val isActive = stageNum == app.statusStage
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Timeline Vertical Bullet indicator
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(28.dp)
                                .padding(top = 2.dp)
                        ) {
                            if (isActive) {
                                ApplicationTrackerLottie(
                                    pulseColor = UciAccent,
                                    size = 10.dp,
                                    modifier = Modifier.size(24.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isCompleted) UciTertiary else UciBorder
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isCompleted) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                            
                            // Line connecting bullets (omit on the last step)
                            if (index < stages.size - 1) {
                                Spacer(
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .width(2.dp)
                                        .height(34.dp)
                                        .background(if (stageNum < app.statusStage) UciTertiary else UciBorder)
                                )
                            }
                        }

                        // Label and Subtext Metadata for high transparency
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${stageNum}. $name",
                                fontSize = 12.5.sp,
                                fontWeight = if (isActive || isCompleted) FontWeight.Bold else FontWeight.Medium,
                                color = when {
                                    isCompleted -> UciPrimary
                                    isActive -> UciAccent
                                    else -> UciTextSecondary.copy(alpha = 0.5f)
                                }
                            )

                            // Status Details + Actual execution Date
                            if (isCompleted) {
                                Text(
                                    text = "✓ Stage cleared successfully • Verified on ${app.lastUpdate}",
                                    fontSize = 10.sp,
                                    color = UciTertiary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 1.dp)
                                )
                            } else if (isActive) {
                                Text(
                                    text = "⚡ Current Live Stage • Next Action item: ${app.nextAction}",
                                    fontSize = 10.sp,
                                    color = UciAccent,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(top = 1.dp)
                                )
                            } else {
                                Text(
                                    text = "○ Scheduled task • Pending previous phases completion",
                                    fontSize = 9.sp,
                                    color = UciTextSecondary.copy(alpha = 0.5f),
                                    modifier = Modifier.padding(top = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
            
            if (app.remarks.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = UciSecondary.copy(alpha = 0.05f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Official remarks from counselor", fontSize = 10.sp, color = UciSecondary, fontWeight = FontWeight.Bold)
                        Text(
                            text = app.remarks,
                            fontSize = 11.sp,
                            color = UciTextSecondary,
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
