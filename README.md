# API Gateway RESTful - Quản lý Sản phẩm & Tồn kho

API Gateway RESTful với hệ thống quản lý sản phẩm (đồ uống) và tồn kho đầy đủ tính năng.

## Tính năng

### Quản lý Sản phẩm
- ✅ Thêm/Sửa/Xóa sản phẩm
- ✅ Phân loại sản phẩm (Nước ngọt, Nước suối, Cà phê, Trà, Nước tăng lực)
- ✅ Upload hình ảnh sản phẩm
- ✅ Quản lý giá theo thời gian (khung giờ vàng có thể tăng giá)
- ✅ Trạng thái sản phẩm (Còn hàng / Hết hàng / Tạm ngưng bán)

### Quản lý Tồn kho
- ✅ Hiển thị tồn kho theo máy
- ✅ Cảnh báo sắp hết hàng (dưới ngưỡng)
- ✅ Lịch sử nhập hàng
- ✅ Nhập hàng tự động cập nhật số lượng
- ✅ Xuất báo cáo tồn kho

### Quản lý Máy bán hàng
- ✅ Thông tin máy (Mã máy, Vị trí, Trạng thái)
- ✅ Theo dõi trạng thái online/offline
- ✅ Nhiệt độ máy lạnh
- ✅ Lịch sử bảo trì
- ✅ Sơ đồ vị trí các sản phẩm trong máy (A1, A2, B1, B2...)

### Quản lý Đơn hàng
- ✅ Xem danh sách đơn hàng theo trạng thái
- ✅ Chi tiết đơn hàng (Sản phẩm, Giá, Thời gian, Trạng thái thanh toán)
- ✅ Lọc đơn hàng theo ngày, theo máy, theo trạng thái
- ✅ Hủy đơn hàng (nếu chưa thanh toán)
- ✅ Export danh sách đơn hàng ra Excel/CSV

### Thanh toán QR PayOS
- ✅ Tạo mã QR thanh toán khi khách chọn sản phẩm
- ✅ Kiểm tra trạng thái thanh toán realtime
- ✅ Xử lý webhook từ PayOS khi thanh toán thành công
- ✅ Timeout tự động hủy đơn (5 phút không thanh toán)
- ✅ Lịch sử giao dịch

### Xả hàng tự động
- ✅ Sau khi thanh toán thành công → Gửi lệnh xả hàng đến máy
- ✅ Cập nhật trạng thái đơn hàng: PAID → DISPENSED
- ✅ Giảm tồn kho tự động
- ✅ Mô phỏng xả hàng trên web (animation)

### Báo cáo & Thống kê
- ✅ Doanh thu theo ngày/tuần/tháng
- ✅ Sản phẩm bán chạy nhất
- ✅ Doanh thu theo máy
- ✅ Biểu đồ doanh thu (Line chart, Bar chart)
- ✅ Số lượng đơn hàng thành công/thất bại
- ✅ Tỉ lệ chuyển đổi (Conversion rate)

### Thông báo & Cảnh báo
- ✅ Cảnh báo tồn kho thấp
- ✅ Cảnh báo máy offline
- ✅ Thông báo lỗi máy (nhiệt độ cao, kẹt hàng)
- ✅ Log lỗi hệ thống

## Công nghệ sử dụng

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- H2 Database (development)
- MySQL (production ready)
- Maven

## Tài liệu API

Xem tài liệu API đầy đủ tại: [API_DOCUMENTATION.md](API_DOCUMENTATION.md)

Tài liệu bao gồm:
- Tất cả các endpoints với request/response examples
- Error handling và status codes
- Enums và constants
- Hướng dẫn testing với cURL và Postman

## Cấu trúc dự án

```
src/
├── main/
│   ├── java/com/apigateway/
│   │   ├── model/          # Entity models (Product, Machine, Inventory, InventoryHistory)
│   │   ├── repository/      # Data access layer
│   │   ├── service/         # Business logic
│   │   ├── controller/      # REST API endpoints
│   │   ├── dto/            # Data transfer objects
│   │   └── exception/      # Exception handlers
│   └── resources/
│       └── application.yml  # Configuration
```

## Chạy ứng dụng

### Sử dụng Docker

```bash
# Build image
docker build -t api-gateway-restful .

# Chạy container
docker run -p 8080:8080 api-gateway-restful

# Chạy dưới nền
docker run -d -p 8080:8080 api-gateway-restful

# Kiểm tra container đang chạy
docker ps

# Dừng container
docker stop <container_id_or_name>
```

### Chạy trực tiếp với Maven

**Cách 1: Sử dụng Maven Wrapper (Khuyến nghị - không cần cài Maven)**

```bash
# Trên Windows
.\mvnw.cmd spring-boot:run

# Trên Linux/Mac
./mvnw spring-boot:run
```

**Cách 2: Sử dụng Maven đã cài đặt**

```bash
# Build và chạy
mvn spring-boot:run

# Hoặc build JAR và chạy
mvn clean package
java -jar target/api-gateway-restful-1.0.0.jar
```

**Lưu ý:** Nếu gặp lỗi "mvn: command not found", hãy sử dụng Maven Wrapper (Cách 1) hoặc cài đặt Maven.

## Giao diện Web

### Cách mở giao diện web

**Bước 1: Chạy ứng dụng**

Sử dụng Maven Wrapper (không cần cài Maven):
```bash
# Trên Windows
.\mvnw.cmd spring-boot:run

# Trên Linux/Mac  
./mvnw spring-boot:run
```

Đợi đến khi thấy log:
```
Started ApiGatewayApplication in X.XXX seconds
```

**Bước 2: Mở trình duyệt**

Truy cập địa chỉ sau trong trình duyệt:
```
http://localhost:8080
```

Giao diện sẽ hiển thị tự động với các tính năng:
- Quản lý sản phẩm
- Quản lý tồn kho
- Quản lý máy bán hàng
- Quản lý đơn hàng
- Thanh toán QR PayOS
- Xả hàng tự động
- Báo cáo & Thống kê
- Thông báo & Cảnh báo

**Troubleshooting:**

Nếu gặp lỗi "ERR_CONNECTION_REFUSED":
1. Kiểm tra ứng dụng đã chạy: Xem console log có thông báo "Started ApiGatewayApplication"
2. Kiểm tra port 8080: Đảm bảo port 8080 không bị chiếm dụng bởi ứng dụng khác
3. Thử truy cập API trực tiếp: `http://localhost:8080/api/products` (nếu trả về JSON thì backend đang chạy)

Nếu gặp lỗi "mvn: command not found":
- Sử dụng Maven Wrapper: `.\mvnw.cmd spring-boot:run` (Windows) hoặc `./mvnw spring-boot:run` (Linux/Mac)

---

Ứng dụng có 2 giao diện web:

### 1. Giao diện Quản lý (Admin)
Truy cập tại:
```
http://localhost:8080
```
Giao diện quản lý với các tính năng:
- Quản lý sản phẩm
- Quản lý tồn kho
- Quản lý máy bán hàng
- Quản lý đơn hàng
- Thanh toán QR PayOS
- Xả hàng tự động
- Báo cáo & Thống kê
- Thông báo & Cảnh báo

### 2. Giao diện Máy Bán Nước (Customer)
Truy cập tại:
```
http://localhost:8080/vending-machine.html?machineId=1
```
Giao diện máy bán nước cho khách hàng với các tính năng:
- Xem danh sách sản phẩm có sẵn trong máy
- Chọn sản phẩm và thêm vào giỏ hàng
- Xem giỏ hàng và điều chỉnh số lượng
- Tạo đơn hàng và hiển thị QR code PayOS
- Quét QR thanh toán
- Xem thông báo thanh toán thành công

**Lưu ý:** 
- Thay `machineId=1` bằng ID máy thực tế trong hệ thống
- Đảm bảo máy đã có sản phẩm trong tồn kho (quantity > 0)
- Sản phẩm phải có status = CON_HANG mới hiển thị

**Troubleshooting:**
- Nếu không hiển thị sản phẩm:
  1. Kiểm tra máy có tồn tại: `http://localhost:8080/api/customer/machine/1`
  2. Kiểm tra tồn kho: `http://localhost:8080/api/inventory/machine/1`
  3. Thêm sản phẩm vào tồn kho qua giao diện quản lý (Tồn kho → Nhập hàng)

### Cách mở giao diện

1. **Chạy ứng dụng Spring Boot:**
   ```bash
   mvn spring-boot:run
   ```
   
   Hoặc nếu đã build JAR:
   ```bash
   java -jar target/api-gateway-restful-1.0.0.jar
   ```

2. **Mở trình duyệt và truy cập:**
   ```
   http://localhost:8080
   ```
   
   Giao diện sẽ tự động hiển thị tại địa chỉ này.

3. **Nếu gặp lỗi 404:**
   - Đảm bảo ứng dụng đã chạy thành công (xem log console)
   - Kiểm tra port 8080 có bị chiếm dụng không
   - Thử truy cập trực tiếp: `http://localhost:8080/index.html`

### Tính năng giao diện

- ✅ Dashboard với thống kê tổng quan
- ✅ Quản lý sản phẩm (CRUD, tìm kiếm, lọc)
- ✅ Quản lý tồn kho theo máy
- ✅ Quản lý máy bán hàng
- ✅ Quản lý đơn hàng (xem, lọc, hủy)
- ✅ Thanh toán QR PayOS
- ✅ Báo cáo & Thống kê với biểu đồ
- ✅ Thông báo & Cảnh báo realtime
- ✅ Responsive design (mobile-friendly)
- ✅ UI hiện đại với Font Awesome icons

### Cấu trúc giao diện

Các file giao diện được đặt trong:
```
src/main/resources/static/
├── index.html          # Trang chính
├── css/
│   └── style.css      # Stylesheet
└── js/
    ├── api.js         # API client
    └── app.js         # Application logic
```

Spring Boot tự động serve các file trong thư mục `static/` tại root path.

### Cấu trúc giao diện

```
src/main/resources/static/
├── index.html          # Trang chính
├── css/
│   └── style.css      # Stylesheet
└── js/
    ├── api.js         # API client
    └── app.js         # Application logic
```

## API Endpoints

### Quản lý Sản phẩm

#### 1. Lấy tất cả sản phẩm
```
GET /api/products
```

#### 2. Lấy sản phẩm theo ID
```
GET /api/products/{id}
```

#### 3. Lấy sản phẩm theo danh mục
```
GET /api/products/category/{category}
```
Categories: `NUOC_NGOT`, `NUOC_SUOI`, `CA_PHE`, `TRA`, `NUOC_TANG_LUC`

#### 4. Lấy sản phẩm theo trạng thái
```
GET /api/products/status/{status}
```
Statuses: `CON_HANG`, `HET_HANG`, `TAM_NGUNG_BAN`

#### 5. Tìm kiếm sản phẩm
```
GET /api/products/search?keyword={keyword}
```

#### 6. Lấy giá hiện tại của sản phẩm (theo khung giờ)
```
GET /api/products/{id}/current-price
```

#### 7. Tạo sản phẩm mới
```
POST /api/products
Content-Type: application/json

{
  "name": "Coca Cola",
  "category": "NUOC_NGOT",
  "basePrice": 15000,
  "status": "CON_HANG",
  "priceSchedules": [
    {
      "startTime": "18:00",
      "endTime": "22:00",
      "price": 18000,
      "description": "Khung giờ vàng"
    }
  ]
}
```

#### 8. Cập nhật sản phẩm
```
PUT /api/products/{id}
Content-Type: application/json

{
  "name": "Coca Cola",
  "category": "NUOC_NGOT",
  "basePrice": 16000,
  "status": "CON_HANG",
  "priceSchedules": [...]
}
```

#### 9. Xóa sản phẩm
```
DELETE /api/products/{id}
```

#### 10. Upload hình ảnh sản phẩm
```
POST /api/products/{id}/upload-image
Content-Type: multipart/form-data

file: [image file]
```

### Quản lý File

#### 11. Lấy hình ảnh sản phẩm
```
GET /api/files/images/{filename}
```

### Tiện ích

#### 12. Lấy danh sách danh mục
```
GET /api/products/categories
```

#### 13. Lấy danh sách trạng thái
```
GET /api/products/statuses
```

## Ví dụ sử dụng

### Tạo sản phẩm với khung giờ vàng

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Cà phê đen",
    "category": "CA_PHE",
    "basePrice": 20000,
    "status": "CON_HANG",
    "priceSchedules": [
      {
        "startTime": "07:00",
        "endTime": "09:00",
        "price": 25000,
        "description": "Giờ cao điểm sáng"
      },
      {
        "startTime": "17:00",
        "endTime": "19:00",
        "price": 25000,
        "description": "Giờ cao điểm chiều"
      }
    ]
  }'
```

### Upload hình ảnh

```bash
curl -X POST http://localhost:8080/api/products/1/upload-image \
  -F "file=@/path/to/image.jpg"
```

## API Quản lý Tồn kho

### Quản lý Máy

#### 1. Lấy tất cả máy
```
GET /api/machines
```

#### 2. Lấy máy theo ID
```
GET /api/machines/{id}
```

#### 3. Lấy máy theo mã
```
GET /api/machines/code/{code}
```

#### 4. Lấy danh sách máy online
```
GET /api/machines/online
```

#### 5. Lấy danh sách máy offline
```
GET /api/machines/offline
```

#### 6. Tạo máy mới
```
POST /api/machines
Content-Type: application/json

{
  "code": "M001",
  "name": "Máy bán hàng số 1",
  "location": "Tầng 1, Khu A",
  "status": true
}
```

#### 7. Cập nhật máy
```
PUT /api/machines/{id}
Content-Type: application/json

{
  "code": "M001",
  "name": "Máy bán hàng số 1",
  "location": "Tầng 1, Khu A",
  "status": true
}
```

#### 8. Cập nhật trạng thái online/offline và nhiệt độ
```
PUT /api/machines/{id}/status
Content-Type: application/json

{
  "isOnline": true,
  "temperature": 4.5
}
```

#### 9. Xóa máy
```
DELETE /api/machines/{id}
```

### Quản lý Tồn kho

#### 7. Lấy tất cả tồn kho
```
GET /api/inventory
```

#### 8. Lấy tồn kho theo máy
```
GET /api/inventory/machine/{machineId}
```

#### 9. Lấy tồn kho của sản phẩm trong máy
```
GET /api/inventory/machine/{machineId}/product/{productId}
```

#### 10. Lấy danh sách sản phẩm sắp hết hàng (tất cả máy)
```
GET /api/inventory/low-stock
```

#### 11. Lấy danh sách sản phẩm sắp hết hàng theo máy
```
GET /api/inventory/low-stock/machine/{machineId}
```

#### 12. Nhập hàng (tự động cập nhật số lượng)
```
POST /api/inventory/stock-in
Content-Type: application/json

{
  "machineId": 1,
  "productId": 1,
  "quantity": 50,
  "note": "Nhập hàng từ nhà cung cấp",
  "createdBy": "admin"
}
```

#### 13. Cập nhật ngưỡng cảnh báo
```
PUT /api/inventory/machine/{machineId}/product/{productId}/threshold?threshold=20
```

#### 14. Xuất báo cáo tồn kho theo máy
```
GET /api/inventory/machine/{machineId}/report
```

Response:
```json
{
  "machine": {
    "id": 1,
    "code": "M001",
    "name": "Máy bán hàng số 1",
    "location": "Tầng 1, Khu A",
    "status": true
  },
  "items": [
    {
      "product": {...},
      "quantity": 15,
      "threshold": 10,
      "lowStock": false
    }
  ],
  "totalItems": 10,
  "lowStockCount": 2
}
```

#### 15. Lấy lịch sử nhập hàng theo máy
```
GET /api/inventory/machine/{machineId}/history
```

#### 16. Lấy lịch sử nhập hàng theo khoảng thời gian
```
GET /api/inventory/machine/{machineId}/history/range?startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59
```

## API Quản lý Bảo trì

### Lịch sử Bảo trì

#### 1. Lấy tất cả lịch sử bảo trì
```
GET /api/maintenance
```

#### 2. Lấy lịch sử bảo trì theo máy
```
GET /api/maintenance/machine/{machineId}
```

#### 3. Lấy lịch sử bảo trì theo khoảng thời gian
```
GET /api/maintenance/machine/{machineId}/range?startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59
```

#### 4. Lấy danh sách bảo trì sắp tới
```
GET /api/maintenance/upcoming
```

#### 5. Tạo lịch sử bảo trì
```
POST /api/maintenance/machine/{machineId}
Content-Type: application/json

{
  "maintenanceType": "ROUTINE",
  "description": "Bảo trì định kỳ tháng 1",
  "cost": 500000,
  "performedBy": "Nguyễn Văn A",
  "maintenanceDate": "2024-01-15T10:00:00",
  "nextMaintenanceDate": "2024-02-15T10:00:00"
}
```

Maintenance Types: `ROUTINE`, `REPAIR`, `CLEANING`, `INSPECTION`, `UPGRADE`, `OTHER`

#### 6. Cập nhật lịch sử bảo trì
```
PUT /api/maintenance/{id}
Content-Type: application/json

{
  "maintenanceType": "REPAIR",
  "description": "Sửa chữa máy lạnh",
  "cost": 1000000,
  "performedBy": "Nguyễn Văn B",
  "maintenanceDate": "2024-01-20T14:00:00",
  "nextMaintenanceDate": "2024-02-20T14:00:00"
}
```

#### 7. Xóa lịch sử bảo trì
```
DELETE /api/maintenance/{id}
```

## API Quản lý Sơ đồ Vị trí (Machine Slots)

### Quản lý Slot trong Máy

#### 1. Lấy tất cả slot của máy
```
GET /api/machines/{machineId}/slots
```

#### 2. Lấy thông tin slot theo mã
```
GET /api/machines/{machineId}/slots/{slotCode}
```

#### 3. Tạo slot mới
```
POST /api/machines/{machineId}/slots
Content-Type: application/json

{
  "slotCode": "A1",
  "productId": 1,
  "rowPosition": 1,
  "columnPosition": 1,
  "capacity": 20,
  "isActive": true
}
```

#### 4. Cập nhật slot
```
PUT /api/machines/{machineId}/slots/{slotCode}
Content-Type: application/json

{
  "slotCode": "A1",
  "productId": 2,
  "rowPosition": 1,
  "columnPosition": 1,
  "capacity": 25,
  "isActive": true
}
```

#### 5. Gán sản phẩm vào slot
```
PUT /api/machines/{machineId}/slots/{slotCode}/assign-product/{productId}
```

#### 6. Gỡ sản phẩm khỏi slot
```
PUT /api/machines/{machineId}/slots/{slotCode}/remove-product
```

#### 7. Xóa slot
```
DELETE /api/machines/{machineId}/slots/{slotCode}
```

## API Quản lý Đơn hàng

### Quản lý Đơn hàng

#### 1. Lấy tất cả đơn hàng
```
GET /api/orders
```

#### 2. Lấy đơn hàng theo ID
```
GET /api/orders/{id}
```

#### 3. Lấy đơn hàng theo mã đơn hàng
```
GET /api/orders/code/{orderCode}
```

#### 4. Lấy đơn hàng theo trạng thái
```
GET /api/orders/status/{orderStatus}
```
Order Statuses: `PENDING`, `PROCESSING`, `COMPLETED`, `CANCELLED`

#### 5. Lấy đơn hàng theo trạng thái thanh toán
```
GET /api/orders/payment-status/{paymentStatus}
```
Payment Statuses: `PENDING`, `PAID`, `REFUNDED`, `FAILED`

#### 6. Lấy đơn hàng theo máy
```
GET /api/orders/machine/{machineId}
```

#### 7. Lọc đơn hàng (theo ngày, máy, trạng thái)
```
GET /api/orders/filter?machineId=1&orderStatus=PENDING&paymentStatus=PAID&startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59
```

#### 8. Tạo đơn hàng mới
```
POST /api/orders
Content-Type: application/json

{
  "machineId": 1,
  "orderItems": [
    {
      "productId": 1,
      "quantity": 2,
      "slotCode": "A1"
    },
    {
      "productId": 2,
      "quantity": 1,
      "slotCode": "A2"
    }
  ],
  "paymentMethod": "QR_CODE",
  "paymentStatus": "PENDING",
  "customerName": "Nguyễn Văn A",
  "customerPhone": "0123456789",
  "note": "Giao hàng nhanh"
}
```

#### 9. Hủy đơn hàng (chỉ khi chưa thanh toán)
```
PUT /api/orders/{id}/cancel
```

#### 10. Cập nhật trạng thái đơn hàng
```
PUT /api/orders/{id}/status?orderStatus=COMPLETED
```

#### 11. Cập nhật trạng thái thanh toán
```
PUT /api/orders/{id}/payment-status?paymentStatus=PAID
```

#### 12. Export đơn hàng ra Excel
```
GET /api/orders/export/excel?machineId=1&orderStatus=PENDING&startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59
```

#### 13. Export đơn hàng ra CSV
```
GET /api/orders/export/csv?machineId=1&orderStatus=PENDING&startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59
```

#### 14. Lấy danh sách trạng thái đơn hàng
```
GET /api/orders/statuses
```

#### 15. Lấy danh sách trạng thái thanh toán
```
GET /api/orders/payment-statuses
```

## API Thanh toán QR PayOS

### Quản lý Thanh toán

#### 1. Tạo mã QR thanh toán
```
POST /api/payments/create-qr
Content-Type: application/json

{
  "orderId": 1,
  "description": "Thanh toán đơn hàng ORD123456",
  "expiredAt": 300
}
```

Response:
```json
{
  "id": 1,
  "order": {...},
  "payosCode": "123456789",
  "qrCode": "data:image/png;base64,...",
  "checkoutUrl": "https://pay.payos.vn/web/...",
  "status": "PENDING",
  "amount": 50000,
  "expiredAt": "2024-01-15T10:05:00"
}
```

#### 2. Kiểm tra trạng thái thanh toán realtime
```
GET /api/payments/status/{orderId}
```

#### 3. Webhook từ PayOS (PayOS sẽ gọi endpoint này)
```
POST /api/payments/webhook
Content-Type: application/json

{
  "code": "00",
  "desc": "Success",
  "data": {
    "orderCode": "123456789",
    "amount": 50000,
    "description": "Thanh toán đơn hàng",
    ...
  }
}
```

#### 4. Lấy tất cả lịch sử giao dịch
```
GET /api/payments/transactions
```

#### 5. Lấy lịch sử giao dịch theo ID
```
GET /api/payments/transactions/{id}
```

#### 6. Lấy lịch sử giao dịch theo khoảng thời gian
```
GET /api/payments/transactions/range?startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59
```

#### 7. Lấy lịch sử giao dịch theo trạng thái
```
GET /api/payments/transactions/status/{status}
```
Status: `PENDING`, `PROCESSING`, `PAID`, `EXPIRED`, `CANCELLED`, `FAILED`

## API Xả hàng tự động

### Quản lý Xả hàng

#### 1. Xả hàng cho đơn hàng
```
POST /api/dispense
Content-Type: application/json

{
  "orderId": 1,
  "simulate": false
}
```

Response:
```json
{
  "orderId": 1,
  "orderCode": "ORD123456",
  "overallStatus": "SUCCESS",
  "message": "Xả hàng thành công cho tất cả sản phẩm",
  "items": [
    {
      "id": 1,
      "product": {...},
      "slotCode": "A1",
      "quantity": 2,
      "status": "SUCCESS",
      "message": "Xả hàng thành công",
      "startedAt": "2024-01-15T10:00:00",
      "completedAt": "2024-01-15T10:00:03",
      "animationDuration": 3
    }
  ],
  "startedAt": "2024-01-15T10:00:00",
  "completedAt": "2024-01-15T10:00:05",
  "totalItems": 2,
  "successItems": 2,
  "failedItems": 0
}
```

#### 2. Mô phỏng xả hàng (animation)
```
POST /api/dispense/simulate/{orderId}
```

Endpoint này sẽ mô phỏng quá trình xả hàng với delay để frontend có thể hiển thị animation. 
Response bao gồm `animationDuration` (giây) để frontend biết thời gian hiển thị animation.

#### 3. Lấy lịch sử xả hàng của đơn hàng
```
GET /api/dispense/history/{orderId}
```

## API Báo cáo & Thống kê

### Báo cáo Doanh thu

#### 1. Doanh thu theo ngày/tuần/tháng
```
GET /api/reports/revenue?period=day&startDate=2024-01-01&endDate=2024-01-31
```

Parameters:
- `period`: "day", "week", hoặc "month"
- `startDate`: Ngày bắt đầu (ISO format: YYYY-MM-DD)
- `endDate`: Ngày kết thúc (ISO format: YYYY-MM-DD)

Response:
```json
{
  "period": "day",
  "startDate": "2024-01-01",
  "endDate": "2024-01-31",
  "totalRevenue": 5000000,
  "totalOrders": 150,
  "dataPoints": [
    {
      "label": "2024-01-01",
      "revenue": 150000,
      "orderCount": 5,
      "date": "2024-01-01"
    }
  ]
}
```

#### 2. Sản phẩm bán chạy nhất
```
GET /api/reports/top-products?limit=10&startDate=2024-01-01&endDate=2024-01-31
```

Response:
```json
[
  {
    "product": {...},
    "totalQuantity": 500,
    "totalRevenue": 7500000,
    "orderCount": 120,
    "averagePrice": 15000
  }
]
```

#### 3. Doanh thu theo máy
```
GET /api/reports/machine-revenue?startDate=2024-01-01&endDate=2024-01-31
```

Response:
```json
[
  {
    "machine": {...},
    "totalRevenue": 2000000,
    "totalOrders": 50,
    "successfulOrders": 48,
    "failedOrders": 2,
    "averageOrderValue": 40000
  }
]
```

#### 4. Biểu đồ doanh thu (Line chart, Bar chart)
```
GET /api/reports/revenue-chart?chartType=line&period=day&startDate=2024-01-01&endDate=2024-01-31
```

Parameters:
- `chartType`: "line" hoặc "bar"
- `period`: "day", "week", hoặc "month"

Response (format Chart.js):
```json
{
  "chartType": "line",
  "title": "Doanh thu theo ngày",
  "labels": ["2024-01-01", "2024-01-02", ...],
  "datasets": [
    {
      "label": "Doanh thu (VNĐ)",
      "data": [150000, 200000, ...],
      "backgroundColor": "rgba(54, 162, 235, 0.2)",
      "borderColor": "rgba(54, 162, 235, 1)"
    }
  ]
}
```

#### 5. Số lượng đơn hàng thành công/thất bại
```
GET /api/reports/order-statistics?startDate=2024-01-01&endDate=2024-01-31
```

Response:
```json
{
  "totalOrders": 200,
  "successfulOrders": 180,
  "failedOrders": 15,
  "pendingOrders": 5,
  "successRate": 90.0,
  "failureRate": 7.5,
  "ordersByStatus": {
    "COMPLETED": 100,
    "DISPENSED": 80,
    "CANCELLED": 15,
    "PENDING": 5
  }
}
```

#### 6. Tỉ lệ chuyển đổi (Conversion rate)
```
GET /api/reports/conversion-rate?startDate=2024-01-01&endDate=2024-01-31
```

Response:
```json
{
  "totalOrdersCreated": 200,
  "ordersPaid": 190,
  "ordersDispensed": 180,
  "ordersCompleted": 100,
  "paymentConversionRate": 95.0,
  "dispenseConversionRate": 90.0,
  "completionConversionRate": 50.0,
  "overallConversionRate": 50.0
}
```

## API Thông báo & Cảnh báo

### Quản lý Thông báo

#### 1. Lấy tất cả thông báo
```
GET /api/notifications
```

#### 2. Lấy thông báo chưa đọc
```
GET /api/notifications/unread
```

#### 3. Lấy thông báo chưa xử lý
```
GET /api/notifications/unresolved
```

#### 4. Lấy số lượng thông báo chưa đọc
```
GET /api/notifications/unread-count
```

Response:
```json
{
  "count": 5
}
```

#### 5. Đánh dấu đã đọc
```
PUT /api/notifications/{id}/read
```

#### 6. Đánh dấu đã xử lý
```
PUT /api/notifications/{id}/resolve?resolvedBy=admin
```

### Các loại cảnh báo tự động

Hệ thống tự động tạo cảnh báo cho:
- **LOW_STOCK**: Tồn kho thấp (kiểm tra mỗi 5 phút)
- **MACHINE_OFFLINE**: Máy offline (kiểm tra mỗi 2 phút)
- **HIGH_TEMPERATURE**: Nhiệt độ cao > 8°C (kiểm tra mỗi 5 phút)
- **STUCK_PRODUCT**: Kẹt hàng (khi xả hàng thất bại)
- **PAYMENT_FAILED**: Thanh toán thất bại
- **DISPENSE_FAILED**: Xả hàng thất bại
- **MAINTENANCE_DUE**: Đến hạn bảo trì

Response mẫu:
```json
{
  "id": 1,
  "type": "LOW_STOCK",
  "severity": "WARNING",
  "title": "Cảnh báo tồn kho thấp",
  "message": "Sản phẩm Coca Cola tại máy Máy bán hàng số 1 chỉ còn 5 sản phẩm (ngưỡng: 10)",
  "machine": {...},
  "product": {...},
  "isRead": false,
  "isResolved": false,
  "createdAt": "2024-01-15T10:00:00"
}
```

## API Log lỗi hệ thống

### Quản lý System Logs

#### 1. Lấy tất cả logs
```
GET /api/logs
```

#### 2. Lấy logs lỗi (ERROR, FATAL)
```
GET /api/logs/errors
```

#### 3. Lấy logs theo category
```
GET /api/logs/category/{category}
```

Categories: `PAYMENT`, `DISPENSE`, `INVENTORY`, `MACHINE`, `SYSTEM`

#### 4. Lấy logs theo khoảng thời gian
```
GET /api/logs/range?startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59
```

#### 5. Lấy logs lỗi theo khoảng thời gian
```
GET /api/logs/errors/range?startDate=2024-01-01T00:00:00&endDate=2024-01-31T23:59:59
```

Response mẫu:
```json
{
  "id": 1,
  "logLevel": "ERROR",
  "category": "DISPENSE",
  "message": "Xả hàng thất bại cho đơn hàng ORD123456",
  "details": "{\"orderId\": 1, \"machineId\": 1, \"error\": \"Machine offline\"}",
  "machine": {...},
  "order": {...},
  "errorStack": "java.lang.Exception: Machine offline\n  at ...",
  "userId": "admin",
  "ipAddress": "192.168.1.100",
  "createdAt": "2024-01-15T10:00:00"
}
```

## Cấu hình

File `application.yml` chứa các cấu hình:
- Port: 8080
- Database: H2 (in-memory) cho development
- Upload directory: `./uploads/images`
- Max file size: 10MB
- PayOS configuration:
  - `payos.client-id`: Client ID từ PayOS
  - `payos.api-key`: API Key từ PayOS
  - `payos.checksum-key`: Checksum Key từ PayOS
  - `payos.base-url`: https://api-merchant.payos.vn
  - `payos.webhook-url`: URL để nhận webhook từ PayOS
  - `payos.cancel-url`: URL khi khách hủy thanh toán
  - `payos.return-url`: URL khi thanh toán thành công

## Database

Ứng dụng sử dụng H2 Database trong development mode. Truy cập H2 Console tại:
```
http://localhost:8080/h2-console
```

JDBC URL: `jdbc:h2:mem:testdb`
Username: `sa`
Password: (để trống)

## Ví dụ sử dụng Quản lý Tồn kho

### Tạo máy và nhập hàng

```bash
# Tạo máy mới
curl -X POST http://localhost:8080/api/machines \
  -H "Content-Type: application/json" \
  -d '{
    "code": "M001",
    "name": "Máy bán hàng số 1",
    "location": "Tầng 1, Khu A",
    "status": true
  }'

# Nhập hàng vào máy
curl -X POST http://localhost:8080/api/inventory/stock-in \
  -H "Content-Type: application/json" \
  -d '{
    "machineId": 1,
    "productId": 1,
    "quantity": 50,
    "note": "Nhập hàng từ nhà cung cấp",
    "createdBy": "admin"
  }'

# Xem tồn kho theo máy
curl http://localhost:8080/api/inventory/machine/1

# Xem báo cáo tồn kho
curl http://localhost:8080/api/inventory/machine/1/report

# Xem cảnh báo sắp hết hàng
curl http://localhost:8080/api/inventory/low-stock/machine/1

# Xem lịch sử nhập hàng
curl http://localhost:8080/api/inventory/machine/1/history
```

## Cấu hình PayOS

Để sử dụng tính năng thanh toán QR PayOS, bạn cần:

1. Đăng ký tài khoản tại [PayOS](https://pay.payos.vn)
2. Lấy các thông tin sau từ PayOS Dashboard:
   - Client ID
   - API Key
   - Checksum Key
3. Cấu hình trong `application.yml` hoặc sử dụng environment variables:
   ```yaml
   payos:
     client-id: ${PAYOS_CLIENT_ID}
     api-key: ${PAYOS_API_KEY}
     checksum-key: ${PAYOS_CHECKSUM_KEY}
   ```
4. Cấu hình webhook URL trong PayOS Dashboard trỏ đến:
   ```
   https://your-domain.com/api/payments/webhook
   ```

## Lưu ý

- Hình ảnh được lưu trong thư mục `./uploads/images`
- Hỗ trợ các định dạng: JPG, JPEG, PNG, GIF
- Giá theo khung giờ hỗ trợ cả khung giờ qua đêm (ví dụ: 22:00 - 06:00)
- Tồn kho được quản lý theo từng máy, mỗi máy có thể có số lượng khác nhau cho cùng một sản phẩm
- Ngưỡng cảnh báo mặc định là 10, có thể tùy chỉnh cho từng sản phẩm trong từng máy
- Thanh toán QR PayOS: Mã QR có thời hạn 5 phút, tự động hủy đơn hàng nếu không thanh toán trong thời gian này
- Scheduled tasks tự động:
  - Mỗi 1 phút: Kiểm tra và hủy đơn hàng hết hạn
  - Mỗi 2 phút: Kiểm tra máy offline
  - Mỗi 5 phút: Kiểm tra tồn kho thấp và nhiệt độ cao
- Cảnh báo tự động được tạo khi phát hiện vấn đề, tránh spam bằng cách kiểm tra cảnh báo chưa xử lý trước đó