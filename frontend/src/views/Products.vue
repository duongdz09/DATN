<template>
  <div class="products-page">
    <aside class="sidebar-filters">
      <h3 class="filter-title">Bộ Lọc Tìm Kiếm</h3>
      
      <!-- Lọc theo Thương hiệu -->
      <div class="filter-section">
        <h4 class="filter-section-title">Thương Hiệu</h4>
        <div class="filter-options">
          <label v-for="brand in brands" :key="brand" class="filter-checkbox-label">
            <input type="checkbox" v-model="selectedBrands" :value="brand" class="checkbox-input">
            {{ brand }}
          </label>
        </div>
      </div>

      <!-- Lọc theo Loại Đế Giày -->
      <div class="filter-section">
        <h4 class="filter-section-title">Đế Giày (Đặc thù Giày)</h4>
        <div class="filter-options">
          <label v-for="sole in soles" :key="sole" class="filter-checkbox-label">
            <input type="checkbox" v-model="selectedSoles" :value="sole" class="checkbox-input">
            {{ sole }}
          </label>
        </div>
      </div>

      <!-- Lọc theo Chất liệu -->
      <div class="filter-section">
        <h4 class="filter-section-title">Chất Liệu</h4>
        <div class="filter-options">
          <label v-for="material in materials" :key="material" class="filter-checkbox-label">
            <input type="checkbox" v-model="selectedMaterials" :value="material" class="checkbox-input">
            {{ material }}
          </label>
        </div>
      </div>

      <!-- Lọc theo Thiết kế Cổ Giày -->
      <div class="filter-section">
        <h4 class="filter-section-title">Cổ Giày</h4>
        <div class="filter-options">
          <label v-for="collar in collars" :key="collar" class="filter-checkbox-label">
            <input type="checkbox" v-model="selectedCollars" :value="collar" class="checkbox-input">
            {{ collar }}
          </label>
        </div>
      </div>
    </aside>

    <div class="products-content">
      <h2 class="title">Danh Sách Giày Dép</h2>
      <p class="results-count">Hiển thị {{ filteredProducts.length }} sản phẩm phù hợp</p>
      
      <div class="grid-products">
        <div v-for="product in filteredProducts" :key="product.id" class="product-card">
          <div class="product-img-wrapper" @click="viewDetails(product.id)">
            <svg class="product-svg" viewBox="0 0 100 100" width="120" height="120">
              <path d="M15 65 L45 65 L75 55 L85 35 L75 25 L55 35 L40 50 Z" :fill="product.colorHex" stroke="#ffffff" stroke-width="1.5" />
              <circle cx="45" cy="65" r="5" fill="#111" />
              <circle cx="75" cy="55" r="5" fill="#111" />
            </svg>
          </div>
          <div class="product-info">
            <span class="product-brand">{{ product.brand }}</span>
            <h3 class="product-name" @click="viewDetails(product.id)">{{ product.name }}</h3>
            <p class="specs">{{ product.material }} • {{ product.sole }} • {{ product.collar }}</p>
            <div class="product-footer">
              <span class="price">{{ formatPrice(product.price) }}</span>
              <button @click="addToCart(product)" class="btn-add-cart">+</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useCartStore } from '../stores/cart';

const router = useRouter();
const cartStore = useCartStore();

const brands = ref(['Nike', 'Adidas', 'Biti\'s', 'Puma']);
const soles = ref(['Đế Cao su', 'Đế Carbon Fiber', 'Đế Phylon', 'Đế TPU']);
const materials = ref(['Vải Primeknit', 'Da thật', 'Da lộn (Suede)', 'Vải Mesh']);
const collars = ref(['Cổ thấp (Low-top)', 'Cổ trung (Mid-top)', 'Cổ cao (High-top)']);

const selectedBrands = ref([]);
const selectedSoles = ref([]);
const selectedMaterials = ref([]);
const selectedCollars = ref([]);

const products = ref([
  { id: 1, name: 'Air Max Titanium 2026', brand: 'Nike', price: 3450000, sole: 'Đế Cao su', material: 'Da thật', collar: 'Cổ thấp (Low-top)', colorHex: '#d4af37' },
  { id: 2, name: 'Ultraboost Quantum', brand: 'Adidas', price: 4200000, sole: 'Đế Phylon', material: 'Vải Primeknit', collar: 'Cổ thấp (Low-top)', colorHex: '#4285f4' },
  { id: 3, name: 'Hunter Street Blackout', brand: 'Biti\'s', price: 890000, sole: 'Đế Cao su', material: 'Da lộn (Suede)', collar: 'Cổ thấp (Low-top)', colorHex: '#ea4335' },
  { id: 4, name: 'Puma RS-X Carbon', brand: 'Puma', price: 2900000, sole: 'Đế Carbon Fiber', material: 'Vải Mesh', collar: 'Cổ trung (Mid-top)', colorHex: '#00f2fe' },
  { id: 5, name: 'Air Jordan 1 Retro', brand: 'Nike', price: 5600000, sole: 'Đế Cao su', material: 'Da thật', collar: 'Cổ cao (High-top)', colorHex: '#ffffff' }
]);

const filteredProducts = computed(() => {
  return products.value.filter(product => {
    const brandMatch = selectedBrands.value.length === 0 || selectedBrands.value.includes(product.brand);
    const soleMatch = selectedSoles.value.length === 0 || selectedSoles.value.includes(product.sole);
    const materialMatch = selectedMaterials.value.length === 0 || selectedMaterials.value.includes(product.material);
    const collarMatch = selectedCollars.value.length === 0 || selectedCollars.value.includes(product.collar);
    return brandMatch && soleMatch && materialMatch && collarMatch;
  });
});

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

function viewDetails(id) {
  router.push(`/products/${id}`);
}
</script>

<style scoped>
.products-page {
  display: flex;
  gap: 2.5rem;
}

.sidebar-filters {
  width: 280px;
  flex-shrink: 0;
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  padding: 1.5rem;
  border-radius: var(--border-radius-md);
  height: fit-content;
  position: sticky;
  top: 95px;
}

.filter-title {
  font-size: 1.2rem;
  font-weight: 700;
  margin-bottom: 1.5rem;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.filter-section {
  margin-bottom: 1.5rem;
}

.filter-section-title {
  font-size: 0.95rem;
  font-weight: 600;
  margin-bottom: 0.8rem;
  color: var(--accent-color);
}

.filter-options {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}

.filter-checkbox-label {
  font-size: 0.9rem;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  gap: 0.6rem;
  cursor: pointer;
}

.checkbox-input {
  accent-color: var(--accent-color);
  width: 16px;
  height: 16px;
}

.products-content {
  flex-grow: 1;
}

.title {
  font-size: 1.8rem;
  font-weight: 700;
  margin-bottom: 0.2rem;
}

.results-count {
  font-size: 0.9rem;
  color: var(--text-muted);
  margin-bottom: 2rem;
}

.specs {
  font-size: 0.8rem;
  color: var(--text-muted);
  margin-top: -0.5rem;
  margin-bottom: 1.2rem;
}

.product-img-wrapper {
  cursor: pointer;
}

.product-name {
  cursor: pointer;
  transition: var(--transition-smooth);
}

.product-name:hover {
  color: var(--accent-color);
}

@media (max-width: 900px) {
  .products-page {
    flex-direction: column;
  }
  
  .sidebar-filters {
    width: 100%;
    position: relative;
    top: 0;
  }
}
</style>
