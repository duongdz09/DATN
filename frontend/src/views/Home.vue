<template>
  <div class="home-container">
    <!-- Hero Banner Section -->
    <div class="hero-section">
      <div class="hero-content">
        <span class="hero-badge">RUNNING SNEAKERS 2026</span>
        <h1 class="hero-title">ĐÁNH THỨC SỨC MẠNH BƯỚC CHÂN</h1>
        <p class="hero-subtitle">Bộ sưu tập giày chạy bộ GOFIT thế hệ mới. Đỉnh cao công nghệ đệm khí, nhẹ hơn, êm ái hơn và bền bỉ tối đa cùng phong cách năng động GOFIT.</p>
        
        <!-- Highlight Specs Card matching Detail Page Style -->
        <div class="highlight-specs-panel hero-tech-specs">
          <h4 class="specs-panel-title">⚡ ĐỈNH CAO CÔNG NGHỆ ĐẾN TỪ THƯƠNG HIỆU</h4>
          <ul class="specs-bullets-list">
            <li>Đế phản lực Carbon Foam™ hoàn trả năng lượng 17%</li>
            <li>Upper lưới Jacquard thông thoáng khí 360 độ</li>
            <li>Trọng lượng siêu nhẹ chỉ 235g (size tiêu chuẩn 42)</li>
            <li>Đế cao su Continental™ chống trượt mọi địa hình</li>
          </ul>
        </div>

        <router-link to="/products" class="btn-shop-now">MUA SẮM NGAY →</router-link>
      </div>
      <div class="hero-visual">
        <img src="/running_shoe_hero.png" alt="GOFIT Premium Running Shoe" class="hero-shoe-img" @error="handleImageError" />
      </div>
    </div>

    <!-- Brand Warranties row matching Product Detail styling -->
    <section class="brand-warranties-row home-services">
      <div class="warranty-card">
        <span class="warranty-icon">🚚</span>
        <div class="warranty-info">
          <span class="warranty-title">Giao nhanh 24h</span>
          <span class="warranty-subtitle">Hỗ trợ giao hàng qua GHN, GHTK toàn quốc</span>
        </div>
      </div>
      <div class="warranty-card">
        <span class="warranty-icon">🛡️</span>
        <div class="warranty-info">
          <span class="warranty-title">Bảo hành 2 năm</span>
          <span class="warranty-subtitle">Cam kết 100% chính hãng từ nhà sản xuất</span>
        </div>
      </div>
      <div class="warranty-card">
        <span class="warranty-icon">🔄</span>
        <div class="warranty-info">
          <span class="warranty-title">Đổi trả 30 ngày</span>
          <span class="warranty-subtitle">Đổi trả dễ dàng trực tiếp tại hệ thống POS</span>
        </div>
      </div>
    </section>

    <!-- Discover by Sport Section -->
    <section class="discover-sports-section">
      <h2 class="section-title-gofit text-center">👟 KHÁM PHÁ THEO MÔN THỂ THAO</h2>
      <p class="section-subtitle-gofit text-center">Các dòng sản phẩm giày chuyên nghiệp tối ưu hóa cho từng hoạt động vận động</p>
      
      <div class="sports-grid">
        <div class="sport-card" @click="router.push({ path: '/products', query: { search: 'Chạy Bộ' } })">
          <div class="sport-card-icon">🏃</div>
          <h3 class="sport-card-title">Giày Chạy Bộ</h3>
          <p class="sport-card-desc">Đệm khí êm ái, bám đường trường tốt, lý tưởng cho marathon</p>
          <span class="sport-card-btn">Khám phá →</span>
        </div>
        
        <div class="sport-card" @click="router.push({ path: '/products', query: { search: 'Trail' } })">
          <div class="sport-card-icon">⛰️</div>
          <h3 class="sport-card-title">Giày Trail</h3>
          <p class="sport-card-desc">Đế gai Continental chống trượt, bám chắc trên bùn đất đá</p>
          <span class="sport-card-btn">Khám phá →</span>
        </div>
        
        <div class="sport-card" @click="router.push({ path: '/products', query: { search: 'Tập Luyện' } })">
          <div class="sport-card-icon">🏋️</div>
          <h3 class="sport-card-title">Giày Tập Luyện</h3>
          <p class="sport-card-desc">Gót phẳng ổn định chịu lực tốt, ôm gót tối ưu cho tập Gym/Fitness</p>
          <span class="sport-card-btn">Khám phá →</span>
        </div>
      </div>
    </section>

    <!-- Featured Products / Best Sellers Grid -->
    <section class="featured-products-section">
      <div class="section-header-pos">
        <h2 class="section-title-gofit">🔥 BÁN CHẠY NHẤT</h2>
        <router-link to="/products" class="btn-view-all">Xem tất cả sản phẩm →</router-link>
      </div>

      <div v-if="loading" class="loading-state">
        <div class="spinner-blue"></div>
        <p>Đang tải danh sách sản phẩm...</p>
      </div>

      <div v-else class="grid-products-gofit">
        <div 
          v-for="product in featuredProducts" 
          :key="product.id" 
          class="product-card-gofit"
          @click="viewDetails(product.id)"
        >
          <!-- Product image with status tag -->
          <div class="prod-img-wrapper">
            <span class="prod-tag-sale">-17%</span>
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
            
            <!-- Price with discount display -->
            <div class="price-display-box">
              <span class="price-discounted">{{ formatPrice(product.giaBanMin || 1200000) }}</span>
              <span class="price-original-mini">{{ formatPrice((product.giaBanMin || 1200000) * 1.2) }}</span>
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

            <!-- Price and Add to Cart btn -->
            <div class="prod-footer-row">
              <span class="stock-status-tag-mini">📦 Sẵn hàng</span>
              <button 
                @click.stop="addToCartDirect(product)" 
                class="btn-add-cart-gofit"
                title="Thêm nhanh vào giỏ"
              >
                +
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
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import api from '../utils/api';
import { useCartStore } from '../stores/cart';

const router = useRouter();
const cartStore = useCartStore();

const featuredProducts = ref([]);
const loading = ref(true);

const showToast = ref(false);
const toastMessage = ref('');

onMounted(async () => {
  await fetchFeaturedProducts();
});

async function fetchFeaturedProducts() {
  loading.value = true;
  try {
    const response = await api.get('/admin/products', { params: { page: 0, size: 4, status: 1 } });
    const content = response.value ? response.value.content : (response.data ? response.data.content : []);
    featuredProducts.value = content;
  } catch (error) {
    console.error('Lỗi khi tải sản phẩm nổi bật:', error);
  } finally {
    loading.value = false;
  }
}

function formatPrice(value) {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
}

function getProductImage(product) {
  if (product && product.hinhAnhList && product.hinhAnhList.length > 0) {
    const main = product.hinhAnhList[0];
    if (main) {
      if (typeof main === 'object') {
        return main.duongDanAnh || main.url || '/gofit_default_shoe.png';
      }
      return main;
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

function getUniqueSizes(product) {
  if (!product.bienTheList) return [39, 40, 41, 42];
  const sizes = new Set();
  product.bienTheList.forEach(v => {
    if (v.giaTriKichCo && v.soLuongTon > 0) sizes.add(v.giaTriKichCo);
  });
  return Array.from(sizes).slice(0, 4).sort((a, b) => a - b);
}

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

async function addToCartDirect(product) {
  let variant = null;
  if (product.bienTheList && product.bienTheList.length > 0) {
    variant = product.bienTheList.find(v => v.soLuongTon > 0) || product.bienTheList[0];
  }

  if (!variant) {
    triggerToast('Sản phẩm hiện đang hết hàng!');
    return;
  }

  cartStore.addToCart({
    id: product.id,
    variantId: variant.id,
    tenSanPham: `${product.tenSanPham} (Size: ${variant.giaTriKichCo} - Màu: ${variant.tenMauSac})`,
    giaBan: variant.giaBan,
    maSku: variant.maSku,
    anhChinh: getProductImage(product)
  }, 1);

  triggerToast(`🛒 Đã thêm sản phẩm vào giỏ hàng thành công!`);
}
</script>

<style scoped>
.home-container {
  display: flex;
  flex-direction: column;
  background-color: transparent;
  color: var(--text-primary);
}

/* Hero Section */
.hero-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, #001735 0%, #002d62 100%);
  border-radius: var(--border-radius-lg);
  padding: 2.5rem 3rem;
  margin-bottom: 2rem;
  border: 1px solid rgba(255, 255, 255, 0.08);
  gap: 3.5rem;
  position: relative;
  overflow: hidden;
}

.hero-content {
  flex: 1.1;
  text-align: left;
  z-index: 2;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.hero-badge {
  background-color: var(--accent-color);
  color: #ffffff;
  font-size: 0.75rem;
  font-weight: 700;
  padding: 0.35rem 0.85rem;
  border-radius: 4px;
  display: inline-block;
  margin-bottom: 1.25rem;
  letter-spacing: 1.5px;
  text-transform: uppercase;
}

.hero-title {
  font-size: 3rem;
  font-weight: 900;
  color: #ffffff;
  line-height: 1.15;
  margin-bottom: 1rem;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.hero-subtitle {
  color: #cbd5e1;
  font-size: 1.05rem;
  line-height: 1.6;
  margin-bottom: 1.5rem;
  max-width: 620px;
}

/* Specs list in Hero matching detail page specs panel */
.hero-tech-specs {
  background-color: rgba(0, 130, 195, 0.12);
  border: 1px solid rgba(0, 130, 195, 0.3);
  border-radius: var(--border-radius-sm);
  padding: 1rem 1.25rem;
  width: 100%;
  margin-bottom: 2rem;
}

.specs-panel-title {
  color: #38bdf8;
  font-weight: 800;
  font-size: 0.82rem;
  margin-bottom: 0.5rem;
  letter-spacing: 0.5px;
}

.specs-bullets-list {
  list-style-type: none;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.5rem 1rem;
  padding: 0;
  margin: 0;
}

.specs-bullets-list li {
  font-size: 0.8rem;
  color: #e2e8f0;
  line-height: 1.4;
  position: relative;
  padding-left: 0.85rem;
}

.specs-bullets-list li::before {
  content: "•";
  color: var(--accent-color);
  position: absolute;
  left: 0;
  font-weight: bold;
}

.btn-shop-now {
  background-color: var(--accent-color);
  color: #ffffff;
  font-weight: 800;
  font-size: 0.95rem;
  padding: 1rem 2.5rem;
  border-radius: var(--border-radius-sm);
  display: inline-block;
  box-shadow: 0 4px 12px rgba(0, 130, 195, 0.3);
  transition: all 0.2s ease;
}

.btn-shop-now:hover {
  background-color: var(--accent-hover);
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(0, 130, 195, 0.45);
}

.hero-visual {
  flex: 0.9;
  display: flex;
  justify-content: center;
  align-items: center;
}

.hero-shoe-img {
  max-width: 100%;
  max-height: 380px;
  filter: drop-shadow(0 25px 35px rgba(0, 45, 98, 0.3));
  transform: rotate(-10deg);
  transition: transform 0.4s ease;
}

.hero-visual:hover .hero-shoe-img {
  transform: rotate(-5deg) scale(1.05);
}

/* Service Warranties */
.brand-warranties-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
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
  grid-template-columns: repeat(3, 1fr);
  gap: 1.5rem;
}

.sport-card {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-md);
  padding: 2.25rem 2rem;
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
  box-shadow: 0 12px 24px rgba(0, 130, 195, 0.1);
}

.sport-card-icon {
  font-size: 3rem;
  margin-bottom: 1.25rem;
  line-height: 1;
}

.sport-card-title {
  font-size: 1.15rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 0.5rem;
}

.sport-card-desc {
  font-size: 0.82rem;
  color: var(--text-secondary);
  line-height: 1.5;
  margin-bottom: 1.5rem;
  flex-grow: 1;
}

.sport-card-btn {
  font-size: 0.88rem;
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
  align-items: center;
  margin-bottom: 2rem;
}

.btn-view-all {
  color: var(--accent-color);
  font-weight: 800;
  font-size: 0.9rem;
  transition: color 0.15s ease;
}

.btn-view-all:hover {
  color: var(--accent-hover);
  text-decoration: underline;
}

/* Grid Products */
.grid-products-gofit {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.5rem;
}

.product-card-gofit {
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  border-radius: var(--border-radius-md);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: var(--glass-shadow);
}

.product-card-gofit:hover {
  transform: translateY(-5px);
  border-color: var(--accent-color);
  box-shadow: 0 10px 20px rgba(0, 45, 98, 0.08);
}

.prod-img-wrapper {
  background-color: #ffffff;
  height: 220px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  border-bottom: 1px solid var(--glass-border);
}

.prod-image-main {
  max-width: 80%;
  max-height: 80%;
  object-fit: contain;
  transition: transform 0.3s ease;
  filter: drop-shadow(0 8px 12px rgba(0, 45, 98, 0.06));
}

.product-card-gofit:hover .prod-image-main {
  transform: scale(1.08) rotate(-2deg);
}

.prod-tag-sale {
  position: absolute;
  top: 12px;
  left: 12px;
  background-color: #ef4444;
  color: #ffffff;
  font-size: 0.7rem;
  font-weight: 800;
  padding: 0.25rem 0.55rem;
  border-radius: 3px;
  z-index: 10;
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
  margin-bottom: 0.6rem;
  line-height: 1.35;
  height: 2.5rem;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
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
  gap: 0.3;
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
  color: var(--color-success);
  font-weight: 700;
  display: flex;
  align-items: center;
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
  margin-top: 2.5rem;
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
  animation: spin 0.8s linear infinite;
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
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .hero-section {
    flex-direction: column;
    padding: 2.5rem 2rem;
    gap: 2rem;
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
}
</style>
