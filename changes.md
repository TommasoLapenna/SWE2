# Changes

# Session 2026-12-17 — Main / DB / DAO check, restore from view, checkout

Verification: `src/main` compiles with Java 25 (+ `sqlite-jdbc` on the classpath) and `main.Main`
runs to the end (final build: 442 W, 2096.0 €, no violations, checkout succeeds). The JDBC DAOs
and the database initializer were exercised on a throw-away SQLite file through the existing
JUnit classes (163/163 passing, run without Maven because `mvn` is not installed); no existing
`.db` file was touched.

## A. Compilation errors after the "single attribute instead of Set" refactoring
Commit `c58bd19` changed `Cpu`, `Case`, `Cooler`, `Motherboard` from `Set<...>` fields to single
values, but the callers were not updated, so `src/main` did not compile.

| File | Before | After |
|---|---|---|
| `Main.java` (catalogue) | `new Cpu(..., Set.of(MemoryGen.DDR5), ...)` | `new Cpu(..., MemoryGen.DDR5, ...)` |
| `Main.java` | `new Motherboard(..., Chipset.B850.name(), ...)` | `new Motherboard(..., Chipset.B850, ...)` (the field is now the enum) |
| `Main.java` | `new Case(..., Set.of(FormFactor.MINI_ITX), Set.of(SFX, SFX_L), ..., Set.of(240, 280))` | `new Case(..., FormFactor.MINI_ITX, PsuFormFactor.SFX_L, ..., 280)` — the value is now the **largest** supported size |
| `Main.java` | `new Cooler(..., Set.of(Socket.AM5, Socket.LGA1700), ...)` | `new Cooler(..., Socket.AM5, ...)` |
| `Main.java` | `import java.util.Set;` | removed (unused) |

## B. `Specs`: rules rewritten for the new single-valued attributes
`src/main/domain/rule/specification/Specs.java` — the predicates still called `.contains(...)`
on fields that are no longer collections:

- `cpuSupportsBoardMemoryGenSpecification`, `ramMatchesCpuGenSpecification`,
  `coolerSocketSupportSpecification`: `set.contains(x)` → `value == x` (enum equality).
- `formFactorMatchSpecification`: `supportedForms().contains(board)` →
  `maxFormFactor().compareTo(board) >= 0`. The enum order is `MINI_ITX < MICRO_ATX < ATX < E_ATX`,
  so an ATX case also accepts mATX/ITX boards (same behaviour as before with the sets).
- `psuFormFactorFitsCaseSpecification`: same idea with `maxSupportedPsuForms()` (`SFX < SFX_L < ATX`).
- `radiatorFitsCaseSpecification`: `supportedRadiatorsMm().contains(r)` →
  `maxSupportedRadiatorsMm() != null && maxSupportedRadiatorsMm() >= r` (the field is a nullable
  `Integer`: a case without radiator support no longer throws a `NullPointerException`).
- `psuEfficiencyAdequateSpecification`: `efficencyRating()` → `efficiencyRating()` (renamed accessor).

## C. Database and DAOs
- **`db/seed_lookups.sql` restored.** It was deleted in commit `7dfa9ef`, but
  `DatabaseInitializer` still runs `/db/schema.sql` **and** `/db/seed_lookups.sql`, so creating
  the database failed with "Script non trovato". The file inserts the values of the lookup tables
  (`component_type`, `socket`, `memory_gen`, `form_factor`, ...), aligned with the Java enums.
- **`CoolerDao.insertChild`**: the `INSERT` had 6 `?` but listed only 5 columns (`socket` was
  missing) and the parameters were shifted (index 4 was set twice, 6 never). Now the column list
  contains `socket` and the indexes are `5` (height) / `6` (radiator). Before, every cooler insert failed.
- **`ComponentDao`** (base class of all component DAOs):
  - `insert`, `findById`, `findAll`, `delete` now go through `DatabaseConnection.write/read`,
    so every write is a transaction with rollback (the parent row in `component` and the child
    row are inserted together or not at all), and `SQLException` is wrapped in `PersistenceException`
    instead of being thrown at every caller.
  - `insert` returns the saved entity (re-read from the database, with its generated id) instead of a bare `int`.
  - new `update(T)`: updates `component` (brand, model, price) and rewrites the child row, in one transaction.
  - `findAll` returns an unmodifiable list; the constructor rejects a `null` connection.
- **`BuildDao`**: commit `7dfa9ef` replaced the 9 bridge tables (`build_cpu`, `build_gpu`, ...)
  with one table `build_component(id_build, id_component, quantity)`, but `BuildDao` still wrote
  to the old tables, so saving a build failed. Now:
  - `save/update` group the components by id (same part twice → `quantity = 2`) and write them into `build_component`;
  - `update` deletes the old `build_component` rows of the build before re-inserting them;
  - `findById` reads `build_component JOIN component` and maps `component.component_type`
    (`MEMORY`, `PC_CASE`, `COOLER`, ...) back to `ComponentType` (`RAM`, `CASE`, `COOLING`, ...);
  - deleting a build still removes its rows by `ON DELETE CASCADE`, the components stay in the catalogue.

## D. `PcBuilder.restoreFromView(BuildView)` (new)
`src/main/domain/model/PcBuilder.java` — the counterpart of `view()`: it loads name and
components of any `BuildView` into the builder.
- It validates everything **before** touching the builder (null view/list/component, component
  stored under the wrong type → exception, the builder is left unchanged).
- It builds new `ArrayList`s for every `ComponentType` (so `getComponents` never returns `null`)
  and copies the components: the builder never shares lists with the view. This also works when
  the view is the builder's own `view()`, because the copy is made before the state is replaced.
- Duplicates are kept (two identical RAM kits stay two).
- It sends **one** `RESTORED` event, so `CompatibilityChecker` re-evaluates all rules once.

## E. Checkout (new), based only on `BuildView`
- `src/main/application/Checkout.java` — it now depends on a `BuildView` instead of `PcBuilder`,
  so it cannot modify the build. `checkout(List<Violation>)`:
  - throws `IllegalStateException` if any violation has severity `ERROR`;
  - otherwise freezes the (live) view into an `Order`, keeping the `WARNING`s that were accepted.
- `src/main/application/Order.java` (new) — immutable `record` that **implements `BuildView`**:
  name, deep-copied component map (all types present, unmodifiable lists), accepted warnings,
  `placedAt` timestamp; totals are computed from the frozen components. Being a `BuildView` it can be:
  printed with `BuildPrinter.render(order)`, saved with `BuildStore.save(order)`, or loaded back
  into a builder with `PcBuilder.restoreFromView(order)` — no conversion code needed.
- `src/main/application/PcBuildSession.java` — the commented-out `checkout` field is now active
  (`new Checkout(build.view())`), and the new `Optional<Order> checkout()` returns
  `Optional.empty()` when `canCheckout()` is false.
- `src/main/Main.java` — new step 13: checks out, prints the order, then removes the monitor from
  the session to show that the order does not change (order: 1 peripheral, session: 0).

## F. Tests
Test sources were only aligned to the new constructors / schema (`Set.of(...)` → single values,
22 tables instead of 33, `build_component`, new `ComponentDao` return types) and `PcBuilderTest`
got tests for `restoreFromView`. They are still to be reviewed by you, as you said.

## G. Still open (not changed)
- `PcBuildSession.canCheckout()` still prints `v.message()` (the raw template with `{CPU}`) and,
  because `noneMatch` stops at the first `ERROR`, it can skip warnings. The fix described in
  change 2 below is **not** in the current code (it seems to have been lost); `getMessage()` should be used.
- The "main.main.build" text (change 1 below) is back in `Main.java` (steps 1 and final),
  `BuildView.java` and `PcBuilder.java` comments.
- `restoreMemento` restores components but not the name (fine for undo/redo, as the name never changes in a session).

---

# Session 2026-11-16 — code/essay review

Every change made during the code/essay review (2026-11-16).
Verification: `src/main` compiles with Java 25 and `Main` runs. Its output is identical to
before except for the two step titles fixed in change 1. `essay/main.tex` compiles with pdflatex
(built in a temp dir, `essay/main.pdf` was **not** regenerated).

---

## Code

### 1. Leftover text from a broken find/replace: `main.main.build` → `build`
At some point the word `build` was replaced with `main.main.build` everywhere, including in
plain text. Restored to `build` in:

| File | Line | Before | After |
|---|---|---|---|
| `src/main/application/DefaultRules.java` | 296 | `"... low efficiency rating for a main.main.build of this wattage"` | `"... low efficiency rating for a build of this wattage"` *(user-visible message of rule 40 PSU-EFFICIENCY-LOW-FOR-LOAD)* |
| `src/main/Main.java` | 34 | `step("1. Empty main.main.build: ...")` | `step("1. Empty build: ...")` |
| `src/main/Main.java` | 102 | `step("Final main.main.build")` | `step("Final build")` |
| `src/main/application/PcBuildSession.java` | 21 | `// checkout = new Checkout(main.main.build);` | `// checkout = new Checkout(build);` |
| `src/main/domain/model/BuildView.java` | 10 | `//... read only version of the main.main.build` | `//... read only version of the build` |
| `src/main/domain/model/PcBuilder.java` | 40 | `// Return a read-only view of the pc main.main.build` | `// Return a read-only view of the pc build` |

### 2. `PcBuildSession.canCheckout()`: printed raw templates and skipped warnings
`src/main/application/PcBuildSession.java`

Before:
```java
public boolean canCheckout() {
   return getViolations().stream()
           .peek(v -> { if (v.severity() == Severity.WARNING) System.out.println(v.message());})
           .noneMatch(v -> v.severity() == Severity.ERROR);
}
```
After:
```java
public boolean canCheckout() {
    List<Violation> violations = getViolations();
    // Print every warning first (with placeholders resolved), then decide: a short-circuiting
    // stream with peek() would stop printing at the first ERROR
    for (Violation v : violations)
        if (v.severity() == Severity.WARNING)
            System.out.println(v.getMessage());
    return violations.stream().noneMatch(v -> v.severity() == Severity.ERROR);
}
```
Bugs fixed:
- `v.message()` is the template, so the user saw `CPU {CPU} ships without a cooler...`.
  `v.getMessage()` resolves the placeholders (`CPU AMD Ryzen 7 7700X ships without...`).
- `noneMatch` short-circuits: once it hit the first ERROR it stopped, so `peek` never printed
  the warnings after it.

The return value is unchanged.

### 3. `Cooler.powerDrawWatts()` ignored the record's own field
`src/main/domain/model/component/Cooler.java`: removed
```java
@Override
public int powerDrawWatts() { return 5; }
```
`Cooler` declares `int powerDrawWatts` as a record component, but the override always returned
`5`, so the constructor argument was silently thrown away. Now the generated accessor returns
the value passed in (same pattern as `Case` and `Peripherals`). `Main` passes `5`, so the
output is unchanged.
→ The class diagram `Model.component.png` still says `+ powerDrawWatts(): int = 5` for
`Cooler`. That line should be removed when you re-export the diagram.

### 4. `Specs`: specification constants made `final`
`src/main/domain/rule/specification/Specs.java`: all 30
`public static BuildSpecification xxxSpecification = ...` → `public static final BuildSpecification xxxSpecification = ...`.
They were public mutable globals: any class could reassign e.g. `Specs.socketMatchSpecification`
after `DefaultRules` had captured it. Nothing reassigned them, so behaviour is unchanged.

### 5. `MemoryTest`: mixed JUnit 4 and JUnit 5
`test/component`
- `import org.junit.Assert;` → `import org.junit.jupiter.api.Assertions;`
- `Assert.assertEquals(16, ...)` → `Assertions.assertEquals(16, ...)`

The test used JUnit 5 `@Test`/`@BeforeEach` with JUnit 4 `Assert`. Now it is JUnit 5 only, which
matches `PcBuilderTest` and the essay ("JUnit 5"). *Not run here: the JUnit 5 jars are not in
the local `~/.m2`.*

---

## Essay (`essay/main.tex`)

Only statements that contradicted the code were changed. TODOs and missing sections were not touched.

### 6. UC2 — Aggiungi componente
- Basic flow, steps 3–4 swapped to match the code (`history.save()` runs **before**
  `build.addComponent(c)`):
  - before: `3. Il sistema aggiunge il componente tramite PcBuildSession.add(). 4. Il sistema salva uno snapshot ...`
  - after: `3. Tramite PcBuildSession.add() il sistema salva uno snapshot dello stato attuale nella SnapshotHistory «include UC-Snapshot». 4. Il sistema aggiunge il componente alla build.`
- Alternative flow 3a replaced. It said the add is refused when the maximum cardinality is
  reached, but the code always adds and flags it (the essay itself says so in §Model):
  - before: `3a. La cardinalità massima per quel tipo è già raggiunta: il sistema mostra un errore e non aggiunge il componente.`
  - after: `4a. La cardinalità massima per quel tipo è già raggiunta (es. una seconda CPU): il componente viene comunque aggiunto, ma la verifica segnala una violazione di gravità ERROR (es. TOO-MANY-CPUS) che impedisce il checkout finché persiste.`

### 7. UC3 — Rimuovi componente
- Basic flow, steps 3–4 swapped (same reason as UC2):
  - after: `3. Tramite PcBuildSession.remove() il sistema salva uno snapshot dello stato attuale «include UC-Snapshot». 4. Il sistema rimuove il componente dalla build.`
- Alternative flow 3a:
  - before: `Il componente non è presente nella build: il sistema mostra un errore.`
  - after: `Il componente non è presente nella build: remove() restituisce false, nessuno snapshot viene salvato e la build resta invariata.` (this is what the code does)

### 8. §Domain intro
- before: `... nei corrispettivi pacchetti .\textit{model} e \textit{rule}`
- after: `... nei corrispettivi pacchetti \textit{model} e \textit{rule}; il pacchetto \textit{event} contiene gli eventi di notifica (BuildEvent) scambiati tra i due.`
  (removed the stray `.`; the domain has three sub-packages, as the domain package diagram shows)

### 9. §Model — record list
Added the missing `\item \texttt{Cooler}`. There are 9 records (see `permits` in the listing
right above); the list had 8.

### 10. §Model — PcBuilder inner classes
- `contiene al suo interno due classi astratte` → `contiene al suo interno due classi interne private`
  (`ReadOnlyView` and `BuildSnapshot` are private concrete inner classes, not abstract)
- `\texttt{ReadonlyView}` → `\texttt{ReadOnlyView}` (actual class name)

### 11. §Specification — point 2
`\texttt{InvolvedComponents}` → `\texttt{involvedComponents()}` (actual method name)

### 12. §Creazione — "uniche non astratte"
- before: `... sono le \textbf{uniche non astratte}, quindi si possono creare istanze di specifiche \textbf{solo} secondo queste due tipologie e caratteristiche.`
- after: `... sono le \textbf{uniche sottoclassi concrete di} BuildSpecification, quindi si possono creare istanze di specifiche sulla build \textbf{solo} secondo queste due tipologie e caratteristiche (le classi concrete del pacchetto pattern.specification, come AndSpecification, vengono usate solo internamente dagli operatori logici).`
  (`AndSpecification`, `OrSpecification`, … are also non-abstract, so the old sentence was false)

### 13. §Creazione — factory method names
- before: `i metodi<z\textit{factory} \texttt{atMost}, \texttt{atLeast}, e \texttt{excacltyOne} (oltre a \texttt{multipleExcactlyOne} ...`
- after: `i metodi \textit{factory} \texttt{atMost}, \texttt{atLeast} e \texttt{exactly} (oltre a \texttt{mutipleExcatclyOne} ...`
  (the methods are called `exactly` and `mutipleExcatclyOne`, as in the listing right below; also removed the `<z` typo)

### 14. §Creazione — Specs listing
`public static BuildSpecification socketMatchSpecification` and `... gpuLengthFitsCaseSpecification`
→ `public static final BuildSpecification ...` (matches change 4)

### 15. §Logica — table "Esempi di regole ed eccezioni" (MISSING-COOLER example)
- id `13` → `12` (MISSING-COOLER is rule 12; 13 is MISSING-DISPLAY-OUTPUT)
- `Severity.ERROR` → `Severity.WARNING` (actual severity)
- added the missing `)`: `.or(Specs.atLeast(ComponentType.COOLING, 1),` → `.or(Specs.atLeast(ComponentType.COOLING, 1)),`

### 16. §Composizione con Guardie — rewritten rules listing (MISSING-COOLER)
- `Specs.excatcly(ComponentType.CPU, 1)` → `Specs.mutipleExcatclyOne(ComponentType.CPU)` (no
  `excatcly` method exists; this is what `DefaultRules` uses)
- `CPU {CPU} ships without...` → `"CPU {CPU} ships without..."` (missing opening quote)

### 17. §Observer
- `\texttt{RestoreMemento()}` → `\texttt{restoreMemento()}`
- `\texttt{InvertedIndexMap} di \texttt{BuildRegistry}` → `... di \texttt{RulesRegistry}` (no `BuildRegistry` class exists)
- call-flow `verbatim`: added the first step `-> history.save();  // 0. snapshot (Memento)`
  before `PcBuilder.addComponent(c)` (`PcBuildSession.add` saves first)

### 18. §Memento
`PcBuilder.BuildSnaphot` → `PcBuilder.BuildSnapshot`

### 19. §Strutture Dati
- `LinkedHasehdMap<>` → `LinkedHashMap<>`
- the `registry.lookup(...)` example was replaced. It used `ComponentType.COOLER` (which does
  not exist, the enum value is `COOLING`), passed two keys while the code always passes one, and
  listed only 3 rules. New version: `registry.lookup(Set.of(ComponentType.CPU))` with the
  **real** result (12 rules, taken from running the code against `DefaultRules`), plus one
  sentence: the 3 PSU power rules appear under every key because they depend on
  `EnumSet.allOf(ComponentType.class)`, so 12 rules are re-evaluated instead of 40.
