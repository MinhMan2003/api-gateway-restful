# API Documentation - Vending Machine Management System

## Base URL
```
http://localhost:8080/api
```

## Authentication
Hiện tại API không yêu cầu authentication. Tất cả endpoints đều public.

---

## 1. Products API (`/api/products`)

### 1.1 Get All Products
**GET** `/api/products`

**Response:**
```json
[
  {
    "id": 1,
    "name": "Coca Cola",
    "category": "NUOC_NGOT",
    "imageUrl": "/api/files/images/product_1.jpg",
    "basePrice": 15000.0,
    "status": "CON_HANG",
    "priceSchedules": [],
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  }
]
```

### 1.2 Get Product By ID
**GET** `/api/products/{id}`

**Path Parameters:**
- `id` (Long, required): Product ID

**Response:** Same as 1.1 (single object)

### 1.3 Get Products By Category
**GET** `/api/products/category/{category}`

**Path Parameters:**
- `category` (String, required): Product category
  - `NUOC_NGOT` - Nước ngọt
  - `NUOC_SUOI` - Nước suối
  - `CA_PHE` - Cà phê
  - `TRA` - Trà
  - `NUOC_TANG_LUC` - Nước tăng lực

**Response:** Array of ProductDTO

### 1.4 Get Products By Status
**GET** `/api/products/status/{status}`

**Path Parameters:**
- `status` (String, required): Product status
  - `CON_HANG` - Còn hàng
  - `HET_HANG` - Hết hàng
  - `TAM_NGUNG_BAN` - Tạm ngưng bán

**Response:** Array of ProductDTO

### 1.5 Search Products
**GET** `/api/products/search?keyword={keyword}`

**Query Parameters:**
- `keyword` (String, required): Search keyword

**Response:** Array of ProductDTO

### 1.6 Get Current Price
**GET** `/api/products/{id}/current-price`

**Path Parameters:**
- `id` (Long, required): Product ID

**Response:**
```json
{
  "productId": 1,
  "currentPrice": 18000.0
}
```

### 1.7 Create Product
**POST** `/api/products`

**Request Body:**
```json
{
  "name": "Coca Cola",
  "category": "NUOC_NGOT",
  "basePrice": 15000.0,
  "status": "CON_HANG"
}
```

**Response:** ProductDTO (201 Created)

### 1.8 Update Product
**PUT** `/api/products/{id}`

**Path Parameters:**
- `id` (Long, required): Product ID

**Request Body:** Same as 1.7

**Response:** ProductDTO

### 1.9 Delete Product
**DELETE** `/api/products/{id}`

**Path Parameters:**
- `id` (Long, required): Product ID

**Response:**
```json
{
  "message": "Xóa sản phẩm thành công"
}
```

### 1.10 Upload Product Image
**POST** `/api/products/{id}/upload-image`

**Path Parameters:**
- `id` (Long, required): Product ID

**Request:**
- Content-Type: `multipart/form-data`
- `file` (File, required): Image file

**Response:** ProductDTO with updated imageUrl

### 1.11 Get Categories
**GET** `/api/products/categories`

**Response:**
```json
{
  "NUOC_NGOT": "Nước ngọt",
  "NUOC_SUOI": "Nước suối",
  "CA_PHE": "Cà phê",
  "TRA": "Trà",
  "NUOC_TANG_LUC": "Nước tăng lực"
}
```

### 1.12 Get Statuses
**GET** `/api/products/statuses`

**Response:**
```json
{
  "CON_HANG": "Còn hàng",
  "HET_HANG": "Hết hàng",
  "TAM_NGUNG_BAN": "Tạm ngưng bán"
}
```

---

## 2. Inventory API (`/api/inventory`)

### 2.1 Get All Inventories
**GET** `/api/inventory`

**Response:**
```json
[
  {
    "id": 1,
    "machine": {
      "id": 1,
      "code": "VM001",
      "name": "Máy 1"
    },
    "product": {
      "id": 1,
      "name": "Coca Cola"
    },
    "quantity": 100,
    "threshold": 10,
    "lowStock": false,
    "lastRestockedAt": "2024-01-01T10:00:00",
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  }
]
```

### 2.2 Get Inventories By Machine
**GET** `/api/inventory/machine/{machineId}`

**Path Parameters:**
- `machineId` (Long, required): Machine ID

**Response:** Array of InventoryDTO

### 2.3 Get Inventory
**GET** `/api/inventory/machine/{machineId}/product/{productId}`

**Path Parameters:**
- `machineId` (Long, required): Machine ID
- `productId` (Long, required): Product ID

**Response:** InventoryDTO

### 2.4 Get Low Stock Items
**GET** `/api/inventory/low-stock`

**Response:** Array of InventoryDTO (items with quantity < threshold)

### 2.5 Get Low Stock Items By Machine
**GET** `/api/inventory/low-stock/machine/{machineId}`

**Path Parameters:**
- `machineId` (Long, required): Machine ID

**Response:** Array of InventoryDTO

### 2.6 Stock In
**POST** `/api/inventory/stock-in`

**Request Body:**
```json
{
  "machineId": 1,
  "productId": 1,
  "quantity": 50,
  "note": "Nhập hàng lần 1",
  "createdBy": "Admin"
}
```

**Response:** InventoryDTO

### 2.7 Update Threshold
**PUT** `/api/inventory/machine/{machineId}/product/{productId}/threshold?threshold={threshold}`

**Path Parameters:**
- `machineId` (Long, required): Machine ID
- `productId` (Long, required): Product ID

**Query Parameters:**
- `threshold` (Integer, required): New threshold value

**Response:** InventoryDTO

### 2.8 Generate Inventory Report
**GET** `/api/inventory/machine/{machineId}/report`

**Path Parameters:**
- `machineId` (Long, required): Machine ID

**Response:**
```json
{
  "machineId": 1,
  "totalProducts": 10,
  "totalQuantity": 500,
  "lowStockItems": 2,
  "items": []
}
```

### 2.9 Get Inventory History
**GET** `/api/inventory/machine/{machineId}/history`

**Path Parameters:**
- `machineId` (Long, required): Machine ID

**Response:**
```json
[
  {
    "id": 1,
    "machine": {...},
    "product": {...},
    "type": "IN",
    "quantity": 50,
    "quantityBefore": 50,
    "quantityAfter": 100,
    "note": "Nhập hàng lần 1",
    "createdBy": "Admin",
    "createdAt": "2024-01-01T10:00:00"
  }
]
```

### 2.10 Get Inventory History By Date Range
**GET** `/api/inventory/machine/{machineId}/history/range?startDate={startDate}&endDate={endDate}`

**Path Parameters:**
- `machineId` (Long, required): Machine ID

**Query Parameters:**
- `startDate` (DateTime, required): ISO 8601 format (e.g., `2024-01-01T00:00:00`)
- `endDate` (DateTime, required): ISO 8601 format

**Response:** Array of InventoryHistoryDTO

---

## 3. Machines API (`/api/machines`)

### 3.1 Get All Machines
**GET** `/api/machines`

**Response:**
```json
[
  {
    "id": 1,
    "code": "VM001",
    "name": "Máy bán hàng 1",
    "location": "Tầng 1, Khu A",
    "status": true,
    "isOnline": true,
    "lastOnlineAt": "2024-01-01T10:00:00",
    "temperature": 25.0,
    "lastTemperatureUpdate": "2024-01-01T10:00:00",
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  }
]
```

### 3.2 Get Machine By ID
**GET** `/api/machines/{id}`

**Path Parameters:**
- `id` (Long, required): Machine ID

**Response:** MachineDTO

### 3.3 Get Machine By Code
**GET** `/api/machines/code/{code}`

**Path Parameters:**
- `code` (String, required): Machine code

**Response:** MachineDTO

### 3.4 Create Machine
**POST** `/api/machines`

**Request Body:**
```json
{
  "code": "VM001",
  "name": "Máy bán hàng 1",
  "location": "Tầng 1, Khu A"
}
```

**Response:** MachineDTO (201 Created)

### 3.5 Update Machine
**PUT** `/api/machines/{id}`

**Path Parameters:**
- `id` (Long, required): Machine ID

**Request Body:** Same as 3.4

**Response:** MachineDTO

### 3.6 Delete Machine
**DELETE** `/api/machines/{id}`

**Path Parameters:**
- `id` (Long, required): Machine ID

**Response:**
```json
{
  "message": "Xóa máy thành công"
}
```

### 3.7 Update Machine Status
**PUT** `/api/machines/{id}/status`

**Path Parameters:**
- `id` (Long, required): Machine ID

**Request Body:**
```json
{
  "status": true,
  "isOnline": true,
  "temperature": 25.0
}
```

**Response:** MachineDTO

### 3.8 Get Online Machines
**GET** `/api/machines/online`

**Response:** Array of MachineDTO

### 3.9 Get Offline Machines
**GET** `/api/machines/offline`

**Response:** Array of MachineDTO

---

## 4. Machine Slots API (`/api/machines/{machineId}/slots`)

### 4.1 Get Slots By Machine
**GET** `/api/machines/{machineId}/slots`

**Path Parameters:**
- `machineId` (Long, required): Machine ID

**Response:**
```json
[
  {
    "id": 1,
    "machineId": 1,
    "slotCode": "A1",
    "product": {
      "id": 1,
      "name": "Coca Cola"
    },
    "capacity": 20,
    "currentQuantity": 15
  }
]
```

### 4.2 Get Slot
**GET** `/api/machines/{machineId}/slots/{slotCode}`

**Path Parameters:**
- `machineId` (Long, required): Machine ID
- `slotCode` (String, required): Slot code (e.g., "A1", "B2")

**Response:** MachineSlotDTO

### 4.3 Create Slot
**POST** `/api/machines/{machineId}/slots`

**Path Parameters:**
- `machineId` (Long, required): Machine ID

**Request Body:**
```json
{
  "slotCode": "A1",
  "capacity": 20
}
```

**Response:** MachineSlotDTO (201 Created)

### 4.4 Update Slot
**PUT** `/api/machines/{machineId}/slots/{slotCode}`

**Path Parameters:**
- `machineId` (Long, required): Machine ID
- `slotCode` (String, required): Slot code

**Request Body:** Same as 4.3

**Response:** MachineSlotDTO

### 4.5 Delete Slot
**DELETE** `/api/machines/{machineId}/slots/{slotCode}`

**Path Parameters:**
- `machineId` (Long, required): Machine ID
- `slotCode` (String, required): Slot code

**Response:**
```json
{
  "message": "Xóa slot thành công"
}
```

### 4.6 Assign Product To Slot
**PUT** `/api/machines/{machineId}/slots/{slotCode}/assign-product/{productId}`

**Path Parameters:**
- `machineId` (Long, required): Machine ID
- `slotCode` (String, required): Slot code
- `productId` (Long, required): Product ID

**Response:** MachineSlotDTO

### 4.7 Remove Product From Slot
**PUT** `/api/machines/{machineId}/slots/{slotCode}/remove-product`

**Path Parameters:**
- `machineId` (Long, required): Machine ID
- `slotCode` (String, required): Slot code

**Response:** MachineSlotDTO

---

## 5. Orders API (`/api/orders`)

### 5.1 Get All Orders
**GET** `/api/orders`

**Response:**
```json
[
  {
    "id": 1,
    "orderCode": "ORD20240101001",
    "machine": {...},
    "orderItems": [
      {
        "id": 1,
        "product": {...},
        "quantity": 2,
        "price": 15000.0,
        "subtotal": 30000.0
      }
    ],
    "totalAmount": 30000.0,
    "orderStatus": "PENDING",
    "paymentStatus": "UNPAID",
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  }
]
```

### 5.2 Get Order By ID
**GET** `/api/orders/{id}`

**Path Parameters:**
- `id` (Long, required): Order ID

**Response:** OrderDTO

### 5.3 Get Order By Code
**GET** `/api/orders/code/{orderCode}`

**Path Parameters:**
- `orderCode` (String, required): Order code

**Response:** OrderDTO

### 5.4 Get Orders By Status
**GET** `/api/orders/status/{orderStatus}`

**Path Parameters:**
- `orderStatus` (String, required): Order status
  - `PENDING` - Chờ thanh toán
  - `PAID` - Đã thanh toán
  - `DISPENSED` - Đã xả hàng
  - `CANCELLED` - Đã hủy
  - `COMPLETED` - Hoàn thành

**Response:** Array of OrderDTO

### 5.5 Get Orders By Payment Status
**GET** `/api/orders/payment-status/{paymentStatus}`

**Path Parameters:**
- `paymentStatus` (String, required): Payment status
  - `UNPAID` - Chưa thanh toán
  - `PAID` - Đã thanh toán
  - `FAILED` - Thanh toán thất bại
  - `REFUNDED` - Đã hoàn tiền

**Response:** Array of OrderDTO

### 5.6 Get Orders By Machine
**GET** `/api/orders/machine/{machineId}`

**Path Parameters:**
- `machineId` (Long, required): Machine ID

**Response:** Array of OrderDTO

### 5.7 Filter Orders
**GET** `/api/orders/filter?machineId={machineId}&orderStatus={orderStatus}&paymentStatus={paymentStatus}&startDate={startDate}&endDate={endDate}`

**Query Parameters:**
- `machineId` (Long, optional): Machine ID
- `orderStatus` (String, optional): Order status
- `paymentStatus` (String, optional): Payment status
- `startDate` (DateTime, optional): ISO 8601 format
- `endDate` (DateTime, optional): ISO 8601 format

**Response:** Array of OrderDTO

### 5.8 Create Order
**POST** `/api/orders`

**Request Body:**
```json
{
  "machineId": 1,
  "orderItems": [
    {
      "productId": 1,
      "quantity": 2,
      "price": 15000.0
    }
  ]
}
```

**Response:** OrderDTO (201 Created)

### 5.9 Cancel Order
**PUT** `/api/orders/{id}/cancel`

**Path Parameters:**
- `id` (Long, required): Order ID

**Response:** OrderDTO

### 5.10 Update Order Status
**PUT** `/api/orders/{id}/status?orderStatus={orderStatus}`

**Path Parameters:**
- `id` (Long, required): Order ID

**Query Parameters:**
- `orderStatus` (String, required): New order status

**Response:** OrderDTO

### 5.11 Update Payment Status
**PUT** `/api/orders/{id}/payment-status?paymentStatus={paymentStatus}`

**Path Parameters:**
- `id` (Long, required): Order ID

**Query Parameters:**
- `paymentStatus` (String, required): New payment status

**Response:** OrderDTO

### 5.12 Export Orders To Excel
**GET** `/api/orders/export/excel?machineId={machineId}&orderStatus={orderStatus}&paymentStatus={paymentStatus}&startDate={startDate}&endDate={endDate}`

**Query Parameters:** Same as 5.7

**Response:** Excel file (application/vnd.openxmlformats-officedocument.spreadsheetml.sheet)

### 5.13 Export Orders To CSV
**GET** `/api/orders/export/csv?machineId={machineId}&orderStatus={orderStatus}&paymentStatus={paymentStatus}&startDate={startDate}&endDate={endDate}`

**Query Parameters:** Same as 5.7

**Response:** CSV file (text/csv)

### 5.14 Get Order Statuses
**GET** `/api/orders/statuses`

**Response:**
```json
{
  "PENDING": "Chờ thanh toán",
  "PAID": "Đã thanh toán",
  "DISPENSED": "Đã xả hàng",
  "CANCELLED": "Đã hủy",
  "COMPLETED": "Hoàn thành"
}
```

### 5.15 Get Payment Statuses
**GET** `/api/orders/payment-statuses`

**Response:**
```json
{
  "UNPAID": "Chưa thanh toán",
  "PAID": "Đã thanh toán",
  "FAILED": "Thanh toán thất bại",
  "REFUNDED": "Đã hoàn tiền"
}
```

---

## 6. Payments API (`/api/payments`)

### 6.1 Create QR Payment
**POST** `/api/payments/create-qr`

**Request Body:**
```json
{
  "orderId": 1,
  "description": "Thanh toán đơn hàng ORD20240101001"
}
```

**Response:**
```json
{
  "id": 1,
  "order": {...},
  "payosCode": "123456789",
  "qrCode": "data:image/png;base64,...",
  "checkoutUrl": "https://pay.payos.vn/web/...",
  "status": "PENDING",
  "amount": 30000.0,
  "description": "Thanh toán đơn hàng ORD20240101001",
  "createdAt": "2024-01-01T10:00:00",
  "updatedAt": "2024-01-01T10:00:00",
  "expiredAt": "2024-01-01T10:05:00",
  "paidAt": null,
  "isExpired": false
}
```

**Note:** Nếu PayOS chưa được cấu hình, hệ thống sẽ tự động chuyển sang chế độ DEMO và tạo QR code giả lập.

### 6.2 Get Payment Status
**GET** `/api/payments/status/{orderId}`

**Path Parameters:**
- `orderId` (Long, required): Order ID

**Response:** PaymentTransactionDTO

### 6.3 Handle Webhook
**POST** `/api/payments/webhook`

**Request Body:** PayOS webhook data (JSON string)

**Response:**
```json
{
  "status": "success",
  "message": "Webhook processed successfully"
}
```

### 6.4 Get All Transactions
**GET** `/api/payments/transactions`

**Response:** Array of PaymentTransactionDTO

### 6.5 Get Transaction By ID
**GET** `/api/payments/transactions/{id}`

**Path Parameters:**
- `id` (Long, required): Transaction ID

**Response:** PaymentTransactionDTO

### 6.6 Get Transactions By Date Range
**GET** `/api/payments/transactions/range?startDate={startDate}&endDate={endDate}`

**Query Parameters:**
- `startDate` (DateTime, required): ISO 8601 format
- `endDate` (DateTime, required): ISO 8601 format

**Response:** Array of PaymentTransactionDTO

### 6.7 Get Transactions By Status
**GET** `/api/payments/transactions/status/{status}`

**Path Parameters:**
- `status` (String, required): Transaction status
  - `PENDING` - Chờ thanh toán
  - `PAID` - Đã thanh toán
  - `CANCELLED` - Đã hủy
  - `EXPIRED` - Đã hết hạn

**Response:** Array of PaymentTransactionDTO

---

## 7. Dispense API (`/api/dispense`)

### 7.1 Dispense Order
**POST** `/api/dispense`

**Request Body:**
```json
{
  "orderId": 1,
  "simulate": false
}
```

**Response:**
```json
{
  "orderId": 1,
  "status": "SUCCESS",
  "items": [
    {
      "productId": 1,
      "productName": "Coca Cola",
      "quantity": 2,
      "slotCode": "A1",
      "status": "DISPENSED"
    }
  ],
  "message": "Xả hàng thành công"
}
```

### 7.2 Simulate Dispense
**POST** `/api/dispense/simulate/{orderId}`

**Path Parameters:**
- `orderId` (Long, required): Order ID

**Response:** DispenseResponse

### 7.3 Get Dispense History
**GET** `/api/dispense/history/{orderId}`

**Path Parameters:**
- `orderId` (Long, required): Order ID

**Response:**
```json
[
  {
    "productId": 1,
    "productName": "Coca Cola",
    "quantity": 2,
    "slotCode": "A1",
    "status": "DISPENSED",
    "dispensedAt": "2024-01-01T10:00:00"
  }
]
```

---

## 8. Reports API (`/api/reports`)

### 8.1 Get Revenue Report
**GET** `/api/reports/revenue?period={period}&startDate={startDate}&endDate={endDate}`

**Query Parameters:**
- `period` (String, required): Period type (`day`, `week`, `month`)
- `startDate` (Date, required): ISO 8601 date format (e.g., `2024-01-01`)
- `endDate` (Date, required): ISO 8601 date format

**Response:**
```json
{
  "period": "day",
  "startDate": "2024-01-01",
  "endDate": "2024-01-31",
  "totalRevenue": 5000000.0,
  "dataPoints": [
    {
      "date": "2024-01-01",
      "revenue": 150000.0,
      "orderCount": 10
    }
  ]
}
```

### 8.2 Get Top Products
**GET** `/api/reports/top-products?limit={limit}&startDate={startDate}&endDate={endDate}`

**Query Parameters:**
- `limit` (Integer, optional, default: 10): Number of top products
- `startDate` (Date, required): ISO 8601 date format
- `endDate` (Date, required): ISO 8601 date format

**Response:**
```json
[
  {
    "productId": 1,
    "productName": "Coca Cola",
    "totalSold": 500,
    "totalRevenue": 7500000.0
  }
]
```

### 8.3 Get Machine Revenue
**GET** `/api/reports/machine-revenue?startDate={startDate}&endDate={endDate}`

**Query Parameters:**
- `startDate` (Date, required): ISO 8601 date format
- `endDate` (Date, required): ISO 8601 date format

**Response:**
```json
[
  {
    "machineId": 1,
    "machineCode": "VM001",
    "machineName": "Máy bán hàng 1",
    "totalRevenue": 2000000.0,
    "orderCount": 50
  }
]
```

### 8.4 Get Order Statistics
**GET** `/api/reports/order-statistics?startDate={startDate}&endDate={endDate}`

**Query Parameters:**
- `startDate` (Date, required): ISO 8601 date format
- `endDate` (Date, required): ISO 8601 date format

**Response:**
```json
{
  "totalOrders": 100,
  "successfulOrders": 90,
  "failedOrders": 10,
  "cancelledOrders": 5,
  "totalRevenue": 5000000.0,
  "averageOrderValue": 50000.0
}
```

### 8.5 Get Conversion Rate
**GET** `/api/reports/conversion-rate?startDate={startDate}&endDate={endDate}`

**Query Parameters:**
- `startDate` (Date, required): ISO 8601 date format
- `endDate` (Date, required): ISO 8601 date format

**Response:**
```json
{
  "totalOrders": 100,
  "paidOrders": 90,
  "conversionRate": 90.0,
  "period": {
    "startDate": "2024-01-01",
    "endDate": "2024-01-31"
  }
}
```

### 8.6 Get Revenue Chart
**GET** `/api/reports/revenue-chart?chartType={chartType}&period={period}&startDate={startDate}&endDate={endDate}`

**Query Parameters:**
- `chartType` (String, required): Chart type (`line`, `bar`)
- `period` (String, required): Period type (`day`, `week`, `month`)
- `startDate` (Date, required): ISO 8601 date format
- `endDate` (Date, required): ISO 8601 date format

**Response:**
```json
{
  "chartType": "line",
  "period": "day",
  "labels": ["2024-01-01", "2024-01-02", ...],
  "data": [150000.0, 200000.0, ...]
}
```

---

## 9. Notifications API (`/api/notifications`)

### 9.1 Get All Notifications
**GET** `/api/notifications`

**Response:**
```json
[
  {
    "id": 1,
    "type": "LOW_STOCK",
    "title": "Cảnh báo tồn kho thấp",
    "message": "Sản phẩm Coca Cola sắp hết hàng",
    "severity": "WARNING",
    "isRead": false,
    "isResolved": false,
    "createdAt": "2024-01-01T10:00:00",
    "readAt": null,
    "resolvedAt": null,
    "resolvedBy": null
  }
]
```

### 9.2 Get Unread Notifications
**GET** `/api/notifications/unread`

**Response:** Array of NotificationDTO (isRead = false)

### 9.3 Get Unresolved Notifications
**GET** `/api/notifications/unresolved`

**Response:** Array of NotificationDTO (isResolved = false)

### 9.4 Get Unread Count
**GET** `/api/notifications/unread-count`

**Response:**
```json
{
  "count": 5
}
```

### 9.5 Mark As Read
**PUT** `/api/notifications/{id}/read`

**Path Parameters:**
- `id` (Long, required): Notification ID

**Response:** NotificationDTO

### 9.6 Mark As Resolved
**PUT** `/api/notifications/{id}/resolve?resolvedBy={resolvedBy}`

**Path Parameters:**
- `id` (Long, required): Notification ID

**Query Parameters:**
- `resolvedBy` (String, optional): User who resolved

**Response:** NotificationDTO

---

## 10. Maintenance API (`/api/maintenance`)

### 10.1 Get All Maintenance History
**GET** `/api/maintenance`

**Response:**
```json
[
  {
    "id": 1,
    "machine": {...},
    "type": "ROUTINE",
    "description": "Bảo trì định kỳ",
    "maintenanceDate": "2024-01-01T10:00:00",
    "nextMaintenanceDate": "2024-02-01T10:00:00",
    "technician": "Nguyễn Văn A",
    "notes": "Thay linh kiện",
    "createdAt": "2024-01-01T10:00:00"
  }
]
```

### 10.2 Get Maintenance History By Machine
**GET** `/api/maintenance/machine/{machineId}`

**Path Parameters:**
- `machineId` (Long, required): Machine ID

**Response:** Array of MaintenanceHistoryDTO

### 10.3 Get Maintenance History By Date Range
**GET** `/api/maintenance/machine/{machineId}/range?startDate={startDate}&endDate={endDate}`

**Path Parameters:**
- `machineId` (Long, required): Machine ID

**Query Parameters:**
- `startDate` (DateTime, required): ISO 8601 format
- `endDate` (DateTime, required): ISO 8601 format

**Response:** Array of MaintenanceHistoryDTO

### 10.4 Get Upcoming Maintenances
**GET** `/api/maintenance/upcoming`

**Response:** Array of MaintenanceHistoryDTO (scheduled for future)

### 10.5 Create Maintenance History
**POST** `/api/maintenance/machine/{machineId}`

**Path Parameters:**
- `machineId` (Long, required): Machine ID

**Request Body:**
```json
{
  "type": "ROUTINE",
  "description": "Bảo trì định kỳ",
  "maintenanceDate": "2024-01-01T10:00:00",
  "nextMaintenanceDate": "2024-02-01T10:00:00",
  "technician": "Nguyễn Văn A",
  "notes": "Thay linh kiện"
}
```

**Response:** MaintenanceHistoryDTO (201 Created)

### 10.6 Update Maintenance History
**PUT** `/api/maintenance/{id}`

**Path Parameters:**
- `id` (Long, required): Maintenance history ID

**Request Body:** Same as 10.5

**Response:** MaintenanceHistoryDTO

### 10.7 Delete Maintenance History
**DELETE** `/api/maintenance/{id}`

**Path Parameters:**
- `id` (Long, required): Maintenance history ID

**Response:**
```json
{
  "message": "Xóa lịch sử bảo trì thành công"
}
```

---

## 11. System Logs API (`/api/logs`)

### 11.1 Get All Logs
**GET** `/api/logs`

**Response:**
```json
[
  {
    "id": 1,
    "level": "ERROR",
    "category": "PAYMENT",
    "message": "Payment processing failed",
    "details": "Connection timeout",
    "createdAt": "2024-01-01T10:00:00"
  }
]
```

### 11.2 Get Error Logs
**GET** `/api/logs/errors`

**Response:** Array of SystemLogDTO (level = ERROR)

### 11.3 Get Logs By Category
**GET** `/api/logs/category/{category}`

**Path Parameters:**
- `category` (String, required): Log category

**Response:** Array of SystemLogDTO

### 11.4 Get Logs By Date Range
**GET** `/api/logs/range?startDate={startDate}&endDate={endDate}`

**Query Parameters:**
- `startDate` (DateTime, required): ISO 8601 format
- `endDate` (DateTime, required): ISO 8601 format

**Response:** Array of SystemLogDTO

### 11.5 Get Error Logs By Date Range
**GET** `/api/logs/errors/range?startDate={startDate}&endDate={endDate}`

**Query Parameters:**
- `startDate` (DateTime, required): ISO 8601 format
- `endDate` (DateTime, required): ISO 8601 format

**Response:** Array of SystemLogDTO

---

## 12. Customer API (`/api/customer`)

### 12.1 Get Available Products
**GET** `/api/customer/machine/{machineId}/products`

**Path Parameters:**
- `machineId` (Long, required): Machine ID

**Response:**
```json
[
  {
    "id": 1,
    "name": "Coca Cola",
    "category": "NUOC_NGOT",
    "basePrice": 15000.0,
    "currentPrice": 18000.0,
    "imageUrl": "/api/files/images/product_1.jpg",
    "quantity": 100,
    "available": true
  }
]
```

**Note:** Chỉ trả về sản phẩm có `quantity > 0` và `status = CON_HANG`.

### 12.2 Get Machine Info
**GET** `/api/customer/machine/{machineId}`

**Path Parameters:**
- `machineId` (Long, required): Machine ID

**Response:**
```json
{
  "id": 1,
  "code": "VM001",
  "name": "Máy bán hàng 1",
  "location": "Tầng 1, Khu A",
  "isOnline": true
}
```

---

## 13. Files API (`/api/files`)

### 13.1 Get Image
**GET** `/api/files/images/{filename}`

**Path Parameters:**
- `filename` (String, required): Image filename

**Response:** Image file (image/jpeg)

**Example:**
```
GET /api/files/images/product_1.jpg
```

---

## Error Responses

### Standard Error Format
```json
{
  "error": "Error message",
  "message": "Detailed error message",
  "details": "Additional error details"
}
```

### HTTP Status Codes
- `200 OK` - Request successful
- `201 Created` - Resource created successfully
- `400 Bad Request` - Invalid request data
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

---

## Enums

### ProductCategory
- `NUOC_NGOT` - Nước ngọt
- `NUOC_SUOI` - Nước suối
- `CA_PHE` - Cà phê
- `TRA` - Trà
- `NUOC_TANG_LUC` - Nước tăng lực

### ProductStatus
- `CON_HANG` - Còn hàng
- `HET_HANG` - Hết hàng
- `TAM_NGUNG_BAN` - Tạm ngưng bán

### OrderStatus
- `PENDING` - Chờ thanh toán
- `PAID` - Đã thanh toán
- `DISPENSED` - Đã xả hàng
- `CANCELLED` - Đã hủy
- `COMPLETED` - Hoàn thành

### PaymentStatus
- `UNPAID` - Chưa thanh toán
- `PAID` - Đã thanh toán
- `FAILED` - Thanh toán thất bại
- `REFUNDED` - Đã hoàn tiền

### PaymentTransactionStatus
- `PENDING` - Chờ thanh toán
- `PAID` - Đã thanh toán
- `CANCELLED` - Đã hủy
- `EXPIRED` - Đã hết hạn

### InventoryHistoryType
- `IN` - Nhập hàng
- `OUT` - Xuất hàng
- `ADJUSTMENT` - Điều chỉnh

### NotificationType
- `LOW_STOCK` - Cảnh báo tồn kho thấp
- `MACHINE_OFFLINE` - Máy offline
- `HIGH_TEMPERATURE` - Nhiệt độ cao
- `MACHINE_ERROR` - Lỗi máy
- `SYSTEM_ERROR` - Lỗi hệ thống

### AlertSeverity
- `INFO` - Thông tin
- `WARNING` - Cảnh báo
- `ERROR` - Lỗi
- `CRITICAL` - Nghiêm trọng

### MaintenanceType
- `ROUTINE` - Bảo trì định kỳ
- `REPAIR` - Sửa chữa
- `INSPECTION` - Kiểm tra
- `EMERGENCY` - Khẩn cấp

### LogLevel
- `INFO` - Thông tin
- `WARNING` - Cảnh báo
- `ERROR` - Lỗi
- `DEBUG` - Debug

### DispenseStatus
- `PENDING` - Chờ xả hàng
- `DISPENSED` - Đã xả hàng
- `FAILED` - Xả hàng thất bại

---

## Notes

1. **Date/Time Format**: Sử dụng ISO 8601 format
   - Date: `YYYY-MM-DD` (e.g., `2024-01-01`)
   - DateTime: `YYYY-MM-DDTHH:mm:ss` (e.g., `2024-01-01T10:00:00`)

2. **Currency**: Tất cả giá tiền được tính bằng VND (Vietnamese Dong)

3. **Pagination**: Hiện tại API không hỗ trợ pagination. Tất cả endpoints trả về toàn bộ dữ liệu.

4. **CORS**: Tất cả endpoints đều cho phép CORS từ mọi origin (`*`).

5. **PayOS Integration**: 
   - Nếu PayOS credentials chưa được cấu hình, hệ thống sẽ tự động chuyển sang chế độ DEMO
   - Trong chế độ DEMO, thanh toán sẽ tự động thành công sau 3 giây

6. **File Upload**: 
   - Maximum file size: 10MB
   - Allowed file types: Images (JPEG, PNG, GIF)
   - Files are stored in `uploads/` directory

---

## Testing

### Using cURL

```bash
# Get all products
curl http://localhost:8080/api/products

# Create a product
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Coca Cola",
    "category": "NUOC_NGOT",
    "basePrice": 15000.0,
    "status": "CON_HANG"
  }'

# Get inventory by machine
curl http://localhost:8080/api/inventory/machine/1

# Create order
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "machineId": 1,
    "orderItems": [
      {
        "productId": 1,
        "quantity": 2,
        "price": 15000.0
      }
    ]
  }'
```

### Using Postman

1. Import collection từ file JSON (nếu có)
2. Set base URL: `http://localhost:8080/api`
3. Test các endpoints theo nhóm

---

## Swagger UI

Nếu có cấu hình Swagger, truy cập:
```
http://localhost:8080/swagger-ui.html
```

---

## Support

Nếu có vấn đề hoặc câu hỏi, vui lòng liên hệ:
- Email: support@example.com
- GitHub: https://github.com/diengbtvu/api-gateway-restful.git


