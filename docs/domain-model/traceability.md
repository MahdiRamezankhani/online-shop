# Activities, User Stories and Method Traceability

**Companion to:** [`domain-model.md`](domain-model.md)
**Purpose:** show that every activity/action in the application has a concrete domain or service
method, and that every public use case is reachable from the CLI.

> **Source note.** The original Phase 1 user-story document is not stored in this repository. The
> `US-01`–`US-36` identifiers below are reconstructed from the actual menu labels printed by
> `ConsoleApp` (`US-01`…`US-36` appear in the main menu) and from the implemented use cases. They
> are traceability aids; every mapped method exists in the code.

---

## 1. Actors and use-case map

| Actor | Activities |
| :--- | :--- |
| Guest | Account lifecycle (register, login, recover), catalog browsing |
| Customer | Profile/addresses, cart, checkout, payment, order history, verified reviews |
| Administrator | Product lifecycle, inventory, order monitoring |
| Payment gateway (external actor, simulated) | Authorize a charge and return an amount/reference |

---

## 2. Domain stories (activities)

| ID | Activity | Main flow | Participating classes |
| :--- | :--- | :--- | :--- |
| DS-01 | Account lifecycle | Register → validate identifiers → hash password → save user → login → open session → logout/recover | `AuthService`, `User`, `UserRepository`, `PasswordHasher`, `UniqueIdentifierChecker`, `CurrentUserProvider` |
| DS-02 | Profile and address management | View profile → edit profile → add/update/remove address → maintain single default | `UserService`, `User`, `Address` |
| DS-03 | Catalog browsing | List active products → details → search → filter → sort → categories | `ProductCatalogService`, `CategoryService`, `ProductFilter`, `ProductSpecification`, `SortOption`, `ReviewService` |
| DS-04 | Cart management | Add item → change quantity → remove → view totals → clear | `CartService`, `Cart`, `CartItem`, `ProductCatalog` |
| DS-05 | Checkout | Validate cart → preview total → choose address → snapshot items → create order → clear cart | `CheckoutService`, `CartService`, `Order`, `OrderItem`, `Address`, `OrderRepository` |
| DS-06 | Payment | Create pending payment → authorize via gateway → verify amount → deduct stock → mark paid; or fail and retry | `PaymentService`, `PaymentGateway`, `PaymentAuthorization`, `Payment`, `InventoryService`, `Order` |
| DS-07 | Order history | List own orders → view details; admin filters by status | `OrderQueryService`, `OrderRepository`, `Order` |
| DS-08 | Review and rating | Submit review → verify paid purchase → validate content → attach to product → list reviews/average | `ReviewService`, `OrderQueryService`, `Product`, `Review` |
| DS-09 | Product administration | Create/edit/deactivate products with category validation | `ProductManagementService`, `Product`, `CategoryService` |
| DS-10 | Inventory administration | View all stock → adjust stock (never below zero) | `ProductInventoryService`, `Product`, `InventoryService` |
| DS-11 | Order monitoring | List all orders, optionally filtered by status | `OrderQueryService` |

---

## 3. User stories and method mapping

| ID | As a… | I want to… | Service method | Domain methods | CLI entry |
| :--- | :--- | :--- | :--- | :--- | :--- |
| US-01 | Guest | register an account | `AuthService.register` | `User(...)`, `UserRepository.save` | `AccountMenu.register` |
| US-02 | Guest | log in with e-mail or phone | `AuthService.login` | `User.verifyPassword`, `User.isActive` | `AccountMenu.login` |
| US-03 | User | log out | `AuthService.logout` | — | `AccountMenu.logout` |
| US-04 | User | recover/change my password | `AuthService.recoverPassword` | `User.updatePasswordHash` | `AccountMenu.recoverPassword` |
| US-05 | Customer | view my profile | `UserService.getProfile` | `User` getters | `ProfileMenu` → 1 |
| US-06 | Customer | edit my profile | `UserService.updateProfile` | `UniqueIdentifierChecker.check`, `User.updateProfile` | `ProfileMenu` → 2 |
| US-07 | Customer | add/update/remove/list shipping addresses and default | `UserService.addAddress`, `updateAddress`, `removeAddress`, `getUserAddresses` | `User.addAddress`, `updateAddress`, `removeAddress`, `findAddressById`, `Address...` | `ProfileMenu` → 3–6 |
| US-08 | Guest/Customer | view active products | `ProductCatalog.getActiveProducts` | `Product.isActive` | `CatalogMenu` → 1 |
| US-09 | Guest/Customer | view product details and reviews | `ProductCatalog.getProductDetailsForCustomer`, `ReviewService.getPublicReviewsForProduct` | `Product` getters, `Review.toPublicDisplay` | `CatalogMenu` → 2 |
| US-10 | Guest/Customer | search products | `ProductCatalog.searchProducts` | `Product.getName/getBrand/getDescription` | `CatalogMenu` → 3 |
| US-11 | Guest/Customer | filter products | `ProductCatalog.filterProducts` | `ProductFilter.toSpecification`, `ProductSpecification.isSatisfiedBy` | `CatalogMenu` → 4 |
| US-12 | Guest/Customer | sort products | `ProductCatalog.sortProducts` | `SortOption.comparator` | `CatalogMenu` → 5 |
| US-13 | Guest/Customer | view categories | `CategoryService.getActiveCategories` | `Category.isActive` | `CatalogMenu` → 6 |
| US-14 | Guest/Customer | view products of a category | `ProductCatalog.getProductsByCategory` | `CategoryService.getCategoryById`, `Product.getCategory` | `CatalogMenu` → 7 |
| US-15 | Customer | view my cart and totals | `CartService.getMyCart` | `Cart.getItems`, `calculateTotalAmount` | `CartMenu` → 1 |
| US-16 | Customer | add a product to my cart | `CartService.addToCart` | `Cart.addItem`, `Product.isActive/getStockQuantity` | `CartMenu` → 2 |
| US-17 | Customer | change the quantity of a cart item | `CartService.updateQuantity` | `Cart.updateQuantity` | `CartMenu` → 3 |
| US-18 | Customer | remove a cart item | `CartService.removeFromCart` | `Cart.removeItem` | `CartMenu` → 4 |
| US-19 | Customer | clear my cart | `CartService.clearMyCart` | `Cart.clear` | `CartMenu` → 5 |
| US-20 | Customer | preview the system-calculated checkout total | `CheckoutService.previewCheckoutTotal` | `Cart.calculateTotalAmount`, `Product.isAvailableForPurchase` | `CheckoutMenu` → 1 |
| US-21 | Customer | choose a shipping address | `CheckoutService.placeOrder` | `User.findAddressById` | `CheckoutMenu` → 1 |
| US-22 | Customer | place an order | `CheckoutService.placeOrder` | `Order(...)`, `OrderItem(...)`, `Cart.clear`, `OrderRepository.save` | `CheckoutMenu` → 1 |
| US-23 | Customer | pay for an order | `PaymentService.processOrderPayment` | `Payment(...)`, `PaymentGateway.authorize`, `Payment.markSuccess`, `Order.markAsPaid`, `Product.decreaseStockForPurchase` | `CheckoutMenu` → 2 |
| US-24 | Customer | retry a failed payment | `PaymentService.processOrderPayment` (new attempt) | `Order.isPayable`, `Payment(...)` | `CheckoutMenu` → 2 |
| US-25 | Customer | see the payment result/reference | `PaymentService.processOrderPayment` return value | `Payment.getStatus/getGatewayReference` | `CheckoutMenu` output |
| US-26 | Customer | list my orders | `OrderQueryService.getMyOrders` | `Order.getStatus/getTotalAmount` | `OrderMenu` → 1 |
| US-27 | Customer | view my order details | `OrderQueryService.getMyOrderDetails` | `Order.getItems/getShippingAddress` | `OrderMenu` → 2 |
| US-28 | Admin | view all inventory | `InventoryService.getInventoryForAdmin` | `Product` getters | `AdminMenu` → 1 |
| US-29 | Admin | adjust product stock | `InventoryService.adjustStockByAdmin` | `Product.adjustStock` | `AdminMenu` → 2 |
| US-30 | Customer | submit a review and rating | `ReviewService.addReviewAndRating` | `OrderQueryService.hasUserPurchasedProduct`, `Review(...)`, `Product.addReview` | `ReviewMenu` → 1 |
| US-31 | Guest/Customer | view product reviews | `ReviewService.getPublicReviewsForProduct` | `Product.getReviews`, `Review.toPublicDisplay` | `ReviewMenu` → 2 |
| US-32 | Guest/Customer | see a product's average rating | `ProductCatalog` read results | `Product.getAverageRating` | Catalog list/details |
| US-33 | Admin | create a product | `ProductManagement.createProduct` | `CategoryService.getCategoryById`, `Product(...)` | `AdminMenu` → 3 |
| US-34 | Admin | edit a product | `ProductManagement.updateProduct` | `Product.updateDetails` | `AdminMenu` → 4 |
| US-35 | Admin | deactivate a product | `ProductManagement.deactivateProduct` | `Product.deactivate` | `AdminMenu` → 5 |
| US-36 | Admin | monitor orders by status | `OrderQueryService.getAllOrdersForAdmin` | `Order.getStatus` | `AdminMenu` → 6 |

---

## 4. Activity → action → method cross-check

| Activity | Primary actions | Methods that implement them |
| :--- | :--- | :--- |
| DS-01 | Validate identifier, hash, save, authenticate, clear session | `UniqueIdentifierChecker.check`, `PasswordHasher.hash`, `UserRepository.save`, `User.verifyPassword`, `AuthService.login/logout` |
| DS-02 | Read profile, update profile, mutate address list | `UserService.*`, `User.updateProfile/addAddress/updateAddress/removeAddress` |
| DS-03 | Read active products, filter, sort, search, aggregate rating | `ProductCatalogService.*`, `ProductSpecification`, `SortOption`, `Product.getAverageRating` |
| DS-04 | Add/merge, change, remove, total | `Cart.addItem/updateQuantity/removeItem/calculateTotalAmount` |
| DS-05 | Validate availability, preview total, snapshot, persist, clear | `CheckoutService.validateCartForCheckout/placeOrder`, `OrderItem`, `Order`, `OrderRepository.save` |
| DS-06 | Create attempt, authorize, verify, deduct, transition | `PaymentService.processOrderPayment/verifyGatewayCallback`, `PaymentGateway.authorize`, `InventoryService.decreaseStockForPurchase` |
| DS-07 | Read own/all orders, filter | `OrderQueryService.getMyOrders/getMyOrderDetails/getAllOrdersForAdmin` |
| DS-08 | Verify purchase, validate review, attach, list | `OrderQueryService.hasUserPurchasedProduct`, `Review`, `Product.addReview`, `Review.toPublicDisplay` |
| DS-09 | Create, edit, deactivate with category check | `ProductManagementService.*`, `Product.updateDetails/deactivate` |
| DS-10 | List inventory, adjust stock | `ProductInventoryService.*`, `Product.adjustStock` |
| DS-11 | Filter all orders by status | `OrderQueryService.getAllOrdersForAdmin` |

---

## 5. Application-service catalog

The service layer coordinates use cases and owns transactions-by-convention (single-threaded
in-memory). Services depend on ports, never on concrete adapters.

| Class | Responsibility | Key methods |
| :--- | :--- | :--- |
| `AuthService` | Registration, login, logout, recovery, session; implements `CurrentUserProvider` | `register`, `login`, `logout`, `recoverPassword`, `getCurrentUser`, `requireLoggedInUser`, `requireAdminUser` |
| `UniqueIdentifierChecker` | E-mail/phone uniqueness policy | `check(email, phone, excludeUserId)` |
| `UserService` | Profile and address use cases for the current user | `getProfile`, `updateProfile`, `addAddress`, `updateAddress`, `removeAddress`, `getUserAddresses` |
| `CategoryService` | Category creation/read | `createCategory`, `getActiveCategories`, `getCategoryById` |
| `ProductCatalog` / `ProductCatalogService` | Customer read-side catalog | `getActiveProducts`, `getProductDetailsForCustomer`, `requireProduct`, `searchProducts`, `filterProducts`, `sortProducts`, `getProductsByCategory` |
| `InventoryService` / `ProductInventoryService` | Stock view, adjustment, purchase deduction | `requireProduct`, `getInventoryForAdmin`, `adjustStockByAdmin`, `decreaseStockForPurchase` |
| `ProductManagement` / `ProductManagementService` | Admin product lifecycle | `createProduct`, `updateProduct`, `deactivateProduct` |
| `CartService` | Cart use cases for the current customer | `getMyCart`, `addToCart`, `updateQuantity`, `removeFromCart`, `clearMyCart` |
| `CheckoutService` | Checkout use case | `previewCheckoutTotal`, `placeOrder`, private `validateCartForCheckout` |
| `OrderQueryService` | Read-side order queries and purchase verification | `getMyOrders`, `getMyOrderDetails`, `getAllOrdersForAdmin`, `hasUserPurchasedProduct` |
| `PaymentGateway` / `SimulatedPaymentGateway` | Gateway port and deterministic simulator | `authorize(orderId, amount)` |
| `PaymentAuthorization` | Immutable gateway result | record accessors, `approved`, `declined` |
| `PaymentService` | Payment workflow and stock trigger | `processOrderPayment(orderId, gateway)`, compatibility overload `(orderId, boolean)`, private `verifyGatewayCallback` |
| `ReviewService` | Verified-purchase review use cases | `addReviewAndRating`, `getPublicReviewsForProduct` |

---

## 6. Repository, security and presentation collaborators

| Group | Classes | Contract |
| :--- | :--- | :--- |
| Repository ports | `UserRepository`, `CategoryRepository`, `ProductRepository`, `OrderRepository`, `PaymentRepository`, `CartRepository` | `save`, `findById`, aggregate-specific finders, `findAll` |
| In-memory adapters | `InMemoryUserRepository`, `InMemoryCategoryRepository`, `InMemoryProductRepository`, `InMemoryOrderRepository`, `InMemoryPaymentRepository`, `InMemoryCartRepository` | `LinkedHashMap`/`HashMap` storage; `List.copyOf`/`Optional` returns |
| Security ports | `PasswordHasher`, `CurrentUserProvider` | `hash`; `getCurrentUser`, `requireLoggedInUser`, `requireAdminUser` |
| Security adapter | `Sha256PasswordHasher` | Deterministic SHA-256 hex digest, rejects blank input |
| Presentation | `ConsoleApp`, `ConsoleIO`, `AccountMenu`, `ProfileMenu`, `CatalogMenu`, `CartMenu`, `CheckoutMenu`, `OrderMenu`, `ReviewMenu`, `AdminMenu`, `ProductFormatter`, `UserFormatter`, `OrderFormatter` | Menu routing, input parsing, output formatting; no business rules |
| Composition | `ShopApplication`, `Main` | Constructs repositories/services/menus; seeds data; starts CLI |

---

## 7. Coverage check

- **Every CLI top-level option** in `ConsoleApp` maps to a menu class; every sub-option maps to a
  service method listed above.
- **Every service public method** has at least one caller in the CLI or another service; no dead
  public API was added.
- **Every domain public method** is either called by a service, used by another domain method, or
  is an accessor used by the presentation/formatting layer.
- The 36 user stories are covered by the 11 domain activities; no story requires an unimplemented
  method. The only reserved element is `OrderStatus.CANCELLED` (documented limitation).
