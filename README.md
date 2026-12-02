# Online Shop - Phase 1 Part 2 (Domain Model & Layered Java Implementation)

## 1. Domain Modeling Overview

### 1.1 Entities, Value Objects, and Enumerations
* **Entities (Identity-based lifecycle):**
  * `User`: Represents a registered customer or system administrator, holding profile attributes, active state, and shipping addresses.
  * `Category`: Represents a product classification with active/inactive state management.
  * `Product`: Represents a store item with name, brand, description, unit price, stock quantity, category, images, customer reviews, and active status.
  * `Cart`: Represents a customer's shopping cart managing selected items and system-calculated totals.
  * `Order`: Represents a finalized checkout transaction containing immutable order items, shipping address, total payable amount, and order status.
  * `Payment`: Represents a payment transaction linked to an order, tracking payment status and gateway reference codes.
  * `Review`: Represents a verified customer review and 1-to-5 rating on a purchased product.
* **Value Objects (Attribute-based, immutable):**
  * `Address`: Immutable shipping address details (title, recipient, phone, country, city, street, postal code, default flag).
  * `CartItem`: Pairs a `Product` reference with a positive quantity inside a `Cart`.
  * `OrderItem`: Captures a historical snapshot (`productId`, `productName`, `unitPrice`, `quantity`) at order placement time so past orders remain intact even if a product is edited or deactivated.
  * `ProductFilter`: Encapsulates multi-criteria product filtering rules (category, min/max price, brand, minimum rating, in-stock flag).
* **Enumerations:**
  * `UserRole`: `CUSTOMER`, `ADMIN`
  * `OrderStatus`: `PENDING_PAYMENT`, `PAID`, `CANCELLED`
  * `PaymentStatus`: `PENDING`, `SUCCESS`, `FAILED`
  * `SortOption`: `CHEAPEST`, `MOST_EXPENSIVE`, `NEWEST`, `MOST_POPULAR`, `HIGHEST_RATED`

### 1.2 Class Relationships & Multiplicities

| Source Class | Target Class | Multiplicity | Relationship Type & Direction | Domain Rule Description |
| :--- | :--- | :--- | :--- | :--- |
| `User` | `Address` | `1` to `0..*` | Composition (`User` -> `Address`) | A user can manage multiple shipping addresses in their profile. |
| `User` | `Cart` | `1` to `1` | Association (`Cart` references `userId`) | Each authenticated customer owns a single active shopping cart. |
| `Cart` | `CartItem` | `1` to `0..*` | Composition (`Cart` -> `CartItem`) | A shopping cart contains zero or more line items. |
| `CartItem` | `Product` | `*` to `1` | Association (`CartItem` -> `Product`) | Each cart item references an active product. |
| `Category` | `Product` | `1` to `0..*` | Association (`Product` -> `Category`) | Every product belongs to exactly one valid category. |
| `Product` | `Review` | `1` to `0..*` | Composition (`Product` -> `Review`) | A product aggregates all valid reviews and ratings submitted for it. |
| `User` | `Order` | `1` to `0..*` | Association (`Order` references `userId`) | A customer can place multiple orders over time. |
| `Order` | `OrderItem` | `1` to `1..*` | Composition (`Order` -> `OrderItem`) | An order contains at least one purchased item snapshot. |
| `Order` | `Address` | `*` to `1` | Association (`Order` -> `Address`) | Each order is shipped to a selected address owned by the customer. |
| `Order` | `Payment` | `1` to `0..*` | Association (`Payment` references `orderId`) | An order may have multiple failed payment attempts and at most one successful payment. |

---

## 2. Mermaid UML Class Diagram

```mermaid
classDiagram
    class User {
        -String id
        -String fullName
        -String email
        -String phone
        -String passwordHash
        -UserRole role
        -boolean active
        -LocalDateTime createdAt
        -List~Address~ addresses
        +verifyPassword(String) boolean
        +updatePasswordHash(String) void
        +updateProfile(String, String, String) void
        +addAddress(Address) void
        +updateAddress(String, Address) void
        +removeAddress(String) void
        +activate() void
        +deactivate() void
    }

    class Address {
        <<Value Object>>
        -String id
        -String title
        -String recipientName
        -String phoneNumber
        -String country
        -String city
        -String streetAddress
        -String postalCode
        -boolean defaultAddress
        +withDefault(boolean) Address
        +formatAddress() String
    }

    class Category {
        -String id
        -String name
        -String description
        -boolean active
        +updateDetails(String, String) void
        +activate() void
        +deactivate() void
    }

    class Product {
        -String id
        -String name
        -String brand
        -String description
        -double price
        -int stockQuantity
        -Category category
        -List~String~ imageUrls
        -List~Review~ reviews
        -boolean active
        -int salesCount
        -LocalDateTime createdAt
        +updateDetails(String, String, String, double, int, Category) void
        +adjustStock(int) void
        +decreaseStockForPurchase(int) void
        +addReview(Review) void
        +getAverageRating() double
        +activate() void
        +deactivate() void
    }

    class Review {
        -String id
        -String productId
        -String userId
        -String authorDisplayName
        -String comment
        -int rating
        -LocalDateTime createdAt
        -boolean valid
        +toPublicDisplay() String
    }

    class Cart {
        -String userId
        -Map~String, CartItem~ items
        +addItem(Product, int) void
        +updateQuantity(String, int) void
        +removeItem(String) void
        +clear() void
        +calculateTotalAmount() double
    }

    class CartItem {
        <<Value Object>>
        -Product product
        -int quantity
        +getSubtotal() double
    }

    class Order {
        -String id
        -String userId
        -List~OrderItem~ items
        -Address shippingAddress
        -double totalAmount
        -OrderStatus status
        -LocalDateTime createdAt
        +markAsPaid() void
        +isPayable() boolean
    }

    class OrderItem {
        <<Value Object>>
        -String productId
        -String productName
        -double unitPrice
        -int quantity
        +getSubtotal() double
    }

    class Payment {
        -String id
        -String orderId
        -double amount
        -PaymentStatus status
        -String gatewayReference
        -LocalDateTime timestamp
        +markSuccess(String) void
        +markFailed(String) void
    }

    User "1" *-- "0..*" Address : owns
    User "1" --> "1" Cart : has
    Cart "1" *-- "0..*" CartItem : contains
    CartItem "*" --> "1" Product : refers to
    Category "1" <-- "0..*" Product : belongs to
    Product "1" *-- "0..*" Review : has
    User "1" --> "0..*" Order : places
    Order "1" *-- "1..*" OrderItem : includes
    Order "*" --> "1" Address : ships to
    Order "1" <-- "0..*" Payment : processes
```

---

## 3. Build, Test, and Run Instructions

1. **Run Unit Tests:**
   ```bash
   mvn clean test
   ```
2. **Compile & Run Interactive CLI:**
   ```bash
   mvn compile exec:java -Dexec.mainClass="org.example.Main"
   ```
   Or open `online-shop` in **IntelliJ IDEA** and run `org.example.Main`.
