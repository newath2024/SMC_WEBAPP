# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**TradeJournal** is a Spring Boot trading journal web application for logging trades, reviewing execution quality, tracking analytics, managing billing, and using AI-assisted screenshot import and trade review.

It is in an active transition from a Spring Boot + Thymeleaf monolith toward a **pure REST API backend** (BE/FE separation), where the frontend will be a separate Next.js (or equivalent) client.

## Project Overview

**TradeJournal** is a Spring Boot trading journal web application for logging trades, reviewing execution quality, tracking analytics, managing billing, and using AI-assisted screenshot import and trade review.

It is in an active transition from a Spring Boot + Thymeleaf monolith toward a **pure REST API backend** (BE/FE separation), where the frontend will be a separate Next.js (or equivalent) client.

- **Maven coordinates:** `com.tradejournal:tradejournal`
- **Root Java package:** `com.tradejournal`
- **Current working directory:** `H:\SMC_WEBAPP` (WSL path: `/h/SMC_WEBAPP`)

---

## Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Java 21 |
| Framework | Spring Boot 4.0.3 |
| Web | Spring MVC + Thymeleaf (existing), REST API (new) |
| Persistence | Spring Data JPA |
| Database | SQLite (local), PostgreSQL (prod) |
| Auth | JWT (`io.jsonwebtoken:jjwt 0.12.6`) |
| AI | OpenAI Responses API |
| File Import | Apache POI (`poi-ooxml 5.4.1`) |
| Build | Maven (wrapper included: `mvnw` / `mvnw.cmd`) |

### Key Dependencies
- `spring-boot-starter-webmvc` — REST controllers
- `spring-boot-starter-data-jpa` — persistence
- `spring-boot-starter-thymeleaf` — existing templates (still active)
- `spring-boot-starter-validation` — input validation
- `spring-boot-starter-actuator` — health/readiness endpoints
- `spring-security-crypto` — password hashing (BCrypt), no Spring Security web framework
- `jjwt-api/impl/jackson` — JWT generation and validation
- `postgresql` — production database driver
- `sqlite-jdbc` — local development driver
- `hibernate-community-dialects` — Hibernate SQLite dialect
- `poi-ooxml` — MT5/Excel file parsing

---

## Directory Structure

```
SMC_WEBAPP/
├── src/
│   ├── main/
│   │   ├── java/com/tradejournal/
│   │   │   ├── TradeJournalApplication.java          # Spring Boot entry point
│   │   │   ├── auth/                                 # Authentication & user management
│   │   │   │   ├── controller/AuthController.java   # Thymeleaf page controller
│   │   │   │   ├── controller/ApiAuthController.java # REST auth (login/register/logout/me)
│   │   │   │   ├── domain/User.java
│   │   │   │   ├── repository/UserRepository.java
│   │   │   │   └── service/AuthService.java, UserService.java
│   │   │   ├── trade/                                # Core trade management
│   │   │   │   ├── controller/
│   │   │   │   │   ├── TradeController.java          # Thymeleaf page controller
│   │   │   │   │   ├── ApiTradeController.java        # REST trade endpoints
│   │   │   │   │   ├── TradeImageApiController.java  # Image upload/list/delete
│   │   │   │   │   └── TradeImportApiController.java # MT5 import preview/confirm/cancel
│   │   │   │   ├── domain/Trade.java, TradeImage.java, TradeReview.java, etc.
│   │   │   │   ├── dto/TradeFilterCriteria.java
│   │   │   │   ├── repository/TradeRepository.java, etc.
│   │   │   │   └── service/TradeService.java, TradeImageService.java, etc.
│   │   │   ├── setup/                                # Trading setups management
│   │   │   ├── mistake/                              # Mistake tagging
│   │   │   ├── analytics/                            # Analytics, reports, weekly coach
│   │   │   ├── billing/                              # Subscription, invoices, Stripe webhook
│   │   │   ├── admin/                                # Admin dashboard, user management
│   │   │   ├── settings/                             # User profile and preferences
│   │   │   ├── ai/                                   # AI chart import and trade review
│   │   │   │   ├── controller/TradeChartImportApiController.java
│   │   │   │   ├── integration/TradingViewChartImportService.java
│   │   │   │   └── service/AiTradeReviewService.java
│   │   │   └── shared/
│   │   │       ├── config/
│   │   │       │   ├── DataSourceConfig.java          # Programmatic DB config (PostgreSQL/SQLite)
│   │   │       │   ├── WebConfig.java                 # Static file / uploads serving
│   │   │       │   ├── AdminBootstrapRunner.java      # Auto-creates admin user from env vars
│   │   │       │   ├── TradeRiskBootstrapRunner.java  # Refreshes R multiples on startup
│   │   │       │   └── CorsConfig.java
│   │   │       └── security/
│   │   │           ├── SecurityConfig.java             # CORS + JWT filter registration
│   │   │           ├── JwtAuthFilter.java              # OncePerRequestFilter for JWT validation
│   │   │           └── JwtUtil.java                    # JWT generation and parsing
│   │   └── resources/
│   │       ├── application.yml                       # Shared config (multipart, actuator, jwt, openai)
│   │       ├── application-local.yml                 # Local profile: SQLite, port 8082
│   │       ├── application-prod.yml                  # Prod profile: PostgreSQL, port 8081
│   │       ├── application-local-pg.yml               # Local profile with PostgreSQL
│   │       ├── templates/                            # Thymeleaf HTML templates (27 pages)
│   │       ├── static/css/                           # Per-page CSS files
│   │       ├── static/js/                            # Per-page JavaScript files
│   │       └── static/img/                           # Logo assets (SVG)
│   └── test/
│       └── java/com/tradejournal/
│           ├── service/TradeServiceTest.java, HoldingTimeResolverTest.java, etc.
│           ├── controller/DashboardPeriodIntegrationTest.java, etc.
│           └── domain/TradeTimeFallbackTest.java
├── data/                                              # Local SQLite DB + uploads (git-ignored)
├── Analytics/                                         # (check contents if relevant)
├── mvnw, mvnw.cmd                                      # Maven wrapper (Unix line endings / Windows)
├── pom.xml                                            # Maven build config
├── Dockerfile                                         # Multi-stage Docker build
├── render.yaml                                        # Render.com deployment config
├── run-local.ps1 / run-local.cmd                       # Local run scripts
├── .env.local.example                                 # Environment variable template
├── test_api.http                                      # VSCode REST Client test file
├── test_api.js                                        # Node.js API test runner
├── api_design.md                                      # REST API design specification
├── implementation_plan.md                              # BE/FE separation implementation plan
├── PROJECT_OVERVIEW.md                                 # Detailed project overview (Vietnamese)
├── README.md                                          # Quick start guide
└── .gitattributes / .gitignore
```

---

## Architecture Patterns

### Modular Monolith by Business Domain
Controllers stay thin, persistence remains in repositories, and feature logic is grouped by business domain rather than a global layer-first layout. Packages under `com.tradejournal`:
- `auth` — user accounts, authentication
- `trade` — trade CRUD, images, reviews, import
- `setup` — trading setups
- `mistake` — mistake tagging
- `analytics` — analytics, reports, weekly coach
- `billing` — subscriptions, invoices, webhooks
- `admin` — admin panel
- `settings` — profile and preferences
- `ai` — AI chart import and trade review
- `shared/config` — cross-cutting config
- `shared/security` — JWT utilities and auth filter

### Authentication Architecture
- **JWT-based** (no HttpSession for auth)
- `POST /api/auth/login` and `POST /api/auth/register` return `{ token, user }`
- Client stores token and sends `Authorization: Bearer <token>` header
- `JwtAuthFilter` intercepts all requests, validates JWT, stores resolved `User` in request attribute `"authenticatedUser"`
- Controllers retrieve user via `JwtAuthFilter.getAuthenticatedUser(request)`
- Public paths (no auth required): `/api/auth/login`, `/api/auth/register`, `/webhooks/**`, `/uploads/**`, `/actuator/**`, `OPTIONS`
- **No Spring Security web framework** — only `spring-security-crypto` for BCrypt password hashing

### Database Access
- `DataSourceConfig` (`@Profile("!local")`) programmatically creates a `HikariDataSource`
- Supports `SPRING_DATASOURCE_URL`, `DATABASE_URL`, `postgres://` URLs, or individual host/port/db parts
- SSL mode via `DB_SSL_MODE` env var
- PostgreSQL driver hardcoded for non-local; SQLite uses YAML config via `application-local.yml`

---

## Build Commands

```powershell
# Compile (skip tests)
./mvnw.cmd -DskipTests compile

# Run tests
./mvnw.cmd test

# Run application locally (SQLite, port 8082)
./mvnw.cmd spring-boot:run

# Build jar
./mvnw.cmd clean package -DskipTests

# Build Docker image
docker build -t smc-webapp .
```

### Running Locally
```powershell
# Option 1: run-local.ps1 (loads .env.local into env vars)
.\run-local.ps1

# Option 2: manually
$env:SPRING_PROFILES_ACTIVE = "local"
$env:LOCAL_SERVER_PORT = "8082"
$env:OPENAI_API_KEY = "sk-..."
.\mvnw.cmd spring-boot:run
```
Opens at `http://localhost:8082`.

---

## Environment Variables

### Database
| Variable | Description |
|----------|-------------|
| `SPRING_DATASOURCE_URL` | Full JDBC URL (overrides others) |
| `SPRING_DATASOURCE_USERNAME` | DB username |
| `SPRING_DATASOURCE_PASSWORD` | DB password |
| `DATABASE_URL` | Alternative URL format (Render-style) |
| `SPRING_DATASOURCE_HOST/PORT/DATABASE` | Individual parts |
| `DB_SSL_MODE` | Appends `?sslmode=<value>` to PG connection |

### JWT
| Variable | Default | Description |
|----------|---------|-------------|
| `JWT_SECRET` | `tradejournal-dev-secret-key-must-be-at-least-256-bits-long-change-in-prod` | HMAC-SHA secret |
| `JWT_EXPIRATION_MS` | `86400000` | Token lifetime (24h) |
| `JWT_ALLOWED_ORIGINS` | `http://localhost:5173,http://localhost:3000` | CORS origins |

### OpenAI
| Variable | Default | Description |
|----------|---------|-------------|
| `OPENAI_API_KEY` | — | Required for AI features |
| `OPENAI_BASE_URL` | `https://api.openai.com/v1` | API base URL |
| `OPENAI_TRADE_CHART_MODEL` | `gpt-4.1` | Chart image analysis model |
| `OPENAI_TRADE_REVIEW_MODEL` | `gpt-4.1-mini` | Trade review model |
| `OPENAI_TRADE_CHART_TIMEOUT_SECONDS` | `60` | Chart import timeout |
| `OPENAI_TRADE_REVIEW_TIMEOUT_SECONDS` | `90` | Review generation timeout |

### Billing
| Variable | Description |
|----------|-------------|
| `BILLING_WEBHOOK_SECRET` | Protects `/webhooks/stripe` |

### Admin Bootstrap
| Variable | Description |
|----------|-------------|
| `ADMIN_EMAIL` | Admin user email |
| `ADMIN_USERNAME` | Admin username |
| `ADMIN_PASSWORD` | Admin password |

---

## Profiles

| Profile | DB | Port | Notes |
|---------|-----|------|-------|
| `local` (default) | SQLite `data/trading_journal.db` | `8082` | Local dev, no PostgreSQL needed |
| `local-pg` | PostgreSQL localhost | `8082` | Local dev with PG |
| `prod` | PostgreSQL (env vars) | `8081` | Production on Render |

---

## API Design

See `api_design.md` for the full REST API specification. Summary:

- **Base path:** `/api/**`
- **Auth:** `POST /api/auth/login`, `POST /api/auth/register`, `GET /api/auth/me`, `POST /api/auth/logout`
- **Trades:** CRUD at `/api/trades`, filter params, bulk delete
- **Reviews:** `GET/POST /api/trades/{id}/review`, `POST /api/trades/{id}/ai-review/generate`
- **Images:** `GET/POST/DELETE /api/trades/{id}/images`
- **MT5 Import:** `POST /api/trades/import/mt5/preview|confirm|cancel`
- **Analytics:** `GET /api/analytics`, `GET /api/analytics/reports`, `GET /api/analytics/reports/export`
- **Settings:** `GET /api/settings`, setups, mistakes CRUD
- **Billing:** `GET /api/billing`
- **Admin:** `GET /api/admin/metrics`, `GET /api/admin/users`, `POST /api/admin/users/{id}/toggle-active|upgrade`, `DELETE /api/admin/users/{id}`
- **Webhooks:** `POST /webhooks/stripe`
- **AI Import:** `POST /api/trades/import/tradingview-image`, `POST /api/trades/import/setup-suggestion`

### Error Format
All errors return: `{ "error": "message describing the error" }`

---

## Testing

Tests use **JUnit 5 + Mockito** (via `spring-boot-starter-data-jpa-test` etc.).

```powershell
# Run all tests
./mvnw.cmd test

# Compile only
./mvnw.cmd -DskipTests compile
```

Test files are in `src/test/java/com/tradejournal/`:
- `service/TradeServiceTest.java` — business logic tests with mocks
- `service/HoldingTimeResolverTest.java` — holding time parsing
- `service/ResultResolverTest.java` — trade result resolution
- `service/SetupMatcherTest.java` — setup matching logic
- `service/TradingViewChartImportServiceTest.java` — AI chart import
- `service/WeeklyTradingCoachServiceTest.java` — weekly report generation
- `controller/DashboardPeriodIntegrationTest.java` — integration tests
- `controller/TradeDeleteControllerIntegrationTest.java` — delete flow
- `domain/TradeTimeFallbackTest.java` — trade time fallback logic
- `settings/controller/SettingsControllerTest.java` — settings page tests

`test_api.http` — REST client test file for manual API testing with VSCode REST Client extension.

---

## Docker & Deployment

### Dockerfile (multi-stage)
- Stage 1: `eclipse-temurin:21-jdk-jammy` → builds JAR with Maven
- Stage 2: `eclipse-temurin:21-jre-jammy` → runs JAR
- Creates `/app/data/uploads` directory
- Exposes port `8081` (configurable via `PORT` env var)
- Mount volume: `/app/data` (persists DB + uploads)

### render.yaml
- Web service on Render (Singapore region, free plan)
- Docker runtime
- Managed PostgreSQL (`tradejournal-dbVM`)
- Health check: `GET /login`
- Env vars for DB, `OPENAI_TRADE_REVIEW_MODEL`

---

## Key Conventions

- **Package structure:** Business-domain packages under `com.tradejournal`, not layer-first
- **Controllers are thin:** Logic lives in service classes
- **Repository pattern:** Spring Data JPA repositories for all entities
- **No Spring Security web framework:** Only `spring-security-crypto` for password hashing
- **JWT is stateless with revocation support:** `JwtAuthFilter` validates + checks the in-memory token blacklist on every request; `POST /api/auth/logout` calls `jwtUtil.revokeToken(token)` to blacklist the current token; entries expire automatically at token natural expiry (no stale memory growth)
- **Authenticated user access:** Use `JwtAuthFilter.getAuthenticatedUser(request)` in controllers
- **Admin check:** `UserService.isAdmin(user)` — returns `true` for role "ADMIN"
- **Pro access check:** `UserService.hasProAccess(user)` — plan-based feature gating
- **File uploads:** Stored in `data/uploads/`, served via `WebConfig` at `/uploads/**`
- **AI features gracefully degrade:** App works without `OPENAI_API_KEY`, AI actions fail with error response
- **DB migrations:** `hibernate.ddl-auto: update` — auto-applies schema changes
- **Line endings:** `.gitattributes` enforces LF for source files, CRLF for Windows scripts
- **No linting/formatter** currently configured — code style is implicit

---

## Onboarding Reading Order

1. `README.md` — quick start
2. `pom.xml` — dependencies and build config
3. `src/main/resources/application.yml` — shared config
4. `src/main/java/com/tradejournal/shared/security/JwtAuthFilter.java` — auth flow
5. `src/main/java/com/tradejournal/auth/controller/ApiAuthController.java` — auth endpoints
6. `src/main/java/com/tradejournal/trade/controller/ApiTradeController.java` — trade API
7. `src/main/java/com/tradejournal/analytics/service/AnalyticsService.java` — analytics logic
8. `api_design.md` — full REST API specification
9. `implementation_plan.md` — BE/FE separation plan (in progress)