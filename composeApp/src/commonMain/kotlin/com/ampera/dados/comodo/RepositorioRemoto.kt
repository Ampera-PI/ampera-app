package com.ampera.dados.comodo

import com.ampera.dados.AmperaRepositorio
import com.ampera.dados.Comodo
import com.ampera.dados.ComodoForm

class RepositorioRemoto(private val api: AmperaRepositorio) {
    suspend fun listar(): List<Comodo> = api.listarComodos()
    suspend fun criar(form: ComodoForm): Comodo = api.criarComodo(form)
    suspend fun atualizar(id: Long, form: ComodoForm): Comodo = api.atualizarComodo(id, form)
    suspend fun apagar(id: Long) = api.excluirComodo(id)
}
