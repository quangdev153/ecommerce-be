# ecommerce-be
backend ecommerce

1. Auth Service (Dịch vụ Xác thực & Bảo mật)
   Chịu trách nhiệm quản lý danh tính, cấp và thu hồi Token.
   Chức năng                 MethodURL                  Endpoint                              Ghi chú
   Đăng nhập                 POST                       /api/auth/login                       Nhận JWT Token x
   Đăng ký                   POST                       /api/auth/register                    Tạo tài khoản mới x
   Làm mới Token             POST                       /api/auth/refresh-token               Lấy Token mới khi cái cũ hết hạn  x
   Đăng xuất                 POST                       /api/auth/logout                      Đưa Token vào Blacklist  x
   Quên mật khẩu             POST                       /api/auth/forgot-password             Gửi email chứa link reset
   Đặt lại mật khẩu          POST                       /api/auth/reset-password        	   Đổi pass dựa trên mã xác nhận
   Xác thực Email            GET                        /api/auth/verify-email         	   Bấm vào link kích hoạt tài khoản

2. User Service (Dịch vụ Hồ sơ Người dùng)
   Quản lý thông tin cá nhân, địa chỉ giao hàng và phương thức thanh toán. (Yêu cầu có JWT Token).
   Chức năng                MethodURL               Endpoint                       	   Ghi chú
   Thông tin cá nhân        GET                     /api/users/me                  	   Lấy profile user hiện tại
   Cập nhật Avatar          POST                    /api/users/me/avatar           	   Upload ảnh đại diện
   Đổi mật khẩu             PUT                     /api/users/me/password         	   Cập nhật mật khẩu mới
   Xem DS Địa chỉ           GET                     /api/users/me/addresses        	   Lấy các địa chỉ giao hàng
   Thêm Địa chỉ             POST                    /api/users/me/addresses        	   Tạo địa chỉ mới
   Sửa Địa chỉ              PUT                     /api/users/me/addresses/{id}   	   Cập nhật địa chỉ
   Xóa Địa chỉ              DELETE                  /api/users/me/addresses/{id}   	   Xóa địa chỉ
   Xem DS Thanh toán        GET                     /api/users/me/payment-methods  	   Lấy DS thẻ/ví đã lưu
   Thêm Thanh toán          POST                    /api/users/me/payment-methods  	   Liên kết thẻ/ví mới
   DS Khách hàng            GET                     /api/vendor/customers(Dành cho Seller)    Xem KH của shop

3. Product Service (Dịch vụ Sản phẩm & Cửa hàng)
   Nơi chứa toàn bộ dữ liệu về hàng hóa, danh mục, đánh giá, và quản lý gian hàng.
   Chức năng               MethodURL                Endpoint                              Ghi chú
   DS Sản phẩm             GET                      /api/products                         Hiển thị SP (Có filter, sort, page)
   Chi tiết SP             GET                      /api/products/{id}                    Lấy chi tiết 1 sản phẩm
   Gợi ý tìm kiếm          GET                      /api/products/search-suggest          Tự động điền khi gõ từ khóa
   Cây Danh mục            GET                      /api/categories                       Trả về cấu trúc danh mục SPDS
   Đánh giá SP             GET                      /api/products/{id}/reviews            Xem review của 1 sản phẩm
   Viết Đánh giá           POST                     /api/products/{id}/reviews            User đánh giá sau khi mua
   Thông tin Shop          GET                      /api/shops/{id}                       Xem profile public của người bán
   DS SP của Shop          GET                      /api/vendor/products(Dành cho Seller) Quản lý kho hàng
   Thêm SP mới             POST                     /api/vendor/products(Dành cho Seller) Đăng bán SP
   Sửa SP                  PUT                      /api/vendor/products/{id}(Dành cho Seller) Cập nhật SP
   Xóa SP                  DELETE                   /api/vendor/products/{id}(Dành cho Seller) Gỡ SPDS
   Khuyến mãi              GET                      /api/vendor/promotions(Dành cho Seller) Xem mã giảm giá
   Tạo Khuyến mãi          POST                     /api/vendor/promotions(Dành cho Seller) Tạo mã giảm giá

4. Cart Service (Dịch vụ Giỏ hàng)
   Quản lý trạng thái giỏ hàng tạm thời (nên lưu bằng Redis).
   Chức năng               MethodURL                Endpoint                               Ghi chú
   Xem Giỏ hàng            GET                      /api/cart                              Lấy dữ liệu giỏ hàng hiện tại
   Thêm vào Giỏ            POST                     /api/cart/items                        Thêm SP (kèm số lượng, phân loại)
   Sửa số lượng            PUT                      /api/cart/items/{id}                   Tăng/giảm số lượng 1 món
   Xóa 1 món               DELETE                   /api/cart/items/{id}                    Bỏ SP khỏi giỏ
   Làm sạch Giỏ            DELETE                   /api/cart                           Xóa trắng giỏ hàng (khi checkout xong)


5. Order & Payment Service (Dịch vụ Đơn hàng & Thanh toán)
   Quản lý luồng mua bán, trạng thái đơn, dòng tiền và thống kê tài chính.
   Chức năng               MethodURL                 Endpoint                        Ghi chú
   Đặt hàng                POST                      /api/ordersCheckout           tạo đơn hàng mới
   Lịch sử Đơn user        GET                       /api/users/me/orders          KH xem các đơn đã đặt
   Chi tiết Đơn            GET                       /api/orders/{id}              Xem tiến trình, tracking đơn
   Hủy Đơn hàng            PUT                       /api/orders/{id}/cancel       KH tự hủy khi chưa giao
   Hoàn tiền               POST                      /api/orders/{id}/refund       Yêu cầu trả hàng/hoàn tiền
   Tạo link VNPay          POST                      /api/payments/create-url      Sinh URL thanh toán qua ví điện tử
   Webhook Payment         POST                      /api/payments/webhook         API nhận IPN từ VNPay/MoMo trả về
   DS Đơn của Shop         GET                       /api/vendor/orders(Dành cho Seller) Xem đơn chờ xử lý
   Cập nhật Trạng thái     PATCH                     /api/vendor/orders/{id}/status(Dành cho Seller) Đổi sang "Đang giao"
   Báo cáo Thống kê        GET                       /api/vendor/dashboard(Dành cho Seller) Doanh thu tổng quan
   Lịch sử Giao dịch       GET                       /api/vendor/transactions(Dành cho Seller) Biến động số dư

6. Notification Service (Dịch vụ Thông báo)
   Lưu trữ và phát sóng thông báo (Ting ting!).
   Chức năng               MethodURL                  Endpoint                      Ghi chú
   Lịch sử Thông báo       GET                        /api/notifications            Lấy các thông báo cũ
   Đánh dấu Đã đọc         PUT                        /api/notifications/{id}/read  Đổi trạng thái 1 thông báo
   Đọc tất cả              PUT                        /api/notifications/read-all   Nút "Mark all as read"
   WebSocket Kênh          WS                         /ws-chat/notifications        Kênh kết nối lắng nghe real-time

7. Chat Service (Dịch vụ Nhắn tin)
   Thường sử dụng MongoDB để lưu trữ vì tin nhắn có cấu trúc linh hoạt (có thể là text, ảnh, video, icon) và dữ liệu phình to rất nhanh.
   Chức năng             MethodURL            Endpoint                   Ghi chú
   Kết nối Real-time     WS                   /ws-chat                    Đường ống WebSocket chính để gửi/nhận tin nhắn
   DS Cuộc trò chuyện    GET                  /api/chat/conversations     Lấy danh sách các phòng chat (Inbox) của User hiện tại
   Lịch sử Tin nhắn      GET                  /api/chat/messages/{partnerId} Tải lịch sử chat giữa mình và một Shop/User khác (phân trang)
   Gửi tin (Kèm Ảnh/File)POST                 /api/chat/messages          Dùng để upload ảnh/video trong chat (WebSocket gửi file nặng không tốt bằng REST)
   Đánh dấu Đã đọc       PUT                  /api/chat/messages/{messageId}/read  Báo cho đối phương là mình đã xem (chữ "Đã xem" nhỏ xíu ở góc)
   Inbox của Shop        GET                  /api/vendor/chat/conversations(Dành cho Seller)  Xem danh sách khách hàng đang nhắn tin hỏi hàng
