# TÀI LIỆU API E-COMMERCE (CHUẨN NGHIỆP VỤ SHOPEE)

Tài liệu này định nghĩa hệ thống API chi tiết cho dự án. Mọi Endpoint đều được thiết kế chặt chẽ để khớp chính xác với cấu hình Route của API Gateway.

> **LƯU Ý QUAN TRỌNG VỀ ĐỊNH TUYẾN (ROUTING):** 
> Để API Gateway có thể forward (chuyển tiếp) chính xác, các API của cùng một Service đã được gom lại dùng chung các Prefix cụ thể. (Bạn nhớ cập nhật lại file `application.yaml` ở Gateway để thêm các Path tương ứng nhé).
>
> *(Tôi đã quét qua Codebase của bạn và đánh dấu **[x]** vào những API bạn đã code xong)*

---

## 1. Auth & User Service (Port 8081)
*Quản lý danh tính, Token, cấu hình hồ sơ và địa chỉ. (Gộp chung Auth và User).*

**Prefix Gateway cần cấu hình:** `Path=/api/auth/**, /api/user/**`

| Đã Code | Chức năng | Method | Endpoint | Ghi chú |
|:-------:| :--- | :--- | :--- | :--- |
|         | **Auth APIs** | | | |
|   [x]   | Đăng nhập | POST | `/api/auth/login` | Nhận JWT Token |
|   [x]   | Đăng ký | POST | `/api/auth/register` | Tạo tài khoản mới |
|   [x]   | Làm mới Token | POST | `/api/auth/refresh-token` | Lấy Token mới |
|   [x]   | Đăng xuất | POST | `/api/auth/logout` | Đưa Token vào Blacklist |
|   [x]   | Quên mật khẩu | POST | `/api/auth/forgot-password` | Gửi email chứa link reset |
|   [x]   | Đặt lại mật khẩu | POST | `/api/auth/reset-password` | Đổi pass dựa trên mã OTP/Link |
|         | **User APIs** | | | *(Bắt buộc gửi kèm JWT Token)* |
|   [x]   | Thông tin cá nhân | GET | `/api/user/me` | Lấy profile user hiện tại |
|   [x]   | Cập nhật Profile | PUT | `/api/user/me` | Đổi tên, ngày sinh, giới tính |
|   [x]   | Sửa Avatar | POST | `/api/user/me/avatar` | Upload ảnh đại diện |
|   [x]   | Đổi mật khẩu | PUT | `/api/user/me/password` | Cập nhật mật khẩu mới |
|   [x]   | DS Địa chỉ | GET | `/api/user/addresses` | Lấy các địa chỉ giao hàng |
|   [x]   | Thêm Địa chỉ | POST | `/api/user/addresses` | Tạo địa chỉ mới |
|   [x]   | Sửa Địa chỉ | PUT | `/api/user/addresses/{id}` | Cập nhật địa chỉ |
|   [x]   | Xóa Địa chỉ | DELETE | `/api/user/addresses/{id}` | Xóa địa chỉ |
|   [x]   | Set Mặc định | PUT | `/api/user/addresses/{id}/default` | Đặt làm địa chỉ mặc định |

---

## 2. Product Service (Port 8082)
*Hàng hóa, Danh mục, Đánh giá, Voucher và Quản lý Gian hàng.*

**Prefix Gateway cần cấu hình:** `Path=/api/product/**, /api/category/**, /api/shop/**`

| Đã Code | Chức năng | Method | Endpoint | Ghi chú |
|:-------:| :--- | :--- | :--- | :--- |
|   [ ]   | Trang chủ App | GET | `/api/product/home` | Banner, Flash Sale, Top Bán Chạy |
|   [x]   | DS Sản phẩm | GET | `/api/product/list` | Tìm kiếm SP (filter, sort, page) |
|   [x]   | Chi tiết SP | GET | `/api/product/{id}` | Xem chi tiết 1 sản phẩm |
|   [x]   | Gợi ý tìm kiếm | GET | `/api/product/search-suggest`| Autocomplete khi gõ từ khóa |
|   [x]   | Cây Danh mục | GET | `/api/category/tree` | Trả về cấu trúc danh mục SP đa cấp |
|   [x]   | Xem Đánh giá | GET | `/api/product/{id}/reviews` | Phân trang review của 1 sản phẩm |
|   [x]   | Viết Đánh giá | POST | `/api/product/{id}/reviews` | (Check orderItemId chống review ảo) |
|   [x]   | Thông tin Shop | GET | `/api/shop/{id}` | Xem profile public của người bán |
|   [x]   | DS Voucher | GET | `/api/shop/{id}/vouchers` | Xem Voucher của Shop |

**API Dành Cho Người Bán (Seller):**
| Đã Code | Chức năng | Method | Endpoint | Ghi chú |
| :---: | :--- | :--- | :--- | :--- |
|  [x] | DS SP của Shop | GET | `/api/shop/my-products` | Quản lý kho hàng của bản thân |
|  [x] | Đăng bán SP | POST | `/api/shop/my-products` | Kèm mảng ProductVariant |
|  [x] | Cập nhật Tồn kho| PUT | `/api/shop/my-products/{id}/stock`| Sửa nhanh số lượng tồn kho |
|  [x] | Sửa SP | PUT | `/api/shop/my-products/{id}` | Cập nhật tên, mô tả |
|  [x] | Xóa SP | DELETE | `/api/shop/my-products/{id}` | Ẩn/Xóa SP |
|  [x] | Quản lý Voucher | POST | `/api/shop/my-vouchers` | Tạo mã giảm giá cho Shop |

---

## 3. Cart Service (Port 8083)
*Quản lý giỏ hàng tạm thời (Redis).*

**Prefix Gateway cần cấu hình:** `Path=/api/cart/**`

| Đã Code | Chức năng | Method | Endpoint | Ghi chú |
| :---: | :--- | :--- | :--- | :--- |
| [x] | Xem Giỏ hàng | GET | `/api/cart/my-cart` | Trả về SP được group theo Shop |
| [x] | Thêm vào Giỏ | POST | `/api/cart/items` | Gửi (variantId, quantity) |
| [x] | Sửa số lượng | PUT | `/api/cart/items/{id}` | Tăng/giảm số lượng món |
| [x] | Tick Chọn món | PUT | `/api/cart/items/{id}/select` | Tick SP để chuẩn bị Checkout |
| [x] | Xóa 1 món | DELETE | `/api/cart/items/{id}` | Bỏ SP khỏi giỏ |
| [x] | Làm sạch Giỏ | DELETE | `/api/cart/clear` | Xóa trắng giỏ sau khi mua xong |

---

## 4. Order & Payment Service (Port 8084)
*Đơn hàng, Dòng tiền và Mô phỏng Vận chuyển.*

**Prefix Gateway cần cấu hình:** `Path=/api/order/**, /api/payment/**`

| Đã Code | Chức năng | Method | Endpoint | Ghi chú |
|:-------:| :--- | :--- | :--- | :--- |
|   [ ]   | MÔ PHỎNG SHIP | POST | `/api/order/calculate-fee` | Mô phỏng tính phí ship nội bộ dựa trên khoảng cách |
|   [ ]   | Preview Đơn | POST | `/api/order/preview` | Xem lại Tổng tiền, Phí ship, Giảm giá TRƯỚC KHI chốt đơn |
|   [x]   | Đặt hàng | POST | `/api/order/checkout` | Chốt đơn (Tự tách N đơn nếu mua N Shop) |
|   [x]   | Lịch sử Đơn | GET | `/api/order/my-orders` | Chờ xác nhận, Đang giao, Đã giao... |
|   [x]   | Chi tiết Đơn | GET | `/api/order/{id}` | Xem tiến trình đơn hàng |
|   [x]   | Hủy Đơn hàng | PUT | `/api/order/{id}/cancel` | Tự hủy khi shop chưa duyệt |
|   [x]   | Nhận hàng | PUT | `/api/order/{id}/complete` | Xác nhận "Đã nhận được hàng" |
|   [ ]   | Hoàn tiền | POST | `/api/order/{id}/refund` | Yêu cầu trả hàng/hoàn tiền |
|   [ ]   | Tạo link VNPay | POST | `/api/payment/create-url` | Sinh URL thanh toán qua ví |
|   [ ]   | Webhook VNPay | POST | `/api/payment/webhook` | Nhận IPN từ VNPay trả kết quả về |

**API Dành Cho Người Bán (Seller):**
| Đã Code | Chức năng | Method | Endpoint | Ghi chú |
| :---: | :--- | :--- | :--- | :--- |
| [x] | Xem Đơn chờ | GET | `/api/order/shop-orders` | Xem đơn chờ xác nhận |
| [x] | Xác nhận Đơn | PUT | `/api/order/shop-orders/{id}/approve` | Bấm duyệt đơn, Hệ thống MÔ PHỎNG sinh mã vận đơn nội bộ |
| [x] | Đổi Trạng thái | PATCH| `/api/order/shop-orders/{id}/status` | Đổi sang "Đang giao" |
| [ ] | Doanh thu | GET | `/api/order/shop-dashboard` | Báo cáo tài chính, số đơn |

---

## 5. Notification Service (Port 8085)
*Phát sóng thông báo.*

**Prefix Gateway cần cấu hình:** `Path=/api/notification/**`

| Đã Code | Chức năng | Method | Endpoint | Ghi chú |
|:-------:| :--- | :--- | :--- | :--- |
|  [ x]   | Kênh WebSocket | WS | `/api/notification/ws` | Kênh kết nối lắng nghe real-time |
|  [ x]   | Lịch sử Thông báo| GET | `/api/notification/history` | Lấy các thông báo cũ |
|  [ x]   | Đọc 1 cái | PUT | `/api/notification/{id}/read` | Đổi trạng thái 1 thông báo |
|  [x ]   | Đọc tất cả | PUT | `/api/notification/read-all` | Nút "Mark all as read" |

---

## 6. Chat Service (Port 8086)
*Nhắn tin (MongoDB).*

**Prefix Gateway cần cấu hình:** `Path=/api/chat/**`

| Đã Code | Chức năng | Method | Endpoint | Ghi chú |
|:-------:| :--- | :--- | :--- | :--- |
|  [ x]   | Kết nối Real-time| WS | `/api/chat/ws` | Đường ống WebSocket chính |
|  [ x]   | Hộp thư đến | GET | `/api/chat/conversations` | DS các phòng chat (User & Seller chung) |
|  [ x]   | Lịch sử Tin nhắn | GET | `/api/chat/messages/{partnerId}`| Tải lịch sử chat với 1 người |
|   [x]   | Gửi tin (Ảnh) | POST | `/api/chat/messages` | Upload ảnh/video trong chat qua REST |
|  [ x]   | Đã đọc | PUT | `/api/chat/messages/{id}/read` | Hiện trạng thái "Đã xem" |
