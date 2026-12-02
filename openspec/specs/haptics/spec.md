# haptics Specification

## Purpose

Gives apps touch feedback through one small contract: a few named effects and a soft continuous hum, played with each platform's own vibration primitives and honouring the system's haptics settings.

## Requirements

### Requirement: Named effects
The haptics module SHALL play three named effects on request: a tick, a soft tap and a firm tap, each felt as distinct from the others on a phone that supports them, and SHALL return without waiting for the effect to finish.

#### Scenario: Firm tap
- **WHEN** an app plays the firm tap on a phone with a vibrator
- **THEN** the phone gives one short, strong tap

#### Scenario: Effects in sequence
- **WHEN** an app plays the soft tap twice 120 ms apart
- **THEN** two separate soft taps are felt

### Requirement: Continuous hum
The module SHALL start a soft continuous vibration on request and keep it until asked to stop. Starting an already running hum and stopping a stopped hum SHALL do nothing.

#### Scenario: Start and stop
- **WHEN** an app starts the hum and stops it one second later
- **THEN** the phone vibrates softly for about one second

#### Scenario: Stopping twice
- **WHEN** an app stops the hum twice
- **THEN** nothing fails

### Requirement: Hum support is reported
The module SHALL report whether the phone can produce the soft hum, and on a phone that cannot, starting the hum SHALL do nothing rather than vibrate at full strength.

#### Scenario: Phone without soft vibration
- **WHEN** an app starts the hum on a phone that can only vibrate at full strength
- **THEN** the phone stays still and the module reports that the hum is unsupported

### Requirement: No vibrator
On a device without a vibrator every call SHALL do nothing and SHALL NOT fail.

#### Scenario: Tablet without a vibrator
- **WHEN** an app plays any effect on a device without a vibrator
- **THEN** nothing happens and nothing fails

### Requirement: System settings are honoured
The module SHALL stay silent when the person has turned touch feedback off in the system's settings, and SHALL offer no switch of its own.

#### Scenario: Touch feedback off
- **WHEN** system touch feedback is off and an app plays the firm tap
- **THEN** the phone stays still

### Requirement: No setup on Android
An Android app that depends on the module SHALL be able to play every supported effect without declaring a permission itself.

#### Scenario: Merged manifest
- **WHEN** an app that declares no vibration permission is built with the module
- **THEN** its merged manifest contains the vibration permission and the effects play

### Requirement: Recording fake
The testing artifact SHALL provide a fake that records, in order, each effect played and each start and stop of the hum, and lets a test choose whether the hum is supported.

#### Scenario: Recording
- **WHEN** a test plays a tick, starts the hum and stops it on the fake
- **THEN** the fake's record lists the tick, the start and the stop in that order
