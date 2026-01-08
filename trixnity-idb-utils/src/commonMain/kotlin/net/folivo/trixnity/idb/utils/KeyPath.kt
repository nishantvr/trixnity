package net.folivo.trixnity.idb.utils

sealed interface KeyPath {
    data class Single(val value: String) : KeyPath
    data class Multiple(val values: List<String>) : KeyPath {
        constructor(vararg values: String) : this(values.toList())
    }
}