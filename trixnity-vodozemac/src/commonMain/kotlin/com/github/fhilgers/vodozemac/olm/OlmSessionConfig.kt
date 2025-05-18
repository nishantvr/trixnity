package com.github.fhilgers.vodozemac.olm

import com.github.fhilgers.vodozemac.bindings.olm.SessionConfigBindings
import com.github.fhilgers.vodozemac.utils.Managed
import com.github.fhilgers.vodozemac.utils.NativePointer
import com.github.fhilgers.vodozemac.utils.managedReachableScope

class OlmSessionConfig internal constructor(ptr: NativePointer) :
    Managed(ptr, SessionConfigBindings::free) {

    val version: Version
        get() = managedReachableScope {
            when (val version = SessionConfigBindings.version(ptr)) {
                1 -> Version.VERSION_1
                2 -> Version.VERSION_2
                else -> error("Unknown version $version")
            }
        }

    companion object {
        operator fun invoke(version: Version = Version.VERSION_2): OlmSessionConfig =
            when (version) {
                Version.VERSION_1 -> v1()
                Version.VERSION_2 -> v2()
            }

        fun v1(): OlmSessionConfig = OlmSessionConfig(SessionConfigBindings.version1())

        fun v2(): OlmSessionConfig = OlmSessionConfig(SessionConfigBindings.version2())
    }

    enum class Version {
        VERSION_1,
        VERSION_2
    }
}
