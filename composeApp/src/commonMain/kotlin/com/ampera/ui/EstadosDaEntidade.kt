package com.ampera.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ampera.dados.AmperaRepositorio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/** Um ViewModel por entidade, com o estado de cada campo e da lista. */
class EstadosDaEntidade(api: AmperaRepositorio) {
    private val usuario = UsuarioViewModel(api)
    private val residencia = ResidenciaViewModel(api)
    private val comodo = ComodoViewModel(api)
    private val dispositivo = DispositivoViewModel(api)
    private val sensor = SensorViewModel(api)
    private val medicao = MedicaoViewModel(api)
    private val tarifa = TarifaViewModel(api)
    private val alerta = AlertaViewModel(api)
    private val meta = MetaViewModel(api)
    private val relatorio = RelatorioViewModel(api)

    fun carregar(titulo: String?) = quando(titulo)?.carregar()
    fun limpar(titulo: String?) = quando(titulo)?.limpar()
    fun aplicar(titulo: String?, valores: Map<String, String>) = quando(titulo)?.aplicar(valores)
    fun definir(titulo: String?, chave: String, valor: String) = quando(titulo)?.definir(chave, valor)

    private fun quando(titulo: String?): EntidadeViewModel? = when (titulo) {
        "Minha conta" -> usuario
        "Residências" -> residencia
        "Cômodos" -> comodo
        "Dispositivos" -> dispositivo
        "Sensores" -> sensor
        "Medições" -> medicao
        "Tarifas" -> tarifa
        "Alertas" -> alerta
        "Metas" -> meta
        "Relatórios" -> relatorio
        else -> null
    }
}

private interface EntidadeViewModel {
    fun carregar()
    fun limpar()
    fun aplicar(valores: Map<String, String>)
    fun definir(chave: String, valor: String)
}

private class UsuarioViewModel(api: AmperaRepositorio) : ViewModel(), EntidadeViewModel {
    private val remoto = com.ampera.dados.usuario.RepositorioRemoto(api)
    val nome = MutableStateFlow("")
    val email = MutableStateFlow("")
    val senha = MutableStateFlow("")
    val telefone = MutableStateFlow("")
    val dataNascimento = MutableStateFlow("")
    val ativo = MutableStateFlow(true)
    val lista = MutableStateFlow<List<com.ampera.dados.Usuario>>(emptyList())
    override fun carregar() { viewModelScope.launch { runCatching { lista.value = remoto.listar() } } }
    override fun limpar() { nome.value = ""; email.value = ""; senha.value = ""; telefone.value = ""; dataNascimento.value = ""; ativo.value = true }
    override fun aplicar(valores: Map<String, String>) { nome.value = valores["nome"].orEmpty(); email.value = valores["email"].orEmpty(); senha.value = valores["senha"].orEmpty(); telefone.value = valores["telefone"].orEmpty(); dataNascimento.value = valores["dataNascimento"].orEmpty(); ativo.value = valores["ativo"] != "false" }
    override fun definir(chave: String, valor: String) = aplicar(mapOf("nome" to nome.value, "email" to email.value, "senha" to senha.value, "telefone" to telefone.value, "dataNascimento" to dataNascimento.value, "ativo" to ativo.value.toString()) + (chave to valor))
    fun gravar(id: Long?, form: com.ampera.dados.UsuarioForm) { viewModelScope.launch { runCatching { if (id == null) remoto.criar(form) else remoto.atualizar(id, form); carregar() } } }
    fun apagar(id: Long) { viewModelScope.launch { runCatching { remoto.apagar(id); carregar() } } }
}

private class ResidenciaViewModel(api: AmperaRepositorio) : ViewModel(), EntidadeViewModel {
    private val remoto = com.ampera.dados.residencia.RepositorioRemoto(api)
    val nome = MutableStateFlow("")
    val endereco = MutableStateFlow("")
    val cidade = MutableStateFlow("")
    val areaM2 = MutableStateFlow("")
    val numeroMoradores = MutableStateFlow("")
    val lista = MutableStateFlow<List<com.ampera.dados.Residencia>>(emptyList())
    override fun carregar() { viewModelScope.launch { runCatching { lista.value = remoto.listar() } } }
    override fun limpar() { nome.value = ""; endereco.value = ""; cidade.value = ""; areaM2.value = ""; numeroMoradores.value = "" }
    override fun aplicar(valores: Map<String, String>) { nome.value = valores["nome"].orEmpty(); endereco.value = valores["endereco"].orEmpty(); cidade.value = valores["cidade"].orEmpty(); areaM2.value = valores["areaM2"].orEmpty(); numeroMoradores.value = valores["numeroMoradores"].orEmpty() }
    override fun definir(chave: String, valor: String) = aplicar(mapOf("nome" to nome.value, "endereco" to endereco.value, "cidade" to cidade.value, "areaM2" to areaM2.value, "numeroMoradores" to numeroMoradores.value) + (chave to valor))
    fun gravar(id: Long?, form: com.ampera.dados.ResidenciaForm) { viewModelScope.launch { runCatching { if (id == null) remoto.criar(form) else remoto.atualizar(id, form); carregar() } } }
    fun apagar(id: Long) { viewModelScope.launch { runCatching { remoto.apagar(id); carregar() } } }
}

private class ComodoViewModel(api: AmperaRepositorio) : ViewModel(), EntidadeViewModel {
    private val remoto = com.ampera.dados.comodo.RepositorioRemoto(api)
    val nome = MutableStateFlow("")
    val tipo = MutableStateFlow("")
    val andar = MutableStateFlow("")
    val areaM2 = MutableStateFlow("")
    val ativo = MutableStateFlow(true)
    val lista = MutableStateFlow<List<com.ampera.dados.Comodo>>(emptyList())
    override fun carregar() { viewModelScope.launch { runCatching { lista.value = remoto.listar() } } }
    override fun limpar() { nome.value = ""; tipo.value = ""; andar.value = ""; areaM2.value = ""; ativo.value = true }
    override fun aplicar(valores: Map<String, String>) { nome.value = valores["nome"].orEmpty(); tipo.value = valores["tipo"].orEmpty(); andar.value = valores["andar"].orEmpty(); areaM2.value = valores["areaM2"].orEmpty(); ativo.value = valores["ativo"] != "false" }
    override fun definir(chave: String, valor: String) = aplicar(mapOf("nome" to nome.value, "tipo" to tipo.value, "andar" to andar.value, "areaM2" to areaM2.value, "ativo" to ativo.value.toString()) + (chave to valor))
    fun gravar(id: Long?, form: com.ampera.dados.ComodoForm) { viewModelScope.launch { runCatching { if (id == null) remoto.criar(form) else remoto.atualizar(id, form); carregar() } } }
    fun apagar(id: Long) { viewModelScope.launch { runCatching { remoto.apagar(id); carregar() } } }
}

private class DispositivoViewModel(api: AmperaRepositorio) : ViewModel(), EntidadeViewModel {
    private val remoto = com.ampera.dados.dispositivo.RepositorioRemoto(api)
    val nome = MutableStateFlow("")
    val codigoMqtt = MutableStateFlow("")
    val fabricante = MutableStateFlow("")
    val potenciaNominalW = MutableStateFlow("")
    val ativo = MutableStateFlow(true)
    val lista = MutableStateFlow<List<com.ampera.dados.Dispositivo>>(emptyList())
    override fun carregar() { viewModelScope.launch { runCatching { lista.value = remoto.listar() } } }
    override fun limpar() { nome.value = ""; codigoMqtt.value = ""; fabricante.value = ""; potenciaNominalW.value = ""; ativo.value = true }
    override fun aplicar(valores: Map<String, String>) { nome.value = valores["nome"].orEmpty(); codigoMqtt.value = valores["codigoMqtt"].orEmpty(); fabricante.value = valores["fabricante"].orEmpty(); potenciaNominalW.value = valores["potenciaNominalW"].orEmpty(); ativo.value = valores["ativo"] != "false" }
    override fun definir(chave: String, valor: String) = aplicar(mapOf("nome" to nome.value, "codigoMqtt" to codigoMqtt.value, "fabricante" to fabricante.value, "potenciaNominalW" to potenciaNominalW.value, "ativo" to ativo.value.toString()) + (chave to valor))
    fun gravar(id: Long?, form: com.ampera.dados.DispositivoForm) { viewModelScope.launch { runCatching { if (id == null) remoto.criar(form) else remoto.atualizar(id, form); carregar() } } }
    fun apagar(id: Long) { viewModelScope.launch { runCatching { remoto.apagar(id); carregar() } } }
}

private class SensorViewModel(api: AmperaRepositorio) : ViewModel(), EntidadeViewModel {
    private val remoto = com.ampera.dados.sensor.RepositorioRemoto(api)
    val tipo = MutableStateFlow("")
    val unidade = MutableStateFlow("")
    val modelo = MutableStateFlow("")
    val precisao = MutableStateFlow("")
    val ativo = MutableStateFlow(true)
    val lista = MutableStateFlow<List<com.ampera.dados.Sensor>>(emptyList())
    override fun carregar() { viewModelScope.launch { runCatching { lista.value = remoto.listar() } } }
    override fun limpar() { tipo.value = ""; unidade.value = ""; modelo.value = ""; precisao.value = ""; ativo.value = true }
    override fun aplicar(valores: Map<String, String>) { tipo.value = valores["tipo"].orEmpty(); unidade.value = valores["unidade"].orEmpty(); modelo.value = valores["modelo"].orEmpty(); precisao.value = valores["precisao"].orEmpty(); ativo.value = valores["ativo"] != "false" }
    override fun definir(chave: String, valor: String) = aplicar(mapOf("tipo" to tipo.value, "unidade" to unidade.value, "modelo" to modelo.value, "precisao" to precisao.value, "ativo" to ativo.value.toString()) + (chave to valor))
    fun gravar(id: Long?, form: com.ampera.dados.SensorForm) { viewModelScope.launch { runCatching { if (id == null) remoto.criar(form) else remoto.atualizar(id, form); carregar() } } }
    fun apagar(id: Long) { viewModelScope.launch { runCatching { remoto.apagar(id); carregar() } } }
}

private class MedicaoViewModel(api: AmperaRepositorio) : ViewModel(), EntidadeViewModel {
    private val remoto = com.ampera.dados.medicao.RepositorioRemoto(api)
    val tensao = MutableStateFlow("")
    val corrente = MutableStateFlow("")
    val potencia = MutableStateFlow("")
    val energiaKwh = MutableStateFlow("")
    val observacao = MutableStateFlow("")
    val lista = MutableStateFlow<List<com.ampera.dados.Medicao>>(emptyList())
    override fun carregar() { viewModelScope.launch { runCatching { lista.value = remoto.listar() } } }
    override fun limpar() { tensao.value = ""; corrente.value = ""; potencia.value = ""; energiaKwh.value = ""; observacao.value = "" }
    override fun aplicar(valores: Map<String, String>) { tensao.value = valores["tensao"].orEmpty(); corrente.value = valores["corrente"].orEmpty(); potencia.value = valores["potencia"].orEmpty(); energiaKwh.value = valores["energiaKwh"].orEmpty(); observacao.value = valores["observacao"].orEmpty() }
    override fun definir(chave: String, valor: String) = aplicar(mapOf("tensao" to tensao.value, "corrente" to corrente.value, "potencia" to potencia.value, "energiaKwh" to energiaKwh.value, "observacao" to observacao.value) + (chave to valor))
    fun gravar(id: Long?, form: com.ampera.dados.MedicaoForm) { viewModelScope.launch { runCatching { if (id == null) remoto.criar(form) else remoto.atualizar(id, form); carregar() } } }
    fun apagar(id: Long) { viewModelScope.launch { runCatching { remoto.apagar(id); carregar() } } }
}

private class TarifaViewModel(api: AmperaRepositorio) : ViewModel(), EntidadeViewModel {
    private val remoto = com.ampera.dados.tarifa.RepositorioRemoto(api)
    val distribuidora = MutableStateFlow("")
    val bandeira = MutableStateFlow("")
    val valorKwh = MutableStateFlow("")
    val vigenciaInicio = MutableStateFlow("")
    val ativa = MutableStateFlow(true)
    val lista = MutableStateFlow<List<com.ampera.dados.Tarifa>>(emptyList())
    override fun carregar() { viewModelScope.launch { runCatching { lista.value = remoto.listar() } } }
    override fun limpar() { distribuidora.value = ""; bandeira.value = ""; valorKwh.value = ""; vigenciaInicio.value = ""; ativa.value = true }
    override fun aplicar(valores: Map<String, String>) { distribuidora.value = valores["distribuidora"].orEmpty(); bandeira.value = valores["bandeira"].orEmpty(); valorKwh.value = valores["valorKwh"].orEmpty(); vigenciaInicio.value = valores["vigenciaInicio"].orEmpty(); ativa.value = valores["ativa"] != "false" }
    override fun definir(chave: String, valor: String) = aplicar(mapOf("distribuidora" to distribuidora.value, "bandeira" to bandeira.value, "valorKwh" to valorKwh.value, "vigenciaInicio" to vigenciaInicio.value, "ativa" to ativa.value.toString()) + (chave to valor))
    fun gravar(id: Long?, form: com.ampera.dados.TarifaForm) { viewModelScope.launch { runCatching { if (id == null) remoto.criar(form) else remoto.atualizar(id, form); carregar() } } }
    fun apagar(id: Long) { viewModelScope.launch { runCatching { remoto.apagar(id); carregar() } } }
}

private class AlertaViewModel(api: AmperaRepositorio) : ViewModel(), EntidadeViewModel {
    private val remoto = com.ampera.dados.alerta.RepositorioRemoto(api)
    val grandeza = MutableStateFlow("")
    val limiar = MutableStateFlow("")
    val mensagem = MutableStateFlow("")
    val ativo = MutableStateFlow(true)
    val disparado = MutableStateFlow(false)
    val lista = MutableStateFlow<List<com.ampera.dados.Alerta>>(emptyList())
    override fun carregar() { viewModelScope.launch { runCatching { lista.value = remoto.listar() } } }
    override fun limpar() { grandeza.value = ""; limiar.value = ""; mensagem.value = ""; ativo.value = true; disparado.value = false }
    override fun aplicar(valores: Map<String, String>) { grandeza.value = valores["grandeza"].orEmpty(); limiar.value = valores["limiar"].orEmpty(); mensagem.value = valores["mensagem"].orEmpty(); ativo.value = valores["ativo"] != "false"; disparado.value = valores["disparado"] == "true" }
    override fun definir(chave: String, valor: String) = aplicar(mapOf("grandeza" to grandeza.value, "limiar" to limiar.value, "mensagem" to mensagem.value, "ativo" to ativo.value.toString(), "disparado" to disparado.value.toString()) + (chave to valor))
    fun gravar(id: Long?, form: com.ampera.dados.AlertaForm) { viewModelScope.launch { runCatching { if (id == null) remoto.criar(form) else remoto.atualizar(id, form); carregar() } } }
    fun apagar(id: Long) { viewModelScope.launch { runCatching { remoto.apagar(id); carregar() } } }
}

private class MetaViewModel(api: AmperaRepositorio) : ViewModel(), EntidadeViewModel {
    private val remoto = com.ampera.dados.meta.RepositorioRemoto(api)
    val titulo = MutableStateFlow("")
    val limiteKwh = MutableStateFlow("")
    val inicio = MutableStateFlow("")
    val fim = MutableStateFlow("")
    val ativa = MutableStateFlow(true)
    val lista = MutableStateFlow<List<com.ampera.dados.MetaConsumo>>(emptyList())
    override fun carregar() { viewModelScope.launch { runCatching { lista.value = remoto.listar() } } }
    override fun limpar() { titulo.value = ""; limiteKwh.value = ""; inicio.value = ""; fim.value = ""; ativa.value = true }
    override fun aplicar(valores: Map<String, String>) { titulo.value = valores["titulo"].orEmpty(); limiteKwh.value = valores["limiteKwh"].orEmpty(); inicio.value = valores["inicio"].orEmpty(); fim.value = valores["fim"].orEmpty(); ativa.value = valores["ativa"] != "false" }
    override fun definir(chave: String, valor: String) = aplicar(mapOf("titulo" to titulo.value, "limiteKwh" to limiteKwh.value, "inicio" to inicio.value, "fim" to fim.value, "ativa" to ativa.value.toString()) + (chave to valor))
    fun gravar(id: Long?, form: com.ampera.dados.MetaConsumoForm) { viewModelScope.launch { runCatching { if (id == null) remoto.criar(form) else remoto.atualizar(id, form); carregar() } } }
    fun apagar(id: Long) { viewModelScope.launch { runCatching { remoto.apagar(id); carregar() } } }
}

private class RelatorioViewModel(api: AmperaRepositorio) : ViewModel(), EntidadeViewModel {
    private val remoto = com.ampera.dados.relatorio.RepositorioRemoto(api)
    val titulo = MutableStateFlow("")
    val inicio = MutableStateFlow("")
    val fim = MutableStateFlow("")
    val consumoKwh = MutableStateFlow("")
    val custoTotal = MutableStateFlow("")
    val lista = MutableStateFlow<List<com.ampera.dados.Relatorio>>(emptyList())
    override fun carregar() { viewModelScope.launch { runCatching { lista.value = remoto.listar() } } }
    override fun limpar() { titulo.value = ""; inicio.value = ""; fim.value = ""; consumoKwh.value = ""; custoTotal.value = "" }
    override fun aplicar(valores: Map<String, String>) { titulo.value = valores["titulo"].orEmpty(); inicio.value = valores["inicio"].orEmpty(); fim.value = valores["fim"].orEmpty(); consumoKwh.value = valores["consumoKwh"].orEmpty(); custoTotal.value = valores["custoTotal"].orEmpty() }
    override fun definir(chave: String, valor: String) = aplicar(mapOf("titulo" to titulo.value, "inicio" to inicio.value, "fim" to fim.value, "consumoKwh" to consumoKwh.value, "custoTotal" to custoTotal.value) + (chave to valor))
    fun gravar(id: Long?, form: com.ampera.dados.RelatorioForm) { viewModelScope.launch { runCatching { if (id == null) remoto.criar(form) else remoto.atualizar(id, form); carregar() } } }
    fun apagar(id: Long) { viewModelScope.launch { runCatching { remoto.apagar(id); carregar() } } }
}
