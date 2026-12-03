package com.ampera.dados.residencia

import com.ampera.dados.AmperaRepositorio
import com.ampera.dados.Residencia
import com.ampera.dados.ResidenciaForm

class RepositorioRemoto(private val api: AmperaRepositorio) {
    suspend fun listar(): List<Residencia> = api.listarResidencias()
    suspend fun criar(form: ResidenciaForm): Residencia = api.criarResidencia(form)
    suspend fun atualizar(id: Long, form: ResidenciaForm): Residencia = api.atualizarResidencia(id, form)
    suspend fun apagar(id: Long) = api.excluirResidencia(id)
}
