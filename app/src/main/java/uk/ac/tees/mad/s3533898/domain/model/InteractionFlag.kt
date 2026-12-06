package uk.ac.tees.mad.s3533898.domain.model

enum class InteractionSeverity { HIGH, MODERATE, INFO }

/** A possible interaction between two of the user's medicines. */
data class InteractionFlag(
    val medicineA: String,
    val medicineB: String,
    val severity: InteractionSeverity,
    val explanation: String
)
