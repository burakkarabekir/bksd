# M0 kickoff

M0 turns this agent layer into a building repo: `build-logic`, the version catalog, one published module, and an empty sample app on Android and iOS. It is done by hand from `docs/plan.md`, not through OpenSpec. Every module after M0 is one OpenSpec change.

## Before starting Claude Code

You need: a JDK that Gradle 9 supports, Android Studio with the Android SDK, Xcode with an iOS simulator, Node.js 20.19 or newer, and Claude Code.

```bash
# 1. Put the kit in an empty folder and make the first commit
mkdir bksd && cd bksd
unzip ~/Downloads/bksd-claude-code-kit.zip
git init -b main
git add -A && git commit -m "chore: add agent layer and plan"

# 2. Install OpenSpec and generate its skills for Claude Code
npm install -g @fission-ai/openspec@latest
openspec init . --tools claude --scope project
openspec schema validate careful-planning

# 3. Commit the generated skills
git add -A && git commit -m "chore(openspec): add generated skills"
```

`openspec init` keeps the existing `openspec/config.yaml` and the `careful-planning` schema. If `git status` shows it changed either file, restore them with `git checkout -- openspec/config.yaml openspec/schemas`.

Then run `claude` in the folder and paste the prompt below.

## Prompt for Claude Code

```text
Read AGENTS.md and docs/plan.md in full before doing anything.

Do milestone M0 from docs/plan.md. M0 is set up by hand, so don't create an
OpenSpec change for it. Use the bksd-module-structure and bksd-public-api
skills.

The reference for structure is github.com/philipplackner/cardigan-mobile,
branch 16-static-analysis-setup. Read its build-logic and settings to see
how the pieces fit, but write every file for bksd. Don't copy files from it.

Work in this order. After each step, run what can run and commit.

1. Gradle wrapper, settings.gradle.kts with repository content filtering and
   type-safe project accessors, gradle.properties (group com.bksd, version
   0.1.0-SNAPSHOT, configuration cache, build cache), .editorconfig, and
   gradle/libs.versions.toml with the toolchain pins from the plan's
   Versions section.
2. build-logic with the convention plugins: kmp.library, cmp.library,
   serialization, publish, ktlint, detekt, kover, cmp.application,
   android.application. Leave the room plugin for the change that adds
   :store:db.
3. Explicit API mode and ABI validation inside kmp.library. Record the ABI
   check and dump task names in the Commands table of AGENTS.md.
4. :foundation as the first module, with one small internal declaration and
   one commonTest, so that publishToMavenLocal produces
   com.bksd:bksd-foundation. Don't design the real foundation API here.
5. :bom.
6. sample: :sample:composeApp with an App() that shows one line of text,
   :sample:androidApp as a thin shell, and sample/iosApp as a thin SwiftUI
   shell that hosts the Compose view controller.
7. Check that AndroidX AppState 1.0.0-alpha03 (transform, statestore,
   statestore-datastore) and the JetBrains Navigation 3 UI artifact resolve
   and compile for Android and iOS with the pinned Kotlin and Compose
   Multiplatform versions. Do this in :sample:composeApp, then remove the
   dependencies again. They come back in the changes that need them.
8. Run every gate from AGENTS.md. Update "Current state" and the Commands
   table in AGENTS.md so they describe what exists.

Rules for this session:
- If a pinned version doesn't exist, doesn't resolve, or doesn't work with
  another pin, stop and tell me what you found. Don't change a pin on your
  own.
- If the Xcode project doesn't build after two attempts at writing it by
  hand, stop and ask me to create it in Xcode.
- Ask before adding any dependency, plugin or module that the plan doesn't
  name.
- Commit locally after each step. Never push.

When you finish, report: the result of each gate, the versions that ended up
in the catalog, the ABI task names, the result of the step 7 check, and
anything in docs/plan.md that turned out to be wrong.
```

## After M0

Start the first module with:

```text
/openspec-propose add the foundation module
```

The `careful-planning` schema runs the interview first and writes `decisions.md` only after you confirm the summary.
