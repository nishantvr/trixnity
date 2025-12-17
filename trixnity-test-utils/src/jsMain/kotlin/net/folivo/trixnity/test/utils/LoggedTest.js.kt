package net.folivo.trixnity.test.utils

import kotlin.js.js
import kotlin.js.ExperimentalWasmJsInterop

internal actual val runningUnderKarma: Boolean
    get() = isRunningUnderKarma()

@OptIn(ExperimentalWasmJsInterop::class)
private fun isRunningUnderKarma(): Boolean
    = js("typeof window !== 'undefined' && typeof window.__karma__ !== 'undefined'")