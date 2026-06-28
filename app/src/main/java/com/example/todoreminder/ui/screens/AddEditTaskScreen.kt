package com.example.todoreminder.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.todoreminder.data.Categorias
import com.example.todoreminder.data.Task
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Tela de cadastro e edição de tarefas.
 *
 * @param taskToEdit Quando diferente de null, a tela carrega os dados para edição.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTaskScreen(
    taskToEdit: Task?,
    onSave: (Task) -> Unit,
    onBack: () -> Unit
) {
    val ehEdicao = taskToEdit != null

    // Estado dos campos do formulário.
    var titulo by remember { mutableStateOf(taskToEdit?.title ?: "") }
    var mensagem by remember { mutableStateOf(taskToEdit?.message ?: "") }
    var categoria by remember { mutableStateOf(taskToEdit?.category ?: "Beber Água") }
    var categoriaCustom by remember {
        mutableStateOf(
            if (taskToEdit != null && taskToEdit.category !in Categorias.sugeridas) taskToEdit.category else ""
        )
    }

    // Data/hora selecionadas (em milissegundos). Padrão: daqui a 1 hora.
    var triggerMillis by remember {
        mutableLongStateOf(
            taskToEdit?.triggerAtMillis ?: (System.currentTimeMillis() + 60 * 60 * 1000)
        )
    }

    var mostrarSeletorData by remember { mutableStateOf(false) }
    var mostrarSeletorHora by remember { mutableStateOf(false) }

    val formatoData = remember { SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")) }
    val formatoHora = remember { SimpleDateFormat("HH:mm", Locale("pt", "BR")) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (ehEdicao) "Editar Tarefa" else "Nova Tarefa") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Título (obrigatório)
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título da tarefa *") },
                placeholder = { Text("Ex.: Tomar 1 copo de água") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Mensagem personalizada do lembrete (opcional)
            OutlinedTextField(
                value = mensagem,
                onValueChange = { mensagem = it },
                label = { Text("Mensagem do lembrete (opcional)") },
                placeholder = { Text("Ex.: Não esqueça de se hidratar!") },
                modifier = Modifier.fillMaxWidth()
            )

            // Seleção de categoria
            Text(
                text = "Categoria",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Categorias.sugeridas.forEach { opcao ->
                    val selecionada = categoria == opcao
                    FilterChip(
                        selected = selecionada,
                        onClick = { categoria = opcao },
                        label = { Text(opcao) }
                    )
                }
            }

            // Campo extra para categoria personalizada quando "Outro" é escolhido
            if (categoria == "Outro") {
                OutlinedTextField(
                    value = categoriaCustom,
                    onValueChange = { categoriaCustom = it },
                    label = { Text("Digite a categoria personalizada") },
                    placeholder = { Text("Ex.: Alongamento") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Seletores de data e hora
            Text(
                text = "Lembrar em",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { mostrarSeletorData = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(
                        text = "  " + formatoData.format(Date(triggerMillis)),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
                OutlinedButton(
                    onClick = { mostrarSeletorHora = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(
                        text = "  " + formatoHora.format(Date(triggerMillis)),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            // Botão salvar
            Button(
                onClick = {
                    val categoriaFinal = when {
                        categoria == "Outro" && categoriaCustom.isNotBlank() -> categoriaCustom.trim()
                        else -> categoria
                    }
                    val tarefa = (taskToEdit ?: Task(title = "", triggerAtMillis = 0)).copy(
                        title = titulo.trim(),
                        message = mensagem.trim(),
                        category = categoriaFinal,
                        triggerAtMillis = triggerMillis,
                        reminderEnabled = true
                    )
                    onSave(tarefa)
                },
                enabled = titulo.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (ehEdicao) "Salvar alterações" else "Cadastrar tarefa")
            }
        }
    }

    // --- Diálogo de seleção de DATA ---
    if (mostrarSeletorData) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = triggerMillis)
        DatePickerDialog(
            onDismissRequest = { mostrarSeletorData = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { novaData ->
                        // Mantém a hora atual e troca apenas a data.
                        triggerMillis = combinarDataHora(novaData, triggerMillis)
                    }
                    mostrarSeletorData = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSeletorData = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    // --- Diálogo de seleção de HORA ---
    if (mostrarSeletorHora) {
        val cal = Calendar.getInstance().apply { timeInMillis = triggerMillis }
        val timeState = rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE),
            is24Hour = true
        )
        Dialog(onDismissRequest = { mostrarSeletorHora = false }) {
            androidx.compose.material3.Surface(
                shape = MaterialTheme.shapes.extraLarge,
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Selecione o horário",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    TimePicker(state = timeState)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { mostrarSeletorHora = false }) { Text("Cancelar") }
                        TextButton(onClick = {
                            triggerMillis = aplicarHora(triggerMillis, timeState.hour, timeState.minute)
                            mostrarSeletorHora = false
                        }) { Text("OK") }
                    }
                }
            }
        }
    }
}

/** Combina a data selecionada (vem em UTC do DatePicker) com a hora atual já guardada. */
private fun combinarDataHora(novaDataMillis: Long, horaAtualMillis: Long): Long {
    // O DatePicker do Material 3 retorna a data à meia-noite em UTC.
    // Por isso lemos ano/mês/dia em UTC para não deslocar o dia no fuso do Brasil.
    val dataCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = novaDataMillis
    }
    val horaCal = Calendar.getInstance().apply { timeInMillis = horaAtualMillis }
    return Calendar.getInstance().apply {
        set(Calendar.YEAR, dataCal.get(Calendar.YEAR))
        set(Calendar.MONTH, dataCal.get(Calendar.MONTH))
        set(Calendar.DAY_OF_MONTH, dataCal.get(Calendar.DAY_OF_MONTH))
        set(Calendar.HOUR_OF_DAY, horaCal.get(Calendar.HOUR_OF_DAY))
        set(Calendar.MINUTE, horaCal.get(Calendar.MINUTE))
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

/** Aplica a hora/minuto escolhidos mantendo a data já guardada. */
private fun aplicarHora(baseMillis: Long, hora: Int, minuto: Int): Long {
    return Calendar.getInstance().apply {
        timeInMillis = baseMillis
        set(Calendar.HOUR_OF_DAY, hora)
        set(Calendar.MINUTE, minuto)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
