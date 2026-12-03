package com.ampera.dados.relatorio

import com.ampera.dados.AmperaRepositorio
import com.ampera.dados.Relatorio
import com.ampera.dados.RelatorioForm

class RepositorioRemoto(private val api: AmperaRepositorio) {
    suspend fun listar(): List<Relatorio> = api.listarRelatorios()
    suspend fun criar(form: RelatorioForm): Relatorio = api.criarRelatorio(form)
    suspend fun atualizar(id: Long, form: RelatorioForm): Relatorio = api.atualizarRelatorio(id, form)
    suspend fun apagar(id: Long) = api.excluirRelatorio(id)
}
