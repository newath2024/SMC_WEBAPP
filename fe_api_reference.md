# SMC Trading Journal — FE API Reference

**Base URL:** `http://localhost:8082`\
**Auth:** Tất cả endpoint (trừ `/api/auth/login`, `/api/auth/register`) yêu cầu header:
```
Authorization: Bearer <accessToken>
```
**Content-Type mặc định:** `application/json`\
**Error format chuẩn:**
```json
{ "error": "message mô tả lỗi" }
```

> **🔴 = Changed / incorrect in original docs (FE must handle)**
> **🟡 = Minor / informational**

---

## 1. AUTH — `/api/auth`

### `POST /api/auth/register`
Đăng ký tài khoản mới.

**Body:**
```json
{
  "username": "string",
  "email": "string",
  "password": "string (min 8 ký tự)"
}
```
**Response `200 OK`:**
```json
{
  "token": "eyJhbGci...",
  "user": {
    "id": "uuid",
    "username": "string",
    "email": "string",
    "role": "USER",
    "planType": "STANDARD | PRO"
  }
}
```

---

### `POST /api/auth/login`
Đăng nhập, nhận JWT token.

**Body:**
```json
{
  "usernameOrEmail": "string",
  "password": "string"
}
```
**Response `200 OK`:**
```json
{
  "token": "eyJhbGci...",
  "user": {
    "id": "uuid",
    "username": "string",
    "email": "string",
    "role": "USER | ADMIN",
    "planType": "STANDARD | PRO"
  }
}
```

---

### `POST /api/auth/logout`
Đăng xuất (client tự xóa token).

**Response `200 OK`:**
```json
{ "message": "Logged out successfully" }
```

---

### `GET /api/auth/me`
Lấy thông tin user hiện tại từ JWT.

**Response `200 OK`:**
```json
{
  "id": "uuid",
  "username": "string",
  "email": "string",
  "role": "USER | ADMIN",
  "planType": "STANDARD | PRO"
}
```

---

## 2. TRADES — `/api/trades`

### `GET /api/trades`
Lấy danh sách trades (có filter).

**Query params (tất cả optional):**

| Param | Type | Ví dụ |
|-------|------|-------|
| `view` | string | `ai-reviewed`, `table` |
| `setup` | string | `SMC BOS` |
| `session` | string | `LONDON`, `NEW_YORK`, `ASIA` |
| `symbol` | string | `XAUUSD` |
| `result` | string | `WIN`, `LOSS`, `BREAKEVEN` |
| `mistake` | string | tag mistake ID |
| `from` | ISO date | `2025-01-01` |
| `to` | ISO date | `2025-12-31` |

**Response `200 OK`:**
```json
{
  "trades": [
    {
      "id": "uuid",
      "tradeDate": "2025-06-10T08:00:00",
      "entryTime": "2025-06-10T08:00:00",
      "exitTime": "2025-06-10T12:00:00",
      "accountLabel": "ICMarkets",
      "symbol": "XAUUSD",
      "direction": "BUY | SELL",
      "htf": "H4",
      "ltf": "M15",
      "entryPrice": 2650.0,
      "stopLoss": 2635.0,
      "initialStopLoss": 2635.0,
      "initialStopLossConfirmed": true,
      "takeProfit": 2685.0,
      "exitPrice": 2680.0,
      "positionSize": 0.1,
      "mt5PositionId": null,
      "result": "WIN | LOSS | BREAKEVEN",
      "pnl": 125.5,
      "rMultiple": 2.0,
      "rMultipleSource": "EXACT",
      "rMultipleSourceLabel": "Exact",
      "riskStopLoss": 2635.0,
      "exactRiskBasis": true,
      "knownRMultiple": true,
      "exactRMultiple": true,
      "estimatedRMultiple": false,
      "session": "LONDON",
      "estimatedHoldingMinutes": null,
      "estimatedLtfCandlesHeld": null,
      "sessionGuess": null,
      "sessionConfidence": null,
      "exactHoldingMinutes": 240,
      "holdingMinutes": 240,
      "ltfMinutes": 15,
      "equivalentCandles": 16.0,
      "holdingMinutesSourceLabel": "Exact",
      "sessionSourceLabel": "Exact",
      "importedFromMt5": false,
      "note": "string",
      "createdAt": "2025-06-10T12:05:00",
      "updatedAt": "2025-06-10T12:05:00",
      "setup": {
        "id": "uuid", "name": "SMC BOS", "description": "string", "active": true
      },
      "setupName": "SMC BOS",
      "mistakes": [
        { "id": "uuid", "name": "FOMO", "code": "FOMO", "description": "string" }
      ],
      "user": {
        "id": "uuid", "username": "string", "email": "string"
      }
    }
  ],
  "stats": {
    "tradeCount": 42,
    "winRate": 61.9,
    "totalPnl": 1250.0,
    "averageR": 1.8
  }
}
```

---

### `GET /api/trades/form-data`
Lấy data cho form tạo/sửa trade (setups + mistake tags).

**Response `200 OK`:**
```json
{
  "setups": [
    {
      "id": "uuid",
      "name": "string",
      "description": "string",
      "active": true,
      "createdAt": "2025-06-10T12:00:00",
      "updatedAt": "2025-06-10T12:00:00",
      "user": { "id": "uuid", "username": "string", "email": "string" }
    }
  ],
  "mistakeTags": [
    {
      "id": "uuid",
      "name": "string",
      "code": "CODE",
      "description": "string",
      "active": true,
      "createdAt": "2025-06-10T12:00:00",
      "updatedAt": "2025-06-10T12:00:00"
    }
  ]
}
```

---

### `POST /api/trades`
Tạo trade mới.

> 🔴 **CHANGE:** `setupId` is **required**. The request will fail with `400 Setup is required` if `setupId` is missing or blank.

**Body:**
```json
{
  "symbol": "XAUUSD",
  "direction": "BUY | SELL",
  "result": "WIN | LOSS | BREAKEVEN",
  "pnl": 125.5,
  "rMultiple": 2.0,
  "entryTime": "2025-06-10T08:00:00",
  "exitTime": "2025-06-10T12:00:00",
  "entryPrice": 2650.0,
  "exitPrice": 2680.0,
  "stopLoss": 2635.0,
  "takeProfit": 2685.0,
  "positionSize": 0.1,
  "htf": "H4",
  "ltf": "M15",
  "session": "LONDON",
  "accountLabel": "ICMarkets",
  "note": "string",
  "setupId": "uuid",
  "mistakeIds": ["uuid1", "uuid2"],
  "customMistakes": "string"
}
```
**Response `200 OK`:** Trade object (same shape as GET list item)

---

### `GET /api/trades/{id}`
Lấy chi tiết trade (kèm images + reviews).

**Response `200 OK`:**
```json
{
  "trade": { /* full trade object */ },
  "images": [
    { "id": "uuid", "imageUrl": "/uploads/images/uuid-chart.png", "imageType": "ENTRY | EXIT | OVERVIEW" }
  ],
  "review": { /* review object or null */ }
}
```

---

### `PUT /api/trades/{id}`
Cập nhật trade.

> 🔴 **CHANGE:** `setupId` is **required** — same as POST.

**Body:** Giống POST (truyền `setupId` bắt buộc)
**Response `200 OK`:** Trade object đã cập nhật

---

### `DELETE /api/trades/{id}`
Xóa một trade.

> 🔴 **CHANGE:** Response does NOT include `deletedIds`.
> Returns `{ "message": "Trade deleted" }` only.

**Response `200 OK`:**
```json
{ "message": "Trade deleted" }
```

---

### `DELETE /api/trades`
Xóa nhiều trades (bulk).

> 🔴 **CHANGE:** Response format differs — returns `deleted` integer count, not `deletedIds` array.
> Returns `{ "message": "Deleted N trades", "deleted": N }`

**Body:**
```json
{ "tradeIds": ["uuid1", "uuid2"] }
```
**Response `200 OK`:**
```json
{ "message": "Deleted 2 trades", "deleted": 2 }
```

---

## 3. TRADE REVIEW — `/api/trades/{id}/review`

### `GET /api/trades/{id}/review`
Lấy self-review của trade.

> 🟡 **CHANGE:** Returns empty object `{}` instead of `404` when no review exists.

**Response `200 OK`:**
```json
{
  "id": "uuid",
  "followedPlan": true,
  "hadConfirmation": true,
  "respectedRisk": true,
  "alignedHtfBias": true,
  "correctSession": true,
  "correctSetup": true,
  "correctPoi": true,
  "hadFomo": false,
  "enteredBeforeNews": false,
  "entryTimingRating": 4,
  "exitQualityRating": 4,
  "wouldTakeAgain": true,
  "postTradeReview": "string",
  "lessonLearned": "string",
  "qualityScore": 87,
  "preTradeChecklist": null,
  "improvementNote": null,
  "aiModel": null,
  "aiSummary": null,
  "aiImprovementsJson": null,
  "aiStrengthsJson": null,
  "aiWeaknessesJson": null,
  "aiSuggestedMistakeTagsJson": null,
  "aiConfidence": null,
  "aiProcessScore": null,
  "aiGeneratedAt": null,
  "createdAt": "2025-06-10T15:00:00",
  "updatedAt": "2025-06-10T15:00:00",
  "trade": { "id": "uuid", "symbol": "XAUUSD" }
}
```

> **🟡 Note:** Returns `{}` (empty object) instead of `404` when no review exists yet.

---

### `POST /api/trades/{id}/review`
Lưu hoặc cập nhật self-review.

**Body:**
```json
{
  "followedPlan": true,
  "hadConfirmation": true,
  "respectedRisk": true,
  "alignedHtfBias": true,
  "correctSession": true,
  "correctSetup": true,
  "correctPoi": true,
  "hadFomo": false,
  "enteredBeforeNews": false,
  "entryTimingRating": 4,
  "exitQualityRating": 4,
  "wouldTakeAgain": true,
  "postTradeReview": "string",
  "lessonLearned": "string"
}
```
**Response `200 OK`:** Review object

---

## 4. AI REVIEW — `/api/trades/{id}/ai-review`

### `POST /api/trades/{id}/ai-review/generate`
Trigger AI generate review (chạy synchronous, cần OpenAI key).

**Body:** (không cần)

> 🔴 **CHANGE:** Response fields do NOT match original docs.
> - `classification` field is NOT present
> - Field is `summary` (not `aiSummary`)
> - Field is `suggestedMistakeTags` (not `aiMistakeTags`)
> - No `qualityScore` — only `processScore`
> - Additional `state` field returned

**Response `200 OK`:**
```json
{
  "message": "AI Review generated.",
  "review": {
    "state": "success",
    "summary": "string",
    "strengths": ["Strength 1", "Strength 2"],
    "weaknesses": ["Weakness 1"],
    "improvements": ["Improvement 1"],
    "suggestedMistakeTags": ["FOMO", "Early entry"],
    "confidence": "low | medium | high",
    "model": "gpt-4.1-mini",
    "generatedAt": "2025-06-10T15:00:00",
    "processScore": 85
  }
}
```

> **🟡 Note:** On AI failure, `review.errorMessage` contains the error. The `state` field can be `"success"` or `"empty"`.

---

## 5. TRADE IMAGES — `/api/trades/{id}/images`

### `GET /api/trades/{id}/images`
Lấy danh sách ảnh của trade.

**Response `200 OK`:**
```json
[
  {
    "id": "uuid",
    "imageUrl": "/uploads/images/uuid-chart.png",
    "imageType": "ENTRY | EXIT | OVERVIEW"
  }
]
```

---

### `POST /api/trades/{id}/images`
Upload ảnh (multipart).

**Content-Type:** `multipart/form-data`

| Field | Type | Ghi chú |
|-------|------|---------|
| `files` | File[] | Một hoặc nhiều ảnh |
| `imageType` | string | Optional: `ENTRY`, `EXIT`, `OVERVIEW` |

**Response `200 OK`:**
```json
{
  "message": "Images uploaded",
  "count": 2,
  "images": ["/uploads/images/uuid1.png", "/uploads/images/uuid2.png"]
}
```

---

### `DELETE /api/trades/{id}/images/{imageId}`
Xóa ảnh.

**Response `200 OK`:**
```json
{ "message": "Image deleted" }
```

---

## 6. MT5 IMPORT — `/api/trades/import`

> **Lưu ý:** Preview lưu trong **HttpSession**. FE phải gửi request kèm `credentials: 'include'` (cookie) để session còn hiệu lực giữa preview → confirm.

### `POST /api/trades/import/mt5/preview`
Upload file MT5 export, trả preview (chưa import thật).

**Content-Type:** `multipart/form-data`

| Field | Type | Ghi chú |
|-------|------|---------|
| `file` | File | File `.xlsx` export từ MT5 |
| `setupName` | string | Optional, default `"MT5 Import"` |
| `defaultHtf` | string | Optional, default `"H1"` |
| `defaultLtf` | string | Optional, default `"M5"` |
| `sessionMode` | string | Optional: `AUTO`, `LONDON`, `NEW_YORK`, `ASIA` |

**Response `200 OK`:**
```json
{
  "previewId": "uuid",
  "accountLabel": "ICMarkets-123",
  "sourceFileName": "mt5-history.xlsx",
  "setupName": "MT5 Import",
  "closedPositionCount": 25,
  "importableCount": 23,
  "duplicateCount": 2,
  "skippedCount": 0,
  "canImport": true,
  "blockingMessage": null,
  "trades": [
    {
      "positionId": "12345",
      "symbol": "XAUUSD",
      "direction": "BUY",
      "volume": 0.1,
      "entryTime": "2025-06-01T08:00:00",
      "exitTime": "2025-06-01T12:00:00",
      "entryPrice": 2640.0,
      "exitPrice": 2670.0,
      "stopLoss": 2625.0,
      "takeProfit": 2675.0,
      "pnl": 300.0,
      "result": "WIN",
      "session": "LONDON",
      "note": "Imported from MT5 history | Position #12345 | ...",
      "placeholderStopLoss": false,
      "placeholderTakeProfit": false,
      "duplicate": false
    }
  ]
}
```

---

### `POST /api/trades/import/mt5/confirm`
Confirm import từ preview.

**Body:**
```json
{ "previewId": "uuid" }
```

**Response `200 OK`:**
```json
{
  "message": "Import completed successfully.",
  "importedCount": 23,
  "duplicateCount": 2,
  "skippedCount": 0,
  "accountLabel": "ICMarkets-123",
  "setupName": "MT5 Import"
}
```

**Lỗi phổ biến:**
- `400` — Không có preview trong session (hết hạn / chưa preview)
- `400` — `previewId` không khớp

---

### `POST /api/trades/import/mt5/cancel`
Hủy preview, xóa khỏi session.

**Body:**
```json
{ "previewId": "uuid" }
```

**Response `200 OK`:**
```json
{ "message": "MT5 import preview cleared." }
```

---

## 7. AI CHART IMPORT — `/api/trades/import`

### `POST /api/trades/import/tradingview-image`
Upload screenshot TradingView → AI phân tích.

**Content-Type:** `multipart/form-data`\
**Field:** `file` (image file)

**Response `200 OK`:**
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

### `POST /api/trades/import/setup-suggestion`
Tạo setup từ gợi ý AI.

> 🔴 **CHANGE:** This endpoint uses **form parameters** (`@RequestParam`), NOT a JSON body.
> The FE must send `multipart/form-data` with `name` and optional `description` fields.

**Content-Type:** `multipart/form-data`

| Field | Type | Ghi chú |
|-------|------|---------|
| `name` | string | **Required** — Tên setup |
| `description` | string | Optional — Mô tả setup |

**Response `200 OK`:**
```json
{
  "message": "Setup created from suggestion.",
  "setupId": "uuid",
  "setupName": "SMC BOS",
  "setupDescription": "string"
}
```

---

## 8. ANALYTICS — `/api/analytics`

### `GET /api/analytics`
Dashboard + Workspace analytics.

**Query params (tất cả optional):**

| Param | Values |
|-------|--------|
| `period` | `TODAY`, `THIS_WEEK`, `LAST_WEEK`, `THIS_MONTH`, `LAST_MONTH`, `THIS_YEAR`, `CUSTOM`, `ALL` |
| `from` | ISO date (khi `period=CUSTOM`) |
| `to` | ISO date (khi `period=CUSTOM`) |
| `account` | string |
| `symbol` | string |
| `setup` | string |

> 🔴 **CHANGE:** `period` defaults to `"ALL"` (not `"THIS_MONTH"`). If omitted, returns all-time data.

> 🔴 **CHANGE:** Response structure differs from original docs. Both `report` and `workspaceReport` are returned under separate keys. `from`/`to` are also at top level.

**Response `200 OK`:**
```json
{
  "period": "THIS_MONTH",
  "from": "2025-06-01",
  "to": "2025-06-30",
  "report": {
    "overview": {
      "totalTrades": 42,
      "winTrades": 26,
      "lossTrades": 14,
      "beTrades": 2,
      "winRate": 61.9,
      "totalPnl": 1250.0,
      "avgPnl": 29.76,
      "avgWinPnl": 185.0,
      "avgLossPnl": -88.0,
      "maxProfit": 300.0,
      "maxLoss": -150.0
    },
    "riskMetrics": { ... },
    "processMetrics": { ... },
    "bySetup": [...],
    "bySession": [...],
    "bySymbol": [...],
    "equityCurve": [...],
    "mistakeFrequency": [...]
  },
  "workspaceReport": {
    "summary": { ... },
    "aiReviewInsights": { ... },
    "strategyEdgeScore": { ... },
    "expectancyBySetup": [...],
    "mistakeImpact": [...],
    "rDistribution": [...],
    "processScoreDistribution": [...],
    "holdingTimeDistribution": [...]
  }
}
```

---

## 9. ANALYTICS REPORTS — `/api/analytics/reports`

### `GET /api/analytics/reports`
Lấy report JSON tổng hợp (tương đương trang `/reports`).

**Query params:** Giống `GET /api/analytics` (period, from, to, account, symbol, setup)

> 🔴 **CHANGE:** Response structure is the same as `GET /api/analytics` — returns both `report` and `workspaceReport` keys (not `workspaceReport` directly at top level).

**Response `200 OK`:**
```json
{
  "period": "THIS_MONTH",
  "from": "2025-06-01",
  "to": "2025-06-30",
  "report": { /* AnalyticsReport */ },
  "workspaceReport": { /* AnalyticsWorkspaceReport */ }
}
```

---

### `GET /api/analytics/reports/export`
Export report ra CSV. **Yêu cầu Pro plan.**

> 🔴 **CHANGE:** `format=csv` is the default/only supported format. Omit `format` or set `format=csv`.

**Query params:** Giống filter của reports

**Response `200 OK`:**
`Content-Type: text/csv`\
`Content-Disposition: attachment; filename="reports_export_20250630_120000.csv"`

**Response `403`** nếu không phải Pro.

---

## 10. SETTINGS — `/api/settings`

### `GET /api/settings`
Lấy profile + preferences của user hiện tại.

> 🟡 **CHANGE:** `user.name` maps to `username` — there is no separate `name` field on the User entity.

**Response `200 OK`:**
```json
{
  "user": {
    "id": "uuid",
    "username": "string",
    "email": "string",
    "name": "string (same as username)",
    "timezone": "Asia/Bangkok",
    "country": "Thailand",
    "avatarDataUrl": "data:image/png;base64,..."
  },
  "preferences": {
    "defaultAccount": "Personal Journal Account",
    "preferredCurrency": "USD",
    "riskUnit": "R_MULTIPLE",
    "chartTimezone": "Asia/Bangkok"
  }
}
```

---

### `POST /api/settings/profile`
Cập nhật profile.

**Content-Type:** `multipart/form-data`

| Field | Type | Ghi chú |
|-------|------|---------|
| `name` | string | |
| `email` | string | |
| `timezone` | string | |
| `country` | string | |
| `avatarFile` | File | Optional |
| `removeAvatar` | boolean | Optional |

---

### `POST /api/settings/preferences`
Cập nhật trading preferences.

> 🔴 **CHANGE:** `riskUnit` accepts only `R_MULTIPLE` or `CURRENCY`
> (Original docs incorrectly listed `DOLLAR | PERCENT | R`)

**Content-Type:** `application/json`

**Body:**
```json
{
  "defaultAccount": "Personal Journal Account",
  "preferredCurrency": "USD",
  "riskUnit": "R_MULTIPLE | CURRENCY",
  "chartTimezone": "Asia/Bangkok"
}
```

---

### `GET /api/settings/setups`
Lấy danh sách setups (kể cả archived).

**Response `200 OK`:**
```json
[
  { "id": "uuid", "name": "SMC BOS", "description": "string", "active": true }
]
```

---

### `POST /api/settings/setups`
Tạo setup mới.

**Body:**
```json
{ "name": "SMC ChoCH", "description": "string" }
```

---

### `DELETE /api/settings/setups/{id}`
Archive (deactivate) setup.

---

### `GET /api/settings/mistakes`
Lấy danh sách mistake tags.

**Response `200 OK`:**
```json
[
  { "id": "uuid", "name": "FOMO", "description": "string" }
]
```

---

### `POST /api/settings/mistakes`
Tạo mistake tag mới.

**Body:**
```json
{ "name": "Early entry", "description": "string" }
```

---

### `DELETE /api/settings/mistakes/{id}`
Xóa mistake tag.

---

## 11. BILLING — `/api/billing`

### `GET /api/billing`
Lấy thông tin plan, limits, invoices.

**Response `200 OK`:**
```json
{
  "planName": "Standard Plan",
  "billingStatus": "Trial | Active | Expired",
  "hasProAccess": false,
  "subscription": {
    "planStarted": "Mar 30, 2026",
    "nextBillingDate": "Apr 06, 2026",
    "monthlyPrice": "$0.00",
    "renewalType": "Manual",
    "inTrial": true,
    "trialDaysRemaining": 7
  },
  "limits": {
    "tradeLimit": "Unlimited" | 100,
    "tradesUsed": 42,
    "storageLimitGb": 2,
    "storageUsedGb": 0.01,
    "imagesLimit": 50,
    "imagesUsed": 5,
    "exportsLimit": 10,
    "exportsUsed": 2
  },
  "invoices": []
}
```

---

## 12. ADMIN — `/api/admin`
> Tất cả endpoint `/api/admin/**` yêu cầu role `ADMIN`.

### `GET /api/admin/metrics`
```json
{
  "totalUsers": 150,
  "activeUsers": 132,
  "totalTrades": 4200
}
```

---

### `GET /api/admin/users`
Danh sách tất cả users.

**Response `200 OK`:**
```json
[
  {
    "id": "uuid",
    "username": "string",
    "email": "string",
    "role": "USER | ADMIN",
    "planType": "STANDARD | PRO",
    "active": true,
    "createdAt": "2025-01-01T00:00:00",
    "tradeCount": 42
  }
]
```

---

### `GET /api/admin/users/{id}` 🆕
Xem chi tiết user cụ thể.

**Response `200 OK`:**
```json
{
  "id": "uuid",
  "username": "string",
  "email": "string",
  "role": "USER | ADMIN",
  "planType": "STANDARD | PRO",
  "active": true,
  "createdAt": "2025-01-01T00:00:00"
}
```

---

### `GET /api/admin/users/{id}/trades`
Xem trades của user cụ thể.

**Response `200 OK`:** Mảng Trade objects

---

### `POST /api/admin/users/{id}/toggle-active`
Toggle active/inactive user.

**Response `200 OK`:**
```json
{ "message": "Status toggled", "active": false }
```

---

### `POST /api/admin/users/{id}/upgrade`
Upgrade user → PRO.

**Response `200 OK`:**
```json
{ "message": "Upgraded to PRO" }
```

---

### `DELETE /api/admin/users/{id}`
Xóa user và toàn bộ trades.

**Response `200 OK`:**
```json
{ "message": "User deleted" }
```

---

### `GET /api/admin/analytics`
Platform-level analytics overview.

**Response `200 OK`:**
```json
{
  "totalUsers": 150,
  "activeUsers": 132,
  "totalTrades": 4200,
  "winTrades": 2500,
  "lossTrades": 1600,
  "winRate": 59.52,
  "totalPnl": 125000.0,
  "topSymbols": [
    { "symbol": "XAUUSD", "count": 1800 },
    { "symbol": "EURUSD", "count": 900 }
  ],
  "topSetups": [
    { "setup": "SMC BOS", "count": 1200 }
  ]
}
```

---

## 13. WEBHOOK — `/webhooks`

### `POST /webhooks/stripe`
Stripe webhook — **không cần JWT auth**. Xác thực qua `Stripe-Signature` header.

---

## 14. WEEKLY REPORT — `/api/reports` [[newly_created]]

> **[[newly_created]]** New REST endpoint — was page-only before.

### `GET /api/reports/weekly`
Weekly Trading Coach Report. **Pro only** (returns 403 for non-Pro).

**Query params (optional):**

| Param | Type | Ghi chú |
|-------|------|---------|
| `userId` | string | Admin-only: view another user's report |
| `periodEnd` | ISO date | End date of the 7-day window (default: today) |

**Response 200 OK:**
```json
{
  "startDate": "2026-03-10",
  "endDate": "2026-03-16",
  "totalTrades": 23,
  "avgProcessScore": 74,
  "reviewedTrades": 19,
  "manualReviewedTrades": 15,
  "symbolCount": 2,
  "sessionCount": 3,
  "empty": false,
  "summary": "For Mar 10 - Mar 16, execution quality was decent...",
  "keyFindings": ["Execution was solid, not elite...", "Trade frequency was high..."],
  "topMistakes": [
    { "rank": 1, "title": "Incomplete self-review", "detail": "5 of 23 trades lack checklist evidence..." }
  ],
  "improvements": ["Make the post-trade review mandatory..."],
  "nextWeekPlan": ["Trade only XAUUSD unless a second market clearly matches..."],
  "confidenceNote": "Moderate confidence. The coaching is directionally useful..."
}
```

---

## 15. USER SETTINGS (PASSWORD, NOTIFICATIONS, EXPORT) — `/api/settings` [[newly_created]]

> **[[newly_created]]** New REST endpoints — were page-only before.

### `POST /api/settings/password`
Đổi mật khẩu.

**Body:**
```json
{
  "currentPassword": "string",
  "newPassword": "string",
  "confirmPassword": "string"
}
```

**Response 200 OK:**
```json
{ "status": "success", "message": "Password updated successfully." }
```

**Error 400:**
```json
{ "error": "Current password is incorrect" }
```

---

### `POST /api/settings/notifications`
Cập nhật notification preferences.

**Body:**
```json
{
  "emailNotificationsEnabled": true,
  "weeklySummaryEnabled": false,
  "billingNotificationsEnabled": true
}
```

**Response 200 OK:**
```json
{ "status": "success", "message": "Notification preferences updated." }
```

---

### `GET /api/settings/export/all`
Export toàn bộ dữ liệu tài khoản (JSON).

**Response 200 OK:**
`Content-Type: application/json`\
`Content-Disposition: attachment; filename="tradejournal_account_export_20260315_143022.json"`

---

### `GET /api/settings/export/trades`
Export lịch sử trades (CSV).

**Response 200 OK:**
`Content-Type: text/csv`\
`Content-Disposition: attachment; filename="tradejournal_trades_export_20260315_143022.csv"`

---

## 16. NOT YET EXPOSED — Page-only features 🟡

The following features exist as Thymeleaf pages but have **no REST API** yet.

### Analytics Workspace Extra Filters 🟡
The analytics page (`/analytics`) supports additional filter params beyond the API:

| Extra Param | Description |
|-------------|-------------|
| `processScoreRange` | e.g. `70-100`, `0-69` |
| `classification` | Filter by AI process/outcome classification |
| `mistakeTag` | Filter by mistake tag name |

---

### Admin Settings — `GET /admin/settings` + `POST /admin/settings` 🟡
Platform settings management. Page-only.

---

## Phụ lục — HTTP Status Codes

| Code | Ý nghĩa |
|------|---------|
| `200` | Thành công |
| `400` | Request không hợp lệ (body, param lỗi) |
| `401` | Chưa xác thực (thiếu/sai token) |
| `403` | Không có quyền (sai role, hoặc cần Pro) |
| `404` | Resource không tìm thấy |
| `500` | Lỗi server |

## Phụ lục — Enum Values

| Enum | Values |
|------|--------|
| `direction` | `BUY`, `SELL` |
| `result` | `WIN`, `LOSS`, `BREAKEVEN` |
| `session` | `LONDON`, `NEW_YORK`, `ASIA`, `OTHER` |
| `period` | `TODAY`, `THIS_WEEK`, `LAST_WEEK`, `THIS_MONTH`, `LAST_MONTH`, `THIS_YEAR`, `CUSTOM`, `ALL` |
| `riskUnit` | `R_MULTIPLE`, `CURRENCY` |
| `planType` | `STANDARD`, `PRO` |
| `role` | `USER`, `ADMIN` |
| `imageType` | `ENTRY`, `EXIT`, `OVERVIEW` |
