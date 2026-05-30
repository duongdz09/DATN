<template>
  <div class="cart-page-container">
    <h1 class="page-title">Giỏ Hàng Của Bạn</h1>
    
    <div v-if="cartStore.items.length === 0" class="empty-cart-state">
      <p class="empty-text">Giỏ hàng của bạn đang trống.</p>
      <router-link to="/products" class="btn-primary">Quay Lại Mua Sắm</router-link>
    </div>

    <div v-else class="cart-grid">
      <div class="cart-items-list">
        <div v-for="item in cartStore.items" :key="item.id" class="cart-item-card">
          <div class="item-visual">
            <svg viewBox="0 0 100 100" width="60" height="60">
              <path d="M15 65 L45 65 L75 55 L85 35 L75 25 L55 35 L40 50 Z" fill="#d4af37" stroke="#ffffff" stroke-width="1.5" />
            </svg>
          </div>
          <div class="item-details">
            <h3 class="item-name">{{ item.tenSanPham }}</h3>
            <span class="item-sku">SKU: {{ item.maSku }}</span>
          </div>
          <div class="item-price">{{ formatPrice(item.giaBan) }}</div>
          <div class="item-quantity-control">
            <button @click="cartStore.updateQuantity(item.id, item.quantity - 1)" class="q-btn">-</button>
            <span class="q-val">{{ item.quantity }}</span>
            <button @click="cartStore.updateQuantity(item.id, item.quantity + 1)" class="q-btn">+</button>
          </div>
          <div class="item-total">{{ formatPrice(item.giaBan * item.quantity) }}</div>
          <button @click="cartStore.removeFromCart(item.id)" class="btn-remove-item">Xóa</button>
        </div>
      </div>

      <div class="cart-summary-panel">
        <h3 class="summary-title">Tóm tắt đơn hàng</h3>
        <div class="summary-row">
          <span>Tổng số lượng:</span>
          <span>{{ cartStore.totalItemsCount }} đôi</span>
        </div>
        <div class="summary-row">
          <span>Phí vận chuyển:</span>
          <span>Miễn phí</span>
        </div>
        <div class="summary-total-row">
          <span>Tổng thanh toán:</span>
          <span class="total-val">{{ formatPrice(cartStore.totalPrice) }}</span>
        </div>
        <button @click="proceedToCheckout" class="btn-primary btn-checkout-action">Tiến Hành Thanh Toán</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router';
import { useCartStore } from '../stores/cart';

const router = useRouter();
const cartStore = useCartStore();

function formatPrice(value) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
}

function proceedToCheckout() {
  router.push('/checkout');
}
</script>

<style scoped>
.cart-page-container {
  padding: 1rem 0;
}

.page-title {
  font-size: 2rem;
  font-weight: 800;
  margin-bottom: 2rem;
}

.empty-cart-state {
  text-align: center;
  padding: 5rem 2rem;
  background-color: var(--bg-secondary);
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--glass-border);
}

.empty-text {
  color: var(--text-secondary);
  font-size: 1.2rem;
  margin-bottom: 1.5rem;
}

.cart-grid {
  display: grid;
  grid-template-columns: 1fr 350px;
  gap: 2.5rem;
}

.cart-items-list {
  display: flex;
  flex-direction: column;
  gap: 1.2rem;
}

.cart-item-card {
  display: flex;
  align-items: center;
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  padding: 1.2rem;
  border-radius: var(--border-radius-md);
  gap: 1.5rem;
}

.item-visual {
  background-color: #1b1b22;
  width: 70px;
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--border-radius-sm);
}

.item-details {
  flex-grow: 1;
}

.item-name {
  font-size: 1.05rem;
  font-weight: 600;
  margin-bottom: 0.2rem;
}

.item-sku {
  font-size: 0.8rem;
  color: var(--text-muted);
}

.item-price {
  font-weight: 500;
  width: 100px;
}

.item-quantity-control {
  display: flex;
  align-items: center;
  background-color: var(--bg-tertiary);
  border-radius: var(--border-radius-sm);
  border: 1px solid var(--glass-border);
}

.q-btn {
  background-color: transparent;
  color: white;
  width: 32px;
  height: 32px;
  font-weight: 700;
}

.q-val {
  width: 32px;
  text-align: center;
  font-size: 0.9rem;
  font-weight: 600;
}

.item-total {
  font-weight: 700;
  width: 120px;
  color: var(--accent-color);
  text-align: right;
}

.btn-remove-item {
  color: var(--color-error);
  background: transparent;
  font-size: 0.9rem;
  padding: 0.5rem;
}

.cart-summary-panel {
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  padding: 2rem;
  border-radius: var(--border-radius-md);
  height: fit-content;
  box-shadow: var(--glass-shadow);
}

.summary-title {
  font-size: 1.2rem;
  font-weight: 700;
  margin-bottom: 1.5rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  padding-bottom: 0.5rem;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 1rem;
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
  margin-bottom: 2rem;
}

.total-val {
  color: var(--accent-color);
  font-size: 1.4rem;
}

.btn-checkout-action {
  width: 100%;
}

@media (max-width: 950px) {
  .cart-grid {
    grid-template-columns: 1fr;
  }
}
</style>
