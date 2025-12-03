package dev.aaron.practicacalificadaaaron

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import dev.aaron.practicacalificadaaaron.ViewModel.GameStatus
import dev.aaron.practicacalificadaaaron.ViewModel.GameViewModel
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Colores del Tema Casino
val CasinoGreenDark = Color(0xFF0B3523) // Verde oscuro mesa
val CasinoGreenLight = Color(0xFF185638) // Verde "luz" mesa
val CasinoGold = Color(0xFFFFD700)      // Dorado para bordes/textos importantes
val CasinoRed = Color(0xFFB71C1C)       // Rojo para errores
val CardWhite = Color(0xFFEEEEEE)       // Fondo de cartas (si fallara la imagen)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CasinoScreen()
            }
        }
    }
}

@Composable
fun CasinoScreen(viewModel: GameViewModel = viewModel()) {
    val state = viewModel.gameState
    var cardCountInput by remember { mutableStateOf("2") }

    // FONDO: Mesa de fieltro con degradado radial (Efecto luz central)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(CasinoGreenLight, CasinoGreenDark),
                    radius = 1200f
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()), // Scroll por si pantallas pequeñas
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            // --- HEADER ---
            Text(
                text = "♣ BLACKJACK ROYALE ♠",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = CasinoGold,
                    shadow = Shadow(color = Color.Black, blurRadius = 4f)
                ),
                modifier = Modifier.padding(top = 24.dp)
            )

            // --- ZONA RIVAL (MÁQUINA) ---
            CasinoCardArea(title = "Croupier (Máquina)") {
                if (state.status == GameStatus.FINISHED) {
                    // Mostrar puntaje real al final
                    ScoreBadge(score = state.machineScore, label = "Rival")
                } else {
                    // Carta oculta decorativa
                    CardBack()
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- ZONA CENTRAL (ACCIONES) ---
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                when (state.status) {
                    GameStatus.LOADING -> {
                        CircularProgressIndicator(color = CasinoGold)
                        Text("Barajando...", color = Color.White)
                    }

                    GameStatus.WAITING_FOR_INPUT -> {
                        Text(
                            "¿Cuántas cartas quieres?",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Input estilizado
                        OutlinedTextField(
                            value = cardCountInput,
                            onValueChange = { if (it.length <= 1) cardCountInput = it },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CasinoGold,
                                unfocusedBorderColor = Color.White,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = CasinoGold
                            ),
                            modifier = Modifier.width(100.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = androidx.compose.ui.text.TextStyle(textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontSize = 24.sp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Botón estilo Ficha de Casino
                        Button(
                            onClick = {
                                val count = cardCountInput.toIntOrNull() ?: 0
                                viewModel.drawCards(count)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CasinoGold),
                            elevation = ButtonDefaults.buttonElevation(8.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text("APOSTAR Y JUGAR", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }

                    GameStatus.FINISHED -> {
                        // Resultado Grande
                        Text(
                            text = state.resultMessage.uppercase(),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (state.resultMessage.contains("Ganaste")) CasinoGold else Color.White,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(16.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { viewModel.startNewGame() },
                            colors = ButtonDefaults.buttonColors(containerColor = CasinoRed),
                            elevation = ButtonDefaults.buttonElevation(8.dp)
                        ) {
                            Text("NUEVA MANO", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (state.error != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "⚠ ${state.error}", color = CasinoRed, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- ZONA JUGADOR ---
            CasinoCardArea(title = "Tu Mano") {
                if (state.playerCards.isNotEmpty()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ScoreBadge(score = state.playerScore, label = "Tú")
                        Spacer(modifier = Modifier.height(10.dp))

                        // Cartas superpuestas (Efecto abanico)
                        Box(contentAlignment = Alignment.Center) {
                            state.playerCards.forEachIndexed { index, card ->
                                PlayingCard(
                                    imageUrl = card.image,
                                    modifier = Modifier
                                        .padding(start = (index * 35).dp) // Superposición
                                        .graphicsLayer {
                                            rotationZ = (index - state.playerCards.size / 2) * 5f // Rotación leve
                                        }
                                )
                            }
                        }
                    }
                } else {
                    Text("Esperando jugada...", color = Color.White.copy(alpha = 0.5f))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// --- COMPONENTES AUXILIARES PARA EL DISEÑO ---

@Composable
fun CasinoCardArea(title: String, content: @Composable () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title.uppercase(), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, letterSpacing = 2.sp)
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
fun ScoreBadge(score: Int, label: String) {
    Surface(
        color = Color.Black.copy(alpha = 0.6f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, CasinoGold)
    ) {
        Text(
            text = "$label: $score",
            color = CasinoGold,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun PlayingCard(imageUrl: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = modifier
            .width(100.dp) // Tamaño fijo carta
            .height(145.dp)
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun CardBack() {
    // Reverso de carta (Diseño simple rojo)
    Box(
        modifier = Modifier
            .width(80.dp)
            .height(115.dp)
            .background(Color(0xFF8B0000), RoundedCornerShape(6.dp))
            .border(2.dp, Color.White, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text("?", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
    }
}

