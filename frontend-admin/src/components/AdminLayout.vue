<template>
  <div class="admin-layout">
    <!-- Sidebar -->
    <aside :class="['admin-sidebar', { collapsed: isSidebarCollapsed }]">
      <div class="sidebar-brand">
        <div class="brand-logo-box">
          <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="#ffffff" stroke-width="2.5">
            <path d="M6 2L3 6v14a2 2 0 002 2h14a2 2 0 002-2V6l-3-4H6z" />
            <line x1="3" y1="6" x2="21" y2="6" />
            <path d="M16 10a4 4 0 01-8 0" />
          </svg>
        </div>
        <span class="brand-text" v-if="!isSidebarCollapsed">ShoesAdmin</span>
      </div>

      <nav class="sidebar-menu">
        <router-link v-if="authStore.isAdmin" to="/admin" class="menu-item" exact-active-class="active">
          <span class="menu-icon">🏠</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Tổng quan</span>
        </router-link>
        <router-link to="/admin/pos" class="menu-item" active-class="active">
          <span class="menu-icon">💳</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Bán hàng</span>
        </router-link>
        <router-link to="/admin/products" class="menu-item" active-class="active">
          <span class="menu-icon">👟</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Sản phẩm</span>
        </router-link>
        <router-link v-if="authStore.isAdmin" to="/admin/attributes" class="menu-item" active-class="active">
          <span class="menu-icon">⚙️</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Thuộc tính</span>
        </router-link>
        <!-- Hide Supplier and Import screens as they are currently not needed
        <router-link v-if="authStore.isAdmin" to="/admin/suppliers" class="menu-item" active-class="active">
          <span class="menu-icon">🚚</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Nhà cung cấp</span>
        </router-link>
        <router-link v-if="authStore.isAdmin" to="/admin/imports" class="menu-item" active-class="active">
          <span class="menu-icon">📦</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Nhập kho</span>
        </router-link>
        -->
        <router-link v-if="authStore.isAdmin" to="/admin/promotions" class="menu-item" active-class="active">
          <span class="menu-icon">🏷️</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">% Giảm giá</span>
        </router-link>
        <router-link v-if="authStore.isAdmin" to="/admin/vouchers" class="menu-item" active-class="active">
          <span class="menu-icon">🎟️</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Mã giảm giá</span>
        </router-link>
        <router-link to="/admin/orders" class="menu-item" active-class="active">
          <span class="menu-icon">🛒</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Đơn hàng</span>
        </router-link>
        <router-link to="/admin/invoices" class="menu-item" active-class="active">
          <span class="menu-icon">📄</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Hóa đơn</span>
        </router-link>
        <router-link to="/admin/returns" class="menu-item" active-class="active">
          <span class="menu-icon">💵</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Trả hàng / Hoàn tiền</span>
        </router-link>
        <router-link to="/admin/exchanges" class="menu-item" active-class="active">
          <span class="menu-icon">🔄</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Đổi hàng</span>
        </router-link>
        <router-link to="/admin/customers" class="menu-item" active-class="active">
          <span class="menu-icon">👥</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Khách hàng</span>
        </router-link>
        <router-link to="/admin/chat" class="menu-item" active-class="active">
          <span class="menu-icon">💬</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Hỗ trợ chat</span>
        </router-link>
        <router-link v-if="authStore.isAdmin" to="/admin/staffs" class="menu-item" active-class="active">
          <span class="menu-icon">👨‍💼</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Nhân viên</span>
        </router-link>
        <router-link v-if="authStore.isAdmin" to="/admin/analytics" class="menu-item" active-class="active">
          <span class="menu-icon">📊</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Thống kê</span>
        </router-link>
      </nav>
    </aside>

    <!-- Main Section -->
    <div class="admin-main">
      <!-- Header -->
      <header class="admin-header">
        <button class="toggle-btn" @click="toggleSidebar">
          <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="3" y1="12" x2="21" y2="12" />
            <line x1="3" y1="6" x2="21" y2="6" />
            <line x1="3" y1="18" x2="21" y2="18" />
          </svg>
        </button>

        <div class="header-search">
          <span class="search-icon">🔍</span>
          <input type="text" placeholder="Tìm kiếm..." class="search-input" />
        </div>

        <div class="header-actions">
          <!-- Role Switcher for testing/demo purposes -->
          <div class="test-role-switcher">
            <span class="switcher-lbl">Quyền test:</span>
            <select @change="handleRoleSwitch($event)" class="test-role-select">
              <option value="ADMIN" :selected="authStore.isAdmin">🔑 ADMIN</option>
              <option value="STAFF" :selected="authStore.isStaff">👨‍💼 STAFF</option>
            </select>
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

function toggleSidebar() {
  isSidebarCollapsed.value = !isSidebarCollapsed.value;
}

function handleRoleSwitch(event) {
  const selectedRole = event.target.value;
  authStore.switchRole(selectedRole);
  if (selectedRole === 'STAFF') {
    router.push('/admin/pos');
  } else {
    router.push('/admin');
  }
  // Force reload to completely rebuild page states with new permissions
  setTimeout(() => {
    window.location.reload();
  }, 100);
}

// Override body background on mount to prevent black theme leaks
onMounted(() => {
  document.body.style.backgroundColor = '#f8f9fc';
  document.body.style.color = '#1e293b';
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
  --bg-primary: #f5f7fb;
  --bg-secondary: #ffffff;
  --bg-tertiary: #f5f7fb;
  --accent-color: #3b82f6; /* Modern Blue */
  --accent-hover: #1d4ed8;
  --text-primary: #0f172a; /* Slate 900 */
  --text-secondary: #475569; /* Slate 600 */
  --text-muted: #94a3b8; /* Slate 400 */
  --glass-bg: rgba(255, 255, 255, 0.85);
  --glass-border: #e2e8f0;
  --glass-shadow: 0 10px 15px -3px rgba(15, 23, 42, 0.03), 0 4px 6px -4px rgba(15, 23, 42, 0.03);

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
  padding: 1.25rem 0.75rem;
  gap: 0.35rem;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 0.8rem 1rem;
  border-radius: 10px;
  color: #64748b;
  font-weight: 550;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  font-size: 0.92rem;
  position: relative;
}

.admin-sidebar.collapsed .menu-item {
  justify-content: center;
  padding: 0.8rem;
}

.menu-icon {
  font-size: 1.2rem;
  width: 24px;
  text-align: center;
  transition: transform 0.2s ease;
}

.menu-item:hover {
  background-color: #f8fafc;
  color: #0f172a;
  transform: translateX(4px);
}

.admin-sidebar.collapsed .menu-item:hover {
  transform: none;
}

.menu-item:hover .menu-icon {
  transform: scale(1.15);
}

.menu-item.active {
  background-color: rgba(59, 130, 246, 0.08);
  color: #3b82f6;
  font-weight: 600;
}

.menu-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 25%;
  height: 50%;
  width: 4px;
  background-color: #3b82f6;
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

.header-search {
  position: relative;
  width: 320px;
}

.search-icon {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: #94a3b8;
  font-size: 0.9rem;
}

.search-input {
  width: 100%;
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 0.6rem 1rem 0.6rem 2.4rem;
  outline: none;
  font-size: 0.88rem;
  color: #0f172a;
  transition: all 0.2s ease;
}

.search-input:focus {
  border-color: #3b82f6;
  background-color: #ffffff;
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.1);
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
