package com.bksd.foundation

/**
 * Transforms the success value with [transform]; a failure passes through
 * unchanged. Exceptions thrown by [transform] propagate.
 */
public inline fun <T, E : Fault, R> Outcome<T, E>.map(transform: (T) -> R): Outcome<R, E> =
    when (this) {
        is Outcome.Success -> Outcome.Success(transform(value))
        is Outcome.Failure -> this
    }

/**
 * Transforms the error with [transform]; a success passes through unchanged.
 * Exceptions thrown by [transform] propagate.
 */
public inline fun <T, E : Fault, F : Fault> Outcome<T, E>.mapError(transform: (E) -> F): Outcome<T, F> =
    when (this) {
        is Outcome.Success -> this
        is Outcome.Failure -> Outcome.Failure(transform(error))
    }

/**
 * Chains an operation that itself returns an [Outcome]. On failure the chain
 * short-circuits: [transform] is not invoked and the failure is returned.
 */
public inline fun <T, E : Fault, R> Outcome<T, E>.flatMap(transform: (T) -> Outcome<R, E>): Outcome<R, E> =
    when (this) {
        is Outcome.Success -> transform(value)
        is Outcome.Failure -> this
    }

/**
 * Turns a failure into a success by computing a replacement value from the
 * error. The result can no longer fail.
 */
public inline fun <T, E : Fault> Outcome<T, E>.recover(transform: (E) -> T): Outcome<T, Nothing> =
    when (this) {
        is Outcome.Success -> this
        is Outcome.Failure -> Outcome.Success(transform(error))
    }

/**
 * Combines this outcome with [other]. Both successes yield a success carrying
 * [transform]'s result; otherwise the first failure in argument order
 * (receiver first) is returned and [transform] is not invoked.
 */
public inline fun <T, U, E : Fault, R> Outcome<T, E>.zip(
    other: Outcome<U, E>,
    transform: (T, U) -> R,
): Outcome<R, E> =
    when (this) {
        is Outcome.Failure -> {
            this
        }

        is Outcome.Success -> {
            when (other) {
                is Outcome.Failure -> other
                is Outcome.Success -> Outcome.Success(transform(value, other.value))
            }
        }
    }

/** Runs [action] with the value when this is a success, then returns this. */
public inline fun <T, E : Fault> Outcome<T, E>.onSuccess(action: (T) -> Unit): Outcome<T, E> {
    if (this is Outcome.Success) action(value)
    return this
}

/** Runs [action] with the error when this is a failure, then returns this. */
public inline fun <T, E : Fault> Outcome<T, E>.onFailure(action: (E) -> Unit): Outcome<T, E> {
    if (this is Outcome.Failure) action(error)
    return this
}

/** The success value, or null when this is a failure. */
public fun <T, E : Fault> Outcome<T, E>.getOrNull(): T? =
    when (this) {
        is Outcome.Success -> value
        is Outcome.Failure -> null
    }

/** The success value, or [default] computed from the error. */
public inline fun <T, E : Fault> Outcome<T, E>.getOrElse(default: (E) -> T): T =
    when (this) {
        is Outcome.Success -> value
        is Outcome.Failure -> default(error)
    }
