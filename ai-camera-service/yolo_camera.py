import cv2
import requests
import easyocr
import time
from ultralytics import YOLO
from flask import Flask, Response
from flask_cors import CORS

app = Flask(__name__)
CORS(app) # Cho phép ReactJS truy cập luồng video

print("🧠 Đang nạp não YOLOv8 và EasyOCR...")
model = YOLO("yolov8n.pt")
reader = easyocr.Reader(['en'])

GATEWAY_URL = "http://localhost:8080/api/v1/bookings/1"
# ĐIỀN LẠI IP ĐIỆN THOẠI CỦA BẠN VÀO ĐÂY
PHONE_CAMERA_URL = "http://192.168.1.12:4747/video" 

last_api_call_time = 0

def generate_frames():
    global last_api_call_time
    print(f"📡 Đang kết nối tới Camera IP: {PHONE_CAMERA_URL}...")
    cap = cv2.VideoCapture(PHONE_CAMERA_URL)

    if not cap.isOpened():
        print("❌ Lỗi kết nối Camera điện thoại!")
        return

    while True:
        success, frame = cap.read()
        if not success:
            break

        # YOLO nhận diện xe
        results = model(frame, stream=True)
        for r in results:
            for box in r.boxes:
                class_id = int(box.cls[0])
                if class_id in [2, 3]: # 2: Ô tô, 3: Xe máy
                    x1, y1, x2, y2 = map(int, box.xyxy[0])
                    
                    # Vẽ khung xanh
                    cv2.rectangle(frame, (x1, y1), (x2, y2), (0, 255, 0), 2)
                    cv2.putText(frame, "Phat hien xe", (x1, y1 - 10), cv2.FONT_HERSHEY_SIMPLEX, 0.7, (0, 255, 0), 2)

                    car_img = frame[y1:y2, x1:x2]
                    
                    if car_img.shape[0] > 20 and car_img.shape[1] > 20:
                        current_time = time.time()
                        if current_time - last_api_call_time > 5.0:
                            
                            # ==========================================
                            # 1. TIỀN XỬ LÝ ẢNH (Giúp AI nhìn rõ hơn)
                            # ==========================================
                            # Chuyển ảnh sang trắng đen (Grayscale)
                            gray_car = cv2.cvtColor(car_img, cv2.COLOR_BGR2GRAY)
                            # Tăng độ tương phản tối đa (Otsu Thresholding)
                            _, thresh_car = cv2.threshold(gray_car, 100, 255, cv2.THRESH_BINARY | cv2.THRESH_OTSU)
                            
                            # Đưa ảnh trắng đen sắc nét cho EasyOCR đọc
                            ocr_results = reader.readtext(thresh_car)
                            
                            for (bbox, text, prob) in ocr_results:
                                if len(text) >= 4 and prob > 0.1: 
                                    clean_plate = "".join(e for e in text if e.isalnum()).upper()
                                    
                                    # ==========================================
                                    # 2. NẮN XƯƠNG DỮ LIỆU (Chống đọc nhầm)
                                    # ==========================================
                                    if len(clean_plate) >= 2:
                                        mapping = {'B': '8', 'D': '0', 'O': '0', 'I': '1', 'Z': '2', 'S': '5', 'G': '6'}
                                        first_char = clean_plate[0]
                                        
                                        # Fix lỗi số 3 bị đọc thành B
                                        if first_char == 'B' and text.startswith('3'): 
                                            clean_plate = '3' + clean_plate[1:]
                                        elif first_char in mapping:
                                            clean_plate = mapping[first_char] + clean_plate[1:]
                                            
                                        # ĐẶC TRỊ: Fix cứng lỗi 30 bị đọc thành B0 hoặc D0
                                        if clean_plate.startswith("B0") or clean_plate.startswith("D0"):
                                            clean_plate = "30" + clean_plate[2:]

                                    print(f"🎯 [BINGO] Biển số sau khi lọc: {clean_plate} (Tự tin: {prob:.2f})")
                                    
                                    try:
                                        requests.post(GATEWAY_URL, json={"licensePlate": clean_plate})
                                        print("✅ Đã gửi API thành công!")
                                    except Exception as e:
                                        print(f"🚨 Lỗi API: {e}")
                                    
                                    last_api_call_time = current_time
                                    break

        # Mã hóa hình ảnh để phát sóng lên Web
        ret, buffer = cv2.imencode('.jpg', frame)
        frame_bytes = buffer.tobytes()
        
        # Đẩy khung hình liên tục (streaming)
        yield (b'--frame\r\n'
               b'Content-Type: image/jpeg\r\n\r\n' + frame_bytes + b'\r\n')

# Tạo đường dẫn /video_feed để ReactJS lấy hình ảnh
@app.route('/video_feed')
def video_feed():
    return Response(generate_frames(), mimetype='multipart/x-mixed-replace; boundary=frame')

if __name__ == '__main__':
    print("🚀 Đài phát sóng AI Camera đang chạy tại: http://localhost:5000/video_feed")
    # Chạy server ở cổng 5000
    app.run(host='0.0.0.0', port=5000, debug=False, threaded=True)