package com.core.ktx.androidktx.lifecycle

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

fun <T: Any> Flow<T>.launchAndCollectWhenStarted(
    lifecycleOwner: LifecycleOwner,
    block: (T) -> Unit
) {
    launchAndCollect(lifecycleOwner, Lifecycle.State.STARTED, block)
}

fun <T: Any> Flow<T>.launchAndCollect(
    lifecycleOwner: LifecycleOwner,
    whenState: Lifecycle.State,
    block: (T) -> Unit
) {
    lifecycleOwner.lifecycleScope.launch {
        lifecycleOwner.repeatOnLifecycle(state = whenState, block = {
            collect(block)
        })
    }
}
