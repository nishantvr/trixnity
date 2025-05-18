@file:OptIn(ExperimentalForeignApi::class)

package com.github.fhilgers.vodozemac

import kotlinx.cinterop.ExperimentalForeignApi

actual typealias ExternalSymbolName = SymbolName

internal actual val InitHook: () -> Unit = {}
