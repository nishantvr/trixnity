package net.folivo.trixnity.idb.utils

import web.idb.IDBValidKey
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny

data class CursorItem @OptIn(ExperimentalWasmJsInterop::class) constructor(
    val primaryKey: IDBValidKey,
    val value: JsAny?
)