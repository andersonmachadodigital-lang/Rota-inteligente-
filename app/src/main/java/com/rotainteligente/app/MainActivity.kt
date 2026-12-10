package com.rotainteligente.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Tela()
                }
            }
        }
    }
}

fun corFundo(c: Cor): Color = when (c) {
    Cor.VERDE -> Color(0xFF2E7D32)
    Cor.AMARELO -> Color(0xFFF9A825)
    Cor.VERMELHO -> Color(0xFFC62828)
}

fun corTexto(c: Cor): Color = when (c) {
    Cor.AMARELO -> Color.Black
    else -> Color.White
}

fun titulo(c: Cor): String = when (c) {
    Cor.VERDE -> "✔ VERDE: dentro das metas"
    Cor.AMARELO -> "⚠ AMARELO: analisar"
    Cor.VERMELHO -> "✖ VERMELHO: abaixo dos limites"
}

@Composable
fun Campo(rotulo: String, valor: String, aoMudar: (String) -> Unit) {
    OutlinedTextField(
        value = valor,
        onValueChange = aoMudar,
        label = { Text(rotulo) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun Tela() {
    var valor by rememberSaveable { mutableStateOf("") }
    var kmApro by rememberSaveable { mutableStateOf("") }
    var kmPerc by rememberSaveable { mutableStateOf("") }
    var minutos by rememberSaveable { mutableStateOf("") }

    var horaVerde by rememberSaveable { mutableStateOf("40") }
    var horaAmarelo by rememberSaveable { mutableStateOf("32") }
    var kmVerde by rememberSaveable { mutableStateOf("2") }
    var kmAmarelo by rememberSaveable { mutableStateOf("1,70") }
    var custoKm by rememberSaveable { mutableStateOf("0,86") }

    var erro by rememberSaveable { mutableStateOf<String?>(null) }
    var resultado by remember { mutableStateOf<Resultado?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Rota Inteligente", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Simulador local. Os valores são digitados por você e as contas são estimativas.")

        Text("Nova simulação", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Campo("Valor da corrida (R$)", valor) { valor = it }
        Campo("Distância de aproximação (km)", kmApro) { kmApro = it }
        Campo("Distância do percurso (km)", kmPerc) { kmPerc = it }
        Campo("Duração total (minutos)", minutos) { minutos = it }

        Button(
            onClick = {
                val v = lerNumero(valor)
                val a = lerNumero(kmApro)
                val p = lerNumero(kmPerc)
                val t = lerNumero(minutos)
                if (v == null || a == null || p == null || t == null) {
                    erro = "Preencha todos os campos com números."
                    resultado = null
                } else {
                    val entrada = Entrada(v, a, p, t)
                    val msg = validar(entrada)
                    if (msg != null) {
                        erro = msg
                        resultado = null
                    } else {
                        val metas = Metas(
                            horaVerde = lerNumero(horaVerde) ?: 40.0,
                            horaAmarelo = lerNumero(horaAmarelo) ?: 32.0,
                            kmVerde = lerNumero(kmVerde) ?: 2.0,
                            kmAmarelo = lerNumero(kmAmarelo) ?: 1.70,
                            custoPorKm = lerNumero(custoKm) ?: 0.86
                        )
                        erro = null
                        resultado = avaliar(entrada, metas)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Avaliar", fontSize = 18.sp)
        }

        val msgErro = erro
        if (msgErro != null) {
            Text(msgErro, color = MaterialTheme.colorScheme.error)
        }

        val r = resultado
        if (r != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(corFundo(r.cor), RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Text(
                    titulo(r.cor),
                    color = corTexto(r.cor),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text("Distância total: ${num(r.kmTotal)} km")
            Text("Receita por km: ${brl(r.receitaKm)}/km")
            Text("Bruto por hora: ${brl(r.brutoHora)}/h")
            Text("Custo operacional estimado: ${brl(r.custo)}")
            Text("Sobra operacional estimada: ${brl(r.sobra)}")
            Text("Resultado estimado por hora: ${brl(r.sobraHora)}/h")
            Text("Por que esta cor:", fontWeight = FontWeight.SemiBold)
            for (motivo in r.motivos) {
                Text("• $motivo")
            }
            Text("Estimativa com valores de referência. Não é lucro líquido.")
        }

        Text("Metas (editáveis)", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Campo("Meta bruta por hora para verde (R$/h)", horaVerde) { horaVerde = it }
        Campo("Mínimo por hora para amarelo (R$/h)", horaAmarelo) { horaAmarelo = it }
        Campo("Referência por km para verde (R$/km)", kmVerde) { kmVerde = it }
        Campo("Mínimo por km para amarelo (R$/km)", kmAmarelo) { kmAmarelo = it }
        Campo("Custo estimado por km (R$/km)", custoKm) { custoKm = it }

        OutlinedButton(
            onClick = {
                horaVerde = "40"
                horaAmarelo = "32"
                kmVerde = "2"
                kmAmarelo = "1,70"
                custoKm = "0,86"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Restaurar padrões")
        }
    }
}
