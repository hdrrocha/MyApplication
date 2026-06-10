package com.example.myapplication.ui.detail

/** Estado único e imutável da tela de detalhe (rascunho em edição). */
data class TaskDetailUiState(
    val title: String = "",
    val description: String = "",
)

/** Ações que a UI envia ao [TaskDetailViewModel] (entrada única via `onEvent`). */
sealed interface TaskDetailIntent {
    data class TitleChanged(val value: String) : TaskDetailIntent
    data class DescriptionChanged(val value: String) : TaskDetailIntent
}
