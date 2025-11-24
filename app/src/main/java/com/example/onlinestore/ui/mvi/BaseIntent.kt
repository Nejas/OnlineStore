package com.example.onlinestore.ui.mvi

/**
 * Базовый интерфейс для всех Intent'ов (пользовательских действий)
 * Каждый Intent должен содержать информацию о том, что пользователь хочет сделать
 */
interface BaseIntent {
    /**
     * Метод для логирования Intent'ов (опционально)
     */
    fun loggableName(): String = this::class.simpleName ?: "UnknownIntent"
}