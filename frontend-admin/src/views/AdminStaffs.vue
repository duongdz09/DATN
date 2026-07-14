<template>
  <AdminLayout>
    <div class="admin-staffs-page">
      <!-- Page Header -->
      <div class="page-header">
        <div>
          <h1 class="page-title">Quản lý Nhân viên</h1>
          <p class="page-subtitle">Quản lý tài khoản nhân viên bán hàng, thông tin liên hệ và phân quyền hoạt động.</p>
        </div>
        <button @click="openCreateModal" class="btn-primary-admin">+ Thêm mới nhân viên</button>
      </div>

      <!-- Stats Grid -->
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-info">
            <span class="stat-label">Tổng nhân viên</span>
            <span class="stat-value">{{ stats.total }}</span>
          </div>
          <div class="stat-icon-wrapper blue">👥</div>
        </div>
        <div class="stat-card">
          <div class="stat-info">
            <span class="stat-label">Đang hoạt động</span>
            <span class="stat-value text-success">{{ stats.active }}</span>
          </div>
          <div class="stat-icon-wrapper green">✅</div>
        </div>
        <div class="stat-card">
          <div class="stat-info">
            <span class="stat-label">Tạm khóa</span>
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
            placeholder="Tìm nhân viên theo tên, email, số điện thoại..." 
            class="filter-input-search"
          />
        </div>
        
        <div class="filter-actions">
          <div class="filter-group">
            <label class="filter-label">Trạng thái:</label>
            <select v-model="filters.active" @change="fetchStaffs" class="filter-select">
              <option :value="null">Tất cả</option>
              <option :value="true">Hoạt động</option>
              <option :value="false">Tạm khóa</option>
            </select>
          </div>
        </div>
      </div>

      <!-- Listing Panel -->
      <div class="staffs-panel">
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải danh sách nhân viên...</p>
        </div>
        
        <div v-else class="table-wrapper">
          <table class="staffs-table">
            <thead>
              <tr>
                <th class="col-id">ID</th>
                <th>NHÂN VIÊN</th>
                <th>EMAIL / ĐIỆN THOẠI</th>
                <th>NGÀY THAM GIA</th>
                <th class="col-status">TRẠNG THÁI</th>
                <th class="col-actions">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="s in staffs" :key="s.id">
                <td>#{{ s.id }}</td>
                <td>
                  <div class="staff-info-cell">
                    <div class="staff-avatar">
                      <img v-if="s.anhDaiDien" :src="s.anhDaiDien" alt="Avatar" @error="handleAvatarError" />
                      <span v-else class="avatar-placeholder">{{ getInitials(s.hoTen) }}</span>
                    </div>
                    <div>
                      <div class="staff-name font-bold text-dark">{{ s.hoTen }}</div>
                      <div class="staff-username text-muted">@{{ s.tenDangNhap }}</div>
                    </div>
                  </div>
                </td>
                <td>
                  <div class="contact-email">{{ s.email }}</div>
                  <div class="contact-phone text-muted text-sm">{{ s.soDienThoai || 'Chưa cập nhật' }}</div>
                </td>
                <td class="text-muted">{{ formatDate(s.ngayTao) }}</td>
                <td>
                  <label class="switch">
                    <input 
                      type="checkbox" 
                      :checked="s.trangThaiHoatDong" 
                      @change="toggleStaffStatus(s)"
                    />
                    <span class="slider round"></span>
                  </label>
                  <span :class="['status-label-inline', s.trangThaiHoatDong ? 'active' : 'inactive']">
                    {{ s.trangThaiHoatDong ? 'Hoạt động' : 'Tạm khóa' }}
                  </span>
                </td>
                <td class="col-actions-cell">
                  <button @click="openEditModal(s)" class="btn-action edit" title="Sửa thông tin">✏️</button>
                  <button @click="deleteStaff(s.id)" class="btn-action delete" title="Xóa nhân viên">🗑️</button>
                </td>
              </tr>
              <tr v-if="staffs.length === 0">
                <td colspan="6" class="empty-row">Không tìm thấy nhân viên nào khớp với điều kiện.</td>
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

      <!-- Add/Edit Staff Modal -->
      <div class="modal-overlay" v-if="showModal" @click.self="closeModal">
        <div class="modal-card">
          <div class="modal-header">
            <h3>{{ isEdit ? 'Cập nhật thông tin nhân viên' : 'Thêm mới nhân viên' }}</h3>
            <button class="close-modal-btn" @click="closeModal">&times;</button>
          </div>
          
          <form @submit.prevent="submitForm">
            <div class="modal-body">
              <div class="modal-error" v-if="modalError">⚠️ {{ modalError }}</div>

              <div class="form-grid-modal">
                <div class="form-group">
                  <label class="form-label required">Tên đăng nhập (Username)</label>
                  <input 
                    type="text" 
                    v-model="form.tenDangNhap" 
                    class="form-input" 
                    placeholder="Ví dụ: staff1" 
                    required 
                    :disabled="isEdit"
                  />
                </div>

                <div class="form-group">
                  <label class="form-label" :class="{ required: !isEdit }">Mật khẩu</label>
                  <input 
                    type="password" 
                    v-model="form.matKhau" 
                    class="form-input" 
                    :placeholder="isEdit ? 'Để trống nếu không thay đổi' : 'Nhập mật khẩu'" 
                    :required="!isEdit"
                  />
                </div>
              </div>

              <div class="form-group">
                <label class="form-label required">Họ và tên nhân viên</label>
                <input 
                  type="text" 
                  v-model="form.hoTen" 
                  class="form-input" 
                  placeholder="Ví dụ: Nguyễn Văn Nhân" 
                  required 
                />
              </div>

              <div class="form-grid-modal">
                <div class="form-group">
                  <label class="form-label required">Email liên hệ</label>
                  <input 
                    type="email" 
                    v-model="form.email" 
                    class="form-input" 
                    placeholder="staff1@shoeshop.com" 
                    required 
                  />
                </div>

                <div class="form-group">
                  <label class="form-label">Số điện thoại</label>
                  <input 
                    type="text" 
                    v-model="form.soDienThoai" 
                    class="form-input" 
                    placeholder="0988888888" 
                  />
                </div>
              </div>

              <div class="form-group">
                <label class="form-label">Ảnh đại diện (URL)</label>
                <input 
                  type="text" 
                  v-model="form.anhDaiDien" 
                  class="form-input" 
                  placeholder="https://example.com/avatar.jpg" 
                />
              </div>

              <div class="form-group checkbox-group-modal">
                <label class="checkbox-container">
                  <input type="checkbox" v-model="form.trangThaiHoatDong" />
                  <span class="checkmark"></span>
                  Kích hoạt tài khoản (Cho phép nhân viên đăng nhập)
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
import { ref, onMounted, computed } from 'vue';
import AdminLayout from '../components/AdminLayout.vue';
import * as staffService from '../services/staffService';

// State variables
const staffs = ref([]);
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
const selectedStaffId = ref(null);
const modalError = ref('');
const form = ref({});

let searchTimeout = null;

onMounted(() => {
  fetchStaffs();
});

// Fetch Staff List from API
async function fetchStaffs() {
  loading.value = true;
  try {
    const params = {
      page: pageIndex.value,
      size: pageSize.value
    };
    if (filters.value.keyword) params.keyword = filters.value.keyword;
    if (filters.value.active !== null) params.active = filters.value.active;

    const response = await staffService.getStaffs(params);
    staffs.value = response.value ? response.value.content : (response.data ? response.data.content : []);
    totalPages.value = response.value ? response.value.totalPages : (response.data ? response.data.totalPages : 0);
    
    await computeStatistics();
  } catch (error) {
    console.error('Lỗi khi nạp danh sách nhân viên:', error);
  } finally {
    loading.value = false;
  }
}

// Compute helper stats
async function computeStatistics() {
  try {
    const response = await staffService.getStaffs({ page: 0, size: 1000 });
    const list = response.value ? response.value.content : (response.data ? response.data.content : []);
    
    stats.value.total = list.length;
    stats.value.active = list.filter(s => s.trangThaiHoatDong).length;
    stats.value.inactive = list.filter(s => !s.trangThaiHoatDong).length;
  } catch (error) {
    console.error('Lỗi tính toán thống kê nhân viên:', error);
  }
}

// Handle debounced search input
function handleSearch() {
  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    pageIndex.value = 0;
    fetchStaffs();
  }, 400);
}

function goToPage(pIdx) {
  pageIndex.value = pIdx;
  fetchStaffs();
}

// Inline toggle active status switcher
async function toggleStaffStatus(staff) {
  try {
    const originalStatus = staff.trangThaiHoatDong;
    staff.trangThaiHoatDong = !originalStatus;
    
    // Save updated status to server
    await staffService.updateStaff(staff.id, {
      tenDangNhap: staff.tenDangNhap,
      email: staff.email,
      hoTen: staff.hoTen,
      soDienThoai: staff.soDienThoai,
      anhDaiDien: staff.anhDaiDien,
      trangThaiHoatDong: staff.trangThaiHoatDong
    });
    
    await computeStatistics();
  } catch (error) {
    console.error('Lỗi chuyển đổi trạng thái nhân viên:', error);
    staff.trangThaiHoatDong = !staff.trangThaiHoatDong;
    alert('Không thể cập nhật trạng thái hoạt động.');
  }
}

// Modal Form handling
function openCreateModal() {
  isEdit.value = false;
  selectedStaffId.value = null;
  modalError.value = '';
  form.value = {
    tenDangNhap: '',
    matKhau: '',
    hoTen: '',
    email: '',
    soDienThoai: '',
    anhDaiDien: '',
    trangThaiHoatDong: true
  };
  showModal.value = true;
}

function openEditModal(staff) {
  isEdit.value = true;
  selectedStaffId.value = staff.id;
  modalError.value = '';
  form.value = {
    id: staff.id,
    tenDangNhap: staff.tenDangNhap,
    matKhau: '',
    hoTen: staff.hoTen,
    email: staff.email,
    soDienThoai: staff.soDienThoai || '',
    anhDaiDien: staff.anhDaiDien || '',
    trangThaiHoatDong: staff.trangThaiHoatDong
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
  const username = (form.value.tenDangNhap || '').trim();
  if (!username) {
    modalError.value = 'Tên đăng nhập không được để trống!';
    return;
  }
  const usernamePattern = /^[a-zA-Z0-9_]{3,20}$/;
  if (!usernamePattern.test(username)) {
    modalError.value = 'Tên đăng nhập phải dài từ 3-20 ký tự, chỉ chứa chữ cái, số và dấu gạch dưới (_)';
    return;
  }
  
  if (!isEdit.value) {
    const password = form.value.matKhau;
    if (!password || password.length < 6) {
      modalError.value = 'Mật khẩu bắt buộc và phải có ít nhất 6 ký tự!';
      return;
    }
  } else {
    const password = form.value.matKhau;
    if (password && password.length < 6) {
      modalError.value = 'Mật khẩu mới phải có ít nhất 6 ký tự!';
      return;
    }
  }
  
  const fullname = (form.value.hoTen || '').trim();
  if (!fullname) {
    modalError.value = 'Họ và tên không được để trống!';
    return;
  }
  if (fullname.length < 3) {
    modalError.value = 'Họ và tên phải có ít nhất 3 ký tự!';
    return;
  }
  
  const emailVal = (form.value.email || '').trim();
  if (!emailVal) {
    modalError.value = 'Email liên hệ không được để trống!';
    return;
  }
  const emailPattern = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
  if (!emailPattern.test(emailVal)) {
    modalError.value = 'Email không đúng định dạng!';
    return;
  }
  
  const phone = (form.value.soDienThoai || '').trim();
  if (phone) {
    const phonePattern = /^(0[3|5|7|8|9])[0-9]{8}$/;
    if (!phonePattern.test(phone)) {
      modalError.value = 'Số điện thoại không hợp lệ (Phải là 10 số bắt đầu bằng 03/05/07/08/09)';
      return;
    }
  }
  
  const avatar = (form.value.anhDaiDien || '').trim();
  if (avatar) {
    const urlPattern = /^(https?:\/\/)?([\w.-]+)+([\w\-_.~:/?#[\]@!$&'()*+,;=.]+)+$/;
    if (!urlPattern.test(avatar)) {
      modalError.value = 'Đường dẫn ảnh đại diện không hợp lệ!';
      return;
    }
  }
  
  saving.value = true;
  
  try {
    if (isEdit.value) {
      await staffService.updateStaff(selectedStaffId.value, form.value);
      alert('Cập nhật nhân viên thành công!');
    } else {
      await staffService.createStaff(form.value);
      alert('Thêm mới nhân viên thành công!');
    }
    
    closeModal();
    fetchStaffs();
  } catch (error) {
    console.error('Lỗi lưu nhân viên:', error);
    if (error.response && error.response.data && error.response.data.message) {
      modalError.value = error.response.data.message;
    } else {
      modalError.value = 'Lỗi kết nối hoặc dữ liệu nhập không hợp lệ. Vui lòng kiểm tra lại.';
    }
  } finally {
    saving.value = false;
  }
}

// Delete Staff
async function deleteStaff(id) {
  if (confirm('Bạn có chắc chắn muốn xóa nhân viên này không? Hành động này sẽ xóa tài khoản vĩnh viễn.')) {
    try {
      await staffService.deleteStaff(id);
      fetchStaffs();
      alert('Đã xóa tài khoản nhân viên thành công.');
    } catch (error) {
      console.error('Lỗi khi xóa nhân viên:', error);
      alert('Không thể xóa nhân viên này! Nhân viên có thể đã phát sinh lịch sử giao dịch hoặc hóa đơn bán lẻ.');
    }
  }
}

// Helpers
function getInitials(name) {
  if (!name) return 'NV';
  const parts = name.trim().split(' ');
  if (parts.length === 1) return parts[0].substring(0, 2).toUpperCase();
  return (parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
}

function handleAvatarError(e) {
  e.target.style.display = 'none';
}

function formatDate(dateStr) {
  if (!dateStr) return 'Chưa rõ';
  const date = new Date(dateStr);
  return date.toLocaleDateString('vi-VN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  });
}
</script>

<style scoped>
.admin-staffs-page {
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

.text-danger {
  color: var(--color-error) !important;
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
.stat-icon-wrapper.red { background-color: rgba(231, 74, 59, 0.1); color: var(--color-error); }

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

/* Staffs Table Grid styling */
.staffs-panel {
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

.staffs-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.88rem;
}

.staffs-table th, .staffs-table td {
  padding: 0.85rem 1.25rem;
  text-align: left;
  border-bottom: 1px solid #f1f5f9;
}

.staffs-table th {
  background-color: #f8f9fc;
  color: #64748b;
  font-weight: 700;
  font-size: 0.72rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.col-id { width: 70px; }
.col-status { width: 140px; }
.col-actions { width: 140px; text-align: right; }
.col-actions-cell { text-align: right; }

/* Staff Info cell with avatar */
.staff-info-cell {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.staff-avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  overflow: hidden;
  background-color: #eaecf8;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border: 1px solid #cbd5e1;
}

.staff-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  font-weight: 700;
  color: var(--accent-color);
  font-size: 0.85rem;
}

.staff-name {
  font-size: 0.9rem;
}

.staff-username {
  font-size: 0.75rem;
}

.text-dark { color: #1e293b; }
.font-bold { font-weight: 600; }
.text-muted { color: var(--text-muted); }
.text-sm { font-size: 0.75rem; }

/* Switch design */
.switch {
  position: relative;
  display: inline-block;
  width: 32px;
  height: 18px;
  vertical-align: middle;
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

.status-label-inline {
  font-size: 0.75rem;
  margin-left: 0.4rem;
  font-weight: 600;
}

.status-label-inline.active { color: var(--color-success); }
.status-label-inline.inactive { color: var(--color-error); }

.empty-row {
  text-align: center;
  padding: 3rem !important;
  color: #94a3b8;
}

/* Actions buttons styling */
.btn-action {
  padding: 0.35rem 0.65rem;
  border-radius: 6px;
  font-size: 0.78rem;
  font-weight: 600;
  margin-left: 0.3rem;
  transition: all 0.15s ease;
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

/* Pagination control */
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

/* Modal Overlay & Card design */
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
  max-width: 550px;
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
}

.close-modal-btn {
  background: transparent;
  font-size: 1.5rem;
  color: #94a3b8;
  font-weight: bold;
}

.close-modal-btn:hover {
  color: #475569;
}

.modal-body {
  padding: 1.5rem;
  max-height: 400px;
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
}

.form-input:focus {
  border-color: var(--accent-color);
  box-shadow: 0 0 0 3px rgba(78, 115, 223, 0.12);
}

.form-input:disabled {
  background-color: #f1f5f9;
  color: #64748b;
  cursor: not-allowed;
}

/* Custom checkbox inside modal */
.checkbox-group-modal {
  margin-top: 1rem;
  margin-bottom: 0.5rem;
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
}

.checkbox-container:hover input ~ .checkmark {
  background-color: #ccc;
}

.checkbox-container input:checked ~ .checkmark {
  background-color: var(--accent-color);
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
}

.btn-modal-submit:hover:not(:disabled) {
  background-color: var(--accent-hover);
}

.btn-modal-submit:disabled {
  opacity: 0.7;
}
</style>
