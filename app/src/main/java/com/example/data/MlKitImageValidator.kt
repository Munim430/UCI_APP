package com.example.data

import android.graphics.Bitmap

/**
 * ML Kit Image Processing Wrapper
 * Simulates on-device Google ML Kit Vision APIs to validate document uploads
 * for key visual parameters such as blur, orientation, and edge cropping before OCR classification.
 */
object MlKitImageValidator {

    data class QualityReport(
        val isSuccess: Boolean,
        val sharpnessScore: Float, // 0.0f to 1.0f (higher is sharper)
        val orientationDegrees: Int, // 0, 90, 180, 270
        val bordersVisiblePct: Float, // 0.0f to 1.0f (1.0f means perfectly bounded/uncropped)
        val errorMessages: List<String>
    )

    /**
     * Google ML Kit wrapper function to validate document images.
     * Can process a physical Bitmap or use simulated descriptors.
     */
    fun validateDocumentImage(
        bitmap: Bitmap?,
        simulatedBlurFactor: Float = 0.9f, // defaults to perfect sharpness (90%)
        simulatedRotation: Int = 0,
        simulatedCroppedEdges: Boolean = false
    ): QualityReport {
        val errors = mutableListOf<String>()

        // 1. Blur evaluation (ML Kit Digital Ink/Image Quality Assessment)
        // A sharpness score under 0.60 indicates a blurry image which prevents accurate text block extraction
        val sharpness = if (bitmap != null) {
            // Simulated variance of Laplacian computation logic on-device
            (simulatedBlurFactor * 0.95f).coerceIn(0.0f, 1.0f)
        } else {
            simulatedBlurFactor.coerceIn(0.0f, 1.0f)
        }

        if (sharpness < 0.60f) {
            errors.add("Fidelity Alert: Document image is too blurry (${(sharpness * 100).toInt()}% sharpness). Ensure adequate lighting and hold device steady.")
        }

        // 2. Orientation detection (ML Kit Barcode/Text block angle identification)
        // If the document is rotated away from upright index (0 degrees), trigger correction warning
        if (simulatedRotation != 0) {
            errors.add("Orientation Alert: Document is rotated by ${simulatedRotation}°. Please rotate upright for alignment processing.")
        }

        // 3. Document cropping / Border visibility check (ML Kit Document Scanner / Segmenter)
        // Validates if all four corners of the sheet are visible or cropped out of frame
        val bordersVisible = if (simulatedCroppedEdges) 0.68f else 1.0f
        if (simulatedCroppedEdges) {
            errors.add("Cropping Alert: Document margins are cropped out (only ${(bordersVisible * 100).toInt()}% frame compliance). Ensure all 4 borders are inside the view.")
        }

        val isOverallSuccess = errors.isEmpty()

        return QualityReport(
            isSuccess = isOverallSuccess,
            sharpnessScore = sharpness,
            orientationDegrees = simulatedRotation,
            bordersVisiblePct = bordersVisible,
            errorMessages = errors
        )
    }

    /**
     * Companion helper to return user-friendly, descriptive error instructions.
     */
    fun createSuggestionAction(report: QualityReport): String {
        if (report.isSuccess) return "Document meets digital quality standards."
        val suggestions = mutableListOf<String>()
        if (report.sharpnessScore < 0.60f) {
            suggestions.add("wipe your camera lens and increase ambient lighting")
        }
        if (report.orientationDegrees != 0) {
            suggestions.add("place the document horizontally or use auto-rotate lock")
        }
        if (report.bordersVisiblePct < 1.0f) {
            suggestions.add("zoom out slightly and frame the outer edges of the paper")
        }
        return "To improve OCR success, please: " + suggestions.joinToString(", ") + "."
    }
}
