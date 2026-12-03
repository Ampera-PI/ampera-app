package com.ampera.dados.medicao

import com.ampera.dados.AmperaRepositorio
import com.ampera.dados.Medicao
import com.ampera.dados.MedicaoForm

class RepositorioRemoto(private val api: AmperaRepositorio) {
    suspend fun listar(): List<Medicao> = api.listarMedicoes(null, 50)
    suspend fun criar(form: MedicaoForm): Medicao = api.criarMedicao(form)
    suspend fun atualizar(id: Long, form: MedicaoForm): Medicao = api.atualizarMedicao(id, form)
    suspend fun apagar(id: Long) = api.excluirMedicao(id)
}
