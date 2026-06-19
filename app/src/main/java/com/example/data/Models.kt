package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UserProfile(
    val email: String,
    val fullName: String = "",
    val phone: String = "",
    val address: String = "",
    val dob: String = "",
    val educationLevel: String = "",
    val gpa: Double = 0.0,
    val gpaScale: Double = 4.0,
    val intendedCountry: String = "",
    val intendedIntake: String = "",
    val preferredSubject: String = "",
    val budget: String = "",
    val ieltsScore: Double = 0.0,
    val topikLevel: Int = 0,
    val passportStatus: String = "No Passport", // "No Passport", "In Process", "Ready"
    val savedPrograms: String = "",
    val completedRoadmapSteps: String = ""
) {
    fun getCompletionPercentage(): Int {
        var filled = 0
        var total = 0
        
        fun check(field: String) {
            total++
            if (field.isNotBlank() && field != "0.0" && field != "0") filled++
        }
        
        check(fullName)
        check(phone)
        check(address)
        check(dob)
        check(educationLevel)
        check(intendedCountry)
        check(intendedIntake)
        check(preferredSubject)
        check(budget)
        
        total++
        if (gpa > 0.0) filled++
        
        total++
        if (passportStatus != "No Passport") filled++
        
        return if (total == 0) 0 else (filled * 100) / total
    }
}

@JsonClass(generateAdapter = true)
data class Program(
    val id: String,
    val universityName: String,
    val courseName: String,
    val country: String,
    val degreeLevel: String, // "Bachelor", "Master", "PhD", "Diploma"
    val subject: String,
    val tuitionFee: String, // e.g. "৳12,00,000 / Year" or "$10,000 / Year"
    val duration: String,  // e.g. "4 Years", "2 Years"
    val intake: String,    // e.g. "September 2026"
    val ieltsRequirement: Double = 0.0,
    val topikRequirement: Int = 0,
    val description: String = "",
    val isVerified: Boolean = true,
    val scholarshipAvailable: String = "Up to 50%",
    val logoUrl: String = "",
    val location: String = "",
    val acceptanceRate: String = "85%"
)

@JsonClass(generateAdapter = true)
data class Application(
    val id: String,
    val programId: String,
    val universityName: String,
    val courseName: String,
    val country: String,
    val statusStage: Int = 1, // 1 to 9 (1: Application started, 2: Documents checked, 3: Assessment prepared, 4: University application prepared, 5: Submitted, 6: Waiting for result, 7: Offer received, 8: Visa file started, 9: Final decision)
    val lastUpdate: String,  // e.g. "2026-06-16"
    val nextAction: String,  // e.g. "Upload passport copy"
    val remarks: String = ""
) {
    fun getStageName(): String = when(statusStage) {
        1 -> "Application Started"
        2 -> "Documents Checked"
        3 -> "Assessment Prepared"
        4 -> "University Application Prepared"
        5 -> "Submitted"
        6 -> "Waiting for Result"
        7 -> "Offer Received"
        8 -> "Visa File Started"
        9 -> "Final Decision"
        else -> "Prospect"
    }
    
    fun getStageDescription(): String = when(statusStage) {
        1 -> "Your profile matches the university's base requirements. Initial entry established."
        2 -> "UCI compliance team is verifying your uploaded academic and personal documents."
        3 -> "A comprehensive evaluation dossier is compiled for submission to the admissions committee."
        4 -> "Final submission packets and university system profiles are securely arranged."
        5 -> "Your application has been officially dispatched to the university admissions panel."
        6 -> "Admissions registers are reviewing your dossier. Usually takes 4-8 weeks."
        7 -> "Congratulations! An official letter of offer has been issued to you."
        8 -> "UCI visa officers are assisting you with financial papers, certificates, and embassy slot filings."
        9 -> "Visa approved and registration finalized. Prepare for departure and your study abroad journey!"
        else -> "Initial program inquiry details."
    }
}

enum class DocumentType(val displayName: String) {
    PASSPORT("Passport"),
    TRANSCRIPT("Transcript"),
    CERTIFICATE("Certificate"),
    FINANCIAL_PROOF("Financial Proof"),
    LANGUAGE_CERTIFICATE("Language Certificate"),
    SOP("Statement of Purpose (SOP)"),
    PHOTO("Passport Size Photo"),
    OTHER("Other Document")
}

enum class DocumentStatus(val displayName: String) {
    MISSING("Missing"),
    UPLOADED("Uploaded"),
    CHECKING("Checking"),
    PROBLEM("Problem"),
    VERIFIED("Verified"),
    REJECTED("Rejected")
}

@JsonClass(generateAdapter = true)
data class StudentDocument(
    val type: DocumentType,
    val name: String,
    val status: DocumentStatus = DocumentStatus.MISSING,
    val fileUrl: String = "",
    val uploadedAt: String = "",
    val remarks: String = ""
)

@JsonClass(generateAdapter = true)
data class UciNotification(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val isRead: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ChatMessage(
    val id: String,
    val text: String,
    val isUser: Boolean,
    val timestamp: String
)

@JsonClass(generateAdapter = true)
data class ChecklistItem(
    val id: String,
    val title: String,
    val description: String,
    val category: String, // "University" or "Visa"
    val isChecked: Boolean = false,
    val dueDate: String? = null // YYYY-MM-DD
) {
    fun getDaysRemaining(): Long? {
        val dateStr = dueDate ?: return null
        if (dateStr.isBlank()) return null
        return try {
            val format = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            val dueDateObj = format.parse(dateStr) ?: return null
            
            val currentCal = java.util.Calendar.getInstance()
            currentCal.set(java.util.Calendar.HOUR_OF_DAY, 0)
            currentCal.set(java.util.Calendar.MINUTE, 0)
            currentCal.set(java.util.Calendar.SECOND, 0)
            currentCal.set(java.util.Calendar.MILLISECOND, 0)
            
            val dueCal = java.util.Calendar.getInstance()
            dueCal.time = dueDateObj
            dueCal.set(java.util.Calendar.HOUR_OF_DAY, 0)
            dueCal.set(java.util.Calendar.MINUTE, 0)
            dueCal.set(java.util.Calendar.SECOND, 0)
            dueCal.set(java.util.Calendar.MILLISECOND, 0)
            
            val diffMs = dueCal.timeInMillis - currentCal.timeInMillis
            diffMs / (1000 * 60 * 60 * 24)
        } catch (e: Exception) {
            null
        }
    }
}

@JsonClass(generateAdapter = true)
data class PaymentSubmission(
    val id: String,
    val student_id: String,
    val package_id: String,
    val payment_method: String, // "bKash", "Nagad"
    val sender_phone: String,
    val transaction_id: String,
    val amount: String,
    val screenshot_path: String,
    val status: String, // "Pending verification", "Approved", "Rejected", "Correction required"
    val admin_note: String,
    val submitted_at: String,
    val verified_at: String,
    val verified_by: String
)

