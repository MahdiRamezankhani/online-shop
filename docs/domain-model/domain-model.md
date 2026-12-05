# Online Shop — Domain Model Specification

**Course:** Software Design — Phase 1, Part 2 / Phase 2
**Institution:** Amirkabir University of Technology (AUT)
**Source of truth:** `src/main/java/org/example` (this specification is reverse-checked against it)
**Related documents:** [`traceability.md`](traceability.md), [`../design-document.md`](../design-document.md), [`../solid-refactoring-report.md`](../solid-refactoring-report.md)

---

## 1. Purpose and scope

This document defines the object-oriented domain model of the Online Shop: its domain concepts,
entities, value objects, attributes, methods, relationships, multiplicities, internal behaviour and
business rules. It covers every class in the final implementation and is consistent with the UML
class diagrams in `docs/diagrams/`.

The original Phase 1 narrative documents (domain stories and user stories) are not part of this
repository. The user stories and activities in [`traceability.md`](traceability.md) are therefore
**reconstructed from the implemented menu structure, service methods and the requirement set** and
are marked as such. No behaviour was invented to fit a story; every mapped method exists in the
code.

### 1.1 Modeling conventions

- **Entity** — has an identity that survives attribute changes (`User`, `Category`, `Product`,
  `Cart`, `Order`, `Payment`, `Review`).
- **Value object** — immutable, defined by its values (`Address`, `CartItem`, `OrderItem`,
  `ProductFilter`). Equality is value-based.
- **Aggregate root** — consistency boundary loaded and saved as a whole (`User` owns addresses,
  `Product` owns reviews, `Cart` owns cart items, `Order` owns order items).
- **Domain service / specification** — stateless domain logic that does not naturally belong to a
  single entity (`ProductSpecification`, `ProductSpecifications`, `SortOption`).
- The model layer has **no dependency** on services, repositories, security, CLI or Java I/O. It
  imports only the JDK.

---

## 2. Ubiquitous language

| Term | Meaning in this system |
| :--- | :--- |
| Guest | An unauthenticated visitor. Can browse the catalog and register/log in. |
| Customer | A `User` with role `CUSTOMER`; owns a cart, addresses, orders, payments and reviews. |
| Administrator | A `User` with role `ADMIN`; manages products, inventory and all orders. |
| Catalog | The set of active products, grouped by category. |
| Cart | A per-customer collection of `CartItem`s with live price/stock validation. |
| Checkout | The use case that validates the cart, snapshots it into an `Order`, and clears the cart. |
| Order | An immutable purchase record: item snapshots, shipping address, total and status. |
| Payment | One payment attempt for an order. Failed attempts are retained; retries create new ones. |
| Verified purchase | A customer has a `PAID` order containing the reviewed product. |
| Active | A lifecycle flag on `User`, `Category` and `Product`. Inactive products are hidden and cannot be bought. |

---

## 3. Domain concept inventory

| # | Class | Kind | Aggregate root | Layer | Primary responsibility |
| :-: | :--- | :--- | :---: | :--- | :--- |
| 1 | `User` | Entity | Yes | Model | Account identity, profile, role, addresses, activation |
| 2 | `Address` | Value object | No (owned by `User`) | Model | Immutable shipping address |
| 3 | `Category` | Entity | Yes | Model | Product classification and lifecycle |
| 4 | `Product` | Entity | Yes | Model | Catalog item, price, stock, images, reviews, lifecycle |
| 5 | `Review` | Entity | No (owned by `Product`) | Model | Verified-purchase rating and comment |
| 6 | `Cart` | Entity | Yes | Model | Per-customer basket with stock-aware quantities |
| 7 | `CartItem` | Value object | No (owned by `Cart`) | Model | Product + quantity inside a cart |
| 8 | `Order` | Entity | Yes | Model | Immutable purchase record and payment state |
| 9 | `OrderItem` | Value object | No (owned by `Order`) | Model | Historical product name/price/quantity snapshot |
| 10 | `Payment` | Entity | Yes | Model | One payment attempt and its gateway result |
| 11 | `ProductFilter` | Value object | No | Model | Immutable multi-criteria catalog filter |
| 12 | `ProductSpecification` | Interface (specification) | No | Model | Composable predicate over `Product` |
| 13 | `ProductSpecifications` | Utility factory | No | Model | Primitive specification factories |
| 14 | `SortOption` | Enumeration | No | Model | Sort orders, each owning its comparator |
| 15 | `UserRole` | Enumeration | No | Model | `CUSTOMER`, `ADMIN` |
| 16 | `OrderStatus` | Enumeration | No | Model | `PENDING_PAYMENT`, `PAID`, `CANCELLED` |
| 17 | `PaymentStatus` | Enumeration | No | Model | `PENDING`, `SUCCESS`, `FAILED` |

Application services, repository ports, security ports and the CLI are described in
[`traceability.md`](traceability.md) and in the class diagrams.

---

## 4. Entity specifications

### 4.1 `User` — aggregate root

**Responsibility.** Represents a registered customer or administrator, owns profile data and the
set of shipping addresses, and enforces account-level invariants.

**Identity.** `id` (`String`, generated by `AuthService` as `USR-XXXXXX`).

| Attribute | Type | Mutability | Meaning |
| :--- | :--- | :--- | :--- |
| `id` | `String` | final | Unique user identifier |
| `fullName` | `String` | mutable | Display name |
| `email` | `String` (nullable) | mutable | Login identifier, normalised to lower case |
| `phone` | `String` (nullable) | mutable | Alternative login identifier |
| `passwordHash` | `String` | mutable | Hash only; raw password never stored |
| `role` | `UserRole` | final | `CUSTOMER` or `ADMIN`; defaults to `CUSTOMER` |
| `active` | `boolean` | mutable | Deactivated accounts cannot log in |
| `createdAt` | `LocalDateTime` | final | Registration timestamp |
| `addresses` | `List<Address>` | owned | Shipping addresses; at most one default |

**Methods.**

| Method | Parameters | Returns | Behaviour |
| :--- | :--- | :--- | :--- |
| `User` | `String id, String fullName, String email, String phone, String passwordHash, UserRole role` | instance | Validates identity/profile; normalises e-mail; starts active |
| `verifyPassword` | `String passwordHashToCheck` | `boolean` | Compares hashes with `equals` |
| `updatePasswordHash` | `String newPasswordHash` | `void` | Rejects blank; replaces hash |
| `updateProfile` | `String newFullName, String newEmail, String newPhone` | `void` | Validates name, identifier presence and e-mail format |
| `addAddress` | `Address newAddress` | `void` | Rejects null; clears previous default if the new one is default |
| `updateAddress` | `String addressId, Address updatedAddress` | `void` | Replaces by identity; honours default flag; throws if absent |
| `removeAddress` | `String addressId` | `void` | Removes; throws if absent |
| `findAddressById` | `String addressId` | `Optional<Address>` | Lookup by address identity |
| `activate` / `deactivate` | — | `void` | Toggles account status |
| `getId` | — | `String` | Accessor |
| `getFullName` | — | `String` | Accessor |
| `getEmail` | — | `String` | Accessor (nullable) |
| `getPhone` | — | `String` | Accessor (nullable) |
| `getRole` | — | `UserRole` | Accessor |
| `isActive` | — | `boolean` | Accessor |
| `getCreatedAt` | — | `LocalDateTime` | Accessor |
| `getAddresses` | — | `List<Address>` | Unmodifiable view |

**Business rules.** BR-01, BR-02, BR-03, BR-04, BR-05 (see §7).

**Collaborators.** `Address` (composition), `UserRole` (attribute), `AuthService` (creates and
authenticates), `UserService` (profile/address use cases).

---

### 4.2 `Category` — aggregate root

**Responsibility.** Classifies products and supports activation/deactivation without deleting
history.

| Attribute | Type | Mutability | Meaning |
| :--- | :--- | :--- | :--- |
| `id` | `String` | final | `CAT-XXXXX` |
| `name` | `String` | mutable | Display name, non-blank |
| `description` | `String` | mutable | Optional description, `""` when absent |
| `active` | `boolean` | mutable | Starts `true`; inactive categories are not offered |

**Methods.**

| Method | Parameters | Returns | Behaviour |
| :--- | :--- | :--- | :--- |
| `Category` | `String id, String name, String description` | instance | Validates id/name; normalises description |
| `updateDetails` | `String name, String description` | `void` | Validates and renames |
| `activate` / `deactivate` | — | `void` | Lifecycle |
| `getId` / `getName` / `getDescription` / `isActive` | — | `String` / `String` / `String` / `boolean` | Accessors |

**Business rules.** BR-06.

**Collaborators.** `Product` (one category classifies many products), `CategoryService`.

---

### 4.3 `Product` — aggregate root

**Responsibility.** Represents a sellable catalog item, owns stock and the review collection, and
enforces purchase invariants.

| Attribute | Type | Mutability | Meaning |
| :--- | :--- | :--- | :--- |
| `id` | `String` | final | `PRD-XXXXX` |
| `name` | `String` | mutable | Non-blank display name |
| `brand` | `String` | mutable | `"Generic"` when blank |
| `description` | `String` | mutable | `""` when absent |
| `price` | `double` | mutable | Finite, non-negative |
| `stockQuantity` | `int` | mutable | Non-negative available units |
| `category` | `Category` | mutable | Required classification |
| `imageUrls` | `List<String>` | owned | Defensive copy; unmodifiable view |
| `reviews` | `List<Review>` | owned | Reviews attached to this product |
| `active` | `boolean` | mutable | Starts `true`; inactive products cannot be bought |
| `salesCount` | `int` | mutable | Units sold through successful payments |
| `createdAt` | `LocalDateTime` | final | Creation timestamp (used by `NEWEST`) |

**Methods.**

| Method | Parameters | Returns | Behaviour |
| :--- | :--- | :--- | :--- |
| `Product` | `String id, String name, String brand, String description, double price, int stockQuantity, Category category, List<String> imageUrls` | instance | Validates all invariants; copies image list |
| `updateDetails` | `String name, String brand, String description, double price, int stockQuantity, Category category` | `void` | Re-validates and replaces editable attributes |
| `adjustStock` | `int delta` | `void` | Adds/subtracts stock; rejects negative result |
| `decreaseStockForPurchase` | `int quantity` | `void` | Requires active, `quantity > 0`, sufficient stock; decrements stock and increments `salesCount` |
| `isAvailableForPurchase` | `int requestedQuantity` | `boolean` | `active && requestedQuantity > 0 && stock >= requestedQuantity` |
| `activate` / `deactivate` | — | `void` | Lifecycle |
| `addReview` | `Review review` | `void` | Rejects null/invalid reviews; appends |
| `getAverageRating` | — | `double` | Mean of valid review ratings, `0.0` if none |
| `getId` / `getName` / `getBrand` / `getDescription` / `getPrice` / `getStockQuantity` / `getCategory` | — | corresponding type | Accessors |
| `getImageUrls` / `getReviews` | — | `List<...>` | Unmodifiable views |
| `isActive` / `getSalesCount` / `getCreatedAt` | — | `boolean` / `int` / `LocalDateTime` | Accessors |

**Business rules.** BR-07, BR-08, BR-09, BR-10, BR-11, BR-12.

**Collaborators.** `Category` (many-to-one), `Review` (composition), `ProductCatalogService`,
`ProductManagementService`, `ProductInventoryService`.

---

### 4.4 `Review` — entity inside the `Product` aggregate

**Responsibility.** Records a verified-purchase rating and comment; the product owns the collection.

| Attribute | Type | Mutability | Meaning |
| :--- | :--- | :--- | :--- |
| `id` | `String` | final | `REV-XXXXX` |
| `productId` | `String` | final | Reviewed product identity |
| `userId` | `String` | final | Author identity |
| `authorDisplayName` | `String` | final | Name captured at review time |
| `comment` | `String` | final | 1–500 characters, trimmed |
| `rating` | `int` | final | 1–5 inclusive |
| `createdAt` | `LocalDateTime` | final | Creation timestamp |
| `valid` | `boolean` | mutable | Validity flag; always `true` for accepted reviews |

**Methods.**

| Method | Parameters | Returns | Behaviour |
| :--- | :--- | :--- | :--- |
| `Review` | `String id, String productId, String userId, String authorDisplayName, String comment, int rating` | instance | Validates identity, author, comment length and rating |
| `toPublicDisplay` | — | `String` | Presentation-neutral one-line representation |
| `getId` / `getProductId` / `getUserId` / `getAuthorDisplayName` / `getComment` / `getRating` / `getCreatedAt` | — | corresponding type | Accessors |
| `isValid` | — | `boolean` | Accessor used by average-rating and listing |

**Business rules.** BR-13, BR-14, BR-15.

---

### 4.5 `Cart` — aggregate root

**Responsibility.** Holds the current customer's selected products and enforces quantity/stock
rules. One cart per user.

| Attribute | Type | Mutability | Meaning |
| :--- | :--- | :--- | :--- |
| `userId` | `String` | final | Owner identity |
| `items` | `Map<String, CartItem>` | owned | Product id → line item, insertion ordered |

**Methods.**

| Method | Parameters | Returns | Behaviour |
| :--- | :--- | :--- | :--- |
| `Cart` | `String userId` | instance | Rejects blank owner; creates empty linked map |
| `addItem` | `Product product, int quantityToAdd` | `void` | Rejects null/inactive product and quantity < 1; merges with existing quantity; rejects if cumulative quantity exceeds live stock |
| `updateQuantity` | `String productId, int newQuantity` | `void` | Requires existing item, quantity ≥ 1, active product and stock ≥ quantity |
| `removeItem` | `String productId` | `void` | Requires existing item |
| `clear` | — | `void` | Removes all items |
| `calculateTotalAmount` | — | `double` | Sum of line subtotals |
| `getTotalItemCount` | — | `int` | Sum of quantities |
| `isEmpty` | — | `boolean` | No line items |
| `getUserId` | — | `String` | Owner accessor |
| `getItems` | — | `List<CartItem>` | Defensive copy |

**Business rules.** BR-16, BR-17, BR-18, BR-19.

**Collaborators.** `CartItem` (composition), `Product` (reference), `CartService`.

---

### 4.6 `Order` — aggregate root

**Responsibility.** Immutable record of a placed purchase; owns item snapshots, shipping address,
total and order status.

| Attribute | Type | Mutability | Meaning |
| :--- | :--- | :--- | :--- |
| `id` | `String` | final | `ORD-XXXXXX` |
| `userId` | `String` | final | Buyer identity |
| `items` | `List<OrderItem>` | owned | At least one snapshot |
| `shippingAddress` | `Address` | final | Address selected at checkout |
| `totalAmount` | `double` | final | Sum of item subtotals, computed once |
| `status` | `OrderStatus` | mutable | Starts `PENDING_PAYMENT` |
| `createdAt` | `LocalDateTime` | final | Placement timestamp |

**Methods.**

| Method | Parameters | Returns | Behaviour |
| :--- | :--- | :--- | :--- |
| `Order` | `String id, String userId, List<OrderItem> items, Address shippingAddress` | instance | Validates id, owner, items and address; computes total; status pending |
| `markAsPaid` | — | `void` | Only from `PENDING_PAYMENT`; rejects `PAID` and `CANCELLED` |
| `isPayable` | — | `boolean` | `status == PENDING_PAYMENT` |
| `getId` / `getUserId` / `getTotalAmount` / `getStatus` / `getCreatedAt` | — | corresponding type | Accessors |
| `getItems` / `getShippingAddress` | — | `List<OrderItem>` / `Address` | Unmodifiable/immutable view |

**Business rules.** BR-20, BR-21, BR-22, BR-23.

**Collaborators.** `OrderItem` (composition), `Address` (`*` to 1), `CheckoutService`,
`OrderQueryService`, `PaymentService`.

> `OrderStatus.CANCELLED` is part of the model and admin filtering, but no cancellation use case is
> exposed in the console application. It is reserved for a future feature and documented as a
> limitation rather than invented behaviour.

---

### 4.7 `Payment` — aggregate root

**Responsibility.** Represents one payment attempt for an order, including the gateway result.
Failed attempts are kept; a retry is a new `Payment`.

| Attribute | Type | Mutability | Meaning |
| :--- | :--- | :--- | :--- |
| `id` | `String` | final | `PAY-XXXXXX` |
| `orderId` | `String` | final | Paid order identity |
| `amount` | `double` | final | System-calculated order total |
| `status` | `PaymentStatus` | mutable | Starts `PENDING` |
| `gatewayReference` | `String` | mutable | Reference on success, failure reason on failure |
| `timestamp` | `LocalDateTime` | final | Attempt timestamp |

**Methods.**

| Method | Parameters | Returns | Behaviour |
| :--- | :--- | :--- | :--- |
| `Payment` | `String id, String orderId, double amount` | instance | Validates identity and finite non-negative amount |
| `markSuccess` | `String gatewayReference` | `void` | Rejects if already `SUCCESS`; stores reference |
| `markFailed` | `String reason` | `void` | Rejects if already `SUCCESS`; stores reason |
| `getId` / `getOrderId` / `getAmount` / `getStatus` / `getGatewayReference` / `getTimestamp` | — | corresponding type | Accessors |

**Business rules.** BR-24, BR-25, BR-26.

---

## 5. Value object specifications

### 5.1 `Address`

Immutable shipping address owned by a `User` and referenced by an `Order`.

| Attribute | Type |
| :--- | :--- |
| `id` | `String` |
| `title` | `String` |
| `recipientName` | `String` |
| `phoneNumber` | `String` |
| `country` | `String` |
| `city` | `String` |
| `streetAddress` | `String` |
| `postalCode` | `String` |
| `defaultAddress` | `boolean` |

**Methods:** `Address(...)`, `withDefault(boolean): Address`, `formatAddress(): String`, all
getters, `equals(Object)`/`hashCode()` by `id`.

**Rules:** every textual field must be non-blank; `withDefault` returns a copy; equality by identity
field. BR-27.

### 5.2 `CartItem`

| Attribute | Type |
| :--- | :--- |
| `product` | `Product` |
| `quantity` | `int` |

**Methods:** `CartItem(Product, int)`, `getSubtotal(): double`, `getProduct(): Product`,
`getQuantity(): int`, `equals`/`hashCode` by product id + quantity.

**Rules:** product non-null; quantity ≥ 1; subtotal = unit price × quantity. BR-28.

### 5.3 `OrderItem`

| Attribute | Type |
| :--- | :--- |
| `productId` | `String` |
| `productName` | `String` |
| `unitPrice` | `double` |
| `quantity` | `int` |

**Methods:** `OrderItem(...)`, `getSubtotal(): double`, getters, `equals`/`hashCode` by value.

**Rules:** ids/name non-blank; unit price finite and non-negative; quantity ≥ 1. This is a
**snapshot**, not a live product reference. BR-29.

### 5.4 `ProductFilter`

| Attribute | Type | Optional |
| :--- | :--- | :--- |
| `categoryId` | `String` | yes |
| `minPrice` | `Double` | yes |
| `maxPrice` | `Double` | yes |
| `brand` | `String` | yes |
| `minRating` | `Integer` | yes |
| `onlyInStock` | `boolean` | no |

**Methods:** `ProductFilter(...)`, `toSpecification(): ProductSpecification`, getters,
`equals`/`hashCode`.

**Rules:** prices finite and non-negative; `minPrice ≤ maxPrice`; rating 1–5; null means "no
criterion". BR-30.

### 5.5 `PaymentAuthorization` (record, service boundary value object)

| Component | Type |
| :--- | :--- |
| `approved` | `boolean` |
| `confirmedAmount` | `double` |
| `reference` | `String` |
| `failureReason` | `String` |

**Methods:** canonical record accessors; static `approved(double, String)` and
`declined(String)` factories.

---

## 6. Specifications, enums and utility types

### 6.1 `ProductSpecification`

Functional interface with `boolean isSatisfiedBy(Product product)` and default
`ProductSpecification and(ProductSpecification other)`. Composed predicates keep the catalog
service closed for modification when criteria are added.

### 6.2 `ProductSpecifications`

Static factories: `alwaysTrue()`, `category(String)`, `minPrice(double)`, `maxPrice(double)`,
`brand(String)`, `minRating(int)`, `inStock()`. Each returns a `ProductSpecification`.

### 6.3 `SortOption`

| Constant | Comparator |
| :--- | :--- |
| `CHEAPEST` | price ascending |
| `MOST_EXPENSIVE` | price descending |
| `NEWEST` | creation time descending |
| `MOST_POPULAR` | sales count descending |
| `HIGHEST_RATED` | average rating descending |

**Field:** `comparator : Comparator<Product>`.
**Method:** `comparator(): Comparator<Product>`.

### 6.4 Enumerations

- `UserRole` — `CUSTOMER`, `ADMIN`.
- `OrderStatus` — `PENDING_PAYMENT`, `PAID`, `CANCELLED`.
- `PaymentStatus` — `PENDING`, `SUCCESS`, `FAILED`.

---

## 7. Relationships and multiplicities

| Source | Target | Multiplicity | Type / direction | Implementation |
| :--- | :--- | :--- | :--- | :--- |
| `User` | `Address` | `1` → `0..*` | Composition, `User` owns | `List<Address> addresses` |
| `User` | `Cart` | `1` → `1` | Association by identity | `Cart.userId`; `CartRepository` keyed by user id |
| `Cart` | `CartItem` | `1` → `0..*` | Composition | `Map<String, CartItem>` |
| `CartItem` | `Product` | `*` → `1` | Association | `CartItem.product` |
| `Category` | `Product` | `1` → `0..*` | Association | `Product.category` |
| `Product` | `Review` | `1` → `0..*` | Composition | `List<Review> reviews` |
| `User` | `Order` | `1` → `0..*` | Association by identity | `Order.userId` |
| `Order` | `OrderItem` | `1` → `1..*` | Composition | `List<OrderItem> items`, non-empty |
| `Order` | `Address` | `*` → `1` | Association (snapshot reference) | `Order.shippingAddress` |
| `Order` | `Payment` | `1` → `0..*` | Association by identity | `Payment.orderId`; at most one successful |
| `ProductFilter` | `ProductSpecification` | `1` → `1` | Creation/dependency | `toSpecification()` |
| `ProductSpecifications` | `ProductSpecification` | `1` → `0..*` | Factory | static methods |
| `SortOption` | `Product` | `1` → `0..*` | Comparator dependency | `Comparator<Product>` |
| `AuthService` | `CurrentUserProvider` | realization | Interface implementation | `implements` |

**Cardinality notes.**

- A `User` may have zero addresses; checkout requires at least one.
- A `Cart` always exists logically for a customer; `CartService` creates it lazily.
- An `Order` must have at least one item and exactly one shipping address.
- An order may have many failed payment attempts but only one successful attempt in practice
  (`isPayable` prevents further payment after success).
- `Payment` and `Review` are stored with identifier references rather than object references to
  avoid cross-aggregate object graphs.

---

## 8. Business rules

| ID | Rule | Enforced in |
| :--- | :--- | :--- |
| BR-01 | A user must have at least one of e-mail or phone. | `User` constructor/`updateProfile` |
| BR-02 | E-mail, if present, must match a valid e-mail format and is stored lower-case. | `User` |
| BR-03 | E-mail and phone are unique across users. | `UniqueIdentifierChecker`, called by `AuthService` and `UserService` |
| BR-04 | A deactivated user cannot log in. | `AuthService#login` |
| BR-05 | At most one address per user is marked default. | `User#addAddress`/`updateAddress` |
| BR-06 | Category name is non-blank; inactive categories are not offered by `CategoryService`. | `Category`, `CategoryService` |
| BR-07 | Product name non-blank; price finite and non-negative; stock non-negative; category required. | `Product` |
| BR-08 | Stock can never become negative. | `Product#adjustStock`/`decreaseStockForPurchase` |
| BR-09 | Only active products can be purchased; requested quantity must be positive and ≤ stock. | `Product#decreaseStockForPurchase`, `Cart`, `CheckoutService` |
| BR-10 | A successful stock deduction increments `salesCount`. | `Product#decreaseStockForPurchase` |
| BR-11 | Only valid, non-null reviews can be attached. | `Product#addReview` |
| BR-12 | Average rating is the mean of valid ratings, or `0.0` when there are none. | `Product#getAverageRating` |
| BR-13 | Rating is an integer from 1 to 5. | `Review` |
| BR-14 | Review comment is non-blank and at most 500 characters. | `Review` |
| BR-15 | A review is allowed only after a `PAID` order containing the product. | `ReviewService`, `OrderQueryService#hasUserPurchasedProduct` |
| BR-16 | Cart owner id is non-blank. | `Cart` |
| BR-17 | Cart quantity is ≥ 1 and never exceeds live stock. | `Cart` |
| BR-18 | Adding an existing product merges quantities, still respecting stock. | `Cart#addItem` |
| BR-19 | Cart total is the sum of unit price × quantity for current items. | `Cart#calculateTotalAmount` |
| BR-20 | An order has a non-blank id/owner, at least one item and a shipping address. | `Order` |
| BR-21 | Order total is computed once from item snapshots and never changes. | `Order` constructor |
| BR-22 | Order status starts `PENDING_PAYMENT`; only a pending order is payable. | `Order` |
| BR-23 | A paid or cancelled order cannot transition to paid again. | `Order#markAsPaid` |
| BR-24 | Payment amount is finite and non-negative. | `Payment` |
| BR-25 | A successful payment cannot later be failed or marked successful again. | `Payment#markSuccess`/`markFailed` |
| BR-26 | A declined or mismatched payment leaves the order pending and allows a retry as a new payment. | `PaymentService` |
| BR-27 | All address fields are non-blank; addresses are immutable and identified by `id`. | `Address` |
| BR-28 | A cart item has a non-null product and quantity ≥ 1. | `CartItem` |
| BR-29 | An order item stores a historical snapshot: product id, name, unit price and quantity. | `OrderItem`, `CheckoutService` |
| BR-30 | Filter prices are finite/non-negative, min ≤ max, and rating is 1–5 when supplied. | `ProductFilter` |
| BR-31 | Search query is non-blank and at most 100 characters; search is case-insensitive over name/brand/description. | `ProductCatalogService#searchProducts` |
| BR-32 | Only active products appear in catalog reads. | `ProductCatalogService` |
| BR-33 | Administrative operations require an `ADMIN` session. | `ProductManagementService`, `ProductInventoryService`, `OrderQueryService` |
| BR-34 | Customers can only read their own orders. | `OrderQueryService#getMyOrderDetails` |
| BR-35 | Payment confirmation requires the gateway's confirmed amount to equal the order total. | `PaymentService#verifyGatewayCallback` |
| BR-36 | All order items are validated for availability before any stock is deducted, so a failure cannot leave a partially updated inventory. | `PaymentService#verifyGatewayCallback` |

---

## 9. State models

### 9.1 Order lifecycle

```text
PENDING_PAYMENT --markAsPaid()--> PAID
PENDING_PAYMENT --(reserved)----> CANCELLED
PAID  --(no transition)----------|
CANCELLED --(no transition)------|
```

`isPayable()` is true only for `PENDING_PAYMENT`. Payment is rejected for any other state.

### 9.2 Payment lifecycle

```text
PENDING --markSuccess(reference)--> SUCCESS
PENDING --markFailed(reason)------> FAILED
SUCCESS --(terminal)--------------|
FAILED  --(terminal for this attempt; retry creates a new Payment)
```

### 9.3 Account / catalog lifecycle

- `User.active`: `true` initially; `deactivate()` blocks login; `activate()` restores.
- `Category.active` and `Product.active`: `true` initially; deactivation hides the item from
  customer reads and blocks purchase; reactivation is available on the entity.

---

## 10. Invariant and error model

| Situation | Exception | Message intent |
| :--- | :--- | :--- |
| Missing/invalid constructor data | `IllegalArgumentException` | Explain the violated field/rule |
| Invalid user input in a use case | `IllegalArgumentException` | Actionable validation message |
| Missing entity (product/order/address) | `IllegalArgumentException` | Entity and id are named |
| Illegal state transition | `IllegalStateException` | State and reason are named |
| Unauthenticated access | `IllegalStateException` | "Authentication required" |
| Non-admin access to admin operation | `IllegalStateException` | "Administrator privileges required" |
| Ownership violation | `IllegalStateException` | "does not belong to your account" |

The CLI catches exceptions at the application shell boundary and prints `[ERROR]: <message>`, so a
failed command never terminates the session.

---

## 11. Model-layer dependency rule

```text
org.example.model          -> java.* only
org.example.repository     -> model
org.example.security       -> model
org.example.service        -> model, repository, security
org.example.cli            -> model, service, security
org.example                -> all layers (composition root and entry point)
```

No arrow points from `model` to an outer layer. The domain has no repository, service, console or
framework dependency. This is verified by inspecting imports and by the Maven compile/test run.

---

## 12. Assumptions and reconciliation notes

1. **Phase naming.** The course PDF in this workspace is titled “Phase 2” and asks for system
   modeling, SOLID and Git workflow. The requested “Phase 1, Part 2” domain-model deliverables are
   also satisfied here; the implementation already contains the Phase 1 functionality.
2. **User stories.** The original story list is not stored in the repository. `US-01`–`US-36` in
   [`traceability.md`](traceability.md) are reconstructed from the actual menu labels in
   `ConsoleApp` and the implemented use cases. They are traceability aids, not new requirements.
3. **Cancellation.** `OrderStatus.CANCELLED` exists and is filterable by administrators, but no
   cancellation use case is exposed. This is recorded as a limitation, not silently implemented.
4. **Money type.** Amounts use `double` to preserve Phase 1 behaviour and the public API. A
   production system should use `BigDecimal`; this is a documented limitation.
5. **Persistence.** The assignment requires in-memory storage only. Repository interfaces exist to
   satisfy DIP/SOLID; they are not an external storage layer and add no database.
6. **Password recovery.** The Phase 1 recovery flow accepts the registered identifier and a new
   password without an out-of-band verification step. It is retained for compatibility and
   documented as a security limitation.
