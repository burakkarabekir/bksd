# Spec Delta

## Purpose

The token-only UI kit for bksd apps: controls, containers, feedback views, a snackbar, and screen templates, all styled exclusively by the design-tokens contract and accessible by default.

## ADDED Requirements

### Requirement: Control motion
Controls SHALL animate their state changes with the theme's spring tokens: spatial springs for movement and size, effects springs for color and opacity. The button SHALL scale down while pressed; the segmented control's selection SHALL move to the selected segment; the text field SHALL show focus with the accent role, with error taking precedence; the snackbar SHALL animate in and out. Animation SHALL NOT change what a control reports or when its callbacks fire.

#### Scenario: Segmented selection still reports
- **WHEN** an unselected segment is clicked
- **THEN** the selection callback is invoked with that option

#### Scenario: Snackbar still dismisses on action
- **WHEN** the snackbar's action is clicked
- **THEN** the action callback is invoked and the snackbar is gone once its exit has finished
