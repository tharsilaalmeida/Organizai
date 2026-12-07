// O que faz: Define o banco de dados Room do Organizaí (tabelas Task, Subject e User) com versão atualizada.
// Por que existe: Gerencia a persistência local offline dos dados do app incluindo suporte a tarefas fixadas.
// O que quebra se sumir: O acesso ao banco de dados Room falha e os dados não são salvos.

package com.fogueteiras.organizai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fogueteiras.organizai.data.Subject
import com.fogueteiras.organizai.data.Task
import com.fogueteiras.organizai.data.User

@Database(entities = [Task::class, Subject::class, User::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun organizaiDao(): OrganizaiDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "organizai_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
