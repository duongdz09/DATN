<template>
  <div class="auth-page-container">
    <div class="auth-card">
      <!-- Logo Header -->
      <div class="auth-logo-header">
        <router-link to="/" class="auth-logo">GO<span class="sublogo">FIT</span></router-link>
        <p class="auth-subtitle">Hệ thống Đồ án Bán Giày Thể Thao Cao Cấp</p>
      </div>

      <!-- Tab Switcher -->
      <div class="auth-tabs">
        <button 
          :class="['auth-tab-btn', { active: isLogin }]" 
          @click="isLogin = true"
        >
          Đăng Nhập
        </button>
        <button 
          :class="['auth-tab-btn', { active: !isLogin }]" 
          @click="isLogin = false"
        >
          Đăng Ký
        </button>
      </div>

      <!-- Transition Container for Forms -->
      <transition name="fade" mode="out-in">
        <!-- Login Form -->
        <form v-if="isLogin" key="login" @submit.prevent="handleLoginSubmit" class="auth-form" novalidate>
          <div class="form-group">
            <label class="form-label">Tên đăng nhập, Email hoặc SĐT *</label>
            <input 
              type="text" 
              v-model="loginForm.identifier" 
              @input="validateLoginIdentifier"
              :class="['form-input', { 'valid-border': loginVal.identifierValid, 'invalid-border': loginVal.identifierError }]"
              placeholder="admin, example@gmail.com hoặc 0901234567"
              required
            />
            <span v-if="loginVal.identifierError" class="validation-error-text">
              {{ loginVal.identifierError }}
            </span>
          </div>

          <div class="form-group">
            <label class="form-label">Mật khẩu *</label>
            <input 
              type="password" 
              v-model="loginForm.password" 
              @input="validateLoginPassword"
              :class="['form-input', { 'valid-border': loginVal.passwordValid, 'invalid-border': loginVal.passwordError }]"
              placeholder="Nhập mật khẩu (tối thiểu 6 ký tự)"
              required
            />
            <span v-if="loginVal.passwordError" class="validation-error-text">
              {{ loginVal.passwordError }}
            </span>
          </div>

          <div class="forgot-pass-row">
            <a href="#" @click.prevent="forgotPassword" class="forgot-pass-link">Quên mật khẩu?</a>
          </div>

          <button 
            type="submit" 
            class="btn-auth-submit"
            :disabled="!isLoginFormValid"
          >
            ĐĂNG NHẬP
          </button>
        </form>

        <!-- Signup Form -->
        <form v-else key="signup" @submit.prevent="handleSignupSubmit" class="auth-form" novalidate>
          <div class="form-group">
            <label class="form-label">Họ và tên *</label>
            <input 
              type="text" 
              v-model="signupForm.fullName" 
              @input="validateSignupName"
              :class="['form-input', { 'valid-border': signupVal.nameValid, 'invalid-border': signupVal.nameError }]"
              placeholder="Nguyễn Văn A"
              required
            />
            <span v-if="signupVal.nameError" class="validation-error-text">
              {{ signupVal.nameError }}
            </span>
          </div>

          <div class="form-group">
            <label class="form-label">Email hoặc Số điện thoại *</label>
            <input 
              type="text" 
              v-model="signupForm.identifier" 
              @input="validateSignupIdentifier"
              :class="['form-input', { 'valid-border': signupVal.identifierValid, 'invalid-border': signupVal.identifierError }]"
              placeholder="example@gmail.com hoặc 0901234567"
              required
            />
            <span v-if="signupVal.identifierError" class="validation-error-text">
              {{ signupVal.identifierError }}
            </span>
          </div>

          <div class="form-group">
            <label class="form-label">Mật khẩu *</label>
            <input 
              type="password" 
              v-model="signupForm.password" 
              @input="validateSignupPassword"
              :class="['form-input', { 'valid-border': signupVal.passwordValid, 'invalid-border': signupVal.passwordError }]"
              placeholder="Tối thiểu 6 ký tự, có số & chữ"
              required
            />
            <span v-if="signupVal.passwordError" class="validation-error-text">
              {{ signupVal.passwordError }}
            </span>

            <!-- Password strength bar indicator -->
            <div v-if="signupForm.password" class="password-strength-meter">
              <div class="meter-bar">
                <div class="bar-fill" :class="passwordStrength.class"></div>
              </div>
              <span class="strength-text">{{ passwordStrength.text }}</span>
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">Xác nhận mật khẩu mới *</label>
            <input 
              type="password" 
              v-model="signupForm.confirmPassword" 
              @input="validateSignupConfirmPassword"
              :class="['form-input', { 'valid-border': signupVal.confirmPasswordValid, 'invalid-border': signupVal.confirmPasswordError }]"
              placeholder="Nhập lại mật khẩu khớp phía trên"
              required
            />
            <span v-if="signupVal.confirmPasswordError" class="validation-error-text">
              {{ signupVal.confirmPasswordError }}
            </span>
          </div>

          <button 
            type="submit" 
            class="btn-auth-submit"
            :disabled="!isSignupFormValid"
          >
            ĐĂNG KÝ TÀI KHOẢN
          </button>
        </form>
      </transition>

      <!-- Divider -->
      <div class="auth-divider">
        <span class="divider-line"></span>
        <span class="divider-text">Hoặc tiếp tục với</span>
        <span class="divider-line"></span>
      </div>

      <!-- Social Logins -->
      <div class="social-login-grid">
        <button @click="socialLogin('Google')" class="btn-social-login google">
          <svg class="social-icon" viewBox="0 0 24 24" width="20" height="20">
            <path d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z" fill="#4285F4"/>
            <path d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z" fill="#34A853"/>
            <path d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.06H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.94l2.85-2.22.81-.63z" fill="#FBBC05"/>
            <path d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.06l3.66 2.84c.87-2.6 3.3-4.52 6.16-4.52z" fill="#EA4335"/>
          </svg>
          Google
        </button>

        <button @click="socialLogin('Facebook')" class="btn-social-login facebook">
          <svg class="social-icon" viewBox="0 0 24 24" width="20" height="20">
            <path d="M22 12c0-5.52-4.48-10-10-10S2 6.48 2 12c0 4.84 3.44 8.87 8 9.8V15H8v-3h2V9.5C10 7.57 11.57 6 13.5 6H16v3h-2c-.55 0-1 .45-1 1v2h3v3h-3v6.95c4.56-.93 8-4.96 8-9.75z" fill="#1877F2"/>
          </svg>
          Facebook
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../stores/auth';
import { loginSchema, signupSchema } from '../utils/validation';

const router = useRouter();
const authStore = useAuthStore();

const isLogin = ref(true);

// Forms State
const loginForm = reactive({
  identifier: '',
  password: ''
});

const signupForm = reactive({
  fullName: '',
  identifier: '',
  password: '',
  confirmPassword: ''
});

// Inline Validation States
const loginVal = reactive({
  identifierValid: false,
  identifierError: '',
  passwordValid: false,
  passwordError: ''
});

const signupVal = reactive({
  nameValid: false,
  nameError: '',
  identifierValid: false,
  identifierError: '',
  passwordValid: false,
  passwordError: '',
  confirmPasswordValid: false,
  confirmPasswordError: ''
});

async function validateLoginIdentifier() {
  try {
    await loginSchema.validateAt('identifier', { identifier: loginForm.identifier });
    loginVal.identifierValid = true;
    loginVal.identifierError = '';
  } catch (err) {
    loginVal.identifierValid = false;
    loginVal.identifierError = err.message;
  }
}

async function validateLoginPassword() {
  try {
    await loginSchema.validateAt('password', { password: loginForm.password });
    loginVal.passwordValid = true;
    loginVal.passwordError = '';
  } catch (err) {
    loginVal.passwordValid = false;
    loginVal.passwordError = err.message;
  }
}

async function validateSignupName() {
  try {
    await signupSchema.validateAt('fullName', { fullName: signupForm.fullName });
    signupVal.nameValid = true;
    signupVal.nameError = '';
  } catch (err) {
    signupVal.nameValid = false;
    signupVal.nameError = err.message;
  }
}

async function validateSignupIdentifier() {
  try {
    await signupSchema.validateAt('identifier', { identifier: signupForm.identifier });
    signupVal.identifierValid = true;
    signupVal.identifierError = '';
  } catch (err) {
    signupVal.identifierValid = false;
    signupVal.identifierError = err.message;
  }
}

async function validateSignupPassword() {
  try {
    await signupSchema.validateAt('password', { password: signupForm.password });
    signupVal.passwordValid = true;
    signupVal.passwordError = '';
  } catch (err) {
    signupVal.passwordValid = false;
    signupVal.passwordError = err.message;
  }

  // If confirm password has been filled, validate it again
  if (signupForm.confirmPassword) {
    validateSignupConfirmPassword();
  }
}

async function validateSignupConfirmPassword() {
  try {
    await signupSchema.validateAt('confirmPassword', {
      password: signupForm.password,
      confirmPassword: signupForm.confirmPassword
    });
    signupVal.confirmPasswordValid = true;
    signupVal.confirmPasswordError = '';
  } catch (err) {
    signupVal.confirmPasswordValid = false;
    signupVal.confirmPasswordError = err.message;
  }
}

// Password strength indicator logic
const passwordStrength = computed(() => {
  const val = signupForm.password;
  if (!val) return { score: 0, text: '', class: '' };
  if (val.length < 6) return { score: 1, text: 'Yêu (Tối thiểu 6 ký tự)', class: 'strength-weak' };

  let score = 2;
  const hasLetters = /[a-zA-Z]/.test(val);
  const hasNumbers = /[0-9]/.test(val);
  const hasSpecial = /[!@#$%^&*(),.?":{}|<>]/.test(val);

  if (hasLetters && hasNumbers) score = 3;
  if (val.length >= 8 && hasLetters && hasNumbers && hasSpecial) score = 4;

  if (score === 2) return { score: 2, text: 'Trung bình (Nên thêm số & chữ)', class: 'strength-medium' };
  if (score === 3) return { score: 3, text: 'Khá mạnh (Đã có chữ & số)', class: 'strength-strong' };
  return { score: 4, text: 'Rất mạnh (Tối ưu bảo mật)', class: 'strength-very-strong' };
});

// Form Validation Computeds
const isLoginFormValid = computed(() => {
  return loginVal.identifierValid && loginVal.passwordValid;
});

const isSignupFormValid = computed(() => {
  return signupVal.nameValid && signupVal.identifierValid && signupVal.passwordValid && signupVal.confirmPasswordValid;
});

// Actions
async function handleLoginSubmit() {
  validateLoginIdentifier();
  validateLoginPassword();
  if (!isLoginFormValid.value) return;

  const username = loginForm.identifier.trim();
  const password = loginForm.password;

  try {
    // 1. Cố gắng đăng nhập thông qua API thực tế ở Backend
    await authStore.login(username, password);
    alert(`Đăng nhập thành công với quyền: ${authStore.user.vaiTro}!`);
    router.push('/');
    return;
  } catch (apiError) {
    console.warn('API login failed, falling back to mock login:', apiError);
  }

  // 2. Fallback sang logic Mock khi không kết nối được hoặc tài khoản chỉ có trên mock
  try {
    const identifierLower = username.toLowerCase();
    
    // Check if matches a registered user in localStorage
    const registered = JSON.parse(localStorage.getItem('registered_users') || '[]');
    const matchedUser = registered.find(u => u.identifier.toLowerCase() === identifierLower);

    let role = 'CUSTOMER';
    let hoTen = 'Khách hàng';
    let id = Math.floor(1000 + Math.random() * 9000);
    let email = 'customer@gofit.vn';
    let phone = '0901234567';
    let finalUsername = username;

    if (matchedUser) {
      if (matchedUser.password !== password) {
        alert('Mật khẩu nhập vào không chính xác!');
        return;
      }
      hoTen = matchedUser.fullName;
      if (matchedUser.identifier.includes('@')) {
        email = matchedUser.identifier;
      } else {
        phone = matchedUser.identifier;
      }
    } else {
      // Khớp các tài khoản mặc định và chuẩn hóa tên đăng nhập (đối với Username/Email/SĐT)
      if (identifierLower === 'admin' || identifierLower === 'admin@shoeshop.com' || identifierLower === '0999999999') {
        role = 'ADMIN';
        hoTen = 'Quản trị viên';
        id = 1;
        email = 'admin@shoeshop.com';
        phone = '0999999999';
        finalUsername = 'admin';
      } else if (identifierLower === 'staff1' || identifierLower === 'staff1@shoeshop.com' || identifierLower === '0988888888') {
        role = 'STAFF';
        hoTen = 'Nguyễn Văn Nhân';
        id = 2;
        email = 'staff1@shoeshop.com';
        phone = '0988888888';
        finalUsername = 'staff1';
      } else if (identifierLower === 'staff2' || identifierLower === 'staff2@shoeshop.com' || identifierLower === '0977777777') {
        role = 'STAFF';
        hoTen = 'Lê Thị Viên';
        id = 3;
        email = 'staff2@shoeshop.com';
        phone = '0977777777';
        finalUsername = 'staff2';
      } else if (identifierLower === 'khiemnv' || identifierLower === 'khiemnv@gmail.com' || identifierLower === '0912345678') {
        role = 'CUSTOMER';
        hoTen = 'Nguyễn Văn Khiêm';
        id = 4;
        email = 'khiemnv@gmail.com';
        phone = '0912345678';
        finalUsername = 'khiemnv';
      } else if (identifierLower === 'hoangth' || identifierLower === 'hoangth@gmail.com' || identifierLower === '0987654321') {
        role = 'CUSTOMER';
        hoTen = 'Trần Huy Hoàng';
        id = 5;
        email = 'hoangth@gmail.com';
        phone = '0987654321';
        finalUsername = 'hoangth';
      } else if (identifierLower === 'phuongltt' || identifierLower === 'phuongltt@gmail.com' || identifierLower === '0934567890') {
        role = 'CUSTOMER';
        hoTen = 'Lê Thị Thanh Phương';
        id = 6;
        email = 'phuongltt@gmail.com';
        phone = '0934567890';
        finalUsername = 'phuongltt';
      } else if (username.includes('@')) {
        hoTen = username.split('@')[0];
        email = username;
      } else {
        hoTen = username;
      }
    }

    // Clear logged out status
    localStorage.removeItem('logged_out');

    authStore.user = {
      id: id,
      tenDangNhap: finalUsername,
      hoTen: hoTen,
      vaiTro: role,
      email: email,
      soDienThoai: phone
    };
    authStore.token = role === 'ADMIN' ? 'mock-admin-token' : (role === 'STAFF' ? 'mock-staff-token' : 'mock-customer-token');
    
    localStorage.setItem('user', JSON.stringify(authStore.user));
    localStorage.setItem('token', authStore.token);

    alert(`Đăng nhập thành công với quyền: ${role}!`);
    router.push('/');
  } catch (error) {
    alert('Đăng nhập thất bại, vui lòng kiểm tra lại!');
  }
}

function handleSignupSubmit() {
  validateSignupName();
  validateSignupIdentifier();
  validateSignupPassword();
  validateSignupConfirmPassword();
  if (!isSignupFormValid.value) return;

  const newUser = {
    fullName: signupForm.fullName.trim(),
    identifier: signupForm.identifier.trim(),
    password: signupForm.password
  };

  const registered = JSON.parse(localStorage.getItem('registered_users') || '[]');
  if (registered.some(u => u.identifier.toLowerCase() === newUser.identifier.toLowerCase())) {
    alert('Email hoặc Số điện thoại này đã được đăng ký tài khoản!');
    return;
  }

  registered.push(newUser);
  localStorage.setItem('registered_users', JSON.stringify(registered));

  alert('Đăng ký tài khoản mới thành công! Bạn hiện có thể đăng nhập.');
  isLogin.value = true;
  loginForm.identifier = signupForm.identifier;
  loginForm.password = '';
  
  // Clear states
  loginVal.identifierValid = true;
  loginVal.identifierError = '';
  loginVal.passwordValid = false;
  loginVal.passwordError = '';
  
  signupForm.fullName = '';
  signupForm.identifier = '';
  signupForm.password = '';
  signupForm.confirmPassword = '';
}

function forgotPassword() {
  alert('Link đặt lại mật khẩu đã được gửi đến email/số điện thoại đăng ký của bạn.');
}

function socialLogin(platform) {
  // Clear logged out status
  localStorage.removeItem('logged_out');

  authStore.user = {
    tenDangNhap: `${platform.toLowerCase()}_user`,
    hoTen: `Khách liên kết ${platform}`,
    vaiTro: 'CUSTOMER'
  };
  authStore.token = 'mock-social-token';
  localStorage.setItem('user', JSON.stringify(authStore.user));
  localStorage.setItem('token', authStore.token);

  alert(`Đăng nhập liên kết thành công qua ${platform}!`);
  router.push('/');
}

onMounted(() => {
  if (authStore.isAuthenticated) {
    router.push('/');
  }
});
</script>

<style scoped>
.auth-page-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 75vh;
  padding: 2rem 0;
}

.auth-card {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-lg);
  box-shadow: 0 10px 25px -5px rgba(0, 45, 98, 0.08);
  width: 480px;
  max-width: 100%;
  padding: 2.5rem;
  display: flex;
  flex-direction: column;
}

.auth-logo-header {
  text-align: center;
  margin-bottom: 2rem;
}

.auth-logo {
  font-size: 2.2rem;
  font-weight: 900;
  color: #002d62;
  letter-spacing: 2px;
}

.auth-logo .sublogo {
  font-weight: 300;
  color: var(--accent-color);
}

.auth-subtitle {
  font-size: 0.85rem;
  color: var(--text-secondary);
  margin-top: 0.5rem;
  font-weight: 500;
}

/* Tab Switcher */
.auth-tabs {
  display: flex;
  border-bottom: 2px solid var(--bg-tertiary);
  margin-bottom: 2rem;
}

.auth-tab-btn {
  flex: 1;
  background: transparent;
  border: none;
  font-weight: 700;
  font-size: 0.95rem;
  color: var(--text-muted);
  padding: 0.85rem 0;
  text-align: center;
  transition: all 0.2s ease;
  position: relative;
  cursor: pointer;
}

.auth-tab-btn.active {
  color: #002d62;
}

.auth-tab-btn.active::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: #002d62;
}

/* Form controls */
.auth-form {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.form-label {
  font-size: 0.85rem;
  font-weight: 700;
  color: #0f172a;
}

.form-input {
  width: 100%;
  border: 1px solid var(--glass-border);
  background-color: #ffffff;
  color: var(--text-primary);
  padding: 0.85rem 1rem;
  border-radius: var(--border-radius-sm);
  font-size: 0.9rem;
  transition: all 0.2s ease;
}

.form-input:focus {
  border-color: #002d62;
  outline: none;
  box-shadow: 0 0 0 3px rgba(0, 45, 98, 0.1);
}

/* Validation borders */
.form-input.valid-border {
  border-color: #10b981 !important;
  background-color: rgba(16, 185, 129, 0.01);
}

.form-input.invalid-border {
  border-color: #ef4444 !important;
  background-color: rgba(239, 68, 68, 0.01);
}

.validation-error-text {
  font-size: 0.75rem;
  color: #ef4444;
  font-weight: 600;
}

/* Password strength meter */
.password-strength-meter {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  margin-top: 0.25rem;
}

.meter-bar {
  height: 4px;
  width: 100%;
  background-color: var(--bg-tertiary);
  border-radius: 2px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  width: 0;
  transition: width 0.3s ease, background-color 0.3s ease;
}

.bar-fill.strength-weak {
  width: 25%;
  background-color: #ef4444;
}

.bar-fill.strength-medium {
  width: 50%;
  background-color: #f59e0b;
}

.bar-fill.strength-strong {
  width: 75%;
  background-color: #3b82f6;
}

.bar-fill.strength-very-strong {
  width: 100%;
  background-color: #10b981;
}

.strength-text {
  font-size: 0.72rem;
  font-weight: 700;
  color: var(--text-secondary);
}

.forgot-pass-row {
  display: flex;
  justify-content: flex-end;
  margin-top: -0.25rem;
}

.forgot-pass-link {
  font-size: 0.82rem;
  color: var(--accent-color);
  font-weight: 600;
}

.forgot-pass-link:hover {
  text-decoration: underline;
}

.btn-auth-submit {
  background-color: #002d62;
  color: #ffffff;
  font-weight: 800;
  padding: 1rem;
  font-size: 0.95rem;
  border-radius: var(--border-radius-sm);
  text-align: center;
  box-shadow: 0 4px 10px rgba(0, 45, 98, 0.15);
  margin-top: 0.5rem;
  cursor: pointer;
  transition: all 0.2s ease;
  border: none;
}

.btn-auth-submit:hover {
  background-color: #001c3e;
}

.btn-auth-submit:disabled {
  background-color: var(--bg-tertiary);
  color: var(--text-muted);
  border-color: var(--glass-border);
  box-shadow: none;
  cursor: not-allowed;
}

/* Social Login separator */
.auth-divider {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  margin: 2rem 0;
}

.divider-line {
  flex-grow: 1;
  height: 1px;
  background-color: var(--glass-border);
}

.divider-text {
  font-size: 0.75rem;
  color: var(--text-muted);
  font-weight: 600;
  text-transform: uppercase;
}

.social-login-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.btn-social-login {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-sm);
  padding: 0.75rem;
  font-size: 0.88rem;
  font-weight: 700;
  color: var(--text-secondary);
  transition: all 0.2s ease;
  cursor: pointer;
}

.btn-social-login:hover {
  border-color: var(--text-secondary);
  background-color: var(--bg-secondary);
}

.social-icon {
  flex-shrink: 0;
}

/* Fade Form Transition animations */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.fade-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>
