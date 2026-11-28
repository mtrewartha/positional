# POS-97: Correct dependency configurations

[POS-97](https://linear.app/trewartha/issue/POS-97) · parent: POS-90

## Intent

Each build file states what its module really uses, and in which configuration. This brings the
build in line with the libraries standard and gives POS-53 a clean report to enforce in CI.

**The rule:** a library that is part of a module's API is an `api` dependency. There are no
exceptions, including DI runtimes and exposure that comes only from generated code. A module
declares every library that its compiled code uses directly.

## Goals

- `./gradlew buildHealth` reports no advice for any module, `:app` included.
- The libraries standard states the rule above.

## Non-goals

- Failing CI on new violations (POS-53).
- Moving DI wiring into `app`, or removing Metro from library modules (POS-101).
- Version upgrades, or libraries that are not already on a classpath.
- App code changes.

## Anti-goals

- A clean report that comes from hiding advice.
- A change to what ships in the app, beyond removing unused libraries.

## Approaches

| Approach | Trade-off |
|---|---|
| **A. Fix at the source (chosen)** | Convention plugins add only what every module needs; modules opt in to the rest. Build files are accurate and nothing is hidden. Touches `build-logic`, and a new module has to opt in. |
| B. Keep conventions, exclude their advice | Small diff, but later misuse of the same libraries goes unreported. |
| C. Move every shared library into the modules | Most explicit, but repeats lines that every module needs. |

Chosen: A, because the report stays complete and the build files describe real usage.

## Design

**Root `dependencyAnalysis` block**
- Remove the `onUsedTransitiveDependencies` ignore.
- Keep the Kotest group.

**Convention plugins**
- The library plugins no longer apply `metro`. Modules that use Metro apply it themselves; at
  present `core:di`, `core:error`, `core:measurement` and `core:test` do not need it.
- Robolectric, the JUnit Vintage engine and Kotest assertions move to the modules that use them,
  in the configuration the report asks for.

**Modules**
- Add `dependencyAnalysis` to `:app`.
- Apply the report: declare used transitive dependencies, remove unused ones, and change
  configurations.
- Declare the Metro runtime and `metrox-viewmodel` as `api` where they are part of the module's
  API. The report is not enough here: it stays silent for some modules (such as
  `feature:settings`) whose generated public classes carry Metro annotations.
- New libraries get version catalog aliases. BOM-managed ones take their version from the BOM;
  others use the version that resolves today. A BOM-managed `api` dependency needs
  `api(platform(...))`.

**Docs**
- `docs/standards/kotlin/libraries/README.md` and `internal-di.md`: replace "a DI runtime is
  `implementation`" (rule and checklist) with the rule above. The rule that hand-written public
  API does not expose DI types stays.
- `ARCHITECTURE.md`: say that modules opt in to `metro`.

## Done when

- `buildHealth` is clean. Fixes can reveal new advice, so repeat until it is.
- `detekt`, `test`, and `lint<Variant>` for every variant pass for each touched module.
- All four `:app` variants assemble.
- The `:app` release runtime classpaths, compared before and after, differ only by removed unused
  libraries.

## Builder's calls

- Order of the edits, and whether to use `fixDependencies` as a starting point.
- Alias names in the version catalog.

## Stop and ask

If the plugin advises against what the libraries standard requires, do not exclude or apply the
advice. Report it, with the evidence from the compiled classes, and let Mike decide.
