<template>
  <AdminLayout>
    <div class="admin-promotions-page">
      <!-- Filter Card Section ("Bộ lọc") -->
      <div class="card-panel filter-panel">
        <div class="card-header">
          <div class="card-title-group">
            <span class="filter-icon-svg">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="#475569" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3"></polygon>
              </svg>
            </span>
            <h2 class="card-title">Bộ lọc</h2>
          </div>
        </div>

        <div class="filter-grid">
          <!-- Input Tìm kiếm -->
          <div class="filter-item flex-1">
            <label class="filter-label">Tìm kiếm</label>
            <div class="search-input-wrapper">
              <span class="search-icon-svg">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="#94a3b8" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <circle cx="11" cy="11" r="8"></circle>
                  <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
                </svg>
              </span>
              <input 
                type="text" 
                v-model="filters.keyword" 
                @input="handleSearch" 
                placeholder="Tìm theo tên chiến dịch, mã SKU, tên giày..." 
                class="form-control input-with-icon"
              />
            </div>
          </div>

          <!-- Select Trạng thái -->
          <div class="filter-item">
            <label class="filter-label">Trạng thái</label>
            <div class="select-wrapper">
              <select v-model="filters.status" @change="handleFilterChange" class="form-control select-control">
                <option value="all">Tất cả trạng thái</option>
                <option value="active">Đang hoạt động</option>
                <option value="upcoming">Sắp diễn ra</option>
                <option value="expired">Hết hạn</option>
                <option value="inactive">Đã tạm dừng</option>
              </select>
            </div>
          </div>

          <!-- Select Mức giảm giá -->
          <div class="filter-item">
            <label class="filter-label">Mức giảm giá</label>
            <div class="select-wrapper">
              <select v-model="filters.discountRange" @change="handleFilterChange" class="form-control select-control">
                <option value="all">Tất cả mức giảm</option>
                <option value="1-10">Dưới 10%</option>
                <option value="10-20">10% - 20%</option>
                <option value="20-30">20% - 30%</option>
                <option value="30-50">30% - 50%</option>
                <option value="50-100">Trên 50%</option>
              </select>
            </div>
          </div>

          <!-- Input Ngày bắt đầu -->
          <div class="filter-item">
            <label class="filter-label">Từ ngày</label>
            <div class="date-input-wrapper">
              <input 
                type="date" 
                v-model="filters.startDate" 
                @change="handleFilterChange" 
                class="form-control"
              />
              <span class="date-icon-svg">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="#94a3b8" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect>
                  <line x1="16" y1="2" x2="16" y2="6"></line>
                  <line x1="8" y1="2" x2="8" y2="6"></line>
                  <line x1="3" y1="10" x2="21" y2="10"></line>
                </svg>
              </span>
            </div>
          </div>

          <!-- Input Ngày kết thúc -->
          <div class="filter-item">
            <label class="filter-label">Đến ngày</label>
            <div class="date-input-wrapper">
              <input 
                type="date" 
                v-model="filters.endDate" 
                @change="handleFilterChange" 
                class="form-control"
              />
              <span class="date-icon-svg">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="#94a3b8" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect>
                  <line x1="16" y1="2" x2="16" y2="6"></line>
                  <line x1="8" y1="2" x2="8" y2="6"></line>
                  <line x1="3" y1="10" x2="21" y2="10"></line>
                </svg>
              </span>
            </div>
          </div>

          <!-- Filter Action Buttons -->
          <div class="filter-actions-group">
            <button type="button" @click="resetFilters" class="btn btn-outline-danger btn-filter-action" title="Xóa tất cả các bộ lọc">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8"></path>
                <path d="M3 3v5h5"></path>
              </svg>
              Đặt lại
            </button>

            <router-link to="/admin/promotions/new" class="btn btn-outline-rose btn-filter-action" title="Thêm đợt giảm giá mới">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="12" y1="5" x2="12" y2="19"></line>
                <line x1="5" y1="12" x2="19" y2="12"></line>
              </svg>
              Thêm mới
            </router-link>
          </div>
        </div>
      </div>

      <!-- Main Promotions Panel ("Danh sách đợt giảm giá") -->
      <div class="card-panel table-panel">
        <div class="panel-header-row">
          <div class="card-title-group">
            <span class="panel-icon-svg">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"></path>
                <line x1="7" y1="7" x2="7.01" y2="7"></line>
              </svg>
            </span>
            <h2 class="card-title">Danh sách đợt giảm giá</h2>
          </div>
        </div>

        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải danh sách đợt giảm giá...</p>
        </div>

        <div v-else class="table-wrapper">
          <table class="promotions-table">
            <thead>
              <tr>
                <th class="col-expand"></th>
                <th class="col-id">STT</th>
                <th>CHIẾN DỊCH GIẢM GIÁ</th>
                <th class="col-discount text-center">% GIẢM</th>
                <th>THỜI GIAN HIỆU LỰC</th>
                <th class="col-status text-center">TRẠNG THÁI</th>
                <th class="col-actions text-center">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <template v-for="(p, index) in filteredPromotions" :key="p.id">
                <tr class="promo-row">
                  <td class="col-expand-cell">
                    <button @click="toggleExpand(p.id)" class="btn-expand" type="button" :title="expandedPromoIds.includes(p.id) ? 'Thu gọn chi tiết' : 'Xem biến thể áp dụng'">
                      <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2.5" :style="{ transform: expandedPromoIds.includes(p.id) ? 'rotate(90deg)' : 'rotate(0deg)', transition: 'transform 0.2s ease' }">
                        <polyline points="9 18 15 12 9 6"></polyline>
                      </svg>
                    </button>
                  </td>
                  <td class="col-stt-val">{{ pageIndex * pageSize + index + 1 }}</td>
                  <td>
                    <div class="campaign-cell">
                      <div class="campaign-name font-bold text-dark">{{ p.tenChienDich }}</div>
                      <div class="campaign-products text-muted text-xs">
                        <span class="badge-count" v-if="p.variantNames && p.variantNames.length > 0">
                          Áp dụng: 
                          <span 
                            v-for="(name, idx) in p.variantNames.slice(0, 2)" 
                            :key="idx" 
                            class="product-name-badge"
                          >
                            {{ name }}
                          </span>
                          <span v-if="p.variantNames.length > 2" class="more-badge" :title="p.variantNames.join(', ')">
                            +{{ p.variantNames.length - 2 }} biến thể khác
                          </span>
                        </span>
                        <span v-else class="text-danger-custom font-semibold">Không có biến thể nào được áp dụng</span>
                      </div>
                    </div>
                  </td>
                  <td class="text-center">
                    <span class="discount-badge-rose">-{{ p.giaTriGiam }}%</span>
                  </td>
                  <td>
                    <div class="time-range">
                      <div class="time-item"><span class="time-lbl">Bắt đầu:</span> {{ formatDateTime(p.ngayBatDau) }}</div>
                      <div class="time-item"><span class="time-lbl">Kết thúc:</span> {{ formatDateTime(p.ngayKetThuc) }}</div>
                    </div>
                  </td>
                  <td class="text-center">
                    <div class="status-cell justify-center">
                      <label class="switch">
                        <input 
                          type="checkbox" 
                          :checked="p.trangThai === 1" 
                          @change="togglePromotionStatus(p)"
                        />
                        <span class="slider round"></span>
                      </label>
                      <span :class="['status-pill', getStatusClass(p)]">
                        {{ getStatusText(p) }}
                      </span>
                    </div>
                  </td>
                  <td class="col-actions-cell text-center">
                    <router-link :to="`/admin/promotions/${p.id}/edit`" class="btn-action-round edit" title="Sửa chiến dịch">
                      <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#2563eb" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                        <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                      </svg>
                    </router-link>
                    <button @click="deletePromotion(p.id)" class="btn-action-round delete" title="Xóa chiến dịch">
                      <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <polyline points="3 6 5 6 21 6"></polyline>
                        <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                        <line x1="10" y1="11" x2="10" y2="17"></line>
                        <line x1="14" y1="11" x2="14" y2="17"></line>
                      </svg>
                    </button>
                  </td>
                </tr>
                <tr v-if="expandedPromoIds.includes(p.id)" class="expand-row">
                  <td colspan="7">
                    <div class="promotion-details-accordion">
                      <div class="accordion-header-info">
                        <h4 class="details-title font-bold text-dark">📋 Chi tiết đợt giảm giá chi tiết sản phẩm:</h4>
                        <div class="promo-quick-stats">
                          <span class="stat-badge-info">Sản phẩm áp dụng: <strong>{{ getPromotionProductsGrouped(p).length }}</strong></span>
                          <span class="stat-badge-info">Tổng biến thể: <strong>{{ p.variantIds.length }}</strong></span>
                        </div>
                      </div>

                      <div class="grouped-products-list">
                        <div v-for="gp in getPromotionProductsGrouped(p)" :key="gp.id" class="grouped-product-card">
                          <div class="grouped-product-header">
                            <span class="g-prod-icon">👟</span>
                            <div class="g-prod-info">
                              <router-link 
                                :to="`/admin/products?keyword=${encodeURIComponent(gp.tenSanPham)}`" 
                                class="g-prod-name font-bold text-dark gp-link-back" 
                                title="Nhấn để xem chi tiết sản phẩm này trong danh sách sản phẩm"
                                style="color: #0284c7; text-decoration: none;"
                              >
                                {{ gp.tenSanPham }}
                              </router-link>
                              <span class="g-prod-brand badge-brand-mini">{{ gp.tenThuongHieu || 'Không có thương hiệu' }}</span>
                              <span class="g-prod-cat text-muted text-xs">{{ gp.tenDanhMuc || 'Giày thể thao' }}</span>
                            </div>
                          </div>
                          
                          <div class="grouped-variants-table-wrapper">
                            <table class="grouped-variants-table">
                              <thead>
                                <tr>
                                  <th>Mã SKU</th>
                                  <th class="text-center">Kích cỡ</th>
                                  <th class="text-center">Màu sắc</th>
                                  <th class="text-right">Giá niêm yết</th>
                                  <th class="text-center">Chiết khấu</th>
                                  <th class="text-right">Giá khuyến mại</th>
                                  <th class="text-center">Tồn kho</th>
                                  <th class="text-center">Trạng thái kho</th>
                                </tr>
                              </thead>
                              <tbody>
                                <tr v-for="v in gp.variants" :key="v.id">
                                  <td class="font-bold text-dark code-font">{{ v.maSku }}</td>
                                  <td class="text-center">Size {{ v.giaTriKichCo }}</td>
                                  <td class="text-center">{{ v.tenMauSac }}</td>
                                  <td class="text-right text-line-through">{{ formatPrice(v.giaBan) }}</td>
                                  <td class="text-center"><span class="discount-pill">-{{ p.giaTriGiam }}%</span></td>
                                  <td class="text-right font-bold text-success">{{ formatPrice(v.giaKhuyenMai) }}</td>
                                  <td class="text-center font-semibold">{{ v.soLuongTon }}</td>
                                  <td class="text-center">
                                    <span :class="['stock-status-badge', v.soLuongTon > 5 ? 'in-stock' : (v.soLuongTon > 0 ? 'low-stock' : 'out-of-stock')]">
                                      {{ v.soLuongTon > 5 ? 'Còn hàng' : (v.soLuongTon > 0 ? 'Sắp hết' : 'Hết hàng') }}
                                    </span>
                                  </td>
                                </tr>
                              </tbody>
                            </table>
                          </div>
                        </div>
                        <div v-if="getPromotionProductsGrouped(p).length === 0" class="no-applied-products text-muted text-center py-3">
                          Không tìm thấy chi tiết sản phẩm nào được áp dụng đợt giảm giá này.
                        </div>
                      </div>
                    </div>
                  </td>
                </tr>
              </template>
              <tr v-if="filteredPromotions.length === 0">
                <td colspan="7" class="empty-row">
                  <div class="empty-state">
                    <span class="empty-icon-svg">
                      <svg viewBox="0 0 24 24" width="40" height="40" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"></path>
                        <line x1="7" y1="7" x2="7.01" y2="7"></line>
                      </svg>
                    </span>
                    <p>Không tìm thấy đợt giảm giá nào phù hợp với bộ lọc.</p>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <!-- Pagination & Controls Footer -->
          <div class="table-pagination-footer">
            <div class="pagination-left">
              <span class="total-info">Tổng số: <strong>{{ totalElements }}</strong> đợt giảm giá</span>
              <div class="page-size-selector">
                <label class="text-muted">Hiển thị:</label>
                <select v-model="pageSize" @change="handlePageSizeChange" class="select-pagesize">
                  <option :value="5">5 / trang</option>
                  <option :value="10">10 / trang</option>
                  <option :value="20">20 / trang</option>
                  <option :value="50">50 / trang</option>
                </select>
              </div>
            </div>

            <div class="pagination-right">
              <button 
                :disabled="pageIndex === 0" 
                @click="goToPage(pageIndex - 1)" 
                class="pg-btn" 
                title="Trang trước"
              >
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="15 18 9 12 15 6"></polyline>
                </svg>
              </button>

              <span class="pg-number">Trang {{ pageIndex + 1 }} / {{ totalPages || 1 }}</span>

              <button 
                :disabled="pageIndex >= totalPages - 1" 
                @click="goToPage(pageIndex + 1)" 
                class="pg-btn" 
                title="Trang sau"
              >
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="9 18 15 12 9 6"></polyline>
                </svg>
              </button>

              <button @click="fetchPromotions" class="pg-btn refresh-btn" title="Tải lại dữ liệu">
                <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M21.5 2v6h-6M21.34 15.57a10 10 0 1 1-.57-8.38l5.67-5.67"></path>
                </svg>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, onActivated, onBeforeUnmount, computed, watch } from 'vue';
import { useRoute } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import * as promotionService from '../services/promotionService';
import * as productService from '../services/productService';

const route = useRoute();
let promoBcChannel = null;

// State variables
const promotions = ref([]);
const productsList = ref([]);
const totalPages = ref(0);
const totalElements = ref(0);
const pageIndex = ref(0);
const pageSize = ref(10);
const loading = ref(true);
const saving = ref(false);
const expandedPromoIds = ref([]); // accordion expanded IDs

const filters = ref({
  keyword: '',
  status: 'all',
  discountRange: 'all',
  startDate: '',
  endDate: ''
});

// Modal state
const showModal = ref(false);
const isEdit = ref(false);
const selectedPromoId = ref(null);
const modalError = ref('');
const form = ref({
  tenChienDich: '',
  giaTriGiam: null,
  ngayBatDau: '',
  ngayKetThuc: '',
  trangThaiActive: true,
  variantIds: []
});
const productSearch = ref('');

let searchTimeout = null;

function reloadData() {
  if (route.query.keyword) {
    filters.value.keyword = route.query.keyword;
  }
  fetchPromotions();
  fetchProducts();
}

onMounted(() => {
  reloadData();

  try {
    promoBcChannel = new BroadcastChannel('promotion_channel');
    promoBcChannel.onmessage = (event) => {
      reloadData();
    };
  } catch (err) {
    console.warn('BroadcastChannel error:', err);
  }
});

// Auto reload data when returning to cached view in keep-alive
onActivated(() => {
  reloadData();
});

onBeforeUnmount(() => {
  if (promoBcChannel) {
    promoBcChannel.close();
  }
});

watch(() => route.query.keyword, (newKeyword) => {
  filters.value.keyword = newKeyword || '';
  pageIndex.value = 0;
  fetchPromotions();
});

// Fetch Promotions List from API
async function fetchPromotions() {
  loading.value = true;
  try {
    const params = {
      page: pageIndex.value,
      size: pageSize.value
    };
    if (filters.value.keyword && filters.value.keyword.trim()) params.keyword = filters.value.keyword.trim();
    if (filters.value.status && filters.value.status !== 'all') params.status = filters.value.status;
    if (filters.value.startDate) params.startDate = filters.value.startDate + 'T00:00:00';
    if (filters.value.endDate) params.endDate = filters.value.endDate + 'T23:59:59';

    const response = await promotionService.getPromotions(params);
    const resData = response.data || response.value || response;
    promotions.value = resData.content || [];
    totalPages.value = resData.totalPages || 0;
    totalElements.value = resData.totalElements || 0;
  } catch (error) {
    console.error('Lỗi khi nạp danh sách đợt giảm giá:', error);
  } finally {
    loading.value = false;
  }
}

function handleFilterChange() {
  pageIndex.value = 0;
  fetchPromotions();
}

function handlePageSizeChange() {
  pageIndex.value = 0;
  fetchPromotions();
}

// Reset filters to default state
function resetFilters() {
  filters.value = {
    keyword: '',
    status: 'all',
    discountRange: 'all',
    startDate: '',
    endDate: ''
  };
  pageIndex.value = 0;
  fetchPromotions();
}

// Filter promotions list on frontend based on select
const filteredPromotions = computed(() => {
  let list = promotions.value || [];
  if (filters.value.discountRange && filters.value.discountRange !== 'all') {
    const [min, max] = filters.value.discountRange.split('-').map(Number);
    list = list.filter(p => p.giaTriGiam >= min && p.giaTriGiam <= max);
  }
  return list;
});

// Fetch all active products for the selector grid
async function fetchProducts() {
  try {
    // Load products list (we get active products - state 1)
    const response = await productService.getProducts({ page: 0, size: 1000, status: 1 });
    productsList.value = response.value ? response.value.content : (response.data ? response.data.content : []);
  } catch (error) {
    console.error('Lỗi khi tải danh sách sản phẩm:', error);
  }
}

// Toggle accordion row
function toggleExpand(id) {
  if (expandedPromoIds.value.includes(id)) {
    expandedPromoIds.value = expandedPromoIds.value.filter(item => item !== id);
  } else {
    expandedPromoIds.value.push(id);
  }
}

// Get detailed product variants mapped with discount value
function getPromotionVariants(promo) {
  if (!promo.variantIds || promo.variantIds.length === 0) return [];
  const list = [];
  productsList.value.forEach(prod => {
    (prod.bienTheList || []).forEach(variant => {
      if (promo.variantIds.includes(variant.id)) {
        list.push({
          id: variant.id,
          maSku: variant.maSku,
          tenSanPham: prod.tenSanPham,
          giaTriKichCo: variant.giaTriKichCo,
          tenMauSac: variant.tenMauSac,
          giaBan: variant.giaBan,
          giaKhuyenMai: variant.giaBan * (1 - promo.giaTriGiam / 100),
          soLuongTon: variant.soLuongTon
        });
      }
    });
  });
  return list;
}

// Group promotion variants by product for clearer display
function getPromotionProductsGrouped(promo) {
  if (!promo.variantIds || promo.variantIds.length === 0) return [];
  const grouped = [];
  productsList.value.forEach(prod => {
    const appliedVariants = [];
    (prod.bienTheList || []).forEach(v => {
      if (promo.variantIds.includes(v.id)) {
        appliedVariants.push({
          id: v.id,
          maSku: v.maSku,
          giaTriKichCo: v.giaTriKichCo,
          tenMauSac: v.tenMauSac,
          giaBan: v.giaBan,
          giaKhuyenMai: v.giaBan * (1 - promo.giaTriGiam / 100),
          soLuongTon: v.soLuongTon
        });
      }
    });
    if (appliedVariants.length > 0) {
      grouped.push({
        id: prod.id,
        tenSanPham: prod.tenSanPham,
        tenDanhMuc: prod.tenDanhMuc,
        tenThuongHieu: prod.tenThuongHieu,
        variants: appliedVariants
      });
    }
  });
  return grouped;
}

// Products selection computed filter
const filteredProducts = computed(() => {
  if (!productSearch.value) return productsList.value;
  const kw = productSearch.value.toLowerCase();
  return productsList.value.filter(p => 
    p.tenSanPham.toLowerCase().includes(kw) ||
    (p.bienTheList || []).some(v => v.maSku.toLowerCase().includes(kw))
  );
});

// Selector buttons helpers
function selectAllVariants() {
  const ids = [];
  filteredProducts.value.forEach(p => {
    (p.bienTheList || []).forEach(v => ids.push(v.id));
  });
  form.value.variantIds = ids;
}

function clearAllVariants() {
  form.value.variantIds = [];
}

function toggleSelectProductVariants(prod) {
  const varIds = (prod.bienTheList || []).map(v => v.id);
  const allSelected = varIds.every(id => form.value.variantIds.includes(id));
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

function isAllVariantsSelectedForProduct(prod) {
  const varIds = (prod.bienTheList || []).map(v => v.id);
  if (varIds.length === 0) return false;
  return varIds.every(id => form.value.variantIds.includes(id));
}

function formatPrice(val) {
  if (val === undefined || val === null) return '0đ';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
}

// Handle debounced search input
function handleSearch() {
  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    pageIndex.value = 0;
    fetchPromotions();
  }, 400);
}

function goToPage(pIdx) {
  pageIndex.value = pIdx;
  fetchPromotions();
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

// Toggle promotion status quickly via slider
async function togglePromotionStatus(promo) {
  try {
    const originalStatus = promo.trangThai;
    const newStatus = originalStatus === 1 ? 0 : 1;
    
    // Save updated status to backend
    await promotionService.updatePromotion(promo.id, {
      tenChienDich: promo.tenChienDich,
      giaTriGiam: promo.giaTriGiam,
      ngayBatDau: promo.ngayBatDau,
      ngayKetThuc: promo.ngayKetThuc,
      trangThai: newStatus,
      variantIds: promo.variantIds || []
    });
    
    promo.trangThai = newStatus;

    
    // Broadcast status change to POS in real-time
    broadcastPromotionChange();
  } catch (error) {
    console.error('Lỗi chuyển đổi trạng thái giảm giá:', error);
    alert('Không thể cập nhật trạng thái đợt giảm giá.');
  }
}

// Modal handling
function openCreateModal() {
  isEdit.value = false;
  selectedPromoId.value = null;
  modalError.value = '';
  productSearch.value = filters.value.keyword || '';
  
  // Set default times: start is today, end is today + 30 days
  const now = new Date();
  const future = new Date(now.getTime() + 30 * 24 * 60 * 60 * 1000);
  
  form.value = {
    tenChienDich: '',
    giaTriGiam: null,
    ngayBatDau: formatForDateTimeInput(now),
    ngayKetThuc: formatForDateTimeInput(future),
    trangThaiActive: true,
    variantIds: []
  };
  
  showModal.value = true;
}

// Open Edit Modal
function openEditModal(promo) {
  isEdit.value = true;
  selectedPromoId.value = promo.id;
  modalError.value = '';
  productSearch.value = '';
  
  form.value = {
    id: promo.id,
    tenChienDich: promo.tenChienDich,
    giaTriGiam: promo.giaTriGiam,
    ngayBatDau: formatForDateTimeInput(new Date(promo.ngayBatDau)),
    ngayKetThuc: formatForDateTimeInput(new Date(promo.ngayKetThuc)),
    trangThaiActive: promo.trangThai === 1,
    variantIds: [...(promo.variantIds || [])]
  };
  
  showModal.value = true;
}

function closeModal() {
  showModal.value = false;
  form.value = {
    tenChienDich: '',
    giaTriGiam: null,
    ngayBatDau: '',
    ngayKetThuc: '',
    trangThaiActive: true,
    variantIds: []
  };
  modalError.value = '';
}

// Submit Create/Edit
async function submitForm() {
  modalError.value = '';
  
  // Validation checks
  if (form.value.giaTriGiam < 1 || form.value.giaTriGiam > 100) {
    modalError.value = 'Giá trị phần trăm giảm giá phải nằm trong khoảng 1% đến 100%';
    return;
  }
  
  const start = new Date(form.value.ngayBatDau);
  const end = new Date(form.value.ngayKetThuc);
  if (end <= start) {
    modalError.value = 'Thời gian kết thúc phải diễn ra sau thời gian bắt đầu';
    return;
  }
  
  if (!form.value.variantIds || form.value.variantIds.length === 0) {
    modalError.value = 'Vui lòng chọn ít nhất 1 biến thể sản phẩm áp dụng cho chiến dịch này';
    return;
  }
  
  saving.value = true;
  
  // Form request fields matching Backend DTO
  const requestPayload = {
    tenChienDich: form.value.tenChienDich,
    giaTriGiam: form.value.giaTriGiam,
    ngayBatDau: formatToIsoString(form.value.ngayBatDau),
    ngayKetThuc: formatToIsoString(form.value.ngayKetThuc),
    trangThai: form.value.trangThaiActive ? 1 : 0,
    variantIds: form.value.variantIds
  };
  
  try {
    if (isEdit.value) {
      await promotionService.updatePromotion(selectedPromoId.value, requestPayload);
      alert('Cập nhật đợt giảm giá thành công!');
    } else {
      await promotionService.createPromotion(requestPayload);
      alert('Thêm mới đợt giảm giá thành công!');
    }
    
    closeModal();
    fetchPromotions();
    
    // Broadcast promotion update to POS in real-time
    broadcastPromotionChange();
  } catch (error) {
    console.error('Lỗi khi lưu đợt giảm giá:', error);
    if (error.response && error.response.data && error.response.data.message) {
      modalError.value = error.response.data.message;
    } else {
      modalError.value = 'Lỗi kết nối hoặc đợt giảm giá không hợp lệ. Vui lòng kiểm tra lại.';
    }
  } finally {
    saving.value = false;
  }
}

// Delete Campaign
async function deletePromotion(id) {
  if (confirm('Bạn có chắc chắn muốn xóa đợt giảm giá này không? Sản phẩm liên quan sẽ không còn được áp dụng mức giảm giá này nữa.')) {
    try {
      await promotionService.deletePromotion(id);
      fetchPromotions();
      alert('Đã xóa đợt giảm giá thành công.');
      
      // Broadcast promotion deletion to POS in real-time
      broadcastPromotionChange();
    } catch (error) {
      console.error('Lỗi khi xóa đợt giảm giá:', error);
      alert('Không thể xóa đợt giảm giá này. Có thể chiến dịch đã được liên kết với hóa đơn lịch sử.');
    }
  }
}

// Dynamic display state logic
function getStatusText(p) {
  if (p.trangThai !== 1) return 'Đã tạm khóa';
  const now = new Date();
  if (now < new Date(p.ngayBatDau)) return 'Sắp diễn ra';
  if (now > new Date(p.ngayKetThuc)) return 'Đã hết hạn';
  return 'Đang hoạt động';
}

function getStatusClass(p) {
  if (p.trangThai !== 1) return 'locked';
  const now = new Date();
  if (now < new Date(p.ngayBatDau)) return 'upcoming';
  if (now > new Date(p.ngayKetThuc)) return 'expired';
  return 'active';
}

import { formatDateTime } from '../utils/format';

function formatForDateTimeInput(date) {
  const pad = (n) => String(n).padStart(2, '0');
  const yyyy = date.getFullYear();
  const MM = pad(date.getMonth() + 1);
  const dd = pad(date.getDate());
  const hh = pad(date.getHours());
  const mm = pad(date.getMinutes());
  return `${yyyy}-${MM}-${dd}T${hh}:${mm}`;
}

function formatToIsoString(dateTimeStr) {
  if (!dateTimeStr) return '';
  return dateTimeStr + ':00'; // Make it yyyy-MM-ddTHH:mm:ss for backend
}
</script>

<style scoped>
.admin-promotions-page {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  padding-bottom: 2rem;
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
  color: #1e293b;
}

/* Card Panel Base Styling */
.card-panel {
  background: #ffffff;
  border-radius: 14px;
  box-shadow: 0 4px 20px -2px rgba(0, 0, 0, 0.04), 0 2px 6px -1px rgba(0, 0, 0, 0.02);
  border: 1px solid #f1f5f9;
  padding: 1.25rem 1.5rem;
}

.card-header, .panel-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.25rem;
}

.card-title-group {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.filter-icon-svg, .panel-icon-svg {
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.card-title {
  font-size: 1.1rem;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

/* Filter Grid & Inputs */
.filter-grid {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 1rem;
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  min-width: 170px;
}

.filter-item.flex-1 {
  flex: 1;
  min-width: 250px;
}

.filter-label {
  font-size: 0.85rem;
  font-weight: 500;
  color: #64748b;
}

.form-control {
  width: 100%;
  padding: 0.6rem 0.85rem;
  font-size: 0.875rem;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background-color: #ffffff;
  color: #0f172a;
  transition: all 0.2s ease;
  outline: none;
}

.form-control:focus {
  border-color: #f43f5e;
  box-shadow: 0 0 0 3px rgba(244, 63, 94, 0.12);
}

.search-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  width: 100%;
}

.search-input-wrapper .search-icon-svg {
  position: absolute;
  left: 0.85rem;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  align-items: center;
  justify-content: center;
  pointer-events: none;
  z-index: 2;
}

.search-input-wrapper input.form-control,
.search-input-wrapper .input-with-icon {
  padding-left: 2.6rem !important;
}

.date-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  width: 100%;
}

.date-input-wrapper input[type="date"],
.date-input-wrapper .form-control {
  padding-right: 2.4rem !important;
}

.date-input-wrapper .date-icon-svg {
  position: absolute;
  right: 0.85rem;
  top: 50%;
  transform: translateY(-50%);
  pointer-events: none;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2;
}

.select-wrapper {
  position: relative;
}

.filter-actions-group {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-left: auto;
}

.btn-filter-action {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  padding: 0.58rem 1.1rem;
  font-size: 0.875rem;
  font-weight: 500;
  border-radius: 8px;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s ease;
  background: transparent;
}

.btn-outline-danger {
  border: 1px solid #fecdd3;
  color: #e11d48;
}

.btn-outline-danger:hover {
  background-color: #fff1f2;
}

.btn-outline-rose {
  border: 1px solid #fecdd3;
  color: #e11d48;
}

.btn-outline-rose:hover {
  background-color: #fff1f2;
}

/* Promotions Table */
.table-wrapper {
  overflow-x: auto;
}

.promotions-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}

.promotions-table th {
  padding: 0.85rem 0.9rem;
  font-size: 0.825rem;
  font-weight: 600;
  color: #64748b;
  border-bottom: 2px solid #f1f5f9;
  white-space: nowrap;
}

.promotions-table td {
  padding: 0.9rem;
  font-size: 0.875rem;
  color: #334155;
  border-bottom: 1px solid #f8fafc;
  vertical-align: middle;
}

.promo-row:hover td {
  background-color: #f8fafc;
}

.col-stt-val {
  font-weight: 500;
  color: #94a3b8;
}

.campaign-cell {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.campaign-name {
  font-size: 0.9rem;
  color: #0f172a;
}

.campaign-products {
  font-size: 0.75rem;
}

.product-name-badge {
  display: inline-block;
  background-color: #eef2f6;
  color: #475569;
  padding: 0.15rem 0.4rem;
  border-radius: 4px;
  font-size: 0.7rem;
  font-weight: 600;
  margin-right: 0.3rem;
  border: 1px solid #e2e8f0;
}

.more-badge {
  display: inline-block;
  background-color: #e0e7ff;
  color: #4f46e5;
  padding: 0.15rem 0.4rem;
  border-radius: 4px;
  font-size: 0.7rem;
  font-weight: 700;
  cursor: help;
}

.text-danger-custom {
  color: #ef4444;
}

.discount-badge-rose {
  display: inline-block;
  background-color: #fee2e2;
  color: #ef4444;
  padding: 0.25rem 0.6rem;
  border-radius: 99px;
  font-weight: 800;
  font-size: 0.85rem;
  letter-spacing: 0.3px;
}

.time-range {
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
  font-size: 0.8rem;
  color: #475569;
}

.time-lbl {
  font-weight: 600;
  color: #94a3b8;
  margin-right: 0.2rem;
}

.status-cell {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.justify-center {
  justify-content: center;
}

/* Switch styling */
.switch {
  position: relative;
  display: inline-block;
  width: 32px;
  height: 18px;
  vertical-align: middle;
  flex-shrink: 0;
}

.switch input { 
  opacity: 0;
  width: 0;
  height: 0;
}

.slider {
  position: absolute;
  cursor: pointer;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #cbd5e1;
  transition: .2s;
}

.slider:before {
  position: absolute;
  content: "";
  height: 12px;
  width: 12px;
  left: 3px;
  bottom: 3px;
  background-color: white;
  transition: .2s;
}

input:checked + .slider {
  background-color: #22c55e;
}

input:checked + .slider:before {
  transform: translateX(14px);
}

.slider.round {
  border-radius: 34px;
}

.slider.round:before {
  border-radius: 50%;
}

/* Status Pills */
.status-pill {
  display: inline-block;
  padding: 0.25rem 0.7rem;
  font-size: 0.78rem;
  font-weight: 600;
  border-radius: 20px;
  white-space: nowrap;
}

.st-completed {
  background-color: #dcfce7;
  color: #15803d;
}

.st-pending {
  background-color: #fef9c3;
  color: #a16207;
}

.st-confirmed {
  background-color: #e0f2fe;
  color: #0369a1;
}

.st-shipping {
  background-color: #dbeafe;
  color: #1d4ed8;
}

.st-cancelled {
  background-color: #fee2e2;
  color: #b91c1c;
}

.st-refund {
  background-color: #f1f5f9;
  color: #475569;
}

/* Action Buttons */
.btn-action-round {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 1px solid #e2e8f0;
  background: #ffffff;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  margin: 0 2px;
}

.btn-action-round:hover {
  background-color: #f1f5f9;
  border-color: #cbd5e1;
}

.btn-expand {
  background: none;
  border: none;
  color: #64748b;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 4px;
  border-radius: 4px;
  transition: all 0.2s ease;
}

.btn-expand:hover {
  color: #0f172a;
  background-color: #f1f5f9;
}

/* Empty state */
.empty-row {
  padding: 3rem 1rem !important;
  text-align: center;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0.75rem;
  color: #94a3b8;
  font-size: 0.9rem;
}

/* Pagination Footer */
.table-pagination-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 1.25rem;
  margin-top: 0.5rem;
  border-top: 1px solid #f1f5f9;
}

.pagination-left {
  display: flex;
  align-items: center;
  gap: 1.25rem;
  font-size: 0.875rem;
}

.page-size-selector {
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.select-pagesize {
  padding: 0.3rem 0.5rem;
  border-radius: 6px;
  border: 1px solid #cbd5e1;
  background-color: #ffffff;
  font-size: 0.85rem;
  outline: none;
}

.pagination-right {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.pg-btn {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  background-color: #ffffff;
  color: #334155;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
}

.pg-btn:hover:not(:disabled) {
  background-color: #f8fafc;
  border-color: #cbd5e1;
}

.pg-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.pg-number {
  font-size: 0.85rem;
  color: #64748b;
  padding: 0 0.5rem;
}

.loading-state {
  text-align: center;
  padding: 4rem 2rem;
  color: #64748b;
}

.spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #f1f5f9;
  border-top-color: #ef4444;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* Accordion details */
.promotion-details-accordion {
  padding: 1.25rem 1.5rem;
  background-color: #fafbfd;
  border-top: 1px solid #edf2f7;
  border-bottom: 1px solid #edf2f7;
}

.accordion-header-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.25rem;
  border-bottom: 2px solid #edf2f7;
  padding-bottom: 0.6rem;
}

.promo-quick-stats {
  display: flex;
  gap: 0.75rem;
}

.stat-badge-info {
  background-color: #ffffff;
  color: #475569;
  padding: 0.35rem 0.75rem;
  border-radius: 6px;
  font-size: 0.78rem;
  border: 1px solid #e2e8f0;
}

.grouped-products-list {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.grouped-product-card {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.03);
  overflow: hidden;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.grouped-product-header {
  background-color: #f8fafc;
  padding: 0.85rem 1.25rem;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.g-prod-icon {
  font-size: 1.3rem;
}

.g-prod-info {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 0.6rem;
}

.g-prod-name {
  font-size: 0.92rem;
  color: #1e293b;
}

.badge-brand-mini {
  background-color: #eff6ff;
  color: #2563eb;
  font-size: 0.7rem;
  font-weight: 700;
  padding: 0.15rem 0.45rem;
  border-radius: 4px;
  text-transform: uppercase;
  border: 1px solid #dbeafe;
}

.g-prod-cat {
  color: #64748b;
  font-size: 0.78rem;
}

.grouped-variants-table-wrapper {
  overflow-x: auto;
}

.grouped-variants-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.82rem;
}

.grouped-variants-table th {
  background-color: #ffffff;
  color: #64748b;
  font-weight: 700;
  border-bottom: 1px solid #e2e8f0;
  font-size: 0.72rem;
  text-transform: uppercase;
  padding: 0.75rem 1.25rem;
  text-align: left;
  letter-spacing: 0.5px;
}

.grouped-variants-table td {
  padding: 0.75rem 1.25rem;
  border-bottom: 1px solid #f1f5f9;
  color: #334155;
}

.code-font {
  font-family: Consolas, Monaco, monospace;
  font-size: 0.78rem;
  background-color: #f8fafc;
  padding: 0.15rem 0.35rem;
  border-radius: 4px;
  border: 1px solid #e2e8f0;
}

.discount-pill {
  background-color: #fee2e2;
  color: #ef4444;
  padding: 0.2rem 0.5rem;
  border-radius: 6px;
  font-weight: 800;
  font-size: 0.75rem;
  display: inline-block;
}

.stock-status-badge {
  font-size: 0.7rem;
  font-weight: 700;
  padding: 0.2rem 0.55rem;
  border-radius: 9999px;
  display: inline-block;
  text-transform: uppercase;
  letter-spacing: 0.2px;
}

.stock-status-badge.in-stock {
  background-color: #dcfce7;
  color: #15803d;
}

.stock-status-badge.low-stock {
  background-color: #fef3c7;
  color: #b45309;
}

.stock-status-badge.out-of-stock {
  background-color: #fee2e2;
  color: #b91c1c;
}

.text-line-through {
  text-decoration: line-through;
  color: #a0aec0;
}

.text-success {
  color: #15803d !important;
}

/* Modal Styling */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(15, 23, 42, 0.4);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-card {
  background-color: #ffffff;
  border-radius: 14px;
  width: 100%;
  max-width: 620px;
  box-shadow: 0 20px 25px -5px rgba(0,0,0,0.1), 0 10px 10px -5px rgba(0,0,0,0.04);
  overflow: hidden;
}

.modal-header {
  padding: 1.2rem 1.5rem;
  border-bottom: 1px solid #f1f5f9;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #f8fafc;
}

.modal-header h3 {
  font-size: 1.1rem;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.close-modal-btn {
  background: transparent;
  font-size: 1.5rem;
  color: #94a3b8;
  font-weight: bold;
  border: none;
  cursor: pointer;
}

.close-modal-btn:hover {
  color: #475569;
}

.modal-body {
  padding: 1.5rem;
  max-height: 520px;
  overflow-y: auto;
}

.modal-error {
  background-color: #fef2f2;
  color: #991b1b;
  padding: 0.75rem 1rem;
  border-radius: 8px;
  margin-bottom: 1.2rem;
  font-size: 0.82rem;
  font-weight: 500;
}

.form-grid-modal {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.form-group {
  margin-bottom: 1rem;
}

.form-label {
  display: block;
  font-size: 0.82rem;
  font-weight: 600;
  color: #475569;
  margin-bottom: 0.35rem;
}

.form-label.required::after {
  content: ' *';
  color: #ef4444;
}

.form-input {
  width: 100%;
  padding: 0.55rem 0.8rem;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 0.88rem;
  outline: none;
  background-color: #ffffff;
  color: #334155;
  box-sizing: border-box;
}

.form-input:focus {
  border-color: #f43f5e;
  box-shadow: 0 0 0 3px rgba(244, 63, 94, 0.12);
}

.checkbox-group-modal {
  display: flex;
  align-items: flex-end;
  padding-bottom: 0.6rem;
}

.checkbox-container {
  display: block;
  position: relative;
  padding-left: 28px;
  cursor: pointer;
  font-size: 0.85rem;
  font-weight: 600;
  color: #334155;
  user-select: none;
}

.checkbox-container input {
  position: absolute;
  opacity: 0;
  cursor: pointer;
  height: 0;
  width: 0;
}

.checkmark {
  position: absolute;
  top: 1px;
  left: 0;
  height: 18px;
  width: 18px;
  background-color: #eee;
  border-radius: 4px;
  border: 1px solid #cbd5e1;
}

.checkbox-container:hover input ~ .checkmark {
  background-color: #ccc;
}

.checkbox-container input:checked ~ .checkmark {
  background-color: #ef4444;
  border-color: #ef4444;
}

.checkmark:after {
  content: "";
  position: absolute;
  display: none;
}

.checkbox-container input:checked ~ .checkmark:after {
  display: block;
}

.checkbox-container .checkmark:after {
  left: 6px;
  top: 2px;
  width: 5px;
  height: 10px;
  border: solid white;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}

.product-selector {
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  padding: 0.75rem;
  margin-top: 0.5rem;
  background-color: #f8fafc;
}

.selector-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
  margin-bottom: 0.75rem;
}

.search-sub {
  font-size: 0.8rem !important;
  padding: 0.4rem 0.6rem !important;
  flex-grow: 1;
}

.selector-actions {
  display: flex;
  gap: 0.5rem;
  flex-shrink: 0;
}

.btn-sub {
  font-size: 0.72rem;
  background-color: #ffffff;
  border: 1px solid #cbd5e1;
  color: #475569;
  padding: 0.3rem 0.6rem;
  border-radius: 6px;
  font-weight: 600;
  cursor: pointer;
}

.btn-sub:hover {
  background-color: #f1f5f9;
  color: #1e293b;
}

.product-list-scroll {
  max-height: 200px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
  padding-right: 0.25rem;
}

.product-group-promo {
  border-bottom: 1px dashed #e2e8f0;
  padding: 0.75rem 0.5rem;
}

.product-group-promo:last-child {
  border-bottom: none;
}

.product-group-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.prod-name-header {
  font-size: 0.88rem;
  color: #1e293b;
}

.btn-sub-mini {
  background: none;
  border: none;
  color: #0284c7;
  font-size: 0.75rem;
  font-weight: 600;
  cursor: pointer;
  padding: 0 4px;
}

.btn-sub-mini:hover {
  text-decoration: underline;
}

.variants-grid-promo {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 0.5rem;
  padding-left: 0.75rem;
}

.variant-item-promo {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  padding: 0.4rem 0.6rem;
  display: flex;
  align-items: center;
}

.variant-info-mini {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
  padding-left: 0.25rem;
}

.var-sku {
  font-size: 0.78rem;
}

.var-desc {
  font-size: 0.7rem;
}

.modal-footer {
  padding: 1rem 1.5rem;
  border-top: 1px solid #f1f5f9;
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  background-color: #f8fafc;
}

.btn-modal-cancel {
  background-color: #e2e8f0;
  color: #475569;
  padding: 0.5rem 1.2rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.85rem;
  border: none;
  cursor: pointer;
}

.btn-modal-cancel:hover {
  background-color: #cbd5e1;
}

.btn-modal-submit {
  background-color: #ef4444;
  color: white;
  padding: 0.5rem 1.5rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.85rem;
  border: none;
  cursor: pointer;
}

.btn-modal-submit:hover:not(:disabled) {
  background-color: #dc2626;
}

.btn-modal-submit:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}
</style>
