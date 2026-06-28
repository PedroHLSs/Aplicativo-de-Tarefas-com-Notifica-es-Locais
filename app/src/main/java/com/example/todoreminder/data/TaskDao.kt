package com.example.todoreminder.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Objeto de Acesso a Dados (DAO) das tarefas.
 * Define as operações de banco de dados que a aplicação pode realizar.
 */
@Dao
interface TaskDao {

    /** Observa a lista de tarefas em tempo real, ordenada pelo horário do lembrete. */
    @Query("SELECT * FROM tasks ORDER BY triggerAtMillis ASC")
    fun getAllTasks(): Flow<List<Task>>

    /** Busca todas as tarefas uma única vez (usado pelo BootReceiver). */
    @Query("SELECT * FROM tasks")
    suspend fun getAllTasksOnce(): List<Task>

    /** Busca uma tarefa específica pelo id. */
    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: Long): Task?

    /** Insere (ou substitui) uma tarefa e retorna o id gerado. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)
}
