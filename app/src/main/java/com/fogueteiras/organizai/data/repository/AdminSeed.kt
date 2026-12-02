// O que faz: Realiza o seed do administrador principal e de uma conta de teste caso não existam no banco.
// Por que existe: Garante que o sistema sempre tenha contas iniciais prontas para uso imediato.
// O que quebra se sumir: O sistema pode ficar sem contas iniciais para login rápido.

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

        val hasTestUser = users.any { it.email == "teste@organizai.com" }
        if (!hasTestUser) {
            val testUser = User(
                uid = "test_user_uid",
                nome = "Estudante Teste",
                email = "teste@organizai.com",
                senhaHash = "123",
                tipoUsuario = TipoUsuario.COMUM,
                ativo = true
            )
            userDao.insertUser(testUser)
        }
    }
}
