package com.diatranquilo.callscreening

object NumeroUtils {

    private val separadores =
        Regex("""[\s\p{Zs}\u200B-\u200F\u202A-\u202E\u2066-\u2069\uFEFF().\u2010-\u2015\u2212-]""")

    private val formato = Regex("""\+?[0-9]{1,15}""")
    private val nacional = Regex("""[1-9][1-9](?:[2-5][0-9]{7}|9[0-9]{8})""")
    private val servico = Regex("""0(?:300|303|500|800|900)[0-9]{6,7}""")
    private val servicoSemZero = Regex("""(?:300|303|500|800|900)[0-9]{6,7}""")
    private val internacional = Regex("""\+[1-9][0-9]{7,14}""")

    private val codigos = listOf("300", "303", "500", "800", "900")

    private val ddds = setOf(
        "11", "12", "13", "14", "15", "16", "17", "18", "19",
        "21", "22", "24", "27", "28",
        "31", "32", "33", "34", "35", "37", "38",
        "41", "42", "43", "44", "45", "46", "47", "48", "49",
        "51", "53", "54", "55",
        "61", "62", "63", "64", "65", "66", "67", "68", "69",
        "71", "73", "74", "75", "77", "79",
        "81", "82", "83", "84", "85", "86", "87", "88", "89",
        "91", "92", "93", "94", "95", "96", "97", "98", "99"
    )

    private fun limpar(valor: String): String {
        val texto = valor.replace(separadores, "")
        return if (formato.matches(texto)) texto else ""
    }

    fun normalizar(valor: String): String {
        var texto = limpar(valor)
        if (texto.isEmpty()) return ""

        if (texto.startsWith("+")) {
            if (!texto.startsWith("+55")) {
                return if (texto[1] != '0') texto else ""
            }
            texto = texto.drop(3)
        } else if (texto.startsWith("55") && texto.length in 12..13) {
            val restante = texto.drop(2)
            if (nacional.matches(restante) || servico.matches(restante) ||
                servicoSemZero.matches(restante)) {
                texto = restante
            }
        }

        if (servico.matches(texto)) return texto
        if (servicoSemZero.matches(texto)) return "0$texto"

        if (texto.startsWith("0") && nacional.matches(texto.drop(1))) {
            return texto.drop(1)
        }

        return texto
    }

    fun normalizarPrefixo(valor: String): String {
        var texto = limpar(valor)
        if (texto.isEmpty()) return ""

        if (texto.startsWith("+55")) texto = texto.drop(3)

        if (texto.startsWith("+")) {
            return if (texto[1] != '0') texto else ""
        }

        if (codigos.any { texto.startsWith(it) }) texto = "0$texto"

        if (codigos.any { texto.startsWith("0$it") }) {
            return if (texto.length in 4..11) texto else ""
        }

        if (texto.startsWith("0")) {
            if (texto.length < 3 || texto[1] == '0' || texto[2] == '0') {
                return ""
            }
            texto = texto.drop(1)
        }

        // Dois digitos representam um DDD brasileiro valido.
        if (texto.length == 2) {
            return if (texto in ddds) texto else ""
        }

        return if (texto.length in 3..11) texto else ""
    }

    fun validarCadastro(valor: String): Boolean {
        val n = normalizar(valor)
        return nacional.matches(n) || servico.matches(n) || internacional.matches(n)
    }

    fun correspondeAoPrefixo(numero: String, prefixo: String): Boolean {
        val n = normalizar(numero)
        val p = normalizarPrefixo(prefixo)
        if (n.isEmpty() || p.isEmpty()) return false

        // DDD exige um numero nacional completo, nao apenas dois digitos iniciais.
        if (p.length == 2 && p in ddds) {
            return nacional.matches(n) && n.startsWith(p)
        }

        return n.startsWith(p)
    }
}
