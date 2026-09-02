<template>
  <div class="cart-page-container">
    <h1 class="page-title">Giỏ Hàng Của Bạn</h1>
    
    <div v-if="cartStore.items.length === 0" class="empty-cart-state">
      <span class="empty-cart-icon">🛒</span>
      <h3>Giỏ hàng của bạn đang trống!</h3>
      <p class="empty-text">Hãy khám phá bộ sưu tập giày thể thao chuyên nghiệp và tìm cho mình đôi giày ưng ý nhất.</p>
      <router-link to="/products" class="btn-shop-gofit">QUAY LẠI MUA SẮM</router-link>
    </div>

    <div v-else class="cart-grid">
      <!-- Items Column -->
      <div class="cart-items-list">
        <div v-for="item in cartStore.items" :key="item.variantId || item.id" class="cart-item-card">
          <!-- Item image preview -->
          <div class="item-visual">
            <img 
              :src="getItemImage(item)" 
              alt="Giày" 
              class="cart-item-img" 
              @error="handleImageError"
            />
          </div>
          
          <!-- Item info details -->
          <div class="item-details">
            <h3 class="item-name">{{ item.tenSanPham }}</h3>
            <div class="item-metadata-row">
              <span class="item-sku">SKU: {{ item.maSku }}</span>
              <span v-if="stockMap[item.variantId] !== undefined" class="item-stock-label" :class="{ 'out-of-stock': stockMap[item.variantId] <= 0 }">
                Tồn kho: {{ stockMap[item.variantId] }}
              </span>
            </div>
            <p v-if="stockErrors[item.variantId]" class="stock-error-msg">
              ⚠️ {{ stockErrors[item.variantId] }}
            </p>
          </div>

          <!-- Price -->
          <div class="item-price-col">
            <span class="price-label-xs">Đơn giá:</span>
            <span class="price-val">{{ formatPrice(item.giaBan) }}</span>
          </div>

          <!-- Quantity -->
          <div class="item-qty-col">
            <span class="price-label-xs">Số lượng:</span>
            <div class="item-quantity-control">
              <button 
                @click="handleQtyChange(item, item.quantity - 1)" 
                class="q-btn"
                :disabled="item.quantity <= 1"
              >-</button>
              <input 
                type="number" 
                :value="item.quantity" 
                @input="(e) => handleQtyInput(item, e.target.value)"
                @blur="(e) => handleQtyBlur(item, e.target.value)"
                class="q-input" 
                min="1" 
                :max="stockMap[item.variantId] !== undefined ? stockMap[item.variantId] : 9999" 
              />
              <button 
                @click="handleQtyChange(item, item.quantity + 1)" 
                class="q-btn"
                :disabled="stockMap[item.variantId] !== undefined && item.quantity >= stockMap[item.variantId]"
              >+</button>
            </div>
          </div>

          <!-- Total price -->
          <div class="item-total-col">
            <span class="price-label-xs">Thành tiền:</span>
            <span class="total-val-item">{{ formatPrice(item.giaBan * item.quantity) }}</span>
          </div>

          <!-- Remove btn -->
          <button @click="cartStore.removeFromCart(item.variantId || item.id)" class="btn-remove-item" title="Xóa khỏi giỏ">
            ✕
          </button>
        </div>
      </div>

      <!-- Summary Panel -->
      <div class="cart-summary-panel">
        <h3 class="summary-title">Tóm tắt đơn hàng</h3>
        
        <div class="summary-details">
          <div class="summary-row">
            <span>Tổng số lượng:</span>
            <strong>{{ cartStore.totalItemsCount }} sản phẩm</strong>
          </div>
          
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
            <span>Phí vận chuyển:</span>
            <span class="shipping-free" v-if="shippingFee === 0">Miễn phí</span>
            <span v-else>{{ formatPrice(shippingFee) }}</span>
          </div>

          <!-- Free Shipping progress bar / warning alert -->
          <div class="free-shipping-indicator" v-if="amountNeededForFreeShipping > 0">
            <p class="free-shipping-tip">
              💡 Mua thêm <strong>{{ formatPrice(amountNeededForFreeShipping) }}</strong> để được <strong>MIỄN PHÍ VẬN CHUYỂN</strong>!
            </p>
            <div class="progress-bar-bg">
              <div class="progress-bar-fill" :style="{ width: `${(cartStore.totalPrice / 500000) * 100}%` }"></div>
            </div>
          </div>
          <div class="free-shipping-indicator success" v-else>
            <p class="free-shipping-tip">🎉 Đơn hàng của bạn đủ điều kiện được <strong>MIỄN PHÍ VẬN CHUYỂN</strong>!</p>
          </div>

          <div class="summary-row note-gofit">
            <p>🚚 Hỗ trợ giao hàng nhanh tiêu chuẩn toàn quốc thông qua đối tác GHTK, GHN.</p>
          </div>
        </div>

        <div class="summary-total-row">
          <span>Tổng thanh toán:</span>
          <span class="total-val">{{ formatPrice(totalPayment) }}</span>
        </div>
        
        <button 
          @click="proceedToCheckout" 
          class="btn-checkout-action-gofit"
          :disabled="isCheckoutDisabled"
        >
          TIẾN HÀNH THANH TOÁN
        </button>
        
        <router-link to="/products" class="btn-back-shopping-link">
          ← Tiếp tục mua sắm
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { useCartStore } from '../stores/cart';
import { useAuthStore } from '../stores/auth';
import * as productService from '../services/productService';
import * as customerService from '../services/customerService';

const router = useRouter();
const cartStore = useCartStore();
const authStore = useAuthStore();

const stockMap = ref({});
const stockErrors = ref({});
const isLoadingStock = ref(false);

const shippingFee = computed(() => {
  return cartStore.totalPrice >= 500000 ? 0 : 30000;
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

const totalPayment = computed(() => {
  return cartStore.totalPrice + shippingFee.value;
});

const amountNeededForFreeShipping = computed(() => {
  return Math.max(0, 500000 - cartStore.totalPrice);
});

const isCheckoutDisabled = computed(() => {
  if (!cartStore.items || cartStore.items.length === 0) return true;
  if (cartStore.totalItemsCount <= 0) return true;
  
  // Vô hiệu hóa nút thanh toán nếu có sản phẩm hết hàng hoặc số lượng không hợp lệ
  return cartStore.items.some(item => {
    const stock = item.soLuongTon !== undefined ? item.soLuongTon : 0;
    return stock <= 0 || item.quantity > stock || item.quantity <= 0;
  });
});

async function validateStock() {
  if (cartStore.items.length === 0) return;
  isLoadingStock.value = true;
  try {
    const uniqueProductIds = [...new Set(cartStore.items.map(item => item.id))];
    const tempStocks = {};
    const tempPrices = {};
    const tempOriginalPrices = {};
    const tempErrors = {};
    
    await Promise.all(uniqueProductIds.map(async (productId) => {
      try {
        const response = await productService.getProduct(productId);
        const productData = response.value ? response.value : (response.data ? response.data : null);
        if (productData && productData.bienTheList) {
          productData.bienTheList.forEach(variant => {
            tempStocks[variant.id] = variant.soLuongTon;
            tempPrices[variant.id] = variant.giaBan;
            tempOriginalPrices[variant.id] = variant.giaNiemYet;
          });
        }
      } catch (err) {
        console.error(`Không thể lấy tồn kho sản phẩm ID ${productId}:`, err);
      }
    }));
    
    stockMap.value = tempStocks;
    
    let adjusted = false;
    let priceChanged = false;
    
    cartStore.items.forEach(item => {
      // Validate Stock
      const stock = tempStocks[item.variantId];
      if (stock !== undefined) {
        cartStore.updateStock(item.variantId, stock);
        if (item.quantity > stock) {
          tempErrors[item.variantId] = `Vượt quá tồn kho khả dụng! Trong kho chỉ còn ${stock} sản phẩm.`;
          adjusted = true;
        }
      }
      
      // Validate Price / Promotion
      const dbPrice = tempPrices[item.variantId];
      if (dbPrice !== undefined && dbPrice !== item.giaBan) {
        const oldPrice = item.giaBan;
        item.giaBan = dbPrice; // Update frontend store in-memory price
        priceChanged = true;
        
        // Notify the user
        alert(`🔔 Thông báo: Giá bán của sản phẩm "${item.tenSanPham}" đã thay đổi từ ${formatPrice(oldPrice)} thành ${formatPrice(dbPrice)} do chương trình khuyến mãi của cửa hàng vừa thay đổi hoặc kết thúc.`);
      }
      
      const dbOriginalPrice = tempOriginalPrices[item.variantId];
      if (dbOriginalPrice !== undefined && dbOriginalPrice !== item.giaNiemYet) {
        item.giaNiemYet = dbOriginalPrice;
        priceChanged = true;
      }
    });
    
    stockErrors.value = tempErrors;
    
    if (priceChanged) {
      // Save updated cart to localStorage
      localStorage.setItem('cart_items', JSON.stringify(cartStore.items));
    }
    
    if (adjusted) {
      alert('Một số sản phẩm trong giỏ hàng đã được tự động điều chỉnh số lượng về giới hạn tồn kho hiện tại.');
    }
  } catch (error) {
    console.error('Lỗi khi kiểm tra tồn kho & giá bán:', error);
  } finally {
    isLoadingStock.value = false;
  }
}

async function handleQtyChange(item, newQty) {
  const stock = stockMap.value[item.variantId];
  if (stock !== undefined && newQty > stock) {
    alert(`Xin lỗi, sản phẩm này chỉ còn tối đa ${stock} sản phẩm trong kho.`);
    return;
  }
  if (newQty < 1) return;
  cartStore.updateQuantity(item.variantId || item.id, newQty);
  await validateStock();
}

async function handleQtyInput(item, rawVal) {
  let val = parseInt(rawVal, 10);
  if (isNaN(val)) return;
  const stock = stockMap.value[item.variantId];
  if (stock !== undefined && val > stock) {
    val = stock;
    alert(`Xin lỗi, sản phẩm này chỉ còn tối đa ${stock} sản phẩm trong kho.`);
  }
  if (val < 1) val = 1;
  cartStore.updateQuantity(item.variantId || item.id, val);
}

async function handleQtyBlur(item, rawVal) {
  let val = parseInt(rawVal, 10);
  if (isNaN(val) || val < 1) {
    val = 1;
  }
  const stock = stockMap.value[item.variantId];
  if (stock !== undefined && val > stock) {
    val = stock;
  }
  cartStore.updateQuantity(item.variantId || item.id, val);
  await validateStock();
}

let realTimeCheckInterval = null;

onMounted(() => {
  validateStock();
  
  // Setup real-time periodic validation (every 5 seconds)
  realTimeCheckInterval = setInterval(async () => {
    await validateStock();
  }, 5000);
});

onUnmounted(() => {
  if (realTimeCheckInterval) clearInterval(realTimeCheckInterval);
});

import { formatPrice } from '../utils/format';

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

async function proceedToCheckout() {
  if (isCheckoutDisabled.value) {
    alert("Không thể tiến hành thanh toán do giỏ hàng trống hoặc có sản phẩm đã hết hàng / vượt quá giới hạn tồn kho!");
    return;
  }

  // Pre-validate customer status
  if (authStore.user && authStore.user.id) {
    try {
      const res = await customerService.getCustomer(authStore.user.id);
      const data = res.data || res.value || res;
      if (data && (data.trangThaiHoatDong === false || data.trangThaiHoatDong === 0)) {
        authStore.logout();
        alert('⚠️ Thông báo: Tài khoản của bạn hiện đang bị KHÓA hoặc NGỪNG HOẠT ĐỘNG bởi quản trị viên. Bạn không thể thực hiện mua hàng.');
        router.push('/login');
        return;
      }
    } catch (err) {
      console.warn('Lỗi kiểm tra trạng thái tài khoản:', err);
    }
  }

  let hasError = false;
  let firstErrorMessage = '';
  
  cartStore.items.forEach(item => {
    const stock = stockMap.value[item.variantId];
    if (stock !== undefined && item.quantity > stock) {
      hasError = true;
      if (!firstErrorMessage) {
        firstErrorMessage = `Sản phẩm "${item.tenSanPham}" vượt quá tồn kho khả dụng (${stock} sản phẩm).`;
      }
    }
  });
  
  if (hasError) {
    alert(`Không thể thanh toán!\n${firstErrorMessage}\nVui lòng điều chỉnh số lượng hoặc xóa sản phẩm khỏi giỏ hàng.`);
    return;
  }
  
  router.push('/checkout');
}
</script>

<style scoped>
.cart-page-container {
  padding: 1.5rem 0;
}

.page-title {
  font-size: 1.75rem;
  font-weight: 900;
  color: #002d62;
  margin-bottom: 2rem;
  border-left: 4px solid var(--accent-color);
  padding-left: 0.75rem;
}

.empty-cart-state {
  text-align: center;
  padding: 5rem 2rem;
  background-color: var(--bg-secondary);
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--glass-border);
}

.empty-cart-icon {
  font-size: 3.5rem;
  display: block;
  margin-bottom: 1.25rem;
}

.empty-cart-state h3 {
  font-size: 1.35rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 0.5rem;
}

.empty-text {
  color: var(--text-secondary);
  font-size: 0.95rem;
  max-width: 480px;
  margin: 0 auto 2rem auto;
  line-height: 1.5;
}

.btn-shop-gofit {
  background-color: var(--accent-color);
  color: #ffffff;
  font-weight: 800;
  padding: 0.9rem 2.2rem;
  border-radius: var(--border-radius-md);
  display: inline-block;
  box-shadow: 0 4px 12px rgba(0, 130, 195, 0.25);
  font-size: 0.9rem;
}

.btn-shop-gofit:hover {
  background-color: var(--accent-hover);
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(0, 130, 195, 0.45);
}

.cart-grid {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 2.5rem;
  align-items: flex-start;
}

.cart-items-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.cart-item-card {
  display: flex;
  align-items: center;
  background-color: #ffffff;
  border: 1px solid var(--glass-border);
  padding: 1.25rem;
  border-radius: var(--border-radius-md);
  gap: 1.5rem;
  position: relative;
  transition: border-color 0.2s ease;
}

.cart-item-card:hover {
  border-color: var(--accent-color);
}

.item-visual {
  background-color: var(--bg-secondary);
  width: 90px;
  height: 90px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--border-radius-sm);
  border: 1px solid var(--glass-border);
  padding: 0.5rem;
  flex-shrink: 0;
}

.cart-item-img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.item-details {
  flex-grow: 1;
}

.item-name {
  font-size: 0.95rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 0.3rem;
  line-height: 1.4;
}

.item-sku {
  font-size: 0.75rem;
  color: var(--text-secondary);
  background-color: var(--bg-secondary);
  padding: 0.15rem 0.45rem;
  border-radius: 3px;
  font-family: monospace;
}

.price-label-xs {
  display: none;
  font-size: 0.75rem;
  color: var(--text-secondary);
  font-weight: 600;
}

.item-price-col {
  width: 120px;
  display: flex;
  flex-direction: column;
}

.item-price-col .price-val {
  font-weight: 700;
  color: #002d62;
  font-size: 0.95rem;
}

.item-qty-col {
  width: 120px;
  display: flex;
  flex-direction: column;
}

.item-quantity-control {
  display: flex;
  align-items: center;
  background-color: #ffffff;
  border-radius: var(--border-radius-sm);
  border: 1px solid var(--glass-border);
  width: fit-content;
  overflow: hidden;
}

.q-btn {
  background-color: var(--bg-secondary);
  border: none;
  color: var(--text-primary);
  width: 32px;
  height: 32px;
  font-weight: 700;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.q-btn:hover:not(:disabled) {
  background-color: var(--bg-tertiary);
}

.q-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.q-val,
.q-input {
  width: 44px;
  height: 32px;
  border: none;
  outline: none;
  text-align: center;
  font-size: 0.88rem;
  font-weight: 700;
  color: #002d62;
  background: transparent;
  -moz-appearance: textfield;
}

.q-input::-webkit-outer-spin-button,
.q-input::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.item-total-col {
  width: 130px;
  display: flex;
  flex-direction: column;
  text-align: right;
}

.total-val-item {
  font-weight: 800;
  color: var(--accent-color);
  font-size: 1.05rem;
}

.btn-remove-item {
  color: var(--text-muted);
  background: transparent;
  border: none;
  font-size: 0.95rem;
  cursor: pointer;
  padding: 0.5rem;
  transition: color 0.2s ease;
  line-height: 1;
}

.btn-remove-item:hover {
  color: #ef4444;
}

/* Cart Summary Panel */
.cart-summary-panel {
  background-color: var(--bg-secondary);
  border: 1px solid var(--glass-border);
  padding: 1.75rem;
  border-radius: var(--border-radius-md);
  height: fit-content;
  box-shadow: var(--glass-shadow);
  display: flex;
  flex-direction: column;
}

.summary-title {
  font-size: 1.15rem;
  font-weight: 800;
  color: #002d62;
  margin-bottom: 1.25rem;
  border-bottom: 1px solid var(--glass-border);
  padding-bottom: 0.5rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.summary-details {
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
  margin-bottom: 1.5rem;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  font-size: 0.9rem;
  color: var(--text-secondary);
}

.summary-row strong {
  color: #002d62;
}

.shipping-free {
  color: var(--color-success);
  font-weight: 700;
}

/* Free shipping indicator in summary panel */
.free-shipping-indicator {
  background-color: #ffefe5;
  border: 1px solid #ffd4b8;
  border-radius: var(--border-radius-sm);
  padding: 0.75rem;
  margin-top: 0.5rem;
  text-align: left;
}

.free-shipping-indicator.success {
  background-color: #ecfdf5;
  border-color: #a7f3d0;
}

.free-shipping-tip {
  font-size: 0.76rem;
  color: #ea580c;
  line-height: 1.4;
  margin-bottom: 0.5rem;
}

.free-shipping-indicator.success .free-shipping-tip {
  color: #059669;
  margin-bottom: 0;
}

.progress-bar-bg {
  height: 6px;
  background-color: #e2e8f0;
  border-radius: 3px;
  overflow: hidden;
  width: 100%;
}

.progress-bar-fill {
  height: 100%;
  background-color: #f97316;
  border-radius: 3px;
  transition: width 0.3s ease;
}

.note-gofit {
  border-top: 1px solid var(--glass-border);
  padding-top: 0.85rem;
  font-size: 0.78rem;
  line-height: 1.4;
  color: var(--text-secondary);
}

.summary-total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid var(--glass-border);
  padding-top: 1.25rem;
  font-weight: 800;
  font-size: 1.05rem;
  margin-bottom: 1.75rem;
  color: #002d62;
}

.total-val {
  color: var(--accent-color);
  font-size: 1.35rem;
}

.btn-checkout-action-gofit {
  background-color: var(--accent-color);
  color: #ffffff;
  border: none;
  padding: 1rem;
  font-size: 0.95rem;
  font-weight: 800;
  border-radius: var(--border-radius-md);
  cursor: pointer;
  box-shadow: 0 4px 10px rgba(0, 130, 195, 0.2);
  transition: all 0.2s ease;
  letter-spacing: 0.5px;
}

.btn-checkout-action-gofit:hover {
  background-color: var(--accent-hover);
  box-shadow: 0 6px 16px rgba(0, 130, 195, 0.35);
  transform: translateY(-1px);
}

.btn-checkout-action-gofit:disabled {
  background-color: #cbd5e1;
  color: #64748b;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.btn-back-shopping-link {
  text-align: center;
  font-size: 0.85rem;
  color: var(--text-secondary);
  font-weight: 600;
  margin-top: 1.25rem;
  transition: color 0.2s ease;
}

.btn-back-shopping-link:hover {
  color: var(--accent-color);
}

@media (max-width: 950px) {
  .cart-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }
}

@media (max-width: 768px) {
  .cart-item-card {
    flex-wrap: wrap;
    gap: 1rem;
  }
  
  .item-details {
    width: calc(100% - 110px);
  }
  
  .price-label-xs {
    display: block;
    margin-bottom: 0.2rem;
  }
  
  .item-price-col, .item-qty-col, .item-total-col {
    width: 30%;
    margin-top: 0.5rem;
  }
  
  .item-total-col {
    text-align: left;
  }
  
  .btn-remove-item {
    position: absolute;
    top: 10px;
    right: 10px;
  }
}

.item-metadata-row {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-top: 0.35rem;
}

.item-stock-label {
  font-size: 0.75rem;
  color: #059669;
  background-color: #ecfdf5;
  padding: 0.15rem 0.45rem;
  border-radius: 3px;
  font-weight: 600;
}

.item-stock-label.out-of-stock {
  color: #dc2626;
  background-color: #fef2f2;
}

.stock-error-msg {
  font-size: 0.8rem;
  color: #dc2626;
  font-weight: 700;
  margin-top: 0.45rem;
  background-color: #fef2f2;
  padding: 0.35rem 0.65rem;
  border-radius: 4px;
  border: 1px solid #fca5a5;
  width: fit-content;
}
</style>
