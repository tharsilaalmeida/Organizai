// O que faz: Realiza o seed do administrador principal caso nenhum usuário administrador exista no banco.
// Por que existe: Garante que o sistema sempre tenha um administrador inicial configurado de forma segura na primeira execução.
// O que quebra se sumir: O sistema pode ficar sem contas administrativas iniciais.

package com.fogueteiras.organizai.data.repository

import com.fogueteiras.organizai.data.TipoUsuario
import com.fogueteiras.organizai.data.User
import com.fogueteiras.organizai.data.local.UserDao
import kotlinx.coroutines.flow.first

class AdminSeed(private val userDao: UserDao) {
    suspend fun seedAdminIfNeeded() {
        val users = userDao.getAllUsers().first()
        val hasAdmin = users.any { it.tipoUsuario == TipoUsuario.ADMINISTRADOR }
        if (!hasAdmin) {
            val adminUser = User(
                uid = "admin_default_uid",
                nome = "Administrador Master",
                email = "admin@organizai.com",
                senhaHash = "admin123",
                tipoUsuario = TipoUsuario.ADMINISTRADOR,
                ativo = true
            )
            userDao.insertUser(adminUser)
        }
    }
}
