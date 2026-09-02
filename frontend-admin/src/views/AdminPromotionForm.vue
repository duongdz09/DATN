<template>
  <AdminLayout>
    <div class="admin-promo-form-page">
      <!-- Page Header -->
      <div class="page-header">
        <div>
          <h1 class="page-title">{{ isEdit ? 'Cập nhật Đợt Giảm Giá' : 'Thêm Đợt Giảm Giá Mới' }}</h1>
          <p class="page-subtitle">
            {{ isEdit ? 'Cập nhật thông tin chiến dịch và biến thể sản phẩm áp dụng chiết khấu' : 'Tạo chương trình khuyến mãi giảm giá trực tiếp theo % cho các biến thể giày' }}
          </p>
        </div>
        <router-link to="/admin/promotions" class="btn-secondary-admin">
          ← Quay lại danh sách
        </router-link>
      </div>

      <!-- Main Form Container -->
      <form @submit.prevent="savePromotion" class="form-container" v-if="!loadingInit">
        <!-- Error & Alert Banner -->
        <div v-if="errorMessage" class="error-banner">
          <span class="error-icon">⚠️</span>
          <span class="error-text">{{ errorMessage }}</span>
          <button type="button" class="close-error" @click="errorMessage = ''">&times;</button>
        </div>

        <div class="form-grid">
          <!-- CARD 1: Campaign Details -->
          <div class="form-card">
            <div class="card-header-bar">
              <span class="card-icon">🏷️</span>
              <h2 class="card-title">1. Thông tin đợt giảm giá</h2>
            </div>

            <div class="form-body">
              <div class="form-group">
                <label class="form-label required">Tên đợt giảm giá / chiến dịch</label>
                <input 
                  type="text" 
                  v-model="form.tenChienDich" 
                  placeholder="Ví dụ: Khuyến mãi Chào Hè 2026, Siêu Sale Black Friday..." 
                  class="form-input" 
                  :class="{'form-input-error': errors.tenChienDich}"
                  @input="errors.tenChienDich = ''"
                  required 
                />
                <span v-if="errors.tenChienDich" class="error-text-inline">{{ errors.tenChienDich }}</span>
              </div>

              <div class="form-row-two">
                <div class="form-group">
                  <label class="form-label required">Phần trăm giảm giá (%)</label>
                  <div class="discount-input-wrapper">
                    <input 
                      type="number" 
                      v-model.number="form.giaTriGiam" 
                      placeholder="Từ 1 - 100" 
                      min="1" 
                      max="100" 
                      class="form-input" 
                      :class="{'form-input-error': errors.giaTriGiam}"
                      @input="errors.giaTriGiam = ''"
                      required 
                    />
                    <span class="discount-preview-pill" v-if="form.giaTriGiam > 0">
                      -{{ form.giaTriGiam }}%
                    </span>
                  </div>
                  <span v-if="errors.giaTriGiam" class="error-text-inline">{{ errors.giaTriGiam }}</span>
                </div>

                <div class="form-group">
                  <label class="form-label">Trạng thái hoạt động</label>
                  <div class="status-toggle-wrapper">
                    <label class="switch">
                      <input type="checkbox" v-model="form.trangThaiActive" />
                      <span class="slider round"></span>
                    </label>
                    <span class="status-label-text" :class="form.trangThaiActive ? 'text-active' : 'text-inactive'">
                      {{ form.trangThaiActive ? '🟢 Đang áp dụng (Hoạt động)' : '⚪ Tạm dừng (Ẩn chiến dịch)' }}
                    </span>
                  </div>
                </div>
              </div>

              <div class="form-row-two">
                <div class="form-group">
                  <label class="form-label required">Thời gian bắt đầu</label>
                  <input 
                    type="datetime-local" 
                    v-model="form.ngayBatDau" 
                    class="form-input" 
                    :class="{'form-input-error': errors.ngayBatDau}"
                    @input="errors.ngayBatDau = ''"
                    required 
                  />
                  <span v-if="errors.ngayBatDau" class="error-text-inline">{{ errors.ngayBatDau }}</span>
                </div>

                <div class="form-group">
                  <label class="form-label required">Thời gian kết thúc</label>
                  <input 
                    type="datetime-local" 
                    v-model="form.ngayKetThuc" 
                    class="form-input" 
                    :class="{'form-input-error': errors.ngayKetThuc}"
                    @input="errors.ngayKetThuc = ''"
                    required 
                  />
                  <span v-if="errors.ngayKetThuc" class="error-text-inline">{{ errors.ngayKetThuc }}</span>
                </div>
              </div>

              <!-- Quick Time Presets -->
              <div class="time-presets-bar">
                <span class="preset-title">⚡ Chọn nhanh thời hạn kết thúc:</span>
                <div class="preset-buttons">
                  <button type="button" class="btn-preset" @click="setPresetDays(3)">3 ngày tới</button>
                  <button type="button" class="btn-preset" @click="setPresetDays(7)">7 ngày (1 tuần)</button>
                  <button type="button" class="btn-preset" @click="setPresetDays(15)">15 ngày</button>
                  <button type="button" class="btn-preset" @click="setPresetDays(30)">30 ngày (1 tháng)</button>
                </div>
              </div>
            </div>
          </div>

          <!-- CARD 2: Product & Variants Selection -->
          <div class="form-card">
            <div class="card-header-bar flex-between">
              <div class="header-left">
                <span class="card-icon">👟</span>
                <h2 class="card-title">2. Chọn biến thể sản phẩm áp dụng</h2>
              </div>
              <div class="header-right">
                <span class="selected-counter-badge" :class="{'badge-highlight': form.variantIds.length > 0}">
                  Đã chọn: <strong>{{ form.variantIds.length }}</strong> / {{ totalAvailableVariantsCount }} biến thể ({{ selectedProductsCount }} sản phẩm)
                </span>
              </div>
            </div>

            <div class="form-body">
              <!-- Filter & Search Toolbar -->
              <div class="variant-selection-toolbar">
                <div class="search-box">
                  <span class="search-icon-svg">
                    <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="#94a3b8" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                      <circle cx="11" cy="11" r="8"></circle>
                      <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
                    </svg>
                  </span>
                  <input 
                    type="text" 
                    v-model="productSearch" 
                    placeholder="Tìm nhanh theo tên sản phẩm, mã SKU..." 
                    class="form-input search-input"
                  />
                </div>

                <div class="filter-dropdowns">
                  <select v-model="selectedBrandFilter" class="form-select mini-select">
                    <option value="">Tất cả thương hiệu</option>
                    <option v-for="b in uniqueBrands" :key="b" :value="b">{{ b }}</option>
                  </select>

                  <select v-model="selectedCategoryFilter" class="form-select mini-select">
                    <option value="">Tất cả danh mục</option>
                    <option v-for="c in uniqueCategories" :key="c" :value="c">{{ c }}</option>
                  </select>
                </div>

                <div class="bulk-actions">
                  <button type="button" @click="selectAllFilteredVariants" class="btn-bulk-action select-all">
                    ✓ Chọn tất cả ({{ filteredVariantsCount }})
                  </button>
                  <button type="button" @click="clearAllVariants" class="btn-bulk-action clear-all">
                    ✕ Bỏ chọn tất cả
                  </button>
                  <button type="button" @click="toggleExpandAll" class="btn-bulk-action toggle-all">
                    {{ isAllExpanded ? '📁 Thu gọn tất cả' : '📂 Mở rộng tất cả' }}
                  </button>
                </div>
              </div>

              <!-- Product Groups Accordion List -->
              <div class="products-accordion-container">
                <div 
                  v-for="prod in filteredProducts" 
                  :key="prod.id" 
                  class="product-item-card"
                  :class="{
                    'has-selected-variants': isProductPartiallySelected(prod),
                    'is-expanded': expandedProducts.includes(prod.id)
                  }"
                >
                  <div class="product-item-header" @click="toggleProductExpanded(prod.id)">
                    <div class="prod-header-left">
                      <label class="prod-checkbox-wrapper" @click.stop>
                        <input 
                          type="checkbox" 
                          :checked="isAllVariantsSelectedForProduct(prod)" 
                          @change="toggleSelectProductVariants(prod)" 
                        />
                      </label>

                      <div class="prod-img-wrapper">
                        <img :src="getProductThumbnail(prod)" alt="Giày" class="prod-thumb" />
                      </div>

                      <div class="prod-meta-info">
                        <h4 class="prod-title">{{ prod.tenSanPham }}</h4>
                        <div class="prod-tags">
                          <span class="badge-brand" v-if="prod.tenThuongHieu">{{ prod.tenThuongHieu }}</span>
                          <span class="badge-cat" v-if="prod.tenDanhMuc">{{ prod.tenDanhMuc }}</span>
                          <span class="badge-var-count">{{ (prod.bienTheList || []).length }} biến thể</span>
                        </div>
                      </div>
                    </div>

                    <div class="prod-header-right">
                      <span class="prod-variants-selected-pill" v-if="getSelectedVariantsCountForProduct(prod) > 0">
                        Đã chọn {{ getSelectedVariantsCountForProduct(prod) }}/{{ (prod.bienTheList || []).length }}
                      </span>
                      <button 
                        type="button" 
                        class="btn-toggle-expand"
                        @click.stop="toggleProductExpanded(prod.id)"
                      >
                        {{ expandedProducts.includes(prod.id) ? 'Thu gọn ▲' : 'Xem biến thể ▼' }}
                      </button>
                    </div>
                  </div>

                  <!-- Expanded Variants Table -->
                  <div class="product-variants-table-wrapper" v-if="expandedProducts.includes(prod.id)">
                    <table class="variants-select-table">
                      <thead>
                        <tr>
                          <th class="col-check text-center">
                            <input 
                              type="checkbox" 
                              :checked="isAllVariantsSelectedForProduct(prod)" 
                              @change="toggleSelectProductVariants(prod)" 
                            />
                          </th>
                          <th>Mã SKU</th>
                          <th class="text-center">Kích cỡ</th>
                          <th class="text-center">Màu sắc</th>
                          <th class="text-right">Đơn giá gốc</th>
                          <th class="text-center">Mức giảm</th>
                          <th class="text-right">Giá sau giảm</th>
                          <th class="text-center">Tồn kho</th>
                          <th class="text-center">Trạng thái kho</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr 
                          v-for="v in prod.bienTheList" 
                          :key="v.id" 
                          :class="{'variant-selected-row': form.variantIds.includes(v.id)}"
                          @click="toggleVariantSelection(v.id)"
                        >
                          <td class="col-check text-center" @click.stop>
                            <input 
                              type="checkbox" 
                              :value="v.id" 
                              v-model="form.variantIds" 
                            />
                          </td>
                          <td class="font-bold sku-cell">{{ v.maSku }}</td>
                          <td class="text-center font-medium">Size {{ v.giaTriKichCo }}</td>
                          <td class="text-center">
                            <span class="color-badge-pill">
                              {{ v.tenMauSac }}
                            </span>
                          </td>
                          <td class="text-right text-line-through">{{ formatPrice(v.giaBan) }}</td>
                          <td class="text-center">
                            <span class="discount-pill-green" v-if="form.giaTriGiam > 0">
                              -{{ form.giaTriGiam }}%
                            </span>
                            <span class="text-muted" v-else>-0%</span>
                          </td>
                          <td class="text-right font-bold text-success-price">
                            {{ formatPrice(calculateDiscountedPrice(v.giaBan)) }}
                          </td>
                          <td class="text-center font-semibold">{{ v.soLuongTon }}</td>
                          <td class="text-center">
                            <span :class="['stock-badge', v.soLuongTon > 5 ? 'in-stock' : (v.soLuongTon > 0 ? 'low-stock' : 'out-stock')]">
                              {{ v.soLuongTon > 5 ? 'Còn hàng' : (v.soLuongTon > 0 ? 'Sắp hết' : 'Hết hàng') }}
                            </span>
                          </td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                </div>

                <div v-if="filteredProducts.length === 0" class="empty-products-notice">
                  <span class="empty-icon">👟</span>
                  <p>Không tìm thấy sản phẩm hoặc biến thể phù hợp với từ khóa tìm kiếm.</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Sticky Form Footer Actions -->
        <div class="form-footer-actions">
          <router-link to="/admin/promotions" class="btn-cancel-action">
            Hủy bỏ
          </router-link>
          <button type="submit" class="btn-submit-action" :disabled="saving">
            <span v-if="saving" class="spinner-small"></span>
            <span>{{ isEdit ? '💾 Cập nhật Đợt Giảm Giá' : '🚀 Đăng Đợt Giảm Giá' }}</span>
          </button>
        </div>
      </form>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import * as promotionService from '../services/promotionService';
import * as productService from '../services/productService';

const route = useRoute();
const router = useRouter();

const isEdit = computed(() => !!route.params.id);
const promoId = computed(() => route.params.id);

const loadingInit = ref(true);
const saving = ref(false);
const errorMessage = ref('');

const productsList = ref([]);
const expandedProducts = ref([]);
const productSearch = ref('');
const selectedBrandFilter = ref('');
const selectedCategoryFilter = ref('');

const form = ref({
  tenChienDich: '',
  giaTriGiam: 15,
  ngayBatDau: '',
  ngayKetThuc: '',
  trangThaiActive: true,
  variantIds: []
});

const errors = ref({
  tenChienDich: '',
  giaTriGiam: '',
  ngayBatDau: '',
  ngayKetThuc: ''
});

onMounted(async () => {
  loadingInit.value = true;
  try {
    await fetchProducts();
    
    if (isEdit.value) {
      await fetchPromotionDetail(promoId.value);
    } else {
      initDefaultCreateForm();
    }
  } catch (err) {
    console.error('Lỗi khi nạp dữ liệu đợt giảm giá:', err);
    errorMessage.value = 'Không thể tải dữ liệu. Vui lòng thử lại sau.';
  } finally {
    loadingInit.value = false;
  }
});

function initDefaultCreateForm() {
  const now = new Date();
  const future = new Date(now.getTime() + 7 * 24 * 60 * 60 * 1000); // 7 days ahead
  
  form.value = {
    tenChienDich: '',
    giaTriGiam: 15,
    ngayBatDau: formatForDateTimeInput(now),
    ngayKetThuc: formatForDateTimeInput(future),
    trangThaiActive: true,
    variantIds: []
  };
  
  // Expand first 3 products by default
  if (productsList.value.length > 0) {
    expandedProducts.value = productsList.value.slice(0, 3).map(p => p.id);
  }
}

async function fetchProducts() {
  try {
    const res = await productService.getProducts({ page: 0, size: 1000, _t: Date.now() });
    const resData = res.data || res.value || res;
    productsList.value = resData.content || (Array.isArray(resData) ? resData : []);
  } catch (err) {
    console.error('Lỗi nạp danh sách sản phẩm:', err);
  }
}

async function fetchPromotionDetail(id) {
  try {
    const res = await promotionService.getPromotion(id);
    const promo = res.data || res.value || res;
    if (promo) {
      form.value = {
        id: promo.id,
        tenChienDich: promo.tenChienDich,
        giaTriGiam: promo.giaTriGiam,
        ngayBatDau: formatForDateTimeInput(new Date(promo.ngayBatDau)),
        ngayKetThuc: formatForDateTimeInput(new Date(promo.ngayKetThuc)),
        trangThaiActive: promo.trangThai === 1,
        variantIds: [...(promo.variantIds || [])]
      };
      
      // Auto expand products that have selected variants
      const prodsToExpand = [];
      productsList.value.forEach(p => {
        if ((p.bienTheList || []).some(v => form.value.variantIds.includes(v.id))) {
          prodsToExpand.push(p.id);
        }
      });
      expandedProducts.value = prodsToExpand.length > 0 ? prodsToExpand : productsList.value.slice(0, 3).map(p => p.id);
    }
  } catch (err) {
    console.error('Lỗi nạp chi tiết đợt giảm giá:', err);
    errorMessage.value = 'Không tìm thấy đợt giảm giá cần chỉnh sửa.';
  }
}

function getProductThumbnail(prod) {
  if (!prod || !prod.hinhAnhList || prod.hinhAnhList.length === 0) {
    return '/gofit_default_shoe.png';
  }
  const mainImg = prod.hinhAnhList.find(img => img.laAnhChinh) || prod.hinhAnhList[0];
  const url = mainImg.duongDanAnh;
  if (!url) return '/gofit_default_shoe.png';
  if (url.startsWith('http')) return url;
  if (url.startsWith('/uploads')) return 'http://localhost:8080' + url;
  return 'http://localhost:8080/uploads/' + url;
}

// Preset button handlers
function setPresetDays(days) {
  const start = form.value.ngayBatDau ? new Date(form.value.ngayBatDau) : new Date();
  const future = new Date(start.getTime() + days * 24 * 60 * 60 * 1000);
  form.value.ngayKetThuc = formatForDateTimeInput(future);
}

// Formats date for <input type="datetime-local">
function formatForDateTimeInput(d) {
  if (!d || isNaN(d.getTime())) return '';
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  const hours = String(d.getHours()).padStart(2, '0');
  const mins = String(d.getMinutes()).padStart(2, '0');
  return `${year}-${month}-${day}T${hours}:${mins}`;
}

// Computed filter helpers
const uniqueBrands = computed(() => {
  const brands = new Set();
  productsList.value.forEach(p => {
    if (p.tenThuongHieu) brands.add(p.tenThuongHieu);
  });
  return Array.from(brands);
});

const uniqueCategories = computed(() => {
  const cats = new Set();
  productsList.value.forEach(p => {
    if (p.tenDanhMuc) cats.add(p.tenDanhMuc);
  });
  return Array.from(cats);
});

const filteredProducts = computed(() => {
  let list = productsList.value;
  
  if (selectedBrandFilter.value) {
    list = list.filter(p => p.tenThuongHieu === selectedBrandFilter.value);
  }
  
  if (selectedCategoryFilter.value) {
    list = list.filter(p => p.tenDanhMuc === selectedCategoryFilter.value);
  }
  
  if (productSearch.value && productSearch.value.trim()) {
    const kw = productSearch.value.trim().toLowerCase();
    list = list.filter(p => 
      (p.tenSanPham || '').toLowerCase().includes(kw) ||
      (p.maSanPham || '').toLowerCase().includes(kw) ||
      (p.bienTheList || []).some(v => (v.maSku || '').toLowerCase().includes(kw))
    );
  }
  
  return list;
});

const totalAvailableVariantsCount = computed(() => {
  return productsList.value.reduce((sum, p) => sum + (p.bienTheList || []).length, 0);
});

const filteredVariantsCount = computed(() => {
  return filteredProducts.value.reduce((sum, p) => sum + (p.bienTheList || []).length, 0);
});

const selectedProductsCount = computed(() => {
  return productsList.value.filter(p => 
    (p.bienTheList || []).some(v => form.value.variantIds.includes(v.id))
  ).length;
});

const isAllExpanded = computed(() => {
  if (filteredProducts.value.length === 0) return false;
  return filteredProducts.value.every(p => expandedProducts.value.includes(p.id));
});

function toggleExpandAll() {
  if (isAllExpanded.value) {
    expandedProducts.value = [];
  } else {
    expandedProducts.value = filteredProducts.value.map(p => p.id);
  }
}

// Selection helpers
function toggleProductExpanded(productId) {
  const idx = expandedProducts.value.indexOf(productId);
  if (idx > -1) {
    expandedProducts.value.splice(idx, 1);
  } else {
    expandedProducts.value.push(productId);
  }
}

function isProductPartiallySelected(prod) {
  const varIds = (prod.bienTheList || []).map(v => v.id);
  return varIds.some(id => form.value.variantIds.includes(id));
}

function getSelectedVariantsCountForProduct(prod) {
  const varIds = (prod.bienTheList || []).map(v => v.id);
  return varIds.filter(id => form.value.variantIds.includes(id)).length;
}

function isAllVariantsSelectedForProduct(prod) {
  const varIds = (prod.bienTheList || []).map(v => v.id);
  if (varIds.length === 0) return false;
  return varIds.every(id => form.value.variantIds.includes(id));
}

function toggleSelectProductVariants(prod) {
  const varIds = (prod.bienTheList || []).map(v => v.id);
  const allSelected = isAllVariantsSelectedForProduct(prod);
  
  if (allSelected) {
    form.value.variantIds = form.value.variantIds.filter(id => !varIds.includes(id));
  } else {
    varIds.forEach(id => {
      if (!form.value.variantIds.includes(id)) {
        form.value.variantIds.push(id);
      }
    });
  }
}

function toggleVariantSelection(variantId) {
  const idx = form.value.variantIds.indexOf(variantId);
  if (idx > -1) {
    form.value.variantIds.splice(idx, 1);
  } else {
    form.value.variantIds.push(variantId);
  }
}

function selectAllFilteredVariants() {
  filteredProducts.value.forEach(p => {
    (p.bienTheList || []).forEach(v => {
      if (!form.value.variantIds.includes(v.id)) {
        form.value.variantIds.push(v.id);
      }
    });
  });
}

function clearAllVariants() {
  form.value.variantIds = [];
}

function calculateDiscountedPrice(originalPrice) {
  if (!originalPrice) return 0;
  const discount = form.value.giaTriGiam || 0;
  return Math.round(originalPrice * (1 - discount / 100));
}

function formatPrice(val) {
  if (val === undefined || val === null) return '0đ';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
}

function broadcastPromotionChange() {
  try {
    const bc = new BroadcastChannel('promotion_channel');
    bc.postMessage({ type: 'PROMOTION_CHANGED' });
    bc.close();
  } catch (err) {
    console.error('Failed to broadcast promotion change:', err);
  }
}

// Validation and Save
async function savePromotion() {
  errorMessage.value = '';
  errors.value = { tenChienDich: '', giaTriGiam: '', ngayBatDau: '', ngayKetThuc: '' };
  
  if (!form.value.tenChienDich || !form.value.tenChienDich.trim()) {
    errors.value.tenChienDich = 'Vui lòng nhập tên đợt giảm giá!';
  }
  
  if (!form.value.giaTriGiam || form.value.giaTriGiam < 1 || form.value.giaTriGiam > 100) {
    errors.value.giaTriGiam = 'Mức giảm giá phải từ 1% đến 100%!';
  }
  
  if (!form.value.ngayBatDau) {
    errors.value.ngayBatDau = 'Vui lòng chọn thời gian bắt đầu!';
  }
  
  if (!form.value.ngayKetThuc) {
    errors.value.ngayKetThuc = 'Vui lòng chọn thời gian kết thúc!';
  }
  
  if (form.value.ngayBatDau && form.value.ngayKetThuc) {
    const start = new Date(form.value.ngayBatDau);
    const end = new Date(form.value.ngayKetThuc);
    if (end <= start) {
      errors.value.ngayKetThuc = 'Thời gian kết thúc phải diễn ra sau thời gian bắt đầu!';
    }
  }
  
  if (errors.value.tenChienDich || errors.value.giaTriGiam || errors.value.ngayBatDau || errors.value.ngayKetThuc) {
    errorMessage.value = 'Vui lòng kiểm tra và hoàn thành các trường bắt buộc!';
    window.scrollTo({ top: 0, behavior: 'smooth' });
    return;
  }
  
  if (!form.value.variantIds || form.value.variantIds.length === 0) {
    errorMessage.value = 'Vui lòng chọn ít nhất 1 biến thể sản phẩm để áp dụng đợt giảm giá!';
    window.scrollTo({ top: 300, behavior: 'smooth' });
    return;
  }
  
  saving.value = true;
  try {
    const payload = {
      tenChienDich: form.value.tenChienDich.trim(),
      giaTriGiam: form.value.giaTriGiam,
      ngayBatDau: form.value.ngayBatDau,
      ngayKetThuc: form.value.ngayKetThuc,
      trangThai: form.value.trangThaiActive ? 1 : 0,
      variantIds: form.value.variantIds
    };
    
    if (isEdit.value) {
      await promotionService.updatePromotion(promoId.value, payload);
      alert('Cập nhật đợt giảm giá thành công!');
    } else {
      await promotionService.createPromotion(payload);
      alert('Tạo đợt giảm giá mới thành công!');
    }
    
    broadcastPromotionChange();
    router.push('/admin/promotions');
  } catch (error) {
    console.error('Lỗi khi lưu đợt giảm giá:', error);
    if (error.response && error.response.data && error.response.data.message) {
      errorMessage.value = `Lỗi hệ thống: ${error.response.data.message}`;
    } else if (error.response && error.response.data) {
      errorMessage.value = `Lỗi hệ thống: ${error.response.data}`;
    } else {
      errorMessage.value = 'Có lỗi xảy ra khi lưu đợt giảm giá. Vui lòng thử lại.';
    }
  } finally {
    saving.value = false;
  }
}
</script>

<style scoped>
.admin-promo-form-page {
  padding: 1.5rem 2rem 5rem 2rem;
  background-color: #f8fafc;
  min-height: calc(100vh - 64px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.page-title {
  font-size: 1.5rem;
  font-weight: 800;
  color: #0f172a;
  margin: 0;
}

.page-subtitle {
  font-size: 0.88rem;
  color: #64748b;
  margin: 0.25rem 0 0 0;
}

.btn-secondary-admin {
  display: inline-flex;
  align-items: center;
  padding: 0.6rem 1.25rem;
  background-color: #ffffff;
  color: #475569;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-weight: 600;
  text-decoration: none;
  font-size: 0.88rem;
  transition: all 0.2s ease;
}

.btn-secondary-admin:hover {
  background-color: #f1f5f9;
  border-color: #94a3b8;
}

.error-banner {
  background-color: #fee2e2;
  border: 1px solid #f87171;
  color: #991b1b;
  padding: 0.85rem 1.25rem;
  border-radius: 10px;
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 1.5rem;
  font-weight: 600;
}

.close-error {
  margin-left: auto;
  background: none;
  border: none;
  font-size: 1.3rem;
  color: #991b1b;
  cursor: pointer;
}

.form-grid {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form-card {
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  border: 1px solid #e2e8f0;
  overflow: hidden;
}

.card-header-bar {
  padding: 1.25rem 1.5rem;
  background-color: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.card-header-bar.flex-between {
  justify-content: space-between;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.card-icon {
  font-size: 1.25rem;
}

.card-title {
  font-size: 1.1rem;
  font-weight: 700;
  color: #0f172a;
  margin: 0;
}

.selected-counter-badge {
  background-color: #f1f5f9;
  color: #475569;
  padding: 0.4rem 0.85rem;
  border-radius: 20px;
  font-size: 0.82rem;
  font-weight: 600;
  border: 1px solid #e2e8f0;
  transition: all 0.2s ease;
}

.selected-counter-badge.badge-highlight {
  background-color: #ecfdf5;
  color: #059669;
  border-color: #a7f3d0;
}

.form-body {
  padding: 1.5rem;
}

.form-group {
  margin-bottom: 1.25rem;
}

.form-row-two {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
}

.form-label {
  display: block;
  font-size: 0.88rem;
  font-weight: 700;
  color: #334155;
  margin-bottom: 0.4rem;
}

.form-label.required::after {
  content: ' *';
  color: #ef4444;
}

.form-input, .form-select {
  width: 100%;
  height: 42px;
  padding: 0.5rem 0.9rem;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 0.9rem;
  color: #0f172a;
  background-color: #ffffff;
  outline: none;
  box-sizing: border-box;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.form-input:focus, .form-select:focus {
  border-color: #0082c3;
  box-shadow: 0 0 0 3px rgba(0, 130, 195, 0.15);
}

.form-input-error {
  border-color: #ef4444 !important;
}

.error-text-inline {
  color: #ef4444;
  font-size: 0.78rem;
  font-weight: 600;
  margin-top: 0.25rem;
  display: block;
}

.discount-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.discount-preview-pill {
  position: absolute;
  right: 10px;
  background-color: #ef4444;
  color: #ffffff;
  font-weight: 800;
  font-size: 0.8rem;
  padding: 0.2rem 0.6rem;
  border-radius: 6px;
}

.status-toggle-wrapper {
  display: flex;
  align-items: center;
  gap: 1rem;
  height: 42px;
}

.switch {
  position: relative;
  display: inline-block;
  width: 48px;
  height: 24px;
}

.switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

.slider {
  position: absolute;
  cursor: pointer;
  top: 0; left: 0; right: 0; bottom: 0;
  background-color: #cbd5e1;
  transition: 0.3s;
}

.slider.round {
  border-radius: 34px;
}

.slider.round:before {
  position: absolute;
  content: "";
  height: 18px; width: 18px;
  left: 3px; bottom: 3px;
  background-color: white;
  transition: 0.3s;
  border-radius: 50%;
}

input:checked + .slider {
  background-color: #10b981;
}

input:checked + .slider:before {
  transform: translateX(24px);
}

.status-label-text {
  font-size: 0.88rem;
  font-weight: 700;
}

.text-active {
  color: #059669;
}

.text-inactive {
  color: #94a3b8;
}

.time-presets-bar {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-top: 0.5rem;
  padding: 0.75rem 1rem;
  background-color: #f8fafc;
  border-radius: 8px;
  border: 1px dashed #cbd5e1;
  flex-wrap: wrap;
}

.preset-title {
  font-size: 0.82rem;
  font-weight: 600;
  color: #64748b;
}

.preset-buttons {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.btn-preset {
  background: #ffffff;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0.35rem 0.75rem;
  font-size: 0.8rem;
  font-weight: 600;
  color: #334155;
  cursor: pointer;
  transition: all 0.15s ease;
}

.btn-preset:hover {
  background: #0082c3;
  color: #ffffff;
  border-color: #0082c3;
}

/* Card 2: Toolbar */
.variant-selection-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
  margin-bottom: 1.25rem;
  flex-wrap: wrap;
  background-color: #f8fafc;
  padding: 0.85rem 1rem;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.search-box {
  flex: 1;
  min-width: 240px;
  position: relative;
  display: flex;
  align-items: center;
}

.search-box .search-icon-svg {
  position: absolute;
  left: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  pointer-events: none;
  z-index: 2;
  color: #94a3b8;
}

.search-box .search-input {
  height: 40px !important;
  padding-left: 2.65rem !important; /* 42px left padding prevents any overlap with icon */
  padding-right: 0.9rem !important;
  font-size: 0.875rem;
}

.filter-dropdowns {
  display: flex;
  gap: 0.5rem;
}

.mini-select {
  height: 40px !important;
  width: auto;
  min-width: 150px;
  padding: 0.4rem 0.75rem;
  font-size: 0.85rem;
}

.bulk-actions {
  display: flex;
  gap: 0.5rem;
}

.btn-bulk-action {
  height: 40px;
  padding: 0 0.9rem;
  font-size: 0.82rem;
  font-weight: 700;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s ease;
  display: inline-flex;
  align-items: center;
}

.btn-bulk-action.select-all {
  background-color: #e0f2fe;
  color: #0284c7;
  border: 1px solid #bae6fd;
}

.btn-bulk-action.select-all:hover {
  background-color: #0284c7;
  color: #ffffff;
}

.btn-bulk-action.clear-all {
  background-color: #ffffff;
  color: #64748b;
  border: 1px solid #cbd5e1;
}

.btn-bulk-action.clear-all:hover {
  background-color: #fee2e2;
  color: #ef4444;
  border-color: #fca5a5;
}

.btn-bulk-action.toggle-all {
  background-color: #ffffff;
  color: #334155;
  border: 1px solid #cbd5e1;
}

.btn-bulk-action.toggle-all:hover {
  background-color: #f1f5f9;
}

/* Accordion Products Container */
.products-accordion-container {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  max-height: 700px;
  overflow-y: auto;
  padding-right: 0.35rem;
}

.product-item-card {
  flex-shrink: 0;
  width: 100%;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  background-color: #ffffff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
  display: flex;
  flex-direction: column;
}

.product-item-card:hover {
  border-color: #cbd5e1;
}

.product-item-card.has-selected-variants {
  border-color: #0284c7;
  box-shadow: 0 2px 8px rgba(2, 132, 199, 0.15);
}

.product-item-header {
  padding: 0.9rem 1.25rem;
  background-color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  cursor: pointer;
  border-bottom: 1px solid transparent;
  user-select: none;
}

.product-item-card.is-expanded .product-item-header {
  border-bottom-color: #e2e8f0;
  background-color: #fafbfc;
}

.prod-header-left {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.prod-checkbox-wrapper {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.prod-checkbox-wrapper input {
  width: 18px;
  height: 18px;
  cursor: pointer;
}

.prod-img-wrapper {
  width: 48px;
  height: 48px;
  border-radius: 6px;
  border: 1px solid #e2e8f0;
  overflow: hidden;
  background-color: #f8fafc;
  flex-shrink: 0;
}

.prod-thumb {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.prod-meta-info {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.prod-title {
  font-size: 0.98rem;
  font-weight: 700;
  color: #0f172a;
  margin: 0;
}

.prod-tags {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.badge-brand {
  font-size: 0.72rem;
  font-weight: 700;
  background-color: #f1f5f9;
  color: #475569;
  padding: 0.15rem 0.5rem;
  border-radius: 4px;
}

.badge-cat {
  font-size: 0.72rem;
  color: #64748b;
}

.badge-var-count {
  font-size: 0.72rem;
  background-color: #f0fdf4;
  color: #16a34a;
  border: 1px solid #bbf7d0;
  padding: 0.15rem 0.5rem;
  border-radius: 4px;
  font-weight: 700;
}

.prod-header-right {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.prod-variants-selected-pill {
  font-size: 0.78rem;
  font-weight: 700;
  background-color: #ecfdf5;
  color: #059669;
  border: 1px solid #a7f3d0;
  padding: 0.3rem 0.75rem;
  border-radius: 20px;
}

.btn-toggle-expand {
  background: #ffffff;
  border: 1px solid #cbd5e1;
  padding: 0.45rem 0.85rem;
  border-radius: 6px;
  font-size: 0.78rem;
  font-weight: 600;
  color: #475569;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-toggle-expand:hover {
  background-color: #f1f5f9;
  color: #0f172a;
  border-color: #94a3b8;
}

/* Variants Table */
.product-variants-table-wrapper {
  padding: 1rem 1.25rem 1.25rem 1.25rem;
  background-color: #f8fafc;
}

.variants-select-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.85rem;
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  overflow: hidden;
}

.variants-select-table th {
  padding: 0.75rem 0.85rem;
  color: #475569;
  font-weight: 700;
  border-bottom: 1px solid #e2e8f0;
  background-color: #f1f5f9;
  font-size: 0.8rem;
}

.variants-select-table td {
  padding: 0.8rem 0.85rem;
  border-bottom: 1px solid #f1f5f9;
  vertical-align: middle;
}

.variants-select-table tbody tr:last-child td {
  border-bottom: none;
}

.variants-select-table tbody tr {
  cursor: pointer;
  transition: background-color 0.15s ease;
}

.variants-select-table tbody tr:hover {
  background-color: #f0f9ff;
}

.variant-selected-row {
  background-color: #e0f2fe !important;
}

.col-check {
  width: 44px;
}

.col-check input {
  cursor: pointer;
  width: 17px;
  height: 17px;
}

.sku-cell {
  color: #0f172a;
  font-family: monospace;
  font-size: 0.88rem;
}

.color-badge-pill {
  background-color: #f1f5f9;
  border: 1px solid #cbd5e1;
  padding: 0.2rem 0.6rem;
  border-radius: 12px;
  font-weight: 600;
  font-size: 0.78rem;
}

.text-line-through {
  text-decoration: line-through;
  color: #94a3b8;
}

.discount-pill-green {
  background-color: #dcfce7;
  color: #15803d;
  font-weight: 800;
  padding: 0.2rem 0.55rem;
  border-radius: 4px;
  font-size: 0.78rem;
}

.text-success-price {
  color: #10b981;
  font-size: 0.92rem;
}

.stock-badge {
  font-size: 0.75rem;
  font-weight: 700;
  padding: 0.2rem 0.55rem;
  border-radius: 12px;
}

.stock-badge.in-stock {
  background-color: #dcfce7;
  color: #15803d;
}

.stock-badge.low-stock {
  background-color: #fef3c7;
  color: #b45309;
}

.stock-badge.out-stock {
  background-color: #fee2e2;
  color: #b91c1c;
}

.empty-products-notice {
  text-align: center;
  padding: 3rem 1rem;
  color: #64748b;
}

.empty-icon {
  font-size: 2.5rem;
  display: block;
  margin-bottom: 0.5rem;
}

/* Footer Actions */
.form-footer-actions {
  position: sticky;
  bottom: 0;
  background-color: #ffffff;
  padding: 1rem 2rem;
  border-top: 1px solid #e2e8f0;
  box-shadow: 0 -4px 12px rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin: 2rem -2rem -5rem -2rem;
  z-index: 10;
}

.btn-cancel-action {
  padding: 0.75rem 1.75rem;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  background-color: #ffffff;
  color: #475569;
  font-weight: 700;
  font-size: 0.9rem;
  text-decoration: none;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-cancel-action:hover {
  background-color: #f1f5f9;
}

.btn-submit-action {
  padding: 0.75rem 2rem;
  border: none;
  border-radius: 8px;
  background: linear-gradient(135deg, #0082c3 0%, #005691 100%);
  color: #ffffff;
  font-weight: 800;
  font-size: 0.95rem;
  cursor: pointer;
  box-shadow: 0 4px 14px rgba(0, 130, 195, 0.4);
  transition: all 0.2s ease;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
}

.btn-submit-action:hover:not(:disabled) {
  background: linear-gradient(135deg, #0096e0 0%, #0066aa 100%);
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(0, 130, 195, 0.5);
}

.btn-submit-action:disabled {
  background: #cbd5e1;
  cursor: not-allowed;
  box-shadow: none;
}

.spinner-small {
  width: 18px;
  height: 18px;
  border: 2.5px solid rgba(255, 255, 255, 0.3);
  border-top-color: #ffffff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>
