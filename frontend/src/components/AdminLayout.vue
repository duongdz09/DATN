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
        <router-link to="/admin" class="menu-item" exact-active-class="active">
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
        <router-link to="/admin/attributes" class="menu-item" active-class="active">
          <span class="menu-icon">⚙️</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Thuộc tính</span>
        </router-link>
        <router-link to="/admin/promotions" class="menu-item" active-class="active">
          <span class="menu-icon">🏷️</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">% Giảm giá</span>
        </router-link>
        <router-link to="/admin/orders" class="menu-item" active-class="active">
          <span class="menu-icon">🛒</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Đơn hàng</span>
        </router-link>
        <router-link to="/admin/customers" class="menu-item" active-class="active">
          <span class="menu-icon">👥</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Khách hàng</span>
        </router-link>
        <router-link to="/admin/staffs" class="menu-item" active-class="active">
          <span class="menu-icon">👨‍💼</span>
          <span class="menu-text" v-if="!isSidebarCollapsed">Nhân viên</span>
        </router-link>
        <router-link to="/admin/analytics" class="menu-item" active-class="active">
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
            <span class="profile-name">Admin</span>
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

const isSidebarCollapsed = ref(false);

function toggleSidebar() {
  isSidebarCollapsed.value = !isSidebarCollapsed.value;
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
.admin-layout {
  /* Force clean light theme variables in admin sub-tree */
  --bg-primary: #f8f9fc;
  --bg-secondary: #ffffff;
  --bg-tertiary: #f8f9fc;
  --accent-color: #4e73df;
  --accent-hover: #2e59d9;
  --text-primary: #1e293b;
  --text-secondary: #475569;
  --text-muted: #64748b;
  --glass-bg: #ffffff;
  --glass-border: #e3e6f0;
  --glass-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);

  display: flex;
  min-height: 100vh;
  width: 100vw;
  background-color: var(--bg-primary);
  color: var(--text-primary);
}

/* Sidebar styling */
.admin-sidebar {
  width: 250px;
  background-color: #ffffff;
  border-right: 1px solid #e3e6f0;
  display: flex;
  flex-direction: column;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  flex-shrink: 0;
  z-index: 100;
}

.admin-sidebar.collapsed {
  width: 70px;
}

.sidebar-brand {
  height: 70px;
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 0 1.5rem;
  border-bottom: 1px solid #e3e6f0;
}

.admin-sidebar.collapsed .sidebar-brand {
  padding: 0;
  justify-content: center;
}

.brand-logo-box {
  width: 36px;
  height: 36px;
  background-color: #4e73df;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 6px rgba(78, 115, 223, 0.2);
}

.brand-text {
  font-weight: 800;
  font-size: 1.25rem;
  color: #1e293b;
  letter-spacing: 0.5px;
}

.sidebar-menu {
  display: flex;
  flex-direction: column;
  padding: 1rem 0.5rem;
  gap: 0.4rem;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 0.8rem 1rem;
  border-radius: 8px;
  color: #475569;
  font-weight: 500;
  transition: all 0.2s ease;
  font-size: 0.95rem;
}

.admin-sidebar.collapsed .menu-item {
  justify-content: center;
  padding: 0.8rem;
}

.menu-icon {
  font-size: 1.1rem;
  width: 20px;
  text-align: center;
}

.menu-item:hover {
  background-color: #f1f5f9;
  color: #1e293b;
}

.menu-item.active {
  background-color: #eaecf8;
  color: #4e73df;
  font-weight: 600;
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
  background-color: #ffffff;
  border-bottom: 1px solid #e3e6f0;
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
  color: #858796;
  border: none;
  cursor: pointer;
  outline: none;
}

.header-search {
  position: relative;
  width: 300px;
}

.search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #a0aec0;
}

.search-input {
  width: 100%;
  background-color: #f8f9fc;
  border: 1px solid #e3e6f0;
  border-radius: 10px;
  padding: 0.6rem 1rem 0.6rem 2.2rem;
  outline: none;
  font-size: 0.85rem;
  color: #495057;
  transition: all 0.2s ease;
}

.search-input:focus {
  border-color: #4e73df;
  background-color: #ffffff;
  box-shadow: 0 0 0 3px rgba(78, 115, 223, 0.15);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.noti-badge-wrapper {
  position: relative;
  cursor: pointer;
  font-size: 1.2rem;
  color: #858796;
}

.noti-dot {
  position: absolute;
  top: 2px;
  right: 2px;
  width: 8px;
  height: 8px;
  background-color: #e74a3b;
  border-radius: 50%;
  border: 1.5px solid white;
}

.admin-profile {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  cursor: pointer;
}

.profile-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: #4e73df;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 4px rgba(78,115,223,0.2);
}

.profile-name {
  font-size: 0.9rem;
  font-weight: 600;
  color: #1e293b;
}

.admin-content-area {
  padding: 2rem;
  flex-grow: 1;
}
</style>
