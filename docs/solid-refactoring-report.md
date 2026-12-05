# SOLID Code Review and Refactoring Report

**Project:** Online Shop (AUT Software Design — Phase 2)
**Scope:** All production classes in `src/main/java/org/example`
**Constraint:** Observable application behaviour is preserved. The Phase 1 version is preserved in
the first Git commit (`init: import phase 1 online shop project`).

---

## 1. Method

The review followed four steps for every finding:

1. Locate a concrete design smell in the Phase 1 source.
2. Identify the classes and methods involved and the principle violated.
3. Refactor with the smallest abstraction that removes the smell.
4. Re-run the full test suite and a scripted CLI session to prove behaviour preservation.

The final suite contains 6 tests. The four original behavioural tests were kept (with wiring
adapted to the new constructor signatures) and two tests were added for the new abstractions.

| Metric | Phase 1 | Phase 2 |
| :--- | ---: | ---: |
| Production Java files | 25 | 65 |
| Production lines | 1,827 | 2,776 |
| Largest class | `ShopCli` — 464 lines | `User` — 137 lines |
| Services owning `Map` storage | 5 | 0 |
| Explicit ports/interfaces | 0 | 14 |
| Automated tests | 4 | 6 |

The file/line increase is expected: interfaces, six small repositories, focused menu classes and
Javadoc were added. No feature was added or removed.

---

## 2. Single Responsibility Principle (SRP)

### SRP-1 — `ShopCli` was a god class

**Problem.** `ShopCli` (464 lines) owned the application loop, all eleven top-level menus, eight
sub-menus, input parsing, validation messages, data formatting and calls to eight services.

**Affected elements.** `ShopCli#printMainMenu`, `handleRegister`, `handleLogin`,
`handlePasswordRecovery`, `handleProfileAndAddresses`, `handleCatalogAndCategories`,
`handleCartOperations`, `handleCheckoutAndPayment`, `handleOrderHistory`, `handleReviews`,
`handleAdminPanel`, `printProductList`.

**Why it violates SRP.** The class had at least four reasons to change: navigation, input
mechanics, presentation format and business orchestration. Any new menu or wording change required
editing the same 464-line file.

**Refactoring.**

- `ConsoleIO` now owns reading/parsing/printing primitives.
- `ConsoleApp` owns only the main loop and routing.
- `AccountMenu`, `ProfileMenu`, `CatalogMenu`, `CartMenu`, `CheckoutMenu`, `OrderMenu`,
  `ReviewMenu`, `AdminMenu` each own one menu.
- `ProductFormatter`, `UserFormatter`, `OrderFormatter` own display formatting.

**Result.** The largest class is now `User` (137 lines). Each menu has one reason to change; the
routing table is the only place that knows the top-level menu.

---

### SRP-2 — `AuthService` mixed four responsibilities

**Problem.** `AuthService` stored users in a `Map`, hashed passwords, enforced identifier
uniqueness, performed login/session checks and generated IDs.

**Affected elements.** `AuthService#register`, `login`, `recoverPassword`, `checkDuplicateIdentifier`,
`hashPassword`, `findByIdentifier`, `currentUser`.

**Why it violates SRP.** Storage, cryptography, identity policy and session management change for
different reasons. A change of hashing algorithm or storage mechanism forced edits to
authentication logic.

**Refactoring.**

- `UserRepository` / `InMemoryUserRepository` — storage.
- `PasswordHasher` / `Sha256PasswordHasher` — hashing.
- `UniqueIdentifierChecker` — uniqueness policy shared by registration and profile updates.
- `AuthService` — authentication workflow and current session only.

**Result.** `AuthService` no longer imports `MessageDigest`, `HexFormat` or a `Map`. The hashing
algorithm can be replaced by injecting another `PasswordHasher`.

---

### SRP-3 — `ProductService` mixed catalog, administration and inventory

**Problem.** One service answered customer searches, validated filters, sorted products, created
and edited products, deactivated products, exposed admin inventory and mutated stock.

**Affected elements.** `ProductService#searchProducts`, `filterProducts`, `sortProducts`,
`getProductsByCategory`, `createProduct`, `updateProduct`, `deactivateProduct`,
`getInventoryForAdmin`, `adjustStockByAdmin`, `decreaseStockForPurchase`.

**Why it violates SRP.** Read-side catalog queries and write-side administration have different
actors, authorization rules and change rates. Cart, payment and admin code all depended on the same
large class.

**Refactoring.**

- `ProductCatalog` + `ProductCatalogService` — browsing, search, filter, sort, category queries.
- `ProductManagement` + `ProductManagementService` — create, update, deactivate.
- `InventoryService` + `ProductInventoryService` — inventory view, stock adjustment, purchase
  deduction.

All three share `ProductRepository` and `CategoryService`.

**Result.** Each consumer receives only the capability it needs; no service mutates catalog state
through the read-side API.

---

### SRP-4 — `OrderService` mixed checkout and queries

**Problem.** `OrderService` validated carts, created orders, read customer orders, enforced
ownership, served admin queries and answered “has this user purchased this product?” for reviews.

**Affected elements.** `OrderService#previewCheckoutTotal`, `placeOrder`,
`validateCartForCheckout`, `getMyOrders`, `getMyOrderDetails`, `getAllOrdersForAdmin`,
`hasUserPurchasedProduct`.

**Refactoring.**

- `CheckoutService` — total preview and order placement (write side).
- `OrderQueryService` — customer/admin reads and purchase verification (read side).

**Result.** Payment depends on `OrderQueryService`; the checkout path no longer carries query
concerns.

---

### SRP-5 — Services owned their persistence

**Problem.** `AuthService`, `CategoryService`, `ProductService`, `OrderService`, `PaymentService`
and `CartService` each created and owned a `LinkedHashMap`/`HashMap`. Persistence was entangled with
business rules and could not be replaced or inspected independently.

**Refactoring.** Six repository interfaces with in-memory implementations:

`UserRepository`, `CategoryRepository`, `ProductRepository`, `OrderRepository`,
`PaymentRepository`, `CartRepository`.

**Result.** Services contain business rules; repositories contain storage. A future JDBC/JPA
implementation can implement the same interfaces without touching services.

---

### SRP-6 — Domain objects formatted themselves for the console

**Problem.** `Order#toCustomerDetailString` and `Order#toAdminSummaryString` mixed domain state with
two unrelated textual presentations. `User#toProfileSummary` did the same.

**Affected elements.** `Order`, `User`, `ShopCli`.

**Refactoring.** `OrderFormatter` and `UserFormatter` in the presentation layer now own those
strings. `Order` and `User` expose state through getters only.

**Result.** The domain model is presentation-agnostic; a future GUI or JSON API does not inherit
console formatting.

---

## 3. Open/Closed Principle (OCP)

### OCP-1 — Sorting required editing `ProductService`

**Problem.** `sortProducts` contained a `switch` over `SortOption`. Adding a sort order meant
editing the service and re-testing unrelated code.

```java
// Phase 1
Comparator<Product> comparator = switch (sortOption) {
    case CHEAPEST -> Comparator.comparingDouble(Product::getPrice);
    case MOST_EXPENSIVE -> Comparator.comparingDouble(Product::getPrice).reversed();
    // ...
};
```

**Affected elements.** `SortOption`, `ProductService#sortProducts`, `ShopCli` sort menu.

**Refactoring.** Each enum constant owns its comparator and exposes it:

```java
public enum SortOption {
    CHEAPEST(Comparator.comparingDouble(Product::getPrice)),
    // ...
    private final Comparator<Product> comparator;
    public Comparator<Product> comparator() { return comparator; }
}
```

`ProductCatalogService#sortProducts` now just calls `sortOption.comparator()`.

**Result.** A new sort order is a new enum constant; no service changes. Compile-time exhaustiveness
still guarantees every constant has a comparator.

---

### OCP-2 — Filtering was a hard-coded chain

**Problem.** `filterProducts` contained six chained predicates over filter fields. Every new
criterion required editing the service.

**Affected elements.** `ProductFilter`, `ProductService#filterProducts`.

**Refactoring.**

- `ProductSpecification` — a functional predicate with `and(...)` composition.
- `ProductSpecifications` — primitive factories (category, price range, brand, rating, stock).
- `ProductFilter#toSpecification()` composes only the criteria that are set.

```java
ProductSpecification specification = filter.toSpecification();
return getActiveProducts().stream()
        .filter(specification::isSatisfiedBy)
        .toList();
```

**Result.** A new filter is a new specification factory; the catalog service stays unchanged. The
existing category-existence validation is preserved before evaluation.

---

### OCP-3 — Payment was hard-wired to a boolean simulation

**Problem.** `PaymentService#processOrderPayment(orderId, boolean gatewaySuccess)` created a
`Payment`, then `verifyGatewayCallback` interpreted a boolean as if it were a gateway result. Adding
a real provider required editing the service.

**Affected elements.** `PaymentService`, `ShopCli` checkout menu, `OnlineShopTest`.

**Refactoring.**

- `PaymentGateway` — `PaymentAuthorization authorize(String orderId, double amount)`.
- `PaymentAuthorization` — immutable result (`approved`, `confirmedAmount`, `reference`,
  `failureReason`).
- `SimulatedPaymentGateway` — the console/test simulator.
- `PaymentService#processOrderPayment(orderId, PaymentGateway)` — new primary API.
- The boolean overload delegates with `new SimulatedPaymentGateway(approved)` to preserve the old
  call sites and behaviour.

**Result.** A real gateway is a new implementation; payment logic, amount verification and stock
deduction remain unchanged. The test suite demonstrates a lambda gateway returning a custom
reference.

---

## 4. Liskov Substitution Principle (LSP)

### LSP-1 — No inheritance hierarchy existed

**Finding.** Phase 1 contained no `extends` relationship. `Address`, `CartItem`, `OrderItem` and
`ProductFilter` were `final` value objects; the rest were independent entities and services.
Enumerations had no subclasses. Therefore Phase 1 could not violate LSP through inheritance.

**Phase 2 check.** The refactoring introduced interfaces, not class inheritance:

| Abstraction | Implementations | Contract honoured |
| :--- | :--- | :--- |
| `PasswordHasher` | `Sha256PasswordHasher` | Returns a stable hash for non-blank input; rejects blank input |
| `PaymentGateway` | `SimulatedPaymentGateway`, test lambda | Returns a `PaymentAuthorization`; never throws for a declined charge |
| `ProductCatalog` | `ProductCatalogService` | Read methods return active, validated products; `requireProduct` throws the documented exception |
| `ProductManagement` | `ProductManagementService` | Enforces admin guard; preserves product invariants |
| `InventoryService` | `ProductInventoryService` | Enforces admin guard for admin methods; never reduces stock below zero |
| Repository interfaces | `InMemory*Repository` | Save/find semantics; `find*` returns `Optional` and never `null` |

Substitution is exercised by `testPaymentCanUseAnyGatewayImplementation`, which replaces the
simulator with an inline `PaymentGateway` without changing `PaymentService`.

**Result.** Every implementation can replace its abstraction without weakening preconditions,
strengthening postconditions, or throwing unexpected exceptions. No inheritance was introduced
merely to have an LSP example.

---

## 5. Interface Segregation Principle (ISP)

### ISP-1 — Fat service dependencies

**Problem.** `ShopCli` required eight services (eight constructor parameters) although each menu
used a small subset. `CartService` and `PaymentService` received the full `ProductService` even
though they needed one or two operations. Every consumer was coupled to every public method.

**Affected elements.** `ShopCli` constructor; `CartService`, `PaymentService`, `ReviewService`
constructors; `ProductService` public surface.

**Refactoring.**

- `ProductCatalog` — 7 read operations used by cart, catalog, review and menus.
- `ProductManagement` — 3 admin write operations.
- `InventoryService` — 4 stock operations used by admin and payment.
- `CurrentUserProvider` — 3 session operations used by services.
- `PasswordHasher` — 1 operation.
- `PaymentGateway` — 1 operation.
- Repository interfaces — storage operations per aggregate.

Each menu now depends on the services it actually calls; each service depends on narrow ports.

**Result.** Changing an inventory operation cannot break catalog code; test doubles only implement
the port under test. The eight-argument CLI constructor was replaced by an explicit composition
root plus per-menu injection.

### ISP-2 — `AuthService` was the security dependency of every service

**Problem.** Every service depended on the concrete `AuthService` for `requireLoggedInUser` /
`requireAdminUser`, even though they never registered or logged users in. They were exposed to
password recovery, login and user creation methods they must not call.

**Refactoring.** `CurrentUserProvider` exposes only `getCurrentUser`, `requireLoggedInUser` and
`requireAdminUser`. `AuthService` implements it; all other services depend on the interface.

**Result.** Authorization is available without exposing authentication workflow. A test fake can
provide a session without constructing a repository or hasher.

---

## 6. Dependency Inversion Principle (DIP)

### DIP-1 — High-level services depended on low-level concrete classes

**Problem.** `CartService`, `OrderService`, `PaymentService`, `ProductService` and `ReviewService`
constructed or received concrete `AuthService`, `ProductService` and `Map` stores. The high-level
checkout/payment policy was tied to low-level details.

**Affected classes.** All service constructors; `Main` and `ShopCli` wiring.

**Refactoring.**

- Constructor injection for every collaborator (no `new` of services inside services).
- Depend on ports: `CurrentUserProvider`, `ProductCatalog`, `InventoryService`,
  `ProductManagement`, `PaymentGateway`, `PasswordHasher`, repository interfaces.
- `ShopApplication` is the single composition root; `Main` only seeds data and starts the CLI.

**Result.** The dependency direction is inverted: high-level policy and low-level detail both
depend on abstractions. Wiring is explicit, centralized and testable.

### DIP-2 — Password hashing was hidden inside authentication

**Refactoring.** `PasswordHasher` + `Sha256PasswordHasher`; `AuthService` receives the interface.

**Result.** The algorithm is replaceable without touching login, registration or recovery.

### DIP-3 — Payment depended on the simulated gateway policy

Covered in OCP-3. `PaymentService` depends on `PaymentGateway`; `ShopApplication` chooses the
simulator. Tests inject a different implementation.

### DIP-4 — Persistence was a private implementation detail

Covered in SRP-5. Services depend on repository interfaces; `ShopApplication` supplies the in-memory
implementations.

---

## 7. Behaviour preservation

The refactoring changed structure, not rules. The following behaviours were explicitly re-verified:

| Behaviour | Evidence |
| :--- | :--- |
| Duplicate e-mail/phone rejected | `testUserRegistrationLoginAndProfileManagement` |
| Profile output never contains the password | same test |
| Search is case-insensitive and limited to active products | `testProductSearchFilterAndSort` |
| Filter validates category existence and combines criteria | same test |
| Cart total is computed from unit price × quantity | `testEndToEndCartCheckoutPaymentAndReviewFlow` |
| Checkout creates a `PENDING_PAYMENT` order and clears the cart | same test |
| Failed payment leaves order pending and stock unchanged | same test |
| Successful payment deducts stock and marks order paid | same test |
| Review requires a paid purchase; rating updates average | same test |
| Deactivated product does not destroy order history | `testDeactivatedProductPreservesOrderHistory` |
| Hashing is deterministic and hides the raw password | `testPasswordHasherIsDeterministicAndDoesNotExposeRawPassword` |
| Any gateway implementation can be substituted | `testPaymentCanUseAnyGatewayImplementation` |

A scripted CLI run (`6 → 1`, `9 → 1`, `0`) was also executed after the refactor to confirm menu
routing, catalog display and the unauthenticated error path.

---

## 8. Deliberate non-refactorings

The brief warns against overengineering. The following were consciously left alone:

- **`Address.formatAddress`** — a value object's canonical single-line representation; used by
  orders, carts and profiles. Extracting it would add indirection without removing a real
  responsibility.
- **`Product` aggregate methods** (`addReview`, `decreaseStockForPurchase`) — these are domain
  invariants, not service orchestration; moving them out would create an anaemic model.
- **`Order`/`Payment` status transitions** — small, cohesive state rules with real guards; a state
  machine abstraction would be disproportionate for three states.
- **In-memory repositories** — the assignment does not require a database; interfaces keep the
  door open without adding JDBC/JPA complexity.
- **SHA-256** — retained to preserve Phase 1 behaviour; the limitation is documented instead of
  silently changing hashes (which would invalidate seeded credentials).
- **Transactions** — the pre-existing partial-stock-deduction risk on a mid-loop failure was not
  “fixed” by inventing a transaction manager outside the assignment scope; it is documented.

---

## 9. Residual risks

1. **No concurrency control.** Repositories and carts are not synchronized; the application is a
   single-threaded console.
2. **No durability.** All data is lost at JVM exit.
3. **Unsalted SHA-256.** Retained for compatibility; not suitable for production.
4. **Partial stock deduction.** If a later order item fails validation, earlier items are already
   decremented. This existed in Phase 1 and is noted for a future transactional inventory service.
5. **Simulated gateway.** No network, retries or idempotency keys.
