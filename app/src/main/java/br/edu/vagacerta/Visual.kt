package br.edu.vagacerta

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

internal val VerdeEscuro = Color(0xFF102D27)
internal val Lima = Color(0xFFE1FA98)
internal val PatioColors = lightColorScheme(
    primary = Color(0xFF22634C), onPrimary = Color.White,
    secondaryContainer = Color(0xFFE5F4D7), onSecondaryContainer = Color(0xFF153C2D),
    background = Color(0xFFF5F7F3), surface = Color.White,
    onSurface = Color(0xFF152821), onSurfaceVariant = Color(0xFF4A6156),
    surfaceContainer = Color(0xFFE9F0E8), outline = Color(0xFF70867C)
)

@Composable
internal fun PainelPortaria(presentes: Int, entradasHoje: Int) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(VerdeEscuro, Color(0xFF215745))))
            .padding(22.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Portaria", color = Color.White, style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold)
            }
            PatioIlustrado()
        }
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Indicador("No pátio", presentes, Modifier.weight(1f), destaque = true)
            Indicador("Entradas hoje", entradasHoje, Modifier.weight(1f), destaque = true)
        }
    }
}

@Composable
internal fun Indicador(rotulo: String, valor: Int, modifier: Modifier = Modifier, destaque: Boolean = false) {
    Surface(modifier, shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (destaque) Color.White.copy(alpha = .18f) else Color(0xFFDCE7D8)),
        color = if (destaque) Color.White.copy(alpha = .1f) else MaterialTheme.colorScheme.secondaryContainer,
        contentColor = if (destaque) Color.White else MaterialTheme.colorScheme.onSecondaryContainer) {
        Column(Modifier.padding(14.dp)) {
            Text(valor.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
                color = if (destaque) Lima else MaterialTheme.colorScheme.primary)
            Text(rotulo, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
internal fun Bloco(modifier: Modifier = Modifier, conteudo: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color(0xFFDFE8DC)), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = conteudo)
    }
}

@Composable
internal fun Etiqueta(texto: String, alerta: Boolean = false) {
    val esquema = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(8.dp),
        color = if (alerta) esquema.errorContainer else esquema.secondaryContainer,
        contentColor = if (alerta) esquema.onErrorContainer else esquema.onSecondaryContainer) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(6.dp).background(LocalContentColor.current, CircleShape))
            Text(texto, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
internal fun IconeAba(indice: Int) {
    val cor = LocalContentColor.current
    Canvas(Modifier.size(24.dp)) {
        val u = size.width / 24f
        val traco = 1.8f * u
        fun linha(x1: Float, y1: Float, x2: Float, y2: Float, largura: Float = traco) {
            drawLine(cor, Offset(x1 * u, y1 * u), Offset(x2 * u, y2 * u), largura,
                cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }
        when (indice) {
            0 -> {
                drawCircle(cor, 5.5f * u, Offset(10 * u, 10 * u),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(traco))
                linha(14f, 14f, 20f, 20f)
            }
            1 -> {
                drawRoundRect(cor, Offset(3 * u, 5 * u), androidx.compose.ui.geometry.Size(18 * u, 14 * u),
                    androidx.compose.ui.geometry.CornerRadius(2 * u),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(traco))
                drawCircle(cor, 2 * u, Offset(8 * u, 10 * u))
                linha(6f, 15f, 10f, 15f)
                linha(13f, 10f, 18f, 10f)
                linha(13f, 14f, 18f, 14f)
            }
            3 -> {
                drawRoundRect(cor, Offset(3 * u, 7 * u), Size(18 * u, 10 * u), CornerRadius(3 * u),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(traco))
                linha(5f, 12f, 19f, 12f)
                linha(6f, 17f, 6f, 20f)
                linha(18f, 17f, 18f, 20f)
            }
            else -> {
                linha(4f, 20f, 20f, 20f)
                linha(7f, 15f, 7f, 10f, 3 * u)
                linha(12f, 15f, 12f, 5f, 3 * u)
                linha(17f, 15f, 17f, 8f, 3 * u)
            }
        }
    }
}


@Composable
private fun PatioIlustrado() {
    Canvas(Modifier.size(90.dp)) {
        val u = size.width / 90
        rotate(-13f) {
            drawRoundRect(Color.White.copy(alpha = .09f), Offset(10 * u, 12 * u),
                Size(70 * u, 66 * u), CornerRadius(13 * u))
            val faixa = Lima.copy(alpha = .42f)
            for (x in listOf(18, 36, 54, 72)) {
                drawLine(faixa, Offset(x * u, 21 * u), Offset(x * u, 68 * u), 1.2f * u)
            }
            drawLine(faixa, Offset(18 * u, 44 * u), Offset(72 * u, 44 * u), 1.2f * u)
            drawRoundRect(Lima, Offset(38.5f * u, 22 * u), Size(13 * u, 20 * u), CornerRadius(4 * u))
            drawRoundRect(VerdeEscuro, Offset(41 * u, 27 * u), Size(8 * u, 4 * u), CornerRadius(2 * u))
            drawRoundRect(Color(0xFF8FC3A5), Offset(56.5f * u, 47 * u),
                Size(13 * u, 18 * u), CornerRadius(4 * u))
            drawRoundRect(VerdeEscuro, Offset(59 * u, 51 * u),
                Size(8 * u, 4 * u), CornerRadius(2 * u))
        }
    }
}

@Composable
internal fun LinhaCadastro(titulo: String, detalhe: String, icone: Int, abrir: () -> Unit) {
    Surface(onClick = abrir, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color(0xFFDFE8DC)), color = MaterialTheme.colorScheme.surface) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.primary) {
                Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) { IconeAba(icone) }
            }
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(detalhe, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("›", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
internal fun MomentoVisita(rotulo: String, horario: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Box(Modifier.size(8.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
        Text(rotulo, style = MaterialTheme.typography.labelLarge)
        Text(horario, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

