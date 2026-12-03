package com.ampera.dados.meta

import com.ampera.dados.AmperaRepositorio
import com.ampera.dados.MetaConsumo
import com.ampera.dados.MetaConsumoForm

class RepositorioRemoto(private val api: AmperaRepositorio) {
    suspend fun listar(): List<MetaConsumo> = api.listarMetas()
    suspend fun criar(form: MetaConsumoForm): MetaConsumo = api.criarMeta(form)
    suspend fun atualizar(id: Long, form: MetaConsumoForm): MetaConsumo = api.atualizarMeta(id, form)
    suspend fun apagar(id: Long) = api.excluirMeta(id)
}
