// O que faz: Implementação local de AuthDataSource usando Room UserDao e sessão local.
// Por que existe: Permite autenticação offline completa no MVP antes da migração para Firebase.
// O que quebra se sumir: O fluxo de autenticação local perde o mecanismo de validação e sessão.

package com.fogueteiras.organizai.data.repository

import com.fogueteiras.organizai.data.User
import com.fogueteiras.organizai.data.local.UserDao

class LocalAuthDataSource(private val userDao: UserDao) : AuthDataSource {
    private var currentUserSession: User? = null

    override suspend fun login(email: String, senha: String): User? {
        val user = userDao.getUserByEmail(email)
        if (user != null && user.ativo && user.senhaHash == senha) {
            currentUserSession = user
            return user
        }
        return null
    }

    override suspend fun logout() {
        currentUserSession = null
    }

    override suspend fun getCurrentUser(): User? {
        return currentUserSession
    }
}
