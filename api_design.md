# API Design — SMC Trading Journal (BE/FE Separation)

## Tổng quan

Mục tiêu: chuyển Spring Boot monolith thành **pure REST backend** (JSON only), loại bỏ toàn bộ Thymeleaf rendering, để FE (Next.js hoặc tương đương) gọi API.

**Auth mechanism:** **JWT (JSON Web Token)**. Login/Register trả về `accessToken`. FE lưu token và gửi kèm qua header `Authorization: Bearer <token>` với mỗi request. BE không cần HttpSession cho auth.

**Base path:** `/api/**` cho tất cả endpoint người dùng. `/webhooks/**` riêng cho webhook.

**Error format chuẩn (tất cả endpoint):**
```json
{ "error": "message mô tả lỗi" }
```

---

## 1. Authentication — `POST/GET /api/auth`

| # | Method | Path | Status | Mô tả |
|---|--------|------|--------|-------|
| 1 | POST | `/api/auth/login` | ✅ Đã có | Đăng nhập |
| 2 | POST | `/api/auth/register` | ✅ Đã có | Đăng ký |
| 3 | POST | `/api/auth/logout` | ✅ Đã có | Đăng xuất |
| 4 | GET | `/api/auth/me` | ✅ Đã có | Lấy user hiện tại từ session |

**Response `/api/auth/me` và login/register:**
```json
{
  "id": "uuid",
  "username": "string",
  "email": "string",
  "role": "USER | ADMIN"
}
```

> [!NOTE]
> **JWT Flow:** `POST /login` → nhận `accessToken` trong response body → FE lưu vào `localStorage` hoặc `httpOnly cookie` → gửi kèm `Authorization: Bearer <token>` cho mọi request. `GET /api/auth/me` validate token và trả về user info.

---

## 2. Trades — `/api/trades`

### 2.1 Đã có

| # | Method | Path | Mô tả |
|---|--------|------|-------|
| 1 | GET | `/api/trades` | Danh sách trade có filter + stats |
| 2 | GET | `/api/trades/form-data` | Lấy setups + mistake tags cho form tạo trade |
| 3 | POST | `/api/trades` | Tạo trade mới |
| 4 | GET | `/api/trades/{id}` | Chi tiết trade (kèm images + aiReviews) |

### 2.2 Cần bổ sung

| # | Method | Path | Mô tả |
|---|--------|------|-------|
| 5 | PUT | `/api/trades/{id}` | Cập nhật trade |
| 6 | DELETE | `/api/trades/{id}` | Xóa trade |
| 7 | DELETE | `/api/trades` | Xóa hàng loạt (body: `{ tradeIds: [...] }`) |
| 8 | DELETE | `/api/trades?filter=...` | Xóa theo filter (delete-filtered) |

**Query params cho GET `/api/trades`:**
```
view, setup, session, symbol, result, mistake, from (ISO date), to (ISO date)
```

**Response GET `/api/trades`:**
```json
{
  "trades": [...],
  "stats": {
    "tradeCount": 0,
    "winRate": 0.0,
    "totalPnl": 0.0,
    "averageR": 0.0
  }
}
```

**Body POST/PUT `/api/trades`:**
```json
{
  "symbol": "XAUUSD",
  "direction": "LONG | SHORT",
  "result": "WIN | LOSS | BREAKEVEN",
  "pnl": 0.0,
  "rMultiple": 0.0,
  "entryTime": "2026-01-01T09:00:00",
  "exitTime": "2026-01-01T10:00:00",
  "note": "string",
  "setupId": "uuid",
  "mistakeIds": ["uuid"],
  "customMistakes": "string"
}
```

---

## 3. Trade Self-Review — `/api/trades/{id}/review`

| # | Method | Path | Status | Mô tả |
|---|--------|------|--------|-------|
| 1 | POST | `/api/trades/{id}/review` | ❌ Thiếu | Lưu/cập nhật self-review |
| 2 | GET | `/api/trades/{id}/review` | ❌ Thiếu | Lấy review hiện tại |

**Body POST:**
```json
{
  "selfReview": "string",
  "processScore": 0
}
```

---

## 4. Trade AI Review — `/api/trades/{id}/ai-review`

| # | Method | Path | Status | Mô tả |
|---|--------|------|--------|-------|
| 1 | POST | `/api/trades/{id}/ai-review/generate` | ❌ Thiếu | Trigger AI generate review |

**Response:**
```json
{
  "message": "AI Review generated.",
  "review": { ... }
}
```

> [!IMPORTANT]
> AI review hiện chạy synchronous. Nếu timeout vấn đề, cần wrap bằng async job — nhưng tạm thời giữ sync cho phase 1.

---

## 5. Trade Images — `/api/trades/{id}/images`

| # | Method | Path | Status | Mô tả |
|---|--------|------|--------|-------|
| 1 | POST | `/api/trades/{id}/images` | ❌ Thiếu | Upload ảnh cho trade |
| 2 | DELETE | `/api/trades/{id}/images/{imageId}` | ❌ Thiếu | Xóa ảnh |
| 3 | GET | `/api/trades/{id}/images` | ❌ Thiếu | Lấy danh sách ảnh |

**POST multipart/form-data:** field name `file`

**Response GET:**
```json
[
  { "id": "uuid", "url": "/uploads/images/xxx.png", "filename": "chart.png" }
]
```

---

## 6. MT5 Import — `/api/trades/import`

| # | Method | Path | Status | Mô tả |
|---|--------|------|--------|-------|
| 1 | POST | `/api/trades/import/mt5/preview` | ❌ Thiếu | Upload file MT5 → trả về preview |
| 2 | POST | `/api/trades/import/mt5/confirm` | ❌ Thiếu | Confirm import từ preview |
| 3 | POST | `/api/trades/import/mt5/cancel` | ❌ Thiếu | Hủy preview |

**POST preview — multipart/form-data:**
```
file: <xlsx file>
setupName: string (optional)
defaultHtf: string (optional)
defaultLtf: string (optional)
sessionMode: string (optional)
```

**Response preview:**
```json
{
  "previewId": "uuid",
  "trades": [...],
  "duplicateCount": 0,
  "skippedCount": 0,
  "accountLabel": "string"
}
```

> [!NOTE]
> Preview lưu trong **HttpSession** (giữ nguyên). FE cần gửi request kèm cookie/credentials để session còn hiệu lực. `previewId` dùng để validate khi confirm.

---

## 7. AI Chart Import — `/api/trades/import/tradingview-image`

| # | Method | Path | Status | Mô tả |
|---|--------|------|--------|-------|
| 1 | POST | `/api/trades/import/tradingview-image` | ✅ Đã có | Upload chart screenshot → AI phân tích |
| 2 | POST | `/api/trades/import/setup-suggestion` | ✅ Đã có | Tạo setup từ gợi ý AI |

**Response phân tích chart:**
```json
{
  "message": "TradingView screenshot analyzed.",
  "imageCount": 1,
  "analysis": {
    "symbol": "XAUUSD",
    "direction": "LONG",
    "entry": 2650.0,
    "stopLoss": 2640.0,
    "takeProfit": 2670.0,
    "timeframe": "H1",
    "session": "London",
    "result": "WIN",
    "holdingTimeMinutes": 60,
    "setupGuess": "SMC BOS"
  }
}
```

---

## 8. Analytics — `/api/analytics`

| # | Method | Path | Status | Mô tả |
|---|--------|------|--------|-------|
| 1 | GET | `/api/analytics` | ✅ Đã có | Dashboard + Workspace report |
| 2 | GET | `/api/analytics/reports` | ❌ Thiếu | Reports/CSV export endpoint |

**Query params GET `/api/analytics`:**
```
period: TODAY | THIS_WEEK | LAST_WEEK | THIS_MONTH | LAST_MONTH | THIS_YEAR | CUSTOM | ALL
from, to: ISO date (khi period=CUSTOM)
account, symbol, setup: filter tùy chọn
```

**GET `/api/analytics/reports`:**
- Trả về JSON tổng hợp (tương đương trang `/reports` hiện tại)
- Cộng thêm `GET /api/analytics/reports/export?format=csv` để xuất CSV

---

## 9. Settings — `/api/settings`

| # | Method | Path | Status | Mô tả |
|---|--------|------|--------|-------|
| 1 | GET | `/api/settings` | ❌ Thiếu | Lấy thông tin profile + preferences của user hiện tại |
| 2 | POST | `/api/settings/profile` | ✅ Đã có | Cập nhật profile (name, email, timezone, country, avatar) |
| 3 | POST | `/api/settings/preferences` | ✅ Đã có | Cập nhật trading preferences |
| 4 | GET | `/api/settings/setups` | ✅ Đã có | Lấy danh sách setup (kể cả archived) |
| 5 | POST | `/api/settings/setups` | ✅ Đã có | Tạo setup mới |
| 6 | DELETE | `/api/settings/setups/{id}` | ✅ Đã có | Archive setup |
| 7 | GET | `/api/settings/mistakes` | ✅ Đã có | Lấy danh sách mistake tags |
| 8 | POST | `/api/settings/mistakes` | ✅ Đã có | Tạo mistake tag |
| 9 | DELETE | `/api/settings/mistakes/{id}` | ✅ Đã có | Xóa mistake tag |

**Response GET `/api/settings`:**
```json
{
  "user": {
    "id": "uuid",
    "username": "string",
    "email": "string",
    "name": "string",
    "timezone": "string",
    "country": "string",
    "avatarUrl": "string"
  },
  "preferences": {
    "defaultAccount": "string",
    "preferredCurrency": "string",
    "riskUnit": "string",
    "chartTimezone": "string"
  }
}
```

---

## 10. Billing — `/api/billing`

| # | Method | Path | Status | Mô tả |
|---|--------|------|--------|-------|
| 1 | GET | `/api/billing` | ✅ Đã có | Lấy toàn bộ thông tin billing (plan, limits, invoices) |

> [!WARNING]
> Hiện tại invoice data trong `ApiBillingController` đang là **hardcoded mock data**. Cần kết nối với `BillingInvoiceRepository` thực sự khi hoàn thiện.

---

## 11. Webhook — `/webhooks`

| # | Method | Path | Status | Mô tả |
|---|--------|------|--------|-------|
| 1 | POST | `/webhooks/stripe` | ✅ Đã có | Stripe webhook (payment, subscription events) |

> [!IMPORTANT]
> Endpoint này không cần authentication session. Xác thực qua `Stripe-Signature` header và `BILLING_WEBHOOK_SECRET`.

---

## 12. Admin — `/api/admin`

| # | Method | Path | Status | Mô tả |
|---|--------|------|--------|-------|
| 1 | GET | `/api/admin/metrics` | ✅ Đã có | Tổng số users, trades, active users |
| 2 | GET | `/api/admin/users` | ✅ Đã có | Danh sách tất cả users |
| 3 | POST | `/api/admin/users/{id}/toggle-active` | ✅ Đã có | Toggle active/inactive user |
| 4 | POST | `/api/admin/users/{id}/upgrade` | ✅ Đã có | Upgrade user lên PRO |
| 5 | DELETE | `/api/admin/users/{id}` | ✅ Đã có | Xóa user + toàn bộ trades |
| 6 | GET | `/api/admin/users/{id}/trades` | ❌ Thiếu | Xem trades của user cụ thể |
| 7 | GET | `/api/admin/analytics` | ❌ Thiếu | Admin-level analytics overview |
| 8 | GET | `/api/admin/reports` | ❌ Thiếu | Admin reports |

---

## 13. Tóm tắt — Endpoints cần triển khai mới

| # | Method | Path | Priority |
|---|--------|------|----------|
| 1 | PUT | `/api/trades/{id}` | 🔴 Cao |
| 2 | DELETE | `/api/trades/{id}` | 🔴 Cao |
| 3 | DELETE | `/api/trades` (bulk) | 🟡 Trung bình |
| 4 | POST | `/api/trades/{id}/review` | 🔴 Cao |
| 5 | GET | `/api/trades/{id}/review` | 🔴 Cao |
| 6 | POST | `/api/trades/{id}/ai-review/generate` | 🔴 Cao |
| 7 | POST | `/api/trades/{id}/images` | 🔴 Cao |
| 8 | DELETE | `/api/trades/{id}/images/{imageId}` | 🔴 Cao |
| 9 | GET | `/api/trades/{id}/images` | 🔴 Cao |
| 10 | POST | `/api/trades/import/mt5/preview` | 🟡 Trung bình |
| 11 | POST | `/api/trades/import/mt5/confirm` | 🟡 Trung bình |
| 12 | POST | `/api/trades/import/mt5/cancel` | 🟡 Trung bình |
| 13 | GET | `/api/settings` | 🔴 Cao |
| 14 | GET | `/api/analytics/reports` | 🟡 Trung bình |
| 15 | GET | `/api/analytics/reports/export` | 🟢 Thấp |
| 16 | GET | `/api/admin/users/{id}/trades` | 🟡 Trung bình |
| 17 | GET | `/api/admin/analytics` | 🟢 Thấp |

---

## Quyết định đã xác nhận

| # | Quyết định | Lựa chọn |
|---|-----------|----------|
| 1 | Authentication | **JWT** — Login/Register trả về `accessToken`, FE gửi `Authorization: Bearer <token>` |
| 2 | MT5 Import Preview | **HttpSession** — Giữ nguyên, FE gửi credentials kèm request |
| 3 | Scope | Implement tất cả endpoint còn thiếu |

## Kế hoạch implementation

1. **Bước 1 — JWT Infrastructure:** Thêm dependency `jjwt`, tạo `JwtUtil`, `JwtFilter` (filter mọi request), cập nhật `SecurityConfig`
2. **Bước 2 — Cập nhật Auth Controllers:** `ApiAuthController` trả về JWT token thay vì lưu session
3. **Bước 3 — Trades REST hoàn chỉnh:** Thêm PUT/DELETE trade, bulk delete, review endpoints, AI review trigger
4. **Bước 4 — Trade Images API:** Upload/delete/list ảnh
5. **Bước 5 — MT5 Import REST:** Preview/confirm/cancel endpoints mới
6. **Bước 6 — Settings GET, Reports, Admin bổ sung**
