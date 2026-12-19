# components Specification

## Purpose

The token-only UI kit for bksd apps: controls, containers, feedback views, a snackbar, and screen templates, all styled exclusively by the design-tokens contract and accessible by default.

## Requirements

### Requirement: Components read only tokens
Every component SHALL derive its colors, typography, spacing, shapes and animation timing from the provided theme's tokens. No hardcoded colors, sizes a token covers, or transition durations, and no Material theme lookups.

#### Scenario: Theme swap restyles components
- **WHEN** the provided theme changes above a composed component
- **THEN** the component renders with the new theme's token values

### Requirement: Button states
The button SHALL render Primary, Secondary and Ghost styles from tokens, support enabled and loading as parameters, ignore clicks while disabled or loading, and show a progress indicator in place of its label while loading.

#### Scenario: Loading blocks clicks
- **WHEN** a button is loading and clicked
- **THEN** the click callback is not invoked and a progress indicator is shown

#### Scenario: Disabled blocks clicks
- **WHEN** a button is disabled and clicked
- **THEN** the click callback is not invoked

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

### Requirement: Selection controls
The segmented control SHALL render two or more options with exactly one selected, invoking a callback with the chosen option; the settings row SHALL render a title with optional supporting text and a trailing slot, clickable as one 48dp-minimum target.

#### Scenario: Segmented selection
- **WHEN** an unselected segment is clicked
- **THEN** the selection callback is invoked with that option

### Requirement: List item
The list item SHALL render headline and optional supporting text with optional leading and trailing slots, as a single clickable row.

#### Scenario: Row click
- **WHEN** the row is clicked
- **THEN** the click callback is invoked once

### Requirement: Containers
The card SHALL clip and style its content by shape and surface tokens; the top bar SHALL render a title with optional navigation and action slots; the sheet surface SHALL render a token-styled sheet visual (hosting and gestures arrive with navigation-ui); the alert dialog SHALL render title, message and confirm/optional-dismiss actions over a scrim and report dismiss requests.

#### Scenario: Dialog confirm
- **WHEN** the alert dialog's confirm action is clicked
- **THEN** the confirm callback is invoked

### Requirement: Feedback views
LoadingView SHALL render an indeterminate indicator; EmptyView, ErrorView and SuccessView SHALL each render a title with optional description and optional action, styled by their semantic token roles, as distinct composables.

#### Scenario: Error retry
- **WHEN** ErrorView has an action and it is clicked
- **THEN** the action callback is invoked

### Requirement: Snackbar host
The snackbar host SHALL show one message at a time with an optional action, dismissing automatically after a configurable duration (default 4 seconds) or when the action is invoked. A new message replaces the current one.

#### Scenario: Action dismisses
- **WHEN** the snackbar's action is clicked
- **THEN** the action callback is invoked and the snackbar is dismissed

### Requirement: Screen templates
SplashScreen SHALL render logo and title slots with no timing logic. OnboardingScreen SHALL page through supplied pages with an indicator and skip/next/done callbacks, done firing on the last page. ConsentScreen SHALL page through consent sections and enable accept only after every page has been visited, with accept and decline callbacks.

#### Scenario: Onboarding completes
- **WHEN** the user advances past the last onboarding page
- **THEN** the done callback is invoked

#### Scenario: Consent gates accept
- **WHEN** the consent screen opens with multiple pages
- **THEN** accept stays disabled until every page has been visited, then enables

### Requirement: Library strings are overridable resources
Strings the library itself shows (retry, skip, next, done, accept, decline, close) SHALL come from the module's Compose Multiplatform resources and be overridable through parameters. Components never hardcode user-facing text.

#### Scenario: Overriding a default label
- **WHEN** a caller passes a custom action label
- **THEN** the custom label renders instead of the resource default

### Requirement: Accessible by default
Interactive components SHALL have at least 48dp touch targets and expose a label or content description to accessibility services; state is never conveyed by color alone; system font scale is respected.

#### Scenario: Touch target floor
- **WHEN** any interactive component is measured
- **THEN** its touch target is at least 48x48 dp

### Requirement: Pull-to-refresh container
The components module SHALL offer a pull-to-refresh container that wraps any vertically scrollable content: dragging down from the top reveals a token-styled indicator that tracks the pull, releasing past the threshold invokes the refresh callback once, and the indicator spins while the container is marked refreshing and settles away when it no longer is. It uses nested scroll and tokens only, with no Material dependency.

#### Scenario: Release past threshold refreshes once
- **WHEN** content at the top is pulled past the threshold and released
- **THEN** the refresh callback fires exactly once and the indicator keeps spinning while refreshing is true

#### Scenario: Short pull cancels
- **WHEN** content is pulled less than the threshold and released
- **THEN** no refresh fires and the indicator settles back

### Requirement: Windowless dialog content
The components module SHALL offer the alert dialog's content without its own window, so a host that already provides the dialog window (such as a dialog route) can render it; the windowed alert dialog renders the same content.

#### Scenario: Content renders and acts without a window
- **WHEN** the windowless dialog content is composed directly and its confirm action is activated
- **THEN** the confirm callback fires

### Requirement: Glass surface
The glass surface SHALL render its content over a fill styled only by glass tokens, clipped to a shape, with a rim from the edge highlight to the edge shade. It SHALL use the theme's glass tokens unless the caller gives the surface its own, which then apply to that surface alone. Given a backdrop that marks the content behind it, the fill SHALL blur that content under the tint; with no backdrop the fill SHALL be the tint alone. The blur library SHALL NOT appear in any public signature.

#### Scenario: Content renders with a backdrop
- **WHEN** a glass surface is given a backdrop state that marks sibling content
- **THEN** the surface's own content is displayed

#### Scenario: Content renders without a backdrop
- **WHEN** a glass surface has no backdrop
- **THEN** the surface's own content is displayed over the tint

#### Scenario: Backdrop from the composition
- **WHEN** a glass surface is composed where a backdrop is provided through the composition and none is passed
- **THEN** it uses the provided backdrop

#### Scenario: Own glass tokens
- **WHEN** a glass surface without a backdrop is given glass tokens whose tint differs from the theme's
- **THEN** its fill is the given tint, not the theme's

#### Scenario: Two surfaces on one screen
- **WHEN** one glass surface is given its own glass tokens and another beside it is given none
- **THEN** the second is styled by the theme's glass tokens

### Requirement: Screen scaffold
The screen scaffold SHALL draw its content over the whole screen, under an optional top bar, bottom bar and snackbar host, and hand the content the padding that clears them: a bar's height, or the system-bar inset where there is no bar. The padding SHALL be published to descendants, a nested scaffold SHALL keep the outer padding on edges where it has no bar, and bars SHALL receive the content as their glass backdrop.

#### Scenario: Padding matches the bars
- **WHEN** a scaffold has a 40dp top bar and a 70dp bottom bar
- **THEN** its content receives 40dp top and 70dp bottom padding

#### Scenario: Nested scaffold inherits
- **WHEN** a scaffold with a 40dp top bar is nested in a scaffold with a 70dp bottom bar
- **THEN** the inner content receives 40dp top and 70dp bottom padding

#### Scenario: Slots are placed
- **WHEN** a scaffold has a top bar, content and a snackbar host
- **THEN** all three are present

### Requirement: Bar scroll state
The bar scroll state SHALL report a collapse fraction from 0 to 1 from the scroll its attached content consumed, and SHALL reset to 0 on request. In its default mode the fraction rises as content scrolls down over the collapse distance and falls as it scrolls up. In expand-at-top mode the fraction stays 1 until the content is back within the collapse distance of the top. The state SHALL survive its screen being restored.

#### Scenario: Unconsumed scroll is ignored
- **WHEN** content cannot scroll and a drag is not consumed
- **THEN** the fraction stays 0

#### Scenario: Scroll down collapses, scroll up expands
- **WHEN** content consumes half the collapse distance downward, then more than the distance, then the distance upward
- **THEN** the fraction is 0.5, then 1, then 0

#### Scenario: Expand at top waits for the top
- **WHEN** in expand-at-top mode content scrolls down five collapse distances and back up two
- **THEN** the fraction is still 1, and it falls only over the last collapse distance before the top

### Requirement: Top bar
The top bar SHALL render over a glass background that extends under the status bar. Given a bar scroll state the background SHALL be invisible at fraction 0 and fully visible at fraction 1. With a large title the bar SHALL show the title large below its row at fraction 0 and in its row at fraction 1, and expose the title to accessibility once, as a heading.

#### Scenario: Large title is announced once
- **WHEN** a large-title top bar is shown
- **THEN** exactly one node carries the title text

### Requirement: Control motion
Controls SHALL animate their state changes with the theme's spring tokens: spatial springs for movement and size, effects springs for color and opacity. The button SHALL scale down while pressed; the segmented control's selection SHALL move to the selected segment; the text field SHALL show focus with the accent role, with error taking precedence; the snackbar SHALL animate in and out. Animation SHALL NOT change what a control reports or when its callbacks fire.

#### Scenario: Segmented selection still reports
- **WHEN** an unselected segment is clicked
- **THEN** the selection callback is invoked with that option

#### Scenario: Snackbar still dismisses on action
- **WHEN** the snackbar's action is clicked
- **THEN** the action callback is invoked and the snackbar is gone once its exit has finished

### Requirement: Loading indicator
The kit SHALL offer an indeterminate loading indicator in two drawn styles, a rotating arc and fading ticks, announced to accessibility as indeterminate progress. The style SHALL default to the platform's (ticks on iOS, arc on Android) and be overridable for a subtree. The loading view, a loading button and the pull-to-refresh indicator SHALL use the provided style. No platform view SHALL be embedded.

#### Scenario: Platform default
- **WHEN** the platform style is resolved
- **THEN** it is the arc on Android and the ticks on iOS

#### Scenario: Announced as progress
- **WHEN** an indicator of either style is shown
- **THEN** it is exposed as indeterminate progress

#### Scenario: Override for a subtree
- **WHEN** the ticks style is provided above a loading view and a loading button
- **THEN** both show an indeterminate indicator in that style
