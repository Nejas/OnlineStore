package com.example.onlinestore.ui.mvi

/**
 * Базовый интерфейс для всех Effect'ов (побочных эффектов)
 * Effects - это одноразовые события (навигация, показ сообщений и т.д.)
 */
interface BaseEffect {
    /**
     * Метод для логирования Effect'ов (опционально)
     */
    fun loggableName(): String = this::class.simpleName ?: "UnknownEffect"
}