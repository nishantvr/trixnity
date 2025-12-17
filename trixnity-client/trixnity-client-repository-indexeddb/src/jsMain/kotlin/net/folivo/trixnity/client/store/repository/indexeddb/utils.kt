@file:OptIn(ExperimentalWasmJsInterop::class)

package net.folivo.trixnity.client.store.repository.indexeddb

import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.json.Json
import web.idb.IDBValidKey
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.JsArray
import kotlin.js.JsString
import kotlin.js.toJsArray
import kotlin.js.toJsReference
import kotlin.js.toJsString

internal fun <T : Any> Json.decodeFromDynamicNullable(
    serializer: DeserializationStrategy<T>,
    value: JsAny?,
): T? =
    if (value == null) null
    else decodeFromDynamic(serializer, value)

internal fun <T : Any> Json.encodeToDynamic(
    serializer: SerializationStrategy<T>,
    value: T
): JsAny = JSON.parse(encodeToString(serializer, value))

internal fun <T : Any> Json.decodeFromDynamic(
    serializer: DeserializationStrategy<T>,
    value: JsAny
): T = decodeFromString(serializer, JSON.stringify(value))


internal external val JSON: JsJson

internal external interface JsJson {
    fun parse(value: String): JsAny
    fun stringify(value: JsAny): String
}

fun jsStringArrayOf(vararg strings: String): JsArray<JsString> = strings
    .map(String::toJsString)
    .toJsArray()

fun IDBValidKey(vararg strings: String?): IDBValidKey = IDBValidKey(strings.filterNotNull().map(::IDBValidKey).toJsArray())