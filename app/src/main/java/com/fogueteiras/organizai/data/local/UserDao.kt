// O que faz: DAO do Room para operações de banco de dados da entidade User.
// Por que existe: Fornece acesso estruturado às consultas, inserções e atualizações de usuários no banco local.
// O que quebra se sumir: As operações de CRUD de usuários na base local deixam de funcionar.

package com.fogueteiras.organizai.data.local

import androidx.room.*
import com.fogueteiras.organizai.data.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserById(uid: String): User?

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)
}
