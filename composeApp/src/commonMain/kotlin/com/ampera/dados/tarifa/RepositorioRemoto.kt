package com.ampera.dados.tarifa

import com.ampera.dados.AmperaRepositorio
import com.ampera.dados.Tarifa
import com.ampera.dados.TarifaForm

class RepositorioRemoto(private val api: AmperaRepositorio) {
    suspend fun listar(): List<Tarifa> = api.listarTarifas()
    suspend fun criar(form: TarifaForm): Tarifa = api.criarTarifa(form)
    suspend fun atualizar(id: Long, form: TarifaForm): Tarifa = api.atualizarTarifa(id, form)
    suspend fun apagar(id: Long) = api.excluirTarifa(id)
}
