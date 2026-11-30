# Spec Delta

## Purpose

The token-only UI kit for bksd apps: controls, containers, feedback views, a snackbar, and screen templates, all styled exclusively by the design-tokens contract and accessible by default.

## ADDED Requirements

### Requirement: Windowless dialog content
The components module SHALL offer the alert dialog's content without its own window, so a host that already provides the dialog window (such as a dialog route) can render it; the windowed alert dialog renders the same content.

#### Scenario: Content renders and acts without a window
- **WHEN** the windowless dialog content is composed directly and its confirm action is activated
- **THEN** the confirm callback fires
