package com.rotainteligente.app

object ParserOferta {

    private val regexValor = Regex("""R\$\s*(\d+(?:\.\d{3})*(?:,\d{1,2})?)""")

    private val regexPar = Regex(
        """(\d+)\s*(?:minutos?|min)\b[^0-9]{0,8}?(\d+(?:[.,]\d+)?)\s*km""",
        RegexOption.IGNORE_CASE
    )

    fun ler(texto: String): Entrada? {
        val valorTxt = regexValor.find(texto)?.groupValues?.get(1) ?: return null
        val valor = valorTxt.replace(".", "").replace(",", ".").toDoubleOrNull() ?: return null

        val pares = regexPar.findAll(texto).toList()
        if (pares.size < 2) return null

        val minAprox = pares[0].groupValues[1].toDoubleOrNull() ?: return null
        val kmAprox = pares[0].groupValues[2].replace(",", ".").toDoubleOrNull() ?: return null
        val minViagem = pares[1].groupValues[1].toDoubleOrNull() ?: return null
        val kmViagem = pares[1].groupValues[2].replace(",", ".").toDoubleOrNull() ?: return null

        return Entrada(valor, kmAprox, kmViagem, minAprox + minViagem)
    }
}
