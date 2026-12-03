package com.ampera.dados.dispositivo

import com.ampera.dados.AmperaRepositorio
import com.ampera.dados.Dispositivo
import com.ampera.dados.DispositivoForm

class RepositorioRemoto(private val api: AmperaRepositorio) {
    suspend fun listar(): List<Dispositivo> = api.listarDispositivos()
    suspend fun criar(form: DispositivoForm): Dispositivo = api.criarDispositivo(form)
    suspend fun atualizar(id: Long, form: DispositivoForm): Dispositivo = api.atualizarDispositivo(id, form)
    suspend fun apagar(id: Long) = api.excluirDispositivo(id)
}
