package com.example.myapplication.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.myapplication.di.initKoin
import com.example.myapplication.ui.App

fun main() {
    // Local-only nesta fase: Koin sobe sem módulo de cloud; Room grava em ~/.kmptasklistcloud.
    initKoin()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "KMP Task List Cloud",
        ) {
            App()
        }
    }
}
