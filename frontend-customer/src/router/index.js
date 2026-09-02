import { createRouter, createWebHistory } from 'vue-router';
import Home from '../views/Home.vue';
import Products from '../views/Products.vue';
import ProductDetail from '../views/ProductDetail.vue';
import Cart from '../views/Cart.vue';
import Checkout from '../views/Checkout.vue';
import Auth from '../views/Auth.vue';
import OrderTracking from '../views/OrderTracking.vue';

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home,
  },
  {
    path: '/products',
    name: 'Products',
    component: Products,
  },
  {
    path: '/products/:id',
    name: 'ProductDetail',
    component: ProductDetail,
    props: true,
  },
  {
    path: '/cart',
    name: 'Cart',
    component: Cart,
  },
  {
    path: '/checkout',
    name: 'Checkout',
    component: Checkout,
  },
  {
    path: '/login',
    name: 'Auth',
    component: Auth,
  },
  {
    path: '/account',
    name: 'OrderTracking',
    component: OrderTracking,
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  const userStr = localStorage.getItem('user');
  if (userStr) {
    try {
      const user = JSON.parse(userStr);
      if (user && (user.trangThaiHoatDong === false || user.trangThaiHoatDong === 0)) {
        localStorage.removeItem('user');
        localStorage.removeItem('token');
        if (to.path === '/checkout' || to.path === '/account') {
          alert('⚠️ Tài khoản của bạn hiện đang bị KHÓA hoặc NGỪNG HOẠT ĐỘNG bởi quản trị viên. Không thể truy cập!');
          return next('/login');
        }
      }
    } catch (e) {
      console.warn('Lỗi parse user trong navigation guard:', e);
    }
  }
  next();
});

export default router;
