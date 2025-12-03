package dev.aaron.practicacalificadaaaron.Model

import com.google.gson.annotations.SerializedName

// Respuesta al crear baraja
data class DeckResponse(
    @SerializedName("deck_id") val deckId: String,
    val success: Boolean,
    val remaining: Int,
    val shuffled: Boolean
)

// Respuesta al pedir cartas
data class DrawResponse(
    val success: Boolean,
    val cards: List<CardDto>,
    val remaining: Int
)

data class CardDto(
    val code: String,
    val image: String,
    val value: String, // EJ: "QUEEN", "5", "ACE"
    val suit: String
)