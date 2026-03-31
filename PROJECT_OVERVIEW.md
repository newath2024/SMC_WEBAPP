# Tổng Quan Dự Án

## 1. Mục đích dự án

Đây là một web app dạng trading journal, dùng để ghi nhận, phân tích và review quá trình giao dịch. Hệ thống tập trung vào các nhu cầu chính:

- Quản lý tài khoản người dùng và phân quyền admin/user
- Ghi log trade, setup, mistake tag và ảnh minh họa
- Phân tích hiệu suất giao dịch qua dashboard, analytics, reports
- Hỗ trợ import trade từ MT5 và phân tích chart TradingView bằng AI
- Sinh AI review cho từng trade
- Quản lý gói sử dụng, billing và webhook subscription
- Cung cấp khu vực admin để theo dõi user, trade và vận hành hệ thống

Theo codebase hiện tại, đây là một **Spring Boot monolith**: backend Java, server-rendered frontend và persistence cùng nằm trong một service duy nhất.

## 2. Kiến trúc tổng thể

### 2.1 Kiểu triển khai

Ứng dụng được tổ chức theo mô hình monolith:

- Backend xử lý HTTP request, business logic, session và persistence
- Frontend render bằng Thymeleaf template từ cùng ứng dụng backend
- Static asset gồm CSS/JS/image được serve trực tiếp từ Spring Boot
- Database được truy cập qua Spring Data JPA

Không có dấu hiệu cho thấy frontend và backend là hai service tách biệt.

### 2.2 Backend ở đâu

Phần backend nằm chủ yếu trong:

- `src/main/java/com/example/demo/controller`: controller cho web page và API/webhook
- `src/main/java/com/example/demo/service`: business logic
- `src/main/java/com/example/demo/repository`: tầng truy cập dữ liệu
- `src/main/java/com/example/demo/entity`: entity/domain model
- `src/main/java/com/example/demo/config`: cấu hình app, datasource và bootstrap logic

Entry point của ứng dụng là:

- `src/main/java/com/example/demo/DemoApplication.java`

### 2.3 Frontend ở đâu

Frontend là server-rendered UI, nằm trong cùng repo:

- `src/main/resources/templates`: Thymeleaf templates cho page và fragment
- `src/main/resources/static/css`: CSS cho từng trang/chức năng
- `src/main/resources/static/js`: JavaScript client-side
- `src/main/resources/static/img`: image/logo/static assets

Các trang chính bao gồm login/register, dashboard, trades, setups, analytics, reports, billing và admin.

### 2.4 Persistence ở đâu

Persistence được tổ chức theo chuẩn Spring Data JPA:

- `src/main/java/com/example/demo/entity`: `User`, `Trade`, `Setup`, `TradeReview`, `BillingSubscription`, `BillingInvoice`, `MistakeTag`, `TradeImage`...
- `src/main/java/com/example/demo/repository`: repository tương ứng để query và ghi dữ liệu

## 3. Tech stack

Tech stack hiện tại, theo `pom.xml`, `Dockerfile`, `application.properties` và code thực tế:

- Java 21
- Spring Boot 4.0.3
- Spring MVC
- Thymeleaf
- Spring Data JPA
- Spring Validation
- Spring Boot Actuator
- PostgreSQL driver
- HikariCP datasource pool
- Maven Wrapper (`mvnw`, `mvnw.cmd`)
- Docker multi-stage build
- OpenAI Responses API cho:
  - TradingView chart import
  - AI trade review
- Apache POI (`poi-ooxml`) để xử lý file import, đặc biệt luồng MT5/Excel

### 3.1 Database

Datasource triển khai chính hiện tại là **PostgreSQL**.

Lý do:

- `DataSourceConfig` chủ động tạo `HikariDataSource`
- Config này đọc từ `SPRING_DATASOURCE_URL`, `DATABASE_URL` hoặc các biến DB rời
- Driver được set cứng là `org.postgresql.Driver`

Lưu ý quan trọng:

- `src/main/resources/application.yml` vẫn chứa cấu hình SQLite
- Tuy nhiên cơ chế datasource chính đang được quyết định bởi `DataSourceConfig`
- Vì vậy, SQLite trong `application.yml` nên được hiểu là cấu hình cũ/local legacy, không phải luồng datasource chính đang dùng cho vận hành hiện tại

## 4. Các module nghiệp vụ chính

### 4.1 Authentication và session

Module auth xử lý:

- Đăng nhập
- Đăng ký
- Đăng xuất
- Session-based authentication
- Redirect theo role user/admin

Controller chính:

- `AuthController`

### 4.2 Trade management

Đây là module trung tâm của hệ thống:

- Tạo, sửa, xem chi tiết và xóa trade
- Lọc trade theo setup, session, symbol, result, mistake, khoảng thời gian
- Upload và quản lý ảnh cho trade
- Xem self-review và AI review
- Xóa hàng loạt trade theo filter

Controller/service liên quan:

- `TradeController`
- `TradeService`
- `TradeImageService`
- `TradeReviewService`

### 4.3 Setup management

Người dùng có thể quản lý setup giao dịch:

- Tạo setup
- Sửa setup
- Bật/tắt setup
- Gán setup cho trade

Controller/service liên quan:

- `SetupController`
- `SetupService`

### 4.4 Mistake tagging

Hệ thống hỗ trợ mistake tag để review process:

- Gắn tag lỗi cho trade
- Quản lý danh sách mistake tag
- Dùng mistake tag trong analytics và AI review

Controller/service liên quan:

- `MistakeTagController`
- `MistakeTagService`
- `MistakeAnalyticsService`

### 4.5 Dashboard, analytics, reports

Khối analytics gồm nhiều lớp báo cáo:

- Dashboard overview theo period
- Analytics workspace với filter sâu hơn
- Reports tổng hợp
- Weekly report/weekly coach cho user có quyền phù hợp
- Export CSV
- So sánh period và process metrics

Controller/service liên quan:

- `AnalyticsController`
- `AnalyticsService`
- `WeeklyTradingCoachService`

### 4.6 TradingView chart import bằng AI

Hệ thống có luồng upload screenshot TradingView để AI phân tích:

- Nhận 1 đến nhiều ảnh chart
- Gọi OpenAI Responses API
- Trích xuất symbol, direction, entry, stop loss, take profit
- Ước lượng timeframe, setup guess, session guess, result và holding time

Service/API liên quan:

- `TradingViewChartImportService`
- `TradeChartImportApiController`

### 4.7 AI trade review

Mỗi trade có thể được AI review dựa trên:

- Structured trade data
- Ghi chú của người dùng
- Manual self-review
- Ảnh chart đã upload

Kết quả AI review gồm:

- Summary
- Strengths
- Weaknesses
- Improvements
- Suggested mistake tags
- Confidence
- Process score

Service/API liên quan:

- `TradeAiReviewService`
- `TradeReviewService`
- `TradeReviewRepository`

### 4.8 Import từ MT5

Hệ thống có hỗ trợ import lịch sử trade từ file MT5:

- Upload file
- Parse preview
- Review preview trước khi confirm
- Import hàng loạt trade
- Bỏ qua duplicate hoặc row không hợp lệ

Service liên quan:

- `Mt5ImportService`

### 4.9 Billing và subscription

Khối billing hiện có cả UI và webhook xử lý subscription:

- Trang billing cho user
- Thông tin gói Free/Pro/trial
- Invoice/subscription entity
- Webhook Stripe để cập nhật payment/subscription state

Controller liên quan:

- `BillingController`
- `BillingWebhookController`
- `AdminBillingController`

### 4.10 Admin

Hệ thống có khu vực admin riêng:

- Dashboard admin
- Quản lý user
- Xem chi tiết user
- Toggle active user
- Upgrade user lên Pro
- Xóa user/trade
- Admin analytics, reports, billing
- Admin settings trong session

Controller liên quan:

- `AdminController`
- `AdminAnalyticsController`
- `AdminReportsController`
- `AdminBillingController`

## 5. Cấu trúc thư mục đáng chú ý

Các path quan trọng để onboarding nhanh:

```text
src/
  main/
    java/com/example/demo/
      config/
      controller/
      entity/
      repository/
      service/
    resources/
      templates/
      static/css/
      static/js/
      static/img/
      application.properties
  test/java/com/example/demo/
```

Ngoài ra ở root còn có:

- `pom.xml`: dependency và build config Maven
- `Dockerfile`: build image và chạy app bằng jar
- `render.yaml`: mô tả deploy lên Render
- `application.yml`: config legacy/local có SQLite

## 6. Cách chạy local

### 6.1 Yêu cầu môi trường

Để chạy local theo hướng hiện tại, cần:

- Java 21
- Maven wrapper đi kèm repo
- PostgreSQL khả dụng
- Biến môi trường datasource

Nếu muốn dùng các tính năng AI, cần thêm:

- `OPENAI_API_KEY`

Nếu muốn test webhook billing:

- `BILLING_WEBHOOK_SECRET`

### 6.2 Chạy bằng Maven Wrapper

Trên macOS/Linux:

```bash
./mvnw spring-boot:run
```

Trên Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

### 6.3 Build jar

Trên macOS/Linux:

```bash
./mvnw clean package -DskipTests
```

Trên Windows:

```powershell
.\mvnw.cmd clean package -DskipTests
```

Sau khi build thành công, jar nằm trong `target/`.

## 7. Cách deploy

### 7.1 Docker

Repo đã có `Dockerfile` multi-stage:

- Stage 1 dùng `eclipse-temurin:21-jdk-jammy` để build jar
- Stage 2 dùng `eclipse-temurin:21-jre-jammy` để chạy app
- App chạy bằng lệnh `java -Dserver.port=${PORT:-8081} -jar /app/app.jar`

Build image:

```bash
docker build -t smc-webapp .
```

Run container:

```bash
docker run --rm -p 8081:8081 \
  -e PORT=8081 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:5432/<db> \
  -e SPRING_DATASOURCE_USERNAME=<user> \
  -e SPRING_DATASOURCE_PASSWORD=<password> \
  -e OPENAI_API_KEY=<your_key> \
  smc-webapp
```

Lưu ý:

- Docker image tạo thư mục `/app/data/uploads`
- Container mount volume `/app/data`
- Upload file/ảnh có phụ thuộc vào thư mục data này

### 7.2 Deploy trên Render

`render.yaml` cho thấy luồng deploy cloud hiện tại là:

- 1 web service chạy runtime Docker
- 1 PostgreSQL database được bind vào env vars
- Health check path là `/login`
- Region là Singapore

Env vars chính trong Render:

- `PORT=10000`
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.postgresql.Driver`
- `SPRING_JPA_DATABASE_PLATFORM=org.hibernate.dialect.PostgreSQLDialect`
- `OPENAI_TRADE_REVIEW_MODEL=gpt-4.1-mini`

Điều này xác nhận deploy production hiện tại đang đi theo hướng Docker + PostgreSQL, không phải SQLite.

## 8. Environment variables quan trọng

Các biến môi trường cần lưu ý:

### 8.1 Runtime/app

- `PORT`: cổng chạy ứng dụng

### 8.2 Database

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `DATABASE_URL` cũng được `DataSourceConfig` hỗ trợ
- Có thể dùng thêm `SPRING_DATASOURCE_HOST`, `SPRING_DATASOURCE_PORT`, `SPRING_DATASOURCE_DATABASE`
- `DB_SSL_MODE` dùng để append `sslmode` cho PostgreSQL connection

### 8.3 OpenAI

- `OPENAI_API_KEY`
- `OPENAI_BASE_URL`
- `OPENAI_TRADE_CHART_MODEL`
- `OPENAI_TRADE_REVIEW_MODEL`
- `OPENAI_TRADE_CHART_TIMEOUT_SECONDS`
- `OPENAI_TRADE_REVIEW_TIMEOUT_SECONDS`

### 8.4 Billing

- `BILLING_WEBHOOK_SECRET`

## 9. Testing hiện có

Repo hiện có test Java cho một số service/domain logic, ví dụ:

- `TradeServiceTest`
- `TradingViewChartImportServiceTest`
- `WeeklyTradingCoachServiceTest`
- `SetupMatcherTest`
- `ResultResolverTest`
- `HoldingTimeResolverTest`

Test nằm trong:

- `src/test/java/com/example/demo`

## 10. Gợi ý onboarding nhanh cho dev mới

Nếu mới vào dự án, nên đọc theo thứ tự:

1. `pom.xml`
2. `src/main/resources/application.properties`
3. `src/main/java/com/example/demo/config/DataSourceConfig.java`
4. `src/main/java/com/example/demo/controller/AuthController.java`
5. `src/main/java/com/example/demo/controller/TradeController.java`
6. `src/main/java/com/example/demo/controller/AnalyticsController.java`
7. `render.yaml`
8. `Dockerfile`

Thứ tự này giúp nắm nhanh:

- app chạy như thế nào
- xác thực và session hoạt động ra sao
- trade flow chính nằm ở đâu
- analytics/reporting được build như thế nào
- deploy production hiện tại dùng mô hình gì

## 11. Kết luận ngắn

Về bản chất, đây là một ứng dụng trading journal full-stack nhưng được triển khai theo kiểu monolith trên Spring Boot. Backend, frontend và data access nằm chung trong một service, deploy qua Docker, dùng PostgreSQL cho runtime chính, và tích hợp OpenAI cho hai nhóm tính năng nổi bật là chart import và AI trade review.
