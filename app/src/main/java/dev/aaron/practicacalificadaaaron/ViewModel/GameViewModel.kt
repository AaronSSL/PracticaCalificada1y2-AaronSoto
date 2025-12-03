package dev.aaron.practicacalificadaaaron.ViewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.aaron.practicacalificadaaaron.Model.CardDto
import dev.aaron.practicacalificadaaaron.Model.RetrofitClient
import kotlinx.coroutines.launch

class GameViewModel : ViewModel() {

    // Estado de la UI
    var gameState by mutableStateOf(GameState())
        private set

    init {
        startNewGame()
    }

    fun startNewGame() {
        viewModelScope.launch {
            try {
                // Generar número de la máquina (Regla 5: random 16-21)
                val machineScore = (16..21).random()

                // Crear baraja en la API
                val deckResponse = RetrofitClient.api.createDeck()

                gameState = GameState(
                    deckId = deckResponse.deckId,
                    machineScore = machineScore,
                    status = GameStatus.WAITING_FOR_INPUT
                )
            } catch (e: Exception) {
                gameState = gameState.copy(error = "Error al conectar: ${e.message}")
            }
        }
    }

    fun drawCards(count: Int) {
        if (count !in 2..5) return // Validación (Regla 2)

        viewModelScope.launch {
            try {
                val deckId = gameState.deckId ?: return@launch
                val response = RetrofitClient.api.drawCards(deckId, count)

                val playerScore = calculateScore(response.cards)
                val result = determineWinner(playerScore, gameState.machineScore)

                gameState = gameState.copy(
                    playerCards = response.cards,
                    playerScore = playerScore,
                    resultMessage = result,
                    status = GameStatus.FINISHED
                )
            } catch (e: Exception) {
                gameState = gameState.copy(error = "Error al pedir cartas")
            }
        }
    }

    // Reglas de puntaje (Regla: J,Q,K=10; A=11; Num=Valor)
    private fun calculateScore(cards: List<CardDto>): Int {
        var score = 0
        for (card in cards) {
            score += when (card.value) {
                "ACE" -> 11
                "KING", "QUEEN", "JACK" -> 10
                else -> card.value.toIntOrNull() ?: 0
            }
        }
        return score
    }

    // Comparación (Regla 6)
    private fun determineWinner(player: Int, machine: Int): String {
        return when {
            player > 21 -> "Perdiste (Te pasaste de 21)"
            player > machine -> "¡Ganaste! ($player vs $machine)"
            player == machine -> "Empate ($player vs $machine)"
            else -> "La máquina gana ($machine vs $player)"
        }
    }
}

// Estados auxiliares
data class GameState(
    val deckId: String? = null,
    val machineScore: Int = 0,
    val playerCards: List<CardDto> = emptyList(),
    val playerScore: Int = 0,
    val resultMessage: String = "",
    val error: String? = null,
    val status: GameStatus = GameStatus.LOADING
)

enum class GameStatus { LOADING, WAITING_FOR_INPUT, FINISHED }