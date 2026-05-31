# HƯỚNG DẪN KHỞI ĐỘNG HỆ THỐNG QUẢN LÝ BÃI GIỮ XE THÔNG MINH (AI PARKING)

Tài liệu này hướng dẫn chi tiết từng bước để khởi động toàn bộ hệ thống từ phần cứng (Camera điện thoại), môi trường ảo (Docker), cơ sở dữ liệu, các dịch vụ Backend Java đến giao diện điều khiển Frontend và script AI nhận diện.

---

## 🚀 QUY TRÌNH KHỞI ĐỘNG HỆ THỐNG (5 BƯỚC)

### BƯỚC 1: KHỞI ĐỘNG CƠ SỞ DỮ LIỆU & FRONTEND (DOCKER)
Mở ứng dụng Docker Desktop trên máy tính, sau đó mở Terminal tại thư mục gốc của dự án (`ParkingCar`) và chạy các lệnh sau:

1. **Khởi động Container Database và các dịch vụ bổ trợ:**
   ```bash
   docker compose up -d parking-postgres
Build và khởi động Frontend Admin (Xóa cache để cập nhật giao diện mới nhất):

Bash
docker compose build --no-cache frontend-admin
docker compose up -d frontend-admin
BƯỚC 2: KHỞI ĐỘNG CÁC DỊCH VỤ BACKEND JAVA (SPRING BOOT)
Chạy các dịch vụ backend theo đúng thứ tự để tránh lỗi mất liên lạc giữa các Microservices (có thể chạy bằng IntelliJ IDEA hoặc dòng lệnh Terminal).

Khởi động Service Khám Phá (Eureka Server - nếu có): Giúp các dịch vụ tìm thấy nhau.

Khởi động API Gateway: Cổng điều hướng phân phối request (Cổng 8080).

Khởi động Booking Service: Dịch vụ lõi xử lý việc tạo vé, lưu thời gian xe vào/ra và tính toán tiền gửi xe.

Khởi động Payment Service: Dịch vụ tích hợp cổng thanh toán vãng lai.

Lưu ý: Luôn đảm bảo Database ở Bước 1 đã chạy xong trước khi khởi động các Service Java.

BƯỚC 3: KẾT NỐI CAMERA KHÔNG DÂY
Mở ứng dụng DroidCam trên điện thoại.

Giữ cho màn hình điện thoại luôn sáng và ứng dụng luôn hiển thị ở giao diện chính (không bấm nút nguồn tắt màn hình, không thoát app ra nền ngầm).

BƯỚC 4: KHỞI ĐỘNG BỘ NÃO AI CAMERA (YOLOv8 & EASYOCR)
Mở một cửa sổ Terminal độc lập, di chuyển vào thư mục dịch vụ AI và kích hoạt môi trường để nạp mô hình phát sóng.

Bash
# 1. Di chuyển vào thư mục dịch vụ camera
cd ~/Desktop/ParkingCar/ai-camera-service

# 2. Kích hoạt môi trường ảo Python
source venv/bin/activate

# 3. Khởi chạy đài phát sóng và bộ nhận diện AI

python yolo_camera.py

Lưu ý: Chờ khoảng 15-30 giây để hệ thống nạp mạng nơ-ron. Khi Terminal hiện thông báo Running on http://127.0.0.1:5000 thì thu nhỏ cửa sổ Terminal này xuống (tuyệt đối không tắt và không bấm Ctrl+C).

BƯỚC 5: TRUY CẬP VÀ VẬN HÀNH TRÊN TRÌNH DUYỆT
Mở trình duyệt web (Cốc Cốc/Chrome/Safari) và truy cập vào địa chỉ: http://localhost:3000

Thực hiện Hard Reload (Cmd + Shift + R trên Mac hoặc Ctrl + F5 trên Windows) để xóa bỏ hoàn toàn bộ nhớ đệm giao diện cũ.

Hệ thống hiển thị trạng thái Trực tuyến với màn hình Live Stream từ điện thoại ở bên trái và Bảng danh sách quản lý xe ở bên phải.

🛠 HƯỚNG DẪN VẬN HÀNH & KIỂM THỬ KỊCH BẢN
1. Kiểm thử luồng xe VÀO (Check-in)
Chĩa camera điện thoại vào hình ảnh một chiếc xe có biển số rõ ràng.

AI quét thành công sẽ tự động gửi tín hiệu qua Gateway lưu vào Database. Một dòng dữ liệu mới với trạng thái Trong Bãi sẽ ngay lập tức nảy lên đầu bảng giao diện Web.

2. Kiểm thử luồng xe RA (Check-out)
Khi xe chuẩn bị xuất bãi, lấy Mã Vé (Thẻ) ở bảng bên phải nhập vào ô cấu hình lối ra.

Gõ biển số xe ra thực tế vào ô bên cạnh (hoặc tích hợp quét tự động từ camera lối ra).

Bấm nút TÍNH TIỀN:

Nếu sai biển số hoặc sai mã thẻ: Hệ thống hiển thị còi cảnh báo đỏ 🚨 CẢNH BÁO BẢO MẬT... và khóa cổng mở barie.

Nếu khớp thông tin: Hệ thống hiển thị thông báo an toàn màu xanh, tính toán chính xác số phút đỗ xe thực tế và quy đổi ra số tiền tương ứng.

Sau khi thu tiền mặt của khách, bảo vệ bấm nút THU TIỀN MẶT & MỞ BARIE để giải phóng xe ra khỏi hệ thống, hệ thống cập nhật trạng thái đơn thành Đã Ra.