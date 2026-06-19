package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.example.data.Application
import com.example.data.UciRepository
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ApplicationsScreen(
    repository: UciRepository
) {
    val applications by repository.applications.collectAsState()
    val currentUserEmail by repository.currentUserEmail.collectAsState()
    val isGuest = currentUserEmail == "guest.student@uci.org"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UciBackground)
            .testTag("journey_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // Header Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UciSurface)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Text(
                    text = "My Journey",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = UciPrimary,
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Track your university milestones and enrollment stages in real time.",
                    fontSize = 13.sp,
                    color = UciTextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (isGuest) {
                // GUEST MODE
                UciGuestAdmissionsState(onRegister = {
                    // Navigate or trigger signUp/signIn
                })
            } else if (applications.isEmpty()) {
                // NO ACTIVE APPLICATION STATE
                UciNoApplicationsState(onExplore = {
                    // Navigate to explore
                })
            } else {
                // ACTIVE APPLICATION STATE
                var selectedAppIndex by remember { mutableStateOf(0) }
                val activeApp = applications.getOrNull(selectedAppIndex) ?: applications.first()

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    // Application switcher (Chips Row) if multiple applications
                    if (applications.size > 1) {
                        item {
                            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
                                Text(
                                    text = "Select application to track:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UciTextSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    applications.forEachIndexed { idx, app ->
                                        val isSel = idx == selectedAppIndex
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (isSel) UciSecondary else Color.White,
                                            border = BorderStroke(1.dp, if (isSel) UciSecondary else UciBorder),
                                            modifier = Modifier
                                                .clickable { selectedAppIndex = idx }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = app.universityName.split(" ").firstOrNull() ?: app.universityName,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSel) Color.White else UciTextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Selected program display panel
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                                .border(1.dp, UciBorder, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(UciPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = activeApp.universityName.first().toString(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            activeApp.courseName,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = UciPrimary
                                        )
                                        Text(
                                            "${activeApp.universityName} • ${activeApp.country}",
                                            fontSize = 12.sp,
                                            color = UciTextSecondary
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = UciBorder)
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("CURRENT TIMELINE STATUS", fontSize = 9.sp, color = UciTextSecondary, fontWeight = FontWeight.Bold)
                                        Text(activeApp.getStageName(), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = UciSecondary)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("NEXT ACTION REQUIRED", fontSize = 9.sp, color = UciTextSecondary, fontWeight = FontWeight.Bold)
                                        Text(activeApp.nextAction, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                                    }
                                }
                            }
                        }
                    }

                    // 9-Stage vertical timeline panel
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .border(1.dp, UciBorder, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Required Milestone Checklist",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UciPrimary,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                val stages = listOf(
                                    "Application started" to "Base student profile synced with admissions team.",
                                    "Documents checked" to "Mandatory transcripts and scans checked for integrity.",
                                    "Assessment prepared" to "Evaluating file alignment with university guidelines.",
                                    "University application prepared" to "Securing and package compilation complete.",
                                    "Submitted to University" to "Application dossiers officially sent for review.",
                                    "Waiting for admissions result" to "University board reviews files (usually 4-8 weeks).",
                                    "Official offer received" to "Letter of offer issued to verified candidate.",
                                    "Visa support filing" to "Affidavits, bank solvency slots and health checks active.",
                                    "Sovereign flight enrollment" to "Visa successfully verified. Enrollment final!"
                                )

                                stages.forEachIndexed { index, pair ->
                                    val stageNum = index + 1
                                    val isCompleted = stageNum < activeApp.statusStage
                                    val isActive = stageNum == activeApp.statusStage
                                    val title = pair.first
                                    val info = pair.second

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        // Visual bullet marker
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.width(32.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            isCompleted -> UciSecondary.copy(alpha = 0.15f)
                                                            isActive -> UciSecondary
                                                            else -> Color(0xFFF1F5F9)
                                                        }
                                                    )
                                                    .border(
                                                        2.dp,
                                                        if (isActive || isCompleted) UciSecondary else UciBorder,
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isCompleted) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        size = 12.dp,
                                                        tint = UciSecondary
                                                    )
                                                } else if (isActive) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(Color.White)
                                                    )
                                                }
                                            }

                                            // Connector vertical line
                                            if (index < stages.size - 1) {
                                                Spacer(
                                                    modifier = Modifier
                                                        .padding(vertical = 4.dp)
                                                        .width(2.dp)
                                                        .height(44.dp)
                                                        .background(if (stageNum < activeApp.statusStage) UciSecondary else UciBorder)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        // Text parameters details
                                        Column(modifier = Modifier.weight(1f).padding(bottom = 12.dp)) {
                                            Text(
                                                text = "${stageNum}. $title",
                                                fontSize = 14.sp,
                                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                                                color = if (isActive || isCompleted) UciPrimary else UciTextSecondary.copy(alpha = 0.6f)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = if (isActive) "⚡ Next step: ${activeApp.nextAction}. $info" else info,
                                                fontSize = 11.sp,
                                                color = if (isActive) UciSecondary else UciTextSecondary,
                                                lineHeight = 16.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Administrative remarks
                    if (activeApp.remarks.isNotBlank()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                                    .border(1.dp, UciBorder, RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Official Advisor Remarks",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UciSecondary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = activeApp.remarks,
                                        fontSize = 11.sp,
                                        color = UciTextSecondary,
                                        lineHeight = 16.sp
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

@Composable
fun UciGuestAdmissionsState(onRegister: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = UciBorder,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Tracking timeline locked",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = UciPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Join UCI as a registered student to record milestones, submit academic portfolios and secure personal advisory files.",
                textAlign = TextAlign.Center,
                fontSize = 13.sp,
                color = UciTextSecondary,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onRegister,
                colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Join UCI Student Registry", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun UciNoApplicationsState(onExplore: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.DirectionsRun,
                contentDescription = null,
                tint = UciBorder,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Start your study abroad journey",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = UciPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Explore verified university options. Once you initiate your application, your active 9-stage tracking timeline will securely render here.",
                textAlign = TextAlign.Center,
                fontSize = 13.sp,
                color = UciTextSecondary,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onExplore,
                colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("btn_explore_programmes_empty_journey")
            ) {
                Text("Explore programmes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun Icon(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: Any?,
    size: androidx.compose.ui.unit.Dp,
    tint: Color = Color.Unspecified
) {
    Icon(
        imageVector = imageVector,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(size)
    )
}
