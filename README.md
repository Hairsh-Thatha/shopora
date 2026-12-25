# Shopora

Shopora is an Indian single-vendor fashion commerce platform. This repository contains a Nuxt 4 storefront prototype and a Java 21 Spring Boot API with PostgreSQL/Flyway and local Docker Compose configuration.

## Prerequisites

- Node.js 22.21 or newer
- Java 21 for the backend
- Docker Desktop for the local PostgreSQL/API Compose workflow

## Frontend

Run npm install, then npm run dev. Nuxt starts at http://localhost:3000. Set NUXT_PUBLIC_API_BASE to change the API base URL. Vercel can deploy this Nuxt application from the repository root.

## Backend and database

Copy .env.example to .env, then run docker compose up --build. The API listens on http://localhost:8080; its health endpoint is GET /api/v1/health. Actuator health is at /actuator/health. Flyway applies versioned migrations at startup. Mailpit captures local verification messages at http://localhost:8025.

## Local customer accounts

With the Compose services running, create an account from the storefront's Account dialog. Open the Mailpit inbox at http://localhost:8025, open the verification email, and follow its link. Then sign in through the Account dialog. Passwords are stored as BCrypt hashes; verification links expire after 24 hours and can only be used once. Verified sign-in returns a short-lived JWT. The account menu opens `/account`, where customers can view and edit their name and email verification status. `/account/orders` is account scoped and displays order summaries.

The current session token is kept in browser local storage so account pages survive a reload; sign out removes it. The token expires after 15 minutes, and refresh-token rotation is not implemented yet. The order tables and read APIs exist, but checkout and order creation are not implemented, so a new account will show an empty order history.

## Admin inventory

Inventory management is available at `/admin/inventory` to users with the `PRODUCT_MANAGER` or `SUPER_ADMIN` role. It supports adding or removing available units, optional audit notes, and a per-variant stock history. Removing more units than are available is rejected; reserved units cannot be removed through this adjustment screen.

The local Docker Compose profile creates two verified accounts on first startup when their emails are not already present. Their fixed local user IDs are:

| Role | Email / login | Password | User ID |
| --- | --- | --- | --- |
| Super Admin | `admin@shopora.local` | `Shopora-Local-Admin-2026!` | `7f04d5e0-4f86-4c1b-9b05-bc565f46a001` |
| Product Manager | `product.manager@shopora.local` | `Shopora-Local-Product-2026!` | `7f04d5e0-4f86-4c1b-9b05-bc565f46a002` |

These credentials are for local development only. You can override them in `.env`; bootstrap can be disabled with `APP_LOCAL_ADMIN_BOOTSTRAP_ENABLED=false`. The local bootstrap never overwrites a password or role when an account with that email already exists.

For another local account, grant a role directly in PostgreSQL (replace the email with the verified account):

```powershell
docker compose exec postgres psql -U shopora -d shopora -c "INSERT INTO user_role (user_id, role_id) SELECT u.id, r.id FROM app_user u CROSS JOIN app_role r WHERE u.email = 'admin@example.com' AND r.code = 'PRODUCT_MANAGER' ON CONFLICT DO NOTHING;"
```

Products and variants also need to exist before they appear in the inventory screen; product/variant management is a separate pending admin module.

Mailpit is for local development only. A production email/SMS provider, Google OAuth credentials, refresh-token rotation, and password reset flow are still pending.

For local development without Docker, start PostgreSQL separately, configure the database environment variables, then run gradle bootRun from backend using Gradle 8.5 or newer.

The Gradle build targets Java 21. The backend can be built and run through Docker Compose; using host Gradle on Windows may require a compatible Java 21 installation.

## Configuration and security

.env.example lists local configuration names. .env is ignored by Git. Compose's fallback password is for development only; use managed secrets and unique credentials outside local development. No payment, OAuth, S3, Shiprocket, email, or SMS credentials are included.

## Foundation scope

- Nuxt 4, Vue 3, TypeScript, and Tailwind CSS 4, with a sample in-memory storefront and bag.
- Java 21 Spring Boot API with email/password registration, email verification, JWT sign-in, and protected customer profile/order read endpoints.
- Flyway schema for users/roles, categories, brands, products/variants, inventory history, and customer order summaries.
- PostgreSQL Compose service and API container definition.

Product search and the storefront bag currently use sample in-memory data. Checkout, order creation, item-level order details, address book, payment, returns, shipment tracking, reviews, support tickets, and admin screens are not implemented yet. Sign-in and account profile/order pages are functional against the API.

Google OAuth, refresh-token rotation, password reset, business APIs beyond account access, payments, shipping integrations, admin workflows, and the full customer storefront remain pending.
