package com.example.myapplication

import android.app.Application
import com.example.myapplication.di.initKoin
import org.koin.android.ext.koin.androidContext

/** Ponto de entrada do app Android: inicializa o Koin com o Context da aplicação. */
class TodoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@TodoApplication)
        }
    }
}
