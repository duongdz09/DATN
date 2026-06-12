<script setup>
import { ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useCartStore } from './stores/cart';
import { useAuthStore } from './stores/auth';

const router = useRouter();
const cartStore = useCartStore();
const authStore = useAuthStore();

const totalItems = computed(() => cartStore.totalItemsCount);
const isAuthenticated = computed(() => authStore.isAuthenticated);

// Reactively detect if the current route is an admin page
const isAdminRoute = computed(() => {
  return router.currentRoute.value.path && router.currentRoute.value.path.startsWith('/admin');
});

// Search, Notification, and User Dropdown state
const searchQuery = ref('');
const showNotifications = ref(false);
const showUserDropdown = ref(false);

const notifications = ref([
  { id: 1, text: '📦 Đơn hàng #GOFIT-8824 đã được bàn giao cho GHTK thành công!', time: '10 phút trước', unread: true },
  { id: 2, text: '🎟️ Bạn đã nhận được mã giảm giá HE2026 giảm 15% cho đơn hàng tiếp theo.', time: '1 giờ trước', unread: true },
  { id: 3, text: '👟 Sự kiện "Chào Hè 2026" đã bắt đầu! Giảm giá tới 20% cho giày chạy.', time: '1 ngày trước', unread: false }
]);

const unreadCount = computed(() => notifications.value.filter(n => n.unread).length);

function handleSearch() {
  if (searchQuery.value.trim()) {
    router.push({ path: '/products', query: { search: searchQuery.value.trim() } });
    searchQuery.value = '';
  }
}

function toggleNotifications() {
  showNotifications.value = !showNotifications.value;
  if (showNotifications.value) {
    showUserDropdown.value = false;
    // Mark all as read when opened
    notifications.value.forEach(n => n.unread = false);
  }
}

function toggleUserDropdown() {
  showUserDropdown.value = !showUserDropdown.value;
  if (showUserDropdown.value) {
    showNotifications.value = false;
  }
}

function handleLogout() {
  authStore.logout();
  router.push('/');
}

function handleLogoutClick() {
  showUserDropdown.value = false;
  handleLogout();
}
</script>

<template>
  <div class="app-container" :class="{ 'admin-mode': isAdminRoute, 'client-theme': !isAdminRoute }">
    <!-- Render Header ONLY for client storefront routes -->
    <header v-if="!isAdminRoute" class="site-header">
      <div class="announcement-bar">
        🚀 MIỄN PHÍ VẬN CHUYỂN ĐƠN HÀNG TRÊN 500.000₫ – ĐỔI TRẢ MIỄN PHÍ 30 NGÀY
      </div>
      <nav class="navbar">
        <div class="nav-content">
          <router-link to="/" class="logo">
            <span class="logo-gf-box">GF</span>
            <span class="logo-text">GOFIT</span>
          </router-link>
          
          <!-- Categories links matching GOFIT menu structure -->
          <div class="nav-categories-row">
            <router-link to="/products" class="nav-cat-item">Giày Chạy Bộ</router-link>
            <router-link to="/products" class="nav-cat-item">Giày Trail</router-link>
            <router-link to="/products" class="nav-cat-item">Giày Tập Luyện</router-link>
            <router-link to="/products" class="nav-cat-item sale-yellow">Sale</router-link>
          </div>

          <!-- Center Search Bar -->
          <div class="navbar-search">
            <span class="search-icon-inside">🔍</span>
            <input 
              type="text" 
              placeholder="Tìm kiếm..." 
              v-model="searchQuery" 
              @keyup.enter="handleSearch"
              class="nav-search-input" 
            />
          </div>

          <!-- Icon-only actions block -->
          <div class="nav-actions">
            <!-- Notifications Bell dropdown -->
            <div class="nav-notifications-wrapper">
              <button @click="toggleNotifications" class="btn-action-icon" title="Thông báo">
                <span class="icon-emoji">🔔</span>
                <span v-if="unreadCount > 0" class="badge-dot-red">{{ unreadCount }}</span>
              </button>
              <div v-if="showNotifications" class="notifications-dropdown">
                <div class="notif-header">Thông báo của bạn</div>
                <div class="notif-list">
                  <div v-for="n in notifications" :key="n.id" class="notif-item" :class="{ unread: n.unread }">
                    <p class="notif-text">{{ n.text }}</p>
                    <span class="notif-time">{{ n.time }}</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- Shopping Cart bag icon -->
            <router-link to="/cart" class="btn-action-icon cart-icon-wrapper" title="Giỏ hàng">
              <span class="icon-emoji">🛒</span>
              <span v-if="totalItems > 0" class="cart-badge-count">{{ totalItems }}</span>
            </router-link>

            <!-- User Profile Dropdown -->
            <div class="nav-user-wrapper">
              <button @click="toggleUserDropdown" class="btn-action-icon" :class="{ active: showUserDropdown }" title="Tài khoản">
                <span class="icon-emoji">👤</span>
              </button>
              <div v-if="showUserDropdown" class="user-dropdown-menu">
                <div class="user-dropdown-header" v-if="isAuthenticated">
                  <span class="user-welcome">Xin chào,</span>
                  <span class="user-email-display">{{ authStore.user?.hoTen || authStore.user?.tenDangNhap || 'Thành viên' }}</span>
                </div>
                <div class="user-dropdown-header" v-else>
                  <span class="user-welcome">Chào mừng đến với GOFIT</span>
                </div>
                <div class="dropdown-divider"></div>
                
                <router-link to="/" class="dropdown-menu-item" @click="showUserDropdown = false">
                  🏠 Trang Chủ
                </router-link>
                <router-link to="/products" class="dropdown-menu-item" @click="showUserDropdown = false">
                  👟 Sản Phẩm
                </router-link>
                <router-link to="/cart" class="dropdown-menu-item" @click="showUserDropdown = false">
                  🛒 Giỏ Hàng
                </router-link>
                <router-link v-if="isAuthenticated" to="/account" class="dropdown-menu-item" @click="showUserDropdown = false">
                  📦 Đơn Hàng & Tài Khoản
                </router-link>
                
                <div class="dropdown-divider"></div>
                <router-link v-if="!isAuthenticated" to="/login" class="dropdown-menu-item login-highlight" @click="showUserDropdown = false">
                  🔑 Đăng Nhập / Đăng Ký
                </router-link>
                <button v-else @click="handleLogoutClick" class="dropdown-menu-item logout-highlight">
                  🚪 Đăng Xuất
                </button>
              </div>
            </div>
          </div>
        </div>
      </nav>
    </header>

    <!-- Main Content Shell -->
    <main :class="[isAdminRoute ? 'admin-main-wrapper' : 'main-content']">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <!-- Render Footer ONLY for client storefront routes -->
    <footer v-if="!isAdminRoute" class="footer">
      <p>&copy; 2026 GOFIT Sports Shoes E-Commerce. Hệ thống đồ án bán giày thể thao cao cấp GOFIT Style.</p>
    </footer>
  </div>
</template>

<style>
/* Unscoped overrides for App level styling */
.admin-main-wrapper {
  margin-top: 0 !important;
  padding: 0 !important;
  max-width: none !important;
  width: 100vw !important;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.app-container.admin-mode {
  min-height: 100vh;
  background-color: #f8f9fc;
  color: #1e293b;
}

/* Logo & GF Box styling */
.logo {
  display: flex !important;
  align-items: center !important;
  white-space: nowrap !important;
  font-weight: 800 !important;
  font-size: 1.5rem !important;
  letter-spacing: 1px !important;
  text-decoration: none !important;
  flex-shrink: 0 !important;
}

.logo-text {
  font-weight: 900 !important;
  color: #ffffff !important;
}

.logo-gf-box {
  background-color: var(--accent-color);
  color: #ffffff;
  padding: 0.2rem 0.5rem;
  font-weight: 850;
  font-size: 1.1rem;
  border-radius: 4px;
  margin-right: 0.35rem;
  display: inline-block;
}

/* Nav Categories menu struct */
.nav-categories-row {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  margin-left: 2rem;
  margin-right: auto;
}

.nav-cat-item {
  color: #e2e8f0;
  font-weight: 700;
  font-size: 0.9rem;
  padding: 0.5rem 0;
  transition: color 0.2s ease;
}

.nav-cat-item:hover {
  color: #ffffff;
}

.nav-cat-item.sale-yellow {
  color: #fbbf24 !important;
}

.nav-cat-item.sale-yellow:hover {
  color: #f59e0b !important;
}

/* Navbar Search styles */
.navbar-search {
  position: relative;
  display: flex;
  align-items: center;
  background: #ffffff;
  border: 1px solid rgba(0, 0, 0, 0.15);
  border-radius: 4px;
  overflow: hidden;
  max-width: 400px;
  width: 100%;
  height: 38px;
  padding-left: 0.75rem;
  margin: 0 1.5rem;
  flex-grow: 1;
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.05);
}

.search-icon-inside {
  color: #64748b;
  font-size: 0.9rem;
}

.nav-search-input {
  background: transparent;
  border: none;
  outline: none;
  color: #0f172a;
  padding: 0 0.5rem 0 0.5rem;
  font-size: 0.88rem;
  flex-grow: 1;
  font-family: inherit;
  width: 100%;
}

.nav-search-input::placeholder {
  color: #94a3b8;
}

/* Icon Action Elements styling */
.nav-actions {
  display: flex;
  align-items: center;
  gap: 1.25rem;
}

.btn-action-icon {
  background: rgba(255, 255, 255, 0.1);
  border: none;
  font-size: 1.25rem;
  color: #ffffff;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  cursor: pointer;
  transition: background-color 0.2s ease, transform 0.1s ease;
}

.btn-action-icon:hover, .btn-action-icon.active {
  background: rgba(255, 255, 255, 0.25);
  transform: scale(1.05);
}

.icon-emoji {
  line-height: 1;
}

.badge-dot-red {
  position: absolute;
  top: 0px;
  right: 0px;
  background-color: #ef4444;
  color: #ffffff;
  font-size: 0.65rem;
  font-weight: 700;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid #002d62;
}

.cart-icon-wrapper {
  position: relative;
}

.cart-badge-count {
  position: absolute;
  top: 0px;
  right: 0px;
  background-color: var(--accent-color);
  color: #ffffff;
  font-size: 0.65rem;
  font-weight: 700;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid #002d62;
}

/* Notification & User Dropdown styles */
.nav-notifications-wrapper, .nav-user-wrapper {
  position: relative;
}

.notifications-dropdown {
  position: absolute;
  top: 50px;
  right: 0;
  width: 320px;
  background: #ffffff;
  border: 1px solid #e2e8f0;
  box-shadow: 0 10px 15px -3px rgba(0,0,0,0.1), 0 4px 6px -2px rgba(0,0,0,0.05);
  border-radius: 6px;
  z-index: 1200;
  overflow: hidden;
}

.user-dropdown-menu {
  position: absolute;
  top: 50px;
  right: 0;
  width: 250px;
  background: #ffffff;
  border: 1px solid #e2e8f0;
  box-shadow: 0 10px 15px -3px rgba(0,0,0,0.1), 0 4px 6px -2px rgba(0,0,0,0.05);
  border-radius: 6px;
  z-index: 1200;
  padding: 0.5rem 0;
  display: flex;
  flex-direction: column;
}

.user-dropdown-header {
  padding: 0.75rem 1rem;
  display: flex;
  flex-direction: column;
}

.user-welcome {
  font-size: 0.75rem;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.user-email-display {
  font-size: 0.88rem;
  font-weight: 700;
  color: #0f172a;
  word-break: break-all;
  margin-top: 0.15rem;
}

.dropdown-divider {
  height: 1px;
  background-color: #f1f5f9;
  margin: 0.5rem 0;
}

.dropdown-menu-item {
  padding: 0.6rem 1rem;
  font-size: 0.88rem;
  color: #334155;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  width: 100%;
  text-align: left;
  background: transparent;
  border: none;
  cursor: pointer;
  transition: background-color 0.15s ease, color 0.15s ease;
}

.dropdown-menu-item:hover {
  background-color: #f8fafc;
  color: var(--accent-color);
}

.dropdown-menu-item.login-highlight {
  font-weight: 700;
  color: var(--accent-color);
}

.dropdown-menu-item.login-highlight:hover {
  background-color: #f0f9ff;
}

.dropdown-menu-item.logout-highlight {
  font-weight: 700;
  color: #ef4444;
}

.dropdown-menu-item.logout-highlight:hover {
  background-color: #fef2f2;
}

.notif-header {
  padding: 0.75rem 1rem;
  font-weight: 700;
  font-size: 0.85rem;
  color: #0f172a;
  border-bottom: 1px solid #f1f5f9;
  background: #f8fafc;
}

.notif-list {
  max-height: 250px;
  overflow-y: auto;
}

.notif-item {
  padding: 0.75rem 1rem;
  border-bottom: 1px solid #f1f5f9;
  transition: background-color 0.2s ease;
}

.notif-item:hover {
  background-color: #f8fafc;
}

.notif-item.unread {
  background-color: #eff6ff;
}

.notif-text {
  font-size: 0.8rem;
  color: #334155;
  margin-bottom: 0.25rem;
  line-height: 1.4;
}

.notif-time {
  font-size: 0.7rem;
  color: #94a3b8;
}
</style>
