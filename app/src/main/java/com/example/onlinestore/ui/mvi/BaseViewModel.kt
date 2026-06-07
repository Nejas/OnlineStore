package com.example.onlinestore.ui.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

abstract class BaseViewModel<Intent : BaseIntent, State : BaseState, Effect : BaseEffect> : ViewModel() {

    private val initialState: State by lazy { createInitialState() }
    abstract fun createInitialState(): State

    private val _state: MutableStateFlow<State> = MutableStateFlow(initialState)
    val state: StateFlow<State> = _state.asStateFlow()

    private val _effect: Channel<Effect> = Channel(Channel.BUFFERED)
    val effect: Flow<Effect> = _effect.receiveAsFlow()

    private val _intent: MutableSharedFlow<Intent> = MutableSharedFlow()

    init {
        subscribeToIntents()
    }

    private fun subscribeToIntents() {
        viewModelScope.launch {
            _intent.collect { intent ->
                handleIntent(intent)
            }
        }
    }

    fun processIntent(intent: Intent) {
        viewModelScope.launch {
            _intent.emit(intent)
        }
    }

    abstract fun handleIntent(intent: Intent)

    protected fun setState(reduce: State.() -> State) {
        val newState = _state.value.reduce()
        _state.value = newState
    }

    protected fun setEffect(builder: () -> Effect) {
        viewModelScope.launch {
            val effect = builder()
            _effect.send(effect)
        }
    }

}
