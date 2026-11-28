# POS-97: Correct Dependency Configurations Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** `./gradlew buildHealth` reports no advice for any module, and each build file states what its module really uses.

**Architecture:** First make shared dependencies opt-in at the convention plugins, then apply the dependency analysis report to every module (`:app` included), then update the docs. Build files only; no app code.

**Tech Stack:** Gradle Kotlin DSL, convention plugins in `build-logic`, Dependency Analysis Gradle Plugin 3.20.4, Metro 1.5.2.

**Spec:** `docs/superpowers/specs/2026-11-28-pos-97-dependency-configurations-design.md`

## Global Constraints

- A library that is part of a module's API is `api`, including DI runtimes and exposure only from generated code. A module declares every library its compiled code uses directly.
- If the plugin advises against what the libraries standard requires, **do not exclude or apply the advice. Stop, report it with evidence from the compiled classes, and let Mike decide.**
- Hide no advice. The only grouping is the existing `bundle("kotest-assertions-core") { includeGroup("io.kotest") }`.
- No version upgrades, and no library that is not already on a classpath. BOM-managed libraries take no version; others use the version resolved today.
- A BOM-managed `api(...)` dependency needs `api(platform(...))` for that BOM.
- No app code changes. Failing CI on new violations (POS-53) and removing Metro from library modules (POS-101) are out of scope.
- Declare new libraries through `gradle/libs.versions.toml` aliases, never string coordinates.
- Comments describe the code as it is. Conventional commits, ending with:
  `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>` and
  `Claude-Session: https://claude.ai/code/session_01G4TZLV72YE1KXaHZ6t5cdC`

## Review Focus

- Tests silently stop running (JUnit 4 tests without the Vintage engine; `failOnNoDiscoveredTests` is off): per-module test counts must equal the baseline.
- What ships changes: `:app` release runtime classpaths may differ from the baseline only by removed unused libraries.
- Release shrinking breaks after configuration changes: R8 must succeed for both release flavors.
- A Metro contribution is silently dropped from the app graph: the hidden-dependency checks must pass.
- A testFixtures classpath cannot resolve a BOM-managed `api` dependency: testFixtures compile for every variant (covered by `test` and `lint<Variant>`).

---

### Task 1: Make shared dependencies opt-in

**Files:**
- Modify: `build-logic/convention/src/main/kotlin/io/trewartha/positional/library.android.gradle.kts`
- Modify: `build-logic/convention/src/main/kotlin/io/trewartha/positional/library.jvm.gradle.kts`
- Modify: `gradle/libs.versions.toml`
- Modify: `build.gradle.kts` of `core/{error,measurement,ui}` and `feature/{compass,compass/ui,location,location/ui,settings,settings/ui,sun,sun/ui}`

**Interfaces:**
- Produces: catalog alias `positional-metro = { id = "io.trewartha.positional.metro" }`, used as `alias(libs.plugins.positional.metro)`; baseline files in `build/pos97/` used by Task 2.

- [ ] **Step 1: Capture the baseline, before any edit**

```bash
mkdir -p build/pos97
find core feature app -type d -path '*/build/test-results' -exec rm -rf {} +
./gradlew test --no-build-cache
cat > build/pos97/count.sh <<'EOF'
find core feature app -path '*/build/test-results/*' -name 'TEST-*.xml' |
  while read -r f; do echo "${f%/*} $(grep -c '<testcase ' "$f")"; done |
  awk '{c[$1]+=$2} END {for (d in c) print d, c[d]}' | sort
EOF
bash build/pos97/count.sh > build/pos97/tests-before.txt
for f in aosp gms; do
  ./gradlew -q :app:dependencies --configuration ${f}ReleaseRuntimeClasspath > build/pos97/$f-before.txt
done
```

Expected: `BUILD SUCCESSFUL`; `tests-before.txt` has non-zero counts, including `feature/settings` and `feature/location/ui`.

- [ ] **Step 2: Remove the shared dependencies from the convention plugins**

- Both library plugins: remove `id("io.trewartha.positional.metro")`.
- `library.android`: remove `testImplementation` of `junit.vintage.engine`, `kotest.assertions.core` and `robolectric.core`, and `androidTestImplementation(libs.kotest.assertions.core)`. Keep `runner-junit5`, the `androidTestRuntimeOnly` lines and `testOptions`.
- `library.jvm`: remove `testImplementation(libs.kotest.assertions.core)`.

- [ ] **Step 3: Opt modules in**

Add the `positional-metro` alias, then:

| Add | Modules |
|---|---|
| `alias(libs.plugins.positional.metro)` | `core:ui`, `feature:compass`, `feature:compass:ui`, `feature:location`, `feature:location:ui`, `feature:settings`, `feature:settings:ui`, `feature:sun`, `feature:sun:ui` |
| `testImplementation(libs.kotest.assertions.core)` | `core:error`, `core:measurement`, `core:ui`, `feature:compass`, `feature:compass:ui`, `feature:location`, `feature:location:ui`, `feature:settings`, `feature:sun`, `feature:sun:ui` |
| `testRuntimeOnly(libs.junit.vintage.engine)` | `feature:settings`, `feature:location:ui` |
| `testImplementation(libs.robolectric.core)` | `feature:location:ui` (`feature:settings` already has it) |

- [ ] **Step 4: Verify test counts**

```bash
find core feature app -type d -path '*/build/test-results' -exec rm -rf {} +
./gradlew test --no-build-cache
bash build/pos97/count.sh | diff build/pos97/tests-before.txt -
```

Expected: `BUILD SUCCESSFUL`, and `diff` prints nothing.

- [ ] **Step 5: Commit**

```bash
git add build-logic gradle core feature
git commit -m "build: make Metro and test libraries opt-in per module"
```

---

### Task 2: Apply the dependency analysis report

**Files:**
- Modify: `build.gradle.kts`, `app/build.gradle.kts`, every `core/**` and `feature/**` `build.gradle.kts` the report names
- Modify: `gradle/libs.versions.toml`

**Interfaces:**
- Consumes: `build/pos97/` baseline and `alias(libs.plugins.positional.metro)` from Task 1.

- [ ] **Step 1: Widen the check**

In the root `build.gradle.kts`, delete the whole `issues { ... }` block and keep `structure`. In `app/build.gradle.kts`, add `id("io.trewartha.positional.dependencyAnalysis")` to `plugins`.

- [ ] **Step 2: Run the report**

Run: `./gradlew buildHealth`, then read `build/reports/dependency-analysis/build-health-report.txt`.
Expected: advice that includes `:app` and "transitive dependencies should be declared directly" sections.

- [ ] **Step 3: Fix the catalog**

- Correct `metro-runtime` to `name = "runtime"`.
- Add an alias for each reported library that lacks one. Take non-BOM versions from `build/pos97/*-before.txt` (test-only libraries: from `./gradlew :<module>:dependencies`), reusing an existing `version.ref` where it matches.
- `androidx.core:core` is a different artifact from the existing `androidx-core` (`core-ktx`).

- [ ] **Step 4: Declare Metro as `api`**

In each of the nine modules that apply Metro, add `api(libs.metro.runtime)` where generated or declared public classes carry Metro types; confirm with `javap -v` on the module's compiled classes, since the report is silent for some Android modules. In the four ViewModel UI modules, move `libs.metro.viewModel` to `api`. If a module has no such public exposure, follow the report.

- [ ] **Step 5: Apply the rest of the report, and repeat until clean**

Edit each module as advised, using aliases. `./gradlew fixDependencies` is acceptable as a starting point if its string coordinates and formatting are cleaned up. Add `api(platform(libs.androidx.compose.bom))` wherever a Compose library without a version is `api`.

Run: `./gradlew buildHealth`
Expected: the report file is empty or says there is no advice. Fixes can reveal new advice, so repeat. Apply the Global Constraints stop rule to any conflict with the standard.

- [ ] **Step 6: Verify the build**

```bash
./gradlew detekt
./gradlew lintAospDebug lintAospRelease lintGmsDebug lintGmsRelease
find core feature app -type d -path '*/build/test-results' -exec rm -rf {} +
./gradlew test --no-build-cache
bash build/pos97/count.sh | diff build/pos97/tests-before.txt -
./gradlew assembleAospDebug assembleGmsDebug minifyAospReleaseWithR8 minifyGmsReleaseWithR8
./gradlew :app:checkAospDebugMetroHiddenDependencies :app:checkGmsDebugMetroHiddenDependencies
```

Expected: every build succeeds and `diff` prints nothing. (`assemble*Release` needs the upload keystore, so R8 stands in for it locally.)

- [ ] **Step 7: Compare what ships**

```bash
list() { grep -E '(\+|\\)---' "$1" | sed -E 's/^.*--- //; s/ \([*c]\)$//; s/:[^: ]+ -> /:/; s/ -> /:/' | sort -u; }
for f in aosp gms; do
  ./gradlew -q :app:dependencies --configuration ${f}ReleaseRuntimeClasspath > build/pos97/$f-after.txt
  echo "== $f"; diff <(list build/pos97/$f-before.txt) <(list build/pos97/$f-after.txt)
done
```

Expected: only `<` lines, each a removed unused library or something only it pulled in. A `>` line or a changed version is a failure.

- [ ] **Step 8: Commit**

```bash
git add build.gradle.kts app gradle core feature
git commit -m "build: declare dependencies in the configurations they are used"
```

---

### Task 3: Update the docs

**Files:**
- Modify: `docs/standards/kotlin/libraries/README.md` (the "Gradle Dependency Configurations" rule)
- Modify: `docs/standards/kotlin/libraries/internal-di.md` (the runtime principle and the matching checklist item)
- Modify: `ARCHITECTURE.md` ("Build logic" table)

- [ ] **Step 1: State the rule in the standard**

Replace each "DI runtime is `implementation`" statement with: a library that is part of a module's API is `api`, with no exceptions, including a DI runtime exposed only through generated code; everything else is `implementation`. Keep the `jakarta.inject-api` guidance and the rule that hand-written public API exposes no DI-framework types.

- [ ] **Step 2: Update `ARCHITECTURE.md`**

Say in the `metro` row, or directly below the table, that modules using Metro apply `metro` themselves.

- [ ] **Step 3: Verify**

Run: `grep -rniE 'runtime.*(stays|is an?) .?implementation' docs/standards`
Expected: no output.

- [ ] **Step 4: Commit**

```bash
git add docs/standards ARCHITECTURE.md
git commit -m "docs: require api for any library in a module's API"
```
