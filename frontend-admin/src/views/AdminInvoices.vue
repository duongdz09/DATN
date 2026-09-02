<template>
  <AdminLayout>
    <div class="admin-invoices-page">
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
                placeholder="Mã hóa đơn, tên khách, SĐT, NV..." 
                class="form-control input-with-icon"
              />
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
                <option value="Chuyển khoản">Chuyển khoản</option>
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

      <!-- Main Invoices Panel ("Danh sách hóa đơn") -->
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
            <h2 class="card-title">Danh sách hóa đơn</h2>
          </div>
        </div>

        <!-- Table Data Section -->
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang nạp dữ liệu hóa đơn...</p>
        </div>

        <div v-else class="table-wrapper">
          <table class="invoices-table">
            <thead>
              <tr>
                <th class="col-stt">STT</th>
                <th class="col-code">Mã hóa đơn</th>
                <th class="col-staff">Mã nhân viên</th>
                <th class="col-customer">Khách hàng</th>
                <th class="col-phone">SĐT khách hàng</th>
                <th class="col-amount text-right">Tổng tiền</th>
                <th class="col-date">Ngày tạo</th>
                <th class="col-type">Loại đơn</th>
                <th class="col-status">Trạng thái</th>
                <th class="col-actions text-center">Hành động</th>
              </tr>
            </thead>

            <tbody>
              <tr v-for="(inv, index) in invoices" :key="inv.id" class="invoice-row">
                <td class="col-stt-val">{{ pageIndex * pageSize + index + 1 }}</td>
                <td class="col-code-val">
                  <span class="code-link" @click="openInvoiceModal(inv)" title="Xem chi tiết">
                    {{ inv.orderCode }}
                  </span>
                </td>
                <td class="col-staff-val">
                  <span class="staff-code-badge">{{ inv.staffCode || 'Không có' }}</span>
                </td>
                <td>
                  <div class="customer-info-cell">
                    <div class="cust-name">{{ inv.customerName || 'Khách lẻ' }}</div>
                  </div>
                </td>
                <td class="text-muted">{{ inv.customerPhone || 'Không có' }}</td>
                <td class="text-right font-semibold price-val">{{ formatPrice(inv.totalAmount) }}</td>
                <td class="text-muted text-sm">{{ formatDateTime(inv.createdDate) }}</td>
                <td>
                  <span :class="['type-badge', inv.orderCode.startsWith('HD-POS-') ? 'pos' : 'web']">
                    {{ inv.orderCode.startsWith('HD-POS-') ? 'Cửa hàng' : 'Trực tuyến' }}
                  </span>
                </td>
                <td>
                  <span :class="['status-pill', getStatusClass(inv.status)]">
                    {{ getStatusText(inv.status) }}
                  </span>
                </td>
                <td class="col-actions-cell text-center">
                  <button @click="openInvoiceModal(inv)" class="btn-action-view" title="Xem chi tiết hóa đơn">
                    <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="#475569" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                      <circle cx="12" cy="12" r="3"></circle>
                    </svg>
                  </button>
                </td>
              </tr>

              <tr v-if="invoices.length === 0">
                <td colspan="10" class="empty-row">
                  <div class="empty-state">
                    <span class="empty-icon-svg">
                      <svg viewBox="0 0 24 24" width="40" height="40" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M22 12h-6l-2 3h-4l-2-3H2v10a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V12z"></path>
                        <path d="M5.45 5.11L2 12v0h20v0l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z"></path>
                      </svg>
                    </span>
                    <p>Không tìm thấy hóa đơn nào phù hợp với bộ lọc.</p>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <!-- Pagination & Controls Footer -->
          <div class="table-pagination-footer">
            <div class="pagination-left">
              <span class="total-info">Tổng số: <strong>{{ totalElements }}</strong> hóa đơn</span>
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

              <button @click="fetchInvoices" class="pg-btn refresh-btn" title="Tải lại dữ liệu">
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
        <button class="fab-btn" @click="fetchInvoices" title="Làm mới danh sách hóa đơn">
          <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="#ffffff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z"></path>
            <line x1="3" y1="6" x2="21" y2="6"></line>
            <path d="M16 10a4 4 0 0 1-8 0"></path>
          </svg>
        </button>
      </div>

      <!-- Invoice Details & Print Modal -->
      <div class="modal-overlay no-print-overlay" v-if="showModal" @click.self="closeModal">
        <div class="modal-card receipt-modal-card no-print-card" :class="{ 'a5-modal-width': receiptFormat === 'a5' }">
          <div class="modal-header">
            <h3 style="font-size: 1.05rem; font-weight: 700; color: #1e293b; margin: 0;">📄 Chi tiết Hóa Đơn #{{ selectedInvoice.orderCode }}</h3>
            <div class="receipt-format-toggle print-hide">
              <button 
                type="button" 
                class="format-toggle-btn" 
                :class="{ active: receiptFormat === 'k80' }" 
                @click="receiptFormat = 'k80'"
              >
                ⚡ K80 (Nhiệt)
              </button>
              <button 
                type="button" 
                class="format-toggle-btn" 
                :class="{ active: receiptFormat === 'a5' }" 
                @click="receiptFormat = 'a5'"
              >
                📄 A5 (Kế toán)
              </button>
            </div>
            <button class="close-modal-btn" @click="closeModal">&times;</button>
          </div>
          
          <div class="modal-body receipt-scroll-area" id="print-area">
            <div id="printable-receipt" :class="receiptFormat === 'k80' ? 'thermal-receipt-layout' : 'a5-invoice-layout'">
              <!-- Template K80 -->
              <template v-if="receiptFormat === 'k80'">
                <div class="receipt-header">
                  <h2 class="store-name">SHOESHOP DATN</h2>
                  <p class="store-info">123 Đường Trịnh Văn Bô, Nam Từ Liêm, Hà Nội</p>
                  <p class="store-info">SĐT: 0987.654.321 - Website: shoeshop.vn</p>
                  <div class="dashed-line"></div>
                  <h3 class="receipt-title">HÓA ĐƠN THANH TOÁN</h3>
                  <p class="receipt-code">Mã HĐ: #{{ selectedInvoice.orderCode }}</p>
                  <p class="receipt-date">Ngày: {{ formatDateTime(selectedInvoice.createdDate) }}</p>
                </div>

                <div class="dashed-line"></div>

                <div class="receipt-meta">
                  <div><strong>Thu ngân:</strong> {{ selectedInvoice.staffName || 'Nhân viên quầy' }} <span v-if="selectedInvoice.staffCode">({{ selectedInvoice.staffCode }})</span></div>
                  <div><strong>Khách hàng:</strong> {{ selectedInvoice.customerName || 'Khách lẻ' }}</div>
                  <div v-if="selectedInvoice.customerPhone"><strong>SĐT khách:</strong> {{ selectedInvoice.customerPhone }}</div>
                  <div><strong>Hình thức:</strong> {{ isOrderDelivery(selectedInvoice) ? '🚚 Giao hàng tận nơi' : '🏬 Mua tại quầy' }}</div>
                  <div v-if="isOrderDelivery(selectedInvoice)"><strong>Địa chỉ giao:</strong> {{ selectedInvoice.deliveryAddress }}</div>
                  <div v-if="isOrderSplitPayment(selectedInvoice)">
                    <div><strong>P.thức T.toán:</strong> Kết hợp (TM + QR)</div>
                    <div style="font-size: 0.78rem; color: #1e293b; padding-left: 6px;">
                      • Tiền mặt: {{ formatPrice(getOrderSplitCash(selectedInvoice)) }}
                    </div>
                    <div style="font-size: 0.78rem; color: #1e293b; padding-left: 6px;">
                      • Chuyển khoản VietQR: {{ formatPrice(getOrderSplitTransfer(selectedInvoice)) }}
                    </div>
                  </div>
                  <div v-else><strong>P.thức T.toán:</strong> {{ selectedInvoice.paymentMethod }}</div>
                  <div><strong>Trạng thái:</strong> <span class="font-bold">{{ getStatusText(selectedInvoice.status) }}</span></div>
                </div>

                <div class="dashed-line"></div>

                <!-- Items Table -->
                <table class="receipt-table">
                  <thead>
                    <tr>
                      <th align="left">Sản phẩm</th>
                      <th align="center">SL</th>
                      <th align="right">Đ.Giá</th>
                      <th align="right">T.Tiền</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="item in selectedInvoice.orderDetails" :key="item.id">
                      <td>
                        <div>{{ item.productName }}</div>
                        <div class="item-attrs-receipt">Size: {{ item.size }} | Màu: {{ item.color }}</div>
                        <div v-if="getItemOriginalPrice(item) > item.unitPrice" class="item-promo-receipt-detail">
                          (Khuyến mãi: -{{ formatPrice((getItemOriginalPrice(item) - item.unitPrice) * item.quantity) }})
                        </div>
                      </td>
                      <td align="center">{{ item.quantity }}</td>
                      <td align="right">
                        <div v-if="getItemOriginalPrice(item) > item.unitPrice" class="original-price-strike-receipt line-through text-xs text-muted">
                          {{ formatPrice(getItemOriginalPrice(item)) }}
                        </div>
                        <div>{{ formatPrice(item.unitPrice) }}</div>
                      </td>
                      <td align="right">{{ formatPrice(item.subTotal || (item.unitPrice * item.quantity)) }}</td>
                    </tr>
                  </tbody>
                </table>

                <div class="dashed-line"></div>

                <!-- Calculations Summary -->
                <div class="receipt-summary-calc">
                  <div class="calc-row-receipt">
                    <span>1. Giá niêm yết:</span>
                    <span>{{ formatPrice(getInvoiceOriginalTotal(selectedInvoice)) }}</span>
                  </div>
                  <div class="calc-row-receipt" v-if="getInvoiceCampaignDiscount(selectedInvoice) > 0">
                    <span>2. Giảm KM sản phẩm:</span>
                    <span>-{{ formatPrice(getInvoiceCampaignDiscount(selectedInvoice)) }}</span>
                  </div>
                  <div class="calc-row-receipt font-bold-receipt">
                    <span>3. Tạm tính (Giá bán):</span>
                    <span>{{ formatPrice(getInvoiceSubtotal(selectedInvoice)) }}</span>
                  </div>
                  <div class="calc-row-receipt" v-if="getInvoiceMemberDiscount(selectedInvoice) > 0">
                    <span>
                      4. Giảm thành viên
                      <strong class="member-badge-pill" v-if="selectedInvoice.hangThanhVien">{{ selectedInvoice.hangThanhVien }}</strong>:
                    </span>
                    <span>-{{ formatPrice(getInvoiceMemberDiscount(selectedInvoice)) }}</span>
                  </div>
                  <div class="calc-row-receipt" v-if="getInvoiceVoucherDiscount(selectedInvoice) > 0">
                    <span>
                      5. Giảm Voucher
                      <span class="voucher-code-badge" v-if="selectedInvoice.voucherCode">{{ selectedInvoice.voucherCode }}</span>:
                    </span>
                    <span>-{{ formatPrice(getInvoiceVoucherDiscount(selectedInvoice)) }}</span>
                  </div>
                  <div class="calc-row-receipt" v-if="getInvoiceManualDiscount(selectedInvoice) > 0">
                    <span>6. Giảm giá thủ công:</span>
                    <span>-{{ formatPrice(getInvoiceManualDiscount(selectedInvoice)) }}</span>
                  </div>
                  <div class="calc-row-receipt text-blue font-bold-receipt" v-if="getOrderShippingFee(selectedInvoice) > 0">
                    <span>7. Phí vận chuyển:</span>
                    <span>+{{ formatPrice(getOrderShippingFee(selectedInvoice)) }}</span>
                  </div>
                  <div class="calc-row-receipt font-bold-receipt text-lg-receipt">
                    <span>Khách phải trả (Thực tế):</span>
                    <span style="color: #ef4444;">{{ formatPrice((selectedInvoice.totalAmount || 0) + getOrderShippingFee(selectedInvoice)) }}</span>
                  </div>
                  
                  <div class="calc-row-receipt" style="font-size: 0.72rem; font-style: italic; color: #475569; margin-top: 0.2rem;">
                    <span>Bằng chữ: {{ amountInWords((selectedInvoice.totalAmount || 0) + getOrderShippingFee(selectedInvoice)) }}</span>
                  </div>

                  <template v-if="selectedInvoice.paymentMethod === 'Tiền mặt' || isOrderSplitPayment(selectedInvoice)">
                    <div class="calc-row-receipt" v-if="getInvoiceCashGiven(selectedInvoice) > 0">
                      <span>Tiền mặt khách đưa:</span>
                      <span>{{ formatPrice(getInvoiceCashGiven(selectedInvoice)) }}</span>
                    </div>
                    <div class="calc-row-receipt" v-if="getInvoiceChangeAmount(selectedInvoice) > 0">
                      <span>Tiền thừa trả khách:</span>
                      <span>{{ formatPrice(getInvoiceChangeAmount(selectedInvoice)) }}</span>
                    </div>
                  </template>
                </div>

                <div class="dashed-line"></div>

                <div class="receipt-footer">
                  <p class="thank-you">Cảm ơn Quý khách và hẹn gặp lại!</p>
                  <p class="powered-by">Powered by ShoesShop POS</p>
                  <div class="mock-barcode">||||||||||||||||||||||||||||||||||||||||||||</div>
                </div>
              </template>

              <!-- Template A5 -->
              <template v-else>
                <div class="a5-header">
                  <div class="a5-store-logo-info">
                    <h2 class="a5-store-name">SHOESHOP DATN</h2>
                    <p class="a5-store-info">Địa chỉ: 123 Đường Trịnh Văn Bô, Nam Từ Liêm, Hà Nội</p>
                    <p class="a5-store-info">SĐT: 0987.654.321 - Website: shoeshop.vn</p>
                  </div>
                  <div class="a5-invoice-meta">
                    <h3 class="a5-invoice-title">HÓA ĐƠN BÁN HÀNG</h3>
                    <p class="a5-invoice-code">Mã hóa đơn: <strong>{{ selectedInvoice.orderCode }}</strong></p>
                    <p class="a5-invoice-date">Ngày lập: {{ formatDateTime(selectedInvoice.createdDate) }}</p>
                  </div>
                </div>

                <div class="a5-divider"></div>

                <div class="a5-customer-section">
                  <div class="a5-cust-row">
                    <span><strong>Khách hàng:</strong> {{ selectedInvoice.customerName || 'Khách lẻ' }}</span>
                    <span><strong>Số điện thoại:</strong> {{ selectedInvoice.customerPhone || 'N/A' }}</span>
                  </div>
                  <div class="a5-cust-row">
                    <span><strong>Hình thức nhận:</strong> {{ isOrderDelivery(selectedInvoice) ? '🚚 Giao hàng tận nơi' : '🏬 Mua tại quầy' }}</span>
                    <span><strong>Phương thức thanh toán:</strong> {{ isOrderSplitPayment(selectedInvoice) ? 'Kết hợp (Tiền mặt: ' + formatPrice(getOrderSplitCash(selectedInvoice)) + ' + CK: ' + formatPrice(getOrderSplitTransfer(selectedInvoice)) + ')' : selectedInvoice.paymentMethod }}</span>
                  </div>
                  <div class="a5-cust-row" v-if="isOrderDelivery(selectedInvoice)">
                    <span style="width: 100%;"><strong>Địa chỉ nhận hàng:</strong> {{ selectedInvoice.deliveryAddress }}</span>
                  </div>
                  <div class="a5-cust-row">
                    <span><strong>Thu ngân / Nhân viên:</strong> {{ selectedInvoice.staffName || 'Hệ thống' }} <span v-if="selectedInvoice.staffCode">({{ selectedInvoice.staffCode }})</span></span>
                    <span><strong>Trạng thái đơn:</strong> {{ getStatusText(selectedInvoice.status) }}</span>
                  </div>
                </div>

                <table class="a5-table">
                  <thead>
                    <tr>
                      <th width="8%" align="center">STT</th>
                      <th width="42%" align="left">Tên sản phẩm</th>
                      <th width="12%" align="center">Size</th>
                      <th width="12%" align="center">Màu sắc</th>
                      <th width="8%" align="center">SL</th>
                      <th width="18%" align="right">Đơn giá</th>
                      <th width="18%" align="right">Thành tiền</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="(item, index) in selectedInvoice.orderDetails" :key="item.id">
                      <td align="center">{{ index + 1 }}</td>
                      <td>
                        <div>{{ item.productName }}</div>
                        <div v-if="getItemOriginalPrice(item) > item.unitPrice" class="item-promo-receipt-detail text-success italic text-xs">
                          🏷️ Khuyến mãi: -{{ formatPrice((getItemOriginalPrice(item) - item.unitPrice) * item.quantity) }}
                        </div>
                      </td>
                      <td align="center">{{ item.size }}</td>
                      <td align="center">{{ item.color }}</td>
                      <td align="center">{{ item.quantity }}</td>
                      <td align="right">
                        <div v-if="getItemOriginalPrice(item) > item.unitPrice" class="original-price-strike-receipt line-through text-xs text-muted">
                          {{ formatPrice(getItemOriginalPrice(item)) }}
                        </div>
                        <div>{{ formatPrice(item.unitPrice) }}</div>
                      </td>
                      <td align="right">{{ formatPrice(item.subTotal || (item.unitPrice * item.quantity)) }}</td>
                    </tr>
                  </tbody>
                </table>

                <div class="a5-summary-container">
                  <div class="a5-amount-words">
                    <p><em>Bằng chữ: {{ amountInWords((selectedInvoice.totalAmount || 0) + getOrderShippingFee(selectedInvoice)) }}</em></p>
                  </div>
                  
                  <div class="a5-summary-calc">
                    <div class="a5-calc-row">
                      <span>1. Giá niêm yết:</span>
                      <span>{{ formatPrice(getInvoiceOriginalTotal(selectedInvoice)) }}</span>
                    </div>
                    <div class="a5-calc-row text-success" v-if="getInvoiceCampaignDiscount(selectedInvoice) > 0">
                      <span>2. Giảm KM sản phẩm:</span>
                      <span>-{{ formatPrice(getInvoiceCampaignDiscount(selectedInvoice)) }}</span>
                    </div>
                    <div class="a5-calc-row font-bold">
                      <span>3. Tạm tính (Giá bán):</span>
                      <span>{{ formatPrice(getInvoiceSubtotal(selectedInvoice)) }}</span>
                    </div>
                    <div class="a5-calc-row text-success" v-if="getInvoiceMemberDiscount(selectedInvoice) > 0">
                      <span>4. Giảm thành viên ({{ selectedInvoice.hangThanhVien }}):</span>
                      <span>-{{ formatPrice(getInvoiceMemberDiscount(selectedInvoice)) }}</span>
                    </div>
                    <div class="a5-calc-row text-success" v-if="getInvoiceVoucherDiscount(selectedInvoice) > 0">
                      <span>5. Giảm Voucher ({{ selectedInvoice.voucherCode }}):</span>
                      <span>-{{ formatPrice(getInvoiceVoucherDiscount(selectedInvoice)) }}</span>
                    </div>
                    <div class="a5-calc-row text-success" v-if="getInvoiceManualDiscount(selectedInvoice) > 0">
                      <span>6. Giảm giá thủ công:</span>
                      <span>-{{ formatPrice(getInvoiceManualDiscount(selectedInvoice)) }}</span>
                    </div>
                    <div class="a5-calc-row text-blue font-bold" v-if="getOrderShippingFee(selectedInvoice) > 0">
                      <span>7. Phí vận chuyển:</span>
                      <span>+{{ formatPrice(getOrderShippingFee(selectedInvoice)) }}</span>
                    </div>
                    <div class="a5-calc-row a5-total-row">
                      <span>Khách phải trả (Thực tế):</span>
                      <span style="color: #ef4444;">{{ formatPrice((selectedInvoice.totalAmount || 0) + getOrderShippingFee(selectedInvoice)) }}</span>
                    </div>
                    <template v-if="selectedInvoice.paymentMethod === 'Tiền mặt' || isOrderSplitPayment(selectedInvoice)">
                      <div class="a5-calc-row" v-if="getInvoiceCashGiven(selectedInvoice) > 0">
                        <span>Tiền khách đưa (TM):</span>
                        <span>{{ formatPrice(getInvoiceCashGiven(selectedInvoice)) }}</span>
                      </div>
                      <div class="a5-calc-row" v-if="getInvoiceChangeAmount(selectedInvoice) > 0">
                        <span>Tiền thừa trả khách:</span>
                        <span>{{ formatPrice(getInvoiceChangeAmount(selectedInvoice)) }}</span>
                      </div>
                    </template>
                  </div>
                </div>

                <div class="a5-signatures">
                  <div class="sig-col">
                    <p class="sig-title"><strong>Người mua hàng</strong></p>
                    <p class="sig-sub">(Ký, ghi rõ họ tên)</p>
                  </div>
                  <div class="sig-col">
                    <p class="sig-title"><strong>Người lập hóa đơn</strong></p>
                    <p class="sig-sub">(Ký, ghi rõ họ tên)</p>
                    <div class="sig-space"></div>
                    <p class="sig-name">{{ selectedInvoice.staffName || 'Nhân viên quầy' }}</p>
                  </div>
                  <div class="sig-col">
                    <p class="sig-title"><strong>Đại diện cửa hàng</strong></p>
                    <p class="sig-sub">(Ký, đóng dấu)</p>
                  </div>
                </div>
              </template>
            </div>
          </div>
          
          <div class="modal-footer print-hide">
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
import { ref, onMounted, onBeforeUnmount, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import * as orderService from '../services/orderService';
import { formatPrice, formatDateTime } from '../utils/format';
import * as XLSX from 'xlsx';

const route = useRoute();
const router = useRouter();

const invoices = ref([]);
const totalPages = ref(0);
const totalElements = ref(0);
const pageIndex = ref(0);
const pageSize = ref(10);
const loading = ref(true);
const showModal = ref(false);
const selectedInvoice = ref({});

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
  orderType: 'all',
  paymentMethod: 'all',
  startDate: '',
  endDate: ''
});

let searchTimeout = null;
let adminDataBcChannel = null;

onMounted(() => {
  try {
    adminDataBcChannel = new BroadcastChannel('admin_data_channel');
    adminDataBcChannel.onmessage = async (event) => {
      if (event.data.type === 'ORDER_UPDATED' || event.data.type === 'INVOICE_UPDATED') {
        await refreshAllData();
      }
    };
  } catch (err) {
    console.error('Lỗi khi khởi tạo BroadcastChannel:', err);
  }

  if (route.query.keyword) {
    filters.value.keyword = route.query.keyword;
  }
  refreshAllData();
});

onBeforeUnmount(() => {
  if (adminDataBcChannel) {
    adminDataBcChannel.close();
  }
});

watch(() => route.query.keyword, (newVal) => {
  filters.value.keyword = newVal || '';
  pageIndex.value = 0;
  refreshAllData();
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

async function refreshAllData() {
  await fetchInvoices();
}

function buildQueryParams() {
  const params = {
    page: pageIndex.value,
    size: pageSize.value,
    status: 3 // Hóa đơn chỉ hiển thị các đơn đã HOÀN THÀNH (status = 3 hoặc 7)
  };

  if (filters.value.keyword && filters.value.keyword.trim()) {
    params.keyword = filters.value.keyword.trim();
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

async function fetchInvoices() {
  loading.value = true;
  try {
    const params = buildQueryParams();
    const response = await orderService.getOrders(params);

    const resData = response.data || response.value || response;
    invoices.value = resData.content || [];
    totalPages.value = resData.totalPages || 0;
    totalElements.value = resData.totalElements || 0;
  } catch (error) {
    console.error('Lỗi khi nạp danh sách hóa đơn:', error);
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
  filters.value.orderType = 'all';
  filters.value.paymentMethod = 'all';
  filters.value.startDate = '';
  filters.value.endDate = '';
  pageIndex.value = 0;
  refreshAllData();
}

function handlePageSizeChange() {
  pageIndex.value = 0;
  fetchInvoices();
}

function goToPage(pIdx) {
  if (pIdx < 0 || pIdx >= totalPages.value) return;
  pageIndex.value = pIdx;
  fetchInvoices();
}

async function exportExcel() {
  try {
    const params = buildQueryParams();
    params.page = 0;
    params.size = 2000;

    const response = await orderService.getOrders(params);
    const resData = response.data || response.value || response;
    const exportList = resData.content || invoices.value;

    if (!exportList || exportList.length === 0) {
      alert('Không có dữ liệu hóa đơn nào để xuất Excel!');
      return;
    }

    const excelData = exportList.map((inv, idx) => ({
      "STT": idx + 1,
      "Mã Hóa Đơn": inv.orderCode,
      "Mã Nhân Viên": inv.staffCode || 'Không có',
      "Tên Khách Hàng": inv.customerName || 'Khách lẻ',
      "SĐT Khách Hàng": inv.customerPhone || 'Không có',
      "Tổng Tiền (VNĐ)": inv.totalAmount,
      "Ngày Tạo": formatDateTime(inv.createdDate),
      "Loại Đơn": inv.orderCode.startsWith('HD-POS-') ? 'Cửa hàng' : 'Trực tuyến',
      "Trạng Thái": getStatusText(inv.status),
      "Ghi Chú": inv.note || ''
    }));

    const worksheet = XLSX.utils.json_to_sheet(excelData);
    const workbook = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(workbook, worksheet, "Hóa Đơn");
    XLSX.writeFile(workbook, `Danh_Sach_Hoa_Don_GOFIT_${new Date().toISOString().slice(0,10)}.xlsx`);
  } catch (error) {
    console.error('Lỗi khi xuất file Excel:', error);
    alert('Không thể xuất file Excel. Vui lòng thử lại sau.');
  }
}

const receiptFormat = ref('k80');

async function openInvoiceModal(invoice) {
  try {
    const response = await orderService.getOrder(invoice.id);
    selectedInvoice.value = response.data || response.value || invoice;
    receiptFormat.value = 'k80';
    showModal.value = true;
  } catch (error) {
    console.error('Lỗi nạp chi tiết hóa đơn:', error);
    alert('Không thể tải thông tin chi tiết hóa đơn.');
  }
}

function closeModal() {
  showModal.value = false;
  selectedInvoice.value = {};
}

function printInvoice() {
  const oldStyle = document.getElementById('print-page-size-style');
  if (oldStyle) oldStyle.remove();

  const style = document.createElement('style');
  style.id = 'print-page-size-style';
  if (receiptFormat.value === 'k80') {
    style.innerHTML = `@media print { @page { size: 80mm auto; margin: 0; } }`;
  } else {
    style.innerHTML = `@media print { @page { size: A5 portrait; margin: 10mm; } }`;
  }
  document.head.appendChild(style);

  window.print();
}

function isOrderDelivery(order) {
  if (!order || !order.deliveryAddress) return false;
  return !order.deliveryAddress.toLowerCase().includes('quầy');
}

function getOrderShippingFee(order) {
  if (!order) return 0;
  if (order.phiShip !== undefined && order.phiShip !== null && Number(order.phiShip) > 0) {
    return Number(order.phiShip);
  }
  if (!order.deliveryAddress) return 0;
  const match = order.deliveryAddress.match(/(?:\[Phí ship:\s*([\d,.]+)\s*đ\]|Phí:\s*([\d,.]+)\s*đ|Phí ship:\s*([\d,.]+)\s*đ)/i);
  if (match) {
    const rawVal = (match[1] || match[2] || match[3] || '').replace(/[.,]/g, '');
    return parseInt(rawVal, 10) || 0;
  }
  return 0;
}

function isOrderSplitPayment(order) {
  if (!order || !order.paymentMethod) return false;
  const pm = order.paymentMethod.toLowerCase();
  return pm.includes('kết hợp') || (pm.includes('tiền mặt') && pm.includes('chuyển khoản'));
}

function getOrderSplitCash(order) {
  if (!order || !order.paymentMethod) return 0;
  const match = order.paymentMethod.match(/(?:(?:Tiền mặt|TM):\s*([\d,.]+)\s*đ|(?:Tiền mặt|TM):\s*([\d,.]+))/i);
  if (match) {
    const raw = (match[1] || match[2] || '').replace(/[.,]/g, '');
    return parseInt(raw, 10) || 0;
  }
  if (order.splitCashAmount) return order.splitCashAmount;
  return 0;
}

function getOrderSplitTransfer(order) {
  if (!order || !order.paymentMethod) return 0;
  const match = order.paymentMethod.match(/(?:(?:Chuyển khoản|CK|VietQR|QR):\s*([\d,.]+)\s*đ|(?:Chuyển khoản|CK|VietQR|QR):\s*([\d,.]+))/i);
  if (match) {
    const raw = (match[1] || match[2] || '').replace(/[.,]/g, '');
    return parseInt(raw, 10) || 0;
  }
  if (order.splitTransferAmount) return order.splitTransferAmount;
  const total = (order.totalAmount || 0) + getOrderShippingFee(order);
  const cash = getOrderSplitCash(order);
  return Math.max(total - cash, 0);
}

function getItemOriginalPrice(item) {
  if (!item) return 0;
  return item.giaNiemYet || item.originalPrice || item.unitPrice;
}

function getInvoiceOriginalTotal(inv) {
  if (!inv || !inv.orderDetails) return 0;
  return inv.orderDetails.reduce((sum, item) => sum + getItemOriginalPrice(item) * item.quantity, 0);
}

function getInvoiceCampaignDiscount(inv) {
  if (!inv || !inv.orderDetails) return 0;
  const original = getInvoiceOriginalTotal(inv);
  const subtotal = getInvoiceSubtotal(inv);
  return Math.max(0, original - subtotal);
}

function getInvoiceMemberDiscount(inv) {
  return inv ? (inv.tienGiamGiaThanhVien || 0) : 0;
}

function getInvoiceVoucherDiscount(inv) {
  if (!inv || !inv.voucherCode) return 0;
  const subtotal = getInvoiceSubtotal(inv);
  let disc = 0;
  if (inv.voucherLoaiVoucher == 1) {
    disc = inv.voucherGiaTriGiam;
  } else if (inv.voucherLoaiVoucher == 0) {
    disc = subtotal * (inv.voucherGiaTriGiam / 100);
  }
  const maxVoucherDisc = Math.max(0, (inv.tienGiamGia || 0) - (inv.tienGiamGiaThanhVien || 0));
  return Math.min(disc, maxVoucherDisc);
}

function getInvoiceManualDiscount(inv) {
  if (!inv) return 0;
  const totalGiam = inv.tienGiamGia || 0;
  const memberGiam = getInvoiceMemberDiscount(inv);
  const voucherGiam = getInvoiceVoucherDiscount(inv);
  return Math.max(0, totalGiam - memberGiam - voucherGiam);
}

function getInvoiceSubtotal(inv) {
  if (!inv) return 0;
  if (inv.orderDetails && inv.orderDetails.length > 0) {
    return inv.orderDetails.reduce((sum, item) => sum + (item.subTotal || (item.unitPrice * item.quantity)), 0);
  }
  return (inv.totalAmount || 0) + (inv.tienGiamGia || 0);
}

function getInvoiceCashGiven(inv) {
  if (!inv) return 0;
  if (inv.cashGiven) return inv.cashGiven;
  if (isOrderSplitPayment(inv)) return getOrderSplitCash(inv);
  if (inv.paymentMethod === 'Tiền mặt') {
    return (inv.totalAmount || 0) + getOrderShippingFee(inv);
  }
  return 0;
}

function getInvoiceChangeAmount(inv) {
  if (!inv) return 0;
  if (inv.changeAmt !== undefined && inv.changeAmt !== null) return inv.changeAmt;
  return 0;
}

function amountInWords(value) {
  if (!value || isNaN(value)) return 'Không đồng';
  
  const ChuSo = ["không", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín"];
  const Tien = ["", " nghìn", " triệu", " tỷ", " nghìn tỷ", " triệu tỷ"];

  function DocSoBaChuSo(baso, showZeroHundreds) {
    let tram = Math.floor(baso / 100);
    let chuc = Math.floor((baso % 100) / 10);
    let donvi = baso % 10;
    let ketqua = "";

    if (tram === 0 && chuc === 0 && donvi === 0) return "";

    if (tram > 0 || showZeroHundreds) {
      ketqua += ChuSo[tram] + " trăm ";
    }
    
    if (chuc === 0 && donvi > 0) {
      if (tram > 0 || showZeroHundreds) {
        ketqua += "lẻ ";
      }
      ketqua += ChuSo[donvi];
    } else if (chuc === 1) {
      ketqua += "mười ";
      if (donvi === 5) {
        ketqua += "lăm";
      } else if (donvi === 1) {
        ketqua += "một";
      } else if (donvi !== 0) {
        ketqua += ChuSo[donvi];
      }
    } else if (chuc > 1) {
      ketqua += ChuSo[chuc] + " mươi ";
      if (donvi === 5) {
        ketqua += "lăm";
      } else if (donvi === 1) {
        ketqua += "mốt";
      } else if (donvi !== 0) {
        ketqua += ChuSo[donvi];
      }
    }
    return ketqua;
  }

  let SoTien = Math.round(value);
  if (SoTien < 0) return "Âm " + amountInWords(-SoTien);
  if (SoTien === 0) return "Không đồng";

  let ViTri = [];
  let tmp = SoTien;
  while (tmp > 0) {
    ViTri.push(tmp % 1000);
    tmp = Math.floor(tmp / 1000);
  }

  let ketqua = "";
  for (let i = ViTri.length - 1; i >= 0; i--) {
    let showZeroHundreds = (i < ViTri.length - 1);
    let baChuSo = DocSoBaChuSo(ViTri[i], showZeroHundreds);
    if (baChuSo !== "") {
      ketqua += baChuSo + Tien[i] + " ";
    }
  }

  ketqua = ketqua.trim();
  if (ketqua !== "") {
    ketqua = ketqua.substring(0, 1).toUpperCase() + ketqua.substring(1) + " đồng";
  } else {
    ketqua = "Không đồng";
  }

  return ketqua.replace(/\s+/g, ' ');
}
</script>

<style scoped>
.admin-invoices-page {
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

.invoices-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}

.invoices-table th {
  padding: 0.85rem 0.9rem;
  font-size: 0.825rem;
  font-weight: 600;
  color: #64748b;
  border-bottom: 2px solid #f1f5f9;
  white-space: nowrap;
}

.invoices-table td {
  padding: 0.9rem;
  font-size: 0.875rem;
  color: #334155;
  border-bottom: 1px solid #f8fafc;
  vertical-align: middle;
}

.invoice-row:hover td {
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

/* Modal Receipt Styles */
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
  max-width: 440px;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  transition: max-width 0.2s ease;
}

.modal-card.a5-modal-width {
  max-width: 760px;
}

.modal-header {
  padding: 1rem 1.25rem;
  border-bottom: 1px solid #f1f5f9;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 0.75rem;
  background-color: #ffffff;
}

.receipt-format-toggle {
  display: flex;
  background: #f1f5f9;
  border-radius: 8px;
  padding: 2px;
  gap: 2px;
}

.format-toggle-btn {
  border: none;
  background: transparent;
  padding: 0.35rem 0.65rem;
  font-size: 0.75rem;
  font-weight: 600;
  color: #64748b;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.15s ease;
}

.format-toggle-btn.active {
  background: #ffffff;
  color: #0f172a;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.close-modal-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  color: #94a3b8;
  cursor: pointer;
  line-height: 1;
}

.close-modal-btn:hover {
  color: #475569;
}

.receipt-scroll-area {
  max-height: 70vh;
  overflow-y: auto;
  padding: 1rem !important;
  background-color: #f1f5f9;
}

/* K80 Thermal Receipt Styles */
.thermal-receipt-layout {
  background-color: #ffffff;
  padding: 1.25rem;
  font-family: 'Courier New', Courier, monospace;
  font-size: 0.78rem;
  color: #000000;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  border-radius: 6px;
}

.receipt-header {
  text-align: center;
}

.store-name {
  font-size: 1.1rem;
  font-weight: 900;
  margin: 0 0 0.25rem 0;
  letter-spacing: -0.5px;
}

.store-info {
  font-size: 0.7rem;
  margin: 0.15rem 0;
  color: #334155;
}

.receipt-title {
  font-size: 0.9rem;
  font-weight: 800;
  margin: 0.4rem 0 0.2rem 0;
}

.receipt-code, .receipt-date {
  font-size: 0.7rem;
  margin: 0.15rem 0;
}

.dashed-line {
  border-top: 1px dashed #000000;
  margin: 0.6rem 0;
}

.receipt-meta {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
  font-size: 0.75rem;
}

.receipt-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.72rem;
}

.receipt-table th {
  border-bottom: 1px dashed #000000;
  padding-bottom: 0.35rem;
  font-weight: 800;
}

.receipt-table td {
  padding: 0.4rem 0;
  vertical-align: top;
}

.item-attrs-receipt {
  font-size: 0.68rem;
  color: #555555;
  margin-top: 0.1rem;
}

.item-promo-receipt-detail {
  font-size: 0.68rem;
  color: #059669;
  font-style: italic;
}

.original-price-strike-receipt {
  text-decoration: line-through;
  color: #94a3b8;
  font-size: 0.68rem;
}

.receipt-summary-calc {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

.calc-row-receipt {
  display: flex;
  justify-content: space-between;
  font-size: 0.78rem;
}

.font-bold-receipt {
  font-weight: 800;
}

.text-lg-receipt {
  font-size: 0.88rem;
  border-top: 1px dashed #000000;
  padding-top: 0.35rem;
  margin-top: 0.15rem;
}

.member-badge-pill {
  font-size: 0.68rem;
  background-color: #e0f2fe;
  color: #0369a1;
  padding: 0.05rem 0.3rem;
  border-radius: 3px;
  margin-left: 0.2rem;
}

.voucher-code-badge {
  font-size: 0.68rem;
  background-color: #fee2e2;
  color: #ef4444;
  padding: 0.05rem 0.3rem;
  border-radius: 3px;
  margin-left: 0.2rem;
  font-weight: 700;
}

.receipt-footer {
  text-align: center;
  margin-top: 0.75rem;
}

.thank-you {
  font-weight: 800;
  margin: 0 0 0.2rem 0;
}

.powered-by {
  font-size: 0.65rem;
  color: #555555;
  margin: 0 0 0.35rem 0;
}

.mock-barcode {
  font-size: 0.85rem;
  letter-spacing: 2px;
}

/* A5 Invoice Layout Styles */
.a5-invoice-layout {
  background-color: #ffffff;
  padding: 2rem;
  font-family: 'Times New Roman', Times, serif;
  color: #000000;
  box-sizing: border-box;
  width: 100%;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  border-radius: 6px;
}

.a5-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 0.8rem;
}

.a5-store-logo-info {
  flex: 1;
  text-align: left;
}

.a5-store-name {
  font-size: 1.3rem;
  font-weight: bold;
  margin: 0 0 0.3rem 0;
  color: #000;
}

.a5-store-info {
  margin: 0 0 0.15rem 0;
  font-size: 0.85rem;
  color: #1e293b;
}

.a5-invoice-meta {
  text-align: right;
  flex-shrink: 0;
}

.a5-invoice-title {
  font-size: 1.45rem;
  font-weight: bold;
  margin: 0 0 0.4rem 0;
  color: #000;
  letter-spacing: 0.5px;
}

.a5-invoice-code {
  margin: 0 0 0.15rem 0;
  font-size: 0.9rem;
}

.a5-invoice-date {
  margin: 0;
  font-size: 0.8rem;
  color: #475569;
}

.a5-divider {
  border-bottom: 2px solid #000000;
  margin: 0.8rem 0;
}

.a5-customer-section {
  margin-bottom: 1.2rem;
}

.a5-cust-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.45rem;
  font-size: 0.92rem;
}

.a5-table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 1.2rem;
}

.a5-table th, .a5-table td {
  border: 1px solid #000000;
  padding: 8px 10px;
  font-size: 0.9rem;
}

.a5-table th {
  background-color: #f8fafc;
  font-weight: bold;
}

.a5-summary-container {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-top: 1rem;
}

.a5-amount-words {
  flex: 1;
  font-style: italic;
  font-size: 0.9rem;
  padding-right: 2rem;
  margin-top: 5px;
  line-height: 1.4;
}

.a5-summary-calc {
  width: 320px;
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.a5-calc-row {
  display: flex;
  justify-content: space-between;
  font-size: 0.9rem;
}

.a5-total-row {
  font-weight: bold;
  border-top: 1.5px solid #000;
  padding-top: 0.4rem;
  margin-top: 0.2rem;
  font-size: 0.98rem;
}

.a5-signatures {
  display: flex;
  justify-content: space-between;
  margin-top: 3rem;
}

.sig-col {
  text-align: center;
  flex: 1;
}

.sig-title {
  font-size: 0.9rem;
  margin: 0 0 0.15rem 0;
}

.sig-sub {
  font-size: 0.75rem;
  font-style: italic;
  color: #475569;
  margin: 0;
}

.sig-space {
  height: 60px;
}

.sig-name {
  font-weight: bold;
  font-size: 0.9rem;
  margin: 0;
}

.modal-footer {
  padding: 1rem 1.5rem;
  border-top: 1px solid #f1f5f9;
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  background-color: #ffffff;
}

.btn-modal-cancel {
  padding: 0.5rem 1rem;
  border-radius: 8px;
  border: 1px solid #cbd5e1;
  background: #ffffff;
  color: #475569;
  font-weight: 600;
  cursor: pointer;
}

.btn-modal-cancel:hover {
  background-color: #f8fafc;
}

.btn-modal-submit {
  display: inline-flex;
  align-items: center;
  padding: 0.5rem 1.25rem;
  border-radius: 8px;
  border: none;
  background: #10b981;
  color: #ffffff;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.btn-modal-submit:hover {
  background: #059669;
}
</style>

<!-- GLOBAL PRINT STYLESHEET EXCLUSION -->
<style>
@media print {
  /* Hide background application elements and sidebar completely to avoid extra pages */
  .admin-sidebar, 
  .admin-header, 
  .admin-invoices-page,
  .invoices-header,
  .filter-card,
  .table-card,
  .floating-fab-container,
  .modal-overlay:not(.no-print-overlay),
  .modal-header, 
  .modal-footer, 
  .no-print-footer,
  .receipt-format-toggle,
  .print-hide,
  .chat-widget,
  .chat-bubble-btn,
  .close-modal-btn,
  .modal-card button {
    display: none !important;
  }
  
  /* Reset document context for printer margins */
  body, html {
    background-color: #ffffff !important;
    margin: 0 !important;
    padding: 0 !important;
    height: auto !important;
    width: 100% !important;
    overflow: visible !important;
  }

  .admin-layout, 
  .admin-main {
    display: block !important;
    padding: 0 !important;
    margin: 0 !important;
    background: transparent !important;
    box-shadow: none !important;
    border: none !important;
    width: 100% !important;
    height: auto !important;
    overflow: visible !important;
  }

  .modal-overlay.no-print-overlay {
    position: static !important;
    display: block !important;
    background-color: transparent !important;
    padding: 0 !important;
    margin: 0 !important;
    width: 100% !important;
    height: auto !important;
    box-shadow: none !important;
    overflow: visible !important;
  }
  
  .receipt-modal-card.no-print-card {
    position: static !important;
    border: none !important;
    box-shadow: none !important;
    width: 100% !important;
    max-width: none !important;
    padding: 0 !important;
    margin: 0 !important;
    background-color: transparent !important;
    height: auto !important;
    overflow: visible !important;
  }

  .receipt-scroll-area {
    overflow: visible !important;
    max-height: none !important;
    background-color: transparent !important;
    padding: 0 !important;
    width: 100% !important;
    height: auto !important;
  }

  /* Printable Receipt Styles */
  #printable-receipt {
    display: block !important;
    background-color: #ffffff !important;
    padding: 0 !important;
    margin: 0 auto !important;
    box-shadow: none !important;
    border: none !important;
    height: auto !important;
    overflow: visible !important;
  }
  
  #printable-receipt.thermal-receipt-layout {
    width: 80mm !important;
  }
  
  #printable-receipt.a5-invoice-layout {
    width: 100% !important;
    max-width: 100% !important;
  }
}
</style>
