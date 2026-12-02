// O que faz: Define a interface abstrata de autenticação (AuthDataSource).
// Por que existe: Desacopla a lógica de login/logout da implementação concreta (permitindo trocar facilmente para Firebase Auth no futuro).
// O que quebra se sumir: A abstração de autenticação do app deixa de existir.

package com.fogueteiras.organizai.data.repository

import com.fogueteiras.organizai.data.User

interface AuthDataSource {
    suspend fun login(email: String, senha: String): User?
    suspend fun logout()
    suspend fun getCurrentUser(): User?
}
