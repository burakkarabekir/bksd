# navigation-ui Specification

## Purpose

How bksd apps render navigation: hosting a navigator with per-tab saved screen state, token-driven transitions, dialog and sheet routes, a tab bar, and platform-correct back behaviour.

## Requirements

### Requirement: Host renders the visible stack
The navigation host SHALL render the top entry of the navigator's visible back stack, animate pushes and pops with the theme's motion tokens, and switch roots and tabs without a push or pop animation.

#### Scenario: Push shows the new screen
- **WHEN** a route is pushed onto the visible stack
- **THEN** the host shows that route's screen

### Requirement: Tab switches keep screen state
Saved screen state of every entry in a tab's stack SHALL survive switching to another tab and back.

#### Scenario: Saved value survives a tab round trip
- **WHEN** a screen in the first tab changes a saved value, the user selects the second tab and then the first again
- **THEN** the screen shows the changed value

### Requirement: Overlay routes
Routes marked as dialogs or sheets SHALL render on top of the previous screen, which stays visible beneath; dismissing the overlay (scrim tap, dragging a sheet down past its threshold, or back) pops it.

#### Scenario: Sheet over its parent
- **WHEN** a sheet route is pushed
- **THEN** both the parent screen and the sheet content are shown, and tapping the scrim pops the sheet

### Requirement: Back to the start tab
On a non-start tab's root, the platform back action SHALL select the start tab; on the start tab's root it is left to the platform.

#### Scenario: Back from the second tab root
- **WHEN** the second tab is at its root and the user presses back
- **THEN** the start tab is selected and the app stays open

### Requirement: Tab bar
A token-styled tab bar SHALL show one accessible item per tab, mark the selected tab, and select a tab when its item is activated.

#### Scenario: Selecting a tab
- **WHEN** the user activates the second tab's item
- **THEN** the navigator selects the second tab
