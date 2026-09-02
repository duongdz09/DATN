<template>
  <div class="product-detail-page">
    <div v-if="loading" class="loading-state">
      <div class="spinner-blue"></div>
      <p>Đang tải chi tiết sản phẩm...</p>
    </div>

    <div class="product-detail-container" v-else-if="product">
      <!-- Breadcrumb -->
      <div class="breadcrumb-gofit">
        <router-link to="/">Trang Chủ</router-link>
        <span class="separator">›</span>
        <router-link :to="{ path: '/products', query: { category: product.idDanhMuc } }">{{ product.tenDanhMuc || 'Sản Phẩm' }}</router-link>
        <span class="separator">›</span>
        <span class="current">{{ product.tenSanPham }}</span>
      </div>

      <div class="detail-grid">
        <!-- Visual Column (Left Column) -->
        <div class="visuals-column">
          <div class="product-visuals">
            <!-- Red Discount Tag on image -->
            <span class="gallery-discount-badge" v-if="priceInfo.hasDiscount">-{{ priceInfo.discountPercent }}%</span>
            
            <!-- Gallery navigation arrows -->
            <button @click="prevImage" class="gallery-nav-btn prev-btn" v-if="galleryImages.length > 1">‹</button>
            
            <img 
              :src="galleryImages[activeImageIndex]" 
              alt="Product image" 
              class="product-image-large" 
              @error="handleImageError"
            />
            
            <button @click="nextImage" class="gallery-nav-btn next-btn" v-if="galleryImages.length > 1">›</button>
          </div>
          
          <!-- Thumbnails Row -->
          <div class="thumbnails-gallery-row" v-if="galleryImages.length > 1">
            <div 
              v-for="(img, idx) in galleryImages" 
              :key="idx" 
              :class="['thumb-wrapper', { active: activeImageIndex === idx }]"
              @click="selectImage(idx)"
            >
              <img :src="img" alt="Thumbnail" class="thumb-img" @error="handleImageError" />
            </div>
          </div>

          <!-- Brand Warranties row matching GOFIT styling -->
          <div class="brand-warranties-row">
            <div class="warranty-card">
              <span class="warranty-icon">🚚</span>
              <span class="warranty-text">Giao trong 24h</span>
            </div>
            <div class="warranty-card">
              <span class="warranty-icon">🛡️</span>
              <span class="warranty-text">Bảo hành 2 năm</span>
            </div>
            <div class="warranty-card">
              <span class="warranty-icon">💳</span>
              <span class="warranty-text">Thanh toán linh hoạt</span>
            </div>
          </div>
        </div>

        <!-- Details Column (Right Column) -->
        <div class="product-info-panel">
          <div class="brand-fav-row">
            <span class="brand-category">{{ product.tenThuongHieu || 'KIPRUN' }}</span>
            <!-- Quick share / like mock buttons -->
            <div class="quick-actions-fav">
              <button class="btn-fav-icon" title="Yêu thích">♡</button>
              <button class="btn-share-icon" title="Chia sẻ">➦</button>
            </div>
          </div>
          <h1 class="product-title">{{ product.tenSanPham }}</h1>
          <div class="product-code-header" style="margin-top: 0.35rem; margin-bottom: 0.65rem; font-size: 0.88rem; color: #64748b;">
            Mã SP: <strong style="color: #0f172a; font-family: monospace; background-color: #f1f5f9; padding: 0.2rem 0.45rem; border-radius: 4px; font-size: 0.82rem; font-weight: 600; border: 1px solid #e2e8f0;">{{ activeVariant?.maSku || 'N/A' }}</strong>
          </div>
          <p class="product-sub-desc">{{ product.tenDanhMuc || 'Giày Chạy Bộ Đường Trường Carbon' }}</p>
          
          <!-- Star Ratings row -->
          <div class="ratings-row" v-if="product" @click="scrollToReviews" style="cursor: pointer;" title="Xem các đánh giá từ người mua">
            <div class="stars-list">
              <span 
                v-for="starIdx in 5" 
                :key="starIdx" 
                :class="starIdx <= productRating.stars ? 'star-active' : 'star-inactive'"
              >
                ★
              </span>
            </div>
            <span class="rating-val">{{ productRating.value }}</span>
            <span class="rating-count">({{ productRating.count }} đánh giá)</span>
            <span class="view-all-reviews-link">Xem tất cả ↓</span>
          </div>
          
          <!-- Price display row -->
          <div class="price-details-layout">
            <span class="price-val">{{ formatPrice(priceInfo.currentPrice) }}</span>
            <span class="price-original" v-if="priceInfo.hasDiscount">{{ formatPrice(priceInfo.originalPrice) }}</span>
            <span class="price-discount-badge" v-if="priceInfo.hasDiscount">-{{ priceInfo.discountPercent }}%</span>
          </div>

          <!-- Color Swatch Selectors -->
          <div class="option-section-layout">
            <div class="option-section-header">
              <span class="option-section-name">Màu sắc: <strong class="color-navy-label">{{ selectedColor || 'Chưa chọn' }}</strong></span>
            </div>
            <div class="color-circles-grid">
              <button 
                v-for="color in uniqueColors" 
                :key="color.name" 
                :class="['color-circle-btn', { active: selectedColor == color.name, disabled: isColorDisabled(color.name) }]"
                :style="{ backgroundColor: color.hex }"
                @click="selectColor(color.name)"
                :title="color.name"
                :disabled="isColorDisabled(color.name)"
              >
                <span class="active-dot" v-if="selectedColor == color.name"></span>
              </button>
            </div>
          </div>

          <!-- Size Swatch Selectors -->
          <div class="option-section-layout">
            <div class="option-section-header">
              <span class="option-section-name">Chọn cỡ giày</span>
              <a href="#" @click.prevent="showSizeGuideModal = true" class="size-guide-link">📏 Hướng dẫn chọn size</a>
            </div>
            <div class="sizes-box-grid">
              <button 
                v-for="size in uniqueSizes" 
                :key="size" 
                :class="['size-box-btn', getSizeStockClass(size), { active: selectedSize == size }]"
                @click="selectSize(size)"
                :disabled="isSizeDisabledAllColors(size)"
              >
                {{ size }}
                <!-- Orange stock tag badge above the button -->
                <span class="size-stock-tag" v-if="getSizeStockCount(size) > 0 && getSizeStockCount(size) <= 3">
                  {{ getSizeStockCount(size) }} còn
                </span>
                <span class="diagonal-strike" v-if="getSizeStockClass(size) === 'outofstock'"></span>
              </button>
            </div>
            <div class="sizes-legend-row">
              <span class="legend-item"><span class="legend-box status-instock"></span>Còn hàng</span>
              <span class="legend-item"><span class="legend-box status-lowstock"></span>Sắp hết</span>
              <span class="legend-item"><span class="legend-box status-outofstock"></span>Hết hàng</span>
            </div>
            <div v-if="sizeValidationError" class="inline-size-validation-error">
              ⚠️ Vui lòng chọn kích cỡ giày trước khi thêm vào giỏ hàng!
            </div>
          </div>

          <!-- Stock Status Info -->
          <div class="stock-status-row" v-if="activeVariant">
            <span v-if="maxSelectableQty > 0" class="instock-status-badge">
              Còn hàng (Sẵn sàng giao nhận trong kho: {{ maxSelectableQty }} sản phẩm)
            </span>
            <span v-else-if="activeVariant.soLuongTon > 0 && maxSelectableQty === 0" class="instock-status-badge" style="background-color: #f59e0b; color: white;">
              ⚠️ Bạn đã thêm toàn bộ tồn kho ({{ activeVariant.soLuongTon }} sản phẩm) vào giỏ hàng
            </span>
            <span v-else class="outofstock-status-badge">
              Hết hàng tại cửa hàng trực tuyến
            </span>
          </div>

          <!-- Quantity selector row -->
          <div class="quantity-selector-section" v-if="activeVariant && activeVariant.soLuongTon > 0">
            <span class="quantity-label">Số lượng:</span>
            <div class="qty-control-wrapper" v-if="maxSelectableQty > 0">
              <button @click="decreaseQty" class="qty-adjust-btn" :disabled="quantity <= 1">-</button>
              <input 
                type="number" 
                v-model.number="quantity" 
                @input="handleQuantityInput"
                @blur="handleQuantityBlur"
                class="qty-input-field" 
                min="1" 
                :max="maxSelectableQty" 
              />
              <button @click="increaseQty" class="qty-adjust-btn" :disabled="quantity >= maxSelectableQty">+</button>
            </div>
            <div v-else class="max-qty-reached-notice" style="color: #ef4444; font-size: 0.85rem; font-weight: 600; margin-top: 0.25rem;">
              ⚠️ Bạn đã thêm tối đa số lượng tồn kho ({{ activeVariant.soLuongTon }} đôi) của sản phẩm này vào giỏ hàng!
            </div>
          </div>

          <!-- Action buttons row -->
          <div class="action-buttons-layout-vertical">
            <button 
              @click="addToCart" 
              class="btn-action-add-to-cart"
              :disabled="(selectedSize && activeVariant && activeVariant.soLuongTon <= 0) || (activeVariant && maxSelectableQty === 0)"
            >
              🛒 THÊM VÀO GIỎ HÀNG
            </button>
            
            <button 
              @click="buyNow" 
              class="btn-action-buy-now"
              :disabled="(selectedSize && activeVariant && activeVariant.soLuongTon <= 0) || (activeVariant && maxSelectableQty === 0)"
            >
              MUA NGAY (COD / VNPAY)
            </button>

            <!-- AI Shoe Try-On trigger button -->
            <button 
              @click="openAIShoeTryOn" 
              class="btn-action-ai-shoe-try-on"
              type="button"
            >
              ✨ THỬ GIÀY TRÊN MODEL AI
            </button>
          </div>

          <!-- Highlight Specs Card (CÔNG NGHỆ NỔI BẬT) -->
          <div class="highlight-specs-panel">
            <h4 class="specs-panel-title">⚡ THÔNG SỐ SẢN PHẨM</h4>
            <ul class="specs-bullets-list">
              <li v-if="product.tenThuongHieu">Thương hiệu: <strong>{{ product.tenThuongHieu }}</strong></li>
              <li v-if="product.tenDanhMuc">Danh mục: <strong>{{ product.tenDanhMuc }}</strong></li>
              <li v-if="product.tenChatLieu">Chất liệu: <strong>{{ product.tenChatLieu }}</strong></li>
              <li v-if="product.tenDeGiay">Đế giày: <strong>{{ product.tenDeGiay }}</strong></li>
              <li v-if="product.tenCoGiay">Cổ giày: <strong>{{ product.tenCoGiay }}</strong></li>
              <li v-if="product.khoiLuongGram">Trọng lượng: <strong>{{ product.khoiLuongGram }}g</strong></li>
            </ul>
          </div>
          
          <p class="product-description-text">
            {{ product.moTaChiTiet || 'Sản phẩm giày thể thao cao cấp chính hãng từ thương hiệu hàng đầu, mang lại sự thoải mái tối ưu cho từng vận động.' }}
          </p>

          <div class="product-metadata-footer">
            <span class="meta-item">Danh mục: <router-link :to="{ path: '/products', query: { category: product.idDanhMuc } }" class="meta-link-cat">{{ product.tenDanhMuc || 'N/A' }}</router-link></span>
          </div>
        </div>
      </div>

      <!-- ============================================== -->
      <!-- SECTION 1: SẢN PHẨM TƯƠNG TỰ (SIMILAR PRODUCTS) -->
      <!-- ============================================== -->
      <div class="related-products-section-gofit" v-if="relatedProducts.length > 0">
        <h3 class="section-title-gofit">👟 SẢN PHẨM TƯƠNG TỰ</h3>
        <div class="grid-products-gofit">
          <div 
            v-for="p in relatedProducts" 
            :key="p.id" 
            class="product-card-gofit"
            @click="router.push(`/products/${p.id}`)"
          >
            <div class="prod-img-wrapper">
              <div class="prod-badges-stack">
                <span v-if="getProductPriceInfo(p).hasDiscount" class="prod-tag-sale">
                  -{{ getProductPriceInfo(p).discountPercent }}%
                </span>
              </div>
              <img 
                :src="getProductImage(p)" 
                alt="Product image" 
                class="prod-image-main" 
                @error="handleImageError"
              />
            </div>
            
            <div class="prod-details">
              <div class="brand-rating-row">
                <span class="prod-brand">{{ p.tenThuongHieu || 'GOFIT' }}</span>
                <div class="mini-stars">
                  <span class="star-active">★</span>
                  <span class="rating-val-mini">4.8</span>
                </div>
              </div>
              
              <h3 class="prod-title-name">{{ p.tenSanPham }}</h3>
              
              <p class="specs-gofit">
                {{ p.tenChatLieu || 'Vải Mesh' }} • {{ p.tenDeGiay || 'Cao su' }}
              </p>

              <div class="price-display-box">
                <span class="price-discounted">{{ formatPrice(getProductPriceInfo(p).currentPrice) }}</span>
                <span v-if="getProductPriceInfo(p).hasDiscount" class="price-original-mini">
                  {{ formatPrice(getProductPriceInfo(p).originalPrice) }}
                </span>
              </div>

              <div class="prod-sizes-row">
                <span 
                  v-for="sz in getUniqueSizes(p)" 
                  :key="sz" 
                  class="size-mini-badge"
                >
                  {{ sz }}
                </span>
              </div>

              <div class="prod-footer-row">
                <span :class="['stock-status-tag-mini', getProductStockStatus(p).class]">
                  {{ getProductStockStatus(p).text }}
                </span>
                <button 
                  class="btn-add-cart-gofit"
                  title="Xem chi tiết & chọn kích cỡ"
                  @click.stop="router.push(`/products/${p.id}`)"
                >
                  ›
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- ============================================== -->
      <!-- SECTION 2: COMBO THƯỜNG MUA CÙNG (BUY TOGETHER) -->
      <!-- ============================================== -->
      <div class="frequently-bought-section-gofit" v-if="frequentlyBoughtTogether.length > 0">
        <h3 class="section-title-gofit">🛍️ THƯỜNG MUA CÙNG</h3>
        <p class="section-subtitle-gofit">Tiết kiệm thời gian phối đồ. Đang có sẵn trọn bộ combo sản phẩm tối ưu:</p>
        
        <div class="combo-builder-container">
          <div class="combo-items-list-vertical">
            <!-- Item 1: Main Product -->
            <div class="combo-item-row-vertical active-item">
              <div class="combo-checkbox-col">
                <input type="checkbox" v-model="currentProductChecked" class="combo-item-checkbox" />
              </div>
              <div class="combo-thumb-col">
                <img :src="galleryImages[0] || '/gofit_default_shoe.png'" alt="Current item" class="combo-item-thumb-vertical" />
              </div>
              <div class="combo-info-col">
                <div class="combo-info-header">
                  <span class="combo-item-badge">Sản phẩm này</span>
                  <span class="combo-item-brand">{{ product.tenThuongHieu || 'GOFIT' }}</span>
                </div>
                <h4 class="combo-item-title-vertical">{{ product.tenSanPham }}</h4>
                <div class="combo-item-price-vertical">
                  <span class="current-price">{{ formatPrice(priceInfo.currentPrice) }}</span>
                </div>
              </div>
            </div>

            <!-- Item 2 & 3: Related Products -->
            <div 
              v-for="item in frequentlyBoughtTogether" 
              :key="item.id" 
              class="combo-item-row-vertical"
              :class="{ 'item-unchecked': !item.checked }"
            >
              <div class="combo-checkbox-col">
                <input type="checkbox" v-model="item.checked" class="combo-item-checkbox" />
              </div>
              <div class="combo-thumb-col">
                <img :src="getProductImage(item.productObj)" alt="Combo item" class="combo-item-thumb-vertical" @error="handleImageError" />
              </div>
              <div class="combo-info-col">
                <div class="combo-info-header">
                  <span class="combo-item-brand">{{ item.tenThuongHieu || 'GOFIT' }}</span>
                </div>
                <h4 class="combo-item-title-vertical">{{ item.tenSanPham }}</h4>
                <div class="combo-item-price-vertical">
                  <span class="current-price">{{ formatPrice(item.price) }}</span>
                  <span class="original-price" v-if="item.originalPrice > item.price">
                    {{ formatPrice(item.originalPrice) }}
                  </span>
                </div>
              </div>
            </div>
          </div>

          <div class="combo-action-box">
            <div class="combo-summary-details">
              <p class="combo-total-label">Tổng cộng ({{ comboTotalCount }} món):</p>
              <p class="combo-total-price-val">{{ formatPrice(comboTotalPrice) }}</p>
              <p class="combo-saving-notice" v-if="currentProductChecked && comboTotalCount > 1">
                ⚡ Đặt mua ngay để nhận ưu đãi combo từ thương hiệu.
              </p>
            </div>
            <button 
              @click="addComboToCart" 
              class="btn-buy-combo-gofit"
              :disabled="comboTotalCount === 0"
            >
              🛍️ THÊM COMBO VÀO GIỎ HÀNG
            </button>
          </div>
        </div>
      </div>

      <!-- ============================================== -->
      <!-- SECTION 3: KHÁCH HÀNG THƯỜNG XEM THÊM          -->
      <!-- ============================================== -->
      <div class="customers-also-viewed-section-gofit" v-if="rotatedProducts.length > 0">
        <h3 class="section-title-gofit">🔥 KHÁCH HÀNG THƯỜNG XEM THÊM</h3>
        <p class="section-subtitle-gofit">Gợi ý các sản phẩm bán chạy được người dùng đánh giá cao nhất:</p>
        <div class="grid-products-gofit">
          <div 
            v-for="p in rotatedProducts" 
            :key="p.id" 
            class="product-card-gofit"
            @click="router.push(`/products/${p.id}`)"
          >
            <div class="prod-img-wrapper">
              <div class="prod-badges-stack">
                <span v-if="getProductPriceInfo(p).hasDiscount" class="prod-tag-sale">
                  -{{ getProductPriceInfo(p).discountPercent }}%
                </span>
                <span class="prod-tag-bestseller">🔥 Hot</span>
              </div>
              <img 
                :src="getProductImage(p)" 
                alt="Product image" 
                class="prod-image-main" 
                @error="handleImageError"
              />
            </div>
            
            <div class="prod-details">
              <div class="brand-rating-row">
                <span class="prod-brand">{{ p.tenThuongHieu || 'GOFIT' }}</span>
                <div class="mini-stars">
                  <span class="star-active">★</span>
                  <span class="rating-val-mini">4.9</span>
                </div>
              </div>
              
              <h3 class="prod-title-name">{{ p.tenSanPham }}</h3>
              
              <p class="specs-gofit">
                {{ p.tenChatLieu || 'Vải Mesh' }} • {{ p.tenDeGiay || 'Cao su' }}
              </p>

              <div class="price-display-box">
                <span class="price-discounted">{{ formatPrice(getProductPriceInfo(p).currentPrice) }}</span>
                <span v-if="getProductPriceInfo(p).hasDiscount" class="price-original-mini">
                  {{ formatPrice(getProductPriceInfo(p).originalPrice) }}
                </span>
              </div>

              <div class="prod-sizes-row">
                <span 
                  v-for="sz in getUniqueSizes(p)" 
                  :key="sz" 
                  class="size-mini-badge"
                >
                  {{ sz }}
                </span>
              </div>

              <div class="prod-footer-row">
                <span :class="['stock-status-tag-mini', getProductStockStatus(p).class]">
                  {{ getProductStockStatus(p).text }}
                </span>
                <button 
                  class="btn-add-cart-gofit"
                  title="Xem chi tiết & chọn kích cỡ"
                  @click.stop="router.push(`/products/${p.id}`)"
                >
                  ›
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- ============================================== -->
      <!-- SECTION 4: ĐÁNH GIÁ SẢN PHẨM (REVIEWS & RATING) -->
      <!-- ============================================== -->
      <div id="customer-reviews-section" class="product-reviews-section-gofit" style="margin-top: 3rem; background: #ffffff; padding: 2.25rem 2rem; border-radius: 20px; border: 1px solid #e2e8f0; box-shadow: 0 4px 6px -1px rgba(0,0,0,0.03);">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.5rem; flex-wrap: wrap; gap: 1rem;">
          <div>
            <h3 class="section-title-gofit" style="font-size: 1.35rem; font-weight: 900; color: #0f172a; margin: 0 0 0.35rem; display: flex; align-items: center; gap: 0.5rem;">
              <span>⭐</span> ĐÁNH GIÁ SẢN PHẨM
            </h3>
            <p class="section-subtitle-gofit" style="font-size: 0.88rem; color: #64748b; margin: 0;">
              Nhận xét chân thực từ những khách hàng đã mua và trải nghiệm tại GOFIT Store
            </p>
          </div>
          <button 
            @click="openWriteReviewModal" 
            style="background: linear-gradient(135deg, #2563eb, #1d4ed8); color: #ffffff; border: none; padding: 0.65rem 1.35rem; border-radius: 12px; font-weight: 800; font-size: 0.9rem; cursor: pointer; display: flex; align-items: center; gap: 0.5rem; box-shadow: 0 4px 10px rgba(37,99,235,0.25);"
          >
            <span>✍️</span> Viết đánh giá sản phẩm
          </button>
        </div>

        <!-- Rating Overview & Breakdown Card -->
        <div class="reviews-summary-card" style="display: flex; align-items: center; gap: 2.5rem; background: #f8fafc; padding: 1.75rem 2rem; border-radius: 18px; border: 1px solid #e2e8f0; margin-bottom: 2rem; flex-wrap: wrap;">
          <!-- Left Col: Overall Score -->
          <div class="score-overall-col" style="display: flex; flex-direction: column; align-items: center; padding-right: 2.5rem; border-right: 1px solid #cbd5e1; min-width: 170px;">
            <div style="display: flex; align-items: baseline; gap: 0.35rem;">
              <span class="score-large" style="font-size: 3.25rem; font-weight: 900; color: #ea580c; line-height: 1;">{{ productReviewStats?.diemTrungBinh || 5.0 }}</span>
              <span style="font-size: 1.25rem; font-weight: 700; color: #94a3b8;">/ 5</span>
            </div>
            <div class="stars-gold-large" style="margin: 0.4rem 0; font-size: 1.35rem; color: #cbd5e1;">
              <span v-for="s in 5" :key="s" :style="{ color: s <= Math.round(productReviewStats?.diemTrungBinh || 5.0) ? '#f59e0b' : '#cbd5e1' }">★</span>
            </div>
            <span class="total-count-lbl" style="font-size: 0.85rem; font-weight: 700; color: #64748b;">
              {{ productReviewStats?.soDanhGia || productReviewsList.length }} lượt đánh giá
            </span>
          </div>

          <!-- Middle Col: Star Breakdown Progress Bars -->
          <div class="breakdown-bars-col" style="flex: 1; min-width: 250px; display: flex; flex-direction: column; gap: 0.45rem;">
            <div v-for="star in [5, 4, 3, 2, 1]" :key="star" style="display: flex; align-items: center; gap: 0.75rem; font-size: 0.85rem;">
              <span style="width: 45px; font-weight: 700; color: #475569;">{{ star }} sao</span>
              <div style="flex: 1; height: 9px; background: #e2e8f0; border-radius: 6px; overflow: hidden;">
                <div 
                  :style="{ 
                    width: productReviewStats?.soDanhGia ? ((productReviewStats['soSao' + star] || 0) / productReviewStats.soDanhGia * 100) + '%' : (star === 5 ? '100%' : '0%'), 
                    height: '100%', 
                    background: '#f59e0b', 
                    borderRadius: '6px', 
                    transition: 'width 0.4s ease' 
                  }"
                ></div>
              </div>
              <span style="width: 30px; text-align: right; font-weight: 700; color: #64748b; font-size: 0.82rem;">
                {{ productReviewStats ? (productReviewStats['soSao' + star] || 0) : 0 }}
              </span>
            </div>
          </div>
        </div>

        <!-- Star Filter Pills Bar -->
        <div class="star-filter-pills-col" style="display: flex; gap: 0.6rem; flex-wrap: wrap; margin-bottom: 1.5rem;">
          <button 
            :style="{ background: reviewsStarFilter === 0 ? '#2563eb' : '#ffffff', color: reviewsStarFilter === 0 ? '#ffffff' : '#475569', border: '1px solid #cbd5e1', padding: '0.5rem 1.15rem', borderRadius: '20px', fontWeight: '700', fontSize: '0.85rem', cursor: 'pointer', transition: 'all 0.15s' }"
            @click="filterCustomerReviewsStar(0)"
          >
            Tất cả ({{ productReviewStats?.soDanhGia || productReviewsList.length }})
          </button>
          <button 
            v-for="star in [5, 4, 3, 2, 1]" 
            :key="star"
            :style="{ background: reviewsStarFilter === star ? '#2563eb' : '#ffffff', color: reviewsStarFilter === star ? '#ffffff' : '#475569', border: '1px solid #cbd5e1', padding: '0.5rem 1.15rem', borderRadius: '20px', fontWeight: '700', fontSize: '0.85rem', cursor: 'pointer', transition: 'all 0.15s' }"
            @click="filterCustomerReviewsStar(star)"
          >
            {{ star }} sao ★ ({{ productReviewStats ? (productReviewStats['soSao' + star] || 0) : 0 }})
          </button>
          <button 
            :style="{ background: reviewsStarFilter === -1 ? '#2563eb' : '#ffffff', color: reviewsStarFilter === -1 ? '#ffffff' : '#475569', border: '1px solid #cbd5e1', padding: '0.5rem 1.15rem', borderRadius: '20px', fontWeight: '700', fontSize: '0.85rem', cursor: 'pointer', transition: 'all 0.15s' }"
            @click="filterCustomerReviewsStar(-1)"
          >
            📷 Có hình ảnh ({{ productReviewStats?.coHinhAnh || 0 }})
          </button>
        </div>

        <!-- Customer Reviews List Feed -->
        <div v-if="reviewsLoading" style="text-align: center; padding: 3rem 1rem; color: #64748b;">
          <div style="font-size: 2rem; margin-bottom: 0.5rem;">⏳</div>
          <p style="margin: 0; font-weight: 600;">Đang tải danh sách nhận xét khách hàng...</p>
        </div>

        <div v-else-if="displayReviewsList.length === 0" style="text-align: center; padding: 3rem 2rem; background: #fafafa; border-radius: 16px; border: 1.5px dashed #cbd5e1; color: #64748b;">
          <div style="font-size: 2.5rem; margin-bottom: 0.5rem;">💬</div>
          <h4 style="margin: 0 0 0.35rem; color: #0f172a; font-weight: 800;">Chưa có đánh giá nào cho bộ lọc này</h4>
          <p style="margin: 0 0 1rem; font-size: 0.88rem;">Hãy là người đầu tiên chia sẻ cảm nhận về đôi giày này bạn nhé!</p>
          <button @click="openWriteReviewModal" style="background: #2563eb; color: #ffffff; border: none; padding: 0.5rem 1.25rem; border-radius: 10px; font-weight: 700; font-size: 0.85rem; cursor: pointer;">
            ✍️ Viết đánh giá ngay
          </button>
        </div>

        <div v-else class="customer-reviews-feed" style="display: flex; flex-direction: column; gap: 1.25rem;">
          <div 
            v-for="rev in displayReviewsList" 
            :key="rev.id" 
            class="customer-review-card"
            style="background: #ffffff; border: 1px solid #e2e8f0; border-radius: 16px; padding: 1.5rem; box-shadow: 0 2px 4px rgba(0,0,0,0.02); transition: box-shadow 0.2s;"
          >
            <!-- Card Header: User Info & Stars -->
            <div class="rev-card-header" style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 0.85rem; flex-wrap: wrap; gap: 0.75rem;">
              <div class="rev-user-info" style="display: flex; align-items: center; gap: 0.85rem;">
                <div class="rev-avatar" style="width: 42px; height: 42px; border-radius: 50%; background: linear-gradient(135deg, #3b82f6, #1d4ed8); color: #ffffff; font-weight: 800; display: flex; align-items: center; justify-content: center; font-size: 1rem; flex-shrink: 0; box-shadow: 0 2px 6px rgba(59,130,246,0.3);">
                  {{ rev.tenNguoiDung ? rev.tenNguoiDung.charAt(0).toUpperCase() : 'K' }}
                </div>
                <div>
                  <div style="display: flex; align-items: center; gap: 0.5rem; flex-wrap: wrap;">
                    <h4 class="rev-user-name" style="margin: 0; font-size: 0.95rem; font-weight: 800; color: #0f172a;">
                      {{ rev.tenNguoiDung || 'Khách hàng GOFIT' }}
                    </h4>
                    <span style="background: #ecfdf5; color: #059669; border: 1px solid #a7f3d0; font-size: 0.72rem; font-weight: 700; padding: 0.1rem 0.45rem; border-radius: 4px; display: inline-flex; align-items: center; gap: 0.2rem;">
                      ✓ Đã mua hàng tại GOFIT
                    </span>
                  </div>
                  <div style="display: flex; align-items: center; gap: 0.6rem; margin-top: 0.2rem;">
                    <span class="rev-date" style="font-size: 0.78rem; color: #94a3b8;">{{ formatDateStr(rev.ngayTao) }}</span>
                    <span v-if="rev.maHoaDon" style="font-size: 0.75rem; color: #2563eb; background: #eff6ff; padding: 0.05rem 0.35rem; border-radius: 4px; font-weight: 600;">
                      Đơn hàng: {{ rev.maHoaDon }}
                    </span>
                  </div>
                </div>
              </div>

              <!-- Rating Stars -->
              <div class="rev-stars-badge" style="color: #cbd5e1; font-size: 1.1rem;">
                <span v-for="s in 5" :key="s" :style="{ color: s <= rev.soSao ? '#f59e0b' : '#cbd5e1' }">★</span>
              </div>
            </div>

            <!-- Card Body: Content & Photos -->
            <div class="rev-card-body">
              <p class="rev-comment-text" style="margin: 0 0 0.85rem; font-size: 0.92rem; color: #334155; line-height: 1.6;">
                {{ rev.noiDung || 'Khách hàng không để lại nhận xét bằng chữ.' }}
              </p>

              <!-- Attached Photos Gallery -->
              <div v-if="parseReviewImages(rev.hinhAnh).length > 0" class="rev-photos-gallery" style="display: flex; gap: 0.6rem; flex-wrap: wrap; margin-bottom: 0.85rem;">
                <img 
                  v-for="(photoUrl, pIdx) in parseReviewImages(rev.hinhAnh)" 
                  :key="pIdx" 
                  :src="photoUrl" 
                  alt="Ảnh thực tế sản phẩm" 
                  @click="openCustomerLightbox(photoUrl)"
                  style="width: 84px; height: 84px; border-radius: 10px; object-fit: cover; border: 1px solid #e2e8f0; cursor: pointer; transition: transform 0.15s; background: #f8fafc;"
                  title="Click để xem ảnh kích thước lớn"
                />
              </div>

              <!-- Store Official Reply Box -->
              <div v-if="rev.phanHoiAdmin" class="store-official-reply-box" style="background: #f0f9ff; border: 1px solid #bae6fd; border-radius: 14px; padding: 1rem 1.25rem; margin-top: 0.85rem;">
                <div class="reply-badge-header" style="display: flex; align-items: center; gap: 0.45rem; margin-bottom: 0.4rem;">
                  <span style="font-size: 1.1rem;">🏬</span>
                  <strong style="font-size: 0.88rem; color: #0284c7; font-weight: 800;">Phản hồi từ Cửa hàng GOFIT:</strong>
                  <span v-if="rev.thoiGianPhanHoi" style="font-size: 0.78rem; color: #64748b; margin-left: auto;">
                    {{ formatDateStr(rev.thoiGianPhanHoi) }}
                  </span>
                </div>
                <p class="reply-body-text" style="margin: 0; font-size: 0.9rem; color: #0c4a6e; line-height: 1.5;">
                  {{ rev.phanHoiAdmin }}
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- WRITE REVIEW MODAL (Khách hàng viết đánh giá) -->
      <div v-if="showWriteReviewModal" style="position: fixed; top: 0; left: 0; width: 100vw; height: 100vh; background: rgba(15,23,42,0.6); backdrop-filter: blur(4px); z-index: 1000; display: flex; align-items: center; justify-content: center; padding: 1rem;" @click.self="showWriteReviewModal = false">
        <div style="background: #ffffff; border-radius: 20px; width: 100%; max-width: 540px; padding: 1.75rem; box-shadow: 0 20px 25px -5px rgba(0,0,0,0.15); max-height: 90vh; overflow-y: auto;">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.25rem; border-bottom: 1px solid #e2e8f0; padding-bottom: 0.85rem;">
            <h3 style="margin: 0; font-size: 1.2rem; font-weight: 900; color: #0f172a; display: flex; align-items: center; gap: 0.5rem;">
              <span>⭐</span> ĐÁNH GIÁ SẢN PHẨM
            </h3>
            <button @click="showWriteReviewModal = false" style="background: transparent; border: none; font-size: 1.75rem; color: #64748b; cursor: pointer;">×</button>
          </div>

          <!-- Product Preview Row in Modal -->
          <div style="display: flex; align-items: center; gap: 1rem; background: #f8fafc; padding: 0.85rem 1rem; border-radius: 12px; border: 1px solid #e2e8f0; margin-bottom: 1.25rem;">
            <img :src="product?.anhChinh || '/gofit_default_shoe.png'" style="width: 50px; height: 50px; border-radius: 8px; object-fit: cover;" />
            <div>
              <h4 style="margin: 0 0 0.2rem; font-size: 0.92rem; font-weight: 800; color: #0f172a;">{{ product?.tenSanPham }}</h4>
              <span style="font-size: 0.78rem; color: #64748b;">Mã SP: {{ product?.maSanPham }}</span>
            </div>
          </div>

          <div style="display: flex; flex-direction: column; gap: 1.15rem;">
            <!-- Interactive Star Rating Picker -->
            <div style="text-align: center; background: #fffbeb; padding: 1rem; border-radius: 14px; border: 1px solid #fef3c7;">
              <label style="display: block; font-size: 0.88rem; font-weight: 800; color: #92400e; margin-bottom: 0.4rem;">Chất lượng sản phẩm</label>
              <div style="font-size: 2.5rem; cursor: pointer; display: flex; justify-content: center; gap: 0.5rem;">
                <span 
                  v-for="s in 5" 
                  :key="s" 
                  @click="newReviewStar = s"
                  :style="{ color: s <= newReviewStar ? '#f59e0b' : '#cbd5e1', transition: 'transform 0.15s' }"
                  style="user-select: none;"
                >
                  ★
                </span>
              </div>
              <span style="font-size: 0.88rem; font-weight: 800; color: #d97706; margin-top: 0.25rem; display: inline-block;">
                {{ newReviewStar === 5 ? '5/5 - Rất tuyệt vời' : newReviewStar === 4 ? '4/5 - Hài lòng' : newReviewStar === 3 ? '3/5 - Bình thường' : newReviewStar === 2 ? '2/5 - Chưa tốt' : '1/5 - Rất tệ' }}
              </span>
            </div>

            <!-- Customer Name / Info -->
            <div>
              <label style="display: block; font-size: 0.85rem; font-weight: 700; color: #475569; margin-bottom: 0.35rem;">Họ và tên người đánh giá:</label>
              <input 
                type="text" 
                v-model="newReviewName" 
                placeholder="Nhập họ tên của bạn..." 
                style="width: 100%; padding: 0.6rem 0.85rem; border-radius: 10px; border: 1px solid #cbd5e1; font-size: 0.88rem; outline: none;"
              />
            </div>

            <!-- Review Feedback Textarea -->
            <div>
              <label style="display: block; font-size: 0.85rem; font-weight: 700; color: #475569; margin-bottom: 0.35rem;">Nhận xét chi tiết:</label>
              <textarea 
                v-model="newReviewContent" 
                placeholder="Hãy chia sẻ trải nghiệm về độ vừa vặn, độ êm, thiết kế, thời gian giao hàng và sự hài lòng của bạn..." 
                rows="4" 
                style="width: 100%; padding: 0.75rem; border-radius: 10px; border: 1px solid #cbd5e1; font-size: 0.88rem; outline: none; line-height: 1.4;"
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
                <div v-if="newReviewUploadedImages.length > 0" style="display: flex; gap: 0.6rem; flex-wrap: wrap;">
                  <div 
                    v-for="(imgUrl, imgIdx) in newReviewUploadedImages" 
                    :key="imgIdx" 
                    style="position: relative; width: 72px; height: 72px; border-radius: 10px; overflow: hidden; border: 1.5px solid #cbd5e1; box-shadow: 0 1px 3px rgba(0,0,0,0.05);"
                  >
                    <img :src="imgUrl" style="width: 100%; height: 100%; object-fit: cover;" />
                    <button 
                      @click.stop="removeDetailReviewImage(imgIdx)" 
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
                  v-if="newReviewUploadedImages.length < 5"
                  @click="triggerDetailFileInput"
                  @dragover.prevent="isDraggingDetailFiles = true"
                  @dragleave.prevent="isDraggingDetailFiles = false"
                  @drop.prevent="handleDetailFileDrop"
                  :style="{
                    border: isDraggingDetailFiles ? '2px dashed #2563eb' : '2px dashed #cbd5e1',
                    background: isDraggingDetailFiles ? '#eff6ff' : '#f8fafc'
                  }"
                  style="padding: 1.1rem; border-radius: 12px; text-align: center; cursor: pointer; transition: all 0.2s;"
                >
                  <input 
                    ref="detailFileInputRef" 
                    type="file" 
                    multiple 
                    accept="image/*" 
                    style="display: none;" 
                    @change="handleDetailFileSelect"
                  />
                  <div v-if="uploadingDetailImages" style="display: flex; align-items: center; justify-content: center; gap: 0.5rem; color: #2563eb; font-weight: 700; font-size: 0.85rem;">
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

          <div style="display: flex; justify-content: flex-end; gap: 0.75rem; margin-top: 1.5rem; border-top: 1px solid #e2e8f0; padding-top: 1rem;">
            <button @click="showWriteReviewModal = false" style="padding: 0.55rem 1.25rem; border: 1px solid #cbd5e1; border-radius: 10px; background: #ffffff; cursor: pointer; font-weight: 700; font-size: 0.88rem;">Hủy bỏ</button>
            <button 
              @click="submitCustomerReviewFromDetail" 
              :disabled="submittingReview" 
              style="padding: 0.55rem 1.5rem; border: none; border-radius: 10px; background: #2563eb; color: #ffffff; cursor: pointer; font-weight: 800; font-size: 0.88rem; box-shadow: 0 4px 10px rgba(37,99,235,0.25);"
            >
              {{ submittingReview ? 'Đang gửi...' : 'Gửi Đánh Giá' }}
            </button>
          </div>
        </div>
      </div>

      <!-- CUSTOMER LIGHTBOX MODAL -->
      <div v-if="customerLightboxImg" style="position: fixed; top: 0; left: 0; width: 100vw; height: 100vh; background: rgba(0,0,0,0.85); backdrop-filter: blur(5px); z-index: 1001; display: flex; align-items: center; justify-content: center; padding: 2rem;" @click.self="customerLightboxImg = null">
        <div style="position: relative; max-width: 90vw; max-height: 90vh;">
          <button @click="customerLightboxImg = null" style="position: absolute; top: -40px; right: 0; background: transparent; border: none; color: #ffffff; font-size: 2rem; cursor: pointer;">×</button>
          <img :src="customerLightboxImg" alt="Review Photo" style="max-width: 100%; max-height: 85vh; border-radius: 12px; object-fit: contain; box-shadow: 0 25px 50px -12px rgba(0,0,0,0.5);" />
        </div>
      </div>
    </div>

    <div v-else class="not-found">
      <span class="not-found-icon">⚠️</span>
      <h3>Sản phẩm không tồn tại!</h3>
      <router-link to="/products" class="btn-back-catalog">Quay lại danh mục</router-link>
    </div>

    <!-- Mini Cart Drawer Overlay -->
    <div class="mini-cart-overlay" :class="{ open: showMiniCart }" @click="showMiniCart = false">
      <div class="mini-cart-drawer" @click.stop>
        <div class="drawer-header">
          <h3 class="drawer-title">🛒 Giỏ hàng của bạn</h3>
          <button @click="showMiniCart = false" class="btn-close-drawer">×</button>
        </div>
        
        <div class="drawer-body">
          <div class="success-message">
            <span class="success-icon">✓</span>
            <p>Đã cập nhật danh sách giỏ hàng mới nhất thành công.</p>
          </div>
          
          <div class="drawer-items-list">
            <div 
              v-for="item in cartStore.items" 
              :key="item.variantId || item.id" 
              class="drawer-item-row"
            >
              <img :src="item.anhChinh || '/gofit_default_shoe.png'" alt="Product preview" class="preview-img" />
              <div class="preview-info">
                <h4 class="preview-name">{{ item.tenSanPham }}</h4>
                <p class="preview-price">{{ formatPrice(item.giaBan) }}</p>
                
                <!-- Mini-Cart item quantity controller -->
                <div class="mini-qty-control">
                  <button 
                    @click="cartStore.updateQuantity(item.variantId || item.id, item.quantity - 1)" 
                    class="mini-qty-btn"
                  >
                    -
                  </button>
                  <span class="mini-qty-val">{{ item.quantity }}</span>
                  <button 
                    @click="cartStore.updateQuantity(item.variantId || item.id, item.quantity + 1)" 
                    class="mini-qty-btn"
                    :disabled="item.quantity >= (item.soLuongTon || 9999)"
                  >
                    +
                  </button>
                </div>
              </div>
              
              <button 
                @click="cartStore.removeFromCart(item.variantId || item.id)" 
                class="btn-remove-mini-item"
                title="Xóa khỏi giỏ"
              >
                ×
              </button>
            </div>
            
            <div v-if="cartStore.items.length === 0" class="empty-mini-cart">
              Giỏ hàng của bạn đang trống!
            </div>
          </div>
          
          <div class="cart-summary-section">
            <div class="summary-row">
              <span>Tổng số lượng:</span>
              <strong>{{ cartStore.totalItemsCount }}</strong>
            </div>
            <div class="summary-row total">
              <span>Tạm tính:</span>
              <span class="total-price">{{ formatPrice(cartStore.totalPrice) }}</span>
            </div>
          </div>
        </div>
        
        <div class="drawer-footer">
          <button @click="showMiniCart = false" class="btn-continue-shopping">Tiếp tục mua sắm</button>
          <router-link to="/cart" class="btn-view-cart">Xem Giỏ Hàng</router-link>
          <router-link to="/checkout" class="btn-checkout-now">Thanh Toán Ngay</router-link>
        </div>
      </div>
    </div>

    <!-- GOFIT-style Size Guide Modal -->
    <div class="size-guide-modal-overlay" v-if="showSizeGuideModal" @click.self="showSizeGuideModal = false">
      <div class="size-guide-modal-content">
        <button class="close-modal-btn" @click="showSizeGuideModal = false" aria-label="Đóng modal">×</button>
        
        <h3 class="modal-main-title">📏 HƯỚNG DẪN CHỌN KÍCH CỠ GIÀY</h3>
        <p class="modal-subtitle">Hãy chọn đúng size giày để có trải nghiệm chạy bộ và vận động thoải mái nhất.</p>
        
        <div class="modal-body-split">
          <!-- Foot measurement instructions -->
          <div class="measurement-instructions">
            <h4 class="section-sub-title">👟 Cách Đo Chiều Dài Bàn Chân</h4>
            <ol class="measurement-steps">
              <li>
                <span class="step-num">1</span>
                <p>Đặt bàn chân trần lên một tờ giấy trắng phẳng sát cạnh tường.</p>
              </li>
              <li>
                <span class="step-num">2</span>
                <p>Giữ gót chân chạm sát vào bức tường và đứng thẳng.</p>
              </li>
              <li>
                <span class="step-num">3</span>
                <p>Dùng bút vẽ một đường thẳng đánh dấu vị trí đầu ngón chân dài nhất.</p>
              </li>
              <li>
                <span class="step-num">4</span>
                <p>Đo khoảng cách từ chân tường (gót chân) đến đường vạch đánh dấu (cm).</p>
              </li>
            </ol>
            <div class="measurement-tip-box">
              <span class="tip-icon">💡</span>
              <p>Mẹo: Nên đo chân vào cuối ngày khi chân đạt kích thước tối đa và đeo vớ/tất thường đi khi chạy.</p>
            </div>
          </div>
          
          <!-- Size conversion table -->
          <div class="size-table-container">
            <h4 class="section-sub-title">📊 Bảng Quy Đổi Size</h4>
            <div class="table-responsive-wrapper">
              <table class="size-conversion-table">
                <thead>
                  <tr>
                    <th>Size EU</th>
                    <th>Size UK</th>
                    <th>Size US Nam</th>
                    <th>Size US Nữ</th>
                    <th>Chiều dài (cm)</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="row in sizeChartData" :key="row.eu" :class="{ 'highlight-row': selectedSize == row.eu }">
                    <td class="font-bold">{{ row.eu }}</td>
                    <td>{{ row.uk }}</td>
                    <td>{{ row.usMen }}</td>
                    <td>{{ row.usWomen }}</td>
                    <td class="font-bold text-blue">{{ row.cm }} cm</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>
        
        <div class="modal-footer-actions">
          <button class="btn-confirm-close-size" @click="showSizeGuideModal = false">Tôi đã rõ</button>
        </div>
      </div>
    </div>

    <!-- AI Shoe Model Try-On Modal -->
    <AIShoeTryOnModal
      v-model="showAIShoeTryOnModal"
      v-if="product"
      :product-id="product.id"
      :variant-id="activeVariant ? activeVariant.id : null"
      :shoe-images="galleryImages"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, onUnmounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import * as productService from '../services/productService';
import { useCartStore } from '../stores/cart';
import ARTryOnModal from '../components/ARTryOnModal.vue';
import AIFittingRoomModal from '../components/AIFittingRoomModal.vue';
import AIShoeTryOnModal from '../components/AIShoeTryOnModal.vue';

const route = useRoute();
const router = useRouter();
const cartStore = useCartStore();

const loading = ref(true);
const product = ref(null);
const quantity = ref(1);
const showMiniCart = ref(false);

const selectedSize = ref(null);
const selectedColor = ref(null);
const sizeValidationError = ref(false);
const showSizeGuideModal = ref(false);

// --- CUSTOMER REVIEWS STATE & METHODS ---
const productReviewsList = ref([]);
const productReviewStats = ref(null);
const reviewsLoading = ref(false);
const reviewsStarFilter = ref(0);

// Write review modal state & file upload
const showWriteReviewModal = ref(false);
const newReviewStar = ref(5);
const newReviewName = ref('');
const newReviewContent = ref('');
const newReviewUploadedImages = ref([]);
const uploadingDetailImages = ref(false);
const isDraggingDetailFiles = ref(false);
const detailFileInputRef = ref(null);
const submittingReview = ref(false);

// Customer lightbox photo state
const customerLightboxImg = ref(null);

async function fetchProductCustomerReviews(idSanPham) {
  if (!idSanPham) return;
  try {
    reviewsLoading.value = true;
    let url = `/api/customer/danh-gia/san-pham/${idSanPham}`;
    const res = await fetch(url);
    if (res.ok) {
      productReviewsList.value = await res.json();
    }
  } catch (e) {
    console.error('Lỗi tải đánh giá sản phẩm:', e);
  } finally {
    reviewsLoading.value = false;
  }
}

async function fetchProductReviewStats(idSanPham) {
  if (!idSanPham) return;
  try {
    const res = await fetch(`/api/customer/danh-gia/san-pham/${idSanPham}/thong-ke`);
    if (res.ok) {
      productReviewStats.value = await res.json();
    }
  } catch (e) {
    console.error('Lỗi tải thống kê đánh giá sản phẩm:', e);
  }
}

function filterCustomerReviewsStar(star) {
  reviewsStarFilter.value = star;
}

const displayReviewsList = computed(() => {
  if (reviewsStarFilter.value === 0) return productReviewsList.value;
  if (reviewsStarFilter.value === -1) {
    return productReviewsList.value.filter(r => parseReviewImages(r.hinhAnh).length > 0);
  }
  return productReviewsList.value.filter(r => r.soSao === reviewsStarFilter.value);
});

function scrollToReviews() {
  const el = document.getElementById('customer-reviews-section');
  if (el) {
    el.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
}

function triggerDetailFileInput() {
  if (detailFileInputRef.value) {
    detailFileInputRef.value.click();
  }
}

async function handleDetailFileSelect(e) {
  const files = e.target.files;
  if (files && files.length > 0) {
    await uploadDetailReviewFiles(Array.from(files));
  }
  if (detailFileInputRef.value) {
    detailFileInputRef.value.value = '';
  }
}

async function handleDetailFileDrop(e) {
  isDraggingDetailFiles.value = false;
  const files = e.dataTransfer?.files;
  if (files && files.length > 0) {
    await uploadDetailReviewFiles(Array.from(files));
  }
}

async function uploadDetailReviewFiles(files) {
  const imageFiles = files.filter(f => f.type.startsWith('image/'));
  if (imageFiles.length === 0) {
    alert('Vui lòng chọn file hình ảnh (JPG, PNG, WEBP,...)');
    return;
  }

  const remainingSlots = 5 - newReviewUploadedImages.value.length;
  if (remainingSlots <= 0) {
    alert('Bạn chỉ có thể tải lên tối đa 5 hình ảnh cho mỗi đánh giá!');
    return;
  }

  const filesToUpload = imageFiles.slice(0, remainingSlots);

  try {
    uploadingDetailImages.value = true;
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
          newReviewUploadedImages.value.push(data.url);
        }
      } else {
        console.error('Lỗi upload ảnh:', file.name);
      }
    }
  } catch (err) {
    console.error('Lỗi khi tải file ảnh:', err);
    alert('Có lỗi xảy ra khi tải ảnh lên máy chủ!');
  } finally {
    uploadingDetailImages.value = false;
  }
}

function removeDetailReviewImage(index) {
  newReviewUploadedImages.value.splice(index, 1);
}

function openWriteReviewModal() {
  newReviewStar.value = 5;
  newReviewName.value = '';
  newReviewContent.value = '';
  newReviewUploadedImages.value = [];
  showWriteReviewModal.value = true;
}

function openCustomerLightbox(url) {
  customerLightboxImg.value = url;
}

async function submitCustomerReviewFromDetail() {
  if (!newReviewContent.value.trim()) {
    alert('Vui lòng nhập nội dung nhận xét của bạn!');
    return;
  }
  try {
    submittingReview.value = true;
    const reqBody = {
      idSanPham: product.value.id,
      idNguoiDung: null,
      idHoaDon: null,
      soSao: newReviewStar.value,
      noiDung: newReviewContent.value.trim(),
      hinhAnh: newReviewUploadedImages.value.length > 0 ? JSON.stringify(newReviewUploadedImages.value) : null
    };

    const res = await fetch('/api/customer/danh-gia', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(reqBody)
    });

    if (res.ok) {
      alert('🎉 Cảm ơn bạn đã gửi đánh giá sản phẩm! Đánh giá đã được ghi nhận.');
      showWriteReviewModal.value = false;
      await Promise.all([
        fetchProductCustomerReviews(product.value.id),
        fetchProductReviewStats(product.value.id)
      ]);
    } else {
      alert('Không thể gửi đánh giá lúc này. Vui lòng thử lại sau.');
    }
  } catch (e) {
    console.error('Lỗi gửi đánh giá:', e);
    alert('Đã xảy ra lỗi khi gửi đánh giá!');
  } finally {
    submittingReview.value = false;
  }
}

function parseReviewImages(imgJsonStr) {
  if (!imgJsonStr) return [];
  try {
    if (imgJsonStr.startsWith('[')) {
      return JSON.parse(imgJsonStr);
    } else {
      return imgJsonStr.split(',').map(s => s.trim()).filter(Boolean);
    }
  } catch (e) {
    return [imgJsonStr];
  }
}

function formatDateStr(dateStr) {
  if (!dateStr) return '';
  const d = new Date(dateStr);
  if (isNaN(d.getTime())) return dateStr;
  return `${d.getDate()}/${d.getMonth() + 1}/${d.getFullYear()}`;
}

const sizeChartData = [
  { eu: 35, uk: '2.5', usMen: '3.5', usWomen: '5.0', cm: '21.5 - 22.0' },
  { eu: 36, uk: '3.5', usMen: '4.5', usWomen: '6.0', cm: '22.0 - 22.5' },
  { eu: 37, uk: '4.0', usMen: '5.0', usWomen: '6.5', cm: '22.5 - 23.0' },
  { eu: 38, uk: '5.0', usMen: '6.0', usWomen: '7.5', cm: '23.0 - 23.5' },
  { eu: 39, uk: '5.5', usMen: '6.5', usWomen: '8.0', cm: '23.5 - 24.0' },
  { eu: 40, uk: '6.5', usMen: '7.5', usWomen: '9.0', cm: '24.0 - 24.5' },
  { eu: 41, uk: '7.0', usMen: '8.0', usWomen: '9.5', cm: '24.5 - 25.0' },
  { eu: 42, uk: '8.0', usMen: '9.0', usWomen: '10.5', cm: '25.0 - 25.5' },
  { eu: 43, uk: '8.5', usMen: '9.5', usWomen: '11.0', cm: '25.5 - 26.0' },
  { eu: 44, uk: '9.5', usMen: '10.5', usWomen: '12.0', cm: '26.0 - 26.5' },
  { eu: 45, uk: '10.5', usMen: '11.5', usWomen: '13.0', cm: '26.5 - 27.0' }
];

const uniqueSizes = computed(() => {
  if (!product.value || !product.value.bienTheList) return [];
  const sizes = new Set();
  product.value.bienTheList.forEach(v => {
    if (v.giaTriKichCo) sizes.add(v.giaTriKichCo);
  });
  return Array.from(sizes).sort((a, b) => a - b);
});

const uniqueColors = computed(() => {
  if (!product.value || !product.value.bienTheList) return [];
  const colorMap = new Map();
  product.value.bienTheList.forEach(v => {
    if (v.tenMauSac) {
      colorMap.set(v.tenMauSac, v.maHexMauSac || '#cccccc');
    }
  });
  return Array.from(colorMap.entries()).map(([name, hex]) => ({ name, hex }));
});

const activeVariant = computed(() => {
  if (!product.value || !product.value.bienTheList) return null;
  return product.value.bienTheList.find(v => 
    v.giaTriKichCo == selectedSize.value && 
    v.tenMauSac == selectedColor.value
  ) || null;
});

const maxSelectableQty = computed(() => {
  if (!activeVariant.value) return 0;
  const existingInCart = cartStore.items.find(item => item.variantId === activeVariant.value.id);
  const currentCartQty = existingInCart ? existingInCart.quantity : 0;
  return Math.max(0, activeVariant.value.soLuongTon - currentCartQty);
});

const priceInfo = computed(() => {
  if (!product.value || !product.value.bienTheList || product.value.bienTheList.length === 0) {
    return { hasDiscount: false, currentPrice: 1890000, originalPrice: 1890000, discountPercent: 0 };
  }
  
  if (activeVariant.value) {
    const v = activeVariant.value;
    const currentPrice = v.giaBan;
    const originalPrice = v.giaNiemYet && v.giaNiemYet > v.giaBan ? v.giaNiemYet : v.giaBan;
    const hasDiscount = originalPrice > currentPrice;
    const discountPercent = hasDiscount ? Math.round((1 - currentPrice / originalPrice) * 100) : 0;
    return { hasDiscount, currentPrice, originalPrice, discountPercent };
  }
  
  let minVar = product.value.bienTheList[0];
  for (const v of product.value.bienTheList) {
    if (v.giaBan < minVar.giaBan) {
      minVar = v;
    }
  }
  
  const currentPrice = minVar.giaBan;
  const originalPrice = minVar.giaNiemYet && minVar.giaNiemYet > minVar.giaBan ? minVar.giaNiemYet : minVar.giaBan;
  const hasDiscount = originalPrice > currentPrice;
  const discountPercent = hasDiscount ? Math.round((1 - currentPrice / originalPrice) * 100) : 0;
  
  return {
    hasDiscount,
    currentPrice,
    originalPrice,
    discountPercent
  };
});

const productRating = computed(() => {
  if (productReviewStats.value && productReviewStats.value.soDanhGia > 0) {
    const val = productReviewStats.value.diemTrungBinh || 5.0;
    return {
      value: val,
      count: productReviewStats.value.soDanhGia,
      stars: Math.round(val)
    };
  }
  if (productReviewsList.value.length > 0) {
    const total = productReviewsList.value.reduce((acc, r) => acc + (r.soSao || 5), 0);
    const avg = parseFloat((total / productReviewsList.value.length).toFixed(1));
    return {
      value: avg,
      count: productReviewsList.value.length,
      stars: Math.round(avg)
    };
  }
  return { value: 5.0, count: 0, stars: 5 };
});

// Watch for variant changes to ensure quantity remains valid and does not exceed available stock limits
watch(activeVariant, (newVal) => {
  if (newVal) {
    const maxVal = maxSelectableQty.value;
    if (quantity.value > maxVal) {
      quantity.value = Math.max(1, maxVal);
    } else {
      quantity.value = 1; // default to 1 on variant change
    }
  }
});

function getSizeStockClass(size) {
  if (!product.value || !product.value.bienTheList) return 'outofstock';
  const match = product.value.bienTheList.find(v => v.giaTriKichCo == size && (!selectedColor.value || v.tenMauSac == selectedColor.value));
  if (!match || match.soLuongTon === 0) return 'outofstock';
  if (match.soLuongTon <= 3) return 'lowstock';
  return 'instock';
}

function getSizeStockCount(size) {
  if (!product.value || !product.value.bienTheList) return 0;
  const match = product.value.bienTheList.find(v => v.giaTriKichCo == size && (!selectedColor.value || v.tenMauSac == selectedColor.value));
  return match ? match.soLuongTon : 0;
}

function isSizeDisabledAllColors(size) {
  if (!product.value || !product.value.bienTheList) return true;
  return !product.value.bienTheList.some(v => v.giaTriKichCo == size && v.soLuongTon > 0);
}

function isColorDisabled(colorName) {
  if (!product.value || !product.value.bienTheList) return true;
  return !product.value.bienTheList.some(v => v.tenMauSac === colorName && v.soLuongTon > 0);
}

function selectColor(colorName) {
  selectedColor.value = colorName;
  activeImageIndex.value = 0;
  if (selectedSize.value) {
    const match = product.value.bienTheList.find(v => v.giaTriKichCo == selectedSize.value && v.tenMauSac == colorName && v.soLuongTon > 0);
    if (!match) {
      const firstAvailableSize = product.value.bienTheList.find(v => v.tenMauSac == colorName && v.soLuongTon > 0);
      if (firstAvailableSize) {
        selectedSize.value = firstAvailableSize.giaTriKichCo;
      }
    }
  } else {
    const firstAvailableSize = product.value.bienTheList.find(v => v.tenMauSac == colorName && v.soLuongTon > 0);
    if (firstAvailableSize) {
      selectedSize.value = firstAvailableSize.giaTriKichCo;
    }
  }
}

function selectSize(size) {
  selectedSize.value = size;
  sizeValidationError.value = false;
  if (selectedColor.value) {
    const match = product.value.bienTheList.find(v => v.giaTriKichCo == size && v.tenMauSac == selectedColor.value && v.soLuongTon > 0);
    if (!match) {
      const firstAvailableColor = product.value.bienTheList.find(v => v.giaTriKichCo == size && v.soLuongTon > 0);
      if (firstAvailableColor) {
        selectedColor.value = firstAvailableColor.tenMauSac;
      }
    }
  } else {
    const firstAvailableColor = product.value.bienTheList.find(v => v.giaTriKichCo == size && v.soLuongTon > 0);
    if (firstAvailableColor) {
      selectedColor.value = firstAvailableColor.tenMauSac;
    }
  }
}

let realTimePriceCheckInterval = null;

onMounted(async () => {
  await fetchProductDetail();
  if (product.value && product.value.id) {
    await Promise.all([
      fetchProductCustomerReviews(product.value.id),
      fetchProductReviewStats(product.value.id)
    ]);
  }
  
  // Setup real-time periodic validation (every 5 seconds)
  realTimePriceCheckInterval = setInterval(async () => {
    await checkPriceUpdates();
  }, 5000);
});

onUnmounted(() => {
  if (realTimePriceCheckInterval) clearInterval(realTimePriceCheckInterval);
});

async function checkPriceUpdates() {
  if (!product.value || !product.value.id) return;
  try {
    const response = await productService.getProduct(product.value.id);
    const data = response.value ? response.value : (response.data ? response.data : null);
    if (data && data.bienTheList) {
      let changed = false;
      
      // So sánh giá bán và tồn kho khả dụng của các biến thể
      data.bienTheList.forEach(newVar => {
        const oldVar = product.value.bienTheList.find(v => v.id === newVar.id);
        if (oldVar) {
          if (oldVar.giaBan !== newVar.giaBan) {
            changed = true;
          }
          if (oldVar.soLuongTon !== newVar.soLuongTon) {
            changed = true;
          }
        }
      });
      
      if (changed) {
        let priceChanged = false;
        data.bienTheList.forEach(newVar => {
          const oldVar = product.value.bienTheList.find(v => v.id === newVar.id);
          if (oldVar && oldVar.giaBan !== newVar.giaBan) {
            priceChanged = true;
          }
        });

        product.value = data; // Cập nhật để cập nhật lại UI về giá và tồn kho khả dụng mới
        
        if (priceChanged) {
          alert(`🔔 Thông báo: Chương trình khuyến mại hoặc giá bán của sản phẩm này vừa có sự thay đổi từ cửa hàng. Thông tin giá bán mới đã được cập nhật.`);
        }
      }
    }
  } catch (err) {
    console.error('Lỗi khi kiểm tra cập nhật giá/tồn kho sản phẩm real-time:', err);
  }
}

// Listen to route changes (if viewing a related product)
// Watch for real-time stock reservations to adjust variant stock counts dynamically
watch(
  [() => cartStore.totalReservedMap, () => cartStore.items, () => product.value],
  ([newMap, newItems, newProd]) => {
    if (!product.value || !product.value.bienTheList) return;
    const map = newMap || {};
    const itemsList = newItems || [];
    product.value.bienTheList.forEach(v => {
      if (v.baseStock === undefined) {
        v.baseStock = v.soLuongTon;
      }
      const ownItem = Array.isArray(itemsList) ? itemsList.find(item => item && item.variantId == v.id) : null;
      const ownQty = ownItem ? ownItem.quantity : 0;
      const totalReserved = map[v.id] || 0;
      const reservedByOthers = Math.max(0, totalReserved - ownQty);
      v.soLuongTon = Math.max(0, v.baseStock - reservedByOthers);
    });
  },
  { deep: true, immediate: true }
);

watch(() => route.params.id, async () => {
  await fetchProductDetail();
});

const allProducts = ref([]);
const relatedProducts = ref([]);
const frequentlyBoughtTogether = ref([]);
const currentProductChecked = ref(true);

const rotatedProducts = computed(() => {
  if (!allProducts.value || allProducts.value.length === 0) return [];
  let filtered = allProducts.value.filter(p => p.id !== product.value?.id);
  return filtered.reverse().slice(0, 4);
});

function getProductPriceInfo(p) {
  if (!p || !p.bienTheList || p.bienTheList.length === 0) {
    return { hasDiscount: false, currentPrice: 0, originalPrice: 0, discountPercent: 0 };
  }
  let minVar = p.bienTheList[0];
  for (const v of p.bienTheList) {
    if (v.giaBan < minVar.giaBan) {
      minVar = v;
    }
  }
  const currentPrice = minVar.giaBan;
  const originalPrice = minVar.giaNiemYet && minVar.giaNiemYet > minVar.giaBan ? minVar.giaNiemYet : minVar.giaBan;
  const hasDiscount = originalPrice > currentPrice;
  const discountPercent = hasDiscount ? Math.round((1 - currentPrice / originalPrice) * 100) : 0;
  return { hasDiscount, currentPrice, originalPrice, discountPercent };
}

function getUniqueSizes(p) {
  if (!p || !p.bienTheList) return [];
  const sizes = new Set();
  p.bienTheList.forEach(v => {
    if (v.giaTriKichCo) sizes.add(v.giaTriKichCo);
  });
  return Array.from(sizes).sort((a, b) => a - b).slice(0, 4);
}

function getProductColors(p) {
  if (!p || !p.bienTheList) return [];
  const colorMap = new Map();
  p.bienTheList.forEach(v => {
    if (v.tenMauSac) {
      colorMap.set(v.tenMauSac, v.maHexMauSac || '#cccccc');
    }
  });
  return Array.from(colorMap.entries()).map(([name, hex]) => ({ name, hex }));
}

function getProductStockStatus(p) {
  if (!p || !p.bienTheList) return { text: 'Hết hàng', class: 'outofstock' };
  const totalStock = p.bienTheList.reduce((sum, v) => sum + (v.soLuongTon || 0), 0);
  if (totalStock === 0) return { text: 'Hết hàng', class: 'outofstock' };
  if (totalStock <= 5) return { text: 'Sắp hết hàng', class: 'lowstock' };
  return { text: 'Còn hàng', class: 'instock' };
}

const comboTotalPrice = computed(() => {
  let total = 0;
  if (currentProductChecked.value) {
    total += priceInfo.value.currentPrice;
  }
  frequentlyBoughtTogether.value.forEach(item => {
    if (item.checked) {
      total += item.price;
    }
  });
  return total;
});

const comboTotalCount = computed(() => {
  let count = 0;
  if (currentProductChecked.value) {
    count++;
  }
  frequentlyBoughtTogether.value.forEach(item => {
    if (item.checked) {
      count++;
    }
  });
  return count;
});

async function addComboToCart() {
  let addedCount = 0;
  
  if (currentProductChecked.value) {
    if (!selectedSize.value) {
      sizeValidationError.value = true;
      document.querySelector('.option-section-layout')?.scrollIntoView({ behavior: 'smooth' });
      return;
    }
    if (product.value && activeVariant.value) {
      const maxVal = maxSelectableQty.value;
      if (maxVal > 0) {
        cartStore.addToCart({
          id: product.value.id,
          variantId: activeVariant.value.id,
          tenSanPham: `${product.value.tenSanPham} (Size: ${selectedSize.value} - Màu: ${selectedColor.value})`,
          giaBan: activeVariant.value.giaBan,
          giaNiemYet: activeVariant.value.giaNiemYet || activeVariant.value.giaBan,
          maSku: activeVariant.value.maSku,
          anhChinh: (galleryImages.value && galleryImages.value.length > 0) ? galleryImages.value[0] : getProductImage(product.value),
          soLuongTon: activeVariant.value.soLuongTon
        }, quantity.value);
        addedCount++;
      }
    }
  }

  frequentlyBoughtTogether.value.forEach(item => {
    if (item.checked) {
      const p = item.productObj;
      const variant = p.bienTheList?.find(v => v.soLuongTon > 0) || p.bienTheList?.[0];
      if (variant) {
        let imgUrl = '/gofit_default_shoe.png';
        if (p.hinhAnhList && p.hinhAnhList.length > 0) {
          const main = p.hinhAnhList[0];
          const rawUrl = typeof main === 'object' ? (main.duongDanAnh || main.url) : main;
          imgUrl = resolveImageUrl(rawUrl);
        }
        cartStore.addToCart({
          id: p.id,
          variantId: variant.id,
          tenSanPham: `${p.tenSanPham} (Size: ${variant.giaTriKichCo || 'N/A'} - Màu: ${variant.tenMauSac || 'N/A'})`,
          giaBan: variant.giaBan,
          giaNiemYet: variant.giaNiemYet || variant.giaBan,
          maSku: variant.maSku,
          anhChinh: imgUrl,
          soLuongTon: variant.soLuongTon
        }, 1);
        addedCount++;
      }
    }
  });

  if (addedCount > 0) {
    showMiniCart.value = true;
  }
}

async function fetchRelatedAndComboProducts() {
  try {
    const res = await productService.getProducts({ page: 0, size: 100, status: 1 });
    const dataObj = res.value ? res.value : (res.data ? res.data : null);
    const list = dataObj && dataObj.content ? dataObj.content : [];
    
    allProducts.value = list;

    if (product.value) {
      let filtered = list.filter(p => p.id !== product.value.id);
      
      let categoryMatches = filtered.filter(p => p.idDanhMuc === product.value.idDanhMuc);
      let brandMatches = filtered.filter(p => p.idThuongHieu === product.value.idThuongHieu);
      
      let merged = [...categoryMatches];
      brandMatches.forEach(p => {
        if (!merged.some(m => m.id === p.id)) {
          merged.push(p);
        }
      });
      
      if (merged.length < 4) {
        filtered.forEach(p => {
          if (!merged.some(m => m.id === p.id)) {
            merged.push(p);
          }
        });
      }
      
      relatedProducts.value = merged.slice(0, 4);

      let comboCandidates = list.filter(p => p.id !== product.value.id);
      let diffCategory = comboCandidates.filter(p => p.idDanhMuc !== product.value.idDanhMuc);
      if (diffCategory.length < 2) {
        diffCategory = comboCandidates;
      }
      frequentlyBoughtTogether.value = diffCategory.slice(0, 2).map(p => {
        const firstVar = p.bienTheList?.find(v => v.soLuongTon > 0) || p.bienTheList?.[0] || { giaBan: 150000 };
        return {
          id: p.id,
          tenSanPham: p.tenSanPham,
          hinhAnhList: p.hinhAnhList,
          tenThuongHieu: p.tenThuongHieu,
          price: firstVar.giaBan,
          originalPrice: firstVar.giaNiemYet || firstVar.giaBan,
          variantId: firstVar.id,
          checked: true,
          productObj: p
        };
      });
    }
  } catch (err) {
    console.error("Lỗi khi tải sản phẩm liên quan:", err);
  }
}

async function fetchProductDetail() {
  loading.value = true;
  try {
    const id = route.params.id;
    const response = await productService.getProduct(id);
    const data = response.value ? response.value : (response.data ? response.data : null);
    if (data && data.bienTheList) {
      data.bienTheList.forEach(v => {
        v.baseStock = v.soLuongTon;
      });
    }
    product.value = data;
    
    // Load related & combo
    await fetchRelatedAndComboProducts();
    
    // Auto select first variant with stock > 0
    if (product.value && product.value.bienTheList && product.value.bienTheList.length > 0) {
      const firstAvailable = product.value.bienTheList.find(v => v.soLuongTon > 0) || product.value.bienTheList[0];
      if (firstAvailable) {
        selectedSize.value = firstAvailable.giaTriKichCo;
        selectedColor.value = firstAvailable.tenMauSac;
      }
    }
    quantity.value = 1;
  } catch (error) {
    console.error('Lỗi tải chi tiết sản phẩm:', error);
  } finally {
    loading.value = false;
  }
}

function formatPrice(value) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
}

function resolveImageUrl(url) {
  if (!url) return '/gofit_default_shoe.png';
  if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('data:')) {
    return url;
  }
  const cleanPath = url.startsWith('/') ? url : '/' + url;
  return 'http://localhost:8080' + cleanPath;
}

function getProductImage(product) {
  if (product && product.hinhAnhList && product.hinhAnhList.length > 0) {
    const main = product.hinhAnhList[0];
    if (main) {
      const url = typeof main === 'object' ? (main.duongDanAnh || main.url) : main;
      return resolveImageUrl(url);
    }
  }
  // Fallbacks depending on shoe category/brand
  if (product && product.tenSanPham) {
    const nameLower = product.tenSanPham.toLowerCase();
    if (nameLower.includes('nike')) {
      return '/nike_airmax.png';
    } else if (nameLower.includes('adidas')) {
      return '/adidas_ub.png';
    } else if (nameLower.includes('biti')) {
      return '/bitis_hunter.png';
    }
  }
  return '/gofit_default_shoe.png';
}

function handleImageError(e) {
  e.target.src = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><path d="M15 65 L45 65 L75 55 L85 35 L75 25 L55 35 L40 50 Z" fill="%230082C3" stroke="white" stroke-width="1.5"/><circle cx="45" cy="65" r="5" fill="%23002D62"/><circle cx="75" cy="55" r="5" fill="%23002D62"/></svg>';
}

const activeImageIndex = ref(0);

const selectedColorId = computed(() => {
  if (!product.value || !selectedColor.value) return null;
  const variant = product.value.bienTheList.find(v => v.tenMauSac == selectedColor.value);
  return variant ? variant.idMauSac : null;
});

const galleryImages = computed(() => {
  if (product.value && product.value.hinhAnhList && product.value.hinhAnhList.length > 0) {
    let list = product.value.hinhAnhList;
    if (selectedColorId.value) {
      // Lọc các hình ảnh tương ứng với màu này
      const colorSpecificImages = list.filter(img => typeof img === 'object' && img.idMauSac == selectedColorId.value);
      if (colorSpecificImages.length > 0) {
        list = colorSpecificImages;
      } else {
        // Fallback sang các ảnh dùng chung (idMauSac là null hoặc trống)
        const generalImages = list.filter(img => typeof img === 'object' ? !img.idMauSac : true);
        if (generalImages.length > 0) {
          list = generalImages;
        }
      }
    }
    const urls = list.map(img => typeof img === 'object' ? (img.duongDanAnh || img.url) : img);
    return urls.filter(Boolean).map(resolveImageUrl);
  }
  const fallback = getProductImage(product.value);
  return fallback ? [fallback] : [];
});

function nextImage() {
  if (galleryImages.value.length > 0) {
    activeImageIndex.value = (activeImageIndex.value + 1) % galleryImages.value.length;
  }
}

function prevImage() {
  if (galleryImages.value.length > 0) {
    activeImageIndex.value = (activeImageIndex.value - 1 + galleryImages.value.length) % galleryImages.value.length;
  }
}

function selectImage(idx) {
  activeImageIndex.value = idx;
}

function increaseQty() {
  if (activeVariant.value && quantity.value < maxSelectableQty.value) {
    quantity.value++;
  }
}

function decreaseQty() {
  if (quantity.value > 1) {
    quantity.value--;
  }
}

function handleQuantityInput(e) {
  let val = parseInt(e.target.value, 10);
  if (isNaN(val)) return;
  const max = maxSelectableQty.value || 1;
  if (val > max) {
    quantity.value = max;
  } else if (val < 1) {
    quantity.value = 1;
  } else {
    quantity.value = val;
  }
}

function handleQuantityBlur() {
  const max = maxSelectableQty.value || 1;
  if (!quantity.value || quantity.value < 1) {
    quantity.value = 1;
  } else if (quantity.value > max) {
    quantity.value = max;
  }
}

function addToCart() {
  if (!selectedSize.value) {
    sizeValidationError.value = true;
    return;
  }
  if (!product.value || !activeVariant.value) return;
  
  const maxVal = maxSelectableQty.value;
  if (maxVal <= 0) {
    alert(`Không thể thêm! Bạn đã có tối đa số lượng tồn kho (${activeVariant.value.soLuongTon} sản phẩm) của sản phẩm này trong giỏ hàng.`);
    return;
  }
  
  if (quantity.value > maxVal) {
    alert(`Rất tiếc! Số lượng hàng khả dụng không đủ. Bạn chỉ có thể mua thêm tối đa ${maxVal} sản phẩm.`);
    return;
  }

  cartStore.addToCart({
    id: product.value.id,
    variantId: activeVariant.value.id,
    tenSanPham: `${product.value.tenSanPham} (Size: ${selectedSize.value} - Màu: ${selectedColor.value})`,
    giaBan: activeVariant.value.giaBan,
    giaNiemYet: activeVariant.value.giaNiemYet || activeVariant.value.giaBan,
    maSku: activeVariant.value.maSku,
    anhChinh: (galleryImages.value && galleryImages.value.length > 0) ? galleryImages.value[0] : getProductImage(product.value),
    soLuongTon: activeVariant.value.soLuongTon
  }, quantity.value);
  
  // Show the slide-out Mini-Cart drawer instead of basic alert!
  showMiniCart.value = true;
}

function buyNow() {
  if (!selectedSize.value) {
    sizeValidationError.value = true;
    return;
  }
  if (!product.value || !activeVariant.value) return;
  
  const maxVal = maxSelectableQty.value;
  if (maxVal <= 0) {
    alert(`Không thể mua thêm! Bạn đã có tối đa số lượng tồn kho (${activeVariant.value.soLuongTon} sản phẩm) của sản phẩm này trong giỏ hàng.`);
    return;
  }
  
  if (quantity.value > maxVal) {
    alert(`Rất tiếc! Số lượng hàng khả dụng không đủ. Bạn chỉ có thể mua thêm tối đa ${maxVal} sản phẩm.`);
    return;
  }

  cartStore.addToCart({
    id: product.value.id,
    variantId: activeVariant.value.id,
    tenSanPham: `${product.value.tenSanPham} (Size: ${selectedSize.value} - Màu: ${selectedColor.value})`,
    giaBan: activeVariant.value.giaBan,
    giaNiemYet: activeVariant.value.giaNiemYet || activeVariant.value.giaBan,
    maSku: activeVariant.value.maSku,
    anhChinh: (galleryImages.value && galleryImages.value.length > 0) ? galleryImages.value[0] : getProductImage(product.value),
    soLuongTon: activeVariant.value.soLuongTon
  }, quantity.value);

  router.push('/checkout');
}

const showARTryOnModal = ref(false);
const showAIFittingRoomModal = ref(false);
const showAIShoeTryOnModal = ref(false);

function openARTryOn() {
  if (!selectedColor.value && uniqueColors.value.length > 0) {
    selectedColor.value = uniqueColors.value[0].name;
  }
  if (!selectedSize.value && uniqueSizes.value.length > 0) {
    selectedSize.value = uniqueSizes.value[0];
  }
  showARTryOnModal.value = true;
}

function openAIFittingRoom() {
  if (!selectedColor.value && uniqueColors.value.length > 0) {
    selectedColor.value = uniqueColors.value[0].name;
  }
  if (!selectedSize.value && uniqueSizes.value.length > 0) {
    selectedSize.value = uniqueSizes.value[0];
  }
  showAIFittingRoomModal.value = true;
}

function openAIShoeTryOn() {
  if (!selectedColor.value && uniqueColors.value.length > 0) {
    selectedColor.value = uniqueColors.value[0].name;
  }
  if (!selectedSize.value && uniqueSizes.value.length > 0) {
    selectedSize.value = uniqueSizes.value[0];
  }
  showAIShoeTryOnModal.value = true;
}

function handleChangeVariantFromAR(variant) {
  if (variant) {
    selectedSize.value = variant.giaTriKichCo;
    selectedColor.value = variant.tenMauSac;
  }
}
</script>

<style scoped>
.product-detail-page {
  padding: 1.5rem 0;
}

.breadcrumb-gofit {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.85rem;
  color: var(--text-secondary);
  margin-bottom: 2rem;
}

.breadcrumb-gofit a:hover {
  color: var(--accent-color);
}

.breadcrumb-gofit .separator {
  color: var(--text-muted);
}

.breadcrumb-gofit .current {
  color: #002d62;
  font-weight: 700;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1.15fr 0.85fr;
  gap: 3.5rem;
}

/* Left Column - Image Visuals & Thumbnails */
.visuals-column {
  display: flex;
  flex-direction: column;
}

.product-visuals {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 3rem;
  height: 520px;
  position: relative;
  box-shadow: var(--glass-shadow);
}

.gallery-discount-badge {
  position: absolute;
  top: 20px;
  left: 20px;
  background-color: #ef4444;
  color: #ffffff;
  font-size: 0.75rem;
  font-weight: 800;
  padding: 0.25rem 0.65rem;
  border-radius: 4px;
  text-transform: uppercase;
  z-index: 10;
}

.gallery-nav-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(241, 245, 249, 0.8);
  border: none;
  width: 44px;
  height: 44px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.8rem;
  color: #64748b;
  cursor: pointer;
  z-index: 10;
  transition: all 0.2s ease;
}

.gallery-nav-btn:hover {
  background-color: #ffffff;
  color: #002d62;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.08);
}

.prev-btn {
  left: 20px;
}

.next-btn {
  right: 20px;
}

.product-image-large {
  max-width: 85%;
  max-height: 85%;
  object-fit: contain;
  filter: drop-shadow(0 15px 25px rgba(0, 45, 98, 0.15));
  transition: transform 0.4s ease;
}

.thumbnails-gallery-row {
  display: flex;
  gap: 1rem;
  margin-top: 1.25rem;
}

.brand-warranties-row {
  display: flex;
  gap: 1rem;
  margin-top: 1.5rem;
  justify-content: space-between;
}

.warranty-card {
  flex: 1;
  background-color: #f8fafc;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  padding: 0.75rem 0.5rem;
}

.warranty-icon {
  font-size: 1.1rem;
}

.warranty-text {
  font-size: 0.78rem;
  font-weight: 700;
  color: var(--text-secondary);
}

.thumb-wrapper {
  width: 90px;
  height: 90px;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-md);
  background-color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0.4rem;
  cursor: pointer;
  transition: all 0.2s ease;
  overflow: hidden;
}

.thumb-wrapper:hover, .thumb-wrapper.active {
  border-color: var(--accent-color);
  box-shadow: 0 4px 8px rgba(0, 130, 195, 0.15);
}

.thumb-img {
  max-width: 90%;
  max-height: 90%;
  object-fit: contain;
}

/* Right Column - Product info details */
.product-info-panel {
  display: flex;
  flex-direction: column;
}

.brand-fav-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.4rem;
}

.brand-category {
  color: var(--accent-color);
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 2px;
  font-size: 0.82rem;
  margin-bottom: 0.4rem;
}

.product-title {
  font-size: 2.25rem;
  font-weight: 900;
  color: #002d62;
  margin-bottom: 0.25rem;
  line-height: 1.25;
}

.product-sub-desc {
  color: var(--text-secondary);
  font-size: 0.92rem;
  margin-bottom: 1.25rem;
}

/* Ratings widget */
.ratings-row {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
  border-bottom: 1px solid var(--bg-tertiary);
  padding-bottom: 1rem;
  position: relative;
}

.stars-list {
  display: flex;
  gap: 2px;
}

.star-active {
  color: #f59e0b;
  font-size: 1rem;
}

.star-inactive {
  color: #cbd5e1;
  font-size: 1rem;
}

.rating-val {
  font-weight: 800;
  color: #0f172a;
  font-size: 0.9rem;
}

.rating-count {
  font-size: 0.82rem;
  color: var(--text-muted);
}

.view-all-reviews-link {
  font-size: 0.85rem;
  color: var(--accent-color);
  font-weight: 600;
  text-decoration: underline;
}

.quick-actions-fav {
  margin-left: auto;
  display: flex;
  gap: 0.5rem;
}

.btn-fav-icon, .btn-share-icon {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  border: 1px solid var(--glass-border);
  background: #ffffff;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1rem;
  transition: all 0.2s ease;
}

.btn-fav-icon:hover, .btn-share-icon:hover {
  border-color: var(--accent-color);
  color: var(--accent-color);
  box-shadow: 0 2px 6px rgba(0, 130, 195, 0.1);
}

/* Price Details Layout */
.price-details-layout {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.75rem;
}

.price-details-layout .price-val {
  font-size: 2.1rem;
  font-weight: 900;
  color: #002d62;
}

.price-details-layout .price-original {
  font-size: 1.15rem;
  color: var(--text-muted);
  text-decoration: line-through;
}

.price-discount-badge {
  background-color: #ef4444;
  color: #ffffff;
  font-size: 0.75rem;
  font-weight: 800;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
}

/* Option swatches styling */
.option-section-layout {
  margin-bottom: 1.75rem;
}

.option-section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.75rem;
}

.option-section-name {
  font-size: 0.88rem;
  font-weight: 700;
  color: #0f172a;
}

.color-navy-label {
  color: var(--accent-color);
  font-weight: 800;
}

.color-circles-grid {
  display: flex;
  gap: 0.85rem;
}

.color-circle-btn {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  border: 1px solid rgba(0, 0, 0, 0.12);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  transition: all 0.2s ease;
}

.color-circle-btn.active {
  border: 2px solid #ffffff;
  outline: 2px solid var(--accent-color);
  outline-offset: 0;
}

.active-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #ffffff;
  box-shadow: 0 1px 2px rgba(0,0,0,0.3);
}

.color-circle-btn.disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

/* Size grid box selectors */
.size-guide-link {
  font-size: 0.82rem;
  color: var(--accent-color);
  font-weight: 600;
}

.sizes-box-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.25rem 0.75rem;
  margin-top: 0.5rem;
}

.size-box-btn {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  color: #0f172a;
  font-weight: 700;
  font-size: 0.95rem;
  padding: 0.85rem 0.5rem;
  border-radius: var(--border-radius-sm);
  cursor: pointer;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  overflow: visible;
}

.size-box-btn:hover {
  border-color: var(--accent-color);
}

.size-box-btn.active {
  border-color: var(--accent-color);
  background-color: rgba(0, 130, 195, 0.05);
  color: var(--accent-color);
}

.size-box-btn.outofstock, .size-box-btn.disabled {
  background: repeating-linear-gradient(45deg, #f8fafc, #f8fafc 4px, #e2e8f0 4px, #e2e8f0 8px) !important;
  color: var(--text-muted) !important;
  cursor: not-allowed;
  opacity: 0.6;
  border-color: var(--glass-border) !important;
}

.size-stock-tag {
  position: absolute;
  top: -10px;
  right: -5px;
  background-color: #ffefe5;
  border: 1px solid #ffd4b8;
  color: #f97316;
  font-size: 0.65rem;
  font-weight: 800;
  padding: 1px 5px;
  border-radius: 3px;
  white-space: nowrap;
  line-height: 1.1;
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
}

.diagonal-strike {
  position: absolute;
  top: 50%;
  left: 0;
  width: 100%;
  height: 1.5px;
  background-color: var(--text-muted);
  transform: rotate(-15deg);
  opacity: 0.5;
}

.sizes-legend-row {
  display: flex;
  gap: 1.25rem;
  margin-top: 1rem;
}

.legend-item {
  display: flex;
  align-items: center;
  font-size: 0.8rem;
  font-weight: 600;
  color: var(--text-secondary);
}

.legend-box {
  width: 12px;
  height: 12px;
  border-radius: 2px;
  margin-right: 6px;
}

.legend-box.status-instock {
  background-color: var(--accent-color);
  border: 1px solid #006da3;
}

.legend-box.status-lowstock {
  background-color: #f97316;
  border: 1px solid #ea580c;
}

.legend-box.status-outofstock {
  background: repeating-linear-gradient(45deg, #cbd5e1, #cbd5e1 2px, #94a3b8 2px, #94a3b8 4px);
  border: 1px solid #64748b;
}

/* Stock info row */
.stock-status-row {
  margin-bottom: 1rem;
}

.instock-status-badge {
  font-size: 0.82rem;
  color: var(--color-success);
  font-weight: 600;
}

.outofstock-status-badge {
  font-size: 0.82rem;
  color: var(--color-error);
  font-weight: 600;
}

/* Quantity Selector section styling */
.quantity-selector-section {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.quantity-label {
  font-size: 0.88rem;
  font-weight: 700;
  color: #0f172a;
}

.qty-control-wrapper {
  display: flex;
  align-items: center;
  border: 1px solid var(--glass-border);
  border-radius: 4px;
  overflow: hidden;
  background-color: #ffffff;
  width: 120px;
  height: 38px;
}

.qty-adjust-btn {
  background: transparent;
  border: none;
  width: 35px;
  height: 100%;
  font-size: 1.1rem;
  font-weight: 700;
  color: var(--text-secondary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.15s ease;
}

.qty-adjust-btn:hover:not(:disabled) {
  background-color: #f1f5f9;
  color: var(--accent-color);
}

.qty-adjust-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.qty-input-field {
  width: 50px;
  height: 100%;
  border: none;
  outline: none;
  text-align: center;
  font-size: 0.95rem;
  font-weight: 700;
  color: #0f172a;
  background: transparent;
  -moz-appearance: textfield;
}

.qty-input-field::-webkit-outer-spin-button,
.qty-input-field::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

/* Action button panel */
.action-buttons-layout-vertical {
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
  margin-bottom: 2rem;
}

.btn-action-add-to-cart {
  background-color: var(--accent-color);
  color: #ffffff;
  font-weight: 800;
  padding: 1.05rem;
  font-size: 0.95rem;
  border-radius: var(--border-radius-sm);
  text-align: center;
  box-shadow: 0 4px 12px rgba(0, 130, 195, 0.25);
  transition: all 0.2s ease;
  width: 100%;
}

.btn-action-add-to-cart:hover {
  background-color: var(--accent-hover);
  box-shadow: 0 6px 18px rgba(0, 130, 195, 0.4);
}

.btn-action-buy-now {
  background-color: #ffffff;
  border: 2px solid var(--accent-color);
  color: var(--accent-color);
  font-weight: 800;
  padding: 1.05rem;
  font-size: 0.95rem;
  border-radius: var(--border-radius-sm);
  text-align: center;
  transition: all 0.2s ease;
  width: 100%;
}

.btn-action-buy-now:hover {
  background-color: rgba(0, 130, 195, 0.04);
}

.btn-action-ar-try-on {
  background: linear-gradient(135deg, #8b5cf6 0%, #3b82f6 100%);
  color: #ffffff;
  font-weight: 800;
  padding: 1.05rem;
  font-size: 0.95rem;
  border: none;
  border-radius: var(--border-radius-sm);
  text-align: center;
  box-shadow: 0 4px 15px rgba(139, 92, 246, 0.35);
  transition: all 0.2s ease;
  width: 100%;
  cursor: pointer;
}

.btn-action-ar-try-on:hover {
  background: linear-gradient(135deg, #7c3aed 0%, #2563eb 100%);
  box-shadow: 0 6px 20px rgba(139, 92, 246, 0.5);
  transform: translateY(-1px);
}

.btn-action-ai-fitting-room {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: #ffffff;
  font-weight: 800;
  padding: 1.05rem;
  font-size: 0.95rem;
  border: none;
  border-radius: var(--border-radius-sm);
  text-align: center;
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.35);
  transition: all 0.2s ease;
  width: 100%;
  cursor: pointer;
}

.btn-action-ai-fitting-room:hover {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
  box-shadow: 0 6px 20px rgba(16, 185, 129, 0.5);
  transform: translateY(-1px);
}

.btn-action-add-to-cart:disabled, .btn-action-buy-now:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  box-shadow: none;
  background-color: var(--bg-tertiary);
  border-color: var(--glass-border);
  color: var(--text-muted);
}

/* Specification technology highlight panel */
.highlight-specs-panel {
  background-color: #f0f7ff;
  border: 1px solid #c0dfff;
  border-radius: var(--border-radius-lg);
  padding: 1.5rem;
  margin-top: 1.5rem;
}

.specs-panel-title {
  color: #002d62;
  font-weight: 800;
  font-size: 0.92rem;
  margin-bottom: 0.85rem;
}

.specs-bullets-list {
  list-style-type: none;
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  padding: 0;
  margin: 0;
}

.specs-bullets-list li {
  font-size: 0.82rem;
  color: var(--text-secondary);
  line-height: 1.45;
  position: relative;
  padding-left: 0.25rem;
}

/* Loader */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 5rem 0;
}

.spinner-blue {
  border: 3px solid rgba(0, 130, 195, 0.1);
  border-top: 3px solid var(--accent-color);
  border-radius: 50%;
  width: 40px;
  height: 40px;
  animation: spin 0.8s linear infinite;
  margin-bottom: 1rem;
}

.not-found {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 6rem 2rem;
  text-align: center;
  background-color: var(--bg-secondary);
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--glass-border);
}

.not-found-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.not-found h3 {
  font-size: 1.4rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 1rem;
}

.btn-back-catalog {
  background-color: #002d62;
  color: #ffffff;
  font-weight: 700;
  padding: 0.75rem 1.5rem;
  border-radius: var(--border-radius-md);
  display: inline-block;
}

.btn-back-catalog:hover {
  background-color: var(--accent-color);
}

/* Mini Cart Drawer Styles */
.mini-cart-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background-color: rgba(0, 45, 98, 0.4);
  backdrop-filter: blur(4px);
  z-index: 1000;
  opacity: 0;
  visibility: hidden;
  transition: all 0.3s ease;
}

.mini-cart-overlay.open {
  opacity: 1;
  visibility: visible;
}

.mini-cart-drawer {
  position: fixed;
  top: 0;
  right: 0;
  width: 420px;
  max-width: 100%;
  height: 100vh;
  background-color: #ffffff;
  box-shadow: -8px 0 32px rgba(0, 45, 98, 0.15);
  display: flex;
  flex-direction: column;
  transform: translateX(100%);
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  z-index: 1001;
}

.mini-cart-overlay.open .mini-cart-drawer {
  transform: translateX(0);
}

.drawer-header {
  padding: 1.5rem;
  border-bottom: 1px solid var(--glass-border);
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #002d62;
  color: #ffffff;
}

.drawer-title {
  font-size: 1.15rem;
  font-weight: 800;
  margin: 0;
}

.btn-close-drawer {
  background: none;
  border: none;
  color: #ffffff;
  font-size: 1.75rem;
  font-weight: 300;
  cursor: pointer;
  padding: 0;
  line-height: 1;
}

.drawer-body {
  padding: 1.5rem;
  flex-grow: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.success-message {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  background-color: rgba(16, 185, 129, 0.08);
  border: 1px solid rgba(16, 185, 129, 0.15);
  padding: 0.85rem 1rem;
  border-radius: var(--border-radius-sm);
}

.success-icon {
  background-color: var(--color-success);
  color: #ffffff;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.75rem;
  font-weight: 900;
}

.success-message p {
  margin: 0;
  color: var(--color-success);
  font-size: 0.85rem;
  font-weight: 700;
}

.added-item-preview {
  display: flex;
  gap: 1.25rem;
  padding-bottom: 1.5rem;
  border-bottom: 1px solid var(--glass-border);
}

.preview-img {
  width: 90px;
  height: 90px;
  object-fit: contain;
  background-color: var(--bg-secondary);
  border-radius: var(--border-radius-sm);
  border: 1px solid var(--glass-border);
  padding: 0.5rem;
}

.preview-info {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 0.25rem;
}

.preview-name {
  font-size: 0.95rem;
  font-weight: 800;
  color: #002d62;
  margin: 0;
}

.preview-variant {
  font-size: 0.8rem;
  color: var(--text-secondary);
  margin: 0;
}

.preview-qty {
  font-size: 0.8rem;
  color: var(--text-secondary);
  margin: 0;
}

.preview-price {
  font-size: 0.95rem;
  font-weight: 800;
  color: var(--accent-color);
  margin: 0;
}

.cart-summary-section {
  background-color: var(--bg-secondary);
  padding: 1.25rem;
  border-radius: var(--border-radius-md);
  margin-top: auto;
  border: 1px solid var(--glass-border);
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

.summary-row.total {
  font-size: 1.05rem;
  color: #002d62;
  font-weight: 800;
  border-top: 1px solid var(--glass-border);
  padding-top: 0.75rem;
  margin-top: 0.25rem;
}

.total-price {
  color: var(--accent-color);
  font-size: 1.2rem;
}

.drawer-footer {
  padding: 1.5rem;
  border-top: 1px solid var(--glass-border);
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  background-color: var(--bg-secondary);
}

.btn-continue-shopping {
  background-color: #ffffff;
  color: #002d62;
  border: 1px solid #002d62;
  padding: 0.85rem;
  font-size: 0.9rem;
  font-weight: 700;
  border-radius: var(--border-radius-sm);
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-continue-shopping:hover {
  background-color: var(--bg-tertiary);
}

.btn-view-cart {
  background-color: #002d62;
  color: #ffffff;
  padding: 0.85rem;
  font-size: 0.9rem;
  font-weight: 700;
  border-radius: var(--border-radius-sm);
  text-align: center;
  transition: all 0.2s ease;
}

.btn-view-cart:hover {
  background-color: #001f44;
}

.btn-checkout-now {
  background-color: var(--accent-color);
  color: #ffffff;
  padding: 0.85rem;
  font-size: 0.9rem;
  font-weight: 800;
  border-radius: var(--border-radius-sm);
  text-align: center;
  box-shadow: 0 4px 10px rgba(0, 130, 195, 0.2);
  transition: all 0.2s ease;
}

.btn-checkout-now:hover {
  background-color: var(--accent-hover);
  box-shadow: 0 6px 15px rgba(0, 130, 195, 0.3);
}

.inline-size-validation-error {
  color: #ef4444;
  font-size: 0.8rem;
  font-weight: 700;
  margin-top: 0.6rem;
}

.drawer-items-list {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  overflow-y: auto;
  max-height: calc(100vh - 350px);
  padding-right: 0.25rem;
  margin-top: 0.5rem;
}

.drawer-item-row {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid var(--glass-border);
  position: relative;
}

.mini-qty-control {
  display: flex;
  align-items: center;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-sm);
  width: fit-content;
  margin-top: 0.4rem;
}

.mini-qty-btn {
  background-color: transparent;
  color: var(--text-primary);
  width: 28px;
  height: 28px;
  font-size: 0.9rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border: none;
}

.mini-qty-btn:hover {
  background-color: var(--bg-tertiary);
}

.mini-qty-val {
  width: 28px;
  text-align: center;
  font-size: 0.85rem;
  font-weight: 700;
}

.btn-remove-mini-item {
  background: transparent;
  border: none;
  color: var(--text-muted);
  font-size: 1.4rem;
  font-weight: 300;
  cursor: pointer;
  margin-left: auto;
  transition: color 0.2s ease;
  line-height: 1;
}

.btn-remove-mini-item:hover {
  color: #ef4444;
}

.empty-mini-cart {
  text-align: center;
  color: var(--text-muted);
  font-size: 0.9rem;
  padding: 3rem 0;
}

.product-description-text {
  margin-top: 1.5rem;
  font-size: 0.88rem;
  color: var(--text-secondary);
  line-height: 1.6;
}

.product-metadata-footer {
  display: flex;
  gap: 0.6rem;
  align-items: center;
  font-size: 0.82rem;
  color: var(--text-muted);
  border-top: 1px solid var(--glass-border);
  padding-top: 1.25rem;
  margin-top: 1.5rem;
}

.meta-item {
  display: flex;
  gap: 0.25rem;
  align-items: center;
}

.meta-val-code {
  color: var(--text-primary);
  font-weight: 700;
}

.meta-link-cat {
  color: var(--accent-color);
  font-weight: 700;
  text-decoration: underline;
}

.meta-link-cat:hover {
  color: var(--accent-hover);
}

.meta-dot {
  color: var(--text-muted);
  font-weight: 800;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@media (max-width: 1024px) {
  .detail-grid {
    grid-template-columns: 1fr;
    gap: 2.5rem;
  }
  
  .product-visuals {
    height: 380px;
  }
}

/* GOFIT-style Size Guide Modal CSS */
.size-guide-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.65);
  backdrop-filter: blur(4px);
  z-index: 10000;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 1.5rem;
}

.size-guide-modal-content {
  background-color: #ffffff;
  border-radius: 8px;
  width: 100%;
  max-width: 900px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.25);
  position: relative;
  animation: modalFadeIn 0.3s ease;
  border-top: 5px solid #0082c3; /* GOFIT Blue */
  padding: 2.5rem;
}

@keyframes modalFadeIn {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.close-modal-btn {
  position: absolute;
  top: 1.25rem;
  right: 1.25rem;
  background: none;
  border: none;
  font-size: 2.25rem;
  cursor: pointer;
  color: #666;
  transition: color 0.2s ease, transform 0.2s ease;
  line-height: 1;
}

.close-modal-btn:hover {
  color: #0082c3;
  transform: rotate(90deg);
}

.modal-main-title {
  font-size: 1.6rem;
  color: #002d58; /* Premium Navy */
  font-weight: 800;
  margin-bottom: 0.5rem;
  letter-spacing: 0.5px;
}

.modal-subtitle {
  color: #666;
  font-size: 0.95rem;
  margin-bottom: 2rem;
}

.modal-body-split {
  display: grid;
  grid-template-columns: 1fr 1.2fr;
  gap: 2.5rem;
}

.section-sub-title {
  font-size: 1.15rem;
  color: #002d58;
  font-weight: 700;
  margin-bottom: 1.25rem;
  border-bottom: 2px solid #f2f2f2;
  padding-bottom: 0.5rem;
}

.measurement-steps {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.measurement-steps li {
  display: flex;
  gap: 1rem;
  align-items: flex-start;
}

.step-num {
  background-color: #0082c3;
  color: #fff;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 0.85rem;
  flex-shrink: 0;
}

.measurement-steps p {
  margin: 0;
  font-size: 0.95rem;
  line-height: 1.4;
  color: #333;
}

.measurement-tip-box {
  background-color: #f0f7fc;
  border-left: 4px solid #0082c3;
  padding: 1rem;
  border-radius: 0 6px 6px 0;
  margin-top: 1.5rem;
  display: flex;
  gap: 0.75rem;
}

.tip-icon {
  font-size: 1.2rem;
}

.measurement-tip-box p {
  margin: 0;
  font-size: 0.88rem;
  color: #002d58;
  line-height: 1.4;
}

.size-table-container {
  display: flex;
  flex-direction: column;
}

.table-responsive-wrapper {
  overflow-x: auto;
  border: 1px solid #e1e1e1;
  border-radius: 6px;
  background-color: #fff;
}

.size-conversion-table {
  width: 100%;
  border-collapse: collapse;
  text-align: center;
  font-size: 0.9rem;
}

.size-conversion-table th {
  background-color: #f8f8f8;
  color: #333;
  font-weight: 700;
  padding: 0.75rem 0.5rem;
  border-bottom: 2px solid #e1e1e1;
}

.size-conversion-table td {
  padding: 0.75rem 0.5rem;
  border-bottom: 1px solid #eee;
  color: #555;
  transition: background-color 0.2s ease;
}

.size-conversion-table tr:last-child td {
  border-bottom: none;
}

.size-conversion-table tr:hover td {
  background-color: #f5fafd;
}

.size-conversion-table tr.highlight-row td {
  background-color: #e6f3fa;
  font-weight: bold;
  color: #0082c3;
}

.size-conversion-table td.font-bold {
  font-weight: 700;
  color: #111;
}

.size-conversion-table td.text-blue {
  color: #0082c3;
}

.modal-footer-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 2rem;
  border-top: 1px solid #eee;
  padding-top: 1.5rem;
}

.btn-confirm-close-size {
  background-color: #0082c3;
  color: #fff;
  border: none;
  padding: 0.8rem 2.5rem;
  font-size: 1rem;
  font-weight: 700;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.2s ease, transform 0.1s ease;
  box-shadow: 0 4px 10px rgba(0, 130, 195, 0.2);
}

.btn-confirm-close-size:hover {
  background-color: #006da5;
}

.btn-confirm-close-size:active {
  transform: scale(0.98);
}

@media (max-width: 768px) {
  .size-guide-modal-content {
    padding: 1.5rem;
  }
  .modal-body-split {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }
  .modal-main-title {
    font-size: 1.3rem;
  }
}

.btn-action-ai-shoe-try-on {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: #ffffff;
  font-weight: 800;
  padding: 1.05rem;
  font-size: 0.95rem;
  border: none;
  border-radius: var(--border-radius-sm);
  text-align: center;
  box-shadow: 0 4px 15px rgba(245, 158, 11, 0.35);
  transition: all 0.2s ease;
  width: 100%;
  cursor: pointer;
  margin-top: 0.8rem;
}

.btn-action-ai-shoe-try-on:hover {
  background: linear-gradient(135deg, #d97706 0%, #b45309 100%);
  box-shadow: 0 6px 20px rgba(245, 158, 11, 0.5);
  transform: translateY(-1px);
}

/* Similar Products & Frequently Bought Together Sections */
.related-products-section-gofit,
.frequently-bought-section-gofit {
  margin-top: 4rem;
  border-top: 1px solid #e2e8f0;
  padding-top: 3rem;
  text-align: left;
}

.section-title-gofit {
  font-size: 1.5rem;
  font-weight: 900;
  color: #002d62;
  margin-bottom: 0.5rem;
  letter-spacing: -0.5px;
}

.section-subtitle-gofit {
  font-size: 0.95rem;
  color: #64748b;
  margin-bottom: 2rem;
}

/* Products Grid */
.grid-products-gofit {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.5rem;
}

@media (max-width: 1024px) {
  .grid-products-gofit {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .grid-products-gofit {
    grid-template-columns: 1fr;
  }
}

.product-card-gofit {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  cursor: pointer;
  transition: all 0.25s ease;
  position: relative;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.02);
}

.product-card-gofit:hover {
  border-color: #0082c3;
  box-shadow: 0 4px 20px rgba(0, 130, 195, 0.1);
  transform: translateY(-2px);
}

.prod-img-wrapper {
  background-color: #f8fafc;
  height: 220px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  margin: 0.35rem;
  border-radius: 6px;
}

.prod-image-main {
  max-width: 80%;
  max-height: 80%;
  object-fit: contain;
  transition: transform 0.3s ease;
}

.product-card-gofit:hover .prod-image-main {
  transform: scale(1.08);
}

.prod-badges-stack {
  position: absolute;
  top: 8px;
  left: 8px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  z-index: 10;
}

.prod-tag-sale {
  background-color: #ffea00;
  color: #0f1e36;
  font-size: 0.68rem;
  font-weight: 850;
  padding: 0.25rem 0.5rem;
  border-radius: 3px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.08);
}

.prod-details {
  padding: 1.25rem;
  display: flex;
  flex-direction: column;
  flex-grow: 1;
}

.brand-rating-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.4rem;
}

.prod-brand {
  font-size: 0.72rem;
  font-weight: 800;
  color: #0082c3;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.mini-stars {
  display: flex;
  align-items: center;
  gap: 2px;
}

.mini-stars .star-active {
  color: #f59e0b;
  font-size: 0.85rem;
}

.rating-val-mini {
  font-size: 0.75rem;
  font-weight: 700;
  color: #475569;
}

.prod-title-name {
  font-size: 0.95rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 0.6rem;
  line-height: 1.35;
  height: 2.5rem;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.specs-gofit {
  font-size: 0.75rem;
  color: #64748b;
  margin-bottom: 0.75rem;
}

.price-display-box {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.75rem;
}

.price-discounted {
  font-size: 1.15rem;
  font-weight: 900;
  color: #002d62;
}

.price-original-mini {
  font-size: 0.82rem;
  color: #94a3b8;
  text-decoration: line-through;
}

.prod-sizes-row {
  display: flex;
  gap: 0.3rem;
  margin-bottom: 1.25rem;
  flex-wrap: wrap;
}

.size-mini-badge {
  background-color: #f8fafc;
  color: #475569;
  font-size: 0.68rem;
  font-weight: 700;
  padding: 0.15rem 0.45rem;
  border-radius: 3px;
  border: 1px solid #e2e8f0;
}

.prod-footer-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
  border-top: 1px solid #f1f5f9;
  padding-top: 0.75rem;
}

.stock-status-tag-mini {
  font-size: 0.75rem;
  font-weight: 700;
  display: flex;
  align-items: center;
}

.stock-status-tag-mini.instock {
  color: #10b981;
}
.stock-status-tag-mini.lowstock {
  color: #f59e0b;
}
.stock-status-tag-mini.outofstock {
  color: #ef4444;
}

.btn-add-cart-gofit {
  background-color: #002d62;
  color: #ffffff;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1rem;
  font-weight: 700;
  border: none;
  transition: all 0.2s ease;
  box-shadow: 0 2px 6px rgba(0, 45, 98, 0.15);
  cursor: pointer;
}

.btn-add-cart-gofit:hover {
  background-color: #0082c3;
  transform: scale(1.08);
}


/* Frequently Bought Together Combo Builder */
.combo-builder-container {
  display: flex;
  gap: 2rem;
  background-color: #f8fafc;
  border: 1px dashed #cbd5e1;
  border-radius: 12px;
  padding: 2rem;
}

@media (max-width: 1024px) {
  .combo-builder-container {
    flex-direction: column;
  }
}

.combo-items-grid {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 1.5rem;
  flex-grow: 1;
}

@media (max-width: 640px) {
  .combo-items-grid {
    flex-direction: column;
    align-items: stretch;
  }
  .combo-connector {
    text-align: center;
    margin: -0.5rem 0;
  }
}

.combo-item-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 1rem;
  min-width: 280px;
  flex: 1;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.combo-item-card.active-item {
  border-color: #0082c3;
  background-color: #f0f9ff;
}

.combo-checkbox-wrapper {
  display: flex;
  align-items: center;
}

.combo-item-checkbox {
  width: 18px;
  height: 18px;
  cursor: pointer;
  accent-color: #0082c3;
}

.combo-item-thumb {
  width: 70px;
  height: 70px;
  object-fit: contain;
  background-color: #f8fafc;
  border-radius: 6px;
  border: 1px solid #f1f5f9;
}

.combo-item-details {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  text-align: left;
  flex-grow: 1;
}

.combo-item-badge {
  font-size: 0.65rem;
  font-weight: 800;
  background-color: #0082c3;
  color: #ffffff;
  padding: 0.1rem 0.4rem;
  border-radius: 4px;
  align-self: flex-start;
  text-transform: uppercase;
}

.combo-item-brand {
  font-size: 0.7rem;
  font-weight: 700;
  color: #94a3b8;
  text-transform: uppercase;
}

.combo-item-title {
  font-size: 0.85rem;
  font-weight: 700;
  color: #0f172a;
  line-height: 1.3;
  max-height: 2.2rem;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.combo-item-price-row {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.combo-item-price-row .current-price {
  font-size: 0.95rem;
  font-weight: 850;
  color: #002d62;
}

.combo-item-price-row .original-price {
  font-size: 0.78rem;
  color: #94a3b8;
  text-decoration: line-through;
}

.combo-connector {
  font-size: 1.8rem;
  font-weight: 300;
  color: #94a3b8;
  user-select: none;
}

.combo-action-box {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 1.25rem;
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 1.5rem;
  min-width: 260px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
}

.combo-summary-details {
  text-align: left;
}

.combo-total-label {
  font-size: 0.85rem;
  font-weight: 700;
  color: #475569;
  margin-bottom: 0.25rem;
}

.combo-total-price-val {
  font-size: 1.6rem;
  font-weight: 900;
  color: #002d62;
  line-height: 1;
  margin-bottom: 0.5rem;
}

.combo-saving-notice {
  font-size: 0.78rem;
  font-weight: 600;
  color: #10b981;
}

.btn-buy-combo-gofit {
  background-color: #0082c3;
  color: #ffffff;
  font-size: 0.95rem;
  font-weight: 800;
  padding: 1rem;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  transition: all 0.2s ease;
  box-shadow: 0 4px 12px rgba(0, 130, 195, 0.2);
  width: 100%;
}

.btn-buy-combo-gofit:hover:not(:disabled) {
  background-color: #006da5;
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(0, 130, 195, 0.3);
}

.btn-buy-combo-gofit:active:not(:disabled) {
  transform: translateY(0);
}

.btn-buy-combo-gofit:disabled {
  background-color: #cbd5e1;
  color: #94a3b8;
  box-shadow: none;
  cursor: not-allowed;
}

/* Customers Also Viewed Section */
.customers-also-viewed-section-gofit {
  margin-top: 4rem;
  border-top: 1px solid #e2e8f0;
  padding-top: 3rem;
  text-align: left;
}

/* Frequently Bought Together Vertical Layout */
.combo-items-list-vertical {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  flex-grow: 1;
}

.combo-item-row-vertical {
  display: flex;
  align-items: center;
  gap: 1.25rem;
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 0.85rem 1.25rem;
  transition: all 0.2s ease;
}

.combo-item-row-vertical.active-item {
  border-color: #0082c3;
  background-color: #f0f9ff;
}

.combo-item-row-vertical.item-unchecked {
  opacity: 0.65;
  background-color: #f8fafc;
}

.combo-checkbox-col {
  display: flex;
  align-items: center;
}

.combo-thumb-col {
  flex-shrink: 0;
}

.combo-item-thumb-vertical {
  width: 60px;
  height: 60px;
  object-fit: contain;
  background-color: #f8fafc;
  border-radius: 6px;
  border: 1px solid #e2e8f0;
}

.combo-info-col {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  text-align: left;
  flex-grow: 1;
  gap: 0.2rem;
}

.combo-info-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.combo-item-badge {
  font-size: 0.62rem;
  font-weight: 800;
  background-color: #0082c3;
  color: #ffffff;
  padding: 0.1rem 0.4rem;
  border-radius: 4px;
  text-transform: uppercase;
}

.combo-item-brand {
  font-size: 0.7rem;
  font-weight: 700;
  color: #0082c3;
  text-transform: uppercase;
}

.combo-item-title-vertical {
  font-size: 0.88rem;
  font-weight: 700;
  color: #0f172a;
  margin: 0;
  line-height: 1.3;
}

.combo-item-price-vertical {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.combo-item-price-vertical .current-price {
  font-size: 0.95rem;
  font-weight: 850;
  color: #002d62;
}

.combo-item-price-vertical .original-price {
  font-size: 0.78rem;
  color: #94a3b8;
  text-decoration: line-through;
}
</style>

