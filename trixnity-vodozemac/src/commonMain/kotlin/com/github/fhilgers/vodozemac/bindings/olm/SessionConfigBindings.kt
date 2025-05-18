@file:Import("vodozemac")

package com.github.fhilgers.vodozemac.bindings.olm

import com.github.fhilgers.vodozemac.ExternalSymbolName
import com.github.fhilgers.vodozemac.Import
import com.github.fhilgers.vodozemac.InitHook
import com.github.fhilgers.vodozemac.ModuleImport
import com.github.fhilgers.vodozemac.utils.NativePointer

internal object SessionConfigBindings {

    init {
        InitHook()
    }

    fun version1(): NativePointer = vodozemac_olm_session_config_version_1()

    fun version2(): NativePointer = vodozemac_olm_session_config_version_2()

    fun version(config: NativePointer): Int = vodozemac_olm_session_config_version(config)

    fun free(config: NativePointer) = vodozemac_olm_session_config_free(config)
}

@ModuleImport("vodozemac", "vodozemac_olm_session_config_version_1")
@ExternalSymbolName("vodozemac_olm_session_config_version_1")
private external fun vodozemac_olm_session_config_version_1(): NativePointer

@ModuleImport("vodozemac", "vodozemac_olm_session_config_version_2")
@ExternalSymbolName("vodozemac_olm_session_config_version_2")
private external fun vodozemac_olm_session_config_version_2(): NativePointer

@ModuleImport("vodozemac", "vodozemac_olm_session_config_version")
@ExternalSymbolName("vodozemac_olm_session_config_version")
private external fun vodozemac_olm_session_config_version(session_config: NativePointer): Int

@ModuleImport("vodozemac", "vodozemac_olm_session_config_free")
@ExternalSymbolName("vodozemac_olm_session_config_free")
private external fun vodozemac_olm_session_config_free(session_config: NativePointer)
