package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("uci_shared_prefs", Context.MODE_PRIVATE)
    private val moshi = Moshi.Builder().build()
    
    private val profileAdapter = moshi.adapter(UserProfile::class.java)
    private val programListAdapter = moshi.adapter<List<Program>>(
        Types.newParameterizedType(List::class.java, Program::class.java)
    )
    private val applicationListAdapter = moshi.adapter<List<Application>>(
        Types.newParameterizedType(List::class.java, Application::class.java)
    )
    private val documentListAdapter = moshi.adapter<List<StudentDocument>>(
        Types.newParameterizedType(List::class.java, StudentDocument::class.java)
    )
    private val notificationListAdapter = moshi.adapter<List<UciNotification>>(
        Types.newParameterizedType(List::class.java, UciNotification::class.java)
    )
    private val chatMessageListAdapter = moshi.adapter<List<ChatMessage>>(
        Types.newParameterizedType(List::class.java, ChatMessage::class.java)
    )
    private val checklistItemListAdapter = moshi.adapter<List<ChecklistItem>>(
        Types.newParameterizedType(List::class.java, ChecklistItem::class.java)
    )
    private val paymentSubmissionAdapter = moshi.adapter<List<PaymentSubmission>>(
        Types.newParameterizedType(List::class.java, PaymentSubmission::class.java)
    )

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    var loggedInUserEmail: String?
        get() = prefs.getString("logged_in_user_email", null)
        set(value) {
            prefs.edit().putString("logged_in_user_email", value).apply()
        }

    fun saveProfile(profile: UserProfile) {
        try {
            val json = profileAdapter.toJson(profile)
            prefs.edit().putString("user_profile_${profile.email}", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getProfile(email: String): UserProfile {
        val json = prefs.getString("user_profile_$email", null)
        if (json != null) {
            try {
                return profileAdapter.fromJson(json) ?: UserProfile(email)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return UserProfile(email)
    }

    fun savePrograms(programs: List<Program>) {
        try {
            val json = programListAdapter.toJson(programs)
            prefs.edit().putString("verified_programs", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getPrograms(): List<Program> {
        val json = prefs.getString("verified_programs", null)
        if (json != null) {
            try {
                return programListAdapter.fromJson(json) ?: emptyList()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return getPreloadedPrograms()
    }

    fun saveApplications(email: String, apps: List<Application>) {
        try {
            val json = applicationListAdapter.toJson(apps)
            prefs.edit().putString("applications_$email", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getApplications(email: String): List<Application> {
        val json = prefs.getString("applications_$email", null)
        if (json != null) {
            try {
                return applicationListAdapter.fromJson(json) ?: emptyList()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        // Initialize with standard demo tracking application for munimm247@gmail.com
        if (email == "munimm247@gmail.com") {
            val defaultApps = listOf(
                Application(
                    id = "app_101",
                    programId = "prog_my_1",
                    universityName = "Asia Pacific University (APU)",
                    courseName = "B.Sc. (Hons) in Computer Science (Cyber Security)",
                    country = "Malaysia",
                    statusStage = 4, // University application prepared
                    lastUpdate = "2026-06-15",
                    nextAction = "Verify SOP and financial proof documents",
                    remarks = "Academic records match APU standards. Preparation of visa clearance starts next week."
                )
            )
            saveApplications(email, defaultApps)
            return defaultApps
        }
        return emptyList()
    }

    fun saveDocuments(email: String, docs: List<StudentDocument>) {
        try {
            val json = documentListAdapter.toJson(docs)
            prefs.edit().putString("documents_$email", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getDocuments(email: String): List<StudentDocument> {
        val json = prefs.getString("documents_$email", null)
        if (json != null) {
            try {
                return documentListAdapter.fromJson(json) ?: emptyList()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        // Return blank default documents
        val defaultDocs = DocumentType.values().map { type ->
            if (email == "munimm247@gmail.com" && (type == DocumentType.PASSPORT || type == DocumentType.TRANSCRIPT)) {
                StudentDocument(
                    type = type,
                    name = if (type == DocumentType.PASSPORT) "passport_munim_2026.pdf" else "academic_transcript_hsc.pdf",
                    status = DocumentStatus.VERIFIED,
                    uploadedAt = "2026-06-12",
                    remarks = "Verified by UCI verified agents"
                )
            } else if (email == "munimm247@gmail.com" && type == DocumentType.CERTIFICATE) {
                StudentDocument(
                    type = type,
                    name = "certificate_ssc_hsc.pdf",
                    status = DocumentStatus.CHECKING,
                    uploadedAt = "2026-06-14",
                    remarks = "Checking authentic stamps"
                )
            } else {
                StudentDocument(type = type, name = "")
            }
        }
        saveDocuments(email, defaultDocs)
        return defaultDocs
    }

    fun saveNotifications(email: String, notifications: List<UciNotification>) {
        try {
            val json = notificationListAdapter.toJson(notifications)
            prefs.edit().putString("notifications_$email", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getNotifications(email: String): List<UciNotification> {
        val json = prefs.getString("notifications_$email", null)
        if (json != null) {
            try {
                return notificationListAdapter.fromJson(json) ?: emptyList()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        val defaultNotifications = listOf(
            UciNotification(
                id = "n_1",
                title = "Welcome to UCI",
                message = "Welcome to the Universal Collegiate Index portal! Complete your study profile to unlock free matches to verified partner universities.",
                timestamp = "2026-06-16 09:00",
                isRead = false
            ),
            UciNotification(
                id = "n_2",
                title = "HSC Transcript Verified",
                message = "Your HSC Transcript has been checked and verified for eligibility with Malaysian partner programs.",
                timestamp = "2026-06-15 14:30",
                isRead = true
            )
        )
        saveNotifications(email, defaultNotifications)
        return defaultNotifications
    }

    fun saveChatHistory(email: String, messages: List<ChatMessage>) {
        try {
            val json = chatMessageListAdapter.toJson(messages)
            prefs.edit().putString("chat_history_$email", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getChatHistory(email: String): List<ChatMessage> {
        val json = prefs.getString("chat_history_$email", null)
        if (json != null) {
            try {
                return chatMessageListAdapter.fromJson(json) ?: emptyList()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        val defaultMessages = listOf(
            ChatMessage(
                id = "chat_1",
                text = "Hello! I am the UCI Admissions AI. I am here to help you guide through study abroad programs at verified partner universities. Share details like your GPA, IELTS score, preferred course, or budget to begin!",
                isUser = false,
                timestamp = "2026-06-16 10:00"
            )
        )
        saveChatHistory(email, defaultMessages)
        return defaultMessages
    }

    fun savePaymentSubmissions(email: String, submissions: List<PaymentSubmission>) {
        try {
            val json = paymentSubmissionAdapter.toJson(submissions)
            prefs.edit().putString("payment_submissions_$email", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getPaymentSubmissions(email: String): List<PaymentSubmission> {
        val json = prefs.getString("payment_submissions_$email", null)
        if (json != null) {
            try {
                return paymentSubmissionAdapter.fromJson(json) ?: emptyList()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return emptyList()
    }

    fun saveAllPaymentSubmissions(submissions: List<PaymentSubmission>) {
        try {
            val json = paymentSubmissionAdapter.toJson(submissions)
            prefs.edit().putString("payment_submissions_all_users", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getAllPaymentSubmissions(): List<PaymentSubmission> {
        val json = prefs.getString("payment_submissions_all_users", null)
        if (json != null) {
            try {
                return paymentSubmissionAdapter.fromJson(json) ?: emptyList()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return emptyList()
    }

    // Preloaded verified UCI partner universities/programmes from backend data
    private fun getPreloadedPrograms(): List<Program> {
        return listOf(
            Program(
                id = "prog_my_1",
                universityName = "Asia Pacific University (APU)",
                courseName = "B.Sc. (Hons) in Computer Science (Cyber Security)",
                country = "Malaysia",
                degreeLevel = "Bachelor",
                subject = "Computer Science",
                tuitionFee = "৳6,50,000 / Year",
                duration = "3 Years",
                intake = "September 2026",
                ieltsRequirement = 5.5,
                topikRequirement = 0,
                description = "Asia Pacific University is an award-winning premier Malaysian university with high-tech campus settings, offering stellar job placements in cyber-defense and programming.",
                isVerified = true,
                scholarshipAvailable = "Up to 30% Merit Scholarship",
                location = "Kuala Lumpur, Malaysia",
                acceptanceRate = "85%"
            ),
            Program(
                id = "prog_my_2",
                universityName = "Taylor's University",
                courseName = "Bachelor of Business (Hons) in International Business",
                country = "Malaysia",
                degreeLevel = "Bachelor",
                subject = "Business Administration",
                tuitionFee = "৳7,80,000 / Year",
                duration = "3 Years",
                intake = "August 2026",
                ieltsRequirement = 6.0,
                topikRequirement = 0,
                description = "Taylor's is ranked among the top private universities in Southeast Asia. This business degree carries dual qualification possibilities with UK partner systems.",
                isVerified = true,
                scholarshipAvailable = "Up to 50% Tuition Waiver",
                location = "Subang Jaya, Malaysia",
                acceptanceRate = "70%"
            ),
            Program(
                id = "prog_kr_1",
                universityName = "Hanyang University ERICA",
                courseName = "B.Eng. in Smart Convergence Engineering",
                country = "South Korea",
                degreeLevel = "Bachelor",
                subject = "Smart Engineering",
                tuitionFee = "৳4,20,000 / Semester",
                duration = "4 Years",
                intake = "September 2026",
                ieltsRequirement = 5.5,
                topikRequirement = 3,
                description = "Hanyang University is a prestigious high-ranking Korean institution. ERICA Campus specializes in industry-academic cooperation with jobs in Samsung/LG.",
                isVerified = true,
                scholarshipAvailable = "30% - 100% TOPIK-based Scholarship",
                location = "Ansan, South Korea",
                acceptanceRate = "68%"
            ),
            Program(
                id = "prog_kr_2",
                universityName = "Sogang University",
                courseName = "M.Sc. in Artificial Intelligence & Big Data",
                country = "South Korea",
                degreeLevel = "Master",
                subject = "Artificial Intelligence",
                tuitionFee = "৳5,10,000 / Semester",
                duration = "2 Years",
                intake = "September 2026",
                ieltsRequirement = 6.0,
                topikRequirement = 4,
                description = "Prestigious Jesuit institution in Seoul, offering top-tier research labs in computational algorithms and deep neural networks. Global partner index verified.",
                isVerified = true,
                scholarshipAvailable = "Up to 100% Brain Korea 21 Research Scholarship",
                location = "Seoul, South Korea",
                acceptanceRate = "12%"
            ),
            Program(
                id = "prog_uk_1",
                universityName = "Coventry University",
                courseName = "M.Sc. in Global Healthcare Management",
                country = "United Kingdom",
                degreeLevel = "Master",
                subject = "Healthcare Management",
                tuitionFee = "৳18,50,000 / Year",
                duration = "1 Year",
                intake = "September 2026",
                ieltsRequirement = 6.5,
                topikRequirement = 0,
                description = "Located in the heart of Midlands, Coventry is renowned for project-based learning and excellent post-study work visa support for Bangladeshi healthcare leaders.",
                isVerified = true,
                scholarshipAvailable = "£2,500 International Vice-Chancellor Award",
                location = "Coventry, United Kingdom",
                acceptanceRate = "32%"
            ),
            Program(
                id = "prog_uk_2",
                universityName = "University of Portsmouth",
                courseName = "B.Eng. (Hons) in Mechanical and Manufacturing Engineering",
                country = "United Kingdom",
                degreeLevel = "Bachelor",
                subject = "Engineering",
                tuitionFee = "৳21,0,000 / Year",
                duration = "3 Years",
                intake = "September 2026",
                ieltsRequirement = 6.0,
                topikRequirement = 0,
                description = "Portsmouth is high-ranked in student satisfaction with state-of-the-art engineering laboratories and deep integration with engineering industries along the south coast.",
                isVerified = true,
                scholarshipAvailable = "Up to £5,000 Chancellor Merit Scholarship",
                location = "Portsmouth, United Kingdom",
                acceptanceRate = "79%"
            ),
            Program(
                id = "prog_de_1",
                universityName = "SRH Berlin University of Applied Sciences",
                courseName = "M.A. in International Management (No IELTS Option)",
                country = "Germany",
                degreeLevel = "Master",
                subject = "Business Administration",
                tuitionFee = "৳11,0,000 / Year",
                duration = "2 Years",
                intake = "October 2026",
                ieltsRequirement = 0.0, // 0 means MOI (Medium of Instruction) accepted
                topikRequirement = 0,
                description = "Located in Berlin, this program focuses on building practical entrepreneurial leadership capability with optional German language coaching and high job prospective.",
                isVerified = true,
                scholarshipAvailable = "20% Early Bird Scholarship",
                location = "Berlin, Germany",
                acceptanceRate = "82%"
            ),
            Program(
                id = "prog_us_1",
                universityName = "Arizona State University",
                courseName = "M.S. in Information Technology (STEM)",
                country = "USA",
                degreeLevel = "Master",
                subject = "Information Technology",
                tuitionFee = "৳36,50,000 / Year",
                duration = "1.5 Years",
                intake = "September 2026",
                ieltsRequirement = 6.5,
                topikRequirement = 0,
                description = "ASU is ranked #1 for innovation in the US. This IT program has strong STEM extension opportunities and post-study work visa support in Phoenix and Silicon Valley.",
                isVerified = true,
                scholarshipAvailable = "Up to $10,000 New American University Award",
                location = "Tempe, Arizona, USA",
                acceptanceRate = "88%"
            ),
            Program(
                id = "prog_ca_1",
                universityName = "University of Windsor",
                courseName = "Master of Applied Computing",
                country = "Canada",
                degreeLevel = "Master",
                subject = "Computer Science",
                tuitionFee = "৳28,0,000 / Year",
                duration = "2 Years",
                intake = "September 2026",
                ieltsRequirement = 6.5,
                topikRequirement = 0,
                description = "Renowned practical computer science master in Ontario with mandatory internship options and high eligibility for Canadian PGWP post-graduation permit.",
                isVerified = true,
                scholarshipAvailable = "CAD 5,000 Entrance Scholarship",
                location = "Windsor, Ontario, Canada",
                acceptanceRate = "60%"
            ),
            Program(
                id = "prog_au_1",
                universityName = "Macquarie University",
                courseName = "Master of Business Analytics",
                country = "Australia",
                degreeLevel = "Master",
                subject = "Data Analytics",
                tuitionFee = "৳32,0,000 / Year",
                duration = "2 Years",
                intake = "July 2026",
                ieltsRequirement = 6.5,
                topikRequirement = 0,
                description = "Located in Sydney's high-tech corridor, Macquarie boasts incredible corporate links and extended post-study visa rights for regional growth sectors.",
                isVerified = true,
                scholarshipAvailable = "AUD 10,000 Vice-Chancellor Academic Scholarship",
                location = "Sydney, New South Wales, Australia",
                acceptanceRate = "40%"
            )
        )
    }

    fun getNotificationsEnabled(): Boolean {
        return prefs.getBoolean("notifications_enabled", true)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("notifications_enabled", enabled).apply()
    }

    fun getDefaultChecklist(): List<ChecklistItem> {
        return listOf(
            ChecklistItem(
                id = "chk_passport",
                title = "Passport Validity Check",
                description = "Ensure passport is valid for at least 1 year from travel date (Minimum 6 empty pages).",
                category = "Visa",
                isChecked = false
            ),
            ChecklistItem(
                id = "chk_transcripts",
                title = "Academic Transcripts",
                description = "SSC & HSC transcripts certified by the Education Board & Ministry of Education.",
                category = "University",
                isChecked = false
            ),
            ChecklistItem(
                id = "chk_certificates",
                title = "Board Certificates Attestation",
                description = "Original certificates with official Ministry of Foreign Affairs (MoFA) seal.",
                category = "University",
                isChecked = false
            ),
            ChecklistItem(
                id = "chk_language",
                title = "Language Proficiency (IELTS/TOPIK)",
                description = "Official language score report (IELTS 6.0+ or TOPIK 3+ depending on course).",
                category = "University",
                isChecked = false
            ),
            ChecklistItem(
                id = "chk_sop",
                title = "Statement of Purpose (SOP)",
                description = "Draft a compelling personal narrative explaining your academic motivation.",
                category = "University",
                isChecked = false
            ),
            ChecklistItem(
                id = "chk_bank",
                title = "Bank Solvency & Statement",
                description = "Financial guarantee representation with required USD equivalent balance ($10k - $20k).",
                category = "Visa",
                isChecked = false
            ),
            ChecklistItem(
                id = "chk_police",
                title = "Police Clearance Certificate",
                description = "Obtained from Bangladesh Police and attested by Ministry of Foreign Affairs.",
                category = "Visa",
                isChecked = false
            ),
            ChecklistItem(
                id = "chk_medical",
                title = "Medical TB Screen Report",
                description = "Tuberculosis clearance report from a designated government panel hospital.",
                category = "Visa",
                isChecked = false
            )
        )
    }

    fun saveChecklist(email: String, items: List<ChecklistItem>) {
        try {
            val json = checklistItemListAdapter.toJson(items)
            prefs.edit().putString("checklist_$email", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getChecklist(email: String): List<ChecklistItem> {
        val json = prefs.getString("checklist_$email", null)
        if (json != null) {
            try {
                return checklistItemListAdapter.fromJson(json) ?: emptyList()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        val defaults = getDefaultChecklist()
        saveChecklist(email, defaults)
        return defaults
    }
}
