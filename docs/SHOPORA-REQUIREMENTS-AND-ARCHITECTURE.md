# Shopora Requirements and Architecture Review

**Status:** Draft for owner review. No application code has been generated.

## 1. Product summary

Shopora is a single-vendor Indian fashion commerce platform for clothing across age groups, plus footwear and accessories. The launch experience is English-only, responsive, and supports guest shopping and checkout. The architecture should allow additional languages later.

### Confirmed business decisions

- Market/currency: India, INR (₹); all suggested categories, footwear, and accessories.
- Store operations: Central Shopora operation with role-based administration.
- Customer access: Guest browsing and checkout. Guest order access uses an expiring, single-purpose emailed link and one-time verification code; no account creation is required after checkout.
- Authentication: Email/password and Google OAuth, email verification, time-limited password reset, strong password hashing, JWT authentication, login rate limits, and role-based admin authorization.
- Payments: Razorpay and COD. Razorpay payments are confirmed server-side. COD is restricted to provider-supported, admin-configured PIN codes, has configurable charges and maximum order value, and can be enabled or disabled by the Super Admin. COD payment remains `PENDING` until delivery and cash collection are confirmed.
- GST: Admin enters the final GST-inclusive customer price. GST rates are configurable per product or applicable category. Checkout and invoices show taxable value and GST separately.
- Delivery: Shiprocket serviceability checked by PIN code before checkout. Use Shiprocket rates and delivery estimates by default, with admin-configured flat/PIN-code rates, free-shipping thresholds, promotions, and fallback rates. Show unavailable locations clearly. COD charges appear separately.
- Fulfilment: Automatically create shipments when orders are ready for dispatch, generate labels/AWBs, sync tracking events, and retain shipment history. Admins can choose/change couriers, cancel eligible shipments, and manually manage shipment details as a fallback.
- Returns: Request within 7 days of delivery. Items must be unused, unwashed, and have original tags and packaging. Innerwear and hygiene-sensitive products are excluded except for defective, damaged, or incorrectly delivered items. Refund after inspection. Shopora pays return shipping for defective/damaged/incorrect items; customer pays for other eligible returns.
- Exchanges: Same-product size/color exchanges within the 7-day window, subject to approval and available stock. If the replacement is unavailable, offer return/refund. Collect additional price before shipping, or refund a lower price difference. Razorpay difference refunds go to the original method; COD refunds use bank transfer/UPI.
- Cancellation: Customer cancellation is available before dispatch. After dispatch, use the return process. Admin cancellations require a reason and timestamp.
- Inventory: Razorpay unpaid reservations last 15 minutes and then release automatically. COD stock is deducted on Order Manager confirmation and restored for cancellation before dispatch. Record all inventory movements and enforce transactional stock checks.
- Notifications: Email and SMS for customer lifecycle/order events. Provider selection occurs in architecture planning behind provider-independent interfaces. Support ticket email notifications are required.
- Media: Multiple product images in S3, primary/gallery ordering, upload validation, optimized thumbnails. Product video is deferred.
- Reviews: Verified-purchase reviews after delivery, one per customer/product, 1–5 stars and written feedback; customers may edit/delete. Admin moderation with history; display rating averages/counts.
- Support: Website form, unique ticket number, optional order link, customer status tracking, Support Manager assignment/responses/closure, conversation history. Statuses: `OPEN`, `IN_PROGRESS`, `WAITING_FOR_CUSTOMER`, `RESOLVED`, `CLOSED`.
- Hosting/source: Nuxt frontend on Vercel, GitHub-connected deployments, S3 media. Spring Boot and PostgreSQL providers are undecided and will be evaluated during architecture planning.

### Admin roles

| Role | Scope |
|---|---|
| Super Admin | Full access; creates/deactivates admin accounts and assigns roles; manages settings and reports |
| Product Manager | Products, categories, images, pricing, and inventory |
| Order Manager | Orders, shipping, cancellations, returns, refunds, and COD confirmation/collection |
| Support Manager | Customer/order context needed for support, ticket assignment, responses, and closure |

Restrict sensitive operations such as refunds, GST settings, and payment configuration. Audit important administrative actions.

## 2. Functional scope

### Customer storefront

- Homepage with navigation, search suggestions, categories, campaigns, new/trending/best-selling products, recommendations, and recently viewed items.
- Dynamic categories/subcategories for men, women, kids, baby, teens, ethnic/western, sportswear, winter wear, footwear, and accessories. Admin-managed age groups and categories.
- Search by product, brand, and category; PostgreSQL search initially, with an abstraction that can later use OpenSearch/Elasticsearch.
- Product listing filters: category, age group, gender, brand, price, size, color, fabric, discount, rating, stock. Sorting by price, arrivals, sales, rating, and discount.
- Product details with gallery, description, GST-inclusive price, variants/SKUs, stock, size guide, PIN serviceability, delivery estimate, reviews, return rules, and related items.
- Cart, wishlist, coupons, account/profile/address management, guest checkout, order tracking, invoices, cancellation, return, exchange, and support tickets.

### Checkout and money rules

- Backend recalculates inventory, discounts, GST, shipping, COD fee, and payable total; client-submitted amounts are never authoritative.
- Checkout checks delivery serviceability and shows shipping/estimate and all charges before confirmation.
- Razorpay payment order is created by backend. Verify signature/webhook server-side; idempotently handle duplicate and delayed callbacks. Never expose secrets in browser or mark paid from an unverified browser response.
- COD creates an order in `PENDING_CONFIRMATION`; Order Manager confirms/rejects with reason. After confirmation, deduct inventory and proceed to fulfilment. COD payment is `PENDING` until cash collection on delivery.
- Razorpay refunds return to original payment method. COD refund requires customer-provided bank/UPI details and admin approval. Track full/partial refund states and transaction references.
- Order state and payment state remain separate.

### Admin console

- Product/category/brand/variant/SKU/price/inventory/media management.
- Order, shipping, COD confirmation/collection, return/exchange/refund, review moderation, support ticket, coupon/campaign, and customer management.
- Dashboard reports for sales, orders, customers, product stock, pending COD collections, payment channels, refunds, trends, and best sellers.
- Configurable shipping/COD/GST/business settings with authorization and audit trail.

## 3. Proposed system architecture

```mermaid
flowchart LR
  Browser[Customer or Admin Browser] --> Nuxt[Nuxt 4 SSR / Vercel]
  Nuxt --> API[Spring Boot REST API / Java 21]
  API --> DB[(PostgreSQL + Flyway)]
  API --> S3[(AWS S3 product media)]
  API --> RP[Razorpay]
  RP --> API
  API --> SR[Shiprocket]
  SR --> API
  API --> Notify[Email and SMS provider adapters]
  API --> Google[Google OAuth]
```

**Recommendation:** Start with a modular monolith in Spring Boot, organized by domain (identity, catalog, inventory, cart, checkout, orders, payments, shipping, returns, reviews, support, notifications, admin). It keeps deployment and transactions manageable for a single-vendor launch while preserving module boundaries for later extraction. Nuxt is a separate SSR frontend. Use versioned REST endpoints (`/api/v1`).

Use PostgreSQL transactions and row-level locking/conditional updates for stock changes. Keep external calls (Razorpay, Shiprocket, email/SMS, S3) behind interfaces and isolate them from database transactions using an outbox/event retry pattern where reliable delivery matters. Verify provider webhooks, persist idempotency keys, and reconcile payment/shipment states. Store secrets only in hosting secret managers/environment configuration.

### Authentication/session recommendation for approval

Use short-lived access JWTs and rotating, revocable refresh tokens in Secure, HttpOnly, SameSite cookies. For guest order access, issue a random expiring one-purpose token and require an OTP sent to the checkout email before exposing order data. Keep admin authentication and authorization stricter with role checks and audit events.

## 4. Initial database design

Use UUID primary keys, UTC timestamps, `numeric` for money, ISO currency codes, soft deletion where audit/history requires it, and Flyway migrations. Store money in INR with explicit rounding rules. Snapshot product title/SKU/variant/price/GST data into order items so past orders remain accurate after catalog changes.

| Domain | Principal tables and relationships |
|---|---|
| Identity | `users`, `roles`, `user_roles`, `refresh_tokens`, `email_verification_tokens`, `password_reset_tokens`, `addresses`; one user has multiple roles/addresses |
| Catalog | `categories` (parent_id tree), `age_groups`, `brands`, `products`, `product_images`, `product_variants`, `product_attributes`; product has category/brand and variants, each variant has unique SKU |
| Inventory | `inventory` keyed by variant, `inventory_reservations`, `inventory_movements`; reservation expiry and movement reference order/actor |
| Shopping | `carts`, `cart_items`, `wishlists`, `wishlist_items`, `coupons`, `coupon_usage`; guest cart keyed by secure opaque identifier |
| Orders | `orders`, `order_items`, `order_status_history`, `addresses` snapshot; separate order and payment status, guest email/phone, totals and GST snapshot |
| Payments | `payments`, `payment_transactions`, `refunds`, `cod_collections`; provider IDs/idempotency keys unique; COD collection links to payment/order |
| Shipping | `shipments`, `shipment_events`, `serviceable_pincodes`, `shipping_rules`; provider reference/AWB, courier, charges, estimates and event history |
| Returns/exchanges | `return_requests`, `return_items`, `exchange_requests`, `exchange_adjustments`, `inspection_records`; links to original and replacement variants |
| Engagement | `product_reviews`, `review_moderation_history`, `review_votes`, `notifications`, `support_tickets`, `support_messages` |
| Governance | `admin_audit_logs`, configurable `store_settings`; audit actor/action/target/reason and before/after data with sensitive fields redacted |

Important constraints/indexes: unique user email, role code, category slug, brand slug, SKU, provider transaction ID, order number, ticket number, and one review per eligible customer/product. Index product search/category/availability, order customer/status/created time, shipment tracking references, and reservation expiry. Use checks for nonnegative quantities/amounts and valid enum states. Avoid storing raw card data or provider secrets.

## 5. API outline (proposed; contract approval required)

All endpoints use JSON, validation, pagination, consistent error envelopes, and authenticated/role guards as appropriate.

| Area | Example endpoints |
|---|---|
| Auth | `POST /api/v1/auth/register`, `/login`, `/google`, `/refresh`, `/logout`, `/verify-email`, `/password/forgot`, `/password/reset` |
| Catalog | `GET /api/v1/categories`, `/products`, `/products/{slug}`, `/search/suggestions`; query filters and sort on product listing |
| Guest/customer | `POST /api/v1/guest/order-access/request-code`, `/verify-code`; authenticated `GET /me`, `GET/POST /me/addresses` |
| Cart/wishlist | `GET/POST /api/v1/cart/items`, `PATCH/DELETE /cart/items/{id}`, `GET/POST/DELETE /wishlist/items` |
| Checkout | `POST /api/v1/checkout/quote` (PIN, coupon, payment method; server-calculated totals), `POST /checkout/orders` |
| Payments | `POST /api/v1/payments/razorpay/order`, `POST /payments/razorpay/verify`, `POST /webhooks/razorpay` |
| Shipping | `GET /api/v1/shipping/serviceability?pinCode=...`, `POST /admin/orders/{id}/shipment`, `POST /webhooks/shiprocket` |
| Orders | `GET /api/v1/orders`, `GET /orders/{id}`, `POST /orders/{id}/cancel`, `POST /orders/{id}/returns`, `/exchanges` |
| Reviews/support | `GET/POST /api/v1/products/{id}/reviews`, `/support/tickets`, `GET /support/tickets/{number}` |
| Admin | `/api/v1/admin/products`, `/categories`, `/orders`, `/returns`, `/refunds`, `/cod`, `/settings`, `/reports`, `/audit-logs` |

The checkout quote response should itemize subtotal, discount, taxable value, GST, shipping, COD fee, payable total, provider serviceability, and estimated delivery. Order creation revalidates all values and inventory. OpenAPI/Swagger documents the final schemas, errors, permissions, idempotency behavior, and webhook contracts.

## 6. Status model recommendations

- Order: `PENDING_PAYMENT`, `PENDING_CONFIRMATION`, `CONFIRMED`, `PROCESSING`, `PACKED`, `SHIPPED`, `OUT_FOR_DELIVERY`, `DELIVERED`, `CANCELLED`, `RETURN_REQUESTED`, `RETURNED`, `RTO`.
- Payment: `PENDING`, `PROCESSING`, `PAID`, `FAILED`, `CANCELLED`, `REFUND_INITIATED`, `PARTIALLY_REFUNDED`, `REFUNDED`.
- Shipment, return, exchange, ticket, and refund have independent state histories. Shiprocket events map through an explicit mapping table; unknown provider states are retained without corrupting order state.
- COD: order can be `PENDING_CONFIRMATION` while payment remains `PENDING`; only confirmed cash collection after delivery changes payment to `PAID`.

## 7. Non-functional and security requirements

- Enforce OWASP-aligned input validation, output encoding, secure cookies, CORS allowlists, TLS, rate limits, authorization checks, and safe file upload content/type/size/dimension validation.
- Use BCrypt or Argon2; never log credentials, OTPs, full payment payloads, or sensitive bank data. Encrypt sensitive data at rest/in transit and minimize COD refund bank details retained.
- Verify Razorpay and Shiprocket webhook signatures, protect replay/duplicate delivery with idempotency, and audit privileged state changes.
- Ensure customer access is limited to owned orders; guest links are one-purpose, expiring, and OTP-gated. Apply least privilege to staff roles.
- Add health/readiness endpoints, structured logs, metrics/error monitoring, database backups/restore runbook, and documented retention policies before production.
- Accessibility: semantic HTML, keyboard support, focus states, contrast, form errors. SEO: metadata, canonical product URLs, sitemap, structured product data where suitable.

## 8. Delivery roadmap

1. **Architecture approval and foundation:** repo layout, Nuxt 4 + Spring Boot 3/Java 21 + PostgreSQL, Docker Compose local environment, Flyway, CI, env docs, health checks, OpenAPI shell.
2. **Identity and admin authorization:** email verification/password reset/Google, JWT refresh rotation, roles, audit foundation, guest order access.
3. **Catalog and media:** categories/age groups/brands/products/variants/SKUs, S3 uploads, image validation/thumbnails, search/listing/filter APIs and storefront.
4. **Shopping:** cart, wishlist, coupon rules, pricing/GST calculation, inventory ledger and concurrency-safe reservation services.
5. **Checkout/payments:** serviceability/quote, Razorpay test mode and webhooks, COD eligibility/approval, idempotent order creation and notifications.
6. **Shipping/fulfilment:** Shiprocket adapter, labels/AWBs, courier selection, tracking webhooks, fallback/manual operations.
7. **Post-purchase:** cancellation, returns, inspection, exchanges and price adjustments, Razorpay/COD refunds, reviews, invoices, ticket support.
8. **Admin/reporting:** catalog/order/COD/customer/support/moderation consoles, promotions/settings and role-scoped reports.
9. **Hardening/release:** automated unit/integration/E2E/security/performance checks, observability, backups, deployment runbooks, staging and production readiness.

## 9. Decisions still open for architecture planning

These are intentionally not treated as approved requirements:

1. Spring Boot and PostgreSQL hosting providers, region, backup/restore objectives, and staging/production topology.
2. Email and SMS vendors, templates, OTP delivery/fallback, sender registration and delivery retry policy.
3. Shiprocket account/API details, pickup PIN code, package dimension/weight source, and exact event mapping/serviceability fallback behavior.
4. Legal business details for GST invoices (registered name/address/GSTIN, invoice series, place-of-supply rules), privacy/retention policy, and applicable tax edge cases.
5. Exact order cancellation/refund timing and operational SLA; shipping and COD numeric defaults; return pickup and inspection SLA.
6. Product/age-group seed taxonomy, size chart ownership, image limits/thumbnail variants, coupon defaults, and recommendation logic for launch.
7. Admin MFA requirement, audit log retention, customer data retention/deletion policy, and production monitoring provider.

## 10. Approval requested

Please review this requirements and architecture draft. Confirm approval to proceed to Phase 2, or list changes. No application code should be generated until you approve the requirements/architecture package.
