@file:OptIn(ExperimentalTime::class, ExperimentalCoroutinesApi::class)

package net.folivo.trixnity.test.utils

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

val TestScope.testClock: Clock
    get() = object : Clock {
        override fun now(): Instant = Instant.fromEpochMilliseconds(currentTime)
    }



