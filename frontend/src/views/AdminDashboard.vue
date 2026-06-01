<template>
  <AdminLayout>
    <div class="admin-dashboard">
      <h1 class="page-title">Tổng quan</h1>
      <p class="welcome-text">Chào mừng bạn quay lại với hệ thống quản lý</p>
      
      <div class="stat-grid">
        <!-- Card 1: Tổng sản phẩm -->
        <div class="stat-card">
          <div class="stat-card-top">
            <div class="stat-icon bg-blue">
              <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="#3b82f6" stroke-width="2.5">
                <path d="M6 2L3 6v14a2 2 0 002 2h14a2 2 0 002-2V6l-3-4H6z" />
                <line x1="3" y1="6" x2="21" y2="6" />
                <path d="M16 10a4 4 0 01-8 0" />
              </svg>
            </div>
            <span class="stat-percentage">+12%</span>
          </div>
          <div class="stat-card-bottom">
            <span class="stat-label">Tổng sản phẩm</span>
            <span class="stat-val">1,234</span>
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
            <span class="stat-percentage">+8%</span>
          </div>
          <div class="stat-card-bottom">
            <span class="stat-label">Đơn hàng</span>
            <span class="stat-val">856</span>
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
            <span class="stat-percentage">+23%</span>
          </div>
          <div class="stat-card-bottom">
            <span class="stat-label">Khách hàng</span>
            <span class="stat-val">2,543</span>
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
            <span class="stat-percentage">+15%</span>
          </div>
          <div class="stat-card-bottom">
            <span class="stat-label">Doanh thu</span>
            <span class="stat-val">đ45.2M</span>
          </div>
        </div>
      </div>

      <div class="admin-content-grid">
        <div class="panel">
          <h3 class="panel-title">Đơn hàng gần đây</h3>
          <div class="table-container">
            <table class="admin-table">
              <thead>
                <tr>
                  <th>MÃ ĐƠN</th>
                  <th>KHÁCH HÀNG</th>
                  <th>SẢN PHẨM</th>
                  <th>GIÁ</th>
                  <th>TRẠNG THÁI</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="order in orders" :key="order.id">
                  <td class="col-code">{{ order.code }}</td>
                  <td>{{ order.customer }}</td>
                  <td>{{ order.product }}</td>
                  <td class="col-price">{{ formatPrice(order.total) }}</td>
                  <td>
                    <span :class="['status-badge', order.status]">
                      {{ order.statusText }}
                    </span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref } from 'vue';
import AdminLayout from '../components/AdminLayout.vue';

const orders = ref([
  { id: 1, code: 'HĐ001', customer: 'Nguyễn Văn A', product: 'Nike Air Max 90', total: 2500000, status: 'completed', statusText: 'Đã giao' }
]);

function formatPrice(value) {
  return 'đ' + new Intl.NumberFormat('vi-VN').format(value);
}
</script>

<style scoped>
.admin-dashboard {
  padding: 0;
}

.page-title {
  font-size: 1.8rem;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 0.2rem;
}

.welcome-text {
  font-size: 0.9rem;
  color: #64748b;
  margin-bottom: 2rem;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.5rem;
  margin-bottom: 2.5rem;
}

.stat-card {
  background-color: #ffffff;
  border: 1px solid #e3e6f0;
  padding: 1.25rem 1.5rem;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  gap: 1rem;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05), 0 2px 4px -1px rgba(0, 0, 0, 0.03);
}

.stat-card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-icon.bg-blue {
  background-color: #eff6ff;
}

.stat-icon.bg-green {
  background-color: #ecfdf5;
}

.stat-icon.bg-purple {
  background-color: #f5f3ff;
}

.stat-icon.bg-orange {
  background-color: #fff7ed;
}

.stat-percentage {
  font-size: 0.85rem;
  font-weight: 600;
  color: #10b981;
}

.stat-card-bottom {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.stat-label {
  font-size: 0.9rem;
  color: #64748b;
  font-weight: 500;
}

.stat-val {
  font-size: 1.6rem;
  font-weight: 700;
  color: #1e293b;
}

.admin-content-grid {
  display: grid;
  grid-template-columns: 1fr;
}

.panel {
  background-color: #ffffff;
  border: 1px solid #e3e6f0;
  padding: 1.5rem;
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
}

.panel-title {
  font-size: 1.1rem;
  font-weight: 700;
  margin-bottom: 1.2rem;
  color: #1e293b;
}

.table-container {
  overflow-x: auto;
}

.admin-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.9rem;
}

.admin-table th, .admin-table td {
  padding: 1rem 0.8rem;
  text-align: left;
  border-bottom: 1px solid #f1f5f9;
}

.admin-table th {
  color: #64748b;
  font-weight: 700;
  text-transform: uppercase;
  font-size: 0.75rem;
  letter-spacing: 0.5px;
  background-color: #f8f9fc;
}

.col-code {
  font-weight: 700;
  color: #1e293b;
}

.col-price {
  color: #64748b;
}

.status-badge {
  font-size: 0.75rem;
  font-weight: 700;
  padding: 0.25rem 0.6rem;
  border-radius: 50px;
  display: inline-block;
}

.status-badge.completed {
  background-color: #d1fae5;
  color: #065f46;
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
</style>
