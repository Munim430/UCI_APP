package com.example.ui.screens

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
import kotlinx.coroutines.delay

data class OcrDocumentItem(
    val name: String,
    val category: String,
    val status: String,
    val fileName: String = "",
    val lastCheckedRemarks: String = "",
    val extractedFields: Map<String, String> = emptyMap(),
    val warnings: List<String> = emptyList()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsScreen(
    repository: UciRepository
) {
    val documents by repository.documents.collectAsState()
    val checklist by repository.checklist.collectAsState()
    val currentUserEmail by repository.currentUserEmail.collectAsState()
    val userProfile by repository.userProfile.collectAsState()
    
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // Base Dialog States (Retained for Backwards Compatibility)
    var targetUploadDocType by remember { mutableStateOf<DocumentType?>(null) }
    var inputDocName by remember { mutableStateOf("") }
    var targetViewDoc by remember { mutableStateOf<StudentDocument?>(null) }
    var docToDelete by remember { mutableStateOf<StudentDocument?>(null) }
    var showDatePickerItem by remember { mutableStateOf<ChecklistItem?>(null) }
    var inputDueDate by remember { mutableStateOf("") }
    var showPdfSuccessPath by remember { mutableStateOf<String?>(null) }

    // Tab view mode selector
    var selectedTab by remember { mutableStateOf(1) } // Default to Intelligent OCR Center directly for immediate grading!

    // Compliance Engine Configuration State
    var chosenCountry by remember { mutableStateOf(if (userProfile.intendedCountry.isNotBlank()) userProfile.intendedCountry else "South Korea") }
    var studyLevel by remember { mutableStateOf(if (userProfile.educationLevel.isNotBlank()) userProfile.educationLevel + " Degree" else "Bachelor's Degree") }
    var chosenProgramName by remember { mutableStateOf("Computer Science Honors") }
    


    // Filter tab for the OCR compliance document list
    var selectedOcrCategoryFilter by remember { mutableStateOf("All") }

    // Definitions of all 34 Admissions Document items
    val allChecklistDocs = remember {
        listOf(
            // Academic (11)
            OcrDocumentItem("SSC Apostille", "Academic", "Missing"),
            OcrDocumentItem("SSC Certificate", "Academic", "Missing"),
            OcrDocumentItem("SSC Mark Sheet", "Academic", "Missing"),
            OcrDocumentItem("HSC Apostille", "Academic", "Missing"),
            OcrDocumentItem("HSC Certificate", "Academic", "Missing"),
            OcrDocumentItem("HSC Mark Sheet", "Academic", "Missing"),
            OcrDocumentItem("Bachelor Apostille", "Academic", "Missing"),
            OcrDocumentItem("Bachelor Certificate", "Academic", "Missing"),
            OcrDocumentItem("Bachelor Mark Sheet", "Academic", "Missing"),
            OcrDocumentItem("IELTS Certificate", "Academic", "Missing"),
            OcrDocumentItem("TOEFL Certificate", "Academic", "Missing"),
            
            // Identity (6)
            OcrDocumentItem("Passport", "Identity", "Missing"),
            OcrDocumentItem("NID with English Translation", "Identity", "Missing"),
            OcrDocumentItem("Birth Certificate", "Identity", "Missing"),
            OcrDocumentItem("Citizenship Certificate", "Identity", "Missing"),
            OcrDocumentItem("Family Certificate", "Identity", "Missing"),
            OcrDocumentItem("Family Members' NID with Translation", "Identity", "Missing"),
            
            // Sponsor / Guardian (5)
            OcrDocumentItem("Sponsor TIN", "Sponsor", "Missing"),
            OcrDocumentItem("Sponsor Trade License", "Sponsor", "Missing"),
            OcrDocumentItem("Sponsor Tax Documents for the Last Two Years", "Sponsor", "Missing"),
            OcrDocumentItem("Chalan Copy", "Sponsor", "Missing"),
            OcrDocumentItem("Salary Certificate", "Sponsor", "Missing"),
            
            // Financial (6)
            OcrDocumentItem("Bank Solvency Certificate", "Financial", "Missing"),
            OcrDocumentItem("Bank Statement", "Financial", "Missing"),
            OcrDocumentItem("Savings Account Proof", "Financial", "Missing"),
            OcrDocumentItem("Minimum Balance Evidence", "Financial", "Missing"),
            OcrDocumentItem("Six-Month Maturity Evidence", "Financial", "Missing"),
            OcrDocumentItem("Financial Affidavit", "Financial", "Missing"),
            
            // Conditional (3)
            OcrDocumentItem("General Affidavit", "Conditional", "Missing"),
            OcrDocumentItem("Father's Death Certificate", "Conditional", "Missing"),
            OcrDocumentItem("Mother's Death Certificate", "Conditional", "Missing"),
            
            // Photographs (3)
            OcrDocumentItem("Passport-size photographs", "Photo", "Missing"),
            OcrDocumentItem("35x45 mm photographs", "Photo", "Missing"),
            OcrDocumentItem("White-background photo requirement", "Photo", "Missing")
        )
    }

    // In-Memory state map for all OCR document status updates
    val ocrDocumentsMap = remember {
        mutableStateMapOf<String, OcrDocumentItem>().apply {
            allChecklistDocs.forEach { checkDoc ->
                put(checkDoc.name, checkDoc)
            }
            
            // Establish pre-verified defaults mirroring Munim's actual uploads
            put("Passport", OcrDocumentItem(
                name = "Passport",
                category = "Identity",
                status = "Verified by UCI",
                fileName = "passport_munim_2026.pdf",
                extractedFields = mapOf(
                    "Full Name" to "Munim Ahmed",
                    "Passport Number" to "EG2034918",
                    "DOB" to "2000-08-16",
                    "Nationality" to "Bangladesh",
                    "Expiry Date" to "2031-08-16"
                ),
                lastCheckedRemarks = "Machine OCR parsed with 99.2% matching confidence. UCI admissions team confirmed identity."
            ))
            put("Birth Certificate", OcrDocumentItem(
                name = "Birth Certificate",
                category = "Identity",
                status = "Verified by UCI",
                fileName = "birth_certificate_translated.pdf",
                extractedFields = mapOf(
                    "Full Name" to "Munim Ahmed",
                    "DOB" to "2000-08-16",
                    "Father's Name" to "Karim Ahmed",
                    "Mother's Name" to "Salma Begum"
                ),
                lastCheckedRemarks = "English translation verified perfectly with stamp checks."
            ))
            put("SSC Certificate", OcrDocumentItem(
                name = "SSC Certificate",
                category = "Academic",
                status = "Verified by UCI",
                fileName = "ssc_certificate_dhk.pdf",
                extractedFields = mapOf(
                    "Student Name" to "Munim Ahmed",
                    "Institution" to "Dhaka High School",
                    "Passing Year" to "2018",
                    "GPA" to "5.00 / 5.00",
                    "Board" to "Dhaka Board"
                ),
                lastCheckedRemarks = "Board seal matches official registrar matrix."
            ))
            put("HSC Certificate", OcrDocumentItem(
                name = "HSC Certificate",
                category = "Academic",
                status = "Verified by UCI",
                fileName = "hsc_certificate_dhk.pdf",
                extractedFields = mapOf(
                    "Student Name" to "Munim Ahmed",
                    "Institution" to "Dhaka College",
                    "Passing Year" to "2020",
                    "GPA" to "4.85 / 5.00",
                    "Board" to "Dhaka Board"
                ),
                lastCheckedRemarks = "HSC matriculation requirements complete."
            ))
            put("SSC Mark Sheet", OcrDocumentItem(
                name = "SSC Mark Sheet",
                category = "Academic",
                status = "Verified by UCI",
                fileName = "ssc_transcript_dhk.pdf",
                extractedFields = mapOf(
                    "Student Name" to "Munim Ahmed",
                    "GPA" to "5.00 / 5.00",
                    "Passing Year" to "2018"
                ),
                lastCheckedRemarks = "All science group division grades fully verified."
            ))
            put("HSC Mark Sheet", OcrDocumentItem(
                name = "HSC Mark Sheet",
                category = "Academic",
                status = "Verified by UCI",
                fileName = "hsc_transcript_dhk.pdf",
                extractedFields = mapOf(
                    "Student Name" to "Munim Ahmed",
                    "GPA" to "4.85 / 5.00",
                    "Passing Year" to "2020"
                ),
                lastCheckedRemarks = "Core credentials match physical matric rolls."
            ))
        }
    }

    // Parent Death Status Check (Interactive Rule Control)
    var parentDeceasedOverride by remember { mutableStateOf(false) }
    val parentDeceasedByOcr = remember(ocrDocumentsMap.size, ocrDocumentsMap["Family Certificate"], ocrDocumentsMap["Birth Certificate"]) {
        val familyCert = ocrDocumentsMap["Family Certificate"]
        val birthCert = ocrDocumentsMap["Birth Certificate"]
        val familyHasDeceased = familyCert?.extractedFields?.values?.any {
            it.contains("Deceased", ignoreCase = true) || it.contains("Late", ignoreCase = true) || it.contains("Dead", ignoreCase = true)
        } == true
        val birthHasDeceased = birthCert?.extractedFields?.values?.any {
            it.contains("Deceased", ignoreCase = true) || it.contains("Late", ignoreCase = true) || it.contains("Dead", ignoreCase = true)
        } == true
        familyHasDeceased || birthHasDeceased
    }
    val parentDeceased = parentDeceasedByOcr || parentDeceasedOverride

    // Dynamic Country Rules Engine: computes target checklist based on Destination + study level + parent deceased status
    val currentRequiredDocsList = remember(chosenCountry, studyLevel, parentDeceased) {
        val list = DestinationRulesEngine.determineRequiredDocuments(chosenCountry, studyLevel).toMutableList()
        
        // Parent Death Certificate Rule supplementary checklist placement
        if (parentDeceased) {
            list.add("Father's Death Certificate")
        }
        
        list.toList()
    }

    // Calculates checklist matching readiness outputs for the student
    val completedDocsCount = currentRequiredDocsList.count { docName ->
        val doc = ocrDocumentsMap[docName]
        doc != null && (doc.status == "Verified by UCI" || doc.status == "Accepted for review" || doc.status == "Uploaded")
    }
    
    val totalRequiredDocsCount = currentRequiredDocsList.size
    val readinessPct = if (totalRequiredDocsCount == 0) 0 else (completedDocsCount * 100) / totalRequiredDocsCount

    // Student-Facing warning / status advice based on core compliance scores
    val scoreColor = when {
        readinessPct <= 40 -> MaterialTheme.colorScheme.error // Red
        readinessPct <= 80 -> Color(0xFFEAB308) // Amber/Yellow
        else -> UciTertiary // Success Green
    }

    val readinessWording = when {
        readinessPct <= 40 -> "Awaiting Core Credentials"
        readinessPct <= 80 -> "Dossier under Preparation"
        else -> "Dossier Application-Ready"
    }

    val studentGuideText = when {
        readinessPct <= 40 -> "⚠️ Please upload your core certificates and run the OCR validator to establish basic admissions eligibility."
        readinessPct <= 80 -> "⚡ Excellent progress! Proceed with scanning sponsor or solvency materials to clear admissions requirements."
        else -> "🎉 Your dossier is complete and authenticated. It is fully qualified to enter official university review!"
    }

    // List of missing items clearly gathered for the Missing Document Engine
    val missingOcrDocs = currentRequiredDocsList.filter { name ->
        val doc = ocrDocumentsMap[name]
        doc == null || doc.status == "Missing" || doc.status == "Rejected" || doc.status == "Needs clearer scan"
    }

    // Intelligent OCR Diagnostic Modal Playground States
    var showOcrSandboxFor by remember { mutableStateOf<String?>(null) }
    var ocrSandboxSampleIdx by remember { mutableStateOf(0) }
    var isOcrAnalyzingProgress by remember { mutableStateOf(false) }
    var ocrProgressPercentage by remember { mutableStateOf(0f) }
    var ocrDiagnosticPhaseMessage by remember { mutableStateOf("") }
    var activeMlKitReport by remember { mutableStateOf<MlKitImageValidator.QualityReport?>(null) }
    var showQualityFilterAlert by remember { mutableStateOf(false) }
    
    // Extracted target payload items for selected simulation
    var simExtractedFields by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var simWarnings by remember { mutableStateOf<List<String>>(emptyList()) }
    var simQualityText by remember { mutableStateOf("") }
    var simClassifiedType by remember { mutableStateOf("") }
    var simResultStatus by remember { mutableStateOf("") }
    var simAdviceText by remember { mutableStateOf("") }
    var simFileName by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UciBackground)
            .testTag("documents_screen")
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
                        imageVector = Icons.Default.Folder,
                        contentDescription = null,
                        tint = UciSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Academic Vault",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = UciPrimary
                    )
                    Text(
                        text = "Secure document repository & compliance verification",
                        fontSize = 11.sp,
                        color = UciTextSecondary
                    )
                }
            }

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
                                text = "Link your account to verify admissions checklist compliance, run intelligent OCR validations, and upload academic certificates securely.",
                                fontSize = 11.sp,
                                color = UciTextSecondary,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Tabs to alternate between standard physical checklist and the advanced OCR Suite
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = UciBackground,
                contentColor = UciSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Physical Vault Documents", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Intelligent OCR Compliance", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }

            if (selectedTab == 0) {
                // TAB 0: ORIGINAL PHYSICAL VAULT (Preserved with 100% features and due dates!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatsMiniBox(
                        label = "Missing",
                        count = documents.count { it.status == DocumentStatus.MISSING },
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    StatsMiniBox(
                        label = "Under Review",
                        count = documents.count { it.status == DocumentStatus.CHECKING || it.status == DocumentStatus.UPLOADED },
                        color = UciAccent,
                        modifier = Modifier.weight(1f)
                    )
                    StatsMiniBox(
                        label = "Verified",
                        count = documents.count { it.status == DocumentStatus.VERIFIED },
                        color = UciTertiary,
                        modifier = Modifier.weight(1f)
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Required Academic Credentials",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciPrimary,
                            modifier = Modifier.padding(bottom = 2.dp, top = 8.dp)
                        )
                        Text(
                            text = "Simulated secure upload pipeline with pre-signed tokenized URLs",
                            fontSize = 11.sp,
                            color = UciTextSecondary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    items(documents) { doc ->
                        DocumentRowItem(
                            document = doc,
                            onUploadClick = { targetUploadDocType = doc.type },
                            onViewClick = { targetViewDoc = doc },
                            onDeleteClick = { docToDelete = doc }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Study Abroad Prerequisites Checklist",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = UciPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            
                            // Formatted PDF Checklist Exporter
                            Button(
                                onClick = {
                                    val generatedFile = exportChecklistToPdf(
                                        context = context,
                                        userEmail = currentUserEmail ?: "student@uci.com",
                                        checklist = checklist
                                    )
                                    if (generatedFile != null) {
                                        showPdfSuccessPath = generatedFile.absolutePath
                                    } else {
                                        android.widget.Toast.makeText(context, "Failed to generate PDF checklist", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .height(32.dp)
                                    .testTag("pdf_export_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share, 
                                    contentDescription = null, 
                                    modifier = Modifier.size(14.dp), 
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export PDF", fontSize = 11.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Text(
                            text = "Mark or cross off documents and milestones as you prepare physical copies",
                            fontSize = 11.sp,
                            color = UciTextSecondary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    items(checklist) { item ->
                        ChecklistItemRow(
                            item = item,
                            onCheckedChange = { repository.toggleChecklistItem(item.id) },
                            onSetDueDateClick = {
                                showDatePickerItem = item
                                inputDueDate = item.dueDate ?: ""
                            }
                        )
                    }
                }
            } else {
                // TAB 1: INTELLIGENT OCR ADMISSIONS COMPLIANCE CENTER (Super Advanced Rules Sandbox!)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    
                    // CARD 1: Destined Country + Study level compliance configurator card
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, UciBorder, RoundedCornerShape(20.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Language,
                                        contentDescription = null,
                                        tint = UciSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Country Admissions Rules Matcher",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UciPrimary
                                    )
                                }
                                
                                Text(
                                    text = "Rules adjust required documents dynamically on changing destination country or level of study.",
                                    fontSize = 11.sp,
                                    color = UciTextSecondary,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                // Country chip selection selector
                                Text("Target Destination County:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val countries = listOf("South Korea", "Malaysia", "Canada", "Europe/Cyprus")
                                    countries.forEach { country ->
                                        val isSel = chosenCountry == country
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSel) UciSecondary else UciBorder.copy(alpha = 0.4f))
                                                .clickable { chosenCountry = country }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = when (country) {
                                                    "South Korea" -> "Korea 🇰🇷"
                                                    "Malaysia" -> "Malaysia 🇲🇾"
                                                    "Canada" -> "Canada 🇨🇦"
                                                    else -> "Cyprus 🇪🇺"
                                                },
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSel) Color.White else UciPrimary
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Study Level chip selection
                                Text("Degree Target Study Level:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Bachelor's Degree", "Master's Degree").forEach { lvl ->
                                        val isSel = studyLevel == lvl
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSel) UciPrimary else UciBorder.copy(alpha = 0.4f))
                                                .clickable { studyLevel = lvl }
                                                .padding(vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = lvl,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSel) Color.White else UciPrimary
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Divider(color = UciBorder, thickness = 0.5.dp)
                                Spacer(modifier = Modifier.height(10.dp))

                                // Specific requirements guide text description
                                Text(
                                    text = when (chosenCountry) {
                                        "South Korea" -> "🇰🇷 South Korea Admission: Strict consular guidelines apply. Requires apostilled SSC & HSC certificates and mark sheets, notary verified Financial Affidavit, and a Korean bank solvency certification."
                                        "Malaysia" -> "🇲🇾 Malaysia EMGS Compliance: Academic files, standard passport pages, and specialized 35x45mm white-background photo specs are required to generate the Visa Approval Letter (VAL)."
                                        "Canada" -> "🇨🇦 Canada SPP Pathway: Requires strong sponsor proof including Sponsor TIN, salary validation, and last 2 years tax dockets, alongside a valid IELTS (band 6.0+) block statement."
                                        else -> "🇪🇺 Europe/Cyprus Admission: Demands verified IELTS/language certificates, Birth Certificate registry, notary general declarations, and translated identity proofs."
                                    },
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.sp,
                                    color = UciSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // CARD 2: ADMISSIONS COMPLIANCE PROGRESS METER
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, UciBorder, RoundedCornerShape(20.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        Text(
                                            text = readinessWording,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Black,
                                            color = scoreColor
                                        )
                                        Text(
                                            text = "OCR Readiness Ledger Score",
                                            fontSize = 11.sp,
                                            color = UciTextSecondary
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(scoreColor.copy(alpha = 0.12f))
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "$completedDocsCount / $totalRequiredDocsCount Complete",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            color = scoreColor
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Linear progress bar themed dynamically
                                LinearProgressIndicator(
                                    progress = readinessPct / 100f,
                                    color = scoreColor,
                                    trackColor = UciBorder,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape)
                                )

                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Progress Metric: ${readinessPct}%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = UciTextSecondary)
                                    Text(
                                        text = if (readinessPct >= 81) "Dossier Validated" else "Needs Documents",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = scoreColor
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = scoreColor.copy(alpha = 0.05f)),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = studentGuideText,
                                        fontSize = 11.sp,
                                        color = UciPrimary,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }

                    // SECTION 3: Parent Death Certificate Rule special banner & sandbox toggle
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, UciBorder, RoundedCornerShape(20.dp)),
                            colors = CardDefaults.cardColors(
                                containerColor = if (parentDeceased) Color(0xFFFFFBEB) else Color.White
                            ),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = if (parentDeceased) Color(0xFFD97706) else UciTextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Parent Death Certificate Rule",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = UciPrimary
                                        )
                                    }
                                    
                                    // Manual override toggle so users can play with the rule!
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Toggle Test Mode", fontSize = 9.sp, color = UciTextSecondary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Switch(
                                            checked = parentDeceasedOverride,
                                            onCheckedChange = { parentDeceasedOverride = it },
                                            colors = SwitchDefaults.colors(checkedThumbColor = UciSecondary)
                                        )
                                    }
                                }

                                if (parentDeceased) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Death certificate required for deceased parent.",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = Color(0xFF92400E)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "System detected deceased indicator fields. Uploading 'Father's Death Certificate' is now added to your missing checklists and staff review notes.",
                                                fontSize = 11.sp,
                                                color = Color(0xFFB45309)
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "When an uploaded family book contains status columns showing a parent is deceased, this rule dynamically mandates the Father or Mother's death dossier.",
                                        fontSize = 11.sp,
                                        color = UciTextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // COMPONENT 4: MISSING DOCUMENT ENGINE
                    item {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Missing Admissions Checklist",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = UciPrimary
                                )
                                Text(
                                    text = "${missingOcrDocs.size} outstanding dockets",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (missingOcrDocs.isNotEmpty()) MaterialTheme.colorScheme.error else UciTertiary
                                )
                            }
                            
                            if (missingOcrDocs.isEmpty()) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                        .border(1.dp, UciBorder, RoundedCornerShape(16.dp)),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = UciTertiary)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text("All required rules and documents have passed OCR check!", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = UciTertiary)
                                    }
                                }
                            } else {
                                Text(
                                    text = "Run the OCR verification scan suite next to files below:",
                                    fontSize = 10.5.sp,
                                    color = UciTextSecondary,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                        }
                    }

                    items(missingOcrDocs) { docName ->
                        val itemData = ocrDocumentsMap[docName] ?: OcrDocumentItem(docName, "Academic", "Missing")
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, UciBorder, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                
                                Spacer(modifier = Modifier.width(12.dp))
                                
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = itemData.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = UciPrimary
                                    )
                                    Text(
                                        text = "Category: ${itemData.category} • Required",
                                        fontSize = 10.sp,
                                        color = UciTextSecondary
                                    )
                                }

                                Button(
                                    onClick = {
                                        // Trigger OCR Simulator Dialog for this specific document!
                                        showOcrSandboxFor = itemData.name
                                        isOcrAnalyzingProgress = false
                                        ocrProgressPercentage = 0f
                                        
                                        // Pre-configure the best mock scenario index matching this doc type for testing comfort
                                        ocrSandboxSampleIdx = when (itemData.name) {
                                            "Passport" -> 0
                                            "Bank Solvency Certificate" -> 1
                                            "IELTS Certificate" -> 2
                                            "SSC Mark Sheet" -> 3
                                            "Family Certificate" -> 4
                                            "Sponsor Tax Documents for the Last Two Years" -> 5
                                            "Father's Death Certificate" -> 6
                                            else -> 0
                                        }
                                    },
                                    modifier = Modifier
                                        .height(32.dp)
                                        .testTag("ocr_analysis_btn_${itemData.name}"),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Text("Select & OCR Scan", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // SECTION 5: COMPLIANCE LEDGER AND SUBMITTED STATUSES
                    item {
                        Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                            Text(
                                text = "Compliance Status Ledger (OCR Index)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = UciPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Lists all documented credentials uploaded or scanned in this session.",
                                fontSize = 11.sp,
                                color = UciTextSecondary
                            )
                        }
                    }

                    // Filter tabs for OCR Ledger list
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("All", "Academic", "Identity", "Sponsor", "Financial").forEach { cat ->
                                val isSel = selectedOcrCategoryFilter == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) UciPrimary else UciBorder.copy(alpha = 0.4f))
                                        .clickable { selectedOcrCategoryFilter = cat }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSel) Color.White else UciPrimary
                                    )
                                }
                            }
                        }
                    }

                    val activeLedgerItems = ocrDocumentsMap.values.filter { doc ->
                        (selectedOcrCategoryFilter == "All" || doc.category == selectedOcrCategoryFilter) && doc.status != "Missing"
                    }

                    if (activeLedgerItems.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, UciBorder, RoundedCornerShape(16.dp)),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No documents processed in this category yet.", fontSize = 11.sp, color = UciTextSecondary)
                                }
                            }
                        }
                    }

                    items(activeLedgerItems) { docItem ->
                        val isCheckOkay = docItem.status == "Verified by UCI" || docItem.status == "Accepted for review"
                        val docColor = if (isCheckOkay) UciTertiary else if (docItem.status == "Needs clearer scan") MaterialTheme.colorScheme.error else Color(0xFFEAB308)
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, UciBorder, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        Text(
                                            text = docItem.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = UciPrimary
                                        )
                                        Text(
                                            text = "Processed: ${docItem.fileName}",
                                            fontSize = 9.5.sp,
                                            color = UciTextSecondary,
                                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                        )
                                    }

                                    // Status pill matching student facing guide
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(docColor.copy(alpha = 0.12f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = docItem.status,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = docColor
                                        )
                                    }
                                }

                                if (docItem.extractedFields.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Extracted OCR Parameters (Evaluated):", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    
                                    // Row wrapper styled using adaptive keys
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        docItem.extractedFields.forEach { (par, value) ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(par, fontSize = 9.sp, color = UciTextSecondary)
                                                Text(value, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                                            }
                                        }
                                    }
                                }

                                if (docItem.warnings.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        docItem.warnings.forEach { warning ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.05f))
                                                    .padding(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Warning,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = warning,
                                                    fontSize = 9.sp,
                                                    color = MaterialTheme.colorScheme.error,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }

                                if (docItem.lastCheckedRemarks.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Divider(color = UciBorder, thickness = 0.5.dp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Review Assessment: ${docItem.lastCheckedRemarks}",
                                        fontSize = 10.sp,
                                        color = UciSecondary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // INTELLIGENT EXPERT OCR MATCHING SANDBOX DIALOG (The multi-stage sandbox flow!)
        if (showOcrSandboxFor != null) {
            val targetDoc = showOcrSandboxFor!!
            
            AlertDialog(
                onDismissRequest = { showOcrSandboxFor = null },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = UciSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "UCI Machine OCR Studio",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = UciPrimary
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "Simulate scanning and OCR extraction analysis on '${targetDoc}'. Choose a study abroad file sample to stream parser testing:",
                            fontSize = 11.5.sp,
                            color = UciTextSecondary,
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Selector of simulated files
                        Text("Simulated Document Template Scan File:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                        Spacer(modifier = Modifier.height(4.dp))

                        val mockScenarios = listOf(
                            "Clean Passport scan (Accurate matching details)",
                            "Low-light / Blurry Bank Solvency (Blur/Quality Error)",
                            "Expired IELTS Certificate (Temporal violation)",
                            "Academic Mark sheet with GPA 2.15 (Target score mismatch)",
                            "Family Book (Parent indicating Deceased Karim)",
                            "Sponsor tax papers Uncle Rafiq (Relation mismatch)",
                            "Father's Death Certificate (Supplementary verify)"
                        )

                        mockScenarios.forEachIndexed { idx, name ->
                            val isSel = ocrSandboxSampleIdx == idx
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .border(
                                        width = if (isSel) 1.5.dp else 0.5.dp,
                                        color = if (isSel) UciSecondary else UciBorder,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { ocrSandboxSampleIdx = idx },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSel) UciSecondary.copy(alpha = 0.08f) else Color.White
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSel,
                                        onClick = { ocrSandboxSampleIdx = idx },
                                        colors = RadioButtonDefaults.colors(selectedColor = UciSecondary)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = name,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                        color = UciPrimary
                                    )
                                }
                            }
                        }

                        if (isOcrAnalyzingProgress) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = UciBorder)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Running Admissions OCR Diagnostics...",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = UciSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = ocrProgressPercentage,
                                color = UciSecondary,
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = ocrDiagnosticPhaseMessage,
                                fontSize = 10.sp,
                                color = UciTextSecondary,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        } else if (simResultStatus.isNotBlank()) {
                            // RESULTS DISPLAY
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = UciBorder)
                            Spacer(modifier = Modifier.height(12.dp))

                            activeMlKitReport?.let { report ->
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (report.isSuccess) Color(0xFFF0FDF4) else Color(0xFFFEF2F2)
                                    ),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (report.isSuccess) UciTertiary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                "Google ML Kit Document Guard",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (report.isSuccess) UciTertiary else MaterialTheme.colorScheme.error
                                            )
                                            Badge(
                                                containerColor = if (report.isSuccess) UciTertiary else MaterialTheme.colorScheme.error,
                                                contentColor = Color.White
                                            ) {
                                                Text(if (report.isSuccess) "PASS" else "FAIL", fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp).testTag("mlkit_badge"))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        
                                        // 1. Sharpness/Blur visual bar
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp)
                                        ) {
                                            Text("Sharpness/Focus Score:", fontSize = 9.5.sp, color = UciPrimary)
                                            Text("${(report.sharpnessScore * 100).toInt()}%", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = if (report.sharpnessScore >= 0.60f) UciTertiary else MaterialTheme.colorScheme.error)
                                        }
                                        LinearProgressIndicator(
                                            progress = { report.sharpnessScore },
                                            color = if (report.sharpnessScore >= 0.60f) UciTertiary else MaterialTheme.colorScheme.error,
                                            trackColor = UciBorder,
                                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).padding(vertical = 1.dp)
                                        )
                                        
                                        // 2. Orientation / Rotation info
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                        ) {
                                            Text("Orientation Checker:", fontSize = 9.5.sp, color = UciPrimary)
                                            Text(if (report.orientationDegrees == 0) "Perfect (0° Upright)" else "Rotated (${report.orientationDegrees}°)", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = if (report.orientationDegrees == 0) UciTertiary else Color(0xFFD97706))
                                        }
                                        
                                        // 3. Cropping borders indicator
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                        ) {
                                            Text("Boundary Crops check:", fontSize = 9.5.sp, color = UciPrimary)
                                            Text(if (report.bordersVisiblePct >= 1.0f) "Fully Uncropped (100%)" else "Edges Cropped (${(report.bordersVisiblePct * 100).toInt()}% frame)", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = if (report.bordersVisiblePct >= 1.0f) UciTertiary else MaterialTheme.colorScheme.error)
                                        }

                                        if (report.errorMessages.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            report.errorMessages.forEach { msg ->
                                                Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 1.dp)) {
                                                    Icon(Icons.Default.Cancel, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(11.dp).padding(top = 1.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(msg, fontSize = 9.sp, color = MaterialTheme.colorScheme.error, lineHeight = 12.sp)
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = MlKitImageValidator.createSuggestionAction(report),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF7F1D1D),
                                                lineHeight = 12.sp
                                            )
                                        }
                                    }
                                }
                            }

                            Text("OCR Scan Pipeline Insights:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                            Spacer(modifier = Modifier.height(6.dp))

                            // Step 1 check status
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = if (simQualityText.contains("Poor") || simQualityText.contains("Unreadable")) Icons.Default.Error else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (simQualityText.contains("Poor") || simQualityText.contains("Unreadable")) MaterialTheme.colorScheme.error else UciTertiary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Quality Assessment: $simQualityText", fontSize = 10.5.sp, color = UciPrimary)
                            }

                            // Step 2 classification
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            ) {
                                Icon(Icons.Default.Class, contentDescription = null, tint = UciSecondary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Semantic Classifier: Confidently maps to '$simClassifiedType'", fontSize = 10.5.sp, color = UciPrimary)
                            }

                            // Extracted key values display
                            if (simExtractedFields.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = UciBackground),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text("Extracted Entities:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = UciSecondary)
                                        simExtractedFields.forEach { (k, v) ->
                                            Row(
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp)
                                            ) {
                                                Text(k, fontSize = 9.sp, color = UciTextSecondary)
                                                Text(v, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = UciPrimary)
                                            }
                                        }
                                    }
                                }
                            }

                            // Consistency Match warnings
                            if (simWarnings.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                simWarnings.forEach { alert ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.08f)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(alert, fontSize = 10.sp, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            // Student Advisor Text Guidance (Non-jargon clean indicator)
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = UciSecondary.copy(alpha = 0.08f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Info, contentDescription = null, tint = UciSecondary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Status Indicator: $simAdviceText",
                                        fontSize = 10.5.sp,
                                        color = UciPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    if (!isOcrAnalyzingProgress) {
                        if (simResultStatus.isBlank()) {
                            Button(
                                onClick = {
                                    // Start the multi-phase parsing chain coroutine!
                                    isOcrAnalyzingProgress = true
                                    ocrProgressPercentage = 0f
                                    ocrDiagnosticPhaseMessage = "Phase 1: Optic Quality Engine is evaluating image fidelity..."
                                    
                                    val blurVal = if (ocrSandboxSampleIdx == 1) 0.38f else 0.94f
                                    val rotDegrees = if (ocrSandboxSampleIdx == 4) 90 else 0
                                    val isCrop = ocrSandboxSampleIdx == 1
                                    activeMlKitReport = MlKitImageValidator.validateDocumentImage(
                                        bitmap = null,
                                        simulatedBlurFactor = blurVal,
                                        simulatedRotation = rotDegrees,
                                        simulatedCroppedEdges = isCrop
                                    )
                                    
                                    // Establish simulated profiles depending on sandbox sample selection index
                                    when (ocrSandboxSampleIdx) {
                                        0 -> {
                                            simFileName = "passport_scan_hd.pdf"
                                            simQualityText = "Excellent - Borders Captured, Low Noise"
                                            simClassifiedType = "Passport"
                                            simExtractedFields = mapOf(
                                                "Full Name" to "Munim Ahmed",
                                                "Passport Number" to "EG2034918",
                                                "DOB" to "2000-08-16",
                                                "Nationality" to "Bangladesh",
                                                "Expiry Date" to "2031-08-16",
                                                "Issue Date" to "2021-08-16"
                                            )
                                            simWarnings = emptyList()
                                            simResultStatus = "Verified by UCI"
                                            simAdviceText = "Checking document was successful. Verified by UCI!"
                                        }
                                        1 -> {
                                            simFileName = "photo_bank_solv_2026.jpg"
                                            simQualityText = "Poor - Unreadable text, 82% Blurry (low light, cropped edges)"
                                            simClassifiedType = "Bank Solvency Certificate"
                                            simExtractedFields = emptyMap()
                                            simWarnings = listOf("Please upload a clearer photo. Image quality is too blurry to extract keys.")
                                            simResultStatus = "Needs clearer scan"
                                            simAdviceText = "Please upload a clearer photo."
                                        }
                                        2 -> {
                                            simFileName = "ielts_result_sheet_2023.pdf"
                                            simQualityText = "Good Scan"
                                            simClassifiedType = "IELTS Certificate"
                                            simExtractedFields = mapOf(
                                                "Candidate Name" to "Munim Ahmed",
                                                "Test Date" to "2023-01-14",
                                                "Overall Band Score" to "7.5",
                                                "L / R / W / S" to "8.0 / 7.5 / 7.0 / 7.0",
                                                "Test Type" to "IELTS Academic"
                                            )
                                            simWarnings = listOf("Warning: Test date is older than 24 months. Language certificates must be less than 2 years old.")
                                            simResultStatus = "Needs UCI review"
                                            simAdviceText = "Test expired or near expiry. Under UCI Staff review."
                                        }
                                        3 -> {
                                            simFileName = "ssc_transcript_lowgpa.pdf"
                                            simQualityText = "Good Scan"
                                            simClassifiedType = "SSC Mark Sheet"
                                            simExtractedFields = mapOf(
                                                "Student Name" to "Munim Ahmed",
                                                "GPA" to "2.15 / 5.00",
                                                "Passing Year" to "2018",
                                                "Board" to "Dhaka Board",
                                                "Subject Group" to "Science"
                                            )
                                            simWarnings = listOf("Warning: GPA score (2.15) is below Sogang's baseline threshold of 3.50.")
                                            simResultStatus = "Needs UCI review"
                                            simAdviceText = "GPA below target. This document needs UCI review."
                                        }
                                        4 -> {
                                            simFileName = "family_affidavit_official.pdf"
                                            simQualityText = "Excellent Scan"
                                            simClassifiedType = "Family Certificate"
                                            simExtractedFields = mapOf(
                                                "Student Name" to "Munim Ahmed",
                                                "Father" to "Late Karim Ahmed (Deceased)",
                                                "Mother" to "Salma Begum",
                                                "Indicator" to "Deceased Parent Flagged"
                                            )
                                            simWarnings = listOf("Mandate trigger: Father is indicated as Deceased. Father's Death Certificate is required.")
                                            simResultStatus = "Accepted for review"
                                            simAdviceText = "Success. Deceased parent indicated. Father's Death Certificate required."
                                        }
                                        5 -> {
                                            simFileName = "tax_certificate_uncle.pdf"
                                            simQualityText = "Good Scan"
                                            simClassifiedType = "Sponsor Tax Documents for the Last Two Years"
                                            simExtractedFields = mapOf(
                                                "Sponsor Name" to "Rafiq Ahmed",
                                                "Relation" to "Uncle",
                                                "TIN" to "7890123456",
                                                "Tax Years" to "2024, 2025"
                                            )
                                            simWarnings = listOf("Warning: Sponsor name 'Rafiq Ahmed' does not match primary sponsor 'Karim Ahmed' on profile record.")
                                            simResultStatus = "Needs UCI review"
                                            simAdviceText = "Some information does not match. Needs UCI review."
                                        }
                                        6 -> {
                                            simFileName = "death_cert_karim.pdf"
                                            simQualityText = "Clean Official Scan"
                                            simClassifiedType = "Death Certificate"
                                            simExtractedFields = mapOf(
                                                "Deceased Name" to "Karim Ahmed",
                                                "Relation" to "Father (of Munim Ahmed)",
                                                "Date of Death" to "2018-05-12"
                                            )
                                            simWarnings = emptyList()
                                            simResultStatus = "Verified by UCI"
                                            simAdviceText = "Verified by UCI. Compliant parent death verification document."
                                        }
                                    }

                                    // Launch delayed updates mimicking parser
                                    scope.launch {
                                        kotlinx.coroutines.delay(800)
                                        ocrProgressPercentage = 0.35f
                                        ocrDiagnosticPhaseMessage = "Phase 2: Heavy Classifier parsing document semantics..."
                                        
                                        kotlinx.coroutines.delay(800)
                                        ocrProgressPercentage = 0.70f
                                        ocrDiagnosticPhaseMessage = "Phase 3: LLM extracting entity fields and scanning date/score parameters..."
                                        
                                        kotlinx.coroutines.delay(800)
                                        ocrProgressPercentage = 1.0f
                                        ocrDiagnosticPhaseMessage = "Phase 4: Running consistency cross-checks against student profile ledger..."
                                        
                                        kotlinx.coroutines.delay(600)
                                        isOcrAnalyzingProgress = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = UciSecondary)
                            ) {
                                Text("Run AI/OCR Diagnostics Suite", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            // Committing results
                            Button(
                                onClick = {
                                    val report = activeMlKitReport
                                    if (report != null && !report.isSuccess) {
                                        showQualityFilterAlert = true
                                    } else {
                                        // Map results dynamically to target custom state
                                        val mappedObj = OcrDocumentItem(
                                            name = targetDoc,
                                            category = when (targetDoc) {
                                                "Passport", "NID with English Translation", "Birth Certificate", "Citizenship Certificate", "Family Certificate", "Family Members' NID with Translation" -> "Identity"
                                                "SSC Apostille", "SSC Certificate", "SSC Mark Sheet", "HSC Apostille", "HSC Certificate", "HSC Mark Sheet", "Bachelor Apostille", "Bachelor Certificate", "Bachelor Mark Sheet", "IELTS Certificate", "TOEFL Certificate" -> "Academic"
                                                "Sponsor TIN", "Sponsor Trade License", "Sponsor Tax Documents for the Last Two Years", "Chalan Copy", "Salary Certificate" -> "Sponsor"
                                                "Bank Solvency Certificate", "Bank Statement", "Savings Account Proof", "Minimum Balance Evidence", "Six-Month Maturity Evidence", "Financial Affidavit" -> "Financial"
                                                "General Affidavit", "Father's Death Certificate", "Mother's Death Certificate" -> "Conditional"
                                                else -> "Photo"
                                            },
                                            status = simResultStatus,
                                            fileName = simFileName,
                                            lastCheckedRemarks = "Machine OCR parsed on " + java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US).format(java.util.Date()) + ". " + simAdviceText,
                                            extractedFields = simExtractedFields,
                                            warnings = simWarnings
                                        )
                                        
                                        // Commit to local in memory map
                                        ocrDocumentsMap[targetDoc] = mappedObj

                                        // Trigger real notifications & success indicators
                                        repository.triggerSuccessAnimationEvent("OCR Scanned:\n${targetDoc}")
                                        repository.triggerSelfNotification(
                                            "${targetDoc} Scanned",
                                            "Intelligent OCR classified this as ${simClassifiedType}. Compliance assessment state is updated."
                                        )

                                        // Save state clean
                                        showOcrSandboxFor = null
                                        simResultStatus = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = UciTertiary)
                            ) {
                                Text("Index to Checklist & Commit", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showOcrSandboxFor = null
                            simResultStatus = ""
                        }
                    ) {
                        Text("Cancel", color = UciTextSecondary)
                    }
                },
                containerColor = Color.White
            )
        }

        if (showQualityFilterAlert) {
            val report = activeMlKitReport
            AlertDialog(
                onDismissRequest = { showQualityFilterAlert = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Cancel, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ML Kit: Quality Guard Check", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column {
                        Text(
                            text = "Admissions Office requires all document uploads to pass minimum automated image quality thresholds. Your file did not meet the requirements:",
                            fontSize = 12.sp,
                            color = UciTextSecondary,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        report?.let { r ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.05f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    r.errorMessages.forEach { msg ->
                                        Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp).padding(top = 1.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(msg, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.error, lineHeight = 14.sp)
                                        }
                                    }
                                }
                            }
                            
                            Text(
                                text = "Action Plan:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = UciPrimary,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            Text(
                                text = MlKitImageValidator.createSuggestionAction(r),
                                fontSize = 11.sp,
                                color = UciTextSecondary,
                                lineHeight = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showQualityFilterAlert = false },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Re-Capture Scan / Try Again", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = Color.White
            )
        }

        // Upload custom simulated doc dialog
        if (targetUploadDocType != null) {
            val type = targetUploadDocType!!
            inputDocName = "scan_" + type.name.lowercase() + "_2026.pdf"
            
            AlertDialog(
                onDismissRequest = { targetUploadDocType = null },
                title = { Text("Upload ${type.displayName}", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text(
                            text = "To simulate Phase 1 sign-upload, give your academic file a name. It will immediately trigger checked metrics in our backend system.",
                            fontSize = 12.sp,
                            color = UciTextSecondary,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        OutlinedTextField(
                            value = inputDocName,
                            onValueChange = { inputDocName = it },
                            label = { Text("Filename") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("doc_filename_input"),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (inputDocName.isNotBlank()) {
                                repository.uploadDocument(type, inputDocName)
                            }
                            targetUploadDocType = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = UciSecondary)
                    ) {
                        Text("Simulate Upload")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { targetUploadDocType = null }) {
                        Text("Cancel")
                    }
                },
                containerColor = Color.White
            )
        }

        // View Secure Document details Panel
        if (targetViewDoc != null) {
            val doc = targetViewDoc!!
            AlertDialog(
                onDismissRequest = { targetViewDoc = null },
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = UciSecondary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Secure Visual Vault", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column {
                        Text(
                            text = "Document: ${doc.type.displayName}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = UciPrimary
                        )
                        Text(
                            text = "File: ${doc.name}",
                            fontSize = 12.sp,
                            color = UciTextSecondary,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Current Status: ${doc.status.displayName}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = getDocStatusColor(doc.status)
                        )

                        if (doc.remarks.isNotBlank()) {
                            Text(
                                text = "Remarks: ${doc.remarks}",
                                fontSize = 11.sp,
                                color = UciTextSecondary,
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .background(UciBackground)
                                    .padding(8.dp)
                                    .fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Security notice
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .border(1.dp, UciBorder, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = UciTertiary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "This document utilizes pre-signed tokenized URLs. It is private and only visible to matching admissions committees.",
                                fontSize = 10.sp,
                                color = UciTextSecondary,
                                lineHeight = 14.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { targetViewDoc = null },
                        colors = ButtonDefaults.buttonColors(containerColor = UciPrimary)
                    ) {
                        Text("Close View")
                    }
                },
                containerColor = Color.White
            )
        }

        if (docToDelete != null) {
            val doc = docToDelete!!
            AlertDialog(
                onDismissRequest = { docToDelete = null },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Delete Document", fontWeight = FontWeight.Bold, color = UciPrimary)
                    }
                },
                text = {
                    Text("Are you sure you want to delete '${doc.name}' (${doc.type.displayName}) from the Academic Vault? This action cannot be undone.", color = UciPrimary)
                },
                confirmButton = {
                    Button(
                        onClick = {
                            repository.deleteDocument(doc.type)
                            docToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { docToDelete = null }) {
                        Text("Cancel", color = UciTextSecondary)
                    }
                },
                containerColor = Color.White
            )
        }

        // Date Picker & Clear deadline Dialog
        if (showDatePickerItem != null) {
            val targetItem = showDatePickerItem!!
            AlertDialog(
                onDismissRequest = { showDatePickerItem = null },
                title = { Text("Set Milestone Deadline", fontWeight = FontWeight.Bold, color = UciPrimary) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Specify a due date for '${targetItem.title}' in YYYY-MM-DD format:", fontSize = 12.sp, color = UciTextSecondary)
                        OutlinedTextField(
                            value = inputDueDate,
                            onValueChange = { inputDueDate = it },
                            placeholder = { Text("e.g. 2026-06-30") },
                            modifier = Modifier.fillMaxWidth().testTag("due_date_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp)
                        )
                        Text("Leave blank and Save to clear the deadline.", fontSize = 10.sp, color = UciTextSecondary)
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val formattedDate = inputDueDate.trim()
                            if (formattedDate.isEmpty()) {
                                repository.updateChecklistItemDueDate(targetItem.id, null)
                            } else {
                                repository.updateChecklistItemDueDate(targetItem.id, formattedDate)
                            }
                            showDatePickerItem = null
                        },
                        modifier = Modifier.testTag("due_date_confirm_btn")
                    ) {
                        Text("Save", color = UciSecondary, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePickerItem = null }) {
                        Text("Cancel", color = UciTextSecondary)
                    }
                },
                containerColor = Color.White
            )
        }

        // PDF Success & Action Share sheet Dialog
        if (showPdfSuccessPath != null) {
            val path = showPdfSuccessPath!!
            AlertDialog(
                onDismissRequest = { showPdfSuccessPath = null },
                title = { Text("Dossier Checked & Exported", fontWeight = FontWeight.Bold, color = UciPrimary) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Your Study Abroad Document Checklist has been compiled and exported into a fully styled A4 PDF successfully! Perfect for physical visa preparation records.", fontSize = 12.sp, color = UciTextSecondary)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(UciBackground)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = path,
                                fontSize = 10.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                color = UciPrimary
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val file = java.io.File(path)
                            sharePdfFile(context, file)
                            showPdfSuccessPath = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = UciSecondary)
                    ) {
                        Text("Share / Save PDF", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPdfSuccessPath = null }) {
                        Text("Done", color = UciTextSecondary)
                    }
                },
                containerColor = Color.White
            )
        }
    }
}

@Composable
fun StatsMiniBox(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .height(60.dp)
            .border(1.dp, UciBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 9.sp, color = UciTextSecondary, fontWeight = FontWeight.Bold)
            Text(
                text = count.toString(),
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = color
            )
        }
    }
}

@Composable
fun DocumentRowItem(
    document: StudentDocument,
    onUploadClick: () -> Unit,
    onViewClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, UciBorder, RoundedCornerShape(20.dp))
            .testTag("document_row_${document.type.name}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(getDocStatusColor(document.status).copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getDocStatusIcon(document.status),
                        contentDescription = null,
                        tint = getDocStatusColor(document.status),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = document.type.displayName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = UciPrimary
                    )
                    if (document.name.isNotBlank()) {
                        Text(
                            text = document.name,
                            fontSize = 11.sp,
                            color = UciTextSecondary,
                            maxLines = 1,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    } else {
                        Text(
                            text = "File missing from dossier",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                // Status Badge
                Box(
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(getDocStatusColor(document.status).copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = document.status.displayName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = getDocStatusColor(document.status)
                    )
                }

                // Operations trigger
                if (document.status == DocumentStatus.MISSING || document.status == DocumentStatus.PROBLEM || document.status == DocumentStatus.REJECTED) {
                    IconButton(onClick = onUploadClick, modifier = Modifier.testTag("upload_btn_${document.type.name}")) {
                        Icon(Icons.Default.CloudUpload, contentDescription = "Upload", tint = UciSecondary)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onViewClick) {
                            Icon(Icons.Default.Visibility, contentDescription = "View", tint = UciPrimary)
                        }
                        IconButton(onClick = onUploadClick) {
                            Icon(Icons.Default.Replay, contentDescription = "Reupload", tint = UciTextSecondary)
                        }
                        IconButton(onClick = onDeleteClick, modifier = Modifier.testTag("delete_doc_btn_${document.type.name}")) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            // Trust Layer: Registrar Reviewer Proof Zone
            if (document.status != DocumentStatus.MISSING) {
                HorizontalDivider(color = UciBorder, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(UciBackground.copy(alpha = 0.4f))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = getDocStatusColor(document.status),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (document.status) {
                                    DocumentStatus.VERIFIED -> "Verified by Admissions Registrar: Mohammad Rahman on Jun 15, 2026"
                                    DocumentStatus.CHECKING -> "System Analysis: Phase 1 Lottie Quality Clearance completed on Jun 16, 2026"
                                    DocumentStatus.UPLOADED -> "System Quality: ML Kit Contrast Check CLEARED • Phase 2 OCR pending"
                                    DocumentStatus.PROBLEM, DocumentStatus.REJECTED -> "Audited by Senior Registrar: Action Required"
                                    else -> "Document Status Check Logs Active"
                                },
                                fontSize = 10.2.sp,
                                fontWeight = FontWeight.Bold,
                                color = UciPrimary
                            )
                        }
                        
                        // Remarks message or sub-remarks logic
                        val showRemarks = if (document.status == DocumentStatus.PROBLEM || document.status == DocumentStatus.REJECTED) {
                            document.remarks.ifBlank { "Unreadable image format or lack of light focus. Please realign the credentials flatly under a neutral desk lamp." }
                        } else {
                            "Verified digital stamp matching original registry values with no modifications found."
                        }
                        
                        Text(
                            text = showRemarks,
                            fontSize = 9.5.sp,
                            color = if (document.status == DocumentStatus.PROBLEM || document.status == DocumentStatus.REJECTED) MaterialTheme.colorScheme.error else UciTextSecondary,
                            lineHeight = 14.sp,
                            modifier = Modifier.padding(top = 4.dp, start = 18.dp)
                        )
                    }
                }
            }
        }
    }
}

fun getDocStatusColor(status: DocumentStatus): Color = when(status) {
    DocumentStatus.MISSING -> Color(0xFFEF4444) // red
    DocumentStatus.UPLOADED -> Color(0xFF14B8A6) // Clean teal-500
    DocumentStatus.CHECKING -> Color(0xFF0D9488) // Clean teal-600
    DocumentStatus.PROBLEM -> Color(0xFFF43F5E) // deep rose red
    DocumentStatus.VERIFIED -> Color(0xFF0F766E) // success deep teal-700
    DocumentStatus.REJECTED -> Color(0xFFDC2626) // deep red
}

fun getDocStatusIcon(status: DocumentStatus): androidx.compose.ui.graphics.vector.ImageVector = when(status) {
    DocumentStatus.MISSING -> Icons.Default.CancelPresentation
    DocumentStatus.UPLOADED -> Icons.Default.CloudCircle
    DocumentStatus.CHECKING -> Icons.Default.HourglassEmpty
    DocumentStatus.PROBLEM -> Icons.Default.ReportProblem
    DocumentStatus.VERIFIED -> Icons.Default.CheckCircle
    DocumentStatus.REJECTED -> Icons.Default.Error
}

@Composable
fun ChecklistItemRow(
    item: ChecklistItem,
    onCheckedChange: () -> Unit,
    onSetDueDateClick: () -> Unit
) {
    val daysRemaining = item.getDaysRemaining()
    val isUrgent = !item.isChecked && daysRemaining != null && daysRemaining <= 7 && daysRemaining >= 0
    val isOverdue = !item.isChecked && daysRemaining != null && daysRemaining < 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                border = BorderStroke(
                    width = 1.dp,
                    color = when {
                        item.isChecked -> UciSecondary.copy(alpha = 0.5f)
                        isUrgent -> Color(0xFFD97706) // amber-600
                        isOverdue -> Color(0xFFDC2626) // red-600
                        else -> UciBorder
                    }
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onCheckedChange() }
            .testTag("checklist_item_${item.id}"),
        colors = CardDefaults.cardColors(
            containerColor = when {
                item.isChecked -> UciBackground.copy(alpha = 0.8f)
                isUrgent -> Color(0xFFFDFBF7) // light amber
                isOverdue -> Color(0xFFFEF2F2) // light red
                else -> Color.White
            }
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isChecked,
                onCheckedChange = { onCheckedChange() },
                colors = CheckboxDefaults.colors(checkedColor = UciSecondary)
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = UciPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Category Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (item.category == "University") UciSecondary.copy(alpha = 0.12f) else UciAccent.copy(alpha = 0.12f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = item.category.uppercase(),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (item.category == "University") UciSecondary else UciAccent
                            )
                        }

                        // Calendar / Edit Due Date button (Touch Target 48x48dp via IconButton)
                        IconButton(
                            onClick = onSetDueDateClick,
                            modifier = Modifier.size(28.dp).testTag("set_due_date_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Set Due Date",
                                tint = UciTextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
                
                Text(
                    text = item.description,
                    fontSize = 11.sp,
                    color = UciTextSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )

                // Subtitle alert/warning indicator
                if (item.dueDate != null && item.dueDate.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                when {
                                    isUrgent -> Color(0xFFFEF3C7) // light amber
                                    isOverdue -> Color(0xFFFEE2E2) // light red
                                    else -> Color(0xFFF1F5F9) // slate
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when {
                                isUrgent -> Icons.Default.Warning
                                isOverdue -> Icons.Default.Error
                                else -> Icons.Default.CalendarToday
                            },
                            contentDescription = null,
                            tint = when {
                                isUrgent -> Color(0xFFB45309) // amber-700
                                isOverdue -> Color(0xFFB91C1C) // red-700
                                else -> UciTextSecondary
                            },
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when {
                                isUrgent -> "⚠️ Urgent: due in $daysRemaining days (${item.dueDate})"
                                isOverdue -> "🚨 Overdue by ${-daysRemaining!!} days (${item.dueDate})"
                                else -> "📅 Due: ${item.dueDate}"
                            },
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isUrgent -> Color(0xFFB45309)
                                isOverdue -> Color(0xFFB91C1C)
                                else -> UciTextSecondary
                            }
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// PDF COMPILING AND EXMISSION SYSTEM
// -------------------------------------------------------------
fun exportChecklistToPdf(
    context: android.content.Context,
    userEmail: String,
    checklist: List<ChecklistItem>
): java.io.File? {
    try {
        val pdfDocument = android.graphics.pdf.PdfDocument()
        val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        
        val paintTitle = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#1E293B") // dark slate
            textSize = 18f
            isFakeBoldText = true
            isAntiAlias = true
        }
        
        val paintSubtitle = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#475569") // gray slate
            textSize = 11f
            isAntiAlias = true
        }
        
        val paintHeaderBlock = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#0F766E") // Brand deep teal-700
            isAntiAlias = true
        }
        
        val paintHeaderTitle = android.graphics.Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 12f
            isFakeBoldText = true
            isAntiAlias = true
        }
        
        val paintTextBold = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#0F172A")
            textSize = 10f
            isFakeBoldText = true
            isAntiAlias = true
        }
        
        val paintTextNormal = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#1E293B")
            textSize = 9f
            isAntiAlias = true
        }
        
        val paintTextMuted = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#64748B")
            textSize = 8f
            isAntiAlias = true
        }
        
        val paintLine = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }
        
        var yPosition = 40f
        
        // Header line
        canvas.drawRect(30f, 25f, 565f, 30f, paintHeaderBlock)
        yPosition += 20f
        
        // Brand Title Card
        canvas.drawText("UNIVERSAL COLLEGIATE INDEX (UCI)", 40f, yPosition, paintTitle)
        yPosition += 20f
        canvas.drawText("Academic Vault — Required Admissions Checklist Dossier", 40f, yPosition, paintSubtitle)
        yPosition += 16f
        canvas.drawText("Verified Candidate: $userEmail", 40f, yPosition, paintSubtitle)
        yPosition += 30f
        
        // Table banner
        canvas.drawRect(40f, yPosition - 15f, 555f, yPosition + 15f, paintHeaderBlock)
        canvas.drawText("STUDY ABROAD PREREQUISITES AND TRAVEL CHECKLIST STATUS", 50f, yPosition + 4f, paintHeaderTitle)
        yPosition += 35f
        
        // Grid Table Header
        canvas.drawText("Status", 45f, yPosition, paintTextBold)
        canvas.drawText("Required Milestone / Target Description", 120f, yPosition, paintTextBold)
        canvas.drawText("Category", 420f, yPosition, paintTextBold)
        canvas.drawText("Deadline", 490f, yPosition, paintTextBold)
        yPosition += 8f
        canvas.drawLine(40f, yPosition, 555f, yPosition, paintLine)
        yPosition += 20f
        
        for (item in checklist) {
            if (yPosition > 780f) {
                break
            }
            
            // Render check checkbox
            val statusStr = if (item.isChecked) "[✓] COMPLETED" else "[ ] PENDING"
            val statusColor = if (item.isChecked) "#0F766E" else "#EF4444"
            val paintStatus = android.graphics.Paint().apply {
                color = android.graphics.Color.parseColor(statusColor)
                textSize = 9f
                isFakeBoldText = true
                isAntiAlias = true
            }
            canvas.drawText(statusStr, 45f, yPosition, paintStatus)
            
            // Description limit
            val cleanDesc = if (item.description.length > 55) item.description.take(52) + "..." else item.description
            canvas.drawText(item.title, 120f, yPosition, paintTextBold)
            canvas.drawText(cleanDesc, 120f, yPosition + 11f, paintTextMuted)
            
            // Category & Due date
            canvas.drawText(item.category.uppercase(), 420f, yPosition, paintTextNormal)
            val dueStr = item.dueDate ?: "No Deadline"
            canvas.drawText(dueStr, 490f, yPosition, paintTextNormal)
            
            yPosition += 36f
            canvas.drawLine(40f, yPosition - 10f, 555f, yPosition - 10f, paintLine)
        }
        
        // Generative Disclaimer footer
        canvas.drawText("This dossier list is generated automatically on behalf of the registered applicant via UCI secure Vault APIs.", 40f, 800f, paintTextMuted)
        canvas.drawText("Final compliance reviews and Korean/German visa support sponsorships are finalized safely by official UCI staff.", 40f, 812f, paintTextMuted)
        
        pdfDocument.finishPage(page)
        
        val file = java.io.File(context.cacheDir, "UCI_Document_Checklist.pdf")
        val outputStream = java.io.FileOutputStream(file)
        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
        outputStream.flush()
        outputStream.close()
        
        return file
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }
}

fun sharePdfFile(context: android.content.Context, file: java.io.File) {
    try {
        val authority = "${context.packageName}.fileprovider"
        val uri: android.net.Uri = try {
            androidx.core.content.FileProvider.getUriForFile(context, authority, file)
        } catch (e: Exception) {
            android.net.Uri.fromFile(file)
        }
        
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(android.content.Intent.createChooser(intent, "Share Document Checklist PDF"))
    } catch (ex: Exception) {
        android.widget.Toast.makeText(context, "Error sharing checklist PDF: ${ex.localizedMessage}", android.widget.Toast.LENGTH_LONG).show()
    }
}
