# Spec Delta

## ADDED Requirements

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
