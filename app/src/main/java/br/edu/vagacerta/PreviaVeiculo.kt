package br.edu.vagacerta

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.Normalizer
import java.util.Locale

private fun corDaCarroceria(texto: String): Color? {
    val nome = Normalizer.normalize(texto.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
        .replace('-', ' ')
        .replace(Regex("\\s+"), " ")
    if (Regex("#[0-9a-f]{6}").matches(nome)) {
        return Color(0xFF000000 or nome.drop(1).toLong(16))
    }
    val rgb = when {
        nome == "azul claro" -> 0x83C6EB
        nome in setOf("azul marinho", "azul escuro") -> 0x233B68
        nome == "verde claro" -> 0x88BA69
        nome == "verde escuro" -> 0x205140
        nome in setOf("vinho", "bordo", "vermelho escuro") -> 0x772F49
        nome.startsWith("grafite") || nome == "cinza escuro" -> 0x4A535E
        else -> when (nome.substringBefore(' ')) {
            "azul" -> 0x3479CF
            "verde" -> 0x34875C
            "vermelho", "vermelha" -> 0xCB3D49
            "branco", "branca" -> 0xFAFAF7
            "preto", "preta" -> 0x242934
            "cinza" -> 0x78838F
            "prata", "prateado", "prateada" -> 0xBFC9D3
            "amarelo", "amarela" -> 0xF2C044
            "laranja" -> 0xEE823A
            "marrom", "castanho" -> 0x8B5E4D
            "bege", "champagne" -> 0xD9C4A1
            "dourado", "dourada" -> 0xC69845
            "roxo", "roxa", "violeta" -> 0x8054A9
            "rosa" -> 0xE57FAB
            "bronze", "cobre" -> 0xBB7356
            else -> return null
        }
    }
    return Color(0xFF000000 or rgb.toLong())
}

@Composable
internal fun PreviaVeiculo(cor: String) {
    val carroceria = remember(cor) { corDaCarroceria(cor) }
    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
            Canvas(Modifier.fillMaxWidth().height(96.dp)) {
                val unidade = minOf(size.width / 240f, size.height / 104f)
                val centro = Offset(size.width / 2, size.height / 2)
                val origem = centro - Offset(120 * unidade, 52 * unidade)
                fun ponto(x: Float, y: Float) = origem + Offset(x * unidade, y * unidade)

                drawOval(Color(0x1A102D27), ponto(16f, 79f), Size(208 * unidade, 15 * unidade))
                val perfil = Path().apply {
                    val inicio = ponto(21f, 70f)
                    moveTo(inicio.x, inicio.y)
                    fun linha(x: Float, y: Float) = ponto(x, y).let { lineTo(it.x, it.y) }
                    fun curva(cx: Float, cy: Float, x: Float, y: Float) {
                        val controle = ponto(cx, cy)
                        val fim = ponto(x, y)
                        quadraticTo(controle.x, controle.y, fim.x, fim.y)
                    }
                    linha(21f, 61f)
                    curva(21f, 49f, 39f, 47f)
                    linha(58f, 44f)
                    linha(78f, 25f)
                    curva(84f, 19f, 98f, 19f)
                    linha(143f, 19f)
                    curva(157f, 19f, 167f, 29f)
                    linha(185f, 45f)
                    linha(205f, 50f)
                    curva(220f, 54f, 220f, 66f)
                    linha(220f, 75f)
                    curva(220f, 81f, 212f, 81f)
                    linha(29f, 81f)
                    curva(21f, 81f, 21f, 70f)
                    close()
                }
                val contorno = Color(0xFF253640)
                drawPath(perfil, carroceria ?: Color(0xFFAEB8BD))
                drawPath(perfil, contorno, style = Stroke(1.6f * unidade))
                val vidros = Path().apply {
                    listOf(ponto(69f, 44f), ponto(86f, 28f), ponto(96f, 25f),
                        ponto(143f, 25f), ponto(155f, 29f), ponto(173f, 44f)).forEachIndexed { i, p ->
                        if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                    }
                    close()
                }
                drawPath(vidros, Color(0xFF335264))
                drawLine(contorno, ponto(123f, 24f), ponto(123f, 45f), 3 * unidade)
                drawLine(contorno.copy(alpha = .45f), ponto(124f, 48f), ponto(124f, 73f), unidade)
                drawLine(Color(0xFFFFE6A3), ponto(211f, 58f), ponto(218f, 61f), 4 * unidade)
                drawLine(Color(0xFFE74858), ponto(22f, 58f), ponto(28f, 57f), 4 * unidade)
                for (x in listOf(61f, 181f)) {
                    drawCircle(contorno, 15 * unidade, ponto(x, 79f))
                    drawCircle(Color(0xFFAEBBC4), 8 * unidade, ponto(x, 79f))
                    drawCircle(contorno, 3 * unidade, ponto(x, 79f))
                }
            }
            if (carroceria == null) {
                Text(if (cor.isBlank()) "Informe a cor para ver a prévia." else "Prévia neutra · ${cor.trim()}",
                    style = MaterialTheme.typography.labelMedium)
            } else {
                Text("Cor cadastrada · ${cor.trim()}", style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

