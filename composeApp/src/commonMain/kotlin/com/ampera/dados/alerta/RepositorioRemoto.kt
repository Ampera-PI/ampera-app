package com.ampera.dados.alerta

import com.ampera.dados.Alerta
import com.ampera.dados.AlertaForm
import com.ampera.dados.AmperaRepositorio

class RepositorioRemoto(private val api: AmperaRepositorio) {
    suspend fun listar(): List<Alerta> = api.listarAlertas()
    suspend fun criar(form: AlertaForm): Alerta = api.criarAlerta(form)
    suspend fun atualizar(id: Long, form: AlertaForm): Alerta = api.atualizarAlerta(id, form)
    suspend fun apagar(id: Long) = api.excluirAlerta(id)
}
