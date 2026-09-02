<template>
  <div class="checkout-page-container">
    <!-- Steps Stepper Indicator -->
    <div class="checkout-stepper-gofit">
      <div :class="['step-node', { active: currentStep >= 1, completed: currentStep > 1 }]">
        <span class="step-num">1</span>
        <span class="step-label">Vận Chuyển</span>
      </div>
      <div class="step-line" :class="{ completed: currentStep > 1 }"></div>
      <div :class="['step-node', { active: currentStep >= 2, completed: currentStep > 2 }]">
        <span class="step-num">2</span>
        <span class="step-label">Thanh Toán</span>
      </div>
      <div class="step-line" :class="{ completed: currentStep > 2 }"></div>
      <div :class="['step-node', { active: currentStep >= 3 }]">
        <span class="step-num">3</span>
        <span class="step-label">Hoàn Tất</span>
      </div>
    </div>

    <!-- Main Grid -->
    <div class="checkout-grid">
      
      <!-- STEP 1: Shipping and Delivery details -->
      <div v-if="currentStep === 1" class="checkout-main-content">
        <form @submit.prevent="goToPaymentStep" class="checkout-form-panel">
          <h3 class="section-title">📦 Thông Tin Giao Nhận Hàng</h3>
          
          <!-- Multiple Saved Addresses Section -->
          <div v-if="authStore.user" class="saved-addresses-section">
            <div class="saved-addresses-header">
              <span class="addresses-section-title">📍 Sổ địa chỉ giao nhận (Đa địa chỉ)</span>
              <button type="button" class="btn-change-address" @click="showAddressModal = true">
                {{ savedAddresses.length > 0 ? 'Thay đổi địa chỉ' : '+ Thêm địa chỉ mới' }}
              </button>
            </div>
            
            <div class="active-address-card-checkout" v-if="selectedAddressLabel || form.address">
              <div class="addr-card-badge-row">
                <span class="addr-label-badge">{{ selectedAddressLabel || 'Nhà riêng' }}</span>
                <span class="default-badge" v-if="selectedAddressIsDefault">Mặc định</span>
              </div>
              <div class="addr-receiver-info">
                <strong>{{ form.name || 'Người nhận' }}</strong> | <span>{{ form.phone || 'Chưa có SĐT' }}</span>
              </div>
              <p class="addr-text">{{ form.address || 'Chưa thiết lập địa chỉ giao nhận' }}</p>
            </div>

            <div class="no-address-prompt" v-else style="padding: 12px; background: #f8fafc; border: 1px dashed #cbd5e1; border-radius: 8px; margin-top: 8px; display: flex; justify-content: space-between; align-items: center;">
              <span style="font-size: 0.88rem; color: #64748b;">Chưa có địa chỉ nào trong sổ địa chỉ.</span>
              <button type="button" class="btn-add-address-quick" @click="openAddModal" style="background: #0284c7; color: #fff; border: none; padding: 6px 12px; border-radius: 6px; font-size: 0.82rem; font-weight: 600; cursor: pointer;">+ Thêm địa chỉ</button>
            </div>
          </div>
          
          <div class="form-row-two">
            <div class="form-group">
              <label class="form-label">Họ tên người nhận *</label>
              <input type="text" v-model="form.name" required class="form-input" placeholder="Nguyễn Văn A">
            </div>
            <div class="form-group">
              <label class="form-label">Số điện thoại *</label>
              <input type="tel" v-model="form.phone" required class="form-input" placeholder="0901234567">
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">Email nhận thông báo hành trình đơn hàng *</label>
            <input type="email" v-model="form.email" required class="form-input" placeholder="tenemailcuaban@gmail.com">
          </div>

          <div class="form-row-two" style="display: grid; grid-template-columns: repeat(2, 1fr); gap: 1rem; margin-bottom: 1rem;">
            <div class="form-group">
              <label class="form-label">Tỉnh / Thành phố *</label>
              <select v-model="selectedProvince" @change="handleProvinceChange" required class="form-select" style="width: 100%; height: 42px; padding: 8px; border-radius: 6px; border: 1px solid #ddd; background: #fff;">
                <option :value="null">-- Chọn Tỉnh/Thành phố --</option>
                <option v-for="p in provinces" :key="p.code" :value="p">{{ p.name }}</option>
              </select>
            </div>
            <div class="form-group">
              <label class="form-label">Xã / Phường *</label>
              <select v-model="selectedWard" @change="handleWardChange" required :disabled="!selectedProvince" class="form-select" style="width: 100%; height: 42px; padding: 8px; border-radius: 6px; border: 1px solid #ddd; background: #fff;">
                <option :value="null">-- Chọn Xã/Phường --</option>
                <option v-for="w in wards" :key="w.code" :value="w">{{ w.name }}</option>
              </select>
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">Số nhà, tên đường *</label>
            <input type="text" v-model="streetAddress" required class="form-input" placeholder="Ví dụ: Số 123, đường Cầu Giấy">
          </div>

          <div class="form-group">
            <label class="form-label">Địa chỉ đầy đủ (Tự động tổng hợp)</label>
            <input type="text" :value="form.address" readonly class="form-input" style="background-color: #f3f4f6; color: #4b5563; cursor: not-allowed;" placeholder="Hệ thống tự tổng hợp địa chỉ">
          </div>

          <div class="form-group">
            <label class="form-label">Ghi chú đơn hàng (Tùy chọn)</label>
            <textarea v-model="form.note" class="form-textarea" placeholder="Ví dụ: Giao giờ hành chính, gọi trước khi giao..."></textarea>
          </div>

          <h3 class="section-title options-margin">🚚 Lựa Chọn Đơn Vị Vận Chuyển</h3>
          <div class="carriers-list">
            <!-- GHTK Carrier -->
            <label class="carrier-card" :class="{ active: form.shippingCarrier === 'GHTK' }">
              <input 
                type="radio" 
                v-model="form.shippingCarrier" 
                value="GHTK" 
                class="radio-input"
              />
              <div class="carrier-info">
                <span class="carrier-name">Giao Hàng Tiết Kiệm (GHTK)</span>
                <span class="carrier-time">Thời gian nhận hàng ước tính: 2 - 3 ngày làm việc</span>
              </div>
              <span class="carrier-price">
                <template v-if="cartStore.totalPrice > 500000">
                  <span style="text-decoration: line-through; color: #94a3b8; font-size: 0.85rem; margin-right: 0.35rem;">{{ formatPrice(getCarrierOriginalFee('GHTK')) }}</span>
                  <span style="color: #10b981; font-weight: 700;">Miễn phí</span>
                </template>
                <template v-else>
                  {{ formatPrice(getCarrierOriginalFee('GHTK')) }}
                </template>
              </span>
            </label>

            <!-- GHN Carrier -->
            <label class="carrier-card" :class="{ active: form.shippingCarrier === 'GHN' }">
              <input 
                type="radio" 
                v-model="form.shippingCarrier" 
                value="GHN" 
                class="radio-input"
              />
              <div class="carrier-info">
                <span class="carrier-name">Giao Hàng Nhanh (GHN)</span>
                <span class="carrier-time">Thời gian nhận hàng ước tính: 1 - 2 ngày làm việc</span>
              </div>
              <span class="carrier-price">
                <template v-if="cartStore.totalPrice > 500000">
                  <span style="text-decoration: line-through; color: #94a3b8; font-size: 0.85rem; margin-right: 0.35rem;">{{ formatPrice(getCarrierOriginalFee('GHN')) }}</span>
                  <span style="color: #10b981; font-weight: 700;">Miễn phí</span>
                </template>
                <template v-else>
                  {{ formatPrice(getCarrierOriginalFee('GHN')) }}
                </template>
              </span>
            </label>
          </div>

          <div class="button-footer">
            <router-link to="/cart" class="btn-back-link">Quay lại giỏ hàng</router-link>
            <button type="submit" class="btn-next-step" :disabled="hasStockErrors">
              {{ hasStockErrors ? 'Vui lòng sửa lại số lượng' : 'TIẾP TỤC THANH TOÁN →' }}
            </button>
          </div>
        </form>
      </div>

      <!-- STEP 2: Payment Selection -->
      <div v-if="currentStep === 2" class="checkout-main-content">
        <div class="checkout-form-panel">
          <h3 class="section-title">💳 Phương Thức Thanh Toán</h3>
          
          <div class="payment-methods-selector">
            <label class="pay-method-option" :class="{ active: form.paymentMethod === 'COD' }">
              <input type="radio" v-model="form.paymentMethod" value="COD" class="radio-input" />
              <span class="pay-icon">💵</span>
              <div class="pay-details">
                <span class="pay-title">Thanh toán khi nhận hàng (COD)</span>
                <span class="pay-desc">Bạn sẽ trả tiền mặt trực tiếp cho nhân viên giao hàng khi nhận được giày.</span>
              </div>
            </label>

            <label class="pay-method-option" :class="{ active: form.paymentMethod === 'VNPAY' }">
              <input type="radio" v-model="form.paymentMethod" value="VNPAY" class="radio-input" />
              <span class="pay-icon">💳</span>
              <div class="pay-details">
                <span class="pay-title">Ví điện tử / Cổng thanh toán VNPAY</span>
                <span class="pay-desc">Cổng thanh toán điện tử an toàn, hỗ trợ quét mã QR bằng ứng dụng ngân hàng hoặc thẻ ATM nội địa.</span>
              </div>
            </label>
          </div>

          <!-- Payment Sandbox Details -->
          <div class="payment-sandbox-details">
            <!-- COD Details -->
            <div v-if="form.paymentMethod === 'COD'" class="sandbox-cod-box">
              <p>📦 <strong>Nhận hàng thanh toán trực tiếp (COD):</strong></p>
              <p class="cod-note">Bạn sẽ thanh toán tổng cộng <strong class="text-blue">{{ formatPrice(cartStore.totalPrice + form.shippingFee - discountAmount - memberDiscountAmount) }}</strong> bằng tiền mặt cho nhân viên giao hàng khi nhận được giày.</p>
            </div>

            <!-- VNPAY Secure Payment Details -->
            <div v-if="form.paymentMethod === 'VNPAY'" class="sandbox-vnpay-box">
              <!-- VNPAY Header -->
              <div class="vnpay-header">
                <div class="vnpay-logo-bar">
                  <span class="vnpay-logo-red">VN</span><span class="vnpay-logo-blue">PAY</span>
                  <span class="vnpay-badge">🔒 THANH TOÁN BẢO MẬT</span>
                </div>
                <div class="vnpay-order-total-bar">
                  Số tiền thanh toán: <strong class="vnpay-amount">{{ formatPrice(cartStore.totalPrice + form.shippingFee - discountAmount - memberDiscountAmount) }}</strong>
                </div>
                <div class="qr-timer">Hiệu lực: <span class="timer-red">{{ formattedTime }}</span></div>
              </div>
              
              <!-- VNPAY Content Grid -->
              <div class="vnpay-body-grid">
                <!-- Column 1: QR Payment -->
                <div class="vnpay-qr-column">
                  <h4 class="vnpay-column-title">Cách 1: Quét mã QR thanh toán</h4>
                  
                  <div class="qr-code-graphic">
                    <div class="qr-logo-overlay">VNPAY</div>
                    <div class="qr-dots-matrix"></div>
                  </div>
                  
                  <div class="qr-details-text">
                    <p class="vnpay-instruction">Mở ứng dụng Mobile Banking quét mã QR để thanh toán an toàn.</p>
                    <div class="transfer-info-field">
                      <span>Mã GD:</span>
                      <strong>VNP_{{ tempOrderCode }}</strong>
                    </div>
                  </div>
                </div>

                <!-- Column 2: ATM Bank Payment -->
                <div class="vnpay-card-column">
                  <h4 class="vnpay-column-title">Cách 2: Thẻ ATM và tài khoản nội địa</h4>
                  
                  <!-- Bank logo grid selection -->
                  <div class="vnpay-bank-logos-grid">
                    <div 
                      v-for="bank in ['NCB', 'VIETCOMBANK', 'TECHCOMBANK', 'BIDV', 'AGRIBANK']" 
                      :key="bank"
                      :class="['bank-logo-card', { active: vnpaySelectedBank === bank }]"
                      @click="vnpaySelectedBank = bank"
                    >
                      {{ bank }}
                    </div>
                  </div>

                  <!-- ATM Card details form -->
                  <div class="vnpay-atm-form">
                    <div class="form-group">
                      <label class="form-label-card">Số thẻ ATM</label>
                      <input 
                        type="text" 
                        v-model="vnpayCard.number" 
                        class="form-input" 
                        placeholder="9704 1985 2613 1432 198 (Thẻ NCB Thử Nghiệm)" 
                        maxlength="19"
                      />
                    </div>
                    <div class="form-row-two">
                      <div class="form-group">
                        <label class="form-label-card">Tên chủ thẻ (Viết hoa không dấu)</label>
                        <input 
                          type="text" 
                          v-model="vnpayCard.holder" 
                          class="form-input" 
                          placeholder="NGUYEN VAN A" 
                        />
                      </div>
                      <div class="form-group">
                        <label class="form-label-card">Ngày phát hành (Tháng/Năm)</label>
                        <input 
                          type="text" 
                          v-model="vnpayCard.expiry" 
                          class="form-input" 
                          placeholder="MM/YY" 
                          maxlength="5"
                        />
                      </div>
                    </div>
                    
                    <button 
                      type="button" 
                      @click="autoFillVnpayTestCard" 
                      class="btn-vnpay-autofill"
                    >
                      ⚡ Sử dụng thẻ thanh toán thử nghiệm
                    </button>
                  </div>
                </div>
              </div>
              
              <!-- Expired Overlay -->
              <div v-if="countdownSeconds === 0" class="qr-expired-overlay">
                <p>⚠️ Phiên thanh toán VNPAY đã hết hạn!</p>
                <button @click="resetTimer" class="btn-refresh-qr">Khởi Tạo Lại Phiên</button>
              </div>
            </div>
          </div>

          <div v-if="submitError" class="payment-error-alert">
            ❌ {{ submitError }}
          </div>

          <div class="button-footer">
            <button type="button" @click="currentStep = 1" class="btn-back-link" :disabled="submitting">← Quay lại bước 1</button>
            <button 
              type="button" 
              @click="submitOrder" 
              class="btn-checkout-action-gofit"
              :disabled="submitting || (form.paymentMethod === 'VNPAY' && countdownSeconds === 0) || hasStockErrors"
            >
              <span v-if="submitting" style="display: flex; align-items: center; gap: 0.5rem;">
                <span class="btn-spinner-icon"></span> Đang xử lý đơn hàng...
              </span>
              <span v-else-if="hasStockErrors">⚠️ Vui lòng sửa lại số lượng</span>
              <span v-else style="display: flex; align-items: center; gap: 0.45rem;">
                <span>🔒 XÁC NHẬN ĐẶT HÀNG & THANH TOÁN</span>
                <span class="btn-price-highlight">{{ formatPrice(cartStore.totalPrice + form.shippingFee - discountAmount - memberDiscountAmount) }}</span>
                <span>➔</span>
              </span>
            </button>
          </div>
        </div>
      </div>

      <!-- STEP 3: Order tracking timeline stepper progress -->
      <div v-if="currentStep === 3" class="checkout-main-content col-full-width">
        <div class="checkout-form-panel tracking-success-panel">
          <div class="success-header">
            <span class="success-badge-icon">🎉</span>
            <h2>ĐẶT HÀNG THÀNH CÔNG!</h2>
            <p class="success-desc">Cảm ơn bạn đã lựa chọn mua sắm giày thể thao tại **GOFIT**.</p>
          </div>

          <div class="order-details-card">
            <h4>Thông tin đơn hàng của bạn</h4>
            <div class="details-grid-gofit">
              <div class="details-col">
                <p>Mã đơn hàng: <strong class="text-blue">{{ createdOrder?.orderCode || createdOrder?.maHoaDon || tempOrderCode }}</strong></p>
                <p>Người nhận: <strong>{{ form.name }}</strong></p>
                <p>Số điện thoại: <strong>{{ form.phone }}</strong></p>
              </div>
              <div class="details-col">
                <p>Địa chỉ giao hàng: <strong>{{ form.address }}</strong></p>
                <p>Vận chuyển: <strong>{{ orderShippingCarrier === 'GHTK' ? 'Giao Hàng Tiết Kiệm' : 'Giao Hàng Nhanh' }}</strong></p>
                <p>Hình thức: <strong>{{ getPaymentMethodName(form.paymentMethod) }}</strong></p>
              </div>
            </div>
            
            <div class="order-summary-success-details">
              <div class="success-summary-row">
                <span>Tạm tính (Giá niêm yết):</span>
                <span>{{ formatPrice(successOriginalTotal) }}</span>
              </div>
              
              <div v-if="successProductCampaignDiscount > 0" class="success-summary-row text-green" style="color: #10b981;">
                <span>🎁 Giảm trực tiếp sản phẩm:</span>
                <span>- {{ formatPrice(successProductCampaignDiscount) }}</span>
              </div>

              <div class="success-summary-row">
                <span>Tạm tính (sau giảm SP):</span>
                <span>{{ formatPrice(successOriginalTotal - successProductCampaignDiscount) }}</span>
              </div>

              <div v-if="successVoucherDiscountAmount > 0" class="success-summary-row text-red">
                <span>Giảm giá Voucher <span class="voucher-code-badge" v-if="createdOrder?.voucherCode" style="background-color: #fee2e2; color: #ef4444; padding: 0.15rem 0.35rem; border-radius: 4px; font-weight: bold; font-size: 0.72rem; margin: 0 0.25rem; display: inline-block; line-height: 1;">{{ createdOrder.voucherCode }}</span>:</span>
                <span>- {{ formatPrice(successVoucherDiscountAmount) }}</span>
              </div>

              <div v-if="successMemberDiscountAmount > 0" class="success-summary-row text-blue" style="color: #0369a1;">
                <span>Ưu đãi hạng <span style="background-color: #e0f2fe; color: #0369a1; padding: 0.15rem 0.35rem; border-radius: 4px; font-weight: bold; font-size: 0.72rem; margin: 0 0.25rem; display: inline-block; line-height: 1;">{{ createdOrder.hangThanhVien || 'DIAMOND' }}</span>:</span>
                <span>- {{ formatPrice(successMemberDiscountAmount) }}</span>
              </div>

              <div class="success-summary-row">
                <span>Phí vận chuyển:</span>
                <span v-if="orderShippingFee > 0">+ {{ formatPrice(orderShippingFee) }}</span>
                <span v-else class="text-success" style="font-weight: 600;">Miễn phí</span>
              </div>
              
              <div class="success-summary-row total-row">
                <span>Tổng số tiền thanh toán/COD:</span>
                <strong class="total-pay-text">{{ formatPrice((createdOrder?.totalAmount || 0) + orderShippingFee) }}</strong>
              </div>
            </div>
          </div>

          <!-- Live Order Tracking Progress Timeline Stepper -->
          <div class="tracking-timeline-stepper">
            <h3 class="stepper-title">🚚 Theo Dõi Tiến Trình Vận Chuyển</h3>
            
            <!-- Cancelled Order Banner -->
            <div v-if="orderTrackingStatus === 4" class="order-cancelled-banner-checkout">
              <span class="cancelled-icon">⚠️</span>
              <div class="cancelled-details" v-if="(createdOrder?.note || createdOrder?.ghiChu || '').includes('HẾT HÀNG CONCURRENT')">
                <h4 style="color: #ef4444;">Đơn hàng đã bị hủy (Hết hàng)</h4>
                <p style="color: #1e293b; font-weight: 500; line-height: 1.5; font-size: 0.95rem;">
                  💌 <strong>Thông báo từ GOFIT:</strong> Rất tiếc, sản phẩm trong đơn hàng COD của bạn hiện đã hết hàng do có khách hàng khác hoàn tất thanh toán trực tuyến trước đó một vài giây. Chúng tôi xin lỗi chân thành vì sự bất tiện này. Nhân viên chăm sóc khách hàng sẽ liên hệ với bạn ngay lập tức qua số điện thoại để hỗ trợ đổi size, đổi mẫu khác hoặc gửi tặng ưu đãi đặc biệt.
                </p>
              </div>
              <div class="cancelled-details" v-else>
                <h4>Đơn hàng đã bị hủy</h4>
                <p>Hệ thống ghi nhận trạng thái HỦY của đơn hàng này. Mọi biến thể sản phẩm liên quan đã được tự động hoàn trả tồn kho.</p>
              </div>
            </div>

            <div v-else class="stepper-timeline">
              <!-- Stage 0: Created -->
              <div class="timeline-node" :class="{ completed: orderTrackingStatus >= 0, active: orderTrackingStatus === 0 }">
                <div class="node-icon">📝</div>
                <div class="node-details">
                  <span class="node-title">Đơn hàng đã đặt</span>
                  <span class="node-time">Đơn hàng đã được ghi nhận trên hệ thống.</span>
                </div>
              </div>
              
              <!-- Stage 1: Confirmed -->
              <div class="timeline-node" :class="{ completed: orderTrackingStatus >= 1, active: orderTrackingStatus === 1 }">
                <div class="node-icon">✔️</div>
                <div class="node-details">
                  <span class="node-title">Đã xác nhận đơn</span>
                  <span class="node-time" v-if="orderTrackingStatus >= 1">Nhân viên kho đã kiểm tra tồn kho và đóng gói.</span>
                  <span class="node-time" v-else>Đang chờ xác nhận...</span>
                </div>
              </div>

              <!-- Stage 2: Shipped -->
              <div class="timeline-node" :class="{ completed: orderTrackingStatus >= 2, active: orderTrackingStatus === 2 }">
                <div class="node-icon">🚚</div>
                <div class="node-details">
                  <span class="node-title">Đang giao hàng</span>
                  <span class="node-time" v-if="orderTrackingStatus >= 2">Đơn hàng đã bàn giao cho bưu tá {{ form.shippingCarrier }}.</span>
                  <span class="node-time" v-else>Đang chờ bàn giao...</span>
                </div>
              </div>

              <!-- Stage 3: Completed -->
              <div class="timeline-node" :class="{ completed: orderTrackingStatus >= 3, active: orderTrackingStatus === 3 }">
                <div class="node-icon">🤝</div>
                <div class="node-details">
                  <span class="node-title">Giao thành công</span>
                  <span class="node-time" v-if="orderTrackingStatus >= 3">Người mua đã ký nhận và thanh toán thành công.</span>
                  <span class="node-time" v-else>Đang vận chuyển đến bạn...</span>
                </div>
              </div>
            </div>

            <!-- Detailed Tracking Log History -->
            <div class="tracking-logs-container">
              <h4 class="logs-title">📋 Lịch sử hành trình</h4>
              <div class="logs-list">
                <div v-for="(log, idx) in getOrderLogs(createdOrder)" :key="idx" class="log-item" :class="log.class">
                  <div class="log-left">
                    <span class="log-icon-circle">{{ log.icon }}</span>
                    <div class="log-line-connector" v-if="idx < getOrderLogs(createdOrder).length - 1"></div>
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

            <!-- Demo Interactive timeline controls -->
            <div class="simulation-controls-box">
              <span class="sim-badge">⚙️ HÀNH TRÌNH VẬN ĐƠN (QUẢN TRỊ VIÊN)</span>
              <p>Chức năng Quản trị viên: Mô phỏng cập nhật trạng thái vận đơn trực tiếp vào CSDL để kiểm thử đồng bộ hệ thống.</p>
              <button 
                @click="advanceTrackingStatus" 
                class="btn-advance-status" 
                :disabled="orderTrackingStatus === 3 || orderTrackingStatus === 4"
              >
                {{ orderTrackingStatus === 3 ? 'Đơn Hàng Đã Giao Thành Công' : (orderTrackingStatus === 4 ? 'Đơn Hàng Đã Bị Hủy' : 'CẬP NHẬT TIẾN ĐỘ GIAO HÀNG →') }}
              </button>
            </div>
          </div>

          <div class="action-success-footer">
            <router-link v-if="!authStore.isAuthenticated" :to="{ path: '/account', query: { email: form.email, orderCode: createdOrder?.orderCode || createdOrder?.maHoaDon } }" class="btn-shop-now-gofit" style="background: linear-gradient(135deg, #0284c7 0%, #0369a1 100%);">
              🔍 TRA CỨU ĐƠN HÀNG QUA GMAIL
            </router-link>
            <router-link v-else to="/account" class="btn-shop-now-gofit">XEM LỊCH SỬ ĐƠN HÀNG</router-link>
            <router-link to="/products" class="btn-back-home-gofit">TIẾP TỤC MUA SẮM</router-link>
            <router-link to="/" class="btn-back-link">QUAY LẠI TRANG CHỦ</router-link>
          </div>
        </div>
      </div>

      <!-- Right Column: Order Summary (For steps 1 & 2) -->
      <div v-if="currentStep < 3" class="order-summary-panel">
        <h3 class="summary-title">Tóm tắt giỏ hàng</h3>
        
        <div class="items-list-summary">
          <div v-for="item in cartStore.items" :key="item.variantId || item.id" class="summary-item">
            <div class="sum-item-img-wrapper">
              <img :src="getItemImage(item)" alt="Giày" class="sum-item-img" @error="handleImageError" />
            </div>
            <div class="sum-item-desc">
              <span class="sum-item-name">{{ item.tenSanPham }}</span>
              <span class="sum-item-sku">SKU: {{ item.maSku }}</span>
            </div>
            <div class="sum-item-values">
              <div class="qty-adjust-controls-checkout">
                <button type="button" class="btn-qty-adj" @click="decreaseQty(item)">-</button>
                <input 
                  type="number" 
                  :value="item.quantity" 
                  @input="(e) => handleQtyInput(item, e.target.value)"
                  @blur="(e) => handleQtyBlur(item, e.target.value)"
                  class="sum-qty-input" 
                  min="1" 
                  :max="variantStocks[item.variantId] || 999" 
                />
                <button type="button" class="btn-qty-adj" @click="increaseQty(item)">+</button>
              </div>
              <span class="sum-price">{{ formatPrice(item.giaBan * item.quantity) }}</span>
              <button type="button" class="btn-remove-checkout" @click="removeItem(item)">❌</button>
            </div>
            <div class="stock-warning-text" v-if="stockErrors?.[item.variantId]">{{ stockErrors[item.variantId] }}</div>
          </div>
        </div>
        
        <div class="summary-details-rows">
          <div class="summary-row">
            <span>Tạm tính (Giá niêm yết):</span>
            <strong>{{ formatPrice(cartOriginalTotal) }}</strong>
          </div>

          <div v-if="productCampaignDiscount > 0" class="summary-row discount-row" style="color: #10b981;">
            <span>🎁 Giảm trực tiếp sản phẩm:</span>
            <strong style="color: #10b981;">-{{ formatPrice(productCampaignDiscount) }}</strong>
          </div>

          <div class="summary-row">
            <span>Tạm tính (sau giảm SP):</span>
            <strong>{{ formatPrice(cartStore.totalPrice) }}</strong>
          </div>
          
          <div class="summary-row">
            <span>Phí vận chuyển ({{ form.shippingCarrier }}):</span>
            <strong v-if="form.shippingFee > 0" class="text-blue">+ {{ formatPrice(form.shippingFee) }}</strong>
            <strong v-else-if="form.shippingFee === 0" class="text-success">Miễn phí</strong>
            <span v-else class="text-muted">Chọn đơn vị vận chuyển</span>
          </div>

          <!-- Voucher Input Section -->
          <div class="summary-voucher-section">
            <div class="voucher-header-row">
              <label class="form-label-voucher">🎟️ Mã giảm giá</label>
              <button v-if="availableVouchers.length > 0" type="button" class="btn-show-vouchers" @click="showVoucherList = !showVoucherList">
                {{ showVoucherList ? 'Ẩn' : `Xem ${availableVouchers.length} mã khả dụng` }}
              </button>
            </div>

            <!-- Auto-apply badge -->
            <div v-if="autoAppliedCode && appliedVoucher && appliedVoucher.maVoucher === autoAppliedCode" class="auto-apply-badge">
              <span class="auto-badge-icon">✨</span>
              <span>Đã tự động áp dụng mã tốt nhất cho bạn</span>
            </div>

            <!-- Available vouchers list -->
            <div v-if="showVoucherList && availableVouchers.length > 0" class="voucher-list">
              <div 
                v-for="v in availableVouchers" 
                :key="v.id" 
                :class="['voucher-list-item', { 'vl-active': appliedVoucher && appliedVoucher.id === v.id }]"
                @click="selectVoucher(v)"
              >
                <div class="vl-left">
                  <div style="display: flex; align-items: center; gap: 6px;">
                    <span class="vl-code">{{ v.maVoucher }}</span>
                    <span v-if="v.hangThanhVienApDung && v.hangThanhVienApDung !== 'ALL'" class="voucher-tier-badge-online" :class="'tier-' + v.hangThanhVienApDung.toLowerCase()">
                      👑 {{ v.hangThanhVienApDung }}
                    </span>
                  </div>
                  <div class="vl-name">{{ v.tenVoucher }}</div>
                  <div class="vl-condition">Đơn tối thiểu: {{ formatPrice(v.donToiThieu) }} · Còn {{ v.soLuong }} lượt</div>
                </div>
                <div class="vl-right">
                  <div class="vl-discount">-{{ formatPrice(getVoucherDiscount(v)) }}</div>
                  <div v-if="appliedVoucher && appliedVoucher.id === v.id" class="vl-applied-tag">Đang dùng</div>
                  <div v-else class="vl-use-tag">Áp dụng</div>
                </div>
              </div>
            </div>

            <div class="voucher-input-group">
              <input 
                type="text" 
                v-model="voucherCodeInput" 
                placeholder="Nhập mã giảm giá..." 
                class="form-input voucher-input" 
                :disabled="!!appliedVoucher"
              />
              <button 
                type="button" 
                @click="appliedVoucher ? removeVoucher() : applyVoucherCode()" 
                :class="['btn-voucher-action', { 'btn-remove': !!appliedVoucher }]"
              >
                {{ appliedVoucher ? 'Hủy' : 'Áp dụng' }}
              </button>
            </div>
            <p v-if="voucherError" class="voucher-error-msg">{{ voucherError }}</p>
            <p v-if="voucherMessage" class="voucher-success-msg">{{ voucherMessage }}</p>
            
            <!-- Upsell Voucher Suggestion -->
            <div v-if="upsellVoucherSuggestion" class="voucher-upsell-box" style="margin-top: 10px; padding: 10px; background-color: #fffbeb; border: 1px solid #fef3c7; border-radius: 6px; display: flex; align-items: center; gap: 8px; font-size: 13px; color: #b45309; line-height: 1.4;">
              <span>💡 Mua thêm <strong>{{ formatPrice(upsellVoucherSuggestion.diff) }}</strong> để được áp dụng voucher <strong>{{ upsellVoucherSuggestion.voucher.maVoucher }}</strong> (Giảm thêm {{ upsellVoucherSuggestion.voucher.loaiVoucher === 0 ? `${upsellVoucherSuggestion.voucher.giaTriGiam}%` : formatPrice(upsellVoucherSuggestion.voucher.giaTriGiam) }})!</span>
            </div>
          </div>

            <div v-if="discountAmount > 0 && appliedVoucher" class="summary-row voucher-discount-row">
            <span>Giảm giá Voucher <span class="voucher-code-badge" style="background-color: #fee2e2; color: #ef4444; padding: 0.15rem 0.35rem; border-radius: 4px; font-weight: bold; font-size: 0.72rem; margin: 0 0.25rem; display: inline-block; line-height: 1;">{{ appliedVoucher?.maVoucher }}</span> <span style="font-size: 0.75rem; color: #b91c1c; font-weight: 500;">(-{{ appliedVoucher?.loaiVoucher === 0 ? `${appliedVoucher?.giaTriGiam}%` : formatPrice(appliedVoucher?.giaTriGiam || 0) }})</span>:</span>
            <strong style="color: #b91c1c; font-weight: bold; white-space: nowrap;">-{{ formatPrice(discountAmount) }}</strong>
          </div>

          <div v-if="memberDiscountAmount > 0" class="summary-row member-discount-row">
            <span>Ưu đãi hạng <span style="background-color: #e0f2fe; color: #0369a1; padding: 0.15rem 0.35rem; border-radius: 4px; font-weight: bold; font-size: 0.72rem; margin: 0 0.25rem; display: inline-block; line-height: 1;">{{ authStore.user?.hangThanhVien || 'DIAMOND' }}</span> <span style="font-size: 0.75rem; color: #0369a1; font-weight: 500;">(-{{ getCheckoutMemberRankPercent(authStore.user?.hangThanhVien) === 'Giảm 10%' ? '10%' : (getCheckoutMemberRankPercent(authStore.user?.hangThanhVien) === 'Giảm 5%' ? '5%' : '2%') }})</span>:</span>
            <strong style="color: #0369a1; font-weight: bold; white-space: nowrap;">-{{ formatPrice(memberDiscountAmount) }}</strong>
          </div>

          <div class="summary-total-row">
            <span>TỔNG THANH TOÁN:</span>
            <span class="total-val">{{ formatPrice(cartStore.totalPrice + form.shippingFee - discountAmount - memberDiscountAmount) }}</span>
          </div>
        </div>
      </div>

    </div>

    <!-- Address Management Modal -->
    <div class="modal-overlay" v-if="showAddressModal" @click.self="closeAddressModal">
      <div class="modal-card address-modal">
        <div class="modal-header">
          <h3>
            <span v-if="modalMode === 'list'">📍 Sổ Địa Chỉ Giao Nhận</span>
            <span v-else-if="modalMode === 'add'">➕ Thêm Địa Chỉ Mới</span>
            <span v-else-if="modalMode === 'edit'">✏️ Chỉnh Sửa Địa Chỉ</span>
          </h3>
          <button type="button" class="close-modal-btn" @click="showAddressModal = false; modalMode = 'list'">&times;</button>
        </div>
        
        <div class="modal-body">
          <!-- MODE 1: LIST OF SAVED ADDRESSES -->
          <div v-if="modalMode === 'list'">
            <div class="modal-subheader">
              <span class="modal-subtitle">Danh sách địa chỉ của bạn:</span>
              <button type="button" class="btn-add-new-address" @click.stop.prevent="openAddModal">
                + Thêm địa chỉ mới
              </button>
            </div>

            <div class="saved-addresses-list">
              <div 
                v-for="addr in savedAddresses" 
                :key="addr.id" 
                class="saved-address-card"
                :class="{ 'is-selected': selectedAddressId === addr.id }"
                @click="chooseAddressForOrder(addr)"
              >
                <div class="address-radio-col">
                  <input 
                    type="radio" 
                    :name="'address_radio_' + addr.id" 
                    :checked="selectedAddressId === addr.id" 
                    class="address-radio-input"
                  />
                </div>

                <div class="address-main-info">
                  <div class="address-header-row">
                    <strong class="address-receiver-name">{{ addr.name || addr.tenNguoiNhan }}</strong>
                    <span class="divider">|</span>
                    <span class="address-receiver-phone">{{ addr.phone || addr.soDienThoaiNhan }}</span>
                    
                    <span class="badge-label-tag">{{ addr.label || addr.tenGoiNho || 'Nhà riêng' }}</span>
                    <span class="badge-default-tag" v-if="addr.isDefault || addr.laMacDinh">Mặc định</span>
                  </div>

                  <div class="address-full-text">{{ addr.address || addr.diaChiDayDu }}</div>

                  <div class="address-selected-indicator" v-if="selectedAddressId === addr.id">
                    <span>✓ Đã chọn giao tới địa chỉ này</span>
                  </div>
                </div>

                <div class="address-actions-col" @click.stop.prevent>
                  <button type="button" class="btn-action-edit" @click.stop.prevent="openEditModal(addr)">
                    Sửa
                  </button>
                  <button type="button" class="btn-action-default" @click.stop.prevent="setDefaultAddress(addr.id)" v-if="!addr.isDefault && !addr.laMacDinh">
                    Đặt mặc định
                  </button>
                  <button type="button" class="btn-action-delete" @click.stop.prevent="deleteSavedAddress(addr.id)" v-if="savedAddresses.length > 1">
                    Xóa
                  </button>
                </div>
              </div>
            </div>
          </div>
          
          <!-- MODE 2 & 3: ADD / EDIT ADDRESS FORM -->
          <div v-else class="address-form-panel">
            <div class="form-group-custom">
              <label class="form-label-custom">Loại địa chỉ (Tên gợi nhớ)</label>
              <div class="tag-selector-row">
                <button 
                  type="button" 
                  v-for="tag in ['Nhà riêng', 'Công ty', 'Khác']" 
                  :key="tag"
                  @click="modalForm.label = tag"
                  class="btn-tag-chip"
                  :class="{ active: modalForm.label === tag }"
                >
                  {{ tag }}
                </button>
                <input 
                  type="text" 
                  v-model="modalForm.label" 
                  placeholder="Nhập tên gợi nhớ..." 
                  class="input-tag-custom"
                />
              </div>
            </div>

            <div class="form-grid-2col">
              <div>
                <label class="form-label-custom">Họ tên người nhận *</label>
                <input type="text" v-model="modalForm.name" placeholder="Nguyễn Văn A" class="form-input-custom" />
              </div>
              <div>
                <label class="form-label-custom">Số điện thoại *</label>
                <input type="tel" v-model="modalForm.phone" placeholder="0901234567" class="form-input-custom" />
              </div>
            </div>

            <!-- Province & Ward Selects inside Modal -->
            <div class="form-grid-2col">
              <div>
                <label class="form-label-custom">Tỉnh / Thành phố *</label>
                <select v-model="modalSelectedProvince" @change="handleModalProvinceChange" class="form-select-custom">
                  <option :value="null">-- Chọn Tỉnh/Thành phố --</option>
                  <option v-for="p in provinces" :key="p.code" :value="p">{{ p.name }}</option>
                </select>
              </div>
              <div>
                <label class="form-label-custom">Xã / Phường *</label>
                <select v-model="modalSelectedWard" :disabled="!modalSelectedProvince" class="form-select-custom">
                  <option :value="null">-- Chọn Xã/Phường --</option>
                  <option v-for="w in modalWards" :key="w.code" :value="w">{{ w.name }}</option>
                </select>
              </div>
            </div>

            <div class="form-group-custom">
              <label class="form-label-custom">Số nhà, tên đường *</label>
              <input type="text" v-model="modalStreetAddress" placeholder="Ví dụ: Số 123, đường Cầu Giấy" class="form-input-custom" />
            </div>

            <div class="form-group-custom">
              <label class="checkbox-label-custom">
                <input type="checkbox" v-model="modalForm.isDefault" class="checkbox-input-custom" />
                Đặt làm địa chỉ mặc định
              </label>
            </div>

            <div class="form-actions-row">
              <button type="button" @click="saveAddressForm" class="btn-submit-address">
                {{ modalMode === 'add' ? 'Lưu Địa Chỉ Mới' : 'Cập Nhật Địa Chỉ' }}
              </button>
              <button type="button" @click="modalMode = 'list'" class="btn-cancel-form">
                Hủy
              </button>
            </div>
          </div>
        </div>
        
        <div class="modal-footer">
          <button type="button" class="btn-modal-cancel" @click="closeAddressModal">
            {{ modalMode === 'list' ? 'Đóng' : 'Quay lại danh sách' }}
          </button>
        </div>
      </div>
    </div>
</div>
</template>

<script setup>
import { ref, computed, watch, onUnmounted, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useCartStore } from '../stores/cart';
import { useAuthStore } from '../stores/auth';
import * as productService from '../services/productService';
import * as voucherService from '../services/voucherService';
import * as orderService from '../services/orderService';
import * as customerService from '../services/customerService';
import { formatPrice, formatDateTime } from '../utils/format';

const router = useRouter();
const cartStore = useCartStore();
const authStore = useAuthStore();

const currentStep = ref(1);
const tempOrderCode = ref(`GF-2026-${Math.floor(100000 + Math.random() * 900000)}`);
const createdOrder = ref(null);
const orderShippingFee = ref(0);
const orderShippingCarrier = ref('GHTK');
const submitting = ref(false);
const submitError = ref('');

const variantStocks = ref({});
const stockErrors = ref({});

const hasStockErrors = computed(() => {
  return Object.keys(stockErrors.value).length > 0;
});

const voucherCodeInput = ref('');
const appliedVoucher = ref(null);
const voucherMessage = ref('');
const voucherError = ref('');
const discountAmount = ref(0);
let voucherSseSource = null;

// Pricing summaries captured before cart is cleared
const summaryOriginalTotal = ref(0);
const summaryProductCampaignDiscount = ref(0);
const summaryMemberDiscountAmount = ref(0);
const summaryVoucherDiscountAmount = ref(0);

const successOriginalTotal = computed(() => {
  if (summaryOriginalTotal.value > 0) return summaryOriginalTotal.value;
  if (!createdOrder.value) return 0;
  return (createdOrder.value.totalAmount || 0) + (createdOrder.value.tienGiamGia || 0);
});

const successProductCampaignDiscount = computed(() => {
  return summaryProductCampaignDiscount.value;
});

const successMemberDiscountAmount = computed(() => {
  if (summaryMemberDiscountAmount.value > 0) return summaryMemberDiscountAmount.value;
  if (createdOrder.value && createdOrder.value.tienGiamGiaThanhVien) {
    return createdOrder.value.tienGiamGiaThanhVien;
  }
  return 0;
});

const successVoucherDiscountAmount = computed(() => {
  if (summaryVoucherDiscountAmount.value > 0) return summaryVoucherDiscountAmount.value;
  if (createdOrder.value) {
    const totalDisc = createdOrder.value.tienGiamGia || 0;
    const membDisc = createdOrder.value.tienGiamGiaThanhVien || 0;
    return Math.max(0, totalDisc - membDisc);
  }
  return 0;
});

const cartOriginalTotal = computed(() => {
  return cartStore.items.reduce((sum, item) => {
    const originalPrice = item.giaNiemYet && item.giaNiemYet > item.giaBan ? item.giaNiemYet : item.giaBan;
    return sum + originalPrice * item.quantity;
  }, 0);
});

const productCampaignDiscount = computed(() => {
  return Math.max(cartOriginalTotal.value - cartStore.totalPrice, 0);
});

const memberDiscountAmount = computed(() => {
  if (!authStore.user) return 0;
  let rank = authStore.user.hangThanhVien;
  // Fallback for demo user Phuongltt
  if (!rank && (authStore.user.tenDangNhap === 'phuongltt' || authStore.user.soDienThoai === '0934567890')) {
    rank = 'DIAMOND';
  }
  if (!rank) return 0;
  
  const r = rank.toUpperCase();
  let rate = 0;
  if (r === 'SILVER') rate = 0.02;
  else if (r === 'GOLD') rate = 0.05;
  else if (r === 'DIAMOND') rate = 0.10;
  return Math.round(cartStore.totalPrice * rate);
});
function getCheckoutMemberRankPercent(rank) {
  let r = rank;
  if (!r && authStore.user && (authStore.user.tenDangNhap === 'phuongltt' || authStore.user.soDienThoai === '0934567890')) {
    r = 'DIAMOND';
  }
  if (!r) return '';
  const val = r.toUpperCase();
  if (val === 'SILVER') return 'Giảm 2%';
  if (val === 'GOLD') return 'Giảm 5%';
  if (val === 'DIAMOND') return 'Giảm 10%';
  return '';
}
const availableVouchers = ref([]);
const showVoucherList = ref(false);
const autoAppliedCode = ref('');
const loadingVouchers = ref(false);

const form = ref({
  name: '',
  phone: '',
  email: '',
  address: '',
  note: '',
  shippingCarrier: 'GHTK',
  shippingFee: 30000,
  paymentMethod: 'COD'
});

const provinces = ref([]);
const wards = ref([]);

const VIETNAM_63_PROVINCES = [
  { code: 1, name: 'Thành phố Hà Nội' },
  { code: 79, name: 'Thành phố Hồ Chí Minh' },
  { code: 31, name: 'Thành phố Hải Phòng' },
  { code: 48, name: 'Thành phố Đà Nẵng' },
  { code: 92, name: 'Thành phố Cần Thơ' },
  { code: 2, name: 'Tỉnh Hà Giang' },
  { code: 4, name: 'Tỉnh Cao Bằng' },
  { code: 6, name: 'Tỉnh Bắc Kạn' },
  { code: 8, name: 'Tỉnh Tuyên Quang' },
  { code: 10, name: 'Tỉnh Lào Cai' },
  { code: 11, name: 'Tỉnh Điện Biên' },
  { code: 12, name: 'Tỉnh Lai Châu' },
  { code: 14, name: 'Tỉnh Sơn La' },
  { code: 15, name: 'Tỉnh Yên Bái' },
  { code: 17, name: 'Tỉnh Hoà Bình' },
  { code: 19, name: 'Tỉnh Thái Nguyên' },
  { code: 20, name: 'Tỉnh Lạng Sơn' },
  { code: 22, name: 'Tỉnh Quảng Ninh' },
  { code: 24, name: 'Tỉnh Bắc Giang' },
  { code: 25, name: 'Tỉnh Phú Thọ' },
  { code: 26, name: 'Tỉnh Vĩnh Phúc' },
  { code: 27, name: 'Tỉnh Bắc Ninh' },
  { code: 30, name: 'Tỉnh Hải Dương' },
  { code: 33, name: 'Tỉnh Hưng Yên' },
  { code: 34, name: 'Tỉnh Thái Bình' },
  { code: 35, name: 'Tỉnh Hà Nam' },
  { code: 36, name: 'Tỉnh Nam Định' },
  { code: 37, name: 'Tỉnh Ninh Bình' },
  { code: 38, name: 'Tỉnh Thanh Hóa' },
  { code: 40, name: 'Tỉnh Nghệ An' },
  { code: 42, name: 'Tỉnh Hà Tĩnh' },
  { code: 44, name: 'Tỉnh Quảng Bình' },
  { code: 45, name: 'Tỉnh Quảng Trị' },
  { code: 46, name: 'Tỉnh Thừa Thiên Huế' },
  { code: 49, name: 'Tỉnh Quảng Nam' },
  { code: 51, name: 'Tỉnh Quảng Ngãi' },
  { code: 52, name: 'Tỉnh Bình Định' },
  { code: 54, name: 'Tỉnh Phú Yên' },
  { code: 56, name: 'Tỉnh Khánh Hòa' },
  { code: 58, name: 'Tỉnh Ninh Thuận' },
  { code: 60, name: 'Tỉnh Bình Thuận' },
  { code: 62, name: 'Tỉnh Kon Tum' },
  { code: 64, name: 'Tỉnh Gia Lai' },
  { code: 66, name: 'Tỉnh Đắk Lắk' },
  { code: 67, name: 'Tỉnh Đắk Nông' },
  { code: 68, name: 'Tỉnh Lâm Đồng' },
  { code: 70, name: 'Tỉnh Bình Phước' },
  { code: 72, name: 'Tỉnh Tây Ninh' },
  { code: 74, name: 'Tỉnh Bình Dương' },
  { code: 75, name: 'Tỉnh Đồng Nai' },
  { code: 77, name: 'Tỉnh Bà Rịa - Vũng Tàu' },
  { code: 80, name: 'Tỉnh Long An' },
  { code: 82, name: 'Tỉnh Tiền Giang' },
  { code: 83, name: 'Tỉnh Bến Tre' },
  { code: 84, name: 'Tỉnh Trà Vinh' },
  { code: 86, name: 'Tỉnh Vĩnh Long' },
  { code: 87, name: 'Tỉnh Đồng Tháp' },
  { code: 89, name: 'Tỉnh An Giang' },
  { code: 91, name: 'Tỉnh Kiên Giang' },
  { code: 93, name: 'Tỉnh Hậu Giang' },
  { code: 94, name: 'Tỉnh Sóc Trăng' },
  { code: 95, name: 'Tỉnh Bạc Liêu' },
  { code: 96, name: 'Tỉnh Cà Mau' }
];

const selectedProvince = ref(null);
const selectedWard = ref(null);
const streetAddress = ref('');

async function fetchProvinces() {
  try {
    const res = await fetch('https://esgoo.net/api-tinhthanh/1/0.htm');
    const json = await res.json();
    if (json && json.data && Array.isArray(json.data) && json.data.length > 0) {
      provinces.value = json.data.map(p => ({
        code: parseInt(p.id, 10) || p.id,
        name: p.full_name || p.name
      }));
      return;
    }
  } catch (err) {
    console.warn('Fallback sang danh mục 63 tỉnh chuẩn:', err);
  }
  provinces.value = [...VIETNAM_63_PROVINCES];
}

async function fetchWardsForProvince(pObj) {
  if (!pObj) return [];
  const pCode = pObj.code;

  // 1. Try esgoo (supports all 63 provinces + districts)
  try {
    const dRes = await fetch(`https://esgoo.net/api-tinhthanh/2/${pCode}.htm`);
    const dJson = await dRes.json();
    if (dJson && dJson.data && Array.isArray(dJson.data)) {
      const wardPromises = dJson.data.map(d => 
        fetch(`https://esgoo.net/api-tinhthanh/3/${d.id}.htm`)
          .then(r => r.json())
          .catch(() => null)
      );
      const wardResults = await Promise.all(wardPromises);
      const allWards = [];
      wardResults.forEach(r => {
        if (r && r.data && Array.isArray(r.data)) {
          r.data.forEach(w => allWards.push({ code: w.id, name: w.full_name || w.name }));
        }
      });
      if (allWards.length > 0) return allWards;
    }
  } catch (e) {}

  // 2. Fallback to open-api v2
  try {
    const res = await fetch(`https://provinces.open-api.vn/api/v2/p/${pCode}?depth=2`);
    const data = await res.json();
    if (data && data.wards && Array.isArray(data.wards)) {
      return data.wards;
    }
  } catch (e) {}

  return [];
}

async function handleProvinceChange() {
  wards.value = [];
  selectedWard.value = null;
  updateFullAddress();
  recalculateShipping();

  if (!selectedProvince.value) return;

  try {
    wards.value = await fetchWardsForProvince(selectedProvince.value);
  } catch (err) {
    console.error('Lỗi tải danh mục Xã/Phường:', err);
  }
}

function handleWardChange() {
  updateFullAddress();
}

function updateFullAddress() {
  const parts = [];
  if (streetAddress.value.trim()) parts.push(streetAddress.value.trim());
  if (selectedWard.value) parts.push(selectedWard.value.name);
  if (selectedProvince.value) parts.push(selectedProvince.value.name);
  form.value.address = parts.join(', ');
}

function getCarrierOriginalFee(carrier) {
  if (!selectedProvince.value) {
    return carrier === 'GHN' ? 40000 : 35000;
  }

  const pName = selectedProvince.value.name || '';
  const isUrban = pName.includes('Hà Nội') || pName.includes('Hồ Chí Minh');
  const remoteProvinces = ['Lai Châu', 'Điện Biên', 'Sơn La', 'Cao Bằng', 'Hà Giang', 'Lạng Sơn', 'Cà Mau', 'Kiên Giang', 'Yên Bái', 'Tuyên Quang', 'Bắc Kạn'];
  const isRemote = remoteProvinces.some(prov => pName.includes(prov));

  if (isUrban) {
    return carrier === 'GHN' ? 28000 : 22000;
  } else if (isRemote) {
    return carrier === 'GHN' ? 50000 : 45000;
  } else {
    return carrier === 'GHN' ? 40000 : 35000;
  }
}

function recalculateShipping() {
  if (cartStore.totalPrice > 500000) {
    form.value.shippingFee = 0;
    return;
  }
  form.value.shippingFee = getCarrierOriginalFee(form.value.shippingCarrier);
}

watch(
  [() => form.value.shippingCarrier, () => cartStore.totalPrice, selectedProvince],
  () => {
    recalculateShipping();
  },
  { immediate: true }
);

watch(streetAddress, () => {
  updateFullAddress();
});

// Automatically recalculate discount when cart total or applied voucher changes
watch(
  [() => cartStore.totalPrice, () => appliedVoucher.value],
  () => {
    calculateDiscount(appliedVoucher.value);
  },
  { immediate: true }
);

const showAddressModal = ref(false);
const savedAddresses = ref([]);
const selectedAddressId = ref(null);
const selectedAddressLabel = ref('');
const selectedAddressIsDefault = ref(false);

const modalMode = ref('list'); // 'list' | 'add' | 'edit'
const editingAddressId = ref(null);

const modalForm = ref({
  label: 'Nhà riêng',
  name: '',
  phone: '',
  isDefault: false
});

const modalWards = ref([]);
const modalSelectedProvince = ref(null);
const modalSelectedWard = ref(null);
const modalStreetAddress = ref('');

async function selectSavedAddress(addr) {
  if (!addr) return;
  selectedAddressId.value = addr.id;
  selectedAddressLabel.value = addr.label || addr.tenGoiNho || 'Nhà riêng';
  selectedAddressIsDefault.value = !!(addr.isDefault || addr.laMacDinh);

  if (addr.name || addr.tenNguoiNhan) form.value.name = addr.name || addr.tenNguoiNhan;
  if (addr.phone || addr.soDienThoaiNhan) form.value.phone = addr.phone || addr.soDienThoaiNhan;
  if (authStore.user?.email && !form.value.email) form.value.email = authStore.user.email;

  // Always reset ward and province selections first
  selectedWard.value = null;
  wards.value = [];

  const fullAddrText = addr.address || addr.diaChiDayDu || '';
  if (!fullAddrText && !addr.diaChiChiTiet && !addr.tinhThanhPho) return;

  if (!provinces.value || provinces.value.length === 0) {
    await fetchProvinces();
  }

  // 1. Match Province
  let targetProvinceName = addr.tinhThanhPho || '';
  let matchedP = null;

  if (targetProvinceName && provinces.value && provinces.value.length > 0) {
    const targetLower = targetProvinceName.toLowerCase();
    matchedP = provinces.value.find(p => {
      const pName = p.name.toLowerCase();
      const pShort = pName.replace(/^(thành phố|tỉnh)\s+/, '');
      return targetLower.includes(pName) || targetLower.includes(pShort) || pName.includes(targetLower);
    });
  }

  const parts = fullAddrText.split(',').map(p => p.trim()).filter(Boolean);

  if (!matchedP && parts.length > 0 && provinces.value && provinces.value.length > 0) {
    // Scans from right to left to find Province match
    for (let i = parts.length - 1; i >= 0; i--) {
      const partLower = parts[i].toLowerCase();
      matchedP = provinces.value.find(p => {
        const pName = p.name.toLowerCase();
        const pShort = pName.replace(/^(thành phố|tỉnh)\s+/, '');
        return partLower.includes(pName) || partLower.includes(pShort) || pName.includes(partLower);
      });
      if (matchedP) break;
    }
  }

  if (matchedP) {
    selectedProvince.value = matchedP;
    try {
      wards.value = await fetchWardsForProvince(matchedP);

      const targetWardName = addr.phuongXa || '';
      let matchedW = null;

      if (targetWardName && wards.value && wards.value.length > 0) {
        const targetWLower = targetWardName.toLowerCase();
        matchedW = wards.value.find(w => {
          const wName = w.name.toLowerCase();
          const wShort = wName.replace(/^(phường|xã|thị trấn)\s+/, '');
          return targetWLower.includes(wName) || targetWLower.includes(wShort) || wName.includes(targetWLower);
        });
      }

      // Scan all address parts if not matched
      if (!matchedW && parts.length > 0 && wards.value && wards.value.length > 0) {
        for (let i = 0; i < parts.length; i++) {
          const partLower = parts[i].toLowerCase();
          if (matchedP.name.toLowerCase().includes(partLower)) continue;

          matchedW = wards.value.find(w => {
            const wName = w.name.toLowerCase();
            const wShort = wName.replace(/^(phường|xã|thị trấn)\s+/, '');
            return partLower === wName || partLower === wShort || partLower.includes(wName) || partLower.includes(wShort) || wName.includes(partLower);
          });
          if (matchedW) break;
        }
      }

      if (matchedW) {
        selectedWard.value = matchedW;
      } else if (targetWardName) {
        selectedWard.value = { code: 9999, name: targetWardName };
        if (!wards.value.some(w => w.name === targetWardName)) {
          wards.value.unshift(selectedWard.value);
        }
      } else if (wards.value && wards.value.length > 0) {
        selectedWard.value = wards.value[0];
      }
    } catch (err) {
      console.error('Lỗi tải xã phường khi chọn địa chỉ:', err);
      if (addr.phuongXa) {
        selectedWard.value = { code: 9999, name: addr.phuongXa };
        wards.value = [selectedWard.value];
      }
    }
  }

  // Format street address line
  if (addr.diaChiChiTiet) {
    streetAddress.value = addr.diaChiChiTiet;
  } else if (parts.length >= 3) {
    streetAddress.value = parts.slice(0, Math.max(1, parts.length - 2)).join(', ');
  } else if (parts.length === 2 && matchedP) {
    streetAddress.value = parts[0];
  } else {
    streetAddress.value = parts[0] || '';
  }

  if (fullAddrText) {
    form.value.address = fullAddrText;
  } else {
    updateFullAddress();
  }
  recalculateShipping();
}

async function openAddModal() {
  editingAddressId.value = null;
  modalForm.value = {
    label: 'Nhà riêng',
    name: authStore.user?.hoTen || '',
    phone: authStore.user?.soDienThoai || '',
    isDefault: savedAddresses.value.length === 0
  };
  modalSelectedProvince.value = null;
  modalSelectedWard.value = null;
  modalWards.value = [];
  modalStreetAddress.value = '';

  if (!provinces.value || provinces.value.length === 0) {
    await fetchProvinces();
  }

  modalMode.value = 'add';
}

async function openEditModal(addr) {
  if (!addr) return;
  editingAddressId.value = addr.id;
  modalForm.value = {
    label: addr.label || addr.tenGoiNho || 'Nhà riêng',
    name: addr.name || addr.tenNguoiNhan || '',
    phone: addr.phone || addr.soDienThoaiNhan || '',
    isDefault: !!(addr.isDefault || addr.laMacDinh)
  };
  
  modalSelectedProvince.value = null;
  modalSelectedWard.value = null;
  modalWards.value = [];
  modalStreetAddress.value = '';

  if (!provinces.value || provinces.value.length === 0) {
    await fetchProvinces();
  }

  const pName = addr.tinhThanhPho;
  const wName = addr.phuongXa;
  const streetStr = addr.diaChiChiTiet;

  let matchedP = null;
  if (pName && provinces.value && provinces.value.length > 0) {
    const targetP = pName.toLowerCase();
    matchedP = provinces.value.find(p => {
      const nameLower = p.name.toLowerCase();
      const shortLower = nameLower.replace(/^(thành phố|tỉnh)\s+/, '');
      return targetP.includes(nameLower) || targetP.includes(shortLower) || nameLower.includes(targetP);
    });
  }

  const fullAddrText = addr.address || addr.diaChiDayDu || '';
  const parts = fullAddrText.split(',').map(p => p.trim()).filter(Boolean);

  if (!matchedP && parts.length > 0 && provinces.value && provinces.value.length > 0) {
    const lastPart = parts[parts.length - 1].toLowerCase();
    matchedP = provinces.value.find(p => {
      const nameLower = p.name.toLowerCase();
      const shortLower = nameLower.replace(/^(thành phố|tỉnh)\s+/, '');
      return lastPart.includes(nameLower) || lastPart.includes(shortLower) || nameLower.includes(lastPart);
    });
  }

  if (matchedP) {
    modalSelectedProvince.value = matchedP;
    try {
      modalWards.value = await fetchWardsForProvince(matchedP);

      let matchedW = null;
      if (wName && modalWards.value.length > 0) {
        const targetW = wName.toLowerCase();
        matchedW = modalWards.value.find(w => {
          const wLower = w.name.toLowerCase();
          const wShort = wLower.replace(/^(phường|xã|thị trấn)\s+/, '');
          return targetW.includes(wLower) || targetW.includes(wShort) || wLower.includes(targetW);
        });
      }

      if (matchedW) {
        modalSelectedWard.value = matchedW;
      } else if (wName) {
        modalSelectedWard.value = { code: 9999, name: wName };
        modalWards.value.unshift(modalSelectedWard.value);
      }
    } catch (err) {
      console.error('Lỗi nạp xã phường modal:', err);
    }
  }

  if (streetStr) {
    modalStreetAddress.value = streetStr;
  } else if (parts.length >= 3) {
    modalStreetAddress.value = parts.slice(0, parts.length - 2).join(', ');
  } else if (parts.length === 2 && matchedP) {
    modalStreetAddress.value = parts[0];
  } else if (parts.length === 1 && !matchedP) {
    modalStreetAddress.value = parts[0];
  }

  modalMode.value = 'edit';
}

async function handleModalProvinceChange() {
  modalWards.value = [];
  modalSelectedWard.value = null;
  if (!modalSelectedProvince.value) return;
  try {
    modalWards.value = await fetchWardsForProvince(modalSelectedProvince.value);
  } catch (err) {
    console.error('Lỗi tải xã phường modal:', err);
  }
}

function handleModalWardChange() {}

async function loadCustomerAddresses() {
  if (!authStore.user) return;
  try {
    let customerId = authStore.user.id;
    let list = [];

    if (customerId) {
      try {
        const res = await customerService.getCustomerAddresses(customerId);
        list = res.data || res.value || res || [];
      } catch (e) {
        console.warn('Lấy địa chỉ theo ID thất bại, sẽ thử tìm khách hàng theo username/email/phone:', e);
      }
    }

    // If list is empty or customerId is invalid, try finding the customer by username / email / phone
    if (!Array.isArray(list) || list.length === 0) {
      const searchKey = authStore.user.tenDangNhap || authStore.user.email || authStore.user.soDienThoai;
      if (searchKey) {
        try {
          const custRes = await customerService.getCustomers({ keyword: searchKey, page: 0, size: 5 });
          const custList = custRes.data?.content || custRes.data || [];
          const matchedCust = custList.find(c => 
            (c.tenDangNhap && c.tenDangNhap.toLowerCase() === searchKey.toLowerCase()) ||
            (c.email && c.email.toLowerCase() === searchKey.toLowerCase()) ||
            (c.soDienThoai && c.soDienThoai === searchKey)
          );

          if (matchedCust) {
            authStore.user.id = matchedCust.id;
            authStore.user.hoTen = matchedCust.hoTen;
            authStore.user.soDienThoai = matchedCust.soDienThoai;
            authStore.user.email = matchedCust.email;
            authStore.user.hangThanhVien = matchedCust.hangThanhVien;
            localStorage.setItem('user', JSON.stringify(authStore.user));

            if (form.value) {
              form.value.name = matchedCust.hoTen || form.value.name;
              form.value.phone = matchedCust.soDienThoai || form.value.phone;
              form.value.email = matchedCust.email || form.value.email;
            }

            if (Array.isArray(matchedCust.danhSachDiaChi) && matchedCust.danhSachDiaChi.length > 0) {
              list = matchedCust.danhSachDiaChi;
            } else {
              const res2 = await customerService.getCustomerAddresses(matchedCust.id);
              list = res2.data || res2.value || res2 || [];
            }

            // Fallback: If still no address entries in list but customer has diaChiMacDinh
            if ((!list || list.length === 0) && matchedCust.diaChiMacDinh && matchedCust.diaChiMacDinh !== 'Chưa cập nhật địa chỉ') {
              list = [{
                id: Date.now(),
                idNguoiDung: matchedCust.id,
                tenNguoiNhan: matchedCust.hoTen,
                soDienThoaiNhan: matchedCust.soDienThoai,
                name: matchedCust.hoTen,
                phone: matchedCust.soDienThoai,
                address: matchedCust.diaChiMacDinh,
                diaChiDayDu: matchedCust.diaChiMacDinh,
                label: 'Nhà riêng (Mặc định)',
                tenGoiNho: 'Nhà riêng (Mặc định)',
                isDefault: true,
                laMacDinh: true
              }];
            }
          }
        } catch (err2) {
          console.error('Lỗi khi tra cứu khách hàng đồng bộ:', err2);
        }
      }
    }

    if (Array.isArray(list) && list.length > 0) {
      savedAddresses.value = list;
    } else {
      savedAddresses.value = [];
    }
  } catch (err) {
    console.error('Lỗi khi tải danh sách địa chỉ từ máy chủ:', err);
  }
}

async function saveAddressForm() {
  const name = modalForm.value.name.trim();
  const phone = modalForm.value.phone.trim();
  const street = modalStreetAddress.value.trim();

  if (!name || !phone) {
    alert('Vui lòng nhập họ tên và số điện thoại người nhận!');
    return;
  }

  const phoneRegex = /^(03|05|07|08|09)\d{8}$/;
  if (!phoneRegex.test(phone)) {
    alert('Số điện thoại không hợp lệ (gồm 10 chữ số, bắt đầu bằng 03, 05, 07, 08, 09).');
    return;
  }

  if (!modalSelectedProvince.value) {
    alert('Vui lòng chọn Tỉnh / Thành phố!');
    return;
  }

  if (!modalSelectedWard.value) {
    alert('Vui lòng chọn Xã / Phường!');
    return;
  }

  if (!street) {
    alert('Vui lòng nhập Số nhà, tên đường!');
    return;
  }

  const fullAddr = `${street}, ${modalSelectedWard.value.name}, ${modalSelectedProvince.value.name}`;
  const isDefault = !!modalForm.value.isDefault || savedAddresses.value.length === 0;

  const payload = {
    tenNguoiNhan: name,
    soDienThoaiNhan: phone,
    tinhThanhPho: modalSelectedProvince.value.name,
    phuongXa: modalSelectedWard.value.name,
    diaChiChiTiet: street,
    diaChiDayDu: fullAddr,
    tenGoiNho: modalForm.value.label || 'Nhà riêng',
    laMacDinh: isDefault
  };

  try {
    if (authStore.user && authStore.user.id) {
      if (modalMode.value === 'add') {
        const res = await customerService.createCustomerAddress(authStore.user.id, payload);
        const created = res.data || res.value || res;
        await loadCustomerAddresses();
        const found = savedAddresses.value.find(a => a.id === created?.id) || savedAddresses.value[0];
        if (found) {
          await selectSavedAddress(found);
        }
      } else if (modalMode.value === 'edit') {
        await customerService.updateCustomerAddress(authStore.user.id, editingAddressId.value, payload);
        await loadCustomerAddresses();
        const found = savedAddresses.value.find(a => a.id === editingAddressId.value) || savedAddresses.value[0];
        if (found) {
          await selectSavedAddress(found);
        }
      }
    } else {
      // Guest fallback
      if (modalMode.value === 'add') {
        const newAddr = {
          id: Date.now(),
          label: modalForm.value.label || 'Nhà riêng',
          name,
          phone,
          address: fullAddr,
          tinhThanhPho: modalSelectedProvince.value.name,
          phuongXa: modalSelectedWard.value.name,
          diaChiChiTiet: street,
          isDefault
        };
        savedAddresses.value.push(newAddr);
        await selectSavedAddress(newAddr);
      } else if (modalMode.value === 'edit') {
        const idx = savedAddresses.value.findIndex(a => a.id === editingAddressId.value);
        if (idx !== -1) {
          savedAddresses.value[idx] = {
            ...savedAddresses.value[idx],
            label: modalForm.value.label || 'Nhà riêng',
            name,
            phone,
            address: fullAddr,
            tinhThanhPho: modalSelectedProvince.value.name,
            phuongXa: modalSelectedWard.value.name,
            diaChiChiTiet: street,
            isDefault
          };
          await selectSavedAddress(savedAddresses.value[idx]);
        }
      }
    }
  } catch (err) {
    console.error('Lỗi khi lưu địa chỉ lên máy chủ:', err);
    alert('Không thể lưu địa chỉ lên hệ thống. Vui lòng thử lại!');
    return;
  }

  modalMode.value = 'list';
}

async function setDefaultAddress(id) {
  try {
    if (authStore.user && authStore.user.id) {
      await customerService.setDefaultCustomerAddress(authStore.user.id, id);
      await loadCustomerAddresses();
    } else {
      savedAddresses.value.forEach(a => {
        a.isDefault = (a.id === id);
        a.laMacDinh = (a.id === id);
      });
    }
    const active = savedAddresses.value.find(a => a.id === id);
    if (active) {
      selectSavedAddress(active);
    }
  } catch (err) {
    console.error('Lỗi khi đặt địa chỉ mặc định:', err);
    alert('Không thể cập nhật địa chỉ mặc định.');
  }
}

async function chooseAddressForOrder(addr) {
  await selectSavedAddress(addr);
  showAddressModal.value = false;
  modalMode.value = 'list';
}

function closeAddressModal() {
  if (modalMode.value !== 'list') {
    modalMode.value = 'list';
  } else {
    showAddressModal.value = false;
  }
}

async function deleteSavedAddress(id) {
  if (confirm('Bạn có chắc chắn muốn xóa địa chỉ này khỏi sổ địa chỉ không?')) {
    const wasSelected = selectedAddressId.value === id;
    try {
      if (authStore.user && authStore.user.id) {
        await customerService.deleteCustomerAddress(authStore.user.id, id);
        await loadCustomerAddresses();
      } else {
        savedAddresses.value = savedAddresses.value.filter(a => a.id !== id);
      }
      
      if (wasSelected && savedAddresses.value.length > 0) {
        selectSavedAddress(savedAddresses.value[0]);
      }
    } catch (err) {
      console.error('Lỗi khi xóa địa chỉ:', err);
      alert('Không thể xóa địa chỉ. Vui lòng thử lại!');
    }
  }
}

async function validateStock() {
  const uniqueProductIds = [...new Set(cartStore.items.map(item => item.id))];
  const stocks = {};
  const prices = {};
  const originalPrices = {};
  const errors = {};
  let priceChanged = false;
  
  try {
    await Promise.all(uniqueProductIds.map(async (productId) => {
      const response = await productService.getProduct(productId);
      const productData = response.value ? response.value : (response.data ? response.data : null);
      if (productData && productData.bienTheList) {
        productData.bienTheList.forEach(variant => {
          stocks[variant.id] = variant.soLuongTon;
          prices[variant.id] = variant.giaBan;
          originalPrices[variant.id] = variant.giaNiemYet;
        });
      }
    }));
    
    cartStore.items.forEach(item => {
      // Validate Stock
      const stock = stocks[item.variantId];
      if (stock !== undefined) {
        variantStocks.value[item.variantId] = stock;
        if (item.quantity > stock) {
          errors[item.variantId] = `Vượt quá tồn kho! Trong kho chỉ còn ${stock} đôi.`;
        }
      }
      
      // Validate Price / Promotion
      const dbPrice = prices[item.variantId];
      if (dbPrice !== undefined && dbPrice !== item.giaBan) {
        const oldPrice = item.giaBan;
        item.giaBan = dbPrice; // Update frontend store in-memory price
        priceChanged = true;
        
        // Notify the user
        alert(`🔔 Thông báo: Giá bán của sản phẩm "${item.tenSanPham}" đã thay đổi từ ${formatPrice(oldPrice)} thành ${formatPrice(dbPrice)} do chương trình khuyến mãi của cửa hàng vừa thay đổi hoặc kết thúc.`);
      }
      
      const dbOriginalPrice = originalPrices[item.variantId];
      if (dbOriginalPrice !== undefined && dbOriginalPrice !== item.giaNiemYet) {
        item.giaNiemYet = dbOriginalPrice;
        priceChanged = true;
      }
    });
    
    if (priceChanged) {
      // Save updated cart to localStorage
      localStorage.setItem('cart_items', JSON.stringify(cartStore.items));
      // Re-calculate voucher discount if applied
      if (appliedVoucher.value) {
        calculateDiscount(appliedVoucher.value);
      }
    }
    
    stockErrors.value = errors;
  } catch (error) {
    console.error('Lỗi khi kiểm tra tồn kho & giá bán:', error);
  }
}

async function handleCartChanged() {
  if (appliedVoucher.value) {
    try {
      const response = await voucherService.getAvailableVouchers({
        orderAmount: 100000000
      });
      const list = response.data || response;
      allVouchersList.value = Array.isArray(list) ? list : [];
      
      const available = allVouchersList.value.filter(v => cartStore.totalPrice >= v.donToiThieu);
      
      const stillAvailable = available.find(v => v.maVoucher === appliedVoucher.value.maVoucher);
      if (!stillAvailable) {
        alert(`Mã giảm giá ${appliedVoucher.value.maVoucher} đã bị hủy do đơn hàng không còn đủ điều kiện tối thiểu.`);
        removeVoucher();
      } else {
        appliedVoucher.value = stillAvailable;
        calculateDiscount(stillAvailable);
      }
      availableVouchers.value = available;
    } catch (e) {
      console.error('Lỗi kiểm tra tính hiệu lực của voucher:', e);
      calculateDiscount(appliedVoucher.value);
    }
  } else {
    await fetchAndAutoApplyBestVoucher();
  }
}

function increaseQty(item) {
  const currentStock = variantStocks.value[item.variantId] || 999;
  if (item.quantity >= currentStock) {
    alert(`Không thể tăng! Số lượng tồn kho tối đa là ${currentStock}.`);
    return;
  }
  cartStore.updateQuantity(item.variantId || item.id, item.quantity + 1);
  validateStock();
  handleCartChanged();
}

function decreaseQty(item) {
  if (item.quantity <= 1) {
    if (confirm('Bạn có muốn xóa sản phẩm này khỏi giỏ hàng?')) {
      cartStore.removeFromCart(item.variantId || item.id);
      validateStock();
      handleCartChanged();
    }
  } else {
    cartStore.updateQuantity(item.variantId || item.id, item.quantity - 1);
    validateStock();
    handleCartChanged();
  }
}

function handleQtyInput(item, rawVal) {
  let val = parseInt(rawVal, 10);
  if (isNaN(val)) return;
  const currentStock = variantStocks.value[item.variantId] || 999;
  if (val > currentStock) {
    val = currentStock;
    alert(`Không thể tăng quá tồn kho! Số lượng tồn kho tối đa là ${currentStock}.`);
  }
  if (val < 1) val = 1;
  cartStore.updateQuantity(item.variantId || item.id, val);
  validateStock();
  handleCartChanged();
}

function handleQtyBlur(item, rawVal) {
  let val = parseInt(rawVal, 10);
  if (isNaN(val) || val < 1) {
    val = 1;
  }
  const currentStock = variantStocks.value[item.variantId] || 999;
  if (val > currentStock) {
    val = currentStock;
  }
  cartStore.updateQuantity(item.variantId || item.id, val);
  validateStock();
  handleCartChanged();
}

function removeItem(item) {
  if (confirm('Bạn có muốn xóa sản phẩm này khỏi giỏ hàng?')) {
    cartStore.removeFromCart(item.variantId || item.id);
    validateStock();
    handleCartChanged();
  }
}

const vnpaySelectedBank = ref('NCB');
const vnpayCard = ref({
  number: '',
  expiry: '',
  holder: ''
});

// Timer states for VNPAY
const countdownSeconds = ref(300);
let timerInterval = null;

// Tracking simulation status
const orderTrackingStatus = ref(0);
let trackingInterval = null;
let realTimeCheckInterval = null;

onMounted(async () => {
  await fetchProvinces();
  if (authStore.user) {
    let customerId = authStore.user.id;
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
            authStore.user.id = matched.id;
            authStore.user.hoTen = matched.hoTen;
            authStore.user.soDienThoai = matched.soDienThoai;
            authStore.user.email = matched.email;
            authStore.user.hangThanhVien = matched.hangThanhVien;
            authStore.user.diemTichLuy = matched.diemTichLuy;
            authStore.user.trangThaiHoatDong = matched.trangThaiHoatDong;
            localStorage.setItem('user', JSON.stringify(authStore.user));
          }
        }
      } catch (errSearch) {
        console.warn('Lỗi tra cứu thông tin khách hàng:', errSearch);
      }
    }

    // Fetch latest customer detail from DB to check status and sync membership rank
    if (customerId) {
      try {
        const response = await customerService.getCustomer(customerId);
        const customerData = response.value ? response.value : (response.data ? response.data : null);
        if (customerData) {
          if (customerData.trangThaiHoatDong === false || customerData.trangThaiHoatDong === 0) {
            authStore.logout();
            alert('⚠️ Tài khoản của bạn hiện đang bị KHÓA hoặc NGỪNG HOẠT ĐỘNG bởi quản trị viên. Không thể tiến hành mua hàng!');
            router.push('/login');
            return;
          }
          if (customerData.hangThanhVien) {
            authStore.user.hangThanhVien = customerData.hangThanhVien;
            authStore.user.diemTichLuy = customerData.diemTichLuy;
            localStorage.setItem('user', JSON.stringify(authStore.user));
          }
        }
      } catch (err) {
        console.error('Không thể kiểm tra trạng thái khách hàng:', err);
      }
    }

    form.value.name = authStore.user.hoTen || '';
    form.value.phone = authStore.user.soDienThoai || '';
    form.value.email = authStore.user.email || '';
    
    // Load real addresses from backend database
    await loadCustomerAddresses();

    const activeAddr = savedAddresses.value.find(a => a.isDefault || a.laMacDinh) || savedAddresses.value[0];
    if (activeAddr) {
      await selectSavedAddress(activeAddr);
    }
  }
  
  // Auto-apply best voucher on load
  await fetchAndAutoApplyBestVoucher();
  
  // Validate stock of cart items
  await validateStock();

  // Setup real-time periodic validation (every 5 seconds)
  realTimeCheckInterval = setInterval(async () => {
    if (currentStep.value < 3 && !submitting.value) {
      await validateStock();
    }
  }, 5000);

  // Connect to backend SSE stream for voucher updates
  try {
    const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';
    voucherSseSource = new EventSource(`${apiBaseUrl}/vouchers/stream`);
    
    voucherSseSource.addEventListener('voucher-update', async (event) => {
      console.log('[Checkout] Voucher changed SSE received. Updating...');
      
      // 1. Fetch updated available vouchers from database
      const custRank = authStore.user?.hangThanhVien || 'BRONZE';
      const response = await voucherService.getAvailableVouchers({
        orderAmount: cartStore.totalPrice,
        customerRank: custRank
      });
      const list = response.data || response;
      availableVouchers.value = Array.isArray(list) ? list : [];

      // 3. Scan and check if the applied voucher is still valid
      if (appliedVoucher.value) {
        const currentVoucher = appliedVoucher.value;
        const found = availableVouchers.value.find(v => v.id === currentVoucher.id || v.maVoucher.toUpperCase() === currentVoucher.maVoucher.toUpperCase());
        
        if (!found) {
          // Voucher was deleted, deactivated, or is no longer eligible (e.g. quantity is 0 or expired)
          removeVoucher();
          alert(`🎟️ Voucher "${currentVoucher.maVoucher}" không còn khả dụng hoặc đã bị thay đổi trạng thái và đã được tự động gỡ bỏ khỏi đơn hàng.`);
        } else {
          // Update voucher properties (in case price discount or donToiThieu changed) and recalculate discount
          appliedVoucher.value = found;
          voucherCodeInput.value = found.maVoucher;
          calculateDiscount(found);
        }
      } else {
        // Auto apply the best eligible voucher if none was manually applied
        await fetchAndAutoApplyBestVoucher();
      }
    });

    voucherSseSource.onerror = (err) => {
      console.error('[Checkout] Voucher SSE connection error:', err);
    };
  } catch (e) {
    console.error('[Checkout] Failed to initialize Voucher SSE connection:', e);
  }
});

const allVouchersList = ref([]);

function isRankEligible(requiredRank, customerRank) {
  if (!requiredRank || requiredRank === 'ALL') return true;
  const weights = { BRONZE: 0, SILVER: 1, GOLD: 2, DIAMOND: 3 };
  const reqWeight = weights[(requiredRank || '').toUpperCase()] || 0;
  const custWeight = weights[(customerRank || 'BRONZE').toUpperCase()] || 0;
  return custWeight >= reqWeight;
}

const upsellVoucherSuggestion = computed(() => {
  if (cartStore.items.length === 0) return null;
  const currentTotal = cartStore.totalPrice;
  const custRank = authStore.user?.hangThanhVien || 'BRONZE';
  
  const locked = allVouchersList.value.filter(v => v.donToiThieu > currentTotal && isRankEligible(v.hangThanhVienApDung, custRank));
  if (locked.length === 0) return null;
  
  const closeLocked = locked.map(v => {
    const diff = v.donToiThieu - currentTotal;
    let potentialDiscount = 0;
    if (v.loaiVoucher === 1) {
      potentialDiscount = v.giaTriGiam;
    } else if (v.loaiVoucher === 0) {
      potentialDiscount = v.donToiThieu * (v.giaTriGiam / 100);
      if (v.giaTriGiamToiDa && potentialDiscount > v.giaTriGiamToiDa) {
        potentialDiscount = v.giaTriGiamToiDa;
      }
    }
    return { voucher: v, diff, potentialDiscount };
  })
  .filter(item => item.diff <= 300000)
  .sort((a, b) => a.diff - b.diff);
  
  if (closeLocked.length === 0) return null;
  return closeLocked[0];
});

async function fetchAndAutoApplyBestVoucher() {
  if (cartStore.items.length === 0) return;
  loadingVouchers.value = true;
  try {
    const custRank = authStore.user?.hangThanhVien || 'BRONZE';
    const allResp = await voucherService.getAvailableVouchers({
      orderAmount: 100000000,
      customerRank: custRank
    });
    const allList = allResp.data || allResp;
    allVouchersList.value = Array.isArray(allList) ? allList : [];
    
    availableVouchers.value = allVouchersList.value.filter(v => 
      cartStore.totalPrice >= v.donToiThieu && isRankEligible(v.hangThanhVienApDung, custRank)
    );
    
    if (availableVouchers.value.length > 0 && !appliedVoucher.value) {
      // Find the voucher that gives the best discount
      let bestVoucher = null;
      let bestDiscount = 0;
      const orderAmt = cartStore.totalPrice;
      
      for (const v of availableVouchers.value) {
        let disc = 0;
        if (v.loaiVoucher === 1) {
          disc = v.giaTriGiam;
        } else if (v.loaiVoucher === 0) {
          disc = orderAmt * (v.giaTriGiam / 100);
          if (v.giaTriGiamToiDa && disc > v.giaTriGiamToiDa) {
            disc = v.giaTriGiamToiDa;
          }
        }
        if (disc > orderAmt) disc = orderAmt;
        if (disc > bestDiscount) {
          bestDiscount = disc;
          bestVoucher = v;
        }
      }
      
      if (bestVoucher) {
        appliedVoucher.value = bestVoucher;
        voucherCodeInput.value = bestVoucher.maVoucher;
        autoAppliedCode.value = bestVoucher.maVoucher;
        calculateDiscount(bestVoucher);
        voucherMessage.value = `✨ Tự động áp dụng mã tốt nhất: ${bestVoucher.tenVoucher}`;
      }
    }
  } catch (e) {
    console.error('Lỗi tải danh sách voucher:', e);
  } finally {
    loadingVouchers.value = false;
  }
}

function selectVoucher(voucher) {
  appliedVoucher.value = voucher;
  voucherCodeInput.value = voucher.maVoucher;
  calculateDiscount(voucher);
  voucherError.value = '';
  voucherMessage.value = `Áp dụng thành công mã: ${voucher.tenVoucher}`;
  showVoucherList.value = false;
}

function getVoucherDiscount(voucher) {
  const orderAmt = cartStore.totalPrice;
  let disc = 0;
  if (voucher.loaiVoucher === 1) {
    disc = voucher.giaTriGiam;
  } else if (voucher.loaiVoucher === 0) {
    disc = orderAmt * (voucher.giaTriGiam / 100);
    if (voucher.giaTriGiamToiDa && disc > voucher.giaTriGiamToiDa) {
      disc = voucher.giaTriGiamToiDa;
    }
  }
  if (disc > orderAmt) disc = orderAmt;
  return disc;
}

function updateShippingFee(fee) {
  form.value.shippingFee = fee;
}

async function goToPaymentStep() {
  if (cartStore.items.length === 0) {
    alert('Giỏ hàng của bạn đang trống. Vui lòng thêm sản phẩm trước khi thanh toán.');
    router.push('/products');
    return;
  }

  // Pre-validate customer status
  if (authStore.user && authStore.user.id) {
    try {
      const response = await customerService.getCustomer(authStore.user.id);
      const customerData = response.value ? response.value : (response.data ? response.data : null);
      if (customerData && (customerData.trangThaiHoatDong === false || customerData.trangThaiHoatDong === 0)) {
        authStore.logout();
        alert('⚠️ Tài khoản của bạn hiện đang bị KHÓA hoặc NGỪNG HOẠT ĐỘNG bởi quản trị viên. Bạn không thể tiếp tục đặt hàng!');
        router.push('/login');
        return;
      }
    } catch (err) {
      console.warn('Lỗi kiểm tra trạng thái khách hàng:', err);
    }
  }
  
  const name = form.value.name.trim();
  const phone = form.value.phone.trim();
  const email = form.value.email.trim();
  const address = form.value.address.trim();

  if (!name || name.length < 2) {
    alert('Họ tên người nhận không hợp lệ (tối thiểu 2 ký tự).');
    return;
  }

  if (!email) {
    alert('Vui lòng nhập Email để nhận thông tin hành trình đơn hàng.');
    return;
  }
  const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
  if (!emailRegex.test(email)) {
    alert('Email không đúng định dạng. Vui lòng kiểm tra lại.');
    return;
  }

  const phoneRegex = /^(03|05|07|08|09)\d{8}$/;
  if (!phoneRegex.test(phone)) {
    alert('Số điện thoại không đúng định dạng Việt Nam (phải gồm 10 chữ số, bắt đầu bằng 03, 05, 07, 08, hoặc 09).');
    return;
  }

  if (!address || address.length < 10) {
    alert('Địa chỉ nhận hàng quá ngắn. Vui lòng nhập chi tiết địa chỉ giao hàng (số nhà, tên đường, phường/xã, quận/huyện) để đảm bảo hàng được giao chính xác.');
    return;
  }

  currentStep.value = 2;
}

function autoFillVnpayTestCard() {
  vnpayCard.value.number = '9704198526131432198';
  vnpayCard.value.holder = 'NGUYEN VAN A';
  vnpayCard.value.expiry = '07/15';
  vnpaySelectedBank.value = 'NCB';
}

async function applyVoucherCode() {
  if (!voucherCodeInput.value.trim()) {
    voucherError.value = 'Vui lòng nhập mã giảm giá!';
    voucherMessage.value = '';
    return;
  }
  try {
    voucherError.value = '';
    voucherMessage.value = 'Đang kiểm tra mã...';
    
    const custRank = authStore.user?.hangThanhVien || 'BRONZE';
    const response = await voucherService.applyVoucher({
      code: voucherCodeInput.value.trim().toUpperCase(),
      orderAmount: cartStore.totalPrice,
      customerRank: custRank
    });
    
    const voucher = response.value ? response.value : (response.data ? response.data : response);
    appliedVoucher.value = voucher;
    voucherError.value = '';
    voucherMessage.value = `Áp dụng thành công mã: ${voucher.tenVoucher}`;
    
    calculateDiscount(voucher);
  } catch (error) {
    console.error('Lỗi áp dụng voucher:', error);
    appliedVoucher.value = null;
    discountAmount.value = 0;
    const errorMsg = error.response?.data?.message || error.message || 'Mã giảm giá không hợp lệ hoặc đã hết hạn.';
    voucherError.value = errorMsg;
    voucherMessage.value = '';
  }
}

function calculateDiscount(voucher) {
  if (!voucher) {
    discountAmount.value = 0;
    return;
  }
  let discount = 0;
  const orderAmount = cartStore.totalPrice;
  
  if (voucher.loaiVoucher === 1) { // Tiền mặt
    discount = voucher.giaTriGiam;
  } else if (voucher.loaiVoucher === 0) { // Phần trăm
    const percent = voucher.giaTriGiam / 100;
    discount = orderAmount * percent;
    if (voucher.giaTriGiamToiDa && discount > voucher.giaTriGiamToiDa) {
      discount = voucher.giaTriGiamToiDa;
    }
  }
  
  if (discount > orderAmount) {
    discount = orderAmount;
  }
  discountAmount.value = discount;
}

function removeVoucher() {
  appliedVoucher.value = null;
  voucherCodeInput.value = '';
  discountAmount.value = 0;
  voucherMessage.value = '';
  voucherError.value = '';
}

function startTimer() {
  stopTimer();
  countdownSeconds.value = 300;
  timerInterval = setInterval(() => {
    if (countdownSeconds.value > 0) {
      countdownSeconds.value--;
    } else {
      stopTimer();
    }
  }, 1000);
}

function stopTimer() {
  if (timerInterval) {
    clearInterval(timerInterval);
    timerInterval = null;
  }
}

function resetTimer() {
  startTimer();
}

const formattedTime = computed(() => {
  const mins = Math.floor(countdownSeconds.value / 60);
  const secs = countdownSeconds.value % 60;
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
});

watch([currentStep, () => form.value.paymentMethod], ([step, method]) => {
  if (step === 2 && method === 'VNPAY') {
    startTimer();
  } else {
    stopTimer();
  }
});

function getPaymentMethodName(method) {
  switch (method) {
    case 'COD': return 'Thanh toán tiền mặt khi giao hàng (COD)';
    case 'VNPAY': return 'Ví điện tử / Cổng thanh toán VNPAY';
    default: return method;
  }
}

async function submitOrder() {
  if (cartStore.items.length === 0) {
    submitError.value = 'Giỏ hàng trống!';
    return;
  }

  // Pre-validate customer status before submit
  if (authStore.user && authStore.user.id) {
    try {
      const response = await customerService.getCustomer(authStore.user.id);
      const customerData = response.value ? response.value : (response.data ? response.data : null);
      if (customerData && (customerData.trangThaiHoatDong === false || customerData.trangThaiHoatDong === 0)) {
        authStore.logout();
        alert('❌ Đặt hàng thất bại: Tài khoản của bạn hiện đang bị KHÓA hoặc NGỪNG HOẠT ĐỘNG bởi quản trị viên. Bạn đã được đăng xuất.');
        router.push('/login');
        return;
      }
    } catch (err) {
      console.warn('Lỗi kiểm tra trạng thái khách hàng:', err);
    }
  }

  // Validate stock levels before submit
  await validateStock();
  if (Object.keys(stockErrors.value).length > 0) {
    submitError.value = 'Một số sản phẩm vượt quá số lượng tồn kho!';
    alert('❌ Đặt hàng thất bại: Vui lòng điều chỉnh lại số lượng sản phẩm vượt quá số lượng tồn kho trước khi đặt hàng.');
    return;
  }

  const finalTotal = cartStore.totalPrice + form.value.shippingFee - discountAmount.value - memberDiscountAmount.value;
  if (!confirm(`Bạn có chắc chắn muốn xác nhận đặt hàng và thanh toán tổng số tiền ${formatPrice(finalTotal)}?`)) {
    return;
  }

  submitting.value = true;
  submitError.value = '';

  try {
    // Capture pricing details before cart is cleared
    summaryOriginalTotal.value = cartOriginalTotal.value;
    summaryProductCampaignDiscount.value = productCampaignDiscount.value;
    summaryMemberDiscountAmount.value = memberDiscountAmount.value;
    summaryVoucherDiscountAmount.value = discountAmount.value;
    const isVnpay = form.value.paymentMethod === 'VNPAY';
    let vnpayInfo = '';
    if (isVnpay) {
      vnpayInfo = ` | VNPAY Bank: ${vnpaySelectedBank.value}`;
      if (vnpayCard.value.number) {
        vnpayInfo += ` (Card: ...${vnpayCard.value.number.slice(-4)})`;
      } else {
        vnpayInfo += ' (QR Code Scan)';
      }
    }

    const payload = {
      customerName: form.value.name,
      customerPhone: form.value.phone,
      email: form.value.email,
      deliveryAddress: `${form.value.address} (Vận chuyển: ${form.value.shippingCarrier} - Phí: ${form.value.shippingFee}đ)`,
      paymentMethod: form.value.paymentMethod === 'VNPAY' ? `VNPAY (${vnpaySelectedBank.value})` : 'COD',
      note: form.value.note || 'Không có ghi chú',
      status: form.value.paymentMethod === 'VNPAY' ? 1 : 0, // Chờ giao (VNPAY) hoặc Chờ xác nhận (COD)
      customerUserId: authStore.user?.id || null,
      voucherCode: appliedVoucher.value ? appliedVoucher.value.maVoucher : null,
      orderDetails: cartStore.items.map(item => ({
        productVariantId: item.variantId || item.id,
        quantity: item.quantity
      }))
    };

    const response = await orderService.createOrder(payload);
    const data = response.value ? response.value : (response.data ? response.data : null);
    
    orderShippingFee.value = form.value.shippingFee;
    orderShippingCarrier.value = form.value.shippingCarrier;
    createdOrder.value = data;
    cartStore.clearCart();
    
    // Switch to step 3 and start tracking progress timeline
    currentStep.value = 3;
    startOrderPolling();
  } catch (error) {
    console.error('Lỗi đặt hàng:', error);
    const errorMsg = error.response?.data?.message || error.message || 'Có lỗi xảy ra khi tạo đơn hàng. Vui lòng kiểm tra lại số lượng tồn kho.';
    submitError.value = errorMsg;
    alert(`❌ Đặt hàng thất bại: ${errorMsg}`);
  } finally {
    submitting.value = false;
  }
}

function getCreatedOrderSubtotal() {
  if (!createdOrder.value) return 0;
  if (createdOrder.value.orderDetails && createdOrder.value.orderDetails.length > 0) {
    return createdOrder.value.orderDetails.reduce((sum, item) => sum + (item.subTotal || (item.unitPrice * item.quantity)), 0);
  }
  return (createdOrder.value.totalAmount || 0) + (createdOrder.value.tienGiamGia || 0);
}

let pollingInterval = null;

function startOrderPolling() {
  orderTrackingStatus.value = createdOrder.value ? (createdOrder.value.status !== undefined ? createdOrder.value.status : createdOrder.value.trangThai) : 0;
  if (pollingInterval) clearInterval(pollingInterval);
  
  pollingInterval = setInterval(async () => {
    if (!createdOrder.value || !createdOrder.value.id) return;
    try {
      const response = await orderService.getOrder(createdOrder.value.id);
      const data = response.value ? response.value : (response.data ? response.data : null);
      if (data) {
        createdOrder.value = data;
        orderTrackingStatus.value = data.status !== undefined ? data.status : data.trangThai;
        if (orderTrackingStatus.value === 3 || orderTrackingStatus.value === 4) {
          clearInterval(pollingInterval);
        }
      }
    } catch (error) {
      console.error('Lỗi khi đồng bộ trạng thái đơn hàng (polling):', error);
    }
  }, 4000);
}

async function advanceTrackingStatus() {
  if (!createdOrder.value || !createdOrder.value.id) return;
  const currentStatus = createdOrder.value.status !== undefined ? createdOrder.value.status : createdOrder.value.trangThai;
  if (currentStatus < 3) {
    const nextStatus = currentStatus + 1;
    try {
      const response = await orderService.updateOrderStatus(createdOrder.value.id, { status: nextStatus });
      const data = response.value ? response.value : (response.data ? response.data : null);
      if (data) {
        createdOrder.value = data;
        orderTrackingStatus.value = data.status !== undefined ? data.status : data.trangThai;
      }
    } catch (error) {
      console.error('Lỗi khi cập nhật tiến độ giao hàng:', error);
      alert('Không thể cập nhật trạng thái đơn hàng.');
    }
  }
}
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

onUnmounted(() => {
  stopTimer();
  if (pollingInterval) clearInterval(pollingInterval);
  if (realTimeCheckInterval) clearInterval(realTimeCheckInterval);
  if (voucherSseSource) {
    voucherSseSource.close();
  }
});

function resolveImageUrl(url) {
  if (!url) return '/gofit_default_shoe.png';
  if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('data:')) {
    return url;
  }
  const cleanPath = url.startsWith('/') ? url : '/' + url;
  return 'http://localhost:8080' + cleanPath;
}

function getItemImage(item) {
  if (item && item.anhChinh) {
    return resolveImageUrl(item.anhChinh);
  }
  const name = item ? item.tenSanPham : '';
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
</script>

<style scoped>
.checkout-page-container {
  padding: 1.5rem 0;
}



/* Stepper Indicator */
.checkout-stepper-gofit {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 3rem;
  max-width: 600px;
  margin-left: auto;
  margin-right: auto;
}

.step-node {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  z-index: 2;
}

.step-num {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background-color: var(--bg-tertiary);
  color: var(--text-secondary);
  border: 1px solid var(--glass-border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 1rem;
  transition: all 0.3s ease;
}

.step-label {
  font-size: 0.8rem;
  font-weight: 700;
  color: var(--text-secondary);
  margin-top: 0.5rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  position: absolute;
  top: 40px;
  white-space: nowrap;
}

.step-line {
  flex-grow: 1;
  height: 3px;
  background-color: var(--bg-tertiary);
  margin: -20px 10px 0 10px;
  position: relative;
  z-index: 1;
  transition: all 0.3s ease;
}

/* Stepper States */
.step-node.active .step-num {
  background-color: #ffffff;
  color: var(--accent-color);
  border-color: var(--accent-color);
  box-shadow: 0 0 0 4px rgba(0, 130, 195, 0.15);
}

.step-node.active .step-label {
  color: var(--accent-color);
}

.step-node.completed .step-num {
  background-color: var(--accent-color);
  color: #ffffff;
  border-color: var(--accent-color);
}

.step-line.completed {
  background-color: var(--accent-color);
}

/* Layout Grid */
.checkout-grid {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 2.5rem;
  align-items: flex-start;
  margin-top: 2rem;
}

.checkout-main-content {
  flex-grow: 1;
}

.checkout-main-content.col-full-width {
  grid-column: span 2;
}

.checkout-form-panel {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  padding: 2.25rem;
  border-radius: var(--border-radius-md);
  box-shadow: var(--glass-shadow);
}

.section-title {
  font-size: 1.1rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 1.5rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  border-bottom: 1px solid var(--glass-border);
  padding-bottom: 0.6rem;
}

.options-margin {
  margin-top: 2.5rem;
}

/* Form inputs */
.form-row-two {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.25rem;
}

.form-group {
  margin-bottom: 1.25rem;
}

.form-label {
  display: block;
  font-size: 0.85rem;
  font-weight: 700;
  color: #002d62;
  margin-bottom: 0.5rem;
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

.form-input:focus {
  border-color: var(--accent-color);
  background-color: #ffffff;
}

.form-textarea {
  width: 100%;
  height: 80px;
  padding: 0.75rem;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-sm);
  background-color: var(--bg-secondary);
  color: var(--text-primary);
  font-size: 0.9rem;
  outline: none;
  resize: vertical;
  font-family: inherit;
  transition: border-color 0.2s ease;
}

.form-textarea:focus {
  border-color: var(--accent-color);
  background-color: #ffffff;
}

/* Shipping carrier cards */
.carriers-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.carrier-card {
  display: flex;
  align-items: center;
  border: 1px solid var(--glass-border);
  padding: 1.25rem;
  border-radius: var(--border-radius-sm);
  cursor: pointer;
  transition: all 0.2s ease;
  background-color: #ffffff;
}

.carrier-card:hover {
  border-color: var(--accent-color);
}

.carrier-card.active {
  border-color: var(--accent-color);
  background-color: rgba(0, 130, 195, 0.03);
}

.radio-input {
  accent-color: var(--accent-color);
  width: 18px;
  height: 18px;
  margin-right: 1.25rem;
  cursor: pointer;
}

.carrier-info {
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.carrier-name {
  font-size: 0.9rem;
  font-weight: 800;
  color: #002d62;
}

.carrier-time {
  font-size: 0.78rem;
  color: var(--text-secondary);
}

.carrier-price {
  font-weight: 800;
  color: #002d62;
  font-size: 0.95rem;
}

/* Payment Methods Selector */
.payment-methods-selector {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 2rem;
}

.pay-method-option {
  display: flex;
  align-items: center;
  border: 1px solid var(--glass-border);
  padding: 1.25rem;
  border-radius: var(--border-radius-sm);
  cursor: pointer;
  background-color: #ffffff;
  transition: all 0.2s ease;
}

.pay-method-option:hover {
  border-color: var(--accent-color);
}

.pay-method-option.active {
  border-color: var(--accent-color);
  background-color: rgba(0, 130, 195, 0.03);
}

.pay-icon {
  font-size: 1.75rem;
  margin-right: 1.25rem;
}

.pay-details {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.pay-title {
  font-size: 0.9rem;
  font-weight: 800;
  color: #002d62;
}

.pay-desc {
  font-size: 0.78rem;
  color: var(--text-secondary);
}

/* Payment Secure Details Boxes */
.payment-sandbox-details {
  border: 1px solid var(--glass-border);
  background-color: var(--bg-secondary);
  border-radius: var(--border-radius-md);
  padding: 1.5rem;
  margin-bottom: 2rem;
  position: relative;
}

.sandbox-cod-box p {
  font-size: 0.85rem;
  color: var(--text-secondary);
  line-height: 1.5;
  margin: 0;
}

.cod-note {
  margin-top: 0.5rem !important;
}

/* VNPAY Sandbox Simulator Styling */
.sandbox-vnpay-box {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  color: #002d62;
}

.vnpay-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid var(--glass-border);
  padding-bottom: 0.75rem;
  flex-wrap: wrap;
  gap: 0.75rem;
}

.vnpay-logo-bar {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.vnpay-logo-red {
  color: #e02020;
  font-size: 1.5rem;
  font-weight: 900;
  font-style: italic;
}

.vnpay-logo-blue {
  color: #005baa;
  font-size: 1.5rem;
  font-weight: 900;
  font-style: italic;
}

.vnpay-badge {
  background-color: #10b981; /* Secured Emerald Green */
  color: #ffffff;
  font-size: 0.65rem;
  font-weight: 800;
  padding: 0.15rem 0.45rem;
  border-radius: 3px;
  letter-spacing: 0.5px;
}

.vnpay-order-total-bar {
  font-size: 0.9rem;
  color: var(--text-secondary);
}

.vnpay-amount {
  color: #005baa;
  font-size: 1.1rem;
  font-weight: 800;
}

.qr-timer {
  font-size: 0.8rem;
  color: var(--text-secondary);
  font-weight: 700;
}

.timer-red {
  color: #ef4444;
  font-family: monospace;
  font-size: 0.95rem;
}

.vnpay-body-grid {
  display: grid;
  grid-template-columns: 1.1fr 1.9fr;
  gap: 2rem;
}

.vnpay-qr-column {
  border-right: 1px solid var(--glass-border);
  padding-right: 1.5rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.vnpay-column-title {
  font-size: 0.85rem;
  font-weight: 800;
  margin-bottom: 1rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: #002d62;
  align-self: flex-start;
}

.qr-code-graphic {
  width: 140px;
  height: 140px;
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  box-shadow: 0 4px 10px rgba(0,0,0,0.05);
  margin-bottom: 1rem;
}

.qr-logo-overlay {
  background-color: #005baa;
  color: #ffffff;
  font-size: 0.6rem;
  font-weight: 800;
  padding: 0.2rem 0.4rem;
  border-radius: 3px;
  position: absolute;
  z-index: 3;
}

.qr-dots-matrix {
  width: 80%;
  height: 80%;
  background-image: radial-gradient(#111 20%, transparent 20%),
                    radial-gradient(#111 20%, transparent 20%);
  background-size: 8px 8px;
  background-position: 0 0, 4px 4px;
  opacity: 0.85;
}

.qr-details-text {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  width: 100%;
}

.vnpay-instruction {
  font-size: 0.78rem;
  color: var(--text-secondary);
  line-height: 1.4;
  margin-bottom: 0.5rem;
}

.transfer-info-field {
  display: flex;
  justify-content: space-between;
  font-size: 0.82rem;
  border-bottom: 1px solid rgba(0,0,0,0.03);
  padding-bottom: 0.25rem;
}

.transfer-info-field strong {
  font-size: 0.88rem;
  color: #002d62;
}

/* ATM Card column */
.vnpay-card-column {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.vnpay-bank-logos-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 0.5rem;
}

.bank-logo-card {
  border: 1px solid var(--glass-border);
  border-radius: 4px;
  padding: 0.4rem;
  font-size: 0.65rem;
  font-weight: 800;
  text-align: center;
  cursor: pointer;
  background-color: #ffffff;
  transition: all 0.2s ease;
  user-select: none;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.bank-logo-card:hover {
  border-color: #005baa;
  color: #005baa;
}

.bank-logo-card.active {
  border-color: #005baa;
  background-color: rgba(0, 91, 170, 0.05);
  color: #005baa;
  box-shadow: 0 0 0 2px rgba(0, 91, 170, 0.15);
}

.vnpay-atm-form {
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  padding: 1rem;
  border-radius: 6px;
}

.form-label-card {
  display: block;
  font-size: 0.75rem;
  font-weight: 700;
  color: var(--text-secondary);
  margin-bottom: 0.35rem;
}

.btn-vnpay-autofill {
  background-color: #f3f4f6;
  border: 1px dashed #005baa;
  color: #005baa;
  font-size: 0.75rem;
  font-weight: 800;
  padding: 0.4rem;
  border-radius: 4px;
  cursor: pointer;
  width: 100%;
  text-align: center;
  transition: all 0.2s ease;
}

.btn-vnpay-autofill:hover {
  background-color: rgba(0, 91, 170, 0.05);
}

/* Expired screen */
.qr-expired-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(255, 255, 255, 0.95);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  z-index: 5;
  text-align: center;
  border-radius: var(--border-radius-sm);
}

.qr-expired-overlay p {
  color: #ef4444;
  font-weight: 800;
  margin-bottom: 1rem;
}

.btn-refresh-qr {
  background-color: #005baa;
  color: #ffffff;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  font-weight: 700;
  cursor: pointer;
}

.btn-refresh-qr:hover {
  background-color: #004682;
}

@media (max-width: 768px) {
  .vnpay-body-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }
  .vnpay-qr-column {
    border-right: none;
    border-bottom: 1px solid var(--glass-border);
    padding-right: 0;
    padding-bottom: 1.5rem;
  }
}

/* Error alert */
.payment-error-alert {
  background-color: rgba(239, 68, 68, 0.08);
  border: 1px solid rgba(239, 68, 68, 0.2);
  color: #ef4444;
  font-size: 0.85rem;
  font-weight: 700;
  padding: 0.75rem 1rem;
  border-radius: 4px;
  margin-bottom: 1.5rem;
}

/* Footer of panels */
.button-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 2rem;
  border-top: 1px solid var(--glass-border);
  padding-top: 1.5rem;
}

.btn-back-link {
  color: var(--text-secondary);
  font-weight: 700;
  font-size: 0.88rem;
  background: none;
  border: none;
  cursor: pointer;
}

.btn-back-link:hover:not(:disabled) {
  color: var(--accent-color);
}

.btn-next-step {
  background-color: var(--accent-color);
  color: #ffffff;
  border: none;
  padding: 0.85rem 1.75rem;
  border-radius: var(--border-radius-sm);
  font-weight: 800;
  cursor: pointer;
}

.btn-next-step:hover {
  background-color: var(--accent-hover);
}

.btn-checkout-action-gofit {
  background: linear-gradient(135deg, #0082c3 0%, #005691 100%);
  color: #ffffff;
  border: none;
  padding: 0.95rem 2rem;
  border-radius: 10px;
  font-size: 0.95rem;
  font-weight: 800;
  letter-spacing: 0.3px;
  cursor: pointer;
  box-shadow: 0 6px 20px rgba(0, 130, 195, 0.4);
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  min-height: 52px;
}

.btn-checkout-action-gofit:hover:not(:disabled) {
  background: linear-gradient(135deg, #0096e0 0%, #0066aa 100%);
  transform: translateY(-2px);
  box-shadow: 0 10px 25px rgba(0, 130, 195, 0.5);
}

.btn-checkout-action-gofit:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 4px 12px rgba(0, 130, 195, 0.3);
}

.btn-checkout-action-gofit:disabled {
  background: #cbd5e1;
  color: #64748b;
  cursor: not-allowed;
  box-shadow: none;
  transform: none;
}

.btn-price-highlight {
  background: rgba(255, 255, 255, 0.22);
  padding: 0.2rem 0.55rem;
  border-radius: 6px;
  font-weight: 900;
  letter-spacing: 0;
}

.btn-spinner-icon {
  width: 16px;
  height: 16px;
  border: 2.5px solid rgba(255, 255, 255, 0.4);
  border-top-color: #ffffff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  display: inline-block;
}

/* STEP 3 success page */
.tracking-success-panel {
  text-align: center;
}

.success-header {
  margin-bottom: 2rem;
}

.success-badge-icon {
  font-size: 3.5rem;
  display: block;
  margin-bottom: 1rem;
}

.success-header h2 {
  font-size: 1.75rem;
  font-weight: 900;
  color: var(--color-success);
  margin-bottom: 0.5rem;
}

.success-desc {
  color: var(--text-secondary);
  font-size: 0.95rem;
}

.order-details-card {
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-md);
  padding: 1.5rem;
  max-width: 700px;
  margin: 0 auto 2.5rem auto;
  text-align: left;
}

.order-details-card h4 {
  font-size: 0.95rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 0.85rem;
  border-bottom: 1px solid var(--glass-border);
  padding-bottom: 0.4rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.details-grid-gofit {
  display: grid;
  grid-template-columns: 1fr 1.2fr;
  gap: 1.5rem;
}

.details-col p {
  font-size: 0.82rem;
  color: var(--text-secondary);
  margin-bottom: 0.4rem;
}

.details-col p strong {
  color: #002d62;
}

.order-total-bar {
  margin-top: 1rem;
  border-top: 1px dashed var(--glass-border);
  padding-top: 0.85rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.88rem;
  font-weight: 700;
  color: #002d62;
}

.total-pay-text {
  font-size: 1.2rem;
  color: var(--accent-color);
  font-weight: 900;
}

.order-summary-success-details {
  margin-top: 1.2rem;
  border-top: 1px dashed var(--glass-border);
  padding-top: 1rem;
}

.success-summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.85rem;
  color: var(--text-secondary);
  margin-bottom: 0.45rem;
}

.success-summary-row strong {
  color: #002d62;
}

.success-summary-row.text-red {
  color: #dc3545;
  font-weight: 600;
}

.success-summary-row.total-row {
  margin-top: 0.75rem;
  border-top: 1px solid var(--glass-border);
  padding-top: 0.75rem;
  font-size: 0.95rem;
  font-weight: 800;
  color: #002d62;
}

/* TIMELINE STEPPER */
.tracking-timeline-stepper {
  max-width: 600px;
  margin: 0 auto 3rem auto;
  text-align: left;
  border-top: 1px solid var(--glass-border);
  padding-top: 2rem;
}

.stepper-title {
  font-size: 1.15rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 1.5rem;
  text-align: center;
}

.stepper-timeline {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  position: relative;
  padding-left: 2.5rem;
}

.stepper-timeline::before {
  content: "";
  position: absolute;
  top: 5px;
  left: 17px;
  width: 2px;
  height: calc(100% - 30px);
  background-color: var(--bg-tertiary);
  z-index: 1;
}

.timeline-node {
  display: flex;
  align-items: flex-start;
  position: relative;
  z-index: 2;
}

.node-icon {
  position: absolute;
  left: -32px;
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background-color: var(--bg-tertiary);
  border: 1px solid var(--glass-border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.75rem;
  transition: all 0.3s ease;
  z-index: 3;
}

.node-details {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.node-title {
  font-size: 0.9rem;
  font-weight: 800;
  color: var(--text-secondary);
}

.node-time {
  font-size: 0.78rem;
  color: var(--text-muted);
}

/* Timeline Stepper states */
.timeline-node.completed .node-icon {
  background-color: var(--color-success);
  color: #ffffff;
  border-color: var(--color-success);
  box-shadow: 0 0 0 4px rgba(16, 185, 129, 0.15);
}

.timeline-node.completed .node-title {
  color: var(--color-success);
}

.timeline-node.active .node-icon {
  background-color: var(--accent-color);
  color: #ffffff;
  border-color: var(--accent-color);
  box-shadow: 0 0 0 4px rgba(0, 130, 195, 0.15);
}

.timeline-node.active .node-title {
  color: var(--accent-color);
}

/* Administrative controller styling */
.simulation-controls-box {
  background-color: var(--bg-secondary);
  border: 1px dashed var(--text-secondary);
  border-radius: var(--border-radius-md);
  padding: 1.25rem;
  margin-top: 2rem;
  text-align: center;
}

.sim-badge {
  background-color: #4b5563; /* Cool gray for administrative control badge */
  color: #ffffff;
  font-size: 0.68rem;
  font-weight: 800;
  padding: 0.15rem 0.5rem;
  border-radius: 3px;
  letter-spacing: 0.5px;
  display: inline-block;
  margin-bottom: 0.5rem;
}

.simulation-controls-box p {
  font-size: 0.78rem;
  color: var(--text-secondary);
  margin-bottom: 0.85rem;
}

.btn-advance-status {
  background-color: #002d62;
  color: #ffffff;
  border: none;
  padding: 0.6rem 1.2rem;
  font-size: 0.8rem;
  font-weight: 800;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-advance-status:hover:not(:disabled) {
  background-color: var(--accent-color);
}

.btn-advance-status:disabled {
  background-color: var(--bg-tertiary);
  color: var(--text-muted);
  border: 1px solid var(--glass-border);
  cursor: not-allowed;
}

/* Actions success footer */
.action-success-footer {
  display: flex;
  justify-content: center;
  gap: 1.5rem;
  border-top: 1px solid var(--glass-border);
  padding-top: 2rem;
}

.btn-shop-now-gofit {
  background-color: var(--accent-color);
  color: #ffffff;
  font-weight: 800;
  padding: 0.85rem 1.75rem;
  border-radius: var(--border-radius-sm);
  font-size: 0.88rem;
}

.btn-shop-now-gofit:hover {
  background-color: var(--accent-hover);
}

.btn-back-home-gofit {
  background-color: #002d62;
  color: #ffffff;
  font-weight: 800;
  padding: 0.85rem 1.75rem;
  border-radius: var(--border-radius-sm);
  font-size: 0.88rem;
}

.btn-back-home-gofit:hover {
  background-color: #001f44;
}

/* Order Summary Panel */
.order-summary-panel {
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  padding: 1.75rem;
  border-radius: var(--border-radius-md);
  height: fit-content;
  box-shadow: var(--glass-shadow);
}

.summary-title {
  font-size: 1.15rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 1.25rem;
  border-bottom: 1px solid var(--glass-border);
  padding-bottom: 0.5rem;
  text-transform: uppercase;
}

.items-list-summary {
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
  margin-bottom: 1.25rem;
  max-height: 240px;
  overflow-y: auto;
  border-bottom: 1px solid var(--glass-border);
  padding-bottom: 1rem;
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  font-size: 0.85rem;
  margin-bottom: 0.75rem;
}

.sum-item-img-wrapper {
  width: 50px;
  height: 50px;
  border-radius: 4px;
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  flex-shrink: 0;
}

.sum-item-img {
  max-width: 90%;
  max-height: 90%;
  object-fit: contain;
}

.sum-item-desc {
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
  flex-grow: 1;
  min-width: 0;
}

.sum-item-name {
  font-weight: 700;
  color: #002d62;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sum-item-sku {
  font-size: 0.72rem;
  color: var(--text-secondary);
}

.sum-item-values {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.sum-qty {
  font-size: 0.78rem;
  color: var(--text-secondary);
  font-weight: 600;
}

.sum-price {
  font-weight: 700;
  color: #002d62;
}

.summary-details-rows {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  font-size: 0.88rem;
  color: var(--text-secondary);
}

.summary-row strong {
  color: #002d62;
}

.summary-total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid var(--glass-border);
  padding-top: 1rem;
  margin-top: 0.5rem;
  font-weight: 900;
  font-size: 1.05rem;
  color: #002d62;
}

.total-val {
  color: var(--accent-color);
  font-size: 1.35rem;
}

@media (max-width: 900px) {
  .checkout-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .form-row-two {
    grid-template-columns: 1fr;
    gap: 0;
  }
  .details-grid-gofit {
    grid-template-columns: 1fr;
    gap: 0.5rem;
  }
  .action-success-footer {
    flex-direction: column;
    gap: 0.75rem;
  }
}

/* Voucher section in Summary */
.summary-voucher-section {
  border-top: 1px dashed var(--glass-border);
  border-bottom: 1px dashed var(--glass-border);
  padding: 1rem 0;
  margin: 0.5rem 0;
}

.voucher-header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 0.5rem;
}

.form-label-voucher {
  font-size: 0.82rem;
  font-weight: 800;
  color: #002d62;
  letter-spacing: 0.3px;
}

.btn-show-vouchers {
  background: none;
  border: none;
  color: var(--accent-color);
  font-size: 0.75rem;
  font-weight: 700;
  cursor: pointer;
  text-decoration: underline;
  padding: 0;
  transition: color 0.2s;
}
.btn-show-vouchers:hover {
  color: var(--accent-hover);
}

/* Auto-apply badge */
.auto-apply-badge {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  background: linear-gradient(135deg, #ecfdf5, #d1fae5);
  border: 1px solid #6ee7b7;
  border-radius: 8px;
  padding: 0.45rem 0.75rem;
  margin-bottom: 0.6rem;
  animation: fadeSlideIn 0.4s ease;
}
.auto-badge-icon { font-size: 1rem; }
.auto-apply-badge span:last-child {
  font-size: 0.72rem;
  font-weight: 700;
  color: #047857;
}

@keyframes fadeSlideIn {
  from { opacity: 0; transform: translateY(-6px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Voucher list dropdown */
.voucher-list {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
  margin-bottom: 0.65rem;
  max-height: 220px;
  overflow-y: auto;
  animation: fadeSlideIn 0.3s ease;
}
.voucher-list-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba(255,255,255,0.7);
  border: 1.5px solid #e2e8f0;
  border-radius: 8px;
  padding: 0.55rem 0.7rem;
  cursor: pointer;
  transition: all 0.2s ease;
}
.voucher-list-item:hover {
  border-color: var(--accent-color);
  background: rgba(0, 130, 195, 0.04);
  transform: translateY(-1px);
  box-shadow: 0 3px 8px rgba(0,130,195,0.08);
}
.voucher-list-item.vl-active {
  border-color: #10b981;
  background: linear-gradient(135deg, rgba(16,185,129,0.06), rgba(16,185,129,0.02));
}
.vl-left { flex: 1; min-width: 0; }
.vl-code {
  font-size: 0.78rem;
  font-weight: 800;
  color: #002d62;
  letter-spacing: 0.5px;
}
.vl-name {
  font-size: 0.68rem;
  color: #475569;
  font-weight: 600;
  margin-top: 1px;
}
.vl-condition {
  font-size: 0.6rem;
  color: #94a3b8;
  margin-top: 2px;
}
.vl-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 2px;
  flex-shrink: 0;
  margin-left: 0.5rem;
}
.vl-discount {
  font-size: 0.88rem;
  font-weight: 900;
  color: #ef4444;
}
.vl-applied-tag {
  font-size: 0.58rem;
  font-weight: 700;
  color: #10b981;
  background: #ecfdf5;
  padding: 1px 6px;
  border-radius: 99px;
  border: 1px solid #6ee7b7;
}
.voucher-tier-badge-online {
  font-size: 0.6rem;
  font-weight: 800;
  padding: 1px 5px;
  border-radius: 4px;
  letter-spacing: 0.2px;
  text-transform: uppercase;
}
.voucher-tier-badge-online.tier-diamond {
  background: #e0f2fe;
  color: #0369a1;
  border: 1px solid #bae6fd;
}
.voucher-tier-badge-online.tier-gold {
  background: #fef3c7;
  color: #92400e;
  border: 1px solid #fde68a;
}
.voucher-tier-badge-online.tier-silver {
  background: #f1f5f9;
  color: #334155;
  border: 1px solid #cbd5e1;
}
.voucher-tier-badge-online.tier-all {
  background: #ede9fe;
  color: #5b21b6;
  border: 1px solid #ddd6fe;
}
.vl-use-tag {
  font-size: 0.58rem;
  font-weight: 700;
  color: var(--accent-color);
  background: rgba(0,130,195,0.08);
  padding: 1px 6px;
  border-radius: 99px;
  border: 1px solid rgba(0,130,195,0.2);
}

.voucher-input-group {
  display: flex;
  gap: 0.5rem;
}

.voucher-input {
  flex-grow: 1;
  padding: 0.55rem;
  font-size: 0.85rem;
}

.btn-voucher-action {
  background-color: var(--accent-color);
  color: #ffffff;
  border: none;
  padding: 0.55rem 1rem;
  font-weight: 700;
  font-size: 0.82rem;
  border-radius: var(--border-radius-sm);
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s ease;
}

.btn-voucher-action:hover {
  background-color: var(--accent-hover);
}

.btn-voucher-action.btn-remove {
  background-color: #ef4444;
}

.btn-voucher-action.btn-remove:hover {
  background-color: #dc2626;
}

.voucher-error-msg {
  color: #ef4444;
  font-size: 0.75rem;
  font-weight: 700;
  margin-top: 0.4rem;
  margin-bottom: 0;
}

.voucher-success-msg {
  color: #10b981;
  font-size: 0.75rem;
  font-weight: 700;
  margin-top: 0.4rem;
  margin-bottom: 0;
}

.voucher-discount-row {
  animation: fadeIn 0.3s ease;
}

.discount-red-text {
  color: #ef4444;
}

/* Detailed Tracking Logs */
.tracking-logs-container {
  margin-top: 2.2rem;
  background-color: rgba(255, 255, 255, 0.05);
  border-radius: 8px;
  padding: 1.25rem;
  border: 1px solid var(--glass-border);
}

.logs-title {
  font-size: 0.88rem;
  font-weight: 800;
  color: #002d62;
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

.order-cancelled-banner-checkout {
  background-color: rgba(239, 68, 68, 0.08);
  border: 1px solid rgba(239, 68, 68, 0.2);
  border-radius: 8px;
  padding: 1rem;
  display: flex;
  gap: 1rem;
  align-items: center;
  text-align: left;
  margin-bottom: 1.5rem;
}

.order-cancelled-banner-checkout .cancelled-icon {
  font-size: 1.8rem;
}

.order-cancelled-banner-checkout h4 {
  margin: 0 0 0.2rem 0;
  color: #ea4335;
  font-weight: 700;
  font-size: 0.95rem;
}

.order-cancelled-banner-checkout p {
  margin: 0;
  font-size: 0.82rem;
  color: var(--text-secondary);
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

/* Quantity adjust controls in checkout */
.summary-item {
  flex-wrap: wrap;
}

.qty-adjust-controls-checkout {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  border-radius: 6px;
  padding: 0.15rem 0.35rem;
}

.btn-qty-adj {
  background: transparent;
  border: none;
  color: var(--text-primary);
  font-weight: 800;
  cursor: pointer;
  padding: 0 0.25rem;
  font-size: 0.8rem;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 18px;
  height: 18px;
  border-radius: 4px;
}

.sum-qty,
.sum-qty-input {
  width: 34px;
  height: 20px;
  border: none;
  outline: none;
  text-align: center;
  font-size: 0.8rem;
  font-weight: 700;
  color: var(--text-primary);
  background: transparent;
  -moz-appearance: textfield;
}

.sum-qty-input::-webkit-outer-spin-button,
.sum-qty-input::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.btn-qty-adj:hover {
  background-color: var(--bg-tertiary);
}

.btn-remove-checkout {
  background: transparent;
  border: none;
  cursor: pointer;
  font-size: 0.75rem;
  padding: 0.25rem;
  opacity: 0.6;
  transition: opacity 0.2s;
}

.btn-remove-checkout:hover {
  opacity: 1;
}

.stock-warning-text {
  color: #ef4444;
  font-size: 0.72rem;
  font-weight: 700;
  margin-top: 0.25rem;
  width: 100%;
  text-align: left;
}

/* Saved addresses section in checkout */
.saved-addresses-section {
  background-color: rgba(0, 130, 195, 0.03);
  border: 1px dashed var(--accent-color);
  border-radius: 8px;
  padding: 1rem;
  margin-bottom: 1.5rem;
}

.saved-addresses-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.75rem;
}

.addresses-section-title {
  font-size: 0.82rem;
  font-weight: 800;
  color: #002d62;
  text-transform: uppercase;
}

.btn-change-address {
  background-color: #ffffff;
  border: 1px solid var(--accent-color);
  color: var(--accent-color);
  font-size: 0.75rem;
  font-weight: 800;
  padding: 0.3rem 0.65rem;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-change-address:hover {
  background-color: rgba(0, 130, 195, 0.05);
}

.active-address-card-checkout {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: 6px;
  padding: 0.75rem;
  text-align: left;
}

.addr-card-badge-row {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 0.35rem;
}

.addr-label-badge {
  background-color: #e0f2fe;
  color: #0369a1;
  font-size: 0.7rem;
  font-weight: 800;
  padding: 0.1rem 0.35rem;
  border-radius: 4px;
  text-transform: uppercase;
}

.addr-receiver-info {
  font-size: 0.85rem;
  color: var(--text-primary);
  margin-bottom: 0.25rem;
}

.addr-text {
  font-size: 0.8rem;
  color: var(--text-secondary);
  margin: 0;
  line-height: 1.4;
}

/* Address Management Modal */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background-color: rgba(15, 23, 42, 0.55);
  backdrop-filter: blur(4px);
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem;
  box-sizing: border-box;
}

.address-modal {
  max-width: 600px !important;
  width: 100%;
  border-radius: 16px !important;
  padding: 20px 24px !important;
  background: #ffffff !important;
  max-height: 85vh !important;
  display: flex;
  flex-direction: column;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 8px 10px -6px rgba(0, 0, 0, 0.1);
  margin: 0 !important;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 1px solid #e5e7eb;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.1rem;
  font-weight: 700;
  color: #111827;
  display: flex;
  align-items: center;
  gap: 6px;
}

.close-modal-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  color: #9ca3af;
  cursor: pointer;
  line-height: 1;
  padding: 0 4px;
  transition: color 0.2s;
}

.close-modal-btn:hover {
  color: #111827;
}

.modal-body {
  padding: 16px 0;
  overflow-y: auto;
  flex: 1;
}

.modal-subheader {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.modal-subtitle {
  font-size: 0.85rem;
  color: #6b7280;
}

.btn-add-new-address {
  background-color: #0284c7;
  color: white;
  border: none;
  padding: 7px 14px;
  border-radius: 8px;
  font-weight: 600;
  font-size: 0.82rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
  transition: background-color 0.2s;
}

.btn-add-new-address:hover {
  background-color: #0369a1;
}

.saved-addresses-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 380px;
  overflow-y: auto;
  padding-right: 4px;
}

.saved-address-card {
  border: 1px solid #e5e7eb;
  background-color: #ffffff;
  border-radius: 10px;
  padding: 12px 14px;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.saved-address-card:hover {
  border-color: #38bdf8;
  background-color: #f8fafc;
}

.saved-address-card.is-selected {
  border: 2px solid #0284c7;
  background-color: #f0f9ff;
}

.address-radio-col {
  margin-top: 3px;
}

.address-radio-input {
  width: 17px;
  height: 17px;
  accent-color: #0284c7;
  cursor: pointer;
}

.address-main-info {
  flex: 1;
  text-align: left;
}

.address-header-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 4px;
}

.address-receiver-name {
  font-size: 0.92rem;
  color: #111827;
}

.divider {
  color: #d1d5db;
  font-size: 0.85rem;
}

.address-receiver-phone {
  font-size: 0.85rem;
  color: #4b5563;
  font-weight: 500;
}

.badge-label-tag {
  background-color: #e0f2fe;
  color: #0369a1;
  font-size: 0.7rem;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: 4px;
  text-transform: uppercase;
}

.badge-default-tag {
  background-color: #d1fae5;
  color: #065f46;
  font-size: 0.7rem;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: 4px;
}

.address-full-text {
  font-size: 0.84rem;
  color: #4b5563;
  line-height: 1.4;
  margin-bottom: 4px;
}

.address-selected-indicator {
  font-size: 0.78rem;
  font-weight: 700;
  color: #0284c7;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 4px;
}

.address-actions-col {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 6px;
}

.btn-action-edit {
  background: none;
  border: none;
  color: #0284c7;
  font-size: 0.82rem;
  font-weight: 600;
  cursor: pointer;
  padding: 0;
}

.btn-action-edit:hover {
  text-decoration: underline;
}

.btn-action-default {
  background: none;
  border: none;
  color: #6b7280;
  font-size: 0.78rem;
  cursor: pointer;
  padding: 0;
}

.btn-action-default:hover {
  color: #111827;
  text-decoration: underline;
}

.btn-action-delete {
  background: none;
  border: none;
  color: #ef4444;
  font-size: 0.78rem;
  cursor: pointer;
  padding: 0;
}

.btn-action-delete:hover {
  text-decoration: underline;
}

/* Add/Edit Form inside Modal */
.address-form-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
  text-align: left;
}

.form-group-custom {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.form-label-custom {
  font-size: 0.82rem;
  font-weight: 600;
  color: #374151;
}

.tag-selector-row {
  display: flex;
  gap: 8px;
  align-items: center;
}

.btn-tag-chip {
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 0.8rem;
  font-weight: 600;
  border: 1px solid #d1d5db;
  background-color: #ffffff;
  color: #4b5563;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-tag-chip.active {
  border-color: #0284c7;
  background-color: #e0f2fe;
  color: #0369a1;
}

.input-tag-custom {
  flex: 1;
  height: 32px;
  padding: 0 10px;
  font-size: 0.82rem;
  border-radius: 6px;
  border: 1px solid #d1d5db;
  outline: none;
}

.input-tag-custom:focus {
  border-color: #0284c7;
}

.form-grid-2col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.form-input-custom {
  width: 100%;
  height: 38px;
  padding: 6px 10px;
  border-radius: 6px;
  border: 1px solid #d1d5db;
  font-size: 0.85rem;
  outline: none;
  box-sizing: border-box;
}

.form-input-custom:focus {
  border-color: #0284c7;
}

.form-select-custom {
  width: 100%;
  height: 38px;
  padding: 6px 10px;
  border-radius: 6px;
  border: 1px solid #d1d5db;
  background: #fff;
  font-size: 0.85rem;
  outline: none;
  box-sizing: border-box;
}

.form-select-custom:focus {
  border-color: #0284c7;
}

.checkbox-label-custom {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 0.85rem;
  color: #374151;
  cursor: pointer;
}

.checkbox-input-custom {
  width: 16px;
  height: 16px;
  cursor: pointer;
  accent-color: #0284c7;
}

.form-actions-row {
  display: flex;
  gap: 10px;
  margin-top: 4px;
}

.btn-submit-address {
  flex: 1;
  background-color: #0284c7;
  color: white;
  border: none;
  padding: 9px;
  border-radius: 6px;
  font-weight: 600;
  font-size: 0.88rem;
  cursor: pointer;
  transition: background-color 0.2s;
}

.btn-submit-address:hover {
  background-color: #0369a1;
}

.btn-cancel-form {
  background-color: #f3f4f6;
  color: #4b5563;
  border: 1px solid #d1d5db;
  padding: 9px 18px;
  border-radius: 6px;
  font-weight: 600;
  font-size: 0.88rem;
  cursor: pointer;
}

.btn-cancel-form:hover {
  background-color: #e5e7eb;
}

.modal-footer {
  padding-top: 12px;
  border-top: 1px solid #e5e7eb;
  display: flex;
  justify-content: flex-end;
}

.btn-modal-cancel {
  background-color: #f3f4f6;
  color: #374151;
  border: 1px solid #d1d5db;
  padding: 7px 18px;
  border-radius: 8px;
  font-weight: 600;
  font-size: 0.85rem;
  cursor: pointer;
  transition: background-color 0.2s;
}

.btn-modal-cancel:hover {
  background-color: #e5e7eb;
}
</style>
