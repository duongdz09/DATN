<template>
  <AdminLayout>
    <div class="admin-customers-page">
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
                placeholder="Tìm theo tên đăng nhập, họ tên, email, SĐT..." 
                class="form-control input-with-icon"
              />
            </div>
          </div>

          <!-- Select Trạng thái -->
          <div class="filter-item min-w-160">
            <div class="select-wrapper">
              <select v-model="filters.active" @change="handleFilterChange" class="form-control select-control">
                <option :value="null">Tất cả trạng thái</option>
                <option :value="true">Hoạt động</option>
                <option :value="false">Ngừng hoạt động</option>
              </select>
            </div>
          </div>

          <!-- Select Hạng thành viên -->
          <div class="filter-item min-w-160">
            <div class="select-wrapper">
              <select v-model="filters.hangThanhVien" @change="handleFilterChange" class="form-control select-control">
                <option value="">Tất cả hạng thành viên</option>
                <option value="BRONZE">🟤 Hạng Đồng (BRONZE)</option>
                <option value="SILVER">🥈 Hạng Bạc (SILVER)</option>
                <option value="GOLD">🥇 Hạng Vàng (GOLD)</option>
                <option value="DIAMOND">💎 Kim Cương (DIAMOND)</option>
              </select>
            </div>
          </div>

          <!-- Filter Action Buttons -->
          <div class="filter-actions-group">
            <button type="button" @click="openPolicyModal" class="btn btn-outline-purple btn-filter-action" title="Xem chính sách & quy định nâng/duy trì hạng">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon>
              </svg>
              Chính sách Hạng
            </button>

            <button type="button" @click="handleRecalculateRanks" :disabled="recalculatingRanks" class="btn btn-outline-info btn-filter-action" title="Quét và tính toán lại thứ hạng & ngày duy trì">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M21.5 2v6h-6M21.34 15.57a10 10 0 1 1-.57-8.38l5.67-5.67"></path>
              </svg>
              {{ recalculatingRanks ? 'Đang quét...' : 'Đồng bộ hạng' }}
            </button>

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

            <button type="button" @click="openCreateModal" class="btn btn-solid-red btn-filter-action" title="Khởi tạo thông tin khách hàng mới">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                <line x1="12" y1="5" x2="12" y2="19"></line>
                <line x1="5" y1="12" x2="19" y2="12"></line>
              </svg>
              Thêm khách hàng
            </button>
          </div>
        </div>
      </div>

      <!-- Main Customers Panel ("Danh sách khách hàng") -->
      <div class="card-panel table-panel">
        <div class="panel-header-row">
          <div class="card-title-group">
            <span class="panel-icon-svg">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                <circle cx="9" cy="7" r="4"></circle>
                <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
              </svg>
            </span>
            <h2 class="card-title">Danh sách khách hàng</h2>
          </div>
        </div>

        <!-- Table Data Section -->
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải dữ liệu khách hàng...</p>
        </div>

        <div v-else class="table-wrapper">
          <table class="customers-table">
            <thead>
              <tr>
                <th class="col-stt">STT</th>
                <th class="col-avatar">Ảnh</th>
                <th class="col-name">Họ tên</th>
                <th class="col-tier">Hạng TV</th>
                <th class="col-email">Email</th>
                <th class="col-address">Địa chỉ</th>
                <th class="col-phone">Số điện thoại</th>
                <th class="col-status">Trạng thái</th>
                <th class="col-actions text-center">Hành động</th>
              </tr>
            </thead>

            <tbody>
              <tr v-for="(c, index) in customers" :key="c.id" class="customer-row">
                <td class="col-stt-val">{{ pageIndex * pageSize + index + 1 }}</td>
                <td>
                  <div class="avatar-cell">
                    <img v-if="c.anhDaiDien" :src="c.anhDaiDien" alt="Avatar" class="avatar-img" @error="handleAvatarError" />
                    <span v-else class="avatar-placeholder">{{ getInitials(c.hoTen) }}</span>
                  </div>
                </td>
                <td>
                  <div class="customer-name-block">
                    <div class="cust-fullname">{{ c.hoTen || 'Khách lẻ' }}</div>
                    <div class="cust-username">@{{ c.tenDangNhap }}</div>
                  </div>
                </td>
                <td>
                  <span :class="['tier-badge', getRankBadgeClass(c.hangThanhVien)]" :title="'Chiết khấu hạng: ' + (c.chietKhauHang || '0%')">
                    {{ getRankBadgeIcon(c.hangThanhVien) }} {{ c.hangThanhVien || 'BRONZE' }}
                  </span>
                </td>
                <td class="text-muted">{{ c.email }}</td>
                <td class="col-address-val text-sm">
                  {{ c.diaChiMacDinh || getCustomerDefaultAddress(c) }}
                </td>
                <td class="text-muted font-mono">{{ c.soDienThoai || 'Chưa cập nhật' }}</td>
                <td>
                  <span :class="['status-pill', c.trangThaiHoatDong ? 'st-active' : 'st-inactive']">
                    {{ c.trangThaiHoatDong ? 'Hoạt động' : 'Ngừng hoạt động' }}
                  </span>
                </td>
                <td class="col-actions-cell text-center">
                  <div class="actions-group-inline">
                    <!-- Kích hoạt / Khóa tài khoản -->
                    <button 
                      @click="toggleCustomerStatus(c)" 
                      :class="['btn-action-circle', c.trangThaiHoatDong ? 'btn-power-active' : 'btn-power-inactive']" 
                      :title="c.trangThaiHoatDong ? 'Khóa tài khoản này' : 'Kích hoạt tài khoản này'"
                    >
                      <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M18.36 6.64a9 9 0 1 1-12.73 0"></path>
                        <line x1="12" y1="2" x2="12" y2="12"></line>
                      </svg>
                    </button>

                    <!-- Quản lý địa chỉ -->
                    <button @click="openAddressModal(c)" class="btn-action-circle btn-address" title="Quản lý danh sách địa chỉ giao hàng">
                      <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="#2563eb" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
                        <circle cx="12" cy="10" r="3"></circle>
                      </svg>
                    </button>

                    <!-- Xem đơn hàng -->
                    <button @click="viewCustomerOrders(c)" class="btn-action-circle btn-orders" title="Xem lịch sử đơn hàng đã đặt">
                      <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="#8b5cf6" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                        <circle cx="9" cy="21" r="1"></circle>
                        <circle cx="20" cy="21" r="1"></circle>
                        <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"></path>
                      </svg>
                    </button>

                    <!-- Xem chi tiết / Sửa -->
                    <button @click="openDetailModal(c)" class="btn-action-circle btn-detail" title="Xem thông tin chi tiết & chỉnh sửa">
                      <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="#475569" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                        <circle cx="12" cy="12" r="3"></circle>
                      </svg>
                    </button>
                  </div>
                </td>
              </tr>

              <tr v-if="customers.length === 0">
                <td colspan="8" class="empty-row">
                  <div class="empty-state">
                    <span class="empty-icon-svg">
                      <svg viewBox="0 0 24 24" width="40" height="40" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                        <circle cx="9" cy="7" r="4"></circle>
                        <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                        <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
                      </svg>
                    </span>
                    <p>Không tìm thấy khách hàng nào phù hợp với bộ lọc.</p>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <!-- Pagination & Controls Footer -->
          <div class="table-pagination-footer">
            <div class="pagination-left">
              <span class="total-info">Tổng số: <strong>{{ totalElements }}</strong> khách hàng</span>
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

              <button @click="fetchCustomers" class="pg-btn refresh-btn" title="Tải lại dữ liệu">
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
        <button class="fab-btn" @click="fetchCustomers" title="Làm mới danh sách khách hàng">
          <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="#ffffff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
            <circle cx="9" cy="7" r="4"></circle>
            <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
            <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
          </svg>
        </button>
      </div>

      <!-- Modal Thêm / Sửa khách hàng -->
      <div class="modal-overlay" v-if="showCustomerModal" @click.self="closeCustomerModal">
        <div class="modal-card">
          <div class="modal-header">
            <h3>{{ isEditMode ? 'Chỉnh sửa thông tin khách hàng' : 'Thêm mới khách hàng' }}</h3>
            <button class="close-modal-btn" @click="closeCustomerModal">&times;</button>
          </div>
          
          <form @submit.prevent="saveCustomer">
            <div class="modal-body">
              <div class="form-grid">
                <div class="form-group">
                  <label class="form-label required">Họ và tên</label>
                  <input type="text" v-model="customerForm.hoTen" required placeholder="Nhập họ tên khách hàng" class="form-control" />
                </div>

                <div class="form-group">
                  <label class="form-label required">Tên đăng nhập</label>
                  <input type="text" v-model="customerForm.tenDangNhap" required :disabled="isEditMode" placeholder="Nhập tên đăng nhập" class="form-control" />
                </div>

                <div class="form-group">
                  <label class="form-label required">Email</label>
                  <input type="email" v-model="customerForm.email" required placeholder="example@gmail.com" class="form-control" />
                </div>

                <div class="form-group">
                  <label class="form-label">Số điện thoại</label>
                  <input type="text" v-model="customerForm.soDienThoai" placeholder="09xxxxxxxx" class="form-control" />
                </div>

                <div class="form-group" v-if="!isEditMode">
                  <label class="form-label">Mật khẩu</label>
                  <input type="password" v-model="customerForm.matKhau" placeholder="Nhập mật khẩu (Mặc định: 123456)" class="form-control" />
                </div>

                <div class="form-group">
                  <label class="form-label">Đường dẫn ảnh đại diện</label>
                  <input type="text" v-model="customerForm.anhDaiDien" placeholder="https://..." class="form-control" />
                </div>

                <div class="form-group checkbox-group">
                  <label class="form-label">Trạng thái hoạt động</label>
                  <div class="toggle-checkbox-row">
                    <input type="checkbox" v-model="customerForm.trangThaiHoatDong" id="activeStatusCheckbox" />
                    <label for="activeStatusCheckbox" class="font-medium">
                      {{ customerForm.trangThaiHoatDong ? 'Tài khoản đang Hoạt động' : 'Tài khoản bị Khóa / Ngừng hoạt động' }}
                    </label>
                  </div>
                </div>
              </div>
            </div>

            <div class="modal-footer">
              <button type="button" class="btn-modal-cancel" @click="closeCustomerModal">Hủy bỏ</button>
              <button type="submit" class="btn-modal-submit">
                {{ isEditMode ? 'Cập nhật' : 'Lưu khách hàng' }}
              </button>
            </div>
          </form>
        </div>
      </div>

      <!-- Modal Quản lý Địa chỉ -->
      <div class="modal-overlay" v-if="showAddressModal" @click.self="closeAddressModal">
        <div class="modal-card modal-large">
          <div class="modal-header">
            <h3>Quản lý địa chỉ giao hàng - Khách hàng {{ selectedCustomer.hoTen }}</h3>
            <button class="close-modal-btn" @click="closeAddressModal">&times;</button>
          </div>

          <div class="modal-body">
            <div class="address-management-layout">
              <!-- Danh sách địa chỉ hiện tại -->
              <div class="address-list-section">
                <h4 class="section-sub-title">Danh sách địa chỉ của khách hàng</h4>
                
                <div v-if="customerAddresses.length === 0" class="empty-address">
                  <p>Khách hàng chưa có danh sách địa chỉ. Vui lòng thêm mới bên dưới.</p>
                </div>

                <div v-else class="address-cards-stack">
                  <div 
                    v-for="(addr, idx) in customerAddresses" 
                    :key="addr.id || idx" 
                    :class="['address-card-item', { default: addr.isDefault || addr.laMacDinh }]"
                  >
                    <div class="addr-card-header" style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;">
                      <div class="addr-tag-group" style="display: flex; align-items: center; gap: 8px;">
                        <span class="badge-label-addr" style="background-color: #0284c7; color: white; padding: 2px 8px; border-radius: 4px; font-size: 0.72rem; font-weight: bold;">
                          {{ addr.label || addr.tenGoiNho || 'Nhà riêng' }}
                        </span>
                        <span class="addr-name font-bold">{{ addr.receiverName || addr.tenNguoiNhan }}</span>
                        <span class="addr-phone font-mono text-muted">| {{ addr.receiverPhone || addr.soDienThoaiNhan }}</span>
                      </div>
                      <span v-if="addr.isDefault || addr.laMacDinh" class="badge-default-addr">Mặc định</span>
                    </div>

                    <div class="addr-card-body text-sm" style="color: #374151; line-height: 1.4; margin: 4px 0 8px 0;">
                      {{ addr.fullAddress || addr.diaChiDayDu }}
                    </div>

                    <div class="addr-card-footer" style="display: flex; gap: 12px;">
                      <button v-if="!addr.isDefault && !addr.laMacDinh" @click="setDefaultAddress(addr)" class="btn-link-action" style="font-weight: 600;">Đặt làm mặc định</button>
                      <button @click="deleteAddress(addr)" class="btn-link-action text-red">Xóa</button>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Form Thêm địa chỉ mới -->
              <div class="address-form-section">
                <h4 class="section-sub-title">Thêm địa chỉ mới</h4>
                <form @submit.prevent="addNewAddress">
                  <div class="form-group">
                    <label class="form-label">Loại địa chỉ (Tên gợi nhớ)</label>
                    <div style="display: flex; gap: 6px; margin-bottom: 6px;">
                      <button 
                        type="button" 
                        v-for="tag in ['Nhà riêng', 'Văn phòng làm việc', 'Quê quán', 'Khác']" 
                        :key="tag"
                        @click="newAddrForm.label = tag"
                        :style="{
                          padding: '3px 8px',
                          borderRadius: '12px',
                          fontSize: '0.75rem',
                          fontWeight: '600',
                          border: newAddrForm.label === tag ? '1px solid #ef4444' : '1px solid #d1d5db',
                          backgroundColor: newAddrForm.label === tag ? '#fee2e2' : '#ffffff',
                          color: newAddrForm.label === tag ? '#b91c1c' : '#4b5563',
                          cursor: 'pointer'
                        }"
                      >
                        {{ tag }}
                      </button>
                    </div>
                    <input type="text" v-model="newAddrForm.label" placeholder="Ví dụ: Nhà riêng, Công ty..." class="form-control" />
                  </div>

                  <div class="form-group">
                    <label class="form-label required">Tên người nhận</label>
                    <input type="text" v-model="newAddrForm.receiverName" required placeholder="Họ tên người nhận hàng" class="form-control" />
                  </div>

                  <div class="form-group">
                    <label class="form-label required">Số điện thoại nhận</label>
                    <input type="text" v-model="newAddrForm.receiverPhone" required placeholder="09xxxxxxxx" class="form-control" />
                  </div>

                  <div class="form-group">
                    <label class="form-label required">Tỉnh / Thành phố</label>
                    <select v-model="newAddrForm.province" required class="form-control select-control">
                      <option value="">-- Chọn Tỉnh / Thành phố --</option>
                      <option v-for="p in vietnamProvinces" :key="p" :value="p">{{ p }}</option>
                    </select>
                  </div>

                  <div class="form-group">
                    <label class="form-label required">Quận / Huyện</label>
                    <input type="text" v-model="newAddrForm.district" required placeholder="Ví dụ: Quận Cầu Giấy, Huyện Vĩnh Tường" class="form-control" />
                  </div>

                  <div class="form-group">
                    <label class="form-label required">Phường / Xã / Thị trấn</label>
                    <input type="text" v-model="newAddrForm.ward" required placeholder="Ví dụ: Phường Nam Viêm, Thị trấn Tứ Trưng" class="form-control" />
                  </div>

                  <div class="form-group">
                    <label class="form-label required">Địa chỉ chi tiết / Số nhà</label>
                    <input type="text" v-model="newAddrForm.street" required placeholder="Số nhà, tên đường, ngõ ngách..." class="form-control" />
                  </div>

                  <div class="form-group">
                    <label class="checkbox-label">
                      <input type="checkbox" v-model="newAddrForm.isDefault" /> Đặt làm địa chỉ mặc định
                    </label>
                  </div>

                  <button type="submit" class="btn btn-solid-red w-full">Lưu địa chỉ mới</button>
                </form>
              </div>
            </div>
          </div>

          <div class="modal-footer">
            <button type="button" class="btn-modal-cancel" @click="closeAddressModal">Đóng</button>
          </div>
        </div>
      </div>

      <!-- Modal Xem Chi Tiết Khách Hàng -->
      <div class="modal-overlay" v-if="showDetailModal" @click.self="closeDetailModal">
        <div class="modal-card detail-profile-modal-card">
          <div class="modal-header">
            <div class="modal-title-group">
              <span class="modal-title-icon">👤</span>
              <h3>Hồ sơ chi tiết khách hàng #{{ selectedCustomer.id }}</h3>
            </div>
            <button class="close-modal-btn" @click="closeDetailModal">&times;</button>
          </div>

          <div class="modal-body">
            <div class="profile-card-layout">
              <!-- Profile Top Banner -->
              <div class="profile-header-center">
                <div class="profile-avatar-large">
                  <img v-if="selectedCustomer.anhDaiDien" :src="selectedCustomer.anhDaiDien" alt="Avatar" />
                  <span v-else class="avatar-placeholder-large">{{ getInitials(selectedCustomer.hoTen) }}</span>
                </div>
                <div class="profile-title-block">
                  <h4 class="profile-fullname">{{ selectedCustomer.hoTen }}</h4>
                  <div class="profile-sub-badges">
                    <span class="profile-username">@{{ selectedCustomer.tenDangNhap }}</span>
                    <span :class="['tier-badge-large', getRankBadgeClass(selectedCustomer.hangThanhVien)]">
                      {{ getRankBadgeIcon(selectedCustomer.hangThanhVien) }} Hạng {{ selectedCustomer.hangThanhVien || 'BRONZE' }} (Giảm {{ selectedCustomer.chietKhauHang || '0%' }})
                    </span>
                  </div>
                </div>
              </div>

              <!-- Loyalty KPI Stat Cards -->
              <div class="loyalty-stats-grid">
                <div class="loyalty-stat-card card-spend">
                  <div class="stat-icon">💰</div>
                  <div class="stat-content">
                    <span class="stat-label">Tổng chi tiêu hoàn thành</span>
                    <span class="stat-value text-emerald-600">{{ formatPrice(selectedCustomer.tongChiTieu || 0) }}</span>
                  </div>
                </div>

                <div class="loyalty-stat-card card-orders">
                  <div class="stat-icon">📦</div>
                  <div class="stat-content">
                    <span class="stat-label">Đơn hàng thành công</span>
                    <span class="stat-value text-indigo-600">{{ selectedCustomer.soDonHang || 0 }} đơn</span>
                  </div>
                </div>

                <div class="loyalty-stat-card card-points">
                  <div class="stat-icon">🎁</div>
                  <div class="stat-content">
                    <span class="stat-label">Điểm tích lũy hiện có</span>
                    <span class="stat-value text-amber-600">{{ selectedCustomer.diemTichLuy || 0 }} điểm</span>
                  </div>
                </div>
              </div>

              <!-- Section: Tiến trình thăng hạng -->
              <div class="profile-section-box">
                <div class="section-box-header">
                  <span class="section-box-icon">🚀</span>
                  <h5>Tiến trình nâng hạng thành viên</h5>
                </div>
                
                <div v-if="selectedCustomer.hangTiepTheo" class="upgrade-progress-wrapper">
                  <div class="progress-info-row">
                    <span>Mục tiêu lên hạng <strong>{{ selectedCustomer.hangTiepTheo }}</strong></span>
                    <span class="progress-percent-badge">{{ selectedCustomer.tiLeTienTrinh || 0 }}%</span>
                  </div>
                  <div class="progress-bar-track">
                    <div class="progress-bar-fill" :style="{ width: (selectedCustomer.tiLeTienTrinh || 0) + '%' }"></div>
                  </div>
                  <div class="progress-desc-row">
                    <span>Cần tích lũy thêm: <strong>{{ formatPrice(selectedCustomer.tienCanDeLenHang || 0) }}</strong></span>
                    <span>Và tối thiểu: <strong>{{ selectedCustomer.donCanDeLenHang || 0 }} đơn hàng</strong> nữa</span>
                  </div>
                </div>

                <div v-else class="max-tier-banner">
                  👑 Khách hàng đã đạt hạng thành viên cao nhất (<strong>KIM CƯƠNG / DIAMOND</strong>) với đặc quyền chiết khấu 10% trên mọi đơn hàng!
                </div>
              </div>

              <!-- Section: Duy trì hạng & Cảnh báo -->
              <div class="profile-section-box">
                <div class="section-box-header">
                  <span class="section-box-icon">⏳</span>
                  <h5>Tình trạng duy trì hạng (Chu kỳ 60 ngày)</h5>
                </div>

                <div class="maintenance-grid">
                  <div class="m-item">
                    <span class="m-lbl">Đơn mua gần nhất:</span>
                    <span class="m-val">{{ selectedCustomer.ngayMuaGanNhat ? formatDateTime(selectedCustomer.ngayMuaGanNhat) : 'Chưa có đơn hoàn thành' }}</span>
                  </div>
                  <div class="m-item">
                    <span class="m-lbl">Thời gian chưa mua:</span>
                    <span class="m-val font-semibold">{{ selectedCustomer.soNgayChuaMua || 0 }} ngày qua</span>
                  </div>
                  <div class="m-item" v-if="selectedCustomer.hanDuyTriHang">
                    <span class="m-lbl">Hạn duy trì hạng:</span>
                    <span class="m-val font-semibold text-rose-600">{{ formatDateTime(selectedCustomer.hanDuyTriHang) }}</span>
                  </div>
                </div>

                <div v-if="selectedCustomer.canhBaoGiamHang" class="downgrade-warning-box">
                  ⚠️ <strong>Cảnh báo nguy cơ hạ hạng:</strong> Khách hàng đã {{ selectedCustomer.soNgayChuaMua }} ngày chưa phát sinh đơn hàng mới. Nếu vượt quá <strong>60 ngày</strong>, hệ thống sẽ tự động hạ 1 bậc hạng thành viên!
                </div>
                <div v-else-if="selectedCustomer.hangThanhVien !== 'BRONZE'" class="downgrade-safe-box">
                  ✅ <strong>Hợp lệ:</strong> Khách hàng đang trong chu kỳ mua hàng an toàn để duy trì hạng {{ selectedCustomer.hangThanhVien }}.
                </div>
              </div>

              <!-- Section: Voucher ưu đãi độc quyền -->
              <div class="profile-section-box">
                <div class="section-box-header">
                  <span class="section-box-icon">🎟️</span>
                  <h5>Voucher ưu đãi độc quyền dành cho khách hàng</h5>
                </div>

                <div v-if="loadingExclusiveVouchers" class="text-center py-2 text-muted">
                  Đang tải danh sách voucher ưu đãi...
                </div>
                <div v-else-if="exclusiveVouchers.length > 0" class="exclusive-vouchers-grid">
                  <div v-for="v in exclusiveVouchers" :key="v.id" class="exclusive-voucher-card">
                    <div class="v-card-top">
                      <span class="v-code font-mono">{{ v.maVoucher }}</span>
                      <span class="v-tier-tag">{{ v.hangThanhVienApDung || 'ALL' }}</span>
                    </div>
                    <div class="v-name">{{ v.tenVoucher }}</div>
                    <div class="v-discount text-rose-600 font-bold">
                      {{ v.loaiVoucher === 1 ? 'Giảm ' + formatPrice(v.giaTriGiam) : 'Giảm ' + v.giaTriGiam + '%' }}
                    </div>
                    <div class="v-footer">
                      <span class="v-min">Đơn từ: {{ formatPrice(v.donToiThieu) }}</span>
                      <button type="button" @click="copyVoucherCode(v.maVoucher)" class="btn-copy-code" title="Sao chép mã voucher">Copy mã 📋</button>
                    </div>
                  </div>
                </div>
                <div v-else class="empty-voucher-text">
                  Hiện chưa có mã voucher ưu đãi khả dụng cho hạng này.
                </div>
              </div>

              <!-- General Info -->
              <div class="profile-details-grid">
                <div class="p-row">
                  <span class="p-lbl">Email:</span>
                  <span class="p-val font-semibold">{{ selectedCustomer.email }}</span>
                </div>

                <div class="p-row">
                  <span class="p-lbl">Số điện thoại:</span>
                  <span class="p-val font-mono">{{ selectedCustomer.soDienThoai || 'Chưa cập nhật' }}</span>
                </div>

                <div class="p-row">
                  <span class="p-lbl">Địa chỉ mặc định:</span>
                  <span class="p-val text-sm">{{ selectedCustomer.diaChiMacDinh || getCustomerDefaultAddress(selectedCustomer) }}</span>
                </div>

                <div class="p-row">
                  <span class="p-lbl">Trạng thái tài khoản:</span>
                  <span :class="['status-pill', selectedCustomer.trangThaiHoatDong ? 'st-active' : 'st-inactive']">
                    {{ selectedCustomer.trangThaiHoatDong ? 'Hoạt động' : 'Ngừng hoạt động' }}
                  </span>
                </div>

                <div class="p-row" v-if="selectedCustomer.ngayTao">
                  <span class="p-lbl">Ngày gia nhập:</span>
                  <span class="p-val text-muted text-sm">{{ formatDateTime(selectedCustomer.ngayTao) }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="modal-footer">
            <button type="button" class="btn-modal-cancel" @click="closeDetailModal">Đóng</button>
            <button type="button" class="btn-modal-submit" @click="openEditFromDetail">Chỉnh sửa thông tin ✏️</button>
          </div>
        </div>
      </div>

      <!-- Modal Chính Sách & Quy Định Hạng Thành Viên -->
      <div class="modal-overlay" v-if="showPolicyModal" @click.self="closePolicyModal">
        <div class="modal-card policy-modal-card">
          <div class="modal-header">
            <div class="modal-title-group">
              <span class="modal-title-icon">💎</span>
              <h3>Chính Sách & Quy Định Hạng Thành Viên GOFIT</h3>
            </div>
            <button class="close-modal-btn" @click="closePolicyModal">&times;</button>
          </div>

          <div class="modal-body">
            <div class="policy-overview-banner">
              <p>Hệ thống xếp hạng thành viên GOFIT tự động đánh giá quyền lợi khách hàng dựa trên <strong>tiêu chí kép: Tổng chi tiêu tích lũy + Số lượng đơn hàng thành công</strong> kết hợp chu kỳ duy trì <strong>60 ngày</strong> để đảm bảo sự gắn kết năng động.</p>
            </div>

            <div class="policy-table-wrapper">
              <table class="policy-matrix-table">
                <thead>
                  <tr>
                    <th>Hạng Thành Viên</th>
                    <th>Điều Kiện Thăng Hạng</th>
                    <th>Quyền Lợi Giảm Giá</th>
                    <th>Điều Kiện Duy Trì Hạng</th>
                    <th>Quy Tắc Hạ Hạng</th>
                  </tr>
                </thead>
                <tbody>
                  <tr>
                    <td>
                      <span class="tier-badge tier-bronze">🟤 ĐỒNG (BRONZE)</span>
                    </td>
                    <td>Mặc định khi đăng ký (0đ, 0 đơn)</td>
                    <td>Tích điểm chuẩn (100k = 1 điểm)</td>
                    <td>Vĩnh viễn (Hạng sàn)</td>
                    <td>Không áp dụng hạ hạng</td>
                  </tr>
                  <tr>
                    <td>
                      <span class="tier-badge tier-silver">🥈 BẠC (SILVER)</span>
                    </td>
                    <td><strong>≥ 2.000.000đ</strong> VÀ <strong>≥ 2 đơn hàng</strong></td>
                    <td><strong class="text-rose-600">Giảm 2%</strong> trên mọi đơn + Mở khóa voucher Bạc</td>
                    <td>Phát sinh ít nhất 1 đơn trong <strong>60 ngày</strong></td>
                    <td>Quá 60 ngày không mua hàng → Hạ xuống <strong>ĐỒNG</strong></td>
                  </tr>
                  <tr>
                    <td>
                      <span class="tier-badge tier-gold">🥇 VÀNG (GOLD)</span>
                    </td>
                    <td><strong>≥ 6.000.000đ</strong> VÀ <strong>≥ 4 đơn hàng</strong></td>
                    <td><strong class="text-rose-600">Giảm 5%</strong> trên mọi đơn + Mở khóa voucher Vàng</td>
                    <td>Phát sinh ít nhất 1 đơn trong <strong>60 ngày</strong></td>
                    <td>Quá 60 ngày không mua hàng → Hạ xuống <strong>BẠC</strong></td>
                  </tr>
                  <tr>
                    <td>
                      <span class="tier-badge tier-diamond">💎 KIM CƯƠNG (DIAMOND)</span>
                    </td>
                    <td><strong>≥ 15.000.000đ</strong> VÀ <strong>≥ 8 đơn hàng</strong></td>
                    <td><strong class="text-rose-600">Giảm 10%</strong> trên mọi đơn + Mở toàn bộ voucher VIP</td>
                    <td>Phát sinh ít nhất 1 đơn trong <strong>60 ngày</strong></td>
                    <td>Quá 60 ngày không mua hàng → Hạ xuống <strong>VÀNG</strong></td>
                  </tr>
                </tbody>
              </table>
            </div>

            <div class="policy-note-card">
              <h6>📌 Lưu ý quan trọng về chu kỳ xét hạng:</h6>
              <ul>
                <li><strong>Nâng hạng ngay tức thì:</strong> Khi khách hàng hoàn tất thanh toán đơn hàng đạt đủ 2 điều kiện (chi tiêu & số đơn), hệ thống sẽ nâng hạng và áp dụng chiết khấu ngay cho các đơn tiếp theo.</li>
                <li><strong>Cảnh báo duy trì:</strong> Trước khi hết hạn 15 ngày (tức từ ngày 45 trở đi không mua hàng), hệ thống sẽ hiển thị cảnh báo nguy cơ hạ hạng.</li>
                <li><strong>Hạ 1 bậc có thể phục hồi:</strong> Khi khách hàng phát sinh đơn hàng mới, hệ thống sẽ tính lại ngay tổng tích lũy để thăng hạng trở lại.</li>
              </ul>
            </div>
          </div>

          <div class="modal-footer">
            <button type="button" class="btn-modal-cancel" @click="closePolicyModal">Đóng</button>
            <button type="button" class="btn-modal-submit" @click="handleRecalculateRanks">Quét & Đồng bộ Hạng ngay 🔄</button>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue';
import { useRouter } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import * as customerService from '../services/customerService';
import { formatDateTime, formatPrice } from '../utils/format';
import * as XLSX from 'xlsx';

const router = useRouter();

const customers = ref([]);
const totalPages = ref(0);
const totalElements = ref(0);
const pageIndex = ref(0);
const pageSize = ref(10);
const loading = ref(true);
const recalculatingRanks = ref(false);

const filters = ref({
  keyword: '',
  active: null,
  hangThanhVien: ''
});

// Modal control state
const showCustomerModal = ref(false);
const isEditMode = ref(false);
const customerForm = ref({
  id: null,
  hoTen: '',
  tenDangNhap: '',
  email: '',
  soDienThoai: '',
  matKhau: '',
  anhDaiDien: '',
  diemTichLuy: 0,
  hangThanhVien: 'BRONZE',
  trangThaiHoatDong: true
});

const showAddressModal = ref(false);
const selectedCustomer = ref({});
const customerAddresses = ref([]);
const newAddrForm = ref({
  label: 'Nhà riêng',
  receiverName: '',
  receiverPhone: '',
  province: '',
  district: '',
  ward: '',
  street: '',
  isDefault: false
});

const showDetailModal = ref(false);
const showPolicyModal = ref(false);
const exclusiveVouchers = ref([]);
const loadingExclusiveVouchers = ref(false);

const apiProvinces = ref([]);

async function loadProvincesFromApi() {
  try {
    const res = await fetch('https://provinces.open-api.vn/api/v2/p/');
    const data = await res.json();
    if (Array.isArray(data) && data.length > 0) {
      apiProvinces.value = data.map(p => p.name);
    }
  } catch (err) {
    console.error('Lỗi tải danh mục Tỉnh Thành từ API:', err);
  }
}

const vietnamProvinces = computed(() => {
  if (apiProvinces.value.length > 0) {
    return apiProvinces.value;
  }
  return [
    'Hà Nội', 'TP. Hồ Chí Minh', 'Đà Nẵng', 'Hải Phòng', 'Cần Thơ', 
    'An Giang', 'Bà Rịa - Vũng Tàu', 'Bắc Giang', 'Bắc Kạn', 'Bạc Liêu', 
    'Bắc Ninh', 'Bến Tre', 'Bình Định', 'Bình Dương', 'Bình Phước', 
    'Bình Thuận', 'Cà Mau', 'Cao Bằng', 'Đắk Lắk', 'Đắk Nông', 
    'Điện Biên', 'Đồng Nai', 'Đồng Tháp', 'Gia Lai', 'Hà Giang', 
    'Hà Nam', 'Hà Tĩnh', 'Hải Dương', 'Hậu Giang', 'Hòa Bình', 
    'Hưng Yên', 'Khánh Hòa', 'Kiên Giang', 'Kon Tum', 'Lai Châu', 
    'Lâm Đồng', 'Lạng Sơn', 'Lào Cai', 'Long An', 'Nam Định', 
    'Nghệ An', 'Ninh Bình', 'Ninh Thuận', 'Phú Thọ', 'Phú Yên', 
    'Quảng Bình', 'Quảng Nam', 'Quảng Ngãi', 'Quảng Ninh', 'Quảng Trị', 
    'Sóc Trăng', 'Sơn La', 'Tây Ninh', 'Thái Bình', 'Thái Nguyên', 
    'Thanh Hóa', 'Thừa Thiên Huế', 'Tiền Giang', 'Trà Vinh', 'Tuyên Quang', 
    'Vĩnh Long', 'Vĩnh Phúc', 'Yên Bái'
  ];
});

let searchTimeout = null;
let adminDataBcChannel = null;

onMounted(() => {
  loadProvincesFromApi();
  try {
    adminDataBcChannel = new BroadcastChannel('admin_data_channel');
    adminDataBcChannel.onmessage = async (event) => {
      if (event.data.type === 'CUSTOMER_UPDATED' || event.data.type === 'ORDER_UPDATED') {
        await fetchCustomers();
      }
    };
  } catch (err) {
    console.error('Lỗi khởi tạo BroadcastChannel:', err);
  }

  fetchCustomers();
});

onBeforeUnmount(() => {
  if (adminDataBcChannel) {
    adminDataBcChannel.close();
  }
});

function getInitials(name) {
  if (!name) return 'KH';
  const parts = name.trim().split(' ');
  if (parts.length === 1) return parts[0].substring(0, 2).toUpperCase();
  return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
}

function handleAvatarError(e) {
  e.target.style.display = 'none';
}

function getCustomerDefaultAddress(cust) {
  if (!cust) return 'Chưa cập nhật địa chỉ';
  if (cust.diaChiMacDinh && cust.diaChiMacDinh !== 'Chưa cập nhật địa chỉ') return cust.diaChiMacDinh;
  if (cust.danhSachDiaChi && cust.danhSachDiaChi.length > 0) {
    const def = cust.danhSachDiaChi.find(a => a.isDefault || a.laMacDinh) || cust.danhSachDiaChi[0];
    if (def) return def.fullAddress || def.diaChiDayDu;
  }
  return 'Chưa cập nhật địa chỉ';
}

function buildQueryParams() {
  const params = {
    page: pageIndex.value,
    size: pageSize.value
  };

  if (filters.value.keyword && filters.value.keyword.trim()) {
    params.keyword = filters.value.keyword.trim();
  }
  if (filters.value.active !== null) {
    params.active = filters.value.active;
  }
  if (filters.value.hangThanhVien && filters.value.hangThanhVien.trim()) {
    params.hangThanhVien = filters.value.hangThanhVien.trim();
  }

  return params;
}

async function fetchCustomers() {
  loading.value = true;
  try {
    const params = buildQueryParams();
    const response = await customerService.getCustomers(params);
    const resData = response.data || response.value || response;

    customers.value = resData.content || [];
    totalPages.value = resData.totalPages || 0;
    totalElements.value = resData.totalElements || 0;
  } catch (error) {
    console.error('Lỗi nạp danh sách khách hàng:', error);
  } finally {
    loading.value = false;
  }
}

function handleSearch() {
  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    pageIndex.value = 0;
    fetchCustomers();
  }, 400);
}

function handleFilterChange() {
  pageIndex.value = 0;
  fetchCustomers();
}

function resetFilters() {
  filters.value.keyword = '';
  filters.value.active = null;
  filters.value.hangThanhVien = '';
  pageIndex.value = 0;
  fetchCustomers();
}

function handlePageSizeChange() {
  pageIndex.value = 0;
  fetchCustomers();
}

function goToPage(pIdx) {
  if (pIdx < 0 || pIdx >= totalPages.value) return;
  pageIndex.value = pIdx;
  fetchCustomers();
}

// Toggle Customer Status
async function toggleCustomerStatus(cust) {
  const newStatus = !cust.trangThaiHoatDong;
  const actionText = newStatus ? 'KÍCH HOẠT' : 'KHÓA / NGỪNG HOẠT ĐỘNG';

  if (!confirm(`Bạn có chắc chắn muốn ${actionText} tài khoản khách hàng "${cust.hoTen}" không?`)) {
    return;
  }

  try {
    const updatePayload = {
      hoTen: cust.hoTen,
      tenDangNhap: cust.tenDangNhap,
      email: cust.email,
      soDienThoai: cust.soDienThoai,
      anhDaiDien: cust.anhDaiDien,
      diemTichLuy: cust.diemTichLuy,
      trangThaiHoatDong: newStatus
    };

    await customerService.updateCustomer(cust.id, updatePayload);
    cust.trangThaiHoatDong = newStatus;

    if (adminDataBcChannel) {
      adminDataBcChannel.postMessage({
        type: 'CUSTOMER_UPDATED',
        id: cust.id,
        tenDangNhap: cust.tenDangNhap,
        trangThaiHoatDong: newStatus
      });
    }
  } catch (error) {
    console.error('Lỗi chuyển đổi trạng thái khách hàng:', error);
    alert('Không thể cập nhật trạng thái tài khoản khách hàng.');
  }
}

// Create / Edit Modal logic
function openCreateModal() {
  isEditMode.value = false;
  customerForm.value = {
    id: null,
    hoTen: '',
    tenDangNhap: '',
    email: '',
    soDienThoai: '',
    matKhau: '123456',
    anhDaiDien: '',
    diemTichLuy: 0,
    trangThaiHoatDong: true
  };
  showCustomerModal.value = true;
}

function openEditModal(cust) {
  isEditMode.value = true;
  customerForm.value = {
    id: cust.id,
    hoTen: cust.hoTen,
    tenDangNhap: cust.tenDangNhap,
    email: cust.email,
    soDienThoai: cust.soDienThoai,
    matKhau: '',
    anhDaiDien: cust.anhDaiDien,
    diemTichLuy: cust.diemTichLuy,
    trangThaiHoatDong: cust.trangThaiHoatDong
  };
  showCustomerModal.value = true;
}

function closeCustomerModal() {
  showCustomerModal.value = false;
}

async function saveCustomer() {
  try {
    if (isEditMode.value) {
      await customerService.updateCustomer(customerForm.value.id, customerForm.value);
      if (adminDataBcChannel) {
        adminDataBcChannel.postMessage({
          type: 'CUSTOMER_UPDATED',
          id: customerForm.value.id,
          tenDangNhap: customerForm.value.tenDangNhap,
          trangThaiHoatDong: customerForm.value.trangThaiHoatDong
        });
      }
      alert('Cập nhật thông tin khách hàng thành công!');
    } else {
      await customerService.createCustomer(customerForm.value);
      alert('Thêm khách hàng mới thành công!');
    }

    closeCustomerModal();
    fetchCustomers();
  } catch (error) {
    console.error('Lỗi khi lưu khách hàng:', error);
    alert(error.response?.data?.message || 'Không thể lưu thông tin khách hàng.');
  }
}

// Address Management Modal Logic
async function fetchCustomerAddresses(customerId) {
  if (!customerId) return;
  try {
    const res = await customerService.getCustomerAddresses(customerId);
    const data = res.data || res.value || res || [];
    customerAddresses.value = Array.isArray(data) ? data : [];
  } catch (e) {
    console.error('Lỗi khi tải danh sách địa chỉ khách hàng:', e);
    customerAddresses.value = [];
  }
}

async function openAddressModal(cust) {
  selectedCustomer.value = cust;
  
  if (cust.danhSachDiaChi && Array.isArray(cust.danhSachDiaChi) && cust.danhSachDiaChi.length > 0) {
    customerAddresses.value = [...cust.danhSachDiaChi];
  } else {
    customerAddresses.value = [];
  }

  await fetchCustomerAddresses(cust.id);

  if (customerAddresses.value.length === 0 && cust.diaChiMacDinh && cust.diaChiMacDinh !== 'Chưa cập nhật địa chỉ') {
    customerAddresses.value.push({
      label: 'Địa chỉ giao hàng',
      receiverName: cust.hoTen || '',
      receiverPhone: cust.soDienThoai || '',
      fullAddress: cust.diaChiMacDinh,
      isDefault: true
    });
  }

  newAddrForm.value = {
    label: 'Nhà riêng',
    receiverName: cust.hoTen || '',
    receiverPhone: cust.soDienThoai || '',
    province: '',
    district: '',
    ward: '',
    street: '',
    isDefault: customerAddresses.value.length === 0
  };

  showAddressModal.value = true;
}

function closeAddressModal() {
  showAddressModal.value = false;
}

async function addNewAddress() {
  const fullAddrStr = `${newAddrForm.value.street}, ${newAddrForm.value.ward}, ${newAddrForm.value.district}, ${newAddrForm.value.province}`;
  
  const payload = {
    tenNguoiNhan: newAddrForm.value.receiverName,
    soDienThoaiNhan: newAddrForm.value.receiverPhone,
    tinhThanhPho: newAddrForm.value.province,
    quanHuyen: newAddrForm.value.district,
    phuongXa: newAddrForm.value.ward,
    diaChiChiTiet: newAddrForm.value.street,
    diaChiDayDu: fullAddrStr,
    tenGoiNho: newAddrForm.value.label || 'Nhà riêng',
    laMacDinh: newAddrForm.value.isDefault || customerAddresses.value.length === 0
  };

  try {
    await customerService.createCustomerAddress(selectedCustomer.value.id, payload);
    await fetchCustomerAddresses(selectedCustomer.value.id);
    await fetchCustomers();
    
    if (adminDataBcChannel) {
      adminDataBcChannel.postMessage({ type: 'CUSTOMER_UPDATED', id: selectedCustomer.value.id });
    }

    // Reset form
    newAddrForm.value = {
      label: 'Nhà riêng',
      receiverName: selectedCustomer.value.hoTen || '',
      receiverPhone: selectedCustomer.value.soDienThoai || '',
      province: '',
      district: '',
      ward: '',
      street: '',
      isDefault: false
    };

    alert('Thêm địa chỉ mới thành công!');
  } catch (error) {
    console.error('Lỗi khi thêm địa chỉ:', error);
    alert('Không thể thêm địa chỉ mới. Vui lòng thử lại!');
  }
}

async function setDefaultAddress(addr) {
  try {
    await customerService.setDefaultCustomerAddress(selectedCustomer.value.id, addr.id);
    await fetchCustomerAddresses(selectedCustomer.value.id);
    await fetchCustomers();
    
    if (adminDataBcChannel) {
      adminDataBcChannel.postMessage({ type: 'CUSTOMER_UPDATED', id: selectedCustomer.value.id });
    }
  } catch (error) {
    console.error('Lỗi khi đặt địa chỉ mặc định:', error);
    alert('Không thể đặt làm địa chỉ mặc định.');
  }
}

async function deleteAddress(addr) {
  if (confirm('Bạn có chắc chắn muốn xóa địa chỉ này không?')) {
    try {
      await customerService.deleteCustomerAddress(selectedCustomer.value.id, addr.id);
      await fetchCustomerAddresses(selectedCustomer.value.id);
      await fetchCustomers();
      
      if (adminDataBcChannel) {
        adminDataBcChannel.postMessage({ type: 'CUSTOMER_UPDATED', id: selectedCustomer.value.id });
      }
    } catch (error) {
      console.error('Lỗi khi xóa địa chỉ:', error);
      alert('Không thể xóa địa chỉ.');
    }
  }
}

// Redirect to Orders View for Customer
function viewCustomerOrders(cust) {
  if (!cust) return;
  const keyword = cust.soDienThoai || cust.hoTen || cust.tenDangNhap;
  router.push(`/admin/orders?keyword=${encodeURIComponent(keyword)}`);
}

// Policy Modal Controls
function openPolicyModal() {
  showPolicyModal.value = true;
}

function closePolicyModal() {
  showPolicyModal.value = false;
}

// Manual Recalculate / Sync Customer Ranks
async function handleRecalculateRanks() {
  recalculatingRanks.value = true;
  try {
    await customerService.recalculateCustomerRanks();
    await fetchCustomers();
    if (showDetailModal.value && selectedCustomer.value.id) {
      const res = await customerService.getCustomer(selectedCustomer.value.id);
      const detailData = res.data || res.value || res;
      if (detailData) selectedCustomer.value = detailData;
    }
  } catch (err) {
    console.error('Lỗi tính toán lại hạng thành viên:', err);
  } finally {
    recalculatingRanks.value = false;
  }
}

// Copy Voucher Code
function copyVoucherCode(code) {
  if (!code) return;
  navigator.clipboard.writeText(code).then(() => {
    alert(`Đã sao chép mã voucher '${code}' vào bộ nhớ tạm! 📋`);
  }).catch(() => {
    prompt('Sao chép mã voucher:', code);
  });
}

// Tier UI Helpers
function getRankBadgeClass(rank) {
  if (!rank) return 'tier-bronze';
  const upper = rank.trim().toUpperCase();
  if (upper === 'DIAMOND') return 'tier-diamond';
  if (upper === 'GOLD') return 'tier-gold';
  if (upper === 'SILVER') return 'tier-silver';
  return 'tier-bronze';
}

function getRankBadgeIcon(rank) {
  if (!rank) return '🟤';
  const upper = rank.trim().toUpperCase();
  if (upper === 'DIAMOND') return '💎';
  if (upper === 'GOLD') return '🥇';
  if (upper === 'SILVER') return '🥈';
  return '🟤';
}

// Customer Detail Modal
async function openDetailModal(cust) {
  selectedCustomer.value = cust;
  showDetailModal.value = true;
  loadingExclusiveVouchers.value = true;
  exclusiveVouchers.value = [];

  try {
    const res = await customerService.getCustomer(cust.id);
    const detailData = res.data || res.value || res;
    if (detailData) {
      selectedCustomer.value = detailData;
    }

    const vRes = await customerService.getExclusiveVouchers(cust.id);
    const vData = vRes.data || vRes.value || vRes;
    exclusiveVouchers.value = Array.isArray(vData) ? vData : [];
  } catch (error) {
    console.error('Lỗi tải chi tiết khách hàng & voucher độc quyền:', error);
  } finally {
    loadingExclusiveVouchers.value = false;
  }
}

function closeDetailModal() {
  showDetailModal.value = false;
}

function openEditFromDetail() {
  closeDetailModal();
  openEditModal(selectedCustomer.value);
}

// Excel Export
async function exportExcel() {
  try {
    const params = buildQueryParams();
    params.page = 0;
    params.size = 2000;

    const response = await customerService.getCustomers(params);
    const resData = response.data || response.value || response;
    const exportList = resData.content || customers.value;

    if (!exportList || exportList.length === 0) {
      alert('Không có dữ liệu khách hàng nào để xuất Excel!');
      return;
    }

    const excelData = exportList.map((c, idx) => ({
      "STT": idx + 1,
      "Tên Đăng Nhập": c.tenDangNhap,
      "Họ Và Tên": c.hoTen,
      "Email": c.email,
      "Số Điện Thoại": c.soDienThoai || 'Chưa cập nhật',
      "Hạng Thành Viên": c.hangThanhVien || 'BRONZE',
      "Tổng Chi Tiêu": c.tongChiTieu || 0,
      "Số Đơn Hàng": c.soDonHang || 0,
      "Địa Chỉ Mặc Định": c.diaChiMacDinh || getCustomerDefaultAddress(c),
      "Điểm Tích Lũy": c.diemTichLuy || 0,
      "Trạng Thái Tài Khoản": c.trangThaiHoatDong ? 'Hoạt động' : 'Ngừng hoạt động',
      "Ngày Tạo": formatDateTime(c.ngayTao)
    }));

    const worksheet = XLSX.utils.json_to_sheet(excelData);
    const workbook = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(workbook, worksheet, "Khách Hàng");
    XLSX.writeFile(workbook, `Danh_Sach_Khach_Hang_GOFIT_${new Date().toISOString().slice(0,10)}.xlsx`);
  } catch (error) {
    console.error('Lỗi khi xuất file Excel:', error);
    alert('Không thể xuất file Excel. Vui lòng thử lại sau.');
  }
}
</script>

<style scoped>
.admin-customers-page {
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
}

.filter-item.flex-1 {
  flex: 1;
  min-width: 250px;
}

.filter-item.min-w-160 {
  min-width: 160px;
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
}

.search-icon-svg {
  position: absolute;
  left: 0.8rem;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  align-items: center;
  pointer-events: none;
  z-index: 2;
}

.search-input-wrapper .input-with-icon,
.search-input-wrapper input.form-control,
.input-with-icon {
  padding-left: 2.6rem !important;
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

.btn-solid-red {
  background-color: #ef4444;
  color: #ffffff;
  border: none;
  font-weight: 600;
}

.btn-solid-red:hover {
  background-color: #dc2626;
}

/* Customers Table */
.table-wrapper {
  overflow-x: auto;
}

.customers-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}

.customers-table th {
  padding: 0.85rem 0.9rem;
  font-size: 0.825rem;
  font-weight: 600;
  color: #64748b;
  border-bottom: 2px solid #f1f5f9;
  white-space: nowrap;
}

.customers-table td {
  padding: 0.9rem;
  font-size: 0.875rem;
  color: #334155;
  border-bottom: 1px solid #f8fafc;
  vertical-align: middle;
}

.customer-row:hover td {
  background-color: #f8fafc;
}

.col-stt-val {
  font-weight: 500;
  color: #94a3b8;
}

.avatar-cell {
  width: 38px;
  height: 38px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-img {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid #e2e8f0;
}

.avatar-placeholder {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background-color: #e2e8f0;
  color: #475569;
  font-weight: bold;
  font-size: 0.85rem;
  display: flex;
  align-items: center;
  justify-content: center;
}

.customer-name-block {
  display: flex;
  flex-direction: column;
}

.cust-fullname {
  font-weight: 600;
  color: #0f172a;
}

.cust-username {
  font-size: 0.75rem;
  color: #64748b;
}

.col-address-val {
  max-width: 260px;
  white-space: normal;
  line-height: 1.35;
  color: #475569;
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

.st-active {
  background-color: #dcfce7;
  color: #15803d;
}

.st-inactive {
  background-color: #fee2e2;
  color: #b91c1c;
}

/* Action Circle Buttons */
.actions-group-inline {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.4rem;
}

.btn-action-circle {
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

.btn-action-circle:hover {
  background-color: #f1f5f9;
  border-color: #cbd5e1;
}

.btn-power-active {
  color: #ef4444;
}

.btn-power-active:hover {
  background-color: #fef2f2;
  border-color: #fca5a5;
}

.btn-power-inactive {
  color: #22c55e;
}

.btn-power-inactive:hover {
  background-color: #f0fdf4;
  border-color: #86efac;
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

/* Modals */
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
  max-width: 540px;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.modal-card.modal-large {
  max-width: 860px;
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

.form-grid {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.form-label {
  font-size: 0.85rem;
  font-weight: 600;
  color: #475569;
}

.form-label.required::after {
  content: " *";
  color: #ef4444;
}

.toggle-checkbox-row {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

/* Address Management Layout */
.address-management-layout {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
}

.section-sub-title {
  font-size: 0.95rem;
  font-weight: 700;
  color: #0f172a;
  margin: 0 0 0.85rem 0;
}

.address-cards-stack {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  max-height: 380px;
  overflow-y: auto;
}

.address-card-item {
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  padding: 0.85rem;
  background-color: #f8fafc;
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.address-card-item.default {
  border-color: #fca5a5;
  background-color: #fef2f2;
}

.addr-card-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.85rem;
}

.badge-default-addr {
  margin-left: auto;
  font-size: 0.7rem;
  font-weight: bold;
  padding: 0.15rem 0.4rem;
  border-radius: 4px;
  background-color: #ef4444;
  color: #ffffff;
}

.addr-card-body {
  color: #334155;
}

.addr-card-footer {
  display: flex;
  gap: 0.75rem;
  margin-top: 0.2rem;
}

.btn-link-action {
  background: none;
  border: none;
  padding: 0;
  font-size: 0.8rem;
  font-weight: 600;
  color: #2563eb;
  cursor: pointer;
  text-decoration: underline;
}

.btn-link-action.text-red {
  color: #ef4444;
}

/* Profile Card Modal */
.profile-card-layout {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.profile-header-center {
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.profile-avatar-large {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  overflow: hidden;
  margin-bottom: 0.5rem;
  border: 2px solid #ef4444;
}

.profile-avatar-large img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder-large {
  width: 100%;
  height: 100%;
  background-color: #fca5a5;
  color: #7f1d1d;
  font-size: 1.5rem;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
}

.profile-fullname {
  font-size: 1.2rem;
  font-weight: 700;
  margin: 0;
  color: #0f172a;
}

.profile-username {
  font-size: 0.85rem;
  color: #64748b;
}

.profile-details-grid {
  background-color: #f8fafc;
  border-radius: 12px;
  padding: 1rem 1.25rem;
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}

.p-row {
  display: flex;
  justify-content: space-between;
  font-size: 0.875rem;
}

.p-lbl {
  color: #64748b;
  font-weight: 500;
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
  font-weight: 500;
  color: #475569;
}

.btn-modal-submit {
  padding: 0.5rem 1.25rem;
  border-radius: 8px;
  border: none;
  background: #ef4444;
  color: #ffffff;
  font-weight: 600;
  cursor: pointer;
}

/* Action Button Variants */
.btn-outline-purple {
  border: 1px solid #8b5cf6;
  color: #7c3aed;
  background: #f5f3ff;
}
.btn-outline-purple:hover {
  background: #ede9fe;
}

.btn-outline-info {
  border: 1px solid #0284c7;
  color: #0284c7;
  background: #f0f9ff;
}
.btn-outline-info:hover {
  background: #e0f2fe;
}

/* Tier Badges */
.tier-badge {
  display: inline-flex;
  align-items: center;
  gap: 0.25rem;
  padding: 0.25rem 0.6rem;
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 700;
  letter-spacing: 0.02em;
}

.tier-bronze {
  background: #fef3c7;
  color: #92400e;
  border: 1px solid #fde68a;
}

.tier-silver {
  background: #f1f5f9;
  color: #475569;
  border: 1px solid #cbd5e1;
}

.tier-gold {
  background: linear-gradient(135deg, #fef08a 0%, #fde047 100%);
  color: #854d0e;
  border: 1px solid #facc15;
  box-shadow: 0 1px 3px rgba(234, 179, 8, 0.2);
}

.tier-diamond {
  background: linear-gradient(135deg, #e0e7ff 0%, #c7d2fe 50%, #ddd6fe 100%);
  color: #4338ca;
  border: 1px solid #a5b4fc;
  box-shadow: 0 1px 4px rgba(99, 102, 241, 0.25);
}

.tier-badge-large {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  padding: 0.35rem 0.85rem;
  border-radius: 9999px;
  font-size: 0.825rem;
  font-weight: 700;
}

/* Detail Profile Modal */
.detail-profile-modal-card {
  max-width: 680px;
  max-height: 90vh;
  overflow-y: auto;
}

.profile-sub-badges {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.6rem;
  margin-top: 0.25rem;
}

/* Loyalty KPI Cards */
.loyalty-stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.75rem;
}

.loyalty-stat-card {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  padding: 0.75rem 0.9rem;
  border-radius: 10px;
  border: 1px solid #f1f5f9;
}

.card-spend {
  background: #f0fdf4;
  border-color: #bbf7d0;
}

.card-orders {
  background: #eef2ff;
  border-color: #c7d2fe;
}

.card-points {
  background: #fffbeb;
  border-color: #fde68a;
}

.stat-icon {
  font-size: 1.4rem;
}

.stat-content {
  display: flex;
  flex-direction: column;
}

.stat-label {
  font-size: 0.72rem;
  color: #64748b;
  font-weight: 500;
}

.stat-value {
  font-size: 0.95rem;
  font-weight: 700;
}

/* Profile Section Boxes */
.profile-section-box {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  padding: 0.9rem 1rem;
}

.section-box-header {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  margin-bottom: 0.6rem;
}

.section-box-header h5 {
  margin: 0;
  font-size: 0.875rem;
  font-weight: 700;
  color: #1e293b;
}

.section-box-icon {
  font-size: 1rem;
}

/* Upgrade Progress */
.upgrade-progress-wrapper {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.progress-info-row, .progress-desc-row {
  display: flex;
  justify-content: space-between;
  font-size: 0.8rem;
  color: #475569;
}

.progress-percent-badge {
  font-weight: 700;
  color: #2563eb;
}

.progress-bar-track {
  width: 100%;
  height: 8px;
  background-color: #e2e8f0;
  border-radius: 9999px;
  overflow: hidden;
}

.progress-bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #3b82f6, #8b5cf6);
  border-radius: 9999px;
  transition: width 0.4s ease;
}

.max-tier-banner {
  padding: 0.6rem 0.8rem;
  background: linear-gradient(135deg, #fdf4ff 0%, #fae8ff 100%);
  border: 1px solid #f0abfc;
  border-radius: 8px;
  font-size: 0.825rem;
  color: #86198f;
  font-weight: 600;
}

/* Maintenance Grid & Alerts */
.maintenance-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.5rem;
  font-size: 0.8rem;
  margin-bottom: 0.5rem;
}

.m-item {
  display: flex;
  flex-direction: column;
}

.m-lbl {
  color: #64748b;
  font-size: 0.72rem;
}

.m-val {
  color: #1e293b;
}

.downgrade-warning-box {
  background: #fef2f2;
  border: 1px solid #fecaca;
  color: #991b1b;
  padding: 0.5rem 0.75rem;
  border-radius: 8px;
  font-size: 0.8rem;
}

.downgrade-safe-box {
  background: #f0fdf4;
  border: 1px solid #bbf7d0;
  color: #166534;
  padding: 0.5rem 0.75rem;
  border-radius: 8px;
  font-size: 0.8rem;
}

/* Exclusive Vouchers */
.exclusive-vouchers-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 0.6rem;
}

.exclusive-voucher-card {
  border: 1px dashed #cbd5e1;
  border-radius: 8px;
  padding: 0.6rem 0.75rem;
  background: #f8fafc;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.v-card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.v-code {
  font-weight: 700;
  color: #2563eb;
  font-size: 0.85rem;
}

.v-tier-tag {
  font-size: 0.68rem;
  font-weight: 700;
  padding: 0.1rem 0.35rem;
  border-radius: 4px;
  background: #fee2e2;
  color: #991b1b;
}

.v-name {
  font-size: 0.78rem;
  color: #334155;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.v-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 0.2rem;
}

.v-min {
  font-size: 0.7rem;
  color: #64748b;
}

.btn-copy-code {
  border: none;
  background: #e0e7ff;
  color: #4338ca;
  font-size: 0.72rem;
  font-weight: 600;
  padding: 0.2rem 0.45rem;
  border-radius: 4px;
  cursor: pointer;
}
.btn-copy-code:hover {
  background: #c7d2fe;
}

.empty-voucher-text {
  font-size: 0.8rem;
  color: #94a3b8;
  font-style: italic;
}

/* Policy Matrix Modal */
.policy-modal-card {
  max-width: 800px;
  max-height: 90vh;
  overflow-y: auto;
}

.policy-overview-banner {
  background: #f8fafc;
  border-left: 4px solid #8b5cf6;
  padding: 0.75rem 1rem;
  border-radius: 0 8px 8px 0;
  margin-bottom: 1rem;
  font-size: 0.875rem;
  color: #334155;
  line-height: 1.5;
}

.policy-table-wrapper {
  overflow-x: auto;
  margin-bottom: 1rem;
}

.policy-matrix-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.825rem;
}

.policy-matrix-table th {
  background: #f1f5f9;
  color: #475569;
  font-weight: 600;
  padding: 0.6rem 0.75rem;
  border: 1px solid #e2e8f0;
  text-align: left;
}

.policy-matrix-table td {
  padding: 0.6rem 0.75rem;
  border: 1px solid #e2e8f0;
  color: #1e293b;
}

.policy-note-card {
  background: #fffbeb;
  border: 1px solid #fef3c7;
  border-radius: 8px;
  padding: 0.75rem 1rem;
}

.policy-note-card h6 {
  margin: 0 0 0.35rem 0;
  font-size: 0.825rem;
  font-weight: 700;
  color: #92400e;
}

.policy-note-card ul {
  margin: 0;
  padding-left: 1.2rem;
  font-size: 0.8rem;
  color: #78350f;
  line-height: 1.45;
}
</style>
