package com.ampera.dados.sensor

import com.ampera.dados.AmperaRepositorio
import com.ampera.dados.Sensor
import com.ampera.dados.SensorForm

class RepositorioRemoto(private val api: AmperaRepositorio) {
    suspend fun listar(): List<Sensor> = api.listarSensores()
    suspend fun criar(form: SensorForm): Sensor = api.criarSensor(form)
    suspend fun atualizar(id: Long, form: SensorForm): Sensor = api.atualizarSensor(id, form)
    suspend fun apagar(id: Long) = api.excluirSensor(id)
}
