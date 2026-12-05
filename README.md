# Online Shop — Software Design Project (Phase 2)

A console-based online shop written in Java 17, refactored for the Software Design course at
Amirkabir University of Technology (AUT). The project demonstrates a layered object-oriented
design, a complete UML model set, and a documented application of the SOLID principles to a real
codebase.

> Phase 1 delivered the domain model and a working layered implementation. Phase 2 preserves that
> behaviour, removes the design debt identified in review, and adds the required UML and
> engineering documentation.

---

## 1. Overview

The application simulates the complete customer journey of an online shop:

1. A visitor registers, logs in and maintains a profile with shipping addresses.
2. Customers browse a catalog, search/filter/sort products and inspect reviews.
3. Products are added to a cart with stock validation.
4. Checkout snapshots cart items into an order and clears the cart.
5. Payment is authorized by a gateway abstraction; a successful payment deducts stock and marks the
   order as paid. Failed attempts may be retried.
6. Only customers with a paid order for a product may review it.
7. Administrators maintain inventory, create/edit/deactivate products and monitor orders.

All state is held in memory and is lost when the JVM exits. This is intentional: the assignment
does not specify a database, server or external service, so none was invented.

## 2. Objectives

- Model a realistic e-commerce domain with entities, value objects and clear invariants.
- Apply a layered architecture with explicit dependency direction.
- Remove SRP/OCP/ISP/DIP violations without changing observable behaviour.
- Produce a consistent, editable UML 2.x model (class, object, activity, component, deployment and
  an optional sequence diagram).
- Establish a review-oriented Git workflow and a maintainable documentation set.

## 3. Main features

| Area | Implemented behaviour |
| :--- | :--- |
| Accounts | Register, login by e-mail or phone, logout, password recovery, role guard (`CUSTOMER` / `ADMIN`) |
| Profile | View/edit profile, add/update/remove shipping addresses, default-address management |
| Catalog | Active products, details, reviews, categories, keyword search (max 100 chars) |
| Filtering | Category, min/max price, brand, minimum rating, in-stock flag |
| Sorting | Cheapest, most expensive, newest, most popular, highest rated |
| Cart | Add, change quantity, remove, clear, live totals, stock checks |
| Checkout | Address selection, system-calculated total, immutable item snapshots, cart clearing |
| Payment | Gateway authorization, amount verification, success/failure states, retry, stock deduction |
| Orders | Customer history and details, admin filtering by status |
| Reviews | Verified-purchase rule, 1–5 rating, validated comments, average rating |
| Administration | Inventory view, stock adjustment, product create/edit/deactivate, order monitoring |

## 4. Technologies

- **Java 17** (records, switch expressions, `List.copyOf`, streams)
- **Maven 3.9** (build and dependency management)
- **JUnit 5.10.2** (unit and integration tests)
- **PlantUML 1.2024.8** (UML sources; PNG/SVG exports)
- No external runtime libraries, database or web framework.

## 5. Architecture

The final design is a layered, dependency-inverted architecture:

```
┌──────────────────────────────────────────────────────────────┐
│ Presentation        org.example.cli                          │
│ ConsoleApp + focused menus + formatters + ConsoleIO          │
└───────────────────────────────┬──────────────────────────────┘
                                │ depends on service ports
┌───────────────────────────────▼──────────────────────────────┐
│ Application services  org.example.service                   │
│ Auth/Profile, Catalog, Inventory, Product Management,        │
│ Cart, Checkout, Order Queries, Payment, Reviews              │
└───────────────┬───────────────────────────────┬──────────────┘
                │ uses                          │ implements ports
┌───────────────▼──────────────┐   ┌────────────▼──────────────┐
│ Domain model                 │   │ Infrastructure            │
│ org.example.model            │   │ repositories, SHA-256,    │
│ entities, value objects,     │   │ simulated gateway         │
│ specifications, enums        │   │ org.example.repository    │
└──────────────────────────────┘   └───────────────────────────┘
```

- `ShopApplication` is the composition root: it constructs repositories, the password hasher, the
  gateway and all services, then injects them into the CLI.
- High-level services depend on narrow ports (`ProductCatalog`, `InventoryService`,
  `ProductManagement`, `CurrentUserProvider`, `PaymentGateway`, `PasswordHasher`, repository
  interfaces), not on concrete implementations.
- `ProductFilter` is translated into a composed `ProductSpecification`; `SortOption` owns its
  comparator.

## 6. Directory structure

```
online-shop/
├── pom.xml
├── README.md
├── docs/
│   ├── design-document.md              # final report (PDF-ready)
│   ├── design-document.pdf             # generated submission PDF
│   ├── solid-refactoring-report.md     # detailed SOLID review
│   ├── git-workflow.md                 # branch/PR/commit policy
│   ├── requirements-checklist.md       # PDF/domain-model gap analysis
│   ├── domain-model/
│   │   ├── domain-model.md             # entities, value objects, attributes, methods, rules
│   │   └── traceability.md             # activities/user stories → methods
│   └── diagrams/
│       ├── class-diagram.puml          # readable domain + application overview
│       ├── class-diagram-presentation.puml
│       ├── class-diagram-domain-full.puml       # complete domain members
│       ├── class-diagram-services-full.puml     # complete service members
│       ├── class-diagram-infrastructure-full.puml
│       ├── class-diagram-presentation-full.puml
│       ├── object-diagram.puml
│       ├── activity-diagram.puml
│       ├── component-diagram.puml
│       ├── deployment-diagram.puml
│       ├── sequence-diagram.puml
│       └── *.png / *.svg               # rendered exports
├── src/main/java/org/example/
│   ├── Main.java                       # entry point + seed data
│   ├── ShopApplication.java            # composition root
│   ├── cli/                            # ConsoleApp, ConsoleIO, menus, formatters
│   ├── model/                          # entities, value objects, enums, specifications
│   ├── repository/                     # repository interfaces + in-memory implementations
│   ├── security/                       # PasswordHasher, CurrentUserProvider
│   └── service/                        # application services and ports
└── src/test/java/org/example/
    ├── OnlineShopTest.java             # end-to-end regression tests
    ├── model/DomainModelTest.java      # entity/value-object invariants
    ├── service/ServiceBusinessRulesTest.java
    └── cli/CliWorkflowTest.java        # scripted console workflows
```

## 7. Build, test and run

### Prerequisites

- JDK 17 or newer
- Maven 3.8+

### Commands

```bash
# Run the test suite
mvn clean test

# Build the executable JAR
mvn clean package

# Run the application
java -jar target/online-shop-1.0-SNAPSHOT.jar

# Alternative (uses exec-maven-plugin)
mvn exec:java
```

On startup `Main` seeds one administrator, two categories and two products, and prints the seeded
administrator credentials. Seed data is defined in `Main#seedInitialData`; change it before any real
deployment. There is no configuration file or database.

### Test evidence

`mvn clean test` runs the regression suite plus the new domain, service-rule and CLI workflow
tests. The suite covers registration/login/profile, catalog search/filter/sort, cart and checkout,
failed and successful payments, stock deduction, verified reviews, order-history preservation,
password hashing, gateway substitution, entity/value-object invariants, authorization guards,
invalid inputs, and scripted console journeys.

- `src/test/java/org/example/OnlineShopTest.java` — end-to-end regression tests
- `src/test/java/org/example/model/DomainModelTest.java` — entity/value-object invariants
- `src/test/java/org/example/service/ServiceBusinessRulesTest.java` — service and business rules
- `src/test/java/org/example/cli/CliWorkflowTest.java` — scripted CLI workflows

## 8. UML model

All sources are editable PlantUML. Rendered PNG and SVG exports live next to the sources.

| Diagram | Source | Rendered |
| :--- | :--- | :--- |
| Class (domain + application) | [`class-diagram.puml`](docs/diagrams/class-diagram.puml) | [`PNG`](docs/diagrams/class-diagram.png) · [`SVG`](docs/diagrams/class-diagram.svg) |
| Class (presentation) | [`class-diagram-presentation.puml`](docs/diagrams/class-diagram-presentation.puml) | [`PNG`](docs/diagrams/class-diagram-presentation.png) · [`SVG`](docs/diagrams/class-diagram-presentation.svg) |
| Class, complete members (domain) | [`class-diagram-domain-full.puml`](docs/diagrams/class-diagram-domain-full.puml) | [`PNG`](docs/diagrams/class-diagram-domain-full.png) · [`SVG`](docs/diagrams/class-diagram-domain-full.svg) |
| Class, complete members (application services) | [`class-diagram-services-full.puml`](docs/diagrams/class-diagram-services-full.puml) | [`PNG`](docs/diagrams/class-diagram-services-full.png) · [`SVG`](docs/diagrams/class-diagram-services-full.svg) |
| Class, complete members (repositories and security) | [`class-diagram-infrastructure-full.puml`](docs/diagrams/class-diagram-infrastructure-full.puml) | [`PNG`](docs/diagrams/class-diagram-infrastructure-full.png) · [`SVG`](docs/diagrams/class-diagram-infrastructure-full.svg) |
| Class, complete members (presentation) | [`class-diagram-presentation-full.puml`](docs/diagrams/class-diagram-presentation-full.puml) | [`PNG`](docs/diagrams/class-diagram-presentation-full.png) · [`SVG`](docs/diagrams/class-diagram-presentation-full.svg) |
| Object | [`object-diagram.puml`](docs/diagrams/object-diagram.puml) | [`PNG`](docs/diagrams/object-diagram.png) · [`SVG`](docs/diagrams/object-diagram.svg) |
| Activity | [`activity-diagram.puml`](docs/diagrams/activity-diagram.puml) | [`PNG`](docs/diagrams/activity-diagram.png) · [`SVG`](docs/diagrams/activity-diagram.svg) |
| Component | [`component-diagram.puml`](docs/diagrams/component-diagram.puml) | [`PNG`](docs/diagrams/component-diagram.png) · [`SVG`](docs/diagrams/component-diagram.svg) |
| Deployment | [`deployment-diagram.puml`](docs/diagrams/deployment-diagram.puml) | [`PNG`](docs/diagrams/deployment-diagram.png) · [`SVG`](docs/diagrams/deployment-diagram.svg) |
| Sequence (bonus) | [`sequence-diagram.puml`](docs/diagrams/sequence-diagram.puml) | [`PNG`](docs/diagrams/sequence-diagram.png) · [`SVG`](docs/diagrams/sequence-diagram.svg) |

The overview diagrams emphasize structure and business methods. The four *complete member* views are
generated from the compiled bytecode and include every constructor, field, accessor and method;
they satisfy the “attributes and methods must not be omitted” requirement without making the
overview diagrams unreadable. Together the six class views cover every production class,
interface, enumeration and record.

Domain-level detail (responsibilities, attributes, methods, parameters, return types and business
rules) is in [`docs/domain-model/domain-model.md`](docs/domain-model/domain-model.md); story and
activity traceability is in [`docs/domain-model/traceability.md`](docs/domain-model/traceability.md).

Regenerate exports with:

```bash
java -jar plantuml.jar -tpng docs/diagrams/*.puml
java -jar plantuml.jar -tsvg docs/diagrams/*.puml
```

## 9. SOLID refactoring summary

| Principle | Problem in Phase 1 | Phase 2 refactoring |
| :--- | :--- | :--- |
| **SRP** | `ShopCli` did routing, parsing and formatting; `AuthService` mixed storage, hashing, uniqueness and session state; `ProductService` mixed catalog, admin and stock; services owned their maps | Split CLI into `ConsoleApp` + 8 menus + formatters; extracted `UserRepository`, `PasswordHasher`, `UniqueIdentifierChecker`; split catalog/admin/inventory; extracted six repositories |
| **OCP** | `sortProducts` switch; hard-coded filter chain; hard-coded gateway boolean | `SortOption` owns comparators; `ProductSpecification` composition; `PaymentGateway` port with `SimulatedPaymentGateway` |
| **LSP** | No inheritance hierarchy existed | Verified new interface implementations honour their contracts; added a custom-gateway test |
| **ISP** | One 8-argument CLI constructor; broad service dependencies | Narrow ports (`ProductCatalog`, `InventoryService`, `ProductManagement`, `CurrentUserProvider`, repositories); each menu depends only on what it uses |
| **DIP** | Services depended on concrete `AuthService`, `ProductService` and in-memory maps | Constructor injection of ports; `ShopApplication` composition root; repository interfaces |

The full analysis (violation, affected classes, rationale, refactoring, result) is in
[`docs/solid-refactoring-report.md`](docs/solid-refactoring-report.md). The final report is
[`docs/design-document.md`](docs/design-document.md).

## 10. Collaborations and Git workflow

- `main` — stable, verified version.
- `develop` — integration branch.
- Personal branches and feature branches follow the policy in
  [`docs/git-workflow.md`](docs/git-workflow.md).
- Commit messages use `<type>: <summary>` with the allowed types `init`, `feat`, `fix`, `style`,
  `refactor`, `docs`, `chore`; summaries are imperative and at most 72 characters.

> **Repository status:** the GitHub remote is
> [`MahdiRamezankhani/online-shop`](https://github.com/MahdiRamezankhani/online-shop). The workflow
> was executed on the remote: PR #1 (`feature/domain-model-and-qa` → `member-1`), PR #2
> (`member-1` → `develop`) and PR #3 (`develop` → `main`) are merged. `main` contains the final
> verified version. The project owner is the sole member of this submission, so a second reviewer
> is not claimed.

## 11. Team

| Role | Name | Student ID | GitHub |
| :--- | :--- | :--- | :--- |
| Software architect / developer | Mahdi Ramezankhani | _[Student ID]_ | [@MahdiRamezankhani](https://github.com/MahdiRamezankhani) |
| Reviewer / developer | — (solo submission) | — | — |

## 12. Known limitations

- In-memory repositories: no durability, transactions or concurrent access control.
- SHA-256 without salt is retained from Phase 1 for behavioural compatibility; production code
  should use BCrypt/Argon2.
- All order items are pre-validated before stock deduction, but a concurrent modification between
  validation and deduction is not handled in this single-threaded console application.
- The payment gateway is a deterministic simulator, not a real provider integration.
- `OrderStatus.CANCELLED` is modelled and filterable, but no cancellation use case is exposed.
- Password recovery has no out-of-band verification step (Phase 1 compatibility).

## 13. License

Developed for the Software Design course at Amirkabir University of Technology. For educational
use.
