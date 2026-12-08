package com.vocabmaster.core.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * Factory dung chung cho moi ViewModel trong ung dung (OOP Generic Factory),
 * thay the viec tao tung class Factory rieng biet cho moi man hinh.
 */
class ViewModelFactory<VM : ViewModel>(
    private val creator: () -> VM
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = creator() as T
}
