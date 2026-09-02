<script setup>
import { ref, computed, watch } from 'vue';
import { numberToVietnameseWords } from '../utils/numberToWords';

const props = defineProps({
  show: Boolean,
  initialTotal: Number
});

const emit = defineEmits(['close', 'apply']);

const denominations = ref([
  { value: 500000, label: '500.000 đ', count: 0 },
  { value: 200000, label: '200.000 đ', count: 0 },
  { value: 100000, label: '100.000 đ', count: 0 },
  { value: 50000, label: '50.000 đ', count: 0 },
  { value: 20000, label: '20.000 đ', count: 0 },
  { value: 10000, label: '10.000 đ', count: 0 },
  { value: 5000, label: '5.000 đ', count: 0 },
  { value: 2000, label: '2.000 đ', count: 0 },
  { value: 1000, label: '1.000 đ', count: 0 }
]);

watch(() => props.show, (newVal) => {
  if (newVal) {
    autoBreakdown(props.initialTotal || 0);
  }
}, { immediate: true });

function autoBreakdown(targetAmount) {
  let remaining = Math.max(0, targetAmount || 0);
  denominations.value.forEach(item => {
    if (remaining >= item.value) {
      const cnt = Math.floor(remaining / item.value);
      item.count = cnt;
      remaining -= cnt * item.value;
    } else {
      item.count = 0;
    }
  });
}

const calculatedTotal = computed(() => {
  return denominations.value.reduce((sum, item) => sum + (item.value * (parseInt(item.count) || 0)), 0);
});

const totalInWords = computed(() => {
  return numberToVietnameseWords(calculatedTotal.value);
});

function formatCurrency(val) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val || 0);
}

function preventInvalidMoneyKeys(e) {
  if (['-', 'e', 'E', '+'].includes(e.key)) {
    e.preventDefault();
  }
}

function sanitizeCount(item) {
  if (item && (item.count === null || item.count === undefined || item.count < 0)) {
    item.count = 0;
  }
}

function resetCounts() {
  denominations.value.forEach(item => item.count = 0);
}

function handleApply() {
  emit('apply', calculatedTotal.value);
  emit('close');
}
</script>

<template>
  <div v-if="show" class="modal-overlay" @click.self="emit('close')">
    <div class="modal-card denomination-modal">
      <div class="modal-header">
        <h3 class="modal-title">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <rect x="2" y="6" width="20" height="12" rx="2" />
            <circle cx="12" cy="12" r="2" />
            <path d="M6 12h.01M18 12h.01" />
          </svg>
          Bảng kiểm đếm tiền mặt theo mệnh giá
        </h3>
        <button class="btn-close" @click="emit('close')">✕</button>
      </div>

      <div class="modal-body">
        <p class="guide-text">Nhập số tờ tiền tương ứng với từng mệnh giá trong két để hệ thống tự động cộng tổng:</p>
        
        <div class="denominations-grid">
          <div v-for="item in denominations" :key="item.value" class="denom-item">
            <span class="denom-label">{{ item.label }}</span>
            <div class="denom-input-group">
              <button class="btn-qty" @click="item.count = Math.max(0, (parseInt(item.count) || 0) - 1)">-</button>
              <input 
                type="number" 
                min="0" 
                v-model.number="item.count" 
                @keydown="preventInvalidMoneyKeys"
                @input="sanitizeCount(item)"
                class="denom-input" 
                placeholder="0" 
              />
              <button class="btn-qty" @click="item.count = (parseInt(item.count) || 0) + 1">+</button>
            </div>
            <span class="denom-sum">{{ formatCurrency(item.value * (parseInt(item.count) || 0)) }}</span>
          </div>
        </div>

        <div class="denom-total-box">
          <div class="total-row">
            <span>Tổng tiền đếm được:</span>
            <strong class="total-amount">{{ formatCurrency(calculatedTotal) }}</strong>
          </div>
          <div class="words-row">
            <span>(Bằng chữ: <em>{{ totalInWords }}</em>)</span>
          </div>
        </div>
      </div>

      <div class="modal-footer">
        <button class="btn-secondary" @click="resetCounts">Xóa hết</button>
        <div style="display: flex; gap: 0.5rem;">
          <button class="btn-outline" @click="emit('close')">Hủy</button>
          <button class="btn-primary" @click="handleApply">Áp dụng vào tổng tiền</button>
        </div>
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

.modal-card.denomination-modal {
  background: #ffffff;
  width: 90%;
  max-width: 580px;
  border-radius: 16px;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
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
  font-size: 1.1rem;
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
}

.guide-text {
  font-size: 0.88rem;
  color: #64748b;
  margin-top: 0;
  margin-bottom: 1rem;
}

.denominations-grid {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  max-height: 280px;
  overflow-y: auto;
  padding-right: 0.5rem;
}

.denom-item {
  display: grid;
  grid-template-columns: 100px 1fr 120px;
  align-items: center;
  gap: 1rem;
  padding: 0.4rem 0.6rem;
  background: #f8fafc;
  border-radius: 8px;
  border: 1px solid #f1f5f9;
}

.denom-label {
  font-weight: 600;
  font-size: 0.9rem;
  color: #1e293b;
}

.denom-input-group {
  display: flex;
  align-items: center;
}

.btn-qty {
  width: 28px;
  height: 28px;
  border: 1px solid #cbd5e1;
  background: #ffffff;
  border-radius: 4px;
  cursor: pointer;
  font-weight: bold;
}

.denom-input {
  width: 60px;
  text-align: center;
  border: 1px solid #cbd5e1;
  padding: 0.25rem;
  margin: 0 0.25rem;
  border-radius: 4px;
  font-weight: 600;
}

.denom-sum {
  text-align: right;
  font-weight: 700;
  font-size: 0.9rem;
  color: #059669;
}

.denom-total-box {
  margin-top: 1.2rem;
  padding: 1rem;
  background: #f0fdf4;
  border: 1px solid #bbf7d0;
  border-radius: 12px;
}

.total-row {
  display: flex;
  justify-content: space-between;
  font-size: 1rem;
  color: #166534;
}

.total-amount {
  font-size: 1.25rem;
  color: #15803d;
}

.words-row {
  margin-top: 0.35rem;
  font-size: 0.85rem;
  color: #166534;
}

.modal-footer {
  padding: 1rem 1.5rem;
  border-top: 1px solid #e2e8f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #f8fafc;
}

.btn-primary {
  background: #059669;
  color: white;
  border: none;
  padding: 0.55rem 1.2rem;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
}

.btn-primary:hover {
  background: #047857;
}

.btn-outline {
  background: white;
  border: 1px solid #cbd5e1;
  padding: 0.55rem 1rem;
  border-radius: 8px;
  cursor: pointer;
}

.btn-secondary {
  background: #f1f5f9;
  border: 1px solid #cbd5e1;
  padding: 0.55rem 1rem;
  border-radius: 8px;
  cursor: pointer;
  color: #475569;
}
</style>
