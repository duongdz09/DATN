<template>
  <div class="home-container">
    <!-- Hero Slider Section (GOFIT Premium Style) -->
    <div class="hero-slider-wrapper">
      <div 
        v-for="(slide, index) in heroSlides" 
        :key="index"
        :class="['hero-slide', { active: activeSlideIndex === index }]"
      >
        <!-- Full-bleed background image with overlay -->
        <div class="slide-bg-layer" :style="{ backgroundImage: `url(${slide.bgImage})` }"></div>
        <div class="slide-overlay" :style="{ background: slide.overlayGradient }"></div>

        <!-- Slide 0: Siêu Deal Giữa Tháng -->
        <template v-if="index === 0">
          <div class="slide-inner slide-deal">
            <div class="deal-left">
              <div class="deal-header-row">
                <h1 class="deal-hero-title">GOFIT — Elevate<br/><span class="deal-highlight">Your Stride</span></h1>
                <div class="deal-date-pill">
                  <span class="deal-date-icon">📅</span>
                  <span>15.6 - 22.6</span>
                </div>
              </div>
              
              <div class="deal-coupons-row">
                <div class="deal-coupon" v-for="(cp, ci) in [{val:'5%',min:'350K',max:'30K',code:'06MID5'},{val:'7%',min:'650K',max:'80K',code:'06MID7'},{val:'9%',min:'1.2 triệu',max:'200K',code:'06MID9'},{val:'10%',min:'2.5 triệu',max:'500K',code:'06MID10'}]" :key="ci">
                  <div class="coupon-top">
                    <span class="coupon-percent">Giảm <strong>{{ cp.val }}</strong></span>
                  </div>
                  <div class="coupon-mid">
                    <span>đơn từ {{ cp.min }} (tối đa {{ cp.max }})</span>
                  </div>
                  <div class="coupon-bot">
                    <span class="coupon-code-tag">NHẬP MÃ: <strong>{{ cp.code }}</strong></span>
                  </div>
                </div>
              </div>
              
              <div class="deal-football-strip">
                <span class="football-emoji">⚽</span>
                <span class="football-text"><strong>Giảm 10%</strong> đơn từ 600K (tối đa 200K) — có ít nhất 1 sản phẩm bóng đá</span>
                <span class="football-code-pill">NHẬP MÃ: <strong>BONGDA</strong></span>
              </div>

              <div class="deal-bottom-row">
                <button @click="navigateSlide(slide.link)" class="btn-hero-action btn-deal">
                  <span>MUA NGAY</span>
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14M12 5l7 7-7 7"/></svg>
                </button>
                <span class="deal-fine-print">* Áp dụng cho đơn hàng website & app</span>
              </div>
            </div>
            <div class="deal-right" @click="navigateProduct(1)" style="cursor: pointer;">
              <img src="https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=500" alt="Sneaker deal" class="deal-product-img" />
            </div>
          </div>
        </template>

        <!-- Slide 1: Chinh Phục Địa Hình -->
        <template v-else-if="index === 1">
          <div class="slide-inner slide-sale">
            <div class="sale-left">
              <div class="sale-tag-row">
                <span class="sale-event-tag">🔥 SỰ KIỆN HOT</span>
                <span class="sale-timer-tag">Kết thúc sau 3 ngày</span>
              </div>
              <h1 class="sale-hero-title">Chinh Phục<br/>Địa Hình</h1>
              <div class="sale-discount-row">
                <span class="sale-discount-text">Giảm tới</span>
                <span class="sale-discount-number">50<span class="sale-pct">%</span></span>
              </div>
              <p class="sale-desc">Khám phá các dòng giày chạy trail Salomon, Nike Pegasus Trail và phụ kiện dã ngoại chuyên nghiệp giảm giá tới 50%.</p>
              <div class="sale-features-row">
                <div class="sale-feature-chip">
                  <span class="sf-icon">🚚</span>
                  <span>Free ship toàn quốc</span>
                </div>
                <div class="sale-feature-chip">
                  <span class="sf-icon">🔄</span>
                  <span>Đổi trả 30 ngày</span>
                </div>
                <div class="sale-feature-chip">
                  <span class="sf-icon">✅</span>
                  <span>Chính hãng 100%</span>
                </div>
              </div>
              <button @click="navigateSlide(slide.link)" class="btn-hero-action btn-sale">
                <span>MUA NGAY</span>
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14M12 5l7 7-7 7"/></svg>
              </button>
            </div>
            <div class="sale-right" @click="navigateProduct(7)" style="cursor: pointer;">
              <div class="sale-product-showcase">
                <img src="https://images.unsplash.com/photo-1460353581641-37baddab0fa2?w=500" alt="Salomon Speedcross 6" class="sale-main-product" />
                <div class="sale-badge-float">-50%</div>
              </div>
            </div>
          </div>
        </template>

        <!-- Slide 2: Bứt Phá Giới Hạn -->
        <template v-else-if="index === 2">
          <div class="slide-inner slide-summer">
            <div class="summer-left">
              <span class="summer-label-tag">☀️ DÀNH CHO GYM & WORKOUT</span>
              <h1 class="summer-hero-title">Bứt Phá<br/>Giới Hạn<br/><span class="summer-brand">Gym & Training</span></h1>
              <div class="summer-promo-pill">
                <span>Càng mua càng giảm — lên đến</span>
                <span class="summer-25">25%</span>
              </div>
              <button @click="navigateSlide(slide.link)" class="btn-hero-action btn-summer">
                <span>KHÁM PHÁ NGAY</span>
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14M12 5l7 7-7 7"/></svg>
              </button>
            </div>
            <div class="summer-right">
              <div 
                class="summer-card" 
                v-for="(prod, pi) in [
                  {id: 6, name: 'Nike Pegasus Trail 4', old: '3.800.000đ', price: '3.200.000', img: 'https://images.unsplash.com/photo-1539185441755-769473a23570?w=200', tag: 'GIÁ GIẢM'},
                  {id: 8, name: 'Nike Metcon 8', old: '3.900.000đ', price: '3.350.000', img: 'https://images.unsplash.com/photo-1511556532299-8f662fc26c06?w=200', tag: 'BÁN CHẠY'},
                  {id: 5, name: 'Nike Pegasus 39', old: '3.500.000đ', price: '2.950.000', img: 'https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?w=200', tag: 'GIÁ GIẢM'}
                ]" 
                :key="pi"
                @click="navigateProduct(prod.id)"
              >
                <div class="summer-card-badge">{{ prod.tag }}</div>
                <img :src="prod.img" :alt="prod.name" class="summer-card-img" />
                <div class="summer-card-info">
                  <span class="summer-card-name">{{ prod.name }}</span>
                  <span class="summer-card-old">{{ prod.old }}</span>
                  <span class="summer-card-price">{{ prod.price }}<sup>đ</sup></span>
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
    
    <!-- GOFIT Fit Finder Section -->
    <section class="fit-finder-section">
      <div class="fit-finder-glass-card">
        <div class="fit-finder-header text-center">
          <span class="fit-finder-badge">🔍 TRẢI NGHIỆM ĐỘC BẢN</span>
          <h2 class="fit-finder-title">GOFIT FIT FINDER</h2>
          <p class="fit-finder-subtitle">Tìm kiếm đôi giày thể thao và kích cỡ (Size) tối ưu, vừa vặn tuyệt đối cho đôi chân của bạn.</p>
        </div>
        
        <div class="fit-finder-form-row">
          <div class="fit-finder-field field-size">
            <label class="fit-finder-label">KÍCH CỠ GIÀY CỦA BẠN (SIZE)</label>
            <div class="size-selector-grid">
              <button 
                v-for="size in [38, 39, 40, 41, 42, 43, 44]" 
                :key="size" 
                type="button" 
                :class="['fit-size-btn', { active: fitFinderSize === size }]"
                @click="fitFinderSize = size"
              >
                {{ size }}
              </button>
            </div>
          </div>
          
          <div class="fit-finder-field field-style">
            <label class="fit-finder-label">PHONG CÁCH THỂ THAO</label>
            <select v-model="fitFinderStyle" class="fit-style-select">
              <option value="">-- Tất cả phong cách --</option>
              <option value="1">🏃 Chạy Bộ (Running)</option>
              <option value="5">🏔️ Chinh phục địa hình (Trail)</option>
              <option value="6">🏋️ Tập luyện & Gym (Training)</option>
            </select>
          </div>
          
          <div class="fit-finder-action">
            <button @click="runFitFinder" class="btn-fit-finder-submit">
              <span>TÌM GIÀY PHÙ HỢP</span>
              <span class="btn-arrow-icon">⚡</span>
            </button>
          </div>
        </div>
        
        <!-- Loading Animation (Tech gradient pulse) -->
        <div v-if="fitFinderLoading" class="fit-finder-loading-box">
          <div class="gradient-spinner"></div>
          <p class="loading-text">Đang phân tích dữ liệu tồn kho biến thể và size tương thích...</p>
        </div>
        
        <!-- Search Results -->
        <div v-if="fitFinderSearched && !fitFinderLoading" class="fit-finder-results-box">
          <h4 class="results-title" v-if="fitFinderResults.length > 0">👟 ĐỀ XUẤT PHÙ HỢP DÀNH CHO BẠN:</h4>
          <h4 class="results-title" v-else>😢 RẤT TIẾC, CHƯA CÓ GIÀY PHÙ HỢP SIZE {{ fitFinderSize }} CHO PHONG CÁCH NÀY:</h4>
          
          <div class="fit-results-grid" v-if="fitFinderResults.length > 0">
            <div 
              v-for="product in fitFinderResults" 
              :key="product.id" 
              class="fit-result-item-card"
              @click="viewDetails(product.id)"
            >
              <div class="result-img-box">
                <img :src="product.bienTheList && product.bienTheList[0] && product.bienTheList[0].duongDanAnh ? product.bienTheList[0].duongDanAnh : '/gofit_default_shoe.png'" alt="shoe" class="result-img" />
              </div>
              <div class="result-info-box">
                <span class="result-brand">{{ product.tenThuongHieu }}</span>
                <h5 class="result-name">{{ product.tenSanPham }}</h5>
                <div class="result-price-row">
                  <span class="result-price">{{ formatPrice(getProductPriceInfo(product).currentPrice) }}</span>
                  <span class="result-old-price" v-if="getProductPriceInfo(product).hasDiscount">{{ formatPrice(getProductPriceInfo(product).originalPrice) }}</span>
                </div>
              </div>
              <div class="result-fit-badge">Size {{ fitFinderSize }} có sẵn</div>
            </div>
          </div>
          
          <div class="fit-finder-view-all-row" v-if="fitFinderResults.length > 0">
            <router-link :to="{ path: '/products', query: { category: fitFinderStyle || undefined } }" class="btn-fit-view-all">
              Xem tất cả sản phẩm cùng phong cách →
            </router-link>
          </div>
        </div>
      </div>
    </section>

       <!-- Circular Sports Navigation Bar -->
    <section class="sports-quick-nav-section" v-if="dynamicCategories.length > 0">
      <h3 class="quick-nav-title text-center">🎯 CHỌN MÔN THỂ THAO CỦA BẠN</h3>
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
      <div class="flash-sale-banner">
        <div class="sale-info-box">
          <div class="sale-badge">⚡ CHƯƠNG TRÌNH KHUYẾN MÃI ĐANG DIỄN RA</div>
          <h2 class="sale-title">{{ activePromotion.tenChienDich }}</h2>
          <p class="sale-desc">Giảm trực tiếp <span class="highlight-discount">{{ activePromotion.giaTriGiam }}%</span> cho tất cả sản phẩm nằm trong danh mục ưu đãi chào hè. Nhanh tay lên!</p>
          
          <!-- Countdown Timer -->
          <div class="countdown-timer">
            <div class="timer-box">
              <span class="timer-val">{{ countdown.days }}</span>
              <span class="timer-label">Ngày</span>
            </div>
            <div class="timer-colon">:</div>
            <div class="timer-box">
              <span class="timer-val">{{ countdown.hours }}</span>
              <span class="timer-label">Giờ</span>
            </div>
            <div class="timer-colon">:</div>
            <div class="timer-box">
              <span class="timer-val">{{ countdown.minutes }}</span>
              <span class="timer-label">Phút</span>
            </div>
            <div class="timer-colon">:</div>
            <div class="timer-box">
              <span class="timer-val">{{ countdown.seconds }}</span>
              <span class="timer-label">Giây</span>
            </div>
          </div>
        </div>

        <div class="sale-progress-box">
          <div class="progress-info-text">
            <span>Tiến độ đợt giảm giá</span>
            <strong>Thời gian có hạn</strong>
          </div>
          <div class="progress-bar-bg">
            <div class="progress-bar-fill" :style="{ width: promotionProgress + '%' }"></div>
          </div>
          <p class="progress-note">Đợt khuyến mãi đang diễn ra và kết thúc vào {{ formatDateTime(activePromotion.ngayKetThuc) }}</p>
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
        <span class="warranty-icon">🔄</span>
        <div class="warranty-info">
          <span class="warranty-title">30 Ngày Đổi Trả</span>
          <span class="warranty-subtitle">Đổi hàng miễn phí, linh hoạt tại quầy hoặc online.</span>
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
          <button @click="triggerSuggestion('Đổi trả')">🔄 Đổi trả hàng</button>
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

// Fit Finder State
const fitFinderSize = ref(40);
const fitFinderStyle = ref('');
const fitFinderLoading = ref(false);
const fitFinderSearched = ref(false);
const fitFinderResults = ref([]);

function runFitFinder() {
  fitFinderLoading.value = true;
  fitFinderSearched.value = true;
  fitFinderResults.value = [];
  
  setTimeout(() => {
    const sizeNum = Number(fitFinderSize.value);
    const styleVal = fitFinderStyle.value;
    
    fitFinderResults.value = allProducts.value.filter(p => {
      // Category match
      if (styleVal && Number(p.danhMucId) !== Number(styleVal) && Number(p.categoryId) !== Number(styleVal)) {
        return false;
      }
      // Size match: checks if product has a variant with that size and has stock
      if (p.bienTheList && p.bienTheList.length > 0) {
        return p.bienTheList.some(v => Number(v.giaTriKichCo) === sizeNum && v.soLuongTon > 0);
      }
      return false;
    }).slice(0, 3); // Return top 3 matched shoes
    
    fitFinderLoading.value = false;
  }, 1200);
}

const showToast = ref(false);
const toastMessage = ref('');

// Slider Banner State
const activeSlideIndex = ref(0);
let sliderInterval = null;

const heroSlides = [
  {
    bgImage: 'https://images.unsplash.com/photo-1556906781-9a412961c28c?w=1400&q=80',
    overlayGradient: 'linear-gradient(135deg, rgba(0,23,53,0.92) 0%, rgba(0,45,98,0.85) 50%, rgba(0,45,98,0.6) 100%)',
    link: '/products?promotionId=1'
  },
  {
    bgImage: 'https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?w=1400&q=80',
    overlayGradient: 'linear-gradient(135deg, rgba(180,20,20,0.88) 0%, rgba(220,38,38,0.75) 40%, rgba(0,0,0,0.3) 100%)',
    link: '/products?promotionId=2'
  },
  {
    bgImage: 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=1400&q=80',
    overlayGradient: 'linear-gradient(135deg, rgba(255,255,255,0.92) 0%, rgba(224,242,254,0.85) 50%, rgba(186,230,253,0.6) 100%)',
    link: '/products?promotionId=3'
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
    text: 'Xin chào! Mình là trợ lý ảo **GOFIT Assistant** 🤖. Rất vui được hỗ trợ bạn.\nBạn muốn tìm kiếm thông tin về thương hiệu giày nào hôm nay? (Nike, Adidas, Biti\'s...) hoặc hỏi về chính sách đổi trả nhé!',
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
  return allProducts.value.filter(p => p.danhMucId === 1 || p.categoryId === 1 || (p.tenDanhMuc && p.tenDanhMuc.includes('Chạy'))).slice(0, 5);
});

const trailProducts = computed(() => {
  return allProducts.value.filter(p => p.danhMucId === 5 || p.categoryId === 5 || (p.tenDanhMuc && p.tenDanhMuc.includes('Trail'))).slice(0, 5);
});

const trainingProducts = computed(() => {
  return allProducts.value.filter(p => p.danhMucId === 6 || p.categoryId === 6 || (p.tenDanhMuc && p.tenDanhMuc.includes('Tập'))).slice(0, 5);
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
        { id: 4, tenDanhMuc: 'Giày Lười' }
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
  if (n.includes('lười')) return '👞';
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
  if (n.includes('lười')) return 'Da thật cao cấp, thiết kế tháo xỏ nhanh tiện dụng, thanh lịch.';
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

  if (q.includes('đổi') || q.includes('trả') || q.includes('hoàn tiền')) {
    return '🛡️ **Chính sách đổi trả của GOFIT**:\n\n- Hỗ trợ đổi trả miễn phí trong vòng **30 ngày** kể từ khi nhận hàng.\n- Giày phải còn nguyên tem mác, hộp và chưa qua sử dụng.\n- Bạn có thể thực hiện đổi trả trực tiếp tại quầy POS hoặc gửi bưu điện.\n- Liên hệ hotline hoặc nhân viên tại quầy để được hoàn tiền nhanh nhất!';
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

  return 'Cảm ơn câu hỏi của bạn. Mình là GOFIT AI Assistant 🤖. Bạn có thể hỏi mình những câu như:\n\n- *"Tìm giày Nike"* hay *"Giày Adidas"*\n- *"Giày chạy bộ nào bán chạy?"*\n- *"Chính sách đổi trả ra sao?"*\n- *"Có sản phẩm nào đang giảm giá không?"*';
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
   HERO SLIDER — Premium GOFIT-Inspired
   ═══════════════════════════════════════════════════ */
.hero-slider-wrapper {
  position: relative;
  width: 100%;
  height: 420px;
  border-radius: 16px;
  margin-bottom: 1.5rem;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
}
.hero-slide {
  position: absolute;
  inset: 0;
  opacity: 0;
  visibility: hidden;
  transition: opacity 0.6s ease, visibility 0.6s ease;
  z-index: 1;
}
.hero-slide.active { opacity: 1; visibility: visible; z-index: 2; }

.slide-bg-layer {
  position: absolute; inset: 0;
  background-size: cover; background-position: center;
  z-index: 0;
}
.hero-slide.active .slide-bg-layer { animation: slowZoom 12s ease forwards; }
@keyframes slowZoom { 0%{transform:scale(1)} 100%{transform:scale(1.08)} }
.slide-overlay { position: absolute; inset: 0; z-index: 1; }
.slide-inner {
  position: relative; z-index: 2;
  display: flex; align-items: center; height: 100%;
  padding: 2rem 3rem; gap: 2rem;
}

/* ─── SLIDE 0: SIÊU DEAL ─── */
.slide-deal { justify-content: space-between; }
.deal-left { flex: 1; display: flex; flex-direction: column; gap: 0.65rem; }
.deal-right { flex: 0 0 220px; display: flex; align-items: center; justify-content: center; }
.deal-product-img {
  width: 200px; height: 200px; object-fit: contain;
  filter: drop-shadow(0 12px 24px rgba(0,0,0,0.35));
  animation: floatProd 3s ease-in-out infinite alternate;
}
@keyframes floatProd { 0%{transform:translateY(0) rotate(-5deg)} 100%{transform:translateY(-10px) rotate(-2deg)} }
.deal-header-row { display: flex; align-items: flex-end; gap: 1rem; }
.deal-hero-title {
  font-size: 2rem; font-weight: 950; color: #fff;
  line-height: 1.05; margin: 0; text-shadow: 0 2px 8px rgba(0,0,0,0.3);
}
.deal-highlight { color: #ffea00; }
.deal-date-pill {
  display: inline-flex; align-items: center; gap: 0.35rem;
  background: #ffea00; color: #0f1e36;
  font-size: 0.82rem; font-weight: 800;
  padding: 0.3rem 0.85rem; border-radius: 99px;
  box-shadow: 0 2px 8px rgba(255,234,0,0.3); white-space: nowrap;
}
.deal-date-icon { font-size: 0.9rem; }
.deal-coupons-row { display: grid; grid-template-columns: repeat(4,1fr); gap: 0.6rem; }
.deal-coupon {
  background: rgba(255,255,255,0.1); backdrop-filter: blur(8px);
  border: 1px solid rgba(255,255,255,0.18); border-radius: 10px;
  padding: 0.55rem 0.4rem; display: flex; flex-direction: column;
  align-items: center; gap: 0.2rem;
  transition: transform 0.25s, background 0.25s, box-shadow 0.25s; cursor: default;
}
.deal-coupon:hover { transform: translateY(-3px); background: rgba(255,255,255,0.18); box-shadow: 0 6px 16px rgba(0,0,0,0.15); }
.coupon-percent { font-size: 1rem; font-weight: 700; color: #ffea00; }
.coupon-percent strong { font-size: 1.3rem; font-weight: 950; }
.coupon-mid { font-size: 0.62rem; color: rgba(255,255,255,0.75); text-align: center; line-height: 1.3; }
.coupon-code-tag {
  display: inline-block; font-size: 0.62rem; color: #fff;
  background: rgba(0,0,0,0.4); padding: 2px 7px; border-radius: 4px;
  border: 1px dashed rgba(255,255,255,0.25); letter-spacing: 0.5px;
}
.coupon-code-tag strong { color: #ffea00; }
.deal-football-strip {
  display: flex; align-items: center; gap: 0.65rem;
  background: rgba(0,130,195,0.25); backdrop-filter: blur(6px);
  border: 1px dashed rgba(255,255,255,0.35); border-radius: 8px;
  padding: 0.45rem 0.85rem;
}
.football-emoji { font-size: 1.15rem; }
.football-text { flex: 1; font-size: 0.72rem; color: rgba(255,255,255,0.85); line-height: 1.35; }
.football-text strong { color: #fff; }
.football-code-pill {
  font-size: 0.72rem; color: #ffea00; background: rgba(0,0,0,0.4);
  padding: 3px 8px; border-radius: 4px; white-space: nowrap;
}
.deal-bottom-row { display: flex; align-items: center; gap: 1rem; margin-top: 0.25rem; }
.deal-fine-print { font-size: 0.68rem; color: rgba(255,255,255,0.5); }

/* ─── SLIDE 1: SIÊU SALE HÈ ─── */
.slide-sale { justify-content: space-between; }
.sale-left { flex: 1; display: flex; flex-direction: column; gap: 0.5rem; }
.sale-right { flex: 0 0 280px; display: flex; align-items: center; justify-content: center; }
.sale-tag-row { display: flex; gap: 0.5rem; align-items: center; }
.sale-event-tag {
  background: rgba(255,255,255,0.2); backdrop-filter: blur(6px);
  color: #fff; font-size: 0.72rem; font-weight: 800;
  padding: 0.25rem 0.65rem; border-radius: 99px; letter-spacing: 0.5px;
}
.sale-timer-tag {
  background: rgba(0,0,0,0.35); color: #ffea00;
  font-size: 0.68rem; font-weight: 700;
  padding: 0.25rem 0.65rem; border-radius: 99px;
  animation: pulse 2s ease-in-out infinite;
}
@keyframes pulse { 0%,100%{opacity:1} 50%{opacity:0.65} }
.sale-hero-title {
  font-size: 3.5rem; font-weight: 950; color: #fff;
  line-height: 0.95; margin: 0;
  text-shadow: 0 4px 16px rgba(0,0,0,0.3); text-transform: uppercase;
}
.sale-discount-row { display: flex; align-items: baseline; gap: 0.5rem; }
.sale-discount-text { font-size: 1.1rem; font-weight: 700; color: rgba(255,255,255,0.85); }
.sale-discount-number {
  font-size: 4.5rem; font-weight: 950; color: #ffea00; line-height: 1;
  text-shadow: 0 4px 12px rgba(255,234,0,0.3);
}
.sale-pct { font-size: 2.5rem; vertical-align: super; }
.sale-desc { font-size: 0.78rem; color: rgba(255,255,255,0.75); line-height: 1.5; max-width: 420px; margin: 0; }
.sale-features-row { display: flex; gap: 0.5rem; }
.sale-feature-chip {
  display: flex; align-items: center; gap: 0.3rem;
  background: rgba(255,255,255,0.12); backdrop-filter: blur(4px);
  border: 1px solid rgba(255,255,255,0.15); border-radius: 99px;
  padding: 0.2rem 0.6rem; font-size: 0.68rem; font-weight: 600; color: #fff;
}
.sf-icon { font-size: 0.75rem; }
.sale-product-showcase { position: relative; }
.sale-main-product {
  width: 260px; height: 260px; object-fit: contain;
  filter: drop-shadow(0 16px 32px rgba(0,0,0,0.3));
  animation: floatProd 3.5s ease-in-out infinite alternate;
}
.sale-badge-float {
  position: absolute; top: 8px; right: 8px;
  background: #ffea00; color: #b91c1c;
  font-size: 1.25rem; font-weight: 950;
  width: 56px; height: 56px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
  animation: bounceIn 0.6s ease-out;
}
@keyframes bounceIn { 0%{transform:scale(0)} 60%{transform:scale(1.15)} 100%{transform:scale(1)} }

/* ─── SLIDE 2: GOFIT SUMMER ─── */
.slide-summer { justify-content: space-between; }
.summer-left { flex: 1; display: flex; flex-direction: column; gap: 0.75rem; }
.summer-right { flex: 0 0 340px; display: flex; gap: 0.65rem; align-items: flex-end; height: 100%; padding-bottom: 0.5rem; }
.summer-label-tag {
  display: inline-block; background: rgba(0,130,195,0.15);
  color: #0082c3; font-size: 0.72rem; font-weight: 800;
  padding: 0.25rem 0.65rem; border-radius: 4px;
  letter-spacing: 1.5px; text-transform: uppercase;
}
.summer-hero-title { font-size: 2.4rem; font-weight: 950; color: #0f1e36; line-height: 1.05; margin: 0; }
.summer-brand { color: #0082c3; }
.summer-promo-pill {
  display: inline-flex; align-items: center; gap: 0.4rem;
  background: linear-gradient(135deg, #ff7a00, #ff9a40);
  color: #fff; font-size: 0.82rem; font-weight: 700;
  padding: 0.35rem 0.85rem; border-radius: 6px;
  box-shadow: 0 3px 10px rgba(255,122,0,0.25);
}
.summer-25 { font-size: 1.35rem; font-weight: 950; }
.summer-card {
  background: #fff; border-radius: 12px; border: 1px solid #e2e8f0;
  width: 105px; padding: 0.4rem; display: flex; flex-direction: column;
  align-items: center; position: relative;
  box-shadow: 0 4px 12px rgba(0,0,0,0.06);
  transition: transform 0.3s, box-shadow 0.3s;
  cursor: pointer;
}
.summer-card:nth-child(2) { transform: translateY(-12px); box-shadow: 0 8px 20px rgba(0,130,195,0.15); border-color: #0082c3; }
.summer-card:nth-child(2):hover { transform: translateY(-16px); box-shadow: 0 12px 25px rgba(0,130,195,0.25); border-color: #0082c3; }
.summer-card:hover { transform: translateY(-8px); box-shadow: 0 8px 20px rgba(0,0,0,0.1); border-color: #0082c3; }
.summer-card-badge {
  position: absolute; top: -8px; left: 50%; transform: translateX(-50%);
  background: #ef4444; color: #fff; font-size: 0.55rem; font-weight: 800;
  padding: 2px 8px; border-radius: 99px; white-space: nowrap; letter-spacing: 0.5px;
}
.summer-card:nth-child(2) .summer-card-badge { background: #0082c3; }
.summer-card-img { width: 72px; height: 72px; object-fit: contain; margin: 0.3rem 0; }
.summer-card-info { display: flex; flex-direction: column; align-items: center; gap: 1px; }
.summer-card-name { font-size: 0.62rem; color: #64748b; font-weight: 700; text-align: center; }
.summer-card-old { font-size: 0.58rem; color: #94a3b8; text-decoration: line-through; }
.summer-card-price { font-size: 0.85rem; color: #0082c3; font-weight: 900; }
.summer-card-price sup { font-size: 0.55rem; vertical-align: super; }

/* ─── HERO BUTTONS ─── */
.btn-hero-action {
  display: inline-flex; align-items: center; gap: 0.45rem;
  font-size: 0.88rem; font-weight: 800; padding: 0.7rem 1.65rem;
  border-radius: 6px; border: none; cursor: pointer;
  transition: all 0.25s ease; text-transform: uppercase; letter-spacing: 0.5px;
}
.btn-deal { background: #fff; color: #0f1e36; box-shadow: 0 4px 12px rgba(0,0,0,0.2); }
.btn-deal:hover { background: #ffea00; box-shadow: 0 6px 18px rgba(255,234,0,0.35); transform: translateY(-2px); }
.btn-sale { background: #fff; color: #dc2626; box-shadow: 0 4px 12px rgba(0,0,0,0.2); border-radius: 99px; }
.btn-sale:hover { background: #0f1e36; color: #fff; box-shadow: 0 6px 18px rgba(0,0,0,0.3); transform: translateY(-2px); }
.btn-summer { background: #0082c3; color: #fff; box-shadow: 0 4px 12px rgba(0,130,195,0.3); }
.btn-summer:hover { background: #006199; box-shadow: 0 6px 18px rgba(0,130,195,0.4); transform: translateY(-2px); }

/* ─── SLIDER NAV ─── */
.slider-arrow {
  position: absolute; top: 50%; transform: translateY(-50%);
  background: rgba(255,255,255,0.15); backdrop-filter: blur(8px);
  color: #fff; border: 1px solid rgba(255,255,255,0.2);
  font-size: 1.5rem; width: 40px; height: 40px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer; z-index: 10; transition: all 0.25s ease;
}
.slider-arrow:hover { background: rgba(255,255,255,0.3); transform: translateY(-50%) scale(1.1); }
.slider-arrow.prev { left: 12px; }
.slider-arrow.next { right: 12px; }
.slider-dots {
  position: absolute; bottom: 16px; left: 50%; transform: translateX(-50%);
  display: flex; gap: 8px; z-index: 10;
}
.slider-dot {
  width: 28px; height: 4px; border-radius: 99px;
  background: rgba(255,255,255,0.35); cursor: pointer; transition: all 0.3s ease;
}
.slider-dot.active { background: #fff; width: 40px; box-shadow: 0 0 6px rgba(255,255,255,0.5); }

/* Flash Sale / Promotions Section */
.flash-sale-section {
  margin-bottom: 2rem;
}

.flash-sale-banner {
  background: linear-gradient(135deg, #fef2f2 0%, #ffe4e6 100%);
  border: 1px solid #fecdd3;
  border-radius: var(--border-radius-lg);
  padding: 2rem 2.5rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 3rem;
  box-shadow: 0 10px 15px -3px rgba(225, 29, 72, 0.05);
}

.sale-info-box {
  flex: 1.2;
}

.sale-badge {
  background-color: #ef4444;
  color: #ffffff;
  font-size: 0.7rem;
  font-weight: 800;
  padding: 0.25rem 0.65rem;
  border-radius: 3px;
  display: inline-block;
  margin-bottom: 0.85rem;
  letter-spacing: 0.5px;
}

.sale-title {
  font-size: 1.6rem;
  font-weight: 900;
  color: #9f1239;
  margin-bottom: 0.5rem;
}

.sale-desc {
  font-size: 0.92rem;
  color: #4c0519;
  margin-bottom: 1.25rem;
}

.highlight-discount {
  color: #ef4444;
  font-weight: 900;
  font-size: 1.1rem;
}

/* Countdown Timer */
.countdown-timer {
  display: flex;
  align-items: center;
  gap: 8px;
}

.timer-box {
  background-color: #ffffff;
  border: 1px solid #fda4af;
  border-radius: 6px;
  width: 60px;
  height: 60px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 6px -1px rgba(225, 29, 72, 0.05);
}

.timer-val {
  font-size: 1.4rem;
  font-weight: 850;
  color: #e11d48;
  line-height: 1.1;
}

.timer-label {
  font-size: 0.65rem;
  color: #9f1239;
  font-weight: 700;
  text-transform: uppercase;
}

.timer-colon {
  font-size: 1.8rem;
  font-weight: 900;
  color: #f43f5e;
  line-height: 1;
}

/* Progress bar inside sale */
.sale-progress-box {
  flex: 0.8;
  background-color: #ffffff;
  border: 1px solid #fecdd3;
  border-radius: var(--border-radius-md);
  padding: 1.25rem 1.5rem;
  display: flex;
  flex-direction: column;
}

.progress-info-text {
  display: flex;
  justify-content: space-between;
  font-size: 0.8rem;
  color: #9f1239;
  font-weight: 750;
  margin-bottom: 0.5rem;
}

.progress-bar-bg {
  background-color: #f1f5f9;
  height: 8px;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 0.75rem;
}

.progress-bar-fill {
  background-color: #ef4444;
  height: 100%;
  border-radius: 4px;
  transition: width 1s ease-in-out;
}

.progress-note {
  font-size: 0.72rem;
  color: #64748b;
  line-height: 1.35;
}

/* Service Warranties */
.brand-warranties-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.5rem;
  margin-bottom: 2.25rem;
}

.warranty-card {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-sm);
  display: flex;
  align-items: center;
  gap: 1.25rem;
  padding: 1.5rem;
  box-shadow: var(--glass-shadow);
  transition: transform 0.2s ease, border-color 0.2s ease;
}

.warranty-card:hover {
  transform: translateY(-2px);
  border-color: var(--accent-color);
}

.warranty-icon {
  font-size: 2.25rem;
  line-height: 1;
}

.warranty-info {
  display: flex;
  flex-direction: column;
}

.warranty-title {
  font-size: 0.95rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 0.15rem;
}

.warranty-subtitle {
  font-size: 0.78rem;
  color: var(--text-secondary);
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
  padding: 1.5rem 1rem;
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow);
}

.quick-nav-title {
  font-size: 1.15rem;
  font-weight: 900;
  color: #002d62;
  margin-bottom: 1.5rem;
  letter-spacing: 0.5px;
  text-transform: uppercase;
}

.sports-quick-nav-container {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 2rem;
  flex-wrap: wrap;
}

.sport-quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  transition: transform 0.25s ease;
}

.sport-circle-icon {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: #f8fafc;
  border: 2px solid #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05);
  transition: all 0.25s ease;
  margin-bottom: 0.6rem;
}

.emoji-circle {
  font-size: 2.2rem;
  line-height: 1;
}

.sport-circle-label {
  font-size: 0.85rem;
  font-weight: 800;
  color: #334155;
  text-align: center;
  transition: color 0.2s;
}

.sport-quick-item:hover {
  transform: translateY(-4px);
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
  background: linear-gradient(135deg, rgba(15, 23, 42, 0.75) 0%, rgba(0, 45, 98, 0.85) 100%), url('https://images.unsplash.com/photo-1476480862126-209bfaa8edc8?q=80&w=1000&auto=format&fit=crop');
  background-size: cover;
  background-position: center;
  background-blend-mode: overlay;
}

.trail-cover {
  background: linear-gradient(135deg, rgba(2, 44, 34, 0.75) 0%, rgba(6, 78, 59, 0.85) 100%), url('https://images.unsplash.com/photo-1502680390469-be75c86b636f?q=80&w=1000&auto=format&fit=crop');
  background-size: cover;
  background-position: center;
  background-blend-mode: overlay;
}

.training-cover {
  background: linear-gradient(135deg, rgba(46, 16, 101, 0.75) 0%, rgba(59, 7, 100, 0.85) 100%), url('https://images.unsplash.com/photo-1517838277536-f5f99be501cd?q=80&w=1000&auto=format&fit=crop');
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
/* GOFIT Fit Finder Widget Styling */
.fit-finder-section {
  max-width: 1440px;
  width: 100%;
  margin: 3rem auto;
  padding: 0 1.5rem;
}

.fit-finder-glass-card {
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: var(--border-radius-lg);
  padding: 3rem 2.5rem;
  box-shadow: 0 10px 30px rgba(59, 130, 246, 0.05);
  position: relative;
  overflow: hidden;
}

.fit-finder-glass-card::before {
  content: '';
  position: absolute;
  top: -80px;
  right: -80px;
  width: 200px;
  height: 200px;
  background: rgba(0, 198, 255, 0.1);
  filter: blur(50px);
  border-radius: 50%;
  pointer-events: none;
}

.fit-finder-glass-card::after {
  content: '';
  position: absolute;
  bottom: -80px;
  left: -80px;
  width: 200px;
  height: 200px;
  background: rgba(0, 114, 255, 0.08);
  filter: blur(50px);
  border-radius: 50%;
  pointer-events: none;
}

.fit-finder-badge {
  display: inline-block;
  font-size: 0.72rem;
  font-weight: 800;
  color: #0072ff;
  background: rgba(0, 114, 255, 0.08);
  padding: 0.35rem 0.75rem;
  border-radius: 30px;
  letter-spacing: 1.5px;
  text-transform: uppercase;
  margin-bottom: 0.75rem;
}

.fit-finder-title {
  font-size: 2.2rem;
  font-weight: 900;
  letter-spacing: -0.5px;
  background: linear-gradient(135deg, #00c6ff 0%, #0072ff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin-bottom: 0.5rem;
}

.fit-finder-subtitle {
  font-size: 1rem;
  color: #475569;
  max-width: 600px;
  margin: 0 auto 2.5rem;
}

.fit-finder-form-row {
  display: grid;
  grid-template-columns: 2fr 1.5fr 1fr;
  gap: 2rem;
  align-items: flex-end;
  background: rgba(255, 255, 255, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.6);
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.01);
}

.fit-finder-field {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}

.fit-finder-label {
  font-size: 0.75rem;
  font-weight: 800;
  color: #0f172a;
  letter-spacing: 0.5px;
  text-transform: uppercase;
}

.size-selector-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.fit-size-btn {
  width: 38px;
  height: 38px;
  border-radius: 8px;
  background: #ffffff;
  border: 1.5px solid #cbd5e1;
  font-size: 0.88rem;
  font-weight: 700;
  color: #334155;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

.fit-size-btn:hover {
  border-color: #0072ff;
  color: #0072ff;
}

.fit-size-btn.active {
  background: linear-gradient(135deg, #00c6ff 0%, #0072ff 100%);
  border-color: transparent;
  color: #ffffff;
  box-shadow: 0 4px 10px rgba(0, 114, 255, 0.25);
}

.fit-style-select {
  height: 38px;
  background: #ffffff;
  border: 1.5px solid #cbd5e1;
  border-radius: 8px;
  padding: 0 0.75rem;
  font-size: 0.88rem;
  font-weight: 600;
  color: #334155;
  outline: none;
  cursor: pointer;
  transition: all 0.2s;
}

.fit-style-select:focus {
  border-color: #0072ff;
  box-shadow: 0 0 0 2px rgba(0, 114, 255, 0.1);
}

.btn-fit-finder-submit {
  height: 38px;
  background: linear-gradient(135deg, #00c6ff 0%, #0072ff 100%);
  color: #ffffff;
  font-weight: 800;
  font-size: 0.82rem;
  letter-spacing: 0.5px;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  width: 100%;
  box-shadow: 0 4px 15px rgba(0, 114, 255, 0.2);
  transition: all 0.2s;
}

.btn-fit-finder-submit:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 18px rgba(0, 114, 255, 0.35);
  filter: brightness(1.05);
}

.btn-arrow-icon {
  font-size: 0.9rem;
}

/* Loading animation */
.fit-finder-loading-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 3rem 0;
  gap: 1rem;
}

.gradient-spinner {
  width: 45px;
  height: 45px;
  border: 4px solid rgba(0, 114, 255, 0.1);
  border-top-color: #0072ff;
  border-right-color: #00c6ff;
  border-radius: 50%;
  animation: spin 1s infinite linear;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  font-size: 0.9rem;
  font-weight: 600;
  color: #475569;
}

/* Fit Finder results */
.fit-finder-results-box {
  margin-top: 3rem;
  border-top: 1px dashed rgba(226, 232, 240, 0.8);
  padding-top: 2rem;
}

.results-title {
  font-size: 0.95rem;
  font-weight: 800;
  color: #0f172a;
  letter-spacing: 0.5px;
  margin-bottom: 1.5rem;
}

.fit-results-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.5rem;
}

.fit-result-item-card {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 1rem;
  display: flex;
  gap: 1rem;
  align-items: center;
  cursor: pointer;
  position: relative;
  transition: all 0.25s ease;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.02);
}

.fit-result-item-card:hover {
  transform: translateY(-2px);
  border-color: #93c5fd;
  box-shadow: 0 8px 15px rgba(59, 130, 246, 0.08);
}

.result-img-box {
  width: 70px;
  height: 70px;
  border-radius: 8px;
  background: #f8fafc;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border: 1px solid #f1f5f9;
}

.result-img {
  max-width: 90%;
  max-height: 90%;
  object-fit: contain;
}

.result-info-box {
  display: flex;
  flex-direction: column;
  flex-grow: 1;
}

.result-brand {
  font-size: 0.65rem;
  font-weight: 800;
  color: #94a3b8;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.result-name {
  font-size: 0.82rem;
  font-weight: 700;
  color: #1e293b;
  margin: 0.15rem 0 0.35rem;
  line-height: 1.3;
}

.result-price-row {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.result-price {
  font-size: 0.85rem;
  font-weight: 800;
  color: #0072ff;
}

.result-old-price {
  font-size: 0.75rem;
  color: #94a3b8;
  text-decoration: line-through;
}

.result-fit-badge {
  position: absolute;
  top: -8px;
  right: 12px;
  background: linear-gradient(135deg, #00c6ff 0%, #0072ff 100%);
  color: #ffffff;
  font-size: 0.65rem;
  font-weight: 800;
  padding: 0.15rem 0.5rem;
  border-radius: 20px;
  box-shadow: 0 2px 5px rgba(0, 114, 255, 0.2);
}

.fit-finder-view-all-row {
  text-align: center;
  margin-top: 2rem;
}

.btn-fit-view-all {
  display: inline-block;
  font-size: 0.82rem;
  font-weight: 700;
  color: #0072ff;
  transition: all 0.2s;
  text-decoration: none;
}

.btn-fit-view-all:hover {
  color: #00c6ff;
  transform: translateX(3px);
}

@media (max-width: 1024px) {
  .fit-finder-form-row {
    grid-template-columns: 1fr 1fr;
    gap: 1.5rem;
  }
  .fit-finder-action {
    grid-column: span 2;
  }
  .fit-results-grid {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 640px) {
  .fit-finder-glass-card {
    padding: 2rem 1.25rem;
  }
  .fit-finder-form-row {
    grid-template-columns: 1fr;
    gap: 1.25rem;
    padding: 1rem;
  }
  .fit-finder-action {
    grid-column: span 1;
  }
  .fit-results-grid {
    grid-template-columns: 1fr;
  }
}
</style>
