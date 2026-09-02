<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import DenominationCounterModal from '../components/DenominationCounterModal.vue';
import { useAuthStore } from '../stores/auth';
import { numberToVietnameseWords } from '../utils/numberToWords';

const router = useRouter();
const authStore = useAuthStore();

const tienDauCa = ref(500000);
const ghiChuMoCa = ref('');
const showDenomModal = ref(false);
const loading = ref(false);
const activeShift = ref(null);

const staffName = computed(() => {
  return authStore.user?.hoTen || authStore.user?.tenDangNhap || 'Trần Thị Bình';
});

const todayDateFormatted = computed(() => {
  const d = new Date();
  const day = String(d.getDate()).padStart(2, '0');
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const year = d.getFullYear();
  return `${day}/${month}/${year}`;
});

const amountInWords = computed(() => {
  return numberToVietnameseWords(tienDauCa.value);
});

onMounted(async () => {
  if (!authStore.isAdmin) {
    alert('⚠️ Quyền truy cập bị từ chối: Tài khoản nhân viên không có quyền Mở ca bán hàng. Chức năng này chỉ dành riêng cho Quản trị viên (Admin)!');
    router.push('/admin/pos');
    return;
  }
  await checkActiveShift();
});

async function checkActiveShift() {
  try {
    const res = await fetch(`/api/ca-lam-viec/hien-tai?idNhanVien=${authStore.user?.id || 1}`);
    if (res.ok && res.status !== 204) {
      const data = await res.json();
      if (data && data.trangThai === 1) {
        activeShift.value = data;
      }
    }
  } catch (e) {
    console.error('Check active shift error:', e);
  }
}

function handleApplyDenom(total) {
  tienDauCa.value = total;
}

async function handleStartShift() {
  if (tienDauCa.value === null || tienDauCa.value < 0) {
    alert('Vui lòng nhập số tiền mặt thực tế hợp lệ!');
    return;
  }

  try {
    loading.value = true;
    const res = await fetch('/api/ca-lam-viec/mo-ca', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        idNhanVien: authStore.user?.id || 1,
        tienDauCa: tienDauCa.value,
        ghiChuMoCa: ghiChuMoCa.value.trim()
      })
    });

    if (res.ok) {
      alert('Đã mở ca bán hàng thành công! Hệ thống chuyển đến màn hình Bán hàng (POS).');
      router.push('/admin/pos');
    } else {
      alert('Không thể mở ca bán hàng. Vui lòng kiểm tra lại!');
    }
  } catch (e) {
    console.error(e);
    alert('Lỗi kết nối máy chủ!');
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <AdminLayout>
    <div class="open-shift-container">
      <div class="open-shift-header">
        <h1 class="page-title">
          <button class="btn-icon-back" @click="router.back()">
            <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M19 12H5M12 19l-7-7 7-7"/></svg>
          </button>
          Mở ca bán hàng
        </h1>
      </div>

      <div class="center-content">
        <!-- Main Card inspired by Image 3 -->
        <div class="card-open-shift">
          <div class="card-header-title">
            <h2>MỞ CA BÁN HÀNG - CA MỚI ({{ todayDateFormatted }})</h2>
            <p class="cashier-info">Thu ngân: <strong>{{ staffName }}</strong></p>
            <div class="warning-badge">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2"><path d="m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3Z"/><line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/></svg>
              <span>Kiểm kê kỹ tiền mặt thực tế trước khi mở ca</span>
            </div>
          </div>

          <div class="card-body-form">
            <!-- Already Active Shift Warning -->
            <div v-if="activeShift" class="active-shift-notice">
              <p>⚠️ Bạn đang có ca bán hàng <strong>{{ activeShift.maCa }}</strong> đang hoạt động từ {{ new Date(activeShift.thoiGianMo).toLocaleTimeString('vi-VN') }}.</p>
              <button class="btn-link-pos" @click="router.push('/admin/pos')">Chuyển đến màn hình POS ngay ➔</button>
            </div>

            <div class="form-group">
              <label class="form-label">NHẬP SỐ TIỀN MẶT CÓ TRONG KÉT ĐẦU CA <span class="required">*</span></label>
              <div class="input-with-calc">
                <input 
                  type="number" 
                  v-model.number="tienDauCa" 
                  class="input-cash" 
                  placeholder="0" 
                />
                <button 
                  type="button" 
                  class="btn-calc-denom" 
                  @click="showDenomModal = true" 
                  title="Đếm tiền theo mệnh giá"
                >
                  <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2"><rect x="2" y="6" width="20" height="12" rx="2"/><circle cx="12" cy="12" r="2"/></svg>
                </button>
              </div>
              <p class="words-interpretation">({{ amountInWords }})</p>
            </div>

            <div class="form-group">
              <label class="form-label">GHI CHÚ MỞ CA BÁN HÀNG</label>
              <textarea 
                v-model="ghiChuMoCa" 
                rows="3" 
                maxlength="200"
                class="input-textarea" 
                placeholder="Nhập ghi chú mở ca..."
              ></textarea>
            </div>

            <button 
              type="button" 
              class="btn-submit-start" 
              :disabled="loading" 
              @click="handleStartShift"
            >
              {{ loading ? 'ĐANG KHỞI TẠO...' : 'BẮT ĐẦU CA BÁN HÀNG' }}
            </button>
          </div>
        </div>
      </div>

      <!-- Denomination Modal -->
      <DenominationCounterModal 
        :show="showDenomModal" 
        :initialTotal="tienDauCa" 
        @close="showDenomModal = false" 
        @apply="handleApplyDenom" 
      />
    </div>
  </AdminLayout>
</template>

<style scoped>
.open-shift-container {
  padding: 1.5rem 2rem;
  background-color: #f8fafc;
  min-height: calc(100vh - 60px);
}

.open-shift-header {
  margin-bottom: 2rem;
}

.page-title {
  font-size: 1.5rem;
  font-weight: 800;
  color: #0f172a;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.btn-icon-back {
  background: none;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  padding: 0.4rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #475569;
}

.center-content {
  display: flex;
  justify-content: center;
  align-items: center;
  padding-top: 1rem;
}

.card-open-shift {
  background: #ffffff;
  width: 100%;
  max-width: 520px;
  border-radius: 20px;
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.08), 0 8px 10px -6px rgba(0, 0, 0, 0.01);
  border: 1px solid #e2e8f0;
  overflow: hidden;
}

.card-header-title {
  padding: 1.75rem 2rem 1.25rem;
  text-align: center;
  border-bottom: 1px solid #f1f5f9;
}

.card-header-title h2 {
  font-size: 1.2rem;
  font-weight: 800;
  color: #1e293b;
  margin: 0 0 0.5rem;
  letter-spacing: 0.5px;
}

.cashier-info {
  margin: 0 0 0.75rem;
  font-size: 0.92rem;
  color: #475569;
}

.warning-badge {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  font-size: 0.78rem;
  color: #ef4444;
  background: #fef2f2;
  padding: 0.3rem 0.75rem;
  border-radius: 20px;
  border: 1px solid #fecaca;
}

.card-body-form {
  padding: 1.75rem 2rem 2rem;
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.active-shift-notice {
  background: #fffbeb;
  border: 1px solid #fef3c7;
  padding: 0.85rem 1rem;
  border-radius: 12px;
  font-size: 0.88rem;
  color: #92400e;
}

.btn-link-pos {
  background: none;
  border: none;
  color: #d97706;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
  margin-top: 0.4rem;
  text-decoration: underline;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.form-label {
  font-size: 0.82rem;
  font-weight: 700;
  color: #334155;
  letter-spacing: 0.3px;
}

.required {
  color: #ef4444;
}

.input-with-calc {
  position: relative;
  display: flex;
  align-items: center;
}

.input-cash {
  width: 100%;
  padding: 0.75rem 3rem 0.75rem 1rem;
  font-size: 1.1rem;
  font-weight: 700;
  color: #0f172a;
  border: 1.5px solid #cbd5e1;
  border-radius: 10px;
  outline: none;
  transition: border-color 0.15s ease;
}

.input-cash:focus {
  border-color: #059669;
}

.btn-calc-denom {
  position: absolute;
  right: 8px;
  background: #f1f5f9;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #475569;
  transition: all 0.15s ease;
}

.btn-calc-denom:hover {
  background: #e2e8f0;
  color: #059669;
}

.words-interpretation {
  margin: 0.25rem 0 0;
  font-size: 0.82rem;
  color: #64748b;
  font-style: italic;
}

.input-textarea {
  width: 100%;
  padding: 0.75rem 1rem;
  border: 1.5px solid #cbd5e1;
  border-radius: 10px;
  font-size: 0.9rem;
  resize: vertical;
  outline: none;
  box-sizing: border-box;
}

.input-textarea:focus {
  border-color: #059669;
}

.btn-submit-start {
  background: #059669;
  color: #ffffff;
  border: none;
  padding: 0.9rem;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 800;
  letter-spacing: 0.5px;
  cursor: pointer;
  transition: background 0.15s ease, transform 0.1s ease;
  margin-top: 0.5rem;
  box-shadow: 0 4px 12px rgba(5, 150, 105, 0.25);
}

.btn-submit-start:hover {
  background: #047857;
  transform: translateY(-1px);
}

.btn-submit-start:disabled {
  background: #9ca3af;
  cursor: not-allowed;
  transform: none;
}
</style>
