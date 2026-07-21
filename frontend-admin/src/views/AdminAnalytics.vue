<template>
  <AdminLayout>
    <div class="admin-analytics-page">
      <!-- Page Header -->
      <div class="page-header">
        <div>
          <h1 class="page-title">Thống kê & Báo cáo</h1>
          <p class="page-subtitle">Xem dữ liệu doanh thu, số lượng đơn hàng, cơ cấu hàng hóa và quản lý tồn kho cảnh báo.</p>
        </div>
        
        <!-- Time Filter -->
        <div class="time-filter-tabs">
          <button 
            v-for="tab in timeTabs" 
            :key="tab.value" 
            @click="selectedPeriod = tab.value" 
            :class="['time-tab-btn', { active: selectedPeriod === tab.value }]"
          >
            {{ tab.label }}
          </button>
        </div>
      </div>

      <!-- Loading State -->
      <div v-if="loading" class="loading-state-panel">
        <div class="spinner"></div>
        <p>Đang tải dữ liệu báo cáo thống kê...</p>
      </div>

      <div v-else class="analytics-content">
        <!-- Core Stats Cards -->
        <div class="stats-grid">
          <!-- Card 1: Doanh thu -->
          <div class="stat-card">
            <div class="stat-info">
              <span class="stat-label">Doanh thu</span>
              <span class="stat-value text-indigo">{{ formatPrice(currentStats.revenue) }}</span>
            </div>
            <div class="stat-icon-wrapper indigo">đ</div>
          </div>
          <!-- Card 1.5: Lợi nhuận gộp -->
          <div class="stat-card">
            <div class="stat-info">
              <span class="stat-label">Lợi nhuận gộp</span>
              <span class="stat-value text-success">{{ formatPrice(currentStats.profit) }}</span>
            </div>
            <div class="stat-icon-wrapper green">📈</div>
          </div>
          <!-- Card 2: Đơn hàng -->
          <div class="stat-card">
            <div class="stat-info">
              <span class="stat-label">Số đơn hàng</span>
              <span class="stat-value">{{ currentStats.orders.toLocaleString() }}</span>
            </div>
            <div class="stat-icon-wrapper blue">🛒</div>
          </div>
          <!-- Card 3: Khách hàng -->
          <div class="stat-card">
            <div class="stat-info">
              <span class="stat-label">Khách hàng mới</span>
              <span class="stat-value text-success">{{ currentStats.customers.toLocaleString() }}</span>
            </div>
            <div class="stat-icon-wrapper green">👤</div>
          </div>
          <!-- Card 4: Giày đã bán -->
          <div class="stat-card">
            <div class="stat-info">
              <span class="stat-label">Sản phẩm đã bán</span>
              <span class="stat-value text-warning">{{ currentStats.shoesSold.toLocaleString() }}</span>
            </div>
            <div class="stat-icon-wrapper yellow">👟</div>
          </div>
          <!-- Card 5: Cảnh báo kho -->
          <div class="stat-card" :class="{ 'warning-border': analyticsData.lowStockCount > 0 }">
            <div class="stat-info">
              <span class="stat-label">Tồn kho cảnh báo</span>
              <span class="stat-value" :class="analyticsData.lowStockCount > 0 ? 'text-danger' : ''">
                {{ analyticsData.lowStockCount }}
              </span>
            </div>
            <div class="stat-icon-wrapper red">⚠️</div>
          </div>
          <!-- Card 6: Phí vận chuyển thu được -->
          <div class="stat-card">
            <div class="stat-info">
              <span class="stat-label">Tổng phí ship thu</span>
              <span class="stat-value text-blue">{{ formatPrice(shippingStats.totalShippingFee) }}</span>
            </div>
            <div class="stat-icon-wrapper blue">🚚</div>
          </div>
        </div>

        <!-- Charts Section -->
        <div class="charts-section-grid">
          <!-- Monthly Revenue & Profit Line Chart -->
          <div class="chart-panel col-span-2">
            <div class="chart-header flex justify-between items-center">
              <div>
                <h3 class="chart-title">Xu hướng Doanh thu & Lợi nhuận gộp</h3>
                <span class="chart-subtitle">Đơn vị: Triệu VND</span>
              </div>
              <div class="chart-legends-inline">
                <span><span class="legend-indicator blue"></span> Doanh thu</span>
                <span><span class="legend-indicator green"></span> Lợi nhuận gộp</span>
              </div>
            </div>
            <div class="chart-body">
              <svg viewBox="0 0 600 220" class="svg-chart">
                <defs>
                  <linearGradient id="revenueGrad" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0%" stop-color="var(--accent-color)" stop-opacity="0.25"/>
                    <stop offset="100%" stop-color="var(--accent-color)" stop-opacity="0.0"/>
                  </linearGradient>
                  <linearGradient id="profitGrad" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0%" stop-color="#10b981" stop-opacity="0.25"/>
                    <stop offset="100%" stop-color="#10b981" stop-opacity="0.0"/>
                  </linearGradient>
                </defs>
                <!-- Grid Lines -->
                <line v-for="i in 5" :key="i" x1="40" :y1="20 + (i-1)*40" x2="580" :y2="20 + (i-1)*40" stroke="#f1f5f9" stroke-width="1" />
                
                <!-- Revenue Area path -->
                <path :d="revenueChartPaths.area" fill="url(#revenueGrad)" />
                
                <!-- Profit Area path -->
                <path :d="profitChartPaths.area" fill="url(#profitGrad)" />
                
                <!-- Revenue Line path -->
                <path :d="revenueChartPaths.line" fill="none" stroke="var(--accent-color)" stroke-width="3" stroke-linecap="round" />
                
                <!-- Profit Line path -->
                <path :d="profitChartPaths.line" fill="none" stroke="#10b981" stroke-width="3" stroke-linecap="round" />
                
                <!-- Revenue Dots for each point -->
                <circle 
                  v-for="(pt, idx) in revenueChartPoints" 
                  :key="'r-'+idx" 
                  :cx="pt.x" 
                  :cy="pt.y" 
                  r="5" 
                  fill="#ffffff" 
                  stroke="var(--accent-color)" 
                  stroke-width="2" 
                  class="chart-dot"
                  @mouseover="hoveredPoint = { type: 'revenue', idx, x: pt.x, y: pt.y, val: pt.value }"
                  @mouseleave="hoveredPoint = null"
                />

                <!-- Profit Dots for each point -->
                <circle 
                  v-for="(pt, idx) in profitChartPoints" 
                  :key="'p-'+idx" 
                  :cx="pt.x" 
                  :cy="pt.y" 
                  r="5" 
                  fill="#ffffff" 
                  stroke="#10b981" 
                  stroke-width="2" 
                  class="chart-dot"
                  @mouseover="hoveredPoint = { type: 'profit', idx, x: pt.x, y: pt.y, val: pt.value }"
                  @mouseleave="hoveredPoint = null"
                />

                <!-- Text labels (X Axis) -->
                <text v-for="(lbl, idx) in shortMonthLabels" :key="idx" :x="40 + idx*49" y="200" class="axis-text" text-anchor="middle">
                  {{ lbl }}
                </text>
              </svg>

              <!-- Chart Tooltip -->
              <div 
                v-if="hoveredPoint && hoveredPoint.type === 'revenue'" 
                class="chart-tooltip"
                :style="{ left: hoveredPoint.x + 'px', top: (hoveredPoint.y - 45) + 'px' }"
              >
                <strong>{{ monthLabels[hoveredPoint.idx] }}</strong>
                <div>Doanh thu: đ{{ (hoveredPoint.val / 1000000).toFixed(1) }}M</div>
              </div>

              <!-- Profit Chart Tooltip -->
              <div 
                v-if="hoveredPoint && hoveredPoint.type === 'profit'" 
                class="chart-tooltip profit-tooltip"
                :style="{ left: hoveredPoint.x + 'px', top: (hoveredPoint.y - 45) + 'px' }"
              >
                <strong>{{ monthLabels[hoveredPoint.idx] }}</strong>
                <div>Lợi nhuận: đ{{ (hoveredPoint.val / 1000000).toFixed(1) }}M</div>
              </div>
            </div>
          </div>

          <!-- Monthly Orders Bar Chart -->
          <div class="chart-panel">
            <div class="chart-header">
              <h3 class="chart-title">Số lượng đơn hàng</h3>
              <span class="chart-subtitle">Đơn vị: Đơn hàng</span>
            </div>
            <div class="chart-body">
              <svg viewBox="0 0 300 220" class="svg-chart">
                <!-- Grid Lines -->
                <line v-for="i in 5" :key="i" x1="30" :y1="20 + (i-1)*40" x2="290" :y2="20 + (i-1)*40" stroke="#f1f5f9" stroke-width="1" />
                
                <!-- Bars -->
                <rect 
                  v-for="(bar, idx) in ordersChartBars" 
                  :key="idx"
                  :x="bar.x"
                  :y="bar.y"
                  :width="bar.w"
                  :height="bar.h"
                  rx="3"
                  fill="var(--color-success)"
                  class="chart-bar"
                  @mouseover="hoveredPoint = { type: 'orders', idx, x: bar.x + bar.w/2 + 20, y: bar.y + 40, val: bar.value }"
                  @mouseleave="hoveredPoint = null"
                />

                <!-- Text labels (X Axis - alternate months) -->
                <text v-for="(lbl, idx) in shortMonthLabels" :key="idx" :x="30 + idx*23 + 10" y="200" class="axis-text-sm" text-anchor="middle">
                  <tspan v-if="idx % 2 === 0">{{ lbl }}</tspan>
                </text>
              </svg>

              <!-- Chart Tooltip -->
              <div 
                v-if="hoveredPoint && hoveredPoint.type === 'orders'" 
                class="chart-tooltip"
                :style="{ left: hoveredPoint.x + 'px', top: (hoveredPoint.y - 45) + 'px' }"
              >
                <strong>{{ monthLabels[hoveredPoint.idx] }}</strong>
                <div>{{ hoveredPoint.val }} đơn hàng</div>
              </div>
            </div>
          </div>
        </div>

        <div class="charts-section-grid">
          <!-- Brands Distribution (Donut Chart) -->
          <div class="chart-panel">
            <div class="chart-header">
              <h3 class="chart-title">Cơ cấu sản phẩm theo Thương hiệu</h3>
              <span class="chart-subtitle">Tỷ lệ danh mục hàng hóa đang bày bán</span>
            </div>
            <div class="chart-body donut-body">
              <div class="donut-container" v-if="brandSlices.length > 0">
                <svg width="150" height="150" viewBox="0 0 120 120">
                  <circle cx="60" cy="60" r="50" fill="transparent" stroke="#f1f5f9" stroke-width="12" />
                  <circle 
                    v-for="(slice, idx) in brandSlices" 
                    :key="idx"
                    cx="60" 
                    cy="60" 
                    r="50" 
                    fill="transparent" 
                    :stroke="slice.color" 
                    stroke-width="12" 
                    :stroke-dasharray="slice.dashArray" 
                    :stroke-dashoffset="slice.dashOffset"
                    transform="rotate(-90 60 60)" 
                    class="donut-slice"
                  />
                  <!-- Inner text -->
                  <text x="60" y="58" text-anchor="middle" class="donut-center-val">{{ analyticsData.totalProducts }}</text>
                  <text x="60" y="74" text-anchor="middle" class="donut-center-lbl">Mẫu mã</text>
                </svg>

                <div class="donut-legend">
                  <div v-for="(slice, idx) in brandSlices" :key="idx" class="legend-item">
                    <span class="legend-color" :style="{ backgroundColor: slice.color }"></span>
                    <span class="legend-name">{{ slice.name }}</span>
                    <span class="legend-percent text-muted">{{ slice.percentage }}% ({{ slice.count }})</span>
                  </div>
                </div>
              </div>
              <div v-else class="empty-chart-state text-muted text-xs">
                Chưa có dữ liệu thương hiệu giày.
              </div>
            </div>
          </div>

          <!-- Categories Distribution (Progress Bars) -->
          <div class="chart-panel col-span-2">
            <div class="chart-header">
              <h3 class="chart-title">Cơ cấu mẫu mã theo Danh mục</h3>
              <span class="chart-subtitle">Tỷ lệ các loại giày đang quản lý</span>
            </div>
            <div class="chart-body progress-body">
              <div v-if="categoryBars.length > 0" class="category-progress-list">
                <div v-for="(cat, idx) in categoryBars" :key="idx" class="cat-progress-item">
                  <div class="cat-progress-labels">
                    <span class="cat-name font-bold">{{ cat.name }}</span>
                    <span class="cat-values">{{ cat.percentage }}% ({{ cat.count }} mẫu giày)</span>
                  </div>
                  <div class="progress-bar-bg">
                    <div class="progress-bar-fill" :style="{ width: cat.percentage + '%', backgroundColor: cat.color }"></div>
                  </div>
                </div>
              </div>
              <div v-else class="empty-chart-state text-muted text-xs">
                Chưa có dữ liệu danh mục giày.
              </div>
            </div>
          </div>
        </div>

        <!-- Tables Row -->
        <div class="analytics-tables-grid">
          <!-- Top 5 products -->
          <div class="table-panel">
            <h3 class="panel-title">⭐ Top 5 sản phẩm bán chạy</h3>
            <div class="table-wrapper-small">
              <table class="report-table">
                <thead>
                  <tr>
                    <th>Sản phẩm</th>
                    <th>Thương hiệu</th>
                    <th class="text-center">Số lượng</th>
                    <th class="text-right">Doanh thu</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="item in analyticsData.topProducts" :key="item.productId">
                    <td>
                      <span class="font-bold text-dark">{{ item.productName }}</span>
                    </td>
                    <td><span class="tag-brand">{{ item.brandName }}</span></td>
                    <td class="text-center font-bold">{{ item.quantitySold }} đôi</td>
                    <td class="text-right text-indigo font-bold">{{ formatPrice(item.revenue) }}</td>
                  </tr>
                  <tr v-if="!analyticsData.topProducts || analyticsData.topProducts.length === 0">
                    <td colspan="4" class="empty-table text-center text-muted">Chưa ghi nhận dữ liệu bán hàng.</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>

          <!-- Low Stock Warnings -->
          <div class="table-panel">
            <h3 class="panel-title text-danger-title">⚠️ Cảnh báo tồn kho tối thiểu</h3>
            <div class="table-wrapper-small">
              <table class="report-table">
                <thead>
                  <tr>
                    <th>Mã SKU</th>
                    <th>Sản phẩm / Size / Màu</th>
                    <th class="text-center">Tồn kho</th>
                    <th class="text-center">Hạn mức</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="item in analyticsData.lowStockProducts" :key="item.variantId">
                    <td>
                      <router-link :to="`/admin/products?keyword=${item.sku}`" class="sku-link-analytics">
                        <code class="sku-code">{{ item.sku }}</code>
                      </router-link>
                    </td>
                    <td>
                      <div class="prod-desc-cell">
                        <span class="prod-name-lbl font-bold text-dark">{{ item.productName }}</span>
                        <span class="prod-attr-lbl text-muted text-xs">Size: {{ item.size }} | Màu: {{ item.color }}</span>
                      </div>
                    </td>
                    <td class="text-center font-bold text-danger">{{ item.stock }} đôi</td>
                    <td class="text-center text-muted">{{ item.minStock }} đôi</td>
                  </tr>
                  <tr v-if="!analyticsData.lowStockProducts || analyticsData.lowStockProducts.length === 0">
                    <td colspan="4" class="empty-table text-center text-success-text font-bold">
                      🎉 Tuyệt vời! Kho hàng đầy đủ, không có sản phẩm nào chạm hạn mức tối thiểu.
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <!-- Shipping Analytics Section -->
        <div class="shipping-analytics-section">
          <div class="chart-panel">
            <div class="chart-header">
              <h3 class="chart-title">🚚 Quản lý & Hiệu suất Đơn vị Vận chuyển</h3>
              <span class="chart-subtitle">Phân tích tần suất giao hàng và phí vận chuyển thu hộ</span>
            </div>
            <div class="shipping-stats-grid">
              <!-- Summary Metrics -->
              <div class="shipping-metric-cards">
                <div class="metric-mini-card">
                  <span class="metric-lbl">Đơn hàng đang giao</span>
                  <span class="metric-val text-warning">{{ shippingStats.activeShipments }} đơn</span>
                </div>
                <div class="metric-mini-card">
                  <span class="metric-lbl">Phí ship trung bình</span>
                  <span class="metric-val text-indigo">{{ formatPrice(shippingStats.averageFee) }}</span>
                </div>
              </div>
              
              <!-- Carrier Table -->
              <div class="carrier-performance-table-wrapper">
                <table class="report-table">
                  <thead>
                    <tr>
                      <th>Đơn vị vận chuyển</th>
                      <th class="text-center">Số lượng đơn</th>
                      <th class="text-right">Tổng phí thu hộ</th>
                      <th class="text-right">Tỷ lệ đóng góp</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="(count, carrier) in shippingStats.carrierCounts" :key="carrier">
                      <td>
                        <span class="carrier-badge" :class="carrier.toLowerCase()">{{ carrier }}</span>
                      </td>
                      <td class="text-center font-bold">{{ count }} đơn</td>
                      <td class="text-right text-indigo font-bold">{{ formatPrice(shippingStats.carrierFees[carrier]) }}</td>
                      <td class="text-right font-bold text-success">
                        {{ Math.round((shippingStats.carrierFees[carrier] / (shippingStats.totalShippingFee || 1)) * 100) }}%
                      </td>
                    </tr>
                    <tr v-if="Object.keys(shippingStats.carrierCounts).length === 0">
                      <td colspan="4" class="empty-table text-center text-muted">Chưa ghi nhận dữ liệu đơn vận chuyển.</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed, watch } from 'vue';
import AdminLayout from '../components/AdminLayout.vue';
import * as analyticsService from '../services/analyticsService';
import * as orderService from '../services/orderService';

// Config
const timeTabs = [
  { value: 'today', label: 'Hôm nay' },
  { value: '7days', label: '7 ngày qua' },
  { value: 'month', label: 'Tháng này' },
  { value: 'year', label: 'Năm nay' }
];

// State
const loading = ref(true);
const selectedPeriod = ref('year');
const analyticsData = ref({
  totalProducts: 0,
  totalOrders: 0,
  totalCustomers: 0,
  totalRevenue: 0,
  totalProfit: 0,
  lowStockCount: 0,
  brandData: {},
  categoryData: {},
  monthlyRevenue: [],
  monthlyProfit: [],
  monthlyOrders: [],
  topProducts: [],
  lowStockProducts: [],
  todayStats: null,
  last7DaysStats: null,
  thisMonthStats: null,
  thisYearStats: null
});
const hoveredPoint = ref(null);

const shippingStats = ref({
  totalShippingFee: 0,
  carrierCounts: {},
  carrierFees: {},
  activeShipments: 0,
  averageFee: 0
});

let adminDataBcChannel = null;

onMounted(() => {
  try {
    adminDataBcChannel = new BroadcastChannel('admin_data_channel');
    adminDataBcChannel.onmessage = async (event) => {
      if (event.data.type === 'ORDER_UPDATED' || event.data.type === 'INVOICE_UPDATED' || event.data.type === 'CUSTOMER_UPDATED') {
        console.log('[Analytics] Data changed broadcast received. Refreshing...');
        await fetchAnalytics();
      }
    };
  } catch (err) {
    console.error('Lỗi khi thiết lập BroadcastChannel cho Admin Analytics:', err);
  }

  fetchAnalytics();
});

onBeforeUnmount(() => {
  if (adminDataBcChannel) {
    adminDataBcChannel.close();
  }
});

// Fetch analytics report
async function fetchAnalytics() {
  loading.value = true;
  try {
    const response = await analyticsService.getAnalytics();
    analyticsData.value = response.value ? response.value : (response.data ? response.data : analyticsData.value);
    await fetchShippingStats();
  } catch (error) {
    console.error('Lỗi nạp báo cáo thống kê:', error);
  } finally {
    loading.value = false;
  }
}

function parseShippingInfo(deliveryAddress) {
  if (!deliveryAddress) return { carrier: 'Không rõ', fee: 0 };
  const carrierMatch = deliveryAddress.match(/Vận chuyển:\s*([^-)]+)/);
  const feeMatch = deliveryAddress.match(/Phí:\s*(\d+)đ/);
  return {
    carrier: carrierMatch ? carrierMatch[1].trim() : 'Mua tại quầy',
    fee: feeMatch ? parseInt(feeMatch[1]) : 0
  };
}

async function fetchShippingStats() {
  try {
    const response = await orderService.getOrders({ page: 0, size: 1000, orderType: 'WEB' });
    const list = response.value ? response.value.content : (response.data ? response.data.content : []);
    
    let totalFee = 0;
    let active = 0;
    const counts = {};
    const fees = {};
    
    list.forEach(order => {
      if (order.status === 2) {
        active++;
      }
      
      const { carrier, fee } = parseShippingInfo(order.deliveryAddress);
      if (fee > 0) {
        totalFee += fee;
        counts[carrier] = (counts[carrier] || 0) + 1;
        fees[carrier] = (fees[carrier] || 0) + fee;
      }
    });
    
    shippingStats.value = {
      totalShippingFee: totalFee,
      carrierCounts: counts,
      carrierFees: fees,
      activeShipments: active,
      averageFee: list.length > 0 ? Math.round(totalFee / list.filter(o => parseShippingInfo(o.deliveryAddress).fee > 0).length || 1) : 0
    };
  } catch (error) {
    console.error('Lỗi khi tính toán thống kê vận chuyển:', error);
  }
}

// Compute statistics dynamically based on time period using real backend stats DTO
const currentStats = computed(() => {
  let statsObj = null;
  
  if (selectedPeriod.value === 'today') {
    statsObj = analyticsData.value.todayStats;
  } else if (selectedPeriod.value === '7days') {
    statsObj = analyticsData.value.last7DaysStats;
  } else if (selectedPeriod.value === 'month') {
    statsObj = analyticsData.value.thisMonthStats;
  } else { // year
    statsObj = analyticsData.value.thisYearStats;
  }
  
  if (statsObj) {
    return {
      revenue: statsObj.revenue || 0,
      profit: statsObj.profit || 0,
      orders: statsObj.orders || 0,
      customers: statsObj.customers || 0,
      shoesSold: statsObj.shoesSold || 0
    };
  }
  
  // Fallback if statsObj is not present yet (during initial load)
  return {
    revenue: 0,
    profit: 0,
    orders: 0,
    customers: 0,
    shoesSold: 0
  };
});

// Calculate Brand distribution slices for donut
const brandSlices = computed(() => {
  const data = analyticsData.value.brandData || {};
  const brands = Object.entries(data);
  const total = brands.reduce((sum, [_, val]) => sum + val, 0) || 1;
  const colors = ['var(--accent-color)', 'var(--color-success)', 'var(--color-info)', 'var(--color-warning)', 'var(--color-error)', 'var(--text-muted)'];
  
  let currentOffset = 0;
  
  return brands.map(([name, count], index) => {
    const percentage = count / total;
    const dashArray = `${(percentage * 314.16).toFixed(2)} 314.16`;
    const dashOffset = currentOffset.toFixed(2);
    currentOffset -= percentage * 314.16;
    return {
      name,
      count,
      percentage: Math.round(percentage * 100),
      color: colors[index % colors.length],
      dashArray,
      dashOffset
    };
  });
});

// Calculate Category bars distribution
const categoryBars = computed(() => {
  const data = analyticsData.value.categoryData || {};
  const cats = Object.entries(data);
  const total = cats.reduce((sum, [_, val]) => sum + val, 0) || 1;
  const colors = ['#2563eb', '#10b981', '#f59e0b', '#ec4899', '#8b5cf6', '#ef4444'];
  
  return cats.map(([name, count], index) => {
    const percentage = Math.round((count / total) * 100);
    return {
      name,
      count,
      percentage,
      color: colors[index % colors.length]
    };
  }).sort((a, b) => b.count - a.count);
});

// Compute Revenue SVG Points
const shortMonthLabels = ['T1', 'T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'T8', 'T9', 'T10', 'T11', 'T12'];
const monthLabels = ['Tháng 1', 'Tháng 2', 'Tháng 3', 'Tháng 4', 'Tháng 5', 'Tháng 6', 'Tháng 7', 'Tháng 8', 'Tháng 9', 'Tháng 10', 'Tháng 11', 'Tháng 12'];

const revenueChartPoints = computed(() => {
  const list = analyticsData.value.monthlyRevenue || [];
  if (list.length === 0) return [];
  
  const max = Math.max(...list) || 1;
  const height = 200;
  const width = 600;
  const paddingY = 30;
  const paddingX = 40;
  
  return list.map((val, idx) => {
    const x = paddingX + idx * ((width - 2 * paddingX) / (list.length - 1));
    const y = height - paddingY - (val / max) * (height - 2 * paddingY);
    return { x, y, value: val };
  });
});

const revenueChartPaths = computed(() => {
  const pts = revenueChartPoints.value;
  if (pts.length === 0) return { line: '', area: '' };
  
  let linePath = `M ${pts[0].x} ${pts[0].y}`;
  for (let i = 1; i < pts.length; i++) {
    linePath += ` L ${pts[i].x} ${pts[i].y}`;
  }
  
  const areaPath = linePath + ` L ${pts[pts.length-1].x} 170 L ${pts[0].x} 170 Z`;
  return { line: linePath, area: areaPath };
});

const profitChartPoints = computed(() => {
  const revList = analyticsData.value.monthlyRevenue || [];
  const list = analyticsData.value.monthlyProfit || [];
  if (list.length === 0) return [];
  
  const max = Math.max(...revList) || 1;
  const height = 200;
  const width = 600;
  const paddingY = 30;
  const paddingX = 40;
  
  return list.map((val, idx) => {
    const x = paddingX + idx * ((width - 2 * paddingX) / (list.length - 1));
    const y = height - paddingY - (val / max) * (height - 2 * paddingY);
    return { x, y, value: val };
  });
});

const profitChartPaths = computed(() => {
  const pts = profitChartPoints.value;
  if (pts.length === 0) return { line: '', area: '' };
  
  let linePath = `M ${pts[0].x} ${pts[0].y}`;
  for (let i = 1; i < pts.length; i++) {
    linePath += ` L ${pts[i].x} ${pts[i].y}`;
  }
  
  const areaPath = linePath + ` L ${pts[pts.length-1].x} 170 L ${pts[0].x} 170 Z`;
  return { line: linePath, area: areaPath };
});

// Compute Orders SVG Bars
const ordersChartBars = computed(() => {
  const list = analyticsData.value.monthlyOrders || [];
  if (list.length === 0) return [];
  
  const max = Math.max(...list) || 1;
  const height = 200;
  const paddingY = 30;
  const startX = 30;
  const barGap = 6;
  const barWidth = 16;
  
  return list.map((val, idx) => {
    const x = startX + idx * (barWidth + barGap) + 5;
    const h = (val / max) * (height - 2 * paddingY);
    const y = height - paddingY - h;
    return {
      x,
      y,
      w: barWidth,
      h,
      value: val
    };
  });
});

import { formatPrice } from '../utils/format';
</script>

<style scoped>
.admin-analytics-page {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  padding-bottom: 2rem;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1.5rem;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }
}

.page-title {
  font-size: 1.8rem;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 0.2rem 0;
}

.page-subtitle {
  font-size: 0.9rem;
  color: #64748b;
  margin: 0;
}

/* Time tabs filters */
.time-filter-tabs {
  display: flex;
  background-color: #ffffff;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  padding: 0.25rem;
  gap: 0.25rem;
  box-shadow: 0 2px 4px rgba(0,0,0,0.02);
}

.time-tab-btn {
  background: transparent;
  color: #64748b;
  border: none;
  font-size: 0.82rem;
  font-weight: 600;
  padding: 0.4rem 0.8rem;
  border-radius: 7px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.time-tab-btn:hover {
  color: #1e293b;
  background-color: #f1f5f9;
}

.time-tab-btn.active {
  background-color: var(--accent-color);
  color: #ffffff;
}

.loading-state-panel {
  background-color: #ffffff;
  border: 1px solid #e3e6f0;
  border-radius: 12px;
  text-align: center;
  padding: 6rem 2rem;
  color: #64748b;
}

.spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #f1f5f9;
  border-top-color: var(--accent-color);
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.analytics-content {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

/* Stats KPI Cards Grid */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 1.25rem;
}

@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}

.stat-card {
  background-color: #ffffff;
  border: 1px solid #e3e6f0;
  border-radius: 12px;
  padding: 1.25rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.02);
  transition: all 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 12px -2px rgba(78, 115, 223, 0.08);
}

.warning-border {
  border-left: 4px solid #ef4444 !important;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

.stat-label {
  font-size: 0.78rem;
  font-weight: 700;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.stat-value {
  font-size: 1.4rem;
  font-weight: 800;
  color: #3a3b45;
}

.text-indigo { color: var(--accent-color) !important; }
.text-success { color: var(--color-success) !important; }
.text-warning { color: var(--color-warning) !important; }
.text-danger { color: var(--color-error) !important; }

.stat-icon-wrapper {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.1rem;
}

.stat-icon-wrapper.indigo { background-color: rgba(78, 115, 223, 0.1); color: var(--accent-color); font-weight: 800; }
.stat-icon-wrapper.blue { background-color: rgba(37, 99, 235, 0.1); color: #2563eb; }
.stat-icon-wrapper.green { background-color: rgba(28, 200, 138, 0.1); color: var(--color-success); }
.stat-icon-wrapper.yellow { background-color: rgba(246, 194, 62, 0.1); color: var(--color-warning); }
.stat-icon-wrapper.red { background-color: rgba(231, 74, 59, 0.1); color: var(--color-error); }

.chart-header.flex {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-legends-inline {
  display: flex;
  align-items: center;
  gap: 1rem;
  font-size: 0.75rem;
  font-weight: 600;
  color: #64748b;
}

.legend-indicator {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  display: inline-block;
}

.legend-indicator.blue {
  background-color: var(--accent-color);
}

.legend-indicator.green {
  background-color: #10b981;
}

.profit-tooltip {
  border: 1px solid #10b981;
}

/* Charts Panels styling */
.charts-section-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.25rem;
}

@media (max-width: 992px) {
  .charts-section-grid {
    grid-template-columns: 1fr;
  }
  .col-span-2 {
    grid-column: span 1 / span 1 !important;
  }
}

.col-span-2 {
  grid-column: span 2 / span 2;
}

.chart-panel {
  background-color: #ffffff;
  border: 1px solid #e3e6f0;
  border-radius: 12px;
  padding: 1.25rem;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.02);
  display: flex;
  flex-direction: column;
}

.chart-header {
  margin-bottom: 1.2rem;
  border-bottom: 1px solid #f1f5f9;
  padding-bottom: 0.5rem;
}

.chart-title {
  font-size: 0.95rem;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.chart-subtitle {
  font-size: 0.72rem;
  color: var(--text-muted);
}

.chart-body {
  position: relative;
  flex-grow: 1;
}

.svg-chart {
  width: 100%;
  height: auto;
  display: block;
}

.axis-text {
  font-size: 8px;
  fill: #64748b;
  font-weight: 600;
}

.axis-text-sm {
  font-size: 7px;
  fill: #64748b;
  font-weight: 600;
}

/* SVG interactive paths and elements */
.chart-dot {
  cursor: pointer;
  transition: r 0.15s ease;
}

.chart-dot:hover {
  r: 7;
}

.chart-bar {
  cursor: pointer;
  transition: opacity 0.15s ease;
}

.chart-bar:hover {
  opacity: 0.85;
}

/* Chart interactive tooltip */
.chart-tooltip {
  position: absolute;
  background-color: #1e293b;
  color: #ffffff;
  padding: 0.4rem 0.6rem;
  border-radius: 6px;
  font-size: 0.75rem;
  pointer-events: none;
  box-shadow: 0 4px 6px rgba(0,0,0,0.15);
  z-index: 50;
  text-align: center;
  transform: translateX(-50%);
  animation: tooltipFade 0.15s ease;
}

@keyframes tooltipFade {
  from { opacity: 0; transform: translate(-50%, 5px); }
  to { opacity: 1; transform: translate(-50%, 0); }
}

/* Donut diagram layout */
.donut-body {
  display: flex;
  justify-content: center;
  align-items: center;
}

.donut-container {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  width: 100%;
  justify-content: space-around;
}

@media (max-width: 480px) {
  .donut-container {
    flex-direction: column;
    gap: 1rem;
  }
}

.donut-slice {
  transition: stroke-width 0.15s ease;
  cursor: pointer;
}

.donut-slice:hover {
  stroke-width: 14;
}

.donut-center-val {
  font-size: 18px;
  font-weight: 800;
  fill: #1e293b;
}

.donut-center-lbl {
  font-size: 8px;
  fill: var(--text-muted);
  text-transform: uppercase;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.donut-legend {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.78rem;
}

.legend-color {
  width: 10px;
  height: 10px;
  border-radius: 3px;
  flex-shrink: 0;
}

.legend-name {
  font-weight: 600;
  color: #475569;
}

.legend-percent {
  font-size: 0.72rem;
}

/* Categories Progress Bars list */
.progress-body {
  padding: 0.5rem 0;
}

.category-progress-list {
  display: flex;
  flex-direction: column;
  gap: 0.9rem;
}

.cat-progress-item {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

.cat-progress-labels {
  display: flex;
  justify-content: space-between;
  font-size: 0.8rem;
  color: #334155;
}

.cat-name {
  font-weight: 600;
}

.cat-values {
  font-size: 0.75rem;
  font-weight: 600;
  color: #64748b;
}

.progress-bar-bg {
  height: 8px;
  background-color: #f1f5f9;
  border-radius: 4px;
  overflow: hidden;
}

.progress-bar-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.8s cubic-bezier(0.4, 0, 0.2, 1);
}

.empty-chart-state {
  text-align: center;
  padding: 3rem;
}

/* Report Tables Row styling */
.analytics-tables-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.25rem;
}

@media (max-width: 992px) {
  .analytics-tables-grid {
    grid-template-columns: 1fr;
  }
}

.table-panel {
  background-color: #ffffff;
  border: 1px solid #e3e6f0;
  border-radius: 12px;
  padding: 1.25rem;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.02);
}

.panel-title {
  font-size: 0.95rem;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 1rem 0;
  border-bottom: 2px solid #f1f5f9;
  padding-bottom: 0.5rem;
}

.text-danger-title {
  border-bottom-color: #fee2e2 !important;
  color: #ef4444;
}

.table-wrapper-small {
  max-height: 250px;
  overflow-y: auto;
}

.report-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.82rem;
}

.report-table th {
  background-color: #f8f9fc;
  color: #64748b;
  font-weight: 700;
  font-size: 0.7rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  padding: 0.5rem 0.75rem;
  text-align: left;
}

.report-table td {
  padding: 0.65rem 0.75rem;
  border-bottom: 1px solid #f1f5f9;
  text-align: left;
}

.report-table tr:hover td {
  background-color: #f8fafc;
}

.text-center { text-align: center !important; }
.text-right { text-align: right !important; }

.tag-brand {
  display: inline-block;
  background-color: #e0e7ff;
  color: #4338ca;
  padding: 0.15rem 0.35rem;
  border-radius: 4px;
  font-size: 0.68rem;
  font-weight: 700;
}

.sku-code {
  font-family: monospace;
  background-color: #f1f5f9;
  color: #0f172a;
  padding: 0.1rem 0.3rem;
  border-radius: 4px;
  font-size: 0.75rem;
  font-weight: 700;
}

.prod-desc-cell {
  display: flex;
  flex-direction: column;
  gap: 0.1rem;
}

.prod-name-lbl {
  font-size: 0.8rem;
}

.prod-attr-lbl {
  font-size: 0.68rem;
}

.empty-table {
  padding: 3rem !important;
}

.text-success-text {
  color: #10b981;
}

.sku-link-analytics {
  text-decoration: none;
}
.sku-link-analytics:hover .sku-code {
  background-color: rgba(59, 130, 246, 0.15);
  color: #1d4ed8;
}

/* Shipping Analytics */
.shipping-analytics-section {
  margin-top: 2rem;
}

.shipping-stats-grid {
  display: grid;
  grid-template-columns: 250px 1fr;
  gap: 2rem;
  align-items: start;
}

.shipping-metric-cards {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.metric-mini-card {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: 8px;
  padding: 1.25rem;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.02);
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.metric-lbl {
  font-size: 0.75rem;
  color: var(--text-muted);
  font-weight: 700;
  text-transform: uppercase;
}

.metric-val {
  font-size: 1.25rem;
  font-weight: 800;
}

.carrier-performance-table-wrapper {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: 8px;
  overflow: hidden;
}

.carrier-badge {
  display: inline-block;
  font-size: 0.72rem;
  font-weight: 800;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
  text-transform: uppercase;
}

.carrier-badge.ghtk {
  background-color: #e6f4ea;
  color: #137333;
  border: 1px solid #ceead6;
}

.carrier-badge.ghn {
  background-color: #feefe3;
  color: #b06000;
  border: 1px solid #fad2b2;
}

@media (max-width: 768px) {
  .shipping-stats-grid {
    grid-template-columns: 1fr;
    gap: 1rem;
  }
}
</style>
