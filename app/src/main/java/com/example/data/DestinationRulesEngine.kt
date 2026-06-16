package com.example.data

/**
 * Destination Rules Engine Service
 * Takes the user's destination country and study level as inputs to filter the document checklist
 * and determine specific mandatory documents (e.g., Apostilles for Korea, Financial affidavits for Canada).
 */
object DestinationRulesEngine {

    /**
     * Determines and returns the list of required documents for a given country and study level.
     */
    fun determineRequiredDocuments(country: String, studyLevel: String): List<String> {
        val list = mutableListOf<String>()

        // 1. Universally Required Core across all international admissions
        list.add("Passport")
        list.add("SSC Certificate")
        list.add("HSC Certificate")
        list.add("SSC Mark Sheet")
        list.add("HSC Mark Sheet")
        list.add("Passport-size photographs")
        list.add("White-background photo requirement")

        // 2. Specific Mandatory Documents determined by Country Rules Engine
        when (country) {
            "South Korea" -> {
                list.add("SSC Apostille")
                list.add("HSC Apostille")
                list.add("Family Certificate")
                list.add("Bank Solvency Certificate")
                list.add("Financial Affidavit")
            }
            "Malaysia" -> {
                list.add("Bank Statement")
                list.add("35x45 mm photographs")
            }
            "Canada" -> {
                list.add("IELTS Certificate")
                list.add("Sponsor TIN")
                list.add("Sponsor Tax Documents for the Last Two Years")
                list.add("Salary Certificate")
                list.add("Bank Statement")
                list.add("Bank Solvency Certificate")
                list.add("Financial Affidavit")
            }
            "Europe/Cyprus", "Germany" -> {
                list.add("IELTS Certificate")
                list.add("Birth Certificate")
                list.add("NID with English Translation")
                list.add("Bank Solvency Certificate")
                list.add("Financial Affidavit")
                list.add("General Affidavit")
            }
            else -> {
                // Fallback custom default list
                list.add("Birth Certificate")
                list.add("Bank Statement")
            }
        }

        // 3. Specific Mandatory Documents determined by Degree Study Level
        if (studyLevel.contains("Master", ignoreCase = true) || studyLevel.contains("PhD", ignoreCase = true) || studyLevel.contains("Graduate", ignoreCase = true)) {
            list.add("Bachelor Certificate")
            list.add("Bachelor Mark Sheet")
            
            // South Korea requires graduate degrees to also have their bachelor certificates apostilled/consularized
            if (country == "South Korea") {
                list.add("Bachelor Apostille")
            }
        }

        return list.distinct()
    }

    /**
     * Helper to retrieve a quick rule description for display in the UI.
     */
    fun getRuleDescription(country: String): String {
        return when (country) {
            "South Korea" -> "🇰🇷 South Korea: Strict on-device Apostille verification required for high school credentials. Family book registry is mandatory to evaluate relationship ties."
            "Malaysia" -> "🇲🇾 Malaysia: Requires precise EMGS physical dimensions (35x45mm white backdrop photos) and standard bank statements tracking 3-month histories."
            "Canada" -> "🇨🇦 Canada SPP: Requires rigorous financial status validation (Sponsor TIN and Tax registry logs spanning 2 fiscal periods) paired with certified IELTS proof."
            else -> "🇪🇺 Europe/Cyprus: Requires English affidavit of sponsorship, registered Birth Certificate translation, and standard bank solvency validations."
        }
    }
}
