package com.rotainteligente.app

import java.util.Locale

enum class Cor { VERDE, AMARELO, VERMELHO }

data class Metas(
    val horaVerde: Double = 40.0,
    val horaAmarelo: Double = 32.0,
    val kmVerde: Double = 2.0,
    val kmAmarelo: Double = 1.70,
    val custoPorKm: Double = 0.86
)

data class Entrada(
    val valor: Double,
    val kmAproximacao: Double,
    val kmPercurso: Double,
    val minutos: Double
)

data class Resultado(
    val cor: Cor,
    val kmTotal: Double,
    val receitaKm: Double,
    val brutoHora: Double,
    val custo: Double,
    val sobra: Double,
    val sobraHora: Double,
    val motivos: List<String>
)

private val BR: Locale = Locale.forLanguageTag("pt-BR")

fun num(x: Double): String = String.format(BR, "%,.2f", x)

fun brl(x: Double): String = "R$ " + num(x)

fun lerNumero(texto: String): Double? =
    texto.trim().replace(",", ".").toDoubleOrNull()

fun arredonda(x: Double): Double = Math.round(x * 100.0) / 100.0

fun validar(e: Entrada): String? {
    if (e.valor < 0 || e.kmAproximacao < 0 || e.kmPercurso < 0) {
        return "Valor e distâncias não podem ser negativos."
    }
    if (e.kmAproximacao + e.kmPercurso <= 0.0) {
        return "A distância total precisa ser maior que zero."
    }
    if (e.minutos <= 0.0) {
        return "A duração precisa ser maior que zero."
    }
    return null
}

fun avaliar(e: Entrada, m: Metas): Resultado {
    val kmTotal = e.kmAproximacao + e.kmPercurso
    val receitaKm = arredonda(e.valor / kmTotal)
    val brutoHora = arredonda(e.valor / e.minutos * 60.0)
    val custo = arredonda(kmTotal * m.custoPorKm)
    val sobra = arredonda(e.valor - custo)
    val sobraHora = arredonda(sobra / e.minutos * 60.0)

    val horaVerde = brutoHora >= m.horaVerde
    val horaAmarela = brutoHora >= m.horaAmarelo
    val kmVerde = receitaKm >= m.kmVerde
    val kmAmarelo = receitaKm >= m.kmAmarelo
    val sobraPositiva = sobra > 0.0

    val motivos = mutableListOf<String>()

    if (horaVerde) {
        motivos.add("Bruto por hora: meta atingida (${brl(brutoHora)}/h).")
    } else if (horaAmarela) {
        motivos.add("Bruto por hora: faixa intermediária (${brl(brutoHora)}/h, meta ${brl(m.horaVerde)}/h).")
    } else {
        motivos.add("Bruto por hora: abaixo do mínimo (${brl(brutoHora)}/h, mínimo ${brl(m.horaAmarelo)}/h).")
    }

    if (kmVerde) {
        motivos.add("Receita por km: referência atingida (${brl(receitaKm)}/km).")
    } else if (kmAmarelo) {
        motivos.add("Receita por km: faixa intermediária (${brl(receitaKm)}/km, referência ${brl(m.kmVerde)}/km).")
    } else {
        motivos.add("Receita por km: abaixo do mínimo (${brl(receitaKm)}/km, mínimo ${brl(m.kmAmarelo)}/km).")
    }

    if (sobraPositiva) {
        motivos.add("Sobra operacional estimada positiva (${brl(sobra)}).")
    } else {
        motivos.add("Sobra operacional estimada não positiva (${brl(sobra)}).")
    }

    val cor = when {
        horaVerde && kmVerde && sobraPositiva -> Cor.VERDE
        horaAmarela && kmAmarelo && sobraPositiva -> Cor.AMARELO
        else -> Cor.VERMELHO
    }

    return Resultado(cor, kmTotal, receitaKm, brutoHora, custo, sobra, sobraHora, motivos)
}
