# Spec Delta

## Purpose

The shared build rules every bksd module inherits through convention plugins: database code generation, compile-time guarantees about Compose code, and publishing.

## REMOVED Requirements

### Requirement: Releases publish to GitHub Packages
**Reason**: bksd no longer publishes to GitHub Packages; the packages were deleted on Burak's ask.
**Migration**: Publish to Maven local with `./gradlew publishToMavenLocal` and resolve from `mavenLocal()`.
