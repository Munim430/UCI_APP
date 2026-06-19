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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsScreen(
    repository: UciRepository
) {
    val documents by repository.documents.collectAsState()
    val profile by repository.userProfile.collectAsState()
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(0) } // 0 = My Documents, 1 = Requirements

    // Dialog state for selecting file mock names
    var showUploadDialogForType by remember { mutableStateOf<DocumentType?>(null) }
    var selectedFileOption by remember { mutableStateOf("") }

    // Dynamic country and study level
    val country = if (profile.intendedCountry.isNotBlank()) profile.intendedCountry else "South Korea"
    val level = if (profile.educationLevel.isNotBlank()) profile.educationLevel else "Bachelor"

    val dynamicRequiredDocs = remember(country, level) {
        DestinationRulesEngine.determineRequiredDocuments(country, level)
    }

    // Map each document type to user-friendly list info
    val docTypeDetails = remember {
        mapOf(
            DocumentType.PASSPORT to Triple(
                "Original Passport Scan",
                "Passport must be valid for at least 6 months. Must show biometric page borders clearly.",
                listOf("Passport")
            ),
            DocumentType.TRANSCRIPT to Triple(
                "Academic Transcripts",
                "SSC, HSC or Bachelor official academic transcript/mark sheet scans.",
                listOf("SSC Mark Sheet", "HSC Mark Sheet", "Bachelor Mark Sheet")
            ),
            DocumentType.CERTIFICATE to Triple(
                "Academic Certificates",
                "Official board pass certificates, degree scrolls, or verified local Apostille documents.",
                listOf("SSC Certificate", "HSC Certificate", "Bachelor Certificate", "SSC Apostille", "HSC Apostille", "Bachelor Apostille")
            ),
            DocumentType.FINANCIAL_PROOF to Triple(
                "Financial Proof & Solvency",
                "Official bank solvencies, active sponsor details, or family relationship registries.",
                listOf("Bank Solvency Certificate", "Bank Statement", "Sponsor TIN", "Family Certificate", "Sponsor Trade License", "Salary Certificate")
            ),
            DocumentType.LANGUAGE_CERTIFICATE to Triple(
                "Language Test Certs",
                "Certified IELTS, TOEFL, or English Medium of Instruction (MOI) testimonial papers.",
                listOf("IELTS Certificate", "TOEFL Certificate")
            ),
            DocumentType.SOP to Triple(
                "Statement of Purpose (SOP)",
                "Explain your motivation, academic backgrounds, and target career interests clearly.",
                listOf("Statement of Purpose (SOP)")
            ),
            DocumentType.PHOTO to Triple(
                "Photographs",
                "Recent passport-size photo. Must use a clean white backdrop.",
                listOf("Passport-size photographs", "35x45 mm photographs", "White-background photo requirement")
            ),
            DocumentType.OTHER to Triple(
                "Supportive Documents",
                "Any other affidavits, birth certificates, work experience portfolios, or recommendations.",
                listOf("Birth Certificate", "NID with English Translation", "General Affidavit")
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UciBackground)
            .testTag("documents_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // Header Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UciSurface)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Academic Vault",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = UciPrimary,
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Upload and verify your academic transcripts, certificates and personal documents.",
                    fontSize = 13.sp,
                    color = UciTextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                // Vault Tab Selector
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = UciSecondary,
                    divider = { HorizontalDivider(color = UciBorder, thickness = 1.dp) }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("My Documents", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium, fontSize = 14.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Requirements Checklist", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium, fontSize = 14.sp) }
                    )
                }
            }

            if (selectedTab == 0) {
                // MY DOCUMENTS TAB
                val verifiedCount = documents.count { it.status == DocumentStatus.VERIFIED }
                val totalDocTypes = DocumentType.values().size

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    // Vault Status Summary Panel (A to G requirements)
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, UciBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Academic Vault Status",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UciPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // Progress display
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "$verifiedCount of $totalDocTypes folders verified",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = UciTextSecondary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = { verifiedCount.toFloat() / totalDocTypes.toFloat() },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                            color = UciSecondary,
                                            trackColor = UciBorder
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "💡 Safe storage: All documents are encrypted in our private servers and solely shared with verified partner admissions panels.",
                                    fontSize = 11.sp,
                                    color = UciTextSecondary,
                                    lineHeight = 16.sp,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    // Display list of 8 core Document Types with dynamic country checklists
                    items(DocumentType.values()) { type ->
                        val matchedDoc = documents.find { it.type == type }
                        val (title, placeholderInfo, matchedRequirements) = docTypeDetails[type] ?: Triple(
                            type.displayName,
                            "Verify details securely.",
                            emptyList()
                        )

                        // Check which subset of actual country requirements match this folder
                        val specificChecklistDocs = matchedRequirements.filter { it in dynamicRequiredDocs }

                        if (specificChecklistDocs.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 8.dp)
                                    .border(1.dp, UciBorder, RoundedCornerShape(16.dp))
                                    .testTag("doc_card_${type.name}"),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = title,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = UciPrimary
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = placeholderInfo,
                                                fontSize = 11.sp,
                                                color = UciTextSecondary,
                                                lineHeight = 16.sp
                                            )
                                        }

                                        // Humanized status label
                                        val status = matchedDoc?.status ?: DocumentStatus.MISSING
                                        UciDocumentStatusBadge(status)
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = UciBorder)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Display required parameters
                                    Text(
                                        text = "Requirements for $country:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UciSecondary
                                    )
                                    specificChecklistDocs.forEach { rule ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = if (matchedDoc?.status == DocumentStatus.VERIFIED) UciSecondary else UciTextSecondary.copy(alpha = 0.5f),
                                                size = 12.dp
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = rule,
                                                fontSize = 11.sp,
                                                color = UciTextSecondary
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Render based on current upload state
                                    val status = matchedDoc?.status ?: DocumentStatus.MISSING
                                    when (status) {
                                        DocumentStatus.MISSING -> {
                                            Button(
                                                onClick = { showUploadDialogForType = type },
                                                colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(36.dp)
                                                    .testTag("btn_upload_doc_${type.name}")
                                            ) {
                                                Icon(Icons.Default.CloudUpload, contentDescription = null, size = 14.dp, tint = Color.White)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Upload File", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        DocumentStatus.UPLOADED, DocumentStatus.CHECKING -> {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFF1F5F9))
                                                    .padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.HourglassEmpty, contentDescription = null, size = 14.dp, tint = UciTextSecondary)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = matchedDoc?.name ?: "document_upload.pdf",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = UciPrimary
                                                    )
                                                    Text(
                                                        text = "Reviewing... Our compliance team is verifying this document.",
                                                        fontSize = 10.sp,
                                                        color = UciTextSecondary
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { repository.deleteDocument(type) },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete", size = 14.dp, tint = Color(0xFFEF4444))
                                                }
                                            }
                                        }
                                        DocumentStatus.VERIFIED -> {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFEAFBF8))
                                                    .padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.VerifiedUser, contentDescription = null, size = 14.dp, tint = UciSecondary)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = matchedDoc?.name ?: "dossier_vault_verified.pdf",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = UciSecondary
                                                    )
                                                    Text(
                                                        text = "Verified on ${matchedDoc?.uploadedAt ?: "Recent"}",
                                                        fontSize = 10.sp,
                                                        color = UciSecondary
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { repository.deleteDocument(type) },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete", size = 14.dp, tint = Color(0xFFEF4444))
                                                }
                                            }
                                        }
                                        else -> {
                                            // Problem states
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFFFFBEB))
                                                    .padding(10.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.Warning, contentDescription = null, size = 14.dp, tint = Color(0xFFF59E0B))
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "Under manual review / needs attention",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFFB45309)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = matchedDoc?.remarks ?: "Please re-upload showing complete document borders.",
                                                    fontSize = 11.sp,
                                                    color = Color(0xFFB45309)
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Button(
                                                    onClick = { showUploadDialogForType = type },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                                                    shape = RoundedCornerShape(6.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(32.dp)
                                                ) {
                                                    Text("Re-upload clear document", fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // REQUIREMENTS TAB
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, UciBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Map, contentDescription = null, size = 18.dp, tint = UciSecondary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Destination: $country",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UciPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = DestinationRulesEngine.getRuleDescription(country),
                                    fontSize = 12.sp,
                                    color = UciTextSecondary,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Comprehensive Documents Checklist ($country · $level Level)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciPrimary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    items(dynamicRequiredDocs) { docItem ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, UciBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val isChecked = false // Visual design checklist indicator
                                Icon(
                                    imageVector = if (isChecked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isChecked) UciSecondary else UciTextSecondary.copy(alpha = 0.5f)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = docItem,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = UciPrimary
                                    )
                                    Text(
                                        text = "A sovereign requirement for verified $country student files.",
                                        fontSize = 11.sp,
                                        color = UciTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Upload dialog mimicking structured local files
        if (showUploadDialogForType != null) {
            val type = showUploadDialogForType!!
            var inputFileName by remember { mutableStateOf("${type.name.lowercase()}_munim.pdf") }

            AlertDialog(
                onDismissRequest = { showUploadDialogForType = null },
                title = { Text("Upload ${type.displayName}", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Please enter document filename or choose simulated scan.",
                            fontSize = 12.sp,
                            color = UciTextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = inputFileName,
                            onValueChange = { inputFileName = it },
                            label = { Text("Filename") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            scope.launch {
                                repository.uploadDocument(type, inputFileName)
                                showUploadDialogForType = null
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = UciSecondary)
                    ) {
                        Text("Confirm Secure Upload")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showUploadDialogForType = null }) {
                        Text("Cancel")
                    }
                },
                containerColor = Color.White
            )
        }
    }
}

@Composable
fun UciDocumentStatusBadge(status: DocumentStatus) {
    val (backColor, textColor, text) = when (status) {
        DocumentStatus.MISSING -> Triple(Color(0xFFF1F5F9), UciTextSecondary, "Missing")
        DocumentStatus.UPLOADED -> Triple(Color(0xFFE2E8F0), UciPrimary, "Pending Review")
        DocumentStatus.CHECKING -> Triple(Color(0xFFFEF3C7), Color(0xFFD97706), "Reviewing...")
        DocumentStatus.VERIFIED -> Triple(Color(0xFFEAFBF8), UciSecondary, "Verified ✅")
        else -> Triple(Color(0xFFFEE2E2), Color(0xFFEF4444), "Action Needed")
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(backColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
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
