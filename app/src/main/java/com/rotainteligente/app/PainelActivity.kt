package com.rotainteligente.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class PainelActivity : ComponentActivity() {

    private var atualizacao by mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PainelTela(atualizacao)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        atualizacao = atualizacao + 1
    }
}

fun paraCampo(x: Double): String {
    val s = if (x == Math.floor(x)) x.toLong().toString() else x.toString()
    return s.replace(".", ",")
}

@Composable
fun PainelTela(tick: Int) {
    val ctx = LocalContext.current
    val salvas = remember { Config.carregar(ctx) }

    var ativo by remember(tick) { mutableStateOf(Estado.servico != null) }
    var ultimaOferta by remember(tick) { mutableStateOf(Estado.ultimaOferta) }
    var ultimoTexto by remember(tick) { mutableStateOf(Estado.ultimoTexto) }

    var horaVerde by remember { mutableStateOf(paraCampo(salvas.horaVerde)) }
    var horaAmarelo by remember { mutableStateOf(paraCampo(salvas.horaAmarelo)) }
    var kmVerde by remember { mutableStateOf(paraCampo(salvas.kmVerde)) }
    var kmAmarelo by remember { mutableStateOf(paraCampo(salvas.kmAmarelo)) }
    var custoKm by remember { mutableStateOf(paraCampo(salvas.custoPorKm)) }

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

        Text(
            if (ativo) "Leitor de ofertas: ATIVO ✔" else "Leitor de ofertas: DESLIGADO ✖",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text("Quando uma oferta aparecer no Uber Driver, uma faixa verde, amarela ou vermelha surge no topo da tela. O app só lê e mostra a cor: não toca em nada e não aceita corridas.")

        Button(
            onClick = { ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("1. Ativar leitor (Acessibilidade)")
        }

        OutlinedButton(
            onClick = {
                val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                i.data = Uri.parse("package:" + ctx.packageName)
                ctx.startActivity(i)
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Abrir informações do app (liberar restrições)")
        }

        Button(
            onClick = {
                val s = Estado.servico
                if (s == null) {
                    Toast.makeText(ctx, "Ative o leitor primeiro.", Toast.LENGTH_LONG).show()
                } else {
                    s.testar()
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("2. Testar faixa colorida")
        }

        OutlinedButton(
            onClick = { ctx.startActivity(Intent(ctx, MainActivity::class.java)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Abrir simulador manual")
        }

        Text("Metas", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Campo("Meta bruta por hora para verde (R$/h)", horaVerde) { horaVerde = it }
        Campo("Mínimo por hora para amarelo (R$/h)", horaAmarelo) { horaAmarelo = it }
        Campo("Referência por km para verde (R$/km)", kmVerde) { kmVerde = it }
        Campo("Mínimo por km para amarelo (R$/km)", kmAmarelo) { kmAmarelo = it }
        Campo("Custo estimado por km (R$/km)", custoKm) { custoKm = it }

        Button(
            onClick = {
                val p = Metas()
                val m = Metas(
                    horaVerde = lerNumero(horaVerde) ?: p.horaVerde,
                    horaAmarelo = lerNumero(horaAmarelo) ?: p.horaAmarelo,
                    kmVerde = lerNumero(kmVerde) ?: p.kmVerde,
                    kmAmarelo = lerNumero(kmAmarelo) ?: p.kmAmarelo,
                    custoPorKm = lerNumero(custoKm) ?: p.custoPorKm
                )
                Config.salvar(ctx, m)
                Toast.makeText(ctx, "Metas salvas.", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Salvar metas")
        }

        OutlinedButton(
            onClick = {
                val p = Metas()
                horaVerde = paraCampo(p.horaVerde)
                horaAmarelo = paraCampo(p.horaAmarelo)
                kmVerde = paraCampo(p.kmVerde)
                kmAmarelo = paraCampo(p.kmAmarelo)
                custoKm = paraCampo(p.custoPorKm)
                Config.salvar(ctx, p)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Restaurar padrões")
        }

        Text("Diagnóstico", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        OutlinedButton(
            onClick = {
                ativo = Estado.servico != null
                ultimaOferta = Estado.ultimaOferta
                ultimoTexto = Estado.ultimoTexto
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Atualizar diagnóstico")
        }
        Text("Última oferta lida:", fontWeight = FontWeight.SemiBold)
        SelectionContainer {
            Text(if (ultimaOferta.isEmpty()) "(nenhuma ainda)" else ultimaOferta)
        }
        Text("Último texto visto no Uber Driver:", fontWeight = FontWeight.SemiBold)
        SelectionContainer {
            Text(if (ultimoTexto.isEmpty()) "(nada ainda)" else ultimoTexto)
        }
    }
}
