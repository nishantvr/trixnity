package com.github.fhilgers.vodozemac.sas

import com.github.fhilgers.vodozemac.*
import com.github.fhilgers.vodozemac.bindings.sas.SasBindings
import com.github.fhilgers.vodozemac.utils.Managed
import com.github.fhilgers.vodozemac.utils.NativePointer
import com.github.fhilgers.vodozemac.utils.managedReachableScope
import com.github.fhilgers.vodozemac.utils.nullPtr
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@OptIn(ExperimentalAtomicApi::class)
class Sas internal constructor(ptr: NativePointer) : Managed(ptr, SasBindings::free) {

    private val keyUsed = AtomicBoolean(false)

    constructor() : this(SasBindings.new())

    // TODO: figure out a cleaner way (key has to be moved in rust...)
    //       We don't need to check whether the key was used because this is fetched at construction
    val publicKey: Curve25519PublicKey = managedReachableScope {
        Curve25519PublicKey(SasBindings.publicKey(ptr))
    }

    fun diffieHellman(theirPublicKey: Curve25519PublicKey): EstablishedSas = managedReachableScope {
        if (keyUsed.exchange(true)) throw VodozemacException("key already exchanged")

        val establishedSasPtr = SasBindings.diffieHellman(ptr, theirPublicKey.ptr)

        if (establishedSasPtr == nullPtr) throw VodozemacException("NonContributoryKey")

        EstablishedSas(establishedSasPtr)
    }
}
