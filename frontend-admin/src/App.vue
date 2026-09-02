<script setup>
import { onMounted, onBeforeUnmount } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from './stores/auth';
import api from './utils/api';
import AIChatWidget from './components/AIChatWidget.vue';

const router = useRouter();
const authStore = useAuthStore();
let adminBcChannel = null;

async function checkCurrentStaffStatus() {
  if (!authStore.user || !authStore.user.id) return;
  try {
    const res = await api.get(`/auth/check-status/${authStore.user.id}`);
    const data = res.data || res.value;
    if (data && (data.trangThaiHoatDong === false || data.trangThaiHoatDong === 0)) {
      authStore.logout();
      alert('⚠️ Thông báo: Tài khoản của bạn đã bị KHÓA hoặc NGỪNG HOẠT ĐỘNG bởi quản trị viên. Hệ thống sẽ tự động đăng xuất.');
      router.push('/login');
    }
  } catch (err) {
    console.warn('Lỗi kiểm tra trạng thái tài khoản:', err);
  }
}

onMounted(() => {
  document.body.style.backgroundColor = '#f8f9fc';
  document.body.style.color = '#1e293b';

  checkCurrentStaffStatus();

  try {
    adminBcChannel = new BroadcastChannel('admin_data_channel');
    adminBcChannel.onmessage = (event) => {
      if (event.data.type === 'STAFF_UPDATED' || event.data.type === 'CUSTOMER_UPDATED') {
        if (authStore.user) {
          const isCurrent = (event.data.id && authStore.user.id === event.data.id) ||
                            (event.data.tenDangNhap && authStore.user.tenDangNhap === event.data.tenDangNhap);
          if (isCurrent && event.data.trangThaiHoatDong === false) {
            authStore.logout();
            alert('⚠️ Thông báo: Tài khoản nhân viên/quản trị của bạn vừa bị KHÓA hoặc NGỪNG HOẠT ĐỘNG. Hệ thống đã tự động đăng xuất.');
            router.push('/login');
          }
        }
      }
    };
  } catch (e) {
    console.error('Lỗi BroadcastChannel admin App.vue:', e);
  }
});

onBeforeUnmount(() => {
  if (adminBcChannel) {
    adminBcChannel.close();
  }
});
</script>

<template>
  <div class="app-container admin-mode">
    <!-- Main Content Shell for Admin & Staff Portal -->
    <main class="admin-main-wrapper">
      <router-view v-slot="{ Component, route }">
        <transition name="fade" mode="out-in">
          <keep-alive>
            <component :is="Component" :key="route.path" />
          </keep-alive>
        </transition>
      </router-view>
    </main>

    <!-- AI Chat Widget -->
    <AIChatWidget />
  </div>
</template>

<style>
/* Base Admin App Layout reset */
html, body {
  margin: 0;
  padding: 0;
  font-family: 'Plus Jakarta Sans', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  background-color: #f8f9fc;
  color: #1e293b;
  min-height: 100vh;
}

.app-container.admin-mode {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f8f9fc;
}

.admin-main-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.15s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
