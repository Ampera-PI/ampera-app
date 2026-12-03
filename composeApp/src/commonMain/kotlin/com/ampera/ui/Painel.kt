package com.ampera.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ampera.dados.AmperaRepositorio
import com.ampera.dados.ErroAmpera
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

data class PainelEstado(
    val dispositivo: String = "Medidor",
    val codigoMqtt: String = "",
    val segundosDesdeLeitura: Long? = null,
    val tensao: Double = 0.0,
    val corrente: Double = 0.0,
    val potencia: Double = 0.0,
    val energia: Double = 0.0,
    val custo: Double = 0.0,
    val serie: List<Float> = emptyList(),
    val alertas: List<AvisoDoPainel> = emptyList(),
    val metaConsumo: Double = 0.0,
    val metaLimite: Double = 0.0,
    val carregando: Boolean = true,
    val erro: String? = null,
) {
    val aoVivo: Boolean get() = segundosDesdeLeitura != null && segundosDesdeLeitura < 15
}

data class AvisoDoPainel(val id: Long, val mensagem: String)

sealed interface PainelIntent {
    data object Atualizar : PainelIntent
    data class FecharAlerta(val id: Long) : PainelIntent
}

class PainelViewModel(private val repositorio: AmperaRepositorio) : ViewModel() {
    private val _estado = MutableStateFlow(PainelEstado())
    val estado: StateFlow<PainelEstado> = _estado

    fun aoIntent(intent: PainelIntent) {
        when (intent) {
            PainelIntent.Atualizar -> viewModelScope.launch { atualizar() }
            is PainelIntent.FecharAlerta -> viewModelScope.launch {
                runCatching { repositorio.fecharAlerta(intent.id) }
                atualizar()
            }
        }
    }

    private suspend fun atualizar() {
        try {
            val dispositivo = repositorio.listarDispositivos().firstOrNull()
            val medicoes = repositorio.listarMedicoes(dispositivo?.id, 40).sortedBy { it.instante }
            val ultima = medicoes.lastOrNull()
            val alertas = repositorio.listarAlertas().filter { it.disparado && it.ativo }
            val meta = repositorio.listarMetas().firstOrNull()
            val potencias = medicoes.map { it.potencia }
            val correntes = medicoes.map { it.corrente }
            _estado.update {
                it.copy(
                    dispositivo = dispositivo?.nome ?: "Nenhum dispositivo",
                    codigoMqtt = dispositivo?.codigoMqtt.orEmpty(),
                    segundosDesdeLeitura = ultima?.let { medicao -> segundosDesde(medicao.instante) },
                    tensao = ultima?.tensao ?: 0.0,
                    corrente = leituraEstavel(correntes, 0.02),
                    potencia = leituraEstavel(potencias, 1.0),
                    energia = ultima?.energiaKwh ?: 0.0,
                    custo = ultima?.custo ?: 0.0,
                    serie = semQuedasIsoladas(medicoes.takeLast(30).map { medicao -> medicao.potencia.toFloat() }),
                    alertas = alertas.map { alerta -> AvisoDoPainel(alerta.id, alerta.mensagem) },
                    metaConsumo = meta?.consumoKwh ?: 0.0,
                    metaLimite = meta?.limiteKwh ?: 0.0,
                    carregando = false,
                    erro = null,
                )
            }
        } catch (erro: ErroAmpera) {
            _estado.update { it.copy(carregando = false, erro = erro.message) }
        } catch (_: Exception) {
            _estado.update { it.copy(carregando = false, erro = "Sem conexão com a API") }
        }
    }
}

@Composable
fun PainelTela(modelo: PainelViewModel, largo: Boolean, aoSair: (() -> Unit)?) {
    val estado by modelo.estado.collectAsState()
    LaunchedEffect(modelo) {
        while (true) {
            modelo.aoIntent(PainelIntent.Atualizar)
            delay(1_000)
        }
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(if (largo) 28.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Cabecalho(estado, aoSair) { modelo.aoIntent(PainelIntent.Atualizar) }
        estado.alertas.forEach { aviso ->
            FaixaAlerta(aviso.mensagem) { modelo.aoIntent(PainelIntent.FecharAlerta(aviso.id)) }
        }
        estado.erro?.let { FaixaAlerta(it, Aviso) }
        if (largo) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MedidorPotencia(estado.potencia, estado.custo, Modifier.weight(1f).height(300.dp))
                Column(Modifier.weight(1.4f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Metrica("Tensão", estado.tensao, 1, "V", Raio, Azul, Modifier.weight(1f))
                        Metrica("Corrente", estado.corrente, 3, "A", Icons.Filled.Refresh, Roxo, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Metrica("Energia", estado.energia, 4, "kWh", Icons.Filled.Star, Aviso, Modifier.weight(1f))
                        Metrica("Custo", estado.custo, 2, "R$", Icons.Filled.ThumbUp, Verde, Modifier.weight(1f), prefixo = true)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                GraficoPotencia(estado.serie, Modifier.weight(1.4f))
                CartaoMeta(estado.metaConsumo, estado.metaLimite, Modifier.weight(1f))
            }
        } else {
            MedidorPotencia(estado.potencia, estado.custo, Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Metrica("Tensão", estado.tensao, 1, "V", Raio, Azul, Modifier.weight(1f))
                Metrica("Corrente", estado.corrente, 3, "A", Icons.Filled.Refresh, Roxo, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Metrica("Energia", estado.energia, 4, "kWh", Icons.Filled.Star, Aviso, Modifier.weight(1f))
                Metrica("Custo", estado.custo, 2, "R$", Icons.Filled.ThumbUp, Verde, Modifier.weight(1f), prefixo = true)
            }
            GraficoPotencia(estado.serie, Modifier.fillMaxWidth())
            CartaoMeta(estado.metaConsumo, estado.metaLimite, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun Cabecalho(estado: PainelEstado, aoSair: (() -> Unit)?, aoAtualizar: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Painel", style = MaterialTheme.typography.labelMedium)
            Text(estado.dispositivo, style = MaterialTheme.typography.headlineSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PontoPulsante(estado.aoVivo)
                Text(
                    when {
                        estado.carregando -> "Conectando…"
                        estado.segundosDesdeLeitura == null -> "Aguardando a primeira medição"
                        estado.aoVivo -> "Ao vivo · há ${estado.segundosDesdeLeitura}s"
                        else -> "Offline · última leitura há ${tempo(estado.segundosDesdeLeitura)}"
                    },
                    color = if (estado.aoVivo) Verde else TextoSuave,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (estado.codigoMqtt.isNotBlank()) {
                    Text(
                        estado.codigoMqtt,
                        color = TextoSuave,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.background(CartaoAlto, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }
        IconButton(onClick = aoAtualizar) { Icon(Icons.Filled.Refresh, contentDescription = "Atualizar", tint = TextoSuave) }
        if (aoSair != null) {
            IconButton(onClick = aoSair) { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sair", tint = TextoSuave) }
        }
    }
}

@Composable
private fun PontoPulsante(ativo: Boolean) {
    val pulso = rememberInfiniteTransition()
    val escala by pulso.animateFloat(1f, 2.4f, infiniteRepeatable(tween(1200), RepeatMode.Restart))
    val opacidade by pulso.animateFloat(0.5f, 0f, infiniteRepeatable(tween(1200), RepeatMode.Restart))
    Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
        if (ativo) {
            Box(Modifier.size(10.dp * escala).alpha(opacidade).background(Verde, CircleShape))
        }
        Box(Modifier.size(10.dp).background(if (ativo) Verde else TextoSuave, CircleShape))
    }
}

@Composable
private fun FaixaAlerta(mensagem: String, cor: Color = Perigo, aoFechar: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().background(cor.copy(alpha = 0.12f), FormaCartao).padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(Icons.Filled.Warning, contentDescription = null, tint = cor)
        Text(mensagem, color = cor, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (aoFechar != null) {
            IconButton(onClick = aoFechar) {
                Icon(Icons.Filled.Close, contentDescription = "Fechar alerta", tint = cor)
            }
        }
    }
}

@Composable
private fun MedidorPotencia(potencia: Double, custo: Double, modifier: Modifier) {
    val maximo = 2000.0
    val fracao by animateFloatAsState((potencia / maximo).toFloat().coerceIn(0f, 1f), tween(900, easing = FastOutSlowInEasing))
    val valor by animateFloatAsState(potencia.toFloat(), tween(900, easing = FastOutSlowInEasing))
    val cor = when {
        fracao > 0.85f -> Perigo
        fracao > 0.6f -> Aviso
        else -> Verde
    }
    Column(modifier.cartao().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Potência", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
            Text("máx. ${numero(maximo, 0)} W", style = MaterialTheme.typography.labelMedium)
        }
        Spacer(Modifier.weight(1f))
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(200.dp).padding(10.dp)) {
                val traco = 16.dp.toPx()
                drawArc(Linha, 135f, 270f, false, style = Stroke(traco, cap = StrokeCap.Round))
                drawArc(cor.copy(alpha = 0.25f), 135f, 270f * fracao, false, style = Stroke(traco * 2.2f, cap = StrokeCap.Round))
                drawArc(cor, 135f, 270f * fracao, false, style = Stroke(traco, cap = StrokeCap.Round))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(numero(valor.toDouble(), 0), style = MaterialTheme.typography.displaySmall)
                Text("watts", color = TextoSuave)
            }
        }
        Spacer(Modifier.weight(1f))
        Text("Custo acumulado R$ ${numero(custo, 2)}", color = Verde, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun Metrica(
    rotulo: String,
    valor: Double,
    casas: Int,
    unidade: String,
    icone: ImageVector,
    cor: Color,
    modifier: Modifier = Modifier,
    prefixo: Boolean = false,
) {
    val animado by animateFloatAsState(valor.toFloat(), tween(900, easing = FastOutSlowInEasing))
    Column(modifier.cartao().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(rotulo, style = MaterialTheme.typography.labelMedium, color = cor)
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (prefixo) Text(unidade, color = TextoSuave, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 4.dp))
            Text(numero(animado.toDouble(), casas), style = MaterialTheme.typography.headlineMedium, color = Texto, maxLines = 1)
            if (!prefixo) Text(unidade, color = TextoSuave, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 4.dp))
        }
    }
}

@Composable
private fun GraficoPotencia(serie: List<Float>, modifier: Modifier) {
    val ponta by animateFloatAsState(serie.lastOrNull() ?: 0f, tween(700, easing = FastOutSlowInEasing))
    val desenhada = if (serie.size < 2) serie else serie.dropLast(1) + ponta
    Column(modifier.cartao().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Potência recente", style = MaterialTheme.typography.titleMedium)
                Text("atualiza a cada segundo", style = MaterialTheme.typography.labelMedium)
            }
            if (serie.isNotEmpty()) {
                Text("pico ${numero((serie.maxOrNull() ?: 0f).toDouble(), 0)} W", color = Verde, style = MaterialTheme.typography.labelLarge)
            }
        }
        Canvas(Modifier.fillMaxWidth().height(170.dp)) {
            val grade = 4
            repeat(grade + 1) { i ->
                val y = size.height * i / grade
                drawLine(Linha.copy(alpha = 0.5f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            }
            if (desenhada.size < 2) return@Canvas
            val maior = (desenhada.maxOrNull() ?: 1f).coerceAtLeast(1f) * 1.2f
            val passo = size.width / desenhada.lastIndex
            val linha = Path()
            desenhada.forEachIndexed { indice, valor ->
                val x = passo * indice
                val y = size.height - (valor / maior) * size.height
                if (indice == 0) linha.moveTo(x, y) else linha.lineTo(x, y)
            }
            val area = Path().apply {
                addPath(linha)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(area, Brush.verticalGradient(listOf(Verde.copy(alpha = 0.28f), Color.Transparent)))
            drawPath(linha, Verde, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Butt, join = StrokeJoin.Miter))
            val ultimoY = size.height - (desenhada.last() / maior) * size.height
            drawCircle(Verde, 5.dp.toPx(), Offset(size.width, ultimoY))
            drawCircle(Fundo, 2.5.dp.toPx(), Offset(size.width, ultimoY))
        }
    }
}

@Composable
private fun CartaoMeta(consumo: Double, limite: Double, modifier: Modifier) {
    val fracao by animateFloatAsState(if (limite <= 0.0) 0f else (consumo / limite).toFloat().coerceIn(0f, 1f), tween(900, easing = FastOutSlowInEasing))
    val cor = when {
        fracao > 0.9f -> Perigo
        fracao > 0.7f -> Aviso
        else -> Verde
    }
    Column(modifier.cartao().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Meta de consumo", style = MaterialTheme.typography.titleMedium)
        if (limite <= 0.0) {
            Text("Cadastre uma meta em Conta › Metas", color = TextoSuave)
            return@Column
        }
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(numero(consumo, 3), style = MaterialTheme.typography.headlineMedium)
            Text("de ${numero(limite, 1)} kWh", color = TextoSuave, modifier = Modifier.padding(bottom = 4.dp))
        }
        Canvas(Modifier.fillMaxWidth().height(12.dp)) {
            val raio = CornerRadius(size.height / 2, size.height / 2)
            drawRoundRect(Linha, cornerRadius = raio)
            drawRoundRect(cor, size = Size(size.width * fracao.coerceAtLeast(0.02f), size.height), cornerRadius = raio)
        }
        Text("${numero(fracao * 100.0, 1)}% do período", color = cor, style = MaterialTheme.typography.labelLarge)
    }
}

private fun leituraEstavel(valores: List<Double>, piso: Double): Double {
    val uteis = valores.takeLast(20).filter { it >= piso }
    return if (uteis.isEmpty()) 0.0 else uteis.average()
}

private fun semQuedasIsoladas(valores: List<Float>): List<Float> {
    var ultimo = valores.firstOrNull { it >= 1f } ?: 0f
    return valores.map { valor ->
        if (valor >= 1f) ultimo = valor
        ultimo
    }
}

private fun segundosDesde(iso: String): Long? = runCatching {
    (Clock.System.now() - Instant.parse(iso)).inWholeSeconds.coerceAtLeast(0)
}.getOrNull()

private fun tempo(segundos: Long): String = when {
    segundos < 60 -> "${segundos}s"
    segundos < 3600 -> "${segundos / 60} min"
    segundos < 86_400 -> "${segundos / 3600} h"
    else -> "${segundos / 86_400} dias"
}
