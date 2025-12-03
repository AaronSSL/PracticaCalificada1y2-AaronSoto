package dev.aaron.practicacalificadaaaron.Model

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface DeckApi {
    // CORREGIDO: La URL base ya contiene "/api/deck/", solo necesitamos la parte final.
    @GET("new/shuffle/")
    suspend fun createDeck(@Query("deck_count") deckCount: Int = 1): DeckResponse

    @GET("{deck_id}/draw/")
    suspend fun drawCards(
        @Path("deck_id") deckId: String,
        @Query("count") count: Int
    ): DrawResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://deckofcardsapi.com/api/deck/"

    val api: DeckApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DeckApi::class.java)
    }
}