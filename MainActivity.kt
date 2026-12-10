package br.com.rotainteligente

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.max

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RotaApp() }
    }
}

@Composable
fun RotaApp() {
    var fare by remember { mutableStateOf("32,50") }
    var pickup by remember { mutableStateOf("3") }
    var trip by remember { mutableStateOf("12") }
    var minutes by remember { mutableStateOf("25") }
    val fuelPrice = 5.99
    val consumption = 10.75
    val operatingCostPerKm = 0.86
    val totalKm = (pickup.toDoubleOrNull() ?: 0.0) + (trip.toDoubleOrNull() ?: 0.0)
    val amount = fare.replace(",", ".").toDoubleOrNull() ?: 0.0
    val duration = max(1.0, minutes.toDoubleOrNull() ?: 1.0)
    val hourly = amount / duration * 60.0
    val cost = totalKm * operatingCostPerKm
    val net = amount - cost
    val perKm = if (totalKm > 0) amount / totalKm else 0.0
    val good = hourly >= 40 && perKm >= 2.0 && net > 0
    val review = hourly >= 32 && perKm >= 1.70 && net > 0
    val status = if (good) "BOA CORRIDA" else if (review) "ANALISAR" else "RUIM"
    val statusColor = if (good) Color(0xFF16834A) else if (review) Color(0xFFE09A18) else Color(0xFFC73535)

    MaterialTheme {
        Scaffold(containerColor = Color(0xFFF4F6F8)) { padding ->
            Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(18.dp)) {
                Text("ROTA INTELIGENTE", style = MaterialTheme.typography.titleLarge)
                Text("Seu copiloto de rentabilidade", color = Color.Gray)
                Spacer(Modifier.height(18.dp))
                Card(colors = CardDefaults.cardColors(containerColor = statusColor)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        Text(status, color = Color.White, style = MaterialTheme.typography.headlineSmall)
                        Text("Classificação demonstrativa baseada nas metas atuais", color = Color.White)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("SIMULADOR DE CORRIDA", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Field("Valor da oferta (R$)", fare) { fare = it }
                Field("Distância até o passageiro (km)", pickup) { pickup = it }
                Field("Distância da viagem (km)", trip) { trip = it }
                Field("Tempo estimado total (min)", minutes) { minutes = it }
                Spacer(Modifier.height(12.dp))
                Text("RESULTADO", style = MaterialTheme.typography.titleMedium)
                ResultRow("Distância total", "%.1f km".format(totalKm))
                ResultRow("Valor por km", "R$ %.2f".format(perKm))
                ResultRow("Faturamento bruto por hora", "R$ %.2f".format(hourly))
                ResultRow("Custo operacional estimado", "R$ %.2f".format(cost))
                ResultRow("Sobra estimada", "R$ %.2f".format(net))
                Spacer(Modifier.height(12.dp))
                Text("PERFIL INICIAL", style = MaterialTheme.typography.titleMedium)
                Text("Peugeot 2008 Griffe • 10,75 km/l • gasolina de referência R$ 5,99/l")
                Text("Meta bruta: R$ 40/h • Meta de referência: R$ 2,00/km")
                Spacer(Modifier.height(12.dp))
                Text("Protótipo: ainda não captura ofertas do Uber. Os custos são estimativas editáveis em versões futuras.",
                    color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun Field(label: String, value: String, onValue: (String) -> Unit) {
    OutlinedTextField(value, onValue, label = { Text(label) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), singleLine = true)
}
@Composable
fun ResultRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}
