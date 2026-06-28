package com.example.todoreminder.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa uma tarefa/lembrete do cotidiano.
 *
 * @property id              Identificador único (gerado automaticamente).
 * @property title           Título da tarefa (obrigatório).
 * @property message         Mensagem personalizada do lembrete (opcional).
 * @property category        Categoria escolhida (ex.: "Beber Água", "Estudar").
 * @property triggerAtMillis Data/hora programada para o lembrete, em milissegundos
 *                           (epoch). É com base nele que o AlarmManager dispara.
 * @property reminderEnabled Indica se o lembrete está ativo.
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val message: String = "",
    val category: String = "Outro",
    val triggerAtMillis: Long,
    val reminderEnabled: Boolean = true
)
