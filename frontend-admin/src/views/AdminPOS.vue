<template>
  <AdminLayout>
    <div class="admin-pos-page">
      <!-- POS Main Grid -->
      <div class="pos-grid">
        
        <!-- Left Section: Grouped Products & Attribute Selection -->
        <div class="pos-left-panel">
          <div class="panel-header-pos">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 0.8rem;">
              <h2 class="panel-title-pos" style="margin: 0; display: flex; align-items: center; gap: 0.5rem;"><svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16Z" /><path d="m12 22 8-4.5V9.5L12 14l-8-4.5v8Z" /><path d="m12 14 8-4.5-8-4.5L4 9.5Z" /></svg>Chọn sản phẩm giày</h2>
              <div style="display: flex; gap: 0.5rem; align-items: center;">
                <div v-if="activeShift" style="font-size: 0.82rem; font-weight: 700; background: #ecfdf5; color: #047857; border: 1px solid #a7f3d0; padding: 0.35rem 0.75rem; border-radius: 8px; display: flex; align-items: center; gap: 0.4rem;">
                  <span style="width: 8px; height: 8px; border-radius: 50%; background-color: #10b981;"></span>
                  <span>Ca bán hàng: {{ activeShift.maCa }} | Đầu ca: {{ formatPrice(activeShift.tienDauCa) }}</span>
                </div>
                <div v-else style="font-size: 0.82rem; font-weight: 700; background: #fef2f2; color: #dc2626; border: 1px solid #fecaca; padding: 0.35rem 0.75rem; border-radius: 8px; display: flex; align-items: center; gap: 0.4rem;">
                  <span style="width: 8px; height: 8px; border-radius: 50%; background-color: #ef4444;"></span>
                  <span>Chưa mở ca bán hàng</span>
                </div>

                <router-link v-if="!activeShift" to="/admin/open-shift" class="btn-pos-shortcut" style="text-decoration: none; font-size: 0.82rem; font-weight: 700; background: #2563eb; color: #ffffff; border: 1px solid #1d4ed8; padding: 0.35rem 0.75rem; border-radius: 8px; display: flex; align-items: center; gap: 0.3rem;">
                  🚀 Mở ca bán hàng
                </router-link>
                <router-link v-else to="/admin/shift-handover" class="btn-pos-shortcut" style="text-decoration: none; font-size: 0.82rem; font-weight: 700; background: #fef3c7; color: #d97706; border: 1px solid #fde68a; padding: 0.35rem 0.75rem; border-radius: 8px; display: flex; align-items: center; gap: 0.3rem;">
                  💵 Kết ca / Bàn giao
                </router-link>
              </div>
            </div>
            <div class="pos-search-filters">
              <input 
                type="text" 
                v-model="productSearch" 
                placeholder="Tìm kiếm giày theo tên hoặc SKU..." 
                class="form-input search-pos" 
              />
              
              <!-- Barcode inputs & Camera scan trigger -->
              <div class="barcode-scan-box-pos" style="position: relative; display: flex; align-items: center; gap: 0.5rem; flex-grow: 1;">
                <input 
                  id="barcode-scanner-input"
                  type="text" 
                  v-model="barcodeInput" 
                  @keyup.enter="handleBarcodeScan"
                  placeholder="Quét mã vạch (SKU) tại đây... (F2)" 
                  class="form-input barcode-pos"
                  style="width: 100%; padding-left: 2.6rem !important;" 
                />
                <span style="position: absolute; left: 12px; top: 50%; transform: translateY(-50%); display: flex; align-items: center; color: #94a3b8; pointer-events: none;">
                  <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M3 5v14M6 5v14M10 5v14M14 5v14M17 5v14M21 5v14" />
                  </svg>
                </span>
              </div>
              
              <button 
                type="button" 
                @click="toggleCameraScanner" 
                class="btn-camera-scan-pos"
                :class="{ scanning: showCamera }"
                style="padding: 0.55rem 1rem; font-size: 0.85rem; font-weight: 600; border-radius: 8px; border: none; cursor: pointer; transition: all 0.15s ease; color: white; display: flex; align-items: center; justify-content: center; gap: 0.25rem; white-space: nowrap;"
                :style="{ backgroundColor: showCamera ? '#ef4444' : '#2563eb' }"
              >
                <svg v-if="showCamera" viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                  <rect x="4" y="4" width="16" height="16" rx="2" />
                </svg>
                <svg v-else viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z" />
                  <circle cx="12" cy="13" r="4" />
                </svg>
                <span>{{ showCamera ? 'Dừng quét' : 'Quét Camera' }}</span>
              </button>

              <select v-model="selectedBrand" class="filter-select-pos">
                <option :value="null">Tất cả thương hiệu</option>
                <option v-for="b in brandList" :key="b.id" :value="b.name">{{ b.name }}</option>
              </select>
            </div>
          </div>

          <!-- Camera scanner preview panel -->
          <div v-show="showCamera" class="camera-scanner-wrapper" style="margin: 0 1.25rem 1rem; padding: 1.25rem; border-radius: 12px; background-color: #f8fafc; border: 1px solid #cbd5e1; display: flex; flex-direction: column; align-items: center; gap: 1rem;">
            
            <!-- Camera reader preview with pulsing laser line -->
            <div style="position: relative; width: 100%; max-width: 320px; border-radius: 8px; overflow: hidden; border: 2px solid #10b981; box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);">
              <div id="camera-reader-preview" style="width: 100%;"></div>
              <!-- Green laser scanning line -->
              <div class="laser-line" style="position: absolute; top: 0; left: 0; width: 100%; height: 2px; background-color: #10b981; box-shadow: 0 0 8px #10b981; animation: scanning 2s linear infinite; pointer-events: none;"></div>
            </div>
            
            <!-- Beautiful instructions list for staff -->
            <div class="scanner-guide-card" style="width: 100%; max-width: 450px; background-color: #ffffff; border: 1px solid #e2e8f0; border-radius: 8px; padding: 0.85rem 1rem; box-shadow: 0 1px 3px rgba(0,0,0,0.05);">
              <h4 style="margin: 0 0 0.5rem; font-size: 0.82rem; color: #1e293b; font-weight: 700; display: flex; align-items: center; gap: 0.35rem;">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="color: #2563eb;">
                  <circle cx="12" cy="12" r="10" />
                  <line x1="12" x2="12" y1="16" y2="12" />
                  <line x1="12" x2="12" y1="8" y2="8" />
                </svg>
                Hướng dẫn quét camera cho nhân viên:
              </h4>
              <ul style="margin: 0; padding-left: 1.2rem; font-size: 0.75rem; color: #475569; line-height: 1.5; display: flex; flex-direction: column; gap: 0.35rem; text-align: left;">
                <li><strong>Căn đúng khung quét:</strong> Đưa <strong>mã QR (phía bên phải nhãn)</strong> hoặc <strong>mã vạch (phía bên trái nhãn)</strong> vào chính giữa ô vuông quét màu xanh.</li>
                <li><strong>Khoảng cách tối ưu:</strong> Giữ nhãn cách camera khoảng <strong>10 - 15 cm</strong>. Đưa gần quá camera sẽ bị mờ (out-focus), xa quá sẽ quá nhỏ.</li>
                <li><strong>Tránh lóa và nhăn:</strong> Đảm bảo tem nhãn không bị chói sáng bởi ánh đèn và không bị nhăn/nát.</li>
                <li><strong>Cơ chế chống quét đúp:</strong> Sau khi nghe tiếng <strong>"Bíp"</strong> thành công và giỏ hàng cập nhật, hãy lấy sản phẩm ra trước khi quét sản phẩm tiếp theo (độ trễ chống lặp là 1.5 giây).</li>
                <li><strong>Mã quá mờ:</strong> Nếu tem in bị lỗi/quá mờ không quét được, hãy sử dụng <strong>súng quét laser vật lý</strong> hoặc nhấn <strong>F2</strong> và nhập SKU bằng tay.</li>
              </ul>
            </div>
          </div>

          <div class="variants-scroll-area">
            <div v-if="loadingProducts" class="pos-loading">
              <div class="spinner"></div>
              <p>Đang tải danh mục sản phẩm...</p>
            </div>

            <div v-else class="products-grid-pos">
              <div 
                v-for="p in filteredProducts" 
                :key="p.id" 
                class="product-card-pos"
              >
                <!-- Card Header -->
                <div class="prod-card-header">
                  <div class="prod-img-placeholder" style="overflow: hidden; border: 1px solid #e2e8f0; background: #ffffff;">
                    <img 
                      v-if="p.hinhAnhList && p.hinhAnhList.length > 0" 
                      :src="resolveImageUrl(typeof p.hinhAnhList[0] === 'object' ? (p.hinhAnhList[0].duongDanAnh || p.hinhAnhList[0].url) : p.hinhAnhList[0])" 
                      alt="Product" 
                      style="width: 100%; height: 100%; object-fit: cover;"
                      @error="handleImageError"
                    />
                    <svg v-else viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" style="color: #94a3b8;">
                      <path d="M21 8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16Z" />
                      <path d="m12 22 8-4.5V9.5L12 14l-8-4.5v8Z" />
                      <path d="m12 14 8-4.5-8-4.5L4 9.5Z" />
                    </svg>
                  </div>
                  <div class="prod-brand-tag">{{ p.tenThuongHieu || 'Không thương hiệu' }}</div>
                  <div v-if="getSelectedVariant(p)?.giaNiemYet && getSelectedVariant(p).giaNiemYet > getSelectedVariant(p).giaBan" class="card-discount-tag">
                    GIẢM {{ Math.round((1 - getSelectedVariant(p).giaBan / getSelectedVariant(p).giaNiemYet) * 100) }}%
                  </div>
                </div>
                
                <!-- Card Body -->
                <div class="prod-card-body">
                  <div class="prod-title" :title="p.tenSanPham">{{ p.tenSanPham }}</div>
                  <div class="prod-category text-muted text-xs">{{ p.tenDanhMuc || 'Giày thể thao' }}</div>
                  
                  <!-- Selected Variant Info -->
                  <div class="selected-variant-info">
                    <div class="sel-sku">SKU: {{ getSelectedVariant(p)?.maSku || 'N/A' }}</div>
                    <div class="sel-price-stock">
                      <div class="price-wrapper-pos">
                        <span v-if="getSelectedVariant(p)?.giaNiemYet && getSelectedVariant(p).giaNiemYet > getSelectedVariant(p).giaBan" class="original-price-strike text-muted text-xs line-through">
                          {{ formatPrice(getSelectedVariant(p).giaNiemYet) }}
                        </span>
                        <div class="price-row-pos">
                          <span class="sel-price text-indigo font-bold">
                            {{ formatPrice(getSelectedVariant(p)?.giaBan) }}
                          </span>
                          <span v-if="getSelectedVariant(p)?.giaNiemYet && getSelectedVariant(p).giaNiemYet > getSelectedVariant(p).giaBan" class="badge-discount-mini">
                            -{{ Math.round((1 - getSelectedVariant(p).giaBan / getSelectedVariant(p).giaNiemYet) * 100) }}%
                          </span>
                        </div>
                      </div>
                      <span :class="['stock-badge', (getSelectedVariant(p)?.soLuongTon || 0) > 0 ? 'in-stock' : 'empty']">
                        {{ (getSelectedVariant(p)?.soLuongTon || 0) > 0 ? `Tồn: ${getSelectedVariant(p).soLuongTon}` : 'Hết hàng' }}
                      </span>
                    </div>
                  </div>

                  <!-- Attribute Selectors (Size & Color pills) -->
                  <div class="attribute-selectors">
                    <!-- Size Selector -->
                    <div class="attr-group-pos">
                      <div class="attr-group-lbl">Kích cỡ:</div>
                      <div class="attr-pills-row">
                        <button 
                          v-for="size in getAvailableSizes(p)" 
                          :key="size"
                          @click="selectAttribute(p.id, 'size', size)"
                          :class="['attr-pill', { active: getActiveAttribute(p.id, 'size', p) === size }]"
                        >
                          {{ size }}
                        </button>
                      </div>
                    </div>

                    <!-- Color Selector -->
                    <div class="attr-group-pos">
                      <div class="attr-group-lbl">Màu sắc:</div>
                      <div class="attr-pills-row">
                        <button 
                          v-for="color in getAvailableColors(p)" 
                          :key="color"
                          @click="selectAttribute(p.id, 'color', color)"
                          :class="['attr-pill', { active: getActiveAttribute(p.id, 'color', p) === color }]"
                        >
                          {{ color }}
                        </button>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Add button -->
                <button 
                  @click="addProductToCart(p)" 
                  :disabled="!getSelectedVariant(p) || getSelectedVariant(p).soLuongTon <= 0" 
                  class="btn-add-to-cart-pos"
                >
                  {{ (getSelectedVariant(p)?.soLuongTon || 0) > 0 ? '+ Thêm vào giỏ' : 'Hết hàng' }}
                </button>
              </div>

              <div v-if="filteredProducts.length === 0" class="empty-variants text-center text-muted">
                Không tìm thấy sản phẩm giày nào khớp với điều kiện lọc.
              </div>
            </div>
          </div>
        </div>

        <!-- Right Section: Cart & Cashier Billing -->
        <div class="pos-right-panel">
          
          <!-- Tab Bar for Pending Bills -->
          <div class="pos-tabs-container">
            <div class="tabs-scroll-wrapper">
              <div 
                v-for="t in tabs" 
                :key="t.id"
                @click="switchTab(t.id)"
                :class="['pos-tab-button', { active: activeTabId === t.id }]"
              >
                <span class="tab-icon" style="display: inline-flex; align-items: center;">
                  <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M15 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7Z" />
                    <path d="M14 2v4a2 2 0 0 0 2 2h4" />
                  </svg>
                </span>
                <span class="tab-label">{{ getTabLabel(t) }}</span>
                <span 
                  class="tab-close-btn" 
                  @click.stop="removeTab(t.id)"
                  v-if="tabs.length > 1"
                >
                  &times;
                </span>
              </div>
            </div>
            <button 
              @click="addNewTab" 
              class="btn-add-tab-pos" 
              :disabled="tabs.length >= 5"
              title="Thêm hóa đơn chờ mới (Tối đa 5)"
            >
              + Thêm
            </button>
          </div>
 
          <!-- Active Tab Cart list -->
          <div class="pos-cart-list-area">
            <div class="cart-header-row">
              <span class="font-bold text-dark text-sm" style="display: flex; align-items: center; gap: 0.35rem;">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <circle cx="8" cy="21" r="1" />
                  <circle cx="19" cy="21" r="1" />
                  <path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12" />
                </svg>
                Giỏ hàng ({{ cart.length }} món)
              </span>
              <button 
                v-if="cart.length > 0" 
                @click="clearCart" 
                class="btn-clear-cart-pos"
              >
                Xóa sạch
              </button>
            </div>
             
            <div v-if="cart.length === 0" class="empty-pos-cart text-center text-muted">
              <div style="margin-bottom: 0.5rem; display: flex; justify-content: center;">
                <svg viewBox="0 0 24 24" width="32" height="32" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                  <circle cx="8" cy="21" r="1" />
                  <circle cx="19" cy="21" r="1" />
                  <path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12" />
                </svg>
              </div>
              Giỏ hàng trống. Chọn sản phẩm bên trái để tính tiền.
            </div>

            <div v-else class="cart-items-stack">
              <div v-for="item in cart" :key="item.variantId" class="cart-item-row-pos">
                <div class="cart-item-info">
                  <div class="cart-item-name font-bold text-dark">{{ item.productName }}</div>
                  <div class="cart-item-meta text-muted text-xs">
                    SKU: {{ item.sku }} | Size: {{ item.size }} | Màu: {{ item.color }}
                  </div>
                  <div v-if="item.originalPrice && item.originalPrice > item.price" class="cart-item-promo-detail">
                    <span class="promo-icon" style="display: inline-flex; align-items: center; vertical-align: middle; margin-right: 0.15rem;">
                      <svg viewBox="0 0 24 24" width="12" height="12" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M12 2H2v10l9.29 9.29c.94.94 2.48.94 3.42 0l5.58-5.58c.94-.94.94-2.48 0-3.42L12 2Z" />
                        <path d="M7 7h.01" />
                      </svg>
                    </span> Khuyến mãi: <span class="font-bold text-success">-{{ formatPrice((item.originalPrice - item.price) * item.quantity) }}</span>
                  </div>
                </div>
 
                <div class="cart-item-price-qty">
                  <div class="qty-control-pos">
                    <button @click="decreaseQty(item)" class="btn-qty-pos">-</button>
                    <input 
                      type="text" 
                      v-model.number="item.quantity" 
                      @focus="saveOldQty(item)" 
                      @change="updateQty(item)" 
                      onkeypress="return event.charCode >= 48 && event.charCode <= 57"
                      class="input-qty-pos" 
                    />
                    <button @click="increaseQty(item)" class="btn-qty-pos">+</button>
                  </div>
                  <div class="cart-item-price text-indigo font-bold">
                    <span v-if="item.originalPrice && item.originalPrice > item.price" class="original-price-strike mr-1">
                      {{ formatPrice(item.originalPrice * item.quantity) }}
                    </span>
                    {{ formatPrice(item.price * item.quantity) }}
                  </div>
                </div>
 
                <button @click="removeFromCart(item)" class="btn-remove-item-pos">&times;</button>
              </div>
            </div>
          </div>
 
          <!-- Billing Info Panel -->
          <div class="pos-billing-area">
            <!-- Scrollable Inputs Area to prevent overflow -->
            <div class="pos-billing-inputs-scroll">
              <!-- Customer Section with Guest/Member Toggle -->
              <div class="billing-form-group">
                <label class="billing-label">Khách mua hàng</label>
                <div class="customer-type-tabs">
                  <button 
                    type="button"
                    :class="['cust-type-btn', { active: customerType === 'guest' }]" 
                    @click="customerType = 'guest'"
                    style="display: inline-flex; align-items: center; justify-content: center;"
                  >
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 0.25rem;">
                      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
                      <circle cx="12" cy="7" r="4" />
                    </svg>
                    <span>Khách lẻ</span>
                  </button>
                  <button 
                    type="button"
                    :class="['cust-type-btn', { active: customerType === 'member' }]" 
                    @click="customerType = 'member'"
                    style="display: inline-flex; align-items: center; justify-content: center;"
                  >
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 0.25rem;">
                      <rect x="2" y="5" width="20" height="14" rx="2" />
                      <line x1="2" x2="22" y1="10" y2="10" />
                    </svg>
                    <span>Thành viên</span>
                  </button>
                </div>
              </div>

              <!-- Guest Customer Info Fields (if type is guest) -->
              <div v-if="customerType === 'guest'" class="guest-info-row">
                <div class="guest-field flex-grow">
                  <input 
                    type="text" 
                    v-model="guestName" 
                    placeholder="Tên khách lẻ (Tùy chọn)..." 
                    class="billing-input w-full"
                  />
                </div>
                <div class="guest-field">
                  <input 
                    type="text" 
                    v-model="guestPhone" 
                    placeholder="SĐT khách (Tùy chọn)..." 
                    class="billing-input w-full"
                    style="width: 160px;"
                  />
                </div>
              </div>

              <!-- Member Search Section (if type is member) -->
              <div v-else class="billing-form-group relative">
                <div class="flex-row-justify-between" style="margin-bottom: 2px;">
                  <span class="text-xs text-muted">Tìm kiếm thành viên</span>
                  <button @click="showAddCustomerModal = true" class="btn-link-action-pos">+ Khách mới</button>
                </div>
                
                <div class="customer-search-input-wrapper">
                  <input 
                    type="text" 
                    v-model="customerQuery" 
                    @focus="showCustomerDropdown = true"
                    @input="handleCustomerInput"
                    placeholder="Nhập tên hoặc số điện thoại..." 
                    class="billing-input w-full"
                  />
                  <button 
                    v-if="selectedCustomerId" 
                    @click="clearSelectedCustomer" 
                    class="btn-clear-customer-pos"
                  >
                    &times;
                  </button>
                </div>

                <!-- Customer Dropdown List -->
                <div v-if="showCustomerDropdown && filteredCustomersList.length > 0" class="customer-dropdown-pos">
                  <div 
                    v-for="c in filteredCustomersList" 
                    :key="c.id" 
                    @click="selectCustomer(c)"
                    class="dropdown-item-pos"
                  >
                    <div class="cust-name-row font-bold">{{ c.hoTen }}</div>
                    <div class="cust-phone-row text-xs text-muted">SĐT: {{ c.soDienThoai || 'N/A' }} | Hạng: {{ c.hangThanhVien || 'BRONZE' }}</div>
                  </div>
                </div>
                
                <!-- Selected Customer badge info -->
                <div v-if="selectedCustomerId && activeCustomer" class="selected-customer-details-pos">
                  <span class="badge-membership">{{ activeCustomer.hangThanhVien || 'BRONZE' }}</span>
                  <span class="cust-txt-pos">{{ activeCustomer.hoTen }} - SĐT: {{ activeCustomer.soDienThoai }}</span>
                </div>
              </div>

              <!-- Delivery / Fulfillment Mode Toggle -->
              <div class="billing-form-group">
                <label class="billing-label">Hình thức nhận hàng</label>
                <div class="delivery-toggle-container">
                  <button 
                    type="button" 
                    :class="['delivery-toggle-btn', { active: !shipping.isDelivery }]" 
                    @click="shipping.isDelivery = false; syncCustomerDisplay();"
                  >
                    <span>🏬 Nhận tại quầy</span>
                  </button>
                  <button 
                    type="button" 
                    :class="['delivery-toggle-btn', { active: shipping.isDelivery }]" 
                    @click="enableDeliveryMode"
                  >
                    <span>🚚 Giao hàng tận nơi</span>
                  </button>
                </div>
              </div>

              <!-- Delivery Details Form (When Giao hàng tận nơi is active) -->
              <div v-if="shipping.isDelivery" class="delivery-details-box">
                <div class="flex-row-justify-between" style="margin-bottom: 2px;">
                  <span class="text-xs font-bold text-dark" style="display: flex; align-items: center; gap: 0.3rem;">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#2563eb" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M14 18V6a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2v11a1 1 0 0 0 1 1h2" />
                      <path d="M15 18H9" />
                      <path d="M19 18h2a1 1 0 0 0 1-1v-3.65a1 1 0 0 0-.22-.62l-3.48-4.35A1 1 0 0 0 17.52 8H14" />
                      <circle cx="17" cy="18" r="2" />
                      <circle cx="7" cy="18" r="2" />
                    </svg>
                    Thông tin giao nhận hàng
                  </span>
                  <div style="display: flex; align-items: center; gap: 0.4rem;">
                    <button 
                      type="button" 
                      v-if="selectedCustomerId && activeCustomer" 
                      @click="openPosAddressBookModal" 
                      class="btn-link-action-pos"
                      style="color: #2563eb; font-weight: 600;"
                    >
                      📖 Sổ địa chỉ ({{ activeCustomerAddresses.length }})
                    </button>
                    <button 
                      type="button" 
                      v-if="selectedCustomerId && activeCustomer" 
                      @click="fillCustomerDeliveryInfo()" 
                      class="btn-link-action-pos"
                    >
                      Điền theo KH
                    </button>
                  </div>
                </div>

                <!-- Customer Address Book Quick Chips -->
                <div v-if="selectedCustomerId && activeCustomer && activeCustomerAddresses.length > 0" class="pos-address-chips-box">
                  <span class="pos-chips-label">📍 Sổ địa chỉ đã lưu:</span>
                  <div class="pos-address-chips-scroll">
                    <button
                      type="button"
                      v-for="(addr, idx) in activeCustomerAddresses"
                      :key="idx"
                      :class="['pos-addr-chip-btn', { active: isAddressActive(addr) }]"
                      @click="applyCustomerAddress(addr)"
                      :title="addr.fullAddress"
                    >
                      <span v-if="addr.isDefault" class="chip-badge-def">Mặc định</span>
                      <span class="chip-addr-title">{{ addr.street || addr.fullAddress }}</span>
                    </button>
                  </div>
                </div>

                <div class="form-row-two" style="display: grid; grid-template-columns: 1fr 1fr; gap: 0.5rem;">
                  <div>
                    <label class="text-xs text-muted" style="margin-bottom: 2px; display: block;">Họ tên người nhận *</label>
                    <input 
                      type="text" 
                      v-model="shipping.receiverName" 
                      placeholder="Họ tên người nhận..." 
                      class="billing-input w-full"
                    />
                  </div>
                  <div>
                    <label class="text-xs text-muted" style="margin-bottom: 2px; display: block;">SĐT người nhận *</label>
                    <input 
                      type="text" 
                      v-model="shipping.receiverPhone" 
                      placeholder="Số điện thoại nhận..." 
                      class="billing-input w-full"
                    />
                  </div>
                </div>

                <div style="margin-top: -2px;">
                  <label class="text-xs text-muted" style="margin-bottom: 2px; display: block;">Email nhận thông báo (Tùy chọn)</label>
                  <input 
                    type="email" 
                    v-model="shipping.receiverEmail" 
                    placeholder="email@example.com..." 
                    class="billing-input w-full"
                  />
                </div>

                <!-- Province & Ward Selects -->
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 0.5rem;">
                  <div>
                    <label class="text-xs text-muted" style="margin-bottom: 2px; display: block;">Tỉnh / Thành phố *</label>
                    <select 
                      v-model="shipping.selectedProvince" 
                      @change="handleProvinceChange" 
                      class="billing-input w-full" 
                      style="font-size: 0.8rem; height: 38px;"
                    >
                      <option :value="null">-- Chọn Tỉnh/TP --</option>
                      <option v-for="p in provinces" :key="p.code" :value="p">{{ p.name }}</option>
                    </select>
                  </div>
                  <div>
                    <label class="text-xs text-muted" style="margin-bottom: 2px; display: block;">Xã / Phường *</label>
                    <select 
                      v-model="shipping.selectedWard" 
                      @change="handleWardChange" 
                      :disabled="!shipping.selectedProvince"
                      class="billing-input w-full" 
                      style="font-size: 0.8rem; height: 38px;"
                    >
                      <option :value="null">-- Chọn Xã/Phường --</option>
                      <option v-for="w in wards" :key="w.code" :value="w">{{ w.name }}</option>
                    </select>
                  </div>
                </div>

                <div>
                  <label class="text-xs text-muted" style="margin-bottom: 2px; display: block;">Số nhà, tên đường *</label>
                  <input 
                    type="text" 
                    v-model="shipping.streetAddress" 
                    @input="updateFullAddress" 
                    placeholder="Ví dụ: Số 123 đường Cầu Giấy..." 
                    class="billing-input w-full"
                  />
                </div>

                <div v-if="shipping.fullAddress" class="pos-full-addr-bar">
                  <div class="pos-full-addr-txt">📍 <strong>Địa chỉ đầy đủ:</strong> {{ shipping.fullAddress }}</div>
                  <button 
                    v-if="selectedCustomerId && activeCustomer" 
                    type="button" 
                    @click="saveCurrentAddressToBook" 
                    class="btn-save-addr-quick"
                    title="Lưu địa chỉ hiện tại vào sổ địa chỉ của khách hàng này"
                  >
                    💾 Lưu vào sổ KH
                  </button>
                </div>

                <!-- Shipping Carrier Selection (GHTK & GHN) -->
                <div>
                  <label class="text-xs font-bold text-dark" style="margin-bottom: 4px; display: block;">Hình thức / Đơn vị vận chuyển</label>
                  <div class="delivery-carriers-grid">
                    <!-- GHTK Card -->
                    <div 
                      :class="['carrier-radio-card-pos', { active: shipping.shippingCarrier === 'GHTK' }]" 
                      @click="shipping.shippingCarrier = 'GHTK'; recalculateShipping();"
                    >
                      <div class="carrier-header-pos">
                        <span class="carrier-name-pos">⚡ GHTK</span>
                        <input type="radio" v-model="shipping.shippingCarrier" value="GHTK" />
                      </div>
                      <span class="carrier-time-pos">Giao Tiết Kiệm (2-3 ngày)</span>
                      <div class="carrier-fee-badge-pos">
                        <template v-if="cartTotal > 500000">
                          <span style="text-decoration: line-through; color: #94a3b8; font-size: 0.72rem; margin-right: 0.2rem;">{{ formatPrice(getCarrierOriginalFee('GHTK')) }}</span>
                          <span style="color: #10b981; font-weight: 700;">0 đ (Miễn phí)</span>
                        </template>
                        <template v-else>
                          {{ formatPrice(getCarrierOriginalFee('GHTK')) }}
                        </template>
                      </div>
                    </div>

                    <!-- GHN Card -->
                    <div 
                      :class="['carrier-radio-card-pos', { active: shipping.shippingCarrier === 'GHN' }]" 
                      @click="shipping.shippingCarrier = 'GHN'; recalculateShipping();"
                    >
                      <div class="carrier-header-pos">
                        <span class="carrier-name-pos">🚀 GHN Express</span>
                        <input type="radio" v-model="shipping.shippingCarrier" value="GHN" />
                      </div>
                      <span class="carrier-time-pos">Giao Nhanh (1-2 ngày)</span>
                      <div class="carrier-fee-badge-pos">
                        <template v-if="cartTotal > 500000">
                          <span style="text-decoration: line-through; color: #94a3b8; font-size: 0.72rem; margin-right: 0.2rem;">{{ formatPrice(getCarrierOriginalFee('GHN')) }}</span>
                          <span style="color: #10b981; font-weight: 700;">0 đ (Miễn phí)</span>
                        </template>
                        <template v-else>
                          {{ formatPrice(getCarrierOriginalFee('GHN')) }}
                        </template>
                      </div>
                    </div>

                    <!-- Custom / Self Delivery Card -->
                    <div 
                      :class="['carrier-radio-card-pos', { active: shipping.shippingCarrier === 'OTHER' }]" 
                      @click="shipping.shippingCarrier = 'OTHER'; recalculateShipping();"
                    >
                      <div class="carrier-header-pos">
                        <span class="carrier-name-pos">🛵 Tự giao / Khác</span>
                        <input type="radio" v-model="shipping.shippingCarrier" value="OTHER" />
                      </div>
                      <span class="carrier-time-pos">Tùy chỉnh cước & shipper</span>
                      <div class="carrier-fee-badge-pos">
                        <span style="color: #2563eb; font-weight: 700;">{{ formatPrice(shipping.shippingFee || 0) }}</span>
                      </div>
                    </div>
                  </div>

                  <!-- Custom Carrier Input Box when OTHER is selected -->
                  <div v-if="shipping.shippingCarrier === 'OTHER'" class="pos-custom-shipping-box" style="background: #f8fafc; border: 1.5px dashed #3b82f6; border-radius: 8px; padding: 0.65rem 0.75rem; margin-top: 0.5rem;">
                    <div style="font-size: 0.78rem; font-weight: 700; color: #1e40af; margin-bottom: 0.4rem; display: flex; align-items: center; justify-content: space-between;">
                      <span>🛵 Đơn vị vận chuyển ngoài & Tùy chỉnh cước</span>
                      <span style="font-size: 0.72rem; font-weight: normal; color: #64748b;">(Không phụ thuộc API)</span>
                    </div>
                    <div style="display: grid; grid-template-columns: 1.3fr 1fr; gap: 0.5rem;">
                      <div>
                        <label class="text-xs text-muted" style="margin-bottom: 2px; display: block;">Hình thức / Shipper *</label>
                        <input 
                          type="text" 
                          v-model="shipping.customCarrierName" 
                          placeholder="VD: Grab, Ahamove, Tự đi giao..." 
                          class="billing-input w-full"
                          style="height: 34px; font-size: 0.8rem;"
                        />
                      </div>
                      <div>
                        <label class="text-xs text-muted" style="margin-bottom: 2px; display: block;">Phí vận chuyển (VNĐ) *</label>
                        <div style="display: flex; align-items: center; gap: 0.25rem;">
                          <input 
                            type="number" 
                            v-model.number="shipping.shippingFee" 
                            @input="shipping.shippingFee = Math.max(0, shipping.shippingFee || 0)"
                            min="0" 
                            step="1000" 
                            placeholder="0" 
                            class="billing-input w-full"
                            style="height: 34px; font-size: 0.85rem; font-weight: 700; text-align: right; color: #1e3a8a;" 
                          />
                          <span style="font-size: 0.75rem; font-weight: 600; color: #64748b;">đ</span>
                        </div>
                      </div>
                    </div>
                    <div style="font-size: 0.72rem; color: #64748b; margin-top: 0.35rem; line-height: 1.3;">
                      💡 Dành cho trường hợp bưu cục lỗi kết nối/API, cửa hàng tự cử nhân viên giao hoặc book app ngoài (Ahamove, Grab, Lalamove, gửi nhà xe,...).
                    </div>
                  </div>
                </div>

                <!-- Delivery Note -->
                <div>
                  <input 
                    type="text" 
                    v-model="shipping.shippingNote" 
                    placeholder="Ghi chú giao hàng (ví dụ: Gọi trước khi giao)..." 
                    class="billing-input w-full"
                    style="font-size: 0.78rem;"
                  />
                </div>

                <!-- Shipping Payment Mode (Thu tiền tại quầy vs Thu COD) -->
                <div>
                  <label class="text-xs font-bold text-dark" style="margin-bottom: 4px; display: block;">Hình thức thu tiền giao hàng</label>
                  <div class="delivery-payment-modes">
                    <label :class="['deliv-pay-card', { active: shipping.paymentMode === 'PAID_COUNTER' }]">
                      <input type="radio" v-model="shipping.paymentMode" value="PAID_COUNTER" />
                      <span>💳 Thu tiền tại quầy</span>
                    </label>
                    <label :class="['deliv-pay-card', { active: shipping.paymentMode === 'COD' }]">
                      <input type="radio" v-model="shipping.paymentMode" value="COD" />
                      <span>📦 Thu COD khi nhận</span>
                    </label>
                  </div>
                </div>
              </div>

              <!-- Voucher Section -->
              <div class="billing-form-group">
                <div class="flex-row-justify-between">
                  <label class="billing-label">Mã Giảm Giá (Voucher)</label>
                  <button @click="openVoucherModal" class="btn-link-action-pos">Chọn mã</button>
                </div>
                <div class="voucher-input-row">
                  <input 
                    type="text" 
                    v-model="billingForm.voucherCode" 
                    placeholder="Nhập mã voucher (ví dụ: GIAM50K)..." 
                    class="billing-input flex-grow"
                    @keyup.enter="applyVoucherByCode"
                  />
                  <button @click="applyVoucherByCode" class="btn-apply-voucher-pos">Áp dụng</button>
                </div>
                
                <!-- Applied voucher display -->
                <div v-if="billingForm.appliedVoucher" class="applied-voucher-badge">
                  <span class="v-tag" style="display: inline-flex; align-items: center; gap: 0.25rem;">
                    <svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M2 9a3 3 0 0 1 0 6v2a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-2a3 3 0 0 1 0-6V7a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2Z" />
                      <path d="M13 5v14" />
                    </svg>
                    {{ billingForm.appliedVoucher.maVoucher }}
                  </span>
                  <span class="v-desc text-xs text-muted">{{ billingForm.appliedVoucher.tenVoucher }}</span>
                  <button @click="removeAppliedVoucher" class="btn-remove-v-pos">&times;</button>
                </div>
              </div>
 
              <!-- Payment Method & Manual discount -->
              <div class="billing-form-group">
                <label class="billing-label">Phương thức thanh toán</label>
                <div class="payment-radios-pos">
                  <label :class="['pay-radio-card', { active: billingForm.paymentMethod === 'Tiền mặt' }]" style="display: inline-flex; align-items: center; justify-content: center; gap: 0.25rem;">
                    <input type="radio" v-model="billingForm.paymentMethod" value="Tiền mặt" />
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                      <rect width="20" height="12" x="2" y="6" rx="2" />
                      <circle cx="12" cy="12" r="2" />
                      <path d="M6 12h.01M18 12h.01" />
                    </svg>
                    <span>Tiền mặt</span>
                  </label>
                  <label :class="['pay-radio-card', { active: billingForm.paymentMethod === 'Chuyển khoản VietQR' }]" style="display: inline-flex; align-items: center; justify-content: center; gap: 0.25rem;">
                    <input type="radio" v-model="billingForm.paymentMethod" value="Chuyển khoản VietQR" />
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                      <rect width="14" height="20" x="5" y="2" rx="2" ry="2" />
                      <path d="M12 18h.01" />
                    </svg>
                    <span>VietQR</span>
                  </label>
                  <label :class="['pay-radio-card', { active: billingForm.paymentMethod === 'Kết hợp (Tiền mặt + Chuyển khoản)' }]" style="display: inline-flex; align-items: center; justify-content: center; gap: 0.25rem;">
                    <input type="radio" v-model="billingForm.paymentMethod" value="Kết hợp (Tiền mặt + Chuyển khoản)" />
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M16 3h5v5" />
                      <path d="M4 20L21 3" />
                      <path d="M21 16v5h-5" />
                      <path d="M15 15l6 6" />
                      <path d="M4 4l5 5" />
                    </svg>
                    <span>Kết hợp</span>
                  </label>
                </div>

                <!-- Split Payment Configuration Box -->
                <div class="split-payment-config-box" v-if="billingForm.paymentMethod === 'Kết hợp (Tiền mặt + Chuyển khoản)'">
                  <div class="flex-row-justify-between" style="margin-bottom: 0.4rem;">
                    <span class="text-xs font-bold text-dark" style="display: flex; align-items: center; gap: 0.3rem;">
                      <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#059669" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M12 2v20M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" />
                      </svg>
                      Phân bổ thanh toán kết hợp
                    </span>
                    <span class="text-xs text-muted">Tổng: <strong class="text-dark">{{ formatPrice(finalTotal) }}</strong></span>
                  </div>

                  <!-- Split Cash Input -->
                  <div style="margin-bottom: 0.45rem;">
                    <div class="flex-row-justify-between" style="margin-bottom: 2px;">
                      <label class="text-xs text-muted font-bold">1. Tiền mặt cần thu:</label>
                      <span class="text-xs font-bold text-success">{{ formatPrice(splitCashAmount) }}</span>
                    </div>
                    <div class="manual-discount-input-wrapper-modern" style="width: 100%;">
                      <input 
                        type="number" 
                        v-model.number="splitCashAmount" 
                        @input="handleSplitCashInput"
                        :max="finalTotal" 
                        min="0" 
                        step="10000" 
                        class="input-discount-pos-modern font-bold text-success" 
                        style="width: 100%; text-align: left; padding-left: 0.6rem; font-size: 0.95rem;" 
                        placeholder="Nhập số tiền mặt thu..." 
                      />
                      <span class="unit-span">đ</span>
                    </div>
                    <!-- Quick suggestions for split cash -->
                    <div class="quick-cash-chips" style="margin-top: 0.35rem;">
                      <button type="button" class="quick-chip-btn" @click="setSplitCash(100000)">100k</button>
                      <button type="button" class="quick-chip-btn" @click="setSplitCash(200000)">200k</button>
                      <button type="button" class="quick-chip-btn" @click="setSplitCash(500000)">500k</button>
                      <button type="button" class="quick-chip-btn" @click="setSplitCash(Math.floor(finalTotal / 2))">50%</button>
                      <button type="button" class="quick-chip-btn" @click="setSplitCash(Math.max(finalTotal - 100000, 0))">Còn lại 100k</button>
                    </div>
                  </div>

                  <!-- Split QR Remaining -->
                  <div style="background: #eff6ff; border: 1px solid #bfdbfe; border-radius: 8px; padding: 0.5rem 0.65rem;">
                    <div class="flex-row-justify-between">
                      <span class="text-xs font-bold text-blue" style="display: flex; align-items: center; gap: 0.25rem;">
                        📱 2. Chuyển khoản VietQR còn lại:
                      </span>
                      <span class="font-bold text-blue" style="font-size: 0.95rem;">{{ formatPrice(splitTransferAmount) }}</span>
                    </div>
                    <span class="text-xs text-muted" style="display: block; font-size: 0.72rem; margin-top: 2px;">
                      (Hệ thống sẽ tự sinh mã QR đúng <strong>{{ formatPrice(splitTransferAmount) }}</strong> để khách quét)
                    </span>
                  </div>
                </div>
              </div>

              <div class="billing-form-group">
                <label class="billing-label">Ghi chú đơn hàng</label>
                <input type="text" v-model="billingForm.note" placeholder="Nhập ghi chú hóa đơn (nếu có)" class="billing-input" />
              </div>
            </div>

            <!-- Sticky Bottom Summary & Checkout -->
            <div class="pos-billing-sticky-bottom">
              <!-- Totals calculation -->
              <div class="billing-summary-box-modern">
                <div class="summary-box-header">
                  <span class="header-icon" style="display: inline-flex; align-items: center;">
                    <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                      <line x1="18" x2="18" y1="20" y2="10" />
                      <line x1="12" x2="12" y1="20" y2="4" />
                      <line x1="6" x2="6" y1="20" y2="14" />
                    </svg>
                  </span>
                  <span class="header-title">Thông tin chi tiết chiết khấu</span>
                </div>

                <div class="summary-line-modern">
                  <span class="line-label">Tổng giá niêm yết:</span>
                  <span class="line-value text-muted line-through">{{ formatPrice(cartOriginalTotal) }}</span>
                </div>

                <div class="summary-line-modern discount-row" v-if="productCampaignDiscount > 0">
                  <span class="line-label text-success">
                    <span class="discount-bullet"></span> Giảm trực tiếp sản phẩm:
                  </span>
                  <span class="line-value text-success font-bold">-{{ formatPrice(productCampaignDiscount) }}</span>
                </div>

                <div class="summary-line-modern">
                  <span class="line-label">Tạm tính (sau giảm SP):</span>
                  <span class="line-value font-bold">{{ formatPrice(cartTotal) }}</span>
                </div>

                <div class="summary-line-modern discount-row" v-if="memberDiscountAmount > 0">
                  <span class="line-label text-success">
                    <span class="discount-bullet"></span> Chiết khấu thành viên
                    <span class="member-tier-badge ml-1">{{ selectedCustomerObj?.hangThanhVien }} ({{ Math.round(memberDiscountRate * 100) }}%)</span>:
                  </span>
                  <span class="line-value text-success font-bold">-{{ formatPrice(memberDiscountAmount) }}</span>
                </div>

                <div class="summary-line-modern discount-row" v-if="voucherDiscount > 0">
                  <span class="line-label text-success">
                    <span class="discount-bullet"></span> Chiết khấu Voucher
                    <span class="voucher-code-badge ml-1">{{ billingForm.appliedVoucher?.maVoucher }}</span>
                    <span v-if="!isVoucherManuallyApplied" class="auto-badge ml-1" title="Tự động áp dụng mã tốt nhất">Auto tốt nhất</span>:
                  </span>
                  <span class="line-value text-success font-bold">-{{ formatPrice(voucherDiscount) }}</span>
                </div>

                <div class="summary-line-modern">
                  <span class="line-label">Giảm giá thủ công:</span>
                  <div class="manual-discount-input-wrapper-modern">
                    <input 
                      type="number" 
                      v-model.number="billingForm.discount" 
                      min="0" 
                      :max="Math.max(cartTotal - voucherDiscount - memberDiscountAmount, 0)" 
                      class="input-discount-pos-modern" 
                    />
                    <span class="unit-span">đ</span>
                  </div>
                </div>

                <div class="summary-line-modern total-discount-row" v-if="(productCampaignDiscount + memberDiscountAmount + voucherDiscount + (billingForm.discount || 0)) > 0">
                  <span class="line-label">Tổng cộng chiết khấu:</span>
                  <span class="line-value text-danger font-bold">-{{ formatPrice(productCampaignDiscount + memberDiscountAmount + voucherDiscount + (billingForm.discount || 0)) }}</span>
                </div>

                <div class="summary-line-modern" v-if="shipping.isDelivery">
                  <span class="line-label text-blue font-bold" style="display: inline-flex; align-items: center; gap: 0.25rem;">
                    <span class="discount-bullet" style="background-color: #2563eb;"></span> Phí vận chuyển ({{ shipping.shippingCarrier === 'OTHER' ? (shipping.customCarrierName || 'Tự giao / Khác') : shipping.shippingCarrier }}):
                  </span>
                  <span class="line-value text-blue font-bold">+{{ formatPrice(calculatedShippingFee) }}</span>
                </div>

                <div class="summary-divider-modern"></div>

                <div class="summary-line-modern total-highlight-modern">
                  <span class="line-label-total">Tổng thanh toán:</span>
                  <span class="line-value-total">{{ formatPrice(finalTotal) }}</span>
                </div>
              </div>

              <!-- Customer cash calculation -->
              <div class="cash-calculator-box" v-if="shipping.isDelivery && shipping.paymentMode === 'COD'">
                <div style="font-size: 0.82rem; color: #047857; background: #ecfdf5; border: 1px solid #a7f3d0; border-radius: 8px; padding: 0.6rem 0.8rem; display: flex; align-items: center; gap: 0.4rem;">
                  <span style="font-size: 1.1rem;">📦</span>
                  <span><strong>Thu COD khi nhận:</strong> Shipper sẽ thu <strong>{{ formatPrice(finalTotal) }}</strong> khi giao hàng.</span>
                </div>
              </div>
              
              <!-- Cash Payment Box -->
              <div class="cash-calculator-box" v-else-if="billingForm.paymentMethod === 'Tiền mặt'">
                <div class="calculator-row">
                  <div class="flex-row-justify-between" style="margin-bottom: 2px;">
                    <label class="billing-label required">Tiền mặt khách đưa (VNĐ)</label>
                    <span class="text-xs text-muted">Cần thu: <strong class="text-dark">{{ formatPrice(finalTotal) }}</strong></span>
                  </div>
                  <input type="number" v-model.number="customerCash" :placeholder="formatPrice(finalTotal)" class="billing-input text-lg-input font-bold" />
                </div>
                
                <!-- Quick Cash Suggestion Chips -->
                <div class="quick-cash-chips">
                  <button type="button" class="quick-chip-btn font-bold text-blue" @click="customerCash = finalTotal">Đủ tiền</button>
                  <button type="button" class="quick-chip-btn" @click="customerCash = (customerCash || 0) + 10000">+10k</button>
                  <button type="button" class="quick-chip-btn" @click="customerCash = (customerCash || 0) + 20000">+20k</button>
                  <button type="button" class="quick-chip-btn" @click="customerCash = (customerCash || 0) + 50000">+50k</button>
                  <button type="button" class="quick-chip-btn" @click="customerCash = 500000">500k</button>
                  <button type="button" class="quick-chip-btn" @click="customerCash = 1000000">1.000k</button>
                  <button type="button" class="quick-chip-btn" @click="customerCash = 2000000">2.000k</button>
                </div>

                <div class="calculator-row change-highlight" style="margin-top: 0.4rem;">
                  <span>Tiền thừa trả lại:</span>
                  <span :class="['change-value', { 'text-danger': changeAmount < 0 }]">
                    {{ changeAmount >= 0 ? formatPrice(changeAmount) : 'Khách đưa thiếu ' + formatPrice(Math.abs(changeAmount)) }}
                  </span>
                </div>
              </div>

              <!-- Split Payment Cash Calculator Box -->
              <div class="cash-calculator-box" v-else-if="billingForm.paymentMethod === 'Kết hợp (Tiền mặt + Chuyển khoản)'">
                <div class="calculator-row">
                  <div class="flex-row-justify-between" style="margin-bottom: 2px;">
                    <label class="billing-label required">Tiền mặt khách đưa (VNĐ)</label>
                    <span class="text-xs text-muted">Phần tiền mặt: <strong class="text-success">{{ formatPrice(splitCashAmount) }}</strong></span>
                  </div>
                  <input type="number" v-model.number="customerCash" :placeholder="formatPrice(splitCashAmount)" class="billing-input text-lg-input font-bold text-success" />
                </div>
                
                <!-- Quick Cash Suggestion Chips for Split Cash -->
                <div class="quick-cash-chips">
                  <button type="button" class="quick-chip-btn font-bold text-success" @click="customerCash = splitCashAmount">Đúng {{ formatPrice(splitCashAmount) }}</button>
                  <button type="button" class="quick-chip-btn" @click="customerCash = (customerCash || 0) + 10000">+10k</button>
                  <button type="button" class="quick-chip-btn" @click="customerCash = (customerCash || 0) + 50000">+50k</button>
                  <button type="button" class="quick-chip-btn" @click="customerCash = 500000">500k</button>
                  <button type="button" class="quick-chip-btn" @click="customerCash = 1000000">1.000k</button>
                </div>

                <div class="calculator-row change-highlight" style="margin-top: 0.4rem;">
                  <span>Tiền thừa trả lại (Tiền mặt):</span>
                  <span :class="['change-value', { 'text-danger': changeAmount < 0 }]">
                    {{ changeAmount >= 0 ? formatPrice(changeAmount) : 'Khách đưa thiếu ' + formatPrice(Math.abs(changeAmount)) }}
                  </span>
                </div>
              </div>

              <!-- Checkout Button -->
              <button 
                @click="submitCheckout" 
                :disabled="cart.length === 0 || (!shipping.isDelivery && isCashInsufficient) || (shipping.isDelivery && shipping.paymentMode === 'PAID_COUNTER' && isCashInsufficient) || checkingOut"
                class="btn-pos-checkout"
              >
                {{ checkingOut ? 'Đang xử lý hóa đơn...' : getCheckoutBtnText() }}
              </button>
            </div>
          </div>
        </div>

      </div>
    </div>

    <!-- MODAL 1: ADD NEW CUSTOMER -->
    <div v-if="showAddCustomerModal" class="modal-overlay-pos">
      <div class="modal-card-pos">
        <div class="modal-header-pos">
          <h3>👤 Đăng Ký Nhanh Khách Hàng Mới</h3>
          <button @click="showAddCustomerModal = false" class="modal-close-icon">&times;</button>
        </div>
        <div class="modal-body-pos">
          <div class="form-group-pos">
            <label class="form-lbl-pos required">Họ và Tên</label>
            <input type="text" v-model="newCustomerForm.hoTen" placeholder="Ví dụ: Nguyễn Văn A" class="billing-input" />
          </div>
          <div class="form-group-pos">
            <label class="form-lbl-pos required">Số điện thoại</label>
            <input type="text" v-model="newCustomerForm.soDienThoai" placeholder="Ví dụ: 0987654321" class="billing-input" />
          </div>
          <div class="form-group-pos">
            <label class="form-lbl-pos">Email (Tùy chọn)</label>
            <input type="email" v-model="newCustomerForm.email" placeholder="Ví dụ: nguyenvana@gmail.com" class="billing-input" />
          </div>
        </div>
        <div class="modal-footer-pos">
          <button @click="showAddCustomerModal = false" class="btn-cancel-pos">Hủy bỏ</button>
          <button @click="quickRegisterCustomer" :disabled="registeringCustomer" class="btn-save-pos">
            {{ registeringCustomer ? 'Đang tạo...' : 'Tạo & Chọn' }}
          </button>
        </div>
      </div>
    </div>

    <!-- MODAL: MANAGE CUSTOMER ADDRESS BOOK -->
    <div v-if="showPosAddressModal && activeCustomer" class="modal-overlay-pos">
      <div class="modal-card-pos" style="max-width: 600px; width: 95%;">
        <div class="modal-header-pos">
          <h3>📖 Sổ Địa Chỉ - {{ activeCustomer.hoTen }}</h3>
          <button @click="showPosAddressModal = false" class="modal-close-icon">&times;</button>
        </div>
        <div class="modal-body-pos" style="max-height: 70vh; overflow-y: auto;">
          <!-- List of addresses -->
          <div v-if="activeCustomerAddresses.length === 0" style="text-align: center; padding: 1rem; color: #64748b; font-size: 0.85rem;">
            <p>Khách hàng chưa có địa chỉ nào trong sổ. Thêm mới ở form bên dưới.</p>
          </div>
          <div v-else style="display: flex; flex-direction: column; gap: 0.5rem; margin-bottom: 1rem;">
            <div 
              v-for="(addr, idx) in activeCustomerAddresses" 
              :key="idx"
              :style="{
                border: isAddressActive(addr) ? '2px solid #2563eb' : '1px solid #e2e8f0',
                background: isAddressActive(addr) ? '#eff6ff' : '#ffffff',
                borderRadius: '8px',
                padding: '0.65rem 0.75rem'
              }"
            >
              <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 0.25rem;">
                <div style="display: flex; align-items: center; gap: 0.4rem;">
                  <strong style="font-size: 0.85rem; color: #1e293b;">{{ addr.receiverName || activeCustomer.hoTen }}</strong>
                  <span style="font-size: 0.78rem; color: #64748b;">- {{ addr.receiverPhone || activeCustomer.soDienThoai }}</span>
                  <span v-if="addr.isDefault" class="chip-badge-def">Mặc định</span>
                </div>
                <div style="display: flex; gap: 0.35rem;">
                  <button type="button" @click="applyCustomerAddress(addr); showPosAddressModal = false;" class="btn-use-addr-pos">
                    Áp dụng
                  </button>
                  <button v-if="!addr.isDefault" type="button" @click="setCustomerDefaultAddress(idx)" class="btn-def-addr-pos">
                    Đặt mặc định
                  </button>
                  <button type="button" @click="deleteCustomerAddress(idx)" class="btn-del-addr-pos">
                    Xóa
                  </button>
                </div>
              </div>
              <div style="font-size: 0.78rem; color: #334155; line-height: 1.35;">
                📍 {{ addr.fullAddress }}
              </div>
            </div>
          </div>

          <!-- Add new address sub-form inside modal -->
          <div style="border-top: 1px dashed #cbd5e1; padding-top: 0.8rem;">
            <h4 style="font-size: 0.85rem; font-weight: bold; margin-bottom: 0.5rem; color: #1e293b;">➕ Thêm địa chỉ mới vào sổ</h4>
            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 0.5rem; margin-bottom: 0.5rem;">
              <div>
                <label class="text-xs text-muted" style="display: block; margin-bottom: 2px;">Tên người nhận</label>
                <input type="text" v-model="posNewAddrForm.receiverName" class="billing-input w-full" placeholder="Họ tên người nhận..." />
              </div>
              <div>
                <label class="text-xs text-muted" style="display: block; margin-bottom: 2px;">SĐT nhận</label>
                <input type="text" v-model="posNewAddrForm.receiverPhone" class="billing-input w-full" placeholder="Số điện thoại..." />
              </div>
            </div>
            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 0.5rem; margin-bottom: 0.5rem;">
              <div>
                <label class="text-xs text-muted" style="display: block; margin-bottom: 2px;">Tỉnh / Thành phố *</label>
                <select v-model="posNewAddrForm.province" @change="handlePosModalProvinceChange" class="billing-input w-full" style="font-size: 0.8rem; height: 38px;">
                  <option value="">-- Chọn Tỉnh/TP --</option>
                  <option v-for="p in provinces" :key="p.code" :value="p.name">{{ p.name }}</option>
                </select>
              </div>
              <div>
                <label class="text-xs text-muted" style="display: block; margin-bottom: 2px;">Xã / Phường *</label>
                <select v-model="posNewAddrForm.ward" class="billing-input w-full" style="font-size: 0.8rem; height: 38px;">
                  <option value="">-- Chọn Xã/Phường --</option>
                  <option v-for="w in posModalWards" :key="w.code" :value="w.name">{{ w.name }}</option>
                </select>
              </div>
            </div>
            <div style="margin-bottom: 0.5rem;">
              <label class="text-xs text-muted" style="display: block; margin-bottom: 2px;">Số nhà, tên đường *</label>
              <input type="text" v-model="posNewAddrForm.street" class="billing-input w-full" placeholder="Ví dụ: Số 123 đường Cầu Giấy..." />
            </div>
            <div style="display: flex; justify-content: space-between; align-items: center; margin-top: 0.4rem;">
              <label style="font-size: 0.78rem; display: flex; align-items: center; gap: 0.3rem; cursor: pointer;">
                <input type="checkbox" v-model="posNewAddrForm.isDefault" /> Đặt làm mặc định
              </label>
              <button type="button" @click="saveNewPosAddress" class="btn-save-pos" style="padding: 0.4rem 0.8rem; font-size: 0.8rem;">
                Lưu vào sổ địa chỉ
              </button>
            </div>
          </div>
        </div>
        <div class="modal-footer-pos">
          <button @click="showPosAddressModal = false" class="btn-cancel-pos">Đóng</button>
        </div>
      </div>
    </div>

    <!-- MODAL 2: SELECT VOUCHER LIST -->
    <div v-if="showVoucherModal" class="modal-overlay-pos">
      <div class="modal-card-pos voucher-modal-card">
        <div class="modal-header-pos">
          <div class="flex-row-justify-between w-full" style="align-items: center; padding-right: 0.5rem;">
            <div>
              <h3>🎟️ Danh Sách Mã Giảm Giá Đang Hoạt Động</h3>
              <p class="text-xs text-muted" style="margin-top: 2px;">
                Đối tượng khách hiện tại: <span class="badge-membership" style="font-size: 0.72rem; padding: 2px 6px;">{{ currentCustomerRank }}</span>
                <span v-if="customerType === 'guest'" class="text-muted text-xs"> (Khách lẻ)</span>
                <span v-else-if="selectedCustomerObj" class="text-dark font-bold text-xs"> ({{ selectedCustomerObj.hoTen }})</span>
              </p>
            </div>
            <button 
              type="button" 
              class="btn-auto-apply-modal"
              @click="applyBestVoucherFromModal"
              title="Tự động tìm và áp dụng mã có mức giảm tốt nhất cho khách hàng hiện tại"
            >
              ✨ Áp dụng mã tốt nhất
            </button>
          </div>
          <button @click="showVoucherModal = false" class="modal-close-icon">&times;</button>
        </div>
        <div class="modal-body-pos scroll-y-pos">
          <div class="vouchers-list-stack">
            <div 
              v-for="v in activeVouchers" 
              :key="v.id"
              :class="['voucher-item-card-pos', { 
                disabled: cartTotal < v.donToiThieu || !isRankEligibleForVoucher(v.hangThanhVienApDung, currentCustomerRank),
                'active-applied': billingForm.appliedVoucher && billingForm.appliedVoucher.id === v.id
              }]"
            >
              <div class="v-card-left" :class="'tier-bg-' + (v.hangThanhVienApDung ? v.hangThanhVienApDung.toLowerCase() : 'all')">
                <span class="v-card-icon">🎟️</span>
                <div class="v-card-code font-bold">{{ v.maVoucher }}</div>
                <span class="voucher-tier-badge" :class="'tier-' + (v.hangThanhVienApDung ? v.hangThanhVienApDung.toLowerCase() : 'all')">
                  {{ v.hangThanhVienApDung && v.hangThanhVienApDung !== 'ALL' ? `👑 ${v.hangThanhVienApDung}` : '✨ TẤT CẢ' }}
                </span>
              </div>
              <div class="v-card-right">
                <div class="v-card-title-pos font-bold">{{ v.tenVoucher }}</div>
                <div class="v-card-limit text-xs text-muted">
                  Đơn tối thiểu: <span class="font-bold text-dark">{{ formatPrice(v.donToiThieu) }}</span> | Số lượng: {{ v.soLuong }}
                </div>
                <div class="v-card-discount-val text-indigo font-bold text-sm">
                  Trị giá: {{ v.loaiVoucher === 1 ? formatPrice(v.giaTriGiam) : `${v.giaTriGiam}%` }} 
                  <span v-if="v.giaTriGiamToiDa" class="text-xs text-muted">(Tối đa {{ formatPrice(v.giaTriGiamToiDa) }})</span>
                </div>
                
                <!-- Rank Restriction Notice -->
                <div v-if="!isRankEligibleForVoucher(v.hangThanhVienApDung, currentCustomerRank)" class="text-xs text-danger font-medium mt-1">
                  ⚠️ Dành riêng cho hội viên hạng <strong>{{ v.hangThanhVienApDung }}</strong> trở lên (Khách hiện tại: {{ currentCustomerRank }})
                </div>
                <div v-else-if="cartTotal < v.donToiThieu" class="text-xs text-muted mt-1">
                  💡 Mua thêm {{ formatPrice(v.donToiThieu - cartTotal) }} để đủ điều kiện áp dụng
                </div>
                
                <div v-if="billingForm.appliedVoucher && billingForm.appliedVoucher.id === v.id" class="btn-applied-v-tag">
                  ✓ Đang áp dụng
                </div>
                <button 
                  v-else
                  @click="selectVoucherDirect(v)" 
                  :disabled="cartTotal < v.donToiThieu || !isRankEligibleForVoucher(v.hangThanhVienApDung, currentCustomerRank)"
                  class="btn-apply-v-direct"
                >
                  <template v-if="!isRankEligibleForVoucher(v.hangThanhVienApDung, currentCustomerRank)">
                    Cần hạng {{ v.hangThanhVienApDung }}
                  </template>
                  <template v-else-if="cartTotal < v.donToiThieu">
                    Chưa đủ đơn
                  </template>
                  <template v-else>
                    Áp dụng
                  </template>
                </button>
              </div>
            </div>
            
            <div v-if="activeVouchers.length === 0" class="text-center text-muted p-4">
              Không có mã giảm giá nào đang hoạt động.
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- MODAL 3: VIETQR SCAN CONFIRMATION -->
    <div v-if="showVietQRModal && checkoutOrder" class="modal-overlay-pos">
      <div class="modal-card-pos qr-modal-card">
        <div class="modal-header-pos">
          <h3>📱 Quét Mã Thanh Toán VietQR</h3>
          <button @click="cancelVietQROrder" class="modal-close-icon">&times;</button>
        </div>
        
        <!-- Case 1: Switching to Cash Confirmation Form -->
        <div class="modal-body-pos text-center-pos" v-if="showCashConfirmInQR">
          <h4 class="font-bold text-dark text-md" style="margin-bottom: 0.75rem;">💵 Chuyển sang thanh toán Tiền mặt</h4>
          <p class="text-muted text-xs" style="margin-bottom: 1.25rem;">Vui lòng thu tiền mặt của khách và nhập số tiền khách đưa dưới đây để hoàn tất.</p>
          
          <div class="cash-calculator-box text-left" style="background-color: #f8fafc; border-radius: 12px; padding: 1.25rem; border: 1px solid #cbd5e1; max-width: 320px; margin: 0 auto 1rem; text-align: left;">
            <div class="calculator-row" style="margin-bottom: 0.75rem; display: flex; flex-direction: column; gap: 0.25rem;">
              <span class="billing-label">Tổng tiền đơn hàng (chuyển sang Tiền mặt):</span>
              <span class="font-bold text-dark text-md">{{ formatPrice((checkoutOrder.totalAmount || 0) + getOrderShippingFee(checkoutOrder)) }}</span>
            </div>
            
            <div class="calculator-row" style="margin-bottom: 0.75rem; display: flex; flex-direction: column; gap: 0.25rem;">
              <label class="billing-label required">Tiền mặt khách đưa (VNĐ)</label>
              <input type="number" v-model.number="guestCashInQR" class="billing-input text-lg-input font-bold w-full" placeholder="Nhập số tiền..." />
            </div>
            
            <div class="calculator-row change-highlight" style="display: flex; justify-content: space-between; align-items: center; border-top: 1px dashed #cbd5e1; padding-top: 0.65rem; margin-top: 0.5rem;">
              <span class="font-bold text-sm">Tiền thừa trả khách:</span>
              <span :class="['change-value', { 'text-danger': changeAmountInQR < 0 }]" style="font-weight: 800; font-size: 1.05rem;">
                {{ changeAmountInQR >= 0 ? formatPrice(changeAmountInQR) : 'Khách đưa thiếu' }}
              </span>
            </div>
          </div>
        </div>

        <!-- Case 2: Standard VietQR Scanning View -->
        <div class="modal-body-pos text-center-pos" v-else>
          <p class="qr-intro text-muted" v-if="isOrderSplitPayment(checkoutOrder)">
            Quét mã QR dưới đây để thanh toán <strong>phần tiền chuyển khoản ({{ formatPrice(getQrAmount(checkoutOrder)) }})</strong>.
          </p>
          <p class="qr-intro text-muted" v-else>
            Nhân viên hướng dẫn khách hàng quét mã QR dưới đây để thanh toán hóa đơn.
          </p>
          
          <div class="qr-code-wrapper">
            <!-- Simulated high-fidelity VietQR using dynamic public API or local layout -->
            <img 
              :src="`https://api.vietqr.io/image/970415-102873491823-O9wY3wD.jpg?amount=${getQrAmount(checkoutOrder)}&addInfo=${checkoutOrder.orderCode}`" 
              alt="VietQR Payment Code" 
              class="vietqr-img-mock"
              @error="handleQRError"
              v-if="!qrLoadError"
            />
            <div class="vietqr-fallback-box" v-else>
              <div class="qr-svg-simulated">
                <!-- An elegant SVG mockup of a QR code with branding -->
                <svg viewBox="0 0 100 100" width="160" height="160" class="qr-matrix-svg">
                  <rect width="100" height="100" fill="#ffffff" />
                  <rect x="5" y="5" width="25" height="25" fill="#0f172a" />
                  <rect x="10" y="10" width="15" height="15" fill="#ffffff" />
                  <rect x="12" y="12" width="11" height="11" fill="#0f172a" />
                  
                  <rect x="70" y="5" width="25" height="25" fill="#0f172a" />
                  <rect x="75" y="10" width="15" height="15" fill="#ffffff" />
                  <rect x="77" y="12" width="11" height="11" fill="#0f172a" />
                  
                  <rect x="5" y="70" width="25" height="25" fill="#0f172a" />
                  <rect x="10" y="75" width="15" height="15" fill="#ffffff" />
                  <rect x="12" y="77" width="11" height="11" fill="#0f172a" />
                  
                  <path d="M40 10h10v10H40zm10 20h10v10H50zm10-20h10v10H60zm0 20h10v10H60zM40 50h10v10H40zm20 10h10v10H60zm-10 10h10v10H50zm20 10h10v10H70z" fill="#0f172a" />
                  <circle cx="50" cy="50" r="10" fill="#2563eb" opacity="0.3" />
                </svg>
                <div class="qr-logo-centered">VietQR</div>
              </div>
            </div>
            <div class="pulse-ring"></div>
          </div>

          <div class="bank-details-box">
            <div class="b-row"><span class="b-lbl">Mã Hóa Đơn:</span> <span class="b-val font-bold">#{{ checkoutOrder.orderCode }}</span></div>
            <div class="b-row"><span class="b-lbl">Ngân Hàng:</span> <span class="b-val font-bold">VietinBank (ICB)</span></div>
            <div class="b-row"><span class="b-lbl">Số Tài Khoản:</span> <span class="b-val font-bold">102873491823</span></div>
            <div class="b-row"><span class="b-lbl">Chủ Tài Khoản:</span> <span class="b-val font-bold">SHOESHOP DATN</span></div>
            
            <!-- Split Payment Breakdown Display -->
            <template v-if="isOrderSplitPayment(checkoutOrder)">
              <div class="b-row"><span class="b-lbl">Tổng Hóa Đơn:</span> <span class="b-val font-bold">{{ formatPrice((checkoutOrder.totalAmount || 0) + getOrderShippingFee(checkoutOrder)) }}</span></div>
              <div class="b-row text-success"><span class="b-lbl">💵 Tiền Mặt Đã Thu:</span> <span class="b-val font-bold">{{ formatPrice(getOrderSplitCash(checkoutOrder)) }}</span></div>
              <div class="b-row" style="border-top: 1px dashed #cbd5e1; padding-top: 4px; margin-top: 4px;">
                <span class="b-lbl font-bold text-blue">📱 Cần Quét QR:</span> 
                <span class="b-val font-bold text-blue text-md">{{ formatPrice(getQrAmount(checkoutOrder)) }}</span>
              </div>
            </template>
            <template v-else>
              <div class="b-row"><span class="b-lbl">Số Tiền:</span> <span class="b-val font-bold text-indigo text-md">{{ formatPrice(getQrAmount(checkoutOrder)) }}</span></div>
            </template>
          </div>
          
          <div class="status-indicator">
            <span class="spinner-small"></span>
            <span>Hệ thống đang chờ khách hàng chuyển khoản...</span>
          </div>
        </div>
        
        <div class="modal-footer-pos" v-if="showCashConfirmInQR">
          <button @click="showCashConfirmInQR = false" class="btn-cancel-pos">Quay lại</button>
          <button @click="confirmSwitchToCash" :disabled="changeAmountInQR < 0" class="btn-save-pos">Xác nhận & In bill</button>
        </div>
        <div class="modal-footer-pos" v-else>
          <button @click="cancelVietQROrder" class="btn-cancel-pos" style="background-color: #ef4444; color: white; border-color: #ef4444;">❌ Hủy & Chọn lại</button>
          <button @click="triggerSwitchToCash" class="btn-cancel-pos" style="background-color: #f59e0b; color: white; border-color: #d97706;">💵 Chuyển Tiền mặt</button>
          <button @click="confirmVietQRPayment" class="btn-save-pos">Xác Nhận Đã Nhận Tiền</button>
        </div>
      </div>
    </div>

    <!-- MODAL 4: THERMAL RECEIPT PRINT PREVIEW (K80/A5 Format) -->
    <div v-if="showReceiptModal && checkoutOrder" class="modal-overlay-pos no-print-overlay">
      <div class="modal-card-pos receipt-modal-card no-print-card" :class="{ 'a5-modal-width': receiptFormat === 'a5' }">
        <div class="modal-header-pos">
          <h3>📄 In Hóa Đơn</h3>
          <div class="receipt-format-toggle">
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
          <button @click="closeReceiptModal" class="modal-close-icon">&times;</button>
        </div>
        
        <!-- Thermal Receipt Container -->
        <div class="modal-body-pos receipt-scroll-area">
          <div id="printable-receipt" :class="receiptFormat === 'k80' ? 'thermal-receipt-layout' : 'a5-invoice-layout'">
            <!-- Template K80 -->
            <template v-if="receiptFormat === 'k80'">
              <div class="receipt-header">
                <h2 class="store-name">SHOESHOP DATN</h2>
                <p class="store-info">123 Đường Trịnh Văn Bô, Nam Từ Liêm, Hà Nội</p>
                <p class="store-info">SĐT: 0987.654.321 - Website: shoeshop.vn</p>
                <div class="dashed-line"></div>
                <h3 class="receipt-title">HÓA ĐƠN THANH TOÁN</h3>
                <p class="receipt-code">Mã HĐ: #{{ checkoutOrder.orderCode }}</p>
                <p class="receipt-date">Ngày: {{ formatDateTime(checkoutOrder.createdDate) }}</p>
              </div>

              <div class="dashed-line"></div>

              <div class="receipt-meta">
                <div><strong>Thu ngân:</strong> {{ checkoutOrder.staffName || 'Nhân viên quầy' }}</div>
                <div><strong>Khách hàng:</strong> {{ checkoutOrder.customerName || 'Khách lẻ' }}</div>
                <div v-if="checkoutOrder.customerPhone"><strong>SĐT khách:</strong> {{ checkoutOrder.customerPhone }}</div>
                <div><strong>Hình thức:</strong> {{ isOrderDelivery(checkoutOrder) ? '🚚 Giao hàng tận nơi' : '🏬 Mua tại quầy' }}</div>
                <div v-if="isOrderDelivery(checkoutOrder)"><strong>Địa chỉ giao:</strong> {{ checkoutOrder.deliveryAddress }}</div>
                <div v-if="isOrderSplitPayment(checkoutOrder)">
                  <div><strong>P.thức T.toán:</strong> Kết hợp (TM + QR)</div>
                  <div style="font-size: 0.78rem; color: #1e293b; padding-left: 6px;">
                    • Tiền mặt: {{ formatPrice(getOrderSplitCash(checkoutOrder)) }}
                  </div>
                  <div style="font-size: 0.78rem; color: #1e293b; padding-left: 6px;">
                    • Chuyển khoản VietQR: {{ formatPrice(getOrderSplitTransfer(checkoutOrder)) }}
                  </div>
                </div>
                <div v-else><strong>P.thức T.toán:</strong> {{ checkoutOrder.paymentMethod }}</div>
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
                  <tr v-for="item in checkoutOrder.orderDetails" :key="item.id">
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
                        {{ formatPriceSimple(getItemOriginalPrice(item)) }}
                      </div>
                      <div>{{ formatPriceSimple(item.unitPrice) }}</div>
                    </td>
                    <td align="right">{{ formatPriceSimple(item.subTotal) }}</td>
                  </tr>
                </tbody>
              </table>

              <div class="dashed-line"></div>

              <!-- Calculations Summary -->
              <div class="receipt-summary-calc">
                <div class="calc-row-receipt">
                  <span>Tổng giá niêm yết:</span>
                  <span>{{ formatPrice(getReceiptOriginalSubtotal()) }}</span>
                </div>
                <div class="calc-row-receipt" v-if="getReceiptProductDiscount() > 0">
                  <span>Giảm trực tiếp sản phẩm:</span>
                  <span>-{{ formatPrice(getReceiptProductDiscount()) }}</span>
                </div>
                <div class="calc-row-receipt">
                  <span>Tạm tính (sau giảm SP):</span>
                  <span>{{ formatPrice(receiptSubtotal) }}</span>
                </div>
                <div class="calc-row-receipt" v-if="getReceiptMemberDiscount() > 0">
                  <span>Giảm giá thành viên ({{ checkoutOrder.hangThanhVien }}):</span>
                  <span>-{{ formatPrice(getReceiptMemberDiscount()) }}</span>
                </div>
                <div class="calc-row-receipt" v-if="getReceiptVoucherDiscount() > 0">
                  <span>Giảm giá Voucher ({{ checkoutOrder.voucherCode || 'Mã ưu đãi' }}):</span>
                  <span>-{{ formatPrice(getReceiptVoucherDiscount()) }}</span>
                </div>
                <div class="calc-row-receipt" v-if="getReceiptManualDiscount() > 0">
                  <span>Giảm giá thủ công:</span>
                  <span>-{{ formatPrice(getReceiptManualDiscount()) }}</span>
                </div>
                <div class="calc-row-receipt" v-if="getOrderShippingFee(checkoutOrder) > 0">
                  <span>Phí vận chuyển:</span>
                  <span>+{{ formatPrice(getOrderShippingFee(checkoutOrder)) }}</span>
                </div>
                <div class="calc-row-receipt font-bold-receipt text-lg-receipt">
                  <span>Tổng thanh toán:</span>
                  <span>{{ formatPrice((checkoutOrder.totalAmount || 0) + getOrderShippingFee(checkoutOrder)) }}</span>
                </div>
                
                <template v-if="checkoutOrder.paymentMethod === 'Tiền mặt' || isOrderSplitPayment(checkoutOrder)">
                  <div class="calc-row-receipt">
                    <span>Tiền mặt khách đưa:</span>
                    <span>{{ formatPrice(checkoutOrderCashGiven) }}</span>
                  </div>
                  <div class="calc-row-receipt">
                    <span>Tiền thừa trả khách:</span>
                    <span>{{ formatPrice(checkoutOrderChangeAmount) }}</span>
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
                  <p class="a5-invoice-code">Mã hóa đơn: <strong>{{ checkoutOrder.orderCode }}</strong></p>
                  <p class="a5-invoice-date">Ngày lập: {{ formatDateTime(checkoutOrder.createdDate) }}</p>
                </div>
              </div>

              <div class="a5-divider"></div>

              <div class="a5-customer-section">
                <div class="a5-cust-row">
                  <span><strong>Khách hàng:</strong> {{ checkoutOrder.customerName || 'Khách lẻ' }}</span>
                  <span><strong>Số điện thoại:</strong> {{ checkoutOrder.customerPhone || 'N/A' }}</span>
                </div>
                <div class="a5-cust-row">
                  <span><strong>Hình thức nhận:</strong> {{ isOrderDelivery(checkoutOrder) ? '🚚 Giao hàng tận nơi' : '🏬 Mua tại quầy' }}</span>
                  <span><strong>Phương thức thanh toán:</strong> {{ isOrderSplitPayment(checkoutOrder) ? 'Kết hợp (Tiền mặt: ' + formatPrice(getOrderSplitCash(checkoutOrder)) + ' + CK: ' + formatPrice(getOrderSplitTransfer(checkoutOrder)) + ')' : checkoutOrder.paymentMethod }}</span>
                </div>
                <div class="a5-cust-row" v-if="isOrderDelivery(checkoutOrder)">
                  <span style="width: 100%;"><strong>Địa chỉ nhận hàng:</strong> {{ checkoutOrder.deliveryAddress }}</span>
                </div>
                <div class="a5-cust-row" v-if="checkoutOrder.staffName">
                  <span><strong>Thu ngân:</strong> {{ checkoutOrder.staffName }}</span>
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
                  <tr v-for="(item, index) in checkoutOrder.orderDetails" :key="item.id">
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
                        {{ formatPriceSimple(getItemOriginalPrice(item)) }}
                      </div>
                      <div>{{ formatPriceSimple(item.unitPrice) }}</div>
                    </td>
                    <td align="right">{{ formatPriceSimple(item.subTotal) }}</td>
                  </tr>
                </tbody>
              </table>

              <div class="a5-summary-container">
                <div class="a5-amount-words">
                  <p><em>Bằng chữ: {{ amountInWords((checkoutOrder.totalAmount || 0) + getOrderShippingFee(checkoutOrder)) }}</em></p>
                </div>
                
                <div class="a5-summary-calc">
                  <div class="a5-calc-row">
                    <span>Tổng giá niêm yết:</span>
                    <span>{{ formatPrice(getReceiptOriginalSubtotal()) }}</span>
                  </div>
                  <div class="a5-calc-row text-success" v-if="getReceiptProductDiscount() > 0">
                    <span>Giảm trực tiếp sản phẩm:</span>
                    <span>-{{ formatPrice(getReceiptProductDiscount()) }}</span>
                  </div>
                  <div class="a5-calc-row">
                    <span>Tạm tính (sau giảm SP):</span>
                    <span>{{ formatPrice(receiptSubtotal) }}</span>
                  </div>
                  <div class="a5-calc-row text-success" v-if="getReceiptMemberDiscount() > 0">
                    <span>Giảm giá thành viên ({{ checkoutOrder.hangThanhVien }}):</span>
                    <span>-{{ formatPrice(getReceiptMemberDiscount()) }}</span>
                  </div>
                  <div class="a5-calc-row text-success" v-if="getReceiptVoucherDiscount() > 0">
                    <span>Giảm giá Voucher ({{ checkoutOrder.voucherCode || 'Mã ưu đãi' }}):</span>
                    <span>-{{ formatPrice(getReceiptVoucherDiscount()) }}</span>
                  </div>
                  <div class="a5-calc-row text-success" v-if="getReceiptManualDiscount() > 0">
                    <span>Giảm giá thủ công:</span>
                    <span>-{{ formatPrice(getReceiptManualDiscount()) }}</span>
                  </div>
                  <div class="a5-calc-row text-blue" v-if="getOrderShippingFee(checkoutOrder) > 0">
                    <span>Phí vận chuyển:</span>
                    <span>+{{ formatPrice(getOrderShippingFee(checkoutOrder)) }}</span>
                  </div>
                  <div class="a5-calc-row a5-total-row">
                    <span>Tổng thanh toán:</span>
                    <span>{{ formatPrice((checkoutOrder.totalAmount || 0) + getOrderShippingFee(checkoutOrder)) }}</span>
                  </div>
                  <template v-if="checkoutOrder.paymentMethod === 'Tiền mặt' || isOrderSplitPayment(checkoutOrder)">
                    <div class="a5-calc-row">
                      <span>Tiền khách đưa (TM):</span>
                      <span>{{ formatPrice(checkoutOrderCashGiven) }}</span>
                    </div>
                    <div class="a5-calc-row">
                      <span>Tiền thừa trả khách:</span>
                      <span>{{ formatPrice(checkoutOrderChangeAmount) }}</span>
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
                  <p class="sig-name">{{ checkoutOrder.staffName || 'Nhân viên quầy' }}</p>
                </div>
                <div class="sig-col">
                  <p class="sig-title"><strong>Đại diện cửa hàng</strong></p>
                  <p class="sig-sub">(Ký, đóng dấu)</p>
                </div>
              </div>
            </template>
          </div>
        </div>

        <div class="modal-footer-pos no-print-footer">
          <button @click="closeReceiptModal" class="btn-cancel-pos">Đóng / Đơn mới</button>
          <button @click="printReceipt" class="btn-print-receipt-pos">🖨️ In Hóa Đơn</button>
        </div>
      </div>
    </div>

    <!-- Real-time Promotion Toast Notification -->
    <Transition name="fade">
      <div v-if="showPromoToast" class="promo-rt-toast">
        <div class="toast-content-pos">
          <span class="toast-icon" style="display: inline-flex; align-items: center;">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
              <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2" />
            </svg>
          </span>
          <div class="toast-text-pos">
            <div class="toast-title font-bold text-sm">Cập nhật giảm giá</div>
            <div class="toast-desc text-xs mt-0.5">{{ promoToastMessage }}</div>
          </div>
        </div>
      </div>
    </Transition>

    <!-- No Sales Shift Block Overlay Modal -->
    <div v-if="showNoShiftModal" class="modal-overlay-pos" style="z-index: 99999; background: rgba(15, 23, 42, 0.85); backdrop-filter: blur(6px);">
      <div style="background: white; border-radius: 16px; padding: 2.5rem; max-width: 480px; width: 90%; text-align: center; box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25); border: 1px solid #e2e8f0; margin: auto;">
        <div style="width: 64px; height: 64px; background: #fee2e2; border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto 1.25rem;">
          <svg viewBox="0 0 24 24" width="32" height="32" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
            <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
          </svg>
        </div>
        <h3 style="font-size: 1.35rem; font-weight: 800; color: #0f172a; margin-bottom: 0.75rem;">YÊU CẦU MỞ CA BÁN HÀNG</h3>
        <p style="font-size: 0.92rem; color: #64748b; line-height: 1.6; margin-bottom: 1.75rem;">
          Hệ thống bán hàng POS yêu cầu <strong>Thu ngân</strong> hoặc <strong>Quản lý</strong> mở ca bán hàng và khai báo số tiền mặt có trong két trước khi thực hiện các giao dịch.
        </p>
        <div style="display: flex; gap: 0.75rem; justify-content: center;">
          <button @click="router.push('/admin/open-shift')" style="padding: 0.75rem 1.5rem; background: #2563eb; color: white; border: none; border-radius: 10px; font-weight: 700; font-size: 0.95rem; cursor: pointer; display: flex; align-items: center; gap: 0.5rem; transition: background 0.2s;">
            🚀 Mở ca bán hàng ngay
          </button>
        </div>
      </div>
    </div>

  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, onActivated, onUnmounted, computed, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import * as productService from '../services/productService';
import * as customerService from '../services/customerService';
import * as voucherService from '../services/voucherService';
import * as orderService from '../services/orderService';
import { usePosStore, createDefaultTab } from '../stores/pos';
import { useAuthStore } from '../stores/auth';

const route = useRoute();
const router = useRouter();
const posStore = usePosStore();
const authStore = useAuthStore();

const activeShift = ref(null);
const showNoShiftModal = ref(false);

async function checkActiveShift() {
  try {
    const res = await fetch(`/api/ca-lam-viec/hien-tai?idNhanVien=${authStore.user?.id || 1}`);
    if (res.ok && res.status !== 204) {
      const data = await res.json();
      if (data && data.trangThai === 1) {
        activeShift.value = data;
        showNoShiftModal.value = false;
        return true;
      }
    }
    activeShift.value = null;
    showNoShiftModal.value = true;
    return false;
  } catch (e) {
    console.error('Check active shift error in POS:', e);
    activeShift.value = null;
    showNoShiftModal.value = true;
    return false;
  }
}

onActivated(async () => {
  await checkActiveShift();
  if (productsList.value.length === 0) {
    fetchProducts();
    fetchCustomers();
    fetchVouchers();
  } else {
    fetchProducts(true);
    fetchCustomers(true);
    fetchVouchers(true);
  }
});

const posZoom = ref(1);

function decreaseZoom() {
  if (posZoom.value > 0.6) {
    posZoom.value = parseFloat((posZoom.value - 0.05).toFixed(2));
    localStorage.setItem('pos-zoom', posZoom.value.toString());
  }
}

function increaseZoom() {
  if (posZoom.value < 1.4) {
    posZoom.value = parseFloat((posZoom.value + 0.05).toFixed(2));
    localStorage.setItem('pos-zoom', posZoom.value.toString());
  }
}

function resetZoom() {
  const width = window.innerWidth;
  if (width <= 1280) {
    posZoom.value = 0.82;
  } else if (width <= 1440) {
    posZoom.value = 0.9;
  } else {
    posZoom.value = 1.0;
  }
  localStorage.setItem('pos-zoom', posZoom.value.toString());
}

// State variables
const productsList = ref([]);
const customerList = ref([]);
const brandList = ref([]);
const activeVouchers = ref([]);
const loadingProducts = ref(true);
const checkingOut = ref(false);

const productSearch = ref('');
const selectedBrand = ref(null);

// Barcode & Camera states
const barcodeInput = ref('');
const showCamera = ref(false);
const isHtml5QrcodeLoaded = ref(false);
let html5QrcodeScanner = null;
let lastScannedCode = '';
let scanCooldownTimer = null;

// Customer Auto-suggest search state
const customerQuery = ref('');
const showCustomerDropdown = ref(false);

// Active Selected Attributes on product cards
const selectedAttributes = ref({}); // productId -> { size: Number, color: String }

// Multi-tabs (Pending Bills) state
const activeTabId = computed({
  get: () => posStore.activeTabId,
  set: (val) => { posStore.activeTabId = val; }
});
const tabs = computed({
  get: () => posStore.tabs,
  set: (val) => { posStore.tabs = val; }
});

// MODAL states
const showAddCustomerModal = ref(false);
const showVoucherModal = ref(false);
const showVietQRModal = ref(false);
const showReceiptModal = ref(false);

// Real-time Promotion Notification State
const showPromoToast = ref(false);
const promoToastMessage = ref('');
function triggerPromoToast(msg) {
  promoToastMessage.value = msg;
  showPromoToast.value = true;
  setTimeout(() => {
    showPromoToast.value = false;
  }, 5000);
}
const receiptFormat = ref('k80'); // 'k80' or 'a5'

// Quick customer registration form state
const registeringCustomer = ref(false);
const newCustomerForm = ref({
  hoTen: '',
  soDienThoai: '',
  email: ''
});

// Checkout states
const checkoutOrder = ref(null);
const qrLoadError = ref(false);

async function syncReservationsWithDb() {
  const activeReservations = {};
  tabs.value.forEach(tab => {
    (tab.cart || []).forEach(item => {
      if (item.variantId) {
        activeReservations[item.variantId] = (activeReservations[item.variantId] || 0) + (item.quantity || 0);
      }
    });
  });
  try {
    await productService.syncPosReservations(activeReservations);
    console.log('[POS Sync] Resynced active reservations with DB successfully:', activeReservations);
  } catch (error) {
    console.error('[POS Sync] Failed to resync reservations:', error);
  }
}

let promoBcChannel = null;
let voucherBcChannel = null;
let adminDataBcChannel = null;
let productSseSource = null;
let voucherSseSource = null;
let customerDisplayBcChannel = null;
let customerDisplayWindowRef = null;

function openCustomerDisplayWindow() {
  const isPort5174 = window.location.port === '5174';
  const url = isPort5174 ? 'http://localhost:5175/' : (window.location.origin + '/customer-display');
  customerDisplayWindowRef = window.open(url, 'POS_Customer_Display', 'width=1280,height=800,menubar=no,toolbar=no,location=no,status=no');
  syncCustomerDisplay();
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

function getQrAmount(order) {
  if (!order) return 0;
  if (isOrderSplitPayment(order)) {
    return getOrderSplitTransfer(order);
  }
  return (order.totalAmount || 0) + getOrderShippingFee(order);
}

function getTabFinalTotal(tab) {
  if (!tab) return 0;
  const items = tab.cart || [];
  const cTotal = items.reduce((sum, item) => sum + (item.price || 0) * (item.quantity || 1), 0);
  const manualDisc = tab.billingForm?.discount || 0;
  
  let custRank = 'BRONZE';
  if (tab.customerType === 'member' && tab.selectedCustomerId && customerList.value) {
    const cust = customerList.value.find(c => c.id === tab.selectedCustomerId);
    if (cust && cust.hangThanhVien) {
      custRank = cust.hangThanhVien.toUpperCase();
    }
  }

  let vDisc = 0;
  const v = tab.billingForm?.appliedVoucher;
  if (v && cTotal >= (v.donToiThieu || 0) && isRankEligibleForVoucher(v.hangThanhVienApDung, custRank)) {
    if (v.loaiVoucher === 1) vDisc = v.giaTriGiam || 0;
    else {
      vDisc = cTotal * ((v.giaTriGiam || 0) / 100);
      if (v.giaTriGiamToiDa && vDisc > v.giaTriGiamToiDa) vDisc = v.giaTriGiamToiDa;
    }
    vDisc = Math.min(vDisc, cTotal);
  }

  let mDisc = 0;
  if (tab.customerType === 'member' && tab.selectedCustomerId && customerList.value) {
    const cust = customerList.value.find(c => c.id === tab.selectedCustomerId);
    if (cust && cust.hangThanhVien) {
      const rank = cust.hangThanhVien.toUpperCase();
      let rate = 0;
      if (rank === 'SILVER') rate = 0.02;
      else if (rank === 'GOLD') rate = 0.05;
      else if (rank === 'DIAMOND') rate = 0.10;
      mDisc = Math.round(cTotal * rate);
    }
  }

  const sFee = tab.shipping?.isDelivery ? (tab.shipping?.shippingFee || 0) : 0;
  return Math.max(0, cTotal - manualDisc - vDisc - mDisc) + sFee;
}

function syncCustomerDisplay(extraProps = {}) {
  try {
    if (!customerDisplayBcChannel) {
      customerDisplayBcChannel = new BroadcastChannel('pos_customer_display_channel');
    }

    const currentTab = tabs.value.find(t => t.id === activeTabId.value) || tabs.value[0];
    if (!currentTab) return;

    const cart = (currentTab.cart || []).map(item => {
      let img = item.image || item.hinhAnh || '';
      if (!img && productsList.value) {
        const prod = productsList.value.find(p => p.bienTheList && p.bienTheList.some(v => v.id === item.variantId));
        if (prod) {
          const varObj = prod.bienTheList.find(v => v.id === item.variantId);
          img = varObj?.hinhAnh || varObj?.anh || prod.hinhAnh || prod.anh || prod.hinhAnhUrl || '';
        }
      }
      return {
        id: item.id || item.variantId,
        variantId: item.variantId,
        name: item.name || item.tenSanPham || item.productName || 'Sản phẩm',
        sku: item.sku || item.maSku || '',
        size: item.size || item.kichCo || '',
        color: item.color || item.mauSac || '',
        price: item.price !== undefined ? item.price : (item.donGia !== undefined ? item.donGia : 0),
        originalPrice: item.originalPrice !== undefined ? item.originalPrice : (item.donGiaGoc !== undefined ? item.donGiaGoc : item.price),
        quantity: item.quantity || item.soLuong || 1,
        image: img,
        promoText: item.promoText || (item.originalPrice && item.price < item.originalPrice ? `Khuyến mãi: -${(item.originalPrice - item.price).toLocaleString('vi-VN')} đ` : '')
      };
    });

    let customerInfo = null;
    if (currentTab.selectedCustomerId && customerList.value) {
      customerInfo = customerList.value.find(c => c.id === currentTab.selectedCustomerId);
    } else if (currentTab.customer) {
      customerInfo = currentTab.customer;
    } else if (currentTab.billingForm && currentTab.billingForm.selectedCustomer) {
      customerInfo = currentTab.billingForm.selectedCustomer;
    } else if (currentTab.guestName || currentTab.guestPhone) {
      customerInfo = { hoTen: currentTab.guestName || 'Khách lẻ', soDienThoai: currentTab.guestPhone || '' };
    }

    const appliedVoucher = currentTab.billingForm?.appliedVoucher || 
      (currentTab.billingForm?.voucherCode ? { maVoucher: currentTab.billingForm.voucherCode } : null);

    const tabTotal = getTabFinalTotal(currentTab);
    const splitCash = currentTab.billingForm?.splitCashAmount || 0;

    const payload = {
      mode: (cart.length > 0) ? 'SHOPPING' : 'IDLE',
      tabName: currentTab.name || `Hóa đơn ${currentTab.id}`,
      tabId: currentTab.id,
      cart,
      customer: customerInfo,
      appliedVoucher,
      voucherCode: currentTab.billingForm?.voucherCode || '',
      paymentMethod: currentTab.billingForm?.phuongThucThanhToan || currentTab.billingForm?.paymentMethod || 'TIEN_MAT',
      splitCashAmount: splitCash,
      splitTransferAmount: Math.max(tabTotal - splitCash, 0),
      cashTendered: currentTab.customerCash || currentTab.billingForm?.tienKhachDua || 0,
      vietQrInfo: extraProps.vietQrInfo || (showVietQRModal.value ? {
        qrUrl: currentTab?.vietQrData?.qrUrl || `https://api.vietqr.io/image/970415-102873491823-O9wY3wD.jpg?amount=${getQrAmount(checkoutOrder.value)}&addInfo=${checkoutOrder.value?.orderCode || ''}`,
        bankName: 'VietinBank (ICB)',
        accountNo: '102873491823',
        accountName: 'SHOESHOP DATN',
        amount: getQrAmount(checkoutOrder.value),
        addInfo: checkoutOrder.value?.orderCode || `HD${Date.now().toString().slice(-6)}`
      } : null),
      isDelivery: !!currentTab.shipping?.isDelivery,
      shippingCarrier: currentTab.shipping?.shippingCarrier || 'GHTK',
      shippingFee: currentTab.shipping?.isDelivery ? (currentTab.shipping?.shippingFee || 0) : 0,
      deliveryAddress: currentTab.shipping?.fullAddress || '',
      successOrder: extraProps.successOrder || checkoutOrder.value,
      timestamp: Date.now(),
      ...extraProps
    };

    localStorage.setItem('pos_customer_display_state', JSON.stringify(payload));
    if (customerDisplayBcChannel) {
      try {
        const cleanPayload = JSON.parse(JSON.stringify(payload));
        customerDisplayBcChannel.postMessage(cleanPayload);
      } catch (e) {
        console.error('[POS] Sync Customer Display Error:', e);
      }
    }

    if (customerDisplayWindowRef && !customerDisplayWindowRef.closed) {
      try {
        customerDisplayWindowRef.postMessage({ type: 'POS_CUSTOMER_DISPLAY_UPDATE', payload }, '*');
      } catch (e) {}
    }

    const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';
    fetch(`${apiBaseUrl}/pos/customer-display/update`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    }).catch(() => {});
  } catch (err) {
    console.error('[POS] Sync Customer Display Error:', err);
  }
}

watch(
  [tabs, activeTabId, showVietQRModal, showReceiptModal],
  () => {
    syncCustomerDisplay();
  },
  { deep: true }
);

onMounted(async () => {
  await checkActiveShift();

  // Restore saved zoom or auto-detect based on screen size
  const saved = localStorage.getItem('pos-zoom');
  if (saved) {
    posZoom.value = parseFloat(saved);
  } else {
    resetZoom();
  }

  fetchProducts();
  fetchCustomers();
  await fetchVouchers();

  // Connect to backend SSE stream for real-time product updates
  try {
    const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';
    productSseSource = new EventSource(`${apiBaseUrl}/products/stream`);
    
    productSseSource.addEventListener('product-update', async (event) => {
      console.log('[POS] Product changed SSE received. Updating...');
      await fetchProducts();
      autoApplyBestVoucher();
      triggerPromoToast('Danh sách sản phẩm / chương trình giảm giá đã được thay đổi. Giá bán đã được cập nhật real-time.');
    });

    productSseSource.onerror = (err) => {
      console.error('[POS] Product SSE error:', err);
    };
  } catch (e) {
    console.error('[POS] Failed to init Product SSE:', e);
  }

  // Connect to backend SSE stream for real-time voucher updates
  try {
    const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';
    voucherSseSource = new EventSource(`${apiBaseUrl}/vouchers/stream`);
    
    voucherSseSource.addEventListener('voucher-update', async (event) => {
      console.log('[POS] Voucher changed SSE received. Updating...');
      await fetchVouchers();
      autoApplyBestVoucher();
    });

    voucherSseSource.onerror = (err) => {
      console.error('[POS] Voucher SSE error:', err);
    };
  } catch (e) {
    console.error('[POS] Failed to init Voucher SSE:', e);
  }

  // Khởi tạo lastQuantity cho các sản phẩm trong các tab hóa đơn nếu chưa có
  tabs.value.forEach(tab => {
    (tab.cart || []).forEach(item => {
      if (item.lastQuantity === undefined) {
        item.lastQuantity = item.quantity;
      }
    });
  });

  // Re-index tab names sequentially on load
  reindexTabNames();

  // Auto apply the best eligible voucher
  autoApplyBestVoucher();

  // Listen to promotion changes in real-time
  try {
    promoBcChannel = new BroadcastChannel('promotion_channel');
    promoBcChannel.onmessage = async (event) => {
      if (event.data && event.data.type === 'PROMOTION_CHANGED') {
        console.log('[POS] Promotion changed broadcast received. Refreshing product prices...');
        
        // 1. Fetch updated products from backend (which will compute the new promo prices and update cart item prices)
        await fetchProducts();
        
        // 2. Re-evaluate best eligible voucher since cart subtotal changed!
        autoApplyBestVoucher();

        // 3. Trigger visual toast notification
        triggerPromoToast('Chương trình giảm giá sản phẩm đã được thay đổi. Hệ thống đã tự động cập nhật lại giá tiền trong giỏ hàng.');
      }
    };
  } catch (err) {
    console.error('Lỗi khi thiết lập BroadcastChannel cho POS:', err);
  }

  // Listen to voucher changes in real-time
  try {
    voucherBcChannel = new BroadcastChannel('voucher_channel');
    voucherBcChannel.onmessage = async (event) => {
      if (event.data && event.data.type === 'VOUCHER_CHANGED') {
        console.log('[POS] Voucher changed broadcast received. Refreshing active vouchers list...');
        
        // 1. Fetch updated vouchers from database
        await fetchVouchers();
        
        // 2. Scan all open tabs to check if their applied vouchers are still valid
        tabs.value.forEach(tab => {
          if (tab.billingForm && tab.billingForm.appliedVoucher) {
            const currentVoucher = tab.billingForm.appliedVoucher;
            const found = activeVouchers.value.find(v => v.id === currentVoucher.id || v.maVoucher.toUpperCase() === currentVoucher.maVoucher.toUpperCase());
            
            if (!found) {
              // Voucher was deleted, deactivated, or is no longer eligible (e.g. quantity is 0 or expired)
              tab.billingForm.appliedVoucher = null;
              tab.billingForm.voucherCode = '';
              if (tab.id === activeTabId.value) {
                alert(`🎟️ Voucher "${currentVoucher.maVoucher}" không còn khả dụng hoặc đã bị thay đổi trạng thái và đã được tự động gỡ bỏ khỏi đơn hàng.`);
              }
            } else {
              // Update voucher properties in the tab (e.g., in case cash value or conditions were edited)
              tab.billingForm.appliedVoucher = found;
              tab.billingForm.voucherCode = found.maVoucher;
              
              // Verify if the cart total still satisfies the minimum purchase requirement
              if (tab.cart) {
                const subtotal = tab.cart.reduce((sum, item) => sum + item.price * item.quantity, 0);
                if (subtotal < found.donToiThieu) {
                  tab.billingForm.appliedVoucher = null;
                  tab.billingForm.voucherCode = '';
                  if (tab.id === activeTabId.value) {
                    alert(`🎟️ Voucher "${found.maVoucher}" đòi hỏi đơn tối thiểu ${found.donToiThieu.toLocaleString()}đ. Giá trị đơn hiện tại không đủ điều kiện, voucher đã bị tự động gỡ bỏ.`);
                  }
                }
              }
            }
          }
        });

        // 3. Re-evaluate best eligible voucher if no manual override
        if (!isVoucherManuallyApplied.value) {
          autoApplyBestVoucher();
        }

        // 4. Trigger visual toast notification
        triggerPromoToast('Chương trình mã giảm giá (voucher) đã được thay đổi. Hệ thống đã tự động cập nhật lại danh sách voucher.');
      }
    };
  } catch (err) {
    console.error('Lỗi khi thiết lập BroadcastChannel cho Voucher POS:', err);
  }

  try {
    adminDataBcChannel = new BroadcastChannel('admin_data_channel');
    adminDataBcChannel.onmessage = async (event) => {
      if (event.data.type === 'CUSTOMER_UPDATED' || event.data.type === 'ORDER_UPDATED' || event.data.type === 'INVOICE_UPDATED') {
        console.log('[POS] Data changed broadcast received. Refreshing...');
        await fetchCustomers();
        await fetchProducts();
        customerAddressBookVersion.value++;
      }
    };
  } catch (err) {
    console.error('Lỗi khi thiết lập BroadcastChannel cho Admin Data POS:', err);
  }

  // Đồng bộ tồn kho tạm giữ với CSDL thực tế để dọn dẹp rác/rò rỉ kho ảo
  await syncReservationsWithDb();
  
  if (route.query.sku) {
    productSearch.value = route.query.sku;
  }
  if (route.query.voucherCode) {
    const code = route.query.voucherCode.trim().toUpperCase();
    const voucher = activeVouchers.value.find(v => v.maVoucher.toUpperCase() === code);
    if (voucher) {
      billingForm.value.appliedVoucher = voucher;
      billingForm.value.voucherCode = voucher.maVoucher;
    }
  }

  // Load html5-qrcode dynamically
  const script = document.createElement('script');
  script.src = 'https://unpkg.com/html5-qrcode';
  script.onload = () => {
    isHtml5QrcodeLoaded.value = true;
  };
  document.head.appendChild(script);

  // Fetch Open API Provinces and sync active tab wards
  await fetchProvinces();
  await syncWardsForActiveTab();

  // Register global keydown listener and initial display sync
  syncCustomerDisplay();
  displayHeartbeatTimer = setInterval(syncCustomerDisplay, 2500);
  window.addEventListener('keydown', handleGlobalKeydown);
});

let displayHeartbeatTimer = null;

onUnmounted(() => {
  if (displayHeartbeatTimer) clearInterval(displayHeartbeatTimer);
  window.removeEventListener('keydown', handleGlobalKeydown);
  stopCamera();
  if (promoBcChannel) {
    promoBcChannel.close();
  }
  if (voucherBcChannel) {
    voucherBcChannel.close();
  }
  if (adminDataBcChannel) {
    adminDataBcChannel.close();
  }
  if (productSseSource) {
    productSseSource.close();
  }
  if (voucherSseSource) {
    voucherSseSource.close();
  }
});

function handleGlobalKeydown(e) {
  if (e.key === 'F2') {
    e.preventDefault();
    const el = document.getElementById('barcode-scanner-input');
    if (el) {
      el.focus();
    }
    return;
  }

  // If focused on an input, textarea, select or contenteditable, do not redirect
  const active = document.activeElement;
  if (active && (
    active.tagName === 'INPUT' || 
    active.tagName === 'TEXTAREA' || 
    active.tagName === 'SELECT' || 
    active.hasAttribute('contenteditable')
  )) {
    return;
  }

  // Intercept keyboard/scanner keys when not in an input box
  // Barcode characters are usually letters, numbers, and symbols like '-'
  if (e.key.length === 1 && /^[a-zA-Z0-9\-_\.\/:]$/.test(e.key)) {
    const el = document.getElementById('barcode-scanner-input');
    if (el) {
      e.preventDefault();
      // Pre-fill the first key, then focus to let the scanner type the rest naturally
      barcodeInput.value = e.key;
      el.focus();
    }
  }
}

// Watch active tab changes to sync the Customer Query string input
watch(activeTabId, () => {
  syncCustomerQueryString();
});

function syncCustomerQueryString() {
  if (selectedCustomerId.value) {
    const cust = customerList.value.find(c => c.id === selectedCustomerId.value);
    if (cust) {
      customerQuery.value = `${cust.hoTen} (${cust.soDienThoai || 'Không SĐT'})`;
      return;
    }
  }
  customerQuery.value = '';
}

function populateCartOriginalPrices() {
  if (!productsList.value || productsList.value.length === 0) return;
  tabs.value.forEach(tab => {
    let cartChanged = false;
    (tab.cart || []).forEach(item => {
      let foundVariant = null;
      for (const p of productsList.value) {
        const v = (p.bienTheList || []).find(x => x.id === item.variantId);
        if (v) {
          foundVariant = v;
          break;
        }
      }
      if (foundVariant) {
        // Heal both unit selling price and retail list price to align cart with active database promotion state
        const targetPrice = foundVariant.giaBan;
        const targetOrigPrice = foundVariant.giaNiemYet || foundVariant.giaBan;
        
        if (item.price !== targetPrice || item.originalPrice !== targetOrigPrice) {
          item.price = targetPrice;
          item.originalPrice = targetOrigPrice;
          cartChanged = true;
        }
      }
    });
    if (cartChanged) {
      tab.cart = [...tab.cart]; // Force Vue reactivity for calculated computed totals
    }
  });
}

// Fetch active products and extract brands
async function fetchProducts() {
  loadingProducts.value = true;
  try {
    // Append unique timestamp _t parameter to completely bypass browser caching of product catalog
    const response = await productService.getProducts({ page: 0, size: 1000, status: 1, _t: Date.now() });
    const content = response.value ? response.value.content : (response.data ? response.data.content : []);
    productsList.value = content;
    
    // Auto-heal originalPrice and price properties for cart items
    populateCartOriginalPrices();
    
    // Extract unique brands list
    const brands = new Set();
    content.forEach(p => {
      if (p.tenThuongHieu) brands.add(p.tenThuongHieu);
    });
    brandList.value = Array.from(brands).map((name, i) => ({ id: i, name }));
  } catch (error) {
    console.error('Lỗi khi tải danh sách sản phẩm:', error);
  } finally {
    loadingProducts.value = false;
  }
}

// Fetch active customer database
async function fetchCustomers() {
  try {
    const response = await customerService.getCustomers({ page: 0, size: 1000, active: true });
    customerList.value = response.value ? response.value.content : (response.data ? response.data.content : []);
    syncCustomerQueryString();
  } catch (error) {
    console.error('Lỗi khi tải danh sách khách hàng:', error);
  }
}

// Fetch active vouchers database
async function fetchVouchers() {
  try {
    const response = await voucherService.getVouchers({ page: 0, size: 1000, status: 1, _t: Date.now() });
    const rawVouchers = response.value ? response.value.content : (response.data ? response.data.content : []);
    
    // Filter out:
    // 1. Vouchers with no remaining uses (soLuong <= 0)
    // 2. Vouchers that have expired (ngayKetThuc < now)
    // 3. Vouchers that haven't started yet (ngayBatDau > now)
    const now = new Date();
    activeVouchers.value = rawVouchers.filter(v => {
      const start = new Date(v.ngayBatDau);
      const end = new Date(v.ngayKetThuc);
      return v.soLuong > 0 && start <= now && end >= now;
    });
  } catch (error) {
    console.error('Lỗi khi tải danh sách voucher:', error);
  }
}

// Group products and filter in left panel
const filteredProducts = computed(() => {
  let list = productsList.value;
  
  if (selectedBrand.value) {
    list = list.filter(p => p.tenThuongHieu === selectedBrand.value);
  }
  
  if (productSearch.value) {
    const kw = productSearch.value.toLowerCase();
    list = list.filter(p => 
      p.tenSanPham.toLowerCase().includes(kw) || 
      (p.bienTheList || []).some(v => v.maSku.toLowerCase().includes(kw))
    );
  }
  
  return list;
});

// Reactively point to active tab references to preserve simple code
const activeTab = computed(() => {
  return tabs.value.find(t => t.id === activeTabId.value) || tabs.value[0];
});

const cart = computed({
  get: () => activeTab.value.cart,
  set: (val) => { activeTab.value.cart = val; }
});

const selectedCustomerId = computed({
  get: () => activeTab.value.selectedCustomerId,
  set: (val) => { activeTab.value.selectedCustomerId = val; }
});

const customerCash = computed({
  get: () => activeTab.value.customerCash,
  set: (val) => { activeTab.value.customerCash = val; }
});

const billingForm = computed({
  get: () => activeTab.value.billingForm,
  set: (val) => { activeTab.value.billingForm = val; }
});

const splitCashAmount = computed({
  get: () => {
    if (billingForm.value.splitCashAmount === undefined || billingForm.value.splitCashAmount === null) {
      return Math.floor(finalTotal.value / 2);
    }
    return billingForm.value.splitCashAmount;
  },
  set: (val) => {
    const num = Number(val);
    billingForm.value.splitCashAmount = isNaN(num) ? 0 : Math.max(0, Math.min(num, finalTotal.value));
  }
});

const splitTransferAmount = computed(() => {
  return Math.max(finalTotal.value - (splitCashAmount.value || 0), 0);
});

const isSplitPayment = computed(() => billingForm.value.paymentMethod === 'Kết hợp (Tiền mặt + Chuyển khoản)');

function setSplitCash(val) {
  splitCashAmount.value = Math.max(0, Math.min(val, finalTotal.value));
  customerCash.value = splitCashAmount.value;
  syncCustomerDisplay();
}

function handleSplitCashInput() {
  customerCash.value = splitCashAmount.value;
  syncCustomerDisplay();
}

const customerType = computed({
  get: () => activeTab.value.customerType || 'guest',
  set: (val) => { activeTab.value.customerType = val; }
});

const guestName = computed({
  get: () => activeTab.value.guestName || '',
  set: (val) => { activeTab.value.guestName = val; }
});

const guestPhone = computed({
  get: () => activeTab.value.guestPhone || '',
  set: (val) => { activeTab.value.guestPhone = val; }
});

const shipping = computed({
  get: () => {
    if (!activeTab.value.shipping) {
      activeTab.value.shipping = createDefaultTab().shipping;
    }
    return activeTab.value.shipping;
  },
  set: (val) => { activeTab.value.shipping = val; }
});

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

const provinces = ref([...VIETNAM_63_PROVINCES]);
const wards = ref([]);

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
  shipping.value.selectedWard = null;
  updateFullAddress();
  recalculateShipping();

  if (!shipping.value.selectedProvince) return;

  try {
    wards.value = await fetchWardsForProvince(shipping.value.selectedProvince);
  } catch (err) {
    console.error('Lỗi tải danh mục Xã/Phường:', err);
  }
}

function handleWardChange() {
  updateFullAddress();
}

function updateFullAddress() {
  const parts = [];
  if (shipping.value.streetAddress && shipping.value.streetAddress.trim()) parts.push(shipping.value.streetAddress.trim());
  if (shipping.value.selectedWard) parts.push(shipping.value.selectedWard.name);
  if (shipping.value.selectedProvince) parts.push(shipping.value.selectedProvince.name);
  shipping.value.fullAddress = parts.join(', ');
}

function getCarrierOriginalFee(carrier) {
  if (!shipping.value?.selectedProvince) {
    return carrier === 'GHN' ? 40000 : 35000;
  }

  const pName = shipping.value.selectedProvince.name || '';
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
  if (shipping.value.shippingCarrier === 'OTHER') {
    if (shipping.value.shippingFee === undefined || shipping.value.shippingFee === null) {
      shipping.value.shippingFee = 0;
    }
    return;
  }

  if (cartTotal.value > 500000) {
    shipping.value.shippingFee = 0;
    return;
  }

  shipping.value.shippingFee = getCarrierOriginalFee(shipping.value.shippingCarrier);
}

async function syncWardsForActiveTab() {
  if (shipping.value && shipping.value.selectedProvince) {
    try {
      const res = await fetch(`https://provinces.open-api.vn/api/v2/p/${shipping.value.selectedProvince.code}?depth=2`);
      const data = await res.json();
      wards.value = data.wards || [];
    } catch (e) {
      wards.value = [];
    }
  } else {
    wards.value = [];
  }
}

const showPosAddressModal = ref(false);
const posModalWards = ref([]);
const posNewAddrForm = ref({
  receiverName: '',
  receiverPhone: '',
  province: '',
  ward: '',
  street: '',
  isDefault: false
});
const customerAddressBookVersion = ref(0);

function cleanProvinceName(name) {
  if (!name) return '';
  return name
    .replace(/^(Thành phố|Tỉnh|TP\.|TP)\s+/i, '')
    .trim()
    .toLowerCase();
}

function matchProvince(rawAddr, provincesList) {
  if (!rawAddr || !provincesList || provincesList.length === 0) return null;
  const cleanAddr = rawAddr.toLowerCase();
  
  if (cleanAddr.includes('hồ chí minh') || cleanAddr.includes('hcm') || cleanAddr.includes('sài gòn') || cleanAddr.includes('saigon')) {
    const hcm = provincesList.find(p => cleanProvinceName(p.name).includes('hồ chí minh'));
    if (hcm) return hcm;
  }
  if (cleanAddr.includes('hà nội') || cleanAddr.includes('ha noi')) {
    const hn = provincesList.find(p => cleanProvinceName(p.name).includes('hà nội'));
    if (hn) return hn;
  }
  if (cleanAddr.includes('đà nẵng') || cleanAddr.includes('da nang')) {
    const dn = provincesList.find(p => cleanProvinceName(p.name).includes('đà nẵng'));
    if (dn) return dn;
  }
  if (cleanAddr.includes('hải phòng') || cleanAddr.includes('hai phong')) {
    const hp = provincesList.find(p => cleanProvinceName(p.name).includes('hải phòng'));
    if (hp) return hp;
  }
  if (cleanAddr.includes('cần thơ') || cleanAddr.includes('can tho')) {
    const ct = provincesList.find(p => cleanProvinceName(p.name).includes('cần thơ'));
    if (ct) return ct;
  }

  const sorted = [...provincesList].sort((a, b) => cleanProvinceName(b.name).length - cleanProvinceName(a.name).length);
  for (const p of sorted) {
    const cName = cleanProvinceName(p.name);
    if (cName && cleanAddr.includes(cName)) {
      return p;
    }
  }
  return null;
}

function cleanWardName(name) {
  if (!name) return '';
  return name
    .replace(/^(Phường|Xã|Thị trấn|TT\.|P\.|X\.)\s+/i, '')
    .trim()
    .toLowerCase();
}

function matchWard(rawAddr, wardsList) {
  if (!rawAddr || !wardsList || wardsList.length === 0) return null;
  const cleanAddr = rawAddr.toLowerCase();

  const sorted = [...wardsList].sort((a, b) => b.name.length - a.name.length);
  for (const w of sorted) {
    const cName = cleanWardName(w.name);
    if (cName && (cleanAddr.includes(w.name.toLowerCase()) || cleanAddr.includes(cName))) {
      return w;
    }
  }
  return null;
}

function extractStreetAddress(rawAddr, matchedProvince, matchedWard) {
  if (!rawAddr) return '';
  let cleaned = rawAddr.replace(/\s*\([^)]*(?:vận chuyển|phí|shipping)[^)]*\)/gi, '').trim();
  const parts = cleaned.split(',').map(s => s.trim()).filter(Boolean);
  if (parts.length <= 1) return cleaned;

  const filtered = parts.filter(part => {
    const pLow = part.toLowerCase();
    if (matchedProvince && pLow.includes(cleanProvinceName(matchedProvince.name))) return false;
    if (matchedWard && (pLow.includes(matchedWard.name.toLowerCase()) || pLow.includes(cleanWardName(matchedWard.name)))) return false;
    if (/^(quận|huyện|thị xã|tp|thành phố)\s+/i.test(part)) return false;
    return true;
  });

  return filtered.join(', ') || parts[0] || '';
}

// Find active customer object details
const activeCustomer = computed(() => {
  return customerList.value.find(c => c.id === selectedCustomerId.value) || null;
});

const activeCustomerAddresses = computed(() => {
  const _ver = customerAddressBookVersion.value;
  if (!activeCustomer.value) return [];
  const cust = activeCustomer.value;
  const list = [];
  
  if (cust.danhSachDiaChi && Array.isArray(cust.danhSachDiaChi) && cust.danhSachDiaChi.length > 0) {
    return cust.danhSachDiaChi.map(a => ({
      id: a.id,
      label: a.label || a.tenGoiNho || 'Nhà riêng',
      receiverName: a.receiverName || a.tenNguoiNhan || cust.hoTen,
      receiverPhone: a.receiverPhone || a.soDienThoaiNhan || cust.soDienThoai,
      province: a.tinhThanhPho,
      district: a.quanHuyen,
      ward: a.phuongXa,
      street: a.diaChiChiTiet,
      fullAddress: a.fullAddress || a.diaChiDayDu,
      isDefault: a.isDefault || a.laMacDinh
    }));
  }

  const saved = localStorage.getItem(`cust_addrs_${cust.id}`);
  if (saved) {
    try {
      const parsed = JSON.parse(saved);
      if (Array.isArray(parsed) && parsed.length > 0) {
        list.push(...parsed);
      }
    } catch (e) {}
  }

  if (cust.diaChiMacDinh && cust.diaChiMacDinh !== 'Chưa cập nhật địa chỉ') {
    const exists = list.some(a => a.fullAddress === cust.diaChiMacDinh || a.fullAddress.includes(cust.diaChiMacDinh));
    if (!exists) {
      list.push({
        receiverName: cust.hoTen,
        receiverPhone: cust.soDienThoai || '',
        fullAddress: cust.diaChiMacDinh,
        isDefault: list.length === 0
      });
    }
  }

  return list;
});

async function applyCustomerAddress(addr) {
  if (!addr) return;
  if (provinces.value.length === 0) {
    await fetchProvinces();
  }

  shipping.value.receiverName = addr.receiverName || activeCustomer.value?.hoTen || '';
  shipping.value.receiverPhone = addr.receiverPhone || activeCustomer.value?.soDienThoai || '';
  shipping.value.receiverEmail = activeCustomer.value?.email || '';

  const matchedProvince = addr.province 
    ? (provinces.value.find(p => p.name === addr.province || cleanProvinceName(p.name) === cleanProvinceName(addr.province)) || matchProvince(addr.province, provinces.value))
    : matchProvince(addr.fullAddress, provinces.value);

  if (matchedProvince) {
    const exactP = provinces.value.find(p => p.code === matchedProvince.code || p.name === matchedProvince.name || cleanProvinceName(p.name) === cleanProvinceName(matchedProvince.name)) || matchedProvince;
    shipping.value.selectedProvince = exactP;

    try {
      wards.value = await fetchWardsForProvince(exactP);
      
      let matchedWard = addr.ward
        ? (wards.value.find(w => w.name === addr.ward || cleanWardName(w.name) === cleanWardName(addr.ward)) || matchWard(addr.ward, wards.value))
        : matchWard(addr.fullAddress, wards.value);

      if (!matchedWard && (addr.ward || addr.phuongXa)) {
        const wardName = addr.ward || addr.phuongXa;
        matchedWard = { code: 'custom_' + Date.now(), name: wardName };
        wards.value.unshift(matchedWard);
      } else if (!matchedWard && addr.fullAddress) {
        const parts = addr.fullAddress.split(',').map(s => s.trim()).filter(Boolean);
        for (const part of parts) {
          if (/^(phường|xã|thị trấn|p\.|x\.|tt\.)\s+/i.test(part)) {
            matchedWard = { code: 'custom_' + Date.now(), name: part };
            wards.value.unshift(matchedWard);
            break;
          }
        }
      }

      if (matchedWard) {
        const exactW = wards.value.find(w => w.code === matchedWard.code || w.name === matchedWard.name || cleanWardName(w.name) === cleanWardName(matchedWard.name)) || matchedWard;
        shipping.value.selectedWard = exactW;
      } else {
        shipping.value.selectedWard = null;
      }
    } catch (e) {
      console.error('Lỗi tải danh mục Xã/Phường:', e);
      wards.value = [];
      if (addr.ward || addr.phuongXa) {
        const customW = { code: 'custom_err', name: addr.ward || addr.phuongXa };
        wards.value = [customW];
        shipping.value.selectedWard = customW;
      } else {
        shipping.value.selectedWard = null;
      }
    }

    shipping.value.streetAddress = addr.street || extractStreetAddress(addr.fullAddress, exactP, shipping.value.selectedWard);
  } else {
    shipping.value.selectedProvince = null;
    shipping.value.selectedWard = null;
    shipping.value.streetAddress = addr.street || addr.fullAddress || '';
  }

  if (addr.fullAddress) {
    shipping.value.fullAddress = addr.fullAddress;
  } else {
    updateFullAddress();
  }

  recalculateShipping();
  syncCustomerDisplay();
}

async function fillCustomerDeliveryInfo() {
  if (customerType.value === 'member' && activeCustomer.value) {
    const addrs = activeCustomerAddresses.value;
    if (addrs.length > 0) {
      const defaultAddr = addrs.find(a => a.isDefault) || addrs[0];
      await applyCustomerAddress(defaultAddr);
    } else {
      shipping.value.receiverName = activeCustomer.value.hoTen || '';
      shipping.value.receiverPhone = activeCustomer.value.soDienThoai || '';
      shipping.value.receiverEmail = activeCustomer.value.email || '';
      if (activeCustomer.value.diaChiMacDinh && activeCustomer.value.diaChiMacDinh !== 'Chưa cập nhật địa chỉ') {
        await applyCustomerAddress({ fullAddress: activeCustomer.value.diaChiMacDinh, isDefault: true });
      }
    }
  } else {
    if (guestName.value) shipping.value.receiverName = guestName.value;
    if (guestPhone.value) shipping.value.receiverPhone = guestPhone.value;
  }
}

function isAddressActive(addr) {
  if (!addr) return false;
  if (shipping.value.fullAddress && addr.fullAddress && shipping.value.fullAddress.trim() === addr.fullAddress.trim()) {
    return true;
  }
  if (addr.street && shipping.value.streetAddress && addr.street.trim() === shipping.value.streetAddress.trim()) {
    return true;
  }
  return false;
}

function openPosAddressBookModal() {
  if (!activeCustomer.value) return;
  posNewAddrForm.value = {
    receiverName: activeCustomer.value.hoTen || '',
    receiverPhone: activeCustomer.value.soDienThoai || '',
    province: shipping.value.selectedProvince?.name || '',
    ward: shipping.value.selectedWard?.name || '',
    street: shipping.value.streetAddress || '',
    isDefault: activeCustomerAddresses.value.length === 0
  };
  if (posNewAddrForm.value.province) {
    handlePosModalProvinceChange();
  }
  showPosAddressModal.value = true;
}

async function handlePosModalProvinceChange() {
  posModalWards.value = [];
  if (!posNewAddrForm.value.province) return;
  const pObj = provinces.value.find(p => p.name === posNewAddrForm.value.province || cleanProvinceName(p.name) === cleanProvinceName(posNewAddrForm.value.province));
  if (pObj) {
    try {
      const res = await fetch(`https://provinces.open-api.vn/api/v2/p/${pObj.code}?depth=2`);
      const data = await res.json();
      posModalWards.value = data.wards || [];
    } catch (e) {
      posModalWards.value = [];
    }
  }
}

async function saveNewPosAddress() {
  if (!activeCustomer.value) return;
  if (!posNewAddrForm.value.street.trim() || !posNewAddrForm.value.province) {
    alert('Vui lòng chọn Tỉnh/TP và nhập Số nhà, tên đường.');
    return;
  }

  const pName = posNewAddrForm.value.province;
  const wName = posNewAddrForm.value.ward || '';
  const street = posNewAddrForm.value.street.trim();
  const full = [street, wName, pName].filter(Boolean).join(', ');

  const payload = {
    tenNguoiNhan: posNewAddrForm.value.receiverName.trim() || activeCustomer.value.hoTen,
    soDienThoaiNhan: posNewAddrForm.value.receiverPhone.trim() || activeCustomer.value.soDienThoai,
    tinhThanhPho: pName,
    phuongXa: wName,
    diaChiChiTiet: street,
    diaChiDayDu: full,
    tenGoiNho: 'Nhà riêng',
    laMacDinh: posNewAddrForm.value.isDefault || activeCustomerAddresses.value.length === 0
  };

  try {
    const res = await customerService.createCustomerAddress(activeCustomer.value.id, payload);
    const created = res.data || res.value || res;
    
    // Refresh addresses
    const addrRes = await customerService.getCustomerAddresses(activeCustomer.value.id);
    activeCustomer.value.danhSachDiaChi = addrRes.data || addrRes.value || addrRes || [];
    customerAddressBookVersion.value++;

    applyCustomerAddress(created || payload);
    alert('Đã thêm địa chỉ vào sổ địa chỉ của khách hàng!');
  } catch (err) {
    console.error('Lỗi lưu địa chỉ POS:', err);
    alert('Không thể lưu địa chỉ lên máy chủ.');
  }
}

async function setCustomerDefaultAddress(idxOrAddr) {
  if (!activeCustomer.value) return;
  const addr = typeof idxOrAddr === 'object' ? idxOrAddr : activeCustomerAddresses.value[idxOrAddr];
  if (!addr || !addr.id) return;
  try {
    await customerService.setDefaultCustomerAddress(activeCustomer.value.id, addr.id);
    const addrRes = await customerService.getCustomerAddresses(activeCustomer.value.id);
    activeCustomer.value.danhSachDiaChi = addrRes.data || addrRes.value || addrRes || [];
    customerAddressBookVersion.value++;
  } catch (err) {
    console.error('Lỗi đặt địa chỉ mặc định POS:', err);
  }
}

async function deleteCustomerAddress(idxOrAddr) {
  if (!activeCustomer.value) return;
  if (!confirm('Bạn có chắc muốn xóa địa chỉ này khỏi sổ địa chỉ của khách hàng?')) return;
  const addr = typeof idxOrAddr === 'object' ? idxOrAddr : activeCustomerAddresses.value[idxOrAddr];
  if (!addr || !addr.id) return;
  try {
    await customerService.deleteCustomerAddress(activeCustomer.value.id, addr.id);
    const addrRes = await customerService.getCustomerAddresses(activeCustomer.value.id);
    activeCustomer.value.danhSachDiaChi = addrRes.data || addrRes.value || addrRes || [];
    customerAddressBookVersion.value++;
  } catch (err) {
    console.error('Lỗi xóa địa chỉ POS:', err);
  }
}

async function saveCurrentAddressToBook() {
  if (!activeCustomer.value) {
    alert('Vui lòng chọn khách hàng thành viên để lưu sổ địa chỉ.');
    return;
  }
  if (!shipping.value.streetAddress || !shipping.value.selectedProvince) {
    alert('Vui lòng chọn Tỉnh/Thành phố và nhập Số nhà, tên đường trước khi lưu.');
    return;
  }

  const pName = shipping.value.selectedProvince.name;
  const wName = shipping.value.selectedWard?.name || '';
  const street = shipping.value.streetAddress.trim();
  const full = shipping.value.fullAddress;

  const payload = {
    tenNguoiNhan: shipping.value.receiverName.trim() || activeCustomer.value.hoTen,
    soDienThoaiNhan: shipping.value.receiverPhone.trim() || activeCustomer.value.soDienThoai,
    tinhThanhPho: pName,
    phuongXa: wName,
    diaChiChiTiet: street,
    diaChiDayDu: full,
    tenGoiNho: 'Nhà riêng',
    laMacDinh: activeCustomerAddresses.value.length === 0
  };

  try {
    await customerService.createCustomerAddress(activeCustomer.value.id, payload);
    const addrRes = await customerService.getCustomerAddresses(activeCustomer.value.id);
    activeCustomer.value.danhSachDiaChi = addrRes.data || addrRes.value || addrRes || [];
    customerAddressBookVersion.value++;
    alert(`🎉 Đã lưu địa chỉ vào sổ địa chỉ của "${activeCustomer.value.hoTen}"!`);
  } catch (err) {
    console.error('Lỗi lưu địa chỉ POS:', err);
    alert('Không thể lưu địa chỉ lên máy chủ.');
  }
}

async function enableDeliveryMode() {
  shipping.value.isDelivery = true;
  await fillCustomerDeliveryInfo();
  recalculateShipping();
  syncCustomerDisplay();
}

// Filter customer autocomplete
const filteredCustomersList = computed(() => {
  if (!customerQuery.value) return customerList.value.slice(0, 10);
  const kw = customerQuery.value.toLowerCase();
  return customerList.value.filter(c => 
    c.hoTen.toLowerCase().includes(kw) || 
    (c.soDienThoai && c.soDienThoai.includes(kw))
  );
});

// Attribute managers for product selector cards
function getAvailableSizes(product) {
  const sizes = new Set();
  (product.bienTheList || []).forEach(v => {
    sizes.add(v.giaTriKichCo || 40);
  });
  return Array.from(sizes).sort((a, b) => a - b);
}

function getAvailableColors(product) {
  const colors = new Set();
  (product.bienTheList || []).forEach(v => {
    colors.add(v.tenMauSac || 'Trắng');
  });
  return Array.from(colors);
}

function getActiveAttribute(productId, type, product) {
  const selection = selectedAttributes.value[productId];
  if (!selection) {
    // Default select first available variant details
    if (product.bienTheList && product.bienTheList.length > 0) {
      const first = product.bienTheList[0];
      selectedAttributes.value[productId] = {
        size: first.giaTriKichCo || 40,
        color: first.tenMauSac || 'Trắng'
      };
      return selectedAttributes.value[productId][type];
    }
    return null;
  }
  return selection[type];
}

function selectAttribute(productId, type, value) {
  if (!selectedAttributes.value[productId]) {
    selectedAttributes.value[productId] = { size: 40, color: 'Trắng' };
  }
  selectedAttributes.value[productId][type] = value;
}

// Find selected variant matching active card dropdown sizes/colors
function getSelectedVariant(product) {
  const selection = selectedAttributes.value[product.id];
  if (!selection) {
    if (product.bienTheList && product.bienTheList.length > 0) {
      const first = product.bienTheList[0];
      selectedAttributes.value[product.id] = {
        size: first.giaTriKichCo || 40,
        color: first.tenMauSac || 'Trắng'
      };
      return first;
    }
    return null;
  }
  return (product.bienTheList || []).find(
    v => (v.giaTriKichCo || 40) === selection.size && (v.tenMauSac || 'Trắng') === selection.color
  ) || (product.bienTheList && product.bienTheList[0]) || null;
}

// Helper to adjust stock in backend & local productsList reactively
async function adjustStockInDb(variantId, change) {
  try {
    await productService.adjustStock(variantId, change);
    // Update local productsList stock reactively
    for (const p of productsList.value) {
      const v = (p.bienTheList || []).find(x => x.id === variantId);
      if (v) {
        v.soLuongTon += change;
        // Also sync item.stock if it exists in any cart tab
        tabs.value.forEach(tab => {
          const item = (tab.cart || []).find(x => x.variantId === variantId);
          if (item) {
            item.stock = v.soLuongTon;
          }
        });
        break;
      }
    }
    return true;
  } catch (error) {
    console.error('Lỗi điều chỉnh tồn kho:', error);
    if (error.response && error.response.data && error.response.data.message) {
      alert(error.response.data.message);
    } else {
      alert('Không thể điều chỉnh tồn kho do sự cố kết nối hoặc hết hàng.');
    }
    return false;
  }
}

function getLocalVariantStock(variantId) {
  for (const p of productsList.value) {
    const v = (p.bienTheList || []).find(x => x.id === variantId);
    if (v) return v.soLuongTon;
  }
  return 0;
}

const oldQuantities = {};
function saveOldQty(item) {
  oldQuantities[item.variantId] = item.quantity;
}

// Add Product Active Variant to POS Cart
async function addProductToCart(product) {
  if (!activeShift.value) {
    const hasShift = await checkActiveShift();
    if (!hasShift) {
      alert('Chưa mở ca bán hàng! Vui lòng mở ca bán hàng trước khi chọn mua sản phẩm.');
      showNoShiftModal.value = true;
      return;
    }
  }

  const variant = getSelectedVariant(product);
  if (!variant) return;

  if (variant.soLuongTon <= 0) {
    alert('Sản phẩm đã hết hàng trong kho!');
    return;
  }

  // Deduct stock in DB immediately
  const success = await adjustStockInDb(variant.id, -1);
  if (!success) return;

  const item = cart.value.find(x => x.variantId === variant.id);
  if (item) {
    item.quantity++;
    item.lastQuantity = item.quantity;
    item.stock = variant.soLuongTon;
  } else {
    cart.value.push({
      variantId: variant.id,
      sku: variant.maSku,
      productName: product.tenSanPham,
      size: variant.giaTriKichCo || 40,
      color: variant.tenMauSac || 'Trắng',
      price: variant.giaBan,
      originalPrice: variant.giaNiemYet || variant.giaBan,
      stock: variant.soLuongTon,
      quantity: 1,
      lastQuantity: 1
    });
  }
  syncCustomerDisplay();
}

// Multi-tabs managers
function reindexTabNames() {
  tabs.value.forEach((tab, index) => {
    tab.name = `Hóa đơn ${index + 1}`;
  });
}

function getTabLabel(tab) {
  const index = tabs.value.findIndex(x => x.id === tab.id);
  const baseName = `HĐ ${index !== -1 ? index + 1 : ''}`;
  
  let custName = '';
  if (tab.customerType === 'member' && tab.selectedCustomerId) {
    const cust = customerList.value.find(c => c.id === tab.selectedCustomerId);
    if (cust) {
      const parts = cust.hoTen.split(' ');
      custName = parts[parts.length - 1]; // e.g. "Phương"
    }
  } else if (tab.customerType === 'guest' && tab.guestName) {
    const parts = tab.guestName.trim().split(' ');
    custName = parts[parts.length - 1];
  }
  
  const itemCount = (tab.cart || []).reduce((sum, item) => sum + item.quantity, 0);
  const total = (tab.cart || []).reduce((sum, item) => sum + item.price * item.quantity, 0);
  
  let totalStr = '';
  if (itemCount > 0) {
    if (total >= 1000) {
      totalStr = `${Math.round(total / 1000)}k`;
    } else {
      totalStr = `${total}đ`;
    }
  }
  
  let label = baseName;
  if (custName) {
    label += ` - ${custName}`;
  }
  if (itemCount > 0) {
    label += ` (${itemCount} SP - ${totalStr})`;
  } else {
    label += ` (Trống)`;
  }
  return label;
}

function switchTab(id) {
  activeTabId.value = id;
  syncWardsForActiveTab();
  syncCustomerDisplay();
}

function addNewTab() {
  if (tabs.value.length >= 5) {
    alert('Hệ thống chỉ hỗ trợ tối đa 5 hóa đơn chờ cùng lúc.');
    return;
  }
  const nextId = Math.max(...tabs.value.map(t => t.id), 0) + 1;
  tabs.value.push(createDefaultTab(nextId, `Hóa đơn ${tabs.value.length + 1}`));
  reindexTabNames();
  activeTabId.value = nextId;
  syncWardsForActiveTab();
  syncCustomerDisplay();
}

async function removeTab(id) {
  if (tabs.value.length === 1) {
    alert('Không thể đóng hóa đơn duy nhất.');
    return;
  }
  const idx = tabs.value.findIndex(t => t.id === id);
  if (idx !== -1) {
    const tabToClose = tabs.value[idx];
    if (tabToClose.cart.length > 0) {
      if (!confirm(`Hóa đơn chờ "${tabToClose.name}" đang có sản phẩm trong giỏ. Bạn có chắc chắn muốn đóng và hủy hóa đơn này?`)) {
        return;
      }
      // Restore stock for all items in this tab's cart
      for (const item of tabToClose.cart) {
        try {
          await productService.adjustStock(item.variantId, item.quantity);
          // Update local productsList stock reactively
          for (const p of productsList.value) {
            const v = (p.bienTheList || []).find(x => x.id === item.variantId);
            if (v) {
              v.soLuongTon += item.quantity;
              break;
            }
          }
        } catch (error) {
          console.error("Lỗi hoàn trả tồn kho khi đóng tab:", error);
        }
      }
    }
    tabs.value.splice(idx, 1);
    reindexTabNames();
    if (activeTabId.value === id) {
      activeTabId.value = tabs.value[0].id;
    }
    // Sync reservations with DB
    syncReservationsWithDb();
    syncCustomerDisplay();
  }
}

// Cart items actions
async function removeFromCart(item) {
  const success = await adjustStockInDb(item.variantId, item.quantity);
  if (success) {
    const idx = cart.value.findIndex(x => x.variantId === item.variantId);
    if (idx !== -1) {
      cart.value.splice(idx, 1);
    }
    // Sync reservations with DB
    syncReservationsWithDb();
    syncCustomerDisplay();
  }
}

async function increaseQty(item) {
  const localStock = getLocalVariantStock(item.variantId);
  if (localStock <= 0) {
    alert('Sản phẩm đã hết hàng trong kho!');
    return;
  }

  const success = await adjustStockInDb(item.variantId, -1);
  if (success) {
    item.quantity++;
    item.lastQuantity = item.quantity;
    item.stock = getLocalVariantStock(item.variantId);
    syncCustomerDisplay();
  }
}

async function decreaseQty(item) {
  if (item.quantity > 1) {
    const success = await adjustStockInDb(item.variantId, 1);
    if (success) {
      item.quantity--;
      item.lastQuantity = item.quantity;
      item.stock = getLocalVariantStock(item.variantId);
      syncCustomerDisplay();
    }
  } else {
    await removeFromCart(item);
  }
}

async function updateQty(item) {
  const oldQty = item.lastQuantity !== undefined ? item.lastQuantity : 1;
  const newQty = item.quantity;
  
  if (!newQty || isNaN(newQty) || newQty < 1) {
    item.quantity = oldQty;
    await removeFromCart(item);
    return;
  }
  
  const delta = newQty - oldQty;
  if (delta === 0) return;
  
  const success = await adjustStockInDb(item.variantId, -delta);
  if (success) {
    item.lastQuantity = newQty;
    item.stock = getLocalVariantStock(item.variantId);
    syncCustomerDisplay();
  } else {
    // Revert quantity if stock adjust fails
    item.quantity = oldQty;
  }
}

async function clearCart() {
  if (cart.value.length === 0) return;
  if (confirm('Bạn có muốn xóa sạch toàn bộ sản phẩm trong giỏ hàng không?')) {
    for (const item of cart.value) {
      try {
        await productService.adjustStock(item.variantId, item.quantity);
        // Update local productsList stock reactively
        for (const p of productsList.value) {
          const v = (p.bienTheList || []).find(x => x.id === item.variantId);
          if (v) {
            v.soLuongTon += item.quantity;
            break;
          }
        }
      } catch (error) {
        console.error("Lỗi hoàn trả tồn kho khi dọn giỏ hàng:", error);
      }
    }
    cart.value = [];
    // Sync reservations with DB
    syncReservationsWithDb();
    syncCustomerDisplay();
  }
}

// Autocomplete customer actions
function handleCustomerInput() {
  showCustomerDropdown.value = true;
  if (!customerQuery.value) {
    selectedCustomerId.value = null;
    syncCustomerDisplay();
  }
}

async function selectCustomer(cust) {
  selectedCustomerId.value = cust.id;
  customerQuery.value = `${cust.hoTen} (${cust.soDienThoai || 'Không SĐT'})`;
  showCustomerDropdown.value = false;
  await fillCustomerDeliveryInfo();
  syncCustomerDisplay();
}

function clearSelectedCustomer() {
  selectedCustomerId.value = null;
  customerQuery.value = '';
  showCustomerDropdown.value = false;
  if (shipping.value.isDelivery) {
    shipping.value.receiverName = '';
    shipping.value.receiverPhone = '';
    shipping.value.receiverEmail = '';
    shipping.value.selectedProvince = null;
    shipping.value.selectedWard = null;
    shipping.value.streetAddress = '';
    shipping.value.fullAddress = '';
    recalculateShipping();
  }
  syncCustomerDisplay();
}

// Quick customer registration
async function quickRegisterCustomer() {
  if (!newCustomerForm.value.hoTen.trim() || !newCustomerForm.value.soDienThoai.trim()) {
    alert('Họ tên và Số điện thoại không được để trống.');
    return;
  }
  
  const phone = newCustomerForm.value.soDienThoai.trim();
  const name = newCustomerForm.value.hoTen.trim();
  const email = newCustomerForm.value.email.trim() || `${phone}@shoeshop.vn`;
  const username = `kh_${phone}`;

  registeringCustomer.value = true;
  
  const payload = {
    tenDangNhap: username,
    matKhau: '123456',
    email: email,
    hoTen: name,
    soDienThoai: phone,
    diemTichLuy: 0,
    hangThanhVien: 'BRONZE',
    trangThaiHoatDong: true
  };

  try {
    const response = await customerService.createCustomer(payload);
    const newCust = response.value ? response.value : (response.data ? response.data : {});
    
    alert(`🎉 Đăng ký thành công khách hàng: ${newCust.hoTen}!`);
    await fetchCustomers(); // reload list
    
    // Auto select
    selectCustomer(newCust);
    
    // Close modal
    showAddCustomerModal.value = false;
    newCustomerForm.value = { hoTen: '', soDienThoai: '', email: '' };
  } catch (error) {
    console.error('Lỗi đăng ký khách hàng nhanh:', error);
    if (error.response && error.response.data && error.response.data.message) {
      alert('Đăng ký thất bại: ' + error.response.data.message);
    } else {
      alert('Số điện thoại hoặc Email đã tồn tại trong hệ thống.');
    }
  } finally {
    registeringCustomer.value = false;
  }
}

// Voucher codes actions
function openVoucherModal() {
  showVoucherModal.value = true;
}

const currentCustomerRank = computed(() => {
  if (customerType.value !== 'member' || !selectedCustomerId.value) return 'BRONZE';
  const cust = customerList.value.find(c => c.id === selectedCustomerId.value);
  return cust?.hangThanhVien ? cust.hangThanhVien.toUpperCase() : 'BRONZE';
});

function isRankEligibleForVoucher(requiredRank, customerRank) {
  if (!requiredRank || requiredRank === 'ALL') return true;
  const weights = { BRONZE: 0, SILVER: 1, GOLD: 2, DIAMOND: 3 };
  const reqWeight = weights[(requiredRank || '').toUpperCase()] || 0;
  const custWeight = weights[(customerRank || 'BRONZE').toUpperCase()] || 0;
  return custWeight >= reqWeight;
}

function selectVoucherDirect(voucher) {
  const custRank = currentCustomerRank.value;
  if (!isRankEligibleForVoucher(voucher.hangThanhVienApDung, custRank)) {
    alert(`⚠️ Mã giảm giá này chỉ dành riêng cho hội viên hạng ${voucher.hangThanhVienApDung} trở lên! (Khách hiện tại: ${custRank})`);
    return;
  }
  if (cartTotal.value < voucher.donToiThieu) {
    alert(`Không đủ điều kiện! Mã này chỉ áp dụng cho đơn từ ${formatPrice(voucher.donToiThieu)}.`);
    return;
  }

  billingForm.value.appliedVoucher = voucher;
  billingForm.value.voucherCode = voucher.maVoucher;
  isVoucherManuallyApplied.value = true;
  showVoucherModal.value = false;
  alert(`🎟️ Đã áp dụng mã giảm giá: ${voucher.maVoucher}`);
}

function applyVoucherByCode() {
  const code = (billingForm.value.voucherCode || '').trim().toUpperCase();
  if (!code) {
    alert('Vui lòng nhập mã giảm giá trước.');
    return;
  }
  
  const voucher = activeVouchers.value.find(v => v.maVoucher.toUpperCase() === code);
  if (!voucher) {
    alert(`Mã giảm giá "${code}" không hợp lệ hoặc đã hết hạn.`);
    return;
  }

  const custRank = currentCustomerRank.value;
  if (!isRankEligibleForVoucher(voucher.hangThanhVienApDung, custRank)) {
    alert(`⚠️ Mã giảm giá "${code}" chỉ dành riêng cho hội viên hạng ${voucher.hangThanhVienApDung} trở lên! (Khách hiện tại: ${custRank})`);
    return;
  }
  
  if (cartTotal.value < voucher.donToiThieu) {
    alert(`Không đủ điều kiện! Mã này chỉ áp dụng cho đơn từ ${formatPrice(voucher.donToiThieu)}.`);
    return;
  }
  
  billingForm.value.appliedVoucher = voucher;
  billingForm.value.voucherCode = voucher.maVoucher;
  isVoucherManuallyApplied.value = true;
  alert(`🎟️ Đã áp dụng mã giảm giá: ${voucher.maVoucher}`);
}

function removeAppliedVoucher() {
  billingForm.value.appliedVoucher = null;
  billingForm.value.voucherCode = '';
  isVoucherManuallyApplied.value = false;
  autoApplyBestVoucher();
}

// Calculations
// Voucher manual override state
const isVoucherManuallyApplied = ref(false);

const cartTotal = computed(() => {
  return cart.value.reduce((sum, item) => sum + item.price * item.quantity, 0);
});

const cartOriginalTotal = computed(() => {
  return cart.value.reduce((sum, item) => sum + (item.originalPrice || item.price) * item.quantity, 0);
});

const productCampaignDiscount = computed(() => {
  return Math.max(cartOriginalTotal.value - cartTotal.value, 0);
});

const selectedCustomerObj = computed(() => {
  if (customerType.value !== 'member' || !selectedCustomerId.value) return null;
  return customerList.value.find(c => c.id === selectedCustomerId.value) || null;
});

const memberDiscountRate = computed(() => {
  const cust = selectedCustomerObj.value;
  if (!cust) return 0;
  const rank = cust.hangThanhVien ? cust.hangThanhVien.toUpperCase() : 'BRONZE';
  if (rank === 'SILVER') return 0.02;
  if (rank === 'GOLD') return 0.05;
  if (rank === 'DIAMOND') return 0.10;
  return 0;
});

const memberDiscountAmount = computed(() => {
  return Math.round(cartTotal.value * memberDiscountRate.value);
});

const voucherDiscount = computed(() => {
  const v = billingForm.value.appliedVoucher;
  if (!v) return 0;
  const custRank = currentCustomerRank.value;
  if (!isRankEligibleForVoucher(v.hangThanhVienApDung, custRank)) {
    return 0;
  }
  if (cartTotal.value < v.donToiThieu) {
    return 0;
  }
  let disc = 0;
  if (v.loaiVoucher === 1) { // cash
    disc = v.giaTriGiam;
  } else { // percentage
    disc = cartTotal.value * (v.giaTriGiam / 100);
    if (v.giaTriGiamToiDa && disc > v.giaTriGiamToiDa) {
      disc = v.giaTriGiamToiDa;
    }
  }
  return Math.min(disc, cartTotal.value);
});

const calculatedShippingFee = computed(() => {
  if (!shipping.value || !shipping.value.isDelivery) return 0;
  return shipping.value.shippingFee || 0;
});

const finalTotal = computed(() => {
  const discountVal = billingForm.value.discount || 0;
  const voucherVal = voucherDiscount.value;
  const memberVal = memberDiscountAmount.value;
  const subtotal = Math.max(cartTotal.value - discountVal - voucherVal - memberVal, 0);
  if (shipping.value.isDelivery) {
    return subtotal + calculatedShippingFee.value;
  }
  return subtotal;
});

const changeAmount = computed(() => {
  if (shipping.value.isDelivery && shipping.value.paymentMode === 'COD') return 0;
  if (isSplitPayment.value) {
    if (customerCash.value === null || customerCash.value === undefined) return 0;
    return customerCash.value - splitCashAmount.value;
  }
  if (billingForm.value.paymentMethod !== 'Tiền mặt' || customerCash.value === null || customerCash.value === undefined) return 0;
  return customerCash.value - finalTotal.value;
});

const isCashInsufficient = computed(() => {
  if (shipping.value.isDelivery && shipping.value.paymentMode === 'COD') return false;
  if (billingForm.value.paymentMethod === 'Tiền mặt') {
    return changeAmount.value < 0;
  }
  if (isSplitPayment.value) {
    return changeAmount.value < 0;
  }
  return false;
});

// Auto-fill customerCash with finalTotal or splitCashAmount when total changes or payment method changes
watch(
  [() => finalTotal.value, () => billingForm.value.paymentMethod],
  ([newTotal, newMethod], [oldTotal, oldMethod]) => {
    if (newMethod === 'Tiền mặt') {
      if (customerCash.value === null || customerCash.value === undefined || customerCash.value === oldTotal || newMethod !== oldMethod) {
        customerCash.value = newTotal;
      }
    } else if (newMethod === 'Kết hợp (Tiền mặt + Chuyển khoản)') {
      if (billingForm.value.splitCashAmount === null || billingForm.value.splitCashAmount === undefined || billingForm.value.splitCashAmount > newTotal || newMethod !== oldMethod) {
        billingForm.value.splitCashAmount = Math.floor(newTotal / 2);
      }
      if (customerCash.value === null || customerCash.value === undefined || customerCash.value === oldTotal || newMethod !== oldMethod) {
        customerCash.value = billingForm.value.splitCashAmount;
      }
    }
  },
  { immediate: true }
);

function getCheckoutBtnText() {
  if (shipping.value.isDelivery) {
    if (shipping.value.paymentMode === 'COD') return '📦 Tạo đơn & Giao COD';
    if (isSplitPayment.value) return '🚚 Thu tiền mặt & Xuất QR';
    return '🚚 Thanh toán & Giao hàng';
  }
  if (isSplitPayment.value) return '⚡ Thu tiền mặt & Quét QR';
  return 'Thanh toán & Xuất hóa đơn';
}

// Auto apply best voucher logic based on customer target & max savings
function autoApplyBestVoucher() {
  if (activeVouchers.value.length === 0 || cartTotal.value === 0) {
    billingForm.value.appliedVoucher = null;
    billingForm.value.voucherCode = '';
    return;
  }
  
  const custRank = currentCustomerRank.value;
  let bestVoucher = null;
  let maxDiscount = -1;
  const now = new Date();
  
  activeVouchers.value.forEach(v => {
    // 1. Check rank eligibility
    if (!isRankEligibleForVoucher(v.hangThanhVienApDung, custRank)) {
      return;
    }
    // 2. Check remaining quantity
    if (v.soLuong !== undefined && v.soLuong !== null && v.soLuong <= 0) {
      return;
    }
    // 3. Check start and end dates
    if (v.ngayBatDau && new Date(v.ngayBatDau) > now) {
      return;
    }
    if (v.ngayKetThuc && new Date(v.ngayKetThuc) < now) {
      return;
    }
    // 4. Check minimum order subtotal
    if (cartTotal.value >= v.donToiThieu) {
      let disc = 0;
      if (v.loaiVoucher === 1) { // cash
        disc = v.giaTriGiam;
      } else { // percentage
        disc = cartTotal.value * (v.giaTriGiam / 100);
        if (v.giaTriGiamToiDa && disc > v.giaTriGiamToiDa) {
          disc = v.giaTriGiamToiDa;
        }
      }
      disc = Math.min(disc, cartTotal.value);
      
      if (disc > maxDiscount) {
        maxDiscount = disc;
        bestVoucher = v;
      }
    }
  });
  
  if (bestVoucher && maxDiscount > 0) {
    billingForm.value.appliedVoucher = bestVoucher;
    billingForm.value.voucherCode = bestVoucher.maVoucher;
  } else {
    billingForm.value.appliedVoucher = null;
    billingForm.value.voucherCode = '';
  }
}

function applyBestVoucherFromModal() {
  isVoucherManuallyApplied.value = false;
  autoApplyBestVoucher();
  showVoucherModal.value = false;
  if (billingForm.value.appliedVoucher) {
    alert(`✨ Đã tự động chọn mã giảm giá tốt nhất: ${billingForm.value.appliedVoucher.maVoucher} (-${formatPrice(voucherDiscount.value)})`);
  } else {
    alert('Không tìm thấy mã giảm giá nào phù hợp với đơn hàng và hạng hội viên hiện tại.');
  }
}

// Watch cart total or selected customer to auto-apply best eligible voucher
watch([cartTotal, selectedCustomerId, customerType], () => {
  const custRank = currentCustomerRank.value;
  if (!isVoucherManuallyApplied.value) {
    autoApplyBestVoucher();
  } else {
    // If manually applied, verify if still eligible for new cart total or new customer rank
    const v = billingForm.value.appliedVoucher;
    if (v && (cartTotal.value < v.donToiThieu || !isRankEligibleForVoucher(v.hangThanhVienApDung, custRank))) {
      billingForm.value.appliedVoucher = null;
      billingForm.value.voucherCode = '';
      isVoucherManuallyApplied.value = false;
      autoApplyBestVoucher();
    }
  }
});

// Watch shipping properties to recalculate fees automatically
watch(
  [() => shipping.value.shippingCarrier, () => cartTotal.value, () => shipping.value.selectedProvince, () => shipping.value.isManualShippingFee],
  () => {
    recalculateShipping();
  }
);

// POS Checkout execution
async function submitCheckout() {
  if (!activeShift.value) {
    const hasShift = await checkActiveShift();
    if (!hasShift) {
      alert('Chưa mở ca bán hàng! Vui lòng mở ca bán hàng trước khi thực hiện thanh toán.');
      showNoShiftModal.value = true;
      return;
    }
  }

  if (cart.value.length === 0) return;

  const isDeliv = shipping.value.isDelivery;
  
  if (isDeliv) {
    if (!shipping.value.receiverName || !shipping.value.receiverName.trim()) {
      alert('Vui lòng nhập Họ tên người nhận hàng!');
      return;
    }
    if (!shipping.value.receiverPhone || !shipping.value.receiverPhone.trim()) {
      alert('Vui lòng nhập Số điện thoại người nhận hàng!');
      return;
    }
    if (!shipping.value.selectedProvince) {
      alert('Vui lòng chọn Tỉnh / Thành phố nhận hàng!');
      return;
    }
    if (!shipping.value.streetAddress || !shipping.value.streetAddress.trim()) {
      alert('Vui lòng nhập Số nhà, tên đường nhận hàng!');
      return;
    }
    updateFullAddress();
  }
  
  const isPaidAtCounterCash = (!isDeliv && billingForm.value.paymentMethod === 'Tiền mặt') || 
    (isDeliv && shipping.value.paymentMode === 'PAID_COUNTER' && billingForm.value.paymentMethod === 'Tiền mặt');

  if (isPaidAtCounterCash && changeAmount.value < 0) {
    alert('Không thể thanh toán! Số tiền mặt khách đưa chưa đủ.');
    return;
  }

  if (isSplitPayment.value) {
    if (splitCashAmount.value <= 0) {
      alert('Vui lòng nhập số tiền mặt lớn hơn 0 hoặc chọn thanh toán Chuyển khoản VietQR!');
      return;
    }
    if (splitTransferAmount.value <= 0) {
      alert('Số tiền chuyển khoản còn lại là 0đ. Vui lòng chọn thanh toán Tiền mặt!');
      return;
    }
    if (changeAmount.value < 0) {
      alert('Không thể thanh toán! Số tiền mặt khách đưa chưa đủ số tiền mặt cần thu (' + formatPrice(splitCashAmount.value) + ').');
      return;
    }
  }
  
  checkingOut.value = true;
  
  const isMember = customerType.value === 'member';
  const selectedCust = isMember ? activeCustomer.value : null;

  let deliveryAddr = 'Mua trực tiếp tại quầy';
  let custName = isMember 
    ? (selectedCust ? selectedCust.hoTen : 'Khách lẻ') 
    : (guestName.value.trim() || 'Khách lẻ');
  let custPhone = isMember 
    ? (selectedCust ? selectedCust.soDienThoai : '') 
    : guestPhone.value.trim();
  let custEmail = isMember ? (selectedCust?.email || '') : (shipping.value.receiverEmail || '');

  let finalPaymentMethod = billingForm.value.paymentMethod;
  let orderStatus = 3; // Default complete for direct POS

  if (isDeliv) {
    const carrierLabel = shipping.value.shippingCarrier === 'OTHER'
      ? (shipping.value.customCarrierName?.trim() || 'Tự giao hàng / Khác')
      : shipping.value.shippingCarrier;
    deliveryAddr = `${shipping.value.fullAddress} (Vận chuyển: ${carrierLabel} - Phí: ${calculatedShippingFee.value}đ)`;
    custName = shipping.value.receiverName.trim();
    custPhone = shipping.value.receiverPhone.trim();
    if (shipping.value.receiverEmail && shipping.value.receiverEmail.trim()) {
      custEmail = shipping.value.receiverEmail.trim();
    }

    if (shipping.value.paymentMode === 'COD') {
      finalPaymentMethod = 'COD';
      orderStatus = 0; // Chờ xác nhận / đóng gói giao
    } else {
      if (billingForm.value.paymentMethod === 'Chuyển khoản VietQR') {
        orderStatus = 0; // Chờ quét QR
      } else if (isSplitPayment.value) {
        finalPaymentMethod = `Kết hợp (TM: ${formatPriceSimple(splitCashAmount.value)}đ, CK: ${formatPriceSimple(splitTransferAmount.value)}đ)`;
        orderStatus = 0; // Chờ quét QR
      } else {
        orderStatus = 1; // Chờ giao hàng (Tiền mặt đã thu xong tại quầy)
      }
    }
  } else {
    if (billingForm.value.paymentMethod === 'Chuyển khoản VietQR') {
      orderStatus = 0;
    } else if (isSplitPayment.value) {
      finalPaymentMethod = `Kết hợp (TM: ${formatPriceSimple(splitCashAmount.value)}đ, CK: ${formatPriceSimple(splitTransferAmount.value)}đ)`;
      orderStatus = 0;
    } else {
      orderStatus = 3;
    }
  }

  let finalNote = billingForm.value.note || '';
  if (isDeliv && shipping.value.shippingNote && shipping.value.shippingNote.trim()) {
    finalNote = finalNote ? `${finalNote} | Giao hàng: ${shipping.value.shippingNote.trim()}` : `Giao hàng: ${shipping.value.shippingNote.trim()}`;
  }

  const checkoutPayload = {
    customerName: custName,
    customerPhone: custPhone,
    email: custEmail,
    deliveryAddress: deliveryAddr,
    paymentMethod: finalPaymentMethod,
    note: finalNote,
    customerUserId: isMember ? selectedCustomerId.value : null,
    staffUserId: authStore.user?.id || 1, // Logged-in staff ID or fallback
    status: orderStatus,
    voucherCode: billingForm.value.appliedVoucher ? billingForm.value.appliedVoucher.maVoucher : '',
    manualDiscount: billingForm.value.discount || 0,
    shippingFee: isDeliv ? calculatedShippingFee.value : 0,
    orderDetails: cart.value.map(item => ({
      productVariantId: item.variantId,
      quantity: item.quantity
    }))
  };
  
  try {
    const response = await orderService.createOrder(checkoutPayload);
    const savedOrder = response.value ? response.value : (response.data ? response.data : {});
    
    if (adminDataBcChannel) {
      adminDataBcChannel.postMessage({ type: 'ORDER_UPDATED' });
    }

    if (isDeliv && isMember && activeCustomer.value && shipping.value.streetAddress && shipping.value.selectedProvince) {
      try {
        const pName = shipping.value.selectedProvince.name;
        const wName = shipping.value.selectedWard?.name || '';
        const street = shipping.value.streetAddress.trim();
        const full = shipping.value.fullAddress;
        const saved = localStorage.getItem(`cust_addrs_${activeCustomer.value.id}`);
        let currentList = [];
        if (saved) {
          try { currentList = JSON.parse(saved); } catch (e) { currentList = []; }
        }
        const exists = currentList.some(a => a.fullAddress === full || (a.street === street && a.province === pName));
        if (!exists) {
          currentList.unshift({
            receiverName: shipping.value.receiverName || activeCustomer.value.hoTen,
            receiverPhone: shipping.value.receiverPhone || activeCustomer.value.soDienThoai,
            province: pName,
            ward: wName,
            street: street,
            fullAddress: full,
            isDefault: currentList.length === 0
          });
          localStorage.setItem(`cust_addrs_${activeCustomer.value.id}`, JSON.stringify(currentList));
          customerAddressBookVersion.value++;
        }
      } catch (e) {}
    }
    
    // Save context for receipt display
    checkoutOrder.value = {
      ...savedOrder,
      discount: billingForm.value.discount || 0,
      cashGiven: customerCash.value || 0,
      changeAmt: changeAmount.value >= 0 ? changeAmount.value : 0,
      splitCashAmount: isSplitPayment.value ? splitCashAmount.value : null,
      splitTransferAmount: isSplitPayment.value ? splitTransferAmount.value : null
    };
    
    const requiresVietQr = (billingForm.value.paymentMethod === 'Chuyển khoản VietQR' || isSplitPayment.value) && 
      (!isDeliv || shipping.value.paymentMode === 'PAID_COUNTER');

    if (requiresVietQr) {
      // Trigger VietQR modal
      qrLoadError.value = false;
      showVietQRModal.value = true;
    } else {
      // Cash or COD: open receipt print directly
      showReceiptModal.value = true;
    }
  } catch (error) {
    console.error('Lỗi thanh toán hóa đơn POS:', error);
    if (error.response && error.response.data && error.response.data.message) {
      alert('Thanh toán thất bại: ' + error.response.data.message);
    } else {
      alert('Thao tác thanh toán gặp sự cố kết nối. Vui lòng kiểm tra lại.');
    }
  } finally {
    checkingOut.value = false;
  }
}

// VietQR Confirmation
function handleQRError() {
  qrLoadError.value = true;
}

async function confirmVietQRPayment() {
  if (!checkoutOrder.value) return;
  try {
    if (checkoutOrder.value.status === 0) {
      const isDeliv = isOrderDelivery(checkoutOrder.value);
      const targetStatus = isDeliv ? 1 : 3;
      await orderService.updateOrderStatus(checkoutOrder.value.id, { status: targetStatus });
      checkoutOrder.value.status = targetStatus;
      if (adminDataBcChannel) {
        adminDataBcChannel.postMessage({ type: 'ORDER_UPDATED' });
      }
    }
  } catch (e) {
    console.error("Lỗi khi xác nhận hoàn thành đơn hàng VietQR:", e);
  } finally {
    showVietQRModal.value = false;
    showReceiptModal.value = true;
  }
}

// Payment adjustment & Cancellation logic inside QR Modal
const showCashConfirmInQR = ref(false);
const guestCashInQR = ref(null);

const changeAmountInQR = computed(() => {
  if (!guestCashInQR.value || !checkoutOrder.value) return 0;
  const grandTotal = (checkoutOrder.value.totalAmount || 0) + getOrderShippingFee(checkoutOrder.value);
  return guestCashInQR.value - grandTotal;
});

function triggerSwitchToCash() {
  showCashConfirmInQR.value = true;
  guestCashInQR.value = (checkoutOrder.value?.totalAmount || 0) + getOrderShippingFee(checkoutOrder.value);
}

async function cancelVietQROrder() {
  if (!checkoutOrder.value) return;
  if (!confirm("Bạn có chắc chắn muốn hủy giao dịch chuyển khoản này? Đơn hàng đã tạo trên hệ thống sẽ bị hủy để khôi phục tồn kho.")) return;
  
  try {
    await orderService.updateOrderStatus(checkoutOrder.value.id, { status: 4 });
    if (adminDataBcChannel) {
      adminDataBcChannel.postMessage({ type: 'ORDER_UPDATED' });
    }
    alert("Đã hủy giao dịch chuyển khoản. Hóa đơn gốc đã được chuyển trạng thái hủy và khôi phục số lượng tồn kho sản phẩm.");
  } catch (error) {
    console.error("Lỗi khi hủy đơn hàng:", error);
    const msg = error.response?.data?.message || error.message || "";
    alert("Hủy giao dịch chuyển khoản trên cơ sở dữ liệu thất bại: " + msg);
  } finally {
    showVietQRModal.value = false;
    showCashConfirmInQR.value = false;
    checkoutOrder.value = null;
    syncReservationsWithDb();
  }
}

async function confirmSwitchToCash() {
  if (!checkoutOrder.value) return;
  if (changeAmountInQR.value < 0) {
    alert("Tiền mặt khách đưa chưa đủ!");
    return;
  }

  try {
    // Update payment method to Cash & status to Completed (3) or Waiting delivery (1)
    const isDeliv = isOrderDelivery(checkoutOrder.value);
    const targetStatus = isDeliv ? 1 : 3;
    await orderService.updateOrderPaymentMethod(checkoutOrder.value.id, { paymentMethod: 'Tiền mặt' });
    if (checkoutOrder.value.status === 0) {
      await orderService.updateOrderStatus(checkoutOrder.value.id, { status: targetStatus });
    }
    if (adminDataBcChannel) {
      adminDataBcChannel.postMessage({ type: 'ORDER_UPDATED' });
    }
    
    // Update local print state variables
    checkoutOrder.value.paymentMethod = 'Tiền mặt';
    checkoutOrder.value.status = targetStatus;
    checkoutOrder.value.cashGiven = guestCashInQR.value;
    checkoutOrder.value.changeAmt = changeAmountInQR.value;
    
    alert("Đã cập nhật phương thức thanh toán sang Tiền mặt thành công!");
    showVietQRModal.value = false;
    showCashConfirmInQR.value = false;
    showReceiptModal.value = true;
  } catch (error) {
    console.error("Lỗi khi chuyển đổi phương thức thanh toán:", error);
    alert("Cập nhật phương thức thanh toán trên hệ thống gặp sự cố.");
  }
}

// Receipt Modal management
const receiptSubtotal = computed(() => {
  if (!checkoutOrder.value || !checkoutOrder.value.orderDetails) return 0;
  return checkoutOrder.value.orderDetails.reduce((sum, d) => sum + d.unitPrice * d.quantity, 0);
});

const checkoutOrderManualDiscount = computed(() => {
  return checkoutOrder.value ? (checkoutOrder.value.discount || 0) : 0;
});

const checkoutOrderCashGiven = computed(() => {
  return checkoutOrder.value ? (checkoutOrder.value.cashGiven || 0) : 0;
});

const checkoutOrderChangeAmount = computed(() => {
  return checkoutOrder.value ? (checkoutOrder.value.changeAmt || 0) : 0;
});

function getItemOriginalPrice(orderDetailItem) {
  if (!cart.value || cart.value.length === 0) return orderDetailItem.unitPrice;
  const cartItem = cart.value.find(c => c.variantId === orderDetailItem.productVariantId);
  return cartItem ? (cartItem.originalPrice || cartItem.price) : orderDetailItem.unitPrice;
}

function getReceiptOriginalSubtotal() {
  if (!checkoutOrder.value || !checkoutOrder.value.orderDetails) return 0;
  return checkoutOrder.value.orderDetails.reduce((sum, item) => {
    return sum + getItemOriginalPrice(item) * item.quantity;
  }, 0);
}

function getReceiptProductDiscount() {
  return Math.max(getReceiptOriginalSubtotal() - receiptSubtotal.value, 0);
}

function getReceiptMemberDiscount() {
  return checkoutOrder.value ? (checkoutOrder.value.tienGiamGiaThanhVien || 0) : 0;
}

function getReceiptManualDiscount() {
  return checkoutOrderManualDiscount.value;
}

function getReceiptVoucherDiscount() {
  if (!checkoutOrder.value) return 0;
  const totalGiam = checkoutOrder.value.tienGiamGia || 0;
  const member = getReceiptMemberDiscount();
  const manual = getReceiptManualDiscount();
  return Math.max(totalGiam - member - manual, 0);
}

function closeReceiptModal() {
  showReceiptModal.value = false;
  
  // Clean active tab cart data
  cart.value = [];
  selectedCustomerId.value = null;
  customerCash.value = null;
  customerQuery.value = '';
  customerType.value = 'guest';
  guestName.value = '';
  guestPhone.value = '';
  billingForm.value.note = '';
  billingForm.value.discount = 0;
  billingForm.value.voucherCode = '';
  billingForm.value.appliedVoucher = null;
  checkoutOrder.value = null;
  
  // Sync reservations with DB
  syncReservationsWithDb();

  // Reload catalogs
  fetchProducts();
  fetchCustomers();
}

function printReceipt() {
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

import { formatPrice, formatPriceSimple, formatDateTime } from '../utils/format';

function resolveImageUrl(url) {
  if (!url) return 'https://placehold.co/50?text=Giay';
  if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('data:')) {
    return url;
  }
  const cleanPath = url.startsWith('/') ? url : '/' + url;
  return 'http://localhost:8080' + cleanPath;
}

function handleImageError(e) {
  e.target.src = 'https://placehold.co/50?text=Giay';
}

// Web Audio API beep sound generator
function playBeepSound(type = 'success') {
  try {
    const audioCtx = new (window.AudioContext || window.webkitAudioContext)();
    const oscillator = audioCtx.createOscillator();
    const gainNode = audioCtx.createGain();
    
    oscillator.connect(gainNode);
    gainNode.connect(audioCtx.destination);
    
    if (type === 'success') {
      oscillator.type = 'sine';
      oscillator.frequency.value = 1000; // high beep
      gainNode.gain.setValueAtTime(0.1, audioCtx.currentTime);
      gainNode.gain.exponentialRampToValueAtTime(0.01, audioCtx.currentTime + 0.15);
      oscillator.start(audioCtx.currentTime);
      oscillator.stop(audioCtx.currentTime + 0.15);
    } else {
      oscillator.type = 'sawtooth';
      oscillator.frequency.value = 250; // low alarm
      gainNode.gain.setValueAtTime(0.15, audioCtx.currentTime);
      gainNode.gain.exponentialRampToValueAtTime(0.01, audioCtx.currentTime + 0.3);
      oscillator.start(audioCtx.currentTime);
      oscillator.stop(audioCtx.currentTime + 0.3);
    }
  } catch (err) {
    console.warn('Web Audio API is not supported or blocked:', err);
  }
}

// Handlers for manual scan input & camera scan success
async function handleBarcodeScan() {
  if (!activeShift.value) {
    const hasShift = await checkActiveShift();
    if (!hasShift) {
      alert('Chưa mở ca bán hàng! Vui lòng mở ca bán hàng trước khi quét mã vạch.');
      showNoShiftModal.value = true;
      return;
    }
  }

  const code = (barcodeInput.value || '').trim();
  if (!code) return;
  
  barcodeInput.value = ''; // clear immediately
  const success = await addVariantBySkuCode(code);
  if (success) {
    playBeepSound('success');
  } else {
    playBeepSound('error');
  }
}

async function addVariantBySkuCode(rawCode) {
  const code = (rawCode || '').trim();
  console.log("[POS Barcode] Scanning/processing SKU:", code);
  if (!code) return false;

  let foundProduct = null;
  let foundVariant = null;

  for (const p of productsList.value) {
    const v = (p.bienTheList || []).find(x => (x.maSku || '').trim().toUpperCase() === code.toUpperCase());
    if (v) {
      foundProduct = p;
      foundVariant = v;
      break;
    }
  }

  if (!foundProduct || !foundVariant) {
    console.warn(`[POS Barcode] SKU "${code}" not found in local memory.`);
    // Diagnostic: Print all available SKUs in the console for easy debugging
    const allSkus = productsList.value.flatMap(p => (p.bienTheList || []).map(v => v.maSku));
    console.log("[POS Barcode Diagnostic] Total products in memory:", productsList.value.length);
    console.log("[POS Barcode Diagnostic] All available SKUs in memory:", allSkus);
    
    alert(`Không tìm thấy sản phẩm với mã SKU: ${code}`);
    return false;
  }

  if (foundVariant.soLuongTon <= 0) {
    alert(`Sản phẩm ${foundProduct.tenSanPham} [Size: ${foundVariant.giaTriKichCo || foundVariant.kichCo?.giaTri}] đã hết hàng trong kho!`);
    return false;
  }

  const success = await adjustStockInDb(foundVariant.id, -1);
  if (!success) return false;

  const item = cart.value.find(x => x.variantId === foundVariant.id);
  if (item) {
    item.quantity++;
    item.lastQuantity = item.quantity;
    item.stock = foundVariant.soLuongTon;
  } else {
    cart.value.push({
      variantId: foundVariant.id,
      sku: foundVariant.maSku,
      productName: foundProduct.tenSanPham,
      size: foundVariant.giaTriKichCo || foundVariant.kichCo?.giaTri || 40,
      color: foundVariant.tenMauSac || foundVariant.mauSac?.tenMau || 'Trắng',
      price: foundVariant.giaBan,
      originalPrice: foundVariant.giaNiemYet || foundVariant.giaBan,
      stock: foundVariant.soLuongTon,
      quantity: 1,
      lastQuantity: 1
    });
  }
  syncCustomerDisplay();
  return true;
}

// Laptop camera scanning toggle and callbacks
async function toggleCameraScanner() {
  if (!activeShift.value) {
    const hasShift = await checkActiveShift();
    if (!hasShift) {
      alert('Chưa mở ca bán hàng! Vui lòng mở ca bán hàng trước khi dùng camera quét mã.');
      showNoShiftModal.value = true;
      return;
    }
  }
  if (showCamera.value) {
    stopCamera();
  } else {
    startCamera();
  }
}

function startCamera() {
  if (!isHtml5QrcodeLoaded.value) {
    alert('Thư viện camera đang được tải. Vui lòng thử lại sau vài giây.');
    return;
  }
  
  showCamera.value = true;
  lastScannedCode = '';
  
  setTimeout(() => {
    try {
      html5QrcodeScanner = new window.Html5Qrcode("camera-reader-preview");
      
      const runScanner = (cameraConfig) => {
        console.log("[POS Camera] Launching camera with config:", cameraConfig);
        return html5QrcodeScanner.start(
          cameraConfig,
          {
            fps: 15,
            qrbox: (width, height) => {
              return { 
                width: Math.min(width * 0.85, 300), 
                height: Math.min(height * 0.6, 180) 
              };
            },
            formatsToSupport: window.Html5QrcodeSupportedFormats ? [
              window.Html5QrcodeSupportedFormats.CODE_128,
              window.Html5QrcodeSupportedFormats.EAN_13,
              window.Html5QrcodeSupportedFormats.EAN_8,
              window.Html5QrcodeSupportedFormats.QR_CODE
            ] : undefined
          },
          async (decodedText) => {
            const code = decodedText.trim();
            console.log("[POS Camera Scan] Decoded text:", code);
            if (code === lastScannedCode) {
              console.log("[POS Camera Scan] Code matches last scanned; ignoring due to 1.5s cooldown:", code);
              return;
            }
            
            lastScannedCode = code;
            clearTimeout(scanCooldownTimer);
            scanCooldownTimer = setTimeout(() => {
              lastScannedCode = '';
              console.log("[POS Camera Scan] Cooldown cleared for:", code);
            }, 1500); // 1.5s cooldown
            
            const success = await addVariantBySkuCode(code);
            if (success) {
              playBeepSound('success');
            } else {
              playBeepSound('error');
            }
          },
          (errorMessage) => {
            // ignore
          }
        );
      };

      runScanner({ facingMode: "user" }).catch(err => {
        console.warn("Failed to start with facingMode: user, trying environment...", err);
        return runScanner({ facingMode: "environment" });
      }).catch(err => {
        console.warn("Failed with facingMode: environment, trying default camera...", err);
        return runScanner({});
      }).catch(err => {
        console.error("Lỗi khi khởi chạy camera:", err);
        alert("Không thể khởi chạy camera laptop. Vui lòng cho phép quyền sử dụng camera trong trình duyệt.");
        showCamera.value = false;
      });
    } catch (e) {
      console.error(e);
      showCamera.value = false;
    }
  }, 300);
}

function stopCamera() {
  showCamera.value = false;
  if (html5QrcodeScanner) {
    try {
      html5QrcodeScanner.stop().then(() => {
        html5QrcodeScanner = null;
      }).catch(err => {
        console.warn("Lỗi khi dừng camera:", err);
        html5QrcodeScanner = null;
      });
    } catch (e) {
      html5QrcodeScanner = null;
    }
  }
}
</script>

<style scoped>
.admin-pos-page {
  display: flex;
  flex-direction: column;
  min-height: 100%;
}

.pos-grid {
  display: grid;
  grid-template-columns: 1.15fr 0.85fr;
  gap: 1.5rem;
}

@media (max-width: 1024px) {
  .pos-grid {
    grid-template-columns: 1fr;
    height: auto;
  }
}

/* Left panel style */
.pos-left-panel {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  box-shadow: 0 4px 6px -1px rgba(15, 23, 42, 0.02);
}

.panel-header-pos {
  margin-bottom: 1.25rem;
}

.panel-title-pos {
  font-size: 1.1rem;
  font-weight: 700;
  color: #0f172a;
  margin: 0 0 0.8rem 0;
  letter-spacing: -0.3px;
}

.pos-search-filters {
  display: flex;
  gap: 0.75rem;
  flex-wrap: wrap;
}

@media (max-width: 1400px) {
  .search-pos, .barcode-scan-box-pos {
    flex: 1 1 calc(50% - 0.5rem) !important;
    min-width: 200px;
  }
  .btn-camera-scan-pos, .filter-select-pos {
    flex: 1 1 calc(50% - 0.5rem) !important;
    min-width: 150px;
    width: auto !important;
  }
}

.search-pos {
  flex-grow: 1;
  padding: 0.55rem 1rem;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  font-size: 0.88rem;
  outline: none;
  background-color: #f8fafc;
  transition: all 0.2s;
}

.search-pos:focus {
  border-color: #2563eb;
  background-color: #ffffff;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.filter-select-pos {
  padding: 0.55rem 1rem;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  font-size: 0.85rem;
  outline: none;
  background-color: #ffffff;
  cursor: pointer;
  width: 180px;
  transition: all 0.2s;
}

.variants-scroll-area {
  margin-top: 0.5rem;
}

.pos-loading {
  text-align: center;
  padding: 6rem;
  color: #64748b;
}

.spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #f1f5f9;
  border-top-color: #2563eb;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* Products grid - nested structure */
.products-grid-pos {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 1.25rem;
}

.product-card-pos {
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  padding: 1.25rem;
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
  position: relative;
  transition: border-color 0.2s, box-shadow 0.2s, background-color 0.2s;
}

.product-card-pos:hover {
  border-color: #cbd5e1;
  background-color: #ffffff;
  box-shadow: 0 8px 20px -8px rgba(15, 23, 42, 0.05);
}

.prod-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
}

.prod-img-placeholder {
  width: 50px;
  height: 50px;
  background-color: rgba(37, 99, 235, 0.05);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.4rem;
  border: 1px dashed rgba(37, 99, 235, 0.1);
}

.prod-brand-tag {
  background-color: rgba(37, 99, 235, 0.08);
  color: #2563eb;
  font-size: 0.72rem;
  font-weight: 700;
  padding: 0.2rem 0.6rem;
  border-radius: 20px;
  text-transform: uppercase;
}

.prod-card-body {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  flex-grow: 1;
}

.prod-title {
  font-size: 0.92rem;
  font-weight: 700;
  color: #0f172a;
  line-height: 1.35;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.selected-variant-info {
  background-color: #f1f5f9;
  border-radius: 8px;
  padding: 0.6rem 0.8rem;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.sel-sku {
  font-family: monospace;
  font-size: 0.72rem;
  color: #64748b;
}

.sel-price-stock {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.sel-price {
  font-size: 0.95rem;
  color: #2563eb;
}

.stock-badge {
  font-size: 0.68rem;
  font-weight: 700;
  padding: 0.15rem 0.4rem;
  border-radius: 4px;
}

.price-wrapper-pos {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 0.05rem;
}

.price-row-pos {
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.card-discount-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: #ffffff;
  font-size: 0.65rem;
  font-weight: 800;
  padding: 0.15rem 0.45rem;
  border-radius: 6px;
  box-shadow: 0 2px 4px rgba(239, 68, 68, 0.2);
  text-transform: uppercase;
  z-index: 10;
}

.stock-badge.in-stock {
  background-color: rgba(16, 185, 129, 0.1);
  color: #10b981;
}

.stock-badge.empty {
  background-color: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

/* Attributes selectors Inside Product Card */
.attribute-selectors {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  border-top: 1px solid #e2e8f0;
  padding-top: 0.6rem;
}

.attr-group-pos {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.attr-group-lbl {
  font-size: 0.7rem;
  font-weight: 700;
  color: #475569;
  text-transform: uppercase;
}

.attr-pills-row {
  display: flex;
  flex-wrap: wrap;
  gap: 0.35rem;
}

.attr-pill {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  font-size: 0.75rem;
  padding: 0.2rem 0.5rem;
  border-radius: 6px;
  font-weight: 600;
  color: #475569;
  cursor: pointer;
  transition: all 0.15s;
}

.attr-pill:hover {
  border-color: #cbd5e1;
}

.attr-pill.active {
  background-color: #2563eb;
  border-color: #2563eb;
  color: #ffffff;
}

.btn-add-to-cart-pos {
  background-color: #2563eb;
  color: white;
  border: none;
  padding: 0.65rem;
  border-radius: 10px;
  font-size: 0.85rem;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
  text-align: center;
}

.btn-add-to-cart-pos:hover:not(:disabled) {
  background-color: #1d4ed8;
}

.btn-add-to-cart-pos:disabled {
  background-color: #cbd5e1;
  color: #94a3b8;
  cursor: not-allowed;
}

/* Right panel style */
.pos-right-panel {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 1.25rem;
  display: flex;
  flex-direction: column;
  box-shadow: 0 4px 6px -1px rgba(15, 23, 42, 0.02);
  gap: 1.25rem;
}

/* Tabs Bar */
.pos-tabs-container {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  border-bottom: 2px solid #f1f5f9;
  padding-bottom: 0.5rem;
  margin-bottom: 0.75rem;
  flex-shrink: 0;
}

.tabs-scroll-wrapper {
  display: flex;
  gap: 0.35rem;
  overflow-x: auto;
  flex-grow: 1;
  padding-bottom: 0.2rem;
}

.pos-tab-button {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.4rem 0.75rem;
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 0.8rem;
  font-weight: 700;
  color: #64748b;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.15s;
}

.pos-tab-button:hover {
  background-color: #f1f5f9;
  color: #0f172a;
}

.pos-tab-button.active {
  background-color: rgba(37, 99, 235, 0.08);
  border-color: #2563eb;
  color: #2563eb;
}

.tab-close-btn {
  font-size: 1rem;
  line-height: 1;
  color: #94a3b8;
  margin-left: 0.2rem;
  transition: color 0.15s;
}

.tab-close-btn:hover {
  color: #ef4444;
}

.btn-add-tab-pos {
  padding: 0.4rem 0.65rem;
  background-color: #f8fafc;
  border: 1px dashed #cbd5e1;
  border-radius: 8px;
  font-size: 0.8rem;
  font-weight: 700;
  color: #475569;
  cursor: pointer;
  flex-shrink: 0;
  transition: all 0.15s;
}

.btn-add-tab-pos:hover:not(:disabled) {
  background-color: #f1f5f9;
  border-color: #94a3b8;
}

.btn-add-tab-pos:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pos-cart-list-area {
  border-bottom: 1px solid #f1f5f9;
  margin-bottom: 0.75rem;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.cart-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.5rem;
}

.btn-clear-cart-pos {
  background: transparent;
  border: none;
  color: #ef4444;
  font-size: 0.72rem;
  font-weight: 700;
  cursor: pointer;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
}

.btn-clear-cart-pos:hover {
  background-color: rgba(239, 68, 68, 0.05);
}

.empty-pos-cart {
  padding: 4rem 1rem;
  font-size: 0.85rem;
  flex-grow: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cart-items-stack {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.cart-item-row-pos {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.65rem 0.85rem;
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  position: relative;
  gap: 0.5rem;
  transition: background-color 0.2s, border-color 0.2s;
}

.cart-item-row-pos:hover {
  background-color: #f1f5f9;
  border-color: #cbd5e1;
}

.cart-item-info {
  display: flex;
  flex-direction: column;
  max-width: 55%;
}

.cart-item-name {
  font-size: 0.8rem;
  font-weight: 600;
  color: #0f172a;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.cart-item-meta {
  font-size: 0.68rem;
  color: #64748b;
  margin-top: 0.1rem;
}

.cart-item-promo-detail {
  font-size: 0.68rem;
  color: #16a34a;
  background-color: rgba(22, 163, 74, 0.05);
  border-radius: 6px;
  padding: 0.1rem 0.35rem;
  display: inline-flex;
  align-items: center;
  gap: 0.2rem;
  margin-top: 0.2rem;
  border: 1px solid rgba(22, 163, 74, 0.08);
  width: fit-content;
}

.promo-icon {
  font-size: 0.72rem;
}

.cart-item-price-qty {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 0.25rem;
  flex-shrink: 0;
}

.qty-control-pos {
  display: flex;
  align-items: center;
  border: 1px solid #cbd5e1;
  background-color: #ffffff;
  border-radius: 6px;
  overflow: hidden;
  height: 22px;
}

.btn-qty-pos {
  width: 22px;
  height: 100%;
  border: none;
  background-color: #f1f5f9;
  font-weight: bold;
  cursor: pointer;
  font-size: 0.75rem;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
}

.btn-qty-pos:hover {
  background-color: #cbd5e1;
}

.input-qty-pos {
  width: 44px !important;
  height: 22px !important;
  padding: 0 !important;
  margin: 0 !important;
  border: none !important;
  border-left: 1px solid #cbd5e1 !important;
  border-right: 1px solid #cbd5e1 !important;
  background-color: #ffffff !important;
  background: #ffffff !important;
  color: #0f172a !important;
  text-align: center !important;
  font-size: 0.85rem !important;
  font-weight: 700 !important;
  outline: none !important;
  line-height: 22px !important;
  box-shadow: none !important;
  border-radius: 0 !important;
  box-sizing: border-box !important;
}

.cart-item-price {
  font-size: 0.8rem;
  color: #0f172a;
}

.btn-remove-item-pos {
  background: transparent;
  color: #94a3b8;
  font-size: 1.15rem;
  font-weight: bold;
  border: none;
  cursor: pointer;
  padding: 0;
  line-height: 1;
}

.btn-remove-item-pos:hover {
  color: #ef4444;
}

/* Billing Panel */
.pos-billing-area {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.billing-form-group {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

.flex-row-justify-between {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.btn-link-action-pos {
  background: transparent;
  border: none;
  color: #2563eb;
  font-size: 0.72rem;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
}

.btn-link-action-pos:hover {
  text-decoration: underline;
}

.billing-label {
  font-size: 0.7rem;
  font-weight: 700;
  color: #475569;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.billing-label.required::after {
  content: ' *';
  color: #ef4444;
}

.billing-input {
  padding: 0.5rem 0.75rem;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 0.82rem;
  outline: none;
  background-color: #ffffff;
  transition: border-color 0.2s;
}

.billing-input:focus {
  border-color: #2563eb;
}

.text-lg-input {
  font-size: 1.1rem !important;
}

/* Customer autocomplete dropdown list */
.customer-search-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.btn-clear-customer-pos {
  position: absolute;
  right: 10px;
  background: transparent;
  border: none;
  font-size: 1.1rem;
  font-weight: bold;
  color: #94a3b8;
  cursor: pointer;
}

.btn-clear-customer-pos:hover {
  color: #ef4444;
}

.customer-dropdown-pos {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background-color: #ffffff;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
  z-index: 150;
  max-height: 200px;
  overflow-y: auto;
}

.dropdown-item-pos {
  padding: 0.5rem 0.85rem;
  cursor: pointer;
  border-bottom: 1px solid #f1f5f9;
}

.dropdown-item-pos:hover {
  background-color: #f8fafc;
}

.selected-customer-details-pos {
  margin-top: 0.35rem;
  background-color: #f0fdf4;
  border: 1px solid #bbf7d0;
  border-radius: 6px;
  padding: 0.4rem 0.65rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.badge-membership {
  background-color: #10b981;
  color: white;
  font-size: 0.62rem;
  font-weight: 800;
  padding: 0.1rem 0.4rem;
  border-radius: 4px;
}

.cust-txt-pos {
  font-size: 0.75rem;
  font-weight: 600;
  color: #166534;
}

/* Voucher items row */
.voucher-input-row {
  display: flex;
  gap: 0.5rem;
}

.btn-apply-voucher-pos {
  background-color: #0f172a;
  color: white;
  border: none;
  padding: 0 0.85rem;
  border-radius: 8px;
  font-size: 0.8rem;
  font-weight: 700;
  cursor: pointer;
  transition: background-color 0.15s;
}

.btn-apply-voucher-pos:hover {
  background-color: #1e293b;
}

.applied-voucher-badge {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background-color: rgba(37, 99, 235, 0.05);
  border: 1px solid rgba(37, 99, 235, 0.2);
  border-radius: 6px;
  padding: 0.4rem 0.65rem;
  margin-top: 0.35rem;
}

.v-tag {
  font-weight: 700;
  font-size: 0.72rem;
  color: #2563eb;
  background-color: rgba(37, 99, 235, 0.1);
  padding: 0.15rem 0.4rem;
  border-radius: 4px;
}

.v-desc {
  flex-grow: 1;
}

.btn-remove-v-pos {
  background: transparent;
  border: none;
  font-size: 1.1rem;
  font-weight: bold;
  color: #94a3b8;
  cursor: pointer;
}

.btn-remove-v-pos:hover {
  color: #ef4444;
}

/* Payment selection */
.payment-radios-pos {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.35rem;
}

.pay-radio-card {
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  padding: 0.5rem 0.35rem;
  font-size: 0.76rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.25rem;
  cursor: pointer;
  background-color: #f8fafc;
  transition: all 0.2s;
  white-space: nowrap;
}

.pay-radio-card input {
  display: none;
}

.pay-radio-card.active {
  border-color: #2563eb;
  background-color: rgba(37, 99, 235, 0.08);
  color: #2563eb;
  box-shadow: 0 1px 3px rgba(37, 99, 235, 0.15);
}

/* Split Payment Configuration */
.split-payment-config-box {
  background: #f0fdf4;
  border: 1.5px solid #86efac;
  border-radius: 10px;
  padding: 0.65rem 0.75rem;
  margin-top: 0.4rem;
}

.quick-cash-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 0.3rem;
}

.quick-chip-btn {
  background: #ffffff;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0.2rem 0.45rem;
  font-size: 0.72rem;
  font-weight: 600;
  color: #334155;
  cursor: pointer;
  transition: all 0.15s ease;
  user-select: none;
}

.quick-chip-btn:hover {
  background: #f1f5f9;
  border-color: #94a3b8;
  color: #0f172a;
}

.quick-chip-btn:active {
  transform: scale(0.95);
  background: #e2e8f0;
}

/* Address Book Chips & Quick Save Styles */
.pos-address-chips-box {
  background: #eff6ff;
  border: 1px solid #bfdbfe;
  border-radius: 8px;
  padding: 0.4rem 0.6rem;
  margin-bottom: 0.35rem;
}

.pos-chips-label {
  font-size: 0.7rem;
  font-weight: 700;
  color: #1e40af;
  display: block;
  margin-bottom: 0.25rem;
}

.pos-address-chips-scroll {
  display: flex;
  gap: 0.35rem;
  overflow-x: auto;
  padding-bottom: 2px;
}

.pos-addr-chip-btn {
  background: #ffffff;
  border: 1px solid #93c5fd;
  border-radius: 6px;
  padding: 0.25rem 0.5rem;
  font-size: 0.72rem;
  color: #1e293b;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  white-space: nowrap;
  transition: all 0.15s ease;
  max-width: 260px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pos-addr-chip-btn:hover {
  background: #dbeafe;
  border-color: #3b82f6;
}

.pos-addr-chip-btn.active {
  background: #2563eb;
  border-color: #1d4ed8;
  color: #ffffff;
  font-weight: 600;
}

.chip-badge-def {
  background: #10b981;
  color: #ffffff;
  font-size: 0.6rem;
  font-weight: 700;
  padding: 1px 4px;
  border-radius: 3px;
}

.pos-addr-chip-btn.active .chip-badge-def {
  background: #ffffff;
  color: #10b981;
}

.chip-addr-title {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pos-full-addr-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 0.5rem;
  background: #ffffff;
  border: 1px dashed #cbd5e1;
  border-radius: 6px;
  padding: 0.35rem 0.5rem;
  font-size: 0.72rem;
  color: #475569;
}

.pos-full-addr-txt {
  flex-grow: 1;
}

.btn-save-addr-quick {
  background: #f1f5f9;
  border: 1px solid #cbd5e1;
  color: #0f172a;
  border-radius: 4px;
  padding: 0.15rem 0.45rem;
  font-size: 0.68rem;
  font-weight: 600;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.15s;
}

.btn-save-addr-quick:hover {
  background: #e2e8f0;
  color: #2563eb;
  border-color: #93c5fd;
}

.btn-use-addr-pos {
  background: #2563eb;
  color: #ffffff;
  border: none;
  border-radius: 4px;
  padding: 0.2rem 0.5rem;
  font-size: 0.72rem;
  font-weight: 600;
  cursor: pointer;
}

.btn-use-addr-pos:hover {
  background: #1d4ed8;
}

.btn-def-addr-pos {
  background: #f1f5f9;
  color: #475569;
  border: 1px solid #cbd5e1;
  border-radius: 4px;
  padding: 0.2rem 0.45rem;
  font-size: 0.72rem;
  cursor: pointer;
}

.btn-def-addr-pos:hover {
  background: #e2e8f0;
  color: #0f172a;
}

.btn-del-addr-pos {
  background: transparent;
  color: #ef4444;
  border: 1px solid #fecaca;
  border-radius: 4px;
  padding: 0.2rem 0.45rem;
  font-size: 0.72rem;
  cursor: pointer;
}

.btn-del-addr-pos:hover {
  background: #fee2e2;
}

/* Summary breakdown */
.billing-summary-box {
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 0.85rem;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  font-size: 0.82rem;
}

.summary-line {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #475569;
}

.manual-discount-input-wrapper {
  display: flex;
  align-items: center;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  background-color: #ffffff;
  padding-right: 0.5rem;
}

.input-discount-pos {
  width: 80px;
  border: none;
  padding: 0.25rem 0.5rem;
  font-size: 0.8rem;
  font-weight: 700;
  text-align: right;
  outline: none;
}

.input-discount-pos::-webkit-outer-spin-button,
.input-discount-pos::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.total-highlight {
  border-top: 1px solid #e2e8f0;
  padding-top: 0.65rem;
  margin-top: 0.2rem;
  font-weight: 700;
  font-size: 0.92rem;
}

.text-indigo { color: #2563eb; }
.text-lg { font-size: 1.1rem; }

.original-price-strike-receipt {
  text-decoration: line-through;
  color: #94a3b8 !important;
}

.item-promo-receipt-detail {
  color: #16a34a !important;
  font-size: 0.7rem;
  margin-top: 0.1rem;
}

/* Real-time Toast style */
.promo-rt-toast {
  position: fixed;
  top: 20px;
  right: 20px;
  background-color: #0f172a;
  color: #ffffff;
  padding: 0.85rem 1.25rem;
  border-radius: 12px;
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.15);
  z-index: 9999;
  border: 1px solid #1e293b;
  max-width: 320px;
}

.toast-content-pos {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.toast-icon {
  font-size: 1.4rem;
  background-color: rgba(245, 158, 11, 0.15);
  color: #f59e0b;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  flex-shrink: 0;
}

.toast-text-pos {
  display: flex;
  flex-direction: column;
}

.toast-title {
  font-size: 0.85rem;
}

.toast-desc {
  color: #94a3b8;
  line-height: 1.3;
}

/* Vue Fade Transition */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.35s ease, transform 0.35s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}

/* Summary breakdown - Modern & High-Contrast */
.billing-summary-box-modern {
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 1.15rem;
  display: flex;
  flex-direction: column;
  gap: 0.65rem;
  font-size: 0.85rem;
  box-shadow: 0 4px 15px -3px rgba(15, 23, 42, 0.04);
  position: relative;
  overflow: hidden;
  margin-bottom: 0.5rem;
}

.summary-box-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-weight: 800;
  color: #0f172a;
  border-bottom: 1px dashed #cbd5e1;
  padding-bottom: 0.5rem;
  margin-bottom: 0.3rem;
}

.summary-box-header .header-title {
  text-transform: uppercase;
  font-size: 0.75rem;
  letter-spacing: 0.5px;
}

.summary-line-modern {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #475569;
}

.summary-line-modern.discount-row {
  background-color: rgba(34, 197, 94, 0.04);
  border-radius: 8px;
  padding: 0.35rem 0.5rem;
  border-left: 3px solid #22c55e;
}

.summary-line-modern.total-discount-row {
  border-top: 1px dashed #e2e8f0;
  padding-top: 0.5rem;
  margin-top: 0.2rem;
}

.discount-bullet {
  display: inline-block;
  width: 6px;
  height: 6px;
  background-color: #22c55e;
  border-radius: 50%;
  margin-right: 0.25rem;
}

.member-tier-badge {
  background-color: #0f172a;
  color: #fbbf24;
  padding: 0.1rem 0.35rem;
  border-radius: 4px;
  font-size: 0.65rem;
  font-weight: 800;
  letter-spacing: 0.3px;
}

.voucher-code-badge {
  background-color: #2563eb;
  color: #ffffff;
  padding: 0.1rem 0.35rem;
  border-radius: 4px;
  font-size: 0.65rem;
  font-weight: 700;
  letter-spacing: 0.3px;
}

.auto-badge {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: #ffffff;
  padding: 0.1rem 0.35rem;
  border-radius: 4px;
  font-size: 0.65rem;
  font-weight: 700;
  box-shadow: 0 1px 3px rgba(16, 185, 129, 0.2);
}

.manual-discount-input-wrapper-modern {
  display: flex;
  align-items: center;
  border: 1.5px solid #cbd5e1;
  border-radius: 8px;
  background-color: #ffffff;
  padding-right: 0.5rem;
  transition: all 0.2s;
}

.manual-discount-input-wrapper-modern:focus-within {
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.input-discount-pos-modern {
  width: 90px;
  border: none;
  padding: 0.25rem 0.5rem;
  font-size: 0.82rem;
  font-weight: 800;
  color: #1e293b;
  text-align: right;
  outline: none;
}

.input-discount-pos-modern::-webkit-outer-spin-button,
.input-discount-pos-modern::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.summary-divider-modern {
  height: 1px;
  background-color: #e2e8f0;
  margin: 0.4rem 0;
}

.total-highlight-modern {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.25rem 0;
}

.line-label-total {
  font-size: 0.95rem;
  font-weight: 800;
  color: #0f172a;
}

.line-value-total {
  font-size: 1.3rem;
  font-weight: 900;
  color: #2563eb;
  letter-spacing: -0.5px;
}

/* Original price strike and badges inside cart */
.original-price-strike {
  text-decoration: line-through;
  color: #94a3b8;
  font-weight: normal;
}

.badge-discount-mini {
  background-color: #fee2e2;
  color: #ef4444;
  font-size: 0.7rem;
  font-weight: 700;
  padding: 0.1rem 0.25rem;
  border-radius: 4px;
  display: inline-block;
  vertical-align: middle;
}

/* Cash calculation box */
.cash-calculator-box {
  background-color: #fffbeb;
  border: 1px dashed #f59e0b;
  border-radius: 12px;
  padding: 0.85rem;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.calculator-row {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.change-highlight {
  display: flex;
  justify-content: space-between;
  font-size: 0.85rem;
  font-weight: 700;
  color: #475569;
  border-top: 1px solid rgba(245, 158, 11, 0.3);
  padding-top: 0.4rem;
}

.change-value {
  color: #10b981;
  font-size: 1.05rem;
}

.change-value.text-danger {
  color: #ef4444;
  font-size: 0.78rem;
}

/* POS checkout button */
.btn-pos-checkout {
  background-color: #10b981;
  color: white;
  padding: 0.75rem;
  border: none;
  border-radius: 10px;
  font-size: 0.92rem;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.2);
}

.btn-pos-checkout:hover:not(:disabled) {
  background-color: #059669;
}

.btn-pos-checkout:disabled {
  background-color: #cbd5e1;
  color: #94a3b8;
  cursor: not-allowed;
  box-shadow: none;
}

/* Modal overlays generic */
.modal-overlay-pos {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background-color: rgba(15, 23, 42, 0.6);
  display: flex;
  justify-content: center;
  align-items: flex-start;
  z-index: 1000;
  overflow-y: auto;
  padding: 2rem 0;
  box-sizing: border-box;
}

.modal-card-pos {
  background-color: #ffffff;
  border-radius: 16px;
  width: 450px;
  max-width: 90%;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  margin: auto;
  flex-shrink: 0;
}

.modal-header-pos {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.25rem 1.5rem;
  border-bottom: 1px solid #f1f5f9;
}

.modal-header-pos h3 {
  margin: 0;
  font-size: 1.05rem;
  font-weight: 700;
  color: #0f172a;
}

.modal-close-icon {
  background: transparent;
  border: none;
  font-size: 1.5rem;
  color: #94a3b8;
  cursor: pointer;
  line-height: 1;
}

.modal-close-icon:hover {
  color: #ef4444;
}

.modal-body-pos {
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.modal-body-pos.scroll-y-pos {
  max-height: 400px;
  overflow-y: auto;
}

.modal-body-pos.text-center-pos {
  text-align: center;
}

.form-group-pos {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.form-lbl-pos {
  font-size: 0.75rem;
  font-weight: 700;
  color: #475569;
}

.form-lbl-pos.required::after {
  content: ' *';
  color: #ef4444;
}

.modal-footer-pos {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  padding: 1.25rem 1.5rem;
  border-top: 1px solid #f1f5f9;
  background-color: #f8fafc;
}

.btn-cancel-pos {
  background-color: #ffffff;
  border: 1px solid #cbd5e1;
  color: #475569;
  padding: 0.55rem 1rem;
  border-radius: 8px;
  font-weight: 700;
  font-size: 0.82rem;
  cursor: pointer;
}

.btn-cancel-pos:hover {
  background-color: #f8fafc;
}

.btn-save-pos {
  background-color: #2563eb;
  border: none;
  color: #ffffff;
  padding: 0.55rem 1rem;
  border-radius: 8px;
  font-weight: 700;
  font-size: 0.82rem;
  cursor: pointer;
}

.btn-save-pos:hover:not(:disabled) {
  background-color: #1d4ed8;
}

.btn-save-pos:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* Voucher modal style customization */
.voucher-modal-card {
  width: 500px;
}

.vouchers-list-stack {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.voucher-item-card-pos {
  display: flex;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  overflow: hidden;
  background-color: #ffffff;
  position: relative;
  transition: border-color 0.2s;
}

.voucher-item-card-pos:hover:not(.disabled) {
  border-color: #2563eb;
}

.voucher-item-card-pos.disabled {
  opacity: 0.55;
  background-color: #f8fafc;
}

.voucher-item-card-pos.active-applied {
  border: 2px solid #10b981;
  background-color: #f0fdf4;
}

.btn-auto-apply-modal {
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  color: white;
  border: none;
  padding: 0.4rem 0.8rem;
  border-radius: 8px;
  font-size: 0.78rem;
  font-weight: 700;
  cursor: pointer;
  white-space: nowrap;
  transition: opacity 0.2s;
}

.btn-auto-apply-modal:hover {
  opacity: 0.9;
}

.v-card-left {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  color: white;
  width: 125px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 0.85rem 0.5rem;
  flex-shrink: 0;
  text-align: center;
  gap: 0.35rem;
}

.v-card-left.tier-bg-diamond {
  background: linear-gradient(135deg, #0284c7 0%, #0369a1 100%);
}

.v-card-left.tier-bg-gold {
  background: linear-gradient(135deg, #d97706 0%, #b45309 100%);
}

.v-card-left.tier-bg-silver {
  background: linear-gradient(135deg, #64748b 0%, #475569 100%);
}

.v-card-left.tier-bg-all {
  background: linear-gradient(135deg, #4f46e5 0%, #3730a3 100%);
}

.voucher-tier-badge {
  font-size: 0.65rem;
  font-weight: 800;
  padding: 2px 6px;
  border-radius: 4px;
  background: rgba(255, 255, 255, 0.25);
  color: #ffffff;
  letter-spacing: 0.3px;
  text-transform: uppercase;
}

.voucher-tier-badge.tier-diamond {
  background: #e0f2fe;
  color: #0369a1;
}

.voucher-tier-badge.tier-gold {
  background: #fef3c7;
  color: #92400e;
}

.voucher-tier-badge.tier-silver {
  background: #f1f5f9;
  color: #334155;
}

.voucher-tier-badge.tier-all {
  background: #ede9fe;
  color: #5b21b6;
}

.btn-applied-v-tag {
  position: absolute;
  right: 12px;
  bottom: 12px;
  background-color: #10b981;
  color: white;
  padding: 0.35rem 0.65rem;
  border-radius: 6px;
  font-size: 0.72rem;
  font-weight: 700;
}

.v-card-icon {
  font-size: 1.6rem;
}

.v-card-code {
  font-size: 0.82rem;
  letter-spacing: 0.5px;
}

.v-card-right {
  padding: 0.85rem 1rem;
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  position: relative;
}

.v-card-title-pos {
  font-size: 0.82rem;
  color: #0f172a;
  line-height: 1.3;
}

.btn-apply-v-direct {
  position: absolute;
  right: 12px;
  bottom: 12px;
  background-color: #0f172a;
  color: white;
  border: none;
  padding: 0.35rem 0.65rem;
  border-radius: 6px;
  font-size: 0.72rem;
  font-weight: 700;
  cursor: pointer;
}

.btn-apply-v-direct:hover:not(:disabled) {
  background-color: #1e293b;
}

.btn-apply-v-direct:disabled {
  background-color: #cbd5e1;
  color: #94a3b8;
  cursor: not-allowed;
}

/* QR scan style customization */
.qr-modal-card {
  width: 420px;
}

.qr-intro {
  font-size: 0.8rem;
  margin: 0 0 1rem 0;
}

.qr-code-wrapper {
  display: inline-block;
  position: relative;
  padding: 12px;
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  margin-bottom: 1rem;
}

.vietqr-img-mock {
  width: 190px;
  height: 190px;
  object-fit: contain;
}

.vietqr-fallback-box {
  width: 190px;
  height: 190px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #ffffff;
}

.qr-svg-simulated {
  position: relative;
}

.qr-logo-centered {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background-color: #ffffff;
  border: 2px solid #2563eb;
  color: #2563eb;
  font-size: 0.65rem;
  font-weight: 800;
  padding: 2px 4px;
  border-radius: 4px;
}

.pulse-ring {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border: 2px solid #10b981;
  border-radius: 12px;
  animation: pulse 2s cubic-bezier(0.4, 0, 0.6, 1) infinite;
  pointer-events: none;
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: .2; transform: scale(1.02); }
}

.bank-details-box {
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  padding: 0.85rem;
  text-align: left;
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
  margin-bottom: 1rem;
}

.b-row {
  display: flex;
  justify-content: space-between;
  font-size: 0.8rem;
}

.b-lbl {
  color: #64748b;
}

.b-val {
  color: #0f172a;
}

.status-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  font-size: 0.78rem;
  font-weight: 700;
  color: #10b981;
}

.spinner-small {
  width: 14px;
  height: 14px;
  border: 2px solid #f1f5f9;
  border-top-color: #10b981;
  border-radius: 50%;
  animation: spin .8s linear infinite;
}

/* Receipt Modal & K80 layouts */
.receipt-modal-card {
  width: 400px;
}

.receipt-scroll-area {
  max-height: 480px;
  overflow-y: auto;
  padding: 1rem 1.5rem !important;
  background-color: #efefef;
}

.thermal-receipt-layout {
  background-color: #ffffff;
  padding: 1.5rem;
  font-family: 'Courier New', Courier, monospace;
  font-size: 0.78rem;
  color: #000000;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.receipt-header {
  text-align: center;
}

.store-name {
  font-size: 1.1rem;
  font-weight: 900;
  margin: 0 0 0.35rem 0;
  letter-spacing: -0.5px;
}

.store-info {
  font-size: 0.7rem;
  margin: 0.15rem 0;
}

.receipt-title {
  font-size: 0.9rem;
  font-weight: 800;
  margin: 0.5rem 0 0.25rem 0;
}

.receipt-code, .receipt-date {
  font-size: 0.7rem;
  margin: 0.15rem 0;
}

.dashed-line {
  border-top: 1px dashed #000000;
  margin: 0.65rem 0;
}

.receipt-meta {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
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

.receipt-summary-calc {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.calc-row-receipt {
  display: flex;
  justify-content: space-between;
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

.receipt-footer {
  text-align: center;
  margin-top: 0.85rem;
}

.thank-you {
  font-weight: 800;
  margin: 0 0 0.25rem 0;
}

.powered-by {
  font-size: 0.65rem;
  color: #555555;
  margin: 0 0 0.5rem 0;
}

.mock-barcode {
  font-size: 0.85rem;
  letter-spacing: 2px;
}

.btn-print-receipt-pos {
  background-color: #10b981;
  color: white;
  border: none;
  padding: 0.55rem 1rem;
  border-radius: 8px;
  font-weight: 700;
  font-size: 0.82rem;
  cursor: pointer;
}

.btn-print-receipt-pos:hover {
  background-color: #059669;
}

.font-bold { font-weight: 600; }
.text-dark { color: #0f172a; }
.text-muted { color: #64748b; }
.text-xs { font-size: 0.75rem; }
.text-sm { font-size: 0.875rem; }
.text-lg { font-size: 1.15rem; }
.w-full { width: 100%; }
.flex-grow { flex-grow: 1; }
.relative { position: relative; }

/* Scrollable POS Inputs & Sticky bottom Styles */
.pos-billing-inputs-scroll {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.pos-billing-sticky-bottom {
  display: flex;
  flex-direction: column;
  gap: 0.65rem;
  border-top: 1px solid #f1f5f9;
  padding-top: 0.75rem;
}

/* Customer Type Tabs styling */
.customer-type-tabs {
  display: flex;
  background-color: #f1f5f9;
  border-radius: 8px;
  padding: 0.2rem;
  gap: 0.25rem;
}

.cust-type-btn {
  flex: 1;
  padding: 0.45rem;
  border: none;
  background: transparent;
  border-radius: 6px;
  font-size: 0.78rem;
  font-weight: 700;
  color: #64748b;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.35rem;
  transition: all 0.15s;
}

.cust-type-btn.active {
  background-color: #ffffff;
  color: #0f172a;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.guest-info-row {
  display: flex;
  gap: 0.5rem;
}

.guest-field {
  display: flex;
  flex-direction: column;
}

/* Format Toggle Styles */
.receipt-format-toggle {
  display: flex;
  background-color: #f1f5f9;
  border-radius: 8px;
  padding: 3px;
  gap: 4px;
  margin-right: 1.5rem;
}

.format-toggle-btn {
  border: none;
  background: transparent;
  padding: 6px 14px;
  border-radius: 6px;
  font-size: 0.8rem;
  font-weight: 600;
  color: #64748b;
  cursor: pointer;
  transition: all 0.2s ease;
}

.format-toggle-btn.active {
  background-color: #ffffff;
  color: #0f172a;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.format-toggle-btn:hover:not(.active) {
  color: #0f172a;
}

.receipt-modal-card.a5-modal-width {
  width: 760px;
  max-width: 95vw;
}

/* A5 Invoice Layout Styles */
.a5-invoice-layout {
  background-color: #ffffff;
  padding: 2rem;
  font-family: 'Times New Roman', Times, serif;
  color: #000000;
  box-sizing: border-box;
  width: 100%;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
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
  width: 280px;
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

/* Delivery Section Styles for POS */
.delivery-toggle-container {
  display: flex;
  background: #f1f5f9;
  padding: 3px;
  border-radius: 10px;
  gap: 4px;
  margin-top: 0.25rem;
}

.delivery-toggle-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.35rem;
  padding: 0.45rem 0.65rem;
  font-size: 0.8rem;
  font-weight: 700;
  border-radius: 8px;
  border: none;
  background: transparent;
  color: #64748b;
  cursor: pointer;
  transition: all 0.15s ease;
}

.delivery-toggle-btn.active {
  background: #ffffff;
  color: #2563eb;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}

.delivery-details-box {
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 0.85rem;
  margin-top: -0.25rem;
  margin-bottom: 0.75rem;
  display: flex;
  flex-direction: column;
  gap: 0.65rem;
}

.delivery-carriers-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.5rem;
}

.carrier-radio-card-pos {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  padding: 0.6rem 0.75rem;
  background: #ffffff;
  border: 1.5px solid #cbd5e1;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.15s ease;
  position: relative;
}

.carrier-radio-card-pos:hover {
  border-color: #94a3b8;
  background: #f8fafc;
}

.carrier-radio-card-pos.active {
  border-color: #2563eb;
  background: #eff6ff;
}

.carrier-header-pos {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.carrier-name-pos {
  font-size: 0.82rem;
  font-weight: 700;
  color: #1e293b;
}

.carrier-time-pos {
  font-size: 0.72rem;
  color: #64748b;
}

.carrier-fee-badge-pos {
  font-size: 0.8rem;
  font-weight: 700;
  color: #2563eb;
  margin-top: 0.2rem;
}

.delivery-payment-modes {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 0.5rem;
}

.deliv-pay-card {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.35rem;
  padding: 0.45rem 0.65rem;
  background: #ffffff;
  border: 1.5px solid #cbd5e1;
  border-radius: 8px;
  cursor: pointer;
  font-size: 0.78rem;
  font-weight: 600;
  color: #475569;
  transition: all 0.15s ease;
}

.deliv-pay-card.active {
  border-color: #10b981;
  background: #ecfdf5;
  color: #047857;
}

.deliv-pay-card input[type="radio"] {
  display: none;
}
</style>

<!-- GLOBAL PRINT STYLESHEET EXCLUSION -->
<style>
@media print {
  /* Hide background application elements and sidebar completely to avoid extra pages */
  .admin-sidebar, 
  .admin-header, 
  .pos-grid, 
  .panel-header-pos,
  .modal-overlay-pos:not(.no-print-overlay),
  .modal-header-pos, 
  .modal-footer-pos, 
  .no-print-footer,
  .receipt-format-toggle,
  .no-print-overlay button {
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

  .modal-overlay-pos.no-print-overlay {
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
