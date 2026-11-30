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
