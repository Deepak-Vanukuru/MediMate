package uk.ac.tees.mad.s3533898.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import uk.ac.tees.mad.s3533898.data.remote.api.OpenFdaApi
import uk.ac.tees.mad.s3533898.domain.model.DrugInfo
import uk.ac.tees.mad.s3533898.domain.model.toDrugInfo
import java.io.IOException

/** Fetches authoritative drug info from openFDA over HTTPS. */
class DrugInfoRepository constructor(
    private val api: OpenFdaApi
) {
    /** Search by brand or generic name. */
    suspend fun searchByName(query: String): Result<List<DrugInfo>> = withContext(Dispatchers.IO) {
        val q = query.trim()
        if (q.isBlank()) return@withContext Result.success(emptyList())
        try {
            val search = "openfda.brand_name:\"$q\" OR openfda.generic_name:\"$q\""
            val results = api.searchLabels(search = search, limit = 15)
                .results.orEmpty()
                .map { it.toDrugInfo() }
                .distinctBy { it.name.lowercase() }
            Result.success(results)
        } catch (e: HttpException) {
            // openFDA returns 404 when nothing matches — that's an empty result.
            if (e.code() == 404) Result.success(emptyList()) else Result.failure(e)
        } catch (e: IOException) {
            Result.failure(e)
        }
    }

    /** Look up by a scanned NDC/UPC barcode. */
    suspend fun lookupByBarcode(code: String): Result<DrugInfo?> = withContext(Dispatchers.IO) {
        val c = code.trim()
        if (c.isBlank()) return@withContext Result.success(null)
        try {
            val search = barcodeSearchQuery(c)
            val info = api.searchLabels(search = search, limit = 1)
                .results.orEmpty().firstOrNull()?.toDrugInfo()
            Result.success(info)
        } catch (e: HttpException) {
            if (e.code() == 404) Result.success(null) else Result.failure(e)
        } catch (e: IOException) {
            Result.failure(e)
        }
    }
}

/**
 * Builds the openFDA query for a scanned code. A US medicine box carries a
 * 12-digit UPC-A, but openFDA stores UPCs with a leading zero (13 digits), and
 * the middle 10 digits are the NDC, which openFDA stores with hyphens. So one
 * scan is matched against every form it can take. Kept pure so it is unit tested.
 */
internal fun barcodeSearchTerms(code: String): List<String> {
    val raw = code.trim()
    var digits = raw.filter { it.isDigit() }
    // GS1 DataMatrix / GS1-128 element string: (01) + 14-digit GTIN.
    if (digits.length > 14 && digits.startsWith("01")) digits = digits.substring(2, 16)
    if (digits.length == 14 && digits.startsWith("0")) digits = digits.drop(1)
    val terms = linkedSetOf<String>()
    if (raw.isNotBlank()) terms += raw
    if (digits.isEmpty()) return terms.toList()
    terms += digits
    val upc12 = when {
        digits.length == 12 -> digits
        digits.length == 13 && digits.startsWith("0") -> digits.drop(1)
        else -> null
    }
    if (upc12 != null) {
        terms += upc12
        terms += "0$upc12"
        if (upc12.startsWith("3")) {
            val ndc = upc12.substring(1, 11)
            terms += "${ndc.substring(0, 4)}-${ndc.substring(4, 8)}-${ndc.substring(8)}"
            terms += "${ndc.substring(0, 5)}-${ndc.substring(5, 8)}-${ndc.substring(8)}"
            terms += "${ndc.substring(0, 5)}-${ndc.substring(5, 9)}-${ndc.substring(9)}"
        }
    }
    return terms.toList()
}

internal fun barcodeSearchQuery(code: String): String =
    barcodeSearchTerms(code).joinToString(" OR ") { t ->
        "openfda.package_ndc:\"$t\" OR openfda.product_ndc:\"$t\" OR openfda.upc:\"$t\""
    }
