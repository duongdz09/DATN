<template>
  <div class="home-container">
    <div class="hero">
      <h1 class="hero-title">BƯỚC ĐI ĐẲNG CẤP</h1>
      <p class="hero-subtitle">Khám phá bộ sưu tập giày thể thao và thời trang cao cấp của Titanium. Trải nghiệm bước chân êm ái và thiết kế dẫn đầu xu hướng.</p>
      <router-link to="/products" class="btn-primary">Mua Sắm Ngay</router-link>
    </div>

    <section class="featured">
      <h2 class="section-title">Sản Phẩm Nổi Bật</h2>
      <div class="grid-products">
        <div v-for="product in featuredProducts" :key="product.id" class="product-card">
          <div class="product-img-wrapper">
            <span class="product-tag" v-if="product.tag">{{ product.tag }}</span>
            <svg class="product-svg" viewBox="0 0 100 100" width="120" height="120">
              <path d="M15 65 L45 65 L75 55 L85 35 L75 25 L55 35 L40 50 Z" fill="#d4af37" stroke="#ffffff" stroke-width="1.5" />
              <circle cx="45" cy="65" r="5" fill="#111" />
              <circle cx="75" cy="55" r="5" fill="#111" />
            </svg>
          </div>
          <div class="product-info">
            <span class="product-brand">{{ product.brand }}</span>
            <h3 class="product-name">{{ product.name }}</h3>
            <div class="product-footer">
              <span class="price">{{ formatPrice(product.price) }}</span>
              <button @click="addToCart(product)" class="btn-add-cart">+</button>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useCartStore } from '../stores/cart';

const cartStore = useCartStore();

const featuredProducts = ref([
  { id: 1, name: 'Air Max Titanium 2026', brand: 'Nike', price: 3450000, tag: 'Hot' },
  { id: 2, name: 'Ultraboost Quantum', brand: 'Adidas', price: 4200000, tag: 'New' },
  { id: 3, name: 'Hunter Street Blackout', brand: 'Biti\'s', price: 890000, tag: 'Sale' }
]);

function formatPrice(value) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
}

function addToCart(product) {
  cartStore.addToCart({
    id: product.id,
    tenSanPham: product.name,
    giaBan: product.price,
    maSku: `SKU-${product.brand.substring(0,3).toUpperCase()}-${product.id}`
  });
  alert('Đã thêm sản phẩm vào giỏ hàng!');
}
</script>

<style scoped>
.home-container {
  display: flex;
  flex-direction: column;
}

.section-title {
  font-size: 2rem;
  font-weight: 700;
  margin-bottom: 2rem;
  text-align: center;
  position: relative;
}

.section-title::after {
  content: '';
  display: block;
  width: 50px;
  height: 3px;
  background-color: var(--accent-color);
  margin: 0.5rem auto 0;
  border-radius: 2px;
}

.featured {
  margin-top: 2rem;
}

.product-img-wrapper {
  position: relative;
}

.product-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  background-color: var(--accent-color);
  color: var(--bg-primary);
  font-size: 0.75rem;
  font-weight: 700;
  padding: 0.2rem 0.6rem;
  border-radius: var(--border-radius-sm);
  text-transform: uppercase;
}

.product-svg {
  filter: drop-shadow(0 8px 10px rgba(0, 0, 0, 0.4));
}
</style>
