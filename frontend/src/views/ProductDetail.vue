<template>
  <div class="product-detail-container" v-if="product">
    <div class="detail-grid">
      <div class="product-visuals">
        <svg class="product-svg-large" viewBox="0 0 100 100">
          <path d="M15 65 L45 65 L75 55 L85 35 L75 25 L55 35 L40 50 Z" :fill="product.colorHex" stroke="#ffffff" stroke-width="1.5" />
          <circle cx="45" cy="65" r="5" fill="#111" />
          <circle cx="75" cy="55" r="5" fill="#111" />
        </svg>
      </div>

      <div class="product-info-panel">
        <span class="brand">{{ product.brand }}</span>
        <h1 class="name">{{ product.name }}</h1>
        <p class="sku">Mã SKU: {{ product.sku }}</p>
        
        <div class="price-section">
          <span class="price-val">{{ formatPrice(product.price) }}</span>
          <span class="status-instock">Còn hàng</span>
        </div>

        <div class="specs-box">
          <p><strong>Loại đế:</strong> {{ product.sole }}</p>
          <p><strong>Chất liệu:</strong> {{ product.material }}</p>
          <p><strong>Cổ giày:</strong> {{ product.collar }}</p>
        </div>

        <!-- Chọn Kích Cỡ (Tĩnh) -->
        <div class="option-section">
          <h4 class="option-title">Chọn Kích Cỡ (Size)</h4>
          <div class="size-selector">
            <button 
              v-for="size in sizes" 
              :key="size" 
              :class="['size-btn', { active: selectedSize === size }]"
              @click="selectedSize = size"
            >
              {{ size }}
            </button>
          </div>
        </div>

        <!-- Chọn Màu Sắc (Tĩnh) -->
        <div class="option-section">
          <h4 class="option-title">Chọn Màu Sắc</h4>
          <div class="color-selector">
            <button 
              v-for="color in colors" 
              :key="color.name" 
              :class="['color-btn', { active: selectedColor === color.name }]"
              :style="{ backgroundColor: color.hex }"
              @click="selectedColor = color.name"
              :title="color.name"
            >
            </button>
          </div>
        </div>

        <div class="quantity-section">
          <h4 class="option-title">Số Lượng</h4>
          <div class="quantity-control">
            <button @click="decreaseQty" class="qty-btn">-</button>
            <span class="qty-val">{{ quantity }}</span>
            <button @click="increaseQty" class="qty-btn">+</button>
          </div>
        </div>

        <button @click="addToCart" class="btn-primary btn-checkout-action">Thêm Vào Giỏ Hàng</button>
      </div>
    </div>
  </div>
  <div v-else class="not-found">
    Sản phẩm không tồn tại.
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { useCartStore } from '../stores/cart';

const route = useRoute();
const cartStore = useCartStore();

const product = ref(null);
const quantity = ref(1);

const sizes = ref([38, 39, 40, 41, 42]);
const colors = ref([
  { name: 'Đỏ', hex: '#ea4335' },
  { name: 'Xanh dương', hex: '#4285f4' },
  { name: 'Đen', hex: '#1a1a24' },
  { name: 'Vàng Gold', hex: '#d4af37' }
]);

const selectedSize = ref(41);
const selectedColor = ref('Vàng Gold');

onMounted(() => {
  const id = parseInt(route.params.id);
  const productsList = [
    { id: 1, name: 'Air Max Titanium 2026', brand: 'Nike', price: 3450000, sole: 'Đế Cao su', material: 'Da thật', collar: 'Cổ thấp (Low-top)', colorHex: '#d4af37', sku: 'NKE-AM-2026' },
    { id: 2, name: 'Ultraboost Quantum', brand: 'Adidas', price: 4200000, sole: 'Đế Phylon', material: 'Vải Primeknit', collar: 'Cổ thấp (Low-top)', colorHex: '#4285f4', sku: 'ADI-UB-QTM' },
    { id: 3, name: 'Hunter Street Blackout', brand: 'Biti\'s', price: 890000, sole: 'Đế Cao su', material: 'Da lộn (Suede)', collar: 'Cổ thấp (Low-top)', colorHex: '#ea4335', sku: 'BTS-HT-BO' },
    { id: 4, name: 'Puma RS-X Carbon', brand: 'Puma', price: 2900000, sole: 'Đế Carbon Fiber', material: 'Vải Mesh', collar: 'Cổ trung (Mid-top)', colorHex: '#00f2fe', sku: 'PUM-RSX-C' },
    { id: 5, name: 'Air Jordan 1 Retro', brand: 'Nike', price: 5600000, sole: 'Đế Cao su', material: 'Da thật', collar: 'Cổ cao (High-top)', colorHex: '#ffffff', sku: 'NKE-AJ1-RT' }
  ];
  product.value = productsList.find(p => p.id === id) || null;
});

function formatPrice(value) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
}

function increaseQty() {
  quantity.value++;
}

function decreaseQty() {
  if (quantity.value > 1) quantity.value--;
}

function addToCart() {
  if (!product.value) return;
  cartStore.addToCart({
    id: product.value.id,
    tenSanPham: `${product.value.name} (Size ${selectedSize.value} - Màu ${selectedColor.value})`,
    giaBan: product.value.price,
    maSku: `${product.value.sku}-${selectedSize.value}-${selectedColor.value.substring(0,3).toUpperCase()}`
  }, quantity.value);
  alert('Đã thêm sản phẩm vào giỏ hàng!');
}
</script>

<style scoped>
.product-detail-container {
  padding: 1rem 0;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 3.5rem;
}

.product-visuals {
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 4rem;
  height: 500px;
}

.product-svg-large {
  max-width: 90%;
  max-height: 90%;
  filter: drop-shadow(0 15px 25px rgba(0, 0, 0, 0.5));
}

.product-info-panel {
  display: flex;
  flex-direction: column;
}

.brand {
  color: var(--accent-color);
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 2px;
  font-size: 0.9rem;
  margin-bottom: 0.5rem;
}

.name {
  font-size: 2.5rem;
  font-weight: 800;
  margin-bottom: 0.2rem;
  line-height: 1.2;
}

.sku {
  color: var(--text-muted);
  font-size: 0.9rem;
  margin-bottom: 1.5rem;
}

.price-section {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  margin-bottom: 1.8rem;
}

.price-val {
  font-size: 2rem;
  font-weight: 800;
  color: white;
}

.status-instock {
  background-color: rgba(16, 185, 129, 0.1);
  color: var(--color-success);
  font-size: 0.8rem;
  font-weight: 700;
  padding: 0.25rem 0.75rem;
  border-radius: 50px;
}

.specs-box {
  background-color: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.04);
  padding: 1.2rem;
  border-radius: var(--border-radius-md);
  margin-bottom: 1.8rem;
}

.specs-box p {
  font-size: 0.95rem;
  margin-bottom: 0.5rem;
}

.specs-box p:last-child {
  margin-bottom: 0;
}

.option-section {
  margin-bottom: 1.5rem;
}

.option-title {
  font-size: 0.95rem;
  font-weight: 600;
  margin-bottom: 0.8rem;
  color: var(--text-secondary);
}

.size-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 0.8rem;
}

.size-btn {
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  color: white;
  width: 50px;
  height: 50px;
  border-radius: var(--border-radius-sm);
  font-weight: 600;
  font-size: 0.95rem;
}

.size-btn:hover, .size-btn.active {
  border-color: var(--accent-color);
  color: var(--accent-color);
  background-color: rgba(214, 175, 55, 0.05);
}

.color-selector {
  display: flex;
  gap: 1rem;
}

.color-btn {
  width: 35px;
  height: 35px;
  border-radius: 50%;
  border: 2px solid transparent;
  transition: var(--transition-smooth);
}

.color-btn.active {
  border-color: var(--accent-color);
  transform: scale(1.15);
}

.quantity-section {
  margin-bottom: 2rem;
}

.quantity-control {
  display: flex;
  align-items: center;
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  width: fit-content;
  border-radius: var(--border-radius-sm);
}

.qty-btn {
  background-color: transparent;
  color: white;
  width: 40px;
  height: 40px;
  font-size: 1.2rem;
  font-weight: 700;
}

.qty-btn:hover {
  background-color: rgba(255, 255, 255, 0.05);
}

.qty-val {
  width: 40px;
  text-align: center;
  font-weight: 600;
}

.btn-checkout-action {
  width: 100%;
}

@media (max-width: 800px) {
  .detail-grid {
    grid-template-columns: 1fr;
    gap: 2rem;
  }
  
  .product-visuals {
    height: 350px;
  }
}
</style>
