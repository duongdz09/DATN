import { createRouter, createWebHistory } from 'vue-router';
import Home from '../views/Home.vue';
import Products from '../views/Products.vue';
import ProductDetail from '../views/ProductDetail.vue';
import Cart from '../views/Cart.vue';
import Checkout from '../views/Checkout.vue';
import AdminDashboard from '../views/AdminDashboard.vue';
import AdminProducts from '../views/AdminProducts.vue';
import AdminProductForm from '../views/AdminProductForm.vue';
import AdminAttributes from '../views/AdminAttributes.vue';
import AdminCustomers from '../views/AdminCustomers.vue';
import AdminStaffs from '../views/AdminStaffs.vue';
import AdminPromotions from '../views/AdminPromotions.vue';
import AdminAnalytics from '../views/AdminAnalytics.vue';
import AdminOrders from '../views/AdminOrders.vue';
import AdminInvoices from '../views/AdminInvoices.vue';
import AdminPOS from '../views/AdminPOS.vue';
import AdminVouchers from '../views/AdminVouchers.vue';
import AdminReturns from '../views/AdminReturns.vue';
import AdminSuppliers from '../views/AdminSuppliers.vue';
import AdminImports from '../views/AdminImports.vue';
import AdminChat from '../views/AdminChat.vue';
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
  },
  {
    path: '/admin',
    name: 'AdminDashboard',
    component: AdminDashboard,
    meta: { requiresAdmin: true },
  },
  {
    path: '/admin/products',
    name: 'AdminProducts',
    component: AdminProducts,
  },
  {
    path: '/admin/products/new',
    name: 'AdminProductCreate',
    component: AdminProductForm,
    meta: { requiresAdmin: true },
  },
  {
    path: '/admin/products/:id/edit',
    name: 'AdminProductEdit',
    component: AdminProductForm,
    props: true,
    meta: { requiresAdmin: true },
  },
  {
    path: '/admin/attributes',
    name: 'AdminAttributes',
    component: AdminAttributes,
    meta: { requiresAdmin: true },
  },
  {
    path: '/admin/customers',
    name: 'AdminCustomers',
    component: AdminCustomers,
  },
  {
    path: '/admin/staffs',
    name: 'AdminStaffs',
    component: AdminStaffs,
    meta: { requiresAdmin: true },
  },
  {
    path: '/admin/promotions',
    name: 'AdminPromotions',
    component: AdminPromotions,
    meta: { requiresAdmin: true },
  },
  {
    path: '/admin/vouchers',
    name: 'AdminVouchers',
    component: AdminVouchers,
    meta: { requiresAdmin: true },
  },
  {
    path: '/admin/analytics',
    name: 'AdminAnalytics',
    component: AdminAnalytics,
    meta: { requiresAdmin: true },
  },
  {
    path: '/admin/orders',
    name: 'AdminOrders',
    component: AdminOrders,
  },
  {
    path: '/admin/invoices',
    name: 'AdminInvoices',
    component: AdminInvoices,
  },
  {
    path: '/admin/pos',
    name: 'AdminPOS',
    component: AdminPOS,
  },
  {
    path: '/admin/returns',
    name: 'AdminReturns',
    component: AdminReturns,
  },
  {
    path: '/admin/suppliers',
    name: 'AdminSuppliers',
    component: AdminSuppliers,
    meta: { requiresAdmin: true },
  },
  {
    path: '/admin/imports',
    name: 'AdminImports',
    component: AdminImports,
    meta: { requiresAdmin: true },
  },
  {
    path: '/admin/chat',
    name: 'AdminChat',
    component: AdminChat,
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

import { useAuthStore } from '../stores/auth';

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore();
  
  if (to.meta.requiresAdmin && !authStore.isAdmin) {
    alert('Tài khoản của bạn không có quyền truy cập vào màn hình này!');
    next('/admin/pos');
  } else {
    next();
  }
});

export default router;
