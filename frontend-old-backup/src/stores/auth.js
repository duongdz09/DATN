import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import * as authService from '../services/authService';

export const useAuthStore = defineStore('auth', () => {
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'));
  const token = ref(localStorage.getItem('token') || '');

  // Default to ADMIN if no user is set to maintain smooth demo flow (only if they didn't explicitly log out)
  const loggedOut = localStorage.getItem('logged_out') === 'true';
  if (!user.value && !loggedOut) {
    user.value = {
      id: 1,
      tenDangNhap: 'admin',
      hoTen: 'Quản trị viên',
      vaiTro: 'ADMIN'
    };
    token.value = 'mock-admin-token';
    localStorage.setItem('user', JSON.stringify(user.value));
    localStorage.setItem('token', token.value);
  }

  const isAuthenticated = computed(() => !!token.value);
  
  const isAdmin = computed(() => {
    const role = user.value?.vaiTro || '';
    return role === 'ADMIN' || role === 'ROLE_ADMIN';
  });
  
  const isStaff = computed(() => {
    const role = user.value?.vaiTro || '';
    return role === 'STAFF' || role === 'ROLE_STAFF';
  });

  async function login(username, password) {
    try {
      const response = await authService.login(username, password);
      token.value = response.data.token;
      user.value = response.data.user;
      
      localStorage.setItem('token', token.value);
      localStorage.setItem('user', JSON.stringify(user.value));
      return true;
    } catch (error) {
      console.error('Đăng nhập thất bại:', error);
      throw error;
    }
  }

  function switchRole(targetRole) {
    localStorage.removeItem('logged_out');
    if (targetRole === 'ADMIN') {
      user.value = {
        id: 1,
        tenDangNhap: 'admin',
        hoTen: 'Quản trị viên',
        vaiTro: 'ADMIN'
      };
      token.value = 'mock-admin-token';
    } else {
      user.value = {
        id: 2,
        tenDangNhap: 'staff1',
        hoTen: 'Nguyễn Văn Nhân',
        vaiTro: 'STAFF'
      };
      token.value = 'mock-staff-token';
    }
    localStorage.setItem('user', JSON.stringify(user.value));
    localStorage.setItem('token', token.value);
  }

  function logout() {
    user.value = null;
    token.value = '';
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    localStorage.setItem('logged_out', 'true');
  }

  return {
    user,
    token,
    isAuthenticated,
    isAdmin,
    isStaff,
    login,
    switchRole,
    logout,
  };
});
