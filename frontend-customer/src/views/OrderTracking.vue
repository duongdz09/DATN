<template>
  <div class="account-dashboard-container">
    <div class="dashboard-grid">
      <!-- Left Sidebar (Navigation & Profile) -->
      <aside class="dashboard-sidebar">
        <div class="profile-snapshot-card">
          <div class="avatar-circle">
            {{ getInitials(authStore.user?.hoTen || 'Khách Hàng') }}
          </div>
          <div class="profile-meta">
            <h4 class="profile-name">{{ authStore.user?.hoTen || 'Khách Hàng' }}</h4>
            <span class="profile-role">Thành viên GOFIT</span>
          </div>
        </div>

        <nav class="sidebar-nav-links">
          <button 
            v-for="tab in tabs" 
            :key="tab.id"
            :class="['sidebar-nav-item', { active: activeTab === tab.id }]"
            @click="activeTab = tab.id"
          >
            <span class="nav-icon">{{ tab.icon }}</span>
            <span class="nav-label">{{ tab.name }}</span>
          </button>
        </nav>
      </aside>

      <!-- Main Content Panel (Right Panel) -->
      <main class="dashboard-main-content">
        <!-- 1. MY ORDERS TAB -->
        <div v-if="activeTab === 'orders'" class="tab-panel">
          <h2 class="tab-title">📦 Theo dõi đơn hàng của tôi</h2>
          
          <!-- Loading state -->
          <div v-if="isLoading" class="orders-loading-spinner">
            <div class="spinner"></div>
            <p>Đang đồng bộ dữ liệu đơn hàng từ máy chủ...</p>
          </div>

          <!-- Error state -->
          <div v-else-if="fetchOrdersError && filteredOrders.length === 0" class="orders-error-panel">
            <p>⚠️ {{ fetchOrdersError }}</p>
            <button @click="loadOrders" class="btn-demo-toggle">Thử tải lại</button>
          </div>

          <!-- Empty orders list -->
          <div v-else-if="filteredOrders.length === 0" class="empty-orders-panel">
            <div class="empty-icon">👟</div>
            <h3>Bạn chưa có đơn hàng nào</h3>
            <p>Hãy khám phá các sản phẩm giày thể thao mới nhất của GOFIT ngay hôm nay.</p>
            <router-link to="/products" class="btn-shop-now-gofit">MUA SẮM NGAY</router-link>
          </div>

          <!-- Main orders dashboard -->
          <div v-else>
            <!-- Active Tracking Order Card -->
            <div v-if="selectedOrder" class="active-order-card">
              <div class="order-header-row">
                <div class="order-id-block">
                  <span class="muted-label">Mã đơn hàng</span>
                  <span class="order-id-val">#{{ selectedOrder.orderCode || selectedOrder.maHoaDon }}</span>
                </div>
                
                <div class="order-meta-item">
                  <span class="muted-label">Ngày mua hàng</span>
                  <span class="meta-val">{{ formatDateTimeStr(selectedOrder.createdDate || selectedOrder.ngayTao) }}</span>
                </div>
                
                <div class="order-meta-item">
                  <span class="muted-label">Phương thức</span>
                  <span class="meta-val">{{ truncatePaymentMethod(selectedOrder.paymentMethod) }}</span>
                </div>

                <div class="order-meta-item">
                  <span class="muted-label">Tạm tính (Giá niêm yết)</span>
                  <span class="meta-val">{{ formatPrice(getOrderOriginalSubtotal(selectedOrder)) }}</span>
                </div>

                <!-- Direct Product discount row -->
                <div v-if="getOrderProductCampaignDiscount(selectedOrder) > 0" class="order-meta-item" style="color: #10b981;">
                  <span class="muted-label" style="color: #10b981;">Giảm trực tiếp sản phẩm</span>
                  <span class="meta-val" style="color: #10b981; font-weight: bold;">- {{ formatPrice(getOrderProductCampaignDiscount(selectedOrder)) }}</span>
                </div>

                <div class="order-meta-item">
                  <span class="muted-label">Tạm tính (sau giảm SP)</span>
                  <span class="meta-val">{{ formatPrice(getOrderSubtotal(selectedOrder)) }}</span>
                </div>

                <!-- Voucher discount row -->
                <div v-if="selectedOrder.tienGiamGia - (selectedOrder.tienGiamGiaThanhVien || 0) > 0" class="order-meta-item text-red">
                  <span class="muted-label">
                    Giảm giá Voucher 
                    <span class="voucher-code-badge" v-if="selectedOrder.voucherCode">
                      {{ selectedOrder.voucherCode }}
                    </span>
                    <span v-if="selectedOrder.voucherGiaTriGiam" class="voucher-rate-text">
                      ({{ selectedOrder.voucherLoaiVoucher == 0 ? `Giảm ${selectedOrder.voucherGiaTriGiam}%` : `Giảm ${formatPrice(selectedOrder.voucherGiaTriGiam)}` }})
                    </span>
                  </span>
                  <span class="meta-val">- {{ formatPrice(selectedOrder.tienGiamGia - (selectedOrder.tienGiamGiaThanhVien || 0)) }}</span>
                </div>

                <!-- Membership Rank discount row -->
                <div v-if="(selectedOrder.tienGiamGiaThanhVien || 0) > 0" class="order-meta-item text-red">
                  <span class="muted-label">
                    Ưu đãi hạng 
                    <span class="rank-code-badge" style="background: #e0f2fe; color: #0369a1; padding: 0.15rem 0.4rem; border-radius: 3px; font-weight: 700; font-size: 0.75rem; margin-left: 0.35rem;">
                      {{ selectedOrder.hangThanhVien }}
                    </span>
                    <span class="rank-rate-text" style="font-size: 0.8rem; margin-left: 0.25rem;">
                      ({{ getMemberRankPercent(selectedOrder.hangThanhVien) }})
                    </span>
                  </span>
                  <span class="meta-val">- {{ formatPrice(selectedOrder.tienGiamGiaThanhVien) }}</span>
                </div>

                <div class="order-meta-item">
                  <span class="muted-label">Phí vận chuyển</span>
                  <span class="meta-val" v-if="extractShippingFee(selectedOrder.deliveryAddress) === 0" style="color: #10b981; font-weight: 600;">Miễn phí</span>
                  <span class="meta-val" v-else>+ {{ formatPrice(extractShippingFee(selectedOrder.deliveryAddress)) }}</span>
                </div>

                <div class="order-meta-item total">
                  <span class="muted-label">Tổng số tiền</span>
                  <span class="meta-val price-highlight">{{ formatPrice((selectedOrder.totalAmount || selectedOrder.tongTien || 0) + extractShippingFee(selectedOrder.deliveryAddress)) }}</span>
                </div>
              </div>

              <!-- Cancelled Order Banner -->
              <div v-if="selectedOrder.status === 4 || selectedOrder.trangThai === 4" class="order-cancelled-banner">
                <span class="cancelled-icon">⚠️</span>
                <div class="cancelled-details" v-if="(selectedOrder.note || selectedOrder.ghiChu || '').includes('HẾT HÀNG CONCURRENT')">
                  <h4 style="color: #ef4444;">Đơn hàng đã bị hủy (Hết hàng)</h4>
                  <p style="color: #1e293b; font-weight: 500; line-height: 1.5; font-size: 0.95rem;">
                    💌 <strong>Thông báo từ GOFIT:</strong> Rất tiếc, sản phẩm trong đơn hàng COD của bạn hiện đã hết hàng do có khách hàng khác hoàn tất thanh toán trực tuyến trước đó một vài giây. Chúng tôi xin lỗi chân thành vì sự bất tiện này. Nhân viên chăm sóc khách hàng sẽ liên hệ với bạn ngay lập tức qua số điện thoại để hỗ trợ đổi size, đổi mẫu khác hoặc gửi tặng ưu đãi đặc biệt.
                  </p>
                </div>
                <div class="cancelled-details" v-else>
                  <h4>Đơn hàng đã bị hủy</h4>
                  <p>Hóa đơn này không còn được xử lý giao hàng. Vui lòng liên hệ bộ phận hỗ trợ khách hàng GOFIT nếu có nhầm lẫn.</p>
                </div>
              </div>

              <!-- Horizontal Stepper Timeline (Only active if not cancelled) -->
              <div v-else class="order-timeline-stepper">
                <div 
                  v-for="(stage, idx) in timelineStages" 
                  :key="stage.id" 
                  class="timeline-node"
                  :class="{ 
                    completed: idx < currentStageIdx, 
                    active: idx === currentStageIdx
                  }"
                >
                  <div class="node-circle">
                    <span class="node-icon" v-if="idx < currentStageIdx">✓</span>
                    <span class="node-icon" v-else>{{ stage.icon }}</span>
                  </div>
                  <div class="node-content">
                    <span class="stage-name">{{ stage.name }}</span>
                    <span class="stage-time" v-if="getStageTime(stage.id, idx)">{{ getStageTime(stage.id, idx) }}</span>
                    <span class="stage-time text-muted" v-else-if="idx === currentStageIdx">Đang tiến hành...</span>
                    <span class="stage-time text-muted" v-else>Chưa cập nhật</span>
                  </div>
                  <!-- Line connector -->
                  <div 
                    v-if="idx < timelineStages.length - 1" 
                    :class="['step-connector-line', { completed: idx < currentStageIdx }]"
                  ></div>
                </div>
              </div>

              <!-- Detailed Tracking Log History -->
              <div class="tracking-logs-container">
                <h4 class="logs-title">📋 Lịch sử hành trình</h4>
                <div class="logs-list">
                  <div v-for="(log, idx) in getOrderLogs(selectedOrder)" :key="idx" class="log-item" :class="log.class">
                    <div class="log-left">
                      <span class="log-icon-circle">{{ log.icon }}</span>
                      <div class="log-line-connector" v-if="idx < getOrderLogs(selectedOrder).length - 1"></div>
                    </div>
                    <div class="log-right">
                      <div class="log-header-row">
                        <span class="log-status-title">{{ log.title }}</span>
                        <span class="log-timestamp">{{ log.time }}</span>
                      </div>
                      <p class="log-description">{{ log.desc }}</p>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Order Items Preview -->
              <div class="order-items-preview-section">
                <h4 class="section-subtitle">Chi tiết sản phẩm ({{ selectedOrder.orderDetails?.length || 0 }} đôi)</h4>
                <div class="preview-items-list">
                  <div v-for="detail in selectedOrder.orderDetails" :key="detail.id" class="preview-item-row">
                    <img :src="getDetailImage(detail)" alt="Giày" class="item-thumb" @error="handleImageError" />
                    <div class="item-info">
                      <h5 class="item-name">{{ detail.productName }}</h5>
                      <span class="item-variant">Kích cỡ: {{ detail.size || 'F' }} | Màu sắc: {{ detail.color || 'Đen' }} | SKU: {{ detail.sku }}</span>
                    </div>
                    <div class="item-pricing" style="display: flex; flex-direction: column; align-items: flex-end; justify-content: center;">
                      <span class="item-qty" style="color: #64748b; font-size: 0.85rem; margin-bottom: 2px;">x{{ detail.quantity }}</span>
                      <div style="display: flex; align-items: center; gap: 6px;">
                        <span v-if="detail.giaNiemYet && detail.giaNiemYet > detail.unitPrice" class="preview-original-price" style="text-decoration: line-through; color: #94a3b8; font-size: 0.82rem;">
                          {{ formatPrice(detail.giaNiemYet * detail.quantity) }}
                        </span>
                        <span class="item-subprice" style="font-weight: 700; color: #0f172a; font-size: 0.95rem;">
                          {{ formatPrice(detail.unitPrice * detail.quantity) }}
                        </span>
                      </div>
                      <span v-if="detail.giaNiemYet && detail.giaNiemYet > detail.unitPrice" class="preview-discount-badge" style="background-color: #ecfdf5; color: #10b981; font-size: 0.72rem; padding: 1px 6px; border-radius: 4px; font-weight: 600; margin-top: 3px;">
                        Giảm trực tiếp {{ formatPrice((detail.giaNiemYet - detail.unitPrice) * detail.quantity) }}
                      </span>
                    </div>
                  </div>
                </div>
                
                <!-- Notes block if any -->
                <div v-if="selectedOrder.note" class="order-preview-note-box">
                  <strong>Ghi chú giao hàng:</strong> "{{ selectedOrder.note }}"
                </div>
                <div v-if="selectedOrder.deliveryAddress" class="order-preview-note-box shipping-address-box">
                  <div style="margin-bottom: 6px;"><strong>Đơn vị vận chuyển:</strong> {{ extractCarrierName(selectedOrder.deliveryAddress) }}</div>
                  <div><strong>Địa chỉ nhận hàng:</strong> {{ getCleanAddress(selectedOrder.deliveryAddress) }}</div>
                </div>

                <!-- Yêu cầu Đổi/Trả hàng buttons for completed orders -->
                <div v-if="selectedOrder.status === 3 || selectedOrder.trangThai === 3" class="order-action-buttons mt-4" style="display: flex; gap: 12px; margin-top: 20px;">
                  <button class="btn-action-exchange" @click="openExchangeModal(selectedOrder)" style="flex: 1; padding: 10px 16px; border: 1.5px solid #0284c7; background-color: #f0f9ff; color: #0284c7; font-weight: 600; border-radius: 8px; cursor: pointer; display: flex; align-items: center; justify-content: center; gap: 6px; transition: all 0.2s;">
                    🔄 Yêu cầu đổi sản phẩm
                  </button>
                  <button class="btn-action-return" @click="openReturnModal(selectedOrder)" style="flex: 1; padding: 10px 16px; border: 1.5px solid #dc2626; background-color: #fef2f2; color: #dc2626; font-weight: 600; border-radius: 8px; cursor: pointer; display: flex; align-items: center; justify-content: center; gap: 6px; transition: all 0.2s;">
                    💵 Yêu cầu trả hàng hoàn tiền
                  </button>
                </div>
              </div>
            </div>

            <!-- Order History Table list -->
            <div class="order-history-section">
              <h4 class="section-subtitle">Danh sách đơn hàng đặt gần đây</h4>
              
              <div class="order-history-table-wrapper">
                <table class="order-history-table">
                  <thead>
                    <tr>
                      <th>Mã đơn</th>
                      <th>Ngày đặt</th>
                      <th>Người nhận</th>
                      <th>Phí ship</th>
                      <th>Tổng tiền</th>
                      <th>Trạng thái</th>
                      <th>Hành động</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr 
                      v-for="order in filteredOrders" 
                      :key="order.id"
                      :class="{ 'active-row': selectedOrder?.id === order.id }"
                    >
                      <td><strong>#{{ order.orderCode || order.maHoaDon }}</strong></td>
                      <td>{{ formatDateTimeStr(order.createdDate || order.ngayTao) }}</td>
                      <td>{{ order.customerName || order.hoTenNguoiNhan || 'Khách lẻ' }}</td>
                      <td>
                        <span v-if="extractShippingFee(order.deliveryAddress || order.diaChiGiao) === 0" style="color: #10b981; font-weight: 600;">Miễn phí</span>
                        <span v-else>{{ formatPrice(extractShippingFee(order.deliveryAddress || order.diaChiGiao)) }}</span>
                      </td>
                      <td>
                        <strong class="price-highlight">
                          {{ formatPrice(order.totalAmount || order.tongTien || 0) }}
                        </strong>
                      </td>
                      <td>
                        <span class="status-badge" :class="getStatusClass(order.status !== undefined ? order.status : order.trangThai)">
                          {{ getStatusLabel(order.status !== undefined ? order.status : order.trangThai) }}
                        </span>
                      </td>
                      <td>
                        <button 
                          @click="selectOrder(order)" 
                          :class="['btn-track-order', { current: selectedOrder?.id === order.id }]"
                          :disabled="selectedOrder?.id === order.id"
                        >
                          {{ selectedOrder?.id === order.id ? 'Đang theo dõi' : '🔎 Theo dõi' }}
                        </button>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>

        <!-- 2. NOTIFICATIONS TAB -->
        <div v-else-if="activeTab === 'notifications'" class="tab-panel">
          <div class="notif-panel-header">
            <h2 class="tab-title">🔔 Trung tâm thông báo</h2>
            <button @click="clearAllNotifs" class="btn-clear-all-notifs">Đánh dấu tất cả đã đọc</button>
          </div>
          
          <div class="notifications-list-stack">
            <div 
              v-for="alert in localNotifications" 
              :key="alert.id" 
              :class="['notif-card-item', { unread: alert.unread }]"
            >
              <span class="notif-badge-icon">{{ alert.icon }}</span>
              <div class="notif-card-body">
                <h4 class="notif-card-title">{{ alert.title }}</h4>
                <p class="notif-card-desc">{{ alert.desc }}</p>
              </div>
              <span class="notif-card-time">{{ alert.time }}</span>
            </div>
          </div>
        </div>

        <!-- 3. PROFILE TAB -->
        <div v-else-if="activeTab === 'profile'" class="tab-panel">
          <h2 class="tab-title">👤 Hồ sơ tài khoản cá nhân</h2>
          
          <form @submit.prevent="saveProfile" class="profile-details-form-mock">
            <div class="form-row-two">
              <div class="form-group">
                <label class="form-label">Họ và tên người dùng</label>
                <input 
                  type="text" 
                  class="form-input" 
                  v-model="profileForm.hoTen" 
                  :readonly="!isEditingProfile" 
                  required
                />
              </div>
              <div class="form-group">
                <label class="form-label">Tên đăng nhập (Bảo mật)</label>
                <input 
                  type="text" 
                  class="form-input text-muted-input" 
                  :value="authStore.user?.tenDangNhap || 'customer'" 
                  readonly 
                />
              </div>
            </div>
            
            <div class="form-row-two">
              <div class="form-group">
                <label class="form-label">Số điện thoại liên hệ</label>
                <input 
                  type="tel" 
                  class="form-input" 
                  v-model="profileForm.phone" 
                  :readonly="!isEditingProfile" 
                  required
                />
              </div>
              <div class="form-group">
                <label class="form-label">Địa chỉ email mặc định</label>
                <input 
                  type="email" 
                  class="form-input" 
                  v-model="profileForm.email" 
                  :readonly="!isEditingProfile" 
                  required
                />
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">Địa chỉ giao nhận hàng mặc định</label>
              <input 
                type="text" 
                class="form-input" 
                v-model="profileForm.diaChi" 
                :readonly="!isEditingProfile" 
                required
              />
            </div>

            <div v-if="!isEditingProfile" class="profile-actions-footer">
              <button type="button" @click="isEditingProfile = true" class="btn-mock-update">Chỉnh Sửa Thông Tin</button>
            </div>
            <div v-else class="profile-actions-footer form-row-two-buttons">
              <button type="submit" class="btn-mock-update btn-save">LƯU THAY ĐỔI</button>
              <button type="button" @click="cancelEditProfile" class="btn-cancel">HỦY BỎ</button>
            </div>
          </form>
        </div>

        <!-- 4. SECURITY TAB -->
        <div v-else-if="activeTab === 'security'" class="tab-panel">
          <h2 class="tab-title">🔒 Bảo mật mật khẩu tài khoản</h2>
          
          <form @submit.prevent="updatePassword" class="profile-details-form-mock">
            <div class="form-group">
              <label class="form-label">Mật khẩu hiện tại *</label>
              <input 
                type="password" 
                class="form-input" 
                v-model="securityForm.current" 
                placeholder="••••••••" 
                required 
              />
            </div>
            <div class="form-group">
              <label class="form-label">Mật khẩu mới *</label>
              <input 
                type="password" 
                class="form-input" 
                v-model="securityForm.new" 
                placeholder="Tối thiểu 6 chữ số" 
                required 
              />
            </div>
            <div class="form-group">
              <label class="form-label">Xác nhận mật khẩu mới *</label>
              <input 
                type="password" 
                class="form-input" 
                v-model="securityForm.confirm" 
                placeholder="Nhập lại mật khẩu mới" 
                required 
              />
            </div>
            
            <button type="submit" class="btn-mock-update">CẬP NHẬT MẬT KHẨU</button>
          </form>
        </div>

        <!-- 5. MY RETURNS/EXCHANGES TAB -->
        <div v-else-if="activeTab === 'returns'" class="tab-panel animate-fade-in">
          <h2 class="tab-title">🔄 Yêu cầu Đổi / Trả hàng của tôi</h2>
          
          <div v-if="loadingCustomerReturns" class="orders-loading-spinner">
            <div class="spinner"></div>
            <p>Đang tải danh sách yêu cầu...</p>
          </div>

          <div v-else-if="customerReturnsList.length === 0" class="empty-orders-state" style="text-align: center; padding: 40px 20px;">
            <div class="empty-icon" style="font-size: 3rem; margin-bottom: 12px;">📄</div>
            <h3 style="font-size: 1.15rem; font-weight: 600; color: #1e293b;">Bạn chưa có yêu cầu đổi trả nào</h3>
            <p style="color: #64748b; margin-top: 6px; font-size: 0.9rem;">Các yêu cầu đổi size, đổi màu hoặc trả hàng hoàn tiền sẽ xuất hiện ở đây sau khi bạn gửi.</p>
          </div>

          <div v-else class="returns-list-container" style="display: flex; flex-direction: column; gap: 16px;">
            <div v-for="item in customerReturnsList" :key="item.id" class="return-request-card" style="border: 1px solid #e2e8f0; border-radius: 12px; padding: 16px; background-color: #ffffff; box-shadow: 0 1px 3px rgba(0,0,0,0.05);">
              <div class="card-header" style="display: flex; justify-content: space-between; align-items: center; border-bottom: 1px dashed #e2e8f0; padding-bottom: 10px; margin-bottom: 12px;">
                <div>
                  <strong style="font-size: 1rem; color: #1e293b;">Yêu cầu: #{{ item.maYeuCau }}</strong>
                  <span style="font-size: 0.85rem; color: #64748b; margin-left: 10px;">Ngày tạo: {{ formatDateTimeStr(item.createdDate) }}</span>
                </div>
                <span :class="['status-badge', item.requestType === 1 ? 'status-processing' : 'status-pending']" style="font-size: 0.8rem; padding: 4px 8px; border-radius: 6px; font-weight: 600;">
                  {{ item.requestType === 1 ? '🔄 Đổi hàng' : '💵 Trả hàng' }}
                </span>
              </div>
              
              <div class="card-body" style="display: flex; justify-content: space-between; align-items: flex-start; gap: 16px; flex-wrap: wrap;">
                <div class="return-item-info" style="flex: 1; min-width: 250px;">
                  <div style="font-size: 0.95rem; font-weight: 600; color: #1e293b; margin-bottom: 4px;">
                    {{ item.productName }}
                  </div>
                  <div style="font-size: 0.85rem; color: #64748b;">
                    Size: <span style="font-weight: 600; color: #334155;">{{ item.size }}</span> | 
                    Màu: <span style="font-weight: 600; color: #334155;">{{ item.color }}</span> | 
                    Số lượng: <span style="font-weight: 600; color: #334155;">{{ item.quantity }} đôi</span>
                  </div>
                  <div style="font-size: 0.85rem; color: #64748b; margin-top: 6px;">
                    <strong>Lý do:</strong> "{{ item.reason }}"
                  </div>
                  <div v-if="item.requestType === 1 && item.newSku" style="margin-top: 10px; padding: 10px; background-color: #f0f9ff; border-radius: 8px; border: 1.5px solid #bae6fd; font-size: 0.85rem; color: #0369a1;">
                    👉 <strong>Đổi sang:</strong> {{ item.newProductName }} (Size: {{ item.newSize }} | Màu: {{ item.newColor }} | SKU: {{ item.newSku }})
                  </div>
                </div>
                
                <div class="return-pricing-status" style="display: flex; flex-direction: column; align-items: flex-end; gap: 8px; min-width: 140px;">
                  <span :class="['status-badge', getReturnStatusClass(item.status)]">
                    {{ getReturnStatusText(item.status) }}
                  </span>
                  
                  <div style="text-align: right; margin-top: 4px;">
                    <div style="font-size: 0.8rem; color: #64748b;">Số tiền hoàn/thu:</div>
                    <strong :style="{ fontSize: '1.05rem', color: item.tienHoanTra >= 0 ? '#10b981' : '#ef4444' }">
                      {{ formatPrice(item.tienHoanTra) }}
                    </strong>
                    <div v-if="item.phiDoiTra > 0" style="font-size: 0.75rem; color: #94a3b8;">
                      (Phí dịch vụ: {{ formatPrice(item.phiDoiTra) }})
                    </div>
                  </div>
                </div>
              </div>
              
              <div v-if="item.note" class="card-footer" style="margin-top: 12px; padding: 8px 12px; border-top: 1px solid #f1f5f9; font-size: 0.85rem; color: #475569; background-color: #f8fafc; border-radius: 6px;">
                💡 <strong>Phản hồi từ shop:</strong> "{{ item.note }}"
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>

    <!-- RETURN REQUEST MODAL -->
    <div v-if="showReturnModal" class="modal-overlay" @click.self="showReturnModal = false">
      <div class="modal-content-container">
        <div class="modal-header">
          <h3 class="modal-title">💵 Yêu cầu Trả hàng / Hoàn tiền</h3>
          <button class="btn-close-modal" @click="showReturnModal = false">&times;</button>
        </div>
        <div class="modal-body">
          <div class="form-group-modal">
            <label class="form-label-modal">Chọn sản phẩm muốn trả <span class="text-danger">*</span></label>
            <select v-model="returnForm.orderDetailId" class="form-control-modal" @change="recalculateReturnRefund" style="height: 42px;">
              <option v-for="d in selectedOrder?.orderDetails" :key="d.id" :value="d.id">
                {{ d.productName }} (Size: {{ d.size }} | Màu: {{ d.color }} | Đơn giá: {{ formatPrice(d.unitPrice) }})
              </option>
            </select>
          </div>
          
          <div class="form-group-modal">
            <label class="form-label-modal">Số lượng trả <span class="text-danger">*</span></label>
            <select v-model="returnForm.quantity" class="form-control-modal" @change="recalculateReturnRefund" style="height: 42px;">
              <option v-for="n in returnMaxQty" :key="n" :value="n">{{ n }} đôi</option>
            </select>
          </div>
          
          <div class="form-group-modal">
            <label class="form-label-modal">Lý do trả hàng <span class="text-danger">*</span></label>
            <textarea v-model="returnForm.reason" class="form-control-modal" rows="3" placeholder="Ví dụ: Giày bị lỗi bong keo, không giống hình ảnh mô tả..." style="resize: vertical;"></textarea>
          </div>

          <div style="margin-top: 20px; padding: 12px; background-color: #f8fafc; border-radius: 8px; border: 1px solid #e2e8f0; display: flex; justify-content: space-between; align-items: center;">
            <span style="font-size: 0.9rem; color: #475569; font-weight: 500;">Số tiền hoàn trả dự kiến:</span>
            <strong style="font-size: 1.15rem; color: #10b981;">{{ formatPrice(returnForm.tienHoanTra) }}</strong>
          </div>
          <div style="font-size: 0.75rem; color: #94a3b8; margin-top: 4px; padding-left: 4px;">
            * Lưu ý: Số tiền hoàn lại đã khấu trừ theo tỉ lệ mã giảm giá voucher được sử dụng cho đơn hàng gốc (nếu có).
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-secondary" @click="showReturnModal = false" style="padding: 8px 16px; border: 1px solid #cbd5e1; border-radius: 8px; background: #ffffff; cursor: pointer;">Hủy bỏ</button>
          <button class="btn-primary" @click="submitReturnRequest" :disabled="returnForm.submitting" style="padding: 8px 16px; border: none; border-radius: 8px; background: #dc2626; color: #ffffff; cursor: pointer; font-weight: 600;">
            {{ returnForm.submitting ? 'Đang gửi...' : 'Gửi yêu cầu trả hàng' }}
          </button>
        </div>
      </div>
    </div>

    <!-- EXCHANGE REQUEST MODAL -->
    <div v-if="showExchangeModal" class="modal-overlay" @click.self="showExchangeModal = false">
      <div class="modal-content-container">
        <div class="modal-header">
          <h3 class="modal-title">🔄 Yêu cầu Đổi size / màu sắc giày</h3>
          <button class="btn-close-modal" @click="showExchangeModal = false">&times;</button>
        </div>
        <div class="modal-body">
          <div class="form-group-modal">
            <label class="form-label-modal">Chọn sản phẩm muốn đổi <span class="text-danger">*</span></label>
            <select v-model="exchangeForm.orderDetailId" class="form-control-modal" @change="loadCustomerExchangeVariants" style="height: 42px;">
              <option v-for="d in selectedOrder?.orderDetails" :key="d.id" :value="d.id">
                {{ d.productName }} (Size: {{ d.size }} | Màu: {{ d.color }})
              </option>
            </select>
          </div>
          
          <div class="form-group-modal">
            <label class="form-label-modal">Số lượng đổi <span class="text-danger">*</span></label>
            <select v-model="exchangeForm.quantity" class="form-control-modal" @change="recalculateExchangeDifference" style="height: 42px;">
              <option v-for="n in exchangeMaxQty" :key="n" :value="n">{{ n }} đôi</option>
            </select>
          </div>

          <!-- Select new size/color grid -->
          <div class="form-group-modal">
            <label class="form-label-modal">Chọn Size / Màu sắc muốn đổi sang <span class="text-danger">*</span></label>
            
            <div v-if="loadingVariants" style="text-align: center; padding: 12px; color: #64748b; font-size: 0.9rem;">
              ⏳ Đang tải danh sách kích cỡ có sẵn...
            </div>
            <div v-else-if="exchangeVariants.length === 0" style="padding: 12px; background-color: #fef2f2; border: 1px solid #fee2e2; border-radius: 8px; color: #ef4444; font-size: 0.9rem;">
              ⚠️ Không tìm thấy biến thể size/màu khác còn tồn kho cho sản phẩm này.
            </div>
            <div v-else class="variants-grid-modal">
              <div 
                v-for="v in exchangeVariants" 
                :key="v.id"
                :class="['variant-card-modal', { active: exchangeForm.newProductVariantId === v.id, disabled: v.soLuongTon === 0 }]"
                @click="selectCustomerNewVariant(v)"
              >
                <div style="font-weight: 600; font-size: 0.85rem; color: #1e293b;">Size {{ v.giaTriKichCo }} | {{ v.tenMauSac }}</div>
                <div style="font-size: 0.75rem; color: #64748b; margin-top: 2px;">Còn: {{ v.soLuongTon }} đôi</div>
                <div style="font-size: 0.8rem; font-weight: 700; color: #0284c7; margin-top: 4px;">{{ formatPrice(v.giaBan) }}</div>
              </div>
            </div>
          </div>
          
          <div class="form-group-modal">
            <label class="form-label-modal">Lý do đổi hàng <span class="text-danger">*</span></label>
            <textarea v-model="exchangeForm.reason" class="form-control-modal" rows="3" placeholder="Ví dụ: Giày bị chật quá, muốn đổi tăng lên 1 size..." style="resize: vertical;"></textarea>
          </div>

          <div style="margin-top: 20px; padding: 12px; background-color: #f8fafc; border-radius: 8px; border: 1px solid #e2e8f0; display: flex; flex-direction: column; gap: 6px;">
            <div style="display: flex; justify-content: space-between; align-items: center; font-size: 0.9rem;">
              <span style="color: #475569;">Phí chênh lệch giá giày (đổi sang):</span>
              <strong :style="{ color: exchangeForm.tienHoanTra >= 0 ? '#10b981' : '#ef4444' }">
                {{ exchangeForm.tienHoanTra >= 0 ? 'Được hoàn trả: ' : 'Phải thanh toán thêm: ' }}
                {{ formatPrice(Math.abs(exchangeForm.tienHoanTra)) }}
              </strong>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-secondary" @click="showExchangeModal = false" style="padding: 8px 16px; border: 1px solid #cbd5e1; border-radius: 8px; background: #ffffff; cursor: pointer;">Hủy bỏ</button>
          <button class="btn-primary" @click="submitExchangeRequest" :disabled="exchangeForm.submitting" style="padding: 8px 16px; border: none; border-radius: 8px; background: #0284c7; color: #ffffff; cursor: pointer; font-weight: 600;">
            {{ exchangeForm.submitting ? 'Đang gửi...' : 'Gửi yêu cầu đổi hàng' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, reactive } from 'vue';
import { useRoute } from 'vue-router';
import { useAuthStore } from '../stores/auth';
import * as orderService from '../services/orderService';
import * as productService from '../services/productService';
import * as returnService from '../services/returnService';

const route = useRoute();
const authStore = useAuthStore();

const activeTab = ref('orders');
const isLoading = ref(false);
const fetchOrdersError = ref('');
const ordersList = ref([]);
const selectedOrder = ref(null);
const showAllDemoOrders = ref(false);

const tabs = [
  { id: 'orders', name: 'Đơn hàng của tôi', icon: '📦' },
  { id: 'returns', name: 'Yêu cầu đổi/trả', icon: '🔄' },
  { id: 'notifications', name: 'Thông báo nhận', icon: '🔔' },
  { id: 'profile', name: 'Hồ sơ tài khoản', icon: '👤' },
  { id: 'security', name: 'Bảo mật & mật khẩu', icon: '🔒' }
];

const timelineStages = [
  { id: 'placed', name: 'Chờ xác nhận', icon: '📝' },
  { id: 'processed', name: 'Đang xử lý', icon: '⚙️' },
  { id: 'dispatched', name: 'Đang vận chuyển', icon: '🚚' },
  { id: 'delivered', name: 'Đã giao hàng thành công', icon: '🏠' }
];

// Profile Form ref
const profileForm = ref({
  hoTen: '',
  phone: '0901234567',
  email: 'customer@gofit.vn',
  diaChi: 'Số 12, Đường Lê Lợi, Quận 1, TP. Hồ Chí Minh'
});
const isEditingProfile = ref(false);

// Security form ref
const securityForm = ref({
  current: '',
  new: '',
  confirm: ''
});

const localNotifications = ref([
  { id: 1, title: 'Vận chuyển đơn hàng', desc: 'Đơn hàng của bạn đã được bàn giao thành công cho bưu tá GHTK giao nhận.', time: '5 phút trước', icon: '🚚', unread: true },
  { id: 2, title: 'Thanh toán thành công', desc: 'Giao dịch thanh toán qua cổng VNPAY trị giá đơn hàng đã được đối soát thành công.', time: '8 phút trước', icon: '💳', unread: true },
  { id: 3, title: 'Khởi tạo đơn hàng', desc: 'Hệ thống GOFIT đã tiếp nhận thông tin đơn hàng mới của bạn.', time: '10 phút trước', icon: '📝', unread: false }
]);

// Return/Exchange states
const customerReturnsList = ref([]);
const loadingCustomerReturns = ref(false);

const showReturnModal = ref(false);
const returnForm = reactive({
  orderDetailId: null,
  quantity: 1,
  reason: '',
  tienHoanTra: 0,
  submitting: false
});

const returnMaxQty = computed(() => {
  if (!selectedOrder.value || !returnForm.orderDetailId) return 1;
  const detail = selectedOrder.value.orderDetails.find(d => d.id === returnForm.orderDetailId);
  return detail ? detail.quantity : 1;
});

const showExchangeModal = ref(false);
const exchangeForm = reactive({
  orderDetailId: null,
  quantity: 1,
  newProductVariantId: null,
  reason: '',
  phiDoiTra: 0,
  tienHoanTra: 0,
  submitting: false
});

const exchangeMaxQty = computed(() => {
  if (!selectedOrder.value || !exchangeForm.orderDetailId) return 1;
  const detail = selectedOrder.value.orderDetails.find(d => d.id === exchangeForm.orderDetailId);
  return detail ? detail.quantity : 1;
});

const loadingVariants = ref(false);
const exchangeVariants = ref([]);
const selectedNewVariantObj = ref(null);

async function fetchCustomerReturns() {
  loadingCustomerReturns.value = true;
  try {
    const params = {
      page: 0,
      size: 1000
    };
    const response = await returnService.getReturns(params);
    const allList = response.data.content || response.data || [];
    customerReturnsList.value = allList.filter(r => 
      (authStore.user?.soDienThoai && r.customerPhone === authStore.user.soDienThoai) || 
      (authStore.user?.hoTen && r.customerName === authStore.user.hoTen)
    );
  } catch (err) {
    console.error('Lỗi tải đổi trả:', err);
  } finally {
    loadingCustomerReturns.value = false;
  }
}

watch(activeTab, (newTab) => {
  if (newTab === 'returns') {
    fetchCustomerReturns();
  }
});

function recalculateReturnRefund() {
  if (!selectedOrder.value || !returnForm.orderDetailId) return;
  const detail = selectedOrder.value.orderDetails.find(d => d.id === returnForm.orderDetailId);
  if (!detail) return;
  
  const originalAmount = detail.unitPrice * returnForm.quantity;
  const orderSubtotal = selectedOrder.value.orderDetails.reduce((sum, item) => sum + (item.subTotal || (item.unitPrice * item.quantity)), 0);
  
  let voucherDiscountProportion = 0;
  const totalDiscount = selectedOrder.value.tienGiamGia || 0;
  const memberDiscount = selectedOrder.value.tienGiamGiaThanhVien || 0;
  const voucherDiscount = Math.max(0, totalDiscount - memberDiscount);
  
  if (orderSubtotal > 0 && voucherDiscount > 0) {
    voucherDiscountProportion = (voucherDiscount * originalAmount) / orderSubtotal;
  }
  
  returnForm.tienHoanTra = Math.max(0, Math.round(originalAmount - voucherDiscountProportion));
}

function recalculateExchangeDifference() {
  if (!selectedOrder.value || !exchangeForm.orderDetailId) return;
  const detail = selectedOrder.value.orderDetails.find(d => d.id === exchangeForm.orderDetailId);
  if (!detail) return;
  
  const originalAmount = detail.unitPrice * exchangeForm.quantity;
  let newAmount = originalAmount;
  
  if (selectedNewVariantObj.value) {
    newAmount = selectedNewVariantObj.value.giaBan * exchangeForm.quantity;
  }
  
  exchangeForm.tienHoanTra = Math.round(originalAmount - newAmount - exchangeForm.phiDoiTra);
}

function openReturnModal(order) {
  selectedOrder.value = order;
  if (order.orderDetails && order.orderDetails.length > 0) {
    returnForm.orderDetailId = order.orderDetails[0].id;
    returnForm.quantity = 1;
    returnForm.reason = '';
    returnForm.tienHoanTra = 0;
    recalculateReturnRefund();
    showReturnModal.value = true;
  } else {
    alert('Không tìm thấy sản phẩm trong đơn hàng.');
  }
}

function openExchangeModal(order) {
  selectedOrder.value = order;
  if (order.orderDetails && order.orderDetails.length > 0) {
    exchangeForm.orderDetailId = order.orderDetails[0].id;
    exchangeForm.quantity = 1;
    exchangeForm.newProductVariantId = null;
    exchangeForm.reason = '';
    exchangeForm.phiDoiTra = 0;
    exchangeForm.tienHoanTra = 0;
    selectedNewVariantObj.value = null;
    exchangeVariants.value = [];
    showExchangeModal.value = true;
    loadCustomerExchangeVariants();
  } else {
    alert('Không tìm thấy sản phẩm trong đơn hàng.');
  }
}

async function loadCustomerExchangeVariants() {
  if (!selectedOrder.value || !exchangeForm.orderDetailId) return;
  const detail = selectedOrder.value.orderDetails.find(d => d.id === exchangeForm.orderDetailId);
  if (!detail) return;
  
  loadingVariants.value = true;
  exchangeVariants.value = [];
  exchangeForm.newProductVariantId = null;
  selectedNewVariantObj.value = null;
  
  try {
    const resProducts = await productService.getProducts({ page: 0, size: 1000 });
    const products = resProducts.data.content || resProducts.data || [];
    
    let currentProduct = null;
    for (const p of products) {
      const vList = p.bienTheList || [];
      if (vList.some(v => v.maSku === detail.sku)) {
        currentProduct = p;
        break;
      }
    }
    
    if (currentProduct) {
      exchangeVariants.value = (currentProduct.bienTheList || []).filter(v => v.maSku !== detail.sku);
    }
  } catch (err) {
    console.error('Lỗi khi tải biến thể đổi hàng:', err);
  } finally {
    loadingVariants.value = false;
    recalculateExchangeDifference();
  }
}

function selectCustomerNewVariant(v) {
  if (v.soLuongTon === 0) return;
  exchangeForm.newProductVariantId = v.id;
  selectedNewVariantObj.value = v;
  recalculateExchangeDifference();
}

async function submitReturnRequest() {
  if (!returnForm.reason.trim()) {
    alert('Vui lòng nhập lý do trả hàng.');
    return;
  }
  
  returnForm.submitting = true;
  try {
    const payload = {
      orderId: selectedOrder.value.id || selectedOrder.value.maHoaDon,
      orderDetailId: returnForm.orderDetailId,
      quantity: returnForm.quantity,
      requestType: 0,
      reason: returnForm.reason,
      newProductVariantId: null,
      phiDoiTra: 0,
      tienHoanTra: returnForm.tienHoanTra,
      note: 'Yêu cầu từ Khách hàng Online',
      staffUserId: null
    };
    
    await returnService.createReturn(payload);
    alert('Gửi yêu cầu trả hàng thành công! Cửa hàng sẽ xét duyệt sớm nhất.');
    showReturnModal.value = false;
    activeTab.value = 'returns';
    fetchCustomerReturns();
  } catch (err) {
    console.error('Lỗi gửi yêu cầu trả hàng:', err);
    alert(err.response?.data?.message || 'Không thể gửi yêu cầu trả hàng. Vui lòng thử lại.');
  } finally {
    returnForm.submitting = false;
  }
}

async function submitExchangeRequest() {
  if (!exchangeForm.newProductVariantId) {
    alert('Vui lòng chọn size/màu sắc muốn đổi sang.');
    return;
  }
  if (!exchangeForm.reason.trim()) {
    alert('Vui lòng nhập lý do đổi hàng.');
    return;
  }
  
  exchangeForm.submitting = true;
  try {
    const payload = {
      orderId: selectedOrder.value.id || selectedOrder.value.maHoaDon,
      orderDetailId: exchangeForm.orderDetailId,
      quantity: exchangeForm.quantity,
      requestType: 1,
      reason: exchangeForm.reason,
      newProductVariantId: exchangeForm.newProductVariantId,
      phiDoiTra: exchangeForm.phiDoiTra,
      tienHoanTra: exchangeForm.tienHoanTra,
      note: 'Yêu cầu từ Khách hàng Online',
      staffUserId: null
    };
    
    await returnService.createReturn(payload);
    alert('Gửi yêu cầu đổi hàng thành công! Cửa hàng sẽ xét duyệt sớm nhất.');
    showExchangeModal.value = false;
    activeTab.value = 'returns';
    fetchCustomerReturns();
  } catch (err) {
    console.error('Lỗi gửi yêu cầu đổi hàng:', err);
    alert(err.response?.data?.message || 'Không thể gửi yêu cầu đổi hàng. Vui lòng thử lại.');
  } finally {
    exchangeForm.submitting = false;
  }
}

function getReturnStatusText(status) {
  switch (status) {
    case 0: return 'Chờ xử lý';
    case 1: return 'Đang xử lý';
    case 2: return 'Đã hoàn thành';
    case 3: return 'Đã từ chối';
    default: return 'Không rõ';
  }
}

function getReturnStatusClass(status) {
  switch (status) {
    case 0: return 'status-pending';
    case 1: return 'status-processing';
    case 2: return 'status-completed';
    case 3: return 'status-cancelled';
    default: return '';
  }
}

onMounted(async () => {
  // Sync profileForm with authStore user if exists
  if (authStore.user) {
    profileForm.value.hoTen = authStore.user.hoTen || '';
    profileForm.value.phone = authStore.user.soDienThoai || '0901234567';
    profileForm.value.email = authStore.user.email || 'customer@gofit.vn';
    profileForm.value.diaChi = authStore.user.diaChi || 'Số 12, Đường Lê Lợi, Quận 1, TP. Hồ Chí Minh';
  }
  await loadOrders();
  await fetchCustomerReturns();
});

// Sync profileForm and reload orders when authStore user changes
watch(() => authStore.user, (newVal) => {
  if (newVal) {
    profileForm.value.hoTen = newVal.hoTen || '';
    profileForm.value.phone = newVal.soDienThoai || '0901234567';
    profileForm.value.email = newVal.email || 'customer@gofit.vn';
    profileForm.value.diaChi = newVal.diaChi || 'Số 12, Đường Lê Lợi, Quận 1, TP. Hồ Chí Minh';
    loadOrders();
  }
}, { immediate: true, deep: true });

// Reload orders list whenever user navigates back to /account
watch(() => route.path, (newPath) => {
  if (newPath === '/account') {
    loadOrders();
  }
});

async function loadOrders() {
  isLoading.value = true;
  fetchOrdersError.value = '';
  try {
    const params = {};
    if (authStore.user) {
      const userRole = authStore.user.vaiTro || '';
      const isAdminOrStaff = userRole === 'ADMIN' || userRole === 'ROLE_ADMIN' || userRole === 'STAFF' || userRole === 'ROLE_STAFF';
      if (!isAdminOrStaff) {
        // Lọc theo tên đăng nhập hoặc số điện thoại của tài khoản khách hàng thực
        params.keyword = authStore.user.tenDangNhap || authStore.user.soDienThoai;
      }
    }
    params.size = 100; // Tăng kích thước để đảm bảo tải đủ đơn hàng thực
    const response = await orderService.getOrders(params);
    const allOrders = response.data?.content || response.data || [];
    ordersList.value = allOrders;

    // Thiết lập đơn hàng được theo dõi ban đầu
    const filtered = filteredOrders.value;
    if (filtered.length > 0) {
      selectedOrder.value = filtered[0];
    } else {
      selectedOrder.value = null;
    }
  } catch (error) {
    console.error('Lỗi tải danh sách đơn hàng:', error);
    fetchOrdersError.value = 'Không thể đồng bộ dữ liệu hóa đơn từ máy chủ API.';
  } finally {
    isLoading.value = false;
  }
}

const filteredOrders = computed(() => {
  const allOrders = ordersList.value;
  const userRole = authStore.user?.vaiTro || '';
  const isAdminOrStaff = userRole === 'ADMIN' || userRole === 'ROLE_ADMIN' || userRole === 'STAFF' || userRole === 'ROLE_STAFF';
  
  if (isAdminOrStaff) {
    // Sort by created Date / ID descending
    return [...allOrders].sort((a, b) => b.id - a.id);
  }
  
  if (!authStore.user) {
    return [];
  }
  
  const currentUsername = (authStore.user.tenDangNhap || '').toLowerCase();
  const currentPhone = authStore.user.soDienThoai;
  
  const results = allOrders.filter(o => {
    const matchUser = o.customerUsername && o.customerUsername.toLowerCase() === currentUsername;
    const matchPhone = o.customerPhone && o.customerPhone === currentPhone;
    return matchUser || matchPhone;
  });

  return [...results].sort((a, b) => b.id - a.id);
});

const currentStageIdx = computed(() => {
  if (!selectedOrder.value) return -1;
  const status = selectedOrder.value.status !== undefined ? selectedOrder.value.status : selectedOrder.value.trangThai;
  if (status === 4) return -1; // Cancelled
  return status; // 0, 1, 2, 3 maps directly to index 0, 1, 2, 3
});

function getStageTime(stageId, idx) {
  if (!selectedOrder.value) return '';
  
  const createdStr = selectedOrder.value.createdDate || selectedOrder.value.ngayTao;
  if (!createdStr) return '';
  
  if (idx > currentStageIdx.value) return ''; // Future stages have no date
  
  const date = new Date(createdStr);
  if (idx === 1) date.setMinutes(date.getMinutes() + 2);
  if (idx === 2) date.setMinutes(date.getMinutes() + 5);
  if (idx === 3) date.setMinutes(date.getMinutes() + 15);
  
  return formatTimeLabel(date);
}

function formatTimeLabel(date) {
  const d = new Date(date);
  const day = d.getDate().toString().padStart(2, '0');
  const month = (d.getMonth() + 1).toString().padStart(2, '0');
  const hours = d.getHours().toString().padStart(2, '0');
  const minutes = d.getMinutes().toString().padStart(2, '0');
  return `${day}/${month} ${hours}:${minutes}`;
}

function formatDateTimeStr(dateTimeStr) {
  if (!dateTimeStr) return '12/06 20:00';
  const d = new Date(dateTimeStr);
  const day = d.getDate().toString().padStart(2, '0');
  const month = (d.getMonth() + 1).toString().padStart(2, '0');
  const year = d.getFullYear();
  const hours = d.getHours().toString().padStart(2, '0');
  const minutes = d.getMinutes().toString().padStart(2, '0');
  return `${day}/${month}/${year} ${hours}:${minutes}`;
}

function getStatusLabel(status) {
  switch (status) {
    case 0: return 'Chờ xác nhận';
    case 1: return 'Đang xử lý';
    case 2: return 'Đang vận chuyển';
    case 3: return 'Đã giao hàng';
    case 4: return 'Đã hủy';
    default: return 'Không rõ';
  }
}

function getStatusClass(status) {
  switch (status) {
    case 0: return 'status-pending';
    case 1: return 'status-processing';
    case 2: return 'status-shipping';
    case 3: return 'status-completed';
    case 4: return 'status-cancelled';
    default: return '';
  }
}

function truncatePaymentMethod(method) {
  if (!method) return 'COD';
  if (method.includes('|')) {
    return method.split('|')[0].trim();
  }
  return method;
}

function selectOrder(order) {
  selectedOrder.value = order;
  // Scroll smoothly to top of tracking stepper block
  const element = document.querySelector('.active-order-card');
  if (element) {
    element.scrollIntoView({ behavior: 'smooth', block: 'center' });
  }
}

function getInitials(name) {
  if (!name) return 'C';
  const parts = name.trim().split(' ');
  if (parts.length > 1) {
    return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
  }
  return name.substring(0, 2).toUpperCase();
}
import { formatPrice, formatDateTime } from '../utils/format';

function clearAllNotifs() {
  localNotifications.value.forEach(n => n.unread = false);
  alert('Đã đánh dấu đọc toàn bộ thông báo.');
}

function saveProfile() {
  if (!profileForm.value.hoTen.trim()) {
    alert('Vui lòng nhập họ và tên!');
    return;
  }
  
  const updatedUser = {
    ...authStore.user,
    hoTen: profileForm.value.hoTen,
    soDienThoai: profileForm.value.phone,
    email: profileForm.value.email,
    diaChi: profileForm.value.diaChi
  };
  
  authStore.user = updatedUser;
  localStorage.setItem('user', JSON.stringify(updatedUser));
  isEditingProfile.value = false;
  
  localNotifications.value.unshift({
    id: Date.now(),
    title: 'Cập nhật tài khoản',
    desc: 'Thông tin tài khoản cá nhân mặc định đã được cập nhật thành công.',
    time: 'Vừa xong',
    icon: '👤',
    unread: true
  });
  
  alert('Lưu thay đổi hồ sơ tài khoản thành công!');
}

function cancelEditProfile() {
  isEditingProfile.value = false;
  if (authStore.user) {
    profileForm.value.hoTen = authStore.user.hoTen || '';
    profileForm.value.phone = authStore.user.soDienThoai || '0901234567';
    profileForm.value.email = authStore.user.email || 'customer@gofit.vn';
    profileForm.value.diaChi = authStore.user.diaChi || 'Số 12, Đường Lê Lợi, Quận 1, TP. Hồ Chí Minh';
  }
}

function updatePassword() {
  if (!securityForm.value.current || !securityForm.value.new || !securityForm.value.confirm) {
    alert('Vui lòng nhập đầy đủ các thông tin mật khẩu!');
    return;
  }
  if (securityForm.value.new !== securityForm.value.confirm) {
    alert('Mật khẩu mới và xác nhận mật khẩu nhập lại không khớp nhau!');
    return;
  }
  
  localNotifications.value.unshift({
    id: Date.now(),
    title: 'Thay đổi bảo mật',
    desc: 'Mật khẩu đăng nhập tài khoản của bạn đã được thay đổi thành công.',
    time: 'Vừa xong',
    icon: '🔒',
    unread: true
  });
  
  alert('Cập nhật mật khẩu tài khoản thành công! (Mô phỏng)');
  securityForm.value.current = '';
  securityForm.value.new = '';
  securityForm.value.confirm = '';
}

function resolveImageUrl(url) {
  if (!url) return '/gofit_default_shoe.png';
  if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('data:')) {
    return url;
  }
  const cleanPath = url.startsWith('/') ? url : '/' + url;
  return 'http://localhost:8080' + cleanPath;
}

function getDetailImage(detail) {
  if (detail && detail.imageUrl) {
    return resolveImageUrl(detail.imageUrl);
  }
  const name = detail.productName || '';
  if (!name) return '/gofit_default_shoe.png';
  const nameLower = name.toLowerCase();
  if (nameLower.includes('nike')) {
    return '/nike_airmax.png';
  } else if (nameLower.includes('adidas')) {
    return '/adidas_ub.png';
  } else if (nameLower.includes('biti')) {
    return '/bitis_hunter.png';
  }
  return '/gofit_default_shoe.png';
}

function handleImageError(e) {
  e.target.src = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><path d="M15 65 L45 65 L75 55 L85 35 L75 25 L55 35 L40 50 Z" fill="%230082C3" stroke="white" stroke-width="1.5"/><circle cx="45" cy="65" r="5" fill="%23002D62"/><circle cx="75" cy="55" r="5" fill="%23002D62"/></svg>';
}

function extractShippingFee(deliveryAddress) {
  if (!deliveryAddress) return 0;
  const match = deliveryAddress.match(/Phí:\s*(\d+)đ/);
  return match ? parseInt(match[1]) : 0;
}

function extractCarrierName(deliveryAddress) {
  if (!deliveryAddress) return 'Giao hàng tiêu chuẩn';
  const match = deliveryAddress.match(/Carrier:\s*([^|)]+)/);
  return match ? match[1].trim() : 'Giao hàng tiêu chuẩn';
}

function getCleanAddress(deliveryAddress) {
  if (!deliveryAddress) return '';
  return deliveryAddress.replace(/\s*\(Carrier:[^)]+\)/, '');
}

function getOrderSubtotal(order) {
  if (!order) return 0;
  if (order.orderDetails && order.orderDetails.length > 0) {
    return order.orderDetails.reduce((sum, item) => sum + (item.subTotal || (item.unitPrice * item.quantity)), 0);
  }
  return (order.totalAmount || order.tongTien || 0) + (order.tienGiamGia || 0);
}

function getOrderOriginalSubtotal(order) {
  if (!order) return 0;
  if (order.orderDetails && order.orderDetails.length > 0) {
    return order.orderDetails.reduce((sum, item) => {
      const originalPrice = item.giaNiemYet && item.giaNiemYet > item.unitPrice ? item.giaNiemYet : item.unitPrice;
      return sum + (originalPrice * item.quantity);
    }, 0);
  }
  return (order.totalAmount || order.tongTien || 0) + (order.tienGiamGia || 0);
}

function getOrderProductCampaignDiscount(order) {
  if (!order) return 0;
  const original = getOrderOriginalSubtotal(order);
  const selling = getOrderSubtotal(order);
  return Math.max(original - selling, 0);
}

function getMemberRankPercent(rank) {
  if (!rank) return '';
  const r = rank.toUpperCase();
  if (r === 'SILVER') return 'Giảm 2%';
  if (r === 'GOLD') return 'Giảm 5%';
  if (r === 'DIAMOND') return 'Giảm 10%';
  return '';
}

let trackingPollingInterval = null;

function startTrackingPolling() {
  if (trackingPollingInterval) clearInterval(trackingPollingInterval);
  if (!selectedOrder.value || !selectedOrder.value.id) return;
  
  const status = selectedOrder.value.status !== undefined ? selectedOrder.value.status : selectedOrder.value.trangThai;
  if (status === 3 || status === 4) return; // Completed or cancelled, no need to poll
  
  trackingPollingInterval = setInterval(async () => {
    if (!selectedOrder.value || !selectedOrder.value.id) return;
    try {
      const response = await orderService.getOrder(selectedOrder.value.id);
      const data = response.value ? response.value : (response.data ? response.data : null);
      if (data) {
        // Update selectedOrder
        selectedOrder.value = data;
        
        // Also update in ordersList to sync status badges and list data
        const idx = ordersList.value.findIndex(o => o.id === data.id);
        if (idx !== -1) {
          ordersList.value[idx] = data;
        }
        
        const currentStatus = data.status !== undefined ? data.status : data.trangThai;
        if (currentStatus === 3 || currentStatus === 4) {
          clearInterval(trackingPollingInterval);
        }
      }
    } catch (error) {
      console.error('Lỗi khi đồng bộ trạng thái theo dõi đơn hàng (polling):', error);
    }
  }, 5000);
}

function stopTrackingPolling() {
  if (trackingPollingInterval) {
    clearInterval(trackingPollingInterval);
    trackingPollingInterval = null;
  }
}

watch(() => selectedOrder.value?.id, (newId) => {
  stopTrackingPolling();
  if (newId) {
    startTrackingPolling();
  }
}, { immediate: true });

onUnmounted(() => {
  stopTrackingPolling();
});
// formatDateTime is imported globally

function getOrderLogs(order) {
  if (!order) return [];
  const logs = [];
  const createdStr = order.createdDate || order.ngayTao;
  if (!createdStr) return [];
  
  const createdDate = new Date(createdStr);
  const status = order.status !== undefined ? order.status : order.trangThai;
  
  logs.push({
    title: 'Đơn hàng đã đặt thành công',
    desc: 'Hệ thống đã ghi nhận đơn hàng. Chờ người bán xác nhận và đóng gói.',
    time: formatDateTime(createdDate),
    icon: '📝',
    class: 'completed'
  });
  
  if (status >= 1 && status !== 4) {
    const confTime = new Date(createdDate.getTime() + 2 * 60 * 1000);
    logs.push({
      title: 'Đã xác nhận đơn hàng',
      desc: 'Nhân viên kho đã kiểm tra tồn kho, chuẩn bị đóng gói sản phẩm.',
      time: formatDateTime(confTime),
      icon: '✔️',
      class: 'completed'
    });
  }
  
  if (status >= 2 && status !== 4) {
    const shipTime = new Date(createdDate.getTime() + 5 * 60 * 1000);
    logs.push({
      title: 'Đơn hàng đang được giao',
      desc: `Đơn hàng đã được bàn giao cho đối tác bưu tá.`,
      time: formatDateTime(shipTime),
      icon: '🚚',
      class: 'completed'
    });
  }
  
  if (status === 3) {
    const compTime = new Date(createdDate.getTime() + 15 * 60 * 1000);
    logs.push({
      title: 'Giao hàng thành công',
      desc: 'Người nhận đã ký xác nhận nhận hàng và thanh toán thành công.',
      time: formatDateTime(compTime),
      icon: '🤝',
      class: 'completed'
    });
  }
  
  if (status === 4) {
    const cancelTime = new Date(createdDate.getTime() + 3 * 60 * 1000);
    logs.push({
      title: 'Đơn hàng đã bị hủy',
      desc: 'Hệ thống ghi nhận trạng thái HỦY đơn hàng. Tồn kho biến thể đã được tự động cộng trả lại.',
      time: formatDateTime(cancelTime),
      icon: '❌',
      class: 'cancelled'
    });
  }
  
  return logs.reverse();
}
</script>

<style scoped>
.account-dashboard-container {
  padding: 1.5rem 0;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 2.5rem;
  align-items: start;
}

/* Sidebar Styling */
.dashboard-sidebar {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-lg);
  padding: 1.75rem 1.25rem;
  box-shadow: 0 4px 12px rgba(0, 45, 98, 0.04);
}

.profile-snapshot-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding-bottom: 1.5rem;
  border-bottom: 1px solid var(--bg-tertiary);
  margin-bottom: 1.5rem;
}

.avatar-circle {
  width: 50px;
  height: 50px;
  background-color: #002d62;
  color: #ffffff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 1.15rem;
  box-shadow: 0 4px 8px rgba(0, 45, 98, 0.15);
}

.profile-meta {
  display: flex;
  flex-direction: column;
}

.profile-name {
  font-size: 0.95rem;
  font-weight: 800;
  color: #002d62;
  margin: 0;
}

.profile-role {
  font-size: 0.78rem;
  color: var(--text-muted);
  font-weight: 600;
}

.sidebar-nav-links {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.sidebar-nav-item {
  width: 100%;
  background: transparent;
  border: none;
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.85rem 1rem;
  border-radius: var(--border-radius-sm);
  color: var(--text-secondary);
  font-weight: 700;
  font-size: 0.9rem;
  text-align: left;
  transition: all 0.2s ease;
  cursor: pointer;
}

.sidebar-nav-item:hover {
  background-color: var(--bg-secondary);
  color: #002d62;
}

.sidebar-nav-item.active {
  background-color: rgba(0, 130, 195, 0.08);
  color: var(--accent-color);
}

.nav-icon {
  font-size: 1.05rem;
}

/* Main Panel Styling */
.dashboard-main-content {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-lg);
  padding: 2.2rem;
  box-shadow: 0 4px 12px rgba(0, 45, 98, 0.04);
  min-height: 520px;
}

.tab-title {
  font-size: 1.45rem;
  font-weight: 900;
  color: #002d62;
  margin-bottom: 1.75rem;
  border-bottom: 2px solid var(--bg-tertiary);
  padding-bottom: 0.85rem;
}

/* Active Order Card & Stepper layout */
.active-order-card {
  background-color: #ffffff;
  border: 1px solid var(--accent-color);
  border-radius: var(--border-radius-md);
  padding: 1.5rem;
  margin-bottom: 2rem;
  box-shadow: 0 4px 12px rgba(0, 130, 195, 0.06);
}

.order-header-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1rem;
  padding-bottom: 1.5rem;
  border-bottom: 1px solid var(--bg-tertiary);
  margin-bottom: 1.75rem;
}

.order-id-block, .order-meta-item {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.muted-label {
  font-size: 0.75rem;
  color: var(--text-muted);
  font-weight: 700;
  text-transform: uppercase;
}

.order-id-val {
  font-size: 1.05rem;
  font-weight: 800;
  color: #002d62;
}

.meta-val {
  font-size: 0.9rem;
  font-weight: 700;
  color: var(--text-secondary);
}

.price-highlight {
  color: var(--accent-color);
  font-weight: 800;
}

.order-meta-item.text-red .meta-val {
  color: #dc3545;
}

/* Order timeline horizontal stepper */
.order-timeline-stepper {
  display: flex;
  justify-content: space-between;
  position: relative;
  margin-bottom: 2rem;
  padding: 0 1rem;
}

.timeline-node {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  z-index: 10;
  flex: 1;
  text-align: center;
}

.node-circle {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: var(--bg-tertiary);
  border: 2px solid var(--glass-border);
  color: var(--text-muted);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 0.95rem;
  transition: all 0.3s ease;
  margin-bottom: 0.65rem;
}

.node-icon {
  line-height: 1;
}

.timeline-node.completed .node-circle {
  background-color: #10b981;
  border-color: #10b981;
  color: #ffffff;
}

/* Highlight active stage in Cyan */
.timeline-node.active .node-circle {
  background-color: var(--accent-color);
  border-color: var(--accent-color);
  color: #ffffff;
  box-shadow: 0 0 0 4px rgba(0, 130, 195, 0.25);
}

.stage-name {
  font-size: 0.82rem;
  font-weight: 800;
  color: var(--text-muted);
  display: block;
}

.timeline-node.completed .stage-name,
.timeline-node.active .stage-name {
  color: #002d62;
}

.stage-time {
  font-size: 0.72rem;
  color: var(--text-muted);
  font-weight: 500;
}

/* Horizontal connectors */
.step-connector-line {
  position: absolute;
  top: 19px;
  left: calc(50% + 20px);
  width: calc(100% - 40px);
  height: 2px;
  background-color: var(--bg-tertiary);
  z-index: 1;
  transition: background-color 0.3s ease;
}

.step-connector-line.completed {
  background-color: #10b981;
}

/* Cancelled Order Banner */
.order-cancelled-banner {
  background-color: #fee2e2;
  border: 1px solid #fca5a5;
  color: #b91c1c;
  padding: 1.25rem;
  border-radius: var(--border-radius-sm);
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.cancelled-icon {
  font-size: 2.2rem;
}

.cancelled-details h4 {
  font-size: 1rem;
  font-weight: 800;
  margin-bottom: 0.25rem;
}

.cancelled-details p {
  font-size: 0.82rem;
  line-height: 1.4;
  margin: 0;
}

/* Order Item Rows in Details */
.order-items-preview-section {
  background-color: var(--bg-secondary);
  border-radius: var(--border-radius-sm);
  padding: 1.25rem;
  border: 1px solid var(--glass-border);
}

.section-subtitle {
  font-size: 0.88rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 1rem;
  text-transform: uppercase;
}

.preview-item-row {
  display: flex;
  align-items: center;
  gap: 1.25rem;
  margin-bottom: 0.85rem;
  border-bottom: 1px solid rgba(0,0,0,0.02);
  padding-bottom: 0.85rem;
}

.preview-item-row:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.item-thumb {
  width: 65px;
  height: 65px;
  object-fit: contain;
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-sm);
  padding: 0.25rem;
}

.item-info {
  flex-grow: 1;
  display: flex;
  flex-direction: column;
}

.item-name {
  font-size: 0.9rem;
  font-weight: 800;
  color: #0f172a;
  margin: 0;
}

.item-variant {
  font-size: 0.78rem;
  color: var(--text-secondary);
}

.item-pricing {
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.item-qty {
  font-size: 0.85rem;
  color: var(--text-muted);
  font-weight: 700;
}

.item-subprice {
  font-size: 0.9rem;
  font-weight: 800;
  color: #002d62;
}

.order-preview-note-box {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: 4px;
  padding: 0.65rem 0.85rem;
  font-size: 0.78rem;
  color: var(--text-secondary);
  margin-top: 0.75rem;
  line-height: 1.4;
}

.shipping-address-box {
  border-left: 3px solid var(--accent-color);
}

.empty-orders-panel {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 3.5rem 2rem;
  border: 2px dashed var(--glass-border);
  border-radius: var(--border-radius-lg);
  margin-top: 1rem;
}

.empty-icon {
  font-size: 3.5rem;
  margin-bottom: 1.25rem;
}

.empty-orders-panel h3 {
  font-size: 1.25rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 0.5rem;
}

.empty-orders-panel p {
  font-size: 0.9rem;
  color: var(--text-secondary);
  margin-bottom: 1.75rem;
  max-width: 420px;
}

.btn-shop-now-gofit {
  background-color: var(--accent-color);
  color: #ffffff;
  font-weight: 800;
  padding: 0.85rem 2rem;
  border-radius: var(--border-radius-sm);
  font-size: 0.9rem;
  box-shadow: 0 4px 10px rgba(0, 130, 195, 0.15);
}

.btn-shop-now-gofit:hover {
  background-color: var(--accent-hover);
}

/* Spinner loader */
.orders-loading-spinner {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 4rem 2rem;
  text-align: center;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 3px solid var(--bg-tertiary);
  border-top-color: var(--accent-color);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin-bottom: 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.orders-error-panel {
  background-color: #fee2e2;
  border: 1px solid #fca5a5;
  color: #b91c1c;
  padding: 1.5rem;
  border-radius: var(--border-radius-sm);
  text-align: center;
  margin-top: 1rem;
}

/* History table */
.order-history-table-wrapper {
  overflow-x: auto;
  margin-top: 1rem;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-sm);
  margin-bottom: 1.5rem;
}

.order-history-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
  font-size: 0.85rem;
}

.order-history-table th {
  background-color: var(--bg-secondary);
  color: #002d62;
  font-weight: 800;
  padding: 0.85rem 1rem;
  border-bottom: 1px solid var(--glass-border);
  white-space: nowrap;
}

.order-history-table td {
  padding: 0.85rem 1rem;
  border-bottom: 1px solid var(--glass-border);
  color: var(--text-secondary);
  vertical-align: middle;
}

.order-history-table tr:hover {
  background-color: rgba(0, 45, 98, 0.01);
}

.order-history-table tr.active-row {
  background-color: rgba(0, 130, 195, 0.03);
}

.status-badge {
  display: inline-block;
  font-size: 0.72rem;
  font-weight: 800;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
}

.status-pending {
  background-color: #fef3c7;
  color: #d97706;
  border: 1px solid #fcd34d;
}

.status-processing {
  background-color: #dbeafe;
  color: #1d4ed8;
  border: 1px solid #bfdbfe;
}

.status-shipping {
  background-color: #f3e8ff;
  color: #7e22ce;
  border: 1px solid #e9d5ff;
}

.status-completed {
  background-color: #d1fae5;
  color: #047857;
  border: 1px solid #a7f3d0;
}

.status-cancelled {
  background-color: #fee2e2;
  color: #b91c1c;
  border: 1px solid #fca5a5;
}

.btn-track-order {
  background-color: var(--accent-color);
  color: #ffffff;
  border: none;
  font-size: 0.75rem;
  font-weight: 800;
  padding: 0.35rem 0.65rem;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.btn-track-order:hover:not(:disabled) {
  background-color: var(--accent-hover);
}

.btn-track-order.current {
  background-color: #002d62;
  cursor: default;
}

/* Demo simulation toggle box */
.demo-toggle-box {
  background-color: rgba(0, 130, 195, 0.02);
  border: 1px dashed var(--accent-color);
  padding: 1.25rem;
  border-radius: 6px;
  margin-top: 1.5rem;
  text-align: center;
}

.demo-toggle-box p {
  font-size: 0.78rem;
  color: var(--text-secondary);
  margin-bottom: 0.65rem;
}

.btn-demo-toggle {
  background-color: #ffffff;
  border: 1px solid var(--accent-color);
  color: var(--accent-color);
  font-size: 0.78rem;
  font-weight: 800;
  padding: 0.4rem 0.85rem;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-demo-toggle:hover {
  background-color: rgba(0, 130, 195, 0.05);
}

/* Notifications center tab design */
.notif-panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.btn-clear-all-notifs {
  background: none;
  border: none;
  font-size: 0.82rem;
  color: var(--accent-color);
  font-weight: 700;
  cursor: pointer;
}

.btn-clear-all-notifs:hover {
  text-decoration: underline;
}

.notifications-list-stack {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.notif-card-item {
  display: flex;
  gap: 1.25rem;
  padding: 1.25rem;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-md);
  background-color: #ffffff;
  transition: all 0.2s ease;
  position: relative;
}

.notif-card-item.unread {
  background-color: #f0f7ff;
  border-color: #c0dfff;
}

.notif-badge-icon {
  font-size: 1.5rem;
  flex-shrink: 0;
}

.notif-card-body {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
  flex-grow: 1;
}

.notif-card-title {
  font-size: 0.9rem;
  font-weight: 800;
  color: #002d62;
  margin: 0;
}

.notif-card-desc {
  font-size: 0.82rem;
  color: var(--text-secondary);
  line-height: 1.4;
  margin: 0;
}

.notif-card-time {
  font-size: 0.75rem;
  color: var(--text-muted);
  font-weight: 600;
  flex-shrink: 0;
}

/* Profile forms common Mockup layout */
.profile-details-form-mock {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.form-row-two {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.form-label {
  font-size: 0.8rem;
  font-weight: 700;
  color: #002d62;
}

.form-input {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-sm);
  background-color: var(--bg-secondary);
  color: var(--text-primary);
  font-size: 0.9rem;
  outline: none;
  transition: border-color 0.2s ease;
}

.form-input:focus:not([readonly]) {
  border-color: var(--accent-color);
  background-color: #ffffff;
}

.form-input[readonly] {
  background-color: #f1f5f9;
  color: #64748b;
  cursor: not-allowed;
}

.text-muted-input {
  opacity: 0.75;
}

.profile-actions-footer {
  margin-top: 1.5rem;
  border-top: 1px solid var(--glass-border);
  padding-top: 1.5rem;
}

.form-row-two-buttons {
  display: flex;
  gap: 1rem;
}

.btn-mock-update {
  background-color: #002d62;
  color: #ffffff;
  font-weight: 800;
  padding: 0.85rem 2rem;
  font-size: 0.88rem;
  border-radius: var(--border-radius-sm);
  width: fit-content;
  align-self: flex-start;
  box-shadow: 0 4px 10px rgba(0, 45, 98, 0.15);
  cursor: pointer;
  border: none;
}

.btn-mock-update:hover {
  background-color: #001f44;
}

.btn-mock-update.btn-save {
  background-color: var(--accent-color);
}

.btn-mock-update.btn-save:hover {
  background-color: var(--accent-hover);
}

.btn-cancel {
  background-color: #f1f5f9;
  border: 1px solid var(--glass-border);
  color: #475569;
  font-weight: 800;
  padding: 0.85rem 2rem;
  font-size: 0.88rem;
  border-radius: var(--border-radius-sm);
  cursor: pointer;
}

.btn-cancel:hover {
  background-color: #e2e8f0;
}

@media (max-width: 992px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
    gap: 2rem;
  }
}

@media (max-width: 768px) {
  .form-row-two {
    grid-template-columns: 1fr;
    gap: 1rem;
  }
  .order-header-row {
    grid-template-columns: 1fr 1fr;
    gap: 1.25rem;
  }
  .preview-item-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.75rem;
  }
  .item-pricing {
    align-self: flex-end;
  }
  .order-timeline-stepper {
    flex-direction: column;
    gap: 1.5rem;
    padding-left: 2rem;
  }
  .order-timeline-stepper::before {
    content: "";
    position: absolute;
    top: 10px;
    left: 29px;
    width: 2px;
    height: calc(100% - 20px);
    background-color: var(--bg-tertiary);
  }
  .step-connector-line {
    display: none;
  }
  .timeline-node {
    flex-direction: row;
    align-items: center;
    gap: 1.5rem;
    text-align: left;
  }
  .node-circle {
    margin-bottom: 0;
  }
}

/* Detailed Tracking Log History */
.tracking-logs-container {
  margin-top: 1.5rem;
  margin-bottom: 1.5rem;
  background-color: rgba(0, 45, 98, 0.02);
  border-radius: 8px;
  padding: 1.25rem;
  border: 1px solid var(--glass-border);
}

.logs-title {
  font-size: 0.88rem;
  font-weight: 800;
  color: #002d62;
  margin-top: 0;
  margin-bottom: 1.2rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  display: flex;
  align-items: center;
}

.logs-list {
  display: flex;
  flex-direction: column;
}

.log-item {
  display: flex;
  gap: 1.2rem;
}

.log-left {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.log-icon-circle {
  width: 30px;
  height: 30px;
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.9rem;
  z-index: 5;
}

.log-item.completed:first-child .log-icon-circle {
  background-color: #e6f4ea;
  border-color: #34a853;
  box-shadow: 0 0 8px rgba(52, 168, 83, 0.4);
}

.log-item.cancelled:first-child .log-icon-circle {
  background-color: #fce8e6;
  border-color: #ea4335;
  box-shadow: 0 0 8px rgba(234, 67, 53, 0.4);
}

.log-line-connector {
  width: 2px;
  flex-grow: 1;
  background-color: var(--glass-border);
  margin: 0.2rem 0;
  min-height: 25px;
}

.log-right {
  flex-grow: 1;
  padding-bottom: 1.5rem;
  text-align: left;
}

.log-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.25rem;
}

.log-status-title {
  font-size: 0.85rem;
  font-weight: 800;
  color: #002d62;
}

.log-item.completed:first-child .log-status-title {
  color: #34a853;
}

.log-item.cancelled:first-child .log-status-title {
  color: #ea4335;
}

.log-timestamp {
  font-size: 0.72rem;
  color: var(--text-secondary);
  opacity: 0.7;
  font-weight: 600;
}

.log-description {
  font-size: 0.8rem;
  color: var(--text-secondary);
  margin: 0;
  line-height: 1.4;
}

.voucher-code-badge {
  background-color: #fee2e2;
  color: #ef4444;
  font-size: 0.72rem;
  font-weight: 800;
  padding: 0.1rem 0.3rem;
  border-radius: 4px;
  border: 1px solid #fca5a5;
  margin-left: 0.25rem;
  text-transform: uppercase;
  display: inline-block;
  line-height: 1.2;
}

/* Return & Exchange Modal styles */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(15, 23, 42, 0.6);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.2s ease-out;
}

.modal-content-container {
  background-color: #ffffff;
  border-radius: 16px;
  width: 95%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
  animation: slideUp 0.3s cubic-bezier(0.16, 1, 0.3, 1);
  text-align: left;
}

.modal-header {
  padding: 16px 24px;
  border-bottom: 1px solid #f1f5f9;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-title {
  font-size: 1.25rem;
  font-weight: 700;
  color: #0f172a;
}

.btn-close-modal {
  background: none;
  border: none;
  font-size: 1.5rem;
  color: #64748b;
  cursor: pointer;
  padding: 4px;
}

.modal-body {
  padding: 24px;
}

.modal-footer {
  padding: 16px 24px;
  border-top: 1px solid #f1f5f9;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.form-group-modal {
  margin-bottom: 16px;
  text-align: left;
}

.form-label-modal {
  display: block;
  font-size: 0.875rem;
  font-weight: 600;
  color: #334155;
  margin-bottom: 6px;
}

.form-control-modal {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 0.95rem;
  outline: none;
  transition: border-color 0.15s;
  box-sizing: border-box;
}

.form-control-modal:focus {
  border-color: #0284c7;
}

.variants-grid-modal {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(130px, 1fr));
  gap: 10px;
  margin-top: 8px;
  max-height: 200px;
  overflow-y: auto;
  padding: 4px;
}

.variant-card-modal {
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 8px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
  background-color: #f8fafc;
}

.variant-card-modal:hover:not(.disabled) {
  border-color: #38bdf8;
  background-color: #f0f9ff;
}

.variant-card-modal.active {
  border-color: #0284c7;
  background-color: #e0f2fe;
  box-shadow: 0 0 0 2px rgba(2, 132, 199, 0.2);
}

.variant-card-modal.disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background-color: #f1f5f9;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideUp {
  from { transform: translateY(20px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}
</style>
