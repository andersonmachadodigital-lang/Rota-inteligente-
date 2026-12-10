package com.rotainteligente.app

import android.content.Context

object Estado {
    @Volatile var servico: ServicoOferta? = null
    @Volatile var ultimoTexto: String = ""
    @Volatile var ultimaOferta: String = ""
}

object Config {
    private const val ARQUIVO = "rota_config"

    fun carregar(ctx: Context): Metas {
        val p = ctx.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE)
        val padrao = Metas()
        return Metas(
            horaVerde = p.getString("horaVerde", null)?.toDoubleOrNull() ?: padrao.horaVerde,
            horaAmarelo = p.getString("horaAmarelo", null)?.toDoubleOrNull() ?: padrao.horaAmarelo,
            kmVerde = p.getString("kmVerde", null)?.toDoubleOrNull() ?: padrao.kmVerde,
            kmAmarelo = p.getString("kmAmarelo", null)?.toDoubleOrNull() ?: padrao.kmAmarelo,
            custoPorKm = p.getString("custoPorKm", null)?.toDoubleOrNull() ?: padrao.custoPorKm
        )
    }

    fun salvar(ctx: Context, m: Metas) {
        ctx.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE).edit()
            .putString("horaVerde", m.horaVerde.toString())
            .putString("horaAmarelo", m.horaAmarelo.toString())
            .putString("kmVerde", m.kmVerde.toString())
            .putString("kmAmarelo", m.kmAmarelo.toString())
            .putString("custoPorKm", m.custoPorKm.toString())
            .apply()
    }
}
