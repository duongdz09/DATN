<template>
  <AdminLayout>
    <div class="admin-analytics-page">
      <!-- Page Header -->
      <div class="page-header">
        <div>
          <h1 class="page-title">Thống kê & Báo cáo Doanh thu</h1>
          <p class="page-subtitle">Dữ liệu thời gian thực theo kỳ lọc, minh bạch dòng tiền, phân tích đa kênh và hiệu suất vận hành.</p>
        </div>
        
        <!-- Actions & Time Filter -->
        <div class="header-actions-flex">
          <button @click="exportToExcel" class="btn-excel-export" title="Xuất toàn bộ báo cáo doanh thu, top sản phẩm, khách hàng, nhân viên và ca bán hàng ra Excel">
            <span class="excel-icon">📊</span> Xuất Excel Báo Cáo
          </button>

          <div class="time-filter-tabs">
            <button 
              v-for="tab in timeTabs" 
              :key="tab.value" 
              @click="changePeriod(tab.value)" 
              :class="['time-tab-btn', { active: selectedPeriod === tab.value }]"
            >
              {{ tab.label }}
            </button>
          </div>
        </div>
      </div>

      <!-- Custom Date Range Bar (When Custom Period Selected) -->
      <div v-if="selectedPeriod === 'custom'" class="custom-date-bar">
        <div class="custom-date-inputs">
          <div class="input-group-date">
            <label>Từ ngày:</label>
            <input type="date" v-model="customStartDate" class="date-input" />
          </div>
          <div class="input-group-date">
            <label>Đến ngày:</label>
            <input type="date" v-model="customEndDate" class="date-input" />
          </div>
          <button @click="applyCustomDateFilter" class="btn-apply-date">
            🔍 Áp dụng lọc ngày
          </button>
        </div>
        <div class="date-range-hint text-xs text-muted" v-if="analyticsData.startDate && analyticsData.endDate">
          Đang xem: <strong>{{ analyticsData.startDate }}</strong> ➔ <strong>{{ analyticsData.endDate }}</strong>
        </div>
      </div>

      <!-- Loading State -->
      <div v-if="loading" class="loading-state-panel">
        <div class="spinner"></div>
        <p>Đang tải và tổng hợp dữ liệu thống kê từ hệ thống...</p>
      </div>

      <div v-else class="analytics-content">
        <!-- EXECUTIVE CASHFLOW SPOTLIGHT BANNER (DÀNH CHO NGƯỜI CHỦ / QUẢN LÝ) -->
        <div class="executive-spotlight-banner">
          <div class="spotlight-header">
            <div class="spotlight-title-group">
              <span class="spotlight-icon">📊</span>
              <div>
                <h2 class="spotlight-title">BÁO CÁO DÒNG TIỀN THỰC THU & NGUỒN THU</h2>
                <p class="spotlight-subtitle">Tổng quan thu nhập thực tế, minh bạch Chuyển khoản vs Tiền mặt và Kênh bán hàng</p>
              </div>
            </div>
            <div class="spotlight-time-badge">
              <span class="live-pulse"></span>
              <span>Kỳ báo cáo: <strong>{{ getPeriodLabel(selectedPeriod) }}</strong></span>
            </div>
          </div>

          <div class="cashflow-hero-grid">
            <!-- Hero Card 1: Tổng doanh thu thu về -->
            <div class="hero-cash-card primary-total">
              <div class="cash-card-header">
                <span class="card-label">💰 TỔNG TIỀN THU VỀ THỰC TẾ</span>
                <span class="card-tag green">Đã hoàn thành</span>
              </div>
              <div class="cash-card-main-val">{{ formatPrice(currentStats.revenue) }}</div>
              <div class="cash-card-sub-info">
                <span>Lợi nhuận gộp: <strong class="text-emerald-400">{{ formatPrice(currentStats.profit) }}</strong> ({{ currentStats.profitMarginPercent || 0 }}%)</span>
                <span>• {{ currentStats.orders }} đơn hàng ({{ currentStats.shoesSold }} sản phẩm)</span>
              </div>
            </div>

            <!-- Hero Card 2: Hình thức thanh toán (Tiền mặt vs Chuyển khoản) -->
            <div class="hero-cash-card payment-methods">
              <div class="cash-card-header">
                <span class="card-label">💳 TIỀN NHẬN ĐƯỢC THEO HÌNH THỨC</span>
                <span class="card-tag blue">Đối soát tiền mặt & CK</span>
              </div>
              <div class="payment-split-rows">
                <div class="split-row">
                  <div class="split-label-group">
                    <span class="method-icon">💵</span>
                    <div>
                      <div class="method-name">Tiền mặt (POS / COD)</div>
                      <div class="method-val">{{ formatPrice(currentStats.cashRevenue) }}</div>
                    </div>
                  </div>
                  <div class="method-percent text-amber">
                    {{ getPercent(currentStats.cashRevenue, currentStats.revenue) }}%
                  </div>
                </div>

                <div class="split-row">
                  <div class="split-label-group">
                    <span class="method-icon">🏦</span>
                    <div>
                      <div class="method-name">Chuyển khoản / VNPAY</div>
                      <div class="method-val">{{ formatPrice(currentStats.transferRevenue) }}</div>
                    </div>
                  </div>
                  <div class="method-percent text-blue">
                    {{ getPercent(currentStats.transferRevenue, currentStats.revenue) }}%
                  </div>
                </div>
              </div>

              <div class="progress-bar-track">
                <div class="progress-fill cash-fill" :style="{ width: getPercent(currentStats.cashRevenue, currentStats.revenue) + '%' }"></div>
                <div class="progress-fill transfer-fill" :style="{ width: getPercent(currentStats.transferRevenue, currentStats.revenue) + '%' }"></div>
              </div>
            </div>

            <!-- Hero Card 3: Nguồn thu (POS vs Online) -->
            <div class="hero-cash-card channel-sources">
              <div class="cash-card-header">
                <span class="card-label">🏪 NGUỒN THU ĐẾN TỪ ĐÂU?</span>
                <span class="card-tag purple">Phân kênh doanh thu</span>
              </div>
              <div class="payment-split-rows">
                <div class="split-row">
                  <div class="split-label-group">
                    <span class="method-icon">🏬</span>
                    <div>
                      <div class="method-name">Bán tại cửa hàng (POS)</div>
                      <div class="method-val">
                        {{ formatPrice(currentStats.posRevenue) }} 
                        <span class="badge-count-sm">({{ currentStats.posOrders || 0 }} đơn)</span>
                      </div>
                    </div>
                  </div>
                  <div class="method-percent text-purple">
                    {{ getPercent(currentStats.posRevenue, currentStats.revenue) }}%
                  </div>
                </div>

                <div class="split-row">
                  <div class="split-label-group">
                    <span class="method-icon">🌐</span>
                    <div>
                      <div class="method-name">Bán Online (Website)</div>
                      <div class="method-val">
                        {{ formatPrice(currentStats.onlineRevenue) }} 
                        <span class="badge-count-sm">({{ currentStats.onlineOrders || 0 }} đơn)</span>
                      </div>
                    </div>
                  </div>
                  <div class="method-percent text-indigo">
                    {{ getPercent(currentStats.onlineRevenue, currentStats.revenue) }}%
                  </div>
                </div>
              </div>

              <div class="progress-bar-track">
                <div class="progress-fill pos-fill" :style="{ width: getPercent(currentStats.posRevenue, currentStats.revenue) + '%' }"></div>
                <div class="progress-fill online-fill" :style="{ width: getPercent(currentStats.onlineRevenue, currentStats.revenue) + '%' }"></div>
              </div>
            </div>
          </div>
        </div>

        <!-- 8 Core KPI Cards Grid -->
        <div class="stats-grid">
          <!-- Card 1: Doanh thu -->
          <div class="stat-card">
            <div class="stat-info">
              <span class="stat-label">Doanh thu kỳ chọn</span>
              <span class="stat-value text-accent">{{ formatPrice(currentStats.revenue) }}</span>
            </div>
            <div class="stat-icon-wrapper blue">💵</div>
          </div>

          <!-- Card 2: Lợi nhuận gộp -->
          <div class="stat-card">
            <div class="stat-info">
              <span class="stat-label">Lợi nhuận gộp</span>
              <span class="stat-value text-success">{{ formatPrice(currentStats.profit) }}</span>
              <span class="stat-sub-badge">Margin: {{ currentStats.profitMarginPercent || 0 }}%</span>
            </div>
            <div class="stat-icon-wrapper green">📈</div>
          </div>

          <!-- Card 3: Giá vốn hàng bán (COGS) -->
          <div class="stat-card">
            <div class="stat-info">
              <span class="stat-label">Giá vốn hàng bán</span>
              <span class="stat-value text-amber">{{ formatPrice(currentStats.costOfGoodsSold || (currentStats.revenue - currentStats.profit)) }}</span>
            </div>
            <div class="stat-icon-wrapper orange">📦</div>
          </div>

          <!-- Card 4: Số đơn hàng -->
          <div class="stat-card">
            <div class="stat-info">
              <span class="stat-label">Số lượng đơn hàng</span>
              <span class="stat-value">{{ currentStats.orders }}</span>
            </div>
            <div class="stat-icon-wrapper purple">🛒</div>
          </div>

          <!-- Card 5: Khách hàng mới -->
          <div class="stat-card">
            <div class="stat-info">
              <span class="stat-label">Khách hàng mới</span>
              <span class="stat-value">{{ currentStats.customers }}</span>
            </div>
            <div class="stat-icon-wrapper teal">👥</div>
          </div>

          <!-- Card 6: Số sản phẩm đã bán -->
          <div class="stat-card">
            <div class="stat-info">
              <span class="stat-label">Sản phẩm đã bán</span>
              <span class="stat-value">{{ currentStats.shoesSold }} đôi</span>
            </div>
            <div class="stat-icon-wrapper indigo">👟</div>
          </div>

          <!-- Card 7: Phí vận chuyển thu được trong kỳ -->
          <div class="stat-card">
            <div class="stat-info">
              <span class="stat-label">Tổng phí ship thu kỳ này</span>
              <span class="stat-value text-blue">{{ formatPrice(currentStats.shippingFee) }}</span>
            </div>
            <div class="stat-icon-wrapper blue">🚚</div>
          </div>

          <!-- Card 8: Tồn kho cảnh báo & Giá trị kho -->
          <div class="stat-card">
            <div class="stat-info">
              <span class="stat-label">Tồn kho cảnh báo</span>
              <span class="stat-value" :class="analyticsData.lowStockCount > 0 ? 'text-danger' : ''">
                {{ analyticsData.lowStockCount || 0 }}
              </span>
              <span class="stat-sub-badge red" v-if="analyticsData.outOfStockCount > 0">
                {{ analyticsData.outOfStockCount }} hết hàng
              </span>
            </div>
            <div class="stat-icon-wrapper red">⚠️</div>
          </div>
        </div>

        <!-- Dynamic Time Trend Charts Section (Monthly System-wide) -->
        <div class="charts-section-grid">
          <!-- Dynamic Revenue & Profit Line Chart -->
          <div class="chart-panel col-span-2">
            <div class="chart-header flex justify-between items-center">
              <div>
                <h3 class="chart-title">Xu hướng Doanh thu & Lợi nhuận gộp theo Tháng (Toàn hệ thống {{ currentDisplayYear }})</h3>
                <span class="chart-subtitle">Tổng hợp 12 tháng kinh doanh trên toàn bộ hệ thống</span>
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
                <line v-for="i in 5" :key="i" x1="40" :y1="20 + (i-1)*35" x2="580" :y2="20 + (i-1)*35" stroke="#f1f5f9" stroke-width="1" />
                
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
                  r="4" 
                  fill="#ffffff" 
                  stroke="var(--accent-color)" 
                  stroke-width="2" 
                  class="chart-dot"
                  @mouseover="hoveredPoint = { type: 'revenue', idx, x: pt.x, y: pt.y, val: pt.value, label: currentTimeLabels[idx] }"
                  @mouseleave="hoveredPoint = null"
                />

                <!-- Profit Dots for each point -->
                <circle 
                  v-for="(pt, idx) in profitChartPoints" 
                  :key="'p-'+idx" 
                  :cx="pt.x" 
                  :cy="pt.y" 
                  r="4" 
                  fill="#ffffff" 
                  stroke="#10b981" 
                  stroke-width="2" 
                  class="chart-dot"
                  @mouseover="hoveredPoint = { type: 'profit', idx, x: pt.x, y: pt.y, val: pt.value, label: currentTimeLabels[idx] }"
                  @mouseleave="hoveredPoint = null"
                />

                <!-- Text labels (X Axis) -->
                <text 
                  v-for="(lbl, idx) in displayedXLabels" 
                  :key="idx" 
                  :x="lbl.x" 
                  y="195" 
                  class="axis-text" 
                  text-anchor="middle"
                >
                  {{ lbl.text }}
                </text>
              </svg>

              <!-- Chart Tooltip -->
              <div 
                v-if="hoveredPoint && hoveredPoint.type === 'revenue'" 
                class="chart-tooltip"
                :style="{ left: hoveredPoint.x + 'px', top: (hoveredPoint.y - 45) + 'px' }"
              >
                <strong>{{ fullMonthLabels[hoveredPoint.idx] || hoveredPoint.label }}</strong>
                <div>Doanh thu: {{ formatPrice(hoveredPoint.val) }}</div>
              </div>

              <!-- Profit Chart Tooltip -->
              <div 
                v-if="hoveredPoint && hoveredPoint.type === 'profit'" 
                class="chart-tooltip profit-tooltip"
                :style="{ left: hoveredPoint.x + 'px', top: (hoveredPoint.y - 45) + 'px' }"
              >
                <strong>{{ fullMonthLabels[hoveredPoint.idx] || hoveredPoint.label }}</strong>
                <div>Lợi nhuận: {{ formatPrice(hoveredPoint.val) }}</div>
              </div>
            </div>
          </div>

          <!-- Dynamic Orders Bar Chart -->
          <div class="chart-panel">
            <div class="chart-header">
              <h3 class="chart-title">Số lượng đơn hàng theo Tháng</h3>
              <span class="chart-subtitle">Tổng đơn hàng phát sinh trong 12 tháng (Toàn hệ thống)</span>
            </div>
            <div class="chart-body">
              <svg viewBox="0 0 300 220" class="svg-chart">
                <!-- Grid Lines -->
                <line v-for="i in 5" :key="i" x1="30" :y1="20 + (i-1)*35" x2="290" :y2="20 + (i-1)*35" stroke="#f1f5f9" stroke-width="1" />
                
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
                  @mouseover="hoveredPoint = { type: 'orders', idx, x: bar.x + bar.w/2 + 10, y: bar.y + 30, val: bar.value, label: currentTimeLabels[idx] }"
                  @mouseleave="hoveredPoint = null"
                />

                <!-- Text labels (X Axis) -->
                <text 
                  v-for="(lbl, idx) in displayedOrdersXLabels" 
                  :key="idx" 
                  :x="lbl.x" 
                  y="195" 
                  class="axis-text-sm" 
                  text-anchor="middle"
                >
                  {{ lbl.text }}
                </text>
              </svg>

              <!-- Chart Tooltip -->
              <div 
                v-if="hoveredPoint && hoveredPoint.type === 'orders'" 
                class="chart-tooltip"
                :style="{ left: hoveredPoint.x + 'px', top: (hoveredPoint.y - 45) + 'px' }"
              >
                <strong>{{ fullMonthLabels[hoveredPoint.idx] || hoveredPoint.label }}</strong>
                <div>{{ hoveredPoint.val }} đơn hàng</div>
              </div>
            </div>
          </div>
        </div>



        <!-- Brands & Categories Distribution Row -->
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

        <!-- Tables Row 1: Top 5 Products & Low Stock Warnings -->
        <div class="analytics-tables-grid">
          <!-- Top 5 products -->
          <div class="table-panel">
            <div class="flex justify-between items-center mb-3">
              <h3 class="panel-title mb-0">⭐ Top 5 sản phẩm bán chạy (Toàn hệ thống)</h3>
              <span class="card-tag purple">Toàn thời gian</span>
            </div>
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
                    <td colspan="4" class="empty-table text-center text-muted">Chưa ghi nhận dữ liệu bán hàng trên hệ thống.</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>

          <!-- Low Stock Warnings -->
          <div class="table-panel">
            <div class="flex justify-between items-center mb-3">
              <h3 class="panel-title text-danger-title mb-0">⚠️ Cảnh báo tồn kho & Hết hàng</h3>
              <span class="card-tag red">Cần nhập thêm</span>
            </div>
            <div class="table-wrapper-small">
              <table class="report-table">
                <thead>
                  <tr>
                    <th>Mã SKU</th>
                    <th>Sản phẩm / Size / Màu</th>
                    <th class="text-center">Tồn kho</th>
                    <th class="text-center">Trạng thái</th>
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
                    <td class="text-center font-bold" :class="item.stock === 0 ? 'text-danger' : 'text-amber'">
                      {{ item.stock }} đôi
                    </td>
                    <td class="text-center">
                      <span v-if="item.stock === 0" class="badge-status-danger">HẾT HÀNG</span>
                      <span v-else class="badge-status-warning">SẮP HẾT (≤{{ item.minStock }})</span>
                    </td>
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

        <!-- Row 2 Tables: Top KH & Top NV -->
        <div class="analytics-tables-grid mt-6">
          <!-- Top 5 Customers -->
          <div class="table-panel">
            <div class="flex justify-between items-center mb-3">
              <h3 class="panel-title text-indigo-title mb-0">🏆 Top 5 Khách hàng Chi tiêu nhiều nhất (Toàn hệ thống)</h3>
              <span class="card-tag blue">Toàn thời gian</span>
            </div>
            <div class="table-wrapper-small">
              <table class="report-table">
                <thead>
                  <tr>
                    <th>Khách hàng</th>
                    <th>Liên hệ (SĐT / Email)</th>
                    <th class="text-center">Số đơn mua</th>
                    <th class="text-right">Tổng chi tiêu</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="cust in analyticsData.topCustomers" :key="cust.id">
                    <td>
                      <div class="user-info-flex">
                        <img :src="cust.anhDaiDien || 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=80&q=80'" class="avatar-sm" />
                        <div>
                          <div class="font-bold text-dark">{{ cust.hoTen || cust.tenDangNhap }}</div>
                          <span class="tier-pill-sm">{{ cust.hangThanhVien || 'KIM CƯƠNG' }}</span>
                        </div>
                      </div>
                    </td>
                    <td>
                      <div class="text-xs font-bold text-dark">{{ cust.soDienThoai || '---' }}</div>
                      <div class="text-xs text-muted">{{ cust.email }}</div>
                    </td>
                    <td class="text-center font-bold">{{ cust.orderCount }} đơn</td>
                    <td class="text-right text-success font-bold">{{ formatPrice(cust.totalSpent) }}</td>
                  </tr>
                  <tr v-if="!analyticsData.topCustomers || analyticsData.topCustomers.length === 0">
                    <td colspan="4" class="empty-table text-center text-muted">Chưa có dữ liệu khách hàng trên hệ thống.</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>

          <!-- Top 5 Staffs -->
          <div class="table-panel">
            <div class="flex justify-between items-center mb-3">
              <h3 class="panel-title text-purple-title mb-0">🌟 Top 5 Nhân viên Bán hàng xuất sắc nhất (Toàn hệ thống)</h3>
              <span class="card-tag purple">Toàn thời gian</span>
            </div>
            <div class="table-wrapper-small">
              <table class="report-table">
                <thead>
                  <tr>
                    <th>Mã & Tên Nhân viên</th>
                    <th>Email / SĐT</th>
                    <th class="text-center">Số đơn hoàn thành</th>
                    <th class="text-right">Doanh thu đạt</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="staff in analyticsData.topStaffs" :key="staff.id">
                    <td>
                      <div class="user-info-flex">
                        <code class="staff-code-badge">{{ staff.maNV }}</code>
                        <div>
                          <div class="font-bold text-dark">{{ staff.hoTen }}</div>
                          <div class="text-xs text-muted">@{{ staff.tenDangNhap }}</div>
                        </div>
                      </div>
                    </td>
                    <td>
                      <div class="text-xs text-dark">{{ staff.email }}</div>
                      <div class="text-xs text-muted">{{ staff.soDienThoai || '---' }}</div>
                    </td>
                    <td class="text-center font-bold">{{ staff.salesCount }} đơn</td>
                    <td class="text-right text-purple font-bold">{{ formatPrice(staff.totalRevenue) }}</td>
                  </tr>
                  <tr v-if="!analyticsData.topStaffs || analyticsData.topStaffs.length === 0">
                    <td colspan="4" class="empty-table text-center text-muted">Chưa ghi nhận dữ liệu nhân viên trên hệ thống.</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <!-- Shipping Analytics Section -->
        <div class="shipping-analytics-section mt-6">
          <div class="chart-panel">
            <div class="chart-header flex justify-between items-center">
              <div>
                <h3 class="chart-title">🚚 Quản lý & Hiệu suất Đơn vị Vận chuyển (Toàn hệ thống)</h3>
                <span class="chart-subtitle">Tổng quan tần suất giao hàng và phí vận chuyển thu hộ trên toàn bộ hệ thống</span>
              </div>
              <div class="badge-shipping-total">
                Tổng phí ship toàn hệ thống: <strong class="text-blue">{{ formatPrice(currentShippingStats.totalShippingFee) }}</strong>
              </div>
            </div>
            <div class="shipping-stats-grid">
              <!-- Summary Metrics -->
              <div class="shipping-metric-cards">
                <div class="metric-mini-card">
                  <span class="metric-lbl">Đơn hàng đang giao</span>
                  <span class="metric-val text-warning">{{ currentShippingStats.activeShipments || 0 }} đơn</span>
                </div>
                <div class="metric-mini-card">
                  <span class="metric-lbl">Phí ship trung bình</span>
                  <span class="metric-val text-indigo">{{ formatPrice(currentShippingStats.averageFee || 0) }}</span>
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
                    <tr v-for="(count, carrier) in currentShippingStats.carrierCounts" :key="carrier">
                      <td>
                        <span class="carrier-badge" :class="getCarrierClass(carrier)">{{ carrier }}</span>
                      </td>
                      <td class="text-center font-bold">{{ count }} đơn</td>
                      <td class="text-right text-indigo font-bold">{{ formatPrice(currentShippingStats.carrierFees[carrier] || 0) }}</td>
                      <td class="text-right font-bold text-success">
                        {{ Math.round(((currentShippingStats.carrierFees[carrier] || 0) / (currentShippingStats.totalShippingFee || 1)) * 100) }}%
                      </td>
                    </tr>
                    <tr v-if="!currentShippingStats.carrierCounts || Object.keys(currentShippingStats.carrierCounts).length === 0">
                      <td colspan="4" class="empty-table text-center text-muted">
                        Chưa có đơn vận chuyển phát sinh trên hệ thống.
                      </td>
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
import { ref, onMounted, onBeforeUnmount, computed } from 'vue';
import AdminLayout from '../components/AdminLayout.vue';
import * as analyticsService from '../services/analyticsService';
import { formatPrice } from '../utils/format';
import * as XLSX from 'xlsx';

function formatDate(dateStr) {
  if (!dateStr) return '---';
  try {
    const d = new Date(dateStr);
    if (isNaN(d.getTime())) return dateStr;
    const day = String(d.getDate()).padStart(2, '0');
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const year = d.getFullYear();
    const hours = String(d.getHours()).padStart(2, '0');
    const mins = String(d.getMinutes()).padStart(2, '0');
    return `${day}/${month}/${year} ${hours}:${mins}`;
  } catch (e) {
    return String(dateStr);
  }
}

// Config
const timeTabs = [
  { value: 'today', label: 'Hôm nay' },
  { value: 'yesterday', label: 'Hôm qua' },
  { value: '7days', label: '7 ngày qua' },
  { value: '30days', label: '30 ngày qua' },
  { value: 'month', label: 'Tháng này' },
  { value: 'last_month', label: 'Tháng trước' },
  { value: 'year', label: 'Năm nay' },
  { value: 'custom', label: '📅 Tùy chọn' }
];

// State
const loading = ref(true);
const selectedPeriod = ref('today');
const customStartDate = ref(new Date(Date.now() - 6 * 86400000).toISOString().slice(0, 10));
const customEndDate = ref(new Date().toISOString().slice(0, 10));

const analyticsData = ref({
  totalProducts: 0,
  totalOrders: 0,
  totalCustomers: 0,
  totalRevenue: 0,
  totalProfit: 0,
  lowStockCount: 0,
  outOfStockCount: 0,
  totalInventoryQuantity: 0,
  totalInventoryValue: 0,
  brandData: {},
  categoryData: {},
  orderStatusBreakdown: {},
  sizeSalesData: {},
  colorSalesData: {},
  timeSeriesLabels: [],
  timeSeriesRevenue: [],
  timeSeriesProfit: [],
  timeSeriesOrders: [],
  monthlyRevenue: [],
  monthlyProfit: [],
  monthlyOrders: [],
  topProducts: [],
  lowStockProducts: [],
  topCustomers: [],
  topStaffs: [],
  recentShifts: [],
  periodShippingStats: {
    totalShippingFee: 0,
    carrierCounts: {},
    carrierFees: {},
    activeShipments: 0,
    averageFee: 0
  },
  currentPeriodStats: null,
  todayStats: null,
  yesterdayStats: null,
  last7DaysStats: null,
  last30DaysStats: null,
  thisMonthStats: null,
  lastMonthStats: null,
  thisYearStats: null
});

const hoveredPoint = ref(null);

function getPercent(part, total) {
  if (!total || total === 0) return 0;
  return Math.round(((part || 0) / total) * 100);
}

function getPeriodLabel(period) {
  if (period === 'today') return 'Hôm nay (' + new Date().toLocaleDateString('vi-VN') + ')';
  if (period === 'yesterday') return 'Hôm qua';
  if (period === '7days') return '7 ngày qua';
  if (period === '30days') return '30 ngày qua';
  if (period === 'month') return 'Tháng này';
  if (period === 'last_month') return 'Tháng trước';
  if (period === 'year') return 'Năm nay';
  if (period === 'custom') return `Từ ${customStartDate.value} đến ${customEndDate.value}`;
  return 'Hôm nay';
}

function getTimeAxisLabel() {
  if (selectedPeriod.value === 'today' || selectedPeriod.value === 'yesterday') return 'khung giờ (24 giờ)';
  if (selectedPeriod.value === '7days' || selectedPeriod.value === '30days' || selectedPeriod.value === 'month' || selectedPeriod.value === 'last_month') return 'từng ngày';
  if (selectedPeriod.value === 'year') return '12 tháng';
  return 'ngày được chọn';
}

function changePeriod(period) {
  selectedPeriod.value = period;
  if (period !== 'custom') {
    fetchAnalytics();
  }
}

function applyCustomDateFilter() {
  if (!customStartDate.value || !customEndDate.value) {
    alert('Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc.');
    return;
  }
  if (new Date(customStartDate.value) > new Date(customEndDate.value)) {
    alert('Ngày bắt đầu không được lớn hơn ngày kết thúc.');
    return;
  }
  fetchAnalytics();
}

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
    const params = {
      period: selectedPeriod.value
    };
    if (selectedPeriod.value === 'custom') {
      params.startDate = customStartDate.value;
      params.endDate = customEndDate.value;
    }
    const response = await analyticsService.getAnalytics(params);
    const data = response.value ? response.value : (response.data ? response.data : null);
    if (data) {
      analyticsData.value = data;
    }
  } catch (error) {
    console.error('Lỗi nạp báo cáo thống kê:', error);
  } finally {
    loading.value = false;
  }
}

// Compute statistics dynamically based on time period
const currentStats = computed(() => {
  if (analyticsData.value.currentPeriodStats) {
    return analyticsData.value.currentPeriodStats;
  }
  
  let statsObj = null;
  if (selectedPeriod.value === 'today') {
    statsObj = analyticsData.value.todayStats;
  } else if (selectedPeriod.value === 'yesterday') {
    statsObj = analyticsData.value.yesterdayStats;
  } else if (selectedPeriod.value === '7days') {
    statsObj = analyticsData.value.last7DaysStats;
  } else if (selectedPeriod.value === '30days') {
    statsObj = analyticsData.value.last30DaysStats;
  } else if (selectedPeriod.value === 'month') {
    statsObj = analyticsData.value.thisMonthStats;
  } else if (selectedPeriod.value === 'last_month') {
    statsObj = analyticsData.value.lastMonthStats;
  } else {
    statsObj = analyticsData.value.thisYearStats;
  }
  
  if (statsObj) {
    return {
      revenue: statsObj.revenue || 0,
      profit: statsObj.profit || 0,
      orders: statsObj.orders || 0,
      customers: statsObj.customers || 0,
      shoesSold: statsObj.shoesSold || 0,
      cashRevenue: statsObj.cashRevenue || 0,
      transferRevenue: statsObj.transferRevenue || 0,
      posRevenue: statsObj.posRevenue || 0,
      onlineRevenue: statsObj.onlineRevenue || 0,
      posOrders: statsObj.posOrders || 0,
      onlineOrders: statsObj.onlineOrders || 0,
      shippingFee: statsObj.shippingFee || 0,
      costOfGoodsSold: statsObj.costOfGoodsSold || 0,
      profitMarginPercent: statsObj.profitMarginPercent || 0
    };
  }
  
  return {
    revenue: 0,
    profit: 0,
    orders: 0,
    customers: 0,
    shoesSold: 0,
    cashRevenue: 0,
    transferRevenue: 0,
    posRevenue: 0,
    onlineRevenue: 0,
    posOrders: 0,
    onlineOrders: 0,
    shippingFee: 0,
    costOfGoodsSold: 0,
    profitMarginPercent: 0
  };
});

const currentShippingStats = computed(() => {
  return analyticsData.value.periodShippingStats || {
    totalShippingFee: 0,
    carrierCounts: {},
    carrierFees: {},
    activeShipments: 0,
    averageFee: 0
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

// Time series labels & arrays (Monthly System-wide: 12 months)
const currentDisplayYear = computed(() => {
  return new Date().getFullYear();
});

const fullMonthLabels = ['Tháng 1', 'Tháng 2', 'Tháng 3', 'Tháng 4', 'Tháng 5', 'Tháng 6', 'Tháng 7', 'Tháng 8', 'Tháng 9', 'Tháng 10', 'Tháng 11', 'Tháng 12'];
const monthShortLabels = ['T1', 'T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'T8', 'T9', 'T10', 'T11', 'T12'];

const currentTimeLabels = computed(() => {
  return monthShortLabels;
});

const currentRevenueList = computed(() => {
  return analyticsData.value.monthlyRevenue || Array(12).fill(0);
});

const currentProfitList = computed(() => {
  return analyticsData.value.monthlyProfit || Array(12).fill(0);
});

const currentOrdersList = computed(() => {
  return analyticsData.value.monthlyOrders || Array(12).fill(0);
});

// Compute Revenue SVG Points
const revenueChartPoints = computed(() => {
  const list = currentRevenueList.value;
  if (list.length === 0) return [];
  
  const revMax = Math.max(...list, ...(currentProfitList.value || [])) || 1;
  const height = 200;
  const width = 600;
  const paddingY = 30;
  const paddingX = 40;
  
  return list.map((val, idx) => {
    const step = list.length > 1 ? (width - 2 * paddingX) / (list.length - 1) : 0;
    const x = paddingX + idx * step;
    const y = height - paddingY - (val / revMax) * (height - 2 * paddingY);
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
  const revList = currentRevenueList.value;
  const list = currentProfitList.value;
  if (list.length === 0) return [];
  
  const revMax = Math.max(...revList, ...list) || 1;
  const height = 200;
  const width = 600;
  const paddingY = 30;
  const paddingX = 40;
  
  return list.map((val, idx) => {
    const step = list.length > 1 ? (width - 2 * paddingX) / (list.length - 1) : 0;
    const x = paddingX + idx * step;
    const y = height - paddingY - (val / revMax) * (height - 2 * paddingY);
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

// X Axis labels for 12 months line chart
const displayedXLabels = computed(() => {
  const labels = currentTimeLabels.value;
  const width = 600;
  const paddingX = 40;
  const total = labels.length;
  if (total === 0) return [];
  
  return labels.map((lbl, idx) => {
    const step = total > 1 ? (width - 2 * paddingX) / (total - 1) : 0;
    const x = paddingX + idx * step;
    return { text: lbl, x };
  });
});

// Compute Orders SVG Bars
const ordersChartBars = computed(() => {
  const list = currentOrdersList.value;
  if (list.length === 0) return [];
  
  const max = Math.max(...list) || 1;
  const height = 200;
  const paddingY = 30;
  const startX = 35;
  const availableWidth = 250;
  const total = list.length;
  
  const barWidth = Math.max(4, Math.min(18, (availableWidth / total) * 0.7));
  const barStep = total > 1 ? availableWidth / total : 0;
  
  return list.map((val, idx) => {
    const x = startX + idx * barStep;
    const h = (val / max) * (height - 2 * paddingY);
    const y = height - paddingY - h;
    return {
      x,
      y,
      w: barWidth,
      h: Math.max(2, h),
      value: val
    };
  });
});

// X Axis labels for 12 months bar chart
const displayedOrdersXLabels = computed(() => {
  const labels = currentTimeLabels.value;
  const total = labels.length;
  if (total === 0) return [];
  
  let interval = 1;
  if (total > 15) interval = Math.ceil(total / 6);
  else if (total > 7) interval = 2;
  
  const startX = 35;
  const availableWidth = 250;
  const barStep = total > 1 ? availableWidth / total : 0;
  
  const result = [];
  labels.forEach((lbl, idx) => {
    if (idx % interval === 0 || idx === total - 1) {
      const x = startX + idx * barStep + 5;
      result.push({ text: lbl, x });
    }
  });
  return result;
});

// Order Status Helpers
const orderStatusMap = computed(() => {
  return analyticsData.value.orderStatusBreakdown || {
    CHO_XAC_NHAN: 0,
    DA_XAC_NHAN: 0,
    DANG_GIAO: 0,
    HOAN_THANH: 0,
    DA_HUY: 0
  };
});

function getStatusLabel(key) {
  const labels = {
    CHO_XAC_NHAN: 'Chờ xác nhận',
    DA_XAC_NHAN: 'Đã xác nhận',
    DANG_GIAO: 'Đang giao hàng',
    HOAN_THANH: 'Đã hoàn thành',
    DA_HUY: 'Đã hủy đơn'
  };
  return labels[key] || key;
}

function getStatusClass(key) {
  const classes = {
    CHO_XAC_NHAN: 'amber',
    DA_XAC_NHAN: 'blue',
    DANG_GIAO: 'purple',
    HOAN_THANH: 'green',
    DA_HUY: 'red'
  };
  return classes[key] || 'blue';
}

function getOrderStatusPercent(count) {
  const total = Object.values(orderStatusMap.value).reduce((s, v) => s + v, 0) || 1;
  return Math.round((count / total) * 100);
}

// Size & Color Matrix
const sizeBars = computed(() => {
  const data = analyticsData.value.sizeSalesData || {};
  const entries = Object.entries(data);
  const total = entries.reduce((s, [_, v]) => s + v, 0) || 1;
  return entries.map(([name, count]) => ({
    name,
    count,
    percent: Math.round((count / total) * 100)
  })).sort((a, b) => b.count - a.count);
});

const colorList = computed(() => {
  const data = analyticsData.value.colorSalesData || {};
  return Object.entries(data).map(([name, count]) => ({ name, count })).sort((a, b) => b.count - a.count);
});

function getColorCode(colorName) {
  if (!colorName) return '#94a3b8';
  const c = colorName.toLowerCase();
  if (c.includes('trắng') || c.includes('white')) return '#f8fafc';
  if (c.includes('đen') || c.includes('black')) return '#1e293b';
  if (c.includes('đỏ') || c.includes('red')) return '#ef4444';
  if (c.includes('xanh') || c.includes('blue')) return '#3b82f6';
  if (c.includes('xám') || c.includes('grey') || c.includes('gray')) return '#64748b';
  if (c.includes('vàng') || c.includes('yellow')) return '#f59e0b';
  if (c.includes('hồng') || c.includes('pink')) return '#ec4899';
  if (c.includes('cam') || c.includes('orange')) return '#f97316';
  return '#6366f1';
}

function getCarrierClass(carrier) {
  const c = (carrier || '').toLowerCase();
  if (c.includes('ghn')) return 'ghn';
  if (c.includes('ghtk')) return 'ghtk';
  if (c.includes('viettel')) return 'viettel';
  if (c.includes('shopee') || c.includes('spx')) return 'spx';
  return 'default';
}

// Comprehensive Multi-sheet Excel Export
function exportToExcel() {
  const wb = XLSX.utils.book_new();

  // 1. Sheet Tổng Quan Doanh Thu & Nguồn Thu
  const overviewData = [
    { "Hạng mục": "Kỳ báo cáo", "Giá trị": getPeriodLabel(selectedPeriod.value) },
    { "Hạng mục": "Ngày bắt đầu", "Giá trị": analyticsData.value.startDate || '---' },
    { "Hạng mục": "Ngày kết thúc", "Giá trị": analyticsData.value.endDate || '---' },
    { "Hạng mục": "Tổng Doanh Thu Thu Về", "Giá trị": currentStats.value.revenue },
    { "Hạng mục": "Lợi Nhuận Gộp", "Giá trị": currentStats.value.profit },
    { "Hạng mục": "Tỷ Suất Lợi Nhuận Gộp (%)", "Giá trị": (currentStats.value.profitMarginPercent || 0) + "%" },
    { "Hạng mục": "Giá Vốn Hàng Bán (COGS)", "Giá trị": currentStats.value.costOfGoodsSold },
    { "Hạng mục": "Tổng Số Đơn Hàng", "Giá trị": currentStats.value.orders },
    { "Hạng mục": "Số Khách Hàng Mới", "Giá trị": currentStats.value.customers },
    { "Hạng mục": "Sản Phẩm Đã Bán (Đôi)", "Giá trị": currentStats.value.shoesSold },
    { "Hạng mục": "Thu Tiền Mặt (POS/COD)", "Giá trị": currentStats.value.cashRevenue },
    { "Hạng mục": "Thu Chuyển Khoản/VNPAY", "Giá trị": currentStats.value.transferRevenue },
    { "Hạng mục": "Bán Tại Cửa Hàng (POS) - Doanh Thu", "Giá trị": currentStats.value.posRevenue },
    { "Hạng mục": "Bán Tại Cửa Hàng (POS) - Số Đơn", "Giá trị": currentStats.value.posOrders },
    { "Hạng mục": "Bán Online (Website) - Doanh Thu", "Giá trị": currentStats.value.onlineRevenue },
    { "Hạng mục": "Bán Online (Website) - Số Đơn", "Giá trị": currentStats.value.onlineOrders },
    { "Hạng mục": "Tổng Phí Ship Thu Trong Kỳ", "Giá trị": currentStats.value.shippingFee },
    { "Hạng mục": "Tổng Vốn Tồn Kho Toàn Shop", "Giá trị": analyticsData.value.totalInventoryValue },
    { "Hạng mục": "Tổng Số Lượng Tồn Kho (Đôi)", "Giá trị": analyticsData.value.totalInventoryQuantity }
  ];
  const wsOverview = XLSX.utils.json_to_sheet(overviewData);
  XLSX.utils.book_append_sheet(wb, wsOverview, "Tong_Quan_Doanh_Thu");

  // 2. Sheet Doanh Thu & Lợi Nhuận Theo Tháng (Monthly Time Series)
  if (fullMonthLabels.length > 0) {
    const timeData = fullMonthLabels.map((lbl, idx) => ({
      "Tháng": lbl,
      "Doanh Thu (VND)": currentRevenueList.value[idx] || 0,
      "Lợi Nhuận Gộp (VND)": currentProfitList.value[idx] || 0,
      "Số Đơn Hàng": currentOrdersList.value[idx] || 0
    }));
    const wsTime = XLSX.utils.json_to_sheet(timeData);
    XLSX.utils.book_append_sheet(wb, wsTime, "Doanh_Thu_Theo_Thang");
  }

  // 3. Sheet Top Sản Phẩm Bán Chạy
  if (analyticsData.value.topProducts && analyticsData.value.topProducts.length > 0) {
    const topProdData = analyticsData.value.topProducts.map((p, idx) => ({
      "STT": idx + 1,
      "Tên Sản Phẩm": p.productName,
      "Thương Hiệu": p.brandName,
      "Số Lượng Đã Bán": p.quantitySold,
      "Doanh Thu (VND)": p.revenue
    }));
    const wsTopProd = XLSX.utils.json_to_sheet(topProdData);
    XLSX.utils.book_append_sheet(wb, wsTopProd, "Top_San_Pham");
  }

  // 4. Sheet Top Khách Hàng Chi Tiêu
  if (analyticsData.value.topCustomers && analyticsData.value.topCustomers.length > 0) {
    const topCustData = analyticsData.value.topCustomers.map((c, idx) => ({
      "STT": idx + 1,
      "Họ và Tên": c.hoTen || c.tenDangNhap,
      "Tên Đăng Nhập": c.tenDangNhap,
      "Email": c.email,
      "Số Điện Thoại": c.soDienThoai || '---',
      "Hạng Thành Viên": c.hangThanhVien || 'MỚI',
      "Số Đơn Mua": c.orderCount,
      "Tổng Chi Tiêu (VND)": c.totalSpent
    }));
    const wsTopCust = XLSX.utils.json_to_sheet(topCustData);
    XLSX.utils.book_append_sheet(wb, wsTopCust, "Top_Khach_Hang");
  }

  // 5. Sheet Top Nhân Viên Bán Hàng
  if (analyticsData.value.topStaffs && analyticsData.value.topStaffs.length > 0) {
    const topStaffData = analyticsData.value.topStaffs.map((s, idx) => ({
      "STT": idx + 1,
      "Mã Nhân Viên": s.maNV,
      "Họ và Tên": s.hoTen,
      "Tên Đăng Nhập": s.tenDangNhap,
      "Email": s.email,
      "Số Điện Thoại": s.soDienThoai || '---',
      "Số Đơn Bán Hoàn Thành": s.salesCount,
      "Doanh Thu Đạt (VND)": s.totalRevenue
    }));
    const wsTopStaff = XLSX.utils.json_to_sheet(topStaffData);
    XLSX.utils.book_append_sheet(wb, wsTopStaff, "Top_Nhan_Vien");
  }

  // 6. Sheet Thống Kê Ca Bán Hàng
  if (analyticsData.value.recentShifts && analyticsData.value.recentShifts.length > 0) {
    const shiftData = analyticsData.value.recentShifts.map((sh, idx) => ({
      "STT": idx + 1,
      "Mã Ca": sh.maCa,
      "Nhân Viên Trực": sh.tenNhanVien,
      "Nhân Viên Nhận Ca": sh.tenNhanVienNhanCa || '---',
      "Thời Gian Mở": formatDate(sh.thoiGianMo),
      "Thời Gian Đóng": sh.thoiGianDong ? formatDate(sh.thoiGianDong) : 'Đang trực ca',
      "Tiền Đầu Ca (VND)": sh.tienDauCa,
      "Doanh Thu Tiền Mặt": sh.doanhThuTienMat,
      "Doanh Thu CK/VNPAY": sh.doanhThuChuyenKhoan,
      "Tiền Thực Tế Kết Ca": sh.tienCuoiCaThucTe || sh.tienCuoiCaHeThong,
      "Chênh Lệch Quỹ": sh.chenhLech || 0,
      "Trạng Thái": sh.trangThai === 1 ? 'Đang trực ca' : (sh.trangThai === 2 ? 'Chờ bàn giao' : 'Đã kết ca')
    }));
    const wsShifts = XLSX.utils.json_to_sheet(shiftData);
    XLSX.utils.book_append_sheet(wb, wsShifts, "Ca_Ban_Hang");
  }

  // 7. Sheet Đơn Vị Vận Chuyển
  if (currentShippingStats.value.carrierCounts && Object.keys(currentShippingStats.value.carrierCounts).length > 0) {
    const shipData = Object.keys(currentShippingStats.value.carrierCounts).map((c, idx) => ({
      "STT": idx + 1,
      "Đơn Vị Vận Chuyển": c,
      "Số Lượng Đơn": currentShippingStats.value.carrierCounts[c],
      "Tổng Phí Thu Hộ (VND)": currentShippingStats.value.carrierFees[c] || 0
    }));
    const wsShip = XLSX.utils.json_to_sheet(shipData);
    XLSX.utils.book_append_sheet(wb, wsShip, "Don_Vi_Van_Chuyen");
  }

  // 8. Sheet Cảnh Báo Tồn Kho
  if (analyticsData.value.lowStockProducts && analyticsData.value.lowStockProducts.length > 0) {
    const lowStockData = analyticsData.value.lowStockProducts.map((p, idx) => ({
      "STT": idx + 1,
      "Mã SKU": p.sku,
      "Tên Sản Phẩm": p.productName,
      "Kích Cỡ": p.size,
      "Màu Sắc": p.color,
      "Số Lượng Tồn Hiện Tại": p.stock,
      "Mức Tồn Tối Thiểu": p.minStock,
      "Tình Trạng": p.stock === 0 ? "HẾT HÀNG" : "SẮP HẾT"
    }));
    const wsLowStock = XLSX.utils.json_to_sheet(lowStockData);
    XLSX.utils.book_append_sheet(wb, wsLowStock, "Canh_Bao_Ton_Kho");
  }

  const fileName = `Bao_Cao_Thong_Ke_GOFIT_${new Date().toISOString().slice(0, 10)}.xlsx`;
  XLSX.writeFile(wb, fileName);
}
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
  flex-wrap: wrap;
}

.page-title {
  font-size: 1.75rem;
  font-weight: 800;
  color: #0f172a;
  margin: 0 0 0.25rem 0;
  letter-spacing: -0.02em;
}

.page-subtitle {
  font-size: 0.88rem;
  color: #64748b;
  margin: 0;
}

.header-actions-flex {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.btn-excel-export {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: #ffffff;
  border: none;
  font-size: 0.85rem;
  font-weight: 600;
  padding: 0.55rem 1rem;
  border-radius: 8px;
  cursor: pointer;
  box-shadow: 0 2px 6px rgba(16, 185, 129, 0.25);
  transition: all 0.2s ease;
}

.btn-excel-export:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 10px rgba(16, 185, 129, 0.35);
}

/* Time tabs filters */
.time-filter-tabs {
  display: flex;
  background-color: #ffffff;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  padding: 0.25rem;
  gap: 0.2rem;
  box-shadow: 0 2px 4px rgba(0,0,0,0.02);
  flex-wrap: wrap;
}

.time-tab-btn {
  background: transparent;
  color: #64748b;
  border: none;
  font-size: 0.82rem;
  font-weight: 600;
  padding: 0.4rem 0.75rem;
  border-radius: 7px;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.time-tab-btn:hover {
  color: #1e293b;
  background-color: #f1f5f9;
}

.time-tab-btn.active {
  background-color: var(--accent-color);
  color: #ffffff;
  box-shadow: 0 2px 6px rgba(37, 99, 235, 0.25);
}

/* Custom Date Range Bar */
.custom-date-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  padding: 0.75rem 1.25rem;
  box-shadow: 0 2px 4px rgba(0,0,0,0.02);
  flex-wrap: wrap;
  gap: 1rem;
}

.custom-date-inputs {
  display: flex;
  align-items: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.input-group-date {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.85rem;
  font-weight: 600;
  color: #334155;
}

.date-input {
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0.35rem 0.6rem;
  font-size: 0.85rem;
  color: #1e293b;
  background: #f8fafc;
  outline: none;
}

.date-input:focus {
  border-color: var(--accent-color);
  background: #ffffff;
}

.btn-apply-date {
  background: var(--accent-color);
  color: #ffffff;
  border: none;
  padding: 0.45rem 1rem;
  border-radius: 6px;
  font-size: 0.85rem;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.2s;
}

.btn-apply-date:hover {
  opacity: 0.9;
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

/* EXECUTIVE SPOTLIGHT BANNER */
.executive-spotlight-banner {
  background: linear-gradient(135deg, #0f172a 0%, #1e1b4b 60%, #1e293b 100%);
  color: #ffffff;
  border-radius: 16px;
  padding: 1.5rem 1.75rem;
  box-shadow: 0 10px 25px -5px rgba(15, 23, 42, 0.3);
  position: relative;
  overflow: hidden;
}

.executive-spotlight-banner::before {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 300px;
  height: 100%;
  background: radial-gradient(circle at top right, rgba(99, 102, 241, 0.18), transparent 70%);
  pointer-events: none;
}

.spotlight-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.25rem;
  flex-wrap: wrap;
  gap: 0.75rem;
}

.spotlight-title-group {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.spotlight-icon {
  font-size: 1.75rem;
}

.spotlight-title {
  font-size: 1.15rem;
  font-weight: 800;
  letter-spacing: 0.04em;
  margin: 0;
  color: #f8fafc;
}

.spotlight-subtitle {
  font-size: 0.8rem;
  color: #94a3b8;
  margin: 0.15rem 0 0 0;
}

.spotlight-time-badge {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background: rgba(255, 255, 255, 0.1);
  padding: 0.35rem 0.85rem;
  border-radius: 20px;
  font-size: 0.8rem;
  border: 1px solid rgba(255, 255, 255, 0.15);
}

.live-pulse {
  width: 8px;
  height: 8px;
  background-color: #10b981;
  border-radius: 50%;
  box-shadow: 0 0 8px #10b981;
}

.cashflow-hero-grid {
  display: grid;
  grid-template-columns: 1.3fr 1.35fr 1.35fr;
  gap: 1.25rem;
}

@media (max-width: 1100px) {
  .cashflow-hero-grid {
    grid-template-columns: 1fr;
  }
}

.hero-cash-card {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 1.15rem 1.25rem;
  backdrop-filter: blur(8px);
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.hero-cash-card.primary-total {
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.2) 0%, rgba(16, 185, 129, 0.15) 100%);
  border-color: rgba(99, 102, 241, 0.3);
}

.cash-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.6rem;
}

.card-label {
  font-size: 0.78rem;
  font-weight: 700;
  letter-spacing: 0.03em;
  color: #cbd5e1;
}

.card-tag {
  font-size: 0.7rem;
  font-weight: 700;
  padding: 0.15rem 0.5rem;
  border-radius: 6px;
}

.card-tag.green { background: rgba(16, 185, 129, 0.2); color: #34d399; }
.card-tag.blue { background: rgba(59, 130, 246, 0.2); color: #60a5fa; }
.card-tag.purple { background: rgba(168, 85, 247, 0.2); color: #c084fc; }
.card-tag.red { background: rgba(239, 68, 68, 0.2); color: #f87171; }

.cash-card-main-val {
  font-size: 2rem;
  font-weight: 900;
  color: #ffffff;
  letter-spacing: -0.02em;
  margin: 0.2rem 0 0.5rem 0;
}

.cash-card-sub-info {
  font-size: 0.8rem;
  color: #cbd5e1;
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.payment-split-rows {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  margin-bottom: 0.75rem;
}

.split-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.split-label-group {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.method-icon {
  font-size: 1.1rem;
}

.method-name {
  font-size: 0.76rem;
  color: #94a3b8;
}

.method-val {
  font-size: 0.95rem;
  font-weight: 700;
  color: #f8fafc;
}

.method-percent {
  font-size: 0.85rem;
  font-weight: 800;
}

.text-amber { color: #fbbf24; }
.text-blue { color: #60a5fa; }
.text-purple { color: #c084fc; }
.text-indigo { color: #818cf8; }

.badge-count-sm {
  font-size: 0.72rem;
  font-weight: normal;
  color: #94a3b8;
}

.progress-bar-track {
  display: flex;
  height: 6px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  transition: width 0.4s ease;
}

.cash-fill { background-color: #f59e0b; }
.transfer-fill { background-color: #3b82f6; }
.pos-fill { background-color: #a855f7; }
.online-fill { background-color: #6366f1; }

/* Stats KPI Cards Grid (8 items) */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1rem;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}

.stat-card {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 1.15rem 1.25rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 4px rgba(0,0,0,0.02);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(0,0,0,0.05);
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.stat-label {
  font-size: 0.78rem;
  color: #64748b;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.02em;
}

.stat-value {
  font-size: 1.45rem;
  font-weight: 800;
  color: #0f172a;
  letter-spacing: -0.01em;
}

.stat-sub-badge {
  font-size: 0.72rem;
  font-weight: 700;
  color: #10b981;
  background: #ecfdf5;
  padding: 0.1rem 0.4rem;
  border-radius: 4px;
  width: fit-content;
}

.stat-sub-badge.red {
  color: #ef4444;
  background: #fef2f2;
}

.stat-icon-wrapper {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.25rem;
}

.stat-icon-wrapper.blue { background: #eff6ff; }
.stat-icon-wrapper.green { background: #ecfdf5; }
.stat-icon-wrapper.orange { background: #fffbeb; }
.stat-icon-wrapper.purple { background: #faf5ff; }
.stat-icon-wrapper.teal { background: #f0fdfa; }
.stat-icon-wrapper.indigo { background: #e0e7ff; }
.stat-icon-wrapper.red { background: #fef2f2; }

/* Charts Layout Grid */
.charts-section-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.25rem;
}

@media (max-width: 1000px) {
  .charts-section-grid {
    grid-template-columns: 1fr;
  }
}

.chart-panel {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 1.25rem;
  box-shadow: 0 2px 4px rgba(0,0,0,0.02);
  display: flex;
  flex-direction: column;
}

.chart-panel.col-span-2 {
  grid-column: span 2;
}

@media (max-width: 1000px) {
  .chart-panel.col-span-2 {
    grid-column: span 1;
  }
}

.chart-header {
  margin-bottom: 1rem;
}

.chart-title {
  font-size: 1rem;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.chart-subtitle {
  font-size: 0.78rem;
  color: #64748b;
}

.chart-legends-inline {
  display: flex;
  gap: 1rem;
  font-size: 0.8rem;
  font-weight: 600;
  color: #475569;
}

.legend-indicator {
  display: inline-block;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  margin-right: 0.3rem;
}

.legend-indicator.blue { background-color: var(--accent-color); }
.legend-indicator.green { background-color: #10b981; }

.chart-body {
  position: relative;
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.svg-chart {
  width: 100%;
  height: auto;
  overflow: visible;
}

.axis-text {
  font-size: 11px;
  fill: #64748b;
  font-weight: 600;
}

.axis-text-sm {
  font-size: 9px;
  fill: #64748b;
  font-weight: 600;
}

.chart-dot {
  cursor: pointer;
  transition: r 0.2s ease;
}

.chart-dot:hover {
  r: 7;
}

.chart-bar {
  cursor: pointer;
  transition: opacity 0.2s ease;
}

.chart-bar:hover {
  opacity: 0.8;
}

.chart-tooltip {
  position: absolute;
  background: #0f172a;
  color: #ffffff;
  padding: 0.4rem 0.7rem;
  border-radius: 6px;
  font-size: 0.75rem;
  pointer-events: none;
  transform: translateX(-50%);
  white-space: nowrap;
  box-shadow: 0 4px 6px rgba(0,0,0,0.15);
  z-index: 10;
}

.chart-tooltip.profit-tooltip {
  background: #065f46;
}

/* Funnel & Order Status Widget */
.funnel-body {
  display: block;
}

.order-status-list {
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
}

.order-status-row {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

.status-row-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 0.82rem;
}

.status-badge-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
  margin-right: 0.4rem;
}

.status-badge-dot.amber { background-color: #f59e0b; }
.status-badge-dot.blue { background-color: #3b82f6; }
.status-badge-dot.purple { background-color: #a855f7; }
.status-badge-dot.green { background-color: #10b981; }
.status-badge-dot.red { background-color: #ef4444; }

.progress-bar-bg {
  height: 7px;
  background: #f1f5f9;
  border-radius: 4px;
  overflow: hidden;
}

.progress-bar-fill.amber { background-color: #f59e0b; }
.progress-bar-fill.blue { background-color: #3b82f6; }
.progress-bar-fill.purple { background-color: #a855f7; }
.progress-bar-fill.green { background-color: #10b981; }
.progress-bar-fill.red { background-color: #ef4444; }
.progress-bar-fill.bg-indigo { background-color: #6366f1; }

/* Size and Color Matrix */
.size-color-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
  width: 100%;
}

@media (max-width: 768px) {
  .size-color-grid {
    grid-template-columns: 1fr;
  }
}

.sub-column-title {
  font-size: 0.85rem;
  font-weight: 700;
  color: #334155;
  margin: 0 0 0.75rem 0;
}

.size-bars-list {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}

.size-bar-item {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.size-bar-header {
  display: flex;
  justify-content: space-between;
  font-size: 0.8rem;
}

.badge-size {
  background: #e0e7ff;
  color: #3730a3;
  padding: 0.1rem 0.4rem;
  border-radius: 4px;
  font-size: 0.75rem;
}

.color-tags-flex {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.color-stat-pill {
  display: flex;
  align-items: center;
  gap: 0.35rem;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 20px;
  padding: 0.3rem 0.65rem;
  font-size: 0.78rem;
}

.color-swatch-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  border: 1px solid #cbd5e1;
}

.inventory-valuation-box {
  background: #f8fafc;
  border: 1px dashed #cbd5e1;
  border-radius: 10px;
  padding: 0.85rem;
}

.val-box-header {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  font-size: 0.8rem;
  color: #475569;
}

.val-number {
  font-size: 1.35rem;
  font-weight: 800;
  color: #0f172a;
  margin: 0.2rem 0;
}

/* Donut & Progress Category */
.donut-container {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  width: 100%;
}

.donut-center-val {
  font-size: 18px;
  font-weight: 800;
  fill: #0f172a;
}

.donut-center-lbl {
  font-size: 10px;
  fill: #64748b;
}

.donut-legend {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
  flex: 1;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  font-size: 0.78rem;
}

.legend-color {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.legend-name {
  font-weight: 600;
  color: #1e293b;
  flex: 1;
}

.category-progress-list {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
  width: 100%;
}

.cat-progress-labels {
  display: flex;
  justify-content: space-between;
  font-size: 0.82rem;
  margin-bottom: 0.25rem;
}

/* Tables */
.analytics-tables-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.25rem;
}

@media (max-width: 900px) {
  .analytics-tables-grid {
    grid-template-columns: 1fr;
  }
}

.table-panel {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 1.25rem;
  box-shadow: 0 2px 4px rgba(0,0,0,0.02);
}

.panel-title {
  font-size: 0.98rem;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 1rem 0;
}

.table-wrapper-small {
  overflow-x: auto;
}

.report-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.82rem;
}

.report-table th {
  text-align: left;
  padding: 0.6rem 0.75rem;
  background: #f8fafc;
  color: #64748b;
  font-weight: 600;
  border-bottom: 1px solid #e2e8f0;
}

.report-table td {
  padding: 0.7rem 0.75rem;
  border-bottom: 1px solid #f1f5f9;
  color: #334155;
}

.report-table tr:last-child td {
  border-bottom: none;
}

.sku-code {
  background: #f1f5f9;
  padding: 0.15rem 0.4rem;
  border-radius: 4px;
  font-family: monospace;
  font-weight: 600;
  color: #0f172a;
}

.sku-code.blue {
  background: #eff6ff;
  color: #2563eb;
}

.tag-brand {
  background: #f1f5f9;
  color: #475569;
  padding: 0.15rem 0.45rem;
  border-radius: 4px;
  font-size: 0.75rem;
  font-weight: 600;
}

.badge-status-danger {
  background: #fef2f2;
  color: #ef4444;
  font-weight: 700;
  font-size: 0.7rem;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
}

.badge-status-warning {
  background: #fffbeb;
  color: #d97706;
  font-weight: 700;
  font-size: 0.7rem;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
}

.user-info-flex {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.avatar-sm {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}

.tier-pill-sm {
  font-size: 0.68rem;
  font-weight: 700;
  background: #f0fdf4;
  color: #16a34a;
  padding: 0.05rem 0.35rem;
  border-radius: 4px;
}

.staff-code-badge {
  background: #faf5ff;
  color: #7c3aed;
  font-weight: 700;
  padding: 0.15rem 0.4rem;
  border-radius: 4px;
  font-size: 0.72rem;
}

.status-badge {
  font-size: 0.72rem;
  font-weight: 700;
  padding: 0.2rem 0.55rem;
  border-radius: 6px;
}

.status-badge.active-shift { background: #dcfce7; color: #15803d; }
.status-badge.pending-shift { background: #fef9c3; color: #a16207; }
.status-badge.closed-shift { background: #f1f5f9; color: #64748b; }

/* Shipping section */
.badge-shipping-total {
  font-size: 0.85rem;
  color: #475569;
}

.shipping-stats-grid {
  display: grid;
  grid-template-columns: 200px 1fr;
  gap: 1.25rem;
}

@media (max-width: 768px) {
  .shipping-stats-grid {
    grid-template-columns: 1fr;
  }
}

.shipping-metric-cards {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.metric-mini-card {
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 0.85rem;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.metric-lbl {
  font-size: 0.75rem;
  color: #64748b;
  font-weight: 600;
}

.metric-val {
  font-size: 1.2rem;
  font-weight: 800;
}

.carrier-badge {
  font-weight: 700;
  font-size: 0.78rem;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
}

.carrier-badge.ghn { background: #fff7ed; color: #ea580c; }
.carrier-badge.ghtk { background: #f0fdf4; color: #16a34a; }
.carrier-badge.viettel { background: #fef2f2; color: #dc2626; }
.carrier-badge.spx { background: #fff1f2; color: #e11d48; }
.carrier-badge.default { background: #f1f5f9; color: #475569; }

/* Utility classes */
.text-dark { color: #0f172a; }
.text-accent { color: var(--accent-color); }
.text-success { color: #10b981; }
.text-danger { color: #ef4444; }
.text-warning { color: #f59e0b; }
.text-muted { color: #64748b; }
.text-xs { font-size: 0.75rem; }
.font-bold { font-weight: 700; }
.font-medium { font-weight: 500; }
.text-center { text-align: center; }
.text-right { text-align: right; }
.flex { display: flex; }
.justify-between { justify-content: space-between; }
.items-center { align-items: center; }
.mt-4 { margin-top: 1rem; }
.mt-6 { margin-top: 1.5rem; }
.mb-0 { margin-bottom: 0 !important; }
.mb-3 { margin-bottom: 0.75rem; }
.mb-4 { margin-bottom: 1rem; }
</style>
