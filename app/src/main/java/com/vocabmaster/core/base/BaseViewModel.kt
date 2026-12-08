package com.vocabmaster.core.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

/**
 * ViewModel co so cung cap luong thong bao dung chung (Snackbar/Toast)
 * va ham safeLaunch tu dong bat loi ma van giu nguyen CancellationException.
 */
abstract class BaseViewModel : ViewModel() {

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    protected fun emitMessage(message: String) {
        _messages.tryEmit(message)
    }

    protected suspend fun sendMessage(message: String) {
        _messages.emit(message)
    }

    protected fun safeLaunch(
        errorPrefix: String = "Đã xảy ra lỗi",
        onError: ((Throwable) -> Unit)? = null,
        block: suspend () -> Unit
    ): Job = viewModelScope.launch {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (onError != null) {
                onError(e)
            } else {
                _messages.emit("$errorPrefix: ${e.describeError()}")
            }
        }
    }

    protected fun Throwable.describeError(): String =
        message?.takeIf { it.isNotBlank() } ?: "lỗi cơ sở dữ liệu"
}
