package com.github.fhilgers.vodozemac

actual val InitHook: () -> Unit = { NativeLoader.ensureLoaded() }
