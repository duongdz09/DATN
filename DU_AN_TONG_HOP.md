# HỒ SƠ TỔNG HỢP CHI TIẾT DỰ ÁN (PROJECT SPECIFICATION & DOCUMENTATION)
## ĐỒ ÁN TỐT NGHIỆP: HỆ THỐNG QUẢN LÝ & BÁN HÀNG GIÀY THỂ THAO TRỰC TUYẾN KẾT HỢP POS VÀ AI VIRTUAL TRY-ON (GOFIT / WEB GIÀY VIỆT)

---

## 1. THÔNG TIN CHUNG VỀ DỰ ÁN (PROJECT OVERVIEW)

- **Tên dự án:** Hệ thống Website Bán giày thể thao trực tuyến kết hợp Quản lý bán hàng tại quầy (POS), Quản lý Ca làm việc & Bàn giao ca, Phân hệ Đổi trả hàng và Tính năng Thử giày AI Ảo (AI Virtual Try-On & Chatbot AI).
- **Mã Đồ Án / Học Phần:** DATN SU26
- **Thương hiệu đại diện:** GOFIT / Web Giày Việt
- **Mã nguồn Repository:** `shoeshop-datn`
- **Mục tiêu dự án:**
  - Xây dựng giải pháp bán hàng đa kênh (Omnichannel E-Commerce & POS) toàn diện cho thương hiệu giày thể thao thời trang.
  - Kết hợp mượt mà trải nghiệm mua sắm trực tuyến (Customer E-Commerce Web App) và hệ thống quản lý chuyên nghiệp tại quầy (POS Admin System với màn hình phụ đồng bộ realtime cho khách hàng).
  - **Điểm đột phá kỹ thuật:** Tích hợp trí tuệ nhân tạo (AI Virtual Try-On & AI Assistant) ứng dụng Generative AI (Google Gemini 1.5 Flash Vision API & Fal.ai API) cho phép khách hàng ướm thử giày trực quan lên dáng chân thực tế và tư vấn tự động 24/7.

---

## 2. KIẾN TRÚC TỔNG QUAN & ĐỘI NGŨ CÔNG NGHỆ (TECH STACK)

### 2.1. Kiến trúc Hệ thống (System Architecture)
Hệ thống được thiết kế theo kiến trúc Microservices-ready / Decoupled Multi-App Client-Server tích hợp các giao thức RESTful API, Server-Sent Events (SSE) và WebSocket:

```
                                ┌───────────────────────────────────────────┐
                                │       CUSTOMER USER (Trực tuyến)          │
                                └─────────────────────┬─────────────────────┘
                                                      │
                                                      ▼
┌──────────────────────────────┐        ┌───────────────────────────┐
│     ADMIN / STAFF (Quầy POS) │        │   Frontend Customer App   │
│   (Màn hình bán hàng chính)  │        │  (Vue 3 + Vite + Pinia)   │
└──────────────┬───────────────┘        └─────────────┬─────────────┘
               │                                      │
               ▼                                      │
┌──────────────────────────────┐                      │
│     Frontend Admin App       │                      │
│ (Vue 3 + Vite + Pinia + POS) │                      │
└──────────────┬───────────────┘                      │
               │                                      │
               ├───────────────────┬──────────────────┘
               │                   │ HTTP REST APIs / SSE / Chat
               ▼                   ▼
┌──────────────────────────────┐ ┌─────────────────────────────────────────┐
│   Frontend POS Customer App  │ │         SPRING BOOT BACKEND API         │
│   (Màn hình phụ hiển thị     │ │           (Java 17 / v3.3.0)            │
│   cho Khách hàng tại quầy)   │ └───────────────┬─────────────────────────┘
└──────────────────────────────┘                 │
   (SSE Realtime Data Streaming)  ┌──────────────┼──────────────┬──────────┐
                                  ▼              ▼              ▼          ▼
                           ┌─────────────┐ ┌───────────┐ ┌───────────┐ ┌─────────┐
                           │   MS SQL    │ │ Gemini AI │ │  Flyway   │ │ Spring  │
                           │   Server    │ │ & Fal.ai  │ │ Migration │ │  Mail   │
                           └─────────────┘ └───────────┘ └───────────┘ └─────────┘
```

### 2.2. Chi Tiết Công Nghệ Sử Dụng

#### A. Backend (Spring Boot Ecosystem)
- **Ngôn ngữ & Runtime:** Java 17 LTS.
- **Framework chính:** Spring Boot 3.3.0.
- **Data Access Layer:** Spring Data JPA / Hibernate ORM (Cấu hình `use_nationalized_character_data: true` tối ưu hóa triệt để Unicode tiếng Việt trên SQL Server).
- **Database Management & Migration:** Microsoft SQL Server Driver (`mssql-jdbc`), Flyway Migration Engine (v10.12.0) tự động quản lý phiên bản và đồng bộ cơ sở dữ liệu từ `V1` đến `V14`.
- **Dịch vụ Email:** Spring Boot Starter Mail (SMTP Gmail gửi email hóa đơn điện tử & thông báo đơn hàng).
- **Real-time Data Streaming:** Server-Sent Events (SSE) qua `SseEmitter` truyền tải dữ liệu giỏ hàng POS sang Màn hình phụ Khách hàng (`/api/pos/customer-display/stream`) và truyền luồng cập nhật sản phẩm (`/api/products/stream`).
- **Tích hợp Trí tuệ nhân tạo (AI):** Google Gemini 1.5 Flash Vision API, Fal.ai Image Generation API.
- **Thư viện hỗ trợ:** Lombok, Spring Boot Validation, Java Stream API, Jackson JSON Parser.

#### B. Frontend (Multi-App Vue.js Ecosystem)
Hệ thống bao gồm **3 ứng dụng Frontend độc lập** được tối ưu hóa cho từng mục đích sử dụng:
1. **`frontend-admin` (Admin Portal & Main POS):** Web App dành cho Ban Quản trị & Nhân viên bán hàng tại quầy.
2. **`frontend-customer` (Customer Shopping App):** Web App dành cho Khách hàng mua sắm online, thử giày AI và tra cứu đơn hàng.
3. **`frontend-pos-customer` (POS Dual Display App):** Web App hiển thị màn hình phụ dành riêng cho Khách hàng tại quầy POS, kết nối dữ liệu trực tiếp từ POS chính thông qua SSE.

- **Core Framework:** Vue 3 (Composition API & Options API), Vite 8.
- **State Management:** Pinia 3 (Quản lý trạng thái toàn cục cho giỏ hàng online, giỏ hàng POS đa đơn chờ, thông tin đăng nhập, trạng thái giao ca).
- **Routing:** Vue Router 4 (Điều hướng trang, phân quyền Guard Routes).
- **Form Handling & Validation:** Vee-Validate 4, Yup 1.3.
- **HTTP Client:** Axios 1.16.
- **Styling & UI:** Modern Responsive Vanilla CSS, Custom Glassmorphism UI, Animations, Feather/Lucide Icons.

#### C. Công cụ Scripting & Tự Động Hóa
- **Python Scripts:**
  - `convert_avif.py`: Tự động quét và chuyển đổi ảnh định dạng AVIF sang PNG/JPG chất lượng cao.
  - `remove_background.py`: Tự động tách nền ảnh giày phục vụ tạo dataset AI Try-On.
- **PowerShell Automation Scripts:**
  - `recreate_db.ps1`: Tự động Drop/Create mới cơ sở dữ liệu SQL Server chuẩn bị môi trường chạy Flyway.
  - `check_products.ps1`: Tự động kiểm tra tính toàn vẹn dữ liệu ma trận sản phẩm và các biến thể chi tiết.

---

## 3. CƠ SỞ DỮ LIỆU & CHI TIẾT 29 THỰC THỂ (DATABASE SCHEMA & ENTITIES)

Cơ sở dữ liệu bao gồm **29 Thực thể (Entities)** được thiết kế chuẩn hóa 3NF trong SQL Server (`DB_Web_Viet`):

| STT | Tên Thực Thể (Entity) | Mô Tả Chức Năng Chi Tiết |
|-----|------------------------|--------------------------|
| 1 | `SanPham` | Thông tin tổng quan sản phẩm (Tên, Mã SP, Mô tả, Danh mục, Thương hiệu, Chất liệu, Cổ giày, Đế giày, Giới tính, Trạng thái). |
| 2 | `SanPhamChiTiet` | Biến thể sản phẩm thực tế theo ma trận: **Sản phẩm x Màu sắc x Kích cỡ** (Giá bán, Số lượng tồn kho, Mã SKU barcode, Trạng thái). |
| 3 | `HinhAnhSanPham` | Tập hợp danh mục hình ảnh của từng sản phẩm và từng phân loại màu sắc. |
| 4 | `DanhMuc` | Danh mục phân loại sản phẩm (Giày Chạy Bộ, Giày Sneaker, Giày Bóng Rổ, Giày Tập Luyện, v.v.). |
| 5 | `ThuongHieu` | Thương hiệu sản phẩm (Nike, Adidas, GOFIT, Puma, Jordan, v.v.). |
| 6 | `ChatLieu` | Chất liệu chế tạo (Da thuộc, Vải Mesh, Canvas, Flyknit, Primeknit, v.v.). |
| 7 | `CoGiay` | Loại cổ giày (Cổ thấp - Low, Cổ trung - Mid, Cổ cao - High). |
| 8 | `DeGiay` | Loại đế giày (Cao su, EVA, Air Cushion, Boost, React, Carbon, v.v.). |
| 9 | `MauSac` | Danh mục màu sắc (Đen, Trắng, Đỏ, Xanh, Phối màu, Nâu, Xám, v.v.). |
| 10 | `KichCo` | Bảng size giày (36, 37, 38, 39, 40, 41, 42, 43, 44, 45). |
| 11 | `GioiTinh` | Phân loại nhóm đối tượng (Nam, Nữ, Unisex). |
| 12 | `HoaDon` | Quản lý hóa đơn bán hàng (Mã hóa đơn, Ngày tạo, Loại hóa đơn: POS/Online, Khách hàng, Nhân viên tạo, Tổng tiền, Giảm giá, Tiền thanh toán, Phương thức thanh toán, Trạng thái đơn). |
| 13 | `HoaDonChiTiet` | Chi tiết từng mặt hàng trong đơn (Sản phẩm chi tiết SKU, Số lượng mua, Đơn giá, Thành tiền). |
| 14 | `CaLamViec` | Định nghĩa các ca làm việc trong cửa hàng (Tên ca, Giờ bắt đầu, Giờ kết thúc, Trạng thái hoạt động). |
| 15 | `LichLamViec` | Phân lịch làm việc cho từng Nhân viên theo ngày và Ca làm việc. |
| 16 | `PhieuThuChiCa` | Quản lý tiền mặt đầu ca, các khoản thu/chi phát sinh trong ca và lập biên bản tổng kết bàn giao ca POS. |
| 17 | `DoiTraHang` | Quản lý yêu cầu đổi/trả hàng từ khách (Mã yêu cầu, Đơn hàng gốc, Lý do, Ảnh bằng chứng, Phương án đổi/hoàn tiền, Trạng thái duyệt). |
| 18 | `DanhGiaSanPham` | Nhận xét & Đánh giá sản phẩm từ khách hàng (Số sao 1-5, Nội dung, Ảnh đánh giá, Phản hồi của Shop, Trạng thái ẩn/hiện). |
| 19 | `NhaCungCap` | Thông tin Nhà cung cấp hàng hóa (Mã NCC, Tên, Số điện thoại, Email, Địa chỉ, Ghi chú). |
| 20 | `PhieuNhapKho` | Phiếu ghi nhận nhập kho từ Nhà cung cấp (Mã phiếu nhập, Ngày nhập, Tổng tiền nhập, Nhân viên tạo, Trạng thái). |
| 21 | `PhieuNhapKhoChiTiet` | Chi tiết số lượng và giá nhập của từng biến thể `SanPhamChiTiet` trong phiếu nhập. |
| 22 | `DotGiamGia` | Chương trình / Đợt khuyến mãi giảm giá trực tiếp theo danh sách sản phẩm chỉ định (% hoặc số tiền, thời gian áp dụng). |
| 23 | `Voucher` | Mã phiếu giảm giá (Mã voucher, Phần trăm/Số tiền giảm, Giá trị đơn tối thiểu, Mức giảm tối đa, Giới hạn lượt sử dụng, Thời hạn áp dụng). |
| 24 | `NguoiDung` | Tài khoản người dùng trong hệ thống (Họ tên, Email, Số điện thoại, Mật khẩu mã hóa BCrypt, Trạng thái hoạt động, Vai trò). |
| 25 | `VaiTro` | Vai trò và quyền hạn tài khoản (`ROLE_ADMIN`, `ROLE_STAFF`, `ROLE_CUSTOMER`). |
| 26 | `KenhChat` | Kênh hội thoại tư vấn giữa Khách hàng và Nhân viên CSKH. |
| 27 | `TinNhanChat` | Nội dung tin nhắn chat realtime trong kênh hội thoại. |
| 28 | `AiModelPose` | Danh sách các hình ảnh dáng chân mẫu (Pose) AI phục vụ thử giày ảo. |
| 29 | `BoThuGiayAi` | Dataset bộ ảnh thử giày AI ghép sẵn (156+ bộ dữ liệu chuẩn hóa kết nối Sản phẩm x Màu sắc x Dáng chân mẫu). |

---

## 4. CHI TIẾT CÁC PHÂN HỆ VÀ NGUYÊN LÝ HOẠT ĐỘNG CỦA HỆ THỐNG

### 4.1. Phân Hệ Quản Lý Bán Hàng Tại Quầy (POS System - `frontend-admin` & `frontend-pos-customer`)

#### A. Chức Năng Bán Hàng Tại Quầy
- **Quản lý Hóa đơn chờ (Multi-Pending Invoices):**
  - Nhân viên có thể mở đồng thời tới **10 hóa đơn chờ** cùng lúc. Khi có khách hàng cần chọn thêm đồ hoặc xử lý chậm, nhân viên chuyển sang tạo đơn cho khách tiếp theo mà không làm mất dữ liệu giỏ hàng cũ.
- **Tìm kiếm & Chọn Sản phẩm Nhanh:**
  - Quét mã vạch (Barcode SKU) trực tiếp bằng máy quét hoặc tìm kiếm theo Tên sản phẩm, Kích cỡ, Màu sắc, Mã SKU.
  - Tự động hiển thị chính xác số lượng tồn kho theo thời gian thực của từng biến thể.
- **Chọn Khách hàng & Áp Mã Giảm Giá:**
  - Tìm kiếm khách hàng thành viên qua Số điện thoại/Email hoặc thêm nhanh khách hàng mới ngay tại màn hình POS.
  - Áp dụng mã Voucher giảm giá tự động nếu thỏa mãn điều kiện đơn hàng tối thiểu.
- **Thanh toán Đa phương thức:**
  - Hỗ trợ thanh toán bằng Tiền mặt (tự động tính tiền thừa trả lại khách) hoặc Chuyển khoản QR Banking (tự động tạo mã VietQR theo chính xác số tiền cần thanh toán).
- **In Hóa đơn & Đồng bộ Tồn kho:**
  - Hoàn tất đơn hàng: Tự động trừ số lượng tồn kho của biến thể `SanPhamChiTiet`, chuyển trạng thái hóa đơn thành `ĐÃ_THANH_TOÁN`, tự động gửi email hóa đơn điện tử cho khách hàng và hỗ trợ in hóa đơn giấy (Khổ K80/A5).

#### B. Màn Hình Phụ Dành Cho Khách Hàng (POS Dual Display - SSE Realtime)
- Màn hình phụ (`frontend-pos-customer`) được đặt đối diện phía khách hàng tại quầy thanh toán.
- Khi nhân viên thao tác trên màn hình POS chính (thêm sản phẩm, thay đổi số lượng, chọn Voucher, chọn phương thức thanh toán), dữ liệu được đẩy realtime qua kết nối **Server-Sent Events (SSE)** `/api/pos/customer-display/stream`.
- Khách hàng có thể theo dõi chi tiết danh sách món hàng, tổng tiền, số tiền giảm, mã QR chuyển khoản và lời cảm ơn khi hoàn tất thanh toán.

---

### 4.2. Phân Hệ Quản Lý Ca Làm Việc & Bàn Giao Ca (Shift Management & Handover)

- **Mở Ca Làm Việc (Open Shift - `AdminOpenShift.vue`):**
  - Đầu ca, nhân viên kiểm tra và nhập số tiền mặt ban đầu có trong két (Tiền float/Tiền lẻ trả lại).
  - Hệ thống ghi nhận trạng thái ca làm việc bắt đầu và gắn ID ca vào toàn bộ các hóa đơn POS được tạo trong ca đó.
- **Quản lý Thu / Chi Trong Ca (`PhieuThuChiCa`):**
  - Ghi nhận các phát sinh chi tiền mặt trong ca (ví dụ: Chi mua vật dụng nhỏ, trả tiền ship) hoặc thu tiền mặt khác ngoài bán hàng.
- **Bàn Giao Ca / Kết Ca (`AdminShiftHandover.vue`):**
  - Cuối ca, hệ thống tự động tổng hợp toàn bộ doanh thu phát sinh trong ca:
    - Tổng tiền mặt thu từ bán hàng POS.
    - Tổng tiền chuyển khoản QR từ bán hàng POS.
    - Tổng tiền thu/chi phát sinh trong ca.
    - **Số tiền mặt lý thuyết phải có trong két** = *Tiền đầu ca + Tiền mặt bán POS + Thu trong ca - Chi trong ca*.
  - Nhân viên đếm tiền mặt thực tế trong két và nhập vào hệ thống.
  - Hệ thống so sánh và tự động tính chênh lệch (Thừa/Thiếu tiền mặt), đồng thời xuất biên bản bàn giao ca.

---

### 4.3. Phân Hệ Trí Tuệ Nhân Tạo (AI Virtual Try-On & AI Chatbot Assistant)

#### A. Tính Năng Thử Giày AI Ảo (AI Virtual Try-On - `AIFittingRoomModal.vue`)
- **Nguyên lý hoạt động:**
  1. Khách hàng xem sản phẩm trên website (`frontend-customer`) và nhấn nút **"Thử Giày AI"**.
  2. Hệ thống hiển thị Modal phòng thử giày AI, tự động tải bộ sưu tập dáng chân mẫu (`AiModelPose`).
  3. Khách hàng lựa chọn Màu sắc sản phẩm và Dáng chân mẫu (Pose) mong muốn.
  4. Hệ thống gọi API Backend `/api/customer/ai-try-on/generate`. Backend sẽ kiểm tra dataset chuẩn hóa ghép sẵn (`BoThuGiayAi` với 156+ bộ dữ liệu) hoặc kết nối trực tiếp với **Google Gemini 1.5 Flash Vision / Fal.ai API** để xử lý hình ảnh.
  5. AI tiến hành phân tích góc chân, phối cảnh không gian và ánh sáng để render ra hình ảnh đôi giày được ướm thử chân thực ngay trên chân của mẫu.

#### B. Trợ Lý Chat AI Tư Vấn Tự Động (`AIChatWidget.vue`)
- Tích hợp cửa sổ chat trợ lý AI trực giác tại góc màn hình Customer.
- Trợ lý AI có khả năng trả lời tự động các thắc mắc của khách hàng về: Hướng dẫn chọn size giày phù hợp theo số đo chân, gợi ý sản phẩm bán chạy, chính sách đổi trả và phối đồ thời trang.

---

### 4.4. Phân Hệ Bán Hàng Trực Tuyến Khách Hàng (Customer E-Commerce - `frontend-customer`)

- **Trang chủ & Khám phá (`Home.vue`):** Banner tương tác, Bộ sưu tập sản phẩm mới, Sản phẩm bán chạy, Đợt giảm giá hot.
- **Bộ Lọc Sản Phẩm Thông Minh 8+ Tiêu Chí (`Products.vue`):**
  - Cho phép lọc sản phẩm kết hợp đồng thời nhiều điều kiện: *Khoảng giá (Min-Max), Danh mục, Thương hiệu, Kích cỡ, Màu sắc, Chất liệu, Cổ giày, Đế giày*.
  - Sắp xếp theo: Giá tăng/giảm, Mới nhất, Bán chạy nhất, Tên A-Z.
- **Trang Chi Tiết Sản Phẩm (`ProductDetail.vue`):**
  - Bộ sưu tập ảnh sản phẩm theo từng phiên bản màu sắc.
  - Chọn ma trận biến thể Màu sắc x Kích cỡ (hiển thị trạng thái Còn hàng / Hết hàng).
  - Tích hợp nút Thử giày AI Ảo.
  - Hiển thị danh sách Đánh giá & Nhận xét từ khách đã mua thực tế.
- **Giỏ Hàng & Thanh Toán (`Cart.vue` & `Checkout.vue`):**
  - Quản lý giỏ hàng (thêm, cập nhật số lượng, xóa sản phẩm).
  - Nhập thông tin người nhận, chọn tỉnh thành/quận huyện giao hàng, áp mã Voucher giảm giá.
  - Đặt hàng thành công: Nhận email xác nhận đơn tự động.
- **Tra Cứu Lịch Sử & Vận Chuyển Đơn Hàng (`OrderTracking.vue`):**
  - Khách hàng tra cứu nhanh tiến độ đơn hàng bằng Mã đơn hàng hoặc Số điện thoại.
  - Theo dõi quy trình chuyển trạng thái: *Chờ xác nhận -> Đã xác nhận -> Đang giao hàng -> Đã giao thành công -> Đã hủy*.
- **Phân Hệ Đổi Trả Hàng Trực Tuyến:**
  - Khách hàng có thể gửi yêu cầu đổi trả đối với các đơn hàng đã giao thành công (chọn lý do: Không vừa size, Hàng lỗi nhà sản xuất, Sai màu; đính kèm ảnh bằng chứng).
- **Trung Tâm Chat Tư Vấn CSKH:**
  - Khách hàng nhắn tin trực tiếp với nhân viên hỗ trợ CSKH trực tuyến.

---

### 4.5. Phân Hệ Quản Trị Hệ Thống (Admin Portal - `frontend-admin`)

- **Dashboard Analytics & Báo Cáo Thống Kê (`AdminAnalytics.vue`):**
  - Báo cáo biểu đồ doanh thu theo Ngày, Tuần, Tháng, Năm.
  - Thống kê tỷ lệ đơn thành công / đơn hủy, tổng doanh thu POS vs Online.
  - Thống kê **Top sản phẩm bán chạy nhất** và **Danh sách cảnh báo sản phẩm sắp hết hàng** trong kho.
- **Quản lý Sản Phẩm & Ma Trận Biến Thể (`AdminProducts.vue` & `AdminProductForm.vue`):**
  - Tạo mới sản phẩm và tự động sinh ma trận biến thể ($Màu Sắc \times Kích Cỡ$).
  - Quản lý mã SKU, mã Barcode, giá bán, giá nhập, số lượng tồn kho từng biến thể.
  - Upload và quản lý bộ sưu tập hình ảnh theo màu sắc.
- **Quản lý Thuộc Tính Sản Phẩm (`AdminAttributes.vue`):**
  - Quản trị 7 nhóm thuộc tính: Danh mục, Thương hiệu, Chất liệu, Cổ giày, Đế giày, Màu sắc, Kích cỡ.
- **Quản lý Nhập Kho & Nhà Cung Cấp (`AdminImports.vue` & `AdminSuppliers.vue`):**
  - Quản lý thông tin Nhà cung cấp.
  - Lập phiếu nhập kho: Chọn nhà cung cấp, nhập số lượng và giá nhập cho từng SKU, hệ thống tự động cộng số lượng tồn kho vào cơ sở dữ liệu.
- **Quản lý Đợt Giảm Giá & Voucher (`AdminPromotions.vue` & `AdminVouchers.vue`):**
  - Tạo đợt giảm giá trực tiếp theo phần trăm (%) hoặc số tiền cho danh sách sản phẩm được chọn.
  - Tạo mã Voucher giảm giá toàn shop hoặc theo điều kiện đơn hàng tối thiểu.
- **Quản lý Đơn Hàng Online & Đổi Trả (`AdminOrders.vue` & `AdminReturns.vue` / `AdminExchanges.vue`):**
  - Duyệt đơn hàng online, cập nhật trạng thái vận chuyển, xử lý hủy đơn.
  - Xử lý các yêu cầu đổi/trả hàng từ khách hàng (Duyệt chấp nhận, Từ chối, Tạo đơn đổi mới).
- **Quản lý Đánh Giá & Nhận Xét (`AdminReviews.vue`):**
  - Duyệt hoặc ẩn các nhận xét đánh giá từ khách hàng, gửi phản hồi từ phía cửa hàng.
- **Quản lý Nhân Viên, Lịch Làm Việc & Phân Quyền (`AdminStaffs.vue` & `AdminSchedule.vue`):**
  - Quản lý danh sách nhân viên, cấp tài khoản, phân quyền vai trò.
  - Phân lịch ca làm việc theo tuần cho nhân viên.
- **Trung Tâm CSKH Chat Realtime (`AdminChat.vue`):**
  - Phân hệ tiếp nhận toàn bộ các cuộc hội thoại CSKH từ khách hàng trực tuyến, phản hồi tin nhắn realtime.

---

## 5. QUY TRÌNH HOẠT ĐỘNG END-TO-END CỦA HỆ THỐNG (SYSTEM WORKFLOWS)

```
[BÁN HÀNG TẠI QUẦY POS]
Mở Ca (Tiền đầu ca) ──► Quét Barcode / Chọn SKU ──► Đẩy Màn Hình Phụ (SSE) ──► Khách Xem & QR Code ──► Thanh Toán ──► Trừ Tồn Kho & Gửi Email Hóa Đơn ──► Kết Ca & Bàn Giao Két Tiền

[MUA HÀNG ONLINE]
Khách Tìm Sản Phẩm / Lọc ──► Thử Giày AI (Gemini/Fal.ai) ──► Thêm Giỏ Hàng & Áp Voucher ──► Checkout Đặt Hàng ──► Admin Duyệt Đơn ──► Vận Chuyển ──► Giao Hàng Thành Công (Có thể Đổi Trả / Đánh Giá)
```

---

## 6. DANH SÁCH ENDPOINTS API RESTFUL CHÍNH

### 6.1. POS & Màn Hình Phụ Customer (`/api/pos`)
- `POST /api/pos/orders`: Tạo và thanh toán đơn hàng trực tiếp tại quầy POS.
- `GET /api/pos/customer-display/stream`: Luồng dữ liệu Server-Sent Events (SSE) đẩy dữ liệu sang Màn hình phụ Khách hàng.
- `POST /api/pos/customer-display/update`: Cập nhật trạng thái hiển thị giỏ hàng POS lên màn hình phụ.

### 6.2. Thử Giày AI (`/api/customer/ai-try-on`)
- `GET /api/customer/ai-try-on/models`: Lấy danh sách các dáng chân mẫu AI (`AiModelPose`).
- `GET /api/customer/ai-try-on/sets?sanPhamId={id}`: Lấy bộ dataset thử giày AI theo sản phẩm.
- `POST /api/customer/ai-try-on/generate`: Gửi yêu cầu sinh ảnh thử giày ảo AI.

### 6.3. Quản Lý Ca Làm Việc & Thu Chi (`/api/ca-lam-viec`, `/api/phieu-thu-chi-ca`)
- `POST /api/ca-lam-viec/open`: Khai báo mở ca làm việc và tiền đầu ca.
- `POST /api/phieu-thu-chi-ca`: Lập phiếu thu/chi tiền mặt phát sinh trong ca.
- `POST /api/ca-lam-viec/handover`: Chốt ca, tổng kết doanh thu và bàn giao ca.

### 6.4. Sản Phẩm & Thuộc Tính (`/api/products`, `/api/admin/attributes`)
- `GET /api/products`: Danh sách sản phẩm (hỗ trợ phân trang, lọc đa tiêu chí, tìm kiếm).
- `GET /api/products/{id}`: Chi tiết sản phẩm & ma trận biến thể `SanPhamChiTiet`.
- `POST /api/admin/products`: Tạo sản phẩm mới và sinh ma trận biến thể tự động.
- `GET /api/admin/attributes/{type}`: Lấy danh sách thuộc tính (Màu sắc, Size, Chất liệu, Đế, Cổ, Danh mục, Thương hiệu).

### 6.5. Đơn Hàng & Đổi Trả (`/api/orders`, `/api/doi-tra`)
- `POST /api/customer/orders`: Đặt hàng trực tuyến từ Customer Web.
- `GET /api/orders/tracking/{maDonHang}`: Tra cứu thông tin tiến độ đơn hàng.
- `PUT /api/admin/orders/{id}/status`: Cập nhật trạng thái đơn hàng (Duyệt, Đang giao, Đã giao, Hủy).
- `POST /api/doi-tra/request`: Gửi yêu cầu đổi trả sản phẩm trực tuyến.

### 6.6. Thống Kê Analytics (`/api/analytics`)
- `GET /api/analytics/dashboard`: Lấy tổng quan doanh thu, tổng số đơn, top sản phẩm bán chạy và cảnh báo hết hàng.

---

## 7. CẤU TRÚC MÃ NGUỒN DỰ ÁN (DIRECTORY STRUCTURE)

```
datnSu26_trienKhai/
├── backend/                              # Server Spring Boot (Java 17)
│   ├── src/main/java/com/titanium/shoeshop/
│   │   ├── config/                       # Cấu hình WebSecurity, CORS, Mail, Async, SSE
│   │   ├── controller/                   # REST API Controllers (23 Controllers)
│   │   ├── dto/                          # Data Transfer Objects
│   │   ├── entity/                       # 29 JPA Entities
│   │   ├── exception/                    # Global Exception Handler
│   │   ├── repository/                   # Spring Data JPA Repositories
│   │   └── service/                      # Business Logic Services
│   ├── src/main/resources/
│   │   ├── db/migration/                 # Flyway DB Migrations (V1 -> V14)
│   │   ├── application.yml               # Cấu hình môi trường chung
│   │   └── application-dev.yml           # Cấu hình Dev (SQL Server, Mail SMTP, Gemini API)
│   ├── convert_avif.py                   # Script Python chuyển ảnh AVIF -> PNG
│   ├── remove_background.py              # Script Python tách nền ảnh giày
│   └── pom.xml                           # Dependencies Maven
│
├── frontend-admin/                       # Web App Admin & POS Bán hàng chính (Vue 3 + Vite)
│   ├── src/
│   │   ├── components/                   # Sub-components UI
│   │   ├── router/                       # Định tuyến Admin & Auth Guards
│   │   ├── services/                     # Call APIs Axios
│   │   ├── stores/                       # Pinia Stores (POS, Cart, Auth, Shift)
│   │   └── views/                        # 23 Màn hình Admin, POS & Ca làm việc
│   └── package.json
│
├── frontend-customer/                    # Web App Mua sắm Khách hàng (Vue 3 + Vite)
│   ├── src/
│   │   ├── components/                   # AI Fitting Room Modal, AIChatWidget
│   │   ├── router/                       # Router Customer
│   │   ├── services/                     # Call APIs Axios
│   │   └── views/                        # Home, Products, ProductDetail, OrderTracking, Checkout
│   └── package.json
│
├── frontend-pos-customer/                # Web App Màn hình phụ Khách hàng tại quầy POS (Vue 3)
│   ├── src/
│   │   ├── App.vue                       # Màn hình phụ kết nối SSE Realtime
│   │   └── main.js
│   └── package.json
│
├── thuGiayModelGeminiAI/                 # Dataset ảnh mẫu pose chân & dữ liệu AI TryOn (156+ bộ)
├── anhGiayColor/                         # Bộ sưu tập ảnh sản phẩm theo mã màu
├── recreate_db.ps1                       # Script PowerShell tạo mới DB SQL Server nhanh
└── check_products.ps1                    # Script PowerShell kiểm tra dữ liệu sản phẩm
```

---

## 8. HƯỚNG DẪN CÀI ĐẶT & VẬN HÀNH DỰ ÁN (SETUP & EXECUTION)

### 8.1. Yêu Cầu Môi Trường (Prerequisites)
- **Java Development Kit (JDK):** JDK 17 LTS trở lên.
- **Node.js:** Node.js v18.x hoặc v20.x trở lên.
- **Database Engine:** Microsoft SQL Server 2019 / 2022.
- **Python:** Python 3.9+ (nếu cần chạy script tách nền/chuyển ảnh).

### 8.2. Các Bước Khởi Chạy Hệ Thống

#### Bước 1: Khởi Tạo Cơ Sở Dữ Liệu SQL Server
1. Mở PowerShell với quyền Administrator tại thư mục gốc dự án.
2. Chạy script để tạo mới DB `DB_Web_Viet`:
   ```powershell
   powershell -ExecutionPolicy Bypass -File .\recreate_db.ps1
   ```

#### Bước 2: Chạy Backend Spring Boot Server
1. Mở thư mục `backend/`.
2. Khởi chạy ứng dụng (Flyway sẽ tự động tạo bảng và nạp toàn bộ dữ liệu mẫu từ `V1` -> `V14`):
   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```
3. Backend sẽ hoạt động tại địa chỉ: `http://localhost:8080`

#### Bước 3: Chạy Các Ứng Dụng Frontend Vue.js

1. **Chạy Admin & POS Main App (`frontend-admin`):**
   ```bash
   cd frontend-admin
   npm install
   npm run dev
   ```
   -> Truy cập: `http://localhost:5173`

2. **Chạy Customer Shopping Web App (`frontend-customer`):**
   ```bash
   cd frontend-customer
   npm install
   npm run dev
   ```
   -> Truy cập: `http://localhost:5174`

3. **Chạy Màn Hình Phụ Customer POS (`frontend-pos-customer`):**
   ```bash
   cd frontend-pos-customer
   npm install
   npm run dev
   ```
   -> Truy cập: `http://localhost:5175`

---

## 9. ĐIỂM SÁNG VÀ GIÁ TRỊ KỸ THUẬT CỦA DỰ ÁN (KEY HIGHLIGHTS)

1. **Giải Pháp Bán Hàng Đa Kênh Hoàn Chỉnh (Complete Omnichannel Solution):**
   - Đầy đủ quy trình khép kín phục vụ đồng thời cả 2 kênh Bán hàng Trực tiếp (POS tại quầy có màn hình phụ hiển thị cho khách) và Bán hàng Trực tuyến (Customer E-Commerce).
2. **Đột Phá Ứng Dụng Generative AI (AI Try-On & AI Assistant):**
   - Tích hợp trực tiếp Google Gemini 1.5 Flash Vision & Fal.ai API kết hợp dataset 156+ bộ dữ liệu pose chân chuẩn hóa giúp khách hàng ướm thử giày trực quan.
3. **Quản Lý Ca Làm Việc Chặt Chẽ:**
   - Hệ thống quản lý mở ca, kiểm soát dòng tiền mặt/chuyển khoản và kết ca bàn giao giao dịch chống thất thoát tiền mặt tại quầy.
4. **Kiến Trúc Chuẩn Hóa & Dễ Bảo Trì:**
   - Sử dụng **Flyway Migration** giúp đồng bộ schema và dữ liệu dễ dàng giữa các máy phát triển.
   - Sử dụng **Server-Sent Events (SSE)** giúp truyền tải dữ liệu màn hình phụ mượt mà, không giật lag.
   - Codebase chia lớp rõ ràng (Entity, DTO, Repository, Service, Controller), áp dụng Validation và Exception Handler toàn cục.

---

## 10. ĐỊNH HƯỚNG NÂNG CẤP TRONG TƯƠNG LAI (FUTURE ROADMAP)

- **Tích hợp Cổng thanh toán Điện tử tự động:** Tích hợp trực tiếp SDK VNPay, ZaloPay, MoMo, PayOS cho phần checkout trực tuyến.
- **Tự vận hành GPU Server riêng cho AI Try-On:** Triển khai Stable Diffusion / ControlNet riêng để hỗ trợ người dùng tự tải ảnh chân cá nhân lên và render ngay tức thì.
- **Phát triển Mobile App:** Xây dựng ứng dụng di động (React Native / Flutter) hỗ trợ quét mã kiểm kho và chăm sóc khách hàng thân thiết.

---
*Tài liệu tổng hợp này được cập nhật đầy đủ và chính xác cho dự án Đồ án Tốt nghiệp DATN SU26 (Shoeshop GOFIT).*
