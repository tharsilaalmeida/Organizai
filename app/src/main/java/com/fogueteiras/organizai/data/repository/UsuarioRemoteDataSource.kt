// O que faz: Define a interface abstrata para operações de dados de usuários (UsuarioRemoteDataSource).
// Por que existe: Abstrai a origem dos dados de usuários (preparada para o Firestore futuramente).
// O que quebra se sumir: A camada de repositório perde a interface de acesso aos dados de usuários.

package com.fogueteiras.organizai.data.repository

import com.fogueteiras.organizai.data.User
import kotlinx.coroutines.flow.Flow

interface UsuarioRemoteDataSource {
    suspend fun buscarUsuario(uid: String): User?
    suspend fun criarUsuario(user: User)
    suspend fun atualizarUsuario(user: User)
    fun listarUsuarios(): Flow<List<User>>
}
