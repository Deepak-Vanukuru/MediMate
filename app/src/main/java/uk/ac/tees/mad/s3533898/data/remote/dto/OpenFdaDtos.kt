package uk.ac.tees.mad.s3533898.data.remote.dto

import com.google.gson.annotations.SerializedName

/** openFDA Drug Label API response: https://api.fda.gov/drug/label.json */
data class OpenFdaResponse(
    @SerializedName("results") val results: List<DrugLabelDto>? = null
)

data class DrugLabelDto(
    @SerializedName("purpose") val purpose: List<String>? = null,
    @SerializedName("indications_and_usage") val indications: List<String>? = null,
    @SerializedName("dosage_and_administration") val dosage: List<String>? = null,
    @SerializedName("warnings") val warnings: List<String>? = null,
    @SerializedName("drug_interactions") val drugInteractions: List<String>? = null,
    @SerializedName("openfda") val openfda: OpenFdaFieldDto? = null
)

data class OpenFdaFieldDto(
    @SerializedName("brand_name") val brandName: List<String>? = null,
    @SerializedName("generic_name") val genericName: List<String>? = null,
    @SerializedName("manufacturer_name") val manufacturerName: List<String>? = null,
    @SerializedName("product_ndc") val productNdc: List<String>? = null,
    @SerializedName("package_ndc") val packageNdc: List<String>? = null,
    @SerializedName("rxcui") val rxcui: List<String>? = null,
    @SerializedName("route") val route: List<String>? = null
)
