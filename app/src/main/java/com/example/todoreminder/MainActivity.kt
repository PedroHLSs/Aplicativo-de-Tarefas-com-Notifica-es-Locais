package com.example.todoreminder

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.todoreminder.data.Task
import com.example.todoreminder.ui.screens.AddEditTaskScreen
import com.example.todoreminder.ui.screens.TaskListScreen
import com.example.todoreminder.ui.theme.TodoReminderTheme
import com.example.todoreminder.ui.viewmodel.TaskViewModel
import com.example.todoreminder.ui.viewmodel.ThemeViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeViewModel: ThemeViewModel = viewModel()
            val isDark by themeViewModel.isDarkMode.collectAsState()

            TodoReminderTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        isDarkMode = isDark,
                        onToggleTheme = { themeViewModel.toggleTheme() }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppNavigation(
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()
    val taskViewModel: TaskViewModel = viewModel()
    val tasks by taskViewModel.tasks.collectAsState()

    // Pede a permissão de notificação (Android 13+) e a de alarme exato (Android 12+).
    PermissionsHandler()

    NavHost(navController = navController, startDestination = "list") {

        // Tela da lista
        composable("list") {
            TaskListScreen(
                tasks = tasks,
                isDarkMode = isDarkMode,
                onToggleTheme = onToggleTheme,
                onAddTask = { navController.navigate("addEdit/-1") },
                onTaskClick = { task -> navController.navigate("addEdit/${task.id}") },
                onToggleReminder = { task, enabled ->
                    taskViewModel.toggleReminder(task, enabled)
                },
                onDeleteTask = { task -> taskViewModel.deleteTask(task) }
            )
        }

        // Tela de cadastro/edição. taskId = -1 significa "nova tarefa".
        composable(
            route = "addEdit/{taskId}",
            arguments = listOf(navArgument("taskId") { type = NavType.LongType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId") ?: -1L
            var taskToEdit by remember { mutableStateOf<Task?>(null) }

            LaunchedEffect(taskId) {
                if (taskId >= 0) {
                    taskToEdit = taskViewModel.getTask(taskId)
                }
            }

            AddEditTaskScreen(
                taskToEdit = taskToEdit,
                onSave = { tarefa ->
                    taskViewModel.saveTask(tarefa)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}

/**
 * Solicita as permissões necessárias:
 *  - POST_NOTIFICATIONS (Android 13+) para exibir notificações;
 *  - SCHEDULE_EXACT_ALARM (Android 12+) abrindo a tela de configuração caso negada.
 */
@Composable
private fun PermissionsHandler() {
    val context = LocalContext.current

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* resultado ignorado: se negado, as notificações não aparecem */ }

    LaunchedEffect(Unit) {
        // 1) Permissão de notificação (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        // 2) Permissão de alarme exato (Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
                runCatching { context.startActivity(intent) }
            }
        }
    }
}
