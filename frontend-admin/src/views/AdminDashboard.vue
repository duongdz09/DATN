<template>
  <AdminLayout>
    <div class="admin-dashboard">
      <h1 class="page-title">Tổng quan</h1>
      <p class="welcome-text">Chào mừng bạn quay lại với hệ thống quản lý</p>
      
      <!-- Loading State -->
      <div v-if="loading" class="loading-panel">
        <div class="spinner"></div>
        <p>Đang tải thông tin tổng quan...</p>
      </div>

      <div v-else class="dashboard-content">
        <div class="stat-grid">
          <!-- Card 1: Tổng sản phẩm -->
          <div class="stat-card">
            <div class="stat-card-top">
              <div class="stat-icon bg-blue">
                <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="#2563eb" stroke-width="2.5">
                  <path d="M6 2L3 6v14a2 2 0 002 2h14a2 2 0 002-2V6l-3-4H6z" />
                  <line x1="3" y1="6" x2="21" y2="6" />
                  <path d="M16 10a4 4 0 01-8 0" />
                </svg>
              </div>
              <span class="stat-percentage text-blue">Sản phẩm</span>
            </div>
            <div class="stat-card-bottom">
              <span class="stat-label">Tổng mẫu giày</span>
              <span class="stat-val">{{ stats.totalProducts.toLocaleString() }}</span>
            </div>
          </div>

          <!-- Card 2: Đơn hàng -->
          <div class="stat-card">
            <div class="stat-card-top">
              <div class="stat-icon bg-green">
                <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="#10b981" stroke-width="2.5">
                  <circle cx="9" cy="21" r="1" />
                  <circle cx="20" cy="21" r="1" />
                  <path d="M1 1h4l2.68 13.39a2 2 0 002 1.61h9.72a2 2 0 002-1.61L23 6H6" />
                </svg>
              </div>
              <span class="stat-percentage text-green">Giao dịch</span>
            </div>
            <div class="stat-card-bottom">
              <span class="stat-label">Tổng số đơn hàng</span>
              <span class="stat-val">{{ stats.totalOrders.toLocaleString() }}</span>
            </div>
          </div>

          <!-- Card 3: Khách hàng -->
          <div class="stat-card">
            <div class="stat-card-top">
              <div class="stat-icon bg-purple">
                <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="#8b5cf6" stroke-width="2.5">
                  <path d="M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2" />
                  <circle cx="9" cy="7" r="4" />
                  <path d="M23 21v-2a4 4 0 00-3-3.87" />
                  <path d="M16 3.13a4 4 0 010 7.75" />
                </svg>
              </div>
              <span class="stat-percentage text-purple">Khách hàng</span>
            </div>
            <div class="stat-card-bottom">
              <span class="stat-label">Tổng số khách hàng</span>
              <span class="stat-val">{{ stats.totalCustomers.toLocaleString() }}</span>
            </div>
          </div>

          <!-- Card 4: Doanh thu -->
          <div class="stat-card">
            <div class="stat-card-top">
              <div class="stat-icon bg-orange">
                <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="#f97316" stroke-width="2.5">
                  <line x1="18" y1="20" x2="18" y2="10" />
                  <line x1="12" y1="20" x2="12" y2="4" />
                  <line x1="6" y1="20" x2="6" y2="14" />
                </svg>
              </div>
              <span class="stat-percentage text-orange">Doanh số</span>
            </div>
            <div class="stat-card-bottom">
              <span class="stat-label">Tổng doanh thu</span>
              <span class="stat-val">{{ formatPrice(stats.totalRevenue) }}</span>
            </div>
          </div>
        </div>

        <div class="admin-content-grid">
          <div class="panel">
            <div class="panel-header">
              <h3 class="panel-title">Đơn hàng mới nhất</h3>
              <router-link to="/admin/orders" class="view-all-link">Xem tất cả đơn hàng &rarr;</router-link>
            </div>
            <div class="table-container">
              <table class="admin-table">
                <thead>
                  <tr>
                    <th>MÃ ĐƠN</th>
                    <th>KHÁCH HÀNG</th>
                    <th>SỐ ĐIỆN THOẠI</th>
                    <th>PHƯƠNG THỨC</th>
                    <th>TỔNG TIỀN</th>
                    <th>TRẠNG THÁI</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="order in orders" :key="order.id">
                    <td class="col-code">
                      <router-link :to="`/admin/orders?keyword=${order.orderCode}&orderCode=${order.orderCode}`" class="code-link-dash">
                        #{{ order.orderCode }}
                      </router-link>
                    </td>
                    <td>
                      <router-link :to="`/admin/customers?keyword=${order.customerPhone || order.customerName}`" class="customer-link-dash" style="text-decoration: none; color: inherit;">
                        <div class="customer-cell">
                          <span class="customer-name" style="color: #2563eb; text-decoration: underline; cursor: pointer;">{{ order.customerName }}</span>
                          <span class="customer-username">@{{ order.customerUsername || 'Khách lẻ' }}</span>
                        </div>
                      </router-link>
                    </td>
                    <td>{{ order.customerPhone || 'Không có' }}</td>
                    <td>{{ order.paymentMethod }}</td>
                    <td class="col-price font-bold text-indigo">{{ formatPrice(order.totalAmount) }}</td>
                    <td>
                      <span :class="['status-badge', getStatusClass(order.status)]">
                        {{ getStatusText(order.status) }}
                      </span>
                    </td>
                  </tr>
                  <tr v-if="orders.length === 0">
                    <td colspan="6" class="empty-row text-center text-muted">Chưa có giao dịch nào được ghi nhận.</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue';
import AdminLayout from '../components/AdminLayout.vue';
import * as analyticsService from '../services/analyticsService';
import * as orderService from '../services/orderService';

const loading = ref(true);
const stats = ref({
  totalProducts: 0,
  totalOrders: 0,
  totalCustomers: 0,
  totalRevenue: 0
});
const orders = ref([]);

let adminDataBcChannel = null;

onMounted(async () => {
  try {
    adminDataBcChannel = new BroadcastChannel('admin_data_channel');
    adminDataBcChannel.onmessage = async (event) => {
      if (event.data.type === 'ORDER_UPDATED' || event.data.type === 'INVOICE_UPDATED' || event.data.type === 'CUSTOMER_UPDATED') {
        console.log('[Dashboard] Data changed broadcast received. Refreshing...');
        await loadDashboardData();
      }
    };
  } catch (err) {
    console.error('Lỗi khi thiết lập BroadcastChannel cho Admin Dashboard:', err);
  }

  await loadDashboardData();
});

onBeforeUnmount(() => {
  if (adminDataBcChannel) {
    adminDataBcChannel.close();
  }
});

async function loadDashboardData() {
  loading.value = true;
  try {
    // 1. Fetch statistics
    const analyticsResponse = await analyticsService.getAnalytics();
    const analytics = analyticsResponse.value ? analyticsResponse.value : (analyticsResponse.data ? analyticsResponse.data : {});
    
    stats.value.totalProducts = analytics.totalProducts || 0;
    stats.value.totalOrders = analytics.totalOrders || 0;
    stats.value.totalCustomers = analytics.totalCustomers || 0;
    stats.value.totalRevenue = analytics.totalRevenue || 0;

    // 2. Fetch top 5 recent orders
    const ordersResponse = await orderService.getOrders({ page: 0, size: 5 });
    const orderListResponse = ordersResponse.value ? ordersResponse.value : (ordersResponse.data ? ordersResponse.data : {});
    orders.value = orderListResponse.content || [];
  } catch (error) {
    console.error('Lỗi nạp thông tin tổng quan dashboard:', error);
  } finally {
    loading.value = false;
  }
}

import { formatPrice } from '../utils/format';

function getStatusText(status) {
  switch (status) {
    case 0: return 'Chờ xác nhận';
    case 1: return 'Chờ giao hàng';
    case 2: return 'Đang giao';
    case 3: return 'Đã giao';
    case 4: return 'Đã hủy';
    default: return 'Không rõ';
  }
}

function getStatusClass(status) {
  switch (status) {
    case 0: return 'pending';
    case 1: return 'confirmed';
    case 2: return 'shipping';
    case 3: return 'completed';
    case 4: return 'cancelled';
    default: return '';
  }
}
</script>

<style scoped>
.admin-dashboard {
  padding: 0;
}

.page-title {
  font-size: 1.8rem;
  font-weight: 700;
  color: #0f172a;
  margin-bottom: 0.2rem;
  letter-spacing: -0.5px;
}

.welcome-text {
  font-size: 0.9rem;
  color: #64748b;
  margin-bottom: 2rem;
}

.loading-panel {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  text-align: center;
  padding: 6rem 2rem;
  color: #64748b;
  box-shadow: 0 10px 15px -3px rgba(15, 23, 42, 0.02);
}

.spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #f1f5f9;
  border-top-color: #2563eb;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.dashboard-content {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.5rem;
  margin-bottom: 1rem;
}

.stat-card {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  padding: 1.5rem;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  box-shadow: 0 4px 6px -1px rgba(15, 23, 42, 0.02), 0 2px 4px -1px rgba(15, 23, 42, 0.01);
  transition: transform 0.22s cubic-bezier(0.4, 0, 0.2, 1), box-shadow 0.22s cubic-bezier(0.4, 0, 0.2, 1), border-color 0.22s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 20px -8px rgba(37, 99, 235, 0.15);
  border-color: rgba(37, 99, 235, 0.25);
}

.stat-card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-icon {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.01);
}

.stat-icon.bg-blue {
  background-color: rgba(37, 99, 235, 0.08);
}

.stat-icon.bg-green {
  background-color: rgba(16, 185, 129, 0.08);
}

.stat-icon.bg-purple {
  background-color: rgba(139, 92, 246, 0.08);
}

.stat-icon.bg-orange {
  background-color: rgba(249, 115, 22, 0.08);
}

.stat-percentage {
  font-size: 0.72rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.text-blue { color: #2563eb; }
.text-green { color: #10b981; }
.text-purple { color: #8b5cf6; }
.text-orange { color: #f97316; }

.stat-card-bottom {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.stat-label {
  font-size: 0.82rem;
  color: #64748b;
  font-weight: 550;
}

.stat-val {
  font-size: 1.7rem;
  font-weight: 800;
  color: #0f172a;
  letter-spacing: -0.5px;
}

.admin-content-grid {
  display: grid;
  grid-template-columns: 1fr;
}

.panel {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  padding: 1.75rem;
  border-radius: 16px;
  box-shadow: 0 4px 6px -1px rgba(15, 23, 42, 0.02);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.25rem;
}

.panel-title {
  font-size: 1.05rem;
  font-weight: 700;
  color: #0f172a;
  letter-spacing: -0.3px;
}

.view-all-link {
  font-size: 0.85rem;
  font-weight: 600;
  color: #2563eb;
  text-decoration: none;
  transition: color 0.15s ease;
}

.view-all-link:hover {
  color: #1d4ed8;
}

.table-container {
  overflow-x: auto;
  border: 1px solid #f1f5f9;
  border-radius: 12px;
}

.admin-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.88rem;
}

.admin-table th, .admin-table td {
  padding: 1rem 1.25rem;
  text-align: left;
  border-bottom: 1px solid #f1f5f9;
}

.admin-table th {
  color: #475569;
  font-weight: 700;
  text-transform: uppercase;
  font-size: 0.7rem;
  letter-spacing: 0.5px;
  background-color: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
}

.col-code {
  font-weight: 800;
  color: #0f172a;
  font-family: monospace;
  font-size: 0.95rem;
}

.customer-cell {
  display: flex;
  flex-direction: column;
}

.customer-name {
  font-weight: 600;
  color: #0f172a;
}

.customer-username {
  font-size: 0.75rem;
  color: #64748b;
}

.col-price {
  color: #2563eb;
}

.font-bold {
  font-weight: 600;
}

.status-badge {
  font-size: 0.7rem;
  font-weight: 700;
  padding: 0.25rem 0.55rem;
  border-radius: 50px;
  display: inline-block;
  text-transform: uppercase;
  letter-spacing: 0.3px;
}

.status-badge.pending {
  background-color: rgba(37, 99, 235, 0.08);
  color: #2563eb;
}

.status-badge.confirmed {
  background-color: rgba(6, 182, 212, 0.08);
  color: #06b6d4;
}

.status-badge.shipping {
  background-color: rgba(245, 158, 11, 0.08);
  color: #f59e0b;
}

.status-badge.completed {
  background-color: rgba(16, 185, 129, 0.08);
  color: #10b981;
}

.status-badge.cancelled {
  background-color: rgba(239, 68, 68, 0.08);
  color: #ef4444;
}

.empty-row {
  padding: 3rem !important;
}

@media (max-width: 1024px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }
}

.code-link-dash {
  color: #2563eb;
  text-decoration: none;
  font-weight: 800;
  font-family: monospace;
}
.code-link-dash:hover {
  text-decoration: underline;
}
</style>

