<template>
  <div class="products-page">
    <!-- Sidebar Filters -->
    <aside class="sidebar-filters">
      <div class="filter-header-row">
        <h3 class="filter-title">Bộ Lọc Tìm Kiếm</h3>
        <button @click="clearAllFilters" class="btn-clear-filters" v-if="hasActiveFilters">Xóa bộ lọc</button>
      </div>
      
      <!-- Lọc theo Danh Mục -->
      <div class="filter-section">
        <h4 class="filter-section-title">Danh Mục</h4>
        <div class="filter-options">
          <label v-for="cat in attributes.categories" :key="cat.id" class="filter-checkbox-label">
            <input type="checkbox" v-model="selectedCategories" :value="cat.id" class="checkbox-input">
            {{ cat.name }}
          </label>
        </div>
      </div>

      <!-- Lọc theo Cỡ Giày (Size) -->
      <div class="filter-section">
        <h4 class="filter-section-title">Cỡ Giày (Size)</h4>
        <div class="sizes-filter-grid">
          <button 
            v-for="sz in availableSizes" 
            :key="sz" 
            :class="['filter-size-btn', { active: selectedSizes.includes(sz) }]"
            @click="toggleSizeFilter(sz)"
          >
            {{ sz }}
          </button>
        </div>
      </div>

      <!-- Lọc theo Màu Sắc (Color) -->
      <div class="filter-section">
        <h4 class="filter-section-title">Màu Sắc</h4>
        <div class="colors-filter-row">
          <button 
            v-for="color in availableColors" 
            :key="color.name" 
            :class="['filter-color-btn', { active: selectedColors.includes(color.name) }]"
            :style="{ backgroundColor: color.hex }"
            @click="toggleColorFilter(color.name)"
            :title="color.name"
          >
            <span class="active-check-dot" v-if="selectedColors.includes(color.name)"></span>
          </button>
        </div>
      </div>

      <!-- Lọc theo Thương hiệu -->
      <div class="filter-section">
        <h4 class="filter-section-title">Thương Hiệu</h4>
        <div class="filter-options">
          <label v-for="brand in attributes.brands" :key="brand.id" class="filter-checkbox-label">
            <input type="checkbox" v-model="selectedBrands" :value="brand.id" class="checkbox-input">
            {{ brand.name }}
          </label>
        </div>
      </div>

      <!-- Lọc theo Loại Đế Giày -->
      <div class="filter-section">
        <h4 class="filter-section-title">Đế Giày</h4>
        <div class="filter-options">
          <label v-for="sole in attributes.soles" :key="sole.id" class="filter-checkbox-label">
            <input type="checkbox" v-model="selectedSoles" :value="sole.id" class="checkbox-input">
            {{ sole.name }}
          </label>
        </div>
      </div>

      <!-- Lọc theo Chất liệu -->
      <div class="filter-section">
        <h4 class="filter-section-title">Chất Liệu</h4>
        <div class="filter-options">
          <label v-for="material in attributes.materials" :key="material.id" class="filter-checkbox-label">
            <input type="checkbox" v-model="selectedMaterials" :value="material.id" class="checkbox-input">
            {{ material.name }}
          </label>
        </div>
      </div>

      <!-- Lọc theo Thiết kế Cổ Giày -->
      <div class="filter-section">
        <h4 class="filter-section-title">Cổ Giày</h4>
        <div class="filter-options">
          <label v-for="collar in attributes.collars" :key="collar.id" class="filter-checkbox-label">
            <input type="checkbox" v-model="selectedCollars" :value="collar.id" class="checkbox-input">
            {{ collar.name }}
          </label>
        </div>
      </div>
    </aside>

    <!-- Products Content Area -->
    <div class="products-content">
      <div class="content-header-gofit">
        <div>
          <h2 class="title">Danh Sách Giày Thể Thao</h2>
          <p class="results-count" v-if="!loading">
            Hiển thị <strong>{{ filteredProducts.length }}</strong> sản phẩm phù hợp
            <span v-if="searchQuery"> cho từ khóa "{{ searchQuery }}"</span>
          </p>
        </div>
        <div class="search-result-badge-row" v-if="searchQuery">
          <span class="badge-search-term">Tìm kiếm: {{ searchQuery }} <button @click="clearSearch" class="btn-clear-search-badge">×</button></span>
        </div>
      </div>
      
      <!-- Loading State -->
      <div v-if="loading" class="loading-state">
        <div class="spinner-blue"></div>
        <p>Đang tải danh sách giày thể thao...</p>
      </div>

      <!-- Empty State -->
      <div v-else-if="filteredProducts.length === 0" class="empty-state">
        <span class="empty-icon">👟</span>
        <h3>Không tìm thấy sản phẩm nào!</h3>
        <p>Thử xóa bớt bộ lọc hoặc tìm kiếm với từ khóa khác.</p>
        <button @click="clearAllFilters" class="btn-reset-gofit">Thiết Lập Lại Bộ Lọc</button>
      </div>

      <!-- Product Grid -->
      <div v-else class="grid-products-gofit">
        <div 
          v-for="product in filteredProducts" 
          :key="product.id" 
          class="product-card-gofit"
          @click="viewDetails(product.id)"
        >
          <!-- Product image with status tag -->
          <div class="prod-img-wrapper">
            <span class="prod-tag-sale">-17%</span>
            <img 
              :src="getProductImage(product)" 
              alt="Giày thể thao" 
              class="prod-image-main" 
              @error="handleProdImageError"
            />
          </div>
          
          <!-- Product body info -->
          <div class="prod-details">
            <div class="brand-rating-row">
              <span class="prod-brand">{{ product.tenThuongHieu || 'GOFIT' }}</span>
              <div class="mini-stars">
                <span class="star-active">★</span>
                <span class="rating-val-mini">4.8</span>
              </div>
            </div>
            
            <h3 class="prod-title-name">{{ product.tenSanPham }}</h3>
            
            <!-- Specs labels -->
            <p class="specs-gofit">
              {{ product.tenChatLieu || 'Vải Mesh' }} • {{ product.tenDeGiay || 'Cao su' }}
            </p>

            <!-- Price with discount display -->
            <div class="price-display-box">
              <span class="price-discounted">{{ formatPrice(product.giaBanMin || 1200000) }}</span>
              <span class="price-original-mini">{{ formatPrice((product.giaBanMin || 1200000) * 1.2) }}</span>
            </div>

            <!-- Sizes availability tags in card -->
            <div class="prod-sizes-row">
              <span 
                v-for="sz in getUniqueSizes(product)" 
                :key="sz" 
                class="size-mini-badge"
              >
                {{ sz }}
              </span>
            </div>

            <!-- Price and Add to Cart btn -->
            <div class="prod-footer-row">
              <span class="stock-status-tag-mini">📦 Sẵn hàng</span>
              <button 
                @click.stop="addToCartDirect(product)" 
                class="btn-add-cart-gofit"
                title="Thêm nhanh vào giỏ"
              >
                +
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Custom Toast Notification -->
    <transition name="slide-fade">
      <div v-if="showToast" class="custom-toast-notification">
        <span class="toast-success-icon">✓</span>
        <span class="toast-text">{{ toastMessage }}</span>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import api from '../utils/api';
import { useCartStore } from '../stores/cart';

const router = useRouter();
const route = useRoute();
const cartStore = useCartStore();

const loading = ref(true);
const products = ref([]);
const attributes = ref({
  brands: [],
  categories: [],
  soles: [],
  materials: [],
  collars: []
});

const selectedBrands = ref([]);
const selectedCategories = ref([]);
const selectedSoles = ref([]);
const selectedMaterials = ref([]);
const selectedCollars = ref([]);
const selectedSizes = ref([]);
const selectedColors = ref([]);
const searchQuery = ref('');

const showToast = ref(false);
const toastMessage = ref('');

const availableSizes = [38, 39, 40, 41, 42, 43, 44, 45];
const availableColors = [
  { name: 'Xanh Navy', hex: '#002D62' },
  { name: 'Đỏ', hex: '#ef4444' },
  { name: 'Đen', hex: '#0f172a' },
  { name: 'Trắng', hex: '#ffffff' },
  { name: 'Xám', hex: '#64748b' }
];

const hasActiveFilters = computed(() => {
  return selectedBrands.value.length > 0 ||
         selectedCategories.value.length > 0 ||
         selectedSoles.value.length > 0 ||
         selectedMaterials.value.length > 0 ||
         selectedCollars.value.length > 0 ||
         selectedSizes.value.length > 0 ||
         selectedColors.value.length > 0 ||
         searchQuery.value !== '';
});

onMounted(async () => {
  if (route.query.search) {
    searchQuery.value = route.query.search;
  }
  await Promise.all([
    fetchAttributes(),
    fetchProducts()
  ]);
});

// Watch for search query parameter changes from navigation
watch(() => route.query.search, (newVal) => {
  searchQuery.value = newVal || '';
});

async function fetchProducts() {
  loading.value = true;
  try {
    const response = await api.get('/admin/products', { params: { page: 0, size: 1000, status: 1 } });
    const content = response.value ? response.value.content : (response.data ? response.data.content : []);
    products.value = content;
  } catch (error) {
    console.error('Lỗi khi tải danh sách sản phẩm:', error);
  } finally {
    loading.value = false;
  }
}

async function fetchAttributes() {
  try {
    const response = await api.get('/admin/attributes');
    const data = response.value ? response.value : (response.data ? response.data : {});
    attributes.value = {
      brands: data.brands || [],
      categories: data.categories || [],
      soles: data.soles || [],
      materials: data.materials || [],
      collars: data.collars || []
    };
  } catch (error) {
    console.error('Lỗi khi tải bộ lọc:', error);
  }
}

const filteredProducts = computed(() => {
  return products.value.filter(product => {
    const brandMatch = selectedBrands.value.length === 0 || selectedBrands.value.includes(product.idThuongHieu);
    const categoryMatch = selectedCategories.value.length === 0 || selectedCategories.value.includes(product.idDanhMuc);
    const soleMatch = selectedSoles.value.length === 0 || selectedSoles.value.includes(product.idDeGiay);
    const materialMatch = selectedMaterials.value.length === 0 || selectedMaterials.value.includes(product.idChatLieu);
    const collarMatch = selectedCollars.value.length === 0 || selectedCollars.value.includes(product.idCoGiay);
    
    // Size match
    const sizeMatch = selectedSizes.value.length === 0 || 
      (product.bienTheList && product.bienTheList.some(v => selectedSizes.value.includes(v.giaTriKichCo) && v.soLuongTon > 0));
      
    // Color match
    const colorMatch = selectedColors.value.length === 0 || 
      (product.bienTheList && product.bienTheList.some(v => selectedColors.value.includes(v.tenMauSac) && v.soLuongTon > 0));
    
    // Search keyword match
    const searchMatch = !searchQuery.value.trim() || 
      product.tenSanPham.toLowerCase().includes(searchQuery.value.trim().toLowerCase()) ||
      (product.tenThuongHieu && product.tenThuongHieu.toLowerCase().includes(searchQuery.value.trim().toLowerCase())) ||
      (product.tenDanhMuc && product.tenDanhMuc.toLowerCase().includes(searchQuery.value.trim().toLowerCase()));

    return brandMatch && categoryMatch && soleMatch && materialMatch && collarMatch && sizeMatch && colorMatch && searchMatch;
  });
});

function formatPrice(value) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
}

function getProductImage(product) {
  if (product && product.hinhAnhList && product.hinhAnhList.length > 0) {
    const main = product.hinhAnhList[0];
    if (main) {
      if (typeof main === 'object') {
        return main.duongDanAnh || main.url || '/gofit_default_shoe.png';
      }
      return main;
    }
  }
  if (product && product.tenSanPham) {
    const nameLower = product.tenSanPham.toLowerCase();
    if (nameLower.includes('nike')) {
      return '/nike_airmax.png';
    } else if (nameLower.includes('adidas')) {
      return '/adidas_ub.png';
    } else if (nameLower.includes('biti')) {
      return '/bitis_hunter.png';
    }
  }
  return '/gofit_default_shoe.png';
}

function getUniqueSizes(product) {
  if (!product.bienTheList) return [39, 40, 41, 42];
  const sizes = new Set();
  product.bienTheList.forEach(v => {
    if (v.giaTriKichCo && v.soLuongTon > 0) sizes.add(v.giaTriKichCo);
  });
  return Array.from(sizes).slice(0, 4).sort((a, b) => a - b);
}

function handleProdImageError(e) {
  e.target.src = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><path d="M15 65 L45 65 L75 55 L85 35 L75 25 L55 35 L40 50 Z" fill="%230082C3" stroke="none"/><circle cx="45" cy="65" r="4" fill="%23333"/><circle cx="75" cy="55" r="4" fill="%23333"/></svg>';
}

function viewDetails(id) {
  router.push(`/products/${id}`);
}

function triggerToast(msg) {
  toastMessage.value = msg;
  showToast.value = true;
  setTimeout(() => {
    showToast.value = false;
  }, 3000);
}

async function addToCartDirect(product) {
  let variant = null;
  if (product.bienTheList && product.bienTheList.length > 0) {
    variant = product.bienTheList.find(v => v.soLuongTon > 0) || product.bienTheList[0];
  }

  if (!variant) {
    triggerToast('Sản phẩm hiện đang hết hàng!');
    return;
  }

  cartStore.addToCart({
    id: product.id,
    variantId: variant.id,
    tenSanPham: `${product.tenSanPham} (Size: ${variant.giaTriKichCo} - Màu: ${variant.tenMauSac})`,
    giaBan: variant.giaBan,
    maSku: variant.maSku,
    anhChinh: getProductImage(product)
  }, 1);

  triggerToast(`🛒 Đã thêm sản phẩm vào giỏ hàng thành công!`);
}

function toggleSizeFilter(sz) {
  const index = selectedSizes.value.indexOf(sz);
  if (index > -1) {
    selectedSizes.value.splice(index, 1);
  } else {
    selectedSizes.value.push(sz);
  }
}

function toggleColorFilter(colorName) {
  const index = selectedColors.value.indexOf(colorName);
  if (index > -1) {
    selectedColors.value.splice(index, 1);
  } else {
    selectedColors.value.push(colorName);
  }
}

function clearAllFilters() {
  selectedBrands.value = [];
  selectedCategories.value = [];
  selectedSoles.value = [];
  selectedMaterials.value = [];
  selectedCollars.value = [];
  selectedSizes.value = [];
  selectedColors.value = [];
  searchQuery.value = '';
  router.replace({ path: '/products' });
}

function clearSearch() {
  searchQuery.value = '';
  router.replace({ path: '/products' });
}
</script>

<style scoped>
.products-page {
  display: flex;
  gap: 2.5rem;
  padding: 1rem 0;
}

.sidebar-filters {
  width: 280px;
  flex-shrink: 0;
  background-color: var(--bg-primary);
  border: 1px solid var(--glass-border);
  padding: 1.5rem;
  border-radius: var(--border-radius-md);
  height: fit-content;
  position: sticky;
  top: 95px;
  box-shadow: var(--glass-shadow);
}

.filter-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid var(--glass-border);
}

.filter-title {
  font-size: 1.15rem;
  font-weight: 800;
  color: #002d62;
  margin: 0;
}

.btn-clear-filters {
  background: none;
  border: none;
  color: var(--accent-color);
  font-size: 0.8rem;
  font-weight: 600;
  cursor: pointer;
  padding: 0;
}

.btn-clear-filters:hover {
  text-decoration: underline;
}

.filter-section {
  margin-bottom: 1.5rem;
}

.filter-section:last-child {
  margin-bottom: 0;
}

.filter-section-title {
  font-size: 0.9rem;
  font-weight: 700;
  margin-bottom: 0.8rem;
  color: #002d62;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.filter-options {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  max-height: 200px;
  overflow-y: auto;
  padding-right: 5px;
}

/* Custom scrollbar for options */
.filter-options::-webkit-scrollbar {
  width: 4px;
}
.filter-options::-webkit-scrollbar-track {
  background: transparent;
}
.filter-options::-webkit-scrollbar-thumb {
  background: var(--glass-border);
  border-radius: 2px;
}

.filter-checkbox-label {
  font-size: 0.85rem;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  gap: 0.6rem;
  cursor: pointer;
  transition: color 0.2s ease;
}

.filter-checkbox-label:hover {
  color: var(--accent-color);
}

.checkbox-input {
  accent-color: var(--accent-color);
  width: 15px;
  height: 15px;
  cursor: pointer;
}

/* Sidebar Sizes Grid */
.sizes-filter-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 0.5rem;
  margin-top: 0.5rem;
}

.filter-size-btn {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  color: #0f172a;
  font-weight: 700;
  font-size: 0.82rem;
  padding: 0.5rem 0.25rem;
  border-radius: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.15s ease;
}

.filter-size-btn:hover {
  border-color: var(--accent-color);
  color: var(--accent-color);
}

.filter-size-btn.active {
  background-color: var(--accent-color);
  border-color: var(--accent-color);
  color: #ffffff;
}

/* Sidebar Colors list */
.colors-filter-row {
  display: flex;
  gap: 0.6rem;
  flex-wrap: wrap;
  margin-top: 0.5rem;
}

.filter-color-btn {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  border: 1px solid rgba(0,0,0,0.15);
  cursor: pointer;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.15s ease, box-shadow 0.15s ease;
}

.filter-color-btn:hover {
  transform: scale(1.1);
}

.filter-color-btn.active {
  box-shadow: 0 0 0 2px #ffffff, 0 0 0 4px var(--accent-color);
}

.active-check-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background-color: #ffffff;
  box-shadow: 0 1px 2px rgba(0,0,0,0.3);
}

.products-content {
  flex-grow: 1;
}

.content-header-gofit {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 2rem;
  flex-wrap: wrap;
  gap: 1rem;
}

.title {
  font-size: 1.75rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 0.25rem;
}

.results-count {
  font-size: 0.88rem;
  color: var(--text-secondary);
}

.results-count strong {
  color: #002d62;
}

.search-result-badge-row {
  display: flex;
  align-items: center;
}

.badge-search-term {
  background-color: var(--bg-tertiary);
  color: #002d62;
  font-size: 0.8rem;
  font-weight: 700;
  padding: 0.35rem 0.75rem;
  border-radius: 4px;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.btn-clear-search-badge {
  background: none;
  border: none;
  color: #ef4444;
  font-weight: 800;
  cursor: pointer;
  font-size: 1rem;
  line-height: 1;
  padding: 0;
  display: flex;
  align-items: center;
}

.specs-gofit {
  font-size: 0.78rem;
  color: var(--text-muted);
  margin-bottom: 0.75rem;
}

/* Products Grid */
.grid-products-gofit {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.5rem;
}

.product-card-gofit {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-md);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: var(--glass-shadow);
}

.product-card-gofit:hover {
  transform: translateY(-5px);
  border-color: var(--accent-color);
  box-shadow: 0 10px 20px rgba(0, 45, 98, 0.08);
}

.prod-img-wrapper {
  background-color: #ffffff;
  height: 220px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  border-bottom: 1px solid var(--glass-border);
}

.prod-image-main {
  max-width: 80%;
  max-height: 80%;
  object-fit: contain;
  transition: transform 0.3s ease;
  filter: drop-shadow(0 8px 12px rgba(0, 45, 98, 0.06));
}

.product-card-gofit:hover .prod-image-main {
  transform: scale(1.08) rotate(-2deg);
}

.prod-tag-sale {
  position: absolute;
  top: 12px;
  left: 12px;
  background-color: #ef4444;
  color: #ffffff;
  font-size: 0.7rem;
  font-weight: 800;
  padding: 0.25rem 0.55rem;
  border-radius: 3px;
  z-index: 10;
}

.prod-details {
  padding: 1.25rem;
  display: flex;
  flex-direction: column;
  flex-grow: 1;
}

.brand-rating-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.4rem;
}

.prod-brand {
  font-size: 0.72rem;
  font-weight: 800;
  color: var(--accent-color);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.mini-stars {
  display: flex;
  align-items: center;
  gap: 2px;
}

.mini-stars .star-active {
  color: #f59e0b;
  font-size: 0.85rem;
}

.rating-val-mini {
  font-size: 0.75rem;
  font-weight: 700;
  color: #475569;
}

.prod-title-name {
  font-size: 0.92rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 0.6rem;
  line-height: 1.35;
  height: 2.5rem;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.price-display-box {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.75rem;
}

.price-discounted {
  font-size: 1.15rem;
  font-weight: 900;
  color: #002d62;
}

.price-original-mini {
  font-size: 0.82rem;
  color: var(--text-muted);
  text-decoration: line-through;
}

.prod-sizes-row {
  display: flex;
  gap: 0.3rem;
  margin-bottom: 1.25rem;
  flex-wrap: wrap;
}

.size-mini-badge {
  background-color: #f8fafc;
  color: var(--text-secondary);
  font-size: 0.68rem;
  font-weight: 700;
  padding: 0.15rem 0.45rem;
  border-radius: 3px;
  border: 1px solid var(--glass-border);
}

.prod-footer-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
  border-top: 1px solid #f1f5f9;
  padding-top: 0.75rem;
}

.stock-status-tag-mini {
  font-size: 0.75rem;
  color: var(--color-success);
  font-weight: 700;
  display: flex;
  align-items: center;
}

.btn-add-cart-gofit {
  background-color: #002d62;
  color: #ffffff;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
  font-weight: 700;
  transition: all 0.2s ease;
  box-shadow: 0 2px 6px rgba(0, 45, 98, 0.15);
}

.btn-add-cart-gofit:hover {
  background-color: var(--accent-color);
  transform: scale(1.05);
}

/* Loader */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 6rem 2rem;
}

.spinner-blue {
  border: 3px solid rgba(0, 130, 195, 0.1);
  border-top: 3px solid var(--accent-color);
  border-radius: 50%;
  width: 40px;
  height: 40px;
  animation: spin 0.8s linear infinite;
  margin-bottom: 1rem;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* Empty State */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 5rem 2rem;
  background-color: var(--bg-secondary);
  border-radius: var(--border-radius-md);
  border: 1px solid var(--glass-border);
  text-align: center;
}

.empty-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.empty-state h3 {
  font-size: 1.25rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 0.5rem;
}

.empty-state p {
  color: var(--text-secondary);
  font-size: 0.9rem;
  margin-bottom: 1.5rem;
}

.btn-reset-gofit {
  background-color: var(--accent-color);
  color: #ffffff;
  font-weight: 700;
  padding: 0.75rem 1.5rem;
  border-radius: var(--border-radius-md);
  border: none;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.btn-reset-gofit:hover {
  background-color: var(--accent-hover);
}

/* Custom Toast Notification */
.custom-toast-notification {
  position: fixed;
  bottom: 30px;
  right: 30px;
  background-color: #0f172a;
  color: #ffffff;
  padding: 0.95rem 1.5rem;
  border-radius: 6px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.25);
  display: flex;
  align-items: center;
  gap: 0.75rem;
  z-index: 2000;
  border-left: 4px solid var(--accent-color);
}

.toast-success-icon {
  background-color: var(--accent-color);
  color: #ffffff;
  font-size: 0.72rem;
  font-weight: bold;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.toast-text {
  font-size: 0.85rem;
  font-weight: 700;
}

/* Slide-Fade transition */
.slide-fade-enter-active {
  transition: all 0.3s ease-out;
}

.slide-fade-leave-active {
  transition: all 0.2s cubic-bezier(1, 0.5, 0.8, 1);
}

.slide-fade-enter-from,
.slide-fade-leave-to {
  transform: translateY(20px);
  opacity: 0;
}

@media (max-width: 1024px) {
  .grid-products-gofit {
    grid-template-columns: repeat(2, 1fr);
  }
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

@media (max-width: 550px) {
  .grid-products-gofit {
    grid-template-columns: 1fr;
  }
}
</style>
