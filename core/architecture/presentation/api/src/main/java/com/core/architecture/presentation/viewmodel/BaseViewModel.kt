package com.core.architecture.presentation.viewmodel

import androidx.annotation.VisibleForTesting
import androidx.annotation.VisibleForTesting.Companion.PROTECTED
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.core.architecture.presentation.effect.Effect
import com.core.architecture.presentation.event.Event
import com.core.architecture.presentation.model.ViewStateModel
import com.core.logger.Logger
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

abstract class BaseViewModel<M : ViewStateModel, E : Event, F : Effect> : ViewModel() {

    protected abstract fun createInitialState(): M

    private val _viewStateModel: MutableStateFlow<M> by lazy {
        MutableStateFlow(createInitialState())
    }
    val viewStateModel = _viewStateModel.asStateFlow()

    val currentState: M
        get() = viewStateModel.value

    private val _event: MutableSharedFlow<E> = MutableSharedFlow()
    protected val event = _event.asSharedFlow()

    private val _effect: MutableSharedFlow<F> = MutableSharedFlow()
    val effect = _effect.asSharedFlow()

    init {
        subscribeEvents()
    }

    private fun subscribeEvents() {
        viewModelScope.launch {
            event.collect(::handleEvent)
        }
    }

    abstract fun handleEvent(event: E)

    abstract fun handleEffect(effect: Effect)

    fun dispatchEvent(event: E) {
        Logger.i("dispatchEvent $event")
        viewModelScope.launch { _event.emit(event) }
    }

    @VisibleForTesting(otherwise = PROTECTED)
    fun setState(update: M.() -> M) {
        val newState = currentState.update()
        Logger.i("setState $newState")
        _viewStateModel.value = newState
    }

    protected fun dispatchEffect(builder: () -> F) {
        val effectValue = builder()
        Logger.i("dispatchEffect $effectValue")
        viewModelScope.launch { _effect.emit(effectValue) }
    }
}
