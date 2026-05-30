<template>
  <div class="checkout-page-container">
    <h1 class="page-title">Thông Tin Thanh Toán</h1>
    
    <div class="checkout-grid">
      <form @submit.prevent="placeOrder" class="checkout-form">
        <h3 class="section-title">Thông tin giao nhận</h3>
        
        <div class="form-group">
          <label class="form-label">Họ tên người nhận</label>
          <input type="text" v-model="form.name" required class="form-input" placeholder="Nguyễn Văn A">
        </div>

        <div class="form-group">
          <label class="form-label">Số điện thoại</label>
          <input type="tel" v-model="form.phone" required class="form-input" placeholder="0901234567">
        </div>

        <div class="form-group">
          <label class="form-label">Địa chỉ chi tiết</label>
          <input type="text" v-model="form.address" required class="form-input" placeholder="123 Đường ABC, Quận 1, TP. HCM">
        </div>

        <h3 class="section-title options-margin">Phương thức thanh toán</h3>
        <div class="payment-methods-grid">
          <label v-for="method in paymentMethods" :key="method.id" :class="['payment-card', { active: form.paymentMethodId === method.id }]">
            <input type="radio" v-model="form.paymentMethodId" :value="method.id" required class="radio-input">
            <span class="payment-name">{{ method.name }}</span>
          </label>
        </div>

        <button type="submit" class="btn-primary place-order-btn">Xác Nhận Đặt Hàng</button>
      </form>

      <div class="order-summary-panel">
        <h3 class="summary-title">Đơn hàng của bạn</h3>
        <div class="items-list-summary">
          <div v-for="item in cartStore.items" :key="item.id" class="summary-item">
            <span class="item-name-qty">{{ item.tenSanPham }} x {{ item.quantity }}</span>
            <span class="item-total-price">{{ formatPrice(item.giaBan * item.quantity) }}</span>
          </div>
        </div>
        
        <div class="summary-row">
          <span>Tiền hàng tạm tính:</span>
          <span>{{ formatPrice(cartStore.totalPrice) }}</span>
        </div>
        <div class="summary-row">
          <span>Phí vận chuyển (Tính từ API):</span>
          <span>Miễn phí</span>
        </div>
        <div class="summary-total-row">
          <span>Tổng thanh toán:</span>
          <span class="total-val">{{ formatPrice(cartStore.totalPrice) }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useCartStore } from '../stores/cart';

const router = useRouter();
const cartStore = useCartStore();

const paymentMethods = ref([
  { id: 1, name: 'Thanh toán COD (Khi nhận hàng)' },
  { id: 2, name: 'Ví điện tử MoMo' },
  { id: 3, name: 'Cổng thanh toán PayPal' },
  { id: 4, name: 'Chuyển khoản Ngân hàng (VietQR)' }
]);

const form = ref({
  name: '',
  phone: '',
  address: '',
  paymentMethodId: 1
});

function formatPrice(value) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
}

function placeOrder() {
  if (cartStore.items.length === 0) {
    alert('Giỏ hàng trống!');
    return;
  }
  
  alert(`Đặt hàng thành công! Đơn hàng của bạn đang được xử lý.\nMã đơn hàng của bạn: DH-${Date.now()}`);
  cartStore.clearCart();
  router.push('/');
}
</script>

<style scoped>
.checkout-page-container {
  padding: 1rem 0;
}

.page-title {
  font-size: 2rem;
  font-weight: 800;
  margin-bottom: 2rem;
}

.checkout-grid {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 3rem;
}

.checkout-form {
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  padding: 2rem;
  border-radius: var(--border-radius-md);
}

.section-title {
  font-size: 1.25rem;
  font-weight: 700;
  margin-bottom: 1.5rem;
  border-left: 3px solid var(--accent-color);
  padding-left: 0.8rem;
}

.options-margin {
  margin-top: 2rem;
}

.payment-methods-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
  margin-bottom: 2rem;
}

.payment-card {
  background-color: var(--bg-tertiary);
  border: 1px solid var(--glass-border);
  padding: 1.2rem 1rem;
  border-radius: var(--border-radius-sm);
  display: flex;
  align-items: center;
  gap: 0.8rem;
  cursor: pointer;
  transition: var(--transition-smooth);
}

.payment-card:hover, .payment-card.active {
  border-color: var(--accent-color);
  background-color: rgba(214, 175, 55, 0.03);
}

.payment-name {
  font-size: 0.9rem;
  font-weight: 500;
}

.radio-input {
  accent-color: var(--accent-color);
}

.place-order-btn {
  width: 100%;
  padding: 1rem;
}

.order-summary-panel {
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  padding: 2rem;
  border-radius: var(--border-radius-md);
  height: fit-content;
}

.summary-title {
  font-size: 1.2rem;
  font-weight: 700;
  margin-bottom: 1.5rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  padding-bottom: 0.5rem;
}

.items-list-summary {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
  margin-bottom: 1.5rem;
  max-height: 250px;
  overflow-y: auto;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  padding-bottom: 1rem;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  font-size: 0.9rem;
  color: var(--text-secondary);
}

.item-name-qty {
  max-width: 70%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.8rem;
  font-size: 0.95rem;
  color: var(--text-secondary);
}

.summary-total-row {
  display: flex;
  justify-content: space-between;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
  padding-top: 1.2rem;
  margin-top: 1.2rem;
  font-weight: 700;
  font-size: 1.1rem;
}

.total-val {
  color: var(--accent-color);
  font-size: 1.4rem;
}

@media (max-width: 900px) {
  .checkout-grid {
    grid-template-columns: 1fr;
  }
}
</style>
