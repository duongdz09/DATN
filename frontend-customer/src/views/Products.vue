<template>
  <div class="products-page">
    <!-- Sidebar Filters -->
    <aside class="sidebar-filters">
      <div class="filter-header-row">
        <h3 class="filter-title">Bộ Lọc Tìm Kiếm</h3>
        <button @click="clearAllFilters" class="btn-clear-filters" v-if="hasActiveFilters">Xóa bộ lọc</button>
      </div>
      
      <!-- Lọc nhanh theo Từ khóa -->
      <div class="filter-section">
        <h4 class="filter-section-title">Từ khóa tìm kiếm</h4>
        <div class="sidebar-search-box-wrapper">
          <input 
            type="text" 
            v-model="searchQuery" 
            placeholder="Tìm tên, thương hiệu..." 
            class="sidebar-search-input-field"
            @input="handleSidebarSearch"
          />
          <button v-if="searchQuery" @click="clearSearch" class="btn-clear-search-sidebar" title="Xóa từ khóa">×</button>
        </div>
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

      <!-- Lọc theo Đối Tượng (Giới tính) -->
      <div class="filter-section">
        <h4 class="filter-section-title">Dành Cho</h4>
        <div class="filter-options">
          <label class="filter-checkbox-label">
            <input type="checkbox" v-model="selectedGenders" value="NAM" class="checkbox-input">
            Nam
          </label>
          <label class="filter-checkbox-label">
            <input type="checkbox" v-model="selectedGenders" value="NU" class="checkbox-input">
            Nữ
          </label>
          <label class="filter-checkbox-label">
            <input type="checkbox" v-model="selectedGenders" value="UNISEX" class="checkbox-input">
            Unisex (Nam & Nữ)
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
      <!-- Dynamic Category Banner Card -->
      <!-- Dynamic Category / Promotion Banner Card -->
      <div v-if="currentPromotion" class="category-banner-card promotion-banner-card" :style="{ background: 'linear-gradient(135deg, #0082c3 0%, #0f1e36 100%)' }">
        <div class="category-banner-overlay"></div>
        <div class="category-banner-content">
          <span class="category-banner-tag">🔥 SỰ KIỆN ƯU ĐÃI ĐẶC BIỆT</span>
          <h1 class="category-banner-title">{{ currentPromotion.tenChienDich.toUpperCase() }}</h1>
          <p class="category-banner-desc">
            Giảm trực tiếp <span class="promo-discount-badge" style="background: #ffea00; color: #0f1e36; padding: 2px 8px; border-radius: 4px; font-weight: bold; margin: 0 4px; font-size: 1.15rem;">{{ currentPromotion.giaTriGiam }}%</span> cho toàn bộ danh sách sản phẩm tham gia chương trình ưu đãi thể thao dưới đây.
          </p>
        </div>
      </div>
      <div v-else class="category-banner-card" :style="{ background: activeCategoryInfo.background }">
        <div class="category-banner-overlay"></div>
        <div class="category-banner-content">
          <span class="category-banner-tag">DANH MỤC SẢN PHẨM</span>
          <h1 class="category-banner-title">{{ activeCategoryInfo.title }}</h1>
          <p class="category-banner-desc">{{ activeCategoryInfo.description }}</p>
        </div>
      </div>

      <!-- Quick Filter Chips Row -->
      <div class="quick-filter-chips-row" v-if="!loading">
        <span class="quick-filter-title">Lọc nhanh:</span>
        <button 
          :class="['chip-btn', { active: showSaleOnly }]" 
          @click="toggleSaleChip"
        >
          🔥 Đang Giảm Giá
        </button>
        <button 
          :class="['chip-btn', { active: selectedPriceUnder3M }]" 
          @click="togglePriceUnder3M"
        >
          💰 Dưới 3 Triệu
        </button>
        <button 
          :class="['chip-btn', { active: isBrandSelectedByName('Nike') }]" 
          @click="toggleBrandChipByName('Nike')"
        >
          Nike
        </button>
        <button 
          :class="['chip-btn', { active: isBrandSelectedByName('Adidas') }]" 
          @click="toggleBrandChipByName('Adidas')"
        >
          Adidas
        </button>
      </div>

      <!-- Results Count Badge -->
      <div class="content-header-gofit-simple" v-if="!loading">
        <span class="results-count-badge">
          Tìm thấy <strong>{{ filteredProducts.length }}</strong> sản phẩm phù hợp
        </span>
        <div class="search-result-badge-row" v-if="searchQuery">
          <span class="badge-search-term">Từ khóa: {{ searchQuery }} <button @click="clearSearch" class="btn-clear-search-badge">×</button></span>
        </div>
      </div>
      
      <!-- Loading State: Skeleton Cards Grid -->
      <div v-if="loading" class="grid-products-gofit">
        <div v-for="n in 8" :key="n" class="skeleton-card">
          <div class="skeleton-img"></div>
          <div class="skeleton-info">
            <div class="skeleton-line short"></div>
            <div class="skeleton-line title"></div>
            <div class="skeleton-line medium"></div>
            <div class="skeleton-line price"></div>
            <div class="skeleton-line sizes"></div>
          </div>
        </div>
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
          <div class="prod-img-wrapper">
            <div class="prod-badges-stack">
              <span v-if="getProductPriceInfo(product).hasDiscount" class="prod-tag-sale">
                -{{ getProductPriceInfo(product).discountPercent }}%
              </span>
              <span v-if="isEcoDesign(product)" class="prod-tag-eco">
                🍃 Eco-design
              </span>
              <span v-if="isBestSeller(product)" class="prod-tag-bestseller">
                🔥 Bán Chạy
              </span>
            </div>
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
              <span class="price-discounted">{{ formatPrice(getProductPriceInfo(product).currentPrice) }}</span>
              <span v-if="getProductPriceInfo(product).hasDiscount" class="price-original-mini">
                {{ formatPrice(getProductPriceInfo(product).originalPrice) }}
              </span>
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

            <!-- Color indicator dots -->
            <div class="flat-colors-dots" style="margin-bottom: 0.65rem;">
              <span 
                v-for="color in getProductColors(product)" 
                :key="color.name" 
                class="color-dot-circle" 
                :style="{ backgroundColor: color.hex }" 
                :title="color.name"
              ></span>
            </div>

            <!-- Price and Add to Cart btn -->
            <div class="prod-footer-row">
              <span :class="['stock-status-tag-mini', getProductStockStatus(product).class]">
                {{ getProductStockStatus(product).text }}
              </span>
              <button 
                @click.stop="viewDetails(product.id)" 
                class="btn-add-cart-gofit"
                title="Xem chi tiết & chọn kích cỡ"
              >
                <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" style="display: block;">
                  <path d="M6 2L3 6v14a2 2 0 0 0 2 2h10" />
                  <path d="M16 10a4 4 0 0 1-8 0" />
                  <line x1="3" y1="6" x2="21" y2="6" />
                  <path d="M21 6v7" />
                  <line x1="18" y1="18" x2="22" y2="18" stroke-width="3" />
                  <line x1="20" y1="16" x2="20" y2="22" stroke-width="3" />
                </svg>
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
import { ref, computed, onMounted, onUnmounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import * as promotionService from '../services/promotionService';
import * as productService from '../services/productService';
import * as analyticsService from '../services/analyticsService';
import * as attributeService from '../services/attributeService';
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
const selectedGenders = ref([]);
const selectedSoles = ref([]);
const selectedMaterials = ref([]);
const selectedCollars = ref([]);
const selectedSizes = ref([]);
const selectedColors = ref([]);
const searchQuery = ref('');
const showSaleOnly = ref(false);
const selectedPriceUnder3M = ref(false);
const selectedPromotionId = ref(null);
const currentPromotion = ref(null);

const showToast = ref(false);
const toastMessage = ref('');
const topProductSoldIds = ref([]);

async function fetchPromotionDetails(id) {
  try {
    const response = await promotionService.getPromotion(id);
    const data = response?.data ? response.data : (response?.value ? response.value : response);
    currentPromotion.value = data || null;
  } catch (error) {
    console.error('Lỗi khi tải chi tiết chương trình khuyến mãi:', error);
  }
}

const availableSizes = ref([38, 39, 40, 41, 42, 43, 44, 45]);
const availableColors = ref([
  { name: 'Xanh Navy', hex: '#002D62' },
  { name: 'Đỏ', hex: '#ef4444' },
  { name: 'Đen', hex: '#0f172a' },
  { name: 'Trắng', hex: '#ffffff' },
  { name: 'Xám', hex: '#64748b' }
]);

const activeCategoryInfo = computed(() => {
  if (selectedCategories.value.length === 1) {
    const catId = selectedCategories.value[0];
    if (catId === 1) {
      return {
        title: 'GIÀY CHẠY BỘ CHUYÊN NGHIỆP',
        description: 'Bộ sưu tập giày chạy bộ chuyên nghiệp giúp bứt tốc mạnh mẽ, đệm khí nâng đỡ tối đa khớp xương và hoàn trả năng lượng tối ưu.',
        background: 'linear-gradient(135deg, #0b1329 0%, #002d62 100%)'
      };
    } else if (catId === 5) {
      return {
        title: 'GIÀY CHẠY TRAIL & ĐỊA HÌNH',
        description: 'Bất chấp mọi cung đường gồ ghề, dốc đá trơn trượt nhờ gai bám sâu đa hướng và lớp màng bảo hộ chống va đập mũi chân.',
        background: 'linear-gradient(135deg, #01241a 0%, #064e3b 100%)'
      };
    } else if (catId === 6) {
      return {
        title: 'GIÀY TẬP LUYỆN / FITNESS / GYM',
        description: 'Đế ngoài Flat-sole phẳng vững chãi, chống ma sát trượt tối ưu cho các động tác nâng tạ, Squat, HIIT cường độ cao.',
        background: 'linear-gradient(135deg, #25074d 0%, #4c1d95 100%)'
      };
    } else {
      const cat = (attributes.value?.categories || []).find(c => c && c.id === catId);
      return {
        title: cat && cat.name ? cat.name.toUpperCase() : 'DANH SÁCH GIÀY THỂ THAO',
        description: 'Các dòng sản phẩm giày chính hãng bền bỉ, hỗ trợ tập luyện tối đa hiệu suất vận động.',
        background: 'linear-gradient(135deg, #1e293b 0%, #334155 100%)'
      };
    }
  }
  return {
    title: 'DANH SÁCH GIÀY THỂ THAO',
    description: 'Khám phá tất cả các dòng giày thể thao cao cấp chính hãng từ Nike, Adidas, Puma, Biti\'s Hunter, Reebok và Salomon.',
    background: 'linear-gradient(135deg, #1e293b 0%, #334155 100%)'
  };
});

function isBrandSelectedByName(brandName) {
  if (!attributes.value || !Array.isArray(attributes.value.brands)) return false;
  const brand = attributes.value.brands.find(b => b && b.name && b.name.toLowerCase() === (brandName || '').toLowerCase());
  return brand ? selectedBrands.value.includes(brand.id) : false;
}

function toggleBrandChipByName(brandName) {
  if (!attributes.value || !Array.isArray(attributes.value.brands)) return;
  const brand = attributes.value.brands.find(b => b && b.name && b.name.toLowerCase() === (brandName || '').toLowerCase());
  if (brand) {
    const idx = selectedBrands.value.indexOf(brand.id);
    if (idx !== -1) {
      selectedBrands.value.splice(idx, 1);
    } else {
      selectedBrands.value.push(brand.id);
    }
  }
}

function toggleSaleChip() {
  showSaleOnly.value = !showSaleOnly.value;
}

function togglePriceUnder3M() {
  selectedPriceUnder3M.value = !selectedPriceUnder3M.value;
}

const hasActiveFilters = computed(() => {
  return selectedBrands.value.length > 0 ||
         selectedCategories.value.length > 0 ||
         selectedGenders.value.length > 0 ||
         selectedSoles.value.length > 0 ||
         selectedMaterials.value.length > 0 ||
         selectedCollars.value.length > 0 ||
         selectedSizes.value.length > 0 ||
         selectedColors.value.length > 0 ||
         searchQuery.value !== '' ||
         showSaleOnly.value ||
         selectedPriceUnder3M.value ||
         selectedPromotionId.value !== null;
});

function handleQueryParams() {
  selectedCategories.value = [];
  searchQuery.value = '';
  showSaleOnly.value = false;
  selectedPromotionId.value = null;
  currentPromotion.value = null;

  if (route.query.search) {
    const rawSearch = Array.isArray(route.query.search) 
      ? route.query.search[0] 
      : route.query.search;
    searchQuery.value = String(rawSearch || '')
      .replace(/<[^>]*>/g, '')
      .replace(/['"\\%;()]/g, '')
      .substring(0, 50)
      .trim();
  }
  if (route.query.category) {
    const catQuery = route.query.category.toString().trim();
    const catId = parseInt(catQuery);
    if (!isNaN(catId)) {
      selectedCategories.value = [catId];
    } else {
      const cleanQuery = catQuery.toLowerCase();
      const found = (attributes.value?.categories || []).find(c => 
        c && c.name && (
          c.name.toLowerCase().trim() === cleanQuery ||
          c.name.toLowerCase().replace(/[^a-z0-9]/g, '-') === cleanQuery
        )
      );
      if (found) {
        selectedCategories.value = [found.id];
      }
    }
  }
  if (route.query.sale) {
    showSaleOnly.value = route.query.sale === '1' || route.query.sale === 'true';
  }
  if (route.query.promotionId) {
    const promoId = parseInt(route.query.promotionId);
    if (!isNaN(promoId)) {
      selectedPromotionId.value = promoId;
      fetchPromotionDetails(promoId);
    }
  }
}

let stockPollInterval = null;

onMounted(async () => {
  await Promise.all([
    fetchAttributes(),
    fetchProducts(),
    fetchAnalytics()
  ]);
  handleQueryParams();

  // Cập nhật tồn kho sản phẩm real-time định kỳ mỗi 5 giây
  stockPollInterval = setInterval(async () => {
    try {
      const response = await productService.getProducts({ page: 0, size: 1000, status: 1 });
      let content = extractProductsFromResponse(response);
      if (content && content.length > 0) {
        products.value = content;
      }
    } catch (e) {
      console.warn('Lỗi khi cập nhật danh sách sản phẩm real-time:', e);
    }
  }, 5000);
});

onUnmounted(() => {
  if (stockPollInterval) clearInterval(stockPollInterval);
});

// Watch for query parameters changes from navigation
watch(() => route.query, () => {
  handleQueryParams();
}, { deep: true });

// Watch for real-time stock reservations to adjust variant stock counts in catalog
watch(
  [() => cartStore.totalReservedMap, () => cartStore.items, () => products.value],
  ([newMap, newItems, newProds]) => {
    if (!Array.isArray(products.value)) return;
    const map = newMap || {};
    const itemsList = newItems || [];
    products.value.forEach(product => {
      if (!product || !Array.isArray(product.bienTheList)) return;
      product.bienTheList.forEach(v => {
        if (!v) return;
        if (v.baseStock === undefined) {
          v.baseStock = v.soLuongTon;
        }
        const ownItem = Array.isArray(itemsList) ? itemsList.find(item => item && item.variantId == v.id) : null;
        const ownQty = ownItem ? ownItem.quantity : 0;
        const totalReserved = map[v.id] || 0;
        const reservedByOthers = Math.max(0, totalReserved - ownQty);
        v.soLuongTon = Math.max(0, v.baseStock - reservedByOthers);
      });
    });
  },
  { deep: true, immediate: true }
);

function extractProductsFromResponse(response) {
  if (!response) return [];
  if (Array.isArray(response)) return response;
  if (response.data) {
    if (Array.isArray(response.data.content)) return response.data.content;
    if (Array.isArray(response.data)) return response.data;
  }
  if (response.content && Array.isArray(response.content)) return response.content;
  if (response.value) {
    if (Array.isArray(response.value.content)) return response.value.content;
    if (Array.isArray(response.value)) return response.value;
  }
  return [];
}

async function fetchProducts(isBackground = false) {
  if (!isBackground && (!products.value || products.value.length === 0)) {
    loading.value = true;
  }
  try {
    const response = await productService.getProducts({ page: 0, size: 1000, status: 1 });
    const content = extractProductsFromResponse(response);
    if (Array.isArray(content)) {
      content.forEach(product => {
        if (product && Array.isArray(product.bienTheList)) {
          product.bienTheList.forEach(v => {
            if (v) v.baseStock = v.soLuongTon;
          });
        }
      });
      products.value = content;
    } else {
      products.value = [];
    }
  } catch (error) {
    console.error('Lỗi khi tải danh sách sản phẩm:', error);
    if (!products.value) products.value = [];
  } finally {
    loading.value = false;
  }
}

async function fetchAnalytics() {
  try {
    const response = await analyticsService.getAnalytics();
    const analyticsData = response?.data ? response.data : (response?.value ? response.value : (response || {}));
    if (analyticsData && Array.isArray(analyticsData.topProducts)) {
      topProductSoldIds.value = analyticsData.topProducts.map(tp => ({
        id: tp.productId,
        quantitySold: tp.quantitySold
      }));
    }
  } catch (error) {
    console.warn('Lỗi khi tải analytics:', error);
  }
}

function isBestSeller(product) {
  if (!product) return false;
  const soldObj = (topProductSoldIds.value || []).find(tp => tp.id === product.id);
  if (soldObj && soldObj.quantitySold > 0) {
    return true;
  }
  const hasAnySales = (topProductSoldIds.value || []).some(tp => tp.quantitySold > 0);
  if (!hasAnySales) {
    return product.id % 2 === 0;
  }
  return false;
}

function isEcoDesign(product) {
  if (!product) return false;
  const isEcoMaterial = product.idChatLieu === 2 || product.idChatLieu === 4 || 
                        (product.tenChatLieu && (product.tenChatLieu.toLowerCase().includes('canvas') || product.tenChatLieu.toLowerCase().includes('mesh')));
  const isEcoDesc = product.moTaChiTiet && (
    product.moTaChiTiet.toLowerCase().includes('sinh thái') || 
    product.moTaChiTiet.toLowerCase().includes('tái chế') || 
    product.moTaChiTiet.toLowerCase().includes('canvas') ||
    product.moTaChiTiet.toLowerCase().includes('mesh')
  );
  return isEcoMaterial || isEcoDesc;
}

async function fetchAttributes() {
  try {
    const response = await attributeService.getAllAttributes();
    const data = response?.data ? response.data : (response?.value ? response.value : (response || {}));
    attributes.value = {
      brands: Array.isArray(data.brands) ? data.brands : [],
      categories: Array.isArray(data.categories) ? data.categories : [],
      soles: Array.isArray(data.soles) ? data.soles : [],
      materials: Array.isArray(data.materials) ? data.materials : [],
      collars: Array.isArray(data.collars) ? data.collars : []
    };
    if (Array.isArray(data.sizes) && data.sizes.length > 0) {
      availableSizes.value = data.sizes.map(s => s.value).filter(v => v !== undefined).sort((a, b) => a - b);
    }
    if (Array.isArray(data.colors) && data.colors.length > 0) {
      availableColors.value = data.colors.map(c => ({ name: c.name || '', hex: c.hex || '#cccccc' }));
    }
  } catch (error) {
    console.error('Lỗi khi tải bộ lọc:', error);
  }
}

const filteredProducts = computed(() => {
  if (!Array.isArray(products.value)) return [];
  return products.value.filter(product => {
    if (!product) return false;

    // Promotion filter
    if (selectedPromotionId.value) {
      if (!currentPromotion.value || !Array.isArray(currentPromotion.value.variantIds)) {
        return false;
      }
      const hasMatchingVariant = Array.isArray(product.bienTheList) && product.bienTheList.some(v => 
        v && currentPromotion.value.variantIds.includes(v.id)
      );
      if (!hasMatchingVariant) return false;
    }

    const brandMatch = selectedBrands.value.length === 0 || selectedBrands.value.includes(product.idThuongHieu);
    const categoryMatch = selectedCategories.value.length === 0 || selectedCategories.value.includes(product.idDanhMuc);
    const genderMatch = selectedGenders.value.length === 0 || selectedGenders.value.includes(product.gioiTinh);
    const soleMatch = selectedSoles.value.length === 0 || selectedSoles.value.includes(product.idDeGiay);
    const materialMatch = selectedMaterials.value.length === 0 || selectedMaterials.value.includes(product.idChatLieu);
    const collarMatch = selectedCollars.value.length === 0 || selectedCollars.value.includes(product.idCoGiay);
    
    // Size match
    const sizeMatch = selectedSizes.value.length === 0 || 
      (Array.isArray(product.bienTheList) && product.bienTheList.some(v => v && selectedSizes.value.includes(v.giaTriKichCo) && v.soLuongTon > 0));
      
    // Color match
    const colorMatch = selectedColors.value.length === 0 || 
      (Array.isArray(product.bienTheList) && product.bienTheList.some(v => v && selectedColors.value.includes(v.tenMauSac) && v.soLuongTon > 0));
    
    // Search keyword match (diacritic-insensitive)
    const qClean = removeVietnameseTones((searchQuery.value || '').trim().toLowerCase());
    const searchMatch = !qClean || 
      (product.tenSanPham && removeVietnameseTones(product.tenSanPham.toLowerCase()).includes(qClean)) ||
      (product.tenThuongHieu && removeVietnameseTones(product.tenThuongHieu.toLowerCase()).includes(qClean)) ||
      (product.tenDanhMuc && removeVietnameseTones(product.tenDanhMuc.toLowerCase()).includes(qClean));

    // Sale match
    const saleInfo = getProductPriceInfo(product);
    const saleMatch = !showSaleOnly.value || saleInfo.hasDiscount;

    // Price under 3M match
    const priceMatch = !selectedPriceUnder3M.value || saleInfo.currentPrice <= 3000000;

    return brandMatch && categoryMatch && genderMatch && soleMatch && materialMatch && collarMatch && sizeMatch && colorMatch && searchMatch && saleMatch && priceMatch;
  });
});

function formatPrice(value) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value || 0);
}

function resolveImageUrl(url) {
  if (!url) return '/gofit_default_shoe.png';
  if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('data:')) {
    return url;
  }
  const cleanPath = url.startsWith('/') ? url : '/' + url;
  return 'http://localhost:8080' + cleanPath;
}

function removeVietnameseTones(str) {
  if (!str) return '';
  str = str.normalize("NFD").replace(/[\u0300-\u036f]/g, "");
  str = str.replace(/[đđ]/g, "d");
  str = str.replace(/[ĐĐ]/g, "D");
  return str;
}

function handleSidebarSearch() {
  if (searchQuery.value) {
    if (searchQuery.value.length > 50) {
      searchQuery.value = searchQuery.value.substring(0, 50);
      alert('Từ khóa tìm kiếm quá dài (tối đa 50 ký tự)!');
    }
    searchQuery.value = searchQuery.value
      .replace(/<[^>]*>/g, '')
      .replace(/['"\\%;()]/g, '');
  }
}

function getProductImage(product) {
  if (product && Array.isArray(product.hinhAnhList) && product.hinhAnhList.length > 0) {
    const main = product.hinhAnhList[0];
    if (main) {
      const url = typeof main === 'object' ? (main.duongDanAnh || main.url) : main;
      if (url) return resolveImageUrl(url);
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

function getProductPriceInfo(product) {
  if (!product || !Array.isArray(product.bienTheList) || product.bienTheList.length === 0) {
    return { hasDiscount: false, currentPrice: 1200000, originalPrice: 1200000, discountPercent: 0 };
  }
  
  let minVar = null;
  for (const v of product.bienTheList) {
    if (v && v.giaBan !== undefined && v.giaBan !== null) {
      if (!minVar || Number(v.giaBan) < Number(minVar.giaBan)) {
        minVar = v;
      }
    }
  }
  if (!minVar) {
    return { hasDiscount: false, currentPrice: 1200000, originalPrice: 1200000, discountPercent: 0 };
  }
  
  const currentPrice = Number(minVar.giaBan || 0);
  const rawOriginal = minVar.giaNiemYet && Number(minVar.giaNiemYet) > currentPrice ? Number(minVar.giaNiemYet) : currentPrice;
  const originalPrice = rawOriginal;
  const hasDiscount = originalPrice > currentPrice;
  const discountPercent = (hasDiscount && originalPrice > 0) ? Math.round((1 - currentPrice / originalPrice) * 100) : 0;
  
  return {
    hasDiscount,
    currentPrice,
    originalPrice,
    discountPercent
  };
}

function getUniqueSizes(product) {
  if (!product || !Array.isArray(product.bienTheList)) return [39, 40, 41, 42];
  const sizes = new Set();
  product.bienTheList.forEach(v => {
    if (v && v.giaTriKichCo && v.soLuongTon > 0) sizes.add(v.giaTriKichCo);
  });
  const res = Array.from(sizes).sort((a, b) => a - b);
  return res.length > 0 ? res.slice(0, 4) : [39, 40, 41, 42];
}

function getProductColors(product) {
  if (!product || !Array.isArray(product.bienTheList)) return [];
  const colorMap = new Map();
  product.bienTheList.forEach(v => {
    if (v && v.tenMauSac) {
      colorMap.set(v.tenMauSac, v.maHexMauSac || '#cccccc');
    }
  });
  return Array.from(colorMap.entries()).slice(0, 4).map(([name, hex]) => ({ name, hex }));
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

function getVariantImage(product, variant) {
  if (product && Array.isArray(product.hinhAnhList) && product.hinhAnhList.length > 0 && variant) {
    const specificImg = product.hinhAnhList.find(img => typeof img === 'object' && img && img.idMauSac == variant.idMauSac);
    if (specificImg) {
      return resolveImageUrl(specificImg.duongDanAnh || specificImg.url);
    }
  }
  return getProductImage(product);
}

function getProductStockStatus(product) {
  if (!product || !Array.isArray(product.bienTheList) || product.bienTheList.length === 0) {
    return { text: '❌ Hết hàng', class: 'outofstock' };
  }
  const totalPhysicalStock = product.bienTheList.reduce((sum, v) => sum + (v ? (v.soLuongTon || 0) : 0), 0);
  if (totalPhysicalStock <= 0) {
    return { text: '❌ Hết hàng', class: 'outofstock' };
  }
  const cartQty = (cartStore.items || [])
    .filter(item => item && item.id === product.id)
    .reduce((sum, item) => sum + (item.quantity || 0), 0);
  
  const availableStock = totalPhysicalStock - cartQty;
  if (availableStock <= 0) {
    return { text: '🛒 Đã thêm hết', class: 'allincart' };
  }
  if (availableStock <= 5) {
    return { text: `⚠️ Chỉ còn ${availableStock}`, class: 'lowstock' };
  }
  return { text: '📦 Sẵn hàng', class: 'instock' };
}

async function addToCartDirect(product) {
  let variant = null;
  if (product && Array.isArray(product.bienTheList) && product.bienTheList.length > 0) {
    // Tìm biến thể còn tồn kho khả dụng (tồn thực tế - giỏ hàng > 0)
    variant = product.bienTheList.find(v => {
      if (!v) return false;
      const existingInCart = (cartStore.items || []).find(item => item && item.variantId === v.id);
      const currentCartQty = existingInCart ? existingInCart.quantity : 0;
      return (v.soLuongTon - currentCartQty) > 0;
    });
    
    // Dự phòng nếu không tìm thấy biến thể nào còn tồn khả dụng
    if (!variant) {
      variant = product.bienTheList.find(v => v && v.soLuongTon > 0) || product.bienTheList[0];
    }
  }

  if (!variant) {
    triggerToast('Sản phẩm hiện đang hết hàng!');
    return;
  }

  // Kiểm tra số lượng đã thêm vào giỏ hàng
  const existingInCart = (cartStore.items || []).find(item => item && item.variantId === variant.id);
  const currentCartQty = existingInCart ? existingInCart.quantity : 0;
  if (currentCartQty >= variant.soLuongTon) {
    triggerToast(`⚠️ Bạn đã thêm tối đa số lượng tồn kho của sản phẩm này vào giỏ hàng!`);
    return;
  }

  cartStore.addToCart({
    id: product.id,
    variantId: variant.id,
    tenSanPham: `${product.tenSanPham} (Size: ${variant.giaTriKichCo} - Màu: ${variant.tenMauSac})`,
    giaBan: variant.giaBan,
    giaNiemYet: variant.giaNiemYet || variant.giaBan,
    maSku: variant.maSku,
    anhChinh: getVariantImage(product, variant),
    soLuongTon: variant.soLuongTon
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
  selectedGenders.value = [];
  selectedSoles.value = [];
  selectedMaterials.value = [];
  selectedCollars.value = [];
  selectedSizes.value = [];
  selectedColors.value = [];
  searchQuery.value = '';
  showSaleOnly.value = false;
  selectedPriceUnder3M.value = false;
  selectedPromotionId.value = null;
  currentPromotion.value = null;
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
  grid-template-columns: repeat(4, 1fr);
  gap: 1.25rem;
}

.product-card-gofit {
  background-color: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 4px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  cursor: pointer;
  transition: all 0.25s ease;
  position: relative;
}

.product-card-gofit:hover {
  border-color: var(--accent-color);
  box-shadow: 0 4px 15px rgba(0, 130, 195, 0.08);
}

.prod-img-wrapper {
  background-color: #f3f4f6;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  margin: 0.25rem;
  border-radius: 3px;
  border-bottom: none;
}

.prod-image-main {
  max-width: 85%;
  max-height: 85%;
  object-fit: contain;
  transition: transform 0.3s ease;
}

.product-card-gofit:hover .prod-image-main {
  transform: scale(1.06);
}

.prod-badges-stack {
  position: absolute;
  top: 8px;
  left: 8px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  align-items: flex-start;
  z-index: 10;
}

.prod-tag-sale {
  background-color: #ffea00;
  color: #0f1e36;
  font-size: 0.68rem;
  font-weight: 850;
  padding: 0.25rem 0.5rem;
  border-radius: 3px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.08);
}

.prod-tag-eco {
  background-color: #10b981;
  color: #ffffff;
  font-size: 0.65rem;
  font-weight: 700;
  padding: 0.2rem 0.45rem;
  border-radius: 3px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.08);
}

.prod-tag-bestseller {
  background-color: #ef4444;
  color: #ffffff;
  font-size: 0.65rem;
  font-weight: 700;
  padding: 0.2rem 0.45rem;
  border-radius: 3px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.08);
}

.flat-colors-dots {
  display: flex;
  gap: 4px;
  margin-bottom: 0.75rem;
}

.color-dot-circle {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  border: 1px solid #e5e7eb;
}

/* Skeleton Loading styles */
.skeleton-card {
  background-color: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 4px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  padding: 0.5rem;
}

.skeleton-img {
  background: linear-gradient(90deg, #f3f4f6 25%, #e5e7eb 50%, #f3f4f6 75%);
  background-size: 200% 100%;
  animation: loading-pulse 1.5s infinite;
  height: 200px;
  border-radius: 3px;
}

.skeleton-info {
  padding: 1rem;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.skeleton-line {
  background: linear-gradient(90deg, #f3f4f6 25%, #e5e7eb 50%, #f3f4f6 75%);
  background-size: 200% 100%;
  animation: loading-pulse 1.5s infinite;
  height: 12px;
  border-radius: 3px;
}

.skeleton-line.short {
  width: 40%;
}

.skeleton-line.title {
  height: 16px;
  width: 90%;
}

.skeleton-line.medium {
  width: 70%;
}

.skeleton-line.price {
  height: 18px;
  width: 50%;
}

.skeleton-line.sizes {
  height: 10px;
  width: 80%;
}

@keyframes loading-pulse {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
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
  font-weight: 700;
  display: flex;
  align-items: center;
}

.stock-status-tag-mini.instock {
  color: var(--color-success, #10b981);
}
.stock-status-tag-mini.lowstock {
  color: #f59e0b;
}
.stock-status-tag-mini.allincart {
  color: #3b82f6;
}
.stock-status-tag-mini.outofstock {
  color: #ef4444;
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
    grid-template-columns: repeat(3, 1fr);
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

@media (max-width: 768px) {
  .category-banner-card {
    padding: 1.5rem;
  }
  .category-banner-title {
    font-size: 1.4rem;
  }
  .category-banner-desc {
    font-size: 0.8rem;
  }
}

@media (max-width: 768px) {
  .grid-products-gofit {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 550px) {
  .grid-products-gofit {
    grid-template-columns: repeat(2, 1fr);
    gap: 0.75rem;
  }
}

/* Dynamic Category Banner */
.category-banner-card {
  position: relative;
  width: 100%;
  padding: 2.5rem;
  border-radius: var(--border-radius-lg);
  overflow: hidden;
  margin-bottom: 1.5rem;
  box-shadow: var(--glass-shadow);
  border: 1px solid var(--glass-border);
  display: flex;
  align-items: center;
  justify-content: flex-start;
  transition: background 0.3s ease;
}

.category-banner-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to right, rgba(0, 0, 0, 0.75) 0%, rgba(0, 0, 0, 0.2) 100%);
  z-index: 1;
}

.category-banner-content {
  position: relative;
  z-index: 2;
  color: #ffffff;
  max-width: 650px;
  text-align: left;
}

.category-banner-tag {
  font-size: 0.7rem;
  font-weight: 800;
  color: #38bdf8;
  letter-spacing: 1.5px;
  text-transform: uppercase;
  display: block;
  margin-bottom: 0.5rem;
}

.category-banner-title {
  font-size: 1.7rem;
  font-weight: 950;
  line-height: 1.2;
  margin-bottom: 0.6rem;
  color: #ffffff;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.category-banner-desc {
  font-size: 0.88rem;
  color: #e2e8f0;
  line-height: 1.5;
}

/* Quick Filter Chips Row */
.quick-filter-chips-row {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  flex-wrap: wrap;
  margin-bottom: 1.5rem;
  padding: 0.5rem 0;
}

.quick-filter-title {
  font-size: 0.82rem;
  font-weight: 800;
  color: #475569;
  text-transform: uppercase;
}

.chip-btn {
  background-color: #f1f5f9;
  border: 1px solid #e2e8f0;
  color: #475569;
  font-size: 0.82rem;
  font-weight: 750;
  padding: 0.5rem 1.15rem;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.2s ease;
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  outline: none;
}

.chip-btn:hover {
  background-color: #e2e8f0;
  color: #1e293b;
}

.chip-btn.active {
  background-color: var(--accent-color);
  border-color: var(--accent-color);
  color: #ffffff;
  box-shadow: 0 4px 10px rgba(0, 130, 195, 0.2);
}

/* Results simple header */
.content-header-gofit-simple {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.25rem;
  flex-wrap: wrap;
  gap: 1rem;
}

.results-count-badge {
  font-size: 0.82rem;
  color: #64748b;
  background-color: #f8fafc;
  padding: 0.4rem 0.85rem;
  border-radius: 4px;
  border: 1px solid #e2e8f0;
}
.sidebar-search-box-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.sidebar-search-input-field {
  width: 100%;
  padding: 0.55rem 2rem 0.55rem 0.75rem;
  font-size: 0.85rem;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-sm);
  background-color: var(--bg-secondary);
  color: var(--text-primary);
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.sidebar-search-input-field:focus {
  border-color: var(--accent-color);
  box-shadow: 0 0 0 3px rgba(0, 130, 195, 0.15);
  outline: none;
}

.btn-clear-search-sidebar {
  position: absolute;
  right: 0.5rem;
  background: none;
  border: none;
  color: var(--text-muted);
  font-size: 1.1rem;
  font-weight: bold;
  cursor: pointer;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-clear-search-sidebar:hover {
  color: var(--color-error);
}
</style>
