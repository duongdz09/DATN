<script setup>
import { ref } from 'vue';
import { numberToVietnameseWords } from '../utils/numberToWords';

const props = defineProps({
  show: Boolean,
  idCaLamViec: Number
});

const emit = defineEmits(['close', 'submitted']);

const loaiGiaoDich = ref(2); // 1: Thu, 2: Chi
const soTien = ref(0);
const lyDo = ref('');
const loading = ref(false);

function formatCurrency(val) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val || 0);
}

async function handleSubmit() {
  if (!soTien.value || soTien.value <= 0) {
    alert('Vui lòng nhập số tiền hợp lệ (> 0đ)!');
    return;
  }
  if (!lyDo.value.trim()) {
    alert('Vui lòng nhập lý do thu/chi!');
    return;
  }

  try {
    loading.value = true;
    const response = await fetch('/api/ca-lam-viec/thu-chi', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        idCaLamViec: props.idCaLamViec,
        loaiGiaoDich: loaiGiaoDich.value,
        soTien: soTien.value,
        lyDo: lyDo.value.trim()
      })
    });

    if (response.ok) {
      alert('Đã ghi nhận phiếu ' + (loaiGiaoDich.value === 1 ? 'Thu' : 'Chi') + ' phát sinh thành công!');
      soTien.value = 0;
      lyDo.value = '';
      emit('submitted');
      emit('close');
    } else {
      alert('Ghi nhận thất bại!');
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
  <div v-if="show" class="modal-overlay" @click.self="emit('close')">
    <div class="modal-card">
      <div class="modal-header">
        <h3 class="modal-title">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M12 2v20M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" />
          </svg>
          Ghi nhận Thu / Chi phát sinh trong ca
        </h3>
        <button class="btn-close" @click="emit('close')">✕</button>
      </div>

      <div class="modal-body">
        <div class="form-group">
          <label class="form-label">Loại phiếu phát sinh:</label>
          <div class="type-selector">
            <label class="type-btn" :class="{ active: loaiGiaoDich === 1 }">
              <input type="radio" :value="1" v-model="loaiGiaoDich" />
              🟢 Phiếu Thu phát sinh
            </label>
            <label class="type-btn" :class="{ active: loaiGiaoDich === 2 }">
              <input type="radio" :value="2" v-model="loaiGiaoDich" />
              🔴 Phiếu Chi phát sinh
            </label>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">Số tiền (VNĐ) <span class="required">*</span></label>
          <input type="number" min="0" step="1000" v-model.number="soTien" class="form-input" placeholder="Nhập số tiền..." />
          <span class="amount-words" v-if="soTien > 0">Bằng chữ: <em>{{ numberToVietnameseWords(soTien) }}</em></span>
        </div>

        <div class="form-group">
          <label class="form-label">Lý do thu / chi <span class="required">*</span></label>
          <textarea v-model="lyDo" rows="3" class="form-textarea" placeholder="Ví dụ: Nộp thêm tiền lẻ đầu ca, Mua văn phòng phẩm, Chi trả tiền vệ sinh..."></textarea>
        </div>
      </div>

      <div class="modal-footer">
        <button class="btn-outline" @click="emit('close')">Hủy</button>
        <button class="btn-primary" :disabled="loading" @click="handleSubmit">
          {{ loading ? 'Đang lưu...' : 'Xác nhận ghi nhận' }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background-color: rgba(15, 23, 42, 0.6);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.modal-card {
  background: #ffffff;
  width: 90%;
  max-width: 480px;
  border-radius: 16px;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.modal-header {
  padding: 1.2rem 1.5rem;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #f8fafc;
}

.modal-title {
  margin: 0;
  font-size: 1.05rem;
  font-weight: 700;
  color: #1e293b;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.btn-close {
  background: none;
  border: none;
  font-size: 1.2rem;
  cursor: pointer;
  color: #64748b;
}

.modal-body {
  padding: 1.25rem 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.form-label {
  font-size: 0.88rem;
  font-weight: 600;
  color: #334155;
}

.required {
  color: #ef4444;
}

.type-selector {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.5rem;
}

.type-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.4rem;
  padding: 0.6rem;
  border: 1.5px solid #e2e8f0;
  border-radius: 8px;
  cursor: pointer;
  font-size: 0.85rem;
  font-weight: 600;
  color: #475569;
  transition: all 0.15s ease;
}

.type-btn input {
  display: none;
}

.type-btn.active {
  border-color: #2563eb;
  background: #eff6ff;
  color: #1d4ed8;
}

.form-input, .form-textarea {
  width: 100%;
  padding: 0.6rem 0.8rem;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 0.9rem;
  box-sizing: border-box;
}

.amount-words {
  font-size: 0.82rem;
  color: #059669;
}

.modal-footer {
  padding: 1rem 1.5rem;
  border-top: 1px solid #e2e8f0;
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
  background: #f8fafc;
}

.btn-primary {
  background: #2563eb;
  color: white;
  border: none;
  padding: 0.55rem 1.2rem;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
}

.btn-primary:hover {
  background: #1d4ed8;
}

.btn-outline {
  background: white;
  border: 1px solid #cbd5e1;
  padding: 0.55rem 1rem;
  border-radius: 8px;
  cursor: pointer;
}
</style>
