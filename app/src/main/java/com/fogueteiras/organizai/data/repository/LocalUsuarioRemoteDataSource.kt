// O que faz: Implementação local de UsuarioRemoteDataSource usando UserDao do Room.
// Por que existe: Fornece dados locais equivalentes aos que virão do Firestore no futuro.
// O que quebra se sumir: As consultas de gerenciamento de usuários locais deixam de funcionar.

package com.fogueteiras.organizai.data.repository

import com.fogueteiras.organizai.data.User
import com.fogueteiras.organizai.data.local.UserDao
import kotlinx.coroutines.flow.Flow

class LocalUsuarioRemoteDataSource(private val userDao: UserDao) : UsuarioRemoteDataSource {
    override suspend fun buscarUsuario(uid: String): User? = userDao.getUserById(uid)
    override suspend fun criarUsuario(user: User) = userDao.insertUser(user)
    override suspend fun atualizarUsuario(user: User) = userDao.updateUser(user)
    override fun listarUsuarios(): Flow<List<User>> = userDao.getAllUsers()
}
