# Online Shop — Final Design Document

**Course:** Software Design — Phase 2
**Institution:** Amirkabir University of Technology (AUT)
**Project:** Online Shop console application
**Version:** 2.0 (Phase 2)
**Date:** December 2026
**Team:** _[Team Member 1]_ · _[Team Member 2]_

---

## Table of contents

1. [Introduction](#1-introduction)
2. [System description](#2-system-description)
3. [Class Diagram](#3-class-diagram)
4. [Object Diagram](#4-object-diagram)
5. [Activity Diagram](#5-activity-diagram)
6. [Component Diagram](#6-component-diagram)
7. [Deployment Diagram](#7-deployment-diagram)
8. [Sequence Diagram (bonus)](#8-sequence-diagram-bonus)
9. [SOLID violations identified](#9-solid-violations-identified)
10. [Refactoring changes](#10-refactoring-changes)
11. [Final architecture overview](#11-final-architecture-overview)
12. [Validation and quality assurance](#12-validation-and-quality-assurance)
13. [Requirement completion checklist](#13-requirement-completion-checklist)
14. [Rendering and PDF export](#14-rendering-and-pdf-export)

---

## 1. Introduction

This document describes the final design of the Online Shop application after Phase 2 of the
Software Design course. Phase 1 produced a working layered console application with an in-memory
store and a single CLI class. Phase 2 preserves the business behaviour, applies the SOLID principles
to the actual implementation, and documents the result with a consistent UML 2.x model.

The primary source of truth is the code in `src/main/java/org/example`. Every class, relationship
and interaction in the diagrams exists in that code. No server, database, container, message broker
or external payment provider is shown because the implementation contains none.

The project is an educational single-process application. Persistence is in memory; the process
starts with deterministic seed data and loses all state when it exits.

---

## 2. System description

### 2.1 Actors

| Actor | Capabilities |
| :--- | :--- |
| Guest | Register, log in, recover a password, browse products and categories |
| Customer | Everything a guest can do after login, plus profile/addresses, cart, checkout, payment, order history and verified reviews |
| Administrator | Product creation/editing/deactivation, inventory and stock adjustment, order monitoring by status |

### 2.2 Core business rules

1. A user must have an e-mail address or a phone number; both are unique.
2. Only active products appear in the customer catalog.
3. Cart quantity may not exceed current stock.
4. Checkout snapshots product name and unit price into `OrderItem`, so later product edits or
   deactivation do not change historical orders.
5. A payment is accepted only when the gateway approves and the confirmed amount equals the
   immutable order total.
6. A successful payment deducts stock and marks the order `PAID`; a failed payment keeps the order
   `PENDING_PAYMENT` and allows a new attempt.
7. A review is allowed only when the customer has a `PAID` order containing that product.
8. Ratings are 1–5; comments are non-blank and at most 500 characters.

### 2.3 Runtime constraints

- Java 17, single JVM, console input/output.
- No network calls; the payment gateway is a deterministic simulator.
- State is held by in-memory repositories and disappears on exit.
- Authorization is enforced in application services (`requireLoggedInUser`,
  `requireAdminUser`), not in the menus.

---

## 3. Class Diagram

The class model is presented in two consistent views so that notation and members remain readable:

- **Domain and application layers** — `docs/diagrams/class-diagram.puml`
- **Presentation layer** — `docs/diagrams/class-diagram-presentation.puml`

Together they include every production class, interface, enumeration and record.

### 3.1 Domain and application layers

![Class diagram — domain and application layers](diagrams/class-diagram.png)

*Editable source: `docs/diagrams/class-diagram.puml`.*

**Notation.** `-` private, `+` public. Constructors and trivial accessors are omitted for
readability; all fields and business methods are shown. Interfaces use the `<<interface>>`
stereotype, records `<<record>>`, enumerations `<<enumeration>>`, and utility classes
`<<utility>>`.

**Domain relationships and multiplicities.**

| Relationship | Multiplicity | Meaning |
| :--- | :--- | :--- |
| `User` ◆— `Address` | 1 → 0..* | A user owns zero or more addresses (composition) |
| `User` — `Cart` | 1 → 1 | One active cart per user, linked by `userId` |
| `Cart` ◆— `CartItem` | 1 → 0..* | A cart contains line items (composition) |
| `CartItem` → `Product` | * → 1 | Each line refers to one product |
| `Category` — `Product` | 1 → 0..* | A product belongs to one category |
| `Product` ◆— `Review` | 1 → 0..* | Reviews live inside the product aggregate |
| `User` → `Order` | 1 → 0..* | A customer places many orders |
| `Order` ◆— `OrderItem` | 1 → 1..* | An order contains at least one snapshot |
| `Order` → `Address` | * → 1 | An order ships to the address selected at checkout |
| `Order` — `Payment` | 1 → 0..* | Failed attempts plus at most one successful payment, linked by `orderId` |

**Design notes.**

- `ProductFilter` is an immutable value object that composes a `ProductSpecification`; the catalog
  service only evaluates the resulting predicate.
- `SortOption` owns its `Comparator<Product>`, so sorting is closed for modification.
- `PaymentAuthorization` is a record describing an immutable gateway result.
- `AuthService` implements `CurrentUserProvider`; other services depend on the narrow interface.
- All service-to-repository arrows point to interfaces, not to the `InMemory*` implementations.

### 3.2 Presentation layer

![Class diagram — presentation layer](diagrams/class-diagram-presentation.png)

*Editable source: `docs/diagrams/class-diagram-presentation.puml`.*

`ConsoleApp` owns the main loop and aggregates the eight focused menus. Each menu depends only on
the application services it uses. `ConsoleIO` isolates `Scanner`/`PrintStream`. The three formatter
classes own console text, keeping the domain model presentation-agnostic. `ShopApplication` is the
composition root; `Main` only seeds data and starts the CLI.

---

## 4. Object Diagram

![Object diagram](diagrams/object-diagram.png)

*Editable source: `docs/diagrams/object-diagram.puml`.*

The snapshot shows a realistic moment in the running system:

- Sara (`User`, customer) has a default home address and one active cart containing one ASUS
  laptop.
- Sara previously placed order `ORD-81F2C4` for one copy of *Clean Code*; the order item stores the
  historical name and unit price, not a live product reference.
- The order was paid successfully (`PAY-5D9E21`, `SUCCESS`, reference `REF-7A2F91C4`).
- Sara submitted a 5-star review for the purchased book.

All links correspond to real references or identifier fields in the class model:
`Cart.userId`, `Order.userId`, `Order.shippingAddress`, `Payment.orderId`, `OrderItem.productId`,
`Review.productId`, `Review.userId` and `Product.category`.

---

## 5. Activity Diagram

![Activity diagram — checkout, payment and review](diagrams/activity-diagram.png)

*Editable source: `docs/diagrams/activity-diagram.puml`.*

The diagram models the most important business workflow with four swimlanes: **Customer**,
**Shop System**, **Payment Gateway** and **Inventory**. It contains an initial node, a final node
for every terminating path, decisions for cart validity, gateway approval, amount match and
verified purchase, and the failure path that keeps the order pending for a retry.

The flow matches the implementation:

- `CheckoutService#validateCartForCheckout` → `placeOrder`.
- `PaymentService#processOrderPayment` → gateway → amount verification →
  `InventoryService#decreaseStockForPurchase` → `Payment#markSuccess` → `Order#markAsPaid`.
- `ReviewService#addReviewAndRating` → `OrderQueryService#hasUserPurchasedProduct`.

---

## 6. Component Diagram

![Component diagram](diagrams/component-diagram.png)

*Editable source: `docs/diagrams/component-diagram.puml`.*

| Component | Responsibility | Provided capability |
| :--- | :--- | :--- |
| Console Application | Navigation, input/output, formatting | — |
| Account & Profile | Registration, login, session, identifiers, addresses | `CurrentUserProvider` |
| Product Catalog | Read-side catalog, search, filter, sort | `ProductCatalog` |
| Product Administration | Product lifecycle | `ProductManagement` |
| Inventory | Stock view, adjustment, purchase deduction | `InventoryService` |
| Cart & Checkout | Cart use cases and order placement | — |
| Order Queries | Customer/admin order reads, purchase verification | `OrderQueryService` |
| Payment | Authorization, verification, stock trigger, status update | — |
| Reviews | Verified-purchase review creation and public listing | — |
| In-Memory Repositories | Storage per aggregate | repository ports |
| SHA-256 Hasher | Password hashing | `PasswordHasher` |
| Simulated Payment Gateway | Gateway adapter for the console | `PaymentGateway` |

Dependencies point inward to the domain model. Application services depend on repository ports and
narrow service interfaces, not on the in-memory classes. No database component exists.

---

## 7. Deployment Diagram

![Deployment diagram](diagrams/deployment-diagram.png)

*Editable source: `docs/diagrams/deployment-diagram.puml`.*

The application is packaged as `online-shop-1.0-SNAPSHOT.jar` and executed on a single
«device» workstation inside a Java SE 17 «execution environment». The customer or administrator
interacts through standard input and output. All components (CLI, services, domain, repositories,
hasher, gateway simulator) run in the same JVM; calls are in-process.

There is deliberately no application-server node, database node or external gateway node: the code
contains none of those deployment elements. All state lives in JVM heap memory.

---

## 8. Sequence Diagram (bonus)

![Sequence diagram — successful payment](diagrams/sequence-diagram.png)

*Editable source: `docs/diagrams/sequence-diagram.puml`.*

The scenario is a real, tested path:

1. `CheckoutMenu` asks `OrderQueryService` for the order.
2. `PaymentService#processOrderPayment(orderId, gateway)` verifies the session, reloads the order and
   creates a `PENDING` payment.
3. The `PaymentGateway` authorizes the amount and returns a `PaymentAuthorization`.
4. On decline, the payment is marked `FAILED` and the order stays pending.
5. On approval with a matching amount, `InventoryService` deducts stock for each `OrderItem`, then
   the payment is marked `SUCCESS` and the order `PAID`.
6. The menu prints the gateway reference.

The `alt` fragment captures the real declined/approved alternatives implemented in
`PaymentService#verifyGatewayCallback`.

---

## 9. SOLID violations identified

| ID | Principle | Violation | Affected elements |
| :--- | :--- | :--- | :--- |
| SRP-1 | SRP | 464-line CLI god class | `ShopCli` and all menu handlers |
| SRP-2 | SRP | Storage + hashing + uniqueness + session in one class | `AuthService` |
| SRP-3 | SRP | Catalog + admin + inventory in one class | `ProductService` |
| SRP-4 | SRP | Checkout + queries in one class | `OrderService` |
| SRP-5 | SRP | Services own persistence maps | five services |
| SRP-6 | SRP | Domain objects format console text | `Order`, `User` |
| OCP-1 | OCP | Sorting switch | `ProductService#sortProducts` |
| OCP-2 | OCP | Hard-coded filter chain | `ProductService#filterProducts` |
| OCP-3 | OCP | Payment hard-wired to a boolean simulation | `PaymentService` |
| LSP-1 | LSP | No inheritance existed; nothing to violate | — |
| ISP-1 | ISP | Fat service dependencies and 8-argument CLI constructor | `ShopCli`, `CartService`, `PaymentService` |
| ISP-2 | ISP | Every service depended on full `AuthService` | all application services |
| DIP-1 | DIP | High-level services depended on concrete classes and maps | all service constructors |
| DIP-2 | DIP | Hashing algorithm hidden in authentication | `AuthService#hashPassword` |
| DIP-3 | DIP | Payment policy tied to the simulator | `PaymentService` |
| DIP-4 | DIP | Persistence entangled with business logic | five services |

The full rationale, code evidence and result for each item are in
[`solid-refactoring-report.md`](solid-refactoring-report.md).

---

## 10. Refactoring changes

### 10.1 Single Responsibility Principle

- `ShopCli` → `ConsoleApp` + `ConsoleIO` + eight menus + three formatters.
- `AuthService` → `AuthService` + `UserRepository` + `PasswordHasher` +
  `UniqueIdentifierChecker`.
- `ProductService` → `ProductCatalogService` + `ProductManagementService` +
  `ProductInventoryService`.
- `OrderService` → `CheckoutService` + `OrderQueryService`.
- Service-owned maps → six repository interfaces with in-memory implementations.
- `Order`/`User` formatting → `OrderFormatter`/`UserFormatter`.

### 10.2 Open/Closed Principle

- Sorting: comparator moved into `SortOption`; the service calls `sortOption.comparator()`.
- Filtering: `ProductFilter#toSpecification()` composes `ProductSpecification` objects; the catalog
  evaluates one predicate.
- Payment: `PaymentGateway` port plus `SimulatedPaymentGateway`; the boolean API remains as a
  compatibility overload only.

### 10.3 Liskov Substitution Principle

No Phase 1 inheritance existed, so no LSP violation was possible. The new interface implementations
were checked against their contracts, and a test substitutes a custom gateway. Value objects remain
`final`; no artificial hierarchy was introduced.

### 10.4 Interface Segregation Principle

- `ProductCatalog`, `ProductManagement`, `InventoryService` replace the broad `ProductService` for
  consumers.
- `CurrentUserProvider` replaces `AuthService` in application services.
- `PasswordHasher`, `PaymentGateway` and per-aggregate repositories are single-purpose ports.
- Each menu receives only its own collaborators; `ShopApplication` performs wiring.

### 10.5 Dependency Inversion Principle

- Constructor injection everywhere; no service constructs another service.
- High-level policy depends on ports; `ShopApplication` chooses concrete implementations.
- `Main` no longer wires eight services; it seeds data and delegates to the composition root.

### 10.6 Behaviour preservation

All original business rules and messages were preserved. The four Phase 1 tests remain, with only
their construction code adapted to the new object graph; two tests were added for the hasher and the
gateway port. `Order` and `User` lost their formatting methods; the exact strings moved to
formatters and are produced unchanged by the CLI.

---

## 11. Final architecture overview

The final architecture follows a strict dependency rule: **presentation → application → domain**,
with infrastructure implementing ports defined by the application.

```
Main
 └─ ShopApplication (composition root)
     ├─ repositories (in-memory implementations of repository ports)
     ├─ Sha256PasswordHasher (implements PasswordHasher)
     ├─ SimulatedPaymentGateway (implements PaymentGateway)
     ├─ AuthService ──────────────► CurrentUserProvider
     ├─ UserService
     ├─ CategoryService
     ├─ ProductCatalogService ────► ProductCatalog
     ├─ ProductManagementService ─► ProductManagement
     ├─ ProductInventoryService ──► InventoryService
     ├─ CartService
     ├─ CheckoutService
     ├─ OrderQueryService
     ├─ PaymentService
     └─ ReviewService
          └─ ConsoleApp (menus + ConsoleIO)
```

**Extension points.**

| Change | Required work |
| :--- | :--- |
| New sort order | Add a `SortOption` constant with a comparator |
| New filter criterion | Add a `ProductSpecification` factory and include it in `ProductFilter` |
| Real payment provider | Implement `PaymentGateway` and inject it in `ShopApplication` |
| Different password algorithm | Implement `PasswordHasher` |
| Persistent storage | Implement the six repository interfaces |
| New UI | Reuse the application services; replace the CLI package |
| New review rule | Change `ReviewService`; no payment/cart code changes |

**Why this is not overengineered.** Every abstraction maps to a real seam that changed or is
plausibly replaceable: storage, hashing, gateway, authorization view, catalog versus administration,
and presentation. No abstraction was added for a single-use class with no variation (e.g. no
`OrderStateMachine`, no generic `Repository<T>`, no domain event bus).

---

## 12. Validation and quality assurance

### 12.1 Build and tests

Executed with Eclipse Temurin JDK 17.0.21.1 and Maven 3.9.9:

```
mvn clean test
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

```
mvn clean package
BUILD SUCCESS
java -jar target/online-shop-1.0-SNAPSHOT.jar
```

The packaged JAR starts, seeds data, renders the main menu and exits cleanly on `0`.

### 12.2 Test coverage of business paths

| Test | Path |
| :--- | :--- |
| `testUserRegistrationLoginAndProfileManagement` | Registration, duplicate rejection, login, profile formatting, address creation |
| `testProductSearchFilterAndSort` | Search, multi-criteria filter, sorting |
| `testEndToEndCartCheckoutPaymentAndReviewFlow` | Cart → order → failed payment → successful payment → stock → review |
| `testDeactivatedProductPreservesOrderHistory` | Admin deactivation, historical order snapshot |
| `testPasswordHasherIsDeterministicAndDoesNotExposeRawPassword` | Hashing contract |
| `testPaymentCanUseAnyGatewayImplementation` | LSP/DIP substitution of `PaymentGateway` |

### 12.3 Static consistency checks

- Every production class in the diagrams exists in `src/main/java`.
- Every relationship shown has a corresponding field, constructor parameter, method call or
  identifier reference.
- All service constructors are supplied by `ShopApplication`; no cyclic construction.
- No import of a removed class remains; `mvn clean compile` succeeds.
- No external dependency beyond JUnit (test scope).

### 12.4 Known limitations (explicit)

- In-memory persistence; state is lost on exit.
- SHA-256 is unsalted (retained for Phase 1 compatibility).
- No concurrency control or transactions.
- The payment gateway is simulated.
- A mid-loop inventory failure can leave partial stock deductions (pre-existing behaviour).

---

## 13. Requirement completion checklist

| Requirement | Status | Evidence |
| :--- | :--- | :--- |
| Analyze the existing system | Done | `solid-refactoring-report.md`, section 1–2 |
| Class diagram (all relevant classes, members, relationships) | Done | `class-diagram.puml` + `class-diagram-presentation.puml` |
| Object diagram | Done | `object-diagram.puml` |
| Activity diagram (swimlanes, decisions, initial/final) | Done | `activity-diagram.puml` |
| Component diagram | Done | `component-diagram.puml` |
| Deployment diagram (no invented nodes) | Done | `deployment-diagram.puml` |
| Editable PlantUML sources | Done | `docs/diagrams/*.puml` |
| SRP review and refactoring | Done | report §2 |
| OCP review and refactoring | Done | report §3 |
| LSP review | Done | report §4 (no hierarchy existed; contract checks) |
| ISP review and refactoring | Done | report §5 |
| DIP review and refactoring | Done | report §6 |
| Behaviour preserved | Done | 6/6 tests, CLI smoke run |
| README | Done | `README.md` |
| Final design document | Done | this file |
| Sequence diagram (bonus) | Done | `sequence-diagram.puml` |
| Branch `main`, `develop` | Done (local) | `git branch` |
| Personal branches for both members | **Pending** | Placeholder branches must be renamed to the real members after names are supplied |
| Feature branch from personal branch | **Partially done** | `feature/solid-refactoring` exists from `develop`; must be re-parented/renamed per member |
| Pull Requests and cross-review | **Not performed** | No GitHub remote or second reviewer was available; must be done on the remote |
| Merge `develop` into `main` after verification | Done locally | merge commit on `main` |

> The Git items marked pending are not fabricated. The local repository contains the real commits
> created during this work; GitHub PRs, reviewer approvals and personal identities require the
> actual team and remote repository.

---

## 14. Rendering and PDF export

### 14.1 Diagram exports

```bash
java -jar plantuml.jar -tpng docs/diagrams/*.puml
java -jar plantuml.jar -tsvg docs/diagrams/*.puml
```

The class diagram is intentionally wide. For PDF export, place it on an A3 landscape page at
100% scale, or use the SVG version so the reader can zoom without loss.

### 14.2 Document export

Any Markdown-to-PDF tool can render this document (Pandoc + a PDF engine, VS Code Markdown PDF, or
a browser print). Keep the `docs/` directory intact so the relative image paths resolve.

Suggested Pandoc command:

```bash
pandoc docs/design-document.md -o design-document.pdf --toc --pdf-engine=xelatex
```
