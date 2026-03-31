# Implementation Plan — SMC Backend (BE/FE Separation)

## Mục tiêu

Chuyển `SMC_WEBAPP` từ Spring Boot + Thymeleaf monolith thành **pure REST backend**:
- Loại bỏ phụ thuộc vào session-based auth → dùng **JWT**
- Expose đủ các API endpoint theo `api_design.md`
- Giữ nguyên business logic hiện có, chỉ thêm/sửa controller layer

**Branch hiện tại:** `nextjs_fe` (đã merge latest `main`)

---

## Các quyết định kiến trúc

| Quyết định | Lựa chọn |
|-----------|----------|
| Authentication | JWT (`Authorization: Bearer <token>`) |
| MT5 Import Preview | HttpSession (giữ nguyên) |
| Scope | Tất cả endpoint còn thiếu |

---

## Phase 1 — JWT Infrastructure

### Thay đổi

#### [MODIFY] pom.xml
- Thêm dependency `io.jsonwebtoken:jjwt-api`, `jjwt-impl`, `jjwt-jackson`

#### [NEW] JwtUtil.java
- `com.tradejournal.shared.security.JwtUtil`
- Methods: `generateToken(userId)`, `validateToken(token)`, `getUserIdFromToken(token)`
- Configurable secret + expiry từ `application.properties`

#### [NEW] JwtAuthFilter.java
- `com.tradejournal.shared.security.JwtAuthFilter` extends `OncePerRequestFilter`
- Đọc `Authorization: Bearer <token>`, validate, set `SecurityContext`
- Skip filter cho: `POST /api/auth/login`, `POST /api/auth/register`, `POST /webhooks/**`

#### [MODIFY] SecurityConfig (hoặc tạo mới)
- Disable CSRF (REST API)
- Permit `/api/auth/**`, `/webhooks/**`
- Require auth cho tất cả còn lại
- Register `JwtAuthFilter`

---

## Phase 2 — Cập nhật Auth Controller

#### [MODIFY] ApiAuthController.java
- `POST /api/auth/login` → trả về `{ token: "...", user: {...} }` thay vì HttpSession
- `POST /api/auth/register` → trả về `{ token: "...", user: {...} }`
- `POST /api/auth/logout` → có thể trả về 200 OK (client tự xóa token)
- `GET /api/auth/me` → đọc userId từ JWT SecurityContext thay vì HttpSession

---

## Phase 3 — Trades REST hoàn chỉnh

#### [MODIFY] ApiTradeController.java (package `com.example.demo.controller` — cần di chuyển sang `com.tradejournal`)
- `PUT /api/trades/{id}` — update trade
- `DELETE /api/trades/{id}` — delete single trade
- `DELETE /api/trades` — bulk delete (body: `{ tradeIds: [...] }`)

#### [NEW] TradeReviewApiController.java
- `GET /api/trades/{id}/review`
- `POST /api/trades/{id}/review`
- `POST /api/trades/{id}/ai-review/generate`

---

## Phase 4 — Trade Images API

#### [NEW] TradeImageApiController.java (package `com.tradejournal.trade.controller`)
- `GET /api/trades/{id}/images`
- `POST /api/trades/{id}/images` — multipart upload
- `DELETE /api/trades/{id}/images/{imageId}`

---

## Phase 5 — MT5 Import REST

#### [NEW] TradeImportApiController.java
- `POST /api/trades/import/mt5/preview` — multipart file
- `POST /api/trades/import/mt5/confirm` — body: `{ previewId }`
- `POST /api/trades/import/mt5/cancel` — body: `{ previewId }`
- Preview vẫn dùng HttpSession

---

## Phase 6 — Bổ sung còn lại

#### [MODIFY] ApiSettingsController.java
- `GET /api/settings` — trả về profile + preferences của user hiện tại

#### [NEW] ApiReportsController.java
- `GET /api/analytics/reports`
- `GET /api/analytics/reports/export?format=csv`

#### [MODIFY] ApiAdminController.java
- `GET /api/admin/users/{id}/trades`
- `GET /api/admin/analytics`

---

## Verification Plan

### Automated
- Chạy `mvnw test` sau mỗi phase để đảm bảo không break existing tests
- Test từng endpoint mới bằng Postman/curl theo `api_design.md`

### Manual
- Login → nhận JWT → gọi `GET /api/auth/me` với `Authorization: Bearer <token>` → xác nhận 200
- Tạo/sửa/xóa trade qua REST
- Upload ảnh → xác nhận file tồn tại trên server
- Import MT5 → preview → confirm → verify trades được tạo
