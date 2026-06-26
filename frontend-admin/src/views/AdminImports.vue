<template>
  <AdminLayout>
    <div class="admin-imports-page">
      <!-- State 1: List View -->
      <div v-if="!showCreateForm">
        <!-- Page Header -->
        <div class="page-header">
          <div>
            <h1 class="page-title">Quản lý Nhập kho</h1>
            <p class="page-subtitle">Nhập hàng từ các nhà cung cấp, quản lý giá nhập và cập nhật số lượng tồn kho sản phẩm.</p>
          </div>
          <button @click="openCreateForm" class="btn-primary-admin">+ Tạo phiếu nhập mới</button>
        </div>

        <!-- Filter & Search Bar -->
        <div class="filter-card">
          <div class="search-box">
            <span class="search-icon-inline">🔍</span>
            <input 
              type="text" 
              v-model="filters.keyword" 
              @input="handleSearch" 
              placeholder="Tìm theo mã phiếu, tên nhà cung cấp..." 
              class="filter-input-search"
            />
          </div>
          
          <div class="filter-actions">
            <div class="filter-group">
              <label class="filter-label">Trạng thái:</label>
              <select v-model="filters.status" @change="fetchImports" class="filter-select">
                <option :value="null">Tất cả</option>
                <option :value="0">Chờ nhập kho</option>
                <option :value="1">Đã nhập kho</option>
                <option :value="2">Đã hủy</option>
              </select>
            </div>
          </div>
        </div>

        <!-- Listing Panel -->
        <div class="imports-panel">
          <div v-if="loading" class="loading-state">
            <div class="spinner"></div>
            <p>Đang tải danh sách phiếu nhập kho...</p>
          </div>
          
          <div v-else class="table-wrapper">
            <table class="imports-table">
              <thead>
                <tr>
                  <th class="col-id">MÃ PHIẾU</th>
                  <th>NHÀ CUNG CẤP</th>
                  <th>NGÀY NHẬP</th>
                  <th>TỔNG TIỀN</th>
                  <th>NHÂN VIÊN</th>
                  <th class="col-status">TRẠNG THÁI</th>
                  <th class="col-actions">THAO TÁC</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="imp in importsList" :key="imp.id">
                  <td class="font-mono font-bold">#{{ imp.maPhieuNhap }}</td>
                  <td>
                    <div class="supplier-info-cell">
                      <span class="supplier-icon">🏢</span>
                      <span class="font-bold text-dark">{{ imp.tenNhaCungCap }}</span>
                    </div>
                  </td>
                  <td class="text-muted">{{ formatDate(imp.ngayNhap) }}</td>
                  <td class="font-bold text-primary">{{ formatPrice(imp.tongTien) }}</td>
                  <td class="text-muted">{{ imp.nhanVienName || 'Hệ thống' }}</td>
                  <td>
                    <span :class="['status-badge', getStatusClass(imp.trangThai)]">
                      {{ getStatusText(imp.trangThai) }}
                    </span>
                  </td>
                  <td class="col-actions-cell">
                    <button @click="viewDetail(imp)" class="btn-action view">Chi tiết</button>
                    <button 
                      v-if="imp.trangThai === 0" 
                      @click="approveImport(imp)" 
                      class="btn-action approve"
                    >
                      Nhập kho
                    </button>
                    <button 
                      v-if="imp.trangThai === 0" 
                      @click="cancelImport(imp)" 
                      class="btn-action cancel"
                    >
                      Hủy
                    </button>
                  </td>
                </tr>
                <tr v-if="importsList.length === 0">
                  <td colspan="7" class="empty-row">Không tìm thấy phiếu nhập kho nào khớp với điều kiện.</td>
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
      </div>

      <!-- State 2: Create Form View -->
      <div v-else class="create-form-view">
        <div class="form-header">
          <div>
            <h1 class="page-title">Tạo Phiếu Nhập Kho Mới</h1>
            <p class="page-subtitle">Nhập hàng và cập nhật đơn giá vốn cho các biến thể sản phẩm.</p>
          </div>
          <button @click="closeCreateForm" class="btn-secondary-admin">&larr; Quay lại danh sách</button>
        </div>

        <div class="form-grid">
          <!-- Left side: Form Settings -->
          <div class="form-settings-card">
            <h3 class="section-title">Thông tin chung</h3>
            
            <div class="form-group-custom">
              <label class="form-label required">Nhà cung cấp</label>
              <select v-model="importForm.idNhaCungCap" class="form-select-custom" required>
                <option :value="null" disabled>-- Chọn nhà cung cấp --</option>
                <option v-for="s in activeSuppliers" :key="s.id" :value="s.id">
                  {{ s.tenNhaCungCap }} ({{ s.maNhaCungCap }})
                </option>
              </select>
            </div>

            <div class="form-group-custom">
              <label class="form-label">Ghi chú nhập kho</label>
              <textarea 
                v-model="importForm.ghiChu" 
                class="form-textarea-custom" 
                placeholder="Ví dụ: Nhập bổ sung tồn kho..." 
                rows="4"
              ></textarea>
            </div>

            <div class="import-summary-box">
              <div class="summary-row">
                <span>Tổng số lượng:</span>
                <span class="font-bold">{{ totalQuantity }} đôi</span>
              </div>
              <div class="summary-row border-top">
                <span>Tổng tiền hàng:</span>
                <span class="font-bold text-xl text-primary">{{ formatPrice(totalAmount) }}</span>
              </div>
            </div>

            <button 
              @click="submitImportForm" 
              class="btn-submit-import" 
              :disabled="importForm.chiTietPhieuNhaps.length === 0 || !importForm.idNhaCungCap || saving"
            >
              {{ saving ? 'Đang tạo phiếu...' : 'Tạo phiếu nhập (Chờ duyệt)' }}
            </button>
          </div>

          <!-- Right side: Variant picker & detail items -->
          <div class="form-items-card">
            <h3 class="section-title">Chi tiết sản phẩm nhập kho</h3>

            <!-- Variant Searcher & Picker -->
            <div class="variant-picker-section">
              <label class="form-label">Tìm sản phẩm chi tiết</label>
              <div class="picker-search-wrapper">
                <input 
                  type="text" 
                  v-model="variantSearch" 
                  @input="searchVariants" 
                  placeholder="Gõ mã SKU hoặc tên sản phẩm..." 
                  class="form-input-search-variant"
                />
                
                <!-- Search Suggestions Dropdown -->
                <div v-if="suggestedVariants.length > 0" class="suggestions-dropdown">
                  <div 
                    v-for="v in suggestedVariants" 
                    :key="v.id" 
                    @click="addVariantToDetails(v)" 
                    class="suggestion-item"
                  >
                    <div class="item-name font-bold">{{ v.productName }}</div>
                    <div class="item-meta text-xs text-muted">
                      SKU: <span class="text-primary font-mono">{{ v.maSku }}</span> | Size: {{ v.size }} | Màu: {{ v.color }} | Tồn kho: {{ v.stock }}
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- Detail List Table -->
            <div class="details-table-wrapper">
              <table class="details-table">
                <thead>
                  <tr>
                    <th>SẢN PHẨM / SKU</th>
                    <th class="col-qty">SỐ LƯỢNG</th>
                    <th class="col-price">ĐƠN GIÁ NHẬP</th>
                    <th class="col-subtotal">THÀNH TIỀN</th>
                    <th class="col-delete"></th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(item, idx) in importForm.chiTietPhieuNhaps" :key="idx">
                    <td>
                      <div class="item-title font-bold text-dark">{{ item.productName }}</div>
                      <div class="item-subtitle text-xs text-muted">
                        SKU: <span class="font-mono">{{ item.sku }}</span> | Size: {{ item.size }} | Màu: {{ item.color }}
                      </div>
                    </td>
                    <td>
                      <input 
                        type="number" 
                        v-model.number="item.soLuong" 
                        min="1" 
                        class="table-number-input" 
                        required
                      />
                    </td>
                    <td>
                      <input 
                        type="number" 
                        v-model.number="item.donGiaNhap" 
                        min="0" 
                        step="1000" 
                        class="table-number-input price-input" 
                        required
                      />
                    </td>
                    <td class="font-bold text-dark text-right">
                      {{ formatPrice(item.soLuong * item.donGiaNhap) }}
                    </td>
                    <td>
                      <button @click="removeDetailItem(idx)" class="btn-remove-item">&times;</button>
                    </td>
                  </tr>
                  <tr v-if="importForm.chiTietPhieuNhaps.length === 0">
                    <td colspan="5" class="empty-details">Chưa chọn sản phẩm nào. Sử dụng thanh tìm kiếm phía trên để thêm sản phẩm vào phiếu nhập.</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>

      <!-- Detail Modal -->
      <div class="modal-overlay" v-if="showDetailModal" @click.self="closeDetailModal">
        <div class="modal-card detail-modal">
          <div class="modal-header">
            <h3>Chi tiết phiếu nhập kho #{{ selectedImport.maPhieuNhap }}</h3>
            <button class="close-modal-btn" @click="closeDetailModal">&times;</button>
          </div>
          
          <div class="modal-body">
            <div class="detail-grid">
              <div class="detail-info-row">
                <span class="detail-label">Nhà cung cấp:</span>
                <span class="detail-value font-bold">{{ selectedImport.tenNhaCungCap }}</span>
              </div>
              <div class="detail-info-row">
                <span class="detail-label">Ngày nhập kho:</span>
                <span class="detail-value">{{ formatDate(selectedImport.ngayNhap) }}</span>
              </div>
              <div class="detail-info-row">
                <span class="detail-label">Trạng thái:</span>
                <span :class="['status-badge', getStatusClass(selectedImport.trangThai)]">
                  {{ getStatusText(selectedImport.trangThai) }}
                </span>
              </div>
              <div class="detail-info-row">
                <span class="detail-label">Nhân viên lập phiếu:</span>
                <span class="detail-value">{{ selectedImport.nhanVienName || 'Hệ thống' }}</span>
              </div>
            </div>

            <div class="detail-notes" v-if="selectedImport.ghiChu">
              <strong>Ghi chú:</strong> {{ selectedImport.ghiChu }}
            </div>

            <h4 class="modal-section-title">Danh sách sản phẩm nhập</h4>
            <div class="detail-table-wrapper">
              <table class="detail-items-table">
                <thead>
                  <tr>
                    <th>Sản phẩm / SKU</th>
                    <th class="text-center">Số lượng</th>
                    <th class="text-right">Đơn giá nhập</th>
                    <th class="text-right">Thành tiền</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="item in selectedImport.chiTietPhieuNhaps" :key="item.id">
                    <td>
                      <div class="font-bold">{{ item.productName }}</div>
                      <div class="text-xs text-muted">
                        SKU: <span class="font-mono">{{ item.sku }}</span> | Size: {{ item.size }} | Màu: {{ item.color }}
                      </div>
                    </td>
                    <td class="text-center font-bold">{{ item.soLuong }} đôi</td>
                    <td class="text-right">{{ formatPrice(item.donGiaNhap) }}</td>
                    <td class="text-right font-bold text-primary">{{ formatPrice(item.soLuong * item.donGiaNhap) }}</td>
                  </tr>
                </tbody>
              </table>
            </div>

            <div class="detail-total-box">
              <span>Tổng chi phí nhập:</span>
              <span class="font-bold text-xl text-primary">{{ formatPrice(selectedImport.tongTien) }}</span>
            </div>
          </div>
          
          <div class="modal-footer">
            <button 
              v-if="selectedImport.trangThai === 0" 
              @click="approveImport(selectedImport); closeDetailModal();" 
              class="btn-modal-submit"
            >
              Nhập kho vật lý
            </button>
            <button type="button" class="btn-modal-cancel" @click="closeDetailModal">Đóng</button>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import * as importService from '../services/importService';
import * as supplierService from '../services/supplierService';
import * as productService from '../services/productService';

// State variables
const router = useRouter();
const route = useRoute();
const importsList = ref([]);
const totalPages = ref(0);
const pageIndex = ref(0);
const pageSize = ref(10);
const loading = ref(true);
const saving = ref(false);

const filters = ref({
  keyword: '',
  status: null
});

// Create Form View States
const showCreateForm = ref(false);
const activeSuppliers = ref([]);
const variantSearch = ref('');
const suggestedVariants = ref([]);
const importForm = ref({
  idNhaCungCap: null,
  ghiChu: '',
  chiTietPhieuNhaps: []
});

// Detail Modal States
const showDetailModal = ref(false);
const selectedImport = ref({});

// Global product variants list for picker search
const allVariants = ref([]);

let searchTimeout = null;

onMounted(async () => {
  await fetchImports();
  await fetchSuppliers();
  await fetchVariantsList();

  if (route.query.action === 'new') {
    showCreateForm.value = true;
    if (route.query.supplierId) {
      importForm.value.idNhaCungCap = parseInt(route.query.supplierId);
    }
  }
});

// Fetch Imports List
async function fetchImports() {
  loading.value = true;
  try {
    const params = {
      page: pageIndex.value,
      size: pageSize.value
    };
    if (filters.value.keyword) params.keyword = filters.value.keyword;
    if (filters.value.status !== null) params.status = filters.value.status;

    const response = await importService.getImports(params);
    importsList.value = response.value ? response.value.content : (response.data ? response.data.content : []);
    totalPages.value = response.value ? response.value.totalPages : (response.data ? response.data.totalPages : 0);
  } catch (error) {
    console.error('Lỗi nạp danh sách nhập kho:', error);
  } finally {
    loading.value = false;
  }
}

// Fetch Active Suppliers
async function fetchSuppliers() {
  try {
    const response = await supplierService.getSuppliers({ page: 0, size: 1000, active: 1 });
    activeSuppliers.value = response.value ? response.value.content : (response.data ? response.data.content : []);
  } catch (error) {
    console.error('Lỗi nạp nhà cung cấp:', error);
  }
}

// Fetch Variants list from mock products for suggestion picker
async function fetchVariantsList() {
  try {
    const response = await productService.getProducts({ page: 0, size: 1000 });
    const list = response.value ? response.value.content : (response.data ? response.data.content : []);
    const items = [];
    list.forEach(p => {
      (p.bienTheList || []).forEach(v => {
        items.push({
          id: v.id,
          maSku: v.maSku,
          productName: p.tenSanPham,
          size: v.giaTriKichCo,
          color: v.tenMauSac,
          stock: v.soLuongTon,
          price: v.giaBan,
          giaNhap: v.giaNhap
        });
      });
    });
    allVariants.value = items;
  } catch (error) {
    console.error('Lỗi nạp biến thể sản phẩm:', error);
  }
}

// Search variants input handler
function searchVariants() {
  if (!variantSearch.value.trim()) {
    suggestedVariants.value = [];
    return;
  }
  const kw = variantSearch.value.toLowerCase();
  suggestedVariants.value = allVariants.value.filter(v => 
    v.maSku.toLowerCase().includes(kw) || 
    v.productName.toLowerCase().includes(kw)
  ).slice(0, 8);
}

// Add variant selection to details list
function addVariantToDetails(variant) {
  // Check if already added
  const existing = importForm.value.chiTietPhieuNhaps.find(item => item.idSanPhamChiTiet === variant.id);
  if (existing) {
    existing.soLuong++;
  } else {
    importForm.value.chiTietPhieuNhaps.push({
      idSanPhamChiTiet: variant.id,
      sku: variant.maSku,
      productName: variant.productName,
      size: variant.size,
      color: variant.color,
      soLuong: 1,
      donGiaNhap: variant.giaNhap || Math.round(variant.price * 0.6)
    });
  }
  variantSearch.value = '';
  suggestedVariants.value = [];
}

function removeDetailItem(idx) {
  importForm.value.chiTietPhieuNhaps.splice(idx, 1);
}

// Calculate total quantity of items
const totalQuantity = computed(() => {
  return importForm.value.chiTietPhieuNhaps.reduce((sum, item) => sum + (item.soLuong || 0), 0);
});

// Calculate total cost amount of items
const totalAmount = computed(() => {
  return importForm.value.chiTietPhieuNhaps.reduce((sum, item) => sum + ((item.soLuong || 0) * (item.donGiaNhap || 0)), 0);
});

// Submit Form
async function submitImportForm() {
  saving.value = true;
  try {
    await importService.createImport(importForm.value);
    showCreateForm.value = false;
    fetchImports();
    fetchVariantsList(); // refresh variants cache with updated prices
  } catch (error) {
    console.error('Lỗi tạo phiếu nhập kho:', error);
    alert('Không thể tạo phiếu nhập kho. Vui lòng kiểm tra lại dữ liệu.');
  } finally {
    saving.value = false;
  }
}

// Approve / Confirm Physical stock arrival
async function approveImport(imp) {
  if (confirm(`Bạn có chắc chắn muốn xác nhận nhập kho cho phiếu #${imp.maPhieuNhap}? Việc này sẽ cập nhật trực tiếp tồn kho sản phẩm.`)) {
    try {
      await importService.updateImportStatus(imp.id, { status: 1 });
      fetchImports();
      fetchVariantsList(); // refresh variants cache
      alert('Đã nhập kho thành công. Số lượng tồn kho và giá vốn đã được cập nhật.');
    } catch (error) {
      console.error('Lỗi duyệt nhập kho:', error);
      alert('Không thể duyệt nhập kho phiếu này.');
    }
  }
}

// Cancel Import
async function cancelImport(imp) {
  if (confirm(`Bạn có chắc chắn muốn hủy bỏ phiếu nhập kho #${imp.maPhieuNhap}?`)) {
    try {
      await importService.updateImportStatus(imp.id, { status: 2 });
      fetchImports();
      alert('Đã hủy phiếu nhập thành công.');
    } catch (error) {
      console.error('Lỗi hủy phiếu nhập:', error);
      alert('Không thể hủy phiếu nhập kho này.');
    }
  }
}

// Detail modal handlers
function viewDetail(imp) {
  selectedImport.value = imp;
  showDetailModal.value = true;
}

function closeDetailModal() {
  showDetailModal.value = false;
  selectedImport.value = {};
}

// Navigation Form Views
function openCreateForm() {
  importForm.value = {
    idNhaCungCap: null,
    ghiChu: '',
    chiTietPhieuNhaps: []
  };
  showCreateForm.value = true;
  suggestedVariants.value = [];
  variantSearch.value = '';
}

function closeCreateForm() {
  showCreateForm.value = false;
}

function handleSearch() {
  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    pageIndex.value = 0;
    fetchImports();
  }, 400);
}

function goToPage(pIdx) {
  pageIndex.value = pIdx;
  fetchImports();
}

// Format and Helpers
function formatDate(dateStr) {
  if (!dateStr) return 'Chưa rõ';
  const date = new Date(dateStr);
  return date.toLocaleString('vi-VN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
}

function formatPrice(val) {
  if (val === undefined || val === null) return '0 đ';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
}

function getStatusText(status) {
  if (status === 0) return 'Chờ nhập kho';
  if (status === 1) return 'Đã nhập kho';
  if (status === 2) return 'Đã hủy bỏ';
  return 'Chưa rõ';
}

function getStatusClass(status) {
  if (status === 0) return 'pending';
  if (status === 1) return 'active';
  if (status === 2) return 'inactive';
  return '';
}
</script>

<style scoped>
.admin-imports-page {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.page-header, .form-header {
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
  border: none;
  cursor: pointer;
}

.btn-primary-admin:hover {
  background-color: var(--accent-hover);
}

.btn-secondary-admin {
  background-color: #f1f5f9;
  color: #475569;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  padding: 0.6rem 1.2rem;
  font-size: 0.9rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-secondary-admin:hover {
  background-color: #e2e8f0;
}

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

/* Imports Table Listing Panel */
.imports-panel {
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

.imports-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.88rem;
}

.imports-table th, .imports-table td {
  padding: 0.85rem 1.25rem;
  text-align: left;
  border-bottom: 1px solid #f1f5f9;
}

.imports-table th {
  background-color: #f8f9fc;
  color: #64748b;
  font-weight: 700;
  font-size: 0.72rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.col-id { width: 140px; }
.col-status { width: 150px; }
.col-actions { width: 220px; text-align: right; }
.col-actions-cell { text-align: right; }

.font-mono { font-family: monospace; }
.font-bold { font-weight: 600; }
.text-dark { color: #0f172a; }
.text-muted { color: #64748b; }
.text-primary { color: var(--accent-color); }
.text-xl { font-size: 1.25rem; }

.supplier-info-cell {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.supplier-icon { font-size: 1.2rem; }

/* Status Badges */
.status-badge {
  display: inline-block;
  padding: 0.25rem 0.6rem;
  font-size: 0.75rem;
  font-weight: 700;
  border-radius: 9999px;
  text-align: center;
}

.status-badge.active {
  background-color: rgba(28, 200, 138, 0.1);
  color: #1cc88a;
}

.status-badge.pending {
  background-color: rgba(246, 194, 62, 0.1);
  color: #f6c23e;
}

.status-badge.inactive {
  background-color: rgba(231, 74, 59, 0.1);
  color: #e74a3b;
}

/* Action buttons */
.btn-action {
  background: none;
  border: none;
  font-size: 0.8rem;
  font-weight: 600;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  margin-left: 4px;
}

.btn-action.view {
  color: var(--accent-color);
  background-color: rgba(78, 115, 223, 0.05);
}

.btn-action.view:hover {
  background-color: rgba(78, 115, 223, 0.15);
}

.btn-action.approve {
  color: #1cc88a;
  background-color: rgba(28, 200, 138, 0.05);
}

.btn-action.approve:hover {
  background-color: rgba(28, 200, 138, 0.15);
}

.btn-action.cancel {
  color: #e74a3b;
  background-color: rgba(231, 74, 59, 0.05);
}

.btn-action.cancel:hover {
  background-color: rgba(231, 74, 59, 0.15);
}

.empty-row {
  text-align: center;
  color: #94a3b8;
  padding: 2.5rem !important;
}

/* Pagination */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 1rem;
  gap: 1rem;
  border-top: 1px solid #e3e6f0;
}

.pagination-btn {
  background-color: #ffffff;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0.4rem 0.8rem;
  font-size: 0.82rem;
  cursor: pointer;
  transition: all 0.2s;
}

.pagination-btn:hover:not(:disabled) {
  background-color: #f1f5f9;
  border-color: #94a3b8;
}

.pagination-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination-info {
  font-size: 0.85rem;
  color: #64748b;
  font-weight: 550;
}

/* Create Form Layout */
.create-form-view {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form-grid {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 1.5rem;
}

@media (max-width: 850px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}

.form-settings-card, .form-items-card {
  background-color: #ffffff;
  border: 1px solid #e3e6f0;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.02);
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.section-title {
  font-size: 1.1rem;
  font-weight: 700;
  color: #1e293b;
  border-bottom: 1px solid #f1f5f9;
  padding-bottom: 0.75rem;
  margin-bottom: 0.25rem;
}

.form-group-custom {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.form-label.required::after {
  content: ' *';
  color: #e74a3b;
}

.form-select-custom, .form-textarea-custom, .form-input-search-variant {
  padding: 0.6rem 0.8rem;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 0.88rem;
  outline: none;
  background-color: #f8fafc;
  transition: all 0.2s;
}

.form-select-custom:focus, .form-textarea-custom:focus, .form-input-search-variant:focus {
  border-color: var(--accent-color);
  background-color: #ffffff;
  box-shadow: 0 0 0 3px rgba(78, 115, 223, 0.1);
}

.import-summary-box {
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 1rem;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  font-size: 0.9rem;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.summary-row.border-top {
  border-top: 1px solid #e2e8f0;
  padding-top: 0.5rem;
  margin-top: 0.25rem;
}

.btn-submit-import {
  background-color: var(--accent-color);
  color: white;
  border: none;
  border-radius: 8px;
  padding: 0.75rem;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-submit-import:hover:not(:disabled) {
  background-color: var(--accent-hover);
}

.btn-submit-import:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* Variant suggestions searcher */
.variant-picker-section {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
  position: relative;
}

.picker-search-wrapper {
  position: relative;
}

.form-input-search-variant {
  width: 100%;
}

.suggestions-dropdown {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background-color: #ffffff;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
  max-height: 250px;
  overflow-y: auto;
  z-index: 200;
  margin-top: 4px;
}

.suggestion-item {
  padding: 0.75rem 1rem;
  border-bottom: 1px solid #f1f5f9;
  cursor: pointer;
  transition: background-color 0.15s;
}

.suggestion-item:hover {
  background-color: #f1f5f9;
}

.suggestion-item:last-child {
  border-bottom: none;
}

/* Detail Form Table items */
.details-table-wrapper {
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  overflow: hidden;
}

.details-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.88rem;
}

.details-table th, .details-table td {
  padding: 0.75rem 1rem;
  text-align: left;
  border-bottom: 1px solid #f1f5f9;
}

.details-table th {
  background-color: #f8fafc;
  color: #475569;
  font-weight: 700;
  font-size: 0.75rem;
}

.col-qty { width: 100px; }
.col-price { width: 150px; }
.col-subtotal { width: 140px; text-align: right; }
.col-delete { width: 50px; text-align: center; }

.table-number-input {
  width: 100%;
  padding: 0.4rem 0.5rem;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  outline: none;
  font-size: 0.88rem;
  background-color: #f8fafc;
  transition: all 0.2s;
  text-align: center;
}

.table-number-input:focus {
  border-color: var(--accent-color);
  background-color: #ffffff;
}

.table-number-input.price-input {
  text-align: right;
}

.btn-remove-item {
  background: none;
  border: none;
  color: #ef4444;
  font-size: 1.5rem;
  cursor: pointer;
  padding: 4px;
}

.btn-remove-item:hover {
  color: #b91c1c;
}

.empty-details {
  text-align: center;
  color: #94a3b8;
  padding: 3rem !important;
}

/* Detail Modal overrides */
.detail-modal {
  max-width: 750px;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.75rem;
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 1rem;
}

@media (max-width: 480px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }
}

.detail-info-row {
  display: flex;
  gap: 0.5rem;
  font-size: 0.88rem;
}

.detail-label {
  color: #64748b;
  font-weight: 550;
}

.detail-value {
  color: #0f172a;
}

.detail-notes {
  background-color: #fffbeb;
  border: 1px solid #fde68a;
  border-radius: 8px;
  padding: 0.75rem 1rem;
  font-size: 0.85rem;
  color: #78350f;
  margin-top: 1rem;
}

.modal-section-title {
  font-size: 1rem;
  font-weight: 700;
  color: #1e293b;
  margin: 1.5rem 0 0.75rem;
}

.detail-items-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.85rem;
}

.detail-items-table th, .detail-items-table td {
  padding: 0.7rem 1rem;
  border-bottom: 1px solid #f1f5f9;
  text-align: left;
}

.detail-items-table th {
  background-color: #f8fafc;
  color: #64748b;
  font-weight: 700;
}

.text-center { text-align: center !important; }
.text-right { text-align: right !important; }

.detail-total-box {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 1.5rem;
  padding: 1.25rem 1rem;
  background-color: #f8fafc;
  border-top: 1px solid #cbd5e1;
  margin-top: 1rem;
  border-radius: 8px;
  font-size: 0.95rem;
}

/* Modal styling */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(15, 23, 42, 0.4);
  backdrop-filter: blur(4px);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1.5rem;
}

.modal-card {
  background-color: #ffffff;
  border-radius: 16px;
  width: 100%;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
  border: 1px solid #e2e8f0;
  overflow: hidden;
  animation: modalEnter 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
}

@keyframes modalEnter {
  from { transform: scale(0.95); opacity: 0; }
  to { transform: scale(1); opacity: 1; }
}

.modal-header {
  padding: 1.25rem 1.5rem;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  font-size: 1.15rem;
  font-weight: 700;
  color: #0f172a;
}

.close-modal-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  color: #94a3b8;
  cursor: pointer;
}

.close-modal-btn:hover {
  color: #0f172a;
}

.modal-body {
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  max-height: 70vh;
  overflow-y: auto;
}

.modal-footer {
  padding: 1.25rem 1.5rem;
  border-top: 1px solid #e2e8f0;
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
}

.btn-modal-cancel {
  background-color: #f1f5f9;
  color: #475569;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  padding: 0.55rem 1.2rem;
  font-size: 0.88rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-modal-cancel:hover {
  background-color: #e2e8f0;
}

.btn-modal-submit {
  background-color: var(--accent-color);
  color: white;
  border: none;
  border-radius: 8px;
  padding: 0.55rem 1.2rem;
  font-size: 0.88rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-modal-submit:hover:not(:disabled) {
  background-color: var(--accent-hover);
}
</style>
