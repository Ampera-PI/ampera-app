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
    fun gravar(id: Long?, form: com.ampera.dados.RelatorioForm) { viewModelScope.launch { runCatching { if (id == null) remoto.criar(form) else remoto.atualizar(id, form); carregar() } } }
    fun apagar(id: Long) { viewModelScope.launch { runCatching { remoto.apagar(id); carregar() } } }
}
