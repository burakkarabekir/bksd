# navigation Specification

## Purpose

How bksd apps navigate: declaring routes, deriving the active root from session state, keeping per-tab back stacks, guarding pushes, handling back, applying deep links (including after a login detour), and keeping navigation state across process death.

## Requirements

### Requirement: Root derived from session state
The active root SHALL be onboarding until onboarding is completed, then auth while logged out, then main while logged in; it is derived from shared state and never set directly. Leaving a root resets that root's back stacks.

#### Scenario: Login switches to main
- **WHEN** onboarding is completed and the session changes from logged out to logged in
- **THEN** the root becomes main and the visible back stack is the selected tab's stack

#### Scenario: Logout resets main
- **WHEN** the user navigated inside a tab and then logs out and in again
- **THEN** every tab stack starts again at its tab root

### Requirement: Per-tab back stacks
In main, each tab SHALL keep its own back stack across tab switches; selecting the current tab again pops it to its root.

#### Scenario: Tab stacks survive switching
- **WHEN** the user pushes a detail in the first tab, switches to the second tab and back
- **THEN** the first tab still shows the detail

### Requirement: Back behaviour
Back SHALL pop the visible stack; at a tab's root in a non-start tab it selects the start tab; otherwise it reports that nothing was handled so the platform can exit.

#### Scenario: Back returns to the start tab then exits
- **WHEN** the second tab is at its root and back is pressed twice
- **THEN** the first press selects the start tab and the second reports not handled

### Requirement: Guarded and de-duplicated pushes
A push SHALL be refused for a route that requires auth while logged out, SHALL be a no-op when the route is already on top, and SHALL be ignored when it follows the previous accepted push within the double-tap window.

#### Scenario: Double tap pushes once
- **WHEN** two different routes are pushed within the double-tap window
- **THEN** only the first is on the stack

#### Scenario: Guard refuses a protected push
- **WHEN** a route requiring auth is pushed while logged out
- **THEN** the push is refused and the stack is unchanged

### Requirement: Deep links with replay after login
A deep link SHALL be matched against registered patterns; in main it shows the matched back stack in the tab whose root starts that stack, and outside main it is stored and applied once the root becomes main, then cleared. Unmatched links are reported as not handled.

#### Scenario: Link while logged out replays after login
- **WHEN** a detail link arrives while logged out and the user then logs in
- **THEN** the detail is shown on top of its tab root and the stored link is cleared

#### Scenario: Link in main selects the owning tab
- **WHEN** a detail link arrives while another tab is selected
- **THEN** the owning tab is selected with the root and detail on its stack

### Requirement: Navigation state survives process death
Back stacks and the selected tab SHALL be restored after the app process is recreated, on both platforms, using serializers registered through the route registry.

#### Scenario: Stacks restore
- **WHEN** the navigation state is saved and restored
- **THEN** every stack and the selected tab equal their values before saving

### Requirement: Navigator fake
A published fake navigator SHALL record every operation and let tests set the observable state, so screens can be tested without a real navigation host.

#### Scenario: Fake records a push
- **WHEN** a screen under test navigates to a route through the fake
- **THEN** the fake's recorded operations contain that push

### Requirement: Every tab's stack is readable
The navigator SHALL expose each tab's back stack, observable like the visible stack, so hosts can keep state for tabs that are not shown.

#### Scenario: Hidden tab stack is readable
- **WHEN** a detail is pushed in the first tab and the second tab is selected
- **THEN** the first tab's stack still reads root then detail
