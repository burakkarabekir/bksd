# Spec Delta

## Purpose

The shared build rules every bksd module inherits through convention plugins: database code generation, compile-time guarantees about Compose code, and publishing.

## ADDED Requirements

### Requirement: Screenshots are verified against committed baselines
A module that applies the screenshot convention SHALL keep its baseline images under `src/screenshots`, and a verification task SHALL fail when a rendered screen differs from its baseline.

#### Scenario: Unchanged UI
- **WHEN** verification runs and no rendering changed
- **THEN** it passes

#### Scenario: Changed UI
- **WHEN** a rendered screen differs from its committed baseline
- **THEN** verification fails and writes the actual image and a comparison image to the build output
