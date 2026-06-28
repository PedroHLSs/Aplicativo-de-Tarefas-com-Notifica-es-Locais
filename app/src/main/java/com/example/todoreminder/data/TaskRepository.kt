package com.example.todoreminder.data

import kotlinx.coroutines.flow.Flow

/**
 * Repositório: camada intermediária entre a UI/ViewModel e o DAO.
 * Centraliza o acesso aos dados das tarefas.
 */
class TaskRepository(private val dao: TaskDao) {

    val allTasks: Flow<List<Task>> = dao.getAllTasks()

    suspend fun getAllTasksOnce(): List<Task> = dao.getAllTasksOnce()

    suspend fun getTaskById(id: Long): Task? = dao.getTaskById(id)

    suspend fun insert(task: Task): Long = dao.insert(task)

    suspend fun update(task: Task) = dao.update(task)

    suspend fun delete(task: Task) = dao.delete(task)
}
