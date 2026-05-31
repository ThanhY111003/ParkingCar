import requests
import time
import random

# Trỏ thẳng vào API Gateway của hệ thống Java
GATEWAY_URL = "http://localhost:8080/api/v1/bookings/1"

def send_to_backend(plate_number):
    payload = {"licensePlate": plate_number}
    print(f"📷 [Camera AI] Vừa bắt được xe đi qua, biển số: {plate_number}")
    print("⏳ Đang truyền dữ liệu về Trạm Kiểm Soát...")
    
    try:
        response = requests.post(GATEWAY_URL, json=payload)
        if response.status_code == 200:
            print(f"✅ [Java Backend trả lời]: {response.text}")
        else:
            print(f"❌ [Lỗi Hệ Thống]: Mã lỗi {response.status_code}")
    except Exception as e:
        print(f"🚨 [Lỗi Kết Nối]: Không thể gọi tới Gateway 8080. {e}")

if __name__ == "__main__":
    print("🚀 Đang khởi động hệ thống Camera AI YOLO...")
    time.sleep(2)
    print("👀 Camera đang giám sát luồng xe...\n")
    print("=" * 50)

    # Giả lập có 3 chiếc xe lần lượt chạy ngang qua cổng
    luong_xe_vao = ["30F-123.45", "43C-888.88", "51H-999.99"]

    for xe in luong_xe_vao:
        # Giả lập ngẫu nhiên cứ 4-8 giây thì có 1 xe chạy tới cổng
        thoi_gian_cho = random.randint(4, 8)
        time.sleep(thoi_gian_cho)
        
        send_to_backend(xe)
        print("-" * 50)
        
    print("🏁 Không còn xe nào qua cổng. Tạm nghỉ!")