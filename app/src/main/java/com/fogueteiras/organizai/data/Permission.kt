// O que faz: Define as permissões do sistema e o verificador central (PermissionChecker).
// Por que existe: Controla o acesso granular a funcionalidades administrativas (como gerenciar usuários) com base no TipoUsuario.
// O que quebra se sumir: O controle de acesso e verificação de permissões do aplicativo deixa de funcionar.

package com.fogueteiras.organizai.data

enum class Permissao {
    VISUALIZAR_TAREFAS,
    CRIAR_TAREFAS,
    EDITAR_TAREFAS,
    EXCLUIR_TAREFAS,
    GERENCIAR_USUARIOS,
    CADASTRAR_ADMINISTRADOR,
    ALTERAR_STATUS_CONTA
}

object PermissionChecker {
    private val permissoesAdmin = setOf(
        Permissao.VISUALIZAR_TAREFAS,
        Permissao.CRIAR_TAREFAS,
        Permissao.EDITAR_TAREFAS,
        Permissao.EXCLUIR_TAREFAS,
        Permissao.GERENCIAR_USUARIOS,
        Permissao.CADASTRAR_ADMINISTRADOR,
        Permissao.ALTERAR_STATUS_CONTA
    )

    private val permissoesComum = setOf(
        Permissao.VISUALIZAR_TAREFAS,
        Permissao.CRIAR_TAREFAS,
        Permissao.EDITAR_TAREFAS,
        Permissao.EXCLUIR_TAREFAS
    )

    fun temPermissao(tipoUsuario: TipoUsuario, permissao: Permissao): Boolean {
        return when (tipoUsuario) {
            TipoUsuario.ADMINISTRADOR -> permissoesAdmin.contains(permissao)
            TipoUsuario.COMUM -> permissoesComum.contains(permissao)
        }
    }
}
