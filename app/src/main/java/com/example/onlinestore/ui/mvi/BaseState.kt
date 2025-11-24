package com.example.onlinestore.ui.mvi

/**
 * Базовый интерфейс для всех State'ов (состояний экрана)
 * Каждый State должен содержать все данные необходимые для отрисовки UI
 */
interface BaseState{

    fun getErrorMessage(): String? = null

    /**
     * Проверяет, есть ли ошибка
     */
    fun hasError(): Boolean = getErrorMessage() != null
}