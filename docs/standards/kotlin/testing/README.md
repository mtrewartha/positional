# Kotlin Testing

## Framework and style

- **Tests that need the Android framework**: use Robolectric, which can't run Kotest specs. This is the only reason not to use `DescribeSpec` in a project that uses it. See *Robolectric tests*.
- **New project**: set up Kotest from the start (`kotest-runner-junit5`, `kotest-assertions-core`, `kotest-property`, plus `useJUnitPlatform()` on the Gradle `Test` task). Write tests as `DescribeSpec`, with Kotest assertions and Turbine for Flows. Use the latest stable release of each library; look it up (e.g. on Maven Central) rather than guessing or reusing a version from memory.
- **Existing project**: match its framework, spec style, and assertion library. Don't introduce Kotest, convert tests, or add dependencies unless asked.
  - If several styles are in use and `DescribeSpec` is one of them, use `DescribeSpec`.
  - Any consistent naming or grouping convention in the existing tests is the pattern to follow, even if there are only a few tests (e.g. flat backtick names like `` `cancel throws when the order has shipped` ``). Extend it; don't introduce new nesting or grouping.
  - Only if the existing tests follow no consistent convention, use the describe/context/it shape below with what the framework offers. For the JUnit Jupiter equivalents, see the table in *Robolectric tests*.

Everything here except the Kotest APIs applies in any framework.

**Read before you act:**
- Before adding, changing, or reviewing a test double (fake, stub, mock, spy, MockK, Mockito): [test-doubles.md](test-doubles.md).
- Before writing a `checkAll`/`forAll`/`checkExample` or an `Arb` generator, or debugging a failing property test: [property-testing.md](property-testing.md). Only applies if the project uses kotest-property.

## Principles

- **Effective**: a test passes only when the code it claims to test works. No false passes.
- **Stable**: a test fails only when that code has a bug. False failures erode trust.
- **Black box**: verify behavior through the public API only. Never rely on internal state, private methods, or implementation strategy.
- **Single aspect**: each test covers one aspect of behavior, so a bug fails only the tests for that aspect. Several assertions are fine when they support the same aspect, but they're a smell, and so is "and" in a description. Split `it("throws X and does not produce side effect Y")` into two tests, neither of which incidentally checks the other: the side-effect test must not fail just because X wasn't thrown.
- **Self-contained**: each test does its own setup, exercise, and teardown, and never uses state shared at spec or class level, even immutable state.
- **Edge cases**: cover boundaries, error conditions, and distinct input categories (empty vs non-empty, valid vs invalid, minimum and maximum).
- **Fast**: milliseconds per unit test.

## Spec structure

Each block has one job: `describe` names a behavior, `context` states one precondition, `it` states the outcome.

- **`describe`**: a public behavior in plain English from the caller's view: `describe("adding foos")`, not `describe("addFoo")`. Domain words that happen to match an identifier are fine if they read naturally (`describe("the location flow")`). No preconditions here; every `context` for a behavior goes under the same `describe`.
- **`context`**: exactly one precondition. Nest rather than conjoin: an outer `context("when the connection is bandwidth-constrained")` with an inner `context("when the user has no access")`, not one `context` joined by "and". Place each `it` under the innermost `context` whose preconditions all apply; omit `context` when none applies.
- **`it`**: the outcome only. A "when …" clause in an `it` is a missing `context`. Don't append "regardless of …" either: a claim holds for any value of an input the `context` path doesn't constrain, so that's the default (see below).
- Don't repeat `describe` or `context` blocks. Tests that share a behavior and preconditions are sibling `it`s.

## Test inputs and `sut()`

**No unstated assumptions.** An input is a value that reaches the subject: a `sut()` argument, an argument to the call under test, or data staged in a fake. Don't create values the subject never sees, in or out of `checkAll`: they add iterations that test nothing. Decide each input's role, then source it by that role:
1. **Constrained by the `context` path**: pass the value it fixes ("when the maximum is zero" → `maxFoos = 0`), or draw from a generator matching the range it names.
2. **Under test**: the `it` claim is about this input's domain, so its values, especially edge cases, are where a bug would show. With kotest-property, make it a `checkAll` argument, from a generator matching the `context` ("when the quantity is negative" → `Arb.negativeInt()`). `checkAll` arguments shrink on failure; `bind()` values don't. The exception is a small, fixed set of inputs in a Robolectric test: use `@ParameterizedTest` (see *Robolectric tests*).
3. **Incidental**: the test needs some value, but the claim isn't about it. With kotest-property, draw it with `Arb.x().bind()`, or leave it to a `sut()` default. Keep its generator inside the case the test assumes: if an incidental `maxFoos` can be 0, a test that assumes room fails with no bug in the subject. An incidental input never justifies a `checkAll` by itself. When no input is under test, use `checkExample` (below).
4. **Without kotest-property**: write each value out at the point of use (`subject.addFoo(Foo(id = "foo-1"))`). Never hide it in a shared constant such as a spec-level `val SAMPLE_FOO`.

**Example tests with kotest-property run in `checkExample { … }`**, a helper in the project's shared test fixtures that runs its body once as a property test (definition in [property-testing.md](property-testing.md)). Incidental values drawn with `bind()` inside it work as in any `checkAll`: seeded, listed with the seed on failure, and replayed from a saved failing seed. Each run draws new values, so a test that secretly depends on an "incidental" value eventually fails, and that failure is a real bug you can reproduce from the seed. Use `checkExample` only when every input is constrained by the `context` path or incidental; if any input is under test, write a `checkAll`. In an existing project whose example tests write values out, follow that convention and don't add the helper unless asked.

```kotlin
// Wrong: message never reaches the subject, so all 1000 iterations run the same test,
// while the input the claim is about (the quantity) is pinned.
checkAll<String> { message ->
    val exception = IllegalArgumentException(message)
    shouldThrow<IllegalArgumentException> { sut().reserve(quantity = -1) }
}

// Also wrong: the claim covers every negative quantity, but checkExample tries one per run.
checkExample { shouldThrow<IllegalArgumentException> { sut().reserve(Arb.negativeInt().bind()) } }

// Right: under context("when the quantity is negative"), the quantity is under test.
checkAll(Arb.negativeInt()) { quantity ->
    shouldThrow<IllegalArgumentException> { sut().reserve(quantity) }
}
```

Build the subject with a `sut()` factory whose defaults follow the same rule:
- **Collaborators** default to a fresh, neutral double, typically a fake in its empty state (`FakeFooStore()`). Never pre-stage data or behavior that satisfies a precondition; a test that needs a particular state configures a local fake and passes it in.
- **Values** never default to a pinned constant. With kotest-property, each value parameter defaults to a `bind()` from a generator covering every valid value. Without it, value parameters have no default, so each test's choice is visible at the call site.

**One factory per spec.** With kotest-property, every test body runs in a property context (`checkAll` or `checkExample`), so the factory is `PropertyContext.sut()`. Calling it outside one fails to compile, which tells you the test is missing its wrapper. Without kotest-property, it's a plain `sut()`. If building the subject takes more than the constructor call (a `start()`, a registered listener, collaborators wired together), do that in the factory.

A spec needs both factories only when an existing project's example tests write values out. Then give both the same parameters and collaborator defaults, and have each call the subject's constructor (or a shared private builder not named `sut`) directly. **Never have one `sut` call the other**: the call can resolve to the calling factory itself, and the test dies with a `StackOverflowError`.

**Use property tests when the claim is about a kind of input, not one example**: invariants, round-trips (`decode(encode(x)) == x`), idempotence, agreement with a simpler reference implementation, size or order relationships between input and output. With kotest-property, write these with `checkAll`/`forAll`. Keep example tests (`checkExample` with kotest-property) for specific named cases (a known bug, a documented boundary) and for tests with no input under test. Name only the outcome in `it`; a narrowed input domain is its own `context` with a matching generator.

```kotlin
// Subject's public API (implementation omitted).
class FooRepository(private val maxFoos: Int, private val backingStore: FooStore) {
    init { require(maxFoos >= 1) }
    val foosFlow: Flow<Collection<Foo>> // emits the current foos, then each change
    suspend fun addFoo(foo: Foo) // throws IllegalStateException when maxFoos foos are stored
}

class FooRepositoryTest : DescribeSpec({
    // The only factory: values default to bind() over every valid value (maxFoos >= 1);
    // collaborators default to an empty fake.
    fun PropertyContext.sut(maxFoos: Int = Arb.int(1..100).bind(), backingStore: FooStore = FakeFooStore()) =
        FooRepository(maxFoos, backingStore)

    describe("observing the foos by flow") { // not describe("foosFlow")
        context("when no foos have been added") {
            it("emits an empty collection") {
                checkExample { // no input is under test: one run; maxFoos is incidental
                    sut().foosFlow.test { awaitItem().shouldBeEmpty() }
                }
            }
        }
    }

    describe("adding foos") { // not describe("addFoo")
        context("when no foos have been added") {
            it("emits a collection of only that foo") {
                checkAll(Arb.foo()) { foo -> // under test: the claim is about any foo
                    val subject = sut() // maxFoos is incidental: a PropertyContext.sut() default
                    subject.addFoo(foo)
                    subject.foosFlow.test { awaitItem() shouldContainExactly listOf(foo) }
                }
            }
        }
        context("when the repository is full") {
            it("rejects the foo") {
                checkAll(Arb.int(1..20)) { maxFoos -> // under test: any capacity, including the edge case 1
                    val subject = sut(maxFoos = maxFoos)
                    repeat(maxFoos) { subject.addFoo(Arb.foo().bind()) } // incidental: any foos fill it
                    shouldThrow<IllegalStateException> { subject.addFoo(Arb.foo().bind()) }
                }
            }
        }
    }
})
```

## Robolectric tests

Use Robolectric only for a unit test that needs real Android framework behavior (e.g. `Context`, resources, `Looper`) that can't be faked behind an interface. Every other unit test stays a `DescribeSpec` on the plain JVM.

A Robolectric test can't be a Kotest spec: Kotest runs specs on its own engine, outside Robolectric's sandbox. Write it as a JUnit Jupiter class with `@ExtendWith(RobolectricExtension::class)`.

**Never put `@ExtendWith(RobolectricExtension::class)` on a Kotest spec.** Kotest ignores it without a warning, so the spec runs without Robolectric: `Build.VERSION.SDK_INT` is 0 and `RuntimeEnvironment.getApplication()` returns null.

`RobolectricExtension` needs Robolectric 4.19-beta-1 or later. If an existing project's Robolectric tests all use JUnit 4, match them instead, and don't upgrade Robolectric or add dependencies unless asked.

The *Spec structure* rules apply unchanged:

| `DescribeSpec` | JUnit Jupiter |
|---|---|
| `describe`, `context` | `@Nested` `inner class` with the description in `@DisplayName` |
| `it` | `@Test` function with a backtick name that states only the outcome |

```kotlin
@ExtendWith(RobolectricExtension::class)
class DistanceLabelFormatterTest {

    @Nested
    @DisplayName("formatting a distance") // describe
    inner class FormattingADistance {

        @Nested
        @DisplayName("when the distance is zero") // context
        inner class WhenDistanceIsZero {

            @Test
            fun `returns the label for no distance`() { // it
                sut().format(meters = 0.0) shouldBe "Here"
            }
        }

        @Nested
        @DisplayName("when the distance isn't a finite number")
        inner class WhenDistanceIsNotFinite {

            @ParameterizedTest // the same claim about a small, fixed set of inputs
            @ValueSource(doubles = [Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY])
            fun `rejects the distance`(meters: Double) {
                shouldThrow<IllegalArgumentException> { sut().format(meters) }
            }
        }
    }

    private fun sut() = DistanceLabelFormatter(RuntimeEnvironment.getApplication())
}
```

- **`@Config`** goes on the top-level class or the test method, never on a `@Nested` class: Robolectric 4.19-beta-1 ignores it there without a warning, so the test runs on the wrong SDK. When a `context` fixes the SDK, put `@Config` on each of its test methods.
- **`@ParameterizedTest`**: use it when a test makes the same claim about a small, fixed set of inputs (e.g. the non-finite `Double`s, or an enum's entries), instead of a loop in one test. Each input is then a separate test, so one failure doesn't hide the others, and the failure names the input. `withClue` in a loop doesn't replace this: it adds the input only to Kotest assertion failures, not to others such as Turbine's `expectNoEvents()`.
- **`checkAll`** is still for inputs from a large or generated domain (e.g. any negative quantity, any valid coordinates). With kotest-property, call it in the `@Test` function, inside `runTest { … }`.

## Test doubles

Use the first option that keeps the test fast and deterministic: real implementation → fake (the default at I/O and nondeterminism boundaries) → stub (only to set up a `context`'s precondition) → mock or spy (a last resort, only when the call itself is the behavior) → dummy that fails if used. Details, fake-authoring rules, and mocking-library rules are in [test-doubles.md](test-doubles.md).

## Shared specs for interfaces

When an interface has more than one implementation (a fake counts), write its behavior once as a Kotest test factory and `include` it in each implementation's spec. If the implementations disagree, one of the specs fails. With TDD, write the factory first, against the interface, then make each implementation pass it.

```kotlin
// In the shared test-fixture location, next to the fake.
fun fooStoreSpec(create: () -> FooStore) = describeSpec {
    describe("loading foos") {
        it("returns a saved foo") {
            val store = create() // each test calls create(), never shares one instance
            …
        }
    }
}

class RoomFooStoreTest : DescribeSpec({
    include(fooStoreSpec { RoomFooStore(inMemoryDatabase()) })
    // Room-specific tests go here.
})

class FakeFooStoreTest : DescribeSpec({
    include(fooStoreSpec { FakeFooStore() })
})
```

- Put only behavior every implementation must share in the factory. Implementation-specific tests go in that implementation's own spec.
- If an implementation holds resources (e.g. a database connection), release them per test in that implementation's spec: keep track of what its `create` lambda opens and close it in `afterTest`.
- If an implementation can't run in a unit test (e.g. it needs a real server), include the factory only where it can run, and cover that implementation with an integration test.

## Assertions and Flows

- Use Kotest assertions, unless the project standardizes on another assertion library. Write custom Kotest matchers (with extension functions) when they improve readability and reuse.
- Test Flows with Turbine if the project has it or is new; otherwise use the project's existing approach.
