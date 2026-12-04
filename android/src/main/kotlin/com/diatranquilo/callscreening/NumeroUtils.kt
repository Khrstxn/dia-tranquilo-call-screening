
package com.diatranquilo.callscreening

object NumeroUtils {

    private val separadores =
        Regex("""[\s\p{Zs}\u200B-\u200F\u202A-\u202E\u2066-\u2069\uFEFF().\u2010-\u2015\u2212-]""")

    private val formato =
        Regex("""\+?[0-9]{1,15}""")

    private val nacional =
        Regex("""[1-9][1-9](?:[2-5][0-9]{7}|9[0-9]{8})""")

    private val servico =
        Regex("""0(?:300|303|500|800|900)[0-9]{6,7}""")

    private val servicoSemZero =
        Regex("""(?:300|303|500|800|900)[0-9]{6,7}""")

    private val codigos =
        listOf("300", "303", "500", "800", "900")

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

        } else if (
            texto.startsWith("55") &&
            texto.length in 12..13
        ) {
            val restante = texto.drop(2)

            if (
                nacional.matches(restante) ||
                servico.matches(restante) ||
                servicoSemZero.matches(restante)
            ) {
                texto = restante
            }
        }

        if (servico.matches(texto)) {
            return texto
        }

        if (servicoSemZero.matches(texto)) {
            return "0$texto"
        }

        if (
            texto.startsWith("0") &&
            nacional.matches(texto.drop(1))
        ) {
            return texto.drop(1)
        }

        return texto
    }

    fun normalizarPrefixo(valor: String): String {
        var texto = limpar(valor)

        if (texto.startsWith("+55")) {
            texto = texto.drop(3)
        }

        if (texto.startsWith("+")) {
            return if (texto[1] != '0') texto else ""
        }

        if (codigos.any { texto.startsWith(it) }) {
            texto = "0$texto"
        }

        if (codigos.any { texto.startsWith("0$it") }) {
            return if (texto.length in 4..11)
                texto else ""
        }

        if (texto.startsWith("0")) {
            if (
                texto.length < 4 ||
                texto[1] == '0' ||
                texto[2] == '0'
            ) {
                return ""
            }

            texto = texto.drop(1)
        }

        return if (texto.length in 3..11)
            texto else ""
    }

    fun validarCadastro(valor: String): Boolean {
        val n = normalizar(valor)

        return nacional.matches(n) ||
            servico.matches(n) ||
            Regex("""\+[1-9][0-9]{7,14}""").matches(n)
    }

    fun correspondeAoPrefixo(
        numero: String,
        prefixo: String
    ): Boolean {

        val n = normalizar(numero)
        val p = normalizarPrefixo(prefixo)

        return n.isNotEmpty() &&
            p.isNotEmpty() &&
            n.startsWith(p)
    }
}
