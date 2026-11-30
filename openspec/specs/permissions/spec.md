# permissions Specification

## Purpose

How bksd apps handle runtime permissions: one status model across platforms, requesting from composition, and recovering through system settings when the system will no longer ask.

## Requirements

### Requirement: Unified permission status
Every supported permission SHALL report either granted or not granted with whether the system can still show its request prompt; a permission the user denied for good reports not granted and not requestable.

#### Scenario: Never asked is requestable
- **WHEN** the app has never requested the camera permission
- **THEN** its status is not granted and requestable

#### Scenario: Permanently denied is not requestable
- **WHEN** the user denied the camera permission and the system will not prompt again
- **THEN** its status is not granted and not requestable

### Requirement: Request from composition
A permission state obtained in composition SHALL request its permission through the system prompt and report the resulting status to an optional callback and through its observable status.

#### Scenario: Granting updates the state
- **WHEN** the screen requests the camera permission and the user allows it
- **THEN** the state's status becomes granted and the callback receives granted

### Requirement: Recover through settings
The permission state SHALL open the app's system settings page, and SHALL re-read the status when the app resumes, so changes made in settings are reflected without restarting.

#### Scenario: Granted in settings
- **WHEN** the user opens settings from the state, grants the permission and returns to the app
- **THEN** the status reads granted

### Requirement: Published permission fake
A published fake permission state SHALL let tests set the status and record requests and settings opens.

#### Scenario: Fake records a request
- **WHEN** a screen under test requests the permission through the fake
- **THEN** the fake reports one recorded request
