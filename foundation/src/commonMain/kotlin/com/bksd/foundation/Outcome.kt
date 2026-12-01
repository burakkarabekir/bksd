package com.bksd.foundation

/**
 * The result of an operation that can fail in a way the caller should handle:
 * either a [Success] with the value or a [Failure] with a typed error.
 * The hierarchy is sealed, so a `when` over it is exhaustive.
 */
public sealed interface Outcome<out T, out E : Fault> {
    /** Successful result carrying [value]. */
    public data class Success<out T>(
        public val value: T,
    ) : Outcome<T, Nothing>

    /** Failed result carrying the typed [error]. */
    public data class Failure<out E : Fault>(
        public val error: E,
    ) : Outcome<Nothing, E>
}

/** An [Outcome] whose success carries no meaningful value. */
public typealias EmptyOutcome<E> = Outcome<Unit, E>
