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

function handleLogout() {
  authStore.logout();
  router.push('/');
}
</script>

<template>
  <div class="app-container">
    <nav class="navbar">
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

    <main class="main-content">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <footer class="footer">
      <p>&copy; 2026 Titanium Shoes E-Commerce. Hệ thống đồ án bán giày cao cấp.</p>
    </footer>
  </div>
</template>

<style>
/* Các style dùng chung được đặt ở src/style.css */
</style>
