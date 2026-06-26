<template>
  <AdminLayout>
    <div class="admin-promotions-page">
      <!-- Page Header -->
      <div class="page-header">
        <div>
          <h1 class="page-title">Quản lý Đợt Giảm Giá</h1>
          <p class="page-subtitle">Tạo và cấu hình các chương trình khuyến mại áp dụng giảm giá trực tiếp theo % cho sản phẩm giày.</p>
        </div>
        <button @click="openCreateModal" class="btn-primary-admin">+ Thêm chiến dịch mới</button>
      </div>

      <!-- Stats Grid -->
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-info">
            <span class="stat-label">Tổng chiến dịch</span>
            <span class="stat-value">{{ stats.total }}</span>
          </div>
          <div class="stat-icon-wrapper blue">🏷️</div>
        </div>
        <div class="stat-card">
          <div class="stat-info">
            <span class="stat-label">Đang hoạt động</span>
            <span class="stat-value text-success">{{ stats.active }}</span>
          </div>
          <div class="stat-icon-wrapper green">⚡</div>
        </div>
        <div class="stat-card">
          <div class="stat-info">
            <span class="stat-label">Sắp diễn ra</span>
            <span class="stat-value text-warning">{{ stats.upcoming }}</span>
          </div>
          <div class="stat-icon-wrapper yellow">📅</div>
        </div>
      </div>

      <!-- Filter & Search Bar -->
      <div class="filter-card">
        <div class="search-box">
          <span class="search-icon-inline">🔍</span>
          <input 
            type="text" 
            v-model="filters.keyword" 
            @input="handleSearch" 
            placeholder="Tìm kiếm chiến dịch theo tên..." 
            class="filter-input-search"
          />
        </div>
        
        <div class="filter-actions">
          <div class="filter-group">
            <label class="filter-label">Trạng thái:</label>
            <select v-model="filters.status" @change="fetchPromotions" class="filter-select">
              <option value="all">Tất cả</option>
              <option value="active">Đang hoạt động</option>
              <option value="upcoming">Sắp diễn ra</option>
              <option value="expired">Hết hạn</option>
              <option value="inactive">Đã tạm khóa</option>
            </select>
          </div>
        </div>
      </div>

      <!-- Listing Panel -->
      <div class="promotions-panel">
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải danh sách đợt giảm giá...</p>
        </div>
        
        <div v-else class="table-wrapper">
          <table class="promotions-table">
            <thead>
              <tr>
                <th class="col-id">ID</th>
                <th>CHIẾN DỊCH GIẢM GIÁ</th>
                <th class="col-discount">% GIẢM</th>
                <th>THỜI GIAN HIỆU LỰC</th>
                <th class="col-status">TRẠNG THÁI</th>
                <th class="col-actions">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="p in filteredPromotions" :key="p.id">
                <td>#{{ p.id }}</td>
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
                      <span v-else class="text-danger-custom font-bold">Không có biến thể nào được áp dụng</span>
                    </div>
                  </div>
                </td>
                <td>
                  <span class="discount-badge">-{{ p.giaTriGiam }}%</span>
                </td>
                <td>
                  <div class="time-range">
                    <div class="time-item"><span class="time-lbl">Bắt đầu:</span> {{ formatDateTime(p.ngayBatDau) }}</div>
                    <div class="time-item"><span class="time-lbl">Kết thúc:</span> {{ formatDateTime(p.ngayKetThuc) }}</div>
                  </div>
                </td>
                <td>
                  <div class="status-cell">
                    <label class="switch">
                      <input 
                        type="checkbox" 
                        :checked="p.trangThai === 1" 
                        @change="togglePromotionStatus(p)"
                      />
                      <span class="slider round"></span>
                    </label>
                    <span :class="['status-badge-inline', getStatusClass(p)]">
                      {{ getStatusText(p) }}
                    </span>
                  </div>
                </td>
                <td class="col-actions-cell">
                  <button @click="openEditModal(p)" class="btn-action edit">Sửa</button>
                  <button @click="deletePromotion(p.id)" class="btn-action delete">Xóa</button>
                </td>
              </tr>
              <tr v-if="filteredPromotions.length === 0">
                <td colspan="6" class="empty-row">Không tìm thấy đợt giảm giá nào khớp với điều kiện.</td>
              </tr>
            </tbody>
          </table>

          <!-- Pagination -->
          <div class="pagination" v-if="totalPages > 1">
            <button 
              :disabled="pageIndex === 0" 
              @click="goToPage(pageIndex - 1)" 
              class="pagination-btn"
            >
              &laquo; Trước
            </button>
            <span class="pagination-info">Trang {{ pageIndex + 1 }} / {{ totalPages }}</span>
            <button 
              :disabled="pageIndex === totalPages - 1" 
              @click="goToPage(pageIndex + 1)" 
              class="pagination-btn"
            >
              Sau &raquo;
            </button>
          </div>
        </div>
      </div>

      <!-- Add/Edit Modal -->
      <div class="modal-overlay" v-if="showModal" @click.self="closeModal">
        <div class="modal-card">
          <div class="modal-header">
            <h3>{{ isEdit ? 'Cập nhật đợt giảm giá' : 'Thêm mới đợt giảm giá' }}</h3>
            <button class="close-modal-btn" @click="closeModal">&times;</button>
          </div>
          
          <form @submit.prevent="submitForm">
            <div class="modal-body">
              <div class="modal-error" v-if="modalError">⚠️ {{ modalError }}</div>

              <div class="form-group">
                <label class="form-label required">Tên đợt giảm giá / chiến dịch</label>
                <input 
                  type="text" 
                  v-model="form.tenChienDich" 
                  class="form-input" 
                  placeholder="Ví dụ: Khuyến mãi Chào Hè 2026" 
                  required 
                />
              </div>

              <div class="form-grid-modal">
                <div class="form-group">
                  <label class="form-label required">Phần trăm giảm giá (%)</label>
                  <input 
                    type="number" 
                    v-model.number="form.giaTriGiam" 
                    class="form-input" 
                    placeholder="Từ 1 - 100" 
                    min="1" 
                    max="100" 
                    required 
                  />
                </div>

                <div class="form-group checkbox-group-modal">
                  <label class="checkbox-container">
                    <input type="checkbox" v-model="form.trangThaiActive" />
                    <span class="checkmark"></span>
                    Kích hoạt chiến dịch
                  </label>
                </div>
              </div>

              <div class="form-grid-modal">
                <div class="form-group">
                  <label class="form-label required">Thời gian bắt đầu</label>
                  <input 
                    type="datetime-local" 
                    v-model="form.ngayBatDau" 
                    class="form-input" 
                    required 
                  />
                </div>

                <div class="form-group">
                  <label class="form-label required">Thời gian kết thúc</label>
                  <input 
                    type="datetime-local" 
                    v-model="form.ngayKetThuc" 
                    class="form-input" 
                    required 
                  />
                </div>
              </div>

              <!-- Product Variant Selector -->
              <div class="form-group">
                <label class="form-label required">Chi tiết biến thể sản phẩm áp dụng (Chọn ít nhất 1)</label>
                <div class="product-selector">
                  <div class="selector-header">
                    <input 
                      type="text" 
                      v-model="productSearch" 
                      placeholder="Tìm nhanh theo tên sản phẩm..." 
                      class="form-input search-sub" 
                    />
                    <div class="selector-actions">
                      <button type="button" @click="selectAllVariants" class="btn-sub">Chọn tất cả</button>
                      <button type="button" @click="clearAllVariants" class="btn-sub">Bỏ chọn tất cả</button>
                    </div>
                  </div>
                  <div class="product-list-scroll">
                    <div v-for="prod in filteredProducts" :key="prod.id" class="product-group-promo">
                      <div class="product-group-header">
                        <span class="prod-name-header font-bold">{{ prod.tenSanPham }}</span>
                        <button type="button" @click="toggleSelectProductVariants(prod)" class="btn-sub-mini">
                          {{ isAllVariantsSelectedForProduct(prod) ? 'Bỏ chọn tất cả' : 'Chọn tất cả biến thể' }}
                        </button>
                      </div>
                      <div class="variants-grid-promo">
                        <div v-for="variant in prod.bienTheList" :key="variant.id" class="variant-item-promo">
                          <label class="checkbox-container text-xs">
                            <input type="checkbox" :value="variant.id" v-model="form.variantIds" />
                            <span class="checkmark"></span>
                            <div class="variant-info-mini">
                              <span class="var-sku font-semibold text-dark">{{ variant.maSku }}</span>
                              <span class="var-desc text-muted">
                                Size: {{ variant.giaTriKichCo }} | Màu: {{ variant.tenMauSac }} | Giá: {{ formatPrice(variant.giaBan) }} (Tồn: {{ variant.soLuongTon }})
                              </span>
                            </div>
                          </label>
                        </div>
                      </div>
                    </div>
                    <div v-if="filteredProducts.length === 0" class="empty-products text-muted text-xs">
                      Không tìm thấy sản phẩm giày phù hợp.
                    </div>
                  </div>
                </div>
              </div>
            </div>
            
            <div class="modal-footer">
              <button type="button" class="btn-modal-cancel" @click="closeModal">Hủy bỏ</button>
              <button type="submit" class="btn-modal-submit" :disabled="saving">
                {{ saving ? 'Đang xử lý...' : 'Lưu lại' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import AdminLayout from '../components/AdminLayout.vue';
import * as promotionService from '../services/promotionService';
import * as productService from '../services/productService';

// State variables
const promotions = ref([]);
const productsList = ref([]);
const totalPages = ref(0);
const pageIndex = ref(0);
const pageSize = ref(10);
const loading = ref(true);
const saving = ref(false);

const stats = ref({
  total: 0,
  active: 0,
  upcoming: 0
});

const filters = ref({
  keyword: '',
  status: 'all' // all, active, upcoming, expired, inactive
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

onMounted(() => {
  fetchPromotions();
  fetchProducts();
});

// Fetch Promotions List from API
async function fetchPromotions() {
  loading.value = true;
  try {
    const params = {
      page: pageIndex.value,
      size: pageSize.value
    };
    if (filters.value.keyword) params.keyword = filters.value.keyword;

    const response = await promotionService.getPromotions(params);
    promotions.value = response.value ? response.value.content : (response.data ? response.data.content : []);
    totalPages.value = response.value ? response.value.totalPages : (response.data ? response.data.totalPages : 0);
    
    await computeStatistics();
  } catch (error) {
    console.error('Lỗi khi nạp danh sách đợt giảm giá:', error);
  } finally {
    loading.value = false;
  }
}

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

// Compute helper stats
async function computeStatistics() {
  try {
    const response = await promotionService.getPromotions({ page: 0, size: 1000 });
    const list = response.value ? response.value.content : (response.data ? response.data.content : []);
    const now = new Date();
    
    stats.value.total = list.length;
    stats.value.active = list.filter(p => {
      const start = new Date(p.ngayBatDau);
      const end = new Date(p.ngayKetThuc);
      return p.trangThai === 1 && now >= start && now <= end;
    }).length;
    stats.value.upcoming = list.filter(p => {
      const start = new Date(p.ngayBatDau);
      return p.trangThai === 1 && start > now;
    }).length;
  } catch (error) {
    console.error('Lỗi tính toán thống kê giảm giá:', error);
  }
}

// Filter promotions list on frontend based on select
const filteredPromotions = computed(() => {
  const now = new Date();
  let list = promotions.value;

  if (filters.value.status === 'active') {
    list = list.filter(p => p.trangThai === 1 && now >= new Date(p.ngayBatDau) && now <= new Date(p.ngayKetThuc));
  } else if (filters.value.status === 'upcoming') {
    list = list.filter(p => p.trangThai === 1 && new Date(p.ngayBatDau) > now);
  } else if (filters.value.status === 'expired') {
    list = list.filter(p => p.trangThai === 1 && new Date(p.ngayKetThuc) < now);
  } else if (filters.value.status === 'inactive') {
    list = list.filter(p => p.trangThai !== 1);
  }

  return list;
});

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
    await computeStatistics();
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
  productSearch.value = '';
  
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
    } else {
      await promotionService.createPromotion(requestPayload);
    }
    
    closeModal();
    fetchPromotions();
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

// Helper formatting functions
function formatDateTime(dateStr) {
  if (!dateStr) return 'Chưa xác định';
  const date = new Date(dateStr);
  return date.toLocaleString('vi-VN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
}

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
  color: var(--accent-color);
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
@media (max-width: 640px) {
  .variants-grid-promo {
    grid-template-columns: 1fr;
  }
}
.variant-item-promo {
  background-color: #f8fafc;
  border: 1px solid #f1f5f9;
  border-radius: 6px;
  padding: 0.4rem 0.6rem;
  transition: background-color 0.2s;
  display: flex;
  align-items: center;
}
.variant-item-promo:hover {
  background-color: #f1f5f9;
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

.admin-promotions-page {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  font-size: 1.8rem;
  font-weight: 700;
  color: #1e293b;
}

.page-subtitle {
  font-size: 0.9rem;
  color: #64748b;
}

.btn-primary-admin {
  background-color: var(--accent-color);
  color: white;
  padding: 0.6rem 1.2rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.9rem;
  transition: all 0.2s ease;
}

.btn-primary-admin:hover {
  background-color: var(--accent-hover);
}

/* Stats Cards Grid Layout */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.25rem;
}

@media (max-width: 640px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}

.stat-card {
  background-color: #ffffff;
  border: 1px solid #e3e6f0;
  border-radius: 12px;
  padding: 1.25rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.02);
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

.stat-label {
  font-size: 0.78rem;
  font-weight: 700;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.stat-value {
  font-size: 1.5rem;
  font-weight: 700;
  color: #3a3b45;
}

.text-success {
  color: var(--color-success) !important;
}

.text-warning {
  color: var(--color-warning) !important;
}

.stat-icon-wrapper {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
}

.stat-icon-wrapper.blue { background-color: rgba(78, 115, 223, 0.1); color: var(--accent-color); }
.stat-icon-wrapper.green { background-color: rgba(28, 200, 138, 0.1); color: var(--color-success); }
.stat-icon-wrapper.yellow { background-color: rgba(246, 194, 62, 0.1); color: var(--color-warning); }

/* Filter Card Panel */
.filter-card {
  background-color: #ffffff;
  border: 1px solid #e3e6f0;
  border-radius: 12px;
  padding: 1rem 1.25rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1.5rem;
  box-shadow: 0 2px 4px rgba(0,0,0,0.02);
}

@media (max-width: 768px) {
  .filter-card {
    flex-direction: column;
    align-items: stretch;
  }
}

.search-box {
  position: relative;
  flex-grow: 1;
  max-width: 400px;
}

.search-icon-inline {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #a0aec0;
}

.filter-input-search {
  width: 100%;
  padding: 0.55rem 1rem 0.55rem 2.2rem;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 0.88rem;
  outline: none;
  background-color: #f8f9fc;
}

.filter-input-search:focus {
  border-color: var(--accent-color);
  background-color: #ffffff;
  box-shadow: 0 0 0 3px rgba(78,115,223,0.1);
}

.filter-actions {
  display: flex;
  gap: 1rem;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.filter-label {
  font-size: 0.85rem;
  font-weight: 600;
  color: #475569;
}

.filter-select {
  padding: 0.5rem 1rem;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 0.85rem;
  outline: none;
  background-color: #ffffff;
  cursor: pointer;
}

/* Promotions Table styling */
.promotions-panel {
  background-color: #ffffff;
  border: 1px solid #e3e6f0;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05);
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
  border-top-color: var(--accent-color);
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.table-wrapper {
  overflow-x: auto;
}

.promotions-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.88rem;
}

.promotions-table th, .promotions-table td {
  padding: 0.85rem 1.25rem;
  text-align: left;
  border-bottom: 1px solid #f1f5f9;
}

.promotions-table th {
  background-color: #f8f9fc;
  color: #64748b;
  font-weight: 700;
  font-size: 0.72rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.col-id { width: 70px; }
.col-discount { width: 100px; text-align: center; }
.promotions-table td:nth-child(3) { text-align: center; }
.col-status { width: 180px; }
.col-actions { width: 140px; text-align: right; }
.col-actions-cell { text-align: right; }

.campaign-cell {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.campaign-name {
  font-size: 0.9rem;
}

.text-dark { color: #1e293b; }
.font-bold { font-weight: 600; }
.text-muted { color: var(--text-muted); }
.text-xs { font-size: 0.75rem; }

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

.discount-badge {
  display: inline-block;
  background-color: rgba(239, 68, 68, 0.1);
  color: #ef4444;
  padding: 0.25rem 0.5rem;
  border-radius: 6px;
  font-weight: 800;
  font-size: 0.85rem;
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
  color: var(--text-muted);
  margin-right: 0.2rem;
}

.status-cell {
  display: flex;
  align-items: center;
  gap: 0.5rem;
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
  background-color: var(--color-success);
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

.status-badge-inline {
  font-size: 0.72rem;
  font-weight: 700;
  padding: 0.15rem 0.4rem;
  border-radius: 4px;
  text-transform: uppercase;
}

.status-badge-inline.active {
  background-color: rgba(28, 200, 138, 0.1);
  color: var(--color-success);
}

.status-badge-inline.upcoming {
  background-color: rgba(78, 115, 223, 0.1);
  color: var(--accent-color);
}

.status-badge-inline.expired {
  background-color: rgba(133, 135, 150, 0.1);
  color: var(--text-muted);
}

.status-badge-inline.locked {
  background-color: rgba(231, 74, 59, 0.1);
  color: var(--color-error);
}

.empty-row {
  text-align: center;
  padding: 3rem !important;
  color: #94a3b8;
}

/* Action button styles */
.btn-action {
  padding: 0.35rem 0.65rem;
  border-radius: 6px;
  font-size: 0.78rem;
  font-weight: 600;
  margin-left: 0.3rem;
  transition: all 0.15s ease;
  cursor: pointer;
  border: none;
}

.btn-action.edit {
  background-color: rgba(78, 115, 223, 0.1);
  color: var(--accent-color);
}

.btn-action.edit:hover {
  background-color: var(--accent-color);
  color: white;
}

.btn-action.delete {
  background-color: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.btn-action.delete:hover {
  background-color: #ef4444;
  color: white;
}

/* Pagination Control */
.pagination {
  padding: 1rem 1.25rem;
  border-top: 1px solid #f1f5f9;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 1rem;
}

.pagination-btn {
  background-color: #ffffff;
  border: 1px solid #cbd5e1;
  color: #475569;
  padding: 0.35rem 0.8rem;
  border-radius: 6px;
  font-size: 0.8rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.15s ease;
}

.pagination-btn:hover:not(:disabled) {
  background-color: #f1f5f9;
  color: #1e293b;
}

.pagination-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination-info {
  font-size: 0.82rem;
  color: #64748b;
  font-weight: 500;
}

/* Modal Overlay & Modal Card */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(15, 23, 42, 0.3);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.2s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.modal-card {
  background-color: #ffffff;
  border-radius: 14px;
  width: 100%;
  max-width: 600px;
  box-shadow: 0 20px 25px -5px rgba(0,0,0,0.1), 0 10px 10px -5px rgba(0,0,0,0.04);
  overflow: hidden;
  animation: scaleIn 0.2s cubic-bezier(0.34, 1.56, 0.64, 1);
}

@keyframes scaleIn {
  from { transform: scale(0.95); opacity: 0; }
  to { transform: scale(1); opacity: 1; }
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
  max-height: 480px;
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

@media (max-width: 480px) {
  .form-grid-modal {
    grid-template-columns: 1fr;
  }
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
  border-color: var(--accent-color);
  box-shadow: 0 0 0 3px rgba(78, 115, 223, 0.12);
}

/* Checkbox inside modal styling */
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
  background-color: var(--accent-color);
  border-color: var(--accent-color);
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

/* Product Selector Styles */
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
  transition: all 0.15s ease;
}

.btn-sub:hover {
  background-color: #f1f5f9;
  color: #1e293b;
}

.product-list-scroll {
  max-height: 180px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
  padding-right: 0.25rem;
}

.product-list-scroll::-webkit-scrollbar {
  width: 6px;
}

.product-list-scroll::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 4px;
}

.product-list-scroll::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 4px;
}

.product-list-scroll::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}

.product-item {
  padding: 0.5rem;
  background-color: #ffffff;
  border-radius: 6px;
  border: 1px solid #e2e8f0;
  transition: all 0.15s ease;
}

.product-item:hover {
  border-color: #cbd5e1;
  background-color: #f8fafc;
}

.product-info-mini {
  display: flex;
  flex-direction: column;
  margin-left: 0.25rem;
}

.prod-name {
  font-size: 0.82rem;
  font-weight: 600;
  color: #1e293b;
}

.prod-meta {
  font-size: 0.7rem;
}

.empty-products {
  text-align: center;
  padding: 1.5rem;
}

/* Modal Footer */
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
  background-color: var(--accent-color);
  color: white;
  padding: 0.5rem 1.5rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.85rem;
  border: none;
  cursor: pointer;
}

.btn-modal-submit:hover:not(:disabled) {
  background-color: var(--accent-hover);
}

.btn-modal-submit:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}
</style>
