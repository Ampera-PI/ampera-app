package com.ampera.dados.usuario

import com.ampera.dados.AmperaRepositorio
import com.ampera.dados.Usuario
import com.ampera.dados.UsuarioForm

class RepositorioRemoto(private val api: AmperaRepositorio) {
    suspend fun listar(): List<Usuario> = api.listarUsuarios()
    suspend fun criar(form: UsuarioForm): Usuario = api.criarUsuario(form)
    suspend fun atualizar(id: Long, form: UsuarioForm): Usuario = api.atualizarUsuario(id, form)
    suspend fun apagar(id: Long) = api.excluirUsuario(id)
}
