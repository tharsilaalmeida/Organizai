// O que faz: DAO do Room para operações de banco de dados do Organizaí (Tarefas ordenadas por fixação e Matérias).
// Por que existe: Fornece acesso estruturado e ordenado às consultas de tarefas e disciplinas.
// O que quebra se sumir: As consultas de dados no banco Room deixam de funcionar.

package com.fogueteiras.organizai.data.local

import androidx.room.*
import com.fogueteiras.organizai.data.Subject
import com.fogueteiras.organizai.data.Task
import kotlinx.coroutines.flow.Flow

@Dao
interface OrganizaiDao {
    // Tasks ordenadas por pin (isPinned DESC) e data
    @Query("SELECT * FROM tasks ORDER BY isPinned DESC, dueDate ASC")
    fun getAllTasks(): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Update
    suspend fun updateTask(task: Task)

    @Query("UPDATE tasks SET isCompleted = :isCompleted WHERE id = :taskId")
    suspend fun updateTaskStatus(taskId: Int, isCompleted: Boolean)

    // Subjects
    @Query("SELECT * FROM subjects ORDER BY name ASC")
    fun getAllSubjects(): Flow<List<Subject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: Subject)

    @Delete
    suspend fun deleteSubject(subject: Subject)

    @Query("SELECT * FROM subjects WHERE name = :name")
    fun getSubjectByName(name: String): Flow<Subject?>
}
