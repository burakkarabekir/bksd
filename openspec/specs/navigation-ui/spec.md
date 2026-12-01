# navigation-ui Specification

## Purpose

How bksd apps render navigation: hosting a navigator with per-tab saved screen state, token-driven transitions, dialog and sheet routes, a tab bar, and platform-correct back behaviour.

## Requirements

### Requirement: Host renders the visible stack
The navigation host SHALL render the top entry of the navigator's visible back stack, animate pushes and pops with the theme's spring tokens without overshoot, preview a pop while a back gesture is in progress, and fade new content in when the root or tab switches, without a push or pop animation.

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
A floating, glass, token-styled tab bar SHALL show one accessible item per tab with an app-supplied icon and a label, mark the selected tab, and select a tab when its item is activated. It SHALL offer an optional accessory and an optional trailing action, each on its own glass piece.

#### Scenario: Selecting a tab
- **WHEN** the user activates the second tab's item
- **THEN** the navigator selects the second tab

#### Scenario: Expanded pieces
- **WHEN** a tab bar with an accessory and a trailing action is shown and nothing has scrolled
- **THEN** every tab's label, the accessory and the action are displayed

### Requirement: Tab bar minimizes on scroll
Given a bar scroll state, the tab bar SHALL minimize to the selected tab once attached content has scrolled down the collapse distance, keeping the accessory and the trailing action visible, and SHALL expand again when the content scrolls back, when the minimized tab is activated, and when the tab or route changes. Content that cannot scroll SHALL NOT minimize it.

#### Scenario: Scrolling down minimizes
- **WHEN** attached content scrolls down past the collapse distance
- **THEN** the tab labels are no longer exposed and the accessory and action are still displayed

#### Scenario: Activating the minimized tab expands
- **WHEN** the minimized bar's tab is activated
- **THEN** the tab labels are exposed again

#### Scenario: Short content
- **WHEN** attached content cannot scroll and is dragged
- **THEN** the bar stays expanded

### Requirement: Shared elements between screens
Content tagged with an equal key on two screens of the host SHALL move from its place on the screen being left to its place on the screen being entered, on the theme's spatial spring without overshoot. Tags SHALL do nothing outside a host, in sheet routes, and with reduced motion.

#### Scenario: Row opens its page
- **WHEN** a screen pushes another and both tag content with the same key
- **THEN** the tagged content travels between its two places and both screens settle with only the entered one present

#### Scenario: No host
- **WHEN** tagged content is composed outside a host
- **THEN** it renders unchanged
