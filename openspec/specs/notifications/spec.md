# notifications Specification

## Purpose

How bksd apps notify users: posting and scheduling local notifications, routing notification taps into the app's deep links, and handing push payloads to the same display and routing.

## Requirements

### Requirement: Post and schedule
The notifier SHALL post a notification immediately or after a delay with the given title and body, replace a pending or shown notification with the same id, and cancel one by id.

#### Scenario: Scheduled notification appears
- **WHEN** a notification is scheduled a few seconds ahead and the app is in the background
- **THEN** it appears with its title and body after the delay

### Requirement: Taps open the deep link
Tapping a notification that carries a deep link SHALL deliver that link to the app's deep-link handling; tapping one without a link opens the app.

#### Scenario: Tap opens the detail
- **WHEN** the user taps a notification carrying a product link
- **THEN** the app shows that product's detail

### Requirement: Typed failures
Posting without notification permission SHALL fail with a not-permitted fault instead of silently doing nothing.

#### Scenario: Not permitted
- **WHEN** notifications are not permitted and the app posts one
- **THEN** the result is a not-permitted failure

### Requirement: Push payload seam
A push payload with title, body and optional deep link and id SHALL convert into a local notification the notifier can show, and payloads without a title or body SHALL be rejected.

#### Scenario: Payload converts
- **WHEN** a payload carries a title, body and deep link
- **THEN** the converted notification carries the same title, body and link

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

### Requirement: Action buttons
A local notification SHALL be able to carry action buttons, each with an identifier and a title. Tapping a button SHALL call the app's action handler with the notification's and the action's identifiers without bringing the app to the foreground, also when the app was not running, and SHALL then dismiss the notification.

#### Scenario: Action on a shown notification
- **WHEN** a notification with the action "add" is shown and its button is tapped
- **THEN** the handler receives that notification's identifier and "add", the app stays in the background and the notification disappears

#### Scenario: Action on a scheduled notification
- **WHEN** a notification scheduled with two actions is delivered
- **THEN** it shows both buttons with their titles

#### Scenario: No handler set
- **WHEN** a button is tapped and the app has set no handler
- **THEN** the notification is dismissed and nothing fails

#### Scenario: Tapping the body
- **WHEN** the body of a notification with actions is tapped
- **THEN** the app opens as for a notification without actions
