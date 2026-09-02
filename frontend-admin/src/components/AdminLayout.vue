<template>
  <div class="admin-layout">
    <!-- Sidebar -->
    <aside :class="['admin-sidebar', { collapsed: isSidebarCollapsed }]">
      <div class="sidebar-brand" style="padding: 0 1.25rem;">
        <div v-if="isSidebarCollapsed" style="display: flex; align-items: center; justify-content: center; width: 100%;">
          <img src="/logoXoaNen.png" alt="Logo" style="width: 32px; height: 32px; object-fit: cover; object-position: left; filter: drop-shadow(0 2px 4px rgba(0,0,0,0.05));" />
        </div>
        <div v-else style="display: flex; align-items: center; gap: 0.5rem; width: 100%;">
          <img src="/logoXoaNen.png" alt="GOFIT Logo" style="height: 40px; max-width: 170px; object-fit: contain;" />
        </div>
      </div>

      <nav class="sidebar-menu">
        <!-- Group 1: BÁN HÀNG & ĐƠN HÀNG -->
        <div class="menu-group">
          <div class="menu-group-title" v-if="!isSidebarCollapsed">Bán hàng & Đơn hàng</div>
          <router-link v-if="authStore.isAdmin" to="/admin" class="menu-item" exact-active-class="active">
            <span class="menu-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z" />
                <polyline points="9 22 9 12 15 12 15 22" />
              </svg>
            </span>
            <span class="menu-text" v-if="!isSidebarCollapsed">Tổng quan</span>
          </router-link>
          <router-link to="/admin/pos" class="menu-item" active-class="active">
            <span class="menu-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <rect width="20" height="14" x="2" y="5" rx="2" />
                <line x1="2" x2="22" y1="10" y2="10" />
              </svg>
            </span>
            <span class="menu-text" v-if="!isSidebarCollapsed">Bán hàng (POS)</span>
          </router-link>
          <router-link to="/admin/orders" class="menu-item" active-class="active">
            <span class="menu-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="8" cy="21" r="1" />
                <circle cx="19" cy="21" r="1" />
                <path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12" />
              </svg>
            </span>
            <span class="menu-text" v-if="!isSidebarCollapsed">Đơn hàng</span>
          </router-link>
          <router-link to="/admin/invoices" class="menu-item" active-class="active">
            <span class="menu-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M15 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7Z" />
                <path d="M14 2v4a2 2 0 0 0 2 2h4" />
                <path d="M10 9H8" />
                <path d="M16 13H8" />
                <path d="M16 17H8" />
              </svg>
            </span>
            <span class="menu-text" v-if="!isSidebarCollapsed">Hóa đơn</span>
          </router-link>
        </div>

        <!-- Group: QUẢN LÝ CA BÁN HÀNG (CHỈ DÀNH CHO ADMIN) -->
        <div v-if="authStore.isAdmin" class="menu-group">
          <div class="menu-group-title" v-if="!isSidebarCollapsed">Quản lý Ca Bán Hàng</div>
          <router-link to="/admin/shift-handover" class="menu-item" active-class="active">
            <span class="menu-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <circle cx="12" cy="12" r="10"/>
                <polyline points="12 6 12 12 16 14"/>
              </svg>
            </span>
            <span class="menu-text" v-if="!isSidebarCollapsed">Ca bán hàng</span>
          </router-link>
        </div>

        <!-- Group 2: SẢN PHẨM & KHUYẾN MÃI -->
        <div class="menu-group">
          <div class="menu-group-title" v-if="!isSidebarCollapsed">Sản phẩm & Khuyến mãi</div>
          <router-link to="/admin/products" class="menu-item" active-class="active">
            <span class="menu-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M21 8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16Z" />
                <path d="m12 22 8-4.5V9.5L12 14l-8-4.5v8Z" />
                <path d="m12 14 8-4.5-8-4.5L4 9.5Z" />
              </svg>
            </span>
            <span class="menu-text" v-if="!isSidebarCollapsed">Sản phẩm</span>
          </router-link>
          <router-link v-if="authStore.isAdmin" to="/admin/attributes" class="menu-item" active-class="active">
            <span class="menu-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="4" x2="4" y1="21" y2="14" />
                <line x1="4" x2="4" y1="10" y2="3" />
                <line x1="12" x2="12" y1="21" y2="12" />
                <line x1="12" x2="12" y1="8" y2="3" />
                <line x1="20" x2="20" y1="21" y2="16" />
                <line x1="20" x2="20" y1="12" y2="3" />
                <line x1="2" x2="6" y1="14" y2="14" />
                <line x1="10" x2="14" y1="8" y2="8" />
                <line x1="18" x2="22" y1="16" y2="16" />
              </svg>
            </span>
            <span class="menu-text" v-if="!isSidebarCollapsed">Thuộc tính</span>
          </router-link>
          <router-link v-if="authStore.isAdmin" to="/admin/promotions" class="menu-item" active-class="active">
            <span class="menu-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M12 2H2v10l9.29 9.29c.94.94 2.48.94 3.42 0l5.58-5.58c.94-.94.94-2.48 0-3.42L12 2Z" />
                <path d="M7 7h.01" />
              </svg>
            </span>
            <span class="menu-text" v-if="!isSidebarCollapsed">% Giảm giá</span>
          </router-link>
          <router-link v-if="authStore.isAdmin" to="/admin/vouchers" class="menu-item" active-class="active">
            <span class="menu-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M2 9a3 3 0 0 1 0 6v2a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-2a3 3 0 0 1 0-6V7a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2Z" />
                <path d="M13 5v14" />
              </svg>
            </span>
            <span class="menu-text" v-if="!isSidebarCollapsed">Mã giảm giá</span>
          </router-link>
          <router-link to="/admin/reviews" class="menu-item" active-class="active">
            <span class="menu-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2" />
              </svg>
            </span>
            <span class="menu-text" v-if="!isSidebarCollapsed">Quản lý đánh giá</span>
          </router-link>
        </div>

        <!-- Group 3: QUẢN LÝ KHÁCH HÀNG -->
        <div class="menu-group">
          <div class="menu-group-title" v-if="!isSidebarCollapsed">Khách hàng & Chat</div>
          <router-link to="/admin/customers" class="menu-item" active-class="active">
            <span class="menu-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
                <circle cx="9" cy="7" r="4" />
                <path d="M22 21v-2a4 4 0 0 0-3-3.87" />
                <path d="M16 3.13a4 4 0 0 1 0 7.75" />
              </svg>
            </span>
            <span class="menu-text" v-if="!isSidebarCollapsed">Khách hàng</span>
          </router-link>
          <router-link to="/admin/chat" class="menu-item" active-class="active">
            <span class="menu-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
              </svg>
            </span>
            <span class="menu-text" v-if="!isSidebarCollapsed">Hỗ trợ chat</span>
          </router-link>
        </div>

        <!-- Group 4: HỆ THỐNG & BÁO CÁO -->
        <div class="menu-group">
          <div class="menu-group-title" v-if="!isSidebarCollapsed">Hệ thống & Báo cáo</div>
          <router-link v-if="authStore.isAdmin" to="/admin/staffs" class="menu-item" active-class="active">
            <span class="menu-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2" />
                <circle cx="12" cy="7" r="4" />
              </svg>
            </span>
            <span class="menu-text" v-if="!isSidebarCollapsed">Nhân viên</span>
          </router-link>
          <router-link v-if="authStore.isAdmin" to="/admin/analytics" class="menu-item" active-class="active">
            <span class="menu-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="18" x2="18" y1="20" y2="10" />
                <line x1="12" x2="12" y1="20" y2="4" />
                <line x1="6" x2="6" y1="20" y2="14" />
              </svg>
            </span>
            <span class="menu-text" v-if="!isSidebarCollapsed">Thống kê</span>
          </router-link>
        </div>
      </nav>
    </aside>

    <!-- Main Section -->
    <div class="admin-main">
      <!-- Header -->
      <header class="admin-header">
        <div class="header-left">
          <button class="toggle-btn" @click="toggleSidebar">
            <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="3" y1="12" x2="21" y2="12" />
              <line x1="3" y1="6" x2="21" y2="6" />
              <line x1="3" y1="18" x2="21" y2="18" />
            </svg>
          </button>
          
          <!-- Only show the hamburger menu toggle button in header, brand is handled in sidebar -->
        </div>

        <div class="header-actions">
          <!-- Shift Status Pill Badge (Chỉ Admin mới có quyền bấm vào chuyển trang) -->
          <router-link 
            v-if="authStore.isAdmin"
            :to="activeShiftInfo ? '/admin/shift-handover' : '/admin/open-shift'" 
            class="top-shift-pill-badge"
            :class="activeShiftInfo ? 'pill-active' : 'pill-inactive'"
            :title="activeShiftInfo ? 'Xem chi tiết và đóng ca bán hàng' : 'Bấm để mở ca bán hàng'"
          >
            <span class="pill-dot"></span>
            <span class="pill-text">{{ activeShiftInfo ? ('Ca bán hàng (' + activeShiftInfo.maCa + ')') : 'Chưa mở ca bán hàng' }}</span>
          </router-link>
          <div 
            v-else 
            class="top-shift-pill-badge" 
            :class="activeShiftInfo ? 'pill-active' : 'pill-inactive'"
            :title="activeShiftInfo ? ('Đang trong ca làm việc: ' + activeShiftInfo.maCa) : 'Chưa có ca làm việc hoạt động'"
            style="cursor: default;"
          >
            <span class="pill-dot"></span>
            <span class="pill-text">{{ activeShiftInfo ? ('Ca bán hàng (' + activeShiftInfo.maCa + ')') : 'Chưa mở ca bán hàng' }}</span>
          </div>

          <div class="noti-badge-wrapper">
            <span class="noti-icon">🔔</span>
            <span class="noti-dot"></span>
          </div>
          
          <div class="admin-profile">
            <div class="profile-avatar">
              <svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor">
                <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z" />
              </svg>
            </div>
            <div class="profile-info-block">
              <span class="profile-name">{{ authStore.user?.hoTen || 'Quản trị viên' }}</span>
              <span :class="['profile-role-badge', authStore.isAdmin ? 'role-admin' : 'role-staff']">
                {{ authStore.isAdmin ? 'Quản trị' : 'Nhân viên' }}
              </span>
            </div>
            <button type="button" class="btn-logout-header" @click="handleLogout" title="Đăng xuất khỏi hệ thống">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/></svg>
            </button>
          </div>
        </div>
      </header>

      <!-- Content -->
      <div class="admin-content-area">
        <slot></slot>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../stores/auth';

const router = useRouter();
const authStore = useAuthStore();

const isSidebarCollapsed = ref(false);
const activeShiftInfo = ref(null);

function toggleSidebar() {
  isSidebarCollapsed.value = !isSidebarCollapsed.value;
}

async function checkShiftStatus() {
  try {
    const res = await fetch(`/api/ca-lam-viec/hien-tai?idNhanVien=${authStore.user?.id || 1}`);
    if (res.ok && res.status !== 204) {
      activeShiftInfo.value = await res.json();
    } else {
      activeShiftInfo.value = null;
    }
  } catch (e) {
    activeShiftInfo.value = null;
  }
}

function handleLogout() {
  if (confirm('Bạn có chắc chắn muốn đăng xuất khỏi hệ thống?')) {
    authStore.logout();
    router.push('/login');
  }
}



// Override body background on mount to prevent black theme leaks
onMounted(() => {
  document.body.style.backgroundColor = '#f8f9fc';
  document.body.style.color = '#1e293b';
  checkShiftStatus();
});

onUnmounted(() => {
  document.body.style.backgroundColor = '';
  document.body.style.color = '';
});
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@300;400;500;600;700;800&display=swap');

.admin-layout {
  /* Force clean light theme variables in admin sub-tree */
  --bg-primary: #f8fafc;
  --bg-secondary: #ffffff;
  --bg-tertiary: #f8fafc;
  --accent-color: #2563eb; /* Modern Blue */
  --accent-hover: #1d4ed8;
  --text-primary: #0f172a; /* Slate 900 */
  --text-secondary: #475569; /* Slate 600 */
  --text-muted: #94a3b8; /* Slate 400 */
  --glass-bg: rgba(255, 255, 255, 0.85);
  --glass-border: #e2e8f0;
  --glass-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.05), 0 1px 2px -1px rgba(0, 0, 0, 0.05);

  display: flex;
  min-height: 100vh;
  width: 100vw;
  background-color: var(--bg-primary);
  color: var(--text-primary);
  font-family: 'Plus Jakarta Sans', system-ui, -apple-system, sans-serif;
  -webkit-font-smoothing: antialiased;
}

/* Sidebar styling */
.admin-sidebar {
  width: 260px;
  background-color: #ffffff;
  border-right: 1px solid #e2e8f0;
  display: flex;
  flex-direction: column;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  flex-shrink: 0;
  z-index: 100;
}

.admin-sidebar.collapsed {
  width: 80px;
}

.sidebar-brand {
  height: 70px;
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 0 1.5rem;
  border-bottom: 1px solid #e2e8f0;
}

.admin-sidebar.collapsed .sidebar-brand {
  padding: 0;
  justify-content: center;
}

.brand-logo-box {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.25);
}

.brand-text {
  font-weight: 800;
  font-size: 1.25rem;
  color: #0f172a;
  letter-spacing: -0.5px;
}

.sidebar-menu {
  display: flex;
  flex-direction: column;
  padding: 1.5rem 0.75rem;
  gap: 1.25rem;
  overflow-y: auto;
}

.menu-group {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.menu-group-title {
  font-size: 0.65rem;
  font-weight: 700;
  color: #94a3b8;
  text-transform: uppercase;
  letter-spacing: 0.8px;
  padding: 0 0.75rem;
  margin-bottom: 0.4rem;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 0.85rem;
  padding: 0.65rem 0.85rem;
  border-radius: 8px;
  color: #52525b; /* Zinc 600 */
  font-weight: 500;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  font-size: 0.88rem;
  position: relative;
}

.admin-sidebar.collapsed .menu-item {
  justify-content: center;
  padding: 0.65rem;
}

.menu-icon {
  width: 20px;
  height: 20px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.2s ease;
  flex-shrink: 0;
}

.menu-item:hover {
  background-color: #f4f4f5;
  color: #09090b;
}

.admin-sidebar.collapsed .menu-item:hover {
  transform: none;
}

.menu-item:hover .menu-icon {
  transform: scale(1.1);
}

.menu-item.active {
  background-color: #eff6ff;
  color: #2563eb;
  font-weight: 600;
}

.menu-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 20%;
  height: 60%;
  width: 3px;
  background-color: #2563eb;
  border-radius: 0 4px 4px 0;
}

/* Main Area styling */
.admin-main {
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  overflow-x: hidden;
}

.admin-header {
  height: 70px;
  background-color: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  align-items: center;
  padding: 0 2rem;
  justify-content: space-between;
  position: sticky;
  top: 0;
  z-index: 90;
}

.toggle-btn {
  background: transparent;
  color: #64748b;
  border: none;
  cursor: pointer;
  outline: none;
  padding: 8px;
  border-radius: 8px;
  transition: background-color 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.toggle-btn:hover {
  background-color: #f1f5f9;
  color: #0f172a;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 1.25rem;
}

.header-logo-container {
  display: flex;
  align-items: center;
  gap: 0.8rem;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.noti-badge-wrapper {
  position: relative;
  cursor: pointer;
  font-size: 1.25rem;
  color: #64748b;
  padding: 8px;
  border-radius: 8px;
  transition: background-color 0.2s, color 0.2s;
}

.noti-badge-wrapper:hover {
  background-color: #f1f5f9;
  color: #0f172a;
}

.noti-dot {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 8px;
  height: 8px;
  background-color: #ef4444;
  border-radius: 50%;
  border: 2px solid white;
}

.admin-profile {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 10px;
  transition: background-color 0.2s;
}

.admin-profile:hover {
  background-color: #f1f5f9;
}

.profile-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.2);
  border: 2px solid #e2e8f0;
}

.profile-name {
  font-size: 0.9rem;
  font-weight: 600;
  color: #0f172a;
}

.admin-content-area {
  padding: 2rem;
  flex-grow: 1;
}

/* Custom Scrollbar for sidebar and scroll areas */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background: transparent;
}

::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}

/* Demo Role Switcher styling */
.test-role-switcher {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background-color: #f1f5f9;
  padding: 0.4rem 0.75rem;
  border-radius: 8px;
  border: 1px solid #cbd5e1;
}

.switcher-lbl {
  font-size: 0.72rem;
  font-weight: 700;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.3px;
}

.test-role-select {
  border: none;
  background: transparent;
  font-size: 0.8rem;
  font-weight: 700;
  color: #0f172a;
  outline: none;
  cursor: pointer;
}

.profile-info-block {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 0.15rem;
}

.profile-role-badge {
  font-size: 0.62rem;
  font-weight: 800;
  padding: 0.05rem 0.35rem;
  border-radius: 4px;
  text-transform: uppercase;
}

.profile-role-badge.role-admin {
  background-color: rgba(239, 68, 68, 0.08);
  color: #ef4444;
  border: 1px solid rgba(239, 68, 68, 0.2);
}

.profile-role-badge.role-staff {
  background-color: rgba(245, 158, 11, 0.08);
  color: #f59e0b;
  border: 1px solid rgba(245, 158, 11, 0.2);
}
</style>

<style>
/* CSS overrides to modernize the tables, panels, cards, and pages inside the Admin sub-tree */
.admin-layout .panel {
  background-color: #ffffff !important;
  border: 1px solid #e2e8f0 !important;
  border-radius: 16px !important;
  padding: 1.75rem !important;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.05), 0 1px 2px -1px rgba(0, 0, 0, 0.05) !important;
}

.admin-layout .admin-table {
  width: 100%;
  border-collapse: collapse;
}

.admin-layout .admin-table th {
  background-color: #f8fafc !important;
  color: #475569 !important;
  font-weight: 700 !important;
  text-transform: uppercase !important;
  font-size: 0.72rem !important;
  letter-spacing: 0.6px !important;
  padding: 0.85rem 1.25rem !important;
  border-bottom: 1px solid #e2e8f0 !important;
}

.admin-layout .admin-table td {
  padding: 0.95rem 1.25rem !important;
  border-bottom: 1px solid #f1f5f9 !important;
  color: #334155 !important;
  font-size: 0.88rem !important;
}

.admin-layout .admin-table tbody tr:hover {
  background-color: #f8fafc !important;
}

.admin-layout .page-title {
  font-size: 1.75rem !important;
  font-weight: 800 !important;
  color: #0f172a !important;
  letter-spacing: -0.025em !important;
}

.admin-layout .page-subtitle {
  font-size: 0.875rem !important;
  color: #64748b !important;
}

/* Modern status badges */
.admin-layout .status-badge {
  font-size: 0.72rem !important;
  font-weight: 600 !important;
  padding: 0.25rem 0.65rem !important;
  border-radius: 9999px !important;
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  text-transform: capitalize !important;
  letter-spacing: normal !important;
  border: 1px solid transparent !important;
}

.admin-layout .status-badge.completed,
.admin-layout .status-badge.active,
.admin-layout .status-badge.paid,
.admin-layout .status-badge.success {
  background-color: #f0fdf4 !important;
  color: #166534 !important;
  border-color: #bbf7d0 !important;
}

.admin-layout .status-badge.pending,
.admin-layout .status-badge.warning {
  background-color: #fef9c3 !important;
  color: #854d0e !important;
  border-color: #fef08a !important;
}

.admin-layout .status-badge.cancelled,
.admin-layout .status-badge.error,
.admin-layout .status-badge.deleted {
  background-color: #fef2f2 !important;
  color: #991b1b !important;
  border-color: #fca5a5 !important;
}

.admin-layout .status-badge.confirmed,
.admin-layout .status-badge.shipping,
.admin-layout .status-badge.info {
  background-color: #eff6ff !important;
  color: #1e40af !important;
  border-color: #bfdbfe !important;
}

/* Primary admin button */
.admin-layout .btn-primary-admin {
  background-color: #2563eb !important;
  color: #ffffff !important;
  border: 1px solid #2563eb !important;
  border-radius: 8px !important;
  font-weight: 600 !important;
  padding: 0.5rem 1rem !important;
  transition: all 0.2s !important;
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05) !important;
}

.admin-layout .btn-primary-admin:hover {
  background-color: #1d4ed8 !important;
  border-color: #1d4ed8 !important;
}

/* Form controls */
.admin-layout .form-input,
.admin-layout select,
.admin-layout input[type="text"],
.admin-layout input[type="number"],
.admin-layout input[type="date"],
.admin-layout textarea {
  background-color: #ffffff !important;
  border: 1px solid #cbd5e1 !important;
  border-radius: 8px !important;
  color: #0f172a !important;
  padding: 0.5rem 0.75rem !important;
  font-size: 0.875rem !important;
  transition: all 0.2s !important;
}

.admin-layout .form-input:focus,
.admin-layout select:focus,
.admin-layout input:focus,
.admin-layout textarea:focus {
  border-color: #2563eb !important;
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.1) !important;
  outline: none !important;
}

.top-shift-pill-badge {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.35rem 0.85rem;
  border-radius: 20px;
  font-size: 0.82rem;
  font-weight: 700;
  text-decoration: none;
  transition: all 0.15s ease;
}

.top-shift-pill-badge.pill-active {
  background: #ecfdf5;
  color: #059669;
  border: 1px solid #a7f3d0;
}

.top-shift-pill-badge.pill-active:hover {
  background: #d1fae5;
}

.top-shift-pill-badge.pill-active .pill-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #10b981;
  box-shadow: 0 0 0 2px rgba(16, 185, 129, 0.2);
}

.top-shift-pill-badge.pill-inactive {
  background: #fef2f2;
  color: #dc2626;
  border: 1px solid #fecaca;
}

.top-shift-pill-badge.pill-inactive:hover {
  background: #fee2e2;
}

.top-shift-pill-badge.pill-inactive .pill-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #ef4444;
}

.btn-logout-header {
  background: #f1f5f9;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #64748b;
  margin-left: 0.5rem;
  transition: all 0.15s ease;
}

.btn-logout-header:hover {
  background: #fef2f2;
  color: #ef4444;
  border-color: #fecaca;
}
</style>
