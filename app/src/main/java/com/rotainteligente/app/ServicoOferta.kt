package com.rotainteligente.app

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.LinearLayout
import android.widget.TextView

class ServicoOferta : AccessibilityService() {

    private val pacoteUber = "com.ubercab.driver"
    private val handler = Handler(Looper.getMainLooper())
    private var painel: LinearLayout? = null
    private var linhaTitulo: TextView? = null
    private var linhaDetalhe: TextView? = null
    private var ultimaLeitura = 0L
    private var contagem = 0

    private val esconder = Runnable { painel?.visibility = View.GONE }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Estado.servico = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        contagem++

        val agora = System.currentTimeMillis()
        if (agora - ultimaLeitura < 100) return
        ultimaLeitura = agora

        val candidatos = mutableListOf<String>()

        val sbEvento = StringBuilder()
        for (t in event.text) {
            if (!t.isNullOrBlank()) sbEvento.append(t).append(" ")
        }
        if (sbEvento.isNotEmpty()) candidatos.add(sbEvento.toString())

        var janelasUber = 0
        try {
            for (w in windows) {
                val raiz = w.root ?: continue
                if (raiz.packageName?.toString() == pacoteUber) {
                    janelasUber++
                    val sb = StringBuilder()
                    coletar(raiz, sb, 0)
                    if (sb.isNotEmpty()) candidatos.add(sb.toString())
                }
            }
        } catch (e: Exception) {
        }

        val fonte = event.source
        if (fonte != null) {
            val sb = StringBuilder()
            coletar(fonte, sb, 0)
            if (sb.isNotEmpty()) candidatos.add(sb.toString())
        }

        val resumo = "[eventos=" + contagem + " | janelasUber=" + janelasUber +
            " | " + AccessibilityEvent.eventTypeToString(event.eventType) + "] "
        val maior = candidatos.maxByOrNull { it.length }
        if (maior != null) {
            if (maior.contains("R$") || !Estado.ultimoTexto.contains("R$")) {
                Estado.ultimoTexto = resumo + maior.take(1500)
            }
        }

        for (c in candidatos) {
            val entrada = ParserOferta.ler(c) ?: continue
            if (validar(entrada) != null) continue
            val resultado = avaliar(entrada, Config.carregar(this))
            Estado.ultimaOferta = "Valor " + brl(entrada.valor) +
                " | aproximação " + num(entrada.kmAproximacao) + " km" +
                " | viagem " + num(entrada.kmPercurso) + " km" +
                " | " + num(entrada.minutos) + " min" +
                " | " + resultado.cor.name
            mostrar(resultado)
            return
        }
    }

    private fun coletar(no: AccessibilityNodeInfo?, saida: StringBuilder, nivel: Int) {
        if (no == null || nivel > 40) return
        val t = no.text
        if (!t.isNullOrBlank()) saida.append(t).append(" ")
        val d = no.contentDescription
        if (!d.isNullOrBlank()) saida.append(d).append(" ")
        for (i in 0 until no.childCount) {
            coletar(no.getChild(i), saida, nivel + 1)
        }
    }

    private fun criarPainel() {
        if (painel != null) return

        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val dp = resources.displayMetrics.density

        val caixa = LinearLayout(this)
        caixa.orientation = LinearLayout.VERTICAL
        caixa.setPadding((16 * dp).toInt(), (10 * dp).toInt(), (16 * dp).toInt(), (10 * dp).toInt())
        caixa.visibility = View.GONE

        val t = TextView(this)
        t.textSize = 28f
        t.typeface = Typeface.DEFAULT_BOLD
        t.gravity = Gravity.CENTER

        val d = TextView(this)
        d.textSize = 16f
        d.gravity = Gravity.CENTER

        caixa.addView(t)
        caixa.addView(d)

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.TOP
        lp.y = (56 * dp).toInt()

        wm.addView(caixa, lp)
        painel = caixa
        linhaTitulo = t
        linhaDetalhe = d
    }

    private fun mostrar(r: Resultado) {
        criarPainel()
        val p = painel ?: return

        val (fundo, corTxt, rotulo) = when (r.cor) {
            Cor.VERDE -> Triple("#2E7D32", Color.WHITE, "✔ VERDE")
            Cor.AMARELO -> Triple("#F9A825", Color.BLACK, "⚠ AMARELO")
            Cor.VERMELHO -> Triple("#C62828", Color.WHITE, "✖ VERMELHO")
        }

        p.setBackgroundColor(Color.parseColor(fundo))
        linhaTitulo?.setTextColor(corTxt)
        linhaDetalhe?.setTextColor(corTxt)
        linhaTitulo?.text = rotulo
        linhaDetalhe?.text = brl(r.brutoHora) + "/h  •  " +
            brl(r.receitaKm) + "/km  •  sobra " + brl(r.sobra)
        p.visibility = View.VISIBLE

        handler.removeCallbacks(esconder)
        handler.postDelayed(esconder, 4000)
    }

    fun testar() {
        mostrar(avaliar(Entrada(32.5, 3.0, 12.0, 25.0), Config.carregar(this)))
    }

    override fun onInterrupt() {
    }

    override fun onDestroy() {
        handler.removeCallbacks(esconder)
        val p = painel
        if (p != null) {
            try {
                val wm = getSystemService(WINDOW_SERVICE) as WindowManager
                wm.removeView(p)
            } catch (e: Exception) {
            }
        }
        painel = null
        if (Estado.servico === this) Estado.servico = null
        super.onDestroy()
    }
}
