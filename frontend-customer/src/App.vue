<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue';
import { useRouter } from 'vue-router';
import { useCartStore } from './stores/cart';
import { useAuthStore } from './stores/auth';
import AIChatWidget from './components/AIChatWidget.vue';
import * as orderService from './services/orderService';
import * as customerService from './services/customerService';

const router = useRouter();
const cartStore = useCartStore();
const authStore = useAuthStore();

let appBcChannel = null;

async function checkCurrentCustomerStatus() {
  if (!authStore.user || !authStore.user.id) return;
  // If not admin/staff, check customer status in DB
  if (authStore.user.vaiTro === 'CUSTOMER' || !authStore.user.vaiTro || authStore.user.vaiTro === 'ROLE_CUSTOMER') {
    try {
      const res = await customerService.getCustomer(authStore.user.id);
      const data = res.data || res.value || res;
      if (data && (data.trangThaiHoatDong === false || data.trangThaiHoatDong === 0)) {
        authStore.logout();
        alert('⚠️ Thông báo: Tài khoản của bạn đã bị KHÓA hoặc NGỪNG HOẠT ĐỘNG bởi quản trị viên. Bạn đã được đăng xuất khỏi hệ thống.');
        router.push('/login');
      }
    } catch (err) {
      console.warn('Lỗi kiểm tra trạng thái tài khoản:', err);
    }
  }
}

onMounted(() => {
  cartStore.initStockStream();
  fetchNotifications();
  checkCurrentCustomerStatus();

  try {
    appBcChannel = new BroadcastChannel('admin_data_channel');
    appBcChannel.onmessage = (event) => {
      if (event.data.type === 'ORDER_UPDATED' || event.data.type === 'INVOICE_UPDATED') {
        console.log('[Header App.vue] Real-time notification update received.');
        fetchNotifications();
      }
      if (event.data.type === 'CUSTOMER_UPDATED') {
        if (authStore.user) {
          const isCurrent = (event.data.id && authStore.user.id === event.data.id) ||
                            (event.data.tenDangNhap && authStore.user.tenDangNhap === event.data.tenDangNhap);
          if (isCurrent) {
            if (event.data.trangThaiHoatDong === false) {
              authStore.logout();
              alert('⚠️ Thông báo: Tài khoản của bạn vừa bị KHÓA / NGỪNG HOẠT ĐỘNG bởi quản trị viên. Hệ thống đã tự động đăng xuất.');
              router.push('/login');
            } else {
              checkCurrentCustomerStatus();
            }
          }
        }
      }
    };
  } catch (e) {
    console.error('Lỗi khởi tạo BroadcastChannel cho Header App.vue:', e);
  }
});

onBeforeUnmount(() => {
  if (appBcChannel) {
    appBcChannel.close();
  }
});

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

const notifications = ref([]);

async function fetchNotifications() {
  try {
    const res = await orderService.getOrders({ page: 0, size: 20 });
    const list = res.data?.content || res.data || [];
    if (!Array.isArray(list) || list.length === 0) {
      notifications.value = [];
      return;
    }
    const notifs = [];
    list.slice(0, 10).forEach((order, i) => {
      const code = order.orderCode || order.maHoaDon || order.id;
      const status = order.status !== undefined ? order.status : order.trangThai;
      const dateStr = order.createdDate || order.ngayTao;
      const timeText = formatRelativeTime(dateStr);

      let text = '';
      if (status === 0) {
        text = `📝 Đơn hàng #${code} vừa tạo thành công và đang chờ xác nhận.`;
      } else if (status === 1) {
        text = `✔️ Đơn hàng #${code} đã được người bán xác nhận và đang đóng gói.`;
      } else if (status === 2) {
        text = `🚚 Đơn hàng #${code} đã được bàn giao cho đơn vị vận chuyển!`;
      } else if (status === 3) {
        text = `🤝 Đơn hàng #${code} đã được giao thành công! Cảm ơn bạn đã mua hàng.`;
      } else if (status === 4) {
        text = `❌ Đơn hàng #${code} đã bị hủy trên hệ thống.`;
      } else if (status === 5) {
        text = `🚫 Đơn hàng #${code} giao không thành công (Khách từ chối nhận/Giao thất bại). Hàng đã hoàn về kho.`;
      }

      if (text) {
        notifs.push({
          id: order.id || i,
          orderCode: code,
          text: text,
          time: timeText,
          unread: status === 0 || status === 1 || status === 2 || status === 5
        });
      }
    });
    notifications.value = notifs;
  } catch (err) {
    console.error('Lỗi khi nạp danh sách thông báo real-time:', err);
  }
}

function formatRelativeTime(dateStr) {
  if (!dateStr) return 'Vừa xong';
  const date = new Date(dateStr);
  const diffMs = new Date() - date;
  const diffMins = Math.floor(diffMs / (1000 * 60));
  if (diffMins < 1) return 'Vừa xong';
  if (diffMins < 60) return `${diffMins} phút trước`;
  const diffHours = Math.floor(diffMins / 60);
  if (diffHours < 24) return `${diffHours} giờ trước`;
  const diffDays = Math.floor(diffHours / 24);
  return `${diffDays} ngày trước`;
}

function getHeaderTierClass(tier) {
  if (!tier) return 'tier-bronze-hdr';
  const u = tier.trim().toUpperCase();
  if (u === 'DIAMOND') return 'tier-diamond-hdr';
  if (u === 'GOLD') return 'tier-gold-hdr';
  if (u === 'SILVER') return 'tier-silver-hdr';
  return 'tier-bronze-hdr';
}

function getHeaderTierText(tier) {
  if (!tier) return '🟤 ĐỒNG';
  const u = tier.trim().toUpperCase();
  if (u === 'DIAMOND') return '💎 KIM CƯƠNG';
  if (u === 'GOLD') return '🥇 VÀNG';
  if (u === 'SILVER') return '🥈 BẠC';
  return '🟤 ĐỒNG';
}

function goToOrder(code) {
  showNotifications.value = false;
  if (code) {
    router.push({ path: '/account', query: { orderCode: code } });
  } else {
    router.push('/account');
  }
}

const unreadCount = computed(() => notifications.value.filter(n => n.unread).length);

function handleSearch() {
  const query = searchQuery.value.trim();
  if (query) {
    if (query.length > 50) {
      alert('Từ khóa tìm kiếm quá dài (tối đa 50 ký tự)!');
      return;
    }
    const sanitized = query
      .replace(/<[^>]*>/g, '')
      .replace(/['"\\%;()]/g, '')
      .trim();
    if (!sanitized) {
      alert('Từ khóa tìm kiếm chứa ký tự không hợp lệ!');
      return;
    }
    router.push({ path: '/products', query: { search: sanitized } });
    searchQuery.value = '';
  } else {
    router.push({ path: '/products', query: { ...router.currentRoute.value.query, search: undefined } });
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
        🚀 MIỄN PHÍ VẬN CHUYỂN ĐƠN HÀNG TRÊN 500.000₫ – THANH TOÁN TIỆN LỢI COD & VNPAY
      </div>
      <nav class="navbar">
        <div class="nav-content">
          <router-link to="/" class="logo">
            <img src="/logoXoaNen.png" alt="GOFIT Logo" style="height: 36px; width: auto; object-fit: contain;" />
          </router-link>
          
          <!-- Categories links matching GOFIT menu structure -->
          <div class="nav-categories-row">
            <router-link :to="{ path: '/products', query: { category: 1 } }" class="nav-cat-item">Giày Chạy Bộ</router-link>
            <router-link :to="{ path: '/products', query: { category: 5 } }" class="nav-cat-item">Giày Trail</router-link>
            <router-link :to="{ path: '/products', query: { category: 6 } }" class="nav-cat-item">Giày Tập Luyện</router-link>
            <router-link :to="{ path: '/products', query: { sale: 1 } }" class="nav-cat-item sale-yellow">Sale</router-link>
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
                  <div 
                    v-for="n in notifications" 
                    :key="n.id" 
                    class="notif-item" 
                    :class="{ unread: n.unread }"
                    @click="goToOrder(n.orderCode)"
                    style="cursor: pointer;"
                  >
                    <p class="notif-text">{{ n.text }}</p>
                    <span class="notif-time">{{ n.time }}</span>
                  </div>
                  <div v-if="notifications.length === 0" class="notif-empty" style="padding: 16px; text-align: center; color: #94a3b8; font-size: 0.85rem;">
                    Chưa có thông báo đơn hàng mới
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
                  <div class="user-header-rank-row">
                    <span class="user-email-display">{{ authStore.user?.hoTen || authStore.user?.tenDangNhap || 'Thành viên' }}</span>
                    <span :class="['hdr-tier-pill', getHeaderTierClass(authStore.user?.hangThanhVien)]">
                      {{ getHeaderTierText(authStore.user?.hangThanhVien) }}
                    </span>
                  </div>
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
                  📦 Đơn Hàng Của Tôi
                </router-link>
                <router-link v-if="isAuthenticated" to="/account?tab=membership" class="dropdown-menu-item membership-link-highlight" @click="showUserDropdown = false">
                  💎 Hạng Thành Viên & Đặc Quyền
                </router-link>
                <router-link v-else to="/account" class="dropdown-menu-item" @click="showUserDropdown = false">
                  🔍 Tra Cứu Đơn Hàng
                </router-link>
                <router-link v-if="isAuthenticated && (authStore.isAdmin || authStore.isStaff)" to="/admin" class="dropdown-menu-item admin-link-highlight" @click="showUserDropdown = false">
                  ⚙️ Quản Trị Hệ Thống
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
      <router-view v-slot="{ Component, route }">
        <transition name="fade" mode="out-in">
          <component :is="Component" :key="route.fullPath" />
        </transition>
      </router-view>
    </main>

    <!-- Render Footer ONLY for client storefront routes -->
    <footer v-if="!isAdminRoute" class="footer-corporate">
      <div class="footer-columns-container">
        <div class="footer-column">
          <h4 class="footer-col-title">HỖ TRỢ KHÁCH HÀNG</h4>
          <ul class="footer-links-list">
            <li><a href="#" @click.prevent>Hotline: 1800 9999 (Miễn phí)</a></li>
            <li><a href="#" @click.prevent>Email: support@gofit.vn</a></li>
            <li><router-link to="/account">Theo dõi đơn hàng</router-link></li>
            <li><a href="#" @click.prevent>Chính sách giao hàng toàn quốc</a></li>
            <li><a href="#" @click.prevent>Chính sách bảo hành 2 năm</a></li>
          </ul>
        </div>
        <div class="footer-column">
          <h4 class="footer-col-title">VỀ GOFIT</h4>
          <ul class="footer-links-list">
            <li><a href="#" @click.prevent>Giới thiệu thương hiệu</a></li>
            <li><a href="#" @click.prevent>Tuyển dụng thành viên</a></li>
            <li><a href="#" @click.prevent>Hệ thống cửa hàng</a></li>
            <li><a href="#" @click.prevent>Cam kết 100% chính hãng</a></li>
          </ul>
        </div>
        <div class="footer-column">
          <h4 class="footer-col-title">THƯƠNG HIỆU ĐỐI TÁC</h4>
          <ul class="footer-links-list">
            <li><router-link :to="{ path: '/products', query: { search: 'Nike' } }">Nike Running</router-link></li>
            <li><router-link :to="{ path: '/products', query: { search: 'Adidas' } }">Adidas Performance</router-link></li>
            <li><router-link :to="{ path: '/products', query: { search: 'Salomon' } }">Salomon Trail</router-link></li>
            <li><router-link :to="{ path: '/products', query: { search: 'Reebok' } }">Reebok Crossfit</router-link></li>
          </ul>
        </div>
        <div class="footer-column footer-newsletter-col">
          <h4 class="footer-col-title">ĐĂNG KÝ NHẬN TIN</h4>
          <p class="newsletter-text">Nhận thông tin khuyến mãi sớm nhất từ GOFIT Sports.</p>
          <div class="newsletter-input-box">
            <input type="email" placeholder="Email của bạn..." class="newsletter-input" />
            <button class="newsletter-submit-btn">ĐĂNG KÝ</button>
          </div>
          <div class="social-icons-row">
            <span class="social-icon">📘</span>
            <span class="social-icon">📸</span>
            <span class="social-icon">🎥</span>
          </div>
        </div>
      </div>
      <div class="footer-bottom-bar">
        <p>&copy; 2026 GOFIT - Premium Sneakers & Sportswear. All rights reserved.</p>
      </div>
    </footer>

    <!-- Floating AI Chat Widget -->
    <AIChatWidget v-if="!isAdminRoute" />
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
  color: var(--text-primary) !important;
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
  color: var(--text-secondary);
  font-weight: 700;
  font-size: 0.9rem;
  padding: 0.5rem 0;
  transition: color 0.2s ease;
}

.nav-cat-item:hover {
  color: var(--accent-color);
}

.nav-cat-item.sale-yellow {
  color: var(--accent-color) !important;
  font-weight: 700;
}

.nav-cat-item.sale-yellow:hover {
  color: var(--accent-hover) !important;
}

/* Navbar Search styles */
.navbar-search {
  position: relative;
  display: flex;
  align-items: center;
  background: #f1f5f9;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  overflow: hidden;
  max-width: 400px;
  width: 100%;
  height: 38px;
  padding-left: 0.75rem;
  margin: 0 1.5rem;
  flex-grow: 1;
  transition: all 0.2s ease;
}

.navbar-search:focus-within {
  border-color: var(--accent-color);
  background: #ffffff;
  box-shadow: 0 0 0 2px rgba(0, 130, 195, 0.15);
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
  padding: 0 0.5rem;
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
  background: #f1f5f9;
  border: none;
  font-size: 1.25rem;
  color: #475569;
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
  background: #e2e8f0;
  color: var(--accent-color);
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
  border: 2px solid #ffffff;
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
  border: 2px solid #ffffff;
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

.dropdown-menu-item.admin-link-highlight {
  font-weight: 700;
  color: var(--accent-color);
}

.dropdown-menu-item.admin-link-highlight:hover {
  background-color: #f0f9ff;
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

/* Corporate Footer Styling */
.footer-corporate {
  background-color: #ffffff;
  color: #475569;
  padding: 4rem 2rem 2rem;
  position: relative;
  border-top: none;
  font-size: 0.88rem;
  margin-top: 3rem;
}

.footer-corporate::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(to right, rgba(226, 232, 240, 0.3), rgba(147, 197, 253, 0.8), rgba(226, 232, 240, 0.3));
}

.footer-columns-container {
  max-width: 1440px;
  margin: 0 auto 3rem;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 3rem;
}

.footer-column {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.footer-col-title {
  color: #0f172a;
  font-size: 0.95rem;
  font-weight: 800;
  letter-spacing: 0.5px;
  position: relative;
  padding-bottom: 0.5rem;
}

.footer-col-title::after {
  content: "";
  position: absolute;
  bottom: 0;
  left: 0;
  width: 30px;
  height: 2px;
  background-color: var(--accent-color);
}

.footer-links-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.footer-links-list a {
  color: #475569;
  transition: color 0.2s ease;
}

.footer-links-list a:hover {
  color: var(--accent-color);
}

.footer-newsletter-col {
  gap: 1rem;
}

.newsletter-text {
  color: #475569;
  font-size: 0.82rem;
  line-height: 1.5;
}

.newsletter-input-box {
  display: flex;
  border-radius: 4px;
  overflow: hidden;
}

.newsletter-input {
  flex-grow: 1;
  background-color: #f8fafc;
  border: 1px solid #cbd5e1;
  color: #0f172a;
  padding: 0.6rem 0.85rem;
  font-size: 0.82rem;
  outline: none;
  width: 100%;
}

.newsletter-submit-btn {
  background-color: var(--accent-color);
  color: #ffffff;
  font-weight: 750;
  font-size: 0.8rem;
  padding: 0 1rem;
  border: none;
  cursor: pointer;
}

.newsletter-submit-btn:hover {
  background-color: var(--accent-hover);
}

.social-icons-row {
  display: flex;
  gap: 1rem;
  margin-top: 0.5rem;
}

.social-icon {
  font-size: 1.5rem;
  cursor: pointer;
  transition: transform 0.2s ease;
}

.social-icon:hover {
  transform: translateY(-2px);
}

.footer-bottom-bar {
  max-width: 1440px;
  margin: 0 auto;
  padding-top: 2rem;
  border-top: 1px solid #e2e8f0;
  text-align: center;
  color: #64748b;
  font-size: 0.8rem;
}

@media (max-width: 1024px) {
  .footer-columns-container {
    grid-template-columns: repeat(2, 1fr);
    gap: 2rem;
  }
}

@media (max-width: 640px) {
  .footer-columns-container {
    grid-template-columns: 1fr;
    gap: 2rem;
  }
}

.user-header-rank-row {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-top: 2px;
}

.hdr-tier-pill {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 2px 8px;
  border-radius: 9999px;
  font-size: 0.7rem;
  font-weight: 800;
  width: fit-content;
}

.tier-bronze-hdr { background: #fef3c7; color: #92400e; border: 1px solid #fde68a; }
.tier-silver-hdr { background: #f1f5f9; color: #334155; border: 1px solid #cbd5e1; }
.tier-gold-hdr { background: #fef08a; color: #854d0e; border: 1px solid #facc15; }
.tier-diamond-hdr { background: #e0e7ff; color: #4338ca; border: 1px solid #a5b4fc; }

.membership-link-highlight {
  color: #6366f1 !important;
  font-weight: 700;
}
.membership-link-highlight:hover {
  background-color: #f5f3ff !important;
}
</style>
