package com.example.todoreminder.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoreminder.data.Task
import com.example.todoreminder.data.TaskDatabase
import com.example.todoreminder.data.TaskRepository
import com.example.todoreminder.notification.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel da lista de tarefas. Faz a ponte entre a UI e o repositório,
 * e também (des)agenda os lembretes via ReminderScheduler.
 */
class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository =
        TaskRepository(TaskDatabase.getInstance(application).taskDao())
    private val scheduler = ReminderScheduler(application)

    /** Lista de tarefas observável pela UI. */
    val tasks: StateFlow<List<Task>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    suspend fun getTask(id: Long): Task? = repository.getTaskById(id)

    /** Cria ou atualiza uma tarefa e (re)agenda seu lembrete. */
    fun saveTask(task: Task) {
        viewModelScope.launch {
            val id = repository.insert(task)      // insert com REPLACE também atualiza
            val salva = task.copy(id = id)

            // Cancela qualquer agendamento anterior e reagenda se estiver ativo.
            scheduler.cancel(salva)
            if (salva.reminderEnabled && salva.triggerAtMillis > System.currentTimeMillis()) {
                scheduler.schedule(salva)
            }
        }
    }

    /** Liga/desliga o lembrete de uma tarefa existente. */
    fun toggleReminder(task: Task, enabled: Boolean) {
        viewModelScope.launch {
            val atualizada = task.copy(reminderEnabled = enabled)
            repository.update(atualizada)
            scheduler.cancel(atualizada)
            if (enabled && atualizada.triggerAtMillis > System.currentTimeMillis()) {
                scheduler.schedule(atualizada)
            }
        }
    }

    /** Remove uma tarefa e cancela seu lembrete. */
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            scheduler.cancel(task)
            repository.delete(task)
        }
    }
}
