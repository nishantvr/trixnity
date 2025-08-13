package net.folivo.trixnity.util

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.assertEquals

private fun jsonMatches(expected: JsonElement?, actual: JsonElement?): Boolean {
    when (expected) {
        is JsonArray -> {
            if (actual !is JsonArray) return false
            if (expected.size != actual.size) return false
            for (key in expected.indices) {
                val expectedValue = expected[key]
                val actualValue = actual[key]
                if (!jsonMatches(expectedValue, actualValue)) {
                    return false
                }
            }
            return true
        }
        is JsonObject -> {
            if (actual !is JsonObject) return false
            if (expected.keys != actual.keys) return false
            for (key in expected.keys) {
                val expectedValue = expected[key]
                val actualValue = actual[key]
                if (!jsonMatches(expectedValue, actualValue)) {
                    return false
                }
            }
            return true
        }
        is JsonPrimitive -> {
            if (actual !is JsonPrimitive) return false
            return expected == actual
        }
        JsonNull -> return actual is JsonNull
        null -> return actual == null
    }
}

private fun JsonElement?.format(): String {
    return when (this) {
        is JsonArray -> joinToString(", ", prefix = "[", postfix = "]") {
            it.format()
        }
        is JsonObject -> entries.sortedBy{ it.key }.joinToString(", ", prefix = "{", postfix = "}") {
            "${it.key}: ${it.value.format()}"
        }
        is JsonPrimitive -> when {
            isString -> "\"${content}\""
            else -> content
        }
        JsonNull -> "null"
        null -> "null"
    }
}

fun assertContentEquals(expected: JsonElement?, actual: JsonElement?, message: String? = null) {
    if (!jsonMatches(expected, actual)) {
        // We know they don't match, we could in theory just do fail(), but we want the default assertion message,
        // because e.g. kotlin test on junit5 will add custom formatting we can't replicate
        assertEquals(expected.format(), actual.format(), message)
    }
}