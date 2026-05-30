<template>
  <div class="admin-dashboard">
    <h1 class="page-title">Trang Quản Trị Hệ Thống</h1>
    
    <div class="stat-grid">
      <div class="stat-card">
        <span class="stat-label">Doanh thu hôm nay</span>
        <span class="stat-val">12,650,000 đ</span>
      </div>
      <div class="stat-card">
        <span class="stat-label">Số đơn hàng mới</span>
        <span class="stat-val">18 đơn</span>
      </div>
      <div class="stat-card">
        <span class="stat-label">Tổng tồn kho giày</span>
        <span class="stat-val">1,240 đôi</span>
      </div>
    </div>

    <div class="admin-content-grid">
      <div class="panel">
        <h3 class="panel-title">Đơn hàng vừa đặt</h3>
        <table class="admin-table">
          <thead>
            <tr>
              <th>Mã Đơn</th>
              <th>Khách Hàng</th>
              <th>Tổng Tiền</th>
              <th>Trạng Thái</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="order in orders" :key="order.id">
              <td>{{ order.code }}</td>
              <td>{{ order.customer }}</td>
              <td>{{ formatPrice(order.total) }}</td>
              <td>
                <span :class="['status-badge', order.status]">
                  {{ order.statusText }}
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="panel">
        <h3 class="panel-title">Sản phẩm sắp hết hàng (Tồn < 5)</h3>
        <table class="admin-table">
          <thead>
            <tr>
              <th>SKU</th>
              <th>Tên Biến Thể</th>
              <th>Tồn Kho</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in lowStockItems" :key="item.sku">
              <td><code>{{ item.sku }}</code></td>
              <td>{{ item.name }}</td>
              <td class="text-danger">{{ item.stock }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';

const orders = ref([
  { id: 1, code: 'DH-17182932', customer: 'Nguyễn Văn A', total: 3450000, status: 'pending', statusText: 'Chờ xử lý' },
  { id: 2, code: 'DH-17182935', customer: 'Trần Thị B', total: 890000, status: 'shipping', statusText: 'Đang giao' },
  { id: 3, code: 'DH-17182940', customer: 'Lê Văn C', total: 4200000, status: 'completed', statusText: 'Hoàn thành' }
]);

const lowStockItems = ref([
  { sku: 'NKE-AM-2026-38-RED', name: 'Air Max Titanium 2026 - Size 38 - Đỏ', stock: 2 },
  { sku: 'ADI-UB-QTM-42-BLU', name: 'Ultraboost Quantum - Size 42 - Xanh', stock: 1 },
  { sku: 'BTS-HT-BO-39-BLK', name: 'Hunter Street Blackout - Size 39 - Đen', stock: 4 }
]);

function formatPrice(value) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
}
</script>

<style scoped>
.admin-dashboard {
  padding: 1rem 0;
}

.page-title {
  font-size: 2rem;
  font-weight: 800;
  margin-bottom: 2rem;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.5rem;
  margin-bottom: 2.5rem;
}

.stat-card {
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  padding: 1.5rem;
  border-radius: var(--border-radius-md);
  display: flex;
  flex-direction: column;
}

.stat-label {
  font-size: 0.85rem;
  color: var(--text-secondary);
  text-transform: uppercase;
  margin-bottom: 0.5rem;
  font-weight: 500;
}

.stat-val {
  font-size: 1.8rem;
  font-weight: 800;
  color: var(--accent-color);
}

.admin-content-grid {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 2rem;
}

.panel {
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  padding: 1.5rem;
  border-radius: var(--border-radius-md);
}

.panel-title {
  font-size: 1.1rem;
  font-weight: 700;
  margin-bottom: 1.2rem;
  color: white;
}

.admin-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.9rem;
}

.admin-table th, .admin-table td {
  padding: 0.8rem;
  text-align: left;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.admin-table th {
  color: var(--text-secondary);
  font-weight: 600;
}

.status-badge {
  font-size: 0.75rem;
  font-weight: 700;
  padding: 0.2rem 0.5rem;
  border-radius: var(--border-radius-sm);
  display: inline-block;
}

.status-badge.pending {
  background-color: rgba(245, 158, 11, 0.1);
  color: var(--color-warning);
}

.status-badge.shipping {
  background-color: rgba(59, 130, 246, 0.1);
  color: var(--color-info);
}

.status-badge.completed {
  background-color: rgba(16, 185, 129, 0.1);
  color: var(--color-success);
}

.text-danger {
  color: var(--color-error);
  font-weight: 700;
}

@media (max-width: 900px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }
  .admin-content-grid {
    grid-template-columns: 1fr;
  }
}
</style>
