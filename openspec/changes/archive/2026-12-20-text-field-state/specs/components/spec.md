# Spec Delta

## MODIFIED Requirements

### Requirement: Text field states
The text field SHALL support a label, placeholder, error text and password masking as parameters, with its text held in a hoisted text field state that the caller owns and can read and change. The placeholder SHALL show only while the text is empty. When error text is present it is announced with the field and rendered with the error tokens. In password mode the field SHALL mask its text as the platform does, SHALL be single-line, and SHALL NOT allow its text to be copied or cut.

#### Scenario: Error is shown with error tokens
- **WHEN** a text field has error text
- **THEN** the error text renders using the error color role and is associated with the field

#### Scenario: Password masking
- **WHEN** a text field in password mode is given text
- **THEN** the text renders masked

#### Scenario: Typing reaches the state
- **WHEN** text is typed into a text field
- **THEN** the caller's text field state holds the typed text

#### Scenario: Changing the state changes the field
- **WHEN** the caller clears or replaces the text of the state
- **THEN** the field shows the new text

#### Scenario: Placeholder
- **WHEN** a text field with a placeholder has empty text
- **THEN** the placeholder is shown, and it is not shown once the text is not empty
