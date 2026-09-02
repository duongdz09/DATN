<template>
  <AdminLayout>
    <div class="admin-staffs-page">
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
                placeholder="Tìm theo mã, họ tên, tài khoản, SĐT..." 
                class="form-control input-with-icon"
              />
            </div>
          </div>

          <!-- Select Vai trò -->
          <div class="filter-item min-w-160">
            <div class="select-wrapper">
              <select v-model="filters.role" @change="handleFilterChange" class="form-control select-control">
                <option value="">Tất cả vai trò</option>
                <option value="ADMIN">Admin</option>
                <option value="STAFF">Nhân viên</option>
              </select>
            </div>
          </div>

          <!-- Select Trạng thái -->
          <div class="filter-item min-w-160">
            <div class="select-wrapper">
              <select v-model="filters.active" @change="handleFilterChange" class="form-control select-control">
                <option :value="null">Tất cả</option>
                <option :value="true">Hoạt động</option>
                <option :value="false">Ngừng hoạt động</option>
              </select>
            </div>
          </div>

          <!-- Filter Action Buttons -->
          <div class="filter-actions-group">
            <button type="button" @click="resetFilters" class="btn btn-outline-danger btn-filter-action" title="Xóa tất cả các bộ lọc">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8"></path>
                <path d="M3 3v5h5"></path>
              </svg>
              Đặt lại bộ lọc
            </button>

            <button type="button" @click="exportExcel" class="btn btn-outline-rose btn-filter-action" title="Xuất danh sách ra file Excel">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                <polyline points="14 2 14 8 20 8"></polyline>
                <line x1="16" y1="13" x2="8" y2="13"></line>
                <line x1="16" y1="17" x2="8" y2="17"></line>
                <polyline points="10 9 9 9 8 9"></polyline>
              </svg>
              Xuất Excel
            </button>

            <button type="button" @click="openCreateModal" class="btn btn-solid-red btn-filter-action" title="Khởi tạo thông tin nhân viên mới">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                <line x1="12" y1="5" x2="12" y2="19"></line>
                <line x1="5" y1="12" x2="19" y2="12"></line>
              </svg>
              Thêm nhân viên
            </button>
          </div>
        </div>
      </div>

      <!-- Main Staffs Panel ("Danh sách nhân viên") -->
      <div class="card-panel table-panel">
        <div class="panel-header-row">
          <div class="card-title-group">
            <span class="panel-icon-svg">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                <circle cx="9" cy="7" r="4"></circle>
                <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
              </svg>
            </span>
            <h2 class="card-title">Danh sách nhân viên</h2>
          </div>
        </div>

        <!-- Table Data Section -->
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải danh sách nhân viên...</p>
        </div>

        <div v-else class="table-wrapper">
          <table class="staffs-table">
            <thead>
              <tr>
                <th class="col-stt">STT</th>
                <th class="col-avatar">Ảnh</th>
                <th class="col-code">Mã NV</th>
                <th class="col-name">Họ và tên</th>
                <th class="col-email">Email</th>
                <th class="col-gender">Giới tính</th>
                <th class="col-phone">SĐT</th>
                <th class="col-address">Địa chỉ</th>
                <th class="col-role">Vai trò</th>
                <th class="col-status">Trạng thái</th>
                <th class="col-actions text-center">Hành động</th>
              </tr>
            </thead>

            <tbody>
              <tr v-for="(s, index) in filteredStaffs" :key="s.id" class="staff-row">
                <td class="col-stt-val">{{ pageIndex * pageSize + index + 1 }}</td>
                <td>
                  <div class="avatar-cell">
                    <img v-if="s.anhDaiDien" :src="s.anhDaiDien" alt="Avatar" class="avatar-img" @error="handleAvatarError" />
                    <span v-else class="avatar-placeholder">{{ getInitials(s.hoTen) }}</span>
                  </div>
                </td>
                <td>
                  <span class="staff-code-badge font-mono font-bold">{{ s.maNV || getStaffCode(s) }}</span>
                </td>
                <td>
                  <div class="staff-name-block">
                    <div class="staff-fullname font-semibold text-dark">{{ s.hoTen }}</div>
                    <div class="staff-username text-muted text-xs">@{{ s.tenDangNhap }}</div>
                  </div>
                </td>
                <td class="text-muted text-sm">{{ s.email }}</td>
                <td>{{ s.gioiTinh || 'Nam' }}</td>
                <td class="text-muted font-mono">{{ s.soDienThoai || 'Chưa cập nhật' }}</td>
                <td class="col-address-val text-sm">
                  {{ s.diaChi || 'TĐP Vĩnh Thịnh 1, Tích Sơn, Vĩnh Yên, Vĩnh Phúc' }}
                </td>
                <td>
                  <span :class="['role-badge', getRoleClass(s.vaiTro)]">
                    {{ s.vaiTro || 'Nhân viên' }}
                  </span>
                </td>
                <td>
                  <span :class="['status-pill', s.trangThaiHoatDong ? 'st-active' : 'st-inactive']">
                    {{ s.trangThaiHoatDong ? 'Hoạt động' : 'Ngừng hoạt động' }}
                  </span>
                </td>
                <td class="col-actions-cell text-center">
                  <div class="actions-group-inline">
                    <!-- Bật / Khóa tài khoản (Nút Nguồn) -->
                    <button 
                      @click="toggleStaffStatus(s)" 
                      :class="['btn-action-circle', s.trangThaiHoatDong ? 'btn-power-active' : 'btn-power-inactive']" 
                      :title="s.trangThaiHoatDong ? 'Khóa tài khoản nhân viên này' : 'Kích hoạt tài khoản nhân viên này'"
                    >
                      <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M18.36 6.64a9 9 0 1 1-12.73 0"></path>
                        <line x1="12" y1="2" x2="12" y2="12"></line>
                      </svg>
                    </button>

                    <!-- Xem chi tiết / Sửa -->
                    <button @click="openEditModal(s)" class="btn-action-circle btn-detail" title="Xem hồ sơ & Chỉnh sửa thông tin">
                      <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="#475569" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                        <circle cx="12" cy="12" r="3"></circle>
                      </svg>
                    </button>

                    <!-- Xóa nhân viên -->
                    <button @click="deleteStaff(s)" class="btn-action-circle btn-delete" title="Xóa nhân viên này">
                      <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <polyline points="3 6 5 6 21 6"></polyline>
                        <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                        <line x1="10" y1="11" x2="10" y2="17"></line>
                        <line x1="14" y1="11" x2="14" y2="17"></line>
                      </svg>
                    </button>
                  </div>
                </td>
              </tr>

              <tr v-if="filteredStaffs.length === 0">
                <td colspan="11" class="empty-row">
                  <div class="empty-state">
                    <span class="empty-icon-svg">
                      <svg viewBox="0 0 24 24" width="40" height="40" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                        <circle cx="9" cy="7" r="4"></circle>
                        <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                        <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
                      </svg>
                    </span>
                    <p>Không tìm thấy nhân viên nào phù hợp với bộ lọc.</p>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <!-- Pagination & Controls Footer -->
          <div class="table-pagination-footer">
            <div class="pagination-left">
              <span class="total-info">Tổng số: <strong>{{ totalElements }}</strong> nhân viên</span>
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

              <button @click="fetchStaffs" class="pg-btn refresh-btn" title="Tải lại dữ liệu">
                <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M21.5 2v6h-6M21.34 15.57a10 10 0 1 1-.57-8.38l5.67-5.67"></path>
                </svg>
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Floating Action Button -->
      <div class="floating-fab-container">
        <button class="fab-btn" @click="fetchStaffs" title="Làm mới danh sách nhân viên">
          <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="#ffffff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
            <circle cx="9" cy="7" r="4"></circle>
            <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
            <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
          </svg>
        </button>
      </div>

      <!-- Modal Thêm / Sửa nhân viên -->
      <div class="modal-overlay" v-if="showModal" @click.self="closeModal">
        <div class="modal-card modal-large">
          <div class="modal-header">
            <h3>{{ isEdit ? 'Chỉnh sửa thông tin nhân viên' : 'Thêm mới nhân viên' }}</h3>
            <button class="close-modal-btn" @click="closeModal">&times;</button>
          </div>

          <form @submit.prevent="submitForm" class="staff-modal-form">
            <div class="modal-body">
              <div class="form-grid-2cols">
                <!-- Avatar & Basic info -->
                <div class="form-group span-2">
                  <label class="form-label">Chọn ảnh đại diện (PNG, JPG, JPEG)</label>
                  <div class="avatar-upload-row">
                    <input type="text" v-model="form.anhDaiDien" placeholder="Dán đường dẫn ảnh hoặc URL..." class="form-control flex-1" />
                  </div>
                </div>

                <div class="form-group">
                  <label class="form-label required">Họ và tên</label>
                  <input type="text" v-model="form.hoTen" required placeholder="Nhập họ và tên nhân viên" class="form-control" />
                </div>

                <div class="form-group">
                  <label class="form-label required">Tên đăng nhập (Username)</label>
                  <input type="text" v-model="form.tenDangNhap" required :disabled="isEdit" placeholder="Nhập tên đăng nhập" class="form-control" />
                </div>

                <div class="form-group">
                  <label class="form-label required">Email</label>
                  <input type="email" v-model="form.email" required placeholder="example@gmail.com" class="form-control" />
                </div>

                <div class="form-group">
                  <label class="form-label required">Số điện thoại</label>
                  <input type="text" v-model="form.soDienThoai" required placeholder="09xxxxxxxx" class="form-control" />
                </div>

                <div class="form-group">
                  <label class="form-label" :class="{ required: !isEdit }">Mật khẩu</label>
                  <input type="password" v-model="form.matKhau" :placeholder="isEdit ? 'Để trống nếu giữ nguyên' : 'Nhập mật khẩu (Mặc định: 123456)'" class="form-control" :required="!isEdit" />
                </div>

                <div class="form-group">
                  <label class="form-label required">Vai trò</label>
                  <select v-model="form.vaiTro" class="form-control select-control">
                    <option value="STAFF">Nhân viên</option>
                    <option value="ADMIN">Admin</option>
                  </select>
                </div>

                <div class="form-group">
                  <label class="form-label">Giới tính</label>
                  <select v-model="form.gioiTinh" class="form-control select-control">
                    <option value="Nam">Nam</option>
                    <option value="Nữ">Nữ</option>
                  </select>
                </div>

                <div class="form-group">
                  <label class="form-label">Ngày sinh</label>
                  <input type="date" v-model="form.ngaySinh" class="form-control" />
                </div>

                <div class="form-group">
                  <label class="form-label">Tỉnh / Thành phố</label>
                  <select v-model="form.province" class="form-control select-control">
                    <option value="">-- Chọn Tỉnh / Thành phố --</option>
                    <option v-for="p in vietnamProvinces" :key="p" :value="p">{{ p }}</option>
                  </select>
                </div>

                <div class="form-group">
                  <label class="form-label">Quận / Huyện</label>
                  <input type="text" v-model="form.district" placeholder="Nhập Quận / Huyện" class="form-control" />
                </div>

                <div class="form-group">
                  <label class="form-label">Xã / Phường / Thị trấn</label>
                  <input type="text" v-model="form.ward" placeholder="Nhập Phường / Xã" class="form-control" />
                </div>

                <div class="form-group">
                  <label class="form-label">Địa chỉ cụ thể</label>
                  <input type="text" v-model="form.street" placeholder="Số nhà, tên đường..." class="form-control" />
                </div>

                <div class="form-group span-2 checkbox-group">
                  <label class="form-label">Trạng thái hoạt động</label>
                  <div class="toggle-checkbox-row">
                    <input type="checkbox" v-model="form.trangThaiHoatDong" id="staffActiveStatusCheck" />
                    <label for="staffActiveStatusCheck" class="font-medium">
                      {{ form.trangThaiHoatDong ? 'Tài khoản đang Hoạt động' : 'Tài khoản bị Khóa / Ngừng hoạt động' }}
                    </label>
                  </div>
                </div>
              </div>
            </div>

            <div class="modal-footer">
              <button type="button" class="btn-modal-cancel" @click="closeModal">Hủy</button>
              <button type="submit" class="btn-modal-submit">
                {{ isEdit ? 'Cập nhật' : 'Tạo nhân viên' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed } from 'vue';
import AdminLayout from '../components/AdminLayout.vue';
import * as staffService from '../services/staffService';
import * as XLSX from 'xlsx';

const staffs = ref([]);
const totalPages = ref(0);
const totalElements = ref(0);
const pageIndex = ref(0);
const pageSize = ref(10);
const loading = ref(true);

const filters = ref({
  keyword: '',
  role: '',
  active: null
});

const showModal = ref(false);
const isEdit = ref(false);
const form = ref({
  id: null,
  hoTen: '',
  tenDangNhap: '',
  email: '',
  soDienThoai: '',
  matKhau: '',
  anhDaiDien: '',
  vaiTro: 'STAFF',
  gioiTinh: 'Nam',
  ngaySinh: '',
  province: '',
  district: '',
  ward: '',
  street: '',
  trangThaiHoatDong: true
});

const apiProvinces = ref([]);

async function loadProvincesFromApi() {
  try {
    const res = await fetch('https://provinces.open-api.vn/api/v2/p/');
    const data = await res.json();
    if (Array.isArray(data) && data.length > 0) {
      apiProvinces.value = data.map(p => p.name);
    }
  } catch (err) {
    console.error('Lỗi tải danh mục Tỉnh Thành từ API:', err);
  }
}

const vietnamProvinces = computed(() => {
  if (apiProvinces.value.length > 0) {
    return apiProvinces.value;
  }
  return [
    'Hà Nội', 'TP. Hồ Chí Minh', 'Đà Nẵng', 'Hải Phòng', 'Cần Thơ', 
    'An Giang', 'Bà Rịa - Vũng Tàu', 'Bắc Giang', 'Bắc Kạn', 'Bạc Liêu', 
    'Bắc Ninh', 'Bến Tre', 'Bình Định', 'Bình Dương', 'Bình Phước', 
    'Bình Thuận', 'Cà Mau', 'Cao Bằng', 'Đắk Lắk', 'Đắk Nông', 
    'Điện Biên', 'Đồng Nai', 'Đồng Tháp', 'Gia Lai', 'Hà Giang', 
    'Hà Nam', 'Hà Tĩnh', 'Hải Dương', 'Hậu Giang', 'Hòa Bình', 
    'Hưng Yên', 'Khánh Hòa', 'Kiên Giang', 'Kon Tum', 'Lai Châu', 
    'Lâm Đồng', 'Lạng Sơn', 'Lào Cai', 'Long An', 'Nam Định', 
    'Nghệ An', 'Ninh Bình', 'Ninh Thuận', 'Phú Thọ', 'Phú Yên', 
    'Quảng Bình', 'Quảng Nam', 'Quảng Ngãi', 'Quảng Ninh', 'Quảng Trị', 
    'Sóc Trăng', 'Sơn La', 'Tây Ninh', 'Thái Bình', 'Thái Nguyên', 
    'Thanh Hóa', 'Thừa Thiên Huế', 'Tiền Giang', 'Trà Vinh', 'Tuyên Quang', 
    'Vĩnh Long', 'Vĩnh Phúc', 'Yên Bái'
  ];
});

let searchTimeout = null;

const filteredStaffs = computed(() => {
  let list = staffs.value;
  if (filters.value.role) {
    list = list.filter(s => {
      const roleStr = (s.vaiTro || '').toUpperCase();
      return roleStr.includes(filters.value.role.toUpperCase());
    });
  }
  return list;
});

onMounted(() => {
  loadProvincesFromApi();
  fetchStaffs();
});

function getInitials(name) {
  if (!name) return 'NV';
  const parts = name.trim().split(' ');
  if (parts.length === 1) return parts[0].substring(0, 2).toUpperCase();
  return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
}

function handleAvatarError(e) {
  e.target.style.display = 'none';
}

function getStaffCode(s) {
  if (!s || !s.id) return 'NV001';
  if (s.id < 100) return 'NV' + String(s.id).padStart(3, '0');
  return 'NV' + String(s.id).padStart(5, '0');
}

function getRoleClass(role) {
  if (role === 'Admin') return 'role-admin';
  return 'role-staff';
}

function buildQueryParams() {
  const params = {
    page: pageIndex.value,
    size: pageSize.value
  };

  if (filters.value.keyword && filters.value.keyword.trim()) {
    params.keyword = filters.value.keyword.trim();
  }
  if (filters.value.active !== null) {
    params.active = filters.value.active;
  }

  return params;
}

async function fetchStaffs() {
  loading.value = true;
  try {
    const params = buildQueryParams();
    const response = await staffService.getStaffs(params);
    const resData = response.data || response.value || response;

    staffs.value = resData.content || [];
    totalPages.value = resData.totalPages || 0;
    totalElements.value = resData.totalElements || 0;
  } catch (error) {
    console.error('Lỗi nạp danh sách nhân viên:', error);
  } finally {
    loading.value = false;
  }
}

function handleSearch() {
  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    pageIndex.value = 0;
    fetchStaffs();
  }, 400);
}

function handleFilterChange() {
  pageIndex.value = 0;
  fetchStaffs();
}

function resetFilters() {
  filters.value.keyword = '';
  filters.value.role = '';
  filters.value.active = null;
  pageIndex.value = 0;
  fetchStaffs();
}

function handlePageSizeChange() {
  pageIndex.value = 0;
  fetchStaffs();
}

function goToPage(pIdx) {
  if (pIdx < 0 || pIdx >= totalPages.value) return;
  pageIndex.value = pIdx;
  fetchStaffs();
}

// Toggle Staff Status
async function toggleStaffStatus(staff) {
  const newStatus = !staff.trangThaiHoatDong;
  const actionText = newStatus ? 'KÍCH HOẠT' : 'KHÓA / NGỪNG HOẠT ĐỘNG';

  if (!confirm(`Bạn có chắc chắn muốn ${actionText} tài khoản nhân viên "${staff.hoTen}" không?`)) {
    return;
  }

  try {
    const updatePayload = {
      hoTen: staff.hoTen,
      tenDangNhap: staff.tenDangNhap,
      email: staff.email,
      soDienThoai: staff.soDienThoai,
      anhDaiDien: staff.anhDaiDien,
      vaiTro: staff.vaiTro === 'Admin' ? 'ADMIN' : 'STAFF',
      trangThaiHoatDong: newStatus
    };

    await staffService.updateStaff(staff.id, updatePayload);
    staff.trangThaiHoatDong = newStatus;

    // Broadcast real-time change to all open tabs
    try {
      const bc = new BroadcastChannel('admin_data_channel');
      bc.postMessage({
        type: 'STAFF_UPDATED',
        id: staff.id,
        tenDangNhap: staff.tenDangNhap,
        trangThaiHoatDong: newStatus
      });
      bc.close();
    } catch (e) {}

    alert(`Đã ${actionText} thành công tài khoản nhân viên "${staff.hoTen}"!`);
  } catch (error) {
    console.error('Lỗi chuyển đổi trạng thái nhân viên:', error);
    alert('Không thể cập nhật trạng thái nhân viên.');
  }
}

// Delete Staff
async function deleteStaff(staff) {
  if (!confirm(`⚠️ Bạn có chắc chắn muốn XÓA nhân viên "${staff.hoTen}" (@${staff.tenDangNhap}) khỏi hệ thống không?`)) {
    return;
  }

  try {
    await staffService.deleteStaff(staff.id);

    // Broadcast real-time deletion
    try {
      const bc = new BroadcastChannel('admin_data_channel');
      bc.postMessage({
        type: 'STAFF_UPDATED',
        id: staff.id,
        tenDangNhap: staff.tenDangNhap,
        trangThaiHoatDong: false
      });
      bc.close();
    } catch (e) {}

    alert(`🎉 Đã xóa nhân viên "${staff.hoTen}" thành công!`);
    fetchStaffs();
  } catch (error) {
    console.error('Lỗi xóa nhân viên:', error);
    alert(error.response?.data?.message || 'Không thể xóa nhân viên này!');
  }
}

// Create / Edit Modal
function openCreateModal() {
  isEdit.value = false;
  form.value = {
    id: null,
    hoTen: '',
    tenDangNhap: '',
    email: '',
    soDienThoai: '',
    matKhau: '123456',
    anhDaiDien: '',
    vaiTro: 'STAFF',
    gioiTinh: 'Nam',
    ngaySinh: '',
    province: 'Vĩnh Phúc',
    district: 'Thành phố Vĩnh Yên',
    ward: 'Phường Tích Sơn',
    street: 'TĐP Vĩnh Thịnh 1',
    trangThaiHoatDong: true
  };
  showModal.value = true;
}

function openEditModal(s) {
  isEdit.value = true;
  form.value = {
    id: s.id,
    hoTen: s.hoTen,
    tenDangNhap: s.tenDangNhap,
    email: s.email,
    soDienThoai: s.soDienThoai,
    matKhau: '',
    anhDaiDien: s.anhDaiDien,
    vaiTro: s.vaiTro === 'Admin' ? 'ADMIN' : 'STAFF',
    gioiTinh: s.gioiTinh || 'Nam',
    ngaySinh: '',
    province: 'Vĩnh Phúc',
    district: 'Thành phố Vĩnh Yên',
    ward: 'Phường Tích Sơn',
    street: 'TĐP Vĩnh Thịnh 1',
    trangThaiHoatDong: s.trangThaiHoatDong
  };
  showModal.value = true;
}

function closeModal() {
  showModal.value = false;
}

async function submitForm() {
  try {
    const payload = {
      hoTen: (form.value.hoTen || '').trim(),
      tenDangNhap: (form.value.tenDangNhap || '').trim(),
      email: (form.value.email || '').trim(),
      soDienThoai: (form.value.soDienThoai || '').trim(),
      matKhau: form.value.matKhau ? form.value.matKhau.trim() : undefined,
      anhDaiDien: form.value.anhDaiDien ? form.value.anhDaiDien.trim() : null,
      vaiTro: form.value.vaiTro || 'STAFF',
      trangThaiHoatDong: Boolean(form.value.trangThaiHoatDong)
    };

    if (isEdit.value) {
      await staffService.updateStaff(form.value.id, payload);
      alert('🎉 Cập nhật thông tin nhân viên thành công!');
    } else {
      if (!payload.matKhau) {
        payload.matKhau = '123456';
      }
      await staffService.createStaff(payload);
      alert('🎉 Tạo nhân viên mới thành công!');
    }

    // Broadcast real-time change
    try {
      const bc = new BroadcastChannel('admin_data_channel');
      bc.postMessage({
        type: 'STAFF_UPDATED',
        id: form.value.id,
        tenDangNhap: payload.tenDangNhap,
        trangThaiHoatDong: payload.trangThaiHoatDong
      });
      bc.close();
    } catch (e) {}

    closeModal();
    fetchStaffs();
  } catch (error) {
    console.error('Lỗi khi lưu nhân viên:', error);
    alert(error.response?.data?.message || 'Không thể lưu thông tin nhân viên.');
  }
}

// Excel Export
async function exportExcel() {
  try {
    const params = buildQueryParams();
    params.page = 0;
    params.size = 2000;

    const response = await staffService.getStaffs(params);
    const resData = response.data || response.value || response;
    const exportList = resData.content || staffs.value;

    if (!exportList || exportList.length === 0) {
      alert('Không có dữ liệu nhân viên nào để xuất Excel!');
      return;
    }

    const excelData = exportList.map((s, idx) => ({
      "STT": idx + 1,
      "Mã NV": s.maNV || getStaffCode(s),
      "Họ Và Tên": s.hoTen,
      "Tên Đăng Nhập": s.tenDangNhap,
      "Email": s.email,
      "Giới Tính": s.gioiTinh || 'Nam',
      "Số Điện Thoại": s.soDienThoai || 'Chưa cập nhật',
      "Địa Chỉ": s.diaChi || 'TĐP Vĩnh Thịnh 1, Tích Sơn, Vĩnh Yên, Vĩnh Phúc',
      "Vai Trò": s.vaiTro || 'Nhân viên',
      "Trạng Thái": s.trangThaiHoatDong ? 'Hoạt động' : 'Ngừng hoạt động'
    }));

    const worksheet = XLSX.utils.json_to_sheet(excelData);
    const workbook = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(workbook, worksheet, "Nhân Viên");
    XLSX.writeFile(workbook, `Danh_Sach_Nhan_Vien_GOFIT_${new Date().toISOString().slice(0,10)}.xlsx`);
  } catch (error) {
    console.error('Lỗi khi xuất file Excel:', error);
    alert('Không thể xuất file Excel. Vui lòng thử lại sau.');
  }
}
</script>

<style scoped>
.admin-staffs-page {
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
}

.filter-item.flex-1 {
  flex: 1;
  min-width: 250px;
}

.filter-item.min-w-160 {
  min-width: 160px;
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
}

.search-icon-svg {
  position: absolute;
  left: 0.8rem;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  align-items: center;
  pointer-events: none;
  z-index: 2;
}

.search-input-wrapper .input-with-icon,
.search-input-wrapper input.form-control,
.input-with-icon {
  padding-left: 2.6rem !important;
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

.btn-solid-red {
  background-color: #ef4444;
  color: #ffffff;
  border: none;
  font-weight: 600;
}

.btn-solid-red:hover {
  background-color: #dc2626;
}

/* Staffs Table */
.table-wrapper {
  overflow-x: auto;
}

.staffs-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}

.staffs-table th {
  padding: 0.85rem 0.9rem;
  font-size: 0.825rem;
  font-weight: 600;
  color: #64748b;
  border-bottom: 2px solid #f1f5f9;
  white-space: nowrap;
}

.staffs-table td {
  padding: 0.9rem;
  font-size: 0.875rem;
  color: #334155;
  border-bottom: 1px solid #f8fafc;
  vertical-align: middle;
}

.staff-row:hover td {
  background-color: #f8fafc;
}

.col-stt-val {
  font-weight: 500;
  color: #94a3b8;
}

.avatar-cell {
  width: 38px;
  height: 38px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-img {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid #e2e8f0;
}

.avatar-placeholder {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background-color: #e2e8f0;
  color: #475569;
  font-weight: bold;
  font-size: 0.85rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.staff-code-badge {
  display: inline-block;
  padding: 0.2rem 0.5rem;
  font-size: 0.8rem;
  border-radius: 6px;
  background-color: #f1f5f9;
  color: #1e293b;
}

.staff-name-block {
  display: flex;
  flex-direction: column;
}

.col-address-val {
  max-width: 250px;
  white-space: normal;
  line-height: 1.35;
  color: #475569;
}

/* Role Badges */
.role-badge {
  display: inline-block;
  padding: 0.25rem 0.65rem;
  font-size: 0.8rem;
  font-weight: 600;
  border-radius: 6px;
}

.role-admin {
  background-color: #f3e8ff;
  color: #7e22ce;
}

.role-staff {
  background-color: #f1f5f9;
  color: #475569;
}

/* Status Pills */
.status-pill {
  display: inline-block;
  padding: 0.3rem 0.75rem;
  font-size: 0.8rem;
  font-weight: 600;
  border-radius: 20px;
  white-space: nowrap;
}

.st-active {
  background-color: #dcfce7;
  color: #15803d;
}

.st-inactive {
  background-color: #fee2e2;
  color: #b91c1c;
}

/* Action Circle Buttons */
.actions-group-inline {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.4rem;
}

.btn-action-circle {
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
}

.btn-action-circle:hover {
  background-color: #f1f5f9;
  border-color: #cbd5e1;
}

.btn-power-active {
  color: #ef4444;
}

.btn-power-active:hover {
  background-color: #fef2f2;
  border-color: #fca5a5;
}

.btn-power-inactive {
  color: #22c55e;
}

.btn-power-inactive:hover {
  background-color: #f0fdf4;
  border-color: #86efac;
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
  font-size: 0.875rem;
  font-weight: 500;
  color: #475569;
  padding: 0 0.4rem;
}

.refresh-btn {
  margin-left: 0.25rem;
}

/* Floating FAB Container */
.floating-fab-container {
  position: fixed;
  bottom: 2rem;
  right: 2rem;
  z-index: 99;
}

.fab-btn {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background-color: #ef4444;
  color: #ffffff;
  border: none;
  box-shadow: 0 4px 14px rgba(239, 68, 68, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: transform 0.2s ease, background-color 0.2s ease;
}

.fab-btn:hover {
  transform: scale(1.08);
  background-color: #dc2626;
}

/* Empty State & Spinner */
.empty-state {
  text-align: center;
  padding: 3rem 1rem;
}

.empty-icon-svg {
  display: block;
  margin-bottom: 0.5rem;
}

.loading-state {
  text-align: center;
  padding: 3rem 1rem;
  color: #64748b;
}

.spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #ef4444;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 0.75rem auto;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* Modals */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(15, 23, 42, 0.5);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
  padding: 1rem;
}

.modal-card {
  background: #ffffff;
  border-radius: 16px;
  width: 100%;
  max-width: 540px;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.modal-card.modal-large {
  max-width: 860px;
}

.modal-header {
  padding: 1.25rem 1.5rem;
  border-bottom: 1px solid #f1f5f9;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  font-size: 1.1rem;
  font-weight: 700;
  margin: 0;
  color: #0f172a;
}

.close-modal-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  color: #94a3b8;
  cursor: pointer;
}

.staff-modal-form {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

.modal-body {
  padding: 1.5rem;
  overflow-y: auto;
  flex: 1;
  min-height: 0;
}

.toggle-checkbox-row {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.modal-footer {
  padding: 1rem 1.5rem;
  border-top: 1px solid #f1f5f9;
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  flex-shrink: 0;
  background-color: #ffffff;
}

.btn-modal-cancel {
  padding: 0.5rem 1rem;
  border-radius: 8px;
  border: 1px solid #cbd5e1;
  background: #ffffff;
  cursor: pointer;
}

.btn-modal-submit {
  padding: 0.5rem 1.25rem;
  border-radius: 8px;
  border: none;
  background: #ef4444;
  color: #ffffff;
  font-weight: 600;
  cursor: pointer;
}

.btn-delete:hover {
  background-color: #fee2e2 !important;
  border-color: #fca5a5 !important;
}
</style>
