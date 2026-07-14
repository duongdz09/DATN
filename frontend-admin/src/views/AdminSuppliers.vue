<template>
  <AdminLayout>
    <div class="admin-suppliers-page">
      <!-- Page Header -->
      <div class="page-header">
        <div>
          <h1 class="page-title">Quản lý Nhà cung cấp</h1>
          <p class="page-subtitle">Quản lý các nhà cung cấp sản phẩm và nguồn hàng nhập kho.</p>
        </div>
        <button @click="openCreateModal" class="btn-primary-admin">+ Thêm nhà cung cấp</button>
      </div>

      <!-- Stats Grid -->
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-info">
            <span class="stat-label">Tổng nhà cung cấp</span>
            <span class="stat-value">{{ stats.total }}</span>
          </div>
          <div class="stat-icon-wrapper blue">🚚</div>
        </div>
        <div class="stat-card">
          <div class="stat-info">
            <span class="stat-label">Đang hợp tác</span>
            <span class="stat-value text-success">{{ stats.active }}</span>
          </div>
          <div class="stat-icon-wrapper green">✅</div>
        </div>
        <div class="stat-card">
          <div class="stat-info">
            <span class="stat-label">Ngừng hoạt động</span>
            <span class="stat-value text-danger">{{ stats.inactive }}</span>
          </div>
          <div class="stat-icon-wrapper red">🔒</div>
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
            placeholder="Tìm kiếm theo mã, tên, SĐT nhà cung cấp..." 
            class="filter-input-search"
          />
        </div>
        
        <div class="filter-actions">
          <div class="filter-group">
            <label class="filter-label">Trạng thái:</label>
            <select v-model="filters.active" @change="fetchSuppliers" class="filter-select">
              <option :value="null">Tất cả</option>
              <option :value="1">Đang hợp tác</option>
              <option :value="0">Ngừng hoạt động</option>
            </select>
          </div>
        </div>
      </div>

      <!-- Listing Panel -->
      <div class="suppliers-panel">
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải danh sách nhà cung cấp...</p>
        </div>
        
        <div v-else class="table-wrapper">
          <table class="suppliers-table">
            <thead>
              <tr>
                <th class="col-id">MÃ NCC</th>
                <th>TÊN NHÀ CUNG CẤP</th>
                <th>ĐIỆN THOẠI / EMAIL</th>
                <th>ĐỊA CHỈ</th>
                <th class="col-status">TRẠNG THÁI</th>
                <th class="col-actions">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="s in suppliers" :key="s.id">
                <td class="font-mono font-bold">#{{ s.maNhaCungCap }}</td>
                <td>
                  <div class="supplier-name-cell">
                    <span class="supplier-avatar-placeholder">🏢</span>
                    <span class="font-bold text-dark">{{ s.tenNhaCungCap }}</span>
                  </div>
                </td>
                <td>
                  <div class="contact-phone">{{ s.soDienThoai || 'Chưa cập nhật' }}</div>
                  <div class="contact-email text-muted text-sm">{{ s.email || 'Chưa có email' }}</div>
                </td>
                <td class="text-muted address-cell" :title="s.diaChi">{{ s.diaChi || 'Chưa cập nhật' }}</td>
                <td>
                  <span :class="['status-badge', s.trangThai === 1 ? 'active' : 'inactive']">
                    {{ s.trangThai === 1 ? 'Đang hợp tác' : 'Ngừng hoạt động' }}
                  </span>
                </td>
                <td class="col-actions-cell">
                  <router-link :to="`/admin/imports?action=new&supplierId=${s.id}`" class="btn-action restore" title="Nhập hàng từ nhà cung cấp">
                    📦
                  </router-link>
                  <button @click="openEditModal(s)" class="btn-action edit" title="Sửa thông tin">✏️</button>
                  <button @click="deleteSupplier(s.id)" class="btn-action delete" title="Xóa nhà cung cấp">🗑️</button>
                </td>
              </tr>
              <tr v-if="suppliers.length === 0">
                <td colspan="6" class="empty-row">Không tìm thấy nhà cung cấp nào khớp với điều kiện.</td>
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

      <!-- Add/Edit Supplier Modal -->
      <div class="modal-overlay" v-if="showModal" @click.self="closeModal">
        <div class="modal-card">
          <div class="modal-header">
            <h3>{{ isEdit ? 'Cập nhật thông tin nhà cung cấp' : 'Thêm mới nhà cung cấp' }}</h3>
            <button class="close-modal-btn" @click="closeModal">&times;</button>
          </div>
          
          <form @submit.prevent="submitForm">
            <div class="modal-body">
              <div class="modal-error" v-if="modalError">⚠️ {{ modalError }}</div>

              <div class="form-grid-modal">
                <div class="form-group">
                  <label class="form-label required">Mã nhà cung cấp</label>
                  <input 
                    type="text" 
                    v-model="form.maNhaCungCap" 
                    class="form-input" 
                    placeholder="Ví dụ: NCC-NIKE-VN" 
                    required 
                    :disabled="isEdit"
                  />
                </div>

                <div class="form-group">
                  <label class="form-label required">Tên nhà cung cấp</label>
                  <input 
                    type="text" 
                    v-model="form.tenNhaCungCap" 
                    class="form-input" 
                    placeholder="Ví dụ: Công ty TNHH Nike Việt Nam" 
                    required 
                  />
                </div>
              </div>

              <div class="form-grid-modal">
                <div class="form-group">
                  <label class="form-label">Số điện thoại</label>
                  <input 
                    type="text" 
                    v-model="form.soDienThoai" 
                    class="form-input" 
                    placeholder="Ví dụ: 02838248888" 
                  />
                </div>

                <div class="form-group">
                  <label class="form-label">Email liên hệ</label>
                  <input 
                    type="email" 
                    v-model="form.email" 
                    class="form-input" 
                    placeholder="Ví dụ: contact@nike.com" 
                  />
                </div>
              </div>

              <div class="form-group">
                <label class="form-label">Địa chỉ trụ sở</label>
                <textarea 
                  v-model="form.diaChi" 
                  class="form-textarea" 
                  placeholder="Nhập địa chỉ chi tiết..."
                  rows="3"
                ></textarea>
              </div>

              <div class="form-group checkbox-group-modal">
                <label class="checkbox-container">
                  <input type="checkbox" v-model="form.trangThai" :true-value="1" :false-value="0" />
                  <span class="checkmark"></span>
                  Kích hoạt trạng thái hợp tác (Cho phép nhập kho nguồn hàng từ NCC này)
                </label>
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
import { ref, onMounted } from 'vue';
import AdminLayout from '../components/AdminLayout.vue';
import * as supplierService from '../services/supplierService';

// State variables
const suppliers = ref([]);
const totalPages = ref(0);
const pageIndex = ref(0);
const pageSize = ref(10);
const loading = ref(true);
const saving = ref(false);

const stats = ref({
  total: 0,
  active: 0,
  inactive: 0
});

const filters = ref({
  keyword: '',
  active: null
});

// Modal state
const showModal = ref(false);
const isEdit = ref(false);
const selectedSupplierId = ref(null);
const modalError = ref('');
const form = ref({});

let searchTimeout = null;

onMounted(() => {
  fetchSuppliers();
});

// Fetch Supplier List from API
async function fetchSuppliers() {
  loading.value = true;
  try {
    const params = {
      page: pageIndex.value,
      size: pageSize.value
    };
    if (filters.value.keyword) params.keyword = filters.value.keyword;
    if (filters.value.active !== null) params.active = filters.value.active;

    const response = await supplierService.getSuppliers(params);
    suppliers.value = response.value ? response.value.content : (response.data ? response.data.content : []);
    totalPages.value = response.value ? response.value.totalPages : (response.data ? response.data.totalPages : 0);
    
    await computeStatistics();
  } catch (error) {
    console.error('Lỗi khi nạp danh sách nhà cung cấp:', error);
  } finally {
    loading.value = false;
  }
}

// Compute helper stats
async function computeStatistics() {
  try {
    const response = await supplierService.getSuppliers({ page: 0, size: 1000 });
    const list = response.value ? response.value.content : (response.data ? response.data.content : []);
    
    stats.value.total = list.length;
    stats.value.active = list.filter(s => s.trangThai === 1).length;
    stats.value.inactive = list.filter(s => s.trangThai !== 1).length;
  } catch (error) {
    console.error('Lỗi tính toán thống kê nhà cung cấp:', error);
  }
}

// Handle debounced search input
function handleSearch() {
  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    pageIndex.value = 0;
    fetchSuppliers();
  }, 400);
}

function goToPage(pIdx) {
  pageIndex.value = pIdx;
  fetchSuppliers();
}

// Modal Form handling
function openCreateModal() {
  isEdit.value = false;
  selectedSupplierId.value = null;
  modalError.value = '';
  form.value = {
    maNhaCungCap: '',
    tenNhaCungCap: '',
    soDienThoai: '',
    email: '',
    diaChi: '',
    trangThai: 1
  };
  showModal.value = true;
}

function openEditModal(supplier) {
  isEdit.value = true;
  selectedSupplierId.value = supplier.id;
  modalError.value = '';
  form.value = {
    id: supplier.id,
    maNhaCungCap: supplier.maNhaCungCap,
    tenNhaCungCap: supplier.tenNhaCungCap,
    soDienThoai: supplier.soDienThoai || '',
    email: supplier.email || '',
    diaChi: supplier.diaChi || '',
    trangThai: supplier.trangThai
  };
  showModal.value = true;
}

function closeModal() {
  showModal.value = false;
  form.value = {};
  modalError.value = '';
}

async function submitForm() {
  modalError.value = '';
  
  // Validations
  const name = (form.value.tenNhaCungCap || '').trim();
  if (!name) {
    modalError.value = 'Tên nhà cung cấp không được để trống!';
    return;
  }
  if (name.length < 3) {
    modalError.value = 'Tên nhà cung cấp phải có ít nhất 3 ký tự!';
    return;
  }
  
  const phone = (form.value.soDienThoai || '').trim();
  if (phone) {
    const phonePattern = /^(0[3|5|7|8|9])[0-9]{8}$/;
    const fixedPhonePattern = /^(02)[0-9]{8,9}$/;
    if (!phonePattern.test(phone) && !fixedPhonePattern.test(phone)) {
      modalError.value = 'Số điện thoại không hợp lệ (Phải là số di động 10 chữ số hoặc số cố định bắt đầu bằng 02)';
      return;
    }
  }
  
  const emailVal = (form.value.email || '').trim();
  if (emailVal) {
    const emailPattern = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
    if (!emailPattern.test(emailVal)) {
      modalError.value = 'Email liên hệ không đúng định dạng!';
      return;
    }
  }
  
  saving.value = true;
  
  try {
    if (isEdit.value) {
      await supplierService.updateSupplier(selectedSupplierId.value, form.value);
      alert('Cập nhật nhà cung cấp thành công!');
    } else {
      await supplierService.createSupplier(form.value);
      alert('Thêm mới nhà cung cấp thành công!');
    }
    
    closeModal();
    fetchSuppliers();
  } catch (error) {
    console.error('Lỗi lưu nhà cung cấp:', error);
    if (error.response && error.response.data && error.response.data.message) {
      modalError.value = error.response.data.message;
    } else {
      modalError.value = 'Lỗi kết nối hoặc dữ liệu nhập không hợp lệ. Vui lòng kiểm tra lại.';
    }
  } finally {
    saving.value = false;
  }
}

// Delete Supplier
async function deleteSupplier(id) {
  if (confirm('Bạn có chắc chắn muốn xóa nhà cung cấp này không?')) {
    try {
      await supplierService.deleteSupplier(id);
      fetchSuppliers();
      alert('Đã xóa nhà cung cấp thành công.');
    } catch (error) {
      console.error('Lỗi khi xóa nhà cung cấp:', error);
      alert('Không thể xóa nhà cung cấp này! Có thể nhà cung cấp đã có phiếu nhập kho liên kết.');
    }
  }
}
</script>

<style scoped>
.admin-suppliers-page {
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
  border: none;
  cursor: pointer;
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
  color: #1cc88a !important;
}

.text-danger {
  color: #e74a3b !important;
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
.stat-icon-wrapper.green { background-color: rgba(28, 200, 138, 0.1); color: #1cc88a; }
.stat-icon-wrapper.red { background-color: rgba(231, 74, 59, 0.1); color: #e74a3b; }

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

/* Suppliers Table Panel */
.suppliers-panel {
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

.suppliers-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.88rem;
}

.suppliers-table th, .suppliers-table td {
  padding: 0.85rem 1.25rem;
  text-align: left;
  border-bottom: 1px solid #f1f5f9;
}

.suppliers-table th {
  background-color: #f8f9fc;
  color: #64748b;
  font-weight: 700;
  font-size: 0.72rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.col-id { width: 140px; }
.col-status { width: 150px; }
.col-actions { width: 140px; text-align: right; }
.col-actions-cell { text-align: right; }

.font-mono {
  font-family: monospace;
}

.font-bold {
  font-weight: 600;
}

.text-dark {
  color: #0f172a;
}

.text-muted {
  color: #64748b;
}

.text-sm {
  font-size: 0.75rem;
}

.supplier-name-cell {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.supplier-avatar-placeholder {
  font-size: 1.25rem;
}

.address-cell {
  max-width: 250px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* Status Badge */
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

.status-badge.inactive {
  background-color: rgba(231, 74, 59, 0.1);
  color: #e74a3b;
}

/* Action Buttons */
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

.btn-action.edit {
  color: var(--accent-color);
  background-color: rgba(78, 115, 223, 0.05);
}

.btn-action.edit:hover {
  background-color: rgba(78, 115, 223, 0.15);
}

.btn-action.delete {
  color: #e74a3b;
  background-color: rgba(231, 74, 59, 0.05);
}

.btn-action.delete:hover {
  background-color: rgba(231, 74, 59, 0.15);
}

/* Empty row state */
.empty-row {
  text-align: center;
  color: #94a3b8;
  padding: 2rem !important;
}

/* Pagination panel */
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
  max-width: 600px;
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
  gap: 1rem;
  max-height: 70vh;
  overflow-y: auto;
}

.modal-error {
  background-color: rgba(231, 74, 59, 0.05);
  color: #e74a3b;
  border: 1px solid rgba(231, 74, 59, 0.15);
  padding: 0.75rem 1rem;
  border-radius: 8px;
  font-size: 0.85rem;
  font-weight: 550;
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
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.form-label {
  font-size: 0.82rem;
  font-weight: 600;
  color: #475569;
}

.form-label.required::after {
  content: ' *';
  color: #e74a3b;
}

.form-input, .form-textarea, .form-select {
  padding: 0.55rem 0.8rem;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 0.88rem;
  outline: none;
  transition: all 0.2s;
  background-color: #f8fafc;
}

.form-input:focus, .form-textarea:focus, .form-select:focus {
  border-color: var(--accent-color);
  background-color: #ffffff;
  box-shadow: 0 0 0 3px rgba(78, 115, 223, 0.1);
}

.form-textarea {
  resize: vertical;
}

.checkbox-group-modal {
  margin-top: 0.5rem;
}

.checkbox-container {
  display: block;
  position: relative;
  padding-left: 28px;
  margin-bottom: 12px;
  cursor: pointer;
  font-size: 0.85rem;
  color: #475569;
  font-weight: 550;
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
  background-color: #f1f5f9;
  border: 1px solid #cbd5e1;
  border-radius: 4px;
}

.checkbox-container:hover input ~ .checkmark {
  background-color: #e2e8f0;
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
  width: 4px;
  height: 9px;
  border: solid white;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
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

.btn-modal-submit:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}
</style>
