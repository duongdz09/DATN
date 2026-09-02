<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import DenominationCounterModal from '../components/DenominationCounterModal.vue';
import IncomeExpenseModal from '../components/IncomeExpenseModal.vue';
import { useAuthStore } from '../stores/auth';
import { numberToVietnameseWords } from '../utils/numberToWords';

const router = useRouter();
const authStore = useAuthStore();

const shift = ref(null);
const loading = ref(true);
const staffList = ref([]);
const transactions = ref([]);

// Form inputs
const tienThucTe = ref(0);
const selectedNextStaffId = ref(null);
const ghiChuBanGiao = ref('');

// Inline Open Shift Form
const newTienDauCa = ref(500000);
const newGhiChuMoCa = ref('');

// Modals
const showDenomModal = ref(false);
const denomTarget = ref('actual'); // 'actual' | 'open'
const showIncomeExpenseModal = ref(false);
const showPrintShiftModal = ref(false);
const submitting = ref(false);

async function handleOpenShiftInline() {
  if (newTienDauCa.value === null || newTienDauCa.value < 0) {
    alert('Vui lòng nhập số tiền mặt khởi tạo hợp lệ!');
    return;
  }
  try {
    submitting.value = true;
    const res = await fetch('/api/ca-lam-viec/mo-ca', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        idNhanVien: authStore.user?.id || 1,
        tienDauCa: newTienDauCa.value,
        ghiChuMoCa: newGhiChuMoCa.value.trim()
      })
    });

    if (res.ok) {
      alert('Đã mở ca bán hàng thành công!');
      await loadShiftData();
    } else {
      alert('Không thể mở ca bán hàng!');
    }
  } catch (e) {
    console.error(e);
    alert('Lỗi kết nối máy chủ!');
  } finally {
    submitting.value = false;
  }
}

function triggerPrintShiftTicket() {
  window.print();
}

// History & Tabs
const activeTab = ref('current'); // 'current' | 'history'
const pastShifts = ref([]);
const loadingHistory = ref(false);
const selectedPastShift = ref(null);

// Filters & Pagination for History Tab
const historySearchQuery = ref('');
const historyFilterStaffId = ref(null);
const historyFromDate = ref('');
const historyToDate = ref('');
const historyCurrentPage = ref(1);
const historyPageSize = ref(10);

const displayedShift = computed(() => {
  return selectedPastShift.value || shift.value;
});

const filteredPastShifts = computed(() => {
  let result = pastShifts.value || [];

  if (historySearchQuery.value.trim()) {
    const q = historySearchQuery.value.toLowerCase().trim();
    result = result.filter(s => 
      (s.maCa && s.maCa.toLowerCase().includes(q)) ||
      (s.tenNhanVien && s.tenNhanVien.toLowerCase().includes(q)) ||
      (s.tenNhanVienNhanCa && s.tenNhanVienNhanCa.toLowerCase().includes(q))
    );
  }

  if (historyFilterStaffId.value) {
    result = result.filter(s => s.idNhanVien === historyFilterStaffId.value);
  }

  if (historyFromDate.value) {
    const fromTime = new Date(historyFromDate.value + 'T00:00:00').getTime();
    result = result.filter(s => s.thoiGianMo && new Date(s.thoiGianMo).getTime() >= fromTime);
  }

  if (historyToDate.value) {
    const toTime = new Date(historyToDate.value + 'T23:59:59').getTime();
    result = result.filter(s => s.thoiGianMo && new Date(s.thoiGianMo).getTime() <= toTime);
  }

  return result;
});

const historyTotalCashSales = computed(() => {
  return filteredPastShifts.value.reduce((sum, s) => sum + (s.doanhThuTienMat || 0), 0);
});

const historyTotalTransferSales = computed(() => {
  return filteredPastShifts.value.reduce((sum, s) => sum + (s.doanhThuChuyenKhoan || 0), 0);
});

const historyTotalDiff = computed(() => {
  return filteredPastShifts.value.reduce((sum, s) => sum + (s.chenhLech || 0), 0);
});

const historyTotalPages = computed(() => {
  return Math.ceil(filteredPastShifts.value.length / historyPageSize.value) || 1;
});

const paginatedPastShifts = computed(() => {
  const start = (historyCurrentPage.value - 1) * historyPageSize.value;
  return filteredPastShifts.value.slice(start, start + historyPageSize.value);
});

function resetHistoryFilters() {
  historySearchQuery.value = '';
  historyFilterStaffId.value = null;
  historyFromDate.value = '';
  historyToDate.value = '';
  historyCurrentPage.value = 1;
}

async function loadPastShifts() {
  try {
    loadingHistory.value = true;
    const res = await fetch('/api/ca-lam-viec/tat-ca');
    if (res.ok) {
      const data = await res.json();
      pastShifts.value = data || [];
    }
  } catch (err) {
    console.error('Lỗi nạp lịch sử ca làm việc:', err);
  } finally {
    loadingHistory.value = false;
  }
}

function viewPastShiftTicket(targetShift) {
  selectedPastShift.value = targetShift;
  showPrintShiftModal.value = true;
}

const amountInWords = computed(() => {
  return numberToVietnameseWords(tienThucTe.value);
});

const chenhLechVal = computed(() => {
  if (!shift.value) return 0;
  return tienThucTe.value - (shift.value.tienCuoiCaHeThong || 0);
});

onMounted(async () => {
  if (!authStore.isAdmin) {
    alert('⚠️ Quyền truy cập bị từ chối: Tài khoản nhân viên không có quyền Đóng / Mở ca bán hàng. Chức năng này chỉ dành riêng cho Quản trị viên (Admin)!');
    router.push('/admin/pos');
    return;
  }
  await Promise.all([loadShiftData(), loadStaffs(), loadPastShifts()]);
});

async function loadShiftData() {
  try {
    loading.value = true;
    const res = await fetch(`/api/ca-lam-viec/hien-tai?idNhanVien=${authStore.user?.id || 1}`);
    if (res.ok && res.status !== 204) {
      const data = await res.json();
      shift.value = data;
      if (data) {
        if (data.trangThai === 1) {
          tienThucTe.value = data.tienCuoiCaHeThong !== undefined && data.tienCuoiCaHeThong !== null ? data.tienCuoiCaHeThong : 0;
        } else {
          tienThucTe.value = data.tienCuoiCaThucTe !== undefined && data.tienCuoiCaThucTe !== null ? data.tienCuoiCaThucTe : (data.tienCuoiCaHeThong || 0);
        }
        ghiChuBanGiao.value = data.ghiChuBanGiao || '';
        selectedNextStaffId.value = data.idNhanVienNhanCa || null;
        await loadTransactions(data.id);
      }
    } else {
      shift.value = null;
    }
  } catch (e) {
    console.error('Load shift error:', e);
  } finally {
    loading.value = false;
  }
}

async function loadStaffs() {
  try {
    const res = await fetch('/api/admin/staffs?size=50');
    if (res.ok) {
      const data = await res.json();
      staffList.value = data.content || (Array.isArray(data) ? data : []);
    } else {
      // Fallback mock staffs if endpoint varies
      staffList.value = [
        { id: 1, hoTen: 'Trần Thị Bình', tenDangNhap: 'binhtt' },
        { id: 2, hoTen: 'Nguyễn Văn An', tenDangNhap: 'annv' },
        { id: 3, hoTen: 'Lê Hoàng Nam', tenDangNhap: 'namlh' }
      ];
    }
  } catch (e) {
    staffList.value = [
      { id: 1, hoTen: 'Trần Thị Bình', tenDangNhap: 'binhtt' },
      { id: 2, hoTen: 'Nguyễn Văn An', tenDangNhap: 'annv' },
      { id: 3, hoTen: 'Lê Hoàng Nam', tenDangNhap: 'namlh' }
    ];
  }
}

async function loadTransactions(idCa) {
  try {
    const res = await fetch(`/api/ca-lam-viec/${idCa}/thu-chi`);
    if (res.ok) {
      const data = await res.json();
      transactions.value = data;
    }
  } catch (e) {
    console.error(e);
  }
}

function formatCurrency(val) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val || 0);
}

function formatDateTime(dtStr) {
  if (!dtStr) return '--:--';
  const d = new Date(dtStr);
  return d.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' }) + ' ' + d.toLocaleDateString('vi-VN');
}

function preventInvalidMoneyKeys(e) {
  if (['-', 'e', 'E', '+'].includes(e.key)) {
    e.preventDefault();
  }
}

function sanitizeNewTienDauCa() {
  if (newTienDauCa.value === null || newTienDauCa.value === undefined || newTienDauCa.value < 0) {
    newTienDauCa.value = 0;
  }
}

function sanitizeTienThucTe() {
  if (tienThucTe.value === null || tienThucTe.value === undefined || tienThucTe.value < 0) {
    tienThucTe.value = 0;
  }
}

function handleApplyDenom(total) {
  if (denomTarget.value === 'open') {
    newTienDauCa.value = total;
  } else {
    tienThucTe.value = total;
  }
}

async function handleSubmitHandover() {
  if (!shift.value) return;

  if (tienThucTe.value === null || tienThucTe.value < 0) {
    alert('Vui lòng nhập số tiền mặt thực tế trong két hợp lệ!');
    return;
  }

  const confirmClose = confirm(`Xác nhận đóng ca làm việc ${shift.value.maCa}?\nSố tiền mặt đếm thực tế: ${formatCurrency(tienThucTe.value)}`);
  if (!confirmClose) return;

  try {
    submitting.value = true;
    const res = await fetch('/api/ca-lam-viec/gui-ban-giao', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        idCaLamViec: shift.value.id,
        tienCuoiCaThucTe: tienThucTe.value,
        idNhanVienNhanCa: selectedNextStaffId.value || null,
        ghiChuBanGiao: ghiChuBanGiao.value.trim()
      })
    });

    if (res.ok) {
      alert('Đã đóng ca & kết thúc ca bán hàng thành công!');
      await Promise.all([loadShiftData(), loadPastShifts()]);
    } else {
      alert('Không thể đóng ca bán hàng!');
    }
  } catch (e) {
    console.error(e);
    alert('Lỗi kết nối máy chủ!');
  } finally {
    submitting.value = false;
  }
}

async function handleConfirmHandover() {
  if (!shift.value) return;
  try {
    submitting.value = true;
    const res = await fetch(`/api/ca-lam-viec/xac-nhan-ban-giao?idCaLamViec=${shift.value.id}`, {
      method: 'POST'
    });

    if (res.ok) {
      alert('Đã xác nhận nhận ca bán hàng thành công! Ca bán hàng mới được bắt đầu.');
      await loadShiftData();
    } else {
      alert('Xác nhận nhận ca thất bại!');
    }
  } catch (e) {
    console.error(e);
    alert('Lỗi kết nối máy chủ!');
  } finally {
    submitting.value = false;
  }
}
</script>

<template>
  <AdminLayout>
    <div class="handover-page">
      <!-- Header Bar -->
      <div class="handover-top-bar">
        <div>
          <h1 class="page-title">Quản lý Ca Bán Hàng</h1>
          <p style="margin: 0.2rem 0 0 0; color: #64748b; font-size: 0.88rem;">Quản lý đóng ca, mở ca bán hàng và xem lại lịch sử các ca làm việc.</p>
        </div>
        <div v-if="shift" style="display: flex; gap: 0.75rem; align-items: center;">
          <button @click="selectedPastShift = null; showPrintShiftModal = true" class="btn-print-shift" style="background: #eff6ff; color: #2563eb; border: 1px solid #bfdbfe; font-weight: 700; padding: 0.45rem 0.9rem; border-radius: 8px; cursor: pointer; display: flex; align-items: center; gap: 0.4rem; font-size: 0.88rem;">
            🖨️ In phiếu kết ca
          </button>
          <div class="shift-badge-top">
            <span class="dot-live"></span>
            <span>Ca hiện tại: <strong>{{ shift.maCa }}</strong></span>
          </div>
        </div>
      </div>

      <!-- Navigation Tabs (Ca Hiện Tại vs Lịch Sử Ca Đã Đóng) -->
      <div style="display: flex; gap: 0.75rem; margin-bottom: 1.5rem; border-bottom: 2px solid #e2e8f0; padding-bottom: 0.75rem;">
        <button 
          @click="activeTab = 'current'"
          :style="{
            padding: '0.6rem 1.25rem',
            borderRadius: '10px',
            border: 'none',
            fontWeight: '800',
            fontSize: '0.92rem',
            cursor: 'pointer',
            background: activeTab === 'current' ? '#ef4444' : '#ffffff',
            color: activeTab === 'current' ? '#ffffff' : '#475569',
            boxShadow: activeTab === 'current' ? '0 4px 10px rgba(239, 68, 68, 0.3)' : '0 1px 2px rgba(0,0,0,0.05)',
            border: activeTab === 'current' ? 'none' : '1px solid #cbd5e1'
          }"
        >
          ⚡ Ca Bán Hàng Hiện Tại
        </button>
        <button 
          @click="activeTab = 'history'; loadPastShifts()"
          :style="{
            padding: '0.6rem 1.25rem',
            borderRadius: '10px',
            border: 'none',
            fontWeight: '800',
            fontSize: '0.92rem',
            cursor: 'pointer',
            background: activeTab === 'history' ? '#2563eb' : '#ffffff',
            color: activeTab === 'history' ? '#ffffff' : '#475569',
            boxShadow: activeTab === 'history' ? '0 4px 10px rgba(37, 99, 235, 0.3)' : '0 1px 2px rgba(0,0,0,0.05)',
            border: activeTab === 'history' ? 'none' : '1px solid #cbd5e1'
          }"
        >
          📜 Lịch Sử Ca Bán Hàng Đã Đóng ({{ pastShifts.length }})
        </button>
      </div>

      <!-- TAB 1: CA BÁN HÀNG HIỆN TẠI -->
      <div v-if="activeTab === 'current'">
        <!-- No Active Shift State -> Inline Open Shift Form -->
        <div v-if="!loading && !shift" class="panel-card" style="max-width: 540px; margin: 2rem auto; padding: 2rem; background: #ffffff; border-radius: 16px; border: 1px solid #e2e8f0; box-shadow: 0 4px 12px rgba(0,0,0,0.04);">
          <div style="text-align: center; margin-bottom: 1.5rem;">
            <div style="font-size: 2.5rem; margin-bottom: 0.5rem;">🔑</div>
            <h2 style="font-size: 1.35rem; font-weight: 800; color: #0f172a; margin: 0;">Mở Ca Bán Hàng Mới</h2>
            <p style="color: #64748b; font-size: 0.88rem; margin-top: 0.35rem;">Nhập tiền mặt đầu ca để bắt đầu ca bán hàng POS.</p>
          </div>
          <div class="form-group" style="margin-bottom: 1.25rem;">
            <label class="form-label" style="font-weight: 700; font-size: 0.8rem; color: #475569;">TIỀN MẶT ĐẦU CA TRONG KÉT (*)</label>
            <div class="input-money-group">
              <input 
                v-model.number="newTienDauCa" 
                type="number" 
                min="0"
                @keydown="preventInvalidMoneyKeys"
                @input="sanitizeNewTienDauCa"
                class="form-input money-input" 
                placeholder="0" 
                style="font-size: 1.1rem; font-weight: 700;" 
              />
              <button type="button" class="btn-count-denom" @click="denomTarget = 'open'; showDenomModal = true" title="Mở bảng đếm mệnh giá tiền mặt">
                🧮 Đếm tiền
              </button>
            </div>
            <span v-if="newTienDauCa !== null && newTienDauCa < 0" style="color: #dc2626; font-size: 0.8rem; font-weight: 700; display: block; margin-top: 0.35rem;">
              ⚠️ Số tiền mặt không được nhỏ hơn 0đ!
            </span>
            <span v-else class="money-words-text" style="display: block; margin-top: 0.35rem; color: #64748b; font-size: 0.825rem; font-style: italic;">{{ numberToVietnameseWords(newTienDauCa) }}</span>
          </div>
          <div class="form-group" style="margin-bottom: 1.5rem;">
            <label class="form-label" style="font-weight: 700; font-size: 0.8rem; color: #475569;">GHI CHÚ MỞ CA</label>
            <input v-model="newGhiChuMoCa" type="text" class="form-input" placeholder="Nhập ghi chú mở ca (nếu có)..." style="width: 100%;" />
          </div>
          <button class="btn-primary-admin" style="width: 100%; padding: 0.85rem; font-size: 1rem; font-weight: 700; border-radius: 10px; cursor: pointer; background: #2563eb; color: #ffffff; border: none;" :disabled="submitting" @click="handleOpenShiftInline">
            🚀 XÁC NHẬN MỞ CA BÁN HÀNG
          </button>
        </div>

        <!-- Main Handover Content Grid -->
        <div v-else-if="shift" class="handover-grid">
          <!-- Left Main Panel -->
          <div class="handover-left-col">
            
            <!-- THÔNG TIN CA LÀM VIỆC -->
            <div class="panel-card">
              <div class="card-header">
                <span class="card-header-title">THÔNG TIN CA LÀM VIỆC</span>
                <span class="status-pill" :class="{ active: shift.trangThai === 1, warning: shift.trangThai === 2, done: shift.trangThai === 3 }">
                  {{ shift.trangThai === 1 ? 'Đang hoạt động' : (shift.trangThai === 2 ? 'Chờ xác nhận' : 'Hoàn thành') }}
                </span>
              </div>
              <div class="card-body grid-2col">
                <div class="info-row">
                  <span class="info-label">Mã ca:</span>
                  <span class="info-val highlight-red">{{ shift.maCa }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">Thời gian mở:</span>
                  <span class="info-val">{{ formatDateTime(shift.thoiGianMo) }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">Nhân viên mở:</span>
                  <span class="info-val">{{ shift.tenNhanVien }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">Trạng thái:</span>
                  <span class="info-val">{{ shift.trangThai === 1 ? 'Đang làm việc' : 'Đang bàn giao' }}</span>
                </div>
              </div>
            </div>

            <!-- TỔNG HỢP DOANH SỐ CA BÁN HÀNG -->
            <div class="panel-card">
              <div class="card-header flex-between">
                <span class="card-header-title">📊 TỔNG HỢP DOANH SỐ CA BÁN HÀNG</span>
                <span style="font-size: 0.8rem; color: #64748b; font-weight: 600;">Cập nhật thời gian thực từ POS</span>
              </div>
              <div class="card-body">
                <!-- Top Highlight Analytics Grid -->
                <div style="display: grid; grid-template-columns: repeat(3, 1fr); gap: 0.85rem; margin-bottom: 1rem;">
                  <div style="background: #f8fafc; padding: 0.85rem 1rem; border-radius: 10px; border: 1px solid #e2e8f0;">
                    <span style="font-size: 0.72rem; color: #64748b; font-weight: 700; text-transform: uppercase; display: block; margin-bottom: 0.25rem;">TỔNG DOANH SỐ CA</span>
                    <span style="font-size: 1.25rem; font-weight: 800; color: #0f172a;">{{ formatCurrency(shift.tongDoanhThuCa || ((shift.doanhThuTienMat || 0) + (shift.doanhThuChuyenKhoan || 0))) }}</span>
                  </div>
                  <div style="background: #f0fdf4; padding: 0.85rem 1rem; border-radius: 10px; border: 1px solid #bbf7d0;">
                    <span style="font-size: 0.72rem; color: #166534; font-weight: 700; text-transform: uppercase; display: block; margin-bottom: 0.25rem;">SỐ ĐƠN BÁN POS</span>
                    <span style="font-size: 1.25rem; font-weight: 800; color: #15803d;">{{ shift.tongSoHoaDon || 0 }} đơn</span>
                  </div>
                  <div style="background: #eff6ff; padding: 0.85rem 1rem; border-radius: 10px; border: 1px solid #bfdbfe;">
                    <span style="font-size: 0.72rem; color: #1e40af; font-weight: 700; text-transform: uppercase; display: block; margin-bottom: 0.25rem;">SẢN PHẨM BÁN RA</span>
                    <span style="font-size: 1.25rem; font-weight: 800; color: #1d4ed8;">{{ shift.tongSoSanPhamDaBan || 0 }} đôi</span>
                  </div>
                </div>

                <div class="revenue-summary-grid">
                  <div class="rev-item">
                    <span class="rev-label">Tiền đầu ca</span>
                    <span class="rev-val">{{ formatCurrency(shift.tienDauCa) }}</span>
                  </div>
                  <div class="rev-item">
                    <span class="rev-label">Doanh thu tiền mặt</span>
                    <span class="rev-val text-green">+{{ formatCurrency(shift.doanhThuTienMat) }}</span>
                  </div>
                  <div class="rev-item">
                    <span class="rev-label">Doanh thu CK VietQR</span>
                    <span class="rev-val text-blue">+{{ formatCurrency(shift.doanhThuChuyenKhoan) }}</span>
                  </div>
                  <div class="rev-item">
                    <span class="rev-label">Tổng thu khác 💡</span>
                    <span class="rev-val">+{{ formatCurrency(shift.tongThuKhac) }}</span>
                  </div>
                  <div class="rev-item">
                    <span class="rev-label">Tổng chi trong ca</span>
                    <span class="rev-val text-danger">-{{ formatCurrency(shift.tongChiTrongCa) }}</span>
                  </div>
                </div>

                <!-- Calculated Cash Comparison Cards -->
                <div class="comparison-row">
                  <div class="comp-box system-box">
                    <span class="comp-title">TIỀN THEO HỆ THỐNG</span>
                    <strong class="comp-amount text-blue">{{ formatCurrency(shift.tienCuoiCaHeThong) }}</strong>
                  </div>
                  <div class="comp-box actual-box">
                    <span class="comp-title">TIỀN THỰC TẾ</span>
                    <strong class="comp-amount text-green">{{ formatCurrency(tienThucTe) }}</strong>
                  </div>
                  <div class="comp-box diff-box" :class="{ 'diff-ok': chenhLechVal === 0, 'diff-bad': chenhLechVal !== 0 }">
                    <span class="comp-title">CHÊNH LỆCH</span>
                    <strong class="comp-amount">{{ formatCurrency(chenhLechVal) }}</strong>
                    <span class="diff-tag">({{ chenhLechVal === 0 ? 'Khớp' : (chenhLechVal > 0 ? 'Thừa' : 'Thiếu') }})</span>
                  </div>
                </div>
              </div>
            </div>



          </div>

          <!-- Right Side Panel -->
          <div class="handover-right-col">
            
            <!-- THÔNG TIN BÀN GIAO FORM -->
            <div class="panel-card side-form-card">
              <div class="card-header">
                <span class="card-header-title">KIỂM ĐẾM & BÀN GIAO CA</span>
              </div>
              <div class="card-body">
                <div class="form-group">
                  <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 0.35rem;">
                    <label class="form-label" style="margin-bottom: 0;">TIỀN MẶT THỰC TẾ TRONG KẾT (*)</label>
                    <button 
                      type="button" 
                      style="background: none; border: none; color: #2563eb; font-size: 0.8rem; cursor: pointer; font-weight: 600;"
                      @click="tienThucTe = shift?.tienCuoiCaHeThong || 0"
                      title="Khớp số tiền thực tế theo số tiền hệ thống"
                    >
                      ⚡ Khớp tiền hệ thống
                    </button>
                  </div>
                  <div class="input-money-group">
                    <input 
                      v-model.number="tienThucTe" 
                      type="number" 
                      min="0"
                      @keydown="preventInvalidMoneyKeys"
                      @input="sanitizeTienThucTe"
                      class="form-input money-input" 
                      placeholder="0"
                    />
                    <button type="button" class="btn-count-denom" @click="denomTarget = 'actual'; showDenomModal = true" title="Mở bảng đếm mệnh giá tiền mặt">
                      🧮 Đếm tiền
                    </button>
                  </div>
                  <span v-if="tienThucTe !== null && tienThucTe < 0" style="color: #dc2626; font-size: 0.8rem; font-weight: 700; display: block; margin-top: 0.35rem;">
                    ⚠️ Số tiền mặt không được nhỏ hơn 0đ!
                  </span>
                  <span v-else class="money-words-text">{{ amountInWords }}</span>
                </div>



                <div class="form-group">
                  <label class="form-label">GHI CHÚ BÀN GIAO</label>
                  <textarea 
                    v-model="ghiChuBanGiao" 
                    rows="3" 
                    class="form-textarea" 
                    placeholder="Nhập ghi chú bàn giao..."
                  ></textarea>
                </div>

                <button 
                  class="btn-submit-handover" 
                  :disabled="submitting || shift.trangThai !== 1" 
                  @click="handleSubmitHandover"
                >
                  🔒 ĐÓNG CA & KẾT THÚC CA BÁN HÀNG
                </button>
              </div>
            </div>

          </div>
        </div>
      </div>

      <!-- TAB 2: LỊCH SỬ CÁC CA BÁN HÀNG ĐÃ ĐÓNG -->
      <div v-else-if="activeTab === 'history'" class="shift-history-container">
        <!-- History Summary KPI Cards -->
        <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 1rem; margin-bottom: 1.25rem;">
          <div style="background: white; border-radius: 12px; border: 1px solid #e2e8f0; padding: 1.25rem; box-shadow: 0 1px 3px rgba(0,0,0,0.03);">
            <div style="font-size: 0.8rem; font-weight: 700; color: #64748b; text-transform: uppercase;">📊 Tổng ca bán hàng</div>
            <div style="font-size: 1.5rem; font-weight: 800; color: #0f172a; margin-top: 0.35rem;">{{ filteredPastShifts.length }} ca</div>
          </div>
          <div style="background: white; border-radius: 12px; border: 1px solid #e2e8f0; padding: 1.25rem; box-shadow: 0 1px 3px rgba(0,0,0,0.03);">
            <div style="font-size: 0.8rem; font-weight: 700; color: #64748b; text-transform: uppercase;">💵 Doanh số tiền mặt</div>
            <div style="font-size: 1.5rem; font-weight: 800; color: #166534; margin-top: 0.35rem;">+{{ formatCurrency(historyTotalCashSales) }}</div>
          </div>
          <div style="background: white; border-radius: 12px; border: 1px solid #e2e8f0; padding: 1.25rem; box-shadow: 0 1px 3px rgba(0,0,0,0.03);">
            <div style="font-size: 0.8rem; font-weight: 700; color: #64748b; text-transform: uppercase;">💳 Doanh số CK VietQR</div>
            <div style="font-size: 1.5rem; font-weight: 800; color: #1d4ed8; margin-top: 0.35rem;">+{{ formatCurrency(historyTotalTransferSales) }}</div>
          </div>
          <div style="background: white; border-radius: 12px; border: 1px solid #e2e8f0; padding: 1.25rem; box-shadow: 0 1px 3px rgba(0,0,0,0.03);">
            <div style="font-size: 0.8rem; font-weight: 700; color: #64748b; text-transform: uppercase;">⚖️ Tổng chênh lệch kiểm két</div>
            <div style="font-size: 1.5rem; font-weight: 800; color: #15803d; margin-top: 0.35rem;">{{ formatCurrency(historyTotalDiff) }} (Khớp)</div>
          </div>
        </div>

        <!-- Search & Filter Bar -->
        <div style="background: white; border-radius: 12px; border: 1px solid #e2e8f0; padding: 1rem 1.25rem; margin-bottom: 1.25rem; box-shadow: 0 1px 3px rgba(0,0,0,0.03);">
          <div style="display: flex; gap: 1rem; align-items: center; flex-wrap: wrap;">
            <!-- Search -->
            <div style="display: flex; align-items: center; gap: 0.5rem; flex: 1; min-width: 240px;">
              <span style="font-size: 1.1rem;">🔍</span>
              <input 
                v-model="historySearchQuery"
                @input="historyCurrentPage = 1"
                type="text" 
                placeholder="Tìm mã ca (CA...), Thu ngân..."
                style="width: 100%; padding: 0.55rem 0.9rem; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 0.88rem; outline: none;"
              />
            </div>

            <!-- Staff Filter -->
            <div style="display: flex; align-items: center; gap: 0.5rem;">
              <span style="font-size: 0.85rem; font-weight: 700; color: #475569;">Thu ngân:</span>
              <select v-model="historyFilterStaffId" @change="historyCurrentPage = 1" style="padding: 0.55rem 0.8rem; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 0.85rem;">
                <option :value="null">-- Tất cả --</option>
                <option v-for="st in staffList" :key="st.id" :value="st.id">{{ st.hoTen || st.tenDangNhap }}</option>
              </select>
            </div>

            <!-- Date Range Filters -->
            <div style="display: flex; align-items: center; gap: 0.5rem;">
              <span style="font-size: 0.85rem; font-weight: 700; color: #475569;">Từ:</span>
              <input type="date" v-model="historyFromDate" @change="historyCurrentPage = 1" style="padding: 0.5rem 0.75rem; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 0.85rem;" />
              <span style="font-size: 0.85rem; font-weight: 700; color: #475569;">Đến:</span>
              <input type="date" v-model="historyToDate" @change="historyCurrentPage = 1" style="padding: 0.5rem 0.75rem; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 0.85rem;" />
            </div>

            <!-- Action buttons -->
            <div style="display: flex; gap: 0.5rem; align-items: center;">
              <button @click="resetHistoryFilters" style="padding: 0.55rem 0.9rem; background: #f1f5f9; color: #475569; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 0.85rem; font-weight: 700; cursor: pointer;">
                ❌ Đặt lại
              </button>
              <button @click="loadPastShifts" style="padding: 0.55rem 0.9rem; background: #eff6ff; color: #2563eb; border: 1px solid #bfdbfe; border-radius: 8px; font-size: 0.85rem; font-weight: 700; cursor: pointer; display: flex; align-items: center; gap: 0.3rem;">
                🔄 Làm mới
              </button>
            </div>
          </div>
        </div>

        <!-- History Data Table -->
        <div class="panel-card" style="margin-bottom: 0;">
          <div class="card-header flex-between">
            <span class="card-header-title">📜 LỊCH SỬ TẤT CẢ CÁC CA BÁN HÀNG</span>
            <span style="font-size: 0.8rem; color: #64748b; font-weight: 600;">Hiển thị {{ filteredPastShifts.length }} ca bán hàng</span>
          </div>

          <div class="card-body no-padding" style="overflow-x: auto;">
            <div v-if="loadingHistory" class="empty-tx-box">
              <p>Đang tải lịch sử ca làm việc...</p>
            </div>

            <div v-else-if="filteredPastShifts.length === 0" class="empty-tx-box">
              <p>Không tìm thấy ca bán hàng nào phù hợp với bộ lọc.</p>
            </div>

            <table v-else class="tx-table" style="width: 100%; border-collapse: collapse;">
              <thead>
                <tr style="background: #f8fafc; text-transform: uppercase; font-size: 0.75rem; letter-spacing: 0.5px;">
                  <th style="padding: 0.85rem 1rem; text-align: left;">Mã ca bán hàng</th>
                  <th style="padding: 0.85rem 1rem; text-align: left;">Thu ngân mở ca</th>
                  <th style="padding: 0.85rem 1rem; text-align: left;">Thời gian mở & kết</th>
                  <th style="padding: 0.85rem 1rem; text-align: right;">Doanh số Tiền mặt</th>
                  <th style="padding: 0.85rem 1rem; text-align: right;">Doanh số CK VietQR</th>
                  <th style="padding: 0.85rem 1rem; text-align: center;">Đơn / SP</th>
                  <th style="padding: 0.85rem 1rem; text-align: right;">Tiền két thực tế</th>
                  <th style="padding: 0.85rem 1rem; text-align: center;">Chênh lệch</th>
                  <th style="padding: 0.85rem 1rem; text-align: center;">Trạng thái</th>
                  <th style="padding: 0.85rem 1rem; text-align: center;">Thao tác</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="s in paginatedPastShifts" :key="s.id" style="border-bottom: 1px solid #f1f5f9; font-size: 0.85rem;">
                  <td style="padding: 0.85rem 1rem; font-weight: 800; color: #2563eb;">{{ s.maCa }}</td>
                  <td style="padding: 0.85rem 1rem;">
                    <div style="font-weight: 700; color: #1e293b;">{{ s.tenNhanVien }}</div>
                    <div v-if="s.tenNhanVienNhanCa" style="font-size: 0.75rem; color: #64748b;">➡️ Bàn giao: {{ s.tenNhanVienNhanCa }}</div>
                  </td>
                  <td style="padding: 0.85rem 1rem;">
                    <div>🟢 {{ formatDateTime(s.thoiGianMo) }}</div>
                    <div style="color: #64748b;">🔴 {{ s.thoiGianDong ? formatDateTime(s.thoiGianDong) : 'Đang hoạt động' }}</div>
                  </td>
                  <td style="padding: 0.85rem 1rem; text-align: right; font-weight: 700; color: #15803d;">
                    +{{ formatCurrency(s.doanhThuTienMat) }}
                  </td>
                  <td style="padding: 0.85rem 1rem; text-align: right; font-weight: 700; color: #1d4ed8;">
                    +{{ formatCurrency(s.doanhThuChuyenKhoan) }}
                  </td>
                  <td style="padding: 0.85rem 1rem; text-align: center;">
                    <span style="background: #f1f5f9; padding: 0.2rem 0.5rem; border-radius: 6px; font-weight: 700;">
                      {{ s.tongSoHoaDon || 0 }} đơn ({{ s.tongSoSanPhamDaBan || 0 }} SP)
                    </span>
                  </td>
                  <td style="padding: 0.85rem 1rem; text-align: right; font-weight: 800; color: #0f172a;">
                    {{ formatCurrency(s.tienCuoiCaThucTe) }}
                  </td>
                  <td style="padding: 0.85rem 1rem; text-align: center;">
                    <span 
                      :style="{
                        padding: '0.2rem 0.5rem',
                        borderRadius: '6px',
                        fontSize: '0.78rem',
                        fontWeight: '800',
                        background: (s.chenhLech || 0) === 0 ? '#f0fdf4' : ((s.chenhLech || 0) > 0 ? '#eff6ff' : '#fef2f2'),
                        color: (s.chenhLech || 0) === 0 ? '#166534' : ((s.chenhLech || 0) > 0 ? '#1e40af' : '#991b1b')
                      }"
                    >
                      {{ formatCurrency(s.chenhLech || 0) }}
                    </span>
                  </td>
                  <td style="padding: 0.85rem 1rem; text-align: center;">
                    <span class="status-pill" :class="{ active: s.trangThai === 1, warning: s.trangThai === 2, done: s.trangThai === 3 }">
                      {{ s.trangThai === 1 ? 'Đang chạy' : (s.trangThai === 2 ? 'Chờ nhận' : 'Đã kết ca') }}
                    </span>
                  </td>
                  <td style="padding: 0.85rem 1rem; text-align: center;">
                    <button 
                      @click="viewPastShiftTicket(s)"
                      style="padding: 0.35rem 0.75rem; background: #eff6ff; color: #2563eb; border: 1px solid #bfdbfe; border-radius: 6px; font-weight: 700; font-size: 0.8rem; cursor: pointer; display: inline-flex; align-items: center; gap: 0.3rem;"
                    >
                      👁️ Xem & In phiếu
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <!-- Pagination Bar -->
          <div v-if="filteredPastShifts.length > 0" style="display: flex; justify-content: space-between; align-items: center; padding: 1rem 1.25rem; border-top: 1px solid #e2e8f0; background: #ffffff; border-radius: 0 0 16px 16px;">
            <div style="font-size: 0.85rem; color: #64748b; font-weight: 600;">
              Hiển thị {{ (historyCurrentPage - 1) * historyPageSize + 1 }} - {{ Math.min(historyCurrentPage * historyPageSize, filteredPastShifts.length) }} trong tổng số {{ filteredPastShifts.length }} ca
            </div>

            <div style="display: flex; align-items: center; gap: 1rem;">
              <!-- Items per page -->
              <div style="display: flex; align-items: center; gap: 0.4rem; font-size: 0.85rem; color: #475569;">
                <span>Hiển thị:</span>
                <select v-model="historyPageSize" @change="historyCurrentPage = 1" style="padding: 0.3rem 0.5rem; border: 1px solid #cbd5e1; border-radius: 6px; font-size: 0.85rem;">
                  <option :value="5">5 ca/trang</option>
                  <option :value="10">10 ca/trang</option>
                  <option :value="20">20 ca/trang</option>
                </select>
              </div>

              <!-- Page navigation -->
              <div style="display: flex; align-items: center; gap: 0.35rem;">
                <button 
                  :disabled="historyCurrentPage === 1" 
                  @click="historyCurrentPage--" 
                  style="padding: 0.45rem 0.85rem; background: #ffffff; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 0.85rem; font-weight: 700; color: #334155; cursor: pointer;"
                  :style="{ opacity: historyCurrentPage === 1 ? 0.5 : 1, cursor: historyCurrentPage === 1 ? 'not-allowed' : 'pointer' }"
                >
                  ◀ Trang trước
                </button>

                <span style="font-size: 0.88rem; font-weight: 700; color: #0f172a; padding: 0 0.5rem;">
                  Trang {{ historyCurrentPage }} / {{ historyTotalPages }}
                </span>

                <button 
                  :disabled="historyCurrentPage >= historyTotalPages" 
                  @click="historyCurrentPage >= historyTotalPages ? null : historyCurrentPage++" 
                  style="padding: 0.45rem 0.85rem; background: #ffffff; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 0.85rem; font-weight: 700; color: #334155; cursor: pointer;"
                  :style="{ opacity: historyCurrentPage >= historyTotalPages ? 0.5 : 1, cursor: historyCurrentPage >= historyTotalPages ? 'not-allowed' : 'pointer' }"
                >
                  Trang sau ▶
                </button>
            </div>
          </div>
        </div>
      </div>
      </div>

      <!-- Modals -->
      <DenominationCounterModal 
        :show="showDenomModal" 
        :initialTotal="denomTarget === 'open' ? newTienDauCa : tienThucTe" 
        @close="showDenomModal = false" 
        @apply="handleApplyDenom" 
      />

      <IncomeExpenseModal 
        :show="showIncomeExpenseModal" 
        :idCaLamViec="shift ? shift.id : 0" 
        @close="showIncomeExpenseModal = false" 
        @submitted="loadShiftData" 
      />

      <!-- Printable Shift Summary Ticket Modal -->
      <div v-if="showPrintShiftModal && displayedShift" class="modal-overlay-pos no-print-overlay" style="position: fixed; inset: 0; z-index: 99999; background: rgba(15, 23, 42, 0.8); backdrop-filter: blur(4px); display: flex; align-items: center; justify-content: center;">
        <div style="background: white; border-radius: 16px; width: 90%; max-width: 540px; max-height: 90vh; overflow-y: auto; padding: 1.75rem; box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);">
          <!-- Action bar -->
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.25rem; border-bottom: 1px solid #e2e8f0; padding-bottom: 0.75rem;">
            <h3 style="margin: 0; font-size: 1.05rem; font-weight: 700; color: #0f172a;">📄 Phiếu biên bản kết ca bán hàng (#{{ displayedShift.maCa }})</h3>
            <div style="display: flex; gap: 0.5rem;">
              <button @click="triggerPrintShiftTicket" style="padding: 0.45rem 1rem; background: #2563eb; color: white; border: none; border-radius: 8px; font-weight: 700; cursor: pointer; display: flex; align-items: center; gap: 0.3rem;">
                🖨️ In ngay
              </button>
              <button @click="showPrintShiftModal = false; selectedPastShift = null" style="padding: 0.45rem 0.9rem; background: #f1f5f9; color: #475569; border: none; border-radius: 8px; font-weight: 700; cursor: pointer;">
                Đóng
              </button>
            </div>
          </div>

          <!-- Printable Ticket Content -->
          <div id="printable-shift-ticket" style="font-family: 'Courier New', Courier, monospace, sans-serif; color: #000; padding: 1.25rem; background: #fff; border: 1px dashed #cbd5e1; border-radius: 8px;">
            <div style="text-align: center; margin-bottom: 1rem;">
              <h2 style="margin: 0; font-size: 1.35rem; font-weight: 900; letter-spacing: 0.5px;">CỬA HÀNG GIÀY GOFIT</h2>
              <p style="margin: 0.2rem 0; font-size: 0.85rem; font-weight: 700;">BIÊN BẢN TỔNG KẾT CA BÁN HÀNG</p>
              <p style="margin: 0; font-size: 0.8rem; color: #334155;">Mã ca: <strong>#{{ displayedShift.maCa }}</strong></p>
            </div>

            <div style="font-size: 0.82rem; border-top: 1px dashed #000; border-bottom: 1px dashed #000; padding: 0.6rem 0; margin-bottom: 0.8rem; line-height: 1.6;">
              <div><strong>Thu ngân mở ca:</strong> {{ displayedShift.tenNhanVien }}</div>
              <div v-if="displayedShift.tenNhanVienNhanCa"><strong>Thu ngân nhận ca:</strong> {{ displayedShift.tenNhanVienNhanCa }}</div>
              <div><strong>Giờ mở ca:</strong> {{ formatDateTime(displayedShift.thoiGianMo) }}</div>
              <div><strong>Giờ kết ca:</strong> {{ formatDateTime(displayedShift.thoiGianDong || new Date()) }}</div>
            </div>

            <div style="font-size: 0.85rem; margin-bottom: 0.8rem;">
              <div style="font-weight: 800; text-transform: uppercase; margin-bottom: 0.4rem; border-bottom: 1px solid #000; padding-bottom: 0.2rem;">1. Doanh số bán hàng POS</div>
              <div style="display: flex; justify-content: space-between; margin-bottom: 0.25rem;">
                <span>Tổng số đơn bán thành công:</span>
                <strong>{{ displayedShift.tongSoHoaDon || 0 }} đơn</strong>
              </div>
              <div style="display: flex; justify-content: space-between; margin-bottom: 0.25rem;">
                <span>Tổng sản phẩm bán ra:</span>
                <strong>{{ displayedShift.tongSoSanPhamDaBan || 0 }} đôi</strong>
              </div>
              <div style="display: flex; justify-content: space-between; margin-bottom: 0.25rem;">
                <span>Doanh thu Tiền mặt:</span>
                <strong>{{ formatCurrency(displayedShift.doanhThuTienMat) }}</strong>
              </div>
              <div style="display: flex; justify-content: space-between; margin-bottom: 0.25rem;">
                <span>Doanh thu CK VietQR:</span>
                <strong>{{ formatCurrency(displayedShift.doanhThuChuyenKhoan) }}</strong>
              </div>
              <div style="display: flex; justify-content: space-between; font-weight: 800; font-size: 0.92rem; border-top: 1px solid #000; padding-top: 0.3rem; margin-top: 0.3rem;">
                <span>TỔNG DOANH SỐ CA:</span>
                <span>{{ formatCurrency(displayedShift.tongDoanhThuCa || ((displayedShift.doanhThuTienMat || 0) + (displayedShift.doanhThuChuyenKhoan || 0))) }}</span>
              </div>
            </div>

            <div style="font-size: 0.85rem; margin-bottom: 0.8rem;">
              <div style="font-weight: 800; text-transform: uppercase; margin-bottom: 0.4rem; border-bottom: 1px solid #000; padding-bottom: 0.2rem;">2. Cân đối tiền két thực tế</div>
              <div style="display: flex; justify-content: space-between; margin-bottom: 0.25rem;">
                <span>(+) Tiền mặt đầu ca:</span>
                <span>{{ formatCurrency(displayedShift.tienDauCa) }}</span>
              </div>
              <div style="display: flex; justify-content: space-between; margin-bottom: 0.25rem;">
                <span>(+) Doanh thu tiền mặt POS:</span>
                <span>{{ formatCurrency(displayedShift.doanhThuTienMat) }}</span>
              </div>
              <div style="display: flex; justify-content: space-between; margin-bottom: 0.25rem;">
                <span>(+) Tổng thu khác trong ca:</span>
                <span>{{ formatCurrency(displayedShift.tongThuKhac) }}</span>
              </div>
              <div style="display: flex; justify-content: space-between; margin-bottom: 0.25rem;">
                <span>(-) Tổng chi khác trong ca:</span>
                <span>-{{ formatCurrency(displayedShift.tongChiTrongCa) }}</span>
              </div>
              <div style="display: flex; justify-content: space-between; font-weight: 800; border-top: 1px solid #000; padding-top: 0.25rem; margin-top: 0.25rem;">
                <span>TIỀN KÉT LÝ THUYẾT:</span>
                <span>{{ formatCurrency(displayedShift.tienCuoiCaHeThong) }}</span>
              </div>
              <div style="display: flex; justify-content: space-between; font-weight: 800; margin-top: 0.25rem;">
                <span>TIỀN KÉT ĐẾM THỰC TẾ:</span>
                <span>{{ formatCurrency(displayedShift.tienCuoiCaThucTe || tienThucTe) }}</span>
              </div>
              <div style="display: flex; justify-content: space-between; font-weight: 800; margin-top: 0.25rem;">
                <span>CHÊNH LỆCH KẾT:</span>
                <span>{{ formatCurrency(displayedShift.chenhLech || 0) }} ({{ (displayedShift.chenhLech || 0) === 0 ? 'Khớp 100%' : ((displayedShift.chenhLech || 0) > 0 ? 'Thừa' : 'Thiếu') }})</span>
              </div>
            </div>

            <div v-if="displayedShift.ghiChuBanGiao || ghiChuBanGiao" style="font-size: 0.8rem; margin-bottom: 1rem; background: #f8fafc; padding: 0.5rem; border-radius: 4px;">
              <strong>Ghi chú kết ca:</strong> {{ displayedShift.ghiChuBanGiao || ghiChuBanGiao }}
            </div>

            <div style="display: flex; justify-content: space-between; margin-top: 2rem; text-align: center; font-size: 0.8rem;">
              <div style="width: 45%;">
                <strong>Người bàn giao ca</strong>
                <p style="margin-top: 2.5rem; font-style: italic;">{{ displayedShift.tenNhanVien }}</p>
              </div>
              <div style="width: 45%;">
                <strong>Người nhận bàn giao</strong>
                <p style="margin-top: 2.5rem; font-style: italic;">{{ displayedShift.tenNhanVienNhanCa || 'Quản lý quầy' }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<style scoped>
.handover-page {
  padding: 1.5rem 2rem;
  background-color: #f8fafc;
  min-height: calc(100vh - 60px);
}

.handover-top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.25rem;
}

.page-title {
  font-size: 1.5rem;
  font-weight: 800;
  color: #0f172a;
  margin: 0;
}

.shift-badge-top {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background: #ffffff;
  border: 1px solid #e2e8f0;
  padding: 0.4rem 0.85rem;
  border-radius: 20px;
  font-size: 0.88rem;
}

.dot-live {
  width: 8px;
  height: 8px;
  background-color: #10b981;
  border-radius: 50%;
  box-shadow: 0 0 8px #10b981;
}

/* 4 Steps progress styling */
.steps-progress-card {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 1rem 2rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 1.5rem;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.step-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  opacity: 0.5;
  transition: opacity 0.2s ease;
}

.step-item.active, .step-item.completed {
  opacity: 1;
}

.step-circle {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #e2e8f0;
  color: #475569;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 0.9rem;
}

.step-item.active .step-circle {
  background: #ef4444;
  color: #ffffff;
}

.step-item.completed .step-circle {
  background: #10b981;
  color: #ffffff;
}

.step-title {
  font-weight: 700;
  font-size: 0.9rem;
  color: #1e293b;
}

.step-desc {
  font-size: 0.75rem;
  color: #64748b;
}

.step-line {
  flex-grow: 1;
  height: 2px;
  background: #e2e8f0;
  margin: 0 1rem;
}

/* Grid Layout */
.handover-grid {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 1.25rem;
}

.panel-card {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  margin-bottom: 1.25rem;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0,0,0,0.03);
}

.card-header {
  padding: 0.9rem 1.25rem;
  background: #ffffff;
  border-bottom: 1px solid #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-header-title {
  font-size: 0.85rem;
  font-weight: 800;
  color: #475569;
  letter-spacing: 0.5px;
}

.card-body {
  padding: 1.25rem;
}

.card-body.no-padding {
  padding: 0;
}

.grid-2col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.info-row {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.info-label {
  font-size: 0.8rem;
  color: #64748b;
}

.info-val {
  font-weight: 700;
  font-size: 0.92rem;
  color: #1e293b;
}

.highlight-red {
  color: #ef4444;
}

.status-pill {
  font-size: 0.75rem;
  font-weight: 700;
  padding: 0.25rem 0.65rem;
  border-radius: 12px;
}

.status-pill.active {
  background: #ecfdf5;
  color: #047857;
}

.status-pill.warning {
  background: #fffbeb;
  color: #b45309;
}

.revenue-summary-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
  margin-bottom: 1.25rem;
}

.rev-item {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.rev-label {
  font-size: 0.8rem;
  color: #64748b;
}

.rev-val {
  font-weight: 700;
  font-size: 1rem;
  color: #0f172a;
}

.comparison-row {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 0.85rem;
}

.comp-box {
  padding: 0.85rem;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.system-box {
  background: #eff6ff;
  border: 1px solid #bfdbfe;
}

.actual-box {
  background: #ecfdf5;
  border: 1px solid #a7f3d0;
}

.diff-box {
  background: #f8fafc;
  border: 1px solid #cbd5e1;
}

.diff-ok {
  background: #f0fdf4;
  border-color: #bbf7d0;
}

.diff-bad {
  background: #fef2f2;
  border-color: #fecaca;
}

.comp-title {
  font-size: 0.72rem;
  font-weight: 800;
  color: #64748b;
  letter-spacing: 0.5px;
}

.comp-amount {
  font-size: 1.15rem;
}

.text-blue { color: #2563eb; }
.text-green { color: #059669; }
.text-danger { color: #dc2626; }

.btn-manage-exp {
  background: #ef4444;
  color: white;
  border: none;
  padding: 0.4rem 0.85rem;
  border-radius: 8px;
  font-size: 0.8rem;
  font-weight: 700;
  cursor: pointer;
}

.empty-tx-box {
  padding: 2.5rem;
  text-align: center;
  color: #64748b;
  font-size: 0.9rem;
}

.sub-text {
  font-size: 0.78rem;
  color: #94a3b8;
  display: block;
  margin-top: 0.5rem;
}

.tx-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.85rem;
}

.tx-table th, .tx-table td {
  padding: 0.75rem 1rem;
  text-align: left;
  border-bottom: 1px solid #f1f5f9;
}

.tx-table th {
  background: #f8fafc;
  font-weight: 700;
  color: #475569;
}

.tx-badge {
  font-size: 0.72rem;
  font-weight: 700;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
}

.badge-in { background: #dcfce7; color: #15803d; }
.badge-out { background: #fee2e2; color: #b91c1c; }

/* Right Column Form */
.side-form-card .form-body {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.form-label {
  font-size: 0.78rem;
  font-weight: 800;
  color: #475569;
}

.input-actual-cash {
  width: 100%;
  padding: 0.65rem 2.8rem 0.65rem 0.85rem;
  font-weight: 700;
  font-size: 1.1rem;
  color: #2563eb;
  border: 1.5px solid #cbd5e1;
  border-radius: 8px;
}

.btn-calc-icon {
  position: absolute;
  right: 6px;
  background: #f1f5f9;
  border: none;
  padding: 0.35rem 0.5rem;
  border-radius: 6px;
  cursor: pointer;
}

.small-words {
  font-size: 0.78rem;
  color: #64748b;
  font-style: italic;
}

.form-select, .form-textarea {
  width: 100%;
  padding: 0.6rem 0.75rem;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 0.88rem;
  box-sizing: border-box;
}

.btn-submit-handover {
  background: #dc2626;
  color: white;
  border: none;
  padding: 0.8rem;
  border-radius: 10px;
  font-weight: 800;
  font-size: 0.92rem;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.25);
  margin-top: 0.5rem;
}

.btn-submit-handover:hover {
  background: #b91c1c;
}

.confirm-boxes-body {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.confirm-box {
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  padding: 0.75rem;
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.role-label {
  font-size: 0.75rem;
  color: #64748b;
}

.staff-name {
  font-size: 0.92rem;
  color: #0f172a;
}

.time-sub {
  font-size: 0.75rem;
  color: #94a3b8;
}

.btn-confirm-accept {
  background: #059669;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 8px;
  font-weight: 700;
  cursor: pointer;
  width: 100%;
}

.empty-shift-box {
  background: white;
  border-radius: 16px;
  padding: 3rem;
  text-align: center;
  border: 1px solid #e2e8f0;
  margin-top: 1rem;
}

.empty-icon {
  font-size: 3rem;
  margin-bottom: 0.5rem;
}

.btn-open-shift-action {
  background: #059669;
  color: white;
  border: none;
  padding: 0.75rem 1.5rem;
  border-radius: 10px;
  font-weight: 700;
  cursor: pointer;
  margin-top: 1rem;
}

.input-money-group {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  width: 100%;
}

.money-input {
  flex: 1;
  padding: 0.65rem 0.85rem;
  font-size: 1.05rem;
  font-weight: 700;
  color: #0f172a;
  border: 1.5px solid #cbd5e1;
  border-radius: 8px;
  outline: none;
}

.money-input:focus {
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.btn-count-denom {
  background: #eff6ff;
  color: #2563eb;
  border: 1px solid #bfdbfe;
  padding: 0.65rem 0.85rem;
  border-radius: 8px;
  font-weight: 700;
  font-size: 0.85rem;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s ease;
}

.btn-count-denom:hover {
  background: #dbeafe;
  border-color: #93c5fd;
}

.money-words-text {
  font-size: 0.825rem;
  color: #64748b;
  font-style: italic;
  display: block;
  margin-top: 0.25rem;
}
</style>
