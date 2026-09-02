<template>
  <div class="home-container">
    <!-- Hero Slider Section (GOFIT Premium Athletic Style) -->
    <div class="hero-slider-wrapper">
      <div 
        v-for="(slide, index) in heroSlides" 
        :key="index"
        :class="['hero-slide', { active: activeSlideIndex === index }]"
      >
        <!-- Full-bleed background image with modern overlay -->
        <div class="slide-bg-layer" :style="{ backgroundImage: `url(${slide.bgImage})` }"></div>
        <div class="slide-overlay" :style="{ background: slide.overlayGradient }"></div>

        <!-- Slide 0: Siêu Deal Giữa Tháng -->
        <template v-if="index === 0">
          <div class="slide-inner slide-deal">
            <div class="hero-content-col">
              <div class="hero-pill-badge">
                <span class="pill-dot"></span>
                <span>GOFIT SPECIAL EDITION • CHÍNH HÃNG 100%</span>
              </div>
              
              <h1 class="hero-headline">
                ELEVATE YOUR <br />
                <span class="hero-text-accent text-cyan">STRIDE & SPEED</span>
              </h1>
              
              <p class="hero-subtext" v-if="heroDealProduct">
                Khám phá {{ heroDealProduct.tenSanPham }} với công nghệ hoàn trả năng lượng tối tân, bứt phá tốc độ.
              </p>
              <p class="hero-subtext" v-else>
                Khám phá các dòng giày chạy bộ hiệu năng cao với công nghệ hoàn trả năng lượng tối tân.
              </p>

              <!-- Coupon Chips Grid -->
              <div class="hero-coupons-grid">
                <div class="coupon-pill-card" v-for="(cp, ci) in [{val:'-5%',min:'350K',code:'06MID5'},{val:'-7%',min:'650K',code:'06MID7'},{val:'-9%',min:'1.2Tr',code:'06MID9'},{val:'-10%',min:'2.5Tr',code:'06MID10'}]" :key="ci">
                  <span class="cp-discount">{{ cp.val }}</span>
                  <span class="cp-min">Từ {{ cp.min }}</span>
                  <span class="cp-code">{{ cp.code }}</span>
                </div>
              </div>

              <!-- Action button & guarantees -->
              <div class="hero-action-group">
                <button @click="heroDealProduct ? navigateProduct(heroDealProduct.id) : navigateSlide(slide.link)" class="btn-hero-cta btn-cyan">
                  <span>MUA NGAY</span>
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M5 12h14M12 5l7 7-7 7"/></svg>
                </button>
                <div class="hero-guarantees">
                  <span>🚚 Miễn phí vận chuyển</span>
                  <span>🛡️ Bảo hành 2 năm</span>
                </div>
              </div>
            </div>

            <!-- Right Showcase: Floating Shoe Stage with Layered Glass Info -->
            <div class="hero-showcase-col" v-if="heroDealProduct" @click="navigateProduct(heroDealProduct.id)">
              <div class="hero-stage">
                <div class="hero-card-header">
                  <span class="hero-brand-pill">{{ heroDealProduct.tenThuongHieu || 'GOFIT' }}</span>
                  <span class="hero-badge-pill" v-if="getProductPriceInfo(heroDealProduct).hasDiscount">
                    🔥 -{{ getProductPriceInfo(heroDealProduct).discountPercent }}%
                  </span>
                  <span class="hero-badge-pill badge-cyan" v-else>⭐ TOP DEAL</span>
                </div>

                <div class="hero-image-stage">
                  <div class="hero-ambient-glow"></div>
                  <div class="hero-pedestal-disc"></div>
                  <img 
                    :src="getProductImage(heroDealProduct)" 
                    :alt="heroDealProduct.tenSanPham" 
                    class="hero-shoe-img" 
                    @error="handleProdImageError" 
                  />
                </div>

                <div class="hero-card-footer">
                  <h4 class="hero-card-title" :title="heroDealProduct.tenSanPham">{{ heroDealProduct.tenSanPham }}</h4>
                  <div class="hero-card-bottom-row">
                    <div class="hero-card-prices">
                      <span class="price-now">{{ formatPrice(getProductPriceInfo(heroDealProduct).currentPrice) }}</span>
                      <span class="price-old" v-if="getProductPriceInfo(heroDealProduct).hasDiscount">{{ formatPrice(getProductPriceInfo(heroDealProduct).originalPrice) }}</span>
                    </div>
                    <span class="hero-card-cta">
                      Xem ngay
                      <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M5 12h14M12 5l7 7-7 7"/></svg>
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </template>

        <!-- Slide 1: Chinh Phục Địa Hình -->
        <template v-else-if="index === 1">
          <div class="slide-inner slide-trail">
            <div class="hero-content-col">
              <div class="hero-pill-badge badge-trail-theme">
                <span class="pill-dot dot-emerald"></span>
                <span>TRAIL & OUTDOOR SERIES • BÁM ĐƯỜNG VƯỢT TRỘI</span>
              </div>
              
              <h1 class="hero-headline">
                CHINH PHỤC <br />
                <span class="hero-text-accent text-emerald">MỌI ĐỊA HÌNH</span>
              </h1>
              
              <p class="hero-subtext" v-if="heroTrailProduct">
                Khám phá {{ heroTrailProduct.tenSanPham }} với đệm phản hồi êm ái, bám đường vượt trội trên mọi cung đường.
              </p>
              <p class="hero-subtext" v-else>
                Dòng giày chạy địa hình chuyên dụng giảm áp lực bàn chân, bám chắc trên các bề mặt hiểm trở.
              </p>

              <div class="hero-features-strip">
                <div class="strip-item">
                  <span class="strip-icon">⛰️</span>
                  <span>Đế chống trượt</span>
                </div>
                <div class="strip-item">
                  <span class="strip-icon">📦</span>
                  <span>Kiểm hàng khi nhận</span>
                </div>
                <div class="strip-item">
                  <span class="strip-icon">🚚</span>
                  <span>Free ship từ 500K</span>
                </div>
              </div>

              <div class="hero-action-group">
                <button @click="heroTrailProduct ? navigateProduct(heroTrailProduct.id) : navigateSlide(slide.link)" class="btn-hero-cta btn-emerald">
                  <span>KHÁM PHÁ NGAY</span>
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M5 12h14M12 5l7 7-7 7"/></svg>
                </button>
              </div>
            </div>

            <!-- Right Showcase: Trail Shoe Stage -->
            <div class="hero-showcase-col" v-if="heroTrailProduct" @click="navigateProduct(heroTrailProduct.id)">
              <div class="hero-stage stage-emerald">
                <div class="hero-card-header">
                  <span class="hero-brand-pill brand-emerald">{{ heroTrailProduct.tenThuongHieu || 'TRAIL' }}</span>
                  <span class="hero-badge-pill" v-if="getProductPriceInfo(heroTrailProduct).hasDiscount">
                    🔥 -{{ getProductPriceInfo(heroTrailProduct).discountPercent }}%
                  </span>
                  <span class="hero-badge-pill badge-emerald" v-else>🌲 TRAIL PRO</span>
                </div>

                <div class="hero-image-stage">
                  <div class="hero-ambient-glow glow-emerald"></div>
                  <div class="hero-pedestal-disc disc-emerald"></div>
                  <img 
                    :src="getProductImage(heroTrailProduct)" 
                    :alt="heroTrailProduct.tenSanPham" 
                    class="hero-shoe-img" 
                    @error="handleProdImageError" 
                  />
                </div>

                <div class="hero-card-footer">
                  <h4 class="hero-card-title" :title="heroTrailProduct.tenSanPham">{{ heroTrailProduct.tenSanPham }}</h4>
                  <div class="hero-card-bottom-row">
                    <div class="hero-card-prices">
                      <span class="price-now text-emerald-price">{{ formatPrice(getProductPriceInfo(heroTrailProduct).currentPrice) }}</span>
                      <span class="price-old" v-if="getProductPriceInfo(heroTrailProduct).hasDiscount">{{ formatPrice(getProductPriceInfo(heroTrailProduct).originalPrice) }}</span>
                    </div>
                    <span class="hero-card-cta cta-emerald">
                      Xem ngay
                      <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M5 12h14M12 5l7 7-7 7"/></svg>
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </template>

        <!-- Slide 2: Bứt Phá Giới Hạn -->
        <template v-else-if="index === 2">
          <div class="slide-inner slide-gym">
            <div class="hero-content-col">
              <div class="hero-pill-badge badge-amber-theme">
                <span class="pill-dot dot-amber"></span>
                <span>GYM & FITNESS ESSENTIALS • BỀN BỈ & CÂN BẰNG</span>
              </div>
              
              <h1 class="hero-headline">
                BỨT PHÁ <br />
                <span class="hero-text-accent text-amber">GIỚI HẠN TẬP LUYỆN</span>
              </h1>
              
              <p class="hero-subtext">
                Bộ sưu tập giày tập gym, cross-training chuẩn form thể thao, trợ lực tối đa từng bài tập.
              </p>

              <div class="hero-action-group">
                <button @click="navigateSlide('/products?category=6')" class="btn-hero-cta btn-amber">
                  <span>XEM BỘ SƯU TẬP</span>
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M5 12h14M12 5l7 7-7 7"/></svg>
                </button>
                <div class="hero-guarantees">
                  <span>⚡ Giá từ {{ heroTrainingProducts.length > 0 ? formatPrice(getProductPriceInfo(heroTrainingProducts[0]).currentPrice) : '750.000₫' }}</span>
                </div>
              </div>
            </div>

            <!-- Right Showcase: 3 Athletic Cards for Gym & Training -->
            <div class="hero-showcase-cards-col">
              <div 
                class="athletic-mini-card" 
                v-for="(prod, pi) in heroTrainingProducts" 
                :key="prod.id"
                @click="navigateProduct(prod.id)"
                :title="prod.tenSanPham"
                :class="{ 'card-highlight': pi === 1 }"
              >
                <div class="mini-card-badge">
                  {{ getProductPriceInfo(prod).hasDiscount ? `-${getProductPriceInfo(prod).discountPercent}%` : (isBestSeller(prod) ? 'HOT' : 'PRO') }}
                </div>
                <div class="mini-card-img-box">
                  <img :src="getProductImage(prod)" :alt="prod.tenSanPham" class="mini-card-img" @error="handleProdImageError" />
                </div>
                <div class="mini-card-info">
                  <span class="mini-card-brand">{{ prod.tenThuongHieu || 'GOFIT' }}</span>
                  <span class="mini-card-name" :title="prod.tenSanPham">{{ prod.tenSanPham }}</span>
                  <div class="mini-card-pricing">
                    <span class="mini-price-now">{{ formatPrice(getProductPriceInfo(prod).currentPrice) }}</span>
                    <span class="mini-price-old" v-if="getProductPriceInfo(prod).hasDiscount">{{ formatPrice(getProductPriceInfo(prod).originalPrice) }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </template>
      </div>
      
      <!-- Slider Navigation Controls -->
      <button class="slider-arrow prev" @click="prevSlide">‹</button>
      <button class="slider-arrow next" @click="nextSlide">›</button>
      
      <!-- Slider Dots -->
      <div class="slider-dots">
        <span 
          v-for="(_, index) in heroSlides" 
          :key="index"
          :class="['slider-dot', { active: activeSlideIndex === index }]"
          @click="activeSlideIndex = index"
        ></span>
      </div>
    </div>
    

       <!-- Circular Sports Navigation Bar -->
    <section class="sports-quick-nav-section" v-if="dynamicCategories.length > 0">
      <h3 class="quick-nav-title text-center">🎯 PHONG CÁCH & DÒNG GIÀY CỦA BẠN</h3>
      <div class="sports-quick-nav-container">
        <div 
          v-for="cat in dynamicCategories" 
          :key="cat.id" 
          class="sport-quick-item"
          @click="router.push({ path: '/products', query: { category: cat.id } })"
        >
          <div class="sport-circle-icon">
            <span class="emoji-circle">{{ getCategoryIcon(cat.tenDanhMuc) }}</span>
          </div>
          <span class="sport-circle-label">{{ cat.tenDanhMuc.replace('Giày ', '') }}</span>
        </div>
      </div>
    </section>

    <!-- Active Promotions / Flash Sale Section -->
    <section v-if="activePromotion" class="flash-sale-section">
      <div class="flash-sale-card">
        <!-- Ambient Decorative Flares -->
        <div class="flash-ambient-flare flare-1"></div>
        <div class="flash-ambient-flare flare-2"></div>

        <div class="flash-sale-content">
          <!-- Left Column: Details & Clock -->
          <div class="flash-col-info">
            <div class="flash-header-pills">
              <span class="pill-fire-sale">
                <span class="fire-emoji">⚡</span> FLASH SALE CHÍNH HÃNG
              </span>
              <span class="pill-discount-highlight" v-if="activePromotion.giaTriGiam">
                GIẢM TRỰC TIẾP {{ activePromotion.giaTriGiam }}%
              </span>
            </div>

            <h2 class="flash-campaign-title">{{ activePromotion.tenChienDich }}</h2>
            
            <p class="flash-campaign-desc">
              Cơ hội sở hữu giày thể thao chính hãng với giá ưu đãi cực lớn. Nhanh tay săn deal trước khi hết hạn!
            </p>

            <!-- Digital Countdown Timer -->
            <div class="flash-timer-row">
              <span class="timer-lead-text">Ưu đãi kết thúc sau:</span>
              <div class="flash-digits-group">
                <div class="digit-box">
                  <span class="digit-num">{{ String(countdown.days).padStart(2, '0') }}</span>
                  <span class="digit-lbl">Ngày</span>
                </div>
                <div class="digit-colon">:</div>
                <div class="digit-box">
                  <span class="digit-num">{{ String(countdown.hours).padStart(2, '0') }}</span>
                  <span class="digit-lbl">Giờ</span>
                </div>
                <div class="digit-colon">:</div>
                <div class="digit-box">
                  <span class="digit-num">{{ String(countdown.minutes).padStart(2, '0') }}</span>
                  <span class="digit-lbl">Phút</span>
                </div>
                <div class="digit-colon">:</div>
                <div class="digit-box digit-sec">
                  <span class="digit-num">{{ String(countdown.seconds).padStart(2, '0') }}</span>
                  <span class="digit-lbl">Giây</span>
                </div>
              </div>
            </div>
          </div>

          <!-- Right Column: Progress & CTA -->
          <div class="flash-col-action">
            <div class="flash-progress-panel">
              <div class="progress-panel-top">
                <div class="panel-tag">
                  <span class="panel-dot"></span>
                  <span>Tiến độ đợt khuyến mãi</span>
                </div>
                <span class="panel-urgency">Thời gian có hạn</span>
              </div>

              <div class="progress-track-custom">
                <div class="progress-bar-custom" :style="{ width: `${promotionProgress}%` }">
                  <div class="progress-glow-tip"></div>
                </div>
              </div>

              <div class="progress-panel-bottom">
                <span>Đã diễn ra: <strong>{{ promotionProgress }}%</strong></span>
                <span>Kết thúc: <strong>{{ formatDateTime(activePromotion.ngayKetThuc) }}</strong></span>
              </div>
            </div>

            <button @click="router.push({ path: '/products', query: { promotionId: activePromotion.id } })" class="btn-flash-action">
              <span>SĂN DEAL NGAY</span>
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M5 12h14M12 5l7 7-7 7"/></svg>
            </button>
          </div>
        </div>
      </div>
    </section>

    <!-- Premium Services Bar -->
    <section class="brand-warranties-row home-services">
      <div class="warranty-card">
        <span class="warranty-icon">🚚</span>
        <div class="warranty-info">
          <span class="warranty-title">Giao Hàng Miễn Phí</span>
          <span class="warranty-subtitle">Cho mọi đơn hàng từ 500.000₫ toàn quốc.</span>
        </div>
      </div>
      <div class="warranty-card">
        <span class="warranty-icon">💳</span>
        <div class="warranty-info">
          <span class="warranty-title">Thanh Toán Tiện Lợi</span>
          <span class="warranty-subtitle">Hỗ trợ COD, QR Code & VNPay nhanh chóng, an toàn.</span>
        </div>
      </div>
      <div class="warranty-card">
        <span class="warranty-icon">🛡️</span>
        <div class="warranty-info">
          <span class="warranty-title">Bảo Hành 2 Năm</span>
          <span class="warranty-subtitle">Cam kết 100% sản phẩm chính hãng bền bỉ.</span>
        </div>
      </div>
      <div class="warranty-card">
        <span class="warranty-icon">🤖</span>
        <div class="warranty-info">
          <span class="warranty-title">Trợ Lý AI 24/7</span>
          <span class="warranty-subtitle">Tư vấn size, gợi ý dòng giày phù hợp 24/7.</span>
        </div>
      </div>
    </section>

    <!-- RUNNING SPORT BLOCK (GOFIT Style) -->
    <section class="sport-block-section" v-if="runningProducts.length > 0">
      <div class="sport-block-banner running-cover">
        <div class="sport-cover-overlay"></div>
        <div class="sport-cover-content">
          <span class="sport-tag-label">🏃 RUNNING COLLECTION</span>
          <h2 class="sport-cover-title">THỂ THAO CHẠY BỘ</h2>
          <p class="sport-cover-desc">Đệm khí phản hồi lực cực êm, hoàn trả năng lượng tối đa giúp bứt phá giới hạn sải bước.</p>
          <router-link :to="{ path: '/products', query: { category: 1 } }" class="btn-sport-cover-view">
            Xem Tất Cả Giày Chạy Bộ →
          </router-link>
        </div>
      </div>
      
      <!-- Subcategories circular navigation under cover -->
      <div class="sport-subcats-row">
        <div class="sport-subcat-item" @click="router.push('/products?category=1&search=Nike')">
          <div class="subcat-circle">👟</div>
          <span class="subcat-label">Nike Running</span>
        </div>
        <div class="sport-subcat-item" @click="router.push('/products?category=1&search=Adidas')">
          <div class="subcat-circle">🏃</div>
          <span class="subcat-label">Adidas Running</span>
        </div>
        <div class="sport-subcat-item" @click="router.push('/products?category=1&sale=1')">
          <div class="subcat-circle">🔥</div>
          <span class="subcat-label">Chạy Bộ Giảm Giá</span>
        </div>
        <div class="sport-subcat-item" @click="router.push('/products?category=1')">
          <div class="subcat-circle">⚡</div>
          <span class="subcat-label">Xem Toàn Bộ</span>
        </div>
      </div>

      <!-- 5-column product grid -->
      <div class="grid-products-5col">
        <div 
          v-for="product in runningProducts" 
          :key="product.id" 
          class="product-flat-card"
          @click="viewDetails(product.id)"
        >
          <div class="flat-img-wrapper">
            <div class="prod-badges-stack">
              <span v-if="getProductPriceInfo(product).hasDiscount" class="prod-tag-sale">
                -{{ getProductPriceInfo(product).discountPercent }}%
              </span>
              <span v-if="isEcoDesign(product)" class="prod-tag-eco">
                🍃 Eco-design
              </span>
              <span v-if="isBestSeller(product)" class="prod-tag-bestseller">
                🔥 Bán Chạy
              </span>
            </div>
            <img :src="getProductImage(product)" alt="Giày chạy bộ" class="flat-img" @error="handleProdImageError" />
          </div>
          <div class="flat-info">
            <span class="flat-brand">{{ product.tenThuongHieu || 'GOFIT' }}</span>
            <h4 class="flat-title">{{ product.tenSanPham }}</h4>
            <div class="flat-rating-row">
              <span class="flat-star">★</span>
              <span class="flat-rating-val">4.8</span>
              <span class="flat-rating-count">(28)</span>
            </div>
            
            <!-- Color indicator dots -->
            <div class="flat-colors-dots">
              <span 
                v-for="color in getProductColors(product)" 
                :key="color.name" 
                class="color-dot-circle" 
                :style="{ backgroundColor: color.hex }" 
                :title="color.name"
              ></span>
            </div>

            <div class="flat-price-row">
              <span class="flat-price-now">{{ formatPrice(getProductPriceInfo(product).currentPrice) }}</span>
              <span v-if="getProductPriceInfo(product).hasDiscount" class="flat-price-old">
                {{ formatPrice(getProductPriceInfo(product).originalPrice) }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- TRAIL SPORT BLOCK (GOFIT Style) -->
    <section class="sport-block-section" v-if="trailProducts.length > 0">
      <div class="sport-block-banner trail-cover">
        <div class="sport-cover-overlay"></div>
        <div class="sport-cover-content">
          <span class="sport-tag-label">⛰️ OUTDOOR & TRAIL</span>
          <h2 class="sport-cover-title">CHẠY TRAIL & DÃ NGOẠI</h2>
          <p class="sport-cover-desc">Gai bám đa hướng, lớp màng chống nước và khung bảo vệ ngón chân tối đa trên địa hình hiểm trở.</p>
          <router-link :to="{ path: '/products', query: { category: 5 } }" class="btn-sport-cover-view">
            Xem Tất Cả Giày Trail →
          </router-link>
        </div>
      </div>
      
      <!-- Subcategories circular navigation under cover -->
      <div class="sport-subcats-row">
        <div class="sport-subcat-item" @click="router.push('/products?category=5&search=Salomon')">
          <div class="subcat-circle">⛰️</div>
          <span class="subcat-label">Salomon Trail</span>
        </div>
        <div class="sport-subcat-item" @click="router.push('/products?category=5&search=Nike')">
          <div class="subcat-circle">👟</div>
          <span class="subcat-label">Nike Trail</span>
        </div>
        <div class="sport-subcat-item" @click="router.push('/products?category=5&sale=1')">
          <div class="subcat-circle">🔥</div>
          <span class="subcat-label">Trail Giảm Giá</span>
        </div>
        <div class="sport-subcat-item" @click="router.push('/products?category=5')">
          <div class="subcat-circle">⚡</div>
          <span class="subcat-label">Xem Toàn Bộ</span>
        </div>
      </div>

      <!-- 5-column product grid -->
      <div class="grid-products-5col">
        <div 
          v-for="product in trailProducts" 
          :key="product.id" 
          class="product-flat-card"
          @click="viewDetails(product.id)"
        >
          <div class="flat-img-wrapper">
            <div class="prod-badges-stack">
              <span v-if="getProductPriceInfo(product).hasDiscount" class="prod-tag-sale">
                -{{ getProductPriceInfo(product).discountPercent }}%
              </span>
              <span v-if="isEcoDesign(product)" class="prod-tag-eco">
                🍃 Eco-design
              </span>
              <span v-if="isBestSeller(product)" class="prod-tag-bestseller">
                🔥 Bán Chạy
              </span>
            </div>
            <img :src="getProductImage(product)" alt="Giày Trail" class="flat-img" @error="handleProdImageError" />
          </div>
          <div class="flat-info">
            <span class="flat-brand">{{ product.tenThuongHieu || 'GOFIT' }}</span>
            <h4 class="flat-title">{{ product.tenSanPham }}</h4>
            <div class="flat-rating-row">
              <span class="flat-star">★</span>
              <span class="flat-rating-val">4.9</span>
              <span class="flat-rating-count">(32)</span>
            </div>
            
            <!-- Color indicator dots -->
            <div class="flat-colors-dots">
              <span 
                v-for="color in getProductColors(product)" 
                :key="color.name" 
                class="color-dot-circle" 
                :style="{ backgroundColor: color.hex }" 
                :title="color.name"
              ></span>
            </div>

            <div class="flat-price-row">
              <span class="flat-price-now">{{ formatPrice(getProductPriceInfo(product).currentPrice) }}</span>
              <span v-if="getProductPriceInfo(product).hasDiscount" class="flat-price-old">
                {{ formatPrice(getProductPriceInfo(product).originalPrice) }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- TRAINING SPORT BLOCK (GOFIT Style) -->
    <section class="sport-block-section" v-if="trainingProducts.length > 0">
      <div class="sport-block-banner training-cover">
        <div class="sport-cover-overlay"></div>
        <div class="sport-cover-content">
          <span class="sport-tag-label">🏋️ TRAINING & FITNESS</span>
          <h2 class="sport-cover-title">LUYỆN TẬP & PHÒNG GYM</h2>
          <p class="sport-cover-desc">Đế phẳng vững chắc chịu nén cực đại, đai khóa gót chống lật bảo vệ chân trong mọi hiệp nâng tạ HIIT.</p>
          <router-link :to="{ path: '/products', query: { category: 6 } }" class="btn-sport-cover-view">
            Xem Tất Cả Giày Tập →
          </router-link>
        </div>
      </div>
      
      <!-- Subcategories circular navigation under cover -->
      <div class="sport-subcats-row">
        <div class="sport-subcat-item" @click="router.push('/products?category=6&search=Nike')">
          <div class="subcat-circle">🏋️</div>
          <span class="subcat-label">Nike Training</span>
        </div>
        <div class="sport-subcat-item" @click="router.push('/products?category=6&search=Reebok')">
          <div class="subcat-circle">👟</div>
          <span class="subcat-label">Reebok Crossfit</span>
        </div>
        <div class="sport-subcat-item" @click="router.push('/products?category=6&sale=1')">
          <div class="subcat-circle">🔥</div>
          <span class="subcat-label">Giày Tập Giảm Giá</span>
        </div>
        <div class="sport-subcat-item" @click="router.push('/products?category=6')">
          <div class="subcat-circle">⚡</div>
          <span class="subcat-label">Xem Toàn Bộ</span>
        </div>
      </div>

      <!-- 5-column product grid -->
      <div class="grid-products-5col">
        <div 
          v-for="product in trainingProducts" 
          :key="product.id" 
          class="product-flat-card"
          @click="viewDetails(product.id)"
        >
          <div class="flat-img-wrapper">
            <div class="prod-badges-stack">
              <span v-if="getProductPriceInfo(product).hasDiscount" class="prod-tag-sale">
                -{{ getProductPriceInfo(product).discountPercent }}%
              </span>
              <span v-if="isEcoDesign(product)" class="prod-tag-eco">
                🍃 Eco-design
              </span>
              <span v-if="isBestSeller(product)" class="prod-tag-bestseller">
                🔥 Bán Chạy
              </span>
            </div>
            <img :src="getProductImage(product)" alt="Giày Gym" class="flat-img" @error="handleProdImageError" />
          </div>
          <div class="flat-info">
            <span class="flat-brand">{{ product.tenThuongHieu || 'GOFIT' }}</span>
            <h4 class="flat-title">{{ product.tenSanPham }}</h4>
            <div class="flat-rating-row">
              <span class="flat-star">★</span>
              <span class="flat-rating-val">4.8</span>
              <span class="flat-rating-count">(19)</span>
            </div>
            
            <!-- Color indicator dots -->
            <div class="flat-colors-dots">
              <span 
                v-for="color in getProductColors(product)" 
                :key="color.name" 
                class="color-dot-circle" 
                :style="{ backgroundColor: color.hex }" 
                :title="color.name"
              ></span>
            </div>

            <div class="flat-price-row">
              <span class="flat-price-now">{{ formatPrice(getProductPriceInfo(product).currentPrice) }}</span>
              <span v-if="getProductPriceInfo(product).hasDiscount" class="flat-price-old">
                {{ formatPrice(getProductPriceInfo(product).originalPrice) }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Dynamic Featured Products Tab Grid -->
    <section class="featured-products-section">
      <div class="section-header-pos">
        <div class="header-left">
          <h2 class="section-title-gofit">🔥 GỢI Ý MUA SẮM</h2>
          
          <!-- Home Tabs Row -->
          <div class="home-tabs-row">
            <button 
              v-for="tab in productTabs" 
              :key="tab.id"
              :class="['tab-btn-home', { active: activeTab === tab.id }]"
              @click="activeTab = tab.id"
            >
              {{ tab.name }}
            </button>
          </div>
        </div>
        <router-link to="/products" class="btn-view-all">Xem tất cả sản phẩm →</router-link>
      </div>

      <div v-if="loading" class="loading-state">
        <div class="spinner-blue"></div>
        <p>Đang tải danh sách sản phẩm...</p>
      </div>

      <div v-else-if="tabbedProducts.length === 0" class="empty-tab-state">
        <span class="empty-icon">👟</span>
        <p>Hiện không có sản phẩm nào thuộc danh mục này!</p>
      </div>

      <div v-else class="grid-products-gofit">
        <div 
          v-for="product in tabbedProducts" 
          :key="product.id" 
          class="product-card-gofit"
          @click="viewDetails(product.id)"
        >
          <!-- Product image with dynamic status tag -->
          <div class="prod-img-wrapper">
            <div class="prod-badges-stack">
              <span v-if="getProductPriceInfo(product).hasDiscount" class="prod-tag-sale">
                -{{ getProductPriceInfo(product).discountPercent }}%
              </span>
              <span v-if="isEcoDesign(product)" class="prod-tag-eco">
                🍃 Eco-design
              </span>
              <span v-if="isBestSeller(product)" class="prod-tag-bestseller">
                🔥 Bán Chạy
              </span>
            </div>
            <img 
              :src="getProductImage(product)" 
              alt="Giày thể thao" 
              class="prod-image-main" 
              @error="handleProdImageError"
            />
          </div>
          
          <!-- Product body info -->
          <div class="prod-details">
            <div class="brand-rating-row">
              <span class="prod-brand">{{ product.tenThuongHieu || 'GOFIT' }}</span>
              <div class="mini-stars">
                <span class="star-active">★</span>
                <span class="rating-val-mini">4.8</span>
              </div>
            </div>
            
            <h3 class="prod-title-name">{{ product.tenSanPham }}</h3>
            
            <!-- Specs labels -->
            <p class="specs-gofit">
              {{ product.tenChatLieu || 'Vải Mesh' }} • {{ product.tenDeGiay || 'Cao su' }}
            </p>

            <!-- Price with discount display -->
            <div class="price-display-box">
              <span class="price-discounted">{{ formatPrice(getProductPriceInfo(product).currentPrice) }}</span>
              <span v-if="getProductPriceInfo(product).hasDiscount" class="price-original-mini">
                {{ formatPrice(getProductPriceInfo(product).originalPrice) }}
              </span>
            </div>

            <!-- Sizes availability tags in card -->
            <div class="prod-sizes-row">
              <span 
                v-for="sz in getUniqueSizes(product)" 
                :key="sz" 
                class="size-mini-badge"
              >
                {{ sz }}
              </span>
            </div>

            <!-- Color indicator dots -->
            <div class="flat-colors-dots" style="margin-bottom: 0.65rem;">
              <span 
                v-for="color in getProductColors(product)" 
                :key="color.name" 
                class="color-dot-circle" 
                :style="{ backgroundColor: color.hex }" 
                :title="color.name"
              ></span>
            </div>

            <!-- Price and Add to Cart btn -->
            <div class="prod-footer-row">
              <span :class="['stock-status-tag-mini', getProductStockStatus(product).class]">
                {{ getProductStockStatus(product).text }}
              </span>
              <button 
                @click.stop="viewDetails(product.id)" 
                class="btn-add-cart-gofit"
                title="Xem chi tiết & chọn kích cỡ"
              >
                <svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" style="display: block;">
                  <path d="M6 2L3 6v14a2 2 0 0 0 2 2h10" />
                  <path d="M16 10a4 4 0 0 1-8 0" />
                  <line x1="3" y1="6" x2="21" y2="6" />
                  <path d="M21 6v7" />
                  <line x1="18" y1="18" x2="22" y2="18" stroke-width="3" />
                  <line x1="20" y1="16" x2="20" y2="22" stroke-width="3" />
                </svg>
              </button>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Technology Highlights Section -->
    <section class="tech-ecosystem-section">
      <h2 class="section-title-gofit text-center">⚡ HỆ SINH THÁI CÔNG NGHỆ GOFIT</h2>
      <p class="section-subtitle-gofit text-center">Thiết kế đột phá mang lại sự êm ái tối đa và tối ưu hóa năng suất thể thao</p>
      
      <div class="tech-grid">
        <div class="tech-card">
          <div class="tech-card-badge">CÔNG NGHỆ ĐẾ</div>
          <h4>Carbon Foam™</h4>
          <p>Tấm đệm sợi carbon cấu trúc vòm kết hợp bọt phản lực siêu nhẹ giúp giảm chấn lực tác động lên xương khớp và hoàn trả năng lượng tối đa sau mỗi sải chân chạy.</p>
        </div>
        
        <div class="tech-card">
          <div class="tech-card-badge">CÔNG NGHỆ THÂN GIÀY</div>
          <h4>Lưới dệt Jacquard Upper</h4>
          <p>Thiết kế upper liền mạch ôm khít bàn chân như đôi tất thứ hai, tăng cường các lỗ thông khí đa điểm giúp hạn chế tích tụ mồ hôi và duy trì sự thông thoáng tuyệt đối.</p>
        </div>
        
        <div class="tech-card">
          <div class="tech-card-badge">CÔNG NGHỆ ĐẾ NGOÀI</div>
          <h4>Continental™ Rubber</h4>
          <p>Hợp chất cao su chống mài mòn cao cấp thừa hưởng từ lốp xe đua Continental, tăng độ ma sát lên tới 21% trên bề mặt đường trơn trượt ẩm ướt.</p>
        </div>
      </div>
    </section>

    <!-- Brands showcase section -->
    <section class="brands-showcase-section">
      <h3 class="brands-showcase-title">ĐỐI TÁC THƯƠNG HIỆU</h3>
      <div class="brands-flex">
        <div 
          v-for="brand in dynamicBrands" 
          :key="brand.id" 
          class="brand-logo-card"
          @click="router.push({ path: '/products', query: { search: brand.tenThuongHieu } })"
        >
          <span class="brand-logo-text">{{ brand.tenThuongHieu }}</span>
          <span class="brand-logo-sub">{{ brand.xuatXu || 'Chính hãng' }}</span>
        </div>
      </div>
    </section>

    <!-- Floating AI Assistant Chatbot Widget -->
    <div class="chatbot-floating-widget">
      <!-- Toggle Chat Button -->
      <button @click="toggleChat" :class="['chatbot-toggle-btn', { open: isChatOpen }]">
        <span class="icon-toggle-chat" v-if="!isChatOpen">💬</span>
        <span class="icon-toggle-chat" v-else>×</span>
        <span v-if="!isChatOpen && unreadChat" class="chat-badge-dot"></span>
      </button>

      <!-- Chat Panel -->
      <div v-if="isChatOpen" class="chatbot-panel">
            <div class="chatbot-header">
          <div class="chatbot-brand">
            <span class="chatbot-avatar">🤖</span>
            <div class="chatbot-title-info">
              <h4>GOFIT Assistant AI</h4>
              <span>Hỗ trợ trực tuyến 24/7</span>
            </div>
          </div>
          <button @click="isChatOpen = false" class="btn-close-chat">×</button>
        </div>

        <div class="chat-messages" @click="handleChatContainerClick">
          <div 
            v-for="(msg, index) in chatMessages" 
            :key="index"
            :class="['message-row', msg.sender === 'user' ? 'message-user' : 'message-bot']"
          >
            <div class="msg-bubble" v-html="renderMessageText(msg.text)"></div>
            <span class="msg-time">{{ msg.time }}</span>
          </div>
          <div v-if="isTyping" class="message-row message-bot typing-indicator">
            <div class="msg-bubble">
              <span class="dot-typing"></span>
              <span class="dot-typing"></span>
              <span class="dot-typing"></span>
            </div>
          </div>
        </div>

        <!-- Suggestions quick click -->
        <div class="chatbot-suggestions">
          <button @click="triggerSuggestion('Nike')">👟 Giày Nike</button>
          <button @click="triggerSuggestion('Adidas')">🏃 Giày Adidas</button>
          <button @click="triggerSuggestion('Khuyến mãi')">🔥 Đang giảm giá</button>
          <button @click="triggerSuggestion('Bảo hành')">🛡️ Chính sách bảo hành</button>
        </div>

        <form @submit.prevent="handleChatSubmit" class="chat-input-row">
          <input 
            type="text" 
            placeholder="Nhập câu hỏi của bạn..." 
            v-model="chatInput"
            class="chat-input-field" 
          />
          <button type="submit" class="btn-chat-send">➤</button>
        </form>
      </div>
    </div>

    <!-- Custom Toast Notification -->
    <transition name="slide-fade">
      <div v-if="showToast" class="custom-toast-notification">
        <span class="toast-success-icon">✓</span>
        <span class="toast-text">{{ toastMessage }}</span>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import * as productService from '../services/productService';
import * as analyticsService from '../services/analyticsService';
import * as attributeService from '../services/attributeService';
import * as promotionService from '../services/promotionService';
import { useCartStore } from '../stores/cart';

const router = useRouter();
const cartStore = useCartStore();

const allProducts = ref([]);

// Watch for real-time stock reservations to adjust variant stock counts dynamically
watch(
  [() => cartStore.totalReservedMap, () => cartStore.items, () => allProducts.value],
  ([newMap, newItems, newProds]) => {
    if (!allProducts.value) return;
    const map = newMap || {};
    const itemsList = newItems || [];
    allProducts.value.forEach(product => {
      if (!product.bienTheList) return;
      product.bienTheList.forEach(v => {
        if (v.baseStock === undefined) {
          v.baseStock = v.soLuongTon;
        }
        const ownItem = Array.isArray(itemsList) ? itemsList.find(item => item && item.variantId == v.id) : null;
        const ownQty = ownItem ? ownItem.quantity : 0;
        const totalReserved = map[v.id] || 0;
        const reservedByOthers = Math.max(0, totalReserved - ownQty);
        v.soLuongTon = Math.max(0, v.baseStock - reservedByOthers);
      });
    });
  },
  { deep: true, immediate: true }
);
const dynamicCategories = ref([]);
const dynamicBrands = ref([]);
const activePromotion = ref(null);
const loading = ref(true);


const showToast = ref(false);
const toastMessage = ref('');

// Slider Banner State
const activeSlideIndex = ref(0);
let sliderInterval = null;

const heroSlides = [
  {
    bgImage: 'https://images.unsplash.com/photo-1552346154-21d32810aba3?w=1600&auto=format&fit=crop&q=80',
    overlayGradient: 'linear-gradient(135deg, rgba(15,23,42,0.96) 0%, rgba(15,23,42,0.85) 45%, rgba(2,132,199,0.5) 100%)',
    link: '/products'
  },
  {
    bgImage: 'https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=1600&auto=format&fit=crop&q=80',
    overlayGradient: 'linear-gradient(135deg, rgba(6,32,42,0.96) 0%, rgba(15,43,56,0.88) 45%, rgba(13,148,136,0.5) 100%)',
    link: '/products?category=5'
  },
  {
    bgImage: 'https://images.unsplash.com/photo-1534438327276-14e5300c3a48?w=1600&auto=format&fit=crop&q=80',
    overlayGradient: 'linear-gradient(135deg, rgba(24,13,30,0.97) 0%, rgba(46,16,69,0.88) 45%, rgba(180,83,9,0.5) 100%)',
    link: '/products?category=6'
  }
];

// Product Tabs State
const activeTab = ref('featured');
const productTabs = [
  { id: 'featured', name: '⚡ Bán Chạy Nhất' },
  { id: 'new', name: '🆕 Hàng Mới Về' },
  { id: 'promo', name: '🔥 Khuyến Mãi Lớn' }
];
const topProductSoldIds = ref([]);

// Countdown timer state
const countdown = ref({ days: 0, hours: 0, minutes: 0, seconds: 0 });
let countdownInterval = null;

// Chatbot state
const isChatOpen = ref(false);
const unreadChat = ref(true);
const chatInput = ref('');
const isTyping = ref(false);
const chatMessages = ref([
  {
    sender: 'bot',
    text: 'Xin chào! Mình là trợ lý ảo **GOFIT Assistant** 🤖. Rất vui được hỗ trợ bạn.\nBạn muốn tìm kiếm thông tin về thương hiệu giày nào hôm nay? (Nike, Adidas, Salomon...) hoặc hỏi về chính sách bảo hành nhé!',
    time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
  }
]);

// Computed tabs filter
const tabbedProducts = computed(() => {
  if (activeTab.value === 'new') {
    // Sort by id descending
    return [...allProducts.value].sort((a, b) => b.id - a.id).slice(0, 8);
  } else if (activeTab.value === 'promo') {
    // Filter by having discount, sorted by discount percentage descending
    return [...allProducts.value]
      .filter(p => {
        const info = getProductPriceInfo(p);
        return info.hasDiscount;
      })
      .sort((a, b) => {
        const percentA = getProductPriceInfo(a).discountPercent || 0;
        const percentB = getProductPriceInfo(b).discountPercent || 0;
        return percentB - percentA;
      })
      .slice(0, 8);
  }
  // Default featured: Bán Chạy Nhất (sort by real sales count)
  return [...allProducts.value]
    .sort((a, b) => {
      const aSold = topProductSoldIds.value.find(tp => tp.id === a.id)?.quantitySold || 0;
      const bSold = topProductSoldIds.value.find(tp => tp.id === b.id)?.quantitySold || 0;
      if (aSold !== bSold) {
        return bSold - aSold;
      }
      return b.id - a.id; // Fallback to id descending (newest first)
    })
    .slice(0, 8);
});

const runningProducts = computed(() => {
  return allProducts.value.filter(p => p.idDanhMuc === 1 || p.danhMucId === 1 || p.categoryId === 1 || (p.tenDanhMuc && p.tenDanhMuc.includes('Chạy'))).slice(0, 5);
});

const trailProducts = computed(() => {
  return allProducts.value.filter(p => p.idDanhMuc === 4 || p.danhMucId === 4 || p.categoryId === 4 || (p.tenDanhMuc && (p.tenDanhMuc.toLowerCase().includes('trail') || p.tenDanhMuc.toLowerCase().includes('địa hình')))).slice(0, 5);
});

const trainingProducts = computed(() => {
  return allProducts.value.filter(p => p.idDanhMuc === 5 || p.danhMucId === 5 || p.categoryId === 5 || (p.tenDanhMuc && (p.tenDanhMuc.toLowerCase().includes('tập') || p.tenDanhMuc.toLowerCase().includes('gym')))).slice(0, 5);
});

// Dynamic Hero Slider Real Products
const heroDealProduct = computed(() => {
  if (!allProducts.value || allProducts.value.length === 0) return null;
  // Slide 0: Running & Speed (Ưu tiên Giày chạy bộ Adidas / Nike / Salomon)
  const runningList = allProducts.value.filter(p => p.idDanhMuc === 1 || p.danhMucId === 1 || (p.tenDanhMuc && p.tenDanhMuc.includes('Chạy')));
  const promoRunning = runningList.find(p => getProductPriceInfo(p).hasDiscount);
  const flagshipRunning = runningList.find(p => p.id === 2 || p.id === 5 || p.id === 11);
  return promoRunning || flagshipRunning || runningList[0] || allProducts.value[0];
});

const heroTrailProduct = computed(() => {
  if (!allProducts.value || allProducts.value.length === 0) return null;
  // Slide 1: Trail & Outdoor Series (Ưu tiên Giày địa hình Salomon / Nike ACG / Adidas Terrex)
  const trailList = allProducts.value.filter(p => p.idDanhMuc === 4 || p.danhMucId === 4 || (p.tenDanhMuc && (p.tenDanhMuc.toLowerCase().includes('trail') || p.tenDanhMuc.toLowerCase().includes('địa hình'))));
  const promoTrail = trailList.find(p => getProductPriceInfo(p).hasDiscount);
  const flagshipTrail = trailList.find(p => p.id === 7 || p.id === 28 || p.id === 6 || p.id === 12);
  return promoTrail || flagshipTrail || trailList[0] || (allProducts.value.length > 1 ? allProducts.value[1] : allProducts.value[0]);
});

const heroTrainingProducts = computed(() => {
  if (!allProducts.value || allProducts.value.length === 0) return [];
  // Slide 2: Gym & Training Essentials (Giày tập gym Adidas, Puma, Nike)
  let list = allProducts.value.filter(p => p.idDanhMuc === 5 || p.danhMucId === 5 || (p.tenDanhMuc && (p.tenDanhMuc.toLowerCase().includes('tập') || p.tenDanhMuc.toLowerCase().includes('gym'))));
  if (list.length < 3) {
    const otherProducts = allProducts.value.filter(p => !list.some(item => item.id === p.id));
    list = [...list, ...otherProducts];
  }
  return list.slice(0, 3);
});

// Dynamic Promotion Progress
const promotionProgress = computed(() => {
  if (!activePromotion.value) return 0;
  const start = new Date(activePromotion.value.ngayBatDau).getTime();
  const end = new Date(activePromotion.value.ngayKetThuc).getTime();
  const now = new Date().getTime();
  
  if (now >= end) return 100;
  if (now <= start) return 0;
  
  const total = end - start;
  const elapsed = now - start;
  return Math.min(Math.round((elapsed / total) * 100), 98);
});

let stockPollInterval = null;
let productSseSource = null;

async function fetchUpdatedProductsOnly() {
  try {
    const prodResponse = await productService.getProducts({ page: 0, size: 100, status: 1 });
    const content = prodResponse.value ? prodResponse.value.content : (prodResponse.data ? prodResponse.data.content : []);
    if (content && content.length > 0) {
      content.forEach(product => {
        if (product.bienTheList) {
          product.bienTheList.forEach(v => {
            v.baseStock = v.soLuongTon;
          });
        }
      });
      allProducts.value = content;
    }
  } catch (e) {
    console.warn('Lỗi khi cập nhật sản phẩm qua SSE:', e);
  }
}

onMounted(async () => {
  await fetchData();
  startSlider();

  // Connect to backend SSE stream for real-time product updates
  try {
    const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';
    productSseSource = new EventSource(`${apiBaseUrl}/products/stream`);
    
    productSseSource.addEventListener('product-update', async (event) => {
      console.log('[Home] Product changed SSE received. Updating...');
      await fetchUpdatedProductsOnly();
    });

    productSseSource.onerror = (err) => {
      console.error('[Home] Product SSE error:', err);
    };
  } catch (e) {
    console.error('[Home] Failed to init Product SSE:', e);
  }

  // Backup fallback poll every 30s instead of 5s to save network bandwith
  stockPollInterval = setInterval(async () => {
    await fetchUpdatedProductsOnly();
  }, 30000);
});

onUnmounted(() => {
  stopSlider();
  clearInterval(countdownInterval);
  if (stockPollInterval) clearInterval(stockPollInterval);
  if (productSseSource) {
    productSseSource.close();
  }
});

async function fetchData() {
  loading.value = true;
  try {
    // 1. Fetch products (get up to 100 products to classify tabs)
    const prodResponse = await productService.getProducts({ page: 0, size: 100, status: 1 });
    const content = prodResponse.value ? prodResponse.value.content : (prodResponse.data ? prodResponse.data.content : []);
    if (content) {
      content.forEach(product => {
        if (product.bienTheList) {
          product.bienTheList.forEach(v => {
            v.baseStock = v.soLuongTon;
          });
        }
      });
    }
    allProducts.value = content;
    
    // 2. Fetch analytics for best-sellers sorting
    try {
      const analyticsResponse = await analyticsService.getAnalytics();
      const analyticsData = analyticsResponse.value ? analyticsResponse.value : (analyticsResponse.data ? analyticsResponse.data : {});
      if (analyticsData.topProducts) {
        topProductSoldIds.value = analyticsData.topProducts.map(tp => ({
          id: tp.productId,
          quantitySold: tp.quantitySold
        }));
      }
    } catch (e) {
      console.warn('Lỗi tải analytics:', e);
    }
    
    // 3. Fetch categories and brands from attributes endpoint
    try {
      const attrResponse = await attributeService.getAllAttributes();
      const attrData = attrResponse.value ? attrResponse.value : (attrResponse.data ? attrResponse.data : {});
      
      // Map back to Vietnamese key names as used in view
      if (attrData.categories) {
        dynamicCategories.value = attrData.categories.map(c => ({ id: c.id, tenDanhMuc: c.name }));
      }
      if (attrData.brands) {
        dynamicBrands.value = attrData.brands.map(b => ({ id: b.id, tenThuongHieu: b.name }));
      }
    } catch (e) {
      console.warn('Lỗi tải attributes:', e);
      // Fallback
      dynamicCategories.value = [
        { id: 1, tenDanhMuc: 'Giày Chạy Bộ' },
        { id: 2, tenDanhMuc: 'Giày Bóng Rổ' },
        { id: 3, tenDanhMuc: 'Giày Sneaker' },
        { id: 4, tenDanhMuc: 'Giày Tập Luyện' }
      ];
    }
    
    // 3. Fetch active promotion
    try {
      const promoResponse = await promotionService.getPromotions();
      const promos = promoResponse.value ? promoResponse.value.content : (promoResponse.data ? promoResponse.data.content : []);
      
      const active = promos.find(p => p.trangThai === 1 && new Date(p.ngayKetThuc) > new Date());
      if (active) {
        activePromotion.value = active;
        startCountdown(active.ngayKetThuc);
      } else {
        // Fallback demo promotion
        const mockEnd = new Date();
        mockEnd.setDate(mockEnd.getDate() + 15);
        activePromotion.value = {
          tenChienDich: 'Khuyến mãi Chào Hè 2026',
          giaTriGiam: 15,
          ngayBatDau: new Date(new Date().setDate(new Date().getDate() - 2)),
          ngayKetThuc: mockEnd
        };
        startCountdown(mockEnd);
      }
    } catch (e) {
      console.warn('Lỗi tải promotions:', e);
    }

  } catch (error) {
    console.error('Lỗi tải trang chủ:', error);
  } finally {
    loading.value = false;
  }
}

// Hero Slider Functions
function startSlider() {
  stopSlider();
  sliderInterval = setInterval(() => {
    nextSlide();
  }, 6000);
}

function stopSlider() {
  if (sliderInterval) clearInterval(sliderInterval);
}

function nextSlide() {
  activeSlideIndex.value = (activeSlideIndex.value + 1) % heroSlides.length;
}

function prevSlide() {
  activeSlideIndex.value = (activeSlideIndex.value - 1 + heroSlides.length) % heroSlides.length;
}

function navigateSlide(link) {
  router.push(link);
}

function navigateProduct(id) {
  router.push(`/products/${id}`);
}

// Countdown timer functions
function startCountdown(endDateStr) {
  if (countdownInterval) clearInterval(countdownInterval);
  
  const end = new Date(endDateStr).getTime();
  
  countdownInterval = setInterval(() => {
    const now = new Date().getTime();
    const diff = end - now;
    
    if (diff <= 0) {
      clearInterval(countdownInterval);
      countdown.value = { days: 0, hours: 0, minutes: 0, seconds: 0 };
      return;
    }
    
    const d = Math.floor(diff / (1000 * 60 * 60 * 24));
    const h = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
    const m = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));
    const s = Math.floor((diff % (1000 * 60)) / 1000);
    
    countdown.value = { days: d, hours: h, minutes: m, seconds: s };
  }, 1000);
}

// Pricing Helper Functions (Dynamic based on variants)
function getProductPriceInfo(product) {
  if (!product || !product.bienTheList || product.bienTheList.length === 0) {
    return { hasDiscount: false, currentPrice: 1200000, originalPrice: 1200000, discountPercent: 0 };
  }
  
  let minVar = product.bienTheList[0];
  for (const v of product.bienTheList) {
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
}

function getUniqueSizes(product) {
  if (!product.bienTheList) return [39, 40, 41, 42];
  const sizes = new Set();
  product.bienTheList.forEach(v => {
    if (v.giaTriKichCo && v.soLuongTon > 0) sizes.add(v.giaTriKichCo);
  });
  return Array.from(sizes).slice(0, 4).sort((a, b) => a - b);
}

function getProductColors(product) {
  if (!product || !product.bienTheList) return [];
  const colorMap = new Map();
  product.bienTheList.forEach(v => {
    if (v.tenMauSac) {
      colorMap.set(v.tenMauSac, v.maHexMauSac || '#cccccc');
    }
  });
  return Array.from(colorMap.entries()).slice(0, 4).map(([name, hex]) => ({ name, hex }));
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

function isBestSeller(product) {
  const soldObj = topProductSoldIds.value.find(tp => tp.id === product.id);
  if (soldObj && soldObj.quantitySold > 0) {
    return true;
  }
  const hasAnySales = topProductSoldIds.value.some(tp => tp.quantitySold > 0);
  if (!hasAnySales) {
    return product.id % 2 === 0;
  }
  return false;
}

function isEcoDesign(product) {
  if (!product) return false;
  const isEcoMaterial = product.idChatLieu === 2 || product.idChatLieu === 4 || 
                        (product.tenChatLieu && (product.tenChatLieu.toLowerCase().includes('canvas') || product.tenChatLieu.toLowerCase().includes('mesh')));
  const isEcoDesc = product.moTaChiTiet && (
    product.moTaChiTiet.toLowerCase().includes('sinh thái') || 
    product.moTaChiTiet.toLowerCase().includes('tái chế') || 
    product.moTaChiTiet.toLowerCase().includes('canvas') ||
    product.moTaChiTiet.toLowerCase().includes('mesh')
  );
  return isEcoMaterial || isEcoDesc;
}

// Category static helpers
function getCategoryIcon(name) {
  const n = name.toLowerCase();
  if (n.includes('chạy bộ')) return '🏃';
  if (n.includes('trail') || n.includes('địa hình')) return '⛰️';
  if (n.includes('tập luyện') || n.includes('gym')) return '🏋️';
  if (n.includes('chạy')) return '🏃';
  if (n.includes('bóng rổ') || n.includes('rổ')) return '🏀';
  if (n.includes('sneaker') || n.includes('thể thao')) return '👟';
  return '👟';
}

function getCategoryDesc(name) {
  const n = name.toLowerCase();
  if (n.includes('chạy bộ')) return 'Đệm khí siêu êm ái, bám đường trường tốt, giảm chấn tối đa.';
  if (n.includes('trail') || n.includes('địa hình')) return 'Gai bám đa hướng bám đường trơn trượt, bảo vệ ngón chân va đập.';
  if (n.includes('tập luyện') || n.includes('gym')) return 'Đế phẳng vững chãi tối ưu hóa cân bằng cho Squat, HIIT, tập tạ nặng.';
  if (n.includes('chạy')) return 'Đệm khí siêu êm ái, bám đường trường tốt, giảm chấn tối đa.';
  if (n.includes('bóng rổ') || n.includes('rổ')) return 'Cổ cao ôm khít, hỗ trợ nhảy cao và chống lật cổ chân.';
  if (n.includes('sneaker')) return 'Kiểu dáng thời trang trẻ trung, thoải mái vận động hàng ngày.';
  return 'Chất lượng cao cấp đạt chuẩn thể thao quốc tế.';
}

import { formatPrice, formatDateTime } from '../utils/format';

function handleImageError(e) {
  e.target.src = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><path d="M15 65 L45 65 L75 55 L85 35 L75 25 L55 35 L40 50 Z" fill="%230082C3" stroke="white" stroke-width="1.5"/><circle cx="45" cy="65" r="5" fill="%23002D62"/><circle cx="75" cy="55" r="5" fill="%23002D62"/></svg>';
}

function handleProdImageError(e) {
  e.target.src = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><path d="M15 65 L45 65 L75 55 L85 35 L75 25 L55 35 L40 50 Z" fill="%230082C3" stroke="none"/><circle cx="45" cy="65" r="4" fill="%23333"/><circle cx="75" cy="55" r="4" fill="%23333"/></svg>';
}

function viewDetails(id) {
  router.push(`/products/${id}`);
}

function triggerToast(msg) {
  toastMessage.value = msg;
  showToast.value = true;
  setTimeout(() => {
    showToast.value = false;
  }, 3000);
}

function getVariantImage(product, variant) {
  if (product && product.hinhAnhList && product.hinhAnhList.length > 0 && variant) {
    const specificImg = product.hinhAnhList.find(img => typeof img === 'object' && img.idMauSac == variant.idMauSac);
    if (specificImg) {
      return resolveImageUrl(specificImg.duongDanAnh || specificImg.url);
    }
  }
  return getProductImage(product);
}

function getProductStockStatus(product) {
  if (!product.bienTheList || product.bienTheList.length === 0) {
    return { text: '❌ Hết hàng', class: 'outofstock' };
  }
  const totalPhysicalStock = product.bienTheList.reduce((sum, v) => sum + (v.soLuongTon || 0), 0);
  if (totalPhysicalStock <= 0) {
    return { text: '❌ Hết hàng', class: 'outofstock' };
  }
  const cartQty = cartStore.items
    .filter(item => item.id === product.id)
    .reduce((sum, item) => sum + item.quantity, 0);
  
  const availableStock = totalPhysicalStock - cartQty;
  if (availableStock <= 0) {
    return { text: '🛒 Đã thêm hết', class: 'allincart' };
  }
  if (availableStock <= 5) {
    return { text: `⚠️ Chỉ còn ${availableStock}`, class: 'lowstock' };
  }
  return { text: '📦 Sẵn hàng', class: 'instock' };
}

async function addToCartDirect(product) {
  let variant = null;
  if (product.bienTheList && product.bienTheList.length > 0) {
    // Tìm biến thể còn tồn kho khả dụng (tồn thực tế - giỏ hàng > 0)
    variant = product.bienTheList.find(v => {
      const existingInCart = cartStore.items.find(item => item.variantId === v.id);
      const currentCartQty = existingInCart ? existingInCart.quantity : 0;
      return (v.soLuongTon - currentCartQty) > 0;
    });
    
    // Dự phòng nếu không tìm thấy biến thể nào còn tồn khả dụng
    if (!variant) {
      variant = product.bienTheList.find(v => v.soLuongTon > 0) || product.bienTheList[0];
    }
  }

  if (!variant) {
    triggerToast('Sản phẩm hiện đang hết hàng!');
    return;
  }

  // Kiểm tra số lượng đã thêm vào giỏ hàng
  const existingInCart = cartStore.items.find(item => item.variantId === variant.id);
  const currentCartQty = existingInCart ? existingInCart.quantity : 0;
  if (currentCartQty >= variant.soLuongTon) {
    triggerToast(`⚠️ Bạn đã thêm tối đa số lượng tồn kho của sản phẩm này vào giỏ hàng!`);
    return;
  }

  cartStore.addToCart({
    id: product.id,
    variantId: variant.id,
    tenSanPham: `${product.tenSanPham} (Size: ${variant.giaTriKichCo} - Màu: ${variant.tenMauSac})`,
    giaBan: variant.giaBan,
    giaNiemYet: variant.giaNiemYet || variant.giaBan,
    maSku: variant.maSku,
    anhChinh: getVariantImage(product, variant),
    soLuongTon: variant.soLuongTon
  }, 1);

  triggerToast(`🛒 Đã thêm sản phẩm vào giỏ hàng thành công!`);
}

// Chatbot functionality
function toggleChat() {
  isChatOpen.value = !isChatOpen.value;
  unreadChat.value = false;
  if (isChatOpen.value) {
    setTimeout(() => {
      const container = document.querySelector('.chat-messages');
      if (container) container.scrollTop = container.scrollHeight;
    }, 150);
  }
}

const handleChatSubmit = () => {
  const query = chatInput.value.trim();
  if (!query) return;

  chatMessages.value.push({
    sender: 'user',
    text: query,
    time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
  });

  chatInput.value = '';
  isTyping.value = true;

  // Scroll to bottom
  setTimeout(() => {
    const container = document.querySelector('.chat-messages');
    if (container) container.scrollTop = container.scrollHeight;
  }, 50);

  setTimeout(() => {
    isTyping.value = false;
    const botReply = generateBotReply(query);
    chatMessages.value.push({
      sender: 'bot',
      text: botReply,
      time: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
    });
    // Scroll to bottom
    setTimeout(() => {
      const container = document.querySelector('.chat-messages');
      if (container) container.scrollTop = container.scrollHeight;
    }, 100);
  }, 800);
};

const triggerSuggestion = (text) => {
  chatInput.value = text;
  handleChatSubmit();
};

const generateBotReply = (query) => {
  const q = query.toLowerCase();
  
  if (q.includes('nike')) {
    const matched = allProducts.value.filter(p => p.tenSanPham.toLowerCase().includes('nike'));
    if (matched.length > 0) {
      let reply = 'Dưới đây là một số mẫu giày **Nike** nổi bật dành cho bạn:\n\n';
      matched.forEach(p => {
        const info = getProductPriceInfo(p);
        reply += `• **${p.tenSanPham}**: giá từ **${formatPrice(info.currentPrice)}** (Size: ${getUniqueSizes(p).join(', ')}) [Xem chi tiết 👟](/products/${p.id})\n`;
      });
      return reply;
    }
    return 'Hiện tại shop tạm hết các sản phẩm của Nike. Bạn có muốn tham khảo Adidas hay Biti\'s Hunter không?';
  }

  if (q.includes('adidas') || q.includes('ultra')) {
    const matched = allProducts.value.filter(p => p.tenSanPham.toLowerCase().includes('adidas') || p.tenSanPham.toLowerCase().includes('ultra'));
    if (matched.length > 0) {
      let reply = 'Mình tìm thấy các mẫu giày **Adidas** sau:\n\n';
      matched.forEach(p => {
        const info = getProductPriceInfo(p);
        reply += `• **${p.tenSanPham}**: giá từ **${formatPrice(info.currentPrice)}** (Size: ${getUniqueSizes(p).join(', ')}) [Xem chi tiết 👟](/products/${p.id})\n`;
      });
      return reply;
    }
    return 'Dòng giày Adidas hiện đã hết hàng hoặc đang cập nhật. Bạn xem thử Nike nhé!';
  }

  if (q.includes('biti') || q.includes('hunter')) {
    const matched = allProducts.value.filter(p => p.tenSanPham.toLowerCase().includes('biti') || p.tenSanPham.toLowerCase().includes('hunter'));
    if (matched.length > 0) {
      let reply = 'Hàng Việt Nam chất lượng cao! Đây là các mẫu **Biti\'s Hunter** đang có sẵn:\n\n';
      matched.forEach(p => {
        const info = getProductPriceInfo(p);
        reply += `• **${p.tenSanPham}**: giá từ **${formatPrice(info.currentPrice)}** (Size: ${getUniqueSizes(p).join(', ')}) [Xem chi tiết 👟](/products/${p.id})\n`;
      });
      return reply;
    }
    return 'Hiện tại shop chưa cập nhật giày Biti\'s Hunter mới. Bạn chọn mẫu khác nhé!';
  }

  if (q.includes('chạy') || q.includes('chạy bộ') || q.includes('running')) {
    const matched = allProducts.value.filter(p => p.tenDanhMuc.toLowerCase().includes('chạy') || p.tenSanPham.toLowerCase().includes('chạy'));
    if (matched.length > 0) {
      let reply = 'Các dòng giày **Chạy Bộ** chuyên dụng với đệm khí êm ái phản hồi lực tốt:\n\n';
      matched.forEach(p => {
        const info = getProductPriceInfo(p);
        reply += `• **${p.tenSanPham}**: giá chỉ **${formatPrice(info.currentPrice)}** [Xem chi tiết 👟](/products/${p.id})\n`;
      });
      return reply;
    }
    return 'Mình chưa tìm thấy dòng giày chạy bộ nào phù hợp trong kho.';
  }

  if (q.includes('trail') || q.includes('địa hình')) {
    const matched = allProducts.value.filter(p => p.tenSanPham.toLowerCase().includes('trail') || p.moTaChiTiet.toLowerCase().includes('trail'));
    if (matched.length > 0) {
      let reply = 'Dòng giày **Chạy Địa Hình (Trail)** bám đường gai Continental siêu chống trượt:\n\n';
      matched.forEach(p => {
        const info = getProductPriceInfo(p);
        reply += `• **${p.tenSanPham}**: giá **${formatPrice(info.currentPrice)}** [Xem chi tiết 👟](/products/${p.id})\n`;
      });
      return reply;
    }
    return 'Hiện tại các mẫu Trail đang cháy hàng, bạn xem thử giày chạy bộ thường nhé!';
  }

  if (q.includes('tập luyện') || q.includes('fitness') || q.includes('gym')) {
    const matched = allProducts.value.filter(p => p.tenDanhMuc.toLowerCase().includes('tập') || p.moTaChiTiet.toLowerCase().includes('gym') || p.moTaChiTiet.toLowerCase().includes('tập luyện'));
    if (matched.length > 0) {
      let reply = 'Các dòng giày **Tập Luyện / Gym / HIIT** với đế bằng phẳng vững chãi:\n\n';
      matched.forEach(p => {
        const info = getProductPriceInfo(p);
        reply += `• **${p.tenSanPham}**: giá **${formatPrice(info.currentPrice)}** [Xem chi tiết 👟](/products/${p.id})\n`;
      });
      return reply;
    }
    return 'Shop hiện chưa có mẫu giày chuyên tập gym nào khác. Hãy xem thử giày thể thao đa năng.';
  }

  if (q.includes('bảo hành') || q.includes('chính hãng')) {
    return '🛡️ **Chính sách bảo hành của GOFIT**:\n\n- Cam kết 100% sản phẩm chính hãng từ các thương hiệu hàng đầu.\n- Bảo hành keo chỉ, lỗi nhà sản xuất trong vòng **2 năm**.\n- Hỗ trợ vệ sinh, làm sạch giày thể thao định kỳ miễn phí.\n- Mọi chi tiết xin liên hệ hotline 1800 9999 hoặc nhân viên tại quầy!';
  }

  if (q.includes('giao') || q.includes('ship') || q.includes('vận chuyển')) {
    return '🚚 **Chính sách vận chuyển của GOFIT**:\n\n- Miễn phí vận chuyển toàn quốc cho đơn hàng từ **500.000₫** trở lên.\n- Thời gian giao hàng: từ **1 - 3 ngày** làm việc qua các đối tác GHTK, GHN.\n- Bạn có thể theo dõi hành trình đơn hàng tại mục **Đơn Hàng & Tài Khoản** sau khi đăng nhập.';
  }

  if (q.includes('giá') || q.includes('rẻ') || q.includes('khuyến mãi') || q.includes('sale')) {
    const discounted = allProducts.value.filter(p => {
      const info = getProductPriceInfo(p);
      return info.hasDiscount;
    });
    if (discounted.length > 0) {
      let reply = '🔥 Các sản phẩm **Đang Khuyến Mãi Lớn** tại shop:\n\n';
      discounted.forEach(p => {
        const info = getProductPriceInfo(p);
        reply += `• **${p.tenSanPham}**: Giảm **-${info.discountPercent}%** còn **${formatPrice(info.currentPrice)}** (Giá gốc: ${formatPrice(info.originalPrice)}) [Xem ngay 🏷️](/products/${p.id})\n`;
      });
      return reply;
    }
    return 'Hiện tại shop đang áp dụng chương trình đồng giá và giảm giá Flash Sale ở banner trang chủ. Bạn xem ngay nhé!';
  }

  if (q.includes('chào') || q.includes('hello') || q.includes('hi')) {
    return 'Xin chào! Mình là trợ lý ảo GOFIT AI. Rất vui được hỗ trợ bạn. Bạn muốn tìm kiếm mẫu giày thể thao nào hôm nay?';
  }

  return 'Cảm ơn câu hỏi của bạn. Mình là GOFIT AI Assistant 🤖. Bạn có thể hỏi mình những câu như:\n\n- *"Tìm giày Nike"* hay *"Giày Adidas"*\n- *"Giày chạy bộ nào bán chạy?"*\n- *"Chính sách bảo hành ra sao?"*\n- *"Có sản phẩm nào đang giảm giá không?"*';
};

const renderMessageText = (text) => {
  let html = text.replace(/\n/g, '<br/>');
  html = html.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>');
  html = html.replace(/\[(.*?)\]\((.*?)\)/g, '<a href="$2" class="chat-link">$1</a>');
  return html;
};

const handleChatContainerClick = (e) => {
  const link = e.target.closest('.chat-link');
  if (link) {
    const url = link.getAttribute('href');
    if (url && url.startsWith('/')) {
      e.preventDefault();
      router.push(url);
      isChatOpen.value = false;
    }
  }
};
</script>

<style scoped>
.home-container {
  display: flex;
  flex-direction: column;
  background-color: transparent;
  color: var(--text-primary);
}

/* ═══════════════════════════════════════════════════
   HERO SLIDER — World-Class Athletic Store Design
   ═══════════════════════════════════════════════════ */
.hero-slider-wrapper {
  position: relative;
  width: 100%;
  height: 440px;
  border-radius: 20px;
  margin-bottom: 2rem;
  overflow: hidden;
  box-shadow: 0 16px 40px -10px rgba(0, 0, 0, 0.35);
  background: #090d16;
}

.hero-slide {
  position: absolute;
  inset: 0;
  opacity: 0;
  visibility: hidden;
  transition: opacity 0.7s cubic-bezier(0.4, 0, 0.2, 1), visibility 0.7s ease;
  z-index: 1;
}
.hero-slide.active { opacity: 1; visibility: visible; z-index: 2; }

.slide-bg-layer {
  position: absolute; inset: 0;
  background-size: cover; background-position: center;
  z-index: 0;
  filter: brightness(0.65) saturate(1.2);
}
.hero-slide.active .slide-bg-layer { animation: slowZoom 14s ease forwards; }
@keyframes slowZoom { 0%{transform:scale(1)} 100%{transform:scale(1.06)} }

.slide-overlay { position: absolute; inset: 0; z-index: 1; }

.slide-inner {
  position: relative; z-index: 2;
  display: flex; align-items: center; justify-content: space-between;
  height: 100%;
  padding: 2.2rem 3.5rem;
  gap: 2.5rem;
}

/* ─── LEFT CONTENT COLUMN ─── */
.hero-content-col {
  flex: 1;
  max-width: 580px;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 0.65rem;
}

.hero-pill-badge {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  background: rgba(255, 255, 255, 0.12);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.22);
  color: #ffffff;
  padding: 0.32rem 0.85rem;
  border-radius: 99px;
  font-size: 0.72rem;
  font-weight: 800;
  letter-spacing: 0.8px;
  text-transform: uppercase;
}
.badge-trail-theme { background: rgba(16, 185, 129, 0.18); border-color: rgba(52, 211, 153, 0.35); }
.badge-amber-theme { background: rgba(245, 158, 11, 0.18); border-color: rgba(251, 191, 36, 0.35); }

.pill-dot {
  width: 7px; height: 7px; border-radius: 50%;
  background: #38bdf8;
  box-shadow: 0 0 8px #38bdf8;
}
.dot-emerald { background: #34d399; box-shadow: 0 0 8px #34d399; }
.dot-amber { background: #fbbf24; box-shadow: 0 0 8px #fbbf24; }

.hero-headline {
  font-size: 2.6rem;
  font-weight: 950;
  color: #ffffff;
  line-height: 1.02;
  margin: 0.2rem 0 0.4rem;
  letter-spacing: -0.5px;
  text-transform: uppercase;
  text-shadow: 0 4px 16px rgba(0, 0, 0, 0.5);
}

.hero-text-accent {
  display: inline-block;
}
.text-cyan {
  background: linear-gradient(135deg, #38bdf8 0%, #0284c7 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
.text-emerald {
  background: linear-gradient(135deg, #34d399 0%, #059669 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
.text-amber {
  background: linear-gradient(135deg, #fbbf24 0%, #d97706 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.hero-subtext {
  font-size: 0.88rem;
  color: rgba(255, 255, 255, 0.85);
  line-height: 1.45;
  margin: 0 0 0.5rem;
  max-width: 480px;
}

/* ─── COUPONS GRID (SLIDE 0) ─── */
.hero-coupons-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 0.55rem;
  width: 100%;
  margin-bottom: 0.4rem;
}
.coupon-pill-card {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 10px;
  padding: 0.4rem 0.35rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  transition: all 0.25s ease;
}
.coupon-pill-card:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}
.cp-discount { font-size: 0.92rem; font-weight: 900; color: #38bdf8; }
.cp-min { font-size: 0.58rem; color: rgba(255, 255, 255, 0.8); }
.cp-code {
  font-size: 0.58rem; font-weight: 800; color: #fff;
  background: rgba(0, 0, 0, 0.35); padding: 1px 5px; border-radius: 4px;
  letter-spacing: 0.5px;
}

/* ─── FEATURES STRIP (SLIDE 1) ─── */
.hero-features-strip {
  display: flex;
  gap: 0.6rem;
  margin-bottom: 0.5rem;
}
.strip-item {
  display: flex;
  align-items: center;
  gap: 0.35rem;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(6px);
  border: 1px solid rgba(255, 255, 255, 0.16);
  padding: 0.3rem 0.65rem;
  border-radius: 99px;
  font-size: 0.72rem;
  font-weight: 700;
  color: #ffffff;
}
.strip-icon { font-size: 0.85rem; }

/* ─── ACTION GROUP & CTA ─── */
.hero-action-group {
  display: flex;
  align-items: center;
  gap: 1.25rem;
  margin-top: 0.25rem;
}
.btn-hero-cta {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.72rem 1.75rem;
  border-radius: 99px;
  font-size: 0.85rem;
  font-weight: 900;
  letter-spacing: 0.5px;
  border: none;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
  text-transform: uppercase;
}
.btn-cyan {
  background: linear-gradient(135deg, #0284c7 0%, #0ea5e9 100%);
  color: #ffffff;
  box-shadow: 0 6px 20px rgba(2, 132, 199, 0.45);
}
.btn-cyan:hover {
  transform: translateY(-3px) scale(1.03);
  box-shadow: 0 10px 25px rgba(2, 132, 199, 0.6);
}
.btn-emerald {
  background: linear-gradient(135deg, #059669 0%, #10b981 100%);
  color: #ffffff;
  box-shadow: 0 6px 20px rgba(16, 185, 129, 0.45);
}
.btn-emerald:hover {
  transform: translateY(-3px) scale(1.03);
  box-shadow: 0 10px 25px rgba(16, 185, 129, 0.6);
}
.btn-amber {
  background: linear-gradient(135deg, #d97706 0%, #f59e0b 100%);
  color: #ffffff;
  box-shadow: 0 6px 20px rgba(245, 158, 11, 0.45);
}
.btn-amber:hover {
  transform: translateY(-3px) scale(1.03);
  box-shadow: 0 10px 25px rgba(245, 158, 11, 0.6);
}

.hero-guarantees {
  display: flex;
  align-items: center;
  gap: 0.85rem;
  font-size: 0.74rem;
  color: rgba(255, 255, 255, 0.75);
  font-weight: 600;
}

/* ═══════════════════════════════════════════════════
   RIGHT SHOWCASE COLUMN — LAYERED 3D PRODUCT STAGE
   ═══════════════════════════════════════════════════ */
.hero-showcase-col {
  flex: 0 0 330px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* ─── FLOATING HERO PRODUCT SHOWCASE CARD ─── */
.hero-stage {
  position: relative;
  width: 320px;
  background: linear-gradient(165deg, rgba(30, 41, 59, 0.75) 0%, rgba(15, 23, 42, 0.9) 100%);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 22px;
  padding: 1rem 1.1rem 1.15rem;
  display: flex;
  flex-direction: column;
  box-shadow: 0 24px 48px -12px rgba(0, 0, 0, 0.65), 0 0 0 1px rgba(255, 255, 255, 0.08), inset 0 1px 0 rgba(255, 255, 255, 0.2);
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  animation: heroCardFloat 5s ease-in-out infinite alternate;
}

@keyframes heroCardFloat {
  0% {
    transform: translateY(0px);
  }
  100% {
    transform: translateY(-8px);
  }
}

.hero-stage:hover {
  transform: translateY(-10px) scale(1.02);
  border-color: rgba(56, 189, 248, 0.45);
  box-shadow: 0 28px 56px -12px rgba(2, 132, 199, 0.35), 0 0 0 1px rgba(56, 189, 248, 0.3);
}

.hero-stage.stage-emerald:hover {
  border-color: rgba(52, 211, 153, 0.45);
  box-shadow: 0 28px 56px -12px rgba(5, 150, 105, 0.35), 0 0 0 1px rgba(52, 211, 153, 0.3);
}

/* Card Header */
.hero-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.65rem;
  z-index: 3;
}

.hero-brand-pill {
  font-size: 0.68rem;
  font-weight: 800;
  color: #38bdf8;
  background: rgba(56, 189, 248, 0.12);
  border: 1px solid rgba(56, 189, 248, 0.3);
  padding: 3px 10px;
  border-radius: 99px;
  text-transform: uppercase;
  letter-spacing: 0.8px;
}
.brand-emerald {
  color: #34d399;
  background: rgba(52, 211, 153, 0.12);
  border-color: rgba(52, 211, 153, 0.3);
}

.hero-badge-pill {
  font-size: 0.68rem;
  font-weight: 900;
  color: #ffffff;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  padding: 3px 9px;
  border-radius: 99px;
  box-shadow: 0 3px 8px rgba(239, 68, 68, 0.4);
  letter-spacing: 0.5px;
}
.badge-cyan {
  background: linear-gradient(135deg, #0284c7 0%, #0369a1 100%);
  box-shadow: 0 3px 8px rgba(2, 132, 199, 0.4);
}
.badge-emerald {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
  box-shadow: 0 3px 8px rgba(5, 150, 105, 0.4);
}

/* Image Stage & Ambient Glow */
.hero-image-stage {
  position: relative;
  width: 100%;
  height: 180px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 18px;
  background: radial-gradient(circle at 50% 45%, rgba(255, 255, 255, 0.07) 0%, rgba(15, 23, 42, 0.3) 100%);
  border: 1px solid rgba(255, 255, 255, 0.08);
  overflow: hidden;
  margin-bottom: 0.75rem;
}

.hero-ambient-glow {
  position: absolute;
  top: 45%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 150px;
  height: 150px;
  background: radial-gradient(circle, rgba(56, 189, 248, 0.35) 0%, rgba(56, 189, 248, 0.08) 50%, transparent 70%);
  filter: blur(20px);
  pointer-events: none;
  transition: transform 0.4s ease, opacity 0.4s ease;
}
.glow-emerald {
  background: radial-gradient(circle, rgba(52, 211, 153, 0.35) 0%, rgba(52, 211, 153, 0.08) 50%, transparent 70%);
}

.hero-pedestal-disc {
  position: absolute;
  bottom: 18px;
  left: 50%;
  transform: translateX(-50%);
  width: 180px;
  height: 24px;
  border-radius: 50%;
  background: radial-gradient(ellipse at center, rgba(56, 189, 248, 0.3) 0%, rgba(0, 0, 0, 0.5) 50%, transparent 75%);
  pointer-events: none;
  filter: blur(4px);
}
.disc-emerald {
  background: radial-gradient(ellipse at center, rgba(52, 211, 153, 0.3) 0%, rgba(0, 0, 0, 0.5) 50%, transparent 75%);
}

.hero-shoe-img {
  position: relative;
  z-index: 2;
  width: auto;
  max-width: 90%;
  max-height: 140px;
  object-fit: contain;
  transform: rotate(-6deg) translateY(-2px);
  transition: transform 0.45s cubic-bezier(0.34, 1.56, 0.64, 1), filter 0.4s ease;
  filter: drop-shadow(0 14px 20px rgba(0, 0, 0, 0.6));
}
.hero-stage:hover .hero-shoe-img {
  transform: rotate(-2deg) scale(1.08) translateY(-8px);
  filter: drop-shadow(0 20px 28px rgba(0, 0, 0, 0.7));
}

/* Card Footer Info */
.hero-card-footer {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  z-index: 3;
}

.hero-card-title {
  font-size: 0.88rem;
  font-weight: 700;
  color: #ffffff;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.3;
}

.hero-card-bottom-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 0.15rem;
}

.hero-card-prices {
  display: flex;
  align-items: baseline;
  gap: 0.45rem;
}
.hero-card-prices .price-now {
  font-size: 1.05rem;
  font-weight: 900;
  color: #38bdf8;
}
.hero-card-prices .text-emerald-price {
  color: #34d399 !important;
}
.hero-card-prices .price-old {
  font-size: 0.72rem;
  color: #94a3b8;
  text-decoration: line-through;
}

.hero-card-cta {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 0.72rem;
  font-weight: 700;
  color: #38bdf8;
  background: rgba(56, 189, 248, 0.12);
  border: 1px solid rgba(56, 189, 248, 0.25);
  padding: 4px 10px;
  border-radius: 99px;
  transition: all 0.25s ease;
}
.hero-stage:hover .hero-card-cta {
  background: #38bdf8;
  color: #0f172a;
  box-shadow: 0 4px 12px rgba(56, 189, 248, 0.4);
}
.cta-emerald {
  color: #34d399;
  background: rgba(52, 211, 153, 0.12);
  border-color: rgba(52, 211, 153, 0.25);
}
.hero-stage.stage-emerald:hover .cta-emerald {
  background: #34d399;
  color: #064e3b;
  box-shadow: 0 4px 12px rgba(52, 211, 153, 0.4);
}

/* ─── SLIDE 2: 3-CARD SHOWCASE ─── */
.hero-showcase-cards-col {
  flex: 0 0 360px;
  display: flex;
  gap: 0.7rem;
  align-items: flex-end;
}
.athletic-mini-card {
  position: relative;
  width: 114px;
  background: linear-gradient(165deg, rgba(30, 41, 59, 0.75) 0%, rgba(15, 23, 42, 0.9) 100%);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 18px;
  padding: 0.55rem 0.45rem 0.7rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: 0 14px 28px rgba(0, 0, 0, 0.5), inset 0 1px 0 rgba(255, 255, 255, 0.15);
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.34, 1.56, 0.64, 1);
}
.athletic-mini-card.card-highlight {
  transform: translateY(-10px);
  box-shadow: 0 18px 36px rgba(245, 158, 11, 0.35), 0 0 0 1px rgba(245, 158, 11, 0.4);
  border-color: rgba(245, 158, 11, 0.5);
}
.athletic-mini-card:hover {
  transform: translateY(-14px) scale(1.04);
  border-color: rgba(255, 255, 255, 0.3);
  box-shadow: 0 22px 42px rgba(0, 0, 0, 0.55);
}
.mini-card-badge {
  position: absolute;
  top: -8px;
  left: 50%;
  transform: translateX(-50%);
  background: #ef4444;
  color: #fff;
  font-size: 0.55rem;
  font-weight: 900;
  padding: 2px 7px;
  border-radius: 99px;
  white-space: nowrap;
  letter-spacing: 0.5px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
}
.mini-card-img-box {
  width: 100%;
  height: 74px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: radial-gradient(circle at 50% 50%, rgba(255, 255, 255, 0.1) 0%, rgba(15, 23, 42, 0.4) 100%);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  overflow: hidden;
  margin-top: 0.2rem;
  margin-bottom: 0.4rem;
  padding: 0.2rem;
}
.mini-card-img {
  max-width: 90%;
  max-height: 90%;
  object-fit: contain;
  filter: drop-shadow(0 6px 10px rgba(0, 0, 0, 0.4));
  transition: transform 0.3s ease;
}
.athletic-mini-card:hover .mini-card-img {
  transform: scale(1.1) rotate(-3deg);
}
.mini-card-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1px;
  width: 100%;
}
.mini-card-brand {
  font-size: 0.55rem;
  font-weight: 800;
  color: #f59e0b;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}
.mini-card-name {
  font-size: 0.64rem;
  font-weight: 700;
  color: #ffffff;
  text-align: center;
  width: 95px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  display: block;
}
.mini-card-pricing {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.mini-price-now {
  font-size: 0.76rem;
  font-weight: 850;
  color: #f59e0b;
}
.mini-price-old {
  font-size: 0.58rem;
  color: #94a3b8;
  text-decoration: line-through;
}


/* ─── SLIDER NAVIGATION CONTROLS ─── */
.slider-arrow {
  position: absolute; top: 50%; transform: translateY(-50%);
  background: rgba(255, 255, 255, 0.15); backdrop-filter: blur(10px);
  color: #ffffff; border: 1px solid rgba(255, 255, 255, 0.25);
  font-size: 1.5rem; width: 42px; height: 42px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer; z-index: 10; transition: all 0.25s ease;
}
.slider-arrow:hover { background: rgba(255, 255, 255, 0.35); transform: translateY(-50%) scale(1.1); }
.slider-arrow.prev { left: 14px; }
.slider-arrow.next { right: 14px; }

.slider-dots {
  position: absolute; bottom: 16px; left: 50%; transform: translateX(-50%);
  display: flex; gap: 8px; z-index: 10;
}
.slider-dot {
  width: 24px; height: 4px; border-radius: 99px;
  background: rgba(255, 255, 255, 0.35); cursor: pointer; transition: all 0.3s ease;
}
.slider-dot.active { background: #ffffff; width: 38px; box-shadow: 0 0 8px rgba(255, 255, 255, 0.6); }

/* ═══════════════════════════════════════════════════
   FLASH SALE & PROMOTION SECTION — Premium Athletic
   ═══════════════════════════════════════════════════ */
.flash-sale-section {
  margin-bottom: 2.5rem;
}

.flash-sale-card {
  position: relative;
  background: linear-gradient(135deg, #090d16 0%, #0f1e36 50%, #082f49 100%);
  border: 1px solid rgba(56, 189, 248, 0.25);
  border-radius: 22px;
  padding: 2.25rem 2.75rem;
  overflow: hidden;
  box-shadow: 0 16px 40px -10px rgba(2, 132, 199, 0.25), 0 0 0 1px rgba(255, 255, 255, 0.08);
}

.flash-ambient-flare {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
  filter: blur(60px);
}
.flare-1 {
  width: 250px;
  height: 250px;
  background: rgba(2, 132, 199, 0.3);
  top: -80px;
  right: 15%;
}
.flare-2 {
  width: 180px;
  height: 180px;
  background: rgba(239, 68, 68, 0.2);
  bottom: -60px;
  left: -40px;
}

.flash-sale-content {
  position: relative;
  z-index: 2;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 3rem;
}

.flash-col-info {
  flex: 1.3;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 0.75rem;
}

.flash-header-pills {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  flex-wrap: wrap;
}

.pill-fire-sale {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: #ffffff;
  font-size: 0.72rem;
  font-weight: 900;
  padding: 0.3rem 0.85rem;
  border-radius: 99px;
  letter-spacing: 0.5px;
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.4);
}
.fire-emoji {
  animation: pulse 1.5s ease-in-out infinite;
}

.pill-discount-highlight {
  display: inline-flex;
  align-items: center;
  background: rgba(56, 189, 248, 0.15);
  border: 1px solid rgba(56, 189, 248, 0.35);
  color: #38bdf8;
  font-size: 0.72rem;
  font-weight: 800;
  padding: 0.28rem 0.75rem;
  border-radius: 99px;
  letter-spacing: 0.5px;
}

.flash-campaign-title {
  font-size: 1.85rem;
  font-weight: 950;
  color: #ffffff;
  margin: 0;
  line-height: 1.2;
  letter-spacing: -0.3px;
}

.flash-campaign-desc {
  font-size: 0.88rem;
  color: rgba(255, 255, 255, 0.78);
  margin: 0;
  line-height: 1.45;
  max-width: 500px;
}

/* ─── DIGITAL COUNTDOWN TIMER ─── */
.flash-timer-row {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-top: 0.4rem;
  flex-wrap: wrap;
}

.timer-lead-text {
  font-size: 0.78rem;
  font-weight: 800;
  color: #94a3b8;
  text-transform: uppercase;
  letter-spacing: 0.8px;
}

.flash-digits-group {
  display: flex;
  align-items: center;
  gap: 0.45rem;
}

.digit-box {
  background: rgba(15, 23, 42, 0.9);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 12px;
  width: 56px;
  height: 58px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: inset 0 1px 1px rgba(255, 255, 255, 0.15), 0 4px 12px rgba(0, 0, 0, 0.3);
  transition: transform 0.2s ease, border-color 0.2s ease;
}
.digit-box:hover {
  border-color: rgba(56, 189, 248, 0.5);
  transform: translateY(-2px);
}
.digit-sec {
  border-color: rgba(239, 68, 68, 0.4);
  background: rgba(30, 15, 20, 0.9);
}

.digit-num {
  font-size: 1.35rem;
  font-weight: 950;
  color: #ffffff;
  line-height: 1;
  font-variant-numeric: tabular-nums;
}
.digit-sec .digit-num {
  color: #f87171;
}

.digit-lbl {
  font-size: 0.58rem;
  font-weight: 800;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-top: 2px;
}

.digit-colon {
  font-size: 1.4rem;
  font-weight: 900;
  color: #38bdf8;
  line-height: 1;
  margin-top: -10px;
}

/* ─── RIGHT ACTION & PROGRESS PANEL ─── */
.flash-col-action {
  flex: 0.95;
  display: flex;
  flex-direction: column;
  gap: 1rem;
  min-width: 320px;
}

.flash-progress-panel {
  background: rgba(15, 23, 42, 0.75);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 16px;
  padding: 1.15rem 1.35rem;
  display: flex;
  flex-direction: column;
  gap: 0.65rem;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.25);
}

.progress-panel-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.panel-tag {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  font-size: 0.8rem;
  font-weight: 800;
  color: #ffffff;
}

.panel-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #38bdf8;
  box-shadow: 0 0 8px #38bdf8;
  animation: pulse 1.8s ease-in-out infinite;
}

.panel-urgency {
  font-size: 0.72rem;
  font-weight: 800;
  color: #f59e0b;
  background: rgba(245, 158, 11, 0.15);
  padding: 2px 8px;
  border-radius: 99px;
}

.progress-track-custom {
  background: rgba(255, 255, 255, 0.1);
  height: 10px;
  border-radius: 99px;
  overflow: hidden;
  position: relative;
}

.progress-bar-custom {
  height: 100%;
  background: linear-gradient(90deg, #0284c7 0%, #38bdf8 70%, #f59e0b 100%);
  border-radius: 99px;
  transition: width 1s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
}

.progress-glow-tip {
  position: absolute;
  right: 0;
  top: 0;
  bottom: 0;
  width: 12px;
  background: #ffffff;
  border-radius: 50%;
  filter: blur(2px);
}

.progress-panel-bottom {
  display: flex;
  justify-content: space-between;
  font-size: 0.72rem;
  color: #94a3b8;
}
.progress-panel-bottom strong {
  color: #ffffff;
}

.btn-flash-action {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  width: 100%;
  padding: 0.85rem 1.5rem;
  background: linear-gradient(135deg, #0284c7 0%, #0ea5e9 100%);
  color: #ffffff;
  font-size: 0.9rem;
  font-weight: 900;
  letter-spacing: 0.8px;
  border: none;
  border-radius: 14px;
  cursor: pointer;
  box-shadow: 0 8px 24px rgba(2, 132, 199, 0.4);
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
  text-transform: uppercase;
}
.btn-flash-action:hover {
  transform: translateY(-3px) scale(1.02);
  box-shadow: 0 12px 30px rgba(2, 132, 199, 0.6);
  background: linear-gradient(135deg, #0369a1 0%, #0284c7 100%);
}

/* Service Warranties */
.brand-warranties-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.25rem;
  margin-bottom: 2.5rem;
}

.warranty-card {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  display: flex;
  align-items: center;
  gap: 1.15rem;
  padding: 1.25rem 1.35rem;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04);
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
  cursor: default;
}

.warranty-card:hover {
  transform: translateY(-4px);
  border-color: #0284c7;
  box-shadow: 0 10px 25px rgba(2, 132, 199, 0.15);
}

.warranty-icon {
  font-size: 2rem;
  line-height: 1;
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: transform 0.3s ease, background 0.3s ease;
}
.warranty-card:hover .warranty-icon {
  transform: scale(1.1);
  background: #e0f2fe;
}

.warranty-info {
  display: flex;
  flex-direction: column;
}

.warranty-title {
  font-size: 0.92rem;
  font-weight: 800;
  color: #0f172a;
  margin-bottom: 0.2rem;
}

.warranty-subtitle {
  font-size: 0.76rem;
  color: #64748b;
  line-height: 1.35;
}

/* Discover by Sport */
.discover-sports-section {
  margin-bottom: 2.25rem;
}

.section-title-gofit {
  font-size: 1.8rem;
  font-weight: 900;
  color: #002d62;
  margin-bottom: 0.5rem;
  letter-spacing: 0.5px;
}

.text-center {
  text-align: center;
}

.section-subtitle-gofit {
  font-size: 0.95rem;
  color: var(--text-secondary);
  margin-bottom: 2.5rem;
}

.sports-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.5rem;
}

.sport-card {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-md);
  padding: 2rem 1.5rem;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--glass-shadow);
  display: flex;
  flex-direction: column;
  align-items: center;
}

.sport-card:hover {
  transform: translateY(-5px);
  border-color: var(--accent-color);
  box-shadow: 0 12px 24px rgba(0, 130, 195, 0.08);
}

.sport-card-icon {
  font-size: 2.8rem;
  margin-bottom: 1rem;
  line-height: 1;
}

.sport-card-title {
  font-size: 1.1rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 0.5rem;
}

.sport-card-desc {
  font-size: 0.78rem;
  color: var(--text-secondary);
  line-height: 1.5;
  margin-bottom: 1.5rem;
  flex-grow: 1;
}

.sport-card-btn {
  font-size: 0.82rem;
  font-weight: 700;
  color: var(--accent-color);
  transition: color 0.15s ease;
}

.sport-card:hover .sport-card-btn {
  color: var(--accent-hover);
}

/* Featured Products */
.featured-products-section {
  margin-bottom: 2.25rem;
}

.section-header-pos {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 2rem;
  flex-wrap: wrap;
  gap: 1rem;
}

.header-left {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 0.75rem;
}

/* Tabs styles */
.home-tabs-row {
  display: flex;
  background-color: #f1f5f9;
  border-radius: 6px;
  padding: 4px;
  border: 1px solid #e2e8f0;
}

.tab-btn-home {
  background: transparent;
  border: none;
  font-size: 0.85rem;
  font-weight: 800;
  color: #475569;
  padding: 0.5rem 1.25rem;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.tab-btn-home:hover {
  color: #0f172a;
}

.tab-btn-home.active {
  background-color: #ffffff;
  color: var(--accent-color);
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}

.btn-view-all {
  color: var(--accent-color);
  font-weight: 800;
  font-size: 0.9rem;
  transition: color 0.15s ease;
  margin-bottom: 0.25rem;
}

.btn-view-all:hover {
  color: var(--accent-hover);
  text-decoration: underline;
}

.empty-tab-state {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-md);
  padding: 3.5rem;
  text-align: center;
}

/* Grid Products */
.grid-products-gofit {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.5rem;
}

.product-card-gofit {
  background-color: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 4px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  cursor: pointer;
  transition: all 0.25s ease;
  position: relative;
}

.product-card-gofit:hover {
  border-color: var(--accent-color);
  box-shadow: 0 4px 15px rgba(0, 130, 195, 0.08);
}

.prod-img-wrapper {
  background-color: #f3f4f6;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  margin: 0.25rem;
  border-radius: 3px;
  border-bottom: none;
}

.prod-image-main {
  max-width: 85%;
  max-height: 85%;
  object-fit: contain;
  transition: transform 0.3s ease;
}

.product-card-gofit:hover .prod-image-main {
  transform: scale(1.06);
}

.prod-badges-stack {
  position: absolute;
  top: 8px;
  left: 8px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  align-items: flex-start;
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

.prod-tag-eco {
  background-color: #10b981;
  color: #ffffff;
  font-size: 0.65rem;
  font-weight: 700;
  padding: 0.2rem 0.45rem;
  border-radius: 3px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.08);
}

.prod-tag-bestseller {
  background-color: #ef4444;
  color: #ffffff;
  font-size: 0.65rem;
  font-weight: 700;
  padding: 0.2rem 0.45rem;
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
  color: var(--accent-color);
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
  font-size: 0.92rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 0.4rem;
  line-height: 1.35;
  height: 2.5rem;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.specs-gofit {
  font-size: 0.75rem;
  color: var(--text-muted);
  margin-bottom: 0.6rem;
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
  color: var(--text-muted);
  text-decoration: line-through;
}

.prod-sizes-row {
  display: flex;
  gap: 4px;
  margin-bottom: 1.25rem;
  flex-wrap: wrap;
}

.size-mini-badge {
  background-color: #f8fafc;
  color: var(--text-secondary);
  font-size: 0.68rem;
  font-weight: 700;
  padding: 0.15rem 0.45rem;
  border-radius: 3px;
  border: 1px solid var(--glass-border);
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
  color: var(--color-success, #10b981);
}
.stock-status-tag-mini.lowstock {
  color: #f59e0b;
}
.stock-status-tag-mini.allincart {
  color: #3b82f6;
}
.stock-status-tag-mini.outofstock {
  color: #ef4444;
}

.btn-add-cart-gofit {
  background-color: #002d62;
  color: #ffffff;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
  font-weight: 700;
  transition: all 0.2s ease;
  box-shadow: 0 2px 6px rgba(0, 45, 98, 0.15);
  border: none;
  cursor: pointer;
}

.btn-add-cart-gofit:hover {
  background-color: var(--accent-color);
  transform: scale(1.05);
}

/* Technology Highlight Section */
.tech-ecosystem-section {
  background-color: #f0f7ff;
  border: 1px solid #c0dfff;
  border-radius: var(--border-radius-lg);
  padding: 2rem 2.25rem;
  margin-bottom: 2.25rem;
}

.tech-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 2rem;
  margin-top: 1.5rem;
}

.tech-card {
  background: #ffffff;
  border: 1px solid rgba(192, 223, 255, 0.8);
  border-radius: var(--border-radius-md);
  padding: 1.75rem;
  box-shadow: 0 4px 6px -1px rgba(0, 45, 98, 0.03);
}

.tech-card-badge {
  background-color: #e0f2fe;
  color: var(--accent-color);
  font-size: 0.68rem;
  font-weight: 800;
  padding: 0.2rem 0.5rem;
  border-radius: 3px;
  display: inline-block;
  margin-bottom: 0.85rem;
  letter-spacing: 0.5px;
}

.tech-card h4 {
  font-size: 1.1rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 0.6rem;
}

.tech-card p {
  font-size: 0.82rem;
  color: var(--text-secondary);
  line-height: 1.55;
}

/* Brands Showcase */
.brands-showcase-section {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-lg);
  padding: 2rem 2.5rem;
  margin-bottom: 2.5rem;
  box-shadow: var(--glass-shadow);
}

.brands-showcase-title {
  font-size: 0.95rem;
  font-weight: 800;
  color: #64748b;
  letter-spacing: 1.5px;
  text-transform: uppercase;
  text-align: center;
  margin-bottom: 2rem;
}

.brands-flex {
  display: flex;
  justify-content: space-around;
  align-items: center;
  flex-wrap: wrap;
  gap: 1.5rem;
}

.brand-logo-card {
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  padding: 1.25rem 2.25rem;
  min-width: 160px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  flex-direction: column;
}

.brand-logo-card:hover {
  border-color: var(--accent-color);
  background-color: #f0f9ff;
  transform: translateY(-2px);
}

.brand-logo-text {
  font-size: 1.3rem;
  font-weight: 900;
  color: #0f172a;
}

.brand-logo-sub {
  font-size: 0.68rem;
  color: #64748b;
  margin-top: 2px;
}

/* Chatbot Floating Widget */
.chatbot-floating-widget {
  position: fixed;
  bottom: 25px;
  right: 25px;
  z-index: 1000;
  font-family: var(--font-family);
}

.chatbot-toggle-btn {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background-color: var(--accent-color);
  color: #ffffff;
  border: none;
  font-size: 1.6rem;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 8px 20px rgba(0, 130, 195, 0.35);
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  position: relative;
}

.chatbot-toggle-btn:hover {
  background-color: var(--accent-hover);
  transform: scale(1.05);
}

.chatbot-toggle-btn.open {
  transform: rotate(90deg);
  background-color: #ef4444;
  box-shadow: 0 8px 20px rgba(239, 68, 68, 0.3);
}

.chat-badge-dot {
  position: absolute;
  top: 0;
  right: 0;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background-color: #ef4444;
  border: 2px solid #ffffff;
}

.chatbot-panel {
  position: absolute;
  bottom: 70px;
  right: 0;
  width: 360px;
  height: 500px;
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  animation: slideUpChat 0.3s cubic-bezier(0.165, 0.84, 0.44, 1);
}

@keyframes slideUpChat {
  0% { transform: translateY(20px); opacity: 0; }
  100% { transform: translateY(0); opacity: 1; }
}

.chatbot-header {
  background-color: #002d62;
  color: #ffffff;
  padding: 0.95rem 1.25rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chatbot-brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.chatbot-avatar {
  font-size: 1.5rem;
}

.chatbot-title-info h4 {
  font-size: 0.9rem;
  font-weight: 800;
  line-height: 1.2;
}

.chatbot-title-info span {
  font-size: 0.68rem;
  color: #cbd5e1;
}

.btn-close-chat {
  background: transparent;
  border: none;
  color: #ffffff;
  font-size: 1.5rem;
  cursor: pointer;
  line-height: 1;
}

.chat-messages {
  flex-grow: 1;
  padding: 1.25rem;
  overflow-y: auto;
  background-color: #f8fafc;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.message-row {
  display: flex;
  flex-direction: column;
  max-width: 80%;
}

.message-user {
  align-self: flex-end;
  align-items: flex-end;
}

.message-bot {
  align-self: flex-start;
  align-items: flex-start;
}

.msg-bubble {
  padding: 0.65rem 0.95rem;
  border-radius: 8px;
  font-size: 0.82rem;
  line-height: 1.45;
}

.message-user .msg-bubble {
  background-color: var(--accent-color);
  color: #ffffff;
  border-bottom-right-radius: 0px;
}

.message-bot .msg-bubble {
  background-color: #ffffff;
  color: #1e293b;
  border: 1px solid #e2e8f0;
  border-bottom-left-radius: 0px;
}

.msg-time {
  font-size: 0.62rem;
  color: #94a3b8;
  margin-top: 3px;
}

/* Suggestions block */
.chatbot-suggestions {
  display: flex;
  gap: 6px;
  padding: 8px 12px;
  overflow-x: auto;
  background-color: #ffffff;
  border-top: 1px solid #f1f5f9;
  white-space: nowrap;
}

.chatbot-suggestions button {
  background-color: #f1f5f9;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  font-size: 0.72rem;
  padding: 4px 10px;
  cursor: pointer;
  font-weight: 700;
  color: #475569;
  transition: all 0.2s;
}

.chatbot-suggestions button:hover {
  background-color: #e0f2fe;
  border-color: #bae6fd;
  color: var(--accent-color);
}

.chat-input-row {
  display: flex;
  padding: 10px 12px;
  border-top: 1px solid #f1f5f9;
  background-color: #ffffff;
  align-items: center;
  gap: 8px;
}

.chat-input-field {
  flex-grow: 1;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  height: 36px;
  padding: 0 10px;
  font-size: 0.82rem;
  outline: none;
}

.chat-input-field:focus {
  border-color: var(--accent-color);
}

.btn-chat-send {
  background-color: var(--accent-color);
  color: #ffffff;
  border: none;
  width: 36px;
  height: 36px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background-color 0.2s;
  font-size: 0.95rem;
}

.btn-chat-send:hover {
  background-color: var(--accent-hover);
}

.typing-indicator .msg-bubble {
  display: flex;
  gap: 4px;
  padding: 0.5rem 0.75rem;
}

.dot-typing {
  width: 6px;
  height: 6px;
  background-color: #94a3b8;
  border-radius: 50%;
  animation: bounceDot 0.6s infinite alternate;
}

.dot-typing:nth-child(2) { animation-delay: 0.2s; }
.dot-typing:nth-child(3) { animation-delay: 0.4s; }

@keyframes bounceDot {
  0% { transform: translateY(0); }
  100% { transform: translateY(-4px); }
}

/* Chat link format */
:deep(.chat-link) {
  color: var(--accent-color);
  font-weight: 750;
  text-decoration: underline;
  cursor: pointer;
}

:deep(.chat-link:hover) {
  color: var(--accent-hover);
}

/* Toast Notification */
.custom-toast-notification {
  position: fixed;
  bottom: 30px;
  right: 30px;
  background-color: #0f172a;
  color: #ffffff;
  padding: 0.95rem 1.5rem;
  border-radius: 6px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.25);
  display: flex;
  align-items: center;
  gap: 0.75rem;
  z-index: 2000;
  border-left: 4px solid var(--accent-color);
}

.toast-success-icon {
  background-color: var(--accent-color);
  color: #ffffff;
  font-size: 0.72rem;
  font-weight: bold;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.toast-text {
  font-size: 0.85rem;
  font-weight: 700;
}

/* Slide-Fade transition */
.slide-fade-enter-active {
  transition: all 0.3s ease-out;
}

.slide-fade-leave-active {
  transition: all 0.2s cubic-bezier(1, 0.5, 0.8, 1);
}

.slide-fade-enter-from,
.slide-fade-leave-to {
  transform: translateY(20px);
  opacity: 0;
}

/* Loader anim */
.spinner-blue {
  width: 36px;
  height: 36px;
  border: 4px solid #e0f2fe;
  border-top: 4px solid var(--accent-color);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@media (max-width: 1024px) {
  .grid-products-gofit, .sports-grid, .tech-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .brand-warranties-row {
    grid-template-columns: repeat(2, 1fr);
  }
  .visual-banners-grid {
    grid-template-columns: 1fr;
  }
  .flash-sale-banner {
    flex-direction: column;
    gap: 1.5rem;
  }
  .sale-progress-box {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .hero-slider-wrapper {
    height: auto;
  }
  .hero-slide {
    position: relative;
    flex-direction: column;
    padding: 2.5rem 2rem;
    gap: 2rem;
    height: auto;
    opacity: 1;
    visibility: visible;
    display: none;
  }
  .hero-slide.active {
    display: flex;
  }
  .hero-shoe-img {
    max-height: 240px;
  }
  .grid-products-gofit, .sports-grid, .tech-grid {
    grid-template-columns: 1fr;
  }
  .specs-bullets-list {
    grid-template-columns: 1fr;
  }
  .chatbot-panel {
    width: 320px;
    right: 0;
  }
  .sports-quick-nav-container {
    gap: 1rem;
  }
  .sport-circle-icon {
    width: 60px;
    height: 60px;
  }
  .emoji-circle {
    font-size: 1.8rem;
  }
  .full-width-outdoor-banner {
    padding: 2rem;
    height: auto;
  }
  .full-banner-title {
    font-size: 1.4rem;
  }
  .visual-banner-card {
    padding: 1.5rem;
    height: 280px;
  }
  .banner-title-text {
    font-size: 1.3rem;
  }
}

/* Circular Sports Navigation */
.sports-quick-nav-section {
  margin-bottom: 2.5rem;
  background: #ffffff;
  padding: 1.75rem 1.5rem;
  border-radius: 20px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
}

.quick-nav-title {
  font-size: 1rem;
  font-weight: 900;
  color: #0f172a;
  margin-bottom: 1.5rem;
  letter-spacing: 1px;
  text-transform: uppercase;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.sports-quick-nav-container {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 2.25rem;
  flex-wrap: wrap;
}

.sport-quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
  padding: 0.5rem 0.75rem;
  border-radius: 16px;
}

.sport-circle-icon {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border: 2px solid #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.06);
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
  margin-bottom: 0.6rem;
}

.emoji-circle {
  font-size: 2rem;
  line-height: 1;
  transition: transform 0.3s ease;
}

.sport-circle-label {
  font-size: 0.85rem;
  font-weight: 800;
  color: #334155;
  text-align: center;
  transition: color 0.2s ease;
  white-space: nowrap;
}

.sport-quick-item:hover {
  transform: translateY(-6px);
}
.sport-quick-item:hover .sport-circle-icon {
  background: linear-gradient(135deg, #e0f2fe 0%, #bae6fd 100%);
  border-color: #0284c7;
  box-shadow: 0 10px 24px rgba(2, 132, 199, 0.25);
  transform: scale(1.06);
}
.sport-quick-item:hover .emoji-circle {
  transform: scale(1.15);
}
.sport-quick-item:hover .sport-circle-label {
  color: #0284c7;
}

.sport-quick-item:hover .sport-circle-icon {
  background-color: var(--accent-color);
  border-color: var(--accent-color);
  box-shadow: 0 10px 15px -3px rgba(0, 130, 195, 0.3);
}

.sport-quick-item:hover .emoji-circle {
  transform: scale(1.1);
}

.sport-quick-item:hover .sport-circle-label {
  color: var(--accent-color);
}

/* Sport block sections */
.sport-block-section {
  background-color: #ffffff;
  padding: 1.5rem;
  border-radius: var(--border-radius-lg);
  border: 1px solid #e5e7eb;
  margin-bottom: 2rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.02);
}

.sport-block-banner {
  position: relative;
  height: 200px;
  border-radius: var(--border-radius-md);
  overflow: hidden;
  display: flex;
  align-items: center;
  padding: 2rem;
  margin-bottom: 1.5rem;
}

.running-cover {
  background: linear-gradient(135deg, rgba(15, 23, 42, 0.8) 0%, rgba(0, 130, 195, 0.85) 100%), url('https://images.unsplash.com/photo-1476480862126-209bfaa8edc8?q=80&w=1000&auto=format&fit=crop');
  background-size: cover;
  background-position: center;
  background-blend-mode: overlay;
}

.trail-cover {
  background: linear-gradient(135deg, rgba(15, 23, 42, 0.8) 0%, rgba(0, 130, 195, 0.85) 100%), url('https://images.unsplash.com/photo-1502680390469-be75c86b636f?q=80&w=1000&auto=format&fit=crop');
  background-size: cover;
  background-position: center;
  background-blend-mode: overlay;
}

.training-cover {
  background: linear-gradient(135deg, rgba(15, 23, 42, 0.8) 0%, rgba(0, 130, 195, 0.85) 100%), url('https://images.unsplash.com/photo-1517838277536-f5f99be501cd?q=80&w=1000&auto=format&fit=crop');
  background-size: cover;
  background-position: center;
  background-blend-mode: overlay;
}

.sport-cover-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to right, rgba(0,0,0,0.5) 30%, rgba(0,0,0,0.1) 100%);
  z-index: 1;
}

.sport-cover-content {
  position: relative;
  z-index: 2;
  color: #ffffff;
  max-width: 600px;
  text-align: left;
}

.sport-tag-label {
  font-size: 0.72rem;
  font-weight: 800;
  color: #38bdf8;
  background: rgba(255, 255, 255, 0.15);
  padding: 0.25rem 0.6rem;
  border-radius: 4px;
  letter-spacing: 1.5px;
  display: inline-block;
  margin-bottom: 0.5rem;
}

.sport-cover-title {
  font-size: 1.8rem;
  font-weight: 950;
  margin-bottom: 0.5rem;
  letter-spacing: 0.5px;
}

.sport-cover-desc {
  font-size: 0.88rem;
  color: #e2e8f0;
  margin-bottom: 1rem;
  line-height: 1.45;
}

.btn-sport-cover-view {
  background-color: var(--accent-color);
  color: #ffffff !important;
  font-weight: 800;
  font-size: 0.82rem;
  padding: 0.6rem 1.25rem;
  border-radius: var(--border-radius-sm);
  display: inline-block;
  transition: all 0.2s ease;
}

.btn-sport-cover-view:hover {
  background-color: var(--accent-hover);
  transform: translateY(-1px);
}

/* Subcategories row under cover */
.sport-subcats-row {
  display: flex;
  gap: 1rem;
  margin-bottom: 1.5rem;
  overflow-x: auto;
  padding-bottom: 0.5rem;
}

.sport-subcat-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background-color: #f3f4f6;
  border: 1px solid #e5e7eb;
  padding: 0.4rem 0.85rem;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.sport-subcat-item:hover {
  background-color: #e0f2fe;
  border-color: #bae6fd;
}

.sport-subcat-item:hover .subcat-label {
  color: var(--accent-color);
}

.subcat-circle {
  font-size: 1rem;
}

.subcat-label {
  font-size: 0.82rem;
  font-weight: 700;
  color: #374151;
}

/* 5-column product grid */
.grid-products-5col {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 1.25rem;
}

/* Flat product card styling (GOFIT style) */
.product-flat-card {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.45);
  border-radius: var(--border-radius-md);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  cursor: pointer;
  transition: all 0.25s ease;
  position: relative;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.03), 0 2px 4px -2px rgba(0, 0, 0, 0.03);
}

.product-flat-card:hover {
  border-color: rgba(96, 165, 250, 0.6);
  box-shadow: 0 8px 20px rgba(59, 130, 246, 0.12);
  transform: translateY(-2px);
}

.flat-img-wrapper {
  background-color: #f3f4f6;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  margin: 0.25rem;
  border-radius: 3px;
}

.flat-img {
  max-width: 85%;
  max-height: 85%;
  object-fit: contain;
  transition: transform 0.3s ease;
}

.product-flat-card:hover .flat-img {
  transform: scale(1.06);
}

/* flat-tag-sale styling replaced by unified prod-badges-stack */

.flat-info {
  padding: 0.85rem;
  display: flex;
  flex-direction: column;
  flex-grow: 1;
}

.flat-brand {
  font-size: 0.68rem;
  font-weight: 800;
  color: var(--accent-color);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 0.25rem;
}

.flat-title {
  font-size: 0.85rem;
  font-weight: 800;
  color: #0f1e36;
  margin-bottom: 0.35rem;
  line-height: 1.35;
  height: 2.3rem;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.flat-rating-row {
  display: flex;
  align-items: center;
  gap: 2px;
  margin-bottom: 0.5rem;
}

.flat-star {
  color: #f59e0b;
  font-size: 0.8rem;
}

.flat-rating-val {
  font-size: 0.72rem;
  font-weight: 800;
  color: #374151;
}

.flat-rating-count {
  font-size: 0.68rem;
  color: #9ca3af;
}

.flat-colors-dots {
  display: flex;
  gap: 4px;
  margin-bottom: 0.75rem;
}

.color-dot-circle {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  border: 1px solid #e5e7eb;
}

.color-dot-circle.bg-navy { background-color: #002d62; }
.color-dot-circle.bg-black { background-color: #111827; }
.color-dot-circle.bg-white { background-color: #ffffff; }
.color-dot-circle.bg-green { background-color: #059669; }
.color-dot-circle.bg-grey { background-color: #6b7280; }
.color-dot-circle.bg-red { background-color: #ef4444; }

.flat-price-row {
  display: flex;
  align-items: baseline;
  gap: 0.4rem;
  margin-top: auto;
}

.flat-price-now {
  font-size: 1.05rem;
  font-weight: 900;
  color: #0f1e36;
}

.flat-price-old {
  font-size: 0.78rem;
  color: #9ca3af;
  text-decoration: line-through;
}

@media (max-width: 1200px) {
  .grid-products-5col {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 900px) {
  .grid-products-5col {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 600px) {
  .grid-products-5col {
    grid-template-columns: repeat(2, 1fr);
    gap: 0.75rem;
  }
  .sport-block-banner {
    height: 160px;
    padding: 1.25rem;
  }
  .sport-cover-title {
    font-size: 1.4rem;
  }
}
</style>
