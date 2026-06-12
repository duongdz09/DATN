<template>
  <div class="checkout-page-container">
    <!-- Sandbox Warning Alert Banner -->
    <div class="sandbox-warning-alert-banner">
      ⚠️ SYSTEM NOTICE: Sandbox / Testing Simulation Mode Active (Chế độ Thử nghiệm Giả lập)
    </div>

    <!-- Steps Stepper Indicator -->
    <div class="checkout-stepper-gofit">
      <div :class="['step-node', { active: currentStep >= 1, completed: currentStep > 1 }]">
        <span class="step-num">1</span>
        <span class="step-label">Vận Chuyển</span>
      </div>
      <div class="step-line" :class="{ completed: currentStep > 1 }"></div>
      <div :class="['step-node', { active: currentStep >= 2, completed: currentStep > 2 }]">
        <span class="step-num">2</span>
        <span class="step-label">Thanh Toán</span>
      </div>
      <div class="step-line" :class="{ completed: currentStep > 2 }"></div>
      <div :class="['step-node', { active: currentStep >= 3 }]">
        <span class="step-num">3</span>
        <span class="step-label">Hoàn Tất</span>
      </div>
    </div>

    <!-- Main Grid -->
    <div class="checkout-grid">
      
      <!-- STEP 1: Shipping and Delivery details -->
      <div v-if="currentStep === 1" class="checkout-main-content">
        <form @submit.prevent="goToPaymentStep" class="checkout-form-panel">
          <h3 class="section-title">📦 Thông Tin Giao Nhận Hàng</h3>
          
          <div class="form-row-two">
            <div class="form-group">
              <label class="form-label">Họ tên người nhận *</label>
              <input type="text" v-model="form.name" required class="form-input" placeholder="Nguyễn Văn A">
            </div>
            <div class="form-group">
              <label class="form-label">Số điện thoại *</label>
              <input type="tel" v-model="form.phone" required class="form-input" placeholder="0901234567">
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">Địa chỉ nhận hàng chi tiết *</label>
            <input type="text" v-model="form.address" required class="form-input" placeholder="Số nhà, Tên đường, Phường/Xã, Quận/Huyện, Tỉnh/Thành phố">
          </div>

          <div class="form-group">
            <label class="form-label">Ghi chú đơn hàng (Tùy chọn)</label>
            <textarea v-model="form.note" class="form-textarea" placeholder="Ví dụ: Giao giờ hành chính, gọi trước khi giao..."></textarea>
          </div>

          <h3 class="section-title options-margin">🚚 Lựa Chọn Đơn Vị Vận Chuyển</h3>
          <div class="carriers-list">
            <!-- GHTK Carrier -->
            <label class="carrier-card" :class="{ active: form.shippingCarrier === 'GHTK' }">
              <input 
                type="radio" 
                v-model="form.shippingCarrier" 
                value="GHTK" 
                @change="updateShippingFee(30000)" 
                class="radio-input"
              />
              <div class="carrier-info">
                <span class="carrier-name">Giao Hàng Tiết Kiệm (GHTK)</span>
                <span class="carrier-time">Thời gian nhận hàng ước tính: 2 - 3 ngày làm việc</span>
              </div>
              <span class="carrier-price">{{ formatPrice(30000) }}</span>
            </label>

            <!-- GHN Carrier -->
            <label class="carrier-card" :class="{ active: form.shippingCarrier === 'GHN' }">
              <input 
                type="radio" 
                v-model="form.shippingCarrier" 
                value="GHN" 
                @change="updateShippingFee(45000)" 
                class="radio-input"
              />
              <div class="carrier-info">
                <span class="carrier-name">Giao Hàng Nhanh (GHN)</span>
                <span class="carrier-time">Thời gian nhận hàng ước tính: 1 - 2 ngày làm việc</span>
              </div>
              <span class="carrier-price">{{ formatPrice(45000) }}</span>
            </label>
          </div>

          <div class="button-footer">
            <router-link to="/cart" class="btn-back-link">Quay lại giỏ hàng</router-link>
            <button type="submit" class="btn-next-step">TIẾP TỤC THANH TOÁN →</button>
          </div>
        </form>
      </div>

      <!-- STEP 2: Simulated Payment Gateway Sandbox -->
      <div v-if="currentStep === 2" class="checkout-main-content">
        <div class="checkout-form-panel">
          <h3 class="section-title">💳 Phương Thức Thanh Toán Giả Lập</h3>
          
          <div class="payment-methods-selector">
            <label class="pay-method-option" :class="{ active: form.paymentMethod === 'COD' }">
              <input type="radio" v-model="form.paymentMethod" value="COD" class="radio-input" />
              <span class="pay-icon">💵</span>
              <div class="pay-details">
                <span class="pay-title">Thanh toán khi nhận hàng (COD)</span>
                <span class="pay-desc">Bạn sẽ trả tiền mặt trực tiếp cho nhân viên giao hàng khi nhận được giày.</span>
              </div>
            </label>

            <label class="pay-method-option" :class="{ active: form.paymentMethod === 'VNPAY' }">
              <input type="radio" v-model="form.paymentMethod" value="VNPAY" class="radio-input" />
              <span class="pay-icon">💳</span>
              <div class="pay-details">
                <span class="pay-title">Ví điện tử / Cổng thanh toán VNPAY (Sandbox)</span>
                <span class="pay-desc">Cổng thanh toán điện tử mô phỏng Sandbox, hỗ trợ quét mã QR hoặc nhập thẻ ATM nội địa.</span>
              </div>
            </label>
          </div>

          <!-- Payment Sandbox Details -->
          <div class="payment-sandbox-details">
            <!-- COD Details -->
            <div v-if="form.paymentMethod === 'COD'" class="sandbox-cod-box">
              <p>📦 <strong>Nhận hàng thanh toán trực tiếp (COD):</strong></p>
              <p class="cod-note">Bạn sẽ thanh toán tổng cộng <strong class="text-blue">{{ formatPrice(cartStore.totalPrice + form.shippingFee) }}</strong> bằng tiền mặt cho nhân viên giao hàng khi nhận được giày.</p>
            </div>

            <!-- VNPAY Sandbox Simulator Details -->
            <div v-if="form.paymentMethod === 'VNPAY'" class="sandbox-vnpay-box">
              <!-- VNPAY Header -->
              <div class="vnpay-header">
                <div class="vnpay-logo-bar">
                  <span class="vnpay-logo-red">VN</span><span class="vnpay-logo-blue">PAY</span>
                  <span class="vnpay-badge">SANDBOX SIMULATOR</span>
                </div>
                <div class="vnpay-order-total-bar">
                  Số tiền thanh toán: <strong class="vnpay-amount">{{ formatPrice(cartStore.totalPrice + form.shippingFee) }}</strong>
                </div>
                <div class="qr-timer">Hiệu lực: <span class="timer-red">{{ formattedTime }}</span></div>
              </div>
              
              <!-- VNPAY Content Grid -->
              <div class="vnpay-body-grid">
                <!-- Column 1: QR Payment -->
                <div class="vnpay-qr-column">
                  <h4 class="vnpay-column-title">Cách 1: Quét mã QR thanh toán</h4>
                  
                  <div class="qr-code-graphic">
                    <div class="qr-logo-overlay">VNPAY</div>
                    <div class="qr-dots-matrix"></div>
                  </div>
                  
                  <div class="qr-details-text">
                    <p class="vnpay-instruction">Mở ứng dụng Mobile Banking quét mã QR để thanh toán an toàn.</p>
                    <div class="transfer-info-field">
                      <span>Mã GD:</span>
                      <strong>VNP_{{ tempOrderCode }}</strong>
                    </div>
                  </div>
                </div>

                <!-- Column 2: ATM Bank Payment -->
                <div class="vnpay-card-column">
                  <h4 class="vnpay-column-title">Cách 2: Thẻ ATM và tài khoản nội địa</h4>
                  
                  <!-- Bank logo grid selection -->
                  <div class="vnpay-bank-logos-grid">
                    <div 
                      v-for="bank in ['NCB', 'VIETCOMBANK', 'TECHCOMBANK', 'BIDV', 'AGRIBANK']" 
                      :key="bank"
                      :class="['bank-logo-card', { active: vnpaySelectedBank === bank }]"
                      @click="vnpaySelectedBank = bank"
                    >
                      {{ bank }}
                    </div>
                  </div>

                  <!-- ATM Card details form -->
                  <div class="vnpay-atm-form">
                    <div class="form-group">
                      <label class="form-label-card">Số thẻ ATM (NCB Test: 9704198526131432198)</label>
                      <input 
                        type="text" 
                        v-model="vnpayCard.number" 
                        class="form-input" 
                        placeholder="9704 19xx xxxx xxxx" 
                        maxlength="19"
                      />
                    </div>
                    <div class="form-row-two">
                      <div class="form-group">
                        <label class="form-label-card">Tên chủ thẻ (Viết hoa không dấu)</label>
                        <input 
                          type="text" 
                          v-model="vnpayCard.holder" 
                          class="form-input" 
                          placeholder="NGUYEN VAN A" 
                        />
                      </div>
                      <div class="form-group">
                        <label class="form-label-card">Ngày phát hành (Tháng/Năm)</label>
                        <input 
                          type="text" 
                          v-model="vnpayCard.expiry" 
                          class="form-input" 
                          placeholder="MM/YY" 
                          maxlength="5"
                        />
                      </div>
                    </div>
                    
                    <button 
                      type="button" 
                      @click="autoFillVnpayTestCard" 
                      class="btn-vnpay-autofill"
                    >
                      ⚡ Tự động điền thẻ test VNPAY
                    </button>
                  </div>
                </div>
              </div>
              
              <!-- Expired Overlay -->
              <div v-if="countdownSeconds === 0" class="qr-expired-overlay">
                <p>⚠️ Phiên thanh toán VNPAY đã hết hạn!</p>
                <button @click="resetTimer" class="btn-refresh-qr">Khởi Tạo Lại Phiên</button>
              </div>
            </div>
          </div>

          <div v-if="submitError" class="payment-error-alert">
            ❌ {{ submitError }}
          </div>

          <div class="button-footer">
            <button type="button" @click="currentStep = 1" class="btn-back-link" :disabled="submitting">Quay lại bước 1</button>
            <button 
              type="button" 
              @click="submitOrder" 
              class="btn-checkout-action-gofit"
              :disabled="submitting || (form.paymentMethod === 'VNPAY' && countdownSeconds === 0)"
            >
              <span v-if="submitting">Đang xử lý đơn hàng...</span>
              <span v-else>XÁC NHẬN ĐẶT HÀNG & THANH TOÁN ({{ formatPrice(cartStore.totalPrice + form.shippingFee) }})</span>
            </button>
          </div>
        </div>
      </div>

      <!-- STEP 3: Order tracking timeline stepper progress -->
      <div v-if="currentStep === 3" class="checkout-main-content col-full-width">
        <div class="checkout-form-panel tracking-success-panel">
          <div class="success-header">
            <span class="success-badge-icon">🎉</span>
            <h2>ĐẶT HÀNG THÀNH CÔNG!</h2>
            <p class="success-desc">Cảm ơn bạn đã lựa chọn mua sắm giày thể thao tại **GOFIT**.</p>
          </div>

          <div class="order-details-card">
            <h4>Thông tin đơn hàng của bạn</h4>
            <div class="details-grid-gofit">
              <div class="details-col">
                <p>Mã đơn hàng: <strong class="text-blue">{{ createdOrder?.maHoaDon || tempOrderCode }}</strong></p>
                <p>Người nhận: <strong>{{ form.name }}</strong></p>
                <p>Số điện thoại: <strong>{{ form.phone }}</strong></p>
              </div>
              <div class="details-col">
                <p>Địa chỉ giao hàng: <strong>{{ form.address }}</strong></p>
                <p>Vận chuyển: <strong>{{ form.shippingCarrier === 'GHTK' ? 'Giao Hàng Tiết Kiệm' : 'Giao Hàng Nhanh' }}</strong></p>
                <p>Hình thức: <strong>{{ getPaymentMethodName(form.paymentMethod) }}</strong></p>
              </div>
            </div>
            <div class="order-total-bar">
              <span>Tổng số tiền đã thanh toán/COD:</span>
              <strong class="total-pay-text">{{ formatPrice(cartStore.totalPrice + form.shippingFee) }}</strong>
            </div>
          </div>

          <!-- Live Order Tracking Progress Timeline Stepper -->
          <div class="tracking-timeline-stepper">
            <h3 class="stepper-title">🚚 Theo Dõi Tiến Trình Vận Chuyển</h3>
            
            <div class="stepper-timeline">
              <!-- Stage 0: Created -->
              <div class="timeline-node" :class="{ completed: orderTrackingStatus >= 0, active: orderTrackingStatus === 0 }">
                <div class="node-icon">📝</div>
                <div class="node-details">
                  <span class="node-title">Đơn hàng đã đặt</span>
                  <span class="node-time">Đơn hàng đã được ghi nhận trên hệ thống.</span>
                </div>
              </div>
              
              <!-- Stage 1: Confirmed -->
              <div class="timeline-node" :class="{ completed: orderTrackingStatus >= 1, active: orderTrackingStatus === 1 }">
                <div class="node-icon">✔️</div>
                <div class="node-details">
                  <span class="node-title">Đã xác nhận đơn</span>
                  <span class="node-time" v-if="orderTrackingStatus >= 1">Nhân viên kho đã kiểm tra tồn kho và đóng gói.</span>
                  <span class="node-time" v-else>Đang chờ xác nhận...</span>
                </div>
              </div>

              <!-- Stage 2: Shipped -->
              <div class="timeline-node" :class="{ completed: orderTrackingStatus >= 2, active: orderTrackingStatus === 2 }">
                <div class="node-icon">🚚</div>
                <div class="node-details">
                  <span class="node-title">Đang giao hàng ({{ form.shippingCarrier }})</span>
                  <span class="node-time" v-if="orderTrackingStatus >= 2">Đơn hàng đã bàn giao cho bưu tá {{ form.shippingCarrier }}. Mã vận đơn: GOFIT-VN-8824.</span>
                  <span class="node-time" v-else>Đang chờ bàn giao vận chuyển...</span>
                </div>
              </div>

              <!-- Stage 3: Completed -->
              <div class="timeline-node" :class="{ completed: orderTrackingStatus >= 3, active: orderTrackingStatus === 3 }">
                <div class="node-icon">🤝</div>
                <div class="node-details">
                  <span class="node-title">Giao thành công</span>
                  <span class="node-time" v-if="orderTrackingStatus >= 3">Người mua đã ký nhận và thanh toán thành công.</span>
                  <span class="node-time" v-else>Đang vận chuyển đến bạn...</span>
                </div>
              </div>
            </div>

            <!-- Demo Interactive timeline controls -->
            <div class="simulation-controls-box">
              <span class="sim-badge">DEMO SIMULATOR</span>
              <p>Mô phỏng vận chuyển: Nhấn nút bên dưới để cập nhật nhanh trạng thái vận đơn cho đơn hàng thực tế này.</p>
              <button 
                @click="advanceTrackingStatus" 
                class="btn-advance-status" 
                :disabled="orderTrackingStatus === 3"
              >
                {{ orderTrackingStatus === 3 ? 'Đơn Hàng Đã Giao Thành Công' : 'CẬP NHẬT TIẾN ĐỘ TIẾP THEO (TEST) →' }}
              </button>
            </div>
          </div>

          <div class="action-success-footer">
            <router-link to="/products" class="btn-shop-now-gofit">MUA SẮM TIẾP TỤC</router-link>
            <router-link to="/" class="btn-back-home-gofit">QUAY LẠI TRANG CHỦ</router-link>
          </div>
        </div>
      </div>

      <!-- Right Column: Order Summary (For steps 1 & 2) -->
      <div v-if="currentStep < 3" class="order-summary-panel">
        <h3 class="summary-title">Tóm tắt giỏ hàng</h3>
        
        <div class="items-list-summary">
          <div v-for="item in cartStore.items" :key="item.variantId || item.id" class="summary-item">
            <div class="sum-item-img-wrapper">
              <img :src="getItemImage(item)" alt="Giày" class="sum-item-img" @error="handleImageError" />
            </div>
            <div class="sum-item-desc">
              <span class="sum-item-name">{{ item.tenSanPham }}</span>
              <span class="sum-item-sku">SKU: {{ item.maSku }}</span>
            </div>
            <div class="sum-item-values">
              <span class="sum-qty">x {{ item.quantity }}</span>
              <span class="sum-price">{{ formatPrice(item.giaBan * item.quantity) }}</span>
            </div>
          </div>
        </div>
        
        <div class="summary-details-rows">
          <div class="summary-row">
            <span>Tạm tính tiền hàng:</span>
            <strong>{{ formatPrice(cartStore.totalPrice) }}</strong>
          </div>
          
          <div class="summary-row">
            <span>Phí vận chuyển ({{ form.shippingCarrier }}):</span>
            <strong v-if="form.shippingFee > 0" class="text-blue">+ {{ formatPrice(form.shippingFee) }}</strong>
            <span v-else class="text-muted">Chọn đơn vị vận chuyển</span>
          </div>

          <div class="summary-total-row">
            <span>TỔNG THANH TOÁN:</span>
            <span class="total-val">{{ formatPrice(cartStore.totalPrice + form.shippingFee) }}</span>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { useCartStore } from '../stores/cart';
import api from '../utils/api';

const router = useRouter();
const cartStore = useCartStore();

const currentStep = ref(1);
const tempOrderCode = ref(`GF-2026-${Math.floor(100000 + Math.random() * 900000)}`);
const createdOrder = ref(null);
const submitting = ref(false);
const submitError = ref('');

const form = ref({
  name: '',
  phone: '',
  address: '',
  note: '',
  shippingCarrier: 'GHTK',
  shippingFee: 30000,
  paymentMethod: 'COD'
});

const vnpaySelectedBank = ref('NCB');
const vnpayCard = ref({
  number: '',
  expiry: '',
  holder: ''
});

// Timer states for VNPAY
const countdownSeconds = ref(300);
let timerInterval = null;

// Tracking simulation status
const orderTrackingStatus = ref(0);
let trackingInterval = null;

function formatPrice(value) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
}

function updateShippingFee(fee) {
  form.value.shippingFee = fee;
}

function goToPaymentStep() {
  if (cartStore.items.length === 0) {
    alert('Giỏ hàng của bạn đang trống. Vui lòng thêm sản phẩm trước khi thanh toán.');
    router.push('/products');
    return;
  }
  currentStep.value = 2;
}

function autoFillVnpayTestCard() {
  vnpayCard.value.number = '9704198526131432198';
  vnpayCard.value.holder = 'NGUYEN VAN A';
  vnpayCard.value.expiry = '07/15';
  vnpaySelectedBank.value = 'NCB';
}

function startTimer() {
  stopTimer();
  countdownSeconds.value = 300;
  timerInterval = setInterval(() => {
    if (countdownSeconds.value > 0) {
      countdownSeconds.value--;
    } else {
      stopTimer();
    }
  }, 1000);
}

function stopTimer() {
  if (timerInterval) {
    clearInterval(timerInterval);
    timerInterval = null;
  }
}

function resetTimer() {
  startTimer();
}

const formattedTime = computed(() => {
  const mins = Math.floor(countdownSeconds.value / 60);
  const secs = countdownSeconds.value % 60;
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
});

watch([currentStep, () => form.value.paymentMethod], ([step, method]) => {
  if (step === 2 && method === 'VNPAY') {
    startTimer();
  } else {
    stopTimer();
  }
});

function getPaymentMethodName(method) {
  switch (method) {
    case 'COD': return 'Thanh toán tiền mặt khi giao hàng (COD)';
    case 'VNPAY': return 'Ví điện tử / Cổng thanh toán VNPAY (Sandbox)';
    default: return method;
  }
}

async function submitOrder() {
  if (cartStore.items.length === 0) {
    submitError.value = 'Giỏ hàng trống!';
    return;
  }

  submitting.value = true;
  submitError.value = '';

  try {
    const isVnpay = form.value.paymentMethod === 'VNPAY';
    let vnpayInfo = '';
    if (isVnpay) {
      vnpayInfo = ` | VNPAY Bank: ${vnpaySelectedBank.value}`;
      if (vnpayCard.value.number) {
        vnpayInfo += ` (Card: ...${vnpayCard.value.number.slice(-4)})`;
      } else {
        vnpayInfo += ' (QR Code Scan)';
      }
    }

    const payload = {
      customerName: form.value.name,
      customerPhone: form.value.phone,
      deliveryAddress: `${form.value.address} (Vận chuyển: ${form.value.shippingCarrier} - Phí: ${form.value.shippingFee}đ)`,
      paymentMethod: getPaymentMethodName(form.value.paymentMethod) + vnpayInfo,
      note: form.value.note || 'Không có ghi chú',
      status: 0, // Chờ xác nhận
      orderDetails: cartStore.items.map(item => ({
        productVariantId: item.variantId || item.id,
        quantity: item.quantity
      }))
    };

    const response = await api.post('/admin/orders', payload);
    const data = response.value ? response.value : (response.data ? response.data : null);
    
    createdOrder.value = data;
    cartStore.clearCart();
    
    // Switch to step 3 and start tracking progress timeline
    currentStep.value = 3;
    startTrackingSimulation();
  } catch (error) {
    console.error('Lỗi đặt hàng:', error);
    const errorMsg = error.response?.data?.message || error.message || 'Có lỗi xảy ra khi tạo đơn hàng. Vui lòng kiểm tra lại số lượng tồn kho.';
    submitError.value = errorMsg;
    alert(`❌ Đặt hàng thất bại: ${errorMsg}`);
  } finally {
    submitting.value = false;
  }
}

function advanceTrackingStatus() {
  if (orderTrackingStatus.value < 3) {
    orderTrackingStatus.value++;
  }
}

function startTrackingSimulation() {
  orderTrackingStatus.value = 0;
  if (trackingInterval) clearInterval(trackingInterval);
  
  trackingInterval = setInterval(() => {
    if (orderTrackingStatus.value < 3) {
      orderTrackingStatus.value++;
    } else {
      clearInterval(trackingInterval);
    }
  }, 12000); // 12 seconds per step
}

onUnmounted(() => {
  stopTimer();
  if (trackingInterval) clearInterval(trackingInterval);
});

function getItemImage(item) {
  if (item && item.anhChinh) {
    return item.anhChinh;
  }
  const name = item ? item.tenSanPham : '';
  if (!name) return '/gofit_default_shoe.png';
  const nameLower = name.toLowerCase();
  if (nameLower.includes('nike')) {
    return '/nike_airmax.png';
  } else if (nameLower.includes('adidas')) {
    return '/adidas_ub.png';
  } else if (nameLower.includes('biti')) {
    return '/bitis_hunter.png';
  }
  return '/gofit_default_shoe.png';
}

function handleImageError(e) {
  e.target.src = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><path d="M15 65 L45 65 L75 55 L85 35 L75 25 L55 35 L40 50 Z" fill="%230082C3" stroke="white" stroke-width="1.5"/><circle cx="45" cy="65" r="5" fill="%23002D62"/><circle cx="75" cy="55" r="5" fill="%23002D62"/></svg>';
}
</script>

<style scoped>
.checkout-page-container {
  padding: 1.5rem 0;
}

.sandbox-warning-alert-banner {
  background-color: #fef3c7; /* Soft amber */
  border: 1px solid #fcd34d;
  color: #d97706; /* Dark amber text */
  padding: 0.85rem 1rem;
  border-radius: var(--border-radius-sm);
  font-size: 0.88rem;
  font-weight: 700;
  text-align: center;
  margin-bottom: 1.5rem;
  letter-spacing: 0.5px;
}

/* Stepper Indicator */
.checkout-stepper-gofit {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 3rem;
  max-width: 600px;
  margin-left: auto;
  margin-right: auto;
}

.step-node {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  z-index: 2;
}

.step-num {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background-color: var(--bg-tertiary);
  color: var(--text-secondary);
  border: 1px solid var(--glass-border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 1rem;
  transition: all 0.3s ease;
}

.step-label {
  font-size: 0.8rem;
  font-weight: 700;
  color: var(--text-secondary);
  margin-top: 0.5rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  position: absolute;
  top: 40px;
  white-space: nowrap;
}

.step-line {
  flex-grow: 1;
  height: 3px;
  background-color: var(--bg-tertiary);
  margin: -20px 10px 0 10px;
  position: relative;
  z-index: 1;
  transition: all 0.3s ease;
}

/* Stepper States */
.step-node.active .step-num {
  background-color: #ffffff;
  color: var(--accent-color);
  border-color: var(--accent-color);
  box-shadow: 0 0 0 4px rgba(0, 130, 195, 0.15);
}

.step-node.active .step-label {
  color: var(--accent-color);
}

.step-node.completed .step-num {
  background-color: var(--accent-color);
  color: #ffffff;
  border-color: var(--accent-color);
}

.step-line.completed {
  background-color: var(--accent-color);
}

/* Layout Grid */
.checkout-grid {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 2.5rem;
  align-items: flex-start;
  margin-top: 2rem;
}

.checkout-main-content {
  flex-grow: 1;
}

.checkout-main-content.col-full-width {
  grid-column: span 2;
}

.checkout-form-panel {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  padding: 2.25rem;
  border-radius: var(--border-radius-md);
  box-shadow: var(--glass-shadow);
}

.section-title {
  font-size: 1.1rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 1.5rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  border-bottom: 1px solid var(--glass-border);
  padding-bottom: 0.6rem;
}

.options-margin {
  margin-top: 2.5rem;
}

/* Form inputs */
.form-row-two {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.25rem;
}

.form-group {
  margin-bottom: 1.25rem;
}

.form-label {
  display: block;
  font-size: 0.85rem;
  font-weight: 700;
  color: #002d62;
  margin-bottom: 0.5rem;
}

.form-input {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-sm);
  background-color: var(--bg-secondary);
  color: var(--text-primary);
  font-size: 0.9rem;
  outline: none;
  transition: border-color 0.2s ease;
}

.form-input:focus {
  border-color: var(--accent-color);
  background-color: #ffffff;
}

.form-textarea {
  width: 100%;
  height: 80px;
  padding: 0.75rem;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-sm);
  background-color: var(--bg-secondary);
  color: var(--text-primary);
  font-size: 0.9rem;
  outline: none;
  resize: vertical;
  font-family: inherit;
  transition: border-color 0.2s ease;
}

.form-textarea:focus {
  border-color: var(--accent-color);
  background-color: #ffffff;
}

/* Shipping carrier cards */
.carriers-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.carrier-card {
  display: flex;
  align-items: center;
  border: 1px solid var(--glass-border);
  padding: 1.25rem;
  border-radius: var(--border-radius-sm);
  cursor: pointer;
  transition: all 0.2s ease;
  background-color: #ffffff;
}

.carrier-card:hover {
  border-color: var(--accent-color);
}

.carrier-card.active {
  border-color: var(--accent-color);
  background-color: rgba(0, 130, 195, 0.03);
}

.radio-input {
  accent-color: var(--accent-color);
  width: 18px;
  height: 18px;
  margin-right: 1.25rem;
  cursor: pointer;
}

.carrier-info {
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.carrier-name {
  font-size: 0.9rem;
  font-weight: 800;
  color: #002d62;
}

.carrier-time {
  font-size: 0.78rem;
  color: var(--text-secondary);
}

.carrier-price {
  font-weight: 800;
  color: #002d62;
  font-size: 0.95rem;
}

/* Payment Methods Selector */
.payment-methods-selector {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 2rem;
}

.pay-method-option {
  display: flex;
  align-items: center;
  border: 1px solid var(--glass-border);
  padding: 1.25rem;
  border-radius: var(--border-radius-sm);
  cursor: pointer;
  background-color: #ffffff;
  transition: all 0.2s ease;
}

.pay-method-option:hover {
  border-color: var(--accent-color);
}

.pay-method-option.active {
  border-color: var(--accent-color);
  background-color: rgba(0, 130, 195, 0.03);
}

.pay-icon {
  font-size: 1.75rem;
  margin-right: 1.25rem;
}

.pay-details {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.pay-title {
  font-size: 0.9rem;
  font-weight: 800;
  color: #002d62;
}

.pay-desc {
  font-size: 0.78rem;
  color: var(--text-secondary);
}

/* Payment Sandbox Details Boxes */
.payment-sandbox-details {
  border: 1px dashed var(--accent-color);
  background-color: var(--bg-secondary);
  border-radius: var(--border-radius-sm);
  padding: 1.5rem;
  margin-bottom: 2rem;
  position: relative;
}

.sandbox-cod-box p {
  font-size: 0.85rem;
  color: var(--text-secondary);
  line-height: 1.5;
  margin: 0;
}

.cod-note {
  margin-top: 0.5rem !important;
}

/* VNPAY Sandbox Simulator Styling */
.sandbox-vnpay-box {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  color: #002d62;
}

.vnpay-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid var(--glass-border);
  padding-bottom: 0.75rem;
  flex-wrap: wrap;
  gap: 0.75rem;
}

.vnpay-logo-bar {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.vnpay-logo-red {
  color: #e02020;
  font-size: 1.5rem;
  font-weight: 900;
  font-style: italic;
}

.vnpay-logo-blue {
  color: #005baa;
  font-size: 1.5rem;
  font-weight: 900;
  font-style: italic;
}

.vnpay-badge {
  background-color: #e02020;
  color: #ffffff;
  font-size: 0.65rem;
  font-weight: 800;
  padding: 0.15rem 0.4rem;
  border-radius: 3px;
  letter-spacing: 0.5px;
}

.vnpay-order-total-bar {
  font-size: 0.9rem;
  color: var(--text-secondary);
}

.vnpay-amount {
  color: #005baa;
  font-size: 1.1rem;
  font-weight: 800;
}

.qr-timer {
  font-size: 0.8rem;
  color: var(--text-secondary);
  font-weight: 700;
}

.timer-red {
  color: #ef4444;
  font-family: monospace;
  font-size: 0.95rem;
}

.vnpay-body-grid {
  display: grid;
  grid-template-columns: 1.1fr 1.9fr;
  gap: 2rem;
}

.vnpay-qr-column {
  border-right: 1px solid var(--glass-border);
  padding-right: 1.5rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.vnpay-column-title {
  font-size: 0.85rem;
  font-weight: 800;
  margin-bottom: 1rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: #002d62;
  align-self: flex-start;
}

.qr-code-graphic {
  width: 140px;
  height: 140px;
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  box-shadow: 0 4px 10px rgba(0,0,0,0.05);
  margin-bottom: 1rem;
}

.qr-logo-overlay {
  background-color: #005baa;
  color: #ffffff;
  font-size: 0.6rem;
  font-weight: 800;
  padding: 0.2rem 0.4rem;
  border-radius: 3px;
  position: absolute;
  z-index: 3;
}

.qr-dots-matrix {
  width: 80%;
  height: 80%;
  background-image: radial-gradient(#111 20%, transparent 20%),
                    radial-gradient(#111 20%, transparent 20%);
  background-size: 8px 8px;
  background-position: 0 0, 4px 4px;
  opacity: 0.85;
}

.qr-details-text {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  width: 100%;
}

.vnpay-instruction {
  font-size: 0.78rem;
  color: var(--text-secondary);
  line-height: 1.4;
  margin-bottom: 0.5rem;
}

.transfer-info-field {
  display: flex;
  justify-content: space-between;
  font-size: 0.82rem;
  border-bottom: 1px solid rgba(0,0,0,0.03);
  padding-bottom: 0.25rem;
}

.transfer-info-field strong {
  font-size: 0.88rem;
  color: #002d62;
}

/* ATM Card column */
.vnpay-card-column {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.vnpay-bank-logos-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 0.5rem;
}

.bank-logo-card {
  border: 1px solid var(--glass-border);
  border-radius: 4px;
  padding: 0.4rem;
  font-size: 0.65rem;
  font-weight: 800;
  text-align: center;
  cursor: pointer;
  background-color: #ffffff;
  transition: all 0.2s ease;
  user-select: none;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.bank-logo-card:hover {
  border-color: #005baa;
  color: #005baa;
}

.bank-logo-card.active {
  border-color: #005baa;
  background-color: rgba(0, 91, 170, 0.05);
  color: #005baa;
  box-shadow: 0 0 0 2px rgba(0, 91, 170, 0.15);
}

.vnpay-atm-form {
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  padding: 1rem;
  border-radius: 6px;
}

.form-label-card {
  display: block;
  font-size: 0.75rem;
  font-weight: 700;
  color: var(--text-secondary);
  margin-bottom: 0.35rem;
}

.btn-vnpay-autofill {
  background-color: #f3f4f6;
  border: 1px dashed #005baa;
  color: #005baa;
  font-size: 0.75rem;
  font-weight: 800;
  padding: 0.4rem;
  border-radius: 4px;
  cursor: pointer;
  width: 100%;
  text-align: center;
  transition: all 0.2s ease;
}

.btn-vnpay-autofill:hover {
  background-color: rgba(0, 91, 170, 0.05);
}

/* Expired screen */
.qr-expired-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(255, 255, 255, 0.95);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  z-index: 5;
  text-align: center;
  border-radius: var(--border-radius-sm);
}

.qr-expired-overlay p {
  color: #ef4444;
  font-weight: 800;
  margin-bottom: 1rem;
}

.btn-refresh-qr {
  background-color: #005baa;
  color: #ffffff;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  font-weight: 700;
  cursor: pointer;
}

.btn-refresh-qr:hover {
  background-color: #004682;
}

@media (max-width: 768px) {
  .vnpay-body-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }
  .vnpay-qr-column {
    border-right: none;
    border-bottom: 1px solid var(--glass-border);
    padding-right: 0;
    padding-bottom: 1.5rem;
  }
}

/* Error alert */
.payment-error-alert {
  background-color: rgba(239, 68, 68, 0.08);
  border: 1px solid rgba(239, 68, 68, 0.2);
  color: #ef4444;
  font-size: 0.85rem;
  font-weight: 700;
  padding: 0.75rem 1rem;
  border-radius: 4px;
  margin-bottom: 1.5rem;
}

/* Footer of panels */
.button-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 2rem;
  border-top: 1px solid var(--glass-border);
  padding-top: 1.5rem;
}

.btn-back-link {
  color: var(--text-secondary);
  font-weight: 700;
  font-size: 0.88rem;
  background: none;
  border: none;
  cursor: pointer;
}

.btn-back-link:hover:not(:disabled) {
  color: var(--accent-color);
}

.btn-next-step {
  background-color: var(--accent-color);
  color: #ffffff;
  border: none;
  padding: 0.85rem 1.75rem;
  border-radius: var(--border-radius-sm);
  font-weight: 800;
  cursor: pointer;
}

.btn-next-step:hover {
  background-color: var(--accent-hover);
}

/* STEP 3 success page */
.tracking-success-panel {
  text-align: center;
}

.success-header {
  margin-bottom: 2rem;
}

.success-badge-icon {
  font-size: 3.5rem;
  display: block;
  margin-bottom: 1rem;
}

.success-header h2 {
  font-size: 1.75rem;
  font-weight: 900;
  color: var(--color-success);
  margin-bottom: 0.5rem;
}

.success-desc {
  color: var(--text-secondary);
  font-size: 0.95rem;
}

.order-details-card {
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-md);
  padding: 1.5rem;
  max-width: 700px;
  margin: 0 auto 2.5rem auto;
  text-align: left;
}

.order-details-card h4 {
  font-size: 0.95rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 0.85rem;
  border-bottom: 1px solid var(--glass-border);
  padding-bottom: 0.4rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.details-grid-gofit {
  display: grid;
  grid-template-columns: 1fr 1.2fr;
  gap: 1.5rem;
}

.details-col p {
  font-size: 0.82rem;
  color: var(--text-secondary);
  margin-bottom: 0.4rem;
}

.details-col p strong {
  color: #002d62;
}

.order-total-bar {
  margin-top: 1rem;
  border-top: 1px dashed var(--glass-border);
  padding-top: 0.85rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.88rem;
  font-weight: 700;
  color: #002d62;
}

.total-pay-text {
  font-size: 1.2rem;
  color: var(--accent-color);
  font-weight: 900;
}

/* TIMELINE STEPPER */
.tracking-timeline-stepper {
  max-width: 600px;
  margin: 0 auto 3rem auto;
  text-align: left;
  border-top: 1px solid var(--glass-border);
  padding-top: 2rem;
}

.stepper-title {
  font-size: 1.15rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 1.5rem;
  text-align: center;
}

.stepper-timeline {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  position: relative;
  padding-left: 2.5rem;
}

.stepper-timeline::before {
  content: "";
  position: absolute;
  top: 5px;
  left: 17px;
  width: 2px;
  height: calc(100% - 30px);
  background-color: var(--bg-tertiary);
  z-index: 1;
}

.timeline-node {
  display: flex;
  align-items: flex-start;
  position: relative;
  z-index: 2;
}

.node-icon {
  position: absolute;
  left: -32px;
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background-color: var(--bg-tertiary);
  border: 1px solid var(--glass-border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.75rem;
  transition: all 0.3s ease;
  z-index: 3;
}

.node-details {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.node-title {
  font-size: 0.9rem;
  font-weight: 800;
  color: var(--text-secondary);
}

.node-time {
  font-size: 0.78rem;
  color: var(--text-muted);
}

/* Timeline Stepper states */
.timeline-node.completed .node-icon {
  background-color: var(--color-success);
  color: #ffffff;
  border-color: var(--color-success);
  box-shadow: 0 0 0 4px rgba(16, 185, 129, 0.15);
}

.timeline-node.completed .node-title {
  color: var(--color-success);
}

.timeline-node.active .node-icon {
  background-color: var(--accent-color);
  color: #ffffff;
  border-color: var(--accent-color);
  box-shadow: 0 0 0 4px rgba(0, 130, 195, 0.15);
}

.timeline-node.active .node-title {
  color: var(--accent-color);
}

/* Simulator controller styling */
.simulation-controls-box {
  background-color: rgba(0, 130, 195, 0.03);
  border: 1px dashed var(--accent-color);
  border-radius: var(--border-radius-md);
  padding: 1.25rem;
  margin-top: 2rem;
  text-align: center;
}

.sim-badge {
  background-color: var(--accent-color);
  color: #ffffff;
  font-size: 0.68rem;
  font-weight: 800;
  padding: 0.15rem 0.5rem;
  border-radius: 3px;
  letter-spacing: 0.5px;
  display: inline-block;
  margin-bottom: 0.5rem;
}

.simulation-controls-box p {
  font-size: 0.78rem;
  color: var(--text-secondary);
  margin-bottom: 0.85rem;
}

.btn-advance-status {
  background-color: #002d62;
  color: #ffffff;
  border: none;
  padding: 0.6rem 1.2rem;
  font-size: 0.8rem;
  font-weight: 800;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-advance-status:hover:not(:disabled) {
  background-color: var(--accent-color);
}

.btn-advance-status:disabled {
  background-color: var(--bg-tertiary);
  color: var(--text-muted);
  border: 1px solid var(--glass-border);
  cursor: not-allowed;
}

/* Actions success footer */
.action-success-footer {
  display: flex;
  justify-content: center;
  gap: 1.5rem;
  border-top: 1px solid var(--glass-border);
  padding-top: 2rem;
}

.btn-shop-now-gofit {
  background-color: var(--accent-color);
  color: #ffffff;
  font-weight: 800;
  padding: 0.85rem 1.75rem;
  border-radius: var(--border-radius-sm);
  font-size: 0.88rem;
}

.btn-shop-now-gofit:hover {
  background-color: var(--accent-hover);
}

.btn-back-home-gofit {
  background-color: #002d62;
  color: #ffffff;
  font-weight: 800;
  padding: 0.85rem 1.75rem;
  border-radius: var(--border-radius-sm);
  font-size: 0.88rem;
}

.btn-back-home-gofit:hover {
  background-color: #001f44;
}

/* Order Summary Panel */
.order-summary-panel {
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  padding: 1.75rem;
  border-radius: var(--border-radius-md);
  height: fit-content;
  box-shadow: var(--glass-shadow);
}

.summary-title {
  font-size: 1.15rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 1.25rem;
  border-bottom: 1px solid var(--glass-border);
  padding-bottom: 0.5rem;
  text-transform: uppercase;
}

.items-list-summary {
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
  margin-bottom: 1.25rem;
  max-height: 240px;
  overflow-y: auto;
  border-bottom: 1px solid var(--glass-border);
  padding-bottom: 1rem;
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  font-size: 0.85rem;
  margin-bottom: 0.75rem;
}

.sum-item-img-wrapper {
  width: 50px;
  height: 50px;
  border-radius: 4px;
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  flex-shrink: 0;
}

.sum-item-img {
  max-width: 90%;
  max-height: 90%;
  object-fit: contain;
}

.sum-item-desc {
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
  flex-grow: 1;
  min-width: 0;
}

.sum-item-name {
  font-weight: 700;
  color: #002d62;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sum-item-sku {
  font-size: 0.72rem;
  color: var(--text-secondary);
}

.sum-item-values {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.sum-qty {
  font-size: 0.78rem;
  color: var(--text-secondary);
  font-weight: 600;
}

.sum-price {
  font-weight: 700;
  color: #002d62;
}

.summary-details-rows {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  font-size: 0.88rem;
  color: var(--text-secondary);
}

.summary-row strong {
  color: #002d62;
}

.summary-total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid var(--glass-border);
  padding-top: 1rem;
  margin-top: 0.5rem;
  font-weight: 900;
  font-size: 1.05rem;
  color: #002d62;
}

.total-val {
  color: var(--accent-color);
  font-size: 1.35rem;
}

@media (max-width: 900px) {
  .checkout-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .form-row-two {
    grid-template-columns: 1fr;
    gap: 0;
  }
  .details-grid-gofit {
    grid-template-columns: 1fr;
    gap: 0.5rem;
  }
  .action-success-footer {
    flex-direction: column;
    gap: 0.75rem;
  }
}
</style>
