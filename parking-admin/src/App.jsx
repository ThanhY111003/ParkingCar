import React, { useState, useEffect } from 'react';
import axios from 'axios';

function App() {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);

  // State cho luồng Check-out
  const [checkoutCardId, setCheckoutCardId] = useState('');
  const [checkoutPlate, setCheckoutPlate] = useState(''); // Lát nữa sẽ móc nối AI vào đây
  const [bill, setBill] = useState(null);
  const [checkoutError, setCheckoutError] = useState('');

  const gatewayUrl = import.meta.env.VITE_API_GATEWAY_URL || 'http://localhost:8080';
  const videoStreamUrl = 'http://localhost:5000/video_feed';

  const fetchBookings = async () => {
    try {
      const response = await axios.get(`${gatewayUrl}/api/v1/bookings/pending-and-paid`);
      const sortedData = response.data.sort((a, b) => b.orderCode - a.orderCode);
      setBookings(sortedData);
      setLoading(false);
    } catch (error) {
      console.error("Lỗi lấy dữ liệu:", error);
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchBookings();
    const intervalId = setInterval(() => fetchBookings(), 3000);
    return () => clearInterval(intervalId);
  }, []);

  // HÀM XỬ LÝ LỐI RA (GỌI API CHECK-OUT)
  const handleCheckOut = async () => {
    setCheckoutError('');
    setBill(null);
    try {
      // Gọi API post checkout dạng form-data / request param
      const response = await axios.post(`${gatewayUrl}/api/v1/bookings/checkout`, null, {
        params: {
          cardId: checkoutCardId,
          exitPlate: checkoutPlate
        }
      });
      setBill(response.data); // Nhận dữ liệu hóa đơn từ Java
    } catch (error) {
      // Bắt lỗi từ Backend (ví dụ: Biển số không khớp)
      setCheckoutError(error.response?.data || "Lỗi hệ thống khi check-out");
    }
  };

  // HÀM XÁC NHẬN ĐÃ THU TIỀN VÀ MỞ CỔNG
  const handleConfirmPayment = async () => {
    try {
      await axios.put(`${gatewayUrl}/api/v1/bookings/${bill.orderCode}/status`, null, {
        params: { status: 'COMPLETED' }
      });
      alert(`✅ ĐÃ THU ${bill.totalPrice.toLocaleString()}đ.\n🚧 BARIE LỐI RA ĐANG MỞ!`);
      setBill(null);
      setCheckoutCardId('');
      setCheckoutPlate('');
      fetchBookings(); // Tải lại bảng dữ liệu
    } catch (error) {
      alert("Lỗi khi mở cổng: " + error.message);
    }
  };

  return (
    <div style={styles.container}>
      <div style={styles.header}>
        <h1 style={styles.title}>🚧 Trạm Kiểm Soát AI 🚧</h1>
        <div style={styles.statusPanel}>
          <div style={styles.pulseIcon}></div>
          <span>Trực tuyến</span>
        </div>
      </div>

      <div style={styles.mainLayout}>

        {/* BÊN TRÁI: CAMERA AI VÀ BẢNG TÍNH TIỀN */}
        <div style={styles.cameraSection}>
          <h2 style={styles.sectionTitle}>📷 Mắt Thần AI (Lối Vào)</h2>
          <div style={styles.videoWrapper}>
            <img
              src={videoStreamUrl}
              alt="AI Camera Đang Tắt..."
              style={styles.videoStream}
              onError={(e) => e.target.src = "https://via.placeholder.com/640x480?text=Vui+long+bat+yolo_camera.py"}
            />
          </div>

          {/* PANEL CHECK-OUT (LỐI RA) */}
          <div style={styles.checkoutPanel}>
            <h2 style={styles.sectionTitle}>💰 Lối Ra & Tính Tiền</h2>
            <div style={styles.inputGroup}>
              <input
                type="number"
                placeholder="Nhập Mã Vé (Quẹt Thẻ)..."
                style={styles.input}
                value={checkoutCardId}
                onChange={(e) => setCheckoutCardId(e.target.value)}
              />
              <input
                type="text"
                placeholder="Biển số xe ra..."
                style={styles.input}
                value={checkoutPlate}
                onChange={(e) => setCheckoutPlate(e.target.value.toUpperCase())}
              />
              <button onClick={handleCheckOut} style={styles.calcButton}>TÍNH TIỀN</button>
            </div>

            {/* Hiện Cảnh Báo Lỗi */}
            {checkoutError && <div style={styles.errorBox}>🚨 {checkoutError}</div>}

            {/* Hiện Hóa Đơn */}
            {bill && (
              <div style={styles.billBox}>
                <p style={styles.billText}>✅ {bill.message}</p>
                <p>Thời gian đỗ: <b>{bill.durationMinutes} phút</b></p>
                <h3 style={styles.totalPrice}>Tổng thu: {bill.totalPrice.toLocaleString()} VNĐ</h3>
                <button onClick={handleConfirmPayment} style={styles.openGateButton}>
                  THU TIỀN BẶT & MỞ BARIE
                </button>
              </div>
            )}
          </div>
        </div>

        {/* BÊN PHẢI: BẢNG DANH SÁCH XE */}
        <div style={styles.tableSection}>
          <h2 style={styles.sectionTitle}>📋 Danh sách xe trong bãi</h2>
          <div style={styles.tableContainer}>
            <table style={styles.table}>
              <thead>
                <tr style={styles.tableHeaderRow}>
                  <th style={styles.th}>Mã Vé (Thẻ)</th>
                  <th style={styles.th}>Biển Số Vào</th>
                  <th style={styles.th}>Trạng Thái</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr><td colSpan="3" style={styles.noData}>Đang tải...</td></tr>
                ) : bookings.length > 0 ? bookings.map((car) => (
                  <tr key={car.orderCode} style={styles.tableRow}>
                    <td style={{ ...styles.td, ...styles.orderCodeText }}>{car.orderCode}</td>
                    <td style={styles.td}>
                      <div style={styles.licensePlateBadge}>{car.licensePlate}</div>
                    </td>
                    <td style={styles.td}>
                      <span style={{
                        ...styles.statusBadge,
                        backgroundColor: car.status === 'INSIDE' ? '#e2e3e5' : car.status === 'PAYING' ? '#fff3cd' : '#d4edda',
                        color: car.status === 'INSIDE' ? '#383d41' : car.status === 'PAYING' ? '#856404' : '#155724',
                      }}>
                        {car.status === 'INSIDE' ? 'Trong Bãi' : car.status === 'PAYING' ? 'Chờ Thu Tiền' : 'Đã Ra'}
                      </span>
                    </td>
                  </tr>
                )) : (
                  <tr><td colSpan="3" style={styles.noData}>Bãi xe đang trống</td></tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}

// ============== STYLES ==============
const styles = {
  container: { padding: '20px', fontFamily: "sans-serif", backgroundColor: '#f4f7f6', minHeight: '100vh' },
  header: { display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px', backgroundColor: 'white', padding: '15px 25px', borderRadius: '10px', boxShadow: '0 2px 5px rgba(0,0,0,0.05)' },
  title: { margin: 0, color: '#2c3e50', fontSize: '24px' },
  statusPanel: { display: 'flex', alignItems: 'center', color: '#27ae60', fontSize: '14px', fontWeight: 'bold' },
  pulseIcon: { width: '10px', height: '10px', borderRadius: '50%', backgroundColor: '#2ecc71', marginRight: '10px' },

  mainLayout: { display: 'flex', gap: '20px', flexWrap: 'wrap' },
  cameraSection: { flex: '1', minWidth: '400px', display: 'flex', flexDirection: 'column', gap: '20px' },
  tableSection: { flex: '1.2', minWidth: '500px' },
  sectionTitle: { fontSize: '18px', color: '#34495e', marginBottom: '10px', fontWeight: '600' },

  videoWrapper: { backgroundColor: 'black', borderRadius: '10px', overflow: 'hidden', boxShadow: '0 4px 15px rgba(0,0,0,0.1)', border: '4px solid #34495e', aspectRatio: '4/3', display: 'flex', justifyContent: 'center', alignItems: 'center' },
  videoStream: { width: '100%', height: '100%', objectFit: 'cover' },

  checkoutPanel: { backgroundColor: 'white', padding: '20px', borderRadius: '10px', boxShadow: '0 4px 15px rgba(0,0,0,0.05)' },
  inputGroup: { display: 'flex', gap: '10px', marginBottom: '15px' },
  input: { flex: '1', padding: '10px', borderRadius: '5px', border: '1px solid #ccc', outline: 'none' },
  calcButton: { padding: '10px 15px', backgroundColor: '#f39c12', color: 'white', border: 'none', borderRadius: '5px', fontWeight: 'bold', cursor: 'pointer' },

  errorBox: { backgroundColor: '#f8d7da', color: '#721c24', padding: '10px', borderRadius: '5px', marginBottom: '15px', fontWeight: 'bold' },
  billBox: { backgroundColor: '#d4edda', color: '#155724', padding: '15px', borderRadius: '5px', border: '1px solid #c3e6cb', textAlign: 'center' },
  billText: { margin: '0 0 10px 0', fontSize: '16px' },
  totalPrice: { color: '#e74c3c', fontSize: '24px', margin: '10px 0' },
  openGateButton: { width: '100%', padding: '12px', backgroundColor: '#2ecc71', color: 'white', border: 'none', borderRadius: '5px', fontSize: '16px', fontWeight: 'bold', cursor: 'pointer', marginTop: '10px' },

  tableContainer: { backgroundColor: 'white', borderRadius: '10px', boxShadow: '0 4px 15px rgba(0,0,0,0.05)', overflow: 'hidden' },
  table: { width: '100%', borderCollapse: 'collapse', fontSize: '15px' },
  tableHeaderRow: { backgroundColor: '#34495e', color: 'white', textAlign: 'left' },
  th: { padding: '15px', fontWeight: '600' },
  tableRow: { borderBottom: '1px solid #eee' },
  td: { padding: '15px', verticalAlign: 'middle' },
  orderCodeText: { fontFamily: 'monospace', fontWeight: 'bold', color: '#7f8c8d' },
  licensePlateBadge: { display: 'inline-block', padding: '6px 12px', backgroundColor: 'white', color: '#2c3e50', border: '2px solid #2c3e50', borderRadius: '6px', fontWeight: 'bold', fontSize: '16px', fontFamily: "monospace", textTransform: 'upperCase' },
  statusBadge: { padding: '6px 12px', borderRadius: '20px', fontSize: '13px', fontWeight: '600' },
  noData: { padding: '50px', textAlign: 'center', color: '#95a5a6', fontStyle: 'italic' },
};

export default App;