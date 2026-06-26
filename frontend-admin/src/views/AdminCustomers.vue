<template>
  <AdminLayout>
    <div class="admin-customers-page">
      <!-- Page Header -->
      <div class="page-header">
        <div>
          <h1 class="page-title">Quản lý Khách hàng</h1>
          <p class="page-subtitle">Quản lý tài khoản khách hàng, điểm tích lũy, phân hạng thành viên và trạng thái hoạt động.</p>
        </div>
        <button @click="openCreateModal" class="btn-primary-admin">+ Thêm mới khách hàng</button>
      </div>

      <!-- Stats Grid -->
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-info">
            <span class="stat-label">Tổng khách hàng</span>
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
            <span class="stat-label">Tổng điểm tích lũy</span>
            <span class="stat-value">{{ stats.totalPoints }}</span>
          </div>
          <div class="stat-icon-wrapper orange">🏆</div>
        </div>
        <div class="stat-card">
          <div class="stat-info">
            <span class="stat-label">Thành viên Diamond</span>
            <span class="stat-value text-purple">{{ stats.diamond }}</span>
          </div>
          <div class="stat-icon-wrapper purple">💎</div>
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
            placeholder="Tìm theo tên, email, số điện thoại..." 
            class="filter-input-search"
          />
          <button 
            v-if="filters.keyword" 
            type="button" 
            @click="clearSearch" 
            class="clear-search-btn"
          >
            &times;
          </button>
        </div>
        
        <div class="filter-actions">
          <div class="filter-group">
            <label class="filter-label">Hạng thành viên:</label>
            <select v-model="filters.hangThanhVien" @change="handleRankFilterChange" class="filter-select">
              <option value="">Tất cả hạng</option>
              <option value="BRONZE">Đồng (Bronze)</option>
              <option value="SILVER">Bạc (Silver)</option>
              <option value="GOLD">Vàng (Gold)</option>
              <option value="DIAMOND">Kim cương (Diamond)</option>
            </select>
          </div>
          <div class="filter-group">
            <label class="filter-label">Trạng thái:</label>
            <select v-model="filters.active" @change="fetchCustomers" class="filter-select">
              <option :value="null">Tất cả</option>
              <option :value="true">Hoạt động</option>
              <option :value="false">Tạm khóa</option>
            </select>
          </div>
        </div>
      </div>

      <!-- Listing Panel -->
      <div class="customers-panel">
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải dữ liệu khách hàng...</p>
        </div>
        
        <div v-else class="table-wrapper">
          <table class="customers-table">
            <thead>
              <tr>
                <th class="col-id">ID</th>
                <th>KHÁCH HÀNG</th>
                <th>EMAIL / ĐIỆN THOẠI</th>
                <th>HẠNG THÀNH VIÊN</th>
                <th>ĐIỂM TÍCH LŨY</th>
                <th class="col-status">TRẠNG THÁI</th>
                <th class="col-actions">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="c in customers" :key="c.id">
                <td>#{{ c.id }}</td>
                <td>
                  <div class="customer-info-cell">
                    <div class="customer-avatar">
                      <img v-if="c.anhDaiDien" :src="c.anhDaiDien" alt="Avatar" @error="handleAvatarError" />
                      <span v-else class="avatar-placeholder">{{ getInitials(c.hoTen) }}</span>
                    </div>
                    <div>
                      <div class="customer-name font-bold text-dark">{{ c.hoTen }}</div>
                      <div class="customer-username text-muted">@{{ c.tenDangNhap }}</div>
                    </div>
                  </div>
                </td>
                <td>
                  <div class="contact-email">{{ c.email }}</div>
                  <div class="contact-phone text-muted text-sm">{{ c.soDienThoai || 'Chưa cập nhật' }}</div>
                </td>
                <td>
                  <span :class="['badge-rank', getRankClass(c.hangThanhVien)]">
                    {{ getRankLabel(c.hangThanhVien) }}
                  </span>
                </td>
                <td class="font-bold text-dark">{{ c.diemTichLuy }} điểm</td>
                <td>
                  <label class="switch">
                    <input 
                      type="checkbox" 
                      :checked="c.trangThaiHoatDong" 
                      @change="toggleCustomerStatus(c)"
                    />
                    <span class="slider round"></span>
                  </label>
                  <span :class="['status-label-inline', c.trangThaiHoatDong ? 'active' : 'inactive']">
                    {{ c.trangThaiHoatDong ? 'Hoạt động' : 'Tạm khóa' }}
                  </span>
                </td>
                <td class="col-actions-cell">
                  <router-link :to="`/admin/invoices?keyword=${c.soDienThoai}`" class="btn-action edit" style="text-decoration: none; display: inline-block; background-color: rgba(16, 185, 129, 0.08); color: #10b981; margin-right: 0.25rem;">
                    📄 Lịch sử
                  </router-link>
                  <button @click="openPointModal(c)" class="btn-action point" style="background-color: rgba(245, 158, 11, 0.1); color: #f59e0b; border: none; margin-right: 0.25rem;">
                    ⭐️ Điểm
                  </button>
                  <button @click="openEditModal(c)" class="btn-action edit">Sửa</button>
                  <button @click="deleteCustomer(c.id)" class="btn-action delete">Xóa</button>
                </td>
              </tr>
              <tr v-if="customers.length === 0">
                <td colspan="7" class="empty-row">Không tìm thấy khách hàng nào khớp với điều kiện.</td>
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

      <!-- Add/Edit Customer Modal -->
      <div class="modal-overlay" v-if="showModal" @click.self="closeModal">
        <div class="modal-card">
          <div class="modal-header">
            <h3>{{ isEdit ? 'Cập nhật tài khoản khách hàng' : 'Thêm mới khách hàng' }}</h3>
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
                    placeholder="Ví dụ: khiemnv" 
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
                    :placeholder="isEdit ? 'Để trống nếu không muốn đổi mật khẩu' : 'Nhập mật khẩu'" 
                    :required="!isEdit"
                  />
                </div>
              </div>

              <div class="form-group">
                <label class="form-label required">Họ và tên</label>
                <input 
                  type="text" 
                  v-model="form.hoTen" 
                  class="form-input" 
                  placeholder="Ví dụ: Nguyễn Văn Khiêm" 
                  required 
                />
              </div>

              <div class="form-grid-modal">
                <div class="form-group">
                  <label class="form-label required">Email</label>
                  <input 
                    type="email" 
                    v-model="form.email" 
                    class="form-input" 
                    placeholder="khiemnv@gmail.com" 
                    required 
                  />
                </div>

                <div class="form-group">
                  <label class="form-label">Số điện thoại</label>
                  <input 
                    type="text" 
                    v-model="form.soDienThoai" 
                    class="form-input" 
                    placeholder="0912345678" 
                  />
                </div>
              </div>

              <div class="form-grid-modal">
                <div class="form-group">
                  <label class="form-label">Điểm tích lũy</label>
                  <input 
                    type="number" 
                    v-model.number="form.diemTichLuy" 
                    class="form-input" 
                    min="0" 
                    placeholder="0" 
                  />
                </div>

                <div class="form-group">
                  <label class="form-label">Hạng thành viên dự kiến</label>
                  <div class="computed-rank-preview">
                    <span :class="['badge-rank', getRankClass(previewRank)]">
                      {{ getRankLabel(previewRank) }}
                    </span>
                    <span class="preview-tip">(Tự động tính từ điểm tích lũy)</span>
                  </div>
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
                  Kích hoạt tài khoản (Cho phép đăng nhập mua sắm)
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

      <!-- Point Adjustment Modal -->
      <div class="modal-overlay" v-if="showPointModal" @click.self="closePointModal">
        <div class="modal-card">
          <div class="modal-header">
            <h3>Điều chỉnh điểm tích lũy</h3>
            <button class="close-modal-btn" @click="closePointModal">&times;</button>
          </div>
          
          <form @submit.prevent="submitPointAdjustment">
            <div class="modal-body">
              <div class="modal-error" v-if="pointModalError">⚠️ {{ pointModalError }}</div>

              <div style="margin-bottom: 1.25rem; background-color: #f8fafc; padding: 1rem; border-radius: 8px; border: 1px dashed #cbd5e1;">
                <div style="font-weight: 600; color: #1e293b; font-size: 0.95rem; margin-bottom: 0.25rem;">
                  Khách hàng: {{ pointForm.customerName }}
                </div>
                <div style="font-size: 0.88rem; color: #475569;">
                  Điểm tích lũy hiện tại: <strong style="color: #0f172a;">{{ pointForm.currentPoints }} điểm</strong>
                </div>
              </div>

              <div class="form-group">
                <label class="form-label required">Thao tác điều chỉnh</label>
                <div style="display: flex; gap: 1.5rem; margin-top: 0.5rem;">
                  <label style="display: flex; align-items: center; gap: 0.5rem; cursor: pointer; font-size: 0.9rem; font-weight: 600; color: #10b981;">
                    <input type="radio" v-model="pointForm.actionType" value="ADD" style="accent-color: #10b981; scale: 1.1;" />
                    ➕ Cộng thêm điểm
                  </label>
                  <label style="display: flex; align-items: center; gap: 0.5rem; cursor: pointer; font-size: 0.9rem; font-weight: 600; color: #ef4444;">
                    <input type="radio" v-model="pointForm.actionType" value="SUBTRACT" style="accent-color: #ef4444; scale: 1.1;" />
                    ➖ Khấu trừ điểm
                  </label>
                </div>
              </div>

              <div class="form-group" style="margin-top: 1.25rem;">
                <label class="form-label required">Số điểm điều chỉnh</label>
                <input 
                  type="number" 
                  v-model.number="pointForm.changeValue" 
                  class="form-input" 
                  min="1" 
                  placeholder="Nhập số điểm thay đổi"
                  required
                />
              </div>

              <div class="form-group">
                <label class="form-label">Lý do điều chỉnh</label>
                <textarea 
                  v-model="pointForm.reason" 
                  class="form-input" 
                  rows="3" 
                  placeholder="Ví dụ: Đền bù dịch vụ lỗi đơn hàng, tặng điểm ngày sinh nhật..."
                  style="resize: none; font-family: inherit;"
                ></textarea>
              </div>

              <div style="margin-top: 1.5rem; padding: 1rem; border-radius: 8px; background-color: rgba(78, 115, 223, 0.04); border: 1px solid rgba(78, 115, 223, 0.12); display: flex; align-items: center; justify-content: space-between;">
                <div>
                  <div style="font-size: 0.8rem; color: #64748b; font-weight: 600;">ĐIỂM DỰ KIẾN SAU ĐỔI</div>
                  <div style="font-size: 1.3rem; font-weight: 700; color: #1e293b; margin-top: 0.2rem;">
                    {{ finalPointsPreview }} điểm
                  </div>
                </div>
                <div style="text-align: right;">
                  <div style="font-size: 0.8rem; color: #64748b; font-weight: 600; margin-bottom: 0.2rem;">HẠNG DỰ KIẾN</div>
                  <span :class="['badge-rank', getRankClass(previewPointRank)]">
                    {{ getRankLabel(previewPointRank) }}
                  </span>
                </div>
              </div>
            </div>
            
            <div class="modal-footer">
              <button type="button" class="btn-modal-cancel" @click="closePointModal">Hủy bỏ</button>
              <button type="submit" class="btn-modal-submit" :disabled="pointSaving" style="background-color: #f59e0b; color: white;">
                {{ pointSaving ? 'Đang cập nhật...' : 'Cập nhật điểm' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue';
import { useRoute } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import * as customerService from '../services/customerService';

const route = useRoute();

// State variables
const customers = ref([]);
const totalPages = ref(0);
const pageIndex = ref(0);
const pageSize = ref(10);
const loading = ref(true);
const saving = ref(false);

const stats = ref({
  total: 0,
  active: 0,
  totalPoints: 0,
  diamond: 0
});

const filters = ref({
  keyword: '',
  active: null,
  hangThanhVien: ''
});

// Modal state
const showModal = ref(false);
const isEdit = ref(false);
const selectedCustomerId = ref(null);
const modalError = ref('');
const form = ref({});

// Point Adjustment Modal state
const showPointModal = ref(false);
const pointForm = ref({
  customerId: null,
  customerName: '',
  currentPoints: 0,
  actionType: 'ADD', // 'ADD' or 'SUBTRACT'
  changeValue: 10,
  reason: ''
});
const pointModalError = ref('');
const pointSaving = ref(false);

let searchTimeout = null;

onMounted(() => {
  if (route.query.keyword) {
    filters.value.keyword = route.query.keyword;
  }
  fetchCustomers();
});

watch(() => route.query.keyword, (newKeyword) => {
  if (newKeyword !== undefined) {
    filters.value.keyword = newKeyword || '';
    pageIndex.value = 0;
    fetchCustomers();
  }
});

// Watch point values in modal form to update preview rank in real-time
const previewRank = computed(() => {
  const points = form.value.diemTichLuy || 0;
  if (points < 100) return 'BRONZE';
  if (points < 300) return 'SILVER';
  if (points < 800) return 'GOLD';
  return 'DIAMOND';
});

// Fetch Customers List from API
async function fetchCustomers() {
  loading.value = true;
  try {
    const params = {
      page: pageIndex.value,
      size: pageSize.value
    };
    if (filters.value.keyword) params.keyword = filters.value.keyword;
    if (filters.value.active !== null) params.active = filters.value.active;
    if (filters.value.hangThanhVien) params.hangThanhVien = filters.value.hangThanhVien;

    const response = await customerService.getCustomers(params);
    customers.value = response.value ? response.value.content : (response.data ? response.data.content : []);
    totalPages.value = response.value ? response.value.totalPages : (response.data ? response.data.totalPages : 0);
    
    await computeStatistics();
  } catch (error) {
    console.error('Lỗi khi nạp danh sách khách hàng:', error);
  } finally {
    loading.value = false;
  }
}

// Compute helper stats
async function computeStatistics() {
  try {
    // Get all records for stat compilation (handled locally in frontend or from page metadata)
    const response = await customerService.getCustomers({ page: 0, size: 1000 });
    const list = response.value ? response.value.content : (response.data ? response.data.content : []);
    
    stats.value.total = list.length;
    stats.value.active = list.filter(c => c.trangThaiHoatDong).length;
    stats.value.totalPoints = list.reduce((sum, c) => sum + (c.diemTichLuy || 0), 0);
    stats.value.diamond = list.filter(c => c.hangThanhVien === 'DIAMOND').length;
  } catch (error) {
    console.error('Lỗi tính toán thống kê:', error);
  }
}

// Handle debounced search input
function handleSearch() {
  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    pageIndex.value = 0;
    fetchCustomers();
  }, 400);
}

function goToPage(pIdx) {
  pageIndex.value = pIdx;
  fetchCustomers();
}

// Inline toggle active status switcher
async function toggleCustomerStatus(customer) {
  try {
    const originalStatus = customer.trangThaiHoatDong;
    customer.trangThaiHoatDong = !originalStatus;
    
    // Save updated status to server
    await customerService.updateCustomer(customer.id, {
      tenDangNhap: customer.tenDangNhap,
      email: customer.email,
      hoTen: customer.hoTen,
      soDienThoai: customer.soDienThoai,
      anhDaiDien: customer.anhDaiDien,
      diemTichLuy: customer.diemTichLuy,
      trangThaiHoatDong: customer.trangThaiHoatDong
    });
    
    await computeStatistics();
  } catch (error) {
    console.error('Lỗi chuyển đổi trạng thái:', error);
    // revert
    customer.trangThaiHoatDong = !customer.trangThaiHoatDong;
    alert('Không thể cập nhật trạng thái hoạt động.');
  }
}

// Modal Form handling
function openCreateModal() {
  isEdit.value = false;
  selectedCustomerId.value = null;
  modalError.value = '';
  form.value = {
    tenDangNhap: '',
    matKhau: '',
    hoTen: '',
    email: '',
    soDienThoai: '',
    diemTichLuy: 0,
    anhDaiDien: '',
    trangThaiHoatDong: true
  };
  showModal.value = true;
}

function openEditModal(customer) {
  isEdit.value = true;
  selectedCustomerId.value = customer.id;
  modalError.value = '';
  form.value = {
    id: customer.id,
    tenDangNhap: customer.tenDangNhap,
    matKhau: '', // Để trống khi chỉnh sửa
    hoTen: customer.hoTen,
    email: customer.email,
    soDienThoai: customer.soDienThoai || '',
    diemTichLuy: customer.diemTichLuy || 0,
    anhDaiDien: customer.anhDaiDien || '',
    trangThaiHoatDong: customer.trangThaiHoatDong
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
  
  const points = form.value.diemTichLuy;
  if (points !== null && points !== undefined && (isNaN(points) || points < 0)) {
    modalError.value = 'Điểm tích lũy không được âm!';
    return;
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
      await customerService.updateCustomer(selectedCustomerId.value, form.value);
    } else {
      await customerService.createCustomer(form.value);
    }
    
    closeModal();
    fetchCustomers();
  } catch (error) {
    console.error('Lỗi lưu khách hàng:', error);
    if (error.response && error.response.data && error.response.data.message) {
      modalError.value = error.response.data.message;
    } else {
      modalError.value = 'Lỗi kết nối hoặc dữ liệu nhập không hợp lệ. Vui lòng kiểm tra lại.';
    }
  } finally {
    saving.value = false;
  }
}

// Delete Customer
async function deleteCustomer(id) {
  if (confirm('Bạn có chắc chắn muốn xóa khách hàng này không? Hành động này sẽ xóa dữ liệu vĩnh viễn.')) {
    try {
      await customerService.deleteCustomer(id);
      fetchCustomers();
      alert('Đã xóa tài khoản khách hàng thành công.');
    } catch (error) {
      console.error('Lỗi khi xóa khách hàng:', error);
      alert('Không thể xóa khách hàng này! Khách hàng có thể đã phát sinh lịch sử giao dịch hoặc hóa đơn.');
    }
  }
}

// Helpers
function getInitials(name) {
  if (!name) return 'KH';
  const parts = name.trim().split(' ');
  if (parts.length === 1) return parts[0].substring(0, 2).toUpperCase();
  return (parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
}

function handleAvatarError(e) {
  e.target.style.display = 'none';
}

function getRankClass(rank) {
  if (!rank) return 'bronze';
  return rank.toLowerCase();
}

function getRankLabel(rank) {
  const labels = {
    BRONZE: 'Đồng (Bronze)',
    SILVER: 'Bạc (Silver)',
    GOLD: 'Vàng (Gold)',
    DIAMOND: 'Kim cương (Diamond)'
  };
  return labels[rank] || rank;
}

function handleRankFilterChange() {
  pageIndex.value = 0;
  fetchCustomers();
}

function clearSearch() {
  filters.value.keyword = '';
  pageIndex.value = 0;
  fetchCustomers();
}

// Point adjustment wizard
const finalPointsPreview = computed(() => {
  const current = pointForm.value.currentPoints || 0;
  const change = pointForm.value.changeValue || 0;
  if (pointForm.value.actionType === 'ADD') {
    return current + change;
  } else {
    return Math.max(0, current - change);
  }
});

const previewPointRank = computed(() => {
  const pts = finalPointsPreview.value;
  if (pts < 100) return 'BRONZE';
  if (pts < 300) return 'SILVER';
  if (pts < 800) return 'GOLD';
  return 'DIAMOND';
});

function openPointModal(customer) {
  pointModalError.value = '';
  pointForm.value = {
    customerId: customer.id,
    customerName: customer.hoTen,
    currentPoints: customer.diemTichLuy || 0,
    actionType: 'ADD',
    changeValue: 10,
    reason: ''
  };
  showPointModal.value = true;
}

function closePointModal() {
  showPointModal.value = false;
  pointForm.value = {};
  pointModalError.value = '';
}

async function submitPointAdjustment() {
  pointModalError.value = '';
  const change = pointForm.value.changeValue;
  if (change === null || change === undefined || isNaN(change) || change <= 0) {
    pointModalError.value = 'Số điểm thay đổi phải lớn hơn 0!';
    return;
  }
  if (pointForm.value.actionType === 'SUBTRACT' && change > pointForm.value.currentPoints) {
    pointModalError.value = 'Số điểm trừ không được vượt quá số điểm tích lũy hiện tại!';
    return;
  }
  
  pointSaving.value = true;
  try {
    const c = customers.value.find(x => x.id === pointForm.value.customerId);
    if (!c) {
      throw new Error('Không tìm thấy thông tin khách hàng hiện tại.');
    }
    
    const newPoints = finalPointsPreview.value;
    
    await customerService.updateCustomer(c.id, {
      tenDangNhap: c.tenDangNhap,
      email: c.email,
      hoTen: c.hoTen,
      soDienThoai: c.soDienThoai,
      anhDaiDien: c.anhDaiDien,
      diemTichLuy: newPoints,
      trangThaiHoatDong: c.trangThaiHoatDong
    });
    
    closePointModal();
    fetchCustomers();
  } catch (error) {
    console.error('Lỗi khi điều chỉnh điểm:', error);
    pointModalError.value = 'Không thể cập nhật điểm tích lũy. Vui lòng kiểm tra lại.';
  } finally {
    pointSaving.value = false;
  }
}
</script>

<style scoped>
.admin-customers-page {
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
  grid-template-columns: repeat(4, 1fr);
  gap: 1.25rem;
}

@media (max-width: 1024px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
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

.text-purple {
  color: #6f42c1 !important;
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
.stat-icon-wrapper.orange { background-color: rgba(246, 194, 62, 0.1); color: var(--color-warning); }
.stat-icon-wrapper.purple { background-color: rgba(111, 66, 193, 0.1); color: #6f42c1; }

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
  padding: 0.55rem 2.2rem 0.55rem 2.2rem;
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

/* Customers Table Grid styling */
.customers-panel {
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

.customers-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.88rem;
}

.customers-table th, .customers-table td {
  padding: 0.85rem 1.25rem;
  text-align: left;
  border-bottom: 1px solid #f1f5f9;
}

.customers-table th {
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

/* Customer Info cell with avatar */
.customer-info-cell {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.customer-avatar {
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

.customer-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  font-weight: 700;
  color: var(--accent-color);
  font-size: 0.85rem;
}

.customer-name {
  font-size: 0.9rem;
}

.customer-username {
  font-size: 0.75rem;
}

.text-dark { color: #1e293b; }
.font-bold { font-weight: 600; }
.text-muted { color: var(--text-muted); }
.text-sm { font-size: 0.75rem; }

/* VIP Rank Badge designs */
.badge-rank {
  display: inline-block;
  padding: 0.25rem 0.6rem;
  font-size: 0.72rem;
  font-weight: 700;
  border-radius: 99px;
  text-transform: uppercase;
  letter-spacing: 0.3px;
  box-shadow: 0 1px 2px rgba(0,0,0,0.05);
}

.badge-rank.diamond {
  background: linear-gradient(135deg, #f3e8ff, #e9d5ff);
  color: #6b21a8;
  border: 1px solid #d8b4fe;
}

.badge-rank.gold {
  background: linear-gradient(135deg, #fef3c7, #fde68a);
  color: #92400e;
  border: 1px solid #fcd34d;
}

.badge-rank.silver {
  background: linear-gradient(135deg, #f1f5f9, #e2e8f0);
  color: #475569;
  border: 1px solid #cbd5e1;
}

.badge-rank.bronze {
  background: linear-gradient(135deg, #ffedd5, #fed7aa);
  color: #9a3412;
  border: 1px solid #fdbb2d;
}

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

.btn-action.point {
  background-color: rgba(245, 158, 11, 0.1);
  color: #f59e0b;
}

.btn-action.point:hover {
  background-color: #f59e0b;
  color: white;
}

.clear-search-btn {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  background: transparent;
  border: none;
  font-size: 1.2rem;
  color: #94a3b8;
  cursor: pointer;
  padding: 0 4px;
  line-height: 1;
  display: flex;
  align-items: center;
}

.clear-search-btn:hover {
  color: #475569;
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

/* Membership preview */
.computed-rank-preview {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  height: 38px;
}

.preview-tip {
  font-size: 0.75rem;
  color: #64748b;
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
