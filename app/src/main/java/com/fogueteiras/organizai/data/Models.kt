// O que faz: Representa entidades do banco de dados Room (Subject e Task com suporte a fixação no topo).
// Por que existe: Define o modelo de dados persistido localmente no app Organizaí.
// O que quebra se sumir: O mapeamento das tabelas do banco de dados Room deixa de funcionar.

package com.fogueteiras.organizai.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa uma disciplina ou matéria de estudo.
 */
@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey
    val name: String,
    val colorHex: Int
)

/**
 * Entidade que representa uma tarefa de estudo.
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String = "",
    val subject: String,
    val dueDate: Long, // Armazenado em milissegundos (Epoch Time)
    val isCompleted: Boolean = false,
    val isPinned: Boolean = false,
    val colorHex: Int = 0xFF81C784.toInt(),
    val priority: Int = 0 // 0: Baixa, 1: Média, 2: Alta
)
