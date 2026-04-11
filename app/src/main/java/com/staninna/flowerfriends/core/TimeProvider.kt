package com.staninna.flowerfriends.core

import java.time.Instant
import java.time.LocalDate

interface TimeProvider {
    fun today(): LocalDate
    fun nowInstant(): Instant
}

object SystemTimeProvider : TimeProvider {
    override fun today(): LocalDate = LocalDate.now()

    override fun nowInstant(): Instant = Instant.now()
}
