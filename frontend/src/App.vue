<script setup>
import { computed } from 'vue';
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

function handleLogout() {
  authStore.logout();
  router.push('/');
}
</script>

<template>
  <div class="app-container" :class="{ 'admin-mode': isAdminRoute }">
    <!-- Render Navbar ONLY for client storefront routes -->
    <nav v-if="!isAdminRoute" class="navbar">
      <div class="nav-content">
        <router-link to="/" class="logo">TITANIUM <span class="sublogo">SHOES</span></router-link>
        
        <div class="nav-links">
          <router-link to="/" class="nav-item">Trang Chủ</router-link>
          <router-link to="/products" class="nav-item">Sản Phẩm</router-link>
          <router-link to="/cart" class="nav-item cart-link">
            Giỏ Hàng
            <span v-if="totalItems > 0" class="badge">{{ totalItems }}</span>
          </router-link>
          <router-link v-if="authStore.isAdmin" to="/admin" class="nav-item admin-btn">Dashboard</router-link>
          
          <button v-if="isAuthenticated" @click="handleLogout" class="logout-btn">Đăng Xuất</button>
        </div>
      </div>
    </nav>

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
      <p>&copy; 2026 Titanium Shoes E-Commerce. Hệ thống đồ án bán giày cao cấp.</p>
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
</style>
