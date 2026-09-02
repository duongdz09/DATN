<template>
  <AdminLayout>
    <div class="admin-orders-page">
      <!-- Filter Card Section ("Bộ lọc") -->
      <div class="card-panel filter-panel">
        <div class="card-header">
          <div class="card-title-group">
            <span class="filter-icon-svg">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="#475569" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3"></polygon>
              </svg>
            </span>
            <h2 class="card-title">Bộ lọc</h2>
          </div>
        </div>

        <div class="filter-grid">
          <!-- Input Tìm kiếm -->
          <div class="filter-item flex-1">
            <label class="filter-label">Tìm kiếm</label>
            <div class="search-input-wrapper">
              <span class="search-icon-svg">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="#94a3b8" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <circle cx="11" cy="11" r="8"></circle>
                  <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
                </svg>
              </span>
              <input 
                type="text" 
                v-model="filters.keyword" 
                @input="handleSearch" 
                placeholder="Mã đơn hàng, tên khách, SĐT, NV..." 
                class="form-control input-with-icon"
              />
            </div>
          </div>

          <!-- Select Trạng thái đơn -->
          <div class="filter-item">
            <label class="filter-label">Trạng thái</label>
            <div class="select-wrapper">
              <select v-model="filters.status" @change="handleFilterChange" class="form-control select-control">
                <option value="all">Tất cả trạng thái</option>
                <option value="10">Hóa đơn chờ (POS)</option>
                <option value="0">Chờ xác nhận</option>
                <option value="1">Đã xác nhận</option>
                <option value="6">Chờ lấy hàng</option>
                <option value="2">Đang giao hàng</option>
                <option value="3">Đã giao hàng</option>
                <option value="7">Hoàn thành</option>
                <option value="4">Đã hủy</option>
                <option value="5">Giao hàng thất bại</option>
                <option value="8">Cần hoàn tiền</option>
              </select>
            </div>
          </div>

          <!-- Select Loại đơn -->
          <div class="filter-item">
            <label class="filter-label">Loại đơn</label>
            <div class="select-wrapper">
              <select v-model="filters.orderType" @change="handleFilterChange" class="form-control select-control">
                <option value="all">Tất cả loại đơn</option>
                <option value="pos">Tại quầy (POS)</option>
                <option value="web">Trực tuyến (Web)</option>
              </select>
            </div>
          </div>

          <!-- Select Phương thức thanh toán -->
          <div class="filter-item">
            <label class="filter-label">Phương thức TT</label>
            <div class="select-wrapper">
              <select v-model="filters.paymentMethod" @change="handleFilterChange" class="form-control select-control">
                <option value="all">Tất cả phương thức</option>
                <option value="Tiền mặt">Tiền mặt</option>
                <option value="Chuyển khoản">Chuyển khoản / VietQR</option>
                <option value="Kết hợp">Kết hợp (Tiền mặt + Chuyển khoản)</option>
                <option value="VNPay">VNPay</option>
                <option value="COD">COD</option>
              </select>
            </div>
          </div>

          <!-- Input Ngày bắt đầu -->
          <div class="filter-item">
            <label class="filter-label">Từ ngày</label>
            <div class="date-input-wrapper">
              <input 
                type="date" 
                v-model="filters.startDate" 
                @change="handleFilterChange" 
                class="form-control"
              />
              <span class="date-icon-svg">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="#94a3b8" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect>
                  <line x1="16" y1="2" x2="16" y2="6"></line>
                  <line x1="8" y1="2" x2="8" y2="6"></line>
                  <line x1="3" y1="10" x2="21" y2="10"></line>
                </svg>
              </span>
            </div>
          </div>

          <!-- Input Ngày kết thúc -->
          <div class="filter-item">
            <label class="filter-label">Đến ngày</label>
            <div class="date-input-wrapper">
              <input 
                type="date" 
                v-model="filters.endDate" 
                @change="handleFilterChange" 
                class="form-control"
              />
              <span class="date-icon-svg">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="#94a3b8" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect>
                  <line x1="16" y1="2" x2="16" y2="6"></line>
                  <line x1="8" y1="2" x2="8" y2="6"></line>
                  <line x1="3" y1="10" x2="21" y2="10"></line>
                </svg>
              </span>
            </div>
          </div>

          <!-- Filter Action Buttons -->
          <div class="filter-actions-group">
            <button type="button" @click="resetFilters" class="btn btn-outline-danger btn-filter-action" title="Xóa tất cả các bộ lọc">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8"></path>
                <path d="M3 3v5h5"></path>
              </svg>
              Đặt lại
            </button>

            <button type="button" @click="exportExcel" class="btn btn-outline-rose btn-filter-action" title="Xuất danh sách ra file Excel">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                <polyline points="14 2 14 8 20 8"></polyline>
                <line x1="16" y1="13" x2="8" y2="13"></line>
                <line x1="16" y1="17" x2="8" y2="17"></line>
                <polyline points="10 9 9 9 8 9"></polyline>
              </svg>
              Xuất Excel
            </button>
          </div>
        </div>
      </div>

      <!-- Main Orders Panel ("Danh sách đơn hàng") -->
      <div class="card-panel table-panel">
        <div class="panel-header-row">
          <div class="card-title-group">
            <span class="panel-icon-svg">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                <polyline points="14 2 14 8 20 8"></polyline>
                <line x1="16" y1="13" x2="8" y2="13"></line>
                <line x1="16" y1="17" x2="8" y2="17"></line>
                <polyline points="10 9 9 9 8 9"></polyline>
              </svg>
            </span>
            <h2 class="card-title">Danh sách đơn hàng</h2>
          </div>
        </div>

        <!-- Table Data Section -->
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải danh sách đơn hàng...</p>
        </div>

        <div v-else class="table-wrapper">
          <table class="orders-table">
            <thead>
              <tr>
                <th class="col-stt">STT</th>
                <th class="col-code">Mã đơn</th>
                <th class="col-staff">Mã nhân viên</th>
                <th class="col-customer">Khách hàng</th>
                <th class="col-phone">SĐT khách hàng</th>
                <th class="col-ship">Phí ship</th>
                <th class="col-amount text-right">Tổng tiền</th>
                <th class="col-date">Ngày tạo</th>
                <th class="col-type">Loại đơn</th>
                <th class="col-status">Trạng thái</th>
                <th class="col-actions text-center">Hành động</th>
              </tr>
            </thead>

            <tbody>
              <tr v-for="(o, index) in orders" :key="o.id" class="order-row">
                <td class="col-stt-val">{{ pageIndex * pageSize + index + 1 }}</td>
                <td class="col-code-val">
                  <span class="code-link" @click="openDetailModal(o)" title="Xem chi tiết đơn hàng">
                    #{{ o.orderCode }}
                  </span>
                </td>
                <td class="col-staff-val">
                  <span class="staff-code-badge">{{ o.staffCode || 'Không có' }}</span>
                </td>
                <td>
                  <div class="customer-info-cell clickable-customer" @click="viewCustomerDetails(o.customerPhone || o.customerName)">
                    <div class="cust-name font-bold text-dark">{{ o.customerName || 'Khách lẻ' }}</div>
                    <div class="cust-username text-muted">@{{ o.customerUsername || 'Khách lẻ' }}</div>
                  </div>
                </td>
                <td class="text-muted">{{ o.customerPhone || 'Không có' }}</td>
                <td class="text-muted">{{ formatPrice(extractShippingFee(o.deliveryAddress, o)) }}</td>
                <td class="text-right font-semibold price-val">
                  {{ formatPrice(o.totalAmount || 0) }}
                </td>
                <td class="text-muted text-sm">{{ formatDateTime(o.createdDate) }}</td>
                <td>
                  <span :class="['type-badge', o.orderCode.startsWith('HD-POS-') ? 'pos' : 'web']">
                    {{ o.orderCode.startsWith('HD-POS-') ? 'Cửa hàng' : 'Trực tuyến' }}
                  </span>
                </td>
                <td>
                  <span :class="['status-pill', getStatusClass(o.status)]">
                    {{ getStatusText(o.status) }}
                  </span>
                </td>
                <td class="col-actions-cell text-center">
                  <button @click="openDetailModal(o)" class="btn-action-view" title="Xem chi tiết đơn hàng">
                    <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="#475569" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                      <circle cx="12" cy="12" r="3"></circle>
                    </svg>
                  </button>
                </td>
              </tr>

              <tr v-if="orders.length === 0">
                <td colspan="11" class="empty-row">
                  <div class="empty-state">
                    <span class="empty-icon-svg">
                      <svg viewBox="0 0 24 24" width="40" height="40" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M22 12h-6l-2 3h-4l-2-3H2v10a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V12z"></path>
                        <path d="M5.45 5.11L2 12v0h20v0l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z"></path>
                      </svg>
                    </span>
                    <p>Không tìm thấy đơn hàng nào khớp với điều kiện lọc.</p>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <!-- Pagination & Controls Footer -->
          <div class="table-pagination-footer">
            <div class="pagination-left">
              <span class="total-info">Tổng số: <strong>{{ totalElements }}</strong> đơn hàng</span>
              <div class="page-size-selector">
                <label class="text-muted">Hiển thị:</label>
                <select v-model="pageSize" @change="handlePageSizeChange" class="select-pagesize">
                  <option :value="5">5 / trang</option>
                  <option :value="10">10 / trang</option>
                  <option :value="20">20 / trang</option>
                  <option :value="50">50 / trang</option>
                </select>
              </div>
            </div>

            <div class="pagination-right">
              <button 
                :disabled="pageIndex === 0" 
                @click="goToPage(pageIndex - 1)" 
                class="pg-btn" 
                title="Trang trước"
              >
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="15 18 9 12 15 6"></polyline>
                </svg>
              </button>

              <span class="pg-number">Trang {{ pageIndex + 1 }} / {{ totalPages || 1 }}</span>

              <button 
                :disabled="pageIndex >= totalPages - 1" 
                @click="goToPage(pageIndex + 1)" 
                class="pg-btn" 
                title="Trang sau"
              >
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="9 18 15 12 9 6"></polyline>
                </svg>
              </button>

              <button @click="fetchOrders(false)" class="pg-btn refresh-btn" title="Tải lại dữ liệu">
                <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M21.5 2v6h-6M21.34 15.57a10 10 0 1 1-.57-8.38l5.67-5.67"></path>
                </svg>
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Floating Action Button -->
      <div class="floating-fab-container">
        <button class="fab-btn" @click="fetchOrders(false)" title="Làm mới danh sách đơn hàng">
          <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="#ffffff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z"></path>
            <line x1="3" y1="6" x2="21" y2="6"></line>
            <path d="M16 10a4 4 0 0 1-8 0"></path>
          </svg>
        </button>
      </div>

      <!-- Order Details Workflow Modal -->
      <div class="modal-overlay" v-if="showModal" @click.self="closeModal">
        <div class="modal-card modal-large">
          <div class="modal-header">
            <h3>Chi tiết đơn hàng #{{ selectedOrder.orderCode }}</h3>
            <button class="close-modal-btn" @click="closeModal">&times;</button>
          </div>
          
          <div class="modal-body">
            <div class="order-details-grid">
              <!-- Left section: Receiver Info & Items -->
              <div class="details-left">
                <h4 class="details-section-title">Thông tin giao nhận & Thanh toán</h4>
                <div class="info-block">
                  <div class="info-row">
                    <span class="info-lbl">Họ tên người nhận:</span>
                    <span class="clickable-link font-bold" @click="viewCustomerDetails(selectedOrder.customerPhone || selectedOrder.customerName)" style="color: #2563eb; text-decoration: underline; cursor: pointer;">
                      {{ selectedOrder.customerName }}
                    </span>
                  </div>
                  <div class="info-row"><span class="info-lbl">Số điện thoại:</span> {{ selectedOrder.customerPhone || 'Chưa cập nhật' }}</div>
                  <div class="info-row"><span class="info-lbl">Nhân viên xử lý:</span> {{ selectedOrder.staffName || 'Hệ thống' }} ({{ selectedOrder.staffCode || 'N/A' }})</div>
                  <div class="info-row"><span class="info-lbl">Địa chỉ nhận hàng:</span> {{ selectedOrder.deliveryAddress || 'Mua trực tiếp tại quầy' }}</div>
                  <div class="info-row"><span class="info-lbl">Thanh toán bằng:</span> {{ selectedOrder.paymentMethod }}</div>
                  <div class="info-row" v-if="selectedOrder.note"><span class="info-lbl">Ghi chú:</span> {{ selectedOrder.note }}</div>
                  
                  <!-- Refund Alert for Admin -->
                  <div class="info-row refund-admin-alert" v-if="(selectedOrder.status === 4 || selectedOrder.status === 5) && isOnlinePaid(selectedOrder)" style="margin-top: 10px; padding: 10px 12px; background-color: #fef2f2; border: 1px solid #fca5a5; border-radius: 6px; color: #991b1b; display: block;">
                    <div style="font-weight: 700; font-size: 0.9rem;">💳 YÊU CẦU HOÀN TIỀN VNPAY / THẺ</div>
                    <div style="font-size: 0.85rem; margin-top: 2px;">
                      Đơn hàng đã thanh toán trực tuyến qua <strong>{{ selectedOrder.paymentMethod }}</strong>. Số tiền cần hoàn trả: <strong style="color: #dc2626;">{{ formatPrice(selectedOrder.totalAmount || 0) }}</strong>. Hệ thống đã tự động ghi nhận tiến trình hoàn trả tiền cho khách hàng.
                    </div>
                  </div>
                </div>

                <h4 class="details-section-title items-margin">Danh sách sản phẩm mua</h4>
                <table class="items-table">
                  <thead>
                    <tr>
                      <th>Sản phẩm</th>
                      <th class="text-center">Số lượng</th>
                      <th class="text-right">Đơn giá</th>
                      <th class="text-right">Thành tiền</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="item in selectedOrder.orderDetails" :key="item.id">
                      <td>
                        <div class="item-name-variant">
                          <span class="font-bold text-dark">{{ item.productName }}</span>
                          <span class="text-muted text-xs">SKU: {{ item.sku }} | Size: {{ item.size }} | Màu: {{ item.color }}</span>
                        </div>
                      </td>
                      <td class="text-center">{{ item.quantity }} đôi</td>
                      <td class="text-right">{{ formatPrice(item.unitPrice) }}</td>
                      <td class="text-right font-bold text-indigo">{{ formatPrice(item.subTotal) }}</td>
                    </tr>
                  </tbody>
                  <tfoot>
                    <tr>
                      <td colspan="3" class="text-right font-bold">Tạm tính:</td>
                      <td class="text-right font-bold text-indigo">{{ formatPrice(getOrderSubtotal(selectedOrder)) }}</td>
                    </tr>
                    <!-- Voucher discount row -->
                    <tr v-if="selectedOrder.tienGiamGia - (selectedOrder.tienGiamGiaThanhVien || 0) > 0">
                      <td colspan="3" class="text-right font-bold text-red">
                        Giảm giá Voucher 
                        <span class="voucher-code-badge clickable-badge" v-if="selectedOrder.voucherCode" @click="viewVoucherDetails(selectedOrder.voucherCode)">
                          {{ selectedOrder.voucherCode }}
                        </span>
                        <span v-if="selectedOrder.voucherGiaTriGiam" class="text-sm font-normal">
                          ({{ selectedOrder.voucherLoaiVoucher == 0 ? `Giảm ${selectedOrder.voucherGiaTriGiam}%` : `Giảm ${formatPrice(selectedOrder.voucherGiaTriGiam)}` }})
                        </span>:
                      </td>
                      <td class="text-right font-bold text-red">- {{ formatPrice(selectedOrder.tienGiamGia - (selectedOrder.tienGiamGiaThanhVien || 0)) }}</td>
                    </tr>

                    <!-- Member Rank discount row -->
                    <tr v-if="(selectedOrder.tienGiamGiaThanhVien || 0) > 0">
                      <td colspan="3" class="text-right font-bold text-red">
                        Ưu đãi hạng 
                        <span class="px-2 py-0.5 rounded text-xs font-bold" style="background-color: #e0f2fe; color: #0369a1; margin-left: 0.25rem;">
                          {{ selectedOrder.hangThanhVien }}
                        </span>
                        <span class="text-sm font-normal" style="margin-left: 0.25rem;">
                          ({{ getMemberRankPercent(selectedOrder.hangThanhVien) }})
                        </span>:
                      </td>
                      <td class="text-right font-bold text-red">- {{ formatPrice(selectedOrder.tienGiamGiaThanhVien) }}</td>
                    </tr>
                    <tr v-if="extractShippingFee(selectedOrder.deliveryAddress, selectedOrder) > 0">
                      <td colspan="3" class="text-right font-bold text-blue">Phí giao hàng:</td>
                      <td class="text-right font-bold text-blue">+ {{ formatPrice(extractShippingFee(selectedOrder.deliveryAddress, selectedOrder)) }}</td>
                    </tr>
                    <tr>
                      <td colspan="3" class="text-right font-bold text-lg">Tổng thanh toán:</td>
                      <td class="text-right font-bold text-indigo text-lg">
                        {{ formatPrice(selectedOrder.totalAmount || 0) }}
                      </td>
                    </tr>
                  </tfoot>
                </table>
              </div>

              <!-- Right section: Status & Action Timeline -->
              <div class="details-right">
                <h4 class="details-section-title">Trạng thái đơn hàng</h4>
                
                <!-- Status Timeline -->
                <div class="status-timeline">
                  <div :class="['timeline-step', { active: selectedOrder.status >= 0, current: selectedOrder.status === 0 }]">
                    <div class="step-icon">📝</div>
                    <div class="step-content">
                      <div class="step-title">Tạo đơn hàng</div>
                      <div class="step-desc">Đơn hàng được ghi nhận trên hệ thống.</div>
                    </div>
                  </div>
                  <div :class="['timeline-step', { active: selectedOrder.status >= 1, current: selectedOrder.status === 1 }]" v-if="(selectedOrder.status !== 4 && selectedOrder.status !== 5) || selectedOrder.status >= 1">
                    <div class="step-icon">✔</div>
                    <div class="step-content">
                      <div class="step-title">Xác nhận đơn</div>
                      <div class="step-desc">Nhân viên xác nhận đơn hàng đủ tồn kho.</div>
                    </div>
                  </div>
                  <div :class="['timeline-step', { active: selectedOrder.status >= 2, current: selectedOrder.status === 2 }]" v-if="(selectedOrder.status !== 4 && selectedOrder.status !== 5) || selectedOrder.status >= 2">
                    <div class="step-icon">🚚</div>
                    <div class="step-content">
                      <div class="step-title">Đang giao hàng</div>
                      <div class="step-desc">Đơn hàng được bàn giao cho đơn vị vận chuyển.</div>
                    </div>
                  </div>
                  <div :class="['timeline-step', { active: selectedOrder.status === 3 }]" v-if="(selectedOrder.status !== 4 && selectedOrder.status !== 5) || selectedOrder.status === 3">
                    <div class="step-icon">🤝</div>
                    <div class="step-content">
                      <div class="step-title">Đã hoàn thành</div>
                      <div class="step-desc">Đơn hàng đã được thanh toán và giao thành công.</div>
                    </div>
                  </div>
                  <div :class="['timeline-step', 'cancelled', { active: selectedOrder.status === 4 }]" v-if="selectedOrder.status === 4">
                    <div class="step-icon">❌</div>
                    <div class="step-content">
                      <div class="step-title">Đã hủy đơn</div>
                      <div class="step-desc">Đơn hàng đã bị hủy trước khi giao, sản phẩm hoàn kho.</div>
                    </div>
                  </div>
                  <div :class="['timeline-step', 'cancelled', { active: selectedOrder.status === 5 }]" v-if="selectedOrder.status === 5">
                    <div class="step-icon">🚫</div>
                    <div class="step-content">
                      <div class="step-title">Giao thất bại</div>
                      <div class="step-desc">Khách không nhận hàng hoặc giao thất bại, hàng hoàn về kho.</div>
                    </div>
                  </div>
                </div>

                <!-- Update Status Controls -->
                <div class="status-actions-box" v-if="selectedOrder.status !== 3 && selectedOrder.status !== 4 && selectedOrder.status !== 5">
                  <h4 class="details-section-title text-sm">Cập nhật tiến độ</h4>
                  
                  <div class="action-buttons-stack">
                    <button 
                      v-if="selectedOrder.status === 0" 
                      @click="updateStatus(1)" 
                      class="btn-status-action btn-confirm"
                    >
                      Xác nhận đơn hàng
                    </button>
                    <button 
                      v-if="selectedOrder.status === 1" 
                      @click="updateStatus(2)" 
                      class="btn-status-action btn-shipping"
                    >
                      Bàn giao giao hàng
                    </button>
                    <button 
                      v-if="selectedOrder.status === 2" 
                      @click="updateStatus(3)" 
                      class="btn-status-action btn-completed"
                    >
                      Đã giao & Hoàn thành
                    </button>

                    <!-- Cancel button only available before shipping (status 0 or 1) -->
                    <button 
                      v-if="selectedOrder.status === 0 || selectedOrder.status === 1"
                      @click="cancelOrder" 
                      class="btn-status-action btn-cancel-order"
                    >
                      Hủy đơn hàng này
                    </button>

                    <!-- Failed Delivery / Customer Refused button available when shipping (status 2) -->
                    <button 
                      v-if="selectedOrder.status === 2"
                      @click="failDeliveryOrder" 
                      class="btn-status-action btn-failed-delivery"
                      style="background-color: #ef4444; color: white; border: none;"
                    >
                      🚫 Giao thất bại / Khách không nhận
                    </button>
                  </div>
                </div>
              </div>
            </div>

            <!-- Hidden Printable Receipt -->
            <div style="display: none;">
              <div id="print-area">
                <div class="receipt-container">
                  <div class="receipt-header">
                    <h2 class="receipt-shop-name">SHOESSOP ADMIN</h2>
                    <p class="receipt-shop-addr">Tầng 5, Tòa nhà Titanium, Cầu Giấy, Hà Nội</p>
                    <p class="receipt-shop-phone">Hotline: 1900.6868</p>
                    <div class="receipt-divider"></div>
                    <h3 class="receipt-title">HÓA ĐƠN THANH TOÁN</h3>
                    <p class="receipt-meta">Mã HĐ: {{ selectedOrder.orderCode }}</p>
                    <p class="receipt-meta">Ngày mua: {{ formatDateTime(selectedOrder.createdDate) }}</p>
                  </div>

                  <div class="receipt-info-section">
                    <div class="receipt-info-row">
                      <span class="receipt-lbl">Khách hàng:</span>
                      <span class="receipt-val">{{ selectedOrder.customerName }}</span>
                    </div>
                    <div class="receipt-info-row" v-if="selectedOrder.customerPhone">
                      <span class="receipt-lbl">Số điện thoại:</span>
                      <span class="receipt-val">{{ selectedOrder.customerPhone }}</span>
                    </div>
                    <div class="receipt-info-row">
                      <span class="receipt-lbl">Hình thức:</span>
                      <span class="receipt-val">{{ selectedOrder.paymentMethod }}</span>
                    </div>
                    <div class="receipt-info-row" v-if="selectedOrder.deliveryAddress">
                      <span class="receipt-lbl">Địa chỉ:</span>
                      <span class="receipt-val text-xs">{{ selectedOrder.deliveryAddress }}</span>
                    </div>
                  </div>

                  <div class="receipt-divider"></div>

                  <table class="receipt-items-table">
                    <thead>
                      <tr>
                        <th>Sản phẩm</th>
                        <th class="text-center">SL</th>
                        <th class="text-right">Đơn giá</th>
                        <th class="text-right">T.Tiền</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr v-for="item in selectedOrder.orderDetails" :key="item.id">
                        <td>
                          <div class="receipt-item-name">{{ item.productName }}</div>
                          <div class="receipt-item-meta">Size: {{ item.size }} | Màu: {{ item.color }}</div>
                        </td>
                        <td class="text-center">{{ item.quantity }}</td>
                        <td class="text-right text-xs">{{ formatPrice(item.unitPrice) }}</td>
                        <td class="text-right font-bold">{{ formatPrice(item.subTotal) }}</td>
                      </tr>
                    </tbody>
                  </table>

                  <div class="receipt-divider"></div>

                  <div class="receipt-summary-block">
                    <div class="receipt-sum-row">
                      <span>1. Giá niêm yết:</span>
                      <span>{{ formatPrice(getOrderOriginalTotal(selectedOrder)) }}</span>
                    </div>
                    
                    <div class="receipt-sum-row text-red">
                      <span>2. Giảm KM sản phẩm:</span>
                      <span>- {{ formatPrice(getOrderCampaignDiscount(selectedOrder)) }}</span>
                    </div>

                    <div class="receipt-sum-row font-bold" style="border-top: 1px dashed #ddd; border-bottom: 1px dashed #ddd; padding: 4px 0;">
                      <span>3. Tạm tính (Giá bán):</span>
                      <span>{{ formatPrice(getOrderSubtotal(selectedOrder)) }}</span>
                    </div>

                    <div class="receipt-sum-row text-red">
                      <span>
                        4. Giảm thành viên
                        <strong class="text-xs font-bold" style="background-color: #e0f2fe; color: #0369a1; padding: 0.1rem 0.3rem; border-radius: 3px; margin-left: 0.25rem;" v-if="selectedOrder.hangThanhVien">
                          {{ selectedOrder.hangThanhVien }}
                        </strong>:
                      </span>
                      <span>- {{ formatPrice(selectedOrder.tienGiamGiaThanhVien || 0) }}</span>
                    </div>

                    <div class="receipt-sum-row text-red">
                      <span>
                        5. Giảm Voucher
                        <span class="voucher-code-badge clickable-badge" v-if="selectedOrder.voucherCode" style="background-color: #fee2e2; color: #ef4444; padding: 0.1rem 0.3rem; border-radius: 3px; margin-left: 0.25rem;">
                          {{ selectedOrder.voucherCode }}
                        </span>:
                      </span>
                      <span>- {{ formatPrice(getOrderVoucherDiscount(selectedOrder)) }}</span>
                    </div>

                    <div class="receipt-sum-row text-red">
                      <span>6. Giảm giá thủ công:</span>
                      <span>- {{ formatPrice(getOrderManualDiscount(selectedOrder)) }}</span>
                    </div>

                    <div class="receipt-sum-row text-blue" style="border-top: 1px dashed #ddd; padding-top: 4px;">
                      <span>Phí vận chuyển:</span>
                      <span>+ {{ formatPrice(extractShippingFee(selectedOrder.deliveryAddress, selectedOrder)) }}</span>
                    </div>

                    <div class="receipt-sum-row highlight" style="border-top: 2px solid #333; padding-top: 8px; margin-top: 6px;">
                      <span class="font-bold text-base">7. Khách phải trả (Thực tế):</span>
                      <span class="font-bold text-xl" style="color: #ef4444;">{{ formatPrice(selectedOrder.totalAmount || 0) }}</span>
                    </div>
                  </div>

                  <div class="receipt-footer">
                    <p>Cảm ơn Quý khách đã mua hàng!</p>
                    <p>Hẹn gặp lại quý khách.</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <div class="modal-footer print-hide">
            <button type="button" class="btn-modal-view-invoice" v-if="selectedOrder.status === 3" @click="viewInvoice(selectedOrder.orderCode)" style="background-color: #0284c7; color: white; padding: 0.5rem 1rem; border-radius: 6px; border: none; font-weight: 600; cursor: pointer; display: inline-flex; align-items: center; gap: 0.25rem; margin-right: auto;">
              Xem hóa đơn 📄
            </button>
            <button type="button" class="btn-modal-cancel" @click="closeModal">Đóng</button>
            <button type="button" class="btn-modal-submit" @click="printInvoice">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 0.3rem;">
                <polyline points="6 9 6 2 18 2 18 9"></polyline>
                <path d="M6 18H4a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2h-2"></path>
                <rect x="6" y="14" width="12" height="8"></rect>
              </svg>
              In hóa đơn
            </button>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, onActivated, onBeforeUnmount, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import * as orderService from '../services/orderService';
import { formatPrice, formatDateTime } from '../utils/format';
import * as XLSX from 'xlsx';

const route = useRoute();
const router = useRouter();

// State variables
const orders = ref([]);
const totalPages = ref(0);
const totalElements = ref(0);
const pageIndex = ref(0);
const pageSize = ref(10);
const loading = ref(true);

const activeTab = ref('all');
const statusCounts = ref({
  all: 0,
  pendingPos: 0,
  pendingConfirm: 0,
  confirmed: 0,
  waitingPickup: 0,
  shipping: 0,
  delivered: 0,
  failed: 0,
  completed: 0,
  cancelled: 0,
  refund: 0
});

const statusTabs = [
  { key: 'all', label: 'Tất cả', status: null },
  { key: 'pendingPos', label: 'Hóa đơn chờ', status: 10 },
  { key: 'pendingConfirm', label: 'Chờ xác nhận', status: 0 },
  { key: 'confirmed', label: 'Đã xác nhận', status: 1 },
  { key: 'waitingPickup', label: 'Chờ lấy hàng', status: 6 },
  { key: 'shipping', label: 'Đang giao hàng', status: 2 },
  { key: 'delivered', label: 'Đã giao hàng', status: 3 },
  { key: 'failed', label: 'Giao hàng thất bại', status: 5 },
  { key: 'completed', label: 'Hoàn thành', status: 7 },
  { key: 'cancelled', label: 'Hủy', status: 4 },
  { key: 'refund', label: 'Cần hoàn tiền', status: 8 }
];

const filters = ref({
  keyword: '',
  status: 'all',
  orderType: 'all',
  paymentMethod: 'all',
  startDate: '',
  endDate: ''
});

// Modal state
const showModal = ref(false);
const selectedOrder = ref({});

let searchTimeout = null;
let adminDataBcChannel = null;

onActivated(() => {
  if (orders.value.length === 0) {
    refreshAllData();
  } else {
    refreshAllData(true);
  }
});

onMounted(async () => {
  try {
    adminDataBcChannel = new BroadcastChannel('gofit_admin_sync');
    adminDataBcChannel.onmessage = async (event) => {
      if (event.data && (event.data.type === 'ORDER_CREATED' || event.data.type === 'ORDER_UPDATED' || event.data.type === 'RETURN_CREATED')) {
        console.log('[Orders] Data changed broadcast received. Refreshing...');
        await refreshAllData(true);
      }
    };
  } catch (err) {
    console.error('Lỗi khi thiết lập BroadcastChannel cho Admin Orders:', err);
  }

  if (route.query.keyword) {
    filters.value.keyword = route.query.keyword;
  }
  await refreshAllData();
  
  if (route.query.orderCode) {
    const target = orders.value.find(o => o.orderCode === route.query.orderCode);
    if (target) {
      openDetailModal(target);
    }
  }
});

onBeforeUnmount(() => {
  if (adminDataBcChannel) {
    adminDataBcChannel.close();
  }
});

watch(() => route.query.keyword, (newVal) => {
  filters.value.keyword = newVal || '';
  pageIndex.value = 0;
  refreshAllData().then(() => {
    if (route.query.orderCode) {
      const target = orders.value.find(o => o.orderCode === route.query.orderCode);
      if (target) {
        openDetailModal(target);
      }
    }
  });
});

function getStatusText(status) {
  switch (status) {
    case 0: return 'Chờ xác nhận';
    case 1: return 'Đã xác nhận';
    case 2: return 'Đang giao';
    case 3: return 'Hoàn thành';
    case 4: return 'Đã hủy';
    case 5: return 'Giao thất bại';
    case 6: return 'Chờ lấy hàng';
    case 7: return 'Hoàn thành';
    case 8: return 'Cần hoàn tiền';
    case 10: return 'Hóa đơn chờ';
    default: return 'Hoàn thành';
  }
}

function getStatusClass(status) {
  switch (status) {
    case 0: return 'st-pending';
    case 1: return 'st-confirmed';
    case 2: return 'st-shipping';
    case 3: return 'st-completed';
    case 4: return 'st-cancelled';
    case 5: return 'st-cancelled';
    case 6: return 'st-shipping';
    case 7: return 'st-completed';
    case 8: return 'st-refund';
    case 10: return 'st-pending';
    default: return 'st-completed';
  }
}

async function refreshAllData(isBackground = false) {
  await fetchOrders(isBackground);
}

function buildQueryParams() {
  const params = {
    page: pageIndex.value,
    size: pageSize.value
  };

  if (filters.value.keyword && filters.value.keyword.trim()) {
    params.keyword = filters.value.keyword.trim();
  }
  if (filters.value.status !== undefined && filters.value.status !== null && filters.value.status !== 'all') {
    params.status = parseInt(filters.value.status, 10);
  }
  if (filters.value.orderType && filters.value.orderType !== 'all') {
    params.orderType = filters.value.orderType.toUpperCase();
  }
  if (filters.value.paymentMethod && filters.value.paymentMethod !== 'all') {
    params.paymentMethod = filters.value.paymentMethod;
  }
  if (filters.value.startDate) {
    params.startDate = filters.value.startDate + 'T00:00:00';
  }
  if (filters.value.endDate) {
    params.endDate = filters.value.endDate + 'T23:59:59';
  }

  return params;
}

// Fetch Order List from API
async function fetchOrders(isBackground = false) {
  if (!isBackground && orders.value.length === 0) {
    loading.value = true;
  }
  try {
    const params = buildQueryParams();
    const response = await orderService.getOrders(params);

    const resData = response.data || response.value || response;
    orders.value = resData.content || [];
    totalPages.value = resData.totalPages || 0;
    totalElements.value = resData.totalElements || 0;
  } catch (error) {
    console.error('Lỗi khi nạp danh sách đơn hàng:', error);
  } finally {
    loading.value = false;
  }
}

function handleSearch() {
  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    pageIndex.value = 0;
    refreshAllData();
  }, 400);
}

function handleFilterChange() {
  pageIndex.value = 0;
  refreshAllData();
}

function resetFilters() {
  filters.value.keyword = '';
  filters.value.status = 'all';
  filters.value.orderType = 'all';
  filters.value.paymentMethod = 'all';
  filters.value.startDate = '';
  filters.value.endDate = '';
  pageIndex.value = 0;
  refreshAllData();
}

function handlePageSizeChange() {
  pageIndex.value = 0;
  fetchOrders();
}

function goToPage(pIdx) {
  if (pIdx < 0 || pIdx >= totalPages.value) return;
  pageIndex.value = pIdx;
  fetchOrders();
}

async function exportExcel() {
  try {
    const params = buildQueryParams();
    params.page = 0;
    params.size = 2000;

    const response = await orderService.getOrders(params);
    const resData = response.data || response.value || response;
    const exportList = resData.content || orders.value;

    if (!exportList || exportList.length === 0) {
      alert('Không có dữ liệu đơn hàng nào để xuất Excel!');
      return;
    }

    const excelData = exportList.map((o, idx) => ({
      "STT": idx + 1,
      "Mã Đơn": o.orderCode,
      "Mã Nhân Viên": o.staffCode || 'Không có',
      "Tên Khách Hàng": o.customerName || 'Khách lẻ',
      "SĐT Khách Hàng": o.customerPhone || 'Không có',
      "Phí Ship (VNĐ)": extractShippingFee(o.deliveryAddress, o),
      "Tổng Tiền (VNĐ)": o.totalAmount || 0,
      "Ngày Tạo": formatDateTime(o.createdDate),
      "Loại Đơn": o.orderCode.startsWith('HD-POS-') ? 'Cửa hàng' : 'Trực tuyến',
      "Trạng Thái": getStatusText(o.status),
      "Ghi Chú": o.note || ''
    }));

    const worksheet = XLSX.utils.json_to_sheet(excelData);
    const workbook = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(workbook, worksheet, "Đơn Hàng");
    XLSX.writeFile(workbook, `Danh_Sach_Don_Hang_GOFIT_${new Date().toISOString().slice(0,10)}.xlsx`);
  } catch (error) {
    console.error('Lỗi khi xuất file Excel:', error);
    alert('Không thể xuất file Excel. Vui lòng thử lại sau.');
  }
}

function viewCustomerDetails(keyword) {
  if (!keyword) return;
  router.push('/admin/customers?keyword=' + keyword);
}

function viewVoucherDetails(code) {
  if (!code) return;
  router.push('/admin/vouchers?keyword=' + code);
}

// Detail Modal Handling
async function openDetailModal(order) {
  try {
    const response = await orderService.getOrder(order.id);
    selectedOrder.value = response.value ? response.value : (response.data ? response.data : order);
    showModal.value = true;
  } catch (error) {
    console.error('Lỗi nạp chi tiết đơn hàng:', error);
    alert('Không thể mở thông tin chi tiết đơn hàng.');
  }
}

function closeModal() {
  showModal.value = false;
  selectedOrder.value = {};
}

function viewInvoice(code) {
  if (!code) return;
  closeModal();
  router.push('/admin/invoices?keyword=' + code);
}

// Update Order status
async function updateStatus(newStatus) {
  const statusTexts = {
    1: 'XÁC NHẬN đơn hàng',
    2: 'chuyển đơn sang ĐANG GIAO HÀNG',
    3: 'xác nhận ĐÃ GIAO HÀNG & HOÀN THÀNH',
    4: 'HỦY đơn hàng này'
  };

  const text = statusTexts[newStatus] || 'cập nhật trạng thái';
  if (!confirm(`Bạn có chắc chắn muốn ${text} không?`)) {
    return;
  }

  try {
    await orderService.updateOrderStatus(selectedOrder.value.id, { status: newStatus });
    
    // Broadcast data update
    if (adminDataBcChannel) {
      adminDataBcChannel.postMessage({ type: 'ORDER_UPDATED', id: selectedOrder.value.id });
    }

    alert('Cập nhật trạng thái đơn hàng thành công!');
    await openDetailModal(selectedOrder.value);
    await refreshAllData(true);
  } catch (error) {
    console.error('Lỗi cập nhật trạng thái đơn hàng:', error);
    alert(error.response?.data?.message || 'Không thể cập nhật trạng thái đơn hàng.');
  }
}

async function cancelOrder() {
  if (confirm('Bạn có chắc chắn muốn HỦY đơn hàng này không? Tất cả sản phẩm chi tiết của đơn hàng sẽ được tự động cộng trả lại tồn kho.')) {
    await updateStatus(4);
  }
}

async function failDeliveryOrder() {
  if (confirm('Xác nhận cập nhật trạng thái đơn hàng thành GIAO HÀNG THẤT BẠI / KHÁCH KHÔNG NHẬN?\nTất cả sản phẩm trong đơn sẽ được tự động chuyển hoàn lại tồn kho.')) {
    await updateStatus(5);
  }
}

function isOnlinePaid(order) {
  if (!order) return false;
  const method = (order.paymentMethod || order.phuongThucThanhToan || '').toUpperCase();
  return method.includes('VNPAY') || method.includes('BANK') || method.includes('ONLINE') || method.includes('CHUYỂN KHOẢN') || method.includes('ATM') || method.includes('NCB');
}

function getOrderOriginalTotal(order) {
  if (!order || !order.orderDetails) return 0;
  return order.orderDetails.reduce((sum, item) => sum + (item.giaNiemYet || item.unitPrice) * item.quantity, 0);
}

function getOrderCampaignDiscount(order) {
  if (!order || !order.orderDetails) return 0;
  const original = getOrderOriginalTotal(order);
  const subtotal = getOrderSubtotal(order);
  return Math.max(0, original - subtotal);
}

function getOrderVoucherDiscount(order) {
  if (!order || !order.voucherCode) return 0;
  const subtotal = getOrderSubtotal(order);
  let disc = 0;
  if (order.voucherLoaiVoucher == 1) {
    disc = order.voucherGiaTriGiam;
  } else if (order.voucherLoaiVoucher == 0) {
    disc = subtotal * (order.voucherGiaTriGiam / 100);
  }
  const maxVoucherDisc = Math.max(0, (order.tienGiamGia || 0) - (order.tienGiamGiaThanhVien || 0));
  return Math.min(disc, maxVoucherDisc);
}

function getOrderManualDiscount(order) {
  if (!order) return 0;
  const totalGiam = order.tienGiamGia || 0;
  const memberGiam = order.tienGiamGiaThanhVien || 0;
  const voucherGiam = getOrderVoucherDiscount(order);
  return Math.max(0, totalGiam - memberGiam - voucherGiam);
}

function getOrderSubtotal(order) {
  if (!order) return 0;
  if (order.orderDetails && order.orderDetails.length > 0) {
    return order.orderDetails.reduce((sum, item) => sum + (item.subTotal || (item.unitPrice * item.quantity)), 0);
  }
  return (order.totalAmount || 0) + (order.tienGiamGia || 0);
}

function getMemberRankPercent(rank) {
  if (!rank) return '';
  const r = rank.toUpperCase();
  if (r === 'SILVER') return 'Giảm 2%';
  if (r === 'GOLD') return 'Giảm 5%';
  if (r === 'DIAMOND') return 'Giảm 10%';
  return '';
}

function extractShippingFee(address, order) {
  if (order && order.phiShip !== undefined && order.phiShip !== null && Number(order.phiShip) > 0) {
    return Number(order.phiShip);
  }
  if (!address) return 0;
  const match = address.match(/(?:\[Phí ship:\s*([\d,.]+)\s*đ\]|Phí:\s*([\d,.]+)\s*đ|Phí ship:\s*([\d,.]+)\s*đ)/i);
  if (match) {
    const rawVal = (match[1] || match[2] || match[3] || '').replace(/[.,]/g, '');
    return parseInt(rawVal, 10) || 0;
  }
  return 0;
}

function printInvoice() {
  const printContent = document.getElementById('print-area').innerHTML;
  const printWindow = window.open('', '_blank', 'width=800,height=600');
  printWindow.document.write(`
    <html>
      <head>
        <title>In Hóa Đơn - ShoesShop</title>
        <style>
          body {
            font-family: 'Courier New', Courier, monospace;
            padding: 20px;
            color: #000;
            background-color: #fff;
            font-size: 14px;
          }
          .receipt-container {
            max-width: 400px;
            margin: 0 auto;
          }
          .receipt-header {
            text-align: center;
            margin-bottom: 20px;
          }
          .receipt-shop-name {
            font-size: 20px;
            font-weight: 800;
            margin: 0;
          }
          .receipt-shop-addr, .receipt-shop-phone {
            font-size: 12px;
            margin: 4px 0;
            color: #333;
          }
          .receipt-title {
            font-size: 16px;
            font-weight: 700;
            margin: 15px 0 5px;
            letter-spacing: 1px;
          }
          .receipt-meta {
            font-size: 12px;
            margin: 2px 0;
            color: #444;
          }
          .receipt-divider {
            border-top: 1px dashed #000;
            margin: 15px 0;
          }
          .receipt-info-section {
            font-size: 12px;
            margin-bottom: 15px;
          }
          .receipt-info-row {
            display: flex;
            justify-content: space-between;
            margin: 4px 0;
          }
          .receipt-lbl {
            font-weight: bold;
          }
          .receipt-items-table {
            width: 100%;
            border-collapse: collapse;
            font-size: 12px;
            margin: 15px 0;
          }
          .receipt-items-table th {
            border-bottom: 1px solid #000;
            padding: 5px 0;
            text-align: left;
          }
          .receipt-items-table td {
            padding: 6px 0;
          }
          .receipt-item-name {
            font-weight: bold;
          }
          .receipt-item-meta {
            font-size: 10px;
            color: #555;
          }
          .text-center { text-align: center; }
          .text-right { text-align: right; }
          .font-bold { font-weight: bold; }
          .text-xs { font-size: 10px; }
          .text-lg { font-size: 16px; }
          .receipt-summary-block {
            font-size: 13px;
            margin: 15px 0;
          }
          .receipt-sum-row {
            display: flex;
            justify-content: space-between;
            margin: 4px 0;
          }
          .receipt-sum-row.text-red {
            color: #d32f2f;
            font-weight: bold;
          }
          .receipt-sum-row.text-blue {
            color: #1e3a8a;
            font-weight: bold;
          }
          .receipt-sum-row.highlight {
            border-top: 1px solid #000;
            padding-top: 8px;
            font-size: 15px;
          }
          .receipt-footer {
            text-align: center;
            font-size: 12px;
            margin-top: 30px;
            color: #333;
          }
        </style>
      </head>
      <body onload="window.print(); window.close();">
        <div class="receipt-container">
          ${printContent}
        </div>
      </body>
    </html>
  `);
  printWindow.document.close();
}
</script>

<style scoped>
.admin-orders-page {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  padding-bottom: 2rem;
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
  color: #1e293b;
}

/* Card Panel Base Styling */
.card-panel {
  background: #ffffff;
  border-radius: 14px;
  box-shadow: 0 4px 20px -2px rgba(0, 0, 0, 0.04), 0 2px 6px -1px rgba(0, 0, 0, 0.02);
  border: 1px solid #f1f5f9;
  padding: 1.25rem 1.5rem;
}

.card-header, .panel-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.25rem;
}

.card-title-group {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.filter-icon-svg, .panel-icon-svg {
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.card-title {
  font-size: 1.1rem;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

/* Filter Grid & Inputs */
.filter-grid {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 1rem;
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  min-width: 170px;
}

.filter-item.flex-1 {
  flex: 1;
  min-width: 250px;
}

.filter-label {
  font-size: 0.85rem;
  font-weight: 500;
  color: #64748b;
}

.form-control {
  width: 100%;
  padding: 0.6rem 0.85rem;
  font-size: 0.875rem;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background-color: #ffffff;
  color: #0f172a;
  transition: all 0.2s ease;
  outline: none;
}

.form-control:focus {
  border-color: #f43f5e;
  box-shadow: 0 0 0 3px rgba(244, 63, 94, 0.12);
}

.search-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  width: 100%;
}

.search-input-wrapper .search-icon-svg {
  position: absolute;
  left: 0.85rem;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  align-items: center;
  justify-content: center;
  pointer-events: none;
  z-index: 2;
}

.search-input-wrapper input.form-control,
.search-input-wrapper .input-with-icon {
  padding-left: 2.6rem !important;
}

.date-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  width: 100%;
}

.date-input-wrapper input[type="date"],
.date-input-wrapper .form-control {
  padding-right: 2.4rem !important;
}

.date-input-wrapper .date-icon-svg {
  position: absolute;
  right: 0.85rem;
  top: 50%;
  transform: translateY(-50%);
  pointer-events: none;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2;
}

.select-wrapper {
  position: relative;
}

.filter-actions-group {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-left: auto;
}

.btn-filter-action {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  padding: 0.58rem 1.1rem;
  font-size: 0.875rem;
  font-weight: 500;
  border-radius: 8px;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s ease;
  background: transparent;
}

.btn-outline-danger {
  border: 1px solid #fecdd3;
  color: #e11d48;
}

.btn-outline-danger:hover {
  background-color: #fff1f2;
}

.btn-outline-rose {
  border: 1px solid #fecdd3;
  color: #e11d48;
}

.btn-outline-rose:hover {
  background-color: #fff1f2;
}

/* Status Tabs Navigation Bar */
.status-tabs-container {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  overflow-x: auto;
  padding-bottom: 0.75rem;
  margin-bottom: 1.25rem;
  border-bottom: 1px solid #f1f5f9;
  scrollbar-width: thin;
}

.status-tab-btn {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  padding: 0.45rem 0.9rem;
  border-radius: 20px;
  background-color: #f8fafc;
  border: 1px solid #f1f5f9;
  color: #64748b;
  font-size: 0.85rem;
  font-weight: 500;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s ease;
}

.status-tab-btn:hover {
  background-color: #f1f5f9;
  color: #1e293b;
}

.status-tab-btn.active {
  background-color: #fef2f2;
  border-color: #fca5a5;
  color: #ef4444;
  font-weight: 600;
}

.tab-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  font-size: 0.75rem;
  border-radius: 10px;
  background-color: rgba(0, 0, 0, 0.05);
  color: inherit;
}

.status-tab-btn.active .tab-badge {
  background-color: rgba(239, 68, 68, 0.12);
}

/* Invoices Table */
.table-wrapper {
  overflow-x: auto;
}

.orders-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}

.orders-table th {
  padding: 0.85rem 0.9rem;
  font-size: 0.825rem;
  font-weight: 600;
  color: #64748b;
  border-bottom: 2px solid #f1f5f9;
  white-space: nowrap;
}

.orders-table td {
  padding: 0.9rem;
  font-size: 0.875rem;
  color: #334155;
  border-bottom: 1px solid #f8fafc;
  vertical-align: middle;
}

.order-row:hover td {
  background-color: #f8fafc;
}

.col-stt-val {
  font-weight: 500;
  color: #94a3b8;
}

.code-link {
  font-weight: 600;
  color: #1e293b;
  cursor: pointer;
  transition: color 0.2s ease;
}

.code-link:hover {
  color: #ef4444;
  text-decoration: underline;
}

.staff-code-badge {
  display: inline-block;
  padding: 0.2rem 0.5rem;
  font-size: 0.8rem;
  font-weight: 500;
  border-radius: 6px;
  background-color: #f1f5f9;
  color: #475569;
}

.cust-name {
  font-weight: 500;
  color: #0f172a;
}

.cust-username {
  font-size: 0.75rem;
  color: #64748b;
}

.price-val {
  color: #0f172a;
}

/* Order Type Badges */
.type-badge {
  display: inline-block;
  padding: 0.25rem 0.6rem;
  font-size: 0.8rem;
  font-weight: 500;
  border-radius: 6px;
}

.type-badge.pos {
  background-color: #f1f5f9;
  color: #475569;
}

.type-badge.web {
  background-color: #eff6ff;
  color: #2563eb;
}

/* Status Pills */
.status-pill {
  display: inline-block;
  padding: 0.3rem 0.75rem;
  font-size: 0.8rem;
  font-weight: 600;
  border-radius: 20px;
  white-space: nowrap;
}

.st-completed {
  background-color: #dcfce7;
  color: #15803d;
}

.st-pending {
  background-color: #fef9c3;
  color: #a16207;
}

.st-confirmed {
  background-color: #e0f2fe;
  color: #0369a1;
}

.st-shipping {
  background-color: #dbeafe;
  color: #1d4ed8;
}

.st-cancelled {
  background-color: #fee2e2;
  color: #b91c1c;
}

.st-refund {
  background-color: #f1f5f9;
  color: #475569;
}

/* Action Buttons */
.btn-action-view {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 1px solid #e2e8f0;
  background: #ffffff;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.btn-action-view:hover {
  background-color: #f1f5f9;
  border-color: #cbd5e1;
}

/* Pagination Footer */
.table-pagination-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 1.25rem;
  margin-top: 0.5rem;
  border-top: 1px solid #f1f5f9;
}

.pagination-left {
  display: flex;
  align-items: center;
  gap: 1.25rem;
  font-size: 0.875rem;
}

.page-size-selector {
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.select-pagesize {
  padding: 0.3rem 0.5rem;
  border-radius: 6px;
  border: 1px solid #cbd5e1;
  background-color: #ffffff;
  font-size: 0.85rem;
  outline: none;
}

.pagination-right {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.pg-btn {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  background-color: #ffffff;
  color: #334155;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
}

.pg-btn:hover:not(:disabled) {
  background-color: #f8fafc;
  border-color: #cbd5e1;
}

.pg-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.pg-number {
  font-size: 0.875rem;
  font-weight: 500;
  color: #475569;
  padding: 0 0.4rem;
}

.refresh-btn {
  margin-left: 0.25rem;
}

/* Floating FAB Container */
.floating-fab-container {
  position: fixed;
  bottom: 2rem;
  right: 2rem;
  z-index: 99;
}

.fab-btn {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background-color: #ef4444;
  color: #ffffff;
  border: none;
  box-shadow: 0 4px 14px rgba(239, 68, 68, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: transform 0.2s ease, background-color 0.2s ease;
}

.fab-btn:hover {
  transform: scale(1.08);
  background-color: #dc2626;
}

/* Empty State & Spinner */
.empty-state {
  text-align: center;
  padding: 3rem 1rem;
}

.empty-icon-svg {
  display: block;
  margin-bottom: 0.5rem;
}

.loading-state {
  text-align: center;
  padding: 3rem 1rem;
  color: #64748b;
}

.spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #ef4444;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 0.75rem auto;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* Modal Workflow Styles */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(15, 23, 42, 0.5);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
  padding: 1rem;
}

.modal-card {
  background: #ffffff;
  border-radius: 16px;
  width: 100%;
  max-width: 520px;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.modal-card.modal-large {
  max-width: 900px;
}

.modal-header {
  padding: 1.25rem 1.5rem;
  border-bottom: 1px solid #f1f5f9;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  font-size: 1.1rem;
  font-weight: 700;
  margin: 0;
  color: #0f172a;
}

.close-modal-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  color: #94a3b8;
  cursor: pointer;
}

.modal-body {
  padding: 1.5rem;
  overflow-y: auto;
}

.order-details-grid {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 1.5rem;
}

.details-section-title {
  font-size: 0.95rem;
  font-weight: 700;
  color: #0f172a;
  margin: 0 0 0.75rem 0;

}

.details-section-title.items-margin {
  margin-top: 1.25rem;
}

.info-block {
  background-color: #f8fafc;
  border-radius: 10px;
  padding: 1rem;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.info-row {
  font-size: 0.85rem;
  color: #334155;
}

.info-lbl {
  font-weight: 600;
  color: #64748b;
  margin-right: 0.3rem;
}

.items-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.85rem;
}

.items-table th {
  padding: 0.6rem;
  border-bottom: 2px solid #e2e8f0;
  color: #64748b;
  font-weight: 600;
}

.items-table td {
  padding: 0.65rem 0.6rem;
  border-bottom: 1px solid #f1f5f9;
}

.items-table tfoot td {
  padding: 0.5rem 0.6rem;
}

.item-name-variant {
  display: flex;
  flex-direction: column;
}

/* Timeline & Actions */
.status-timeline {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  padding-left: 0.5rem;
  position: relative;
  margin-bottom: 1.5rem;
}

.timeline-step {
  display: flex;
  gap: 0.75rem;
  position: relative;
  opacity: 0.5;
}

.timeline-step.active {
  opacity: 1;
}

.step-icon {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background-color: #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.9rem;
  flex-shrink: 0;
}

.timeline-step.active .step-icon {
  background-color: #dcfce7;
  color: #16a34a;
}

.timeline-step.current .step-icon {
  background-color: #ef4444;
  color: #ffffff;
}

.timeline-step.cancelled.active .step-icon {
  background-color: #fee2e2;
  color: #dc2626;
}

.step-title {
  font-weight: 600;
  font-size: 0.875rem;
  color: #0f172a;
}

.step-desc {
  font-size: 0.75rem;
  color: #64748b;
  margin-top: 0.15rem;
}

.action-buttons-stack {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  margin-top: 0.5rem;
}

.btn-status-action {
  width: 100%;
  padding: 0.65rem;
  border-radius: 8px;
  font-size: 0.875rem;
  font-weight: 600;
  cursor: pointer;
  border: none;
  transition: all 0.2s ease;
}

.btn-confirm {
  background-color: #2563eb;
  color: #ffffff;
}

.btn-confirm:hover {
  background-color: #1d4ed8;
}

.btn-shipping {
  background-color: #0284c7;
  color: #ffffff;
}

.btn-shipping:hover {
  background-color: #0369a1;
}

.btn-completed {
  background-color: #16a34a;
  color: #ffffff;
}

.btn-completed:hover {
  background-color: #15803d;
}

.btn-cancel-order {
  background-color: #f1f5f9;
  color: #e11d48;
  border: 1px solid #fecdd3;
}

.btn-cancel-order:hover {
  background-color: #fff1f2;
}

.modal-footer {
  padding: 1rem 1.5rem;
  border-top: 1px solid #f1f5f9;
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
}

.btn-modal-cancel {
  padding: 0.5rem 1rem;
  border-radius: 8px;
  border: 1px solid #cbd5e1;
  background: #ffffff;
  cursor: pointer;
}

.btn-modal-submit {
  display: inline-flex;
  align-items: center;
  padding: 0.5rem 1.25rem;
  border-radius: 8px;
  border: none;
  background: #ef4444;
  color: #ffffff;
  font-weight: 600;
  cursor: pointer;
}
</style>
