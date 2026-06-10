package com.example.myapplication.di

import org.koin.core.module.Module

/**
 * Dependências específicas de cada plataforma (hoje: o builder do banco Room, que precisa
 * de Context no Android e de caminhos de arquivo no Desktop/iOS).
 */
expect val platformModule: Module
