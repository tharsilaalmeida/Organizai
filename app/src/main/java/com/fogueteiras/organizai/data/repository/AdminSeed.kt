// O que faz: Realiza o seed da conta de estudante de teste caso não exista no banco.
// Por que existe: Garante que o sistema sempre tenha uma conta de estudante pronta para uso imediato.
// O que quebra se sumir: O sistema pode ficar sem contas iniciais para login rápido.

package com.fogueteiras.organizai.data.repository

import com.fogueteiras.organizai.data.TipoUsuario
import com.fogueteiras.organizai.data.User
import com.fogueteiras.organizai.data.local.UserDao
import kotlinx.coroutines.flow.first

class AdminSeed(private val userDao: UserDao) {
    suspend fun seedAdminIfNeeded() {
        val users = userDao.getAllUsers().first()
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
