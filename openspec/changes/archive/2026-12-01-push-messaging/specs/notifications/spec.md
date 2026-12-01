# Spec Delta

## Purpose

How bksd apps notify users: posting and scheduling local notifications, routing notification taps into the app's deep links, and handing push payloads to the same display and routing.

## ADDED Requirements

### Requirement: Push registration and incoming messages
The library SHALL keep the installation's push registration as an observable value that is empty, a token, or a failure, updated from what the app forwards, and SHALL show the notification an incoming data message describes. It SHALL do so without depending on a push SDK. On iOS it SHALL request the APNs token and record it as lowercase hex.

#### Scenario: Token arrives
- **WHEN** the app forwards a token from its push service
- **THEN** the registration holds that token, replacing an earlier token or failure

#### Scenario: Data message with a deep link
- **WHEN** a data message with a title, body and deep link is forwarded
- **THEN** a notification with that title, body and link is shown

#### Scenario: Data message without a body
- **WHEN** a data message without a body is forwarded
- **THEN** nothing is shown and the call reports that
