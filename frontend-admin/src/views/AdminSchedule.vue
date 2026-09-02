<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import { useAuthStore } from '../stores/auth';

const router = useRouter();
const authStore = useAuthStore();

const currentDate = ref(new Date());
const selectedDayIndex = ref((new Date().getDay() + 6) % 7); // Monday = 0, Sunday = 6
const loading = ref(true);
const weekData = ref(null);

const dayNames = ['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN'];

function formatDateLocal(d) {
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

onMounted(async () => {
  await fetchWeekSchedule();
});

async function fetchWeekSchedule() {
  try {
    loading.value = true;
    const dateStr = formatDateLocal(currentDate.value);
    const res = await fetch(`/api/lich-lam-viec/tuan?idNhanVien=${authStore.user?.id || 1}&date=${dateStr}`);
    if (res.ok) {
      weekData.value = await res.json();
    }
  } catch (e) {
    console.error('Fetch week schedule error:', e);
  } finally {
    loading.value = false;
  }
}

function prevWeek() {
  const d = new Date(currentDate.value);
  d.setDate(d.getDate() - 7);
  currentDate.value = d;
  fetchWeekSchedule();
}

function nextWeek() {
  const d = new Date(currentDate.value);
  d.setDate(d.getDate() + 7);
  currentDate.value = d;
  fetchWeekSchedule();
}

function goToday() {
  currentDate.value = new Date();
  selectedDayIndex.value = (currentDate.value.getDay() + 6) % 7; // Monday index 0
  fetchWeekSchedule();
}

const formattedWeekHeader = computed(() => {
  const options = { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' };
  return currentDate.value.toLocaleDateString('vi-VN', options);
});

const weekDaysList = computed(() => {
  if (!weekData.value || !weekData.value.tuNgay) {
    // Fallback 7 days
    const monday = getMonday(currentDate.value);
    return Array.from({ length: 7 }, (_, i) => {
      const d = new Date(monday);
      d.setDate(d.getDate() + i);
      return {
        dateName: dayNames[i],
        dayNum: d.getDate(),
        fullDate: d,
        shift: null
      };
    });
  }

  const monday = new Date(weekData.value.tuNgay);
  const shifts = weekData.value.danhSachLich || [];

  return dayNames.map((name, i) => {
    const d = new Date(monday);
    d.setDate(d.getDate() + i);
    const dateStr = d.toISOString().split('T')[0];
    const match = shifts.find(s => s.ngayLamViec === dateStr);
    return {
      dateName: name,
      dayNum: d.getDate(),
      fullDate: d,
      shift: match
    };
  });
});

const selectedDayShift = computed(() => {
  return weekDaysList.value[selectedDayIndex.value]?.shift;
});

function getMonday(d) {
  const date = new Date(d);
  const day = date.getDay();
  const diff = date.getDate() - day + (day === 0 ? -6 : 1);
  return new Date(date.setDate(diff));
}
</script>

<template>
  <AdminLayout>
    <div class="schedule-page">
      <!-- Breadcrumb Header -->
      <div class="breadcrumb-bar">
        <span class="crumb-sub">Quản lý Lịch làm</span> / <span class="crumb-active">Lịch làm việc</span>
      </div>

      <!-- Main Schedule Card Container -->
      <div class="schedule-card-wrapper">
        <div class="schedule-top-row">
          <div>
            <h1 class="page-title">Lịch làm việc cá nhân</h1>
            <p class="page-subtitle">Theo dõi ca làm và lịch sử chấm công của bạn</p>
          </div>
          <button class="btn-today" @click="goToday">Hôm nay</button>
        </div>

        <!-- Week Navigation Header -->
        <div class="week-nav-bar">
          <button class="btn-nav-arrow" @click="prevWeek">‹</button>
          <div class="current-week-display">
            📅 {{ formattedWeekHeader }}
          </div>
          <button class="btn-nav-arrow" @click="nextWeek">›</button>
        </div>

        <!-- 7-Day Bar Pill Row inspired by Image 1 -->
        <div class="days-pill-row">
          <div 
            v-for="(dayItem, index) in weekDaysList" 
            :key="index"
            class="day-pill-item"
            :class="{ active: selectedDayIndex === index }"
            @click="selectedDayIndex = index"
          >
            <span class="day-name">{{ dayItem.dateName }}</span>
            <span class="day-num">{{ dayItem.dayNum }}</span>
          </div>
        </div>

        <!-- Content Row: Shift details + Sidebar -->
        <div class="content-row">
          <!-- Left Column: Shift details -->
          <div class="shift-details-col">
            <h3 class="section-title">Ca làm việc trong ngày</h3>

            <div v-if="!selectedDayShift || selectedDayShift.loaiCa === 'NGAY_NGHI'" class="empty-shift-state">
              <div class="empty-icon-box">📋</div>
              <p class="empty-text">Bạn không có ca làm việc nào trong ngày này.</p>
            </div>

            <div v-else class="shift-info-box" :class="selectedDayShift.loaiCa.toLowerCase()">
              <div class="shift-card-header">
                <span class="shift-type-badge">{{ selectedDayShift.tenCa }}</span>
                <span class="shift-time">{{ selectedDayShift.gioBatDau }} - {{ selectedDayShift.gioKetThuc }}</span>
              </div>
              <div class="shift-card-body">
                <p><strong>Thời lượng:</strong> {{ selectedDayShift.soGio }} giờ</p>
                <p><strong>Ghi chú:</strong> {{ selectedDayShift.ghiChu || 'Phân công ca làm việc tiêu chuẩn' }}</p>
              </div>
            </div>

            <!-- Legend for shift types -->
            <div class="legends-row">
              <span class="legend-title">Chú giải:</span>
              <span class="legend-item legend-sang"><span class="dot"></span> Ca sáng (08:00 – 12:00)</span>
              <span class="legend-item legend-chieu"><span class="dot"></span> Ca chiều (12:00 – 17:00)</span>
              <span class="legend-item legend-toi"><span class="dot"></span> Ca tối (17:00 – 22:00)</span>
              <span class="legend-item legend-nghi"><span class="dot"></span> Ngày nghỉ</span>
            </div>
          </div>

          <!-- Right Column: Sidebar Stats & Notice -->
          <div class="stats-sidebar-col">
            
            <!-- TỔNG QUAN NGÀY -->
            <div class="stats-card">
              <h4 class="card-title">Tổng quan ngày</h4>
              <div class="stat-line">
                <span class="stat-label">Tổng số ca hôm nay</span>
                <strong class="stat-val">{{ selectedDayShift && selectedDayShift.loaiCa !== 'NGAY_NGHI' ? '01 ca' : '00 ca' }}</strong>
              </div>
              <div class="stat-line">
                <span class="stat-label">Giờ làm việc dự kiến</span>
                <strong class="stat-val">{{ selectedDayShift ? selectedDayShift.soGio : 0 }}h</strong>
              </div>
              <div class="stat-line">
                <span class="stat-label">Định mức ca</span>
                <strong class="stat-val">4.0 giờ</strong>
              </div>
              <div class="progress-bar-wrapper">
                <div class="progress-label">
                  <span>Đã làm: {{ selectedDayShift ? selectedDayShift.soGio : 0 }}/4.0h</span>
                  <span>{{ selectedDayShift ? Math.min(100, Math.round((selectedDayShift.soGio / 4) * 100)) : 0 }}%</span>
                </div>
                <div class="progress-track">
                  <div 
                    class="progress-fill" 
                    :style="{ width: (selectedDayShift ? Math.min(100, Math.round((selectedDayShift.soGio / 4) * 100)) : 0) + '%' }"
                  ></div>
                </div>
              </div>
            </div>

            <!-- GHI CHÚ & QUY ĐỊNH -->
            <div class="notice-card">
              <h4 class="card-title">Ghi chú & Quy định</h4>
              <div class="notice-box">
                <span class="speaker-icon">📢</span>
                <p class="notice-text">
                  Hãy bàn giao đúng giờ quy định. Nhớ dọn dẹp vệ sinh khu vực làm việc và kiểm tra lại thiết bị điện trước khi về.
                </p>
              </div>
            </div>

          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<style scoped>
.schedule-page {
  padding: 1.5rem 2rem;
  background-color: #f8fafc;
  min-height: calc(100vh - 60px);
}

.breadcrumb-bar {
  font-size: 0.85rem;
  margin-bottom: 1.25rem;
}

.crumb-sub { color: #64748b; }
.crumb-active { color: #0f172a; font-weight: 700; }

.schedule-card-wrapper {
  background: #ffffff;
  border-radius: 20px;
  border: 1px solid #e2e8f0;
  padding: 1.75rem 2rem;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
}

.schedule-top-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1.5rem;
}

.page-title {
  font-size: 1.35rem;
  font-weight: 800;
  color: #0f172a;
  margin: 0 0 0.25rem;
}

.page-subtitle {
  font-size: 0.88rem;
  color: #64748b;
  margin: 0;
}

.btn-today {
  background: #fef2f2;
  color: #dc2626;
  border: 1px solid #fecaca;
  padding: 0.45rem 1rem;
  border-radius: 20px;
  font-weight: 700;
  font-size: 0.82rem;
  cursor: pointer;
}

.week-nav-bar {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
  color: #334155;
  font-weight: 700;
  font-size: 0.95rem;
}

.btn-nav-arrow {
  background: #ffffff;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-weight: bold;
}

/* 7 Day Pill Bar matching Image 1 */
.days-pill-row {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 0.75rem;
  margin-bottom: 2rem;
}

.day-pill-item {
  background: #ffffff;
  border: 1.5px solid #e2e8f0;
  border-radius: 14px;
  padding: 0.85rem 0.5rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.35rem;
  cursor: pointer;
  transition: all 0.15s ease;
}

.day-pill-item:hover {
  border-color: #cbd5e1;
}

.day-pill-item.active {
  background: #dc2626;
  border-color: #dc2626;
  color: #ffffff;
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.3);
}

.day-name {
  font-size: 0.78rem;
  font-weight: 700;
}

.day-num {
  font-size: 1.25rem;
  font-weight: 900;
}

/* Content layout */
.content-row {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 2rem;
}

.section-title {
  font-size: 0.95rem;
  font-weight: 800;
  color: #1e293b;
  margin: 0 0 1rem;
}

.empty-shift-state {
  border: 1.5px dashed #cbd5e1;
  border-radius: 16px;
  padding: 3.5rem 2rem;
  text-align: center;
  background: #fafafa;
}

.empty-icon-box {
  font-size: 2.5rem;
  margin-bottom: 0.75rem;
  opacity: 0.6;
}

.empty-text {
  font-size: 0.88rem;
  color: #64748b;
  margin: 0;
}

.shift-info-box {
  background: #ffffff;
  border: 1px solid #cbd5e1;
  border-radius: 14px;
  padding: 1.25rem;
  margin-bottom: 1.5rem;
}

.shift-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.85rem;
}

.shift-type-badge {
  font-weight: 800;
  font-size: 0.95rem;
  color: #0f172a;
}

.shift-time {
  font-weight: 700;
  color: #2563eb;
}

.legends-row {
  display: flex;
  align-items: center;
  gap: 1rem;
  font-size: 0.8rem;
  color: #64748b;
  margin-top: 2rem;
  flex-wrap: wrap;
}

.legend-title {
  font-weight: 700;
  color: #334155;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 0.35rem;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.legend-sang .dot { background: #3b82f6; }
.legend-chieu .dot { background: #f59e0b; }
.legend-toi .dot { background: #8b5cf6; }
.legend-nghi .dot { background: #9ca3af; }

/* Right Sidebar Stats & Notice */
.stats-sidebar-col {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.stats-card, .notice-card {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 1.25rem;
  box-shadow: 0 1px 3px rgba(0,0,0,0.02);
}

.card-title {
  font-size: 0.88rem;
  font-weight: 800;
  color: #1e293b;
  margin: 0 0 1rem;
}

.stat-line {
  display: flex;
  justify-content: space-between;
  font-size: 0.85rem;
  padding: 0.4rem 0;
  border-bottom: 1px solid #f1f5f9;
}

.stat-label { color: #64748b; }
.stat-val { color: #0f172a; }

.progress-bar-wrapper {
  margin-top: 1rem;
}

.progress-label {
  display: flex;
  justify-content: space-between;
  font-size: 0.78rem;
  color: #64748b;
  margin-bottom: 0.4rem;
}

.progress-track {
  height: 6px;
  background: #e2e8f0;
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: #059669;
  border-radius: 4px;
}

.notice-box {
  background: #fff5f5;
  border: 1px solid #fed7d7;
  border-radius: 12px;
  padding: 0.85rem;
  display: flex;
  gap: 0.6rem;
  align-items: flex-start;
}

.speaker-icon {
  font-size: 1.1rem;
}

.notice-text {
  margin: 0;
  font-size: 0.82rem;
  color: #9b2c2c;
  line-height: 1.4;
}
</style>
