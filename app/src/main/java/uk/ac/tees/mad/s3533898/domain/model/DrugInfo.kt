package uk.ac.tees.mad.s3533898.domain.model

import uk.ac.tees.mad.s3533898.data.remote.dto.DrugLabelDto

/** Normalised drug information fetched from openFDA. */
data class DrugInfo(
    val name: String,
    val brandName: String? = null,
    val genericName: String? = null,
    val manufacturer: String? = null,
    val rxcui: String? = null,
    val purpose: String? = null,
    val dosage: String? = null,
    val warnings: String? = null,
    val interactions: String? = null
)

private fun List<String>?.firstClean(): String? =
    this?.firstOrNull()?.trim()?.takeIf { it.isNotBlank() }

private fun List<String>?.joinClean(): String? =
    this?.joinToString("\n\n")?.trim()?.takeIf { it.isNotBlank() }

fun DrugLabelDto.toDrugInfo(): DrugInfo {
    val brand = openfda?.brandName.firstClean()
    val generic = openfda?.genericName.firstClean()
    return DrugInfo(
        name = brand ?: generic ?: "Unknown medicine",
        brandName = brand,
        genericName = generic,
        manufacturer = openfda?.manufacturerName.firstClean(),
        rxcui = openfda?.rxcui.firstClean(),
        purpose = (purpose ?: indications).joinClean(),
        dosage = dosage.joinClean(),
        warnings = warnings.joinClean(),
        interactions = drugInteractions.joinClean()
    )
}

/** Carry FDA fields into a stored Medicine. */
fun Medicine.withFda(info: DrugInfo) = copy(
    name = if (name.isBlank()) info.name else name,
    genericName = info.genericName,
    brandName = info.brandName,
    rxcui = info.rxcui,
    fdaPurpose = info.purpose,
    fdaWarnings = info.warnings,
    fdaInteractions = info.interactions
)
