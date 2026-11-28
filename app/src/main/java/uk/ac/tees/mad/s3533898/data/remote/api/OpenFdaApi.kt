package uk.ac.tees.mad.s3533898.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Query
import uk.ac.tees.mad.s3533898.data.remote.dto.OpenFdaResponse

/**
 * US FDA open drug-label service (free, keyless, HTTPS).
 * Base URL: https://api.fda.gov/
 */
interface OpenFdaApi {

    /** Search by brand or generic name, e.g. search = openfda.brand_name:"ibuprofen". */
    @GET("drug/label.json")
    suspend fun searchLabels(
        @Query("search") search: String,
        @Query("limit") limit: Int = 10
    ): OpenFdaResponse
}
