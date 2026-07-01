<template>
  <AdminLayout>
    <div class="admin-vouchers-page">
      <!-- Page Header -->
      <div class="page-header">
        <div>
          <h1 class="page-title">Quản lý Mã Giảm Giá</h1>
          <p class="page-subtitle">Tạo và quản lý các voucher/coupon áp dụng trực tiếp khi thanh toán đơn hàng.</p>
        </div>
        <button @click="openCreateModal" class="btn-primary-admin">+ Thêm voucher mới</button>
      </div>

      <!-- Stats Grid -->
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-info">
            <span class="stat-label">Tổng voucher</span>
            <span class="stat-value">{{ stats.total }}</span>
          </div>
          <div class="stat-icon-wrapper blue">🎟️</div>
        </div>
        <div class="stat-card">
          <div class="stat-info">
            <span class="stat-label">Đang kích hoạt</span>
            <span class="stat-value text-success">{{ stats.active }}</span>
          </div>
          <div class="stat-icon-wrapper green">✅</div>
        </div>
        <div class="stat-card">
          <div class="stat-info">
            <span class="stat-label">Đã hết hạn</span>
            <span class="stat-value text-danger-custom">{{ stats.expired }}</span>
          </div>
          <div class="stat-icon-wrapper red">⏰</div>
        </div>
        <div class="stat-card">
          <div class="stat-info">
            <span class="stat-label">Tổng lượt còn lại</span>
            <span class="stat-value text-warning">{{ stats.totalQuantity }}</span>
          </div>
          <div class="stat-icon-wrapper yellow">📦</div>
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
            placeholder="Tìm theo mã hoặc tên voucher..." 
            class="filter-input-search"
          />
          <button v-if="filters.keyword" @click="clearSearch" class="btn-clear-search-inline" title="Xóa tìm kiếm">&times;</button>
        </div>
        
        <div class="filter-actions">
          <div class="filter-group">
            <label class="filter-label">Trạng thái:</label>
            <select v-model="filters.status" @change="fetchVouchers" class="filter-select">
              <option value="all">Tất cả</option>
              <option value="active">Đang hoạt động</option>
              <option value="upcoming">Sắp diễn ra</option>
              <option value="expired">Hết hạn</option>
              <option value="inactive">Đã tạm khóa</option>
            </select>
          </div>
          <div class="filter-group">
            <label class="filter-label">Loại:</label>
            <select v-model="filters.type" @change="fetchVouchers" class="filter-select">
              <option value="all">Tất cả</option>
              <option value="cash">Giảm tiền mặt</option>
              <option value="percent">Giảm phần trăm</option>
            </select>
          </div>
        </div>
      </div>

      <!-- Listing Panel -->
      <div class="vouchers-panel">
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải danh sách mã giảm giá...</p>
        </div>
        
        <div v-else class="table-wrapper">
          <table class="vouchers-table">
            <thead>
              <tr>
                <th class="col-id">ID</th>
                <th>MÃ VOUCHER</th>
                <th>TÊN VOUCHER</th>
                <th class="col-type">LOẠI</th>
                <th class="col-value">GIÁ TRỊ GIẢM</th>
                <th class="col-qty">SỐ LƯỢNG</th>
                <th>THỜI GIAN HIỆU LỰC</th>
                <th class="col-status">TRẠNG THÁI</th>
                <th class="col-links">LIÊN KẾT LUỒNG</th>
                <th class="col-actions">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="v in filteredVouchers" :key="v.id">
                <td>#{{ v.id }}</td>
                <td>
                  <span class="voucher-code-badge clickable-code" @click="openDetailsModal(v)">{{ v.maVoucher }}</span>
                </td>
                <td>
                  <div class="voucher-name-cell clickable-name" @click="openDetailsModal(v)">
                    <div class="voucher-name font-bold text-dark">{{ v.tenVoucher }}</div>
                    <div class="voucher-conditions text-muted text-xs">
                      <span v-if="v.donToiThieu > 0">Đơn tối thiểu: {{ formatCurrency(v.donToiThieu) }}</span>
                      <span v-if="v.giaTriGiamToiDa"> · Giảm tối đa: {{ formatCurrency(v.giaTriGiamToiDa) }}</span>
                    </div>
                  </div>
                </td>
                <td>
                  <span :class="['type-badge', v.loaiVoucher === 1 ? 'cash' : 'percent']">
                    {{ v.loaiVoucher === 1 ? '💵 Tiền mặt' : '📊 Phần trăm' }}
                  </span>
                </td>
                <td>
                  <span class="discount-value">
                    {{ v.loaiVoucher === 1 ? formatCurrency(v.giaTriGiam) : v.giaTriGiam + '%' }}
                  </span>
                </td>
                <td>
                  <div class="qty-cell">
                    <span :class="['qty-badge', v.soLuong <= 5 ? 'low' : '']">{{ v.soLuong }}</span>
                    <span class="text-muted text-xs">lượt còn</span>
                  </div>
                </td>
                <td>
                  <div class="time-range">
                    <div class="time-item"><span class="time-lbl">Từ:</span> {{ formatDateTime(v.ngayBatDau) }}</div>
                    <div class="time-item"><span class="time-lbl">Đến:</span> {{ formatDateTime(v.ngayKetThuc) }}</div>
                  </div>
                </td>
                <td>
                  <div class="status-cell">
                    <label class="switch">
                      <input 
                        type="checkbox" 
                        :checked="v.trangThai === 1" 
                        @change="toggleVoucherStatus(v)"
                      />
                      <span class="slider round"></span>
                    </label>
                    <span :class="['status-badge-inline', getStatusClass(v)]">
                      {{ getStatusText(v) }}
                    </span>
                  </div>
                </td>
                <td class="col-links-cell">
                  <div class="links-row">
                    <button 
                      v-if="isVoucherUsable(v)" 
                      @click="useVoucherInPos(v.maVoucher)" 
                      class="btn-link-action pos-link"
                      title="Áp dụng mã giảm giá này tại quầy POS"
                    >
                      🛒 POS
                    </button>
                    <button 
                      @click="viewVoucherHistory(v.maVoucher)" 
                      class="btn-link-action history-link"
                      title="Xem các hóa đơn đã sử dụng mã này"
                    >
                      📄 Hóa đơn dùng
                    </button>
                  </div>
                </td>
                <td class="col-actions-cell">
                  <button @click="openEditModal(v)" class="btn-action edit">Sửa</button>
                  <button @click="deleteVoucher(v.id)" class="btn-action delete">Xóa</button>
                </td>
              </tr>
              <tr v-if="filteredVouchers.length === 0">
                <td colspan="9" class="empty-row">Không tìm thấy mã giảm giá nào khớp với điều kiện.</td>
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
            <h3>{{ isEdit ? 'Cập nhật mã giảm giá' : 'Thêm mã giảm giá mới' }}</h3>
            <button class="close-modal-btn" @click="closeModal">&times;</button>
          </div>
          
          <form @submit.prevent="submitForm">
            <div class="modal-body">
              <div class="modal-error" v-if="modalError">⚠️ {{ modalError }}</div>

              <div class="form-grid-modal">
                <div class="form-group">
                  <label class="form-label required">Mã voucher (Code)</label>
                  <input 
                    type="text" 
                    v-model="form.maVoucher" 
                    class="form-input" 
                    placeholder="VD: GIAM50K, HE2026" 
                    required 
                    :disabled="isEdit"
                    style="text-transform: uppercase;"
                  />
                  <span class="form-hint" v-if="!isEdit">Mã sẽ được tự động chuyển thành chữ in hoa</span>
                </div>

                <div class="form-group">
                  <label class="form-label required">Tên mô tả voucher</label>
                  <input 
                    type="text" 
                    v-model="form.tenVoucher" 
                    class="form-input" 
                    placeholder="VD: Giảm 50K đơn từ 350K" 
                    required 
                  />
                </div>
              </div>

              <div class="form-grid-modal">
                <div class="form-group">
                  <label class="form-label required">Loại giảm giá</label>
                  <select v-model="form.loaiVoucher" class="form-input" required>
                    <option :value="1">Giảm tiền mặt (VNĐ)</option>
                    <option :value="0">Giảm phần trăm (%)</option>
                  </select>
                </div>

                <div class="form-group">
                  <label class="form-label required">{{ form.loaiVoucher === 1 ? 'Số tiền giảm (VNĐ)' : 'Phần trăm giảm (%)' }}</label>
                  <input 
                    type="number" 
                    v-model.number="form.giaTriGiam" 
                    class="form-input" 
                    :placeholder="form.loaiVoucher === 1 ? 'VD: 50000' : 'VD: 10'" 
                    :min="form.loaiVoucher === 1 ? 1000 : 1"
                    :max="form.loaiVoucher === 1 ? 10000000 : 100"
                    required 
                  />
                </div>
              </div>

              <div class="form-grid-modal">
                <div class="form-group">
                  <label class="form-label">Giảm tối đa (VNĐ)</label>
                  <input 
                    type="number" 
                    v-model.number="form.giaTriGiamToiDa" 
                    class="form-input" 
                    placeholder="Để trống nếu không giới hạn"
                    :disabled="form.loaiVoucher === 1"
                  />
                  <span class="form-hint">Chỉ áp dụng cho loại giảm theo %</span>
                </div>

                <div class="form-group">
                  <label class="form-label">Đơn tối thiểu (VNĐ)</label>
                  <input 
                    type="number" 
                    v-model.number="form.donToiThieu" 
                    class="form-input" 
                    placeholder="VD: 350000"
                  />
                  <span class="form-hint">Giá trị đơn hàng tối thiểu để áp dụng</span>
                </div>
              </div>

              <div class="form-grid-modal">
                <div class="form-group">
                  <label class="form-label required">Số lượng (lượt dùng)</label>
                  <input 
                    type="number" 
                    v-model.number="form.soLuong" 
                    class="form-input" 
                    placeholder="VD: 100" 
                    min="1"
                    required 
                  />
                </div>

                <div class="form-group checkbox-group-modal">
                  <label class="checkbox-container">
                    <input type="checkbox" v-model="form.trangThaiActive" />
                    <span class="checkmark"></span>
                    Kích hoạt voucher ngay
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

              <!-- Preview Card -->
              <div class="voucher-preview" v-if="form.maVoucher && form.giaTriGiam">
                <div class="preview-title">👁️ Xem trước voucher</div>
                <div class="preview-card">
                  <div class="preview-left">
                    <div class="preview-discount">
                      {{ form.loaiVoucher === 1 ? formatCurrency(form.giaTriGiam) : form.giaTriGiam + '%' }}
                    </div>
                    <div class="preview-type">{{ form.loaiVoucher === 1 ? 'GIẢM TIỀN' : 'GIẢM %' }}</div>
                  </div>
                  <div class="preview-right">
                    <div class="preview-code">{{ (form.maVoucher || '').toUpperCase() }}</div>
                    <div class="preview-name">{{ form.tenVoucher || 'Tên voucher' }}</div>
                    <div class="preview-conditions">
                      <span v-if="form.donToiThieu">Đơn tối thiểu: {{ formatCurrency(form.donToiThieu) }}</span>
                      <span v-if="form.giaTriGiamToiDa && form.loaiVoucher === 0"> · Giảm tối đa: {{ formatCurrency(form.giaTriGiamToiDa) }}</span>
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

      <!-- Voucher Details Modal -->
      <div class="modal-overlay" v-if="showDetailsModal" @click.self="closeDetailsModal">
        <div class="modal-card details-modal-card">
          <div class="modal-header">
            <h3>🎟️ Chi tiết mã giảm giá</h3>
            <button class="close-modal-btn" @click="closeDetailsModal">&times;</button>
          </div>
          
          <div class="modal-body" v-if="selectedVoucher">
            <!-- Voucher Ticket Preview -->
            <div class="voucher-ticket-wrapper">
              <div class="ticket-header">
                <span class="ticket-badge" :class="getStatusClass(selectedVoucher)">
                  {{ getStatusText(selectedVoucher) }}
                </span>
                <span class="ticket-type">
                  {{ selectedVoucher.loaiVoucher === 1 ? 'GIẢM TIỀN MẶT' : 'GIẢM PHẦN TRĂM' }}
                </span>
              </div>
              <div class="ticket-body">
                <div class="ticket-code">{{ selectedVoucher.maVoucher }}</div>
                <div class="ticket-name">{{ selectedVoucher.tenVoucher }}</div>
                <div class="ticket-value">
                  {{ selectedVoucher.loaiVoucher === 1 ? formatCurrency(selectedVoucher.giaTriGiam) : selectedVoucher.giaTriGiam + '%' }}
                </div>
              </div>
              <div class="ticket-dashed-line"></div>
              <div class="ticket-footer">
                <div class="ticket-info-grid">
                  <div class="info-item">
                    <span class="info-lbl">Đơn tối thiểu:</span>
                    <span class="info-val">{{ formatCurrency(selectedVoucher.donToiThieu) }}</span>
                  </div>
                  <div class="info-item" v-if="selectedVoucher.loaiVoucher === 0">
                    <span class="info-lbl">Giảm tối đa:</span>
                    <span class="info-val">{{ selectedVoucher.giaTriGiamToiDa ? formatCurrency(selectedVoucher.giaTriGiamToiDa) : 'Không giới hạn' }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-lbl">Còn lại:</span>
                    <span class="info-val font-bold" :class="{ 'text-danger': selectedVoucher.soLuong <= 5 }">
                      {{ selectedVoucher.soLuong }} lượt
                    </span>
                  </div>
                </div>
              </div>
            </div>

            <!-- Detail Information List -->
            <div class="details-section">
              <h4 class="section-title">📅 Thời gian áp dụng</h4>
              <div class="details-grid-two">
                <div class="detail-cell">
                  <span class="detail-label">Ngày bắt đầu:</span>
                  <span class="detail-value font-bold">{{ formatDateTime(selectedVoucher.ngayBatDau) }}</span>
                </div>
                <div class="detail-cell">
                  <span class="detail-label">Ngày kết thúc:</span>
                  <span class="detail-value font-bold">{{ formatDateTime(selectedVoucher.ngayKetThuc) }}</span>
                </div>
              </div>
            </div>

            <!-- Quick Action Links -->
            <div class="details-section">
              <h4 class="section-title">🔗 Thao tác nhanh</h4>
              <div class="details-actions-grid">
                <button 
                  v-if="isVoucherUsable(selectedVoucher)"
                  @click="useVoucherInPos(selectedVoucher.maVoucher); closeDetailsModal();" 
                  class="detail-action-btn pos-btn"
                >
                  🛒 Sử dụng tại POS (Bán hàng)
                </button>
                <button 
                  @click="viewVoucherHistory(selectedVoucher.maVoucher); closeDetailsModal();" 
                  class="detail-action-btn history-btn"
                >
                  📄 Xem các hóa đơn đã sử dụng
                </button>
              </div>
            </div>
          </div>
          
          <div class="modal-footer">
            <button type="button" @click="closeDetailsModal" class="btn-modal-cancel">Đóng</button>
            <button type="button" @click="openEditModal(selectedVoucher); closeDetailsModal();" class="btn-modal-submit">Chỉnh sửa</button>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, computed, watch, onUnmounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import * as voucherService from '../services/voucherService';

const router = useRouter();
const route = useRoute();

// Setup BroadcastChannel for vouchers
const voucherBcChannel = new BroadcastChannel('voucher_channel');

function broadcastVoucherChange() {
  voucherBcChannel.postMessage({ type: 'VOUCHER_CHANGED', timestamp: Date.now() });
}

onUnmounted(() => {
  if (voucherBcChannel) {
    voucherBcChannel.close();
  }
});

// State variables
const vouchers = ref([]);
const totalPages = ref(0);
const pageIndex = ref(0);
const pageSize = ref(10);
const loading = ref(true);
const saving = ref(false);

const stats = ref({
  total: 0,
  active: 0,
  expired: 0,
  totalQuantity: 0
});

const filters = ref({
  keyword: '',
  status: 'all',
  type: 'all'
});

// Modal state
const showModal = ref(false);
const isEdit = ref(false);
const selectedVoucherId = ref(null);
const modalError = ref('');
const form = ref({
  maVoucher: '',
  tenVoucher: '',
  loaiVoucher: 1,
  giaTriGiam: null,
  giaTriGiamToiDa: null,
  donToiThieu: null,
  soLuong: null,
  ngayBatDau: '',
  ngayKetThuc: '',
  trangThaiActive: true
});

let searchTimeout = null;

// Details modal state
const showDetailsModal = ref(false);
const selectedVoucher = ref(null);

function openDetailsModal(voucher) {
  selectedVoucher.value = voucher;
  showDetailsModal.value = true;
}

function closeDetailsModal() {
  showDetailsModal.value = false;
  selectedVoucher.value = null;
}

function clearSearch() {
  filters.value.keyword = '';
  pageIndex.value = 0;
  fetchVouchers();
}

function isVoucherUsable(v) {
  if (!v) return false;
  if (v.trangThai !== 1) return false;
  const now = new Date();
  if (now < new Date(v.ngayBatDau)) return false;
  if (now > new Date(v.ngayKetThuc)) return false;
  if (v.soLuong <= 0) return false;
  return true;
}

function useVoucherInPos(code) {
  router.push('/admin/pos?voucherCode=' + code);
}

function viewVoucherHistory(code) {
  router.push('/admin/invoices?keyword=' + code);
}

onMounted(() => {
  if (route.query.keyword) {
    filters.value.keyword = route.query.keyword;
  }
  fetchVouchers();
});

watch(() => route.query.keyword, (newKeyword) => {
  if (newKeyword !== undefined) {
    filters.value.keyword = newKeyword || '';
    pageIndex.value = 0;
    fetchVouchers();
  }
});

// Fetch Vouchers List from API
async function fetchVouchers() {
  loading.value = true;
  try {
    const params = {
      page: pageIndex.value,
      size: pageSize.value
    };
    if (filters.value.keyword) params.keyword = filters.value.keyword;
    
    // Map status filter to backend Integer parameter
    if (filters.value.status === 'active' || filters.value.status === 'upcoming') {
      params.status = 1;
    } else if (filters.value.status === 'inactive') {
      params.status = 0;
    }

    const response = await voucherService.getVouchers(params);
    const data = response.value || response.data;
    vouchers.value = data ? data.content : [];
    totalPages.value = data ? data.totalPages : 0;
    
    await computeStatistics();
  } catch (error) {
    console.error('Lỗi khi nạp danh sách mã giảm giá:', error);
  } finally {
    loading.value = false;
  }
}

// Compute helper stats
async function computeStatistics() {
  try {
    const response = await voucherService.getVouchers({ page: 0, size: 1000 });
    const data = response.value || response.data;
    const list = data ? data.content : [];
    const now = new Date();
    
    stats.value.total = list.length;
    stats.value.active = list.filter(v => {
      const start = new Date(v.ngayBatDau);
      const end = new Date(v.ngayKetThuc);
      return v.trangThai === 1 && now >= start && now <= end;
    }).length;
    stats.value.expired = list.filter(v => {
      const end = new Date(v.ngayKetThuc);
      return now > end;
    }).length;
    stats.value.totalQuantity = list.reduce((sum, v) => sum + (v.soLuong || 0), 0);
  } catch (error) {
    console.error('Lỗi tính toán thống kê voucher:', error);
  }
}

// Filter vouchers list on frontend
const filteredVouchers = computed(() => {
  const now = new Date();
  let list = vouchers.value;

  // Status filter
  if (filters.value.status === 'active') {
    list = list.filter(v => v.trangThai === 1 && now >= new Date(v.ngayBatDau) && now <= new Date(v.ngayKetThuc));
  } else if (filters.value.status === 'upcoming') {
    list = list.filter(v => v.trangThai === 1 && new Date(v.ngayBatDau) > now);
  } else if (filters.value.status === 'expired') {
    list = list.filter(v => new Date(v.ngayKetThuc) < now);
  } else if (filters.value.status === 'inactive') {
    list = list.filter(v => v.trangThai !== 1);
  }

  // Type filter
  if (filters.value.type === 'cash') {
    list = list.filter(v => v.loaiVoucher === 1);
  } else if (filters.value.type === 'percent') {
    list = list.filter(v => v.loaiVoucher === 0);
  }

  return list;
});

// Handle debounced search input
function handleSearch() {
  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    pageIndex.value = 0;
    fetchVouchers();
  }, 400);
}

function goToPage(pIdx) {
  pageIndex.value = pIdx;
  fetchVouchers();
}

// Toggle voucher status quickly via slider
async function toggleVoucherStatus(voucher) {
  try {
    const newStatus = voucher.trangThai === 1 ? 0 : 1;
    
    await voucherService.updateVoucher(voucher.id, {
      ...voucher,
      trangThai: newStatus
    });
    
    voucher.trangThai = newStatus;
    await computeStatistics();
    broadcastVoucherChange();
  } catch (error) {
    console.error('Lỗi chuyển đổi trạng thái voucher:', error);
    alert('Không thể cập nhật trạng thái voucher.');
  }
}

// Modal handling
function openCreateModal() {
  isEdit.value = false;
  selectedVoucherId.value = null;
  modalError.value = '';
  
  const now = new Date();
  const future = new Date(now.getTime() + 30 * 24 * 60 * 60 * 1000);
  
  form.value = {
    maVoucher: '',
    tenVoucher: '',
    loaiVoucher: 1,
    giaTriGiam: null,
    giaTriGiamToiDa: null,
    donToiThieu: null,
    soLuong: null,
    ngayBatDau: formatForDateTimeInput(now),
    ngayKetThuc: formatForDateTimeInput(future),
    trangThaiActive: true
  };
  
  showModal.value = true;
}

function openEditModal(voucher) {
  isEdit.value = true;
  selectedVoucherId.value = voucher.id;
  modalError.value = '';
  
  form.value = {
    maVoucher: voucher.maVoucher,
    tenVoucher: voucher.tenVoucher,
    loaiVoucher: voucher.loaiVoucher,
    giaTriGiam: voucher.giaTriGiam,
    giaTriGiamToiDa: voucher.giaTriGiamToiDa,
    donToiThieu: voucher.donToiThieu,
    soLuong: voucher.soLuong,
    ngayBatDau: formatForDateTimeInput(new Date(voucher.ngayBatDau)),
    ngayKetThuc: formatForDateTimeInput(new Date(voucher.ngayKetThuc)),
    trangThaiActive: voucher.trangThai === 1
  };
  
  showModal.value = true;
}

function closeModal() {
  showModal.value = false;
  modalError.value = '';
}

// Submit Create/Edit
async function submitForm() {
  modalError.value = '';
  
  // Validations
  if (!form.value.maVoucher || form.value.maVoucher.trim().length < 3) {
    modalError.value = 'Mã voucher phải có ít nhất 3 ký tự';
    return;
  }

  if (!form.value.tenVoucher || form.value.tenVoucher.trim().length === 0) {
    modalError.value = 'Vui lòng nhập tên mô tả voucher';
    return;
  }
  
  if (!form.value.giaTriGiam || form.value.giaTriGiam <= 0) {
    modalError.value = 'Giá trị giảm phải lớn hơn 0';
    return;
  }

  if (form.value.loaiVoucher === 0 && form.value.giaTriGiam > 100) {
    modalError.value = 'Phần trăm giảm giá không thể vượt quá 100%';
    return;
  }

  if (!form.value.soLuong || form.value.soLuong <= 0) {
    modalError.value = 'Số lượng phải lớn hơn 0';
    return;
  }
  
  const start = new Date(form.value.ngayBatDau);
  const end = new Date(form.value.ngayKetThuc);
  if (end <= start) {
    modalError.value = 'Thời gian kết thúc phải diễn ra sau thời gian bắt đầu';
    return;
  }
  
  saving.value = true;
  
  const requestPayload = {
    maVoucher: form.value.maVoucher.trim().toUpperCase(),
    tenVoucher: form.value.tenVoucher,
    loaiVoucher: form.value.loaiVoucher,
    giaTriGiam: form.value.giaTriGiam,
    giaTriGiamToiDa: form.value.loaiVoucher === 0 ? form.value.giaTriGiamToiDa : null,
    donToiThieu: form.value.donToiThieu || 0,
    soLuong: form.value.soLuong,
    ngayBatDau: formatToIsoString(form.value.ngayBatDau),
    ngayKetThuc: formatToIsoString(form.value.ngayKetThuc),
    trangThai: form.value.trangThaiActive ? 1 : 0
  };
  
  try {
    if (isEdit.value) {
      await voucherService.updateVoucher(selectedVoucherId.value, requestPayload);
    } else {
      await voucherService.createVoucher(requestPayload);
    }
    
    closeModal();
    fetchVouchers();
    broadcastVoucherChange();
  } catch (error) {
    console.error('Lỗi khi lưu voucher:', error);
    if (error.response && error.response.data && error.response.data.message) {
      modalError.value = error.response.data.message;
    } else {
      modalError.value = 'Lỗi kết nối hoặc dữ liệu voucher không hợp lệ. Vui lòng kiểm tra lại.';
    }
  } finally {
    saving.value = false;
  }
}

// Delete Voucher
async function deleteVoucher(id) {
  if (confirm('Bạn có chắc chắn muốn xóa mã giảm giá này? Hành động này không thể hoàn tác.')) {
    try {
      await voucherService.deleteVoucher(id);
      fetchVouchers();
      alert('Đã xóa mã giảm giá thành công.');
      broadcastVoucherChange();
    } catch (error) {
      console.error('Lỗi khi xóa voucher:', error);
      alert('Không thể xóa mã giảm giá này.');
    }
  }
}

// Dynamic display state logic
function getStatusText(v) {
  if (v.trangThai !== 1) return 'Đã tạm khóa';
  const now = new Date();
  if (now < new Date(v.ngayBatDau)) return 'Sắp diễn ra';
  if (now > new Date(v.ngayKetThuc)) return 'Đã hết hạn';
  if (v.soLuong <= 0) return 'Hết lượt';
  return 'Đang hoạt động';
}

function getStatusClass(v) {
  if (v.trangThai !== 1) return 'locked';
  const now = new Date();
  if (now < new Date(v.ngayBatDau)) return 'upcoming';
  if (now > new Date(v.ngayKetThuc)) return 'expired';
  if (v.soLuong <= 0) return 'expired';
  return 'active';
}

// Helper formatting functions
function formatCurrency(val) {
  if (!val && val !== 0) return '0đ';
  return Number(val).toLocaleString('vi-VN') + 'đ';
}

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
  return dateTimeStr + ':00';
}
</script>

<style scoped>
.admin-vouchers-page {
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

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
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
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 16px -4px rgba(0,0,0,0.06);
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
  font-size: 1.65rem;
  font-weight: 800;
  color: #1e293b;
}

.text-success { color: #16a34a; }
.text-warning { color: #d97706; }
.text-danger-custom { color: #dc2626; }

.stat-icon-wrapper {
  font-size: 1.6rem;
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
}

.stat-icon-wrapper.blue { background-color: #dbeafe; }
.stat-icon-wrapper.green { background-color: #dcfce7; }
.stat-icon-wrapper.red { background-color: #fee2e2; }
.stat-icon-wrapper.yellow { background-color: #fef3c7; }

/* Filter Card */
.filter-card {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  align-items: center;
  background: #ffffff;
  border: 1px solid #e3e6f0;
  border-radius: 12px;
  padding: 1rem 1.25rem;
}

.search-box {
  display: flex;
  align-items: center;
  flex: 1;
  min-width: 240px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  padding: 0 0.75rem;
  transition: border-color 0.2s;
}

.search-box:focus-within {
  border-color: var(--accent-color);
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

.search-icon-inline {
  font-size: 0.95rem;
  margin-right: 0.5rem;
}

.filter-input-search {
  border: none;
  outline: none;
  width: 100%;
  padding: 0.55rem 0;
  font-size: 0.9rem;
  background: transparent;
}

.filter-actions {
  display: flex;
  gap: 1rem;
  align-items: center;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.filter-label {
  font-size: 0.8rem;
  font-weight: 600;
  color: #64748b;
  white-space: nowrap;
}

.filter-select {
  padding: 0.5rem 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 0.85rem;
  background: #fff;
  color: #334155;
  cursor: pointer;
  transition: border-color 0.2s;
}

.filter-select:focus {
  border-color: var(--accent-color);
  outline: none;
}

/* Table Panel */
.vouchers-panel {
  background: #ffffff;
  border: 1px solid #e3e6f0;
  border-radius: 12px;
  padding: 0;
  overflow: hidden;
}

.table-wrapper {
  overflow-x: auto;
}

.vouchers-table {
  width: 100%;
  border-collapse: collapse;
}

.vouchers-table thead th {
  background-color: #f8fafc;
  font-size: 0.72rem;
  font-weight: 700;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  padding: 0.9rem 1rem;
  text-align: left;
  white-space: nowrap;
  border-bottom: 2px solid #e2e8f0;
}

.vouchers-table tbody td {
  padding: 0.85rem 1rem;
  font-size: 0.88rem;
  color: #334155;
  border-bottom: 1px solid #f1f5f9;
  vertical-align: middle;
}

.vouchers-table tbody tr {
  transition: background-color 0.15s ease;
}

.vouchers-table tbody tr:hover {
  background-color: #f8fafc;
}

.col-id { width: 60px; }
.col-type { width: 120px; }
.col-value { width: 120px; }
.col-qty { width: 100px; }
.col-status { width: 170px; }
.col-actions { width: 140px; }

/* Voucher Code Badge */
.voucher-code-badge {
  display: inline-block;
  font-family: 'Courier New', monospace;
  font-weight: 700;
  font-size: 0.85rem;
  padding: 0.3rem 0.6rem;
  background: linear-gradient(135deg, #eef2ff, #e0e7ff);
  color: #4338ca;
  border-radius: 6px;
  border: 1px dashed #a5b4fc;
  letter-spacing: 0.5px;
}

/* Voucher Name Cell */
.voucher-name-cell {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.voucher-name {
  font-weight: 600;
  color: #1e293b;
}

.voucher-conditions {
  display: flex;
  gap: 0.25rem;
  flex-wrap: wrap;
}

/* Type Badge */
.type-badge {
  display: inline-block;
  font-size: 0.78rem;
  font-weight: 600;
  padding: 0.25rem 0.55rem;
  border-radius: 6px;
  white-space: nowrap;
}

.type-badge.cash {
  background-color: #fef3c7;
  color: #92400e;
}

.type-badge.percent {
  background-color: #dbeafe;
  color: #1e40af;
}

/* Discount value */
.discount-value {
  font-weight: 700;
  font-size: 0.95rem;
  color: #dc2626;
}

/* Quantity Cell */
.qty-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.15rem;
}

.qty-badge {
  display: inline-block;
  font-weight: 700;
  font-size: 1.1rem;
  color: #1e293b;
}

.qty-badge.low {
  color: #dc2626;
  animation: pulse-qty 2s infinite;
}

@keyframes pulse-qty {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* Time Range */
.time-range {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.time-item {
  font-size: 0.82rem;
  color: #475569;
}

.time-lbl {
  font-weight: 600;
  color: #64748b;
  font-size: 0.75rem;
}

/* Status Cell */
.status-cell {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

/* Toggle Switch */
.switch {
  position: relative;
  display: inline-block;
  width: 40px;
  height: 22px;
  flex-shrink: 0;
}

.switch input { opacity: 0; width: 0; height: 0; }

.slider {
  position: absolute;
  cursor: pointer;
  top: 0; left: 0; right: 0; bottom: 0;
  background-color: #cbd5e1;
  transition: 0.3s;
}

.slider.round {
  border-radius: 22px;
}

.slider.round::before {
  border-radius: 50%;
}

.slider::before {
  position: absolute;
  content: "";
  height: 16px;
  width: 16px;
  left: 3px;
  bottom: 3px;
  background-color: white;
  transition: 0.3s;
  border-radius: 50%;
}

input:checked + .slider {
  background-color: #16a34a;
}

input:checked + .slider::before {
  transform: translateX(18px);
}

/* Status Badge Inline */
.status-badge-inline {
  font-size: 0.75rem;
  font-weight: 700;
  padding: 0.2rem 0.5rem;
  border-radius: 6px;
  white-space: nowrap;
}

.status-badge-inline.active {
  background-color: #dcfce7;
  color: #15803d;
}

.status-badge-inline.upcoming {
  background-color: #dbeafe;
  color: #1e40af;
}

.status-badge-inline.expired {
  background-color: #fee2e2;
  color: #b91c1c;
}

.status-badge-inline.locked {
  background-color: #f1f5f9;
  color: #64748b;
}

/* Action Buttons */
.col-actions-cell {
  white-space: nowrap;
}

.btn-action {
  padding: 0.35rem 0.7rem;
  font-size: 0.78rem;
  font-weight: 600;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.15s ease;
  margin-right: 0.3rem;
}

.btn-action.edit {
  background: #dbeafe;
  color: #1d4ed8;
  border: 1px solid #93c5fd;
}

.btn-action.edit:hover {
  background: #bfdbfe;
}

.btn-action.delete {
  background: #fee2e2;
  color: #b91c1c;
  border: 1px solid #fca5a5;
}

.btn-action.delete:hover {
  background: #fecaca;
}

.empty-row {
  text-align: center;
  padding: 2.5rem 1rem !important;
  color: #94a3b8;
  font-style: italic;
}

/* Pagination */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem;
  border-top: 1px solid #f1f5f9;
}

.pagination-btn {
  padding: 0.45rem 0.85rem;
  font-size: 0.85rem;
  font-weight: 600;
  border-radius: 8px;
  background: #f1f5f9;
  color: #475569;
  transition: all 0.15s ease;
  cursor: pointer;
}

.pagination-btn:hover:not(:disabled) {
  background: var(--accent-color);
  color: white;
}

.pagination-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.pagination-info {
  font-size: 0.85rem;
  color: #64748b;
  font-weight: 600;
}

/* Loading State */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 3rem;
  gap: 1rem;
  color: #94a3b8;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #e2e8f0;
  border-top-color: var(--accent-color);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* ============ MODAL STYLES ============ */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.5);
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
  background: #ffffff;
  border-radius: 16px;
  width: 95%;
  max-width: 680px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 25px 50px -12px rgba(0,0,0,0.25);
  animation: slideUp 0.25s ease;
}

@keyframes slideUp {
  from { transform: translateY(20px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.25rem 1.5rem;
  border-bottom: 1px solid #e2e8f0;
}

.modal-header h3 {
  font-size: 1.2rem;
  font-weight: 700;
  color: #1e293b;
}

.close-modal-btn {
  font-size: 1.6rem;
  color: #94a3b8;
  cursor: pointer;
  line-height: 1;
  background: none;
  border: none;
  transition: color 0.15s;
}

.close-modal-btn:hover {
  color: #334155;
}

.modal-body {
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.modal-error {
  background: #fef2f2;
  border: 1px solid #fecaca;
  color: #dc2626;
  padding: 0.75rem 1rem;
  border-radius: 8px;
  font-size: 0.88rem;
  font-weight: 500;
}

.form-grid-modal {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

@media (max-width: 560px) {
  .form-grid-modal {
    grid-template-columns: 1fr;
  }
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

.form-label {
  font-size: 0.82rem;
  font-weight: 600;
  color: #475569;
}

.form-label.required::after {
  content: ' *';
  color: #dc2626;
}

.form-input {
  padding: 0.55rem 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 0.9rem;
  transition: border-color 0.2s, box-shadow 0.2s;
  background: #fff;
  color: #1e293b;
}

.form-input:focus {
  border-color: var(--accent-color);
  box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.1);
  outline: none;
}

.form-input:disabled {
  background: #f8fafc;
  color: #94a3b8;
  cursor: not-allowed;
}

.form-hint {
  font-size: 0.72rem;
  color: #94a3b8;
  font-style: italic;
}

/* Checkbox */
.checkbox-group-modal {
  display: flex;
  align-items: flex-end;
  padding-bottom: 0.45rem;
}

.checkbox-container {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  cursor: pointer;
  font-size: 0.88rem;
  color: #475569;
  user-select: none;
}

.checkbox-container input {
  width: 18px;
  height: 18px;
  accent-color: var(--accent-color);
  cursor: pointer;
}

.checkmark {
  display: none;
}

/* Voucher Preview */
.voucher-preview {
  margin-top: 0.5rem;
}

.preview-title {
  font-size: 0.82rem;
  font-weight: 600;
  color: #64748b;
  margin-bottom: 0.5rem;
}

.preview-card {
  display: flex;
  border-radius: 12px;
  overflow: hidden;
  border: 2px dashed #c7d2fe;
  background: linear-gradient(135deg, #eef2ff 0%, #f5f3ff 100%);
}

.preview-left {
  background: linear-gradient(135deg, var(--accent-color), #7c3aed);
  color: white;
  padding: 1rem 1.25rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-width: 120px;
}

.preview-discount {
  font-size: 1.4rem;
  font-weight: 800;
}

.preview-type {
  font-size: 0.7rem;
  font-weight: 600;
  opacity: 0.85;
  letter-spacing: 1px;
}

.preview-right {
  padding: 0.85rem 1.25rem;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 0.25rem;
}

.preview-code {
  font-family: 'Courier New', monospace;
  font-weight: 800;
  font-size: 1.1rem;
  color: #4338ca;
  letter-spacing: 1px;
}

.preview-name {
  font-size: 0.88rem;
  color: #475569;
  font-weight: 500;
}

.preview-conditions {
  font-size: 0.75rem;
  color: #94a3b8;
}

/* Modal Footer */
.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  padding: 1rem 1.5rem;
  border-top: 1px solid #e2e8f0;
}

.btn-modal-cancel {
  padding: 0.55rem 1.1rem;
  font-size: 0.88rem;
  font-weight: 600;
  border-radius: 8px;
  background: #f1f5f9;
  color: #475569;
  cursor: pointer;
  transition: all 0.15s ease;
}

.btn-modal-cancel:hover {
  background: #e2e8f0;
}

.btn-modal-submit {
  padding: 0.55rem 1.4rem;
  font-size: 0.88rem;
  font-weight: 600;
  border-radius: 8px;
  background: var(--accent-color);
  color: white;
  cursor: pointer;
  transition: all 0.15s ease;
}

.btn-modal-submit:hover:not(:disabled) {
  background: var(--accent-hover);
}

.btn-modal-submit:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* Utility classes */
.font-bold { font-weight: 600; }
.text-dark { color: #1e293b; }
.text-muted { color: #94a3b8; }
.text-xs { font-size: 0.75rem; }

@media (max-width: 640px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.75rem;
  }
  
  .filter-card {
    flex-direction: column;
    align-items: stretch;
  }
  
  .filter-actions {
    flex-direction: column;
  }
}

/* ============ NEW ENHANCED STYLES ============ */
.btn-clear-search-inline {
  background: none;
  border: none;
  color: #94a3b8;
  font-size: 1.25rem;
  cursor: pointer;
  padding: 0 0.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: color 0.15s;
}
.btn-clear-search-inline:hover {
  color: #475569;
}

.col-links { width: 170px; }
.col-links-cell {
  vertical-align: middle;
}
.links-row {
  display: flex;
  gap: 0.4rem;
  flex-wrap: wrap;
}
.btn-link-action {
  padding: 0.3rem 0.55rem;
  font-size: 0.75rem;
  font-weight: 600;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.15s ease;
  display: inline-flex;
  align-items: center;
  gap: 0.2rem;
  border: 1px solid transparent;
}
.btn-link-action.pos-link {
  background-color: #ecfdf5;
  color: #047857;
  border-color: #a7f3d0;
}
.btn-link-action.pos-link:hover {
  background-color: #d1fae5;
  transform: translateY(-1px);
}
.btn-link-action.history-link {
  background-color: #f0f9ff;
  color: #0369a1;
  border-color: #bae6fd;
}
.btn-link-action.history-link:hover {
  background-color: #e0f2fe;
  transform: translateY(-1px);
}

.clickable-code {
  cursor: pointer;
  transition: all 0.15s ease;
}
.clickable-code:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 4px rgba(67, 56, 202, 0.1);
  border-style: solid;
}
.clickable-name {
  cursor: pointer;
}
.clickable-name:hover .voucher-name {
  color: var(--accent-color);
  text-decoration: underline;
}

.qty-badge.low {
  color: #ea580c;
  background-color: #ffedd5;
  padding: 0.15rem 0.4rem;
  border-radius: 6px;
  border: 1px solid #fed7aa;
  animation: pulse-qty 1.8s infinite;
}

/* Details Modal Specific */
.details-modal-card {
  max-width: 480px !important;
}
.voucher-ticket-wrapper {
  border: 1px solid #cbd5e1;
  border-radius: 12px;
  background: #f8fafc;
  overflow: hidden;
  box-shadow: inset 0 2px 4px rgba(0,0,0,0.02);
  margin-bottom: 0.5rem;
}
.ticket-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.75rem 1rem;
  background-color: #f1f5f9;
  border-bottom: 1px solid #e2e8f0;
}
.ticket-badge {
  font-size: 0.72rem;
  font-weight: 700;
  padding: 0.15rem 0.45rem;
  border-radius: 4px;
}
.ticket-type {
  font-size: 0.7rem;
  font-weight: 700;
  color: #64748b;
  letter-spacing: 0.5px;
}
.ticket-body {
  padding: 1.25rem 1rem;
  text-align: center;
  background-color: #ffffff;
}
.ticket-code {
  font-family: 'Courier New', monospace;
  font-size: 1.5rem;
  font-weight: 800;
  color: #4338ca;
  letter-spacing: 1px;
  margin-bottom: 0.3rem;
}
.ticket-name {
  font-size: 0.9rem;
  font-weight: 600;
  color: #334155;
  margin-bottom: 0.5rem;
}
.ticket-value {
  font-size: 1.8rem;
  font-weight: 900;
  color: #dc2626;
  line-height: 1;
}
.ticket-dashed-line {
  height: 1px;
  border-top: 2px dashed #cbd5e1;
  margin: 0;
  background: #ffffff;
  position: relative;
}
.ticket-dashed-line::before, .ticket-dashed-line::after {
  content: '';
  position: absolute;
  top: -6px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background-color: #ffffff;
  border: 1px solid #cbd5e1;
}
.ticket-dashed-line::before {
  left: -7px;
  box-shadow: inset -2px 0 3px rgba(0,0,0,0.02);
}
.ticket-dashed-line::after {
  right: -7px;
  box-shadow: inset 2px 0 3px rgba(0,0,0,0.02);
}
.ticket-footer {
  padding: 0.85rem 1rem;
  background-color: #ffffff;
}
.ticket-info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.5rem;
  text-align: center;
}
.info-item {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}
.info-lbl {
  font-size: 0.65rem;
  color: #94a3b8;
  font-weight: 600;
  text-transform: uppercase;
}
.info-val {
  font-size: 0.8rem;
  font-weight: 700;
  color: #334155;
}
.details-section {
  margin-top: 0.75rem;
  border-top: 1px solid #f1f5f9;
  padding-top: 0.75rem;
}
.section-title {
  font-size: 0.8rem;
  font-weight: 700;
  color: #64748b;
  margin-bottom: 0.5rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}
.details-grid-two {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.75rem;
  background: #f8fafc;
  padding: 0.6rem 0.85rem;
  border-radius: 8px;
  border: 1px solid #f1f5f9;
}
.detail-cell {
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
}
.detail-label {
  font-size: 0.7rem;
  color: #64748b;
}
.detail-value {
  font-size: 0.8rem;
  color: #334155;
}
.details-actions-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 0.5rem;
}
.detail-action-btn {
  padding: 0.55rem 1rem;
  font-size: 0.8rem;
  font-weight: 700;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.15s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.3rem;
  border: 1px solid transparent;
}
.detail-action-btn.pos-btn {
  background-color: #10b981;
  color: white;
}
.detail-action-btn.pos-btn:hover {
  background-color: #059669;
}
.detail-action-btn.history-btn {
  background-color: #f1f5f9;
  color: #475569;
  border-color: #cbd5e1;
}
.detail-action-btn.history-btn:hover {
  background-color: #e2e8f0;
}
</style>
