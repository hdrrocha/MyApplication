package com.example.myapplication.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.model.Task
import com.example.myapplication.domain.usecase.DeleteTaskUseCase
import com.example.myapplication.domain.usecase.GetTaskUseCase
import com.example.myapplication.domain.usecase.SaveTaskUseCase
import com.example.myapplication.ui.nav.TodoDestinations
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Edição de uma tarefa. O rascunho fica no [SavedStateHandle] para sobreviver a
 * rotação e morte de processo. A persistência acontece automaticamente em
 * [onCleared] (ao sair da tela) — não há botão "salvar".
 */
class TaskDetailViewModel(
    private val getTask: GetTaskUseCase,
    private val saveTask: SaveTaskUseCase,
    private val deleteTask: DeleteTaskUseCase,
    private val applicationScope: CoroutineScope,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val taskId: Long = savedStateHandle[TodoDestinations.TASK_ID_ARG] ?: NEW_TASK_ID

    val uiState: StateFlow<TaskDetailUiState> = combine(
        savedStateHandle.getStateFlow(KEY_TITLE, ""),
        savedStateHandle.getStateFlow(KEY_DESC, ""),
    ) { title, description ->
        TaskDetailUiState(title = title, description = description)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TaskDetailUiState(),
    )

    init {
        // Carrega a tarefa existente apenas uma vez (não sobrescreve um rascunho
        // restaurado após morte de processo).
        if (savedStateHandle.get<Boolean>(KEY_LOADED) != true) {
            if (taskId != NEW_TASK_ID) {
                viewModelScope.launch {
                    getTask(taskId)?.let { existing ->
                        savedStateHandle[KEY_TITLE] = existing.title
                        savedStateHandle[KEY_DESC] = existing.description
                    }
                    savedStateHandle[KEY_LOADED] = true
                }
            } else {
                savedStateHandle[KEY_LOADED] = true
            }
        }
    }

    fun onEvent(intent: TaskDetailIntent) {
        when (intent) {
            is TaskDetailIntent.TitleChanged -> savedStateHandle[KEY_TITLE] = intent.value
            is TaskDetailIntent.DescriptionChanged -> savedStateHandle[KEY_DESC] = intent.value
        }
    }

    override fun onCleared() {
        super.onCleared()
        saveDraft()
    }

    private fun saveDraft() {
        // Nunca carregou (back imediato antes do load): nada a fazer.
        if (savedStateHandle.get<Boolean>(KEY_LOADED) != true) return

        val draftTitle = (savedStateHandle.get<String>(KEY_TITLE) ?: "").trim()
        val draftDescription = (savedStateHandle.get<String>(KEY_DESC) ?: "").trim()
        val currentTaskId = taskId

        // Roda em escopo que sobrevive à limpeza do ViewModel.
        applicationScope.launch {
            val existing =
                if (currentTaskId != NEW_TASK_ID) getTask(currentTaskId) else null

            // Descartar tarefa vazia (título e descrição em branco).
            if (draftTitle.isEmpty() && draftDescription.isEmpty()) {
                if (existing != null) deleteTask(existing)
                return@launch
            }

            val toSave = (existing ?: Task()).copy(
                title = draftTitle,
                description = draftDescription,
            )
            saveTask(toSave)
        }
    }

    companion object {
        const val NEW_TASK_ID: Long = -1L
        private const val KEY_TITLE = "draft_title"
        private const val KEY_DESC = "draft_description"
        private const val KEY_LOADED = "draft_loaded"
    }
}
