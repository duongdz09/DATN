<template>
  <AdminLayout>
    <div class="admin-pos-page">
      <!-- POS Main Grid -->
      <div class="pos-grid">
        
        <!-- Left Section: Variants Selection -->
        <div class="pos-left-panel">
          <div class="panel-header-pos">
            <h2 class="panel-title-pos">👟 Chọn sản phẩm giày</h2>
            <div class="pos-search-filters">
              <input 
                type="text" 
                v-model="productSearch" 
                placeholder="Tìm kiếm giày theo tên hoặc SKU..." 
                class="form-input search-pos" 
              />
              <select v-model="selectedBrand" class="filter-select-pos">
                <option :value="null">Tất cả thương hiệu</option>
                <option v-for="b in brandList" :key="b.id" :value="b.name">{{ b.name }}</option>
              </select>
            </div>
          </div>

          <div class="variants-scroll-area">
            <div v-if="loadingProducts" class="pos-loading">
              <div class="spinner"></div>
              <p>Đang tải danh mục sản phẩm...</p>
            </div>

            <div v-else class="variants-grid">
              <div 
                v-for="v in filteredVariants" 
                :key="v.variantId" 
                :class="['variant-card-pos', { 'out-of-stock': v.stock <= 0 }]"
              >
                <div class="variant-img-placeholder">👟</div>
                <div class="variant-card-body">
                  <div class="variant-card-title font-bold text-dark">{{ v.productName }}</div>
                  <div class="variant-card-sku text-muted">SKU: {{ v.sku }}</div>
                  
                  <div class="variant-card-attrs">
                    <span class="attr-tag">Size: {{ v.size }}</span>
                    <span class="attr-tag">Màu: {{ v.color }}</span>
                  </div>

                  <div class="variant-card-footer">
                    <div class="variant-card-price text-indigo font-bold">{{ formatPrice(v.price) }}</div>
                    <div class="variant-card-stock">
                      <span :class="['stock-lbl', v.stock > 0 ? 'in-stock' : 'empty']">
                        {{ v.stock > 0 ? `Tồn: ${v.stock}` : 'Hết hàng' }}
                      </span>
                    </div>
                  </div>
                </div>
                
                <button 
                  @click="addToCart(v)" 
                  :disabled="v.stock <= 0" 
                  class="btn-add-to-cart-pos"
                >
                  {{ v.stock > 0 ? '+ Thêm vào' : 'Hết hàng' }}
                </button>
              </div>

              <div v-if="filteredVariants.length === 0" class="empty-variants text-center text-muted">
                Không tìm thấy sản phẩm giày nào khớp với điều kiện lọc.
              </div>
            </div>
          </div>
        </div>

        <!-- Right Section: Cart & Cashier Billing -->
        <div class="pos-right-panel">
          <div class="panel-header-pos border-bottom">
            <h2 class="panel-title-pos">💳 Giỏ hàng & Thanh toán</h2>
          </div>

          <!-- POS Cart list -->
          <div class="pos-cart-list-area">
            <div v-if="cart.length === 0" class="empty-pos-cart text-center text-muted">
              🛒 Giỏ hàng trống. Chọn sản phẩm bên trái để tính tiền.
            </div>

            <div v-else class="cart-items-stack">
              <div v-for="item in cart" :key="item.variantId" class="cart-item-row-pos">
                <div class="cart-item-info">
                  <div class="cart-item-name font-bold text-dark">{{ item.productName }}</div>
                  <div class="cart-item-meta text-muted text-xs">
                    SKU: {{ item.sku }} | Size: {{ item.size }} | Màu: {{ item.color }}
                  </div>
                </div>

                <div class="cart-item-price-qty">
                  <div class="qty-control-pos">
                    <button @click="decreaseQty(item)" class="btn-qty-pos">-</button>
                    <input type="number" v-model.number="item.quantity" @change="updateQty(item)" class="input-qty-pos" />
                    <button @click="increaseQty(item)" class="btn-qty-pos">+</button>
                  </div>
                  <div class="cart-item-price text-indigo font-bold">
                    {{ formatPrice(item.price * item.quantity) }}
                  </div>
                </div>

                <button @click="removeFromCart(item)" class="btn-remove-item-pos">&times;</button>
              </div>
            </div>
          </div>

          <!-- Billing Info Panel -->
          <div class="pos-billing-area">
            <div class="billing-form-group">
              <label class="billing-label">Chọn Khách Hàng</label>
              <select v-model="selectedCustomerId" class="billing-select">
                <option :value="null">Khách lẻ (Không lưu thông tin)</option>
                <option v-for="c in customerList" :key="c.id" :value="c.id">
                  {{ c.hoTen }} ({{ c.soDienThoai || 'Không SĐT' }})
                </option>
              </select>
            </div>

            <div class="billing-form-group">
              <label class="billing-label">Phương thức thanh toán</label>
              <div class="payment-radios-pos">
                <label :class="['pay-radio-card', { active: billingForm.paymentMethod === 'Tiền mặt' }]">
                  <input type="radio" v-model="billingForm.paymentMethod" value="Tiền mặt" />
                  Tiền mặt
                </label>
                <label :class="['pay-radio-card', { active: billingForm.paymentMethod === 'Chuyển khoản VietQR' }]">
                  <input type="radio" v-model="billingForm.paymentMethod" value="Chuyển khoản VietQR" />
                  VietQR
                </label>
              </div>
            </div>

            <div class="billing-form-group">
              <label class="billing-label">Ghi chú đơn hàng</label>
              <input type="text" v-model="billingForm.note" placeholder="Nhập ghi chú hóa đơn (nếu có)" class="billing-input" />
            </div>

            <!-- Totals calculation -->
            <div class="billing-summary-box">
              <div class="summary-line">
                <span>Tiền hàng tạm tính:</span>
                <span class="font-bold">{{ formatPrice(cartTotal) }}</span>
              </div>
              <div class="summary-line">
                <span>Mức giảm giá thủ công:</span>
                <div class="manual-discount-input-wrapper">
                  <input type="number" v-model.number="billingForm.discount" min="0" :max="cartTotal" class="input-discount-pos" />
                  <span>đ</span>
                </div>
              </div>
              <div class="summary-line total-highlight">
                <span>Tổng thanh toán:</span>
                <span class="text-indigo font-bold text-lg">{{ formatPrice(finalTotal) }}</span>
              </div>
            </div>

            <!-- Customer cash calculation -->
            <div class="cash-calculator-box" v-if="billingForm.paymentMethod === 'Tiền mặt'">
              <div class="calculator-row">
                <label class="billing-label required">Tiền mặt khách đưa (VNĐ)</label>
                <input type="number" v-model.number="customerCash" placeholder="Ví dụ: 500000" class="billing-input text-lg-input font-bold" />
              </div>
              <div class="calculator-row change-highlight">
                <span>Tiền thừa trả lại:</span>
                <span :class="['change-value', { 'text-danger': changeAmount < 0 }]">
                  {{ changeAmount >= 0 ? formatPrice(changeAmount) : 'Khách đưa thiếu' }}
                </span>
              </div>
            </div>

            <!-- Checkout Button -->
            <button 
              @click="submitCheckout" 
              :disabled="cart.length === 0 || (billingForm.paymentMethod === 'Tiền mặt' && changeAmount < 0) || checkingOut"
              class="btn-pos-checkout"
            >
              {{ checkingOut ? 'Đang xuất hóa đơn...' : 'Thanh toán & In hóa đơn' }}
            </button>
          </div>
        </div>

      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import AdminLayout from '../components/AdminLayout.vue';
import api from '../utils/api';

// State variables
const productsList = ref([]);
const customerList = ref([]);
const brandList = ref([]);
const loadingProducts = ref(true);
const checkingOut = ref(false);

const productSearch = ref('');
const selectedBrand = ref(null);

const cart = ref([]);
const selectedCustomerId = ref(null);
const customerCash = ref(null);

const billingForm = ref({
  paymentMethod: 'Tiền mặt',
  note: '',
  discount: 0
});

onMounted(() => {
  fetchProducts();
  fetchCustomers();
});

// Fetch active products and extract variants list
async function fetchProducts() {
  loadingProducts.value = true;
  try {
    const response = await api.get('/admin/products', { params: { page: 0, size: 1000, status: 1 } });
    const content = response.value ? response.value.content : (response.data ? response.data.content : []);
    productsList.value = content;
    
    // Extract brands list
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
    const response = await api.get('/admin/customers', { params: { page: 0, size: 1000, active: true } });
    customerList.value = response.value ? response.value.content : (response.data ? response.data.content : []);
  } catch (error) {
    console.error('Lỗi khi tải danh sách khách hàng:', error);
  }
}

// Extract variants dynamically from products list
const allVariants = computed(() => {
  const list = [];
  productsList.value.forEach(p => {
    (p.bienTheList || []).forEach(v => {
      list.push({
        variantId: v.id,
        sku: v.maSku,
        productName: p.tenSanPham,
        brandName: p.tenThuongHieu,
        categoryName: p.tenDanhMuc,
        size: v.giaTriKichCo || 40,
        color: v.tenMauSac || 'Trắng',
        price: v.giaBan,
        stock: v.soLuongTon
      });
    });
  });
  return list;
});

// Filter variants list in left panel
const filteredVariants = computed(() => {
  let list = allVariants.value;
  
  if (selectedBrand.value) {
    list = list.filter(v => v.brandName === selectedBrand.value);
  }
  
  if (productSearch.value) {
    const kw = productSearch.value.toLowerCase();
    list = list.filter(v => 
      v.productName.toLowerCase().includes(kw) || 
      v.sku.toLowerCase().includes(kw)
    );
  }
  
  return list;
});

// Add Variant to POS Cart
function addToCart(v) {
  const item = cart.value.find(x => x.variantId === v.variantId);
  if (item) {
    if (item.quantity < v.stock) {
      item.quantity++;
    } else {
      alert(`Không thể thêm! Tồn kho tối đa của biến thể này là ${v.stock} đôi.`);
    }
  } else {
    cart.value.push({
      variantId: v.variantId,
      sku: v.sku,
      productName: v.productName,
      size: v.size,
      color: v.color,
      price: v.price,
      stock: v.stock,
      quantity: 1
    });
  }
}

// Cart actions
function removeFromCart(item) {
  const idx = cart.value.findIndex(x => x.variantId === item.variantId);
  if (idx !== -1) {
    cart.value.splice(idx, 1);
  }
}

function increaseQty(item) {
  if (item.quantity < item.stock) {
    item.quantity++;
  } else {
    alert(`Không thể tăng! Tồn kho tối đa của biến thể này là ${item.stock} đôi.`);
  }
}

function decreaseQty(item) {
  if (item.quantity > 1) {
    item.quantity--;
  } else {
    removeFromCart(item);
  }
}

function updateQty(item) {
  if (item.quantity < 1) {
    removeFromCart(item);
  } else if (item.quantity > item.stock) {
    alert(`Số lượng nhập vượt quá số lượng trong kho (${item.stock} đôi).`);
    item.quantity = item.stock;
  }
}

// Pricing calculation
const cartTotal = computed(() => {
  return cart.value.reduce((sum, item) => sum + item.price * item.quantity, 0);
});

const finalTotal = computed(() => {
  const discount = billingForm.value.discount || 0;
  return Math.max(cartTotal.value - discount, 0);
});

// Change amount calculation
const changeAmount = computed(() => {
  if (billingForm.value.paymentMethod !== 'Tiền mặt' || !customerCash.value) return 0;
  return customerCash.value - finalTotal.value;
});

// POS Checkout execution
async function submitCheckout() {
  if (cart.value.length === 0) return;
  
  if (billingForm.value.paymentMethod === 'Tiền mặt' && changeAmount.value < 0) {
    alert('Không thể thanh toán! Số tiền mặt khách đưa chưa đủ.');
    return;
  }
  
  checkingOut.value = true;
  
  // Format request fields matching backend DTO
  const selectedCust = customerList.value.find(c => c.id === selectedCustomerId.value);
  const checkoutPayload = {
    customerName: selectedCust ? selectedCust.hoTen : 'Khách lẻ',
    customerPhone: selectedCust ? selectedCust.soDienThoai : '',
    deliveryAddress: 'Mua trực tiếp tại quầy',
    paymentMethod: billingForm.value.paymentMethod,
    note: billingForm.value.note,
    customerUserId: selectedCustomerId.value,
    staffUserId: 1, // Simulated staff identifier
    status: 3, // Immediately Completed
    orderDetails: cart.value.map(item => ({
      productVariantId: item.variantId,
      quantity: item.quantity
    }))
  };
  
  try {
    const response = await api.post('/admin/orders', checkoutPayload);
    const savedOrder = response.value ? response.value : (response.data ? response.data : {});
    
    let changeMsg = '';
    if (billingForm.value.paymentMethod === 'Tiền mặt') {
      changeMsg = `\nSố tiền thừa trả khách: ${formatPrice(changeAmount.value)}`;
    }
    
    alert(`🎉 Thanh toán thành công!\nMã hóa đơn: #${savedOrder.orderCode}${changeMsg}\nDữ liệu tồn kho của sản phẩm đã được trừ.`);
    
    // Clear and reload
    cart.value = [];
    selectedCustomerId.value = null;
    customerCash.value = null;
    billingForm.value.note = '';
    billingForm.value.discount = 0;
    
    await fetchProducts(); // Reload variants stock counts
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

// Formatting helpers
function formatPrice(value) {
  if (value === undefined || value === null) return '0đ';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
}
</script>

<style scoped>
.admin-pos-page {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 120px);
}

.pos-grid {
  display: grid;
  grid-template-columns: 1.25fr 0.75fr;
  gap: 1.5rem;
  height: 100%;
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
  height: 100%;
  box-shadow: 0 4px 6px -1px rgba(15, 23, 42, 0.02);
  overflow: hidden;
}

.panel-header-pos {
  margin-bottom: 1.25rem;
}

.panel-header-pos.border-bottom {
  border-bottom: 1px solid #f1f5f9;
  padding-bottom: 0.75rem;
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
  border-color: #3b82f6;
  background-color: #ffffff;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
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

.filter-select-pos:focus {
  border-color: #3b82f6;
}

.variants-scroll-area {
  flex-grow: 1;
  overflow-y: auto;
  padding-right: 0.25rem;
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
  border-top-color: #3b82f6;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* Variant layout cards grid */
.variants-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
}

@media (max-width: 1200px) {
  .variants-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .variants-grid {
    grid-template-columns: 1fr;
  }
}

.variant-card-pos {
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 1rem;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  position: relative;
  transition: transform 0.2s cubic-bezier(0.4, 0, 0.2, 1), border-color 0.2s, box-shadow 0.2s, background-color 0.2s;
}

.variant-card-pos:hover:not(.out-of-stock) {
  border-color: #3b82f6;
  background-color: #ffffff;
  transform: translateY(-2px);
  box-shadow: 0 8px 16px -6px rgba(59, 130, 246, 0.1);
}

.variant-card-pos.out-of-stock {
  opacity: 0.5;
}

.variant-img-placeholder {
  height: 80px;
  background-color: rgba(59, 130, 246, 0.04);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.8rem;
  border: 1px dashed rgba(59, 130, 246, 0.1);
}

.variant-card-body {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.variant-card-title {
  font-size: 0.82rem;
  font-weight: 600;
  color: #0f172a;
  line-height: 1.3;
  height: 2.2rem;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.variant-card-sku {
  font-size: 0.68rem;
  font-family: monospace;
  color: #64748b;
}

.variant-card-attrs {
  display: flex;
  gap: 0.4rem;
}

.attr-tag {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  font-size: 0.68rem;
  padding: 0.15rem 0.4rem;
  border-radius: 4px;
  font-weight: 600;
  color: #475569;
}

.variant-card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 0.25rem;
}

.variant-card-price {
  font-size: 0.88rem;
  color: #3b82f6;
}

.stock-lbl {
  font-size: 0.68rem;
  font-weight: 700;
  padding: 0.15rem 0.35rem;
  border-radius: 4px;
}

.stock-lbl.in-stock {
  background-color: rgba(16, 185, 129, 0.08);
  color: #10b981;
}

.stock-lbl.empty {
  background-color: rgba(239, 68, 68, 0.08);
  color: #ef4444;
}

.btn-add-to-cart-pos {
  background-color: #3b82f6;
  color: white;
  border: none;
  padding: 0.5rem;
  border-radius: 8px;
  font-size: 0.8rem;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-add-to-cart-pos:hover:not(:disabled) {
  background-color: #1d4ed8;
}

.btn-add-to-cart-pos:disabled {
  background-color: #cbd5e1;
  color: var(--text-muted);
  cursor: not-allowed;
}

.empty-variants {
  grid-column: 1 / -1;
  padding: 4rem;
}

/* Right panel style */
.pos-right-panel {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  height: 100%;
  box-shadow: 0 4px 6px -1px rgba(15, 23, 42, 0.02);
  overflow: hidden;
}

.pos-cart-list-area {
  flex-grow: 1;
  overflow-y: auto;
  padding-right: 0.25rem;
  border-bottom: 1px solid #f1f5f9;
  margin-bottom: 1rem;
}

.empty-pos-cart {
  padding: 5rem 1rem;
  font-size: 0.85rem;
}

.cart-items-stack {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  padding: 0.5rem 0;
}

.cart-item-row-pos {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.75rem 1rem;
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
  max-width: 50%;
}

.cart-item-name {
  font-size: 0.82rem;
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

.cart-item-price-qty {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 0.25rem;
  flex-shrink: 0;
}

.qty-control-pos {
  display: flex;
  border: 1px solid #cbd5e1;
  background-color: #ffffff;
  border-radius: 6px;
  overflow: hidden;
  height: 24px;
}

.btn-qty-pos {
  width: 24px;
  border: none;
  background-color: #f1f5f9;
  font-weight: bold;
  cursor: pointer;
  font-size: 0.8rem;
  transition: background-color 0.15s;
}

.btn-qty-pos:hover {
  background-color: #cbd5e1;
}

.input-qty-pos {
  width: 32px;
  border: none;
  border-left: 1px solid #cbd5e1;
  border-right: 1px solid #cbd5e1;
  text-align: center;
  font-size: 0.75rem;
  font-weight: 700;
  outline: none;
}

.input-qty-pos::-webkit-outer-spin-button,
.input-qty-pos::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.cart-item-price {
  font-size: 0.82rem;
  color: #0f172a;
}

.btn-remove-item-pos {
  background: transparent;
  color: #94a3b8;
  font-size: 1.25rem;
  font-weight: bold;
  border: none;
  cursor: pointer;
  padding: 0;
  line-height: 1;
  transition: color 0.15s;
}

.btn-remove-item-pos:hover {
  color: #ef4444;
}

/* Billing Panel */
.pos-billing-area {
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
  flex-shrink: 0;
}

.billing-form-group {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.billing-label {
  font-size: 0.72rem;
  font-weight: 700;
  color: #475569;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.billing-label.required::after {
  content: ' *';
  color: #ef4444;
}

.billing-select {
  padding: 0.55rem 0.75rem;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  font-size: 0.85rem;
  outline: none;
  background-color: #ffffff;
  cursor: pointer;
  transition: border-color 0.2s;
}

.billing-select:focus {
  border-color: #3b82f6;
}

.payment-radios-pos {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.5rem;
}

.pay-radio-card {
  border: 1px solid #cbd5e1;
  border-radius: 10px;
  padding: 0.55rem;
  font-size: 0.82rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 0.4rem;
  cursor: pointer;
  background-color: #f8fafc;
  transition: border-color 0.2s, background-color 0.2s, color 0.2s;
}

.pay-radio-card.active {
  border-color: #3b82f6;
  background-color: rgba(59, 130, 246, 0.05);
  color: #3b82f6;
}

.billing-input {
  padding: 0.55rem 0.75rem;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  font-size: 0.85rem;
  outline: none;
  background-color: #ffffff;
  transition: border-color 0.2s;
}

.billing-input:focus {
  border-color: #3b82f6;
}

.text-lg-input {
  font-size: 1.15rem !important;
}

/* Summary breakdown */
.billing-summary-box {
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 1rem;
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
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
  padding-top: 0.75rem;
  margin-top: 0.4rem;
  font-weight: 700;
  font-size: 0.92rem;
}

.text-indigo { color: #3b82f6; }
.text-lg { font-size: 1.15rem; }

/* Cash calculation box */
.cash-calculator-box {
  background-color: #fffbeb;
  border: 1px dashed #f59e0b;
  border-radius: 12px;
  padding: 1rem;
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}

.calculator-row {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.change-highlight {
  display: flex;
  justify-content: space-between;
  font-size: 0.88rem;
  font-weight: 700;
  color: #475569;
  border-top: 1px solid rgba(245, 158, 11, 0.3);
  padding-top: 0.5rem;
}

.change-value {
  color: #10b981;
  font-size: 1.1rem;
}

.change-value.text-danger {
  color: #ef4444;
  font-size: 0.8rem;
}

/* POS checkout button */
.btn-pos-checkout {
  background-color: #10b981;
  color: white;
  padding: 0.85rem;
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
  color: var(--text-muted);
  cursor: not-allowed;
  box-shadow: none;
}

.font-bold { font-weight: 600; }
.text-dark { color: #0f172a; }
.text-muted { color: #64748b; }
.text-xs { font-size: 0.75rem; }
</style>
