package com.github.fhilgers.vodozemac

actual val InitHook: () -> Unit = { System.loadLibrary("vodozemac") }
