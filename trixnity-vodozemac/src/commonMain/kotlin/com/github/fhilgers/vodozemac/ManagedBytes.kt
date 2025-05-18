package com.github.fhilgers.vodozemac

import com.github.fhilgers.vodozemac.bindings.SliceBindings
import com.github.fhilgers.vodozemac.utils.*

fun NativePointer.toByteArray(size: Int): ByteArray {
    return try {
        withResult(ByteArray(size)) { SliceBindings.copyNonoverlapping(this@toByteArray, it, size) }
    } finally {
        SliceBindings.dealloc(this, size, 1)
    }
}

fun NativePointer.toNativePointerArray(size: Int): NativePointerArray {
    return try {
        withResult(NativePointerArray(size)) {
            SliceBindings.copyNonoverlapping(this@toNativePointerArray, it, size * ptrSize)
        }
    } finally {
        SliceBindings.dealloc(this, size * ptrSize, ptrSize)
    }
}
