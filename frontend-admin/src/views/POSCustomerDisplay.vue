<template>
  <div class="customer-display-container">
    <!-- TOP HEADER -->
    <header class="cd-header">
      <div class="cd-brand">
        <div class="brand-logo-badge">
          <i class="bi bi-bag-check-fill text-emerald-400 text-2xl"></i>
        </div>
        <div>
          <h1 class="brand-title">GOFIT SHOES</h1>
          <p class="brand-subtitle">Hệ Thống Giày Thể Thao & Thời Trang</p>
        </div>
      </div>

      <div class="cd-header-center" v-if="displayState.mode === 'SHOPPING' || displayState.mode === 'VIETQR'">
        <div class="tab-indicator" v-if="displayState.tabName">
          <i class="bi bi-receipt"></i>
          <span>{{ displayState.tabName }}</span>
        </div>
        <div class="customer-pill" :class="{ 'is-vip': displayState.customer && displayState.customer.id }">
          <i class="bi bi-person-circle"></i>
          <span>
            {{ displayState.customer ? (displayState.customer.hoTen + (displayState.customer.soDienThoai ? ' - ' + displayState.customer.soDienThoai : '')) : 'Khách hàng lẻ' }}
          </span>
        </div>
      </div>

      <div class="cd-header-right">
        <div class="live-clock">
          <i class="bi bi-clock-history me-1 text-emerald-400"></i>
          <span>{{ currentTime }}</span>
        </div>
        <div class="status-badge" :class="connectionStatus">
          <span class="status-dot"></span>
          <span>{{ connectionStatus === 'connected' ? 'Đang kết nối POS' : 'Chờ kết nối' }}</span>
        </div>
      </div>
    </header>

    <!-- MAIN CONTENT BODY -->
    <main class="cd-body">
      <!-- 1. IDLE / WELCOME MODE -->
      <section v-if="displayState.mode === 'IDLE' || (displayState.mode === 'SHOPPING' && cartItems.length === 0)" class="idle-mode-view">
        <div class="hero-welcome">
          <div class="welcome-badge">
            <i class="bi bi-stars"></i> WELCOME TO GOFIT
          </div>
          <h2 class="welcome-heading">Kính Chào Quý Khách!</h2>
          <p class="welcome-sub">Cảm ơn Quý khách đã lựa chọn mua sắm tại cửa hàng của chúng tôi.</p>
        </div>

        <!-- Banner Slider / Promotional Carousel -->
        <div class="promo-carousel">
          <div class="promo-card" v-for="(slide, index) in promoSlides" :key="index" :class="{ active: currentSlide === index }">
            <div class="promo-icon">
              <i :class="slide.icon"></i>
            </div>
            <div class="promo-content">
              <span class="promo-tag">{{ slide.tag }}</span>
              <h3>{{ slide.title }}</h3>
              <p>{{ slide.desc }}</p>
            </div>
          </div>
        </div>

        <!-- Features Bar -->
        <div class="store-features">
          <div class="feature-item">
            <i class="bi bi-shield-check"></i>
            <span>Sản Phẩm Chính Hãng 100%</span>
          </div>
          <div class="feature-item">
            <i class="bi bi-arrow-repeat"></i>
            <span>Đổi Trả Dễ Dàng Trong 7 Ngày</span>
          </div>
          <div class="feature-item">
            <i class="bi bi-qr-code-scan"></i>
            <span>Thanh Toán VietQR Nhanh Chóng</span>
          </div>
          <div class="feature-item">
            <i class="bi bi-award"></i>
            <span>Tích Điểm Thành Viên VIP</span>
          </div>
        </div>
      </section>

      <!-- 2. ACTIVE SHOPPING MODE (Cart itemized list & summary) -->
      <section v-else class="shopping-mode-view">
        <!-- Left Column: Itemized List -->
        <div class="items-list-panel">
          <div class="panel-header">
            <div class="d-flex align-items-center gap-2">
              <i class="bi bi-cart3 text-emerald-400 text-xl"></i>
              <h3 class="panel-title">Danh Sách Sản Phẩm</h3>
            </div>
            <div class="item-count-chip">
              <span>{{ totalQuantity }} sản phẩm</span>
            </div>
          </div>

          <div class="items-table-wrapper" ref="itemsTableContainer">
            <table class="cd-table">
              <thead>
                <tr>
                  <th style="width: 50px">STT</th>
                  <th style="width: 70px">Ảnh</th>
                  <th>Sản phẩm & Phân loại</th>
                  <th class="text-end" style="width: 140px">Đơn giá</th>
                  <th class="text-center" style="width: 90px">Số lượng</th>
                  <th class="text-end" style="width: 150px">Thành tiền</th>
                </tr>
              </thead>
              <tbody>
                <tr 
                  v-for="(item, idx) in cartItems" 
                  :key="item.variantId || item.id || idx"
                  :class="{ 'latest-added': idx === cartItems.length - 1 }"
                >
                  <td class="text-center text-muted fw-bold">{{ idx + 1 }}</td>
                  <td>
                    <img :src="item.image || '/placeholder-shoes.png'" alt="img" class="item-img" @error="handleImgError" />
                  </td>
                  <td>
                    <div class="item-name">{{ item.name || item.productName || item.tenSanPham }}</div>
                    <div class="item-meta" v-if="item.size || item.color">
                      <span v-if="item.size" class="meta-tag">Size: {{ item.size }}</span>
                      <span v-if="item.color" class="meta-tag">Màu: {{ item.color }}</span>
                      <span v-if="item.sku" class="meta-tag sku">SKU: {{ item.sku }}</span>
                    </div>
                  </td>
                  <td class="text-end">
                    <div class="price-current">{{ formatCurrency(item.price) }}</div>
                    <div class="price-original" v-if="item.originalPrice && item.originalPrice > item.price">
                      {{ formatCurrency(item.originalPrice) }}
                    </div>
                  </td>
                  <td class="text-center">
                    <span class="qty-badge">x{{ item.quantity }}</span>
                  </td>
                  <td class="text-end item-total-price">
                    {{ formatCurrency(item.price * item.quantity) }}
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- Right Column: Summary Panel -->
        <div class="summary-panel">
          <div class="summary-card">
            <h3 class="summary-title">
              <i class="bi bi-wallet2 text-emerald-400"></i>
              Chi Tiết Thanh Toán
            </h3>

            <div class="summary-rows">
              <div class="summary-row">
                <span>Tạm tính ({{ totalQuantity }} món):</span>
                <span class="val">{{ formatCurrency(subtotal) }}</span>
              </div>

              <div class="summary-row discount-row" v-if="discountAmount > 0">
                <span>
                  <i class="bi bi-ticket-perk-fill me-1"></i>
                  Giảm giá {{ appliedVoucherCode ? `(${appliedVoucherCode})` : '' }}:
                </span>
                <span class="val text-emerald-400">-{{ formatCurrency(discountAmount) }}</span>
              </div>

              <hr class="summary-divider" />

              <div class="summary-row grand-total-row">
                <span class="label">TỔNG THANH TOÁN</span>
                <span class="grand-price">{{ formatCurrency(finalTotal) }}</span>
              </div>
            </div>

            <!-- Cash Payment Details -->
            <div class="cash-details-box" v-if="paymentMethod === 'TIEN_MAT' || paymentMethod === 'Tiền mặt'">
              <div class="cash-row">
                <span>Hình thức:</span>
                <span class="cash-method-badge"><i class="bi bi-cash-stack me-1"></i> Tiền mặt</span>
              </div>
              <div class="cash-row" v-if="cashTendered > 0">
                <span>Tiền khách đưa:</span>
                <span class="cash-val">{{ formatCurrency(cashTendered) }}</span>
              </div>
              <div class="cash-row change-row" v-if="cashTendered >= finalTotal && finalTotal > 0">
                <span>Tiền thừa trả khách:</span>
                <span class="change-val">{{ formatCurrency(cashTendered - finalTotal) }}</span>
              </div>
            </div>

            <!-- Split / Combined Payment Details -->
            <div class="cash-details-box" v-else-if="paymentMethod?.includes('Kết hợp') || paymentMethod?.includes('SPLIT')">
              <div class="cash-row">
                <span>Hình thức:</span>
                <span class="cash-method-badge" style="background: rgba(16, 185, 129, 0.2); color: #34d399;"><i class="bi bi-arrow-left-right me-1"></i> Kết hợp (TM + QR)</span>
              </div>
              <div class="cash-row" v-if="splitCashAmount > 0">
                <span>Tiền mặt thu:</span>
                <span class="cash-val text-emerald-400 font-bold">{{ formatCurrency(splitCashAmount) }}</span>
              </div>
              <div class="cash-row" v-if="splitTransferAmount > 0">
                <span>Chuyển khoản QR:</span>
                <span class="cash-val text-cyan-400 font-bold">{{ formatCurrency(splitTransferAmount) }}</span>
              </div>
            </div>

            <!-- VietQR Payment Option Badge -->
            <div class="vietqr-notice-box" v-else-if="paymentMethod === 'CHUYEN_KHOAN' || paymentMethod === 'Chuyển khoản VietQR'">
              <i class="bi bi-qr-code-scan text-2xl text-emerald-400"></i>
              <div>
                <div class="fw-bold">Thanh toán Chuyển khoản VietQR</div>
                <div class="text-xs text-slate-400">Quét mã QR hiển thị trên màn hình để chuyển tiền</div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 3. VIETQR POPUP MODAL OVERLAY (When cashier launches QR payment) -->
      <div v-if="displayState.mode === 'VIETQR' && vietQrInfo" class="vietqr-overlay">
        <div class="vietqr-card">
          <div class="vietqr-header">
            <div class="d-flex align-items-center gap-2">
              <i class="bi bi-qr-code-scan text-emerald-400 text-3xl"></i>
              <div>
                <h2 class="vietqr-title">Quét Mã VietQR Để Thanh Toán</h2>
                <p class="vietqr-subtitle">Vui lòng sử dụng App Ngân hàng hoặc Ví điện tử</p>
              </div>
            </div>
            <span class="bank-pill">{{ vietQrInfo.bankName || 'VietQR' }}</span>
          </div>

          <div class="vietqr-content">
            <div class="qr-image-container">
              <img :src="vietQrInfo.qrUrl" alt="VietQR Code" class="qr-img" />
              <div class="qr-scan-line"></div>
            </div>

            <div class="vietqr-details">
              <div class="qr-amount-box">
                <span class="label">SỐ TIỀN CẦN THANH TOÁN</span>
                <div class="amount-val">{{ formatCurrency(vietQrInfo.amount || finalTotal) }}</div>
              </div>

              <div class="qr-info-grid">
                <div class="qr-info-item">
                  <span class="info-label">Ngân hàng:</span>
                  <span class="info-val">{{ vietQrInfo.bankName || 'MBBank' }}</span>
                </div>
                <div class="qr-info-item">
                  <span class="info-label">Số tài khoản:</span>
                  <span class="info-val font-mono">{{ vietQrInfo.accountNo }}</span>
                </div>
                <div class="qr-info-item">
                  <span class="info-label">Chủ tài khoản:</span>
                  <span class="info-val">{{ vietQrInfo.accountName }}</span>
                </div>
                <div class="qr-info-item">
                  <span class="info-label">Nội dung chuyển:</span>
                  <span class="info-val memo-val">{{ vietQrInfo.addInfo || 'THANH TOAN POS' }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 4. CHECKOUT SUCCESS OVERLAY -->
      <div v-if="displayState.mode === 'SUCCESS'" class="success-overlay">
        <div class="success-card">
          <div class="success-icon-wrap">
            <i class="bi bi-check-circle-fill"></i>
          </div>
          <h2 class="success-title">THANH TOÁN THÀNH CÔNG!</h2>
          <p class="success-desc">Đơn hàng đã được xác nhận. Cảm ơn Quý khách!</p>

          <div class="success-details-box" v-if="successOrder">
            <div class="succ-row">
              <span>Mã đơn hàng:</span>
              <strong class="text-emerald-400">#{{ successOrder.maHoaDon || successOrder.id }}</strong>
            </div>
            <div class="succ-row">
              <span>Tổng tiền thanh toán:</span>
              <strong class="text-xl text-white">{{ formatCurrency(successOrder.tongTien) }}</strong>
            </div>
          </div>

          <div class="thank-you-msg">
            <i class="bi bi-heart-fill text-rose-500 me-2"></i>
            <span>Chúc Quý khách một ngày tuyệt vời và hẹn gặp lại!</span>
          </div>

          <div class="auto-close-bar">
            <span>Tự động quay lại màn hình chờ sau {{ countdownSeconds }}s...</span>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue';

// State
const connectionStatus = ref('connected');
const currentTime = ref('');
let clockTimer = null;

const currentSlide = ref(0);
let slideTimer = null;

const countdownSeconds = ref(6);
let countdownTimer = null;

const itemsTableContainer = ref(null);

const promoSlides = [
  {
    icon: 'bi bi-fire text-amber-400',
    tag: 'KHUYẾN MÃI HOT',
    title: 'GIẢM GIÁ ĐẾN 50% CHO BỘ SƯU TẬP MỚI',
    desc: 'Ưu đãi cực sốc dành riêng cho các dòng Giày Sneaker & Giày Thể Thao cao cấp.'
  },
  {
    icon: 'bi bi-person-vcard text-emerald-400',
    tag: 'THÀNH VIÊN GOFIT',
    title: 'TÍCH ĐIỂM ĐỔI QUÀ TRÊN MỖI HÓA ĐƠN',
    desc: 'Đăng ký số điện thoại tại quầy để tích điểm VIP và nhận ngay Voucher ưu đãi.'
  },
  {
    icon: 'bi bi-qr-code text-cyan-400',
    tag: 'THANH TOÁN THÔNG MINH',
    title: 'HỖ TRỢ VIETQR KHÔNG CẦN TIỀN MẶT',
    desc: 'Quét mã QR chuyển khoản tức thì 0 giây qua mọi ứng dụng ngân hàng & Ví MoMo.'
  }
];

// Main Display State Object received from AdminPOS
const displayState = ref({
  mode: 'IDLE', // 'IDLE', 'SHOPPING', 'VIETQR', 'SUCCESS'
  tabName: 'Hóa đơn 1',
  cart: [],
  customer: null,
  appliedVoucher: null,
  paymentMethod: 'TIEN_MAT',
  cashTendered: 0,
  vietQrInfo: null,
  successOrder: null
});

// Computed getters
const cartItems = computed(() => displayState.value.cart || []);
const totalQuantity = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + (item.quantity || 0), 0);
});
const subtotal = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + (item.price || 0) * (item.quantity || 0), 0);
});

const appliedVoucherCode = computed(() => {
  return displayState.value.appliedVoucher ? displayState.value.appliedVoucher.maVoucher : null;
});

const discountAmount = computed(() => {
  const voucher = displayState.value.appliedVoucher;
  if (!voucher) return 0;
  
  if (voucher.loaiVoucher === 'PERCENT' || voucher.hinhThucGiam === 'PERCENT') {
    const calculated = (subtotal.value * (voucher.giaTriGiam || 0)) / 100;
    if (voucher.giamToiDa && calculated > voucher.giamToiDa) {
      return voucher.giamToiDa;
    }
    return calculated;
  }
  return voucher.giaTriGiam || 0;
});

const finalTotal = computed(() => {
  return Math.max(0, subtotal.value - discountAmount.value);
});

const paymentMethod = computed(() => displayState.value.paymentMethod || 'TIEN_MAT');
const splitCashAmount = computed(() => displayState.value.splitCashAmount || 0);
const splitTransferAmount = computed(() => displayState.value.splitTransferAmount || 0);
const cashTendered = computed(() => displayState.value.cashTendered || 0);
const vietQrInfo = computed(() => displayState.value.vietQrInfo);
const successOrder = computed(() => displayState.value.successOrder);

// BroadcastChannel
let posBcChannel = null;

function updateClock() {
  const now = new Date();
  currentTime.value = now.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit', second: '2-digit' }) + ' - ' + now.toLocaleDateString('vi-VN');
}

function startPromoSlide() {
  slideTimer = setInterval(() => {
    currentSlide.value = (currentSlide.value + 1) % promoSlides.length;
  }, 4000);
}

function formatCurrency(val) {
  if (val === undefined || val === null) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
}

function handleImgError(e) {
  e.target.src = 'https://placehold.co/100x100?text=No+Image';
}

function applyIncomingData(data) {
  if (!data) return;
  displayState.value = { ...displayState.value, ...data };
  try {
    localStorage.setItem('pos_customer_display_state', JSON.stringify(displayState.value));
  } catch (e) {}
  
  // Auto scroll table to bottom on new items
  if (displayState.value.mode === 'SHOPPING' && cartItems.value.length > 0) {
    nextTick(() => {
      if (itemsTableContainer.value) {
        itemsTableContainer.value.scrollTop = itemsTableContainer.value.scrollHeight;
      }
    });
  }

  // Handle countdown if SUCCESS mode
  if (displayState.value.mode === 'SUCCESS') {
    startSuccessCountdown();
  }
}

function startSuccessCountdown() {
  if (countdownTimer) clearInterval(countdownTimer);
  countdownSeconds.value = 6;
  countdownTimer = setInterval(() => {
    countdownSeconds.value--;
    if (countdownSeconds.value <= 0) {
      clearInterval(countdownTimer);
      displayState.value.mode = 'IDLE';
      displayState.value.cart = [];
      displayState.value.customer = null;
      displayState.value.appliedVoucher = null;
    }
  }, 1000);
}

onMounted(() => {
  updateClock();
  clockTimer = setInterval(updateClock, 1000);
  startPromoSlide();

  const fetchLatestState = async () => {
    try {
      const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';
      const res = await fetch(`${apiBaseUrl}/pos/customer-display/latest`);
      if (res.ok) {
        const data = await res.json();
        if (data && typeof data === 'object' && Object.keys(data).length > 0) {
          connectionStatus.value = 'connected';
          applyIncomingData(data);
        }
      }
    } catch (err) {}
  };

  // 1. Initial State from localStorage
  const savedState = localStorage.getItem('pos_customer_display_state');
  if (savedState) {
    try {
      const parsed = JSON.parse(savedState);
      applyIncomingData(parsed);
    } catch (e) {
      console.error('[CustomerDisplay] Failed to parse saved state:', e);
    }
  }

  // 2. Fetch latest on mount
  fetchLatestState();

  // 3. BroadcastChannel listener
  try {
    posBcChannel = new BroadcastChannel('pos_customer_display_channel');
    posBcChannel.onmessage = (event) => {
      connectionStatus.value = 'connected';
      if (event.data) {
        applyIncomingData(event.data);
      }
    };
  } catch (err) {
    console.error('[CustomerDisplay] BroadcastChannel error:', err);
  }

  // 4. SSE Stream Listener for Cross-Domain Real-time Sync
  let sseSource = null;
  try {
    const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';
    sseSource = new EventSource(`${apiBaseUrl}/pos/customer-display/stream`);
    
    const handleSseMsg = (event) => {
      if (event.data) {
        try {
          const parsed = typeof event.data === 'string' ? JSON.parse(event.data) : event.data;
          connectionStatus.value = 'connected';
          applyIncomingData(parsed);
        } catch (e) {}
      }
    };

    sseSource.addEventListener('pos-display-update', handleSseMsg);
    sseSource.addEventListener('message', handleSseMsg);
  } catch (e) {
    console.error('[CustomerDisplay] SSE Error:', e);
  }

  // 5. Window postMessage listener
  window.addEventListener('message', (event) => {
    if (event.data) {
      connectionStatus.value = 'connected';
      if (event.data.type === 'POS_CUSTOMER_DISPLAY_UPDATE' && event.data.payload) {
        applyIncomingData(event.data.payload);
      } else if (event.data.mode || event.data.cart) {
        applyIncomingData(event.data);
      }
    }
  });

  // 6. Fallback Storage Event listener
  window.addEventListener('storage', (e) => {
    if (e.key === 'pos_customer_display_state' && e.newValue) {
      try {
        const parsed = JSON.parse(e.newValue);
        applyIncomingData(parsed);
      } catch (err) {}
    }
  });
});

onUnmounted(() => {
  if (clockTimer) clearInterval(clockTimer);
  if (slideTimer) clearInterval(slideTimer);
  if (countdownTimer) clearInterval(countdownTimer);
  if (posBcChannel) posBcChannel.close();
  if (sseSource) sseSource.close();
});
</script>

<style scoped>
.customer-display-container {
  min-height: 100vh;
  background-color: #0f172a;
  color: #f8fafc;
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
  display: flex;
  flex-direction: column;
  overflow-x: hidden;
  user-select: none;
}

/* HEADER */
.cd-header {
  height: 70px;
  background: rgba(15, 23, 42, 0.85);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 1.5rem;
  z-index: 50;
}

.cd-brand {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.brand-logo-badge {
  width: 44px;
  height: 44px;
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.2), rgba(6, 182, 212, 0.2));
  border: 1px solid rgba(16, 185, 129, 0.4);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.brand-title {
  font-size: 1.25rem;
  font-weight: 800;
  letter-spacing: 1px;
  background: linear-gradient(to right, #34d399, #38bdf8);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin: 0;
  line-height: 1.2;
}

.brand-subtitle {
  font-size: 0.75rem;
  color: #94a3b8;
  margin: 0;
}

.cd-header-center {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.tab-indicator {
  background: rgba(51, 65, 85, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 0.35rem 0.85rem;
  border-radius: 20px;
  font-size: 0.85rem;
  color: #38bdf8;
  display: flex;
  align-items: center;
  gap: 0.4rem;
  font-weight: 600;
}

.customer-pill {
  background: rgba(30, 41, 59, 0.8);
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 0.35rem 0.85rem;
  border-radius: 20px;
  font-size: 0.85rem;
  color: #cbd5e1;
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.customer-pill.is-vip {
  background: rgba(234, 179, 8, 0.15);
  border-color: rgba(234, 179, 8, 0.4);
  color: #fde047;
  font-weight: 600;
}

.cd-header-right {
  display: flex;
  align-items: center;
  gap: 1.25rem;
}

.live-clock {
  font-size: 0.9rem;
  font-weight: 600;
  color: #e2e8f0;
  background: rgba(30, 41, 59, 0.5);
  padding: 0.35rem 0.85rem;
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.05);
}

.status-badge {
  font-size: 0.75rem;
  display: flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.3rem 0.7rem;
  border-radius: 12px;
  background: rgba(16, 185, 129, 0.15);
  color: #34d399;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #34d399;
  box-shadow: 0 0 8px #34d399;
}

/* BODY LAYOUT */
.cd-body {
  flex: 1;
  display: flex;
  position: relative;
}

/* 1. IDLE MODE STYLING */
.idle-mode-view {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 3rem 2rem;
  background: radial-gradient(circle at center, #1e293b 0%, #0f172a 100%);
  text-align: center;
}

.welcome-badge {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  background: rgba(16, 185, 129, 0.15);
  border: 1px solid rgba(16, 185, 129, 0.3);
  color: #34d399;
  padding: 0.4rem 1rem;
  border-radius: 30px;
  font-size: 0.85rem;
  font-weight: 700;
  letter-spacing: 1px;
  margin-bottom: 1rem;
}

.welcome-heading {
  font-size: 3rem;
  font-weight: 900;
  background: linear-gradient(to right, #ffffff, #94a3b8);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin-bottom: 0.75rem;
}

.welcome-sub {
  font-size: 1.15rem;
  color: #94a3b8;
  max-width: 600px;
  margin-bottom: 2.5rem;
}

/* PROMO CAROUSEL */
.promo-carousel {
  width: 100%;
  max-width: 850px;
  height: 180px;
  position: relative;
  margin-bottom: 3rem;
}

.promo-card {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(30, 41, 59, 0.9), rgba(15, 23, 42, 0.95));
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 24px;
  padding: 2rem;
  display: flex;
  align-items: center;
  gap: 2rem;
  opacity: 0;
  transform: translateY(20px) scale(0.96);
  transition: all 0.6s cubic-bezier(0.16, 1, 0.3, 1);
  pointer-events: none;
}

.promo-card.active {
  opacity: 1;
  transform: translateY(0) scale(1);
  pointer-events: auto;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.4);
}

.promo-icon {
  width: 80px;
  height: 80px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.5rem;
  flex-shrink: 0;
}

.promo-content {
  text-align: left;
}

.promo-tag {
  font-size: 0.75rem;
  font-weight: 800;
  letter-spacing: 1px;
  color: #38bdf8;
  margin-bottom: 0.25rem;
  display: block;
}

.promo-content h3 {
  font-size: 1.5rem;
  font-weight: 800;
  color: #ffffff;
  margin-bottom: 0.35rem;
}

.promo-content p {
  font-size: 0.95rem;
  color: #94a3b8;
  margin: 0;
}

/* STORE FEATURES */
.store-features {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.5rem;
  width: 100%;
  max-width: 1000px;
}

.feature-item {
  background: rgba(30, 41, 59, 0.4);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 16px;
  padding: 1.25rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.75rem;
  font-size: 0.9rem;
  font-weight: 600;
  color: #cbd5e1;
  transition: transform 0.3s ease;
}

.feature-item i {
  font-size: 1.75rem;
  color: #34d399;
}

/* 2. SHOPPING MODE STYLING */
.shopping-mode-view {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 380px;
  height: calc(100vh - 70px);
  overflow: hidden;
}

.items-list-panel {
  display: flex;
  flex-direction: column;
  border-right: 1px solid rgba(255, 255, 255, 0.08);
  background: #0f172a;
}

.panel-header {
  padding: 1rem 1.5rem;
  background: rgba(30, 41, 59, 0.5);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.panel-title {
  font-size: 1.15rem;
  font-weight: 700;
  margin: 0;
  color: #f8fafc;
}

.item-count-chip {
  background: rgba(16, 185, 129, 0.15);
  color: #34d399;
  border: 1px solid rgba(16, 185, 129, 0.3);
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.85rem;
  font-weight: 700;
}

.items-table-wrapper {
  flex: 1;
  overflow-y: auto;
  padding: 0.5rem;
}

.cd-table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0 0.5rem;
}

.cd-table th {
  padding: 0.75rem 1rem;
  font-size: 0.8rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: #94a3b8;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.cd-table td {
  padding: 0.85rem 1rem;
  background: rgba(30, 41, 59, 0.6);
  vertical-align: middle;
}

.cd-table tr td:first-child {
  border-top-left-radius: 12px;
  border-bottom-left-radius: 12px;
}

.cd-table tr td:last-child {
  border-top-right-radius: 12px;
  border-bottom-right-radius: 12px;
}

.cd-table tr.latest-added td {
  background: rgba(16, 185, 129, 0.12);
  border: 1px solid rgba(16, 185, 129, 0.3);
  animation: pulseHighlight 1.5s ease-out;
}

@keyframes pulseHighlight {
  0% { background: rgba(16, 185, 129, 0.35); }
  100% { background: rgba(30, 41, 59, 0.6); }
}

.item-img {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 8px;
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.item-name {
  font-size: 0.95rem;
  font-weight: 700;
  color: #ffffff;
  margin-bottom: 0.25rem;
  line-height: 1.3;
}

.item-meta {
  display: flex;
  gap: 0.4rem;
  flex-wrap: wrap;
}

.meta-tag {
  font-size: 0.75rem;
  background: rgba(51, 65, 85, 0.8);
  color: #cbd5e1;
  padding: 0.15rem 0.45rem;
  border-radius: 4px;
}

.meta-tag.sku {
  background: rgba(15, 23, 42, 0.8);
  color: #94a3b8;
  font-family: monospace;
}

.price-current {
  font-size: 0.95rem;
  font-weight: 700;
  color: #34d399;
}

.price-original {
  font-size: 0.75rem;
  text-decoration: line-through;
  color: #64748b;
}

.qty-badge {
  font-size: 0.95rem;
  font-weight: 800;
  color: #38bdf8;
  background: rgba(56, 189, 248, 0.15);
  padding: 0.2rem 0.6rem;
  border-radius: 8px;
}

.item-total-price {
  font-size: 1.05rem;
  font-weight: 800;
  color: #ffffff;
}

/* RIGHT SUMMARY PANEL */
.summary-panel {
  background: #1e293b;
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
}

.summary-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.summary-title {
  font-size: 1.2rem;
  font-weight: 800;
  color: #f8fafc;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
}

.summary-rows {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.95rem;
  color: #94a3b8;
}

.summary-row .val {
  font-weight: 700;
  color: #f1f5f9;
}

.summary-divider {
  border: 0;
  border-top: 1px dashed rgba(255, 255, 255, 0.15);
  margin: 1.25rem 0;
}

.grand-total-row {
  margin-top: 0.5rem;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 0.25rem;
}

.grand-total-row .label {
  font-size: 0.85rem;
  font-weight: 800;
  letter-spacing: 1px;
  color: #34d399;
}

.grand-total-row .grand-price {
  font-size: 2.25rem;
  font-weight: 900;
  color: #ffffff;
  line-height: 1.1;
  text-shadow: 0 0 20px rgba(52, 211, 153, 0.3);
}

.cash-details-box {
  margin-top: 2rem;
  background: rgba(15, 23, 42, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 1.25rem;
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
}

.cash-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.9rem;
  color: #94a3b8;
}

.cash-method-badge {
  background: rgba(56, 189, 248, 0.15);
  color: #38bdf8;
  padding: 0.2rem 0.6rem;
  border-radius: 6px;
  font-weight: 700;
}

.cash-val {
  font-size: 1.1rem;
  font-weight: 800;
  color: #ffffff;
}

.change-row {
  background: rgba(16, 185, 129, 0.15);
  padding: 0.6rem 0.8rem;
  border-radius: 10px;
  margin-top: 0.25rem;
}

.change-row span {
  color: #34d399;
  font-weight: 700;
}

.change-val {
  font-size: 1.25rem;
  font-weight: 900;
  color: #34d399;
}

.vietqr-notice-box {
  margin-top: 2rem;
  background: rgba(6, 182, 212, 0.1);
  border: 1px solid rgba(6, 182, 212, 0.3);
  border-radius: 16px;
  padding: 1.25rem;
  display: flex;
  align-items: center;
  gap: 1rem;
}

/* 3. VIETQR OVERLAY */
.vietqr-overlay {
  position: absolute;
  inset: 0;
  background: rgba(15, 23, 42, 0.92);
  backdrop-filter: blur(16px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  z-index: 100;
}

.vietqr-card {
  width: 100%;
  max-width: 680px;
  background: #1e293b;
  border: 1px solid rgba(16, 185, 129, 0.4);
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.6);
  border-radius: 24px;
  padding: 2rem;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.vietqr-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  padding-bottom: 1rem;
}

.vietqr-title {
  font-size: 1.35rem;
  font-weight: 800;
  color: #ffffff;
  margin: 0;
}

.vietqr-subtitle {
  font-size: 0.85rem;
  color: #94a3b8;
  margin: 0;
}

.bank-pill {
  background: rgba(16, 185, 129, 0.2);
  color: #34d399;
  border: 1px solid rgba(16, 185, 129, 0.4);
  padding: 0.35rem 0.85rem;
  border-radius: 20px;
  font-weight: 800;
  font-size: 0.85rem;
}

.vietqr-content {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 2rem;
  align-items: center;
}

.qr-image-container {
  position: relative;
  background: #ffffff;
  padding: 0.75rem;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.qr-img {
  width: 100%;
  height: auto;
  border-radius: 8px;
}

.qr-scan-line {
  position: absolute;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(to right, transparent, #10b981, transparent);
  animation: scanLine 2s infinite linear;
}

@keyframes scanLine {
  0% { top: 0; }
  100% { top: 100%; }
}

.qr-amount-box {
  background: rgba(15, 23, 42, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.08);
  padding: 1rem;
  border-radius: 14px;
  margin-bottom: 1.25rem;
}

.qr-amount-box .label {
  font-size: 0.75rem;
  font-weight: 800;
  color: #94a3b8;
  letter-spacing: 1px;
}

.qr-amount-box .amount-val {
  font-size: 1.8rem;
  font-weight: 900;
  color: #34d399;
}

.qr-info-grid {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  font-size: 0.9rem;
}

.qr-info-item {
  display: flex;
  justify-content: space-between;
}

.info-label {
  color: #94a3b8;
}

.info-val {
  font-weight: 700;
  color: #ffffff;
}

.memo-val {
  color: #38bdf8;
  font-family: monospace;
}

/* 4. SUCCESS OVERLAY */
.success-overlay {
  position: absolute;
  inset: 0;
  background: rgba(15, 23, 42, 0.95);
  backdrop-filter: blur(20px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  z-index: 120;
}

.success-card {
  width: 100%;
  max-width: 520px;
  background: linear-gradient(135deg, rgba(30, 41, 59, 0.9), rgba(15, 23, 42, 0.98));
  border: 1px solid rgba(16, 185, 129, 0.5);
  border-radius: 28px;
  padding: 3rem 2rem;
  text-align: center;
  box-shadow: 0 25px 50px -12px rgba(16, 185, 129, 0.25);
  display: flex;
  flex-direction: column;
  align-items: center;
}

.success-icon-wrap {
  font-size: 4.5rem;
  color: #34d399;
  margin-bottom: 1rem;
  animation: bounceIn 0.8s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

@keyframes bounceIn {
  0% { transform: scale(0.3); opacity: 0; }
  50% { transform: scale(1.1); }
  100% { transform: scale(1); opacity: 1; }
}

.success-title {
  font-size: 1.8rem;
  font-weight: 900;
  color: #ffffff;
  margin-bottom: 0.5rem;
  letter-spacing: 0.5px;
}

.success-desc {
  font-size: 1rem;
  color: #94a3b8;
  margin-bottom: 1.5rem;
}

.success-details-box {
  width: 100%;
  background: rgba(15, 23, 42, 0.7);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 1.25rem;
  margin-bottom: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.succ-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.95rem;
  color: #cbd5e1;
}

.thank-you-msg {
  font-size: 1.05rem;
  font-weight: 700;
  color: #f1f5f9;
  margin-bottom: 1.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.auto-close-bar {
  font-size: 0.8rem;
  color: #64748b;
  background: rgba(255, 255, 255, 0.05);
  padding: 0.4rem 1rem;
  border-radius: 20px;
}
</style>
