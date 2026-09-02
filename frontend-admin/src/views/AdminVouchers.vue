<template>
  <AdminLayout>
    <div class="admin-vouchers-page">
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
                placeholder="Tìm theo mã hoặc tên voucher..." 
                class="form-control input-with-icon"
              />
            </div>
          </div>

          <!-- Select Trạng thái -->
          <div class="filter-item">
            <label class="filter-label">Trạng thái</label>
            <div class="select-wrapper">
              <select v-model="filters.status" @change="fetchVouchers" class="form-control select-control">
                <option value="all">Tất cả trạng thái</option>
                <option value="active">Đang hoạt động</option>
                <option value="upcoming">Sắp diễn ra</option>
                <option value="expired">Hết hạn / Hết lượt</option>
                <option value="inactive">Đã tạm dừng</option>
              </select>
            </div>
          </div>

          <!-- Select Loại voucher -->
          <div class="filter-item">
            <label class="filter-label">Loại giảm giá</label>
            <div class="select-wrapper">
              <select v-model="filters.type" @change="fetchVouchers" class="form-control select-control">
                <option value="all">Tất cả loại</option>
                <option value="cash">Giảm tiền mặt</option>
                <option value="percent">Giảm phần trăm</option>
              </select>
            </div>
          </div>

          <!-- Select Hạng áp dụng -->
          <div class="filter-item">
            <label class="filter-label">Hạng áp dụng</label>
            <div class="select-wrapper">
              <select v-model="filters.tier" @change="fetchVouchers" class="form-control select-control">
                <option value="all">Tất cả hạng</option>
                <option value="ALL">🌐 Mọi khách hàng (ALL)</option>
                <option value="SILVER">🥈 Hạng Bạc (SILVER)</option>
                <option value="GOLD">🥇 Hạng Vàng (GOLD)</option>
                <option value="DIAMOND">💎 Kim Cương (DIAMOND)</option>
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
                @change="fetchVouchers" 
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
                @change="fetchVouchers" 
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
            <button type="button" @click="resetFilters" class="btn btn-outline-danger btn-filter-action" title="Xóa bộ lọc">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8"></path>
                <path d="M3 3v5h5"></path>
              </svg>
              Đặt lại
            </button>

            <button type="button" @click="openCreateModal" class="btn btn-outline-rose btn-filter-action" title="Thêm mã giảm giá mới">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="12" y1="5" x2="12" y2="19"></line>
                <line x1="5" y1="12" x2="19" y2="12"></line>
              </svg>
              Thêm mới
            </button>
          </div>
        </div>
      </div>

      <div class="card-panel table-panel">
        <div class="panel-header-row">
          <div class="card-title-group">
            <span class="panel-icon-svg">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"></path>
                <line x1="7" y1="7" x2="7.01" y2="7"></line>
              </svg>
            </span>
            <h2 class="card-title">Danh sách mã giảm giá</h2>
          </div>
          <div class="panel-header-actions">
            <button type="button" @click="openCreateModal" class="btn-create-header">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="12" y1="5" x2="12" y2="19"></line>
                <line x1="5" y1="12" x2="19" y2="12"></line>
              </svg>
              Thêm voucher mới
            </button>
          </div>
        </div>

        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải danh sách mã giảm giá...</p>
        </div>
        
        <div v-else class="table-wrapper">
          <table class="vouchers-table">
            <thead>
              <tr>
                <th class="col-id">STT</th>
                <th>MÃ VOUCHER</th>
                <th>TÊN VOUCHER</th>
                <th class="col-tier text-center">HẠNG ÁP DỤNG</th>
                <th class="col-type text-center">LOẠI</th>
                <th class="col-value text-right">GIÁ TRỊ GIẢM</th>
                <th class="col-qty text-center">SỐ LƯỢNG</th>
                <th>THỜI GIAN HIỆU LỰC</th>
                <th class="col-status text-center">TRẠNG THÁI</th>
                <th class="col-links text-center">LIÊN KẾT LUỒNG</th>
                <th class="col-actions text-center">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(v, index) in filteredVouchers" :key="v.id" class="voucher-row">
                <td class="col-stt-val">{{ pageIndex * pageSize + index + 1 }}</td>
                <td>
                  <span class="voucher-code-badge clickable-code" @click="openDetailsModal(v)" title="Nhấn để xem chi tiết voucher">
                    {{ v.maVoucher }}
                  </span>
                </td>
                <td>
                  <div class="voucher-name-cell clickable-name" @click="openDetailsModal(v)">
                    <div class="voucher-name font-bold text-dark">{{ v.tenVoucher }}</div>
                    <div class="voucher-conditions text-muted text-xs">
                      <span v-if="v.donToiThieu > 0">Đơn tối thiểu: {{ formatCurrency(v.donToiThieu) }}</span>
                      <span v-if="v.giaTriGiamToiDa"> · Giảm tối đa: {{ formatCurrency(v.giaTriGiamToiDa) }}</span>
                    </div>
                  </div>
                </td>
                <td class="text-center">
                  <span :class="['tier-pill', getTierPillClass(v.hangThanhVienApDung)]">
                    {{ getTierPillText(v.hangThanhVienApDung) }}
                  </span>
                </td>
                <td class="text-center">
                  <span v-if="v.loaiVoucher === 1" class="type-badge-pill type-cash">
                    <svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <rect x="2" y="6" width="20" height="12" rx="2"></rect>
                      <circle cx="12" cy="12" r="2"></circle>
                      <path d="M6 12h.01M18 12h.01"></path>
                    </svg>
                    Tiền mặt
                  </span>
                  <span v-else class="type-badge-pill type-percent">
                    <svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <line x1="19" y1="5" x2="5" y2="19"></line>
                      <circle cx="6.5" cy="6.5" r="2.5"></circle>
                      <circle cx="17.5" cy="17.5" r="2.5"></circle>
                    </svg>
                    Phần trăm
                  </span>
                </td>
                <td class="text-right">
                  <span class="discount-value font-bold text-dark">
                    {{ v.loaiVoucher === 1 ? formatCurrency(v.giaTriGiam) : '-' + v.giaTriGiam + '%' }}
                  </span>
                </td>
                <td class="text-center">
                  <div class="qty-cell">
                    <span :class="['qty-pill', { 'qty-out': v.soLuong <= 0, 'qty-low': v.soLuong > 0 && v.soLuong <= 5 }]">
                      {{ v.soLuong }}
                    </span>
                    <span class="text-muted text-xs">lượt</span>
                  </div>
                </td>
                <td>
                  <div class="time-range">
                    <div class="time-item"><span class="time-lbl">Từ:</span> {{ formatCleanDateTime(v.ngayBatDau) }}</div>
                    <div class="time-item"><span class="time-lbl">Đến:</span> {{ formatCleanDateTime(v.ngayKetThuc) }}</div>
                  </div>
                </td>
                <td class="text-center">
                  <div class="status-cell justify-center">
                    <label class="switch" :title="v.trangThai === 1 ? 'Nhấn để tạm dừng voucher' : 'Nhấn để kích hoạt voucher'">
                      <input 
                        type="checkbox" 
                        :checked="v.trangThai === 1" 
                        @change="toggleVoucherStatus(v)"
                      />
                      <span class="slider round"></span>
                    </label>
                    <span :class="['status-pill', getStatusClass(v)]">
                      {{ getStatusText(v) }}
                    </span>
                  </div>
                </td>
                <td class="col-links-cell text-center">
                  <div class="links-row justify-center">
                    <button 
                      v-if="isVoucherUsable(v)" 
                      @click="useVoucherInPos(v.maVoucher)" 
                      class="btn-flow-action btn-flow-pos"
                      title="Áp dụng mã giảm giá này tại quầy POS"
                    >
                      <svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <circle cx="9" cy="21" r="1"></circle>
                        <circle cx="20" cy="21" r="1"></circle>
                        <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"></path>
                      </svg>
                      POS
                    </button>
                    <button 
                      @click="viewVoucherHistory(v.maVoucher)" 
                      class="btn-flow-action btn-flow-invoice"
                      title="Xem các hóa đơn đã sử dụng mã này"
                    >
                      <svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                        <polyline points="14 2 14 8 20 8"></polyline>
                        <line x1="16" y1="13" x2="8" y2="13"></line>
                        <line x1="16" y1="17" x2="8" y2="17"></line>
                      </svg>
                      Hóa đơn
                    </button>
                  </div>
                </td>
                <td class="col-actions-cell text-center">
                  <button @click="openEditModal(v)" class="btn-action-round edit" title="Sửa voucher">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#2563eb" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                      <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                    </svg>
                  </button>
                  <button @click="deleteVoucher(v.id)" class="btn-action-round delete" title="Xóa voucher">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <polyline points="3 6 5 6 21 6"></polyline>
                      <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                      <line x1="10" y1="11" x2="10" y2="17"></line>
                      <line x1="14" y1="11" x2="14" y2="17"></line>
                    </svg>
                  </button>
                </td>
              </tr>
              <tr v-if="filteredVouchers.length === 0">
                <td colspan="10" class="empty-row">
                  <div class="empty-state">
                    <span class="empty-icon-svg">
                      <svg viewBox="0 0 24 24" width="40" height="40" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"></path>
                        <line x1="7" y1="7" x2="7.01" y2="7"></line>
                      </svg>
                    </span>
                    <p>Không tìm thấy mã giảm giá nào khớp với điều kiện.</p>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <div class="table-pagination-footer">
            <div class="pagination-left">
              <span class="total-info">Tổng số: <strong>{{ totalElements }}</strong> mã giảm giá</span>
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

              <button @click="fetchVouchers" class="pg-btn refresh-btn" title="Tải lại dữ liệu">
                <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M21.5 2v6h-6M21.34 15.57a10 10 0 1 1-.57-8.38l5.67-5.67"></path>
                </svg>
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Create / Edit Voucher Modal -->
      <div class="modal-overlay" v-if="showModal" @click.self="closeModal">
        <div class="modal-card modal-large-voucher">
          <div class="modal-header">
            <div class="modal-header-title-group">
              <span class="modal-icon-badge">🎟️</span>
              <div>
                <h3 class="modal-title">{{ isEdit ? 'Cập nhật Mã giảm giá' : 'Thêm mới Mã giảm giá' }}</h3>
                <p class="modal-subtitle">{{ isEdit ? 'Chỉnh sửa thông tin chi tiết và điều kiện áp dụng voucher' : 'Tạo mã voucher khuyến mãi mới cho khách hàng' }}</p>
              </div>
            </div>
            <button class="close-modal-btn" @click="closeModal" title="Đóng">&times;</button>
          </div>
          
          <form @submit.prevent="submitForm" class="voucher-form-container">
            <div class="modal-body-scrollable">
              <div class="modal-error-banner" v-if="modalError">
                <span>⚠️ {{ modalError }}</span>
                <button type="button" class="close-error-btn" @click="modalError = ''">&times;</button>
              </div>

              <div class="voucher-modal-layout">
                <!-- Left: Form Input Cards -->
                <div class="voucher-form-left">
                  <!-- Section 1: Thông tin cơ bản -->
                  <div class="form-section-card">
                    <div class="section-card-header">
                      <span class="section-num">1</span>
                      <h4 class="section-heading">Thông tin cơ bản</h4>
                    </div>

                    <div class="form-grid-2">
                      <div class="form-group span-2">
                        <div class="label-row-with-action">
                          <label class="form-label required">Mã Voucher (Code)</label>
                          <button v-if="!isEdit" type="button" @click="generateRandomCode" class="btn-gen-code">
                            🎲 Tạo mã tự động
                          </button>
                        </div>
                        <input 
                          type="text" 
                          v-model="form.maVoucher" 
                          class="form-input code-input font-bold" 
                          placeholder="Ví dụ: GOFIT50K" 
                          required 
                          :disabled="isEdit" 
                          style="text-transform: uppercase;" 
                        />
                      </div>

                      <div class="form-group span-2">
                        <label class="form-label required">Tên chương trình / Mô tả Voucher</label>
                        <input 
                          type="text" 
                          v-model="form.tenVoucher" 
                          class="form-input" 
                          placeholder="Ví dụ: Giảm 50.000đ đơn từ 500K dịp hè" 
                          required 
                        />
                      </div>

                      <div class="form-group span-2">
                        <label class="form-label required">Số lượng phát hành (Lượt dùng)</label>
                        <div class="input-unit-group">
                          <input 
                            type="number" 
                            v-model.number="form.soLuong" 
                            class="form-input" 
                            placeholder="Ví dụ: 100" 
                            min="0" 
                            required 
                          />
                          <span class="unit-addon">lượt</span>
                        </div>
                      </div>
                    </div>
                  </div>

                  <!-- Section 2: Cấu hình Giảm giá & Điều kiện -->
                  <div class="form-section-card">
                    <div class="section-card-header">
                      <span class="section-num">2</span>
                      <h4 class="section-heading">Cấu hình Giảm giá & Điều kiện</h4>
                    </div>

                    <div class="form-grid-2">
                      <div class="form-group">
                        <label class="form-label required">Loại giảm giá</label>
                        <select v-model="form.loaiVoucher" class="form-select" required>
                          <option :value="1">💵 Giảm tiền mặt (VNĐ)</option>
                          <option :value="0">📊 Giảm theo phần trăm (%)</option>
                        </select>
                      </div>

                      <div class="form-group">
                        <label class="form-label required">
                          Mức giảm ({{ form.loaiVoucher === 1 ? 'VNĐ' : '%' }})
                        </label>
                        <div class="input-unit-group">
                          <input 
                            type="number" 
                            v-model.number="form.giaTriGiam" 
                            class="form-input font-bold" 
                            :placeholder="form.loaiVoucher === 1 ? 'Ví dụ: 50000' : 'Ví dụ: 15'" 
                            min="1" 
                            :max="form.loaiVoucher === 0 ? 100 : undefined" 
                            required 
                          />
                          <span class="unit-addon">{{ form.loaiVoucher === 1 ? '₫' : '%' }}</span>
                        </div>
                      </div>

                      <div class="form-group" v-if="form.loaiVoucher === 0">
                        <label class="form-label">Mức giảm tối đa (VNĐ)</label>
                        <div class="input-unit-group">
                          <input 
                            type="number" 
                            v-model.number="form.giaTriGiamToiDa" 
                            class="form-input" 
                            placeholder="Để trống nếu không giới hạn" 
                            min="0" 
                          />
                          <span class="unit-addon">₫</span>
                        </div>
                      </div>

                      <div class="form-group" :class="{ 'span-2': form.loaiVoucher === 1 }">
                        <label class="form-label required">Giá trị đơn hàng tối thiểu (VNĐ)</label>
                        <div class="input-unit-group">
                          <input 
                            type="number" 
                            v-model.number="form.donToiThieu" 
                            class="form-input" 
                            placeholder="Ví dụ: 200000 (0 nếu không yêu cầu)" 
                            min="0" 
                          />
                          <span class="unit-addon">₫</span>
                        </div>
                      </div>
                    </div>
                  </div>

                  <!-- Section 3: Đối tượng & Thời gian áp dụng -->
                  <div class="form-section-card">
                    <div class="section-card-header">
                      <span class="section-num">3</span>
                      <h4 class="section-heading">Đối tượng & Thời hạn</h4>
                    </div>

                    <div class="form-grid-2">
                      <div class="form-group span-2">
                        <label class="form-label required">Hạng khách hàng áp dụng</label>
                        <select v-model="form.hangThanhVienApDung" class="form-select" required>
                          <option value="ALL">🌐 Tất cả mọi khách hàng</option>
                          <option value="SILVER">🥈 Hạng Bạc (SILVER) trở lên</option>
                          <option value="GOLD">🥇 Hạng Vàng (GOLD) trở lên</option>
                          <option value="DIAMOND">💎 Độc quyền Hạng Kim Cương (DIAMOND)</option>
                        </select>
                      </div>

                      <div class="form-group">
                        <label class="form-label required">Thời gian bắt đầu</label>
                        <input 
                          type="datetime-local" 
                          v-model="form.ngayBatDau" 
                          class="form-input" 
                          required 
                        />
                      </div>

                      <div class="form-group">
                        <label class="form-label required">Thời gian kết thúc</label>
                        <input 
                          type="datetime-local" 
                          v-model="form.ngayKetThuc" 
                          class="form-input" 
                          required 
                        />
                      </div>

                      <div class="form-group span-2" style="margin-top: 0.25rem;">
                        <label class="toggle-status-card">
                          <input type="checkbox" v-model="form.trangThaiActive" />
                          <span class="switch-ui"></span>
                          <span class="toggle-status-text">
                            <strong>{{ form.trangThaiActive ? 'Kích hoạt phát hành ngay' : 'Tạm dừng / Lưu nháp' }}</strong>
                            <small>{{ form.trangThaiActive ? 'Khách hàng và POS có thể áp dụng mã này khi đủ điều kiện' : 'Voucher tạm thời bị ẩn và không thể áp dụng' }}</small>
                          </span>
                        </label>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Right: Live Ticket Preview -->
                <div class="voucher-preview-right">
                  <div class="preview-sticky-box">
                    <div class="preview-box-header">
                      <span class="preview-icon">👁️</span>
                      <h5>XEM TRƯỚC VOUCHER</h5>
                    </div>

                    <div class="voucher-ticket-card-live">
                      <div class="ticket-live-top">
                        <span class="ticket-live-badge" :class="form.loaiVoucher === 1 ? 'badge-cash' : 'badge-percent'">
                          {{ form.loaiVoucher === 1 ? 'TIỀN MẶT' : 'PHẦN TRĂM' }}
                        </span>
                        <span class="ticket-live-tier">
                          {{ getTierPillText(form.hangThanhVienApDung) }}
                        </span>
                      </div>

                      <div class="ticket-live-main">
                        <div class="ticket-live-discount">
                          {{ form.loaiVoucher === 1 ? formatCurrency(form.giaTriGiam || 0) : ((form.giaTriGiam || 0) + '%') }}
                        </div>
                        <div class="ticket-live-code">{{ form.maVoucher || 'MÃ VOUCHER' }}</div>
                        <div class="ticket-live-name">{{ form.tenVoucher || 'Tên chương trình khuyến mãi' }}</div>
                      </div>

                      <div class="ticket-sawtooth-divider">
                        <div class="sawtooth-circle left"></div>
                        <div class="sawtooth-line"></div>
                        <div class="sawtooth-circle right"></div>
                      </div>

                      <div class="ticket-live-details">
                        <div class="t-row">
                          <span class="t-label">Đơn tối thiểu:</span>
                          <span class="t-val">{{ formatCurrency(form.donToiThieu || 0) }}</span>
                        </div>
                        <div class="t-row" v-if="form.loaiVoucher === 0 && form.giaTriGiamToiDa">
                          <span class="t-label">Giảm tối đa:</span>
                          <span class="t-val">{{ formatCurrency(form.giaTriGiamToiDa) }}</span>
                        </div>
                        <div class="t-row">
                          <span class="t-label">Số lượng:</span>
                          <span class="t-val font-bold text-rose-600">{{ form.soLuong || 0 }} lượt</span>
                        </div>
                        <div class="t-row">
                          <span class="t-label">Hiệu lực:</span>
                          <span class="t-val text-xs">{{ formatCleanDateTime(form.ngayKetThuc) || '--/--/----' }}</span>
                        </div>
                      </div>

                      <div class="ticket-live-status-bar" :class="form.trangThaiActive ? 'status-active' : 'status-inactive'">
                        {{ form.trangThaiActive ? '● ĐANG HOẠT ĐỘNG' : '○ ĐÃ TẠM DỪNG' }}
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div class="modal-footer">
              <button type="button" class="btn-modal-cancel" @click="closeModal">Hủy bỏ</button>
              <button type="submit" class="btn-modal-submit" :disabled="saving">
                {{ saving ? 'Đang lưu dữ liệu...' : (isEdit ? '💾 Cập nhật Voucher' : '✨ Tạo Voucher Mới') }}
              </button>
            </div>
          </form>
        </div>
      </div>

      <div class="modal-overlay" v-if="showDetailsModal" @click.self="closeDetailsModal">
        <div class="modal-card details-modal-card">
          <div class="modal-header">
            <div class="modal-title-with-icon">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"></path>
                <line x1="7" y1="7" x2="7.01" y2="7"></line>
              </svg>
              <h3>Chi tiết mã giảm giá</h3>
            </div>
            <button class="close-modal-btn" @click="closeDetailsModal">&times;</button>
          </div>
          <div class="modal-body" v-if="selectedVoucher">
            <div class="voucher-ticket-wrapper">
              <div class="ticket-header">
                <span :class="['status-pill', getStatusClass(selectedVoucher)]">{{ getStatusText(selectedVoucher) }}</span>
                <span class="ticket-type">{{ selectedVoucher.loaiVoucher === 1 ? 'Giảm tiền mặt' : 'Giảm phần trăm' }}</span>
              </div>
              <div class="ticket-body">
                <div class="ticket-code">{{ selectedVoucher.maVoucher }}</div>
                <div class="ticket-name">{{ selectedVoucher.tenVoucher }}</div>
                <div class="ticket-value">{{ selectedVoucher.loaiVoucher === 1 ? formatCurrency(selectedVoucher.giaTriGiam) : selectedVoucher.giaTriGiam + '%' }}</div>
              </div>
              <div class="ticket-dashed-line"></div>
              <div class="ticket-footer">
                <div class="ticket-info-grid">
                  <div class="info-item"><span class="info-lbl">Hạng áp dụng</span><span class="info-val font-bold text-rose-600">{{ getTierPillText(selectedVoucher.hangThanhVienApDung) }}</span></div>
                  <div class="info-item"><span class="info-lbl">Đơn tối thiểu</span><span class="info-val">{{ formatCurrency(selectedVoucher.donToiThieu) }}</span></div>
                  <div class="info-item"><span class="info-lbl">Giảm tối đa</span><span class="info-val">{{ selectedVoucher.giaTriGiamToiDa ? formatCurrency(selectedVoucher.giaTriGiamToiDa) : 'Không giới hạn' }}</span></div>
                  <div class="info-item"><span class="info-lbl">Lượt còn lại</span><span class="info-val font-bold">{{ selectedVoucher.soLuong }} lượt</span></div>
                </div>
              </div>
            </div>
            <div class="details-section">
              <h4 class="section-title">Thời gian hiệu lực</h4>
              <div class="details-grid-two">
                <div class="detail-cell"><span class="detail-label">Bắt đầu:</span><span class="detail-value font-bold">{{ formatCleanDateTime(selectedVoucher.ngayBatDau) }}</span></div>
                <div class="detail-cell"><span class="detail-label">Kết thúc:</span><span class="detail-value font-bold">{{ formatCleanDateTime(selectedVoucher.ngayKetThuc) }}</span></div>
              </div>
            </div>
            <div class="details-section">
              <h4 class="section-title">Thao tác luồng</h4>
              <div class="details-actions-grid">
                <button v-if="isVoucherUsable(selectedVoucher)" @click="useVoucherInPos(selectedVoucher.maVoucher); closeDetailsModal();" class="detail-action-btn pos-btn">
                  <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <circle cx="9" cy="21" r="1"></circle>
                    <circle cx="20" cy="21" r="1"></circle>
                    <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"></path>
                  </svg>
                  Dùng tại POS
                </button>
                <button @click="viewVoucherHistory(selectedVoucher.maVoucher); closeDetailsModal();" class="detail-action-btn history-btn">
                  <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
                    <polyline points="14 2 14 8 20 8"></polyline>
                    <line x1="16" y1="13" x2="8" y2="13"></line>
                    <line x1="16" y1="17" x2="8" y2="17"></line>
                  </svg>
                  Xem hóa đơn đã áp dụng
                </button>
              </div>
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn-modal-cancel" @click="closeDetailsModal">Đóng</button>
            <button class="btn-modal-submit" @click="openEditModal(selectedVoucher); closeDetailsModal();">Chỉnh sửa</button>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, computed, watch, onUnmounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import * as voucherService from '../services/voucherService';
import { formatPrice as formatCurrency } from '../utils/format';

const router = useRouter();
const route = useRoute();

const voucherBcChannel = new BroadcastChannel('voucher_channel');

function broadcastVoucherChange() {
  try {
    voucherBcChannel.postMessage({ type: 'VOUCHER_CHANGED', timestamp: Date.now() });
  } catch (err) {
    console.error('Lỗi broadcast voucher change:', err);
  }
}

onUnmounted(() => {
  if (voucherBcChannel) {
    voucherBcChannel.close();
  }
});

const vouchers = ref([]);
const totalPages = ref(0);
const totalElements = ref(0);
const pageIndex = ref(0);
const pageSize = ref(10);
const loading = ref(true);
const saving = ref(false);

const filters = ref({
  keyword: '',
  status: 'all',
  type: 'all',
  tier: 'all',
  startDate: '',
  endDate: ''
});

const showModal = ref(false);
const isEdit = ref(false);
const selectedVoucherId = ref(null);
const modalError = ref('');
const form = ref({
  maVoucher: '',
  tenVoucher: '',
  loaiVoucher: 1,
  giaTriGiam: null,
  giaTriGiamToiDa: null,
  donToiThieu: null,
  soLuong: null,
  hangThanhVienApDung: 'ALL',
  ngayBatDau: '',
  ngayKetThuc: '',
  trangThaiActive: true
});

const showDetailsModal = ref(false);
const selectedVoucher = ref(null);

function getTierPillClass(tier) {
  if (!tier || tier === 'ALL') return 'tier-pill-all';
  const upper = tier.trim().toUpperCase();
  if (upper === 'DIAMOND') return 'tier-pill-diamond';
  if (upper === 'GOLD') return 'tier-pill-gold';
  if (upper === 'SILVER') return 'tier-pill-silver';
  return 'tier-pill-all';
}

function getTierPillText(tier) {
  if (!tier || tier === 'ALL') return '🌐 Tất cả';
  const upper = tier.trim().toUpperCase();
  if (upper === 'DIAMOND') return '💎 Kim Cương';
  if (upper === 'GOLD') return '🥇 Vàng';
  if (upper === 'SILVER') return '🥈 Bạc';
  return tier;
}

function openDetailsModal(voucher) {
  selectedVoucher.value = voucher;
  showDetailsModal.value = true;
}

function closeDetailsModal() {
  showDetailsModal.value = false;
  selectedVoucher.value = null;
}

function isVoucherUsable(v) {
  if (!v) return false;
  if (v.trangThai !== 1) return false;
  const now = new Date();
  if (now < new Date(v.ngayBatDau)) return false;
  if (now > new Date(v.ngayKetThuc)) return false;
  if (v.soLuong <= 0) return false;
  return true;
}

function useVoucherInPos(code) {
  router.push('/admin/pos?voucherCode=' + code);
}

function viewVoucherHistory(code) {
  router.push('/admin/invoices?keyword=' + code);
}

onMounted(() => {
  if (route.query.keyword) filters.value.keyword = route.query.keyword;
  fetchVouchers();
});

async function fetchVouchers() {
  loading.value = true;
  try {
    const params = { page: pageIndex.value, size: pageSize.value };
    if (filters.value.keyword && filters.value.keyword.trim()) params.keyword = filters.value.keyword.trim();
    if (filters.value.status === 'active' || filters.value.status === 'upcoming') params.status = 1;
    else if (filters.value.status === 'inactive') params.status = 0;

    const response = await voucherService.getVouchers(params);
    const data = response.value || response.data;
    vouchers.value = data ? data.content : [];
    totalPages.value = data ? data.totalPages : 0;
    totalElements.value = data ? data.totalElements : 0;
  } catch (error) {
    console.error('Lỗi khi nạp danh sách mã giảm giá:', error);
  } finally {
    loading.value = false;
  }
}

function resetFilters() {
  filters.value = { keyword: '', status: 'all', type: 'all', tier: 'all', startDate: '', endDate: '' };
  pageIndex.value = 0;
  fetchVouchers();
}

function handlePageSizeChange() {
  pageIndex.value = 0;
  fetchVouchers();
}

const filteredVouchers = computed(() => {
  const now = new Date();
  let list = vouchers.value || [];
  if (filters.value.status === 'active') list = list.filter(v => v.trangThai === 1 && now >= new Date(v.ngayBatDau) && now <= new Date(v.ngayKetThuc) && v.soLuong > 0);
  else if (filters.value.status === 'upcoming') list = list.filter(v => v.trangThai === 1 && new Date(v.ngayBatDau) > now);
  else if (filters.value.status === 'expired') list = list.filter(v => new Date(v.ngayKetThuc) < now || v.soLuong <= 0);
  else if (filters.value.status === 'inactive') list = list.filter(v => v.trangThai !== 1);

  if (filters.value.type === 'cash') list = list.filter(v => v.loaiVoucher === 1);
  else if (filters.value.type === 'percent') list = list.filter(v => v.loaiVoucher === 0);

  if (filters.value.tier && filters.value.tier !== 'all') {
    list = list.filter(v => (v.hangThanhVienApDung || 'ALL').toUpperCase() === filters.value.tier.toUpperCase());
  }

  if (filters.value.startDate) {
    const startFilter = new Date(filters.value.startDate + 'T00:00:00');
    list = list.filter(v => new Date(v.ngayBatDau) >= startFilter);
  }
  if (filters.value.endDate) {
    const endFilter = new Date(filters.value.endDate + 'T23:59:59');
    list = list.filter(v => new Date(v.ngayKetThuc) <= endFilter);
  }
  return list;
});

function handleSearch() {
  pageIndex.value = 0;
  fetchVouchers();
}

function goToPage(pIdx) {
  pageIndex.value = pIdx;
  fetchVouchers();
}

async function toggleVoucherStatus(voucher) {
  try {
    const newStatus = voucher.trangThai === 1 ? 0 : 1;
    await voucherService.updateVoucher(voucher.id, { ...voucher, trangThai: newStatus });
    voucher.trangThai = newStatus;
    broadcastVoucherChange();
  } catch (error) {
    console.error('Lỗi chuyển đổi trạng thái voucher:', error);
    alert('Không thể cập nhật trạng thái voucher.');
  }
}

function formatForDateTimeInput(date) {
  const pad = (n) => String(n).padStart(2, '0');
  const yyyy = date.getFullYear();
  const MM = pad(date.getMonth() + 1);
  const dd = pad(date.getDate());
  const hh = pad(date.getHours());
  const mm = pad(date.getMinutes());
  return `${yyyy}-${MM}-${dd}T${hh}:${mm}`;
}

function formatCleanDateTime(dateStr) {
  if (!dateStr) return '';
  const d = new Date(dateStr);
  if (isNaN(d.getTime())) return dateStr;
  const pad = (n) => String(n).padStart(2, '0');
  const day = pad(d.getDate());
  const month = pad(d.getMonth() + 1);
  const year = d.getFullYear();
  const hours = pad(d.getHours());
  const minutes = pad(d.getMinutes());
  return `${day}/${month}/${year} ${hours}:${minutes}`;
}

function formatToIsoString(dateTimeStr) {
  if (!dateTimeStr) return '';
  return dateTimeStr.length === 16 ? dateTimeStr + ':00' : dateTimeStr;
}

function generateRandomCode() {
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
  let code = 'GOFIT';
  for (let i = 0; i < 4; i++) {
    code += chars.charAt(Math.floor(Math.random() * chars.length));
  }
  form.value.maVoucher = code;
}

function openCreateModal() {
  isEdit.value = false;
  selectedVoucherId.value = null;
  modalError.value = '';
  
  const now = new Date();
  const future = new Date(now.getTime() + 30 * 24 * 60 * 60 * 1000);
  
  form.value = {
    maVoucher: '',
    tenVoucher: '',
    loaiVoucher: 1,
    giaTriGiam: null,
    giaTriGiamToiDa: null,
    donToiThieu: 0,
    soLuong: 100,
    hangThanhVienApDung: 'ALL',
    ngayBatDau: formatForDateTimeInput(now),
    ngayKetThuc: formatForDateTimeInput(future),
    trangThaiActive: true
  };
  showModal.value = true;
}

function openEditModal(voucher) {
  isEdit.value = true;
  selectedVoucherId.value = voucher.id;
  modalError.value = '';
  
  form.value = {
    maVoucher: voucher.maVoucher,
    tenVoucher: voucher.tenVoucher,
    loaiVoucher: voucher.loaiVoucher !== undefined ? voucher.loaiVoucher : 1,
    giaTriGiam: voucher.giaTriGiam,
    giaTriGiamToiDa: voucher.giaTriGiamToiDa,
    donToiThieu: voucher.donToiThieu !== undefined && voucher.donToiThieu !== null ? voucher.donToiThieu : 0,
    soLuong: voucher.soLuong,
    hangThanhVienApDung: voucher.hangThanhVienApDung || 'ALL',
    ngayBatDau: voucher.ngayBatDau ? formatForDateTimeInput(new Date(voucher.ngayBatDau)) : '',
    ngayKetThuc: voucher.ngayKetThuc ? formatForDateTimeInput(new Date(voucher.ngayKetThuc)) : '',
    trangThaiActive: voucher.trangThai === 1
  };
  showModal.value = true;
}

function closeModal() {
  showModal.value = false;
  modalError.value = '';
}

async function submitForm() {
  modalError.value = '';
  
  if (!form.value.maVoucher || form.value.maVoucher.trim().length < 3) {
    modalError.value = 'Mã voucher phải có ít nhất 3 ký tự (VD: GOFIT50K)';
    return;
  }
  if (!form.value.tenVoucher || form.value.tenVoucher.trim().length === 0) {
    modalError.value = 'Vui lòng nhập tên chương trình / mô tả voucher';
    return;
  }
  if (!form.value.giaTriGiam || Number(form.value.giaTriGiam) <= 0) {
    modalError.value = 'Giá trị giảm phải lớn hơn 0';
    return;
  }
  if (form.value.loaiVoucher === 0 && Number(form.value.giaTriGiam) > 100) {
    modalError.value = 'Phần trăm giảm giá không thể vượt quá 100%';
    return;
  }
  if (form.value.soLuong === null || form.value.soLuong === undefined || Number(form.value.soLuong) < 0) {
    modalError.value = 'Số lượng phát hành không được âm';
    return;
  }
  if (!form.value.ngayBatDau || !form.value.ngayKetThuc) {
    modalError.value = 'Vui lòng chọn thời gian bắt đầu và kết thúc';
    return;
  }
  const start = new Date(form.value.ngayBatDau);
  const end = new Date(form.value.ngayKetThuc);
  if (end <= start) {
    modalError.value = 'Thời gian kết thúc phải sau thời gian bắt đầu';
    return;
  }

  saving.value = true;
  try {
    const payload = {
      maVoucher: form.value.maVoucher.trim().toUpperCase(),
      tenVoucher: form.value.tenVoucher.trim(),
      loaiVoucher: Number(form.value.loaiVoucher),
      giaTriGiam: Number(form.value.giaTriGiam),
      giaTriGiamToiDa: form.value.loaiVoucher === 0 && form.value.giaTriGiamToiDa ? Number(form.value.giaTriGiamToiDa) : null,
      donToiThieu: form.value.donToiThieu !== null && form.value.donToiThieu !== undefined ? Number(form.value.donToiThieu) : 0,
      soLuong: Number(form.value.soLuong),
      hangThanhVienApDung: (form.value.hangThanhVienApDung || 'ALL').toUpperCase(),
      ngayBatDau: formatToIsoString(form.value.ngayBatDau),
      ngayKetThuc: formatToIsoString(form.value.ngayKetThuc),
      trangThai: form.value.trangThaiActive ? 1 : 0
    };

    if (isEdit.value) {
      await voucherService.updateVoucher(selectedVoucherId.value, payload);
      alert('🎉 Cập nhật mã giảm giá thành công!');
    } else {
      await voucherService.createVoucher(payload);
      alert('🎉 Thêm mới mã giảm giá thành công!');
    }
    closeModal();
    fetchVouchers();
    broadcastVoucherChange();
  } catch (err) {
    console.error('Lỗi khi lưu voucher:', err);
    if (err.response && err.response.data && err.response.data.message) {
      modalError.value = err.response.data.message;
    } else {
      modalError.value = 'Lỗi lưu mã giảm giá. Vui lòng kiểm tra lại thông tin.';
    }
  } finally {
    saving.value = false;
  }
}

async function deleteVoucher(id) {
  if (confirm('⚠️ Bạn có chắc chắn muốn XÓA mã giảm giá này khỏi hệ thống?')) {
    try {
      await voucherService.deleteVoucher(id);
      alert('🎉 Đã xóa mã giảm giá thành công!');
      fetchVouchers();
      broadcastVoucherChange();
    } catch (error) {
      console.error('Lỗi khi xóa voucher:', error);
      alert(error.response?.data?.message || 'Không thể xóa mã giảm giá này.');
    }
  }
}

function getStatusText(v) {
  if (v.trangThai !== 1) return 'Đã tạm dừng';
  const now = new Date();
  if (now < new Date(v.ngayBatDau)) return 'Sắp diễn ra';
  if (now > new Date(v.ngayKetThuc)) return 'Đã hết hạn';
  if (v.soLuong <= 0) return 'Hết lượt dùng';
  return 'Đang hoạt động';
}

function getStatusClass(v) {
  if (v.trangThai !== 1) return 'st-cancelled';
  const now = new Date();
  if (now < new Date(v.ngayBatDau)) return 'st-confirmed';
  if (now > new Date(v.ngayKetThuc)) return 'st-refund';
  if (v.soLuong <= 0) return 'st-refund';
  return 'st-completed';
}
</script>

<style scoped>
.admin-vouchers-page {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  padding-bottom: 2rem;
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
  color: #1e293b;
}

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

.table-wrapper {
  overflow-x: auto;
}

.vouchers-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}

.vouchers-table th {
  padding: 0.85rem 0.9rem;
  font-size: 0.825rem;
  font-weight: 600;
  color: #64748b;
  border-bottom: 2px solid #f1f5f9;
  white-space: nowrap;
}

.vouchers-table td {
  padding: 0.9rem;
  font-size: 0.875rem;
  color: #334155;
  border-bottom: 1px solid #f8fafc;
  vertical-align: middle;
}

.voucher-row:hover td {
  background-color: #f8fafc;
}

.col-stt-val {
  font-weight: 500;
  color: #94a3b8;
}

.voucher-code-badge {
  display: inline-block;
  font-family: 'Consolas', 'Courier New', monospace;
  font-weight: 700;
  font-size: 0.825rem;
  padding: 0.25rem 0.55rem;
  background: #f8fafc;
  color: #0f172a;
  border-radius: 6px;
  border: 1px dashed #cbd5e1;
  letter-spacing: 0.5px;
  cursor: pointer;
  transition: all 0.15s ease;
}

.voucher-code-badge:hover {
  background: #eff6ff;
  color: #2563eb;
  border-color: #93c5fd;
}

.voucher-name-cell {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
  cursor: pointer;
}

.voucher-name {
  font-size: 0.875rem;
  color: #0f172a;
}

.voucher-name-cell:hover .voucher-name {
  color: #ef4444;
}

.voucher-conditions {
  font-size: 0.75rem;
  color: #64748b;
}

.type-badge-pill {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  font-size: 0.78rem;
  font-weight: 600;
  padding: 0.25rem 0.6rem;
  border-radius: 20px;
  white-space: nowrap;
}

.type-badge-pill.type-cash {
  background-color: #f0fdf4;
  color: #16a34a;
  border: 1px solid #bbf7d0;
}

.type-badge-pill.type-percent {
  background-color: #eff6ff;
  color: #2563eb;
  border: 1px solid #bfdbfe;
}

.discount-value {
  font-size: 0.9rem;
  color: #0f172a;
}

.qty-cell {
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
}

.qty-pill {
  font-weight: 700;
  font-size: 0.85rem;
  color: #0f172a;
}

.qty-pill.qty-low {
  color: #d97706;
}

.qty-pill.qty-out {
  color: #dc2626;
}

.time-range {
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
  font-size: 0.8rem;
  color: #475569;
}

.time-lbl {
  font-weight: 600;
  color: #94a3b8;
  margin-right: 0.2rem;
}

.status-cell {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.justify-center {
  justify-content: center;
}

.switch {
  position: relative;
  display: inline-block;
  width: 32px;
  height: 18px;
  vertical-align: middle;
  flex-shrink: 0;
}

.switch input { 
  opacity: 0;
  width: 0;
  height: 0;
}

.slider {
  position: absolute;
  cursor: pointer;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #cbd5e1;
  transition: .2s;
}

.slider:before {
  position: absolute;
  content: "";
  height: 12px;
  width: 12px;
  left: 3px;
  bottom: 3px;
  background-color: white;
  transition: .2s;
}

input:checked + .slider {
  background-color: #22c55e;
}

input:checked + .slider:before {
  transform: translateX(14px);
}

.slider.round {
  border-radius: 34px;
}

.slider.round:before {
  border-radius: 50%;
}

.status-pill {
  display: inline-block;
  padding: 0.25rem 0.7rem;
  font-size: 0.78rem;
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

.links-row {
  display: flex;
  gap: 0.35rem;
}

.btn-flow-action {
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  padding: 0.28rem 0.55rem;
  font-size: 0.75rem;
  font-weight: 600;
  border-radius: 6px;
  border: 1px solid #e2e8f0;
  background-color: #ffffff;
  color: #475569;
  cursor: pointer;
  transition: all 0.15s ease;
}

.btn-flow-pos {
  color: #059669;
  border-color: #bbf7d0;
  background-color: #f0fdf4;
}

.btn-flow-pos:hover {
  background-color: #dcfce7;
  border-color: #86efac;
}

.btn-flow-invoice {
  color: #4f46e5;
  border-color: #c7d2fe;
  background-color: #eef2ff;
}

.btn-flow-invoice:hover {
  background-color: #e0e7ff;
  border-color: #a5b4fc;
}

.btn-action-round {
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
  margin: 0 2px;
}

.btn-action-round.edit:hover {
  background-color: #eff6ff;
  border-color: #bfdbfe;
}

.btn-action-round.delete:hover {
  background-color: #fef2f2;
  border-color: #fecdd3;
}

.btn-create-header {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  padding: 0.5rem 1rem;
  background-color: #ef4444;
  color: #ffffff;
  font-size: 0.85rem;
  font-weight: 600;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-create-header:hover {
  background-color: #dc2626;
}

.empty-row {
  padding: 3rem 1rem !important;
  text-align: center;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0.75rem;
  color: #94a3b8;
  font-size: 0.9rem;
}

.empty-icon-svg {
  font-size: 2rem;
}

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
  font-size: 0.85rem;
  color: #64748b;
  padding: 0 0.5rem;
}

.loading-state {
  text-align: center;
  padding: 4rem 2rem;
  color: #64748b;
}

.spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #f1f5f9;
  border-top-color: #ef4444;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* ==========================================================================
   MODAL CREATE / EDIT VOUCHER - PRODUCT GRADE UI & LIVE PREVIEW
   ========================================================================== */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(15, 23, 42, 0.55);
  backdrop-filter: blur(5px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  padding: 1.25rem;
}

.modal-card.modal-large-voucher {
  background: #ffffff;
  border-radius: 20px;
  width: 100%;
  max-width: 980px;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 25px 50px -12px rgba(15, 23, 42, 0.25);
  overflow: hidden;
  animation: modalScaleIn 0.2s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes modalScaleIn {
  from { opacity: 0; transform: scale(0.96); }
  to { opacity: 1; transform: scale(1); }
}

.modal-header {
  padding: 1.25rem 1.75rem;
  border-bottom: 1px solid #f1f5f9;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(to right, #ffffff, #fafafa);
  flex-shrink: 0;
}

.modal-header-title-group {
  display: flex;
  align-items: center;
  gap: 0.85rem;
}

.modal-icon-badge {
  font-size: 1.75rem;
  background: #fee2e2;
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
}

.modal-title {
  font-size: 1.2rem;
  font-weight: 800;
  color: #0f172a;
  margin: 0;
}

.modal-subtitle {
  font-size: 0.825rem;
  color: #64748b;
  margin: 2px 0 0 0;
}

.close-modal-btn {
  background: #f1f5f9;
  border: none;
  font-size: 1.5rem;
  color: #64748b;
  width: 34px;
  height: 34px;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.15s ease;
}

.close-modal-btn:hover {
  background: #fee2e2;
  color: #ef4444;
}

.voucher-form-container {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

.modal-body-scrollable {
  padding: 1.5rem 1.75rem;
  overflow-y: auto;
  flex: 1;
  min-height: 0;
  background-color: #f8fafc;
}

.modal-error-banner {
  background-color: #fef2f2;
  border: 1px solid #fca5a5;
  color: #b91c1c;
  padding: 0.75rem 1rem;
  border-radius: 10px;
  font-size: 0.875rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 1.25rem;
}

.close-error-btn {
  background: none;
  border: none;
  font-size: 1.25rem;
  color: #b91c1c;
  cursor: pointer;
}

.voucher-modal-layout {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 1.5rem;
  align-items: start;
}

@media (max-width: 860px) {
  .voucher-modal-layout {
    grid-template-columns: 1fr;
  }
}

.voucher-form-left {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.form-section-card {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  padding: 1.25rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.03);
}

.section-card-header {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  margin-bottom: 1rem;
  padding-bottom: 0.6rem;
  border-bottom: 1px solid #f1f5f9;
}

.section-num {
  background: #fee2e2;
  color: #ef4444;
  font-weight: 800;
  font-size: 0.75rem;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.section-heading {
  font-size: 0.95rem;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.form-grid-2 {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.9rem;
}

.span-2 {
  grid-column: span 2;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.label-row-with-action {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-label {
  font-size: 0.825rem;
  font-weight: 600;
  color: #475569;
}

.form-label.required::after {
  content: " *";
  color: #ef4444;
}

.btn-gen-code {
  background: none;
  border: none;
  color: #2563eb;
  font-size: 0.78rem;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
}

.btn-gen-code:hover {
  text-decoration: underline;
}

.form-input, .form-select {
  width: 100%;
  padding: 0.6rem 0.85rem;
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  font-size: 0.9rem;
  color: #1e293b;
  background-color: #ffffff;
  outline: none;
  transition: all 0.15s ease;
  box-sizing: border-box;
}

.form-input:focus, .form-select:focus {
  border-color: #ef4444;
  box-shadow: 0 0 0 3px rgba(239, 68, 68, 0.12);
}

.form-input:disabled {
  background-color: #f8fafc;
  color: #94a3b8;
  cursor: not-allowed;
}

.code-input {
  letter-spacing: 0.05em;
  color: #b91c1c;
}

.input-unit-group {
  position: relative;
  display: flex;
  align-items: center;
}

.input-unit-group .form-input {
  padding-right: 2.75rem;
}

.unit-addon {
  position: absolute;
  right: 0.85rem;
  font-size: 0.825rem;
  font-weight: 700;
  color: #94a3b8;
  pointer-events: none;
}

.toggle-status-card {
  display: flex;
  align-items: center;
  gap: 0.85rem;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  padding: 0.75rem 1rem;
  border-radius: 10px;
  cursor: pointer;
  user-select: none;
}

.toggle-status-card input {
  display: none;
}

.switch-ui {
  width: 40px;
  height: 22px;
  background: #cbd5e1;
  border-radius: 9999px;
  position: relative;
  transition: background 0.2s;
  flex-shrink: 0;
}

.switch-ui::after {
  content: "";
  position: absolute;
  top: 2px;
  left: 2px;
  width: 18px;
  height: 18px;
  background: #ffffff;
  border-radius: 50%;
  transition: transform 0.2s;
}

.toggle-status-card input:checked + .switch-ui {
  background: #10b981;
}

.toggle-status-card input:checked + .switch-ui::after {
  transform: translateX(18px);
}

.toggle-status-text {
  display: flex;
  flex-direction: column;
}

.toggle-status-text strong {
  font-size: 0.85rem;
  color: #0f172a;
}

.toggle-status-text small {
  font-size: 0.75rem;
  color: #64748b;
}

/* Right Column: Live Ticket Preview */
.voucher-preview-right {
  position: sticky;
  top: 0;
}

.preview-sticky-box {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  padding: 1.25rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.04);
}

.preview-box-header {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  margin-bottom: 1rem;
}

.preview-box-header h5 {
  font-size: 0.8rem;
  font-weight: 800;
  color: #64748b;
  letter-spacing: 0.05em;
  margin: 0;
}

.voucher-ticket-card-live {
  background: linear-gradient(135deg, #ffffff 0%, #fff1f2 100%);
  border: 1.5px dashed #fca5a5;
  border-radius: 16px;
  padding: 1.25rem;
  box-shadow: 0 8px 20px -4px rgba(239, 68, 68, 0.12);
  position: relative;
  overflow: hidden;
}

.ticket-live-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.75rem;
}

.ticket-live-badge {
  font-size: 0.68rem;
  font-weight: 800;
  padding: 0.2rem 0.5rem;
  border-radius: 6px;
  letter-spacing: 0.04em;
}

.ticket-live-badge.badge-cash {
  background: #dcfce7;
  color: #15803d;
}

.ticket-live-badge.badge-percent {
  background: #fee2e2;
  color: #b91c1c;
}

.ticket-live-tier {
  font-size: 0.72rem;
  font-weight: 700;
  color: #4338ca;
}

.ticket-live-main {
  text-align: center;
  margin: 0.5rem 0;
}

.ticket-live-discount {
  font-size: 1.85rem;
  font-weight: 900;
  color: #ef4444;
  line-height: 1.1;
  text-shadow: 0 2px 4px rgba(239, 68, 68, 0.15);
}

.ticket-live-code {
  display: inline-block;
  font-size: 0.85rem;
  font-weight: 800;
  color: #0f172a;
  background: #ffffff;
  border: 1px solid #e2e8f0;
  padding: 0.2rem 0.75rem;
  border-radius: 8px;
  margin: 0.4rem 0;
  letter-spacing: 0.08em;
}

.ticket-live-name {
  font-size: 0.825rem;
  font-weight: 600;
  color: #475569;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ticket-sawtooth-divider {
  position: relative;
  margin: 1rem -1.25rem;
  display: flex;
  align-items: center;
}

.sawtooth-circle {
  width: 16px;
  height: 16px;
  background-color: #f8fafc;
  border-radius: 50%;
  position: absolute;
}

.sawtooth-circle.left {
  left: -8px;
}

.sawtooth-circle.right {
  right: -8px;
}

.sawtooth-line {
  width: 100%;
  border-bottom: 1.5px dashed #cbd5e1;
}

.ticket-live-details {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  font-size: 0.8rem;
}

.t-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.t-label {
  color: #64748b;
}

.t-val {
  font-weight: 700;
  color: #0f172a;
}

.ticket-live-status-bar {
  margin-top: 0.9rem;
  padding-top: 0.5rem;
  border-top: 1px solid #f1f5f9;
  text-align: center;
  font-size: 0.72rem;
  font-weight: 800;
  letter-spacing: 0.05em;
}

.ticket-live-status-bar.status-active {
  color: #059669;
}

.ticket-live-status-bar.status-inactive {
  color: #94a3b8;
}

/* Modal Footer */
.modal-footer {
  padding: 1rem 1.75rem;
  border-top: 1px solid #f1f5f9;
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  background-color: #ffffff;
  flex-shrink: 0;
}

.btn-modal-cancel {
  padding: 0.6rem 1.25rem;
  border-radius: 10px;
  border: 1px solid #cbd5e1;
  background: #ffffff;
  color: #475569;
  font-weight: 600;
  font-size: 0.875rem;
  cursor: pointer;
  transition: all 0.15s ease;
}

.btn-modal-cancel:hover {
  background: #f8fafc;
  border-color: #94a3b8;
}

.btn-modal-submit {
  padding: 0.6rem 1.5rem;
  border-radius: 10px;
  border: none;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: #ffffff;
  font-weight: 700;
  font-size: 0.875rem;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.25);
  transition: all 0.15s ease;
}

.btn-modal-submit:hover:not(:disabled) {
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  transform: translateY(-1px);
}

.btn-modal-submit:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

/* Tier Pills */
.tier-pill {
  display: inline-block;
  padding: 0.2rem 0.55rem;
  border-radius: 9999px;
  font-size: 0.72rem;
  font-weight: 700;
  white-space: nowrap;
}

.tier-pill-all {
  background: #f1f5f9;
  color: #475569;
  border: 1px solid #cbd5e1;
}

.tier-pill-silver {
  background: #f8fafc;
  color: #334155;
  border: 1px solid #94a3b8;
}

.tier-pill-gold {
  background: #fef08a;
  color: #854d0e;
  border: 1px solid #facc15;
}

.tier-pill-diamond {
  background: linear-gradient(135deg, #e0e7ff 0%, #ddd6fe 100%);
  color: #4338ca;
  border: 1px solid #a5b4fc;
}
</style>
