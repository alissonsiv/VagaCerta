package br.edu.vagacerta

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.room.Room
import java.time.*
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    companion object {
        private var db: PatioDb? = null
        @Synchronized private fun banco(app: Application): PatioDb =
            db ?: Room.databaseBuilder(app, PatioDb::class.java, "patio.db").build().also { db = it }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = banco(application).patio()
        setContent {
            MaterialTheme(colorScheme = PatioColors) { Patio(dao) }
        }
    }
}

private fun local(t: Long) = Instant.ofEpochMilli(t).atZone(ZoneId.systemDefault())
private fun data(t: Long) = local(t).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))

@Composable private fun Campo(label: String, value: String, change: (String) -> Unit) {
    OutlinedTextField(value, change, label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = if (label.startsWith("Placa"))
            KeyboardCapitalization.Characters else KeyboardCapitalization.Sentences), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
}

@Composable private fun Titulo(text: String) = Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

@Composable private fun Patio(dao: PatioDao) {
    val pessoas by remember(dao) { dao.pessoas() }.collectAsState(emptyList())
    val carros by remember(dao) { dao.veiculos() }.collectAsState(emptyList())
    val visitas by remember(dao) { dao.visitas() }.collectAsState(emptyList())
    var tela by rememberSaveable { mutableStateOf("Portaria") }
    var form by rememberSaveable { mutableStateOf("") }
    var editar by rememberSaveable { mutableLongStateOf(0L) }
    var busca by rememberSaveable { mutableStateOf("") }
    var consulta by rememberSaveable { mutableStateOf("") }
    var aviso by rememberSaveable { mutableStateOf("") }
    var ocupado by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun executar(ok: String, acao: suspend () -> Unit) {
        if (ocupado) return
        ocupado = true
        scope.launch {
            try { acao(); form = ""; aviso = ok }
            catch (e: CancellationException) { throw e }
            catch (e: IllegalArgumentException) { aviso = e.message.orEmpty() }
            catch (e: android.database.SQLException) { aviso = "Falha ao gravar no banco local. Confira os dados e tente novamente." }
            finally { ocupado = false }
        }
    }
    BackHandler(enabled = form.isNotEmpty() || tela != "Portaria") {
        if (!ocupado) { if (form.isNotEmpty()) form = "" else tela = "Portaria"; aviso = "" }
    }
    var filtro by rememberSaveable { mutableStateOf("Hoje") }
    val hoje = LocalDate.now()
    val entradasHoje = visitas.count { local(it.entrada).toLocalDate() == hoje }
    val presentes = visitas.count { it.saida == null }
    val abas = listOf("Portaria", "Cadastros", "Ocupação")
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = RoundedCornerShape(12.dp), color = VerdeEscuro, contentColor = Lima) {
                        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                            Text("V", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("Vaga Certa", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        },
        bottomBar = {
            if (form.isEmpty()) NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                abas.forEachIndexed { i, tab ->
                    NavigationBarItem(selected = tela == tab, onClick = { tela = tab; aviso = "" },
                        icon = { IconeAba(i) },
                        label = { Text(tab) }, colors = NavigationBarItemDefaults.colors(indicatorColor = Lima))
                }
            }
        }
    ) { espaco ->
        Column(Modifier.fillMaxSize().padding(espaco).imePadding()) {
            key(tela, form, editar) {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (aviso.isNotEmpty()) Etiqueta(aviso, alerta = !aviso.endsWith("registrada.") && !aviso.endsWith("salva.") && !aviso.endsWith("salvo."))
                    when {
                        form == "Pessoa" -> PessoaForm(pessoas.find { it.id == editar }, ocupado,
                            { form = ""; aviso = "" }) { p -> executar("Pessoa salva.") { dao.salvar(p) } }
                        form == "Veículo" -> VeiculoForm(carros.find { it.id == editar }, pessoas, ocupado,
                            { form = ""; aviso = "" }) { v -> executar("Veículo salvo.") { dao.salvar(v) } }
                        tela == "Portaria" -> {
                            PainelPortaria(presentes, entradasHoje)
                            Bloco {
                                Titulo("Consultar placa")
                                Campo("Placa do veículo", busca) { busca = it; consulta = ""; aviso = "" }
                                Button(onClick = {
                                    try { consulta = placa(busca); aviso = "" }
                                    catch (e: IllegalArgumentException) { aviso = e.message.orEmpty() }
                                }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                                    IconeAba(0)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Buscar veículo")
                                }
                            }
                            if (consulta.isNotEmpty()) {
                                val v = carros.find { it.placa == consulta }
                                if (v == null) Bloco { Etiqueta("Placa sem cadastro", alerta = true); Text("Cadastre o veículo para autorizar a entrada.") }
                                else Bloco {
                                        Text(v.placa, style = MaterialTheme.typography.headlineSmall,
                                            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                                            letterSpacing = 2.sp)
                                        Etiqueta(if (v.ativo) "Entrada autorizada" else "Cadastro inativo", alerta = !v.ativo)
                                        PreviaVeiculo(v.cor)
                                        Text("${v.modelo} · ${if (v.temporario) "Temporário" else "Principal"}")
                                        pessoas.find { it.id == v.pessoa }?.let { Text("${it.nome} · ${it.registro}") }
                                        val dentro = visitas.any { it.veiculo == v.id && it.saida == null }
                                        Etiqueta(if (dentro) "Presente no pátio" else "Fora do pátio")
                                        Button(enabled = !ocupado && (dentro || v.ativo), onClick = {
                                            executar(if (dentro) "Saída registrada." else "Entrada registrada.") {
                                                dao.movimentar(v.id, !dentro)
                                            }
                                        }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                                            Text(if (dentro) "Registrar saída" else "Registrar entrada")
                                        }
                                }
                            }
                        }
                        tela == "Cadastros" -> {
                            fun abrir(tipo: String, id: Long) { editar = id; form = tipo; aviso = "" }
                            Titulo("Cadastros")
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Indicador("Pessoas", pessoas.size, Modifier.weight(1f))
                                Indicador("Veículos", carros.size, Modifier.weight(1f))
                            }
                            Titulo("Pessoas")
                            Button(onClick = { abrir("Pessoa",0) }) { Text("Cadastrar pessoa") }
                            pessoas.forEach { p ->
                                LinhaCadastro(p.nome, p.registro, 1) { abrir("Pessoa", p.id) }
                            }
                            Titulo("Veículos")
                            if (pessoas.isEmpty()) Text("Cadastre o responsável para vincular o primeiro veículo.")
                            Button(enabled = pessoas.isNotEmpty(), onClick = { abrir("Veículo",0) }) { Text("Cadastrar veículo") }
                            carros.forEach { v ->
                                val situacao = if (v.ativo) "Ativo" else "Inativo"
                                LinhaCadastro(v.placa, "${v.modelo} · $situacao", 3) { abrir("Veículo", v.id) }
                            }
                        }
                        else -> {
                            Titulo("Ocupação atual")
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Indicador("No pátio", presentes, Modifier.weight(1f))
                                Indicador("Entradas hoje", entradasHoje, Modifier.weight(1f))
                            }
                            Titulo("Movimentações")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Hoje", "No pátio", "Todas").forEach { opcao ->
                                    FilterChip(selected = filtro == opcao, onClick = { filtro = opcao },
                                        label = { Text(opcao) })
                                }
                            }
                            val exibidas = when (filtro) {
                                "Hoje" -> visitas.filter { local(it.entrada).toLocalDate() == hoje ||
                                    it.saida?.let { hora -> local(hora).toLocalDate() == hoje } == true }
                                "No pátio" -> visitas.filter { it.saida == null }
                                else -> visitas
                            }
                            if (exibidas.isEmpty()) Bloco { Text("Nenhuma movimentação neste filtro.") }
                            exibidas.groupBy { local(it.entrada).toLocalDate() to turno(local(it.entrada).toLocalTime()) }
                                .forEach { (grupo, itens) ->
                                    Text("${grupo.first.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))} · ${grupo.second}",
                                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    itens.forEach { visita ->
                                        Bloco {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically) {
                                                Titulo(visita.identificacao)
                                                Etiqueta(if (visita.saida == null) "No pátio" else "Concluída")
                                            }
                                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainer)
                                            MomentoVisita("Entrada", data(visita.entrada))
                                            visita.saida?.let { MomentoVisita("Saída", data(it)) }
                                        }
                                    }
                                }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun PessoaForm(p: Pessoa?, ocupado: Boolean, cancelar: () -> Unit, salvar: (Pessoa) -> Unit) {
    var nome by rememberSaveable { mutableStateOf(p?.nome.orEmpty()) }
    var registro by rememberSaveable { mutableStateOf(p?.registro.orEmpty()) }
    Titulo(if (p == null) "Nova pessoa" else "Editar pessoa")
    Campo("Nome",nome) { nome = it }
    Campo("Identificação funcional",registro) { registro = it }
    Button(enabled = !ocupado, onClick = { salvar(Pessoa(p?.id ?: 0,nome,registro)) }) { Text("Salvar pessoa") }
    TextButton(enabled = !ocupado, onClick = cancelar) { Text("Cancelar") }
}

@Composable private fun VeiculoForm(v: Veiculo?, pessoas: List<Pessoa>, ocupado: Boolean, cancelar: () -> Unit, salvar: (Veiculo) -> Unit) {
    var valor by rememberSaveable { mutableStateOf(v?.placa.orEmpty()) }
    var modelo by rememberSaveable { mutableStateOf(v?.modelo.orEmpty()) }
    var cor by rememberSaveable { mutableStateOf(v?.cor.orEmpty()) }
    var pessoa by rememberSaveable { mutableLongStateOf(v?.pessoa ?: 0) }
    var temp by rememberSaveable { mutableStateOf(v?.temporario ?: false) }
    var ativo by rememberSaveable { mutableStateOf(v?.ativo ?: true) }
    var menu by remember { mutableStateOf(false) }
    Titulo(if (v == null) "Novo veículo" else "Editar veículo")
    Campo("Placa",valor) { valor = it }
    Campo("Modelo",modelo) { modelo = it }
    Campo("Cor",cor) { cor = it }
    PreviaVeiculo(cor)
    Box {
        OutlinedButton(onClick = { menu = true }) { Text(pessoas.find { it.id == pessoa }?.let { "${it.nome} · ${it.registro}" } ?: "Selecionar responsável") }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            pessoas.forEach { p -> DropdownMenuItem(text = { Text("${p.nome} · ${p.registro}") }, onClick = { pessoa = p.id; menu = false }) }
        }
    }
    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) { Checkbox(temp,{ temp = it }); Text("Veículo temporário") }
    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) { Checkbox(ativo,{ ativo = it }); Text("Cadastro ativo") }
    Button(enabled = !ocupado, onClick = { salvar(Veiculo(v?.id ?: 0,pessoa,valor,modelo,cor,temp,ativo)) }) { Text("Salvar veículo") }
    TextButton(enabled = !ocupado,onClick = cancelar) { Text("Cancelar") }
}


