package uk.ac.tees.mad.s3533898.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import uk.ac.tees.mad.s3533898.data.remote.api.OpenFdaApi
import uk.ac.tees.mad.s3533898.domain.model.DrugInfo
import uk.ac.tees.mad.s3533898.domain.model.toDrugInfo
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** Fetches authoritative drug info from openFDA over HTTPS. */
@Singleton
class DrugInfoRepository @Inject constructor(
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
            val search =
                "openfda.package_ndc:\"$c\" OR openfda.product_ndc:\"$c\" OR openfda.upc:\"$c\""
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
