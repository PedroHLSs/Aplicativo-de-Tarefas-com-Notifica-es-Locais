# 📋 Lembretes To-Do — App de Lista de Tarefas com Notificações

Aplicativo Android desenvolvido em **Kotlin** com **Jetpack Compose** que permite
cadastrar atividades do cotidiano (estudo, ingestão de água, exercícios, medicamentos,
compromissos etc.) e receber **notificações locais** no horário programado, mesmo
com o aplicativo fechado. O app também oferece **alternância entre Tema Claro e Tema
Escuro**, mantendo a escolha do usuário salva entre as sessões.

---

## ✨ Recursos implementados

- **Cadastro de tarefas** com título (obrigatório), mensagem personalizada,
  categoria e data/hora do lembrete.
- **Categorias** prontas (Beber Água, Estudar, Exercício, Medicamento, Compromisso)
  e opção de **categoria personalizada** ("Outro").
- **Notificações locais** disparadas no horário exato, exibindo o nome da tarefa e
  a mensagem de lembrete personalizada — funcionam **mesmo com o app fechado**.
- **Agendamento com `AlarmManager`** (`setExactAndAllowWhileIdle`), garantindo o
  disparo no horário certo mesmo em modo de economia de energia.
- **Reagendamento automático após reinício** do aparelho (`BootReceiver`).
- **Tema Claro / Tema Escuro** com botão de alternância na barra superior; a
  preferência é **persistida com DataStore** e toda a interface acompanha a troca.
- Editar, ativar/desativar (sem excluir) e remover tarefas.
- Persistência das tarefas em banco de dados local com **Room**.

---

## 🛠️ Tecnologias e arquitetura

| Camada            | Tecnologia                                   |
|-------------------|----------------------------------------------|
| Linguagem         | Kotlin                                       |
| Interface (UI)    | Jetpack Compose + Material 3                 |
| Navegação         | Navigation Compose                           |
| Estado            | ViewModel + StateFlow                        |
| Banco de dados    | Room                                         |
| Preferências/Tema | DataStore (Preferences)                      |
| Notificações      | AlarmManager + BroadcastReceiver + NotificationCompat |

Padrão arquitetural: **MVVM** (UI → ViewModel → Repository → DAO/Room).

### Estrutura de pastas

```
app/src/main/java/com/example/todoreminder/
├── MainActivity.kt              # Navegação, tema e pedido de permissões
├── TodoApplication.kt           # Cria o canal de notificação
├── data/                        # Room: entidade, DAO, banco, repositório, categorias
├── datastore/                   # ThemePreferences (persistência do tema)
├── notification/                # Helper, Scheduler e Receivers das notificações
└── ui/
    ├── theme/                   # Cores, tipografia e o MaterialTheme (claro/escuro)
    ├── components/              # TaskItem (card da lista)
    ├── screens/                 # TaskListScreen e AddEditTaskScreen
    └── viewmodel/               # TaskViewModel e ThemeViewModel
```

---

## ▶️ Como executar

### Pré-requisitos
- **Android Studio** (versão Koala/2024.1 ou superior, recomendado).
- **JDK 17** (já incluído no Android Studio).
- Um emulador ou aparelho com **Android 8.0 (API 26) ou superior**.

### Passos
1. Clone o repositório:
   ```bash
   git clone https://github.com/SEU_USUARIO/SEU_REPOSITORIO.git
   ```
2. Abra a pasta do projeto no **Android Studio** (`File > Open`).
   > Ao abrir, o Android Studio gera automaticamente o `gradle-wrapper.jar` e
   > baixa as dependências (aguarde o "Gradle Sync" terminar).
3. Selecione um emulador ou conecte um celular com a depuração USB ativada.
4. Clique em **Run ▶** (ou `Shift + F10`).

> 💡 Se preferir a linha de comando e tiver o Gradle instalado, rode
> `gradle wrapper` uma vez e depois `./gradlew installDebug`.

### Permissões (importante para as notificações)
Na primeira execução o app pede:
- **Notificações** (Android 13+): conceda para que os lembretes apareçam.
- **Alarmes e lembretes / alarme exato** (Android 12+): o app abre a tela de
  configuração; ative a opção para garantir o disparo no horário exato.

---

## 📱 Como usar

1. Toque no botão **+** para criar uma tarefa.
2. Preencha o **título**, escolha uma **categoria**, defina a **data** e a **hora**
   do lembrete e, se quiser, escreva uma **mensagem personalizada**.
3. Toque em **Cadastrar tarefa**.
4. No horário programado, a **notificação** será exibida com o nome da tarefa e a
   mensagem.
5. Use o ícone de **sol/lua** na barra superior para alternar entre **tema claro e
   escuro** — a escolha fica salva.

---

## 🎥 Vídeo de demonstração

Demonstração (até 5 min) mostrando o cadastro de tarefas, o funcionamento das
notificações e a alternância entre os temas:

👉 **[Link do vídeo no YouTube (não listado)]('(https://youtu.be/w6lI8rf57mQ))**

---

## 👤 Autor

Projeto desenvolvido como atividade prática da disciplina de Desenvolvimento
para Dispositivos Móveis.
