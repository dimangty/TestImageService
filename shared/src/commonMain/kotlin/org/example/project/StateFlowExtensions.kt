package org.example.project

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.DisposableHandle

fun <T> StateFlow<T>.watch(block: (T) -> Unit): DisposableHandle {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val job = scope.launch {
        collect { value ->
            block(value)
        }
    }
    return DisposableHandle {
        job.cancel()
    }
}

fun <T> watchState(flow: StateFlow<T>, block: (T) -> Unit): DisposableHandle = flow.watch(block)
