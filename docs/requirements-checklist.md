# Requirement Gap Analysis and Compliance Checklist

**Project:** Online Shop (AUT Software Design)
**Sources of truth:** `Software-Design-Phase2-Project-AUT.pdf` (course assignment) and the requested
Phase 1 Part 2 domain-model deliverables.
**Inspection date:** 2026-12-05
**Baseline commit:** `4e5733d` (branch `feature/solid-refactoring`)

Status legend: **Done**, **Partial**, **Pending**, **N/A**.

---

## 1. Repository status before this implementation round

| Item | State |
| :--- | :--- |
| Source code | Complete Java 17 console application in `model`, `service`, `repository`, `security`, `cli` |
| Tests | 6 JUnit 5 tests; last recorded run 6/6 passing |
| Diagrams | 5 required PlantUML diagrams + sequence bonus, with PNG/SVG exports (presentation SVG missing) |
| Documentation | README, design document, SOLID report; `docs/git-workflow.md` missing; team fields placeholders |
| Build | Maven project configured; JDK/Maven not installed in the current environment at inspection time |
| Git | Local repo; `main`, `develop`, `feature/solid-refactoring` all at `4e5733d`; remote `origin` on GitHub |
| Uncommitted work | Only the two course reference PDFs added by the user (`docs/clean-code.pdf`, `docs/java-code-conventions.pdf`) |

---

## 2. Course PDF requirements

| ID | Requirement | Status | Evidence / required work | Priority |
| :--- | :--- | :--- | :--- | :--- |
| R-01 | Class diagram based on the final code | **Done** | Overview views plus four complete member views (`class-diagram-domain-full`, `-services-full`, `-infrastructure-full`, `-presentation-full`) generated from compiled bytecode; all methods/accessors included | — |
| R-02 | Object diagram | **Done** | `docs/diagrams/object-diagram.puml` | — |
| R-03 | Activity diagram | **Done** | `docs/diagrams/activity-diagram.puml` with swimlanes/decisions | — |
| R-04 | Component diagram | **Done** | `docs/diagrams/component-diagram.puml` | — |
| R-05 | Deployment diagram | **Done** | `docs/diagrams/deployment-diagram.puml`; no invented nodes | — |
| R-06 | All diagrams consistent with code and each other | **Done** | Cross-checked against source during this audit | — |
| R-07 | Review and refactor according to SOLID | **Done** | `docs/solid-refactoring-report.md`; architecture review in this audit | — |
| R-08 | Git repository with initial `init` commit containing Phase 1 code | **Done** | First commit `init: import phase 1 online shop project` | — |
| R-09 | `README.md` with introduction, team, structure, run instructions | **Done** | Structure, run/test instructions and team name/GitHub present; student ID placeholder remains | — |
| R-10 | `.gitignore` appropriate to the project | **Done** | Ignores `target/`, IDE files, OS files, logs | — |
| R-11 | `main` and `develop` branches | **Done** | Both branches exist and track `origin` | — |
| R-12 | Personal branch for each member | **Done** | `member-1` pushed; solo submission, no second member |
| R-13 | Feature branch created from the personal branch | **Done** | `feature/domain-model-and-qa`, merged via PR #1 |
| R-14 | Pull Requests and cross-review visible on GitHub | **Done (solo)** | PR #1 feature → member-1, PR #2 member-1 → develop, PR #3 develop → main; cross-review N/A for a solo team |
| R-15 | Commit policy (`<type>: <summary>`, imperative, ≤72 chars, small commits) | **Done** | History follows the policy; new commits will too | — |
| R-16 | Bonus sequence diagram | **Done** | `docs/diagrams/sequence-diagram.puml` | — |
| R-17 | Final design PDF with system intro, all diagrams, SOLID summary | **Done** | `docs/design-document.pdf` (17 pages, A4) with overview and complete-member Appendix A | — |
| R-18 | GitHub repository contains code, diagram sources, docs, README, branches, meaningful history/PRs | **Done** | Code/docs/branches present; PR #1–#3 merged |
| R-19 | First page of the document lists both members, student IDs, repo link, task division | **Partial** | Name, GitHub, repo link and solo task division present; student ID must be filled by the owner | High |
| R-20 | Final version on `main` before deadline | **Done** | PR #3 merged `develop` into `main`; `main` is the final verified branch | — |

---

## 3. Phase 1 Part 2 domain-model requirements

| ID | Requirement | Status | Evidence / required work | Priority |
| :--- | :--- | :--- | :--- | :--- |
| M-01 | Identify all domain concepts | **Done** | `docs/domain-model/domain-model.md` §2–3 | — |
| M-02 | Identify all entities | **Done** | §4 and inventory table | — |
| M-03 | Identify all value objects | **Done** | §5 and inventory table | — |
| M-04 | Define relationships, types, directions, multiplicities | **Done** | §7 and class-diagram relationships | — |
| M-05 | Extract activities from domain stories | **Done** | `traceability.md` §2 (`DS-01`…`DS-11`, reconstructed and marked) | — |
| M-06 | Extract actions from user stories | **Done** | `traceability.md` §3 (`US-01`…`US-36`) | — |
| M-07 | Map activities/actions to methods | **Done** | `traceability.md` §3–4; every row names the method | — |
| M-08 | Define all attributes and data types | **Done** | `domain-model.md` class tables | — |
| M-09 | Define all methods with parameters and return types | **Done** | Fully specified in `domain-model.md` §4–6; complete member diagrams include constructors/accessors | — |
| M-10 | Document internal behaviour and business rules | **Done** | `domain-model.md` §8–10; `BR-01`…`BR-36` | — |
| M-11 | Complete UML class diagram with attributes **and** methods | **Done** | Four complete member views generated with `javap -p`; overview diagrams retained for readability | — |
| M-12 | Architecture contains Model / Service / CLI / Main explicitly | **Done** | Packages `model`, `service`, `cli`, `Main` + `ShopApplication` | — |
| M-13 | Model must not depend on other layers | **Done** | Model imports only `java.*`; verified by inspection | — |
| M-14 | In-memory storage with Java collections, no separate storage layer invented | **Done** | Six in-memory repositories exist as DIP ports; no database/JDBC | — |
| M-15 | Maven and standard Java project structure | **Done** | `pom.xml`, `src/main/java`, `src/test/java` | — |
| M-16 | Clean code / SOLID / encapsulation / meaningful names | **Done** | SOLID report; conventions checked in audit | — |
| M-17 | No overengineering | **Done** | Documented deliberate non-refactorings; no unused frameworks | — |

---

## 4. Quality-assurance requirements

| ID | Requirement | Status | Evidence / required work | Priority |
| :--- | :--- | :--- | :--- | :--- |
| Q-01 | Maven compilation succeeds | **Done** | `mvn clean test` compiled 65 production + 4 test sources; BUILD SUCCESS |
| Q-02 | All existing tests pass | **Done** | 36/36 tests, 0 failures/errors |
| Q-03 | Tests for important new functionality | **Done** | Added `DomainModelTest`, `ServiceBusinessRulesTest`, `CliWorkflowTest` |
| Q-04 | Tests for business rules | **Done** | BR coverage in the new test suites |
| Q-05 | Service-method tests | **Done** | `ServiceBusinessRulesTest` |
| Q-06 | Relationship/object-behaviour tests | **Done** | `DomainModelTest` (aggregates, value objects, state transitions) |
| Q-07 | CLI workflow tests | **Done** | `CliWorkflowTest` with scripted input/output |
| Q-08 | Error handling and invalid-input tests | **Done** | Blank/invalid values, stock overflow, unauthorized access, invalid number |
| Q-09 | No regression in Part 1 behaviour | **Done** | Original `OnlineShopTest` 6/6 still passes |
| Q-10 | Application starts and runs | **Done** | Packaged JAR seeded data, listed products and exited cleanly on `0` |

---

## 5. Inconsistencies found and resolutions

| # | Inconsistency | Resolution |
| :-: | :--- | :--- |
| 1 | `docs/git-workflow.md` was linked from README but absent | Created `docs/git-workflow.md` |
| 2 | README links `class-diagram-presentation.svg`; file absent | Export the missing SVG and verify all links |
| 3 | Class diagrams omit accessors while the brief says all methods | Added four complete member views generated from compiled bytecode; overview diagrams remain readable |
| 4 | Design document had team placeholders and “pending” Git claims | Updated with the real solo member, PR #1–#3 status and final `main`; student ID remains for the owner |
| 5 | No final PDF | Generate from Markdown with all diagrams |
| 6 | `PaymentService` deducted stock item-by-item before validation; a mid-loop failure could leave partial stock changes (also documented in the old design doc) | Pre-validate all order items before any deduction; added regression test |
| 7 | Several domain constructors accepted null/blank ids and produced `NullPointerException` instead of a domain error | Added explicit validation in `Product`, `Cart`, `Order`, `Payment`, `Review`, `OrderItem` |
| 8 | `Product.addReview(null)` silently ignored invalid input | Now rejects null/invalid reviews explicitly |
| 9 | CLI numeric parsing surfaced raw `NumberFormatException` | `ConsoleIO` now throws a friendly `IllegalArgumentException` |
| 10 | `Order.markAsPaid` could transition a cancelled order if cancellation is added later | Added an explicit cancelled-state guard |
| 11 | `ShopApplication` could not inject an output stream for CLI tests | Added a backward-compatible `createConsoleApp(Scanner, PrintStream)` overload |
| 12 | Design document claimed Maven 3.9.9 and older run data | Replaced with the actual executed versions/results |

---

## 6. Final compliance checklist (to be completed after verification)

| Check | Result |
| :--- | :--- |
| All required layers exist | ✅ `model`, `service`, `cli`, `Main`/`ShopApplication` |
| Entities and value objects identified | ✅ `domain-model.md` §3–5 |
| Relationships and multiplicities documented | ✅ `domain-model.md` §7 |
| Methods and attributes fully specified | ✅ `domain-model.md` §4–6; UML diagrams regenerated |
| In-memory storage implemented | ✅ six repositories, no database |
| Maven build succeeds | ✅ `mvn clean test` / `mvn package` BUILD SUCCESS |
| All tests pass | ✅ 36/36, 0 failures/errors |
| CLI starts and runs | ✅ packaged JAR seeded data, listed products, exited on `0` |
| Part 1 functionality preserved | ✅ original `OnlineShopTest` 6/6 |
| Documentation complete | ✅ README, domain model, traceability, SOLID report, design document, requirements checklist, Git workflow |
| Final PDF generated | ✅ `docs/design-document.pdf` (17 pages) |
| Git branch/PR workflow | ✅ `member-1` + feature + PR #1–#3; final on `main` |
