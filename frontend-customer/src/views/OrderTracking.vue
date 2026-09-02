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
            <div class="profile-tier-badge-container" v-if="authStore.user">
              <span :class="['sidebar-tier-badge', getRankBadgeClass(customerStats.hangThanhVien || authStore.user?.hangThanhVien)]" @click="activeTab = 'membership'" style="cursor: pointer;" title="Nhấn để xem quyền lợi hạng">
                {{ getRankBadgeIcon(customerStats.hangThanhVien || authStore.user?.hangThanhVien) }} {{ getRankNameVN(customerStats.hangThanhVien || authStore.user?.hangThanhVien) }}
              </span>
            </div>
            <span v-else class="profile-role">Khách vãng lai</span>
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

                <!-- Refund Notice for Online Paid Orders -->
                <div v-if="isOnlinePaid(selectedOrder)" class="refund-notice-box" style="width: 100%; margin-top: 12px; padding: 12px 16px; background-color: #eff6ff; border: 1px solid #bfdbfe; border-radius: 8px; color: #1e40af;">
                  <div style="font-weight: 700; font-size: 0.92rem; margin-bottom: 4px; display: flex; align-items: center; justify-content: space-between;">
                    <span>💳 THÔNG BÁO HOÀN TIỀN VNPAY / THẺ</span>
                    <span style="background-color: #dbeafe; color: #1d4ed8; font-size: 0.75rem; padding: 2px 8px; border-radius: 4px; font-weight: 600;">Đã thanh toán {{ formatPrice(selectedOrder.totalAmount || selectedOrder.tongTien) }}</span>
                  </div>
                  <p style="margin: 0; font-size: 0.88rem; line-height: 1.5; color: #1e3a8a;">
                    Đơn hàng này đã được thanh toán trực tuyến thành công. Do đơn hàng bị hủy, hệ thống đã tự động khởi tạo yêu cầu <strong>hoàn trả 100% số tiền ({{ formatPrice((selectedOrder.totalAmount || selectedOrder.tongTien || 0) + extractShippingFee(selectedOrder.deliveryAddress)) }})</strong> về tài khoản/thẻ ngân hàng ban đầu của quý khách trong vòng 1-3 ngày làm việc.
                  </p>
                </div>
              </div>

              <!-- Delivery Failed Banner (Status 5) -->
              <div v-else-if="selectedOrder.status === 5 || selectedOrder.trangThai === 5" class="order-cancelled-banner" style="background-color: #fff1f2; border-color: #fecdd3;">
                <span class="cancelled-icon">🚫</span>
                <div class="cancelled-details" style="width: 100%;">
                  <h4 style="color: #e11d48;">Giao hàng không thành công</h4>
                  <p style="color: #475569;">Đơn hàng không thể giao tới người nhận (khách từ chối nhận hoặc không liên lạc được). Toàn bộ sản phẩm đã được chuyển hoàn về kho của GOFIT.</p>
                
                  <!-- Refund Notice for Online Paid Orders -->
                  <div v-if="isOnlinePaid(selectedOrder)" class="refund-notice-box" style="margin-top: 12px; padding: 12px 16px; background-color: #eff6ff; border: 1px solid #bfdbfe; border-radius: 8px; color: #1e40af;">
                    <div style="font-weight: 700; font-size: 0.92rem; margin-bottom: 4px; display: flex; align-items: center; justify-content: space-between;">
                      <span>💳 THÔNG BÁO HOÀN TIỀN VNPAY / THẺ</span>
                      <span style="background-color: #dbeafe; color: #1d4ed8; font-size: 0.75rem; padding: 2px 8px; border-radius: 4px; font-weight: 600;">Đã thanh toán {{ formatPrice(selectedOrder.totalAmount || selectedOrder.tongTien) }}</span>
                    </div>
                    <p style="margin: 0; font-size: 0.88rem; line-height: 1.5; color: #1e3a8a;">
                      Đơn hàng này đã được thanh toán trực tuyến thành công. Do giao hàng không thành công / khách từ chối nhận, hệ thống đã khởi tạo quy trình <strong>hoàn trả 100% số tiền ({{ formatPrice((selectedOrder.totalAmount || selectedOrder.tongTien || 0) + extractShippingFee(selectedOrder.deliveryAddress)) }})</strong> về tài khoản/thẻ ngân hàng ban đầu của quý khách trong vòng 1-3 ngày làm việc.
                    </p>
                  </div>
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
                </div>              </div>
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
                        <button 
                          v-if="(order.status === 3 || order.trangThai === 3)"
                          @click.stop="openWriteReviewModal(order)"
                          class="btn-write-review-customer"
                          style="margin-left: 0.5rem; background: #fef3c7; color: #d97706; border: 1px solid #fde68a; padding: 0.35rem 0.75rem; border-radius: 8px; font-weight: 700; font-size: 0.8rem; cursor: pointer;"
                          title="Viết đánh giá cho sản phẩm trong đơn hàng này"
                        >
                          ⭐ Đánh giá
                        </button>
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>

        <!-- 1.5 GUEST ORDER TRACKING TAB -->
        <div v-if="activeTab === 'guest-track'" class="tab-panel">
          <h2 class="tab-title">🔍 Tra cứu trạng thái đơn hàng bằng Gmail</h2>
          <p style="color: #64748b; font-size: 0.95rem; margin-bottom: 20px;">
            Dành cho khách hàng mua hàng online không đăng nhập. Nhập Gmail bạn đã cung cấp khi đặt hàng để xem hành trình giao hàng và trạng thái đơn hàng real-time.
          </p>

          <form @submit.prevent="handleGuestTrack" style="background: #ffffff; padding: 24px; border-radius: 12px; border: 1px solid #e2e8f0; box-shadow: 0 2px 10px rgba(0,0,0,0.03); margin-bottom: 24px;">
            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 16px;">
              <div>
                <label style="display: block; font-weight: 600; font-size: 0.9rem; margin-bottom: 6px; color: #1e293b;">Email mua hàng (*)</label>
                <input 
                  type="email" 
                  v-model="guestSearchEmail" 
                  required 
                  placeholder="Ví dụ: tenemailcuaban@gmail.com" 
                  style="width: 100%; padding: 10px 14px; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 0.95rem;"
                />
              </div>
              <div>
                <label style="display: block; font-weight: 600; font-size: 0.9rem; margin-bottom: 6px; color: #1e293b;">Mã đơn hàng (Tùy chọn)</label>
                <input 
                  type="text" 
                  v-model="guestSearchOrderCode" 
                  placeholder="Ví dụ: HD-WEB-58E004DB" 
                  style="width: 100%; padding: 10px 14px; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 0.95rem;"
                />
              </div>
            </div>
            <button type="submit" :disabled="guestTrackLoading" style="background: linear-gradient(135deg, #0284c7 0%, #0369a1 100%); color: white; border: none; padding: 10px 26px; border-radius: 8px; font-weight: 600; font-size: 0.95rem; cursor: pointer;">
              {{ guestTrackLoading ? '⏳ Đang tra cứu...' : '🔍 TRA CỨU NGAY' }}
            </button>
          </form>

          <div v-if="guestTrackLoading" class="orders-loading-spinner">
            <div class="spinner"></div>
            <p>Đang tra cứu dữ liệu đơn hàng từ máy chủ...</p>
          </div>

          <div v-else-if="guestTrackSearched && guestTrackResults.length === 0" class="empty-orders-panel" style="background: #fff; padding: 36px; border-radius: 12px; border: 1px dashed #cbd5e1; text-align: center;">
            <div class="empty-icon" style="font-size: 44px; margin-bottom: 12px;">🔍</div>
            <h3 style="font-size: 1.1rem; color: #1e293b; margin-bottom: 8px;">Không tìm thấy đơn hàng nào</h3>
            <p style="color: #64748b; font-size: 0.9rem;">Hệ thống không tìm thấy hóa đơn nào trùng khớp với địa chỉ email <b>{{ guestSearchEmail }}</b>. Vui lòng kiểm tra lại chính xác email đã điền khi đặt hàng.</p>
          </div>

          <div v-else-if="guestTrackResults.length > 0">
            <div v-if="guestTrackResults.length > 1" style="margin-bottom: 20px; background: #f8fafc; padding: 14px 18px; border-radius: 8px; border: 1px solid #e2e8f0; display: flex; align-items: center; justify-content: space-between;">
              <span style="font-weight: 600; font-size: 0.9rem; color: #1e293b;">Tìm thấy <strong>{{ guestTrackResults.length }}</strong> đơn hàng theo email:</span>
              <select :value="selectedOrder?.id" @change="e => selectedOrder = guestTrackResults.find(o => o.id == e.target.value)" style="padding: 8px 14px; border-radius: 6px; border: 1px solid #cbd5e1; font-weight: 600; color: #0284c7;">
                <option v-for="ord in guestTrackResults" :key="ord.id" :value="ord.id">
                  #{{ ord.orderCode || ord.maHoaDon }} - {{ formatDateTimeStr(ord.createdDate || ord.ngayTao) }} ({{ formatPrice(ord.totalAmount || ord.tongTien) }})
                </option>
              </select>
            </div>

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
                    💌 <strong>Thông báo từ GOFIT:</strong> Rất tiếc, sản phẩm trong đơn hàng COD của bạn hiện đã hết hàng do có khách hàng khác hoàn tất thanh toán trước đó. CSKH GOFIT sẽ sớm liên hệ với bạn để hỗ trợ.
                  </p>
                </div>
                <div class="cancelled-details" v-else>
                  <h4>Đơn hàng đã bị hủy</h4>
                  <p>Hóa đơn này không còn được xử lý giao hàng. Vui lòng liên hệ bộ phận hỗ trợ khách hàng GOFIT nếu có thắc mắc.</p>
                </div>
              </div>

              <!-- Real-time Progress Stepper -->
              <div v-else class="order-tracker-timeline">
                <h4 class="section-subtitle">HÀNH TRÌNH VẬN CHUYỂN REAL-TIME</h4>
                
                <div class="stepper-bar">
                  <div 
                    v-for="(stage, idx) in timelineStages" 
                    :key="stage.id"
                    :class="['stepper-step', { 
                      completed: currentStageIdx > idx, 
                      active: currentStageIdx === idx,
                      pending: currentStageIdx < idx
                    }]"
                  >
                    <div class="step-icon-wrapper">
                      <span class="step-icon">{{ stage.icon }}</span>
                      <span v-if="currentStageIdx > idx" class="check-mark">✓</span>
                    </div>
                    <span class="step-name">{{ stage.name }}</span>
                    <span class="step-timestamp" v-if="getStageTime(stage.id, idx)">{{ getStageTime(stage.id, idx) }}</span>
                  </div>
                </div>
              </div>

              <!-- Order Details Products List -->
              <div class="order-items-preview">
                <h4 class="section-subtitle">SẢN PHẨM ĐÃ ĐẶT ({{ selectedOrder.orderDetails?.length || selectedOrder.chiTietHoaDons?.length || 0 }} MÓN)</h4>
                
                <div class="items-list-table">
                  <div 
                    v-for="item in (selectedOrder.orderDetails || selectedOrder.chiTietHoaDons || [])" 
                    :key="item.id"
                    class="item-row-card"
                  >
                    <div class="product-thumb">
                      <img :src="item.image || getDetailImage(item)" :alt="item.productName" />
                    </div>
                    
                    <div class="item-info">
                      <h5 class="item-title">{{ item.productName || item.sanPhamChiTiet?.sanPham?.tenSanPham || 'Giày Thể Thao GOFIT' }}</h5>
                      <div class="variant-meta">
                        Size: <strong>{{ item.size || item.sanPhamChiTiet?.kichCo?.giaTri || '-' }}</strong> | 
                        Màu sắc: <strong>{{ item.color || item.sanPhamChiTiet?.mauSac?.tenMau || '-' }}</strong>
                      </div>
                      <div class="item-qty">Số lượng: {{ item.quantity || item.soLuong }} đôi</div>
                    </div>
                    
                    <div class="item-price-block">
                      <span class="unit-price">{{ formatPrice(item.unitPrice || item.donGia) }}</span>
                      <span class="subtotal-price">{{ formatPrice((item.subTotal || ((item.unitPrice || item.donGia) * (item.quantity || item.soLuong)))) }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <div v-if="selectedOrder.deliveryAddress" class="order-preview-note-box shipping-address-box" style="margin-top: 16px;">
                <div style="margin-bottom: 6px;"><strong>Đơn vị vận chuyển:</strong> {{ extractCarrierName(selectedOrder.deliveryAddress) }}</div>
                <div><strong>Địa chỉ nhận hàng:</strong> {{ getCleanAddress(selectedOrder.deliveryAddress) }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- MEMBERSHIP / LOYALTY TIER TAB -->
        <div v-else-if="activeTab === 'membership'" class="tab-panel membership-tab-panel">
          <div class="membership-header-row">
            <div>
              <h2 class="tab-title">💎 Hạng Thành Viên & Đặc Quyền VIP</h2>
              <p class="tab-subtitle">Hệ thống xếp hạng tích lũy chi tiêu và số đơn hàng thành công kèm chiết khấu độc quyền trên toàn hệ thống GOFIT.</p>
            </div>
            <button @click="loadCustomerLoyaltyData" class="btn-refresh-loyalty" title="Làm mới dữ liệu">
              <span v-if="loadingMembershipData">⏳ Đang tải...</span>
              <span v-else>🔄 Đồng bộ dữ liệu</span>
            </button>
          </div>

          <!-- Digital VIP Card -->
          <div :class="['vip-member-card', getRankCardTheme(customerStats.hangThanhVien || authStore.user?.hangThanhVien)]">
            <div class="card-bg-pattern"></div>
            <div class="vip-card-top">
              <div class="brand-logo-area">
                <span class="brand-name">GOFIT PREMIUM SPORT</span>
                <span class="card-sub-brand">VIP MEMBERSHIP PASS</span>
              </div>
              <div class="tier-badge-gold-shine">
                <span class="tier-icon">{{ getRankBadgeIcon(customerStats.hangThanhVien || authStore.user?.hangThanhVien) }}</span>
                <span class="tier-name">{{ (customerStats.hangThanhVien || authStore.user?.hangThanhVien || 'BRONZE').toUpperCase() }}</span>
              </div>
            </div>

            <div class="vip-card-middle">
              <div class="member-name-label">CHỦ SỞ HỮU THẺ</div>
              <div class="member-name-val">{{ authStore.user?.hoTen || authStore.user?.tenDangNhap || 'HỘI VIÊN GOFIT' }}</div>
              <div class="member-privilege-text">
                Đặc quyền hiện tại: <strong>Giảm {{ customerStats.chietKhauHang || getMemberDiscountRateText(customerStats.hangThanhVien || authStore.user?.hangThanhVien) }}</strong> trên mọi hóa đơn mua hàng
              </div>
            </div>

            <div class="vip-card-bottom">
              <div class="card-bottom-col">
                <span class="c-lbl">MÃ HỘI VIÊN</span>
                <span class="c-val font-mono">#MEM-{{ String(customerStats.id || authStore.user?.id || 1).padStart(4, '0') }}</span>
              </div>
              <div class="card-bottom-col">
                <span class="c-lbl">ĐIỂM TÍCH LŨY</span>
                <span class="c-val font-bold text-amber-300">{{ customerStats.diemTichLuy || authStore.user?.diemTichLuy || 0 }} pts</span>
              </div>
              <div class="card-bottom-col">
                <span class="c-lbl">TRẠNG THÁI</span>
                <span class="c-val text-emerald-300">Đang hoạt động ✓</span>
              </div>
            </div>
          </div>

          <!-- Loyalty 3 KPI Cards -->
          <div class="loyalty-kpi-grid">
            <div class="loyalty-kpi-card spend-kpi">
              <div class="kpi-icon-wrap">💳</div>
              <div class="kpi-text-wrap">
                <span class="kpi-label">Tổng chi tiêu tích lũy</span>
                <span class="kpi-value">{{ formatPrice(customerStats.tongChiTieu || 0) }}</span>
              </div>
            </div>

            <div class="loyalty-kpi-card orders-kpi">
              <div class="kpi-icon-wrap">📦</div>
              <div class="kpi-text-wrap">
                <span class="kpi-label">Số đơn hoàn thành</span>
                <span class="kpi-value">{{ customerStats.soDonHang || 0 }} đơn hàng</span>
              </div>
            </div>

            <div class="loyalty-kpi-card points-kpi">
              <div class="kpi-icon-wrap">🎁</div>
              <div class="kpi-text-wrap">
                <span class="kpi-label">Điểm thưởng khả dụng</span>
                <span class="kpi-value">{{ customerStats.diemTichLuy || 0 }} điểm</span>
              </div>
            </div>
          </div>

          <!-- Next Tier Upgrade Progress Box -->
          <div class="tier-section-card upgrade-card">
            <div class="tier-section-header">
              <div class="tier-section-title">
                <span class="sec-icon">🚀</span>
                <div v-if="(customerStats.hangThanhVien || authStore.user?.hangThanhVien) !== 'DIAMOND'">
                  <h4>Hành trình thăng hạng lên <strong>{{ getRankNameVN(customerStats.hangTiepTheo || 'BẠC') }}</strong></h4>
                  <p class="sec-desc">Đạt đủ 2 điều kiện dưới đây để tự động thăng hạng và kích hoạt mức chiết khấu cao hơn.</p>
                </div>
                <div v-else>
                  <h4>Bạn đang ở cấp bậc cao nhất: <strong>HỘI VIÊN KIM CƯƠNG 💎</strong></h4>
                  <p class="sec-desc">Tận hưởng tối đa 10% chiết khấu và toàn bộ đặc quyền VIP nhất của hệ thống GOFIT.</p>
                </div>
              </div>
              <span class="progress-percent-pill" v-if="(customerStats.hangThanhVien || authStore.user?.hangThanhVien) !== 'DIAMOND'">
                {{ Math.round(customerStats.tiLeTienTrinh || 0) }}% Tiến trình
              </span>
            </div>

            <div v-if="(customerStats.hangThanhVien || authStore.user?.hangThanhVien) !== 'DIAMOND'" class="progress-body">
              <div class="progress-track-large">
                <div class="progress-fill-large" :style="{ width: `${Math.min(100, Math.max(0, customerStats.tiLeTienTrinh || 0))}%` }"></div>
              </div>

              <div class="tier-criteria-grid">
                <div class="criteria-box" :class="{ achieved: (customerStats.tienCanDeLenHang || 0) <= 0 }">
                  <div class="crit-icon">{{ (customerStats.tienCanDeLenHang || 0) <= 0 ? '✅' : '💰' }}</div>
                  <div class="crit-info">
                    <span class="crit-lbl">Chi tiêu tích lũy</span>
                    <span class="crit-val" v-if="(customerStats.tienCanDeLenHang || 0) > 0">
                      Cần thêm <strong>{{ formatPrice(customerStats.tienCanDeLenHang) }}</strong>
                    </span>
                    <span class="crit-val text-emerald-600 font-bold" v-else>
                      Đã đạt điều kiện chi tiêu ✓
                    </span>
                  </div>
                </div>

                <div class="criteria-box" :class="{ achieved: (customerStats.donCanDeLenHang || 0) <= 0 }">
                  <div class="crit-icon">{{ (customerStats.donCanDeLenHang || 0) <= 0 ? '✅' : '📦' }}</div>
                  <div class="crit-info">
                    <span class="crit-lbl">Số đơn hàng thành công</span>
                    <span class="crit-val" v-if="(customerStats.donCanDeLenHang || 0) > 0">
                      Cần thêm <strong>{{ customerStats.donCanDeLenHang }} đơn</strong>
                    </span>
                    <span class="crit-val text-emerald-600 font-bold" v-else>
                      Đã đạt điều kiện số đơn ✓
                    </span>
                  </div>
                </div>
              </div>
            </div>
            <div v-else class="max-tier-crown-banner">
              👑 Xin chúc mừng! Bạn đang là khách hàng VIP Kim Cương. Mọi đơn hàng của bạn được giảm ngay 10% và mở khóa toàn bộ mã giảm giá VIP.
            </div>
          </div>

          <!-- Maintenance & Downgrade Alert Box -->
          <div class="tier-section-card maintenance-card">
            <div class="tier-section-header">
              <div class="tier-section-title">
                <span class="sec-icon">⏳</span>
                <div>
                  <h4>Chu kỳ & Quy định duy trì hạng (60 ngày)</h4>
                  <p class="sec-desc">Hệ thống xét duyệt hoạt động mua sắm mỗi 60 ngày để duy trì sự gắn kết thành viên.</p>
                </div>
              </div>
            </div>

            <div class="maintenance-meta-grid">
              <div class="m-meta-item">
                <span class="m-meta-lbl">Đơn hàng thành công gần nhất:</span>
                <span class="m-meta-val font-semibold">{{ formatDateTimeStr(customerStats.ngayMuaGanNhat) || 'Chưa phát sinh' }}</span>
              </div>
              <div class="m-meta-item">
                <span class="m-meta-lbl">Số ngày chưa phát sinh đơn:</span>
                <span :class="['m-meta-val font-bold', customerStats.soNgayChuaMua >= 45 ? 'text-red-600' : 'text-slate-800']">
                  {{ customerStats.soNgayChuaMua || 0 }} ngày
                </span>
              </div>
              <div class="m-meta-item">
                <span class="m-meta-lbl">Hạn chót duy trì hạng:</span>
                <span class="m-meta-val font-semibold text-sky-700">{{ formatDateTimeStr(customerStats.hanDuyTriHang) || 'Vĩnh viễn (Hạng Đồng)' }}</span>
              </div>
            </div>

            <!-- Urgent downgrade warning if applicable -->
            <div v-if="customerStats.canhBaoGiamHang || (customerStats.soNgayChuaMua >= 45 && (customerStats.hangThanhVien || authStore.user?.hangThanhVien) !== 'BRONZE')" class="downgrade-alert-banner">
              <div class="alert-icon-big">⚠️</div>
              <div class="alert-text-body">
                <h5>CẢNH BÁO NGUY CƠ HẠ HẠNG THÀNH VIÊN</h5>
                <p>Bạn đã <strong>{{ customerStats.soNgayChuaMua }} ngày</strong> chưa phát sinh đơn hàng mới! Nếu quá 60 ngày không mua hàng, hạng của bạn sẽ bị giảm 1 bậc (mất ưu đãi chiết khấu {{ customerStats.chietKhauHang }}). Hãy mua sắm thêm ít nhất 1 đơn hàng trước <strong>{{ formatDateTimeStr(customerStats.hanDuyTriHang) }}</strong> để bảo lưu đặc quyền.</p>
                <router-link to="/products" class="btn-shop-maintain-rank">MUA SẮM DUY TRÌ HẠNG NGAY 👟</router-link>
              </div>
            </div>
            <!-- Safe notice -->
            <div v-else class="safe-status-banner">
              <span class="safe-icon">🛡️</span>
              <div class="safe-text">
                <strong>Hạng thành viên của bạn đang ở trạng thái an toàn!</strong>
                <span v-if="(customerStats.hangThanhVien || authStore.user?.hangThanhVien) !== 'BRONZE'">
                  Bạn chỉ cần phát sinh ít nhất 1 đơn hàng trong vòng 60 ngày kể từ đơn gần nhất để tiếp tục giữ vững đặc quyền.
                </span>
                <span v-else>
                  Hạng ĐỒNG là hạng khởi đầu vĩnh viễn. Hãy mua sắm để nâng cấp lên Hạng Bạc và nhận ưu đãi giảm 2%!
                </span>
              </div>
            </div>
          </div>

          <!-- Exclusive Rank Vouchers -->
          <div class="tier-section-card vouchers-card">
            <div class="tier-section-header">
              <div class="tier-section-title">
                <span class="sec-icon">🎟️</span>
                <div>
                  <h4>Kho Voucher Ưu Đãi Độc Quyền Dành Cho Bạn</h4>
                  <p class="sec-desc">Các mã giảm giá mở khóa tương ứng theo cấp bậc hội viên của bạn.</p>
                </div>
              </div>
              <router-link to="/products" class="btn-use-all-vouchers">Dùng mã mua sắm 🛍️</router-link>
            </div>

            <div v-if="exclusiveVouchers.length > 0" class="exclusive-vouchers-customer-grid">
              <div v-for="v in exclusiveVouchers" :key="v.id" class="customer-voucher-ticket">
                <div class="ticket-badge-tier">{{ getTierBadgeName(v.hangThanhVienApDung) }}</div>
                <div class="ticket-left">
                  <div class="v-discount-large">{{ v.loaiVoucher === 1 ? formatPrice(v.giaTriGiam) : `${v.giaTriGiam}%` }}</div>
                  <div class="v-discount-sub">GIẢM GIÁ</div>
                </div>
                <div class="ticket-right">
                  <div class="v-name-title">{{ v.tenVoucher }}</div>
                  <div class="v-min-cond">Đơn tối thiểu: <strong>{{ formatPrice(v.donToiThieu) }}</strong></div>
                  <div class="v-expiry">Hạn dùng: {{ formatDateTimeStr(v.ngayKetThuc) }}</div>
                  <div class="v-action-row">
                    <span class="v-code-tag">{{ v.maVoucher }}</span>
                    <button @click="copyVoucherCode(v.maVoucher)" class="btn-copy-ticket" title="Sao chép mã">
                      Sao chép 📋
                    </button>
                  </div>
                </div>
              </div>
            </div>
            <div v-else class="empty-exclusive-vouchers">
              <span>🎟️</span>
              <p>Hiện tại chưa có voucher độc quyền riêng cho hạng của bạn. Hãy theo dõi các thông báo ưu đãi sắp tới từ GOFIT nhé!</p>
            </div>
          </div>

          <!-- Loyalty Policy Matrix Table -->
          <div class="tier-section-card policy-card">
            <div class="tier-section-header">
              <div class="tier-section-title">
                <span class="sec-icon">📜</span>
                <div>
                  <h4>Bảng So Sánh Quyền Lợi 4 Hạng Thành Viên</h4>
                  <p class="sec-desc">Chi tiết điều kiện thăng hạng, quyền lợi chiết khấu và quy định duy trì.</p>
                </div>
              </div>
            </div>

            <div class="policy-matrix-table-wrap">
              <table class="cust-policy-table">
                <thead>
                  <tr>
                    <th>Hạng Thành Viên</th>
                    <th>Điều Kiện Thăng Hạng</th>
                    <th>Chiết Khấu Mọi Đơn</th>
                    <th>Ưu Đãi Voucher</th>
                    <th>Duy Trì Hạng</th>
                  </tr>
                </thead>
                <tbody>
                  <tr :class="{ 'highlight-current-tier': (customerStats.hangThanhVien || authStore.user?.hangThanhVien) === 'BRONZE' }">
                    <td><span class="t-badge t-bronze">🟤 ĐỒNG (BRONZE)</span></td>
                    <td>0đ / 0 đơn (Mặc định)</td>
                    <td>Tích điểm 100k = 1đ</td>
                    <td>Voucher thành viên mới</td>
                    <td>Vĩnh viễn</td>
                  </tr>
                  <tr :class="{ 'highlight-current-tier': (customerStats.hangThanhVien || authStore.user?.hangThanhVien) === 'SILVER' }">
                    <td><span class="t-badge t-silver">🥈 BẠC (SILVER)</span></td>
                    <td><strong>≥ 2.000.000đ</strong> & <strong>≥ 2 đơn</strong></td>
                    <td><strong class="text-rose-600">Giảm 2%</strong></td>
                    <td>Mở khóa Voucher Hạng Bạc</td>
                    <td>1 đơn trong 60 ngày</td>
                  </tr>
                  <tr :class="{ 'highlight-current-tier': (customerStats.hangThanhVien || authStore.user?.hangThanhVien) === 'GOLD' }">
                    <td><span class="t-badge t-gold">🥇 VÀNG (GOLD)</span></td>
                    <td><strong>≥ 6.000.000đ</strong> & <strong>≥ 4 đơn</strong></td>
                    <td><strong class="text-rose-600">Giảm 5%</strong></td>
                    <td>Mở khóa Voucher Hạng Vàng</td>
                    <td>1 đơn trong 60 ngày</td>
                  </tr>
                  <tr :class="{ 'highlight-current-tier': (customerStats.hangThanhVien || authStore.user?.hangThanhVien) === 'DIAMOND' }">
                    <td><span class="t-badge t-diamond">💎 KIM CƯƠNG (DIAMOND)</span></td>
                    <td><strong>≥ 15.000.000đ</strong> & <strong>≥ 8 đơn</strong></td>
                    <td><strong class="text-rose-600">Giảm 10%</strong></td>
                    <td>Mở toàn bộ Voucher VIP</td>
                    <td>1 đơn trong 60 ngày</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <!-- 2. NOTIFICATIONS TAB -->
        <div v-else-if="activeTab === 'notifications'" class="tab-panel">
          <div class="notif-panel-header">
            <h2 class="tab-title">🔔 Trung tâm thông báo & Ưu đãi</h2>
            <button @click="clearAllNotifs" class="btn-clear-all-notifs">Đánh dấu tất cả đã đọc</button>
          </div>
          
          <div class="notifications-list-stack">
            <div 
              v-for="alert in allCustomerNotifications" 
              :key="alert.id" 
              :class="['notif-card-item', { unread: alert.unread, 'rank-notif-highlight': alert.id && String(alert.id).startsWith('rank') }]"
            >
              <span class="notif-badge-icon">{{ alert.icon }}</span>
              <div class="notif-card-body">
                <h4 class="notif-card-title">{{ alert.title }}</h4>
                <p class="notif-card-desc">{{ alert.desc }}</p>
                <div v-if="alert.id === 'rank-warning'" style="margin-top: 8px;">
                  <button @click="activeTab = 'membership'" class="btn-mini-link">Xem chi tiết chu kỳ duy trì ➔</button>
                </div>
                <div v-else-if="alert.id === 'rank-vouchers'" style="margin-top: 8px;">
                  <button @click="activeTab = 'membership'" class="btn-mini-link">Xem kho voucher độc quyền ➔</button>
                </div>
                <div v-else-if="alert.id === 'rank-privilege'" style="margin-top: 8px;">
                  <button @click="activeTab = 'membership'" class="btn-mini-link">Xem thẻ hội viên VIP ➔</button>
                </div>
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
      </main>
    </div>

    <!-- WRITE REVIEW MODAL FOR COMPLETED ORDERS -->
    <div v-if="showCustomerReviewModal" class="modal-overlay" style="position: fixed; top: 0; left: 0; width: 100vw; height: 100vh; background: rgba(15, 23, 42, 0.5); backdrop-filter: blur(4px); z-index: 999; display: flex; align-items: center; justify-content: center; padding: 1rem;">
      <div class="modal-box" style="background: #ffffff; border-radius: 20px; width: 100%; max-width: 550px; padding: 1.75rem; box-shadow: 0 20px 25px -5px rgba(0,0,0,0.1);">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.25rem; border-bottom: 1px solid #e2e8f0; padding-bottom: 0.85rem;">
          <h3 style="margin: 0; font-size: 1.15rem; font-weight: 800; color: #0f172a;">⭐ ĐÁNH GIÁ SẢN PHẨM</h3>
          <button @click="showCustomerReviewModal = false" style="background: transparent; border: none; font-size: 1.5rem; color: #64748b; cursor: pointer;">×</button>
        </div>

        <div style="display: flex; flex-direction: column; gap: 1rem;">
          <!-- Product Selector if order has multiple products -->
          <div>
            <label style="display: block; font-size: 0.85rem; font-weight: 700; color: #475569; margin-bottom: 0.35rem;">Sản phẩm cần đánh giá:</label>
            <select v-model="selectedReviewProduct" style="width: 100%; padding: 0.6rem; border-radius: 8px; border: 1px solid #cbd5e1; font-size: 0.88rem; font-weight: 600;">
              <option v-for="item in reviewOrder?.orderDetails" :key="item.id" :value="item">
                {{ item.productName }} ({{ item.size || 'F' }}, {{ item.color || 'Đen' }})
              </option>
            </select>
          </div>

          <!-- Interactive Star Rating Picker (1 to 5 Stars) -->
          <div style="text-align: center; margin: 0.5rem 0;">
            <label style="display: block; font-size: 0.85rem; font-weight: 700; color: #475569; margin-bottom: 0.5rem;">Chọn số sao chất lượng:</label>
            <div style="font-size: 2.25rem; color: #cbd5e1; cursor: pointer; display: flex; justify-content: center; gap: 0.35rem;">
              <span 
                v-for="s in 5" 
                :key="s" 
                @click="reviewStar = s"
                :style="{ color: s <= reviewStar ? '#f59e0b' : '#cbd5e1', transition: 'transform 0.15s' }"
              >
                ★
              </span>
            </div>
            <span style="font-size: 0.85rem; font-weight: 700; color: #d97706; margin-top: 0.25rem; display: inline-block;">
              {{ reviewStar === 5 ? '5/5 - Rất tuyệt vời' : reviewStar === 4 ? '4/5 - Hài lòng' : reviewStar === 3 ? '3/5 - Bình thường' : reviewStar === 2 ? '2/5 - Chưa tốt' : '1/5 - Rất tệ' }}
            </span>
          </div>

          <!-- Review Content Textarea -->
          <div>
            <label style="display: block; font-size: 0.85rem; font-weight: 700; color: #475569; margin-bottom: 0.35rem;">Nội dung nhận xét & cảm nhận:</label>
            <textarea 
              v-model="reviewContent" 
              placeholder="Hãy chia sẻ cảm nhận của bạn về chất lượng đôi giày, độ vừa vặn, màu sắc và thái độ phục vụ..."
              rows="4"
              style="width: 100%; padding: 0.65rem; border-radius: 8px; border: 1px solid #cbd5e1; font-size: 0.88rem; outline: none;"
            ></textarea>
          </div>

          <!-- Upload Review Photos -->
          <div>
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 0.4rem;">
              <label style="font-size: 0.85rem; font-weight: 700; color: #334155; display: flex; align-items: center; gap: 0.35rem; margin: 0;">
                <span>📷</span> Hình ảnh sản phẩm thực tế (tùy chọn):
              </label>
              <span style="font-size: 0.75rem; color: #64748b;">(Tối đa 5 ảnh)</span>
            </div>

            <!-- Upload box & Preview Grid -->
            <div style="display: flex; flex-direction: column; gap: 0.75rem;">
              <!-- Preview list if any -->
              <div v-if="reviewUploadedImages.length > 0" style="display: flex; gap: 0.6rem; flex-wrap: wrap;">
                <div 
                  v-for="(imgUrl, imgIdx) in reviewUploadedImages" 
                  :key="imgIdx" 
                  style="position: relative; width: 72px; height: 72px; border-radius: 10px; overflow: hidden; border: 1.5px solid #cbd5e1; box-shadow: 0 1px 3px rgba(0,0,0,0.05);"
                >
                  <img :src="imgUrl" style="width: 100%; height: 100%; object-fit: cover;" />
                  <button 
                    @click.stop="removeReviewUploadedImage(imgIdx)" 
                    type="button"
                    style="position: absolute; top: 3px; right: 3px; width: 20px; height: 20px; border-radius: 50%; background: rgba(15,23,42,0.8); color: #ffffff; border: none; font-size: 0.75rem; display: flex; align-items: center; justify-content: center; cursor: pointer; line-height: 1;"
                    title="Xóa ảnh này"
                  >
                    ✕
                  </button>
                </div>
              </div>

              <!-- Dropzone / File Picker Button -->
              <div 
                v-if="reviewUploadedImages.length < 5"
                @click="triggerReviewFileInput"
                @dragover.prevent="isDraggingReviewFiles = true"
                @dragleave.prevent="isDraggingReviewFiles = false"
                @drop.prevent="handleReviewFileDrop"
                :style="{
                  border: isDraggingReviewFiles ? '2px dashed #2563eb' : '2px dashed #cbd5e1',
                  background: isDraggingReviewFiles ? '#eff6ff' : '#f8fafc'
                }"
                style="padding: 1.1rem; border-radius: 12px; text-align: center; cursor: pointer; transition: all 0.2s;"
              >
                <input 
                  ref="reviewFileInputRef" 
                  type="file" 
                  multiple 
                  accept="image/*" 
                  style="display: none;" 
                  @change="handleReviewFileSelect"
                />
                <div v-if="uploadingReviewImages" style="display: flex; align-items: center; justify-content: center; gap: 0.5rem; color: #2563eb; font-weight: 700; font-size: 0.85rem;">
                  <span>⏳ Đang tải ảnh lên hệ thống...</span>
                </div>
                <div v-else>
                  <div style="font-size: 1.5rem; margin-bottom: 0.2rem;">📁</div>
                  <p style="margin: 0; font-size: 0.88rem; font-weight: 700; color: #2563eb;">
                    Nhấp để chọn file ảnh hoặc kéo thả ảnh vào đây
                  </p>
                  <span style="font-size: 0.75rem; color: #94a3b8;">Hỗ trợ định dạng JPG, PNG, WEBP, HEIC từ thiết bị của bạn</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div style="display: flex; justify-content: flex-end; gap: 0.6rem; margin-top: 1.5rem; border-top: 1px solid #e2e8f0; padding-top: 1rem;">
          <button @click="showCustomerReviewModal = false" style="padding: 0.5rem 1.25rem; border: 1px solid #cbd5e1; border-radius: 8px; background: #ffffff; cursor: pointer; font-weight: 600;">Hủy bỏ</button>
          <button 
            @click="submitCustomerReview" 
            :disabled="submittingCustomerReview" 
            style="padding: 0.5rem 1.5rem; border: none; border-radius: 8px; background: #2563eb; color: #ffffff; cursor: pointer; font-weight: 700;"
          >
            {{ submittingCustomerReview ? 'Đang gửi...' : 'Gửi Đánh Giá' }}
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
import * as customerService from '../services/customerService';

const route = useRoute();
const authStore = useAuthStore();

const activeTab = ref(authStore.user ? 'orders' : 'guest-track');
const isLoading = ref(false);
const fetchOrdersError = ref('');
const ordersList = ref([]);
const selectedOrder = ref(null);
const showAllDemoOrders = ref(false);

// Guest Order Tracking states
const guestSearchEmail = ref('');
const guestSearchOrderCode = ref('');
const guestTrackResults = ref([]);
const guestTrackLoading = ref(false);
const guestTrackError = ref('');
const guestTrackSearched = ref(false);

async function handleGuestTrack() {
  if (!guestSearchEmail.value || !guestSearchEmail.value.trim()) {
    alert('Vui lòng nhập địa chỉ Email đã điền khi đặt hàng.');
    return;
  }
  console.log('[OrderTracking] Bắt đầu tra cứu guest order cho email:', guestSearchEmail.value);
  guestTrackLoading.value = true;
  guestTrackError.value = '';
  guestTrackSearched.value = true;

  // Timeout safety fallback (5s) to guarantee spinner never hangs indefinitely
  const safetyTimer = setTimeout(() => {
    if (guestTrackLoading.value) {
      console.warn('[OrderTracking] Safety timer triggered: forcing guestTrackLoading to false');
      guestTrackLoading.value = false;
    }
  }, 5000);

  try {
    const res = await orderService.trackGuestOrder({
      email: guestSearchEmail.value.trim(),
      orderCode: guestSearchOrderCode.value.trim() || undefined
    });
    console.log('[OrderTracking] Kết quả tra cứu API:', res);
    const rawData = res.data ? res.data : res;
    const list = Array.isArray(rawData) ? rawData : (rawData?.content || rawData?.data || []);
    guestTrackResults.value = list;
    if (list.length > 0) {
      selectedOrder.value = list[0];
    } else {
      selectedOrder.value = null;
    }
  } catch (err) {
    console.error('Lỗi tra cứu đơn hàng bằng Gmail:', err);
    guestTrackError.value = 'Không thể tra cứu dữ liệu đơn hàng. Vui lòng kiểm tra lại địa chỉ Email.';
    guestTrackResults.value = [];
    selectedOrder.value = null;
  } finally {
    clearTimeout(safetyTimer);
    guestTrackLoading.value = false;
  }
}

const tabs = computed(() => {
  if (!authStore.user) {
    return [
      { id: 'guest-track', name: 'Tra cứu đơn bằng Gmail', icon: '🔍' }
    ];
  }
  return [
    { id: 'orders', name: 'Đơn hàng của tôi', icon: '📦' },
    { id: 'membership', name: 'Hạng thành viên & Đặc quyền', icon: '💎' },
    { id: 'notifications', name: 'Thông báo & Ưu đãi', icon: '🔔' },
    { id: 'guest-track', name: 'Tra cứu theo Gmail', icon: '🔍' },
    { id: 'profile', name: 'Hồ sơ tài khoản', icon: '👤' },
    { id: 'security', name: 'Bảo mật & mật khẩu', icon: '🔒' }
  ];
});

// Membership Loyalty States
const customerStats = ref({
  id: null,
  hoTen: '',
  tenDangNhap: '',
  email: '',
  soDienThoai: '',
  hangThanhVien: 'BRONZE',
  diemTichLuy: 0,
  tongChiTieu: 0,
  soDonHang: 0,
  ngayMuaGanNhat: null,
  soNgayChuaMua: 0,
  hanDuyTriHang: null,
  canhBaoGiamHang: false,
  tienCanDeLenHang: 2000000,
  donCanDeLenHang: 2,
  hangTiepTheo: 'SILVER',
  tiLeTienTrinh: 0,
  chietKhauHang: '0%'
});
const exclusiveVouchers = ref([]);
const loadingMembershipData = ref(false);
const membershipNotifications = ref([]);

// Tier UI Helper functions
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

function getRankNameVN(rank) {
  if (!rank) return 'ĐỒNG';
  const upper = rank.trim().toUpperCase();
  if (upper === 'DIAMOND') return 'KIM CƯƠNG (DIAMOND)';
  if (upper === 'GOLD') return 'VÀNG (GOLD)';
  if (upper === 'SILVER') return 'BẠC (SILVER)';
  return 'ĐỒNG (BRONZE)';
}

function getRankCardTheme(rank) {
  if (!rank) return 'card-theme-bronze';
  const upper = rank.trim().toUpperCase();
  if (upper === 'DIAMOND') return 'card-theme-diamond';
  if (upper === 'GOLD') return 'card-theme-gold';
  if (upper === 'SILVER') return 'card-theme-silver';
  return 'card-theme-bronze';
}

function getMemberDiscountRateText(rank) {
  if (!rank) return '0%';
  const upper = rank.trim().toUpperCase();
  if (upper === 'DIAMOND') return '10%';
  if (upper === 'GOLD') return '5%';
  if (upper === 'SILVER') return '2%';
  return '0%';
}

function getTierBadgeName(tier) {
  if (!tier || tier === 'ALL') return '🌐 Toàn bộ thành viên';
  const upper = tier.trim().toUpperCase();
  if (upper === 'DIAMOND') return '💎 Độc quyền Kim Cương';
  if (upper === 'GOLD') return '🥇 Dành cho Vàng+';
  if (upper === 'SILVER') return '🥈 Dành cho Bạc+';
  return tier;
}

function copyVoucherCode(code) {
  if (!code) return;
  navigator.clipboard.writeText(code).then(() => {
    alert(`Đã sao chép mã voucher '${code}' vào bộ nhớ tạm! Nhập mã khi thanh toán để được giảm giá.`);
  }).catch(() => {
    prompt('Sao chép mã voucher:', code);
  });
}

// Build dynamic loyalty notifications
function buildMembershipNotifications() {
  const notifs = [];
  const rank = customerStats.value.hangThanhVien || authStore.user?.hangThanhVien || 'BRONZE';
  const discount = customerStats.value.chietKhauHang || getMemberDiscountRateText(rank);

  // 1. Welcome / Active Privilege
  notifs.push({
    id: 'rank-privilege',
    title: `Đặc quyền Hội viên ${getRankNameVN(rank)}`,
    desc: `Tài khoản của bạn đang được hưởng chiết khấu giảm ${discount} trên toàn bộ đơn hàng tại GOFIT.`,
    time: 'Vừa xong',
    icon: getRankBadgeIcon(rank),
    unread: true
  });

  // 2. Urgent maintenance / downgrade warning
  if (customerStats.value.canhBaoGiamHang || (customerStats.value.soNgayChuaMua >= 45 && rank !== 'BRONZE')) {
    notifs.push({
      id: 'rank-warning',
      title: `Cảnh báo nguy cơ hạ Hạng ${getRankNameVN(rank)}`,
      desc: `Bạn đã ${customerStats.value.soNgayChuaMua} ngày chưa mua hàng! Hãy đặt 1 đơn hàng trước ${formatDateTimeStr(customerStats.value.hanDuyTriHang)} để duy trì đặc quyền giảm ${discount}.`,
      time: '1 giờ trước',
      icon: '⚠️',
      unread: true
    });
  } else if (rank !== 'BRONZE' && customerStats.value.hanDuyTriHang) {
    notifs.push({
      id: 'rank-safe',
      title: `Hạng ${getRankNameVN(rank)} đang ở trạng thái an toàn`,
      desc: `Chu kỳ duy trì hạng của bạn còn hiệu lực đến ngày ${formatDateTimeStr(customerStats.value.hanDuyTriHang)}.`,
      time: 'Hôm nay',
      icon: '🛡️',
      unread: false
    });
  }

  // 3. Next Rank Progress Goal
  if (rank !== 'DIAMOND' && customerStats.value.hangTiepTheo) {
    notifs.push({
      id: 'rank-next-goal',
      title: `Mục tiêu thăng hạng ${getRankNameVN(customerStats.value.hangTiepTheo)}`,
      desc: `Chi tiêu thêm ${formatPrice(customerStats.value.tienCanDeLenHang || 0)} và hoàn thành thêm ${customerStats.value.donCanDeLenHang || 0} đơn để nâng hạng!`,
      time: 'Hôm qua',
      icon: '🚀',
      unread: false
    });
  }

  // 4. Exclusive Vouchers notice
  if (exclusiveVouchers.value.length > 0) {
    notifs.push({
      id: 'rank-vouchers',
      title: `Ưu đãi Voucher độc quyền cho hạng ${getRankNameVN(rank)}`,
      desc: `Bạn có ${exclusiveVouchers.value.length} mã giảm giá đặc quyền đang sẵn sàng sử dụng. Hãy chọn mã và mua sắm ngay!`,
      time: '2 ngày trước',
      icon: '🎁',
      unread: true
    });
  }

  membershipNotifications.value = notifs;
}

// Load Customer Loyalty Data from Backend
async function loadCustomerLoyaltyData() {
  if (!authStore.user) return;
  loadingMembershipData.value = true;
  try {
    let customerId = authStore.user.id;
    
    // Always query customer from backend by username / email / phone to get exact ID and live data
    const searchKey = authStore.user.tenDangNhap || authStore.user.email || authStore.user.soDienThoai;
    if (searchKey) {
      try {
        const resList = await customerService.getCustomers({ keyword: searchKey, page: 0, size: 5 });
        const cList = resList.data?.content || resList.value?.content || resList.data || [];
        if (Array.isArray(cList) && cList.length > 0) {
          const matched = cList.find(c => 
            (c.tenDangNhap && c.tenDangNhap.toLowerCase() === authStore.user.tenDangNhap?.toLowerCase()) ||
            (c.email && c.email.toLowerCase() === authStore.user.email?.toLowerCase()) ||
            (c.soDienThoai && c.soDienThoai === authStore.user.soDienThoai)
          ) || cList[0];
          if (matched) {
            customerId = matched.id;
          }
        }
      } catch (errSearch) {
        console.warn('Lỗi tra cứu thông tin khách hàng đồng bộ:', errSearch);
      }
    }

    if (customerId) {
      const res = await customerService.getCustomer(customerId);
      const data = res.data || res.value || res;
      if (data) {
        // If account is locked/inactive in DB, immediately log out and redirect
        if (data.trangThaiHoatDong === false || data.trangThaiHoatDong === 0) {
          authStore.logout();
          alert('⚠️ Thông báo: Tài khoản của bạn hiện đang bị KHÓA hoặc NGỪNG HOẠT ĐỘNG bởi quản trị viên. Hệ thống sẽ tự động đăng xuất.');
          router.push('/login');
          return;
        }

        customerStats.value = { ...customerStats.value, ...data };
        if (authStore.user) {
          authStore.user.id = data.id;
          authStore.user.hoTen = data.hoTen;
          authStore.user.soDienThoai = data.soDienThoai;
          authStore.user.email = data.email;
          authStore.user.hangThanhVien = data.hangThanhVien;
          authStore.user.diemTichLuy = data.diemTichLuy;
          authStore.user.trangThaiHoatDong = data.trangThaiHoatDong;
          localStorage.setItem('user', JSON.stringify(authStore.user));
        }

        profileForm.value.hoTen = data.hoTen || profileForm.value.hoTen;
        profileForm.value.phone = data.soDienThoai || profileForm.value.phone;
        profileForm.value.email = data.email || profileForm.value.email;
        if (data.diaChiMacDinh) {
          profileForm.value.diaChi = data.diaChiMacDinh;
        }
      }

      // Fetch exclusive vouchers
      const vRes = await customerService.getExclusiveVouchers(customerId);
      const vData = vRes.data || vRes.value || vRes;
      exclusiveVouchers.value = Array.isArray(vData) ? vData : [];
    }
  } catch (error) {
    console.error('Lỗi tải thông tin hội viên & voucher đặc quyền:', error);
  } finally {
    loadingMembershipData.value = false;
    buildMembershipNotifications();
  }
}

const allCustomerNotifications = computed(() => {
  return [...membershipNotifications.value, ...localNotifications.value];
});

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

// --- WRITE REVIEW MODAL LOGIC & FILE UPLOADS ---
const showCustomerReviewModal = ref(false);
const reviewOrder = ref(null);
const selectedReviewProduct = ref(null);
const reviewStar = ref(5);
const reviewContent = ref('');
const reviewUploadedImages = ref([]);
const uploadingReviewImages = ref(false);
const isDraggingReviewFiles = ref(false);
const reviewFileInputRef = ref(null);
const submittingCustomerReview = ref(false);

function triggerReviewFileInput() {
  if (reviewFileInputRef.value) {
    reviewFileInputRef.value.click();
  }
}

async function handleReviewFileSelect(e) {
  const files = e.target.files;
  if (files && files.length > 0) {
    await uploadReviewFiles(Array.from(files));
  }
  if (reviewFileInputRef.value) {
    reviewFileInputRef.value.value = '';
  }
}

async function handleReviewFileDrop(e) {
  isDraggingReviewFiles.value = false;
  const files = e.dataTransfer?.files;
  if (files && files.length > 0) {
    await uploadReviewFiles(Array.from(files));
  }
}

async function uploadReviewFiles(files) {
  const imageFiles = files.filter(f => f.type.startsWith('image/'));
  if (imageFiles.length === 0) {
    alert('Vui lòng chọn file hình ảnh (JPG, PNG, WEBP,...)');
    return;
  }

  const remainingSlots = 5 - reviewUploadedImages.value.length;
  if (remainingSlots <= 0) {
    alert('Bạn chỉ có thể tải lên tối đa 5 hình ảnh cho mỗi đánh giá!');
    return;
  }

  const filesToUpload = imageFiles.slice(0, remainingSlots);

  try {
    uploadingReviewImages.value = true;
    for (const file of filesToUpload) {
      const formData = new FormData();
      formData.append('file', file);

      const res = await fetch('/api/images/upload', {
        method: 'POST',
        body: formData
      });

      if (res.ok) {
        const data = await res.json();
        if (data.url) {
          reviewUploadedImages.value.push(data.url);
        }
      } else {
        console.error('Lỗi upload ảnh:', file.name);
      }
    }
  } catch (err) {
    console.error('Lỗi khi tải file ảnh:', err);
    alert('Có lỗi xảy ra khi tải ảnh lên máy chủ!');
  } finally {
    uploadingReviewImages.value = false;
  }
}

function removeReviewUploadedImage(index) {
  reviewUploadedImages.value.splice(index, 1);
}

function openWriteReviewModal(order) {
  reviewOrder.value = order;
  if (order.orderDetails && order.orderDetails.length > 0) {
    selectedReviewProduct.value = order.orderDetails[0];
  } else {
    selectedReviewProduct.value = null;
  }
  reviewStar.value = 5;
  reviewContent.value = '';
  reviewUploadedImages.value = [];
  showCustomerReviewModal.value = true;
}

async function submitCustomerReview() {
  if (!reviewOrder.value || !selectedReviewProduct.value) {
    alert('Vui lòng chọn sản phẩm cần đánh giá!');
    return;
  }
  if (!reviewContent.value.trim()) {
    alert('Vui lòng nhập nội dung đánh giá!');
    return;
  }

  try {
    submittingCustomerReview.value = true;
    const targetProductId = selectedReviewProduct.value.productId 
      || selectedReviewProduct.value.sanPhamChiTiet?.sanPham?.id
      || selectedReviewProduct.value.productVariantId 
      || selectedReviewProduct.value.idSanPham 
      || selectedReviewProduct.value.id;

    const reqBody = {
      idSanPham: targetProductId,
      idNguoiDung: authStore.user?.id || null,
      idHoaDon: reviewOrder.value.id,
      soSao: reviewStar.value,
      noiDung: reviewContent.value.trim(),
      hinhAnh: reviewUploadedImages.value.length > 0 ? JSON.stringify(reviewUploadedImages.value) : null
    };

    const res = await fetch('/api/customer/danh-gia', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(reqBody)
    });

    if (res.ok) {
      alert('🎉 Đã gửi đánh giá sản phẩm thành công! Cảm ơn ý kiến đóng góp của bạn.');
      showCustomerReviewModal.value = false;
    } else {
      alert('Không thể gửi đánh giá. Vui lòng thử lại sau.');
    }
  } catch (e) {
    console.error('Lỗi gửi đánh giá sản phẩm:', e);
    alert('Có lỗi xảy ra khi gửi đánh giá!');
  } finally {
    submittingCustomerReview.value = false;
  }
}

function isOnlinePaid(order) {
  if (!order) return false;
  const method = (order.paymentMethod || order.phuongThucThanhToan || '').toUpperCase();
  return method.includes('VNPAY') || method.includes('BANK') || method.includes('ONLINE') || method.includes('CHUYỂN KHOẢN') || method.includes('ATM') || method.includes('NCB');
}

let customerDataBcChannel = null;

onMounted(async () => {
  try {
    customerDataBcChannel = new BroadcastChannel('admin_data_channel');
    customerDataBcChannel.onmessage = async (event) => {
      if (event.data.type === 'ORDER_UPDATED' || event.data.type === 'INVOICE_UPDATED' || event.data.type === 'CUSTOMER_UPDATED') {
        console.log('[Customer OrderTracking] Real-time broadcast received. Refreshing order & loyalty list...');
        if (activeTab.value === 'guest-track' && guestSearchEmail.value) {
          await handleGuestTrack();
        } else {
          await loadOrders();
          await loadCustomerLoyaltyData();
        }
      }
    };
  } catch (err) {
    console.error('Lỗi khi khởi tạo BroadcastChannel ở màn hình khách hàng:', err);
  }

  // Handle route tab if provided
  if (route.query.tab) {
    activeTab.value = route.query.tab;
  }

  // Sync profileForm with authStore user if exists
  if (authStore.user) {
    profileForm.value.hoTen = authStore.user.hoTen || '';
    profileForm.value.phone = authStore.user.soDienThoai || '';
    profileForm.value.email = authStore.user.email || '';
    profileForm.value.diaChi = authStore.user.diaChi || authStore.user.diaChiMacDinh || '';

    if (authStore.user.id) {
      customerService.getCustomerAddresses(authStore.user.id).then(res => {
        const list = res.data || res.value || res || [];
        if (Array.isArray(list) && list.length > 0) {
          const def = list.find(a => a.isDefault || a.laMacDinh) || list[0];
          if (def) {
            profileForm.value.diaChi = def.fullAddress || def.diaChiDayDu || def.address;
          }
        }
      }).catch(err => console.error('Lỗi nạp địa chỉ profile:', err));
    }

    await loadCustomerLoyaltyData();
  } else {
    activeTab.value = 'guest-track';
  }

  const urlEmail = route.query.email || route.query.guestEmail;
  const urlCode = route.query.orderCode;
  if (urlEmail) {
    guestSearchEmail.value = urlEmail;
    if (urlCode) guestSearchOrderCode.value = urlCode;
    activeTab.value = 'guest-track';
    await handleGuestTrack();
  } else if (authStore.user) {
    await loadOrders();
  }
});

// Watch tab change to load data
watch(activeTab, async (newTab) => {
  if (newTab === 'membership') {
    await loadCustomerLoyaltyData();
  }
});

// Sync profileForm and reload orders when authStore user changes
watch(() => authStore.user, async (newVal) => {
  if (newVal) {
    profileForm.value.hoTen = newVal.hoTen || '';
    profileForm.value.phone = newVal.soDienThoai || '';
    profileForm.value.email = newVal.email || '';
    profileForm.value.diaChi = newVal.diaChi || newVal.diaChiMacDinh || '';
    if (newVal.id) {
      customerService.getCustomerAddresses(newVal.id).then(res => {
        const list = res.data || res.value || res || [];
        if (Array.isArray(list) && list.length > 0) {
          const def = list.find(a => a.isDefault || a.laMacDinh) || list[0];
          if (def) {
            profileForm.value.diaChi = def.fullAddress || def.diaChiDayDu || def.address;
          }
        }
      }).catch(err => console.error('Lỗi nạp địa chỉ profile:', err));
    }
    await loadCustomerLoyaltyData();
    if (activeTab.value === 'orders') {
      await loadOrders();
    }
  }
}, { immediate: true, deep: true });

// Reload orders list whenever user navigates back to /account
watch(() => route.path, (newPath) => {
  if (newPath === '/account' && authStore.user && activeTab.value === 'orders') {
    loadOrders();
  }
});

async function loadOrders() {
  if (!authStore.user) {
    isLoading.value = false;
    return;
  }
  isLoading.value = true;
  fetchOrdersError.value = '';
  try {
    const params = {
      page: 0,
      size: 200
    };
    const response = await orderService.getOrders(params);
    const allOrders = response.data?.content || response.data || [];
    ordersList.value = allOrders;

    // Thiết lập đơn hàng được theo dõi ban đầu & giữ nguyên đơn đang được chọn
    const filtered = filteredOrders.value;
    if (filtered.length > 0) {
      if (selectedOrder.value && selectedOrder.value.id) {
        const currentId = selectedOrder.value.id;
        const updated = filtered.find(o => o.id === currentId);
        selectedOrder.value = updated ? updated : filtered[0];
      } else {
        selectedOrder.value = filtered[0];
      }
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
  const currentEmail = (authStore.user.email || '').toLowerCase();
  const currentPhone = authStore.user.soDienThoai;
  
  const results = allOrders.filter(o => {
    const matchUser = o.customerUsername && o.customerUsername.toLowerCase() === currentUsername;
    const matchEmail = currentEmail && o.email && o.email.toLowerCase() === currentEmail;
    const matchPhone = currentPhone && o.customerPhone && o.customerPhone === currentPhone;
    return matchUser || matchEmail || matchPhone;
  });

  return [...results].sort((a, b) => b.id - a.id);
});

const currentStageIdx = computed(() => {
  if (!selectedOrder.value) return -1;
  const status = selectedOrder.value.status !== undefined ? selectedOrder.value.status : selectedOrder.value.trangThai;
  if (status === 4 || status === 5) return -1; // Cancelled or Failed delivery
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
    case 5: return 'Giao thất bại';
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
    case 5: return 'status-cancelled';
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
  const name = detail?.productName || '';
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

function getProductImage(detail) {
  return getDetailImage(detail);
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
  if (status === 3 || status === 4 || status === 5) return; // Completed, cancelled, or failed, no need to poll
  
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
        if (currentStatus === 3 || currentStatus === 4 || currentStatus === 5) {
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
  if (customerDataBcChannel) {
    customerDataBcChannel.close();
  }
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
  
  if (status >= 1 && status !== 4 && status !== 5) {
    const confTime = new Date(createdDate.getTime() + 2 * 60 * 1000);
    logs.push({
      title: 'Đã xác nhận đơn hàng',
      desc: 'Nhân viên kho đã kiểm tra tồn kho, chuẩn bị đóng gói sản phẩm.',
      time: formatDateTime(confTime),
      icon: '✔️',
      class: 'completed'
    });
  }
  
  if (status >= 2 && status !== 4 && status !== 5) {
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

  if (status === 5) {
    const failTime = new Date(createdDate.getTime() + 10 * 60 * 1000);
    logs.push({
      title: 'Giao hàng không thành công',
      desc: 'Người nhận từ chối nhận hàng hoặc không liên lạc được. Toàn bộ sản phẩm đã được tự động chuyển hoàn về kho.',
      time: formatDateTime(failTime),
      icon: '🚫',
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

/* ===================================================
   MEMBERSHIP & LOYALTY PRIVILEGES STYLING
   =================================================== */

.profile-tier-badge-container {
  margin-top: 6px;
}

.sidebar-tier-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 3px 10px;
  border-radius: 9999px;
  font-size: 0.72rem;
  font-weight: 700;
  letter-spacing: 0.02em;
  transition: transform 0.2s ease;
}
.sidebar-tier-badge:hover {
  transform: translateY(-1px);
}

.membership-tab-panel {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.membership-header-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
}

.tab-subtitle {
  color: #64748b;
  font-size: 0.9rem;
  margin-top: 4px;
  line-height: 1.5;
}

.btn-refresh-loyalty {
  background: #f8fafc;
  border: 1px solid #cbd5e1;
  color: #334155;
  padding: 6px 14px;
  border-radius: 8px;
  font-weight: 600;
  font-size: 0.85rem;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s ease;
}
.btn-refresh-loyalty:hover {
  background: #f1f5f9;
  border-color: #94a3b8;
}

/* Digital VIP Card Themes */
.vip-member-card {
  position: relative;
  border-radius: 16px;
  padding: 1.75rem 2rem;
  color: #ffffff;
  overflow: hidden;
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.25), 0 8px 10px -6px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 220px;
}

.card-bg-pattern {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  background-image: radial-gradient(circle at 80% 20%, rgba(255,255,255,0.15) 0%, transparent 60%),
                    radial-gradient(circle at 20% 80%, rgba(255,255,255,0.1) 0%, transparent 50%);
  pointer-events: none;
}

.card-theme-bronze {
  background: linear-gradient(135deg, #78350f 0%, #b45309 50%, #d97706 100%);
  border: 1px solid #b45309;
}

.card-theme-silver {
  background: linear-gradient(135deg, #334155 0%, #475569 50%, #64748b 100%);
  border: 1px solid #94a3b8;
}

.card-theme-gold {
  background: linear-gradient(135deg, #854d0e 0%, #ca8a04 50%, #eab308 100%);
  border: 1px solid #fde047;
}

.card-theme-diamond {
  background: linear-gradient(135deg, #1e1b4b 0%, #312e81 40%, #4338ca 70%, #6366f1 100%);
  border: 1px solid #a5b4fc;
}

.vip-card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  z-index: 1;
}

.brand-logo-area {
  display: flex;
  flex-direction: column;
}

.brand-name {
  font-weight: 900;
  font-size: 1.15rem;
  letter-spacing: 0.1em;
}

.card-sub-brand {
  font-size: 0.68rem;
  letter-spacing: 0.15em;
  opacity: 0.85;
}

.tier-badge-gold-shine {
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255, 255, 255, 0.35);
  padding: 4px 12px;
  border-radius: 9999px;
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 800;
  font-size: 0.85rem;
  letter-spacing: 0.05em;
}

.vip-card-middle {
  margin: 1.25rem 0;
  position: relative;
  z-index: 1;
}

.member-name-label {
  font-size: 0.7rem;
  letter-spacing: 0.12em;
  opacity: 0.75;
  margin-bottom: 2px;
}

.member-name-val {
  font-size: 1.35rem;
  font-weight: 800;
  letter-spacing: 0.03em;
  text-shadow: 0 1px 3px rgba(0,0,0,0.3);
}

.member-privilege-text {
  font-size: 0.88rem;
  margin-top: 4px;
  opacity: 0.95;
}

.vip-card-bottom {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  position: relative;
  z-index: 1;
  border-top: 1px solid rgba(255, 255, 255, 0.2);
  padding-top: 0.85rem;
}

.card-bottom-col {
  display: flex;
  flex-direction: column;
}

.c-lbl {
  font-size: 0.65rem;
  letter-spacing: 0.1em;
  opacity: 0.75;
}

.c-val {
  font-size: 0.92rem;
}

/* Loyalty KPI Cards */
.loyalty-kpi-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
}

.loyalty-kpi-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 1.2rem 1.4rem;
  display: flex;
  align-items: center;
  gap: 1rem;
  border: 1px solid #e2e8f0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
}

.spend-kpi { border-left: 4px solid #10b981; }
.orders-kpi { border-left: 4px solid #3b82f6; }
.points-kpi { border-left: 4px solid #f59e0b; }

.kpi-icon-wrap {
  font-size: 2rem;
  line-height: 1;
}

.kpi-text-wrap {
  display: flex;
  flex-direction: column;
}

.kpi-label {
  font-size: 0.8rem;
  color: #64748b;
  font-weight: 500;
}

.kpi-value {
  font-size: 1.15rem;
  font-weight: 800;
  color: #0f172a;
}

/* Tier Sections */
.tier-section-card {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 2px 8px rgba(0,0,0,0.02);
}

.tier-section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1.25rem;
}

.tier-section-title {
  display: flex;
  gap: 0.75rem;
}

.tier-section-title .sec-icon {
  font-size: 1.6rem;
  line-height: 1;
}

.tier-section-title h4 {
  margin: 0;
  font-size: 1.05rem;
  font-weight: 700;
  color: #0f172a;
}

.tier-section-title .sec-desc {
  margin: 4px 0 0 0;
  font-size: 0.85rem;
  color: #64748b;
}

.progress-percent-pill {
  background: #eff6ff;
  color: #2563eb;
  padding: 4px 12px;
  border-radius: 9999px;
  font-weight: 700;
  font-size: 0.8rem;
  border: 1px solid #bfdbfe;
  white-space: nowrap;
}

/* Upgrade Progress */
.progress-track-large {
  width: 100%;
  height: 12px;
  background: #e2e8f0;
  border-radius: 9999px;
  overflow: hidden;
  margin-bottom: 1.25rem;
}

.progress-fill-large {
  height: 100%;
  background: linear-gradient(90deg, #3b82f6 0%, #8b5cf6 50%, #ec4899 100%);
  border-radius: 9999px;
  transition: width 0.5s ease;
}

.tier-criteria-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
}

.criteria-box {
  display: flex;
  align-items: center;
  gap: 0.85rem;
  padding: 0.9rem 1.1rem;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
}

.criteria-box.achieved {
  background: #f0fdf4;
  border-color: #bbf7d0;
}

.crit-icon {
  font-size: 1.5rem;
}

.crit-info {
  display: flex;
  flex-direction: column;
}

.crit-lbl {
  font-size: 0.78rem;
  color: #64748b;
  font-weight: 500;
}

.crit-val {
  font-size: 0.92rem;
  color: #1e293b;
}

.max-tier-crown-banner {
  padding: 1rem 1.25rem;
  background: linear-gradient(135deg, #fdf4ff 0%, #fae8ff 100%);
  border: 1px solid #f0abfc;
  border-radius: 10px;
  color: #86198f;
  font-weight: 700;
  font-size: 0.95rem;
}

/* Maintenance Grid & Alerts */
.maintenance-meta-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
  background: #f8fafc;
  padding: 1rem 1.25rem;
  border-radius: 10px;
  margin-bottom: 1.25rem;
  border: 1px solid #e2e8f0;
}

.m-meta-item {
  display: flex;
  flex-direction: column;
}

.m-meta-lbl {
  font-size: 0.78rem;
  color: #64748b;
}

.m-meta-val {
  font-size: 0.95rem;
  margin-top: 2px;
}

.downgrade-alert-banner {
  display: flex;
  gap: 1rem;
  background: #fef2f2;
  border: 1px solid #fecaca;
  border-radius: 10px;
  padding: 1.2rem 1.4rem;
  color: #991b1b;
}

.alert-icon-big {
  font-size: 2.2rem;
  line-height: 1;
}

.alert-text-body h5 {
  margin: 0 0 4px 0;
  font-size: 0.95rem;
  font-weight: 800;
  color: #991b1b;
}

.alert-text-body p {
  margin: 0 0 12px 0;
  font-size: 0.88rem;
  line-height: 1.5;
  color: #7f1d1d;
}

.btn-shop-maintain-rank {
  display: inline-block;
  background: #ef4444;
  color: #ffffff;
  padding: 8px 18px;
  border-radius: 8px;
  font-weight: 700;
  font-size: 0.85rem;
  text-decoration: none;
  transition: background 0.2s ease;
}
.btn-shop-maintain-rank:hover {
  background: #dc2626;
}

.safe-status-banner {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  background: #f0fdf4;
  border: 1px solid #bbf7d0;
  border-radius: 10px;
  padding: 0.9rem 1.25rem;
  color: #166534;
  font-size: 0.88rem;
}

.safe-icon {
  font-size: 1.5rem;
}

.safe-text {
  display: flex;
  flex-direction: column;
}

/* Exclusive Vouchers Grid */
.btn-use-all-vouchers {
  background: #eff6ff;
  border: 1px solid #bfdbfe;
  color: #2563eb;
  padding: 6px 14px;
  border-radius: 8px;
  font-weight: 600;
  font-size: 0.85rem;
  text-decoration: none;
  white-space: nowrap;
}
.btn-use-all-vouchers:hover {
  background: #dbeafe;
}

.exclusive-vouchers-customer-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
}

.customer-voucher-ticket {
  position: relative;
  border: 1px dashed #cbd5e1;
  border-radius: 12px;
  background: #f8fafc;
  display: flex;
  overflow: hidden;
  box-shadow: 0 2px 6px rgba(0,0,0,0.02);
}

.ticket-badge-tier {
  position: absolute;
  top: 8px;
  right: 8px;
  font-size: 0.68rem;
  font-weight: 700;
  background: #fee2e2;
  color: #991b1b;
  padding: 2px 8px;
  border-radius: 4px;
}

.ticket-left {
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  border-right: 2px dashed #cbd5e1;
  padding: 1.2rem 1rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-width: 110px;
  text-align: center;
}

.v-discount-large {
  font-size: 1.35rem;
  font-weight: 900;
  color: #1d4ed8;
  line-height: 1.1;
}

.v-discount-sub {
  font-size: 0.65rem;
  font-weight: 700;
  color: #64748b;
  letter-spacing: 0.08em;
  margin-top: 2px;
}

.ticket-right {
  padding: 1rem 1.2rem;
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.v-name-title {
  font-size: 0.9rem;
  font-weight: 700;
  color: #0f172a;
  margin-bottom: 4px;
  padding-right: 80px;
}

.v-min-cond {
  font-size: 0.78rem;
  color: #64748b;
}

.v-expiry {
  font-size: 0.72rem;
  color: #94a3b8;
  margin-top: 2px;
}

.v-action-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.v-code-tag {
  font-family: monospace;
  font-weight: 800;
  font-size: 0.9rem;
  color: #2563eb;
  background: #ffffff;
  padding: 3px 8px;
  border-radius: 6px;
  border: 1px solid #bfdbfe;
}

.btn-copy-ticket {
  border: none;
  background: #2563eb;
  color: #ffffff;
  font-weight: 600;
  font-size: 0.78rem;
  padding: 5px 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.2s ease;
}
.btn-copy-ticket:hover {
  background: #1d4ed8;
}

.empty-exclusive-vouchers {
  text-align: center;
  padding: 2.5rem 1rem;
  color: #94a3b8;
  font-size: 0.9rem;
}
.empty-exclusive-vouchers span {
  font-size: 2.5rem;
  display: block;
  margin-bottom: 8px;
}

/* Policy Matrix Table */
.policy-matrix-table-wrap {
  overflow-x: auto;
}

.cust-policy-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.85rem;
}

.cust-policy-table th {
  background: #f1f5f9;
  color: #475569;
  font-weight: 600;
  padding: 10px 14px;
  border: 1px solid #e2e8f0;
  text-align: left;
}

.cust-policy-table td {
  padding: 10px 14px;
  border: 1px solid #e2e8f0;
  color: #1e293b;
}

.cust-policy-table tr.highlight-current-tier {
  background-color: #f0fdf4;
  border-left: 3px solid #10b981;
}

.t-badge {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 9999px;
  font-weight: 700;
  font-size: 0.75rem;
}

.t-bronze { background: #fef3c7; color: #92400e; border: 1px solid #fde68a; }
.t-silver { background: #f1f5f9; color: #334155; border: 1px solid #cbd5e1; }
.t-gold { background: #fef08a; color: #854d0e; border: 1px solid #facc15; }
.t-diamond { background: #e0e7ff; color: #4338ca; border: 1px solid #a5b4fc; }

.btn-mini-link {
  background: none;
  border: none;
  padding: 0;
  color: #2563eb;
  font-weight: 600;
  font-size: 0.8rem;
  cursor: pointer;
  text-decoration: underline;
}

.rank-notif-highlight {
  border-left: 4px solid #8b5cf6 !important;
  background-color: #faf5ff !important;
}
</style>
