package uk.ac.tees.mad.s3533898.domain

import uk.ac.tees.mad.s3533898.domain.model.InteractionFlag
import uk.ac.tees.mad.s3533898.domain.model.InteractionSeverity
import uk.ac.tees.mad.s3533898.domain.model.Medicine

/**
 * Label-based interaction screening.
 *
 * Design decision: NLM retired its structured drug-interaction API (Jan 2024),
 * so instead of relying on a dead endpoint we screen the FDA label text we have
 * cached. For each pair of the user's medicines we check whether one drug's name
 * appears in the other's "drug interactions" or "warnings" text. This is a
 * screening aid only - never a guarantee - and is always shown with a disclaimer.
 */
class InteractionScreener {

    fun screen(medicines: List<Medicine>): List<InteractionFlag> {
        val flags = mutableListOf<InteractionFlag>()
        for (i in medicines.indices) {
            for (j in i + 1 until medicines.size) {
                evaluate(medicines[i], medicines[j])?.let { flags.add(it) }
            }
        }
        return flags.sortedBy { it.severity.ordinal }
    }

    private fun evaluate(a: Medicine, b: Medicine): InteractionFlag? {
        val aInteractions = a.fdaInteractions?.lowercase().orEmpty()
        val aWarnings = a.fdaWarnings?.lowercase().orEmpty()
        val bInteractions = b.fdaInteractions?.lowercase().orEmpty()
        val bWarnings = b.fdaWarnings?.lowercase().orEmpty()

        val aNames = namesOf(b)   // names of B to look for inside A's text
        val bNames = namesOf(a)   // names of A to look for inside B's text

        val inAInteractions = aNames.firstOrNull { aInteractions.containsWord(it) }
        val inBInteractions = bNames.firstOrNull { bInteractions.containsWord(it) }
        val inAWarnings = aNames.firstOrNull { aWarnings.containsWord(it) }
        val inBWarnings = bNames.firstOrNull { bWarnings.containsWord(it) }

        return when {
            inAInteractions != null || inBInteractions != null -> InteractionFlag(
                medicineA = a.name,
                medicineB = b.name,
                severity = InteractionSeverity.MODERATE,
                explanation = "${a.name} and ${b.name} may interact - one is named in the other's FDA drug-interactions information. Check with a pharmacist before taking them together."
            )
            inAWarnings != null || inBWarnings != null -> InteractionFlag(
                medicineA = a.name,
                medicineB = b.name,
                severity = InteractionSeverity.INFO,
                explanation = "${a.name} is mentioned in ${b.name}'s warnings (or vice versa). Worth reviewing with a professional."
            )
            else -> null
        }
    }

    private fun namesOf(m: Medicine): List<String> =
        listOfNotNull(m.genericName, m.brandName, m.name)
            .map { it.lowercase().trim() }
            .filter { it.length >= 4 }
            .distinct()

    private fun String.containsWord(word: String): Boolean {
        if (isBlank() || word.isBlank()) return false
        val regex = Regex("\\b" + Regex.escape(word) + "\\b")
        return regex.containsMatchIn(this)
    }
}
