package com.example.myapplication.ui

import androidx.compose.runtime.Composable
import com.example.myapplication.ui.nav.TodoNavHost
import com.example.myapplication.ui.theme.AppTheme

/** Raiz da UI compartilhada: tema + grafo de navegação. Hospedada por cada plataforma. */
@Composable
fun App() {
    AppTheme {
        TodoNavHost()
    }
}
