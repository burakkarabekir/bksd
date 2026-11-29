---
name: bksd-error-handling
description: The result and error model in bksd - how SDK functions report failure, typed errors per module, safe call helpers in network, and mapping errors for display. Use when designing a function that can fail, adding an error type, calling the network or storage, or turning an error into something a screen shows.
---

# bksd error handling

## Principles

- An expected failure is a value, not an exception. A function that can fail in a way the caller should handle returns the result type from `:foundation` with a typed error.
- Exceptions are for programmer errors and for cancellation. Never catch `CancellationException` without rethrowing it.
- Never catch `Throwable` or `Exception` broadly and continue. Catch the specific types a call can throw and map them.
- An SDK never shows UI for an error and never logs personal data.

## The model

- `:foundation` owns the result type and the root error interface. The result type's name is settled in the foundation design and must not shadow `kotlin.Result`.
- Each module defines its own error types that implement the root interface: for example network errors (no connection, timeout, server error with a status, serialization) and storage errors (disk full, corrupted data).
- Error types are sealed where consumers are expected to match on them. Read `bksd-public-api` before adding a subtype, because that changes consumers' `when` expressions.
- An error carries what a caller needs to decide what to do next: retry, re-authenticate, show a message. It doesn't carry a display string.

## Network

- All requests go through the safe call helper in `:network`. It maps transport and status failures to the network error types and returns the result type. No `try`/`catch` around Ktor calls in feature code.
- Decide the error from the HTTP status and the error body's code, never from the body's message text.
- Retries are only for failures that are safe to retry: connection failures and the statuses the design lists, on idempotent requests.

## Storage

- A read of missing data is not an error. Return the default or `null` as the design says.
- Corrupted persisted data is reported as a typed error, and the design for the module says whether the data is reset.

## Displaying errors

- The SDK returns typed errors. The app decides the wording.
- `:components` provides the error state composables. They take the text and a retry callback as parameters.

## Tests

- Every error branch has a test that produces it through a fake or `MockEngine`.
- Test that cancellation propagates: cancel the scope and assert that no error value was produced.
