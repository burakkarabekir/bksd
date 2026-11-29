# network Specification

## Purpose

How bksd apps talk to HTTP APIs: one configured client per backend, bearer authentication with refresh, bounded retries, and every failure surfaced as a typed value instead of an exception.

## Requirements

### Requirement: Configured client
The network module SHALL create an HTTP client from a base URL with JSON content negotiation, timeouts, retries and optional authentication and logging, using the platform's native engine. Callers can extend the configuration without the module changing.

#### Scenario: Relative requests resolve against the base URL
- **WHEN** a client created for a base URL requests a relative path
- **THEN** the request goes to the base URL joined with that path

#### Scenario: Caller extends configuration
- **WHEN** a caller passes extra configuration at creation
- **THEN** it applies on top of the module's defaults

### Requirement: Bearer authentication with one refresh
When a token provider is supplied, requests SHALL carry its access token as a Bearer header. On a 401 the client SHALL ask the provider to refresh once and replay the request; a second 401 surfaces as the Unauthorized fault.

#### Scenario: Token attached
- **WHEN** a client with a token provider makes a request
- **THEN** the request carries the provider's access token as a Bearer header

#### Scenario: Refresh and replay on 401
- **WHEN** a request receives 401 and the provider returns a new token
- **THEN** the request is replayed once with the new token

#### Scenario: Second 401 is Unauthorized
- **WHEN** the replayed request also receives 401
- **THEN** the call fails with the Unauthorized fault

### Requirement: Bounded idempotent retries
The client SHALL retry only GET and HEAD requests, at most twice with exponential backoff, and only on connection failures, timeouts and statuses 502, 503 and 504.

#### Scenario: GET retries on 503
- **WHEN** a GET receives 503 twice and then 200
- **THEN** the call succeeds after exactly two retries

#### Scenario: POST never retries
- **WHEN** a POST receives 503
- **THEN** the call fails without any retry

### Requirement: Status-grouped typed faults
Network failures SHALL surface as typed values: NoConnection, Timeout, Unauthorized, Forbidden, NotFound, Client (other 4xx with status), Server (5xx with status), Serialization and Unknown. Status faults carry a machine-readable code when the error body provides one; the body's message text never decides the fault.

#### Scenario: 404 maps to NotFound with body code
- **WHEN** a call receives 404 with an error body carrying a code field
- **THEN** the result is the NotFound fault carrying that code

#### Scenario: 500 maps to Server with status
- **WHEN** a call receives 500
- **THEN** the result is the Server fault carrying status 500

### Requirement: Safe call maps every failure
The safe-call helper SHALL return success with the parsed body for 2xx responses and a typed fault otherwise: unparseable success bodies map to Serialization, connection failures to NoConnection, timeouts to Timeout, unmapped errors to Unknown. Cancellation always propagates as an exception, never as a fault.

#### Scenario: Success parses the body
- **WHEN** a call returns 2xx with a body matching the expected type
- **THEN** the result is success with the parsed value

#### Scenario: Malformed success body
- **WHEN** a call returns 2xx with a body that cannot be parsed as the expected type
- **THEN** the result is the Serialization fault

#### Scenario: Cancellation propagates
- **WHEN** the caller's coroutine is cancelled during a call
- **THEN** the cancellation exception propagates and no fault value is produced

### Requirement: Redacted optional logging
When a logger is supplied, the client SHALL log requests and responses through it with the Authorization header redacted. Without a logger, nothing is logged.

#### Scenario: Authorization is never logged
- **WHEN** a client with a logger sends an authenticated request
- **THEN** the log output contains no access-token value
