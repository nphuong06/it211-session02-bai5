# 1. Thiết kế API Endpoints cho 3 điều ước

Để xây dựng Web Service "Thần đèn", mỗi điều ước sẽ được biểu diễn bằng một API endpoint riêng biệt theo chuẩn RESTful
API.

Ví dụ thiết kế:

| Điều ước   | HTTP Method | Endpoint                 | Chức năng                   |
|------------|-------------|--------------------------|-----------------------------|
| Điều ước 1 | POST        | `/api/genie/items`       | Tạo item mới                |
| Điều ước 2 | PUT         | `/api/genie/items/{id}`  | Thay đổi trạng thái item    |
| Điều ước 3 | GET         | `/api/genie/random-fact` | Trả về thông tin ngẫu nhiên |

---

# 2. Lý do lựa chọn HTTP Methods

## POST

Dùng cho:

```text
Tạo mới tài nguyên
```

Ví dụ:

```http
POST /api/genie/items
```

Vì:

- tạo dữ liệu mới,
- server sinh ID mới,
- không idempotent.

---

## PUT

Dùng cho:

```text
Cập nhật tài nguyên đã tồn tại
```

Ví dụ:

```http
PUT /api/genie/items/1
```

Vì:

- cập nhật trạng thái item,
- mang tính idempotent,
- request lặp lại cho cùng dữ liệu sẽ cho kết quả giống nhau.

---

## GET

Dùng cho:

```text
Lấy dữ liệu
```

Ví dụ:

```http
GET /api/genie/random-fact
```

Vì:

- chỉ truy xuất dữ liệu,
- không thay đổi trạng thái hệ thống.

---

# 3. Thiết kế quản lý số lượt điều ước

## Quy tắc nghiệp vụ

Thần đèn chỉ có:

```text
3 lượt ước tổng cộng
```

Sau khi dùng hết:

- mọi request tiếp theo đều bị từ chối.

---

## Cách triển khai

Sử dụng:

```java
static int remainingWishes = 3;
```

Mỗi lần API thành công:

- giảm số lượt còn lại.

Ví dụ:

```java
remainingWishes--;
```

---

# 4. HTTP Status Codes phù hợp

# 4.1 Thành công

## 200 OK

Dùng khi:

- request thành công,
- cập nhật thành công,
- lấy dữ liệu thành công.

Ví dụ:

```http
200 OK
```

---

## 201 Created

Dùng khi:

- tạo mới tài nguyên thành công.

Ví dụ:

```http
201 Created
```

---

# 4.2 Hết lượt điều ước

## 403 Forbidden

Dùng khi:

```text
Thần đèn đã hết lượt ước
```

Ví dụ response:

```json
{
  "message": "Thần đèn đã hết lượt ước!"
}
```

Lý do:

- request hợp lệ,
- nhưng bị từ chối do business rule.

---

# 4.3 Điều ước vi phạm quy tắc

Ví dụ:

```text
"Ước trở nên giàu ngay lập tức"
```

Thần đèn từ chối vì:

- không hợp lệ theo business logic.

Sử dụng:

```http
403 Forbidden
```

Ví dụ response:

```json
{
  "message": "Điều ước không hợp lệ. Thần đèn chỉ có thể giúp bạn tìm việc tốt hơn."
}
```

---

# 4.4 Dữ liệu không hợp lệ

Ví dụ:

- thiếu field,
- dữ liệu sai format,
- request body null.

Sử dụng:

```http
400 Bad Request
```

Ví dụ response:

```json
{
  "message": "Dữ liệu gửi lên không hợp lệ!"
}
```

---

# 4.5 Không tìm thấy tài nguyên

Ví dụ:

- cập nhật item không tồn tại.

Sử dụng:

```http
404 Not Found
```

Ví dụ:

```json
{
  "message": "Không tìm thấy item!"
}
```

---

# 5. Xử lý Business Logic Error

Các lỗi nghiệp vụ cần được:

- xử lý riêng,
- trả message rõ ràng,
- không để server crash.

Ví dụ:

- hết lượt ước,
- điều ước bị cấm,
- item không tồn tại.

Có thể tạo:

```java
Custom Exception
```

Ví dụ:

```java
WishLimitExceededException
```

và:

```java
InvalidWishException
```

---

# 6. Sử dụng GlobalExceptionHandler

Sử dụng:

```java
@ControllerAdvice
```

để:

- xử lý exception tập trung,
- trả JSON thống nhất,
- dễ bảo trì hệ thống.

Ví dụ:

```java

@ExceptionHandler(WishLimitExceededException.class)
public ResponseEntity<?> handleWishLimit() {
    return ResponseEntity
            .status(HttpStatus.FORBIDDEN)
            .body(Map.of("message", "Thần đèn đã hết lượt ước!"));
}
```

---

# 7. Thiết kế lưu lịch sử điều ước

## Mục tiêu

Hệ thống cần lưu:

- điều ước thành công,
- điều ước bị từ chối,
- thời gian thực hiện.

---

# 8. Cách lưu lịch sử

Có thể sử dụng:

```java
List<WishHistory>
```

Ví dụ model:

```java
class WishHistory {
    private String action;
    private String status;
    private String message;
    private LocalDateTime createdAt;
}
```

---

# 9. API xem lịch sử điều ước

Thiết kế endpoint:

```http
GET /api/genie/history
```

Response ví dụ:

```json
[
  {
    "action": "CREATE_ITEM",
    "status": "SUCCESS",
    "message": "Item created successfully"
  },
  {
    "action": "WISH_4",
    "status": "REJECTED",
    "message": "Thần đèn đã hết lượt ước!"
  }
]
```

---

# 10. Kiến trúc tổng thể đề xuất

## Controller Layer

Chịu trách nhiệm:

- nhận request,
- trả response.

---

## Service Layer

Xử lý:

- business logic,
- kiểm tra lượt ước,
- validate điều ước.

---

## Exception Layer

Dùng:

```java
@ControllerAdvice
```

để:

- xử lý lỗi tập trung.

---

## Memory Storage

Sử dụng:

```java
List<>
```

để:

- lưu item,
- lưu history tạm thời.

---

# 11. Luồng hoạt động của hệ thống

## Bước 1

Client gửi request:

```http
POST /api/genie/items
```

---

## Bước 2

Server kiểm tra:

- còn lượt ước không?
- dữ liệu hợp lệ không?

---

## Bước 3

Nếu hợp lệ:

- thực hiện điều ước,
- lưu history,
- giảm số lượt.

---

## Bước 4

Nếu không hợp lệ:

- throw exception,
- trả HTTP status phù hợp,
- lưu history bị từ chối.

---

# 12. Kết luận

Thiết kế Web Service "Thần đèn" nên:

- tuân thủ RESTful API,
- dùng đúng HTTP Methods,
- xử lý lỗi bằng HTTP Status Codes phù hợp,
- quản lý business logic rõ ràng,
- có lịch sử hoạt động,
- sử dụng GlobalExceptionHandler để xử lý lỗi tập trung.

Giải pháp này giúp:

- API dễ mở rộng,
- dễ bảo trì,
- frontend/mobile dễ tích hợp,
- phản hồi rõ ràng và chuyên nghiệp hơn cho người dùng.