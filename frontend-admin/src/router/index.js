import { createRouter, createWebHistory } from 'vue-router';
import AdminDashboard from '../views/AdminDashboard.vue';
import AdminProducts from '../views/AdminProducts.vue';
import AdminProductForm from '../views/AdminProductForm.vue';
import AdminAttributes from '../views/AdminAttributes.vue';
import AdminCustomers from '../views/AdminCustomers.vue';
import AdminStaffs from '../views/AdminStaffs.vue';
import AdminPromotions from '../views/AdminPromotions.vue';
import AdminPromotionForm from '../views/AdminPromotionForm.vue';
import AdminAnalytics from '../views/AdminAnalytics.vue';
import AdminOrders from '../views/AdminOrders.vue';
import AdminInvoices from '../views/AdminInvoices.vue';
import AdminPOS from '../views/AdminPOS.vue';
import AdminVouchers from '../views/AdminVouchers.vue';
// import AdminSuppliers from '../views/AdminSuppliers.vue';
// import AdminImports from '../views/AdminImports.vue';
import AdminChat from '../views/AdminChat.vue';
import AdminSchedule from '../views/AdminSchedule.vue';
import AdminShiftHandover from '../views/AdminShiftHandover.vue';
import AdminOpenShift from '../views/AdminOpenShift.vue';
import AdminReviews from '../views/AdminReviews.vue';
import POSCustomerDisplay from '../views/POSCustomerDisplay.vue';
import Auth from '../views/Auth.vue';

const routes = [
  {
    path: '/',
    redirect: '/admin'
  },
  {
    path: '/customer-display',
    name: 'POSCustomerDisplay',
    component: POSCustomerDisplay,
    meta: { public: true }
  },
  {
    path: '/login',
    name: 'Auth',
    component: Auth,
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
    path: '/admin/promotions/new',
    name: 'AdminPromotionCreate',
    component: AdminPromotionForm,
    meta: { requiresAdmin: true },
  },
  {
    path: '/admin/promotions/:id/edit',
    name: 'AdminPromotionEdit',
    component: AdminPromotionForm,
    props: true,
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
    path: '/admin/chat',
    name: 'AdminChat',
    component: AdminChat,
  },
  {
    path: '/admin/schedule',
    redirect: '/admin/open-shift',
  },
  {
    path: '/admin/shift-handover',
    name: 'AdminShiftHandover',
    component: AdminShiftHandover,
    meta: { requiresAdmin: true },
  },
  {
    path: '/admin/open-shift',
    redirect: '/admin/shift-handover'
  },
  {
    path: '/admin/reviews',
    name: 'AdminReviews',
    component: AdminReviews,
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

import { useAuthStore } from '../stores/auth';

router.beforeEach((to, from, next) => {
  if (to.meta && to.meta.public) {
    return next();
  }
  
  const authStore = useAuthStore();
  
  if (!authStore.isAuthenticated && to.name !== 'Auth') {
    next('/login');
  } else if (authStore.isAuthenticated && to.name === 'Auth') {
    if (authStore.isAdmin) {
      next('/admin');
    } else {
      next('/admin/pos');
    }
  } else if (to.meta.requiresAdmin && !authStore.isAdmin) {
    alert('Tài khoản của bạn không có quyền truy cập vào màn hình này!');
    next('/admin/pos');
  } else if (to.meta.requiresAdminOrStaff && !authStore.isAdmin && !authStore.isStaff) {
    alert('Chỉ tài khoản Admin hoặc Thu ngân (Nhân viên) mới có quyền quản lý ca bán hàng!');
    next('/login');
  } else {
    next();
  }
});

export default router;
