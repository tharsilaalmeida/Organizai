// O que faz: Entidade Room que representa o usuário do sistema, compatível com a futura coleção 'usuarios' do Firestore.
// Por que existe: Permite armazenar dados de perfil, tipo de usuário (ADMINISTRADOR / COMUM) e status de ativação localmente.
// O que quebra se sumir: O sistema de autenticação e perfis perde o modelo de dados persistido no Room.

package com.fogueteiras.organizai.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TipoUsuario {
    ADMINISTRADOR,
    COMUM
}

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val uid: String,
    val nome: String,
    val email: String,
    val senhaHash: String,
    val tipoUsuario: TipoUsuario = TipoUsuario.COMUM,
    val ativo: Boolean = true,
    val dataCriacao: Long = System.currentTimeMillis()
)
