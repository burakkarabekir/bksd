# Spec Delta

## Purpose

How bksd apps render navigation: hosting a navigator with per-tab saved screen state, token-driven transitions, dialog and sheet routes, a tab bar, and platform-correct back behaviour.

## MODIFIED Requirements

### Requirement: Tab bar
A floating, glass, token-styled tab bar SHALL show one accessible item per tab with an app-supplied icon and a label, mark the selected tab, and select a tab when its item is activated. It SHALL offer an optional accessory and an optional trailing action, each on its own glass piece.

#### Scenario: Selecting a tab
- **WHEN** the user activates the second tab's item
- **THEN** the navigator selects the second tab

#### Scenario: Expanded pieces
- **WHEN** a tab bar with an accessory and a trailing action is shown and nothing has scrolled
- **THEN** every tab's label, the accessory and the action are displayed

## ADDED Requirements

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
