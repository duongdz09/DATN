<template>
  <AdminLayout>
    <div class="admin-orders-page">
      <!-- Page Header -->
      <div class="page-header">
        <div>
          <h1 class="page-title">Quản lý Đơn Hàng</h1>
          <p class="page-subtitle">Quản lý và cập nhật tiến độ giao nhận các đơn đặt hàng trực tuyến của hệ thống.</p>
        </div>
      </div>


      <!-- Filter & Search Bar -->
      <div class="filter-card">
        <div class="search-box">
          <span class="search-icon-inline">🔍</span>
          <input 
            type="text" 
            v-model="filters.keyword" 
            @input="handleSearch" 
            placeholder="Tìm đơn hàng theo mã, tên khách hàng, SĐT..." 
            class="filter-input-search"
          />
        </div>
        
        <div class="filter-actions">
          <div class="filter-group">
            <label class="filter-label">Kênh bán:</label>
            <select v-model="filters.orderType" @change="fetchOrders" class="filter-select">
              <option :value="null">Tất cả kênh</option>
              <option value="WEB">Mua trực tuyến (WEB)</option>
              <option value="POS">Tại quầy (POS)</option>
            </select>
          </div>
          <div class="filter-group">
            <label class="filter-label">Trạng thái:</label>
            <select v-model="filters.status" @change="fetchOrders" class="filter-select">
              <option :value="null">Tất cả trạng thái</option>
              <option value="0">Chờ xác nhận</option>
              <option value="1">Chờ giao hàng</option>
              <option value="2">Đang giao hàng</option>
              <option value="3">Đã hoàn thành</option>
              <option value="4">Đã hủy đơn</option>
            </select>
          </div>
        </div>
      </div>

      <!-- Listing Panel -->
      <div class="orders-panel">
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải danh sách đơn hàng...</p>
        </div>
        
        <div v-else class="table-wrapper">
          <table class="orders-table">
            <thead>
              <tr>
                <th class="col-code">MÃ ĐƠN</th>
                <th>KHÁCH HÀNG</th>
                <th>SỐ ĐIỆN THOẠI</th>
                <th>PHÍ SHIP</th>
                <th>TỔNG TIỀN</th>
                <th>NGÀY TẠO</th>
                <th>TRẠNG THÁI</th>
                <th class="col-actions">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="o in orders" :key="o.id">
                <td class="col-code-val">#{{ o.orderCode }}</td>
                <td>
                  <div class="customer-info-cell clickable-customer" @click="viewCustomerDetails(o.customerPhone || o.customerName)">
                    <div class="cust-name font-bold text-dark">{{ o.customerName }}</div>
                    <div class="cust-username text-muted">@{{ o.customerUsername || 'Khách lẻ' }}</div>
                  </div>
                </td>
                <td>{{ o.customerPhone || 'Không có' }}</td>
                <td>{{ formatPrice(extractShippingFee(o.deliveryAddress)) }}</td>
                <td class="font-bold text-indigo">
                  {{ formatPrice((o.totalAmount || 0) + extractShippingFee(o.deliveryAddress)) }}
                </td>
                <td class="text-muted">{{ formatDateTime(o.createdDate) }}</td>
                <td>
                  <span :class="['status-badge-inline', getStatusClass(o.status)]">
                    {{ getStatusText(o.status) }}
                  </span>
                </td>
                <td class="col-actions-cell">
                  <button @click="openDetailModal(o)" class="btn-action view" title="Xem chi tiết đơn hàng">👁️</button>
                </td>
              </tr>
              <tr v-if="orders.length === 0">
                <td colspan="7" class="empty-row">Không tìm thấy đơn hàng nào khớp với điều kiện.</td>
              </tr>
            </tbody>
          </table>

          <!-- Pagination -->
          <div class="pagination" v-if="totalPages > 1">
            <button 
              :disabled="pageIndex === 0" 
              @click="goToPage(pageIndex - 1)" 
              class="pagination-btn"
            >
              &laquo; Trước
            </button>
            <span class="pagination-info">Trang {{ pageIndex + 1 }} / {{ totalPages }}</span>
            <button 
              :disabled="pageIndex === totalPages - 1" 
              @click="goToPage(pageIndex + 1)" 
              class="pagination-btn"
            >
              Sau &raquo;
            </button>
          </div>
        </div>
      </div>

      <!-- Order Details Modal -->
      <div class="modal-overlay" v-if="showModal" @click.self="closeModal">
        <div class="modal-card modal-large">
          <div class="modal-header">
            <h3>Chi tiết hóa đơn #{{ selectedOrder.orderCode }}</h3>
            <button class="close-modal-btn" @click="closeModal">&times;</button>
          </div>
          
          <div class="modal-body">
            <div class="order-details-grid">
              <!-- Left section: Receiver Info & Items -->
              <div class="details-left">
                <h4 class="details-section-title">Thông tin giao nhận & Thanh toán</h4>
                <div class="info-block">
                  <div class="info-row">
                    <span class="info-lbl">Họ tên người nhận:</span>
                    <span class="clickable-link font-bold" @click="viewCustomerDetails(selectedOrder.customerPhone || selectedOrder.customerName)" style="color: #2563eb; text-decoration: underline; cursor: pointer;">
                      {{ selectedOrder.customerName }}
                    </span>
                  </div>
                  <div class="info-row"><span class="info-lbl">Số điện thoại:</span> {{ selectedOrder.customerPhone || 'Chưa cập nhật' }}</div>
                  <div class="info-row"><span class="info-lbl">Địa chỉ nhận hàng:</span> {{ selectedOrder.deliveryAddress || 'Mua trực tiếp tại quầy' }}</div>
                  <div class="info-row"><span class="info-lbl">Thanh toán bằng:</span> {{ selectedOrder.paymentMethod }}</div>
                  <div class="info-row" v-if="selectedOrder.note"><span class="info-lbl">Ghi chú:</span> {{ selectedOrder.note }}</div>
                </div>

                <h4 class="details-section-title items-margin">Danh sách sản phẩm mua</h4>
                <table class="items-table">
                  <thead>
                    <tr>
                      <th>Sản phẩm</th>
                      <th class="text-center">Số lượng</th>
                      <th class="text-right">Đơn giá</th>
                      <th class="text-right">Thành tiền</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="item in selectedOrder.orderDetails" :key="item.id">
                      <td>
                        <div class="item-name-variant">
                          <span class="font-bold text-dark">{{ item.productName }}</span>
                          <span class="text-muted text-xs">SKU: {{ item.sku }} | Size: {{ item.size }} | Màu: {{ item.color }}</span>
                        </div>
                      </td>
                      <td class="text-center">{{ item.quantity }} đôi</td>
                      <td class="text-right">{{ formatPrice(item.unitPrice) }}</td>
                      <td class="text-right font-bold text-indigo">{{ formatPrice(item.subTotal) }}</td>
                    </tr>
                  </tbody>
                  <tfoot>
                    <tr>
                      <td colspan="3" class="text-right font-bold">Tạm tính:</td>
                      <td class="text-right font-bold text-indigo">{{ formatPrice(getOrderSubtotal(selectedOrder)) }}</td>
                    </tr>
                    <!-- Voucher discount row -->
                    <tr v-if="selectedOrder.tienGiamGia - (selectedOrder.tienGiamGiaThanhVien || 0) > 0">
                      <td colspan="3" class="text-right font-bold text-red">
                        Giảm giá Voucher 
                        <span class="voucher-code-badge clickable-badge" v-if="selectedOrder.voucherCode" @click="viewVoucherDetails(selectedOrder.voucherCode)">
                          {{ selectedOrder.voucherCode }}
                        </span>
                        <span v-if="selectedOrder.voucherGiaTriGiam" class="text-sm font-normal">
                          ({{ selectedOrder.voucherLoaiVoucher == 0 ? `Giảm ${selectedOrder.voucherGiaTriGiam}%` : `Giảm ${formatPrice(selectedOrder.voucherGiaTriGiam)}` }})
                        </span>:
                      </td>
                      <td class="text-right font-bold text-red">- {{ formatPrice(selectedOrder.tienGiamGia - (selectedOrder.tienGiamGiaThanhVien || 0)) }}</td>
                    </tr>

                    <!-- Member Rank discount row -->
                    <tr v-if="(selectedOrder.tienGiamGiaThanhVien || 0) > 0">
                      <td colspan="3" class="text-right font-bold text-red">
                        Ưu đãi hạng 
                        <span class="px-2 py-0.5 rounded text-xs font-bold" style="background-color: #e0f2fe; color: #0369a1; margin-left: 0.25rem;">
                          {{ selectedOrder.hangThanhVien }}
                        </span>
                        <span class="text-sm font-normal" style="margin-left: 0.25rem;">
                          ({{ getMemberRankPercent(selectedOrder.hangThanhVien) }})
                        </span>:
                      </td>
                      <td class="text-right font-bold text-red">- {{ formatPrice(selectedOrder.tienGiamGiaThanhVien) }}</td>
                    </tr>
                    <tr v-if="extractShippingFee(selectedOrder.deliveryAddress) > 0">
                      <td colspan="3" class="text-right font-bold text-blue">Phí giao hàng:</td>
                      <td class="text-right font-bold text-blue">+ {{ formatPrice(extractShippingFee(selectedOrder.deliveryAddress)) }}</td>
                    </tr>
                    <tr>
                      <td colspan="3" class="text-right font-bold text-lg">Tổng thanh toán:</td>
                      <td class="text-right font-bold text-indigo text-lg">
                        {{ formatPrice((selectedOrder.totalAmount || 0) + extractShippingFee(selectedOrder.deliveryAddress)) }}
                      </td>
                    </tr>
                  </tfoot>
                </table>
              </div>

              <!-- Right section: Status & Action Timeline -->
              <div class="details-right">
                <h4 class="details-section-title">Trạng thái đơn hàng</h4>
                
                <!-- Status Timeline -->
                <div class="status-timeline">
                  <div :class="['timeline-step', { active: selectedOrder.status >= 0, current: selectedOrder.status === 0 }]">
                    <div class="step-icon">📝</div>
                    <div class="step-content">
                      <div class="step-title">Tạo đơn hàng</div>
                      <div class="step-desc">Đơn hàng được ghi nhận trên hệ thống.</div>
                    </div>
                  </div>
                  <div :class="['timeline-step', { active: selectedOrder.status >= 1, current: selectedOrder.status === 1 }]" v-if="selectedOrder.status !== 4 || selectedOrder.status >= 1">
                    <div class="step-icon">✔</div>
                    <div class="step-content">
                      <div class="step-title">Xác nhận đơn</div>
                      <div class="step-desc">Nhân viên xác nhận đơn hàng đủ tồn kho.</div>
                    </div>
                  </div>
                  <div :class="['timeline-step', { active: selectedOrder.status >= 2, current: selectedOrder.status === 2 }]" v-if="selectedOrder.status !== 4 || selectedOrder.status >= 2">
                    <div class="step-icon">🚚</div>
                    <div class="step-content">
                      <div class="step-title">Đang giao hàng</div>
                      <div class="step-desc">Đơn hàng được bàn giao cho đơn vị vận chuyển.</div>
                    </div>
                  </div>
                  <div :class="['timeline-step', { active: selectedOrder.status === 3 }]" v-if="selectedOrder.status !== 4 || selectedOrder.status === 3">
                    <div class="step-icon">🤝</div>
                    <div class="step-content">
                      <div class="step-title">Đã hoàn thành</div>
                      <div class="step-desc">Đơn hàng đã được thanh toán và giao thành công.</div>
                    </div>
                  </div>
                  <div :class="['timeline-step', 'cancelled', { active: selectedOrder.status === 4 }]" v-if="selectedOrder.status === 4">
                    <div class="step-icon">❌</div>
                    <div class="step-content">
                      <div class="step-title">Đã hủy đơn</div>
                      <div class="step-desc">Đơn hàng đã bị hủy, sản phẩm hoàn lại kho.</div>
                    </div>
                  </div>
                </div>

                <!-- Update Status Controls -->
                <div class="status-actions-box" v-if="selectedOrder.status !== 3 && selectedOrder.status !== 4">
                  <h4 class="details-section-title text-sm">Cập nhật tiến độ</h4>
                  
                  <div class="action-buttons-stack">
                    <button 
                      v-if="selectedOrder.status === 0" 
                      @click="updateStatus(1)" 
                      class="btn-status-action btn-confirm"
                    >
                      Xác nhận đơn hàng
                    </button>
                    <button 
                      v-if="selectedOrder.status === 1" 
                      @click="updateStatus(2)" 
                      class="btn-status-action btn-shipping"
                    >
                      Bàn giao giao hàng
                    </button>
                    <button 
                      v-if="selectedOrder.status === 2" 
                      @click="updateStatus(3)" 
                      class="btn-status-action btn-completed"
                    >
                      Đã giao & Hoàn thành
                    </button>
                    
                    <button 
                      @click="cancelOrder" 
                      class="btn-status-action btn-cancel-order"
                    >
                      Hủy đơn hàng này
                    </button>
                  </div>
                </div>

                <!-- Support Return/Exchange for completed orders -->
                <div class="status-actions-box" v-if="selectedOrder.status === 3">
                  <h4 class="details-section-title text-sm">Hỗ trợ sau bán hàng</h4>
                  <div class="action-buttons-stack">
                    <router-link 
                      :to="`/admin/returns?action=new&orderCode=${selectedOrder.orderCode}`" 
                      class="btn-status-action btn-return-exchange text-center"
                      style="display: block; text-decoration: none; background-color: #f59e0b; color: white;"
                    >
                      🔄 Đổi / Trả Hàng
                    </router-link>
                  </div>
                </div>
              </div>
            </div>
            <!-- Hidden Printable Receipt -->
            <div style="display: none;">
              <div id="print-area">
                <div class="receipt-container">
                  <div class="receipt-header">
                    <h2 class="receipt-shop-name">SHOESSOP ADMIN</h2>
                    <p class="receipt-shop-addr">Tầng 5, Tòa nhà Titanium, Cầu Giấy, Hà Nội</p>
                    <p class="receipt-shop-phone">Hotline: 1900.6868</p>
                    <div class="receipt-divider"></div>
                    <h3 class="receipt-title">HÓA ĐƠN THANH TOÁN</h3>
                    <p class="receipt-meta">Mã HĐ: {{ selectedOrder.orderCode }}</p>
                    <p class="receipt-meta">Ngày mua: {{ formatDateTime(selectedOrder.createdDate) }}</p>
                  </div>

                  <div class="receipt-info-section">
                    <div class="receipt-info-row">
                      <span class="receipt-lbl">Khách hàng:</span>
                      <span class="receipt-val">{{ selectedOrder.customerName }}</span>
                    </div>
                    <div class="receipt-info-row" v-if="selectedOrder.customerPhone">
                      <span class="receipt-lbl">Số điện thoại:</span>
                      <span class="receipt-val">{{ selectedOrder.customerPhone }}</span>
                    </div>
                    <div class="receipt-info-row">
                      <span class="receipt-lbl">Hình thức:</span>
                      <span class="receipt-val">{{ selectedOrder.paymentMethod }}</span>
                    </div>
                    <div class="receipt-info-row" v-if="selectedOrder.deliveryAddress">
                      <span class="receipt-lbl">Địa chỉ:</span>
                      <span class="receipt-val text-xs">{{ selectedOrder.deliveryAddress }}</span>
                    </div>
                  </div>

                  <div class="receipt-divider"></div>

                  <table class="receipt-items-table">
                    <thead>
                      <tr>
                        <th>Sản phẩm</th>
                        <th class="text-center">SL</th>
                        <th class="text-right">Đơn giá</th>
                        <th class="text-right">T.Tiền</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr v-for="item in selectedOrder.orderDetails" :key="item.id">
                        <td>
                          <div class="receipt-item-name">{{ item.productName }}</div>
                          <div class="receipt-item-meta">Size: {{ item.size }} | Màu: {{ item.color }}</div>
                        </td>
                        <td class="text-center">{{ item.quantity }}</td>
                        <td class="text-right text-xs">{{ formatPrice(item.unitPrice) }}</td>
                        <td class="text-right font-bold">{{ formatPrice(item.subTotal) }}</td>
                      </tr>
                    </tbody>
                  </table>

                  <div class="receipt-divider"></div>

                  <div class="receipt-summary-block">
                    <div class="receipt-sum-row">
                      <span>1. Giá niêm yết:</span>
                      <span>{{ formatPrice(getOrderOriginalTotal(selectedOrder)) }}</span>
                    </div>
                    
                    <div class="receipt-sum-row text-red">
                      <span>2. Giảm KM sản phẩm:</span>
                      <span>- {{ formatPrice(getOrderCampaignDiscount(selectedOrder)) }}</span>
                    </div>

                    <div class="receipt-sum-row font-bold" style="border-top: 1px dashed #ddd; border-bottom: 1px dashed #ddd; padding: 4px 0;">
                      <span>3. Tạm tính (Giá bán):</span>
                      <span>{{ formatPrice(getOrderSubtotal(selectedOrder)) }}</span>
                    </div>

                    <div class="receipt-sum-row text-red">
                      <span>
                        4. Giảm thành viên
                        <strong class="text-xs font-bold" style="background-color: #e0f2fe; color: #0369a1; padding: 0.1rem 0.3rem; border-radius: 3px; margin-left: 0.25rem;" v-if="selectedOrder.hangThanhVien">
                          {{ selectedOrder.hangThanhVien }}
                        </strong>:
                      </span>
                      <span>- {{ formatPrice(selectedOrder.tienGiamGiaThanhVien || 0) }}</span>
                    </div>

                    <div class="receipt-sum-row text-red">
                      <span>
                        5. Giảm Voucher
                        <span class="voucher-code-badge clickable-badge" v-if="selectedOrder.voucherCode" style="background-color: #fee2e2; color: #ef4444; padding: 0.1rem 0.3rem; border-radius: 3px; margin-left: 0.25rem;">
                          {{ selectedOrder.voucherCode }}
                        </span>:
                      </span>
                      <span>- {{ formatPrice(getOrderVoucherDiscount(selectedOrder)) }}</span>
                    </div>

                    <div class="receipt-sum-row text-red">
                      <span>6. Giảm giá thủ công:</span>
                      <span>- {{ formatPrice(getOrderManualDiscount(selectedOrder)) }}</span>
                    </div>

                    <div class="receipt-sum-row text-blue" style="border-top: 1px dashed #ddd; padding-top: 4px;">
                      <span>Phí vận chuyển:</span>
                      <span>+ {{ formatPrice(extractShippingFee(selectedOrder.deliveryAddress)) }}</span>
                    </div>

                    <div class="receipt-sum-row highlight" style="border-top: 2px solid #333; padding-top: 8px; margin-top: 6px;">
                      <span class="font-bold text-base">7. Khách phải trả (Thực tế):</span>
                      <span class="font-bold text-xl" style="color: var(--accent-color);">{{ formatPrice((selectedOrder.totalAmount || 0) + extractShippingFee(selectedOrder.deliveryAddress)) }}</span>
                    </div>
                  </div>

                  <div class="receipt-footer">
                    <p>Cảm ơn Quý khách đã mua hàng!</p>
                    <p>Hẹn gặp lại quý khách.</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <div class="modal-footer print-hide">
            <button type="button" class="btn-modal-view-invoice" v-if="selectedOrder.status === 3" @click="viewInvoice(selectedOrder.orderCode)" style="background-color: #0284c7; color: white; padding: 0.5rem 1rem; border-radius: 6px; border: none; font-weight: 600; cursor: pointer; display: inline-flex; align-items: center; gap: 0.25rem; margin-right: auto;">
              Xem hóa đơn 📄
            </button>
            <button type="button" class="btn-modal-cancel" @click="closeModal">Đóng</button>
            <button type="button" class="btn-modal-submit" @click="printInvoice">In hóa đơn 🖨️</button>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import * as orderService from '../services/orderService';

const route = useRoute();
const router = useRouter();

// State variables
const orders = ref([]);
const totalPages = ref(0);
const pageIndex = ref(0);
const pageSize = ref(10);
const loading = ref(true);

const stats = ref({
  total: 0,
  pending: 0,
  confirmed: 0,
  shipping: 0,
  completed: 0,
  cancelled: 0
});

const filters = ref({
  keyword: '',
  status: null,
  orderType: null
});

// Modal state
const showModal = ref(false);
const selectedOrder = ref({});

let searchTimeout = null;
let adminDataBcChannel = null;

onMounted(async () => {
  try {
    adminDataBcChannel = new BroadcastChannel('admin_data_channel');
    adminDataBcChannel.onmessage = async (event) => {
      if (event.data.type === 'ORDER_UPDATED' || event.data.type === 'INVOICE_UPDATED' || event.data.type === 'CUSTOMER_UPDATED') {
        console.log('[Orders] Data changed broadcast received. Refreshing...');
        await fetchOrders();
      }
    };
  } catch (err) {
    console.error('Lỗi khi thiết lập BroadcastChannel cho Admin Orders:', err);
  }

  if (route.query.keyword) {
    filters.value.keyword = route.query.keyword;
  }
  await fetchOrders();
  
  if (route.query.orderCode) {
    // If orderCode parameter is supplied, auto open details modal
    const target = orders.value.find(o => o.orderCode === route.query.orderCode);
    if (target) {
      openDetailModal(target);
    }
  }
});

onBeforeUnmount(() => {
  if (adminDataBcChannel) {
    adminDataBcChannel.close();
  }
});

watch(() => route.query.keyword, (newVal) => {
  filters.value.keyword = newVal || '';
  pageIndex.value = 0;
  fetchOrders().then(() => {
    if (route.query.orderCode) {
      const target = orders.value.find(o => o.orderCode === route.query.orderCode);
      if (target) {
        openDetailModal(target);
      }
    }
  });
});

// Fetch Order List from API
async function fetchOrders() {
  loading.value = true;
  try {
    const params = {
      page: pageIndex.value,
      size: pageSize.value
    };
    if (filters.value.keyword) params.keyword = filters.value.keyword;
    if (filters.value.status !== null) params.status = filters.value.status;
    if (filters.value.orderType) params.orderType = filters.value.orderType;

    const response = await orderService.getOrders(params);
    orders.value = response.value ? response.value.content : (response.data ? response.data.content : []);
    totalPages.value = response.value ? response.value.totalPages : (response.data ? response.data.totalPages : 0);
    
      } catch (error) {
    console.error('Lỗi khi nạp danh sách đơn hàng:', error);
  } finally {
    loading.value = false;
  }
}

function viewCustomerDetails(keyword) {
  if (!keyword) return;
  router.push('/admin/customers?keyword=' + keyword);
}

function viewVoucherDetails(code) {
  if (!code) return;
  router.push('/admin/vouchers?keyword=' + code);
}

function printInvoice() {
  const printContent = document.getElementById('print-area').innerHTML;
  const printWindow = window.open('', '_blank', 'width=800,height=600');
  printWindow.document.write(`
    <html>
      <head>
        <title>In Hóa Đơn - ShoesShop</title>
        <style>
          body {
            font-family: 'Courier New', Courier, monospace;
            padding: 20px;
            color: #000;
            background-color: #fff;
            font-size: 14px;
          }
          .receipt-container {
            max-width: 400px;
            margin: 0 auto;
          }
          .receipt-header {
            text-align: center;
            margin-bottom: 20px;
          }
          .receipt-shop-name {
            font-size: 20px;
            font-weight: 800;
            margin: 0;
          }
          .receipt-shop-addr, .receipt-shop-phone {
            font-size: 12px;
            margin: 4px 0;
            color: #333;
          }
          .receipt-title {
            font-size: 16px;
            font-weight: 700;
            margin: 15px 0 5px;
            letter-spacing: 1px;
          }
          .receipt-meta {
            font-size: 12px;
            margin: 2px 0;
            color: #444;
          }
          .receipt-divider {
            border-top: 1px dashed #000;
            margin: 15px 0;
          }
          .receipt-info-section {
            font-size: 12px;
            margin-bottom: 15px;
          }
          .receipt-info-row {
            display: flex;
            justify-content: space-between;
            margin: 4px 0;
          }
          .receipt-lbl {
            font-weight: bold;
          }
          .receipt-items-table {
            width: 100%;
            border-collapse: collapse;
            font-size: 12px;
            margin: 15px 0;
          }
          .receipt-items-table th {
            border-bottom: 1px solid #000;
            padding: 5px 0;
            text-align: left;
          }
          .receipt-items-table td {
            padding: 6px 0;
          }
          .receipt-item-name {
            font-weight: bold;
          }
          .receipt-item-meta {
            font-size: 10px;
            color: #555;
          }
          .text-center { text-align: center; }
          .text-right { text-align: right; }
          .font-bold { font-weight: bold; }
          .text-xs { font-size: 10px; }
          .text-lg { font-size: 16px; }
          .receipt-summary-block {
            font-size: 13px;
            margin: 15px 0;
          }
          .receipt-sum-row {
            display: flex;
            justify-content: space-between;
            margin: 4px 0;
          }
          .receipt-sum-row.text-red {
            color: #d32f2f;
            font-weight: bold;
          }
          .receipt-sum-row.text-blue {
            color: #1e3a8a;
            font-weight: bold;
          }
          .receipt-sum-row.highlight {
            border-top: 1px solid #000;
            padding-top: 8px;
            font-size: 15px;
          }
          .receipt-footer {
            text-align: center;
            font-size: 12px;
            margin-top: 30px;
            color: #333;
          }
        </style>
      </head>
      <body onload="window.print(); window.close();">
        <div class="receipt-container">
          ${printContent}
        </div>
      </body>
    </html>
  `);
  printWindow.document.close();
}

// Handle debounced search input
function handleSearch() {
  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    pageIndex.value = 0;
    fetchOrders();
  }, 400);
}

function goToPage(pIdx) {
  pageIndex.value = pIdx;
  fetchOrders();
}

// Detail Modal Handling
async function openDetailModal(order) {
  try {
    const response = await orderService.getOrder(order.id);
    selectedOrder.value = response.value ? response.value : (response.data ? response.data : order);
    showModal.value = true;
  } catch (error) {
    console.error('Lỗi nạp chi tiết đơn hàng:', error);
    alert('Không thể mở thông tin chi tiết đơn hàng.');
  }
}

function closeModal() {
  showModal.value = false;
  selectedOrder.value = {};
}

function viewInvoice(code) {
  if (!code) return;
  closeModal();
  router.push('/admin/invoices?keyword=' + code);
}

// Update Order status
async function updateStatus(newStatus) {
  const statusTexts = {
    1: 'Xác nhận đơn hàng (Chờ giao)',
    2: 'Giao hàng (Đang giao)',
    3: 'Hoàn thành đơn hàng (Đã giao)',
    4: 'Hủy đơn hàng'
  };
  const txt = statusTexts[newStatus] || 'Cập nhật trạng thái';
  if (newStatus !== 4 && !confirm(`Bạn có chắc chắn muốn thực hiện hành động: "${txt}"?`)) {
    return;
  }
  
  try {
    const response = await orderService.updateOrderStatus(selectedOrder.value.id, { status: newStatus });
    selectedOrder.value = response.value ? response.value : (response.data ? response.data : selectedOrder.value);
    
    if (adminDataBcChannel) {
      adminDataBcChannel.postMessage({ type: 'ORDER_UPDATED' });
    }
    
    alert('Cập nhật trạng thái đơn hàng thành công!');
    // Refresh lists
    fetchOrders();
  } catch (error) {
    console.error('Lỗi khi cập nhật trạng thái đơn hàng:', error);
    alert('Cập nhật trạng thái không thành công.');
  }
}

async function cancelOrder() {
  if (confirm('Bạn có chắc chắn muốn HỦY đơn hàng này không? Tất cả sản phẩm chi tiết của đơn hàng sẽ được tự động cộng trả lại tồn kho.')) {
    await updateStatus(4);
  }
}

// Life cycle display status
function getStatusText(status) {
  switch (status) {
    case 0: return 'Chờ xác nhận';
    case 1: return 'Chờ giao hàng';
    case 2: return 'Đang giao';
    case 3: return 'Đã giao';
    case 4: return 'Đã hủy';
    default: return 'Không rõ';
  }
}

function getStatusClass(status) {
  switch (status) {
    case 0: return 'pending';
    case 1: return 'confirmed';
    case 2: return 'shipping';
    case 3: return 'completed';
    case 4: return 'cancelled';
    default: return '';
  }
}

import { formatPrice, formatDateTime } from '../utils/format';

function getOrderOriginalTotal(order) {
  if (!order || !order.orderDetails) return 0;
  return order.orderDetails.reduce((sum, item) => sum + (item.giaNiemYet || item.unitPrice) * item.quantity, 0);
}

function getOrderCampaignDiscount(order) {
  if (!order || !order.orderDetails) return 0;
  return order.orderDetails.reduce((sum, item) => sum + (Math.max(0, (item.giaNiemYet || item.unitPrice) - item.unitPrice)) * item.quantity, 0);
}

function getOrderVoucherDiscount(order) {
  if (!order) return 0;
  if (!order.voucherCode) return 0;
  const subtotal = getOrderSubtotal(order);
  let disc = 0;
  if (order.voucherLoaiVoucher == 1) {
    disc = order.voucherGiaTriGiam;
  } else if (order.voucherLoaiVoucher == 0) {
    disc = subtotal * (order.voucherGiaTriGiam / 100);
  }
  const maxVoucherDisc = Math.max(0, (order.tienGiamGia || 0) - (order.tienGiamGiaThanhVien || 0));
  return Math.min(disc, maxVoucherDisc);
}

function getOrderManualDiscount(order) {
  if (!order) return 0;
  const totalGiam = order.tienGiamGia || 0;
  const memberGiam = order.tienGiamGiaThanhVien || 0;
  const voucherGiam = getOrderVoucherDiscount(order);
  return Math.max(0, totalGiam - memberGiam - voucherGiam);
}

function getOrderSubtotal(order) {
  if (!order) return 0;
  if (order.orderDetails && order.orderDetails.length > 0) {
    return order.orderDetails.reduce((sum, item) => sum + (item.subTotal || (item.unitPrice * item.quantity)), 0);
  }
  return (order.totalAmount || 0) + (order.tienGiamGia || 0);
}

function getMemberRankPercent(rank) {
  if (!rank) return '';
  const r = rank.toUpperCase();
  if (r === 'SILVER') return 'Giảm 2%';
  if (r === 'GOLD') return 'Giảm 5%';
  if (r === 'DIAMOND') return 'Giảm 10%';
  return '';
}

function extractShippingFee(deliveryAddress) {
  if (!deliveryAddress) return 0;
  const match = deliveryAddress.match(/Phí:\s*(\d+)đ/);
  return match ? parseInt(match[1]) : 0;
}
</script>

<style scoped>
.admin-orders-page {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.text-red {
  color: #dc3545;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  font-size: 1.8rem;
  font-weight: 700;
  color: #0f172a;
  letter-spacing: -0.5px;
}

.page-subtitle {
  font-size: 0.9rem;
  color: #64748b;
}

/* Stats Cards Grid Layout */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 1.25rem;
}

@media (max-width: 992px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 640px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}

.stat-card {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 1.25rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 6px -1px rgba(15, 23, 42, 0.02);
  transition: transform 0.2s, border-color 0.2s, box-shadow 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
  border-color: rgba(37, 99, 235, 0.25);
  box-shadow: 0 10px 15px -3px rgba(15, 23, 42, 0.05);
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

.stat-label {
  font-size: 0.78rem;
  font-weight: 700;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.stat-value {
  font-size: 1.5rem;
  font-weight: 800;
  color: #0f172a;
}

.text-success { color: #10b981 !important; }
.text-danger { color: #ef4444 !important; }
.text-indigo { color: #2563eb !important; }
.text-warning { color: #f59e0b !important; }

.stat-icon-wrapper {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
}

.stat-icon-wrapper.blue { background-color: rgba(37, 99, 235, 0.08); color: #2563eb; }
.stat-icon-wrapper.indigo { background-color: rgba(99, 102, 241, 0.08); color: #6366f1; }
.stat-icon-wrapper.yellow { background-color: rgba(245, 158, 11, 0.08); color: #f59e0b; }
.stat-icon-wrapper.green { background-color: rgba(16, 185, 129, 0.08); color: #10b981; }
.stat-icon-wrapper.red { background-color: rgba(239, 68, 68, 0.08); color: #ef4444; }

/* Filter Card Panel */
.filter-card {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 1rem 1.25rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1.5rem;
  box-shadow: 0 2px 4px rgba(15, 23, 42, 0.01);
}

@media (max-width: 768px) {
  .filter-card {
    flex-direction: column;
    align-items: stretch;
  }
}

.search-box {
  position: relative;
  flex-grow: 1;
  max-width: 400px;
}

.search-icon-inline {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #94a3b8;
}

.filter-input-search {
  width: 100%;
  padding: 0.55rem 1rem 0.55rem 2.2rem;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  font-size: 0.88rem;
  outline: none;
  background-color: #f8fafc;
  transition: all 0.2s;
}

.filter-input-search:focus {
  border-color: #2563eb;
  background-color: #ffffff;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.filter-actions {
  display: flex;
  gap: 1rem;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.filter-label {
  font-size: 0.85rem;
  font-weight: 600;
  color: #475569;
}

.filter-select {
  padding: 0.5rem 1rem;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  font-size: 0.85rem;
  outline: none;
  background-color: #ffffff;
  cursor: pointer;
  transition: border-color 0.2s;
}

.filter-select:focus {
  border-color: #2563eb;
}

/* Orders Table Panel styling */
.orders-panel {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 6px -1px rgba(15, 23, 42, 0.02);
}

.loading-state {
  text-align: center;
  padding: 4rem 2rem;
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

.table-wrapper {
  overflow-x: auto;
}

.orders-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.88rem;
}

.orders-table th, .orders-table td {
  padding: 1rem 1.25rem;
  text-align: left;
  border-bottom: 1px solid #f1f5f9;
}

.orders-table th {
  background-color: #f8fafc;
  color: #475569;
  font-weight: 700;
  font-size: 0.72rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  border-bottom: 1px solid #e2e8f0;
}

.col-code { width: 140px; }
.col-code-val { font-weight: 800; color: #0f172a; font-family: monospace; font-size: 0.95rem; }
.col-actions { width: 100px; text-align: right; }
.col-actions-cell { text-align: right; }

.customer-info-cell {
  display: flex;
  flex-direction: column;
}

.cust-name {
  font-size: 0.88rem;
}

.cust-username {
  font-size: 0.75rem;
}

.text-dark { color: #0f172a; }
.font-bold { font-weight: 600; }
.text-muted { color: #64748b; }

/* Status Badges */
.status-badge-inline {
  font-size: 0.7rem;
  font-weight: 700;
  padding: 0.2rem 0.55rem;
  border-radius: 50px;
  text-transform: uppercase;
  display: inline-block;
  letter-spacing: 0.3px;
}

.status-badge-inline.pending {
  background-color: rgba(37, 99, 235, 0.08);
  color: #2563eb;
}

.status-badge-inline.confirmed {
  background-color: rgba(6, 182, 212, 0.08);
  color: #06b6d4;
}

.status-badge-inline.shipping {
  background-color: rgba(245, 158, 11, 0.08);
  color: #f59e0b;
}

.status-badge-inline.completed {
  background-color: rgba(16, 185, 129, 0.08);
  color: #10b981;
}

.status-badge-inline.cancelled {
  background-color: rgba(239, 68, 68, 0.08);
  color: #ef4444;
}

.empty-row {
  text-align: center;
  padding: 3rem !important;
  color: #94a3b8;
}

.btn-action {
  padding: 0.4rem 0.75rem;
  border-radius: 8px;
  font-size: 0.78rem;
  font-weight: 600;
  transition: all 0.2s;
  cursor: pointer;
  border: none;
}

.btn-action.edit {
  background-color: rgba(37, 99, 235, 0.08);
  color: #2563eb;
}

.btn-action.edit:hover {
  background-color: #2563eb;
  color: white;
}

/* Pagination Control */
.pagination {
  padding: 1rem 1.25rem;
  border-top: 1px solid #f1f5f9;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 1rem;
}

.pagination-btn {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  color: #475569;
  padding: 0.4rem 0.85rem;
  border-radius: 8px;
  font-size: 0.8rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.pagination-btn:hover:not(:disabled) {
  background-color: #f8fafc;
  color: #0f172a;
}

.pagination-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination-info {
  font-size: 0.82rem;
  color: #64748b;
  font-weight: 550;
}

/* Modal Styling */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(15, 23, 42, 0.35);
  backdrop-filter: blur(5px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.22s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.modal-card {
  background-color: #ffffff;
  border-radius: 18px;
  width: 100%;
  max-width: 550px;
  box-shadow: 0 20px 25px -5px rgba(0,0,0,0.06), 0 10px 10px -5px rgba(0,0,0,0.02);
  overflow: hidden;
  animation: scaleIn 0.22s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.modal-large {
  max-width: 900px !important;
}

@keyframes scaleIn {
  from { transform: scale(0.96); opacity: 0; }
  to { transform: scale(1); opacity: 1; }
}

.modal-header {
  padding: 1.25rem 1.75rem;
  border-bottom: 1px solid #f1f5f9;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #f8fafc;
}

.modal-header h3 {
  font-size: 1.1rem;
  font-weight: 700;
  color: #0f172a;
  margin: 0;
  letter-spacing: -0.3px;
}

.close-modal-btn {
  background: transparent;
  font-size: 1.5rem;
  color: #94a3b8;
  font-weight: bold;
  border: none;
  cursor: pointer;
  transition: color 0.15s;
}

.close-modal-btn:hover {
  color: #475569;
}

.modal-body {
  padding: 1.75rem;
  max-height: 480px;
  overflow-y: auto;
}

/* Order detail specific layouts */
.order-details-grid {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 1.5rem;
}

@media (max-width: 768px) {
  .order-details-grid {
    grid-template-columns: 1fr;
  }
}

.details-left {
  border-right: 1px solid #f1f5f9;
  padding-right: 1.5rem;
}

@media (max-width: 768px) {
  .details-left {
    border-right: none;
    padding-right: 0;
  }
}

.details-section-title {
  font-size: 0.88rem;
  font-weight: 700;
  color: #475569;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin: 0 0 0.85rem 0;
  border-left: 3px solid #2563eb;
  padding-left: 0.5rem;
}

.items-margin {
  margin-top: 1.5rem;
}

.info-block {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  background-color: #f8fafc;
  padding: 1rem;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
}

.info-row {
  font-size: 0.85rem;
  color: #334155;
}

.info-lbl {
  font-weight: 700;
  color: #64748b;
  margin-right: 0.4rem;
}

/* Items Table */
.items-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.82rem;
  border: 1px solid #f1f5f9;
  border-radius: 8px;
  overflow: hidden;
}

.items-table th {
  background-color: #f8fafc;
  color: #475569;
  font-weight: 700;
  padding: 0.55rem 0.75rem;
  text-align: left;
  border-bottom: 1px solid #e2e8f0;
}

.items-table td {
  padding: 0.75rem;
  border-bottom: 1px solid #f1f5f9;
  color: #334155;
}

.item-name-variant {
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
}

.text-xs { font-size: 0.72rem; }
.text-lg { font-size: 1.15rem; }
.text-center { text-align: center; }
.text-right { text-align: right; }

.items-table tfoot td {
  padding: 1.25rem 0.75rem 0.75rem 0.75rem;
  border-bottom: none;
}

/* Timeline details on right panel */
.status-timeline {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  padding: 0.5rem;
}

.timeline-step {
  display: flex;
  gap: 0.85rem;
  opacity: 0.45;
  transition: all 0.22s ease;
}

.timeline-step.active {
  opacity: 1;
}

.step-icon {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background-color: #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.75rem;
  font-weight: bold;
  flex-shrink: 0;
  border: 2px solid transparent;
}

.timeline-step.active .step-icon {
  background-color: rgba(37, 99, 235, 0.08);
  color: #2563eb;
  border-color: rgba(37, 99, 235, 0.2);
}

.timeline-step.current .step-icon {
  background-color: #2563eb;
  color: white;
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.2);
}

.timeline-step.cancelled.active .step-icon {
  background-color: rgba(239, 68, 68, 0.08);
  color: #ef4444;
  border-color: rgba(239, 68, 68, 0.2);
}

.step-content {
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
}

.step-title {
  font-size: 0.85rem;
  font-weight: 700;
  color: #0f172a;
}

.step-desc {
  font-size: 0.75rem;
  color: #64748b;
}

/* Status Update Button stack */
.status-actions-box {
  margin-top: 1.5rem;
  background-color: #fffbeb;
  border: 1px dashed #f59e0b;
  padding: 1rem;
  border-radius: 12px;
}

.action-buttons-stack {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.btn-status-action {
  width: 100%;
  padding: 0.6rem;
  border-radius: 8px;
  font-size: 0.82rem;
  font-weight: 700;
  cursor: pointer;
  border: none;
  transition: all 0.2s;
}

.btn-confirm {
  background-color: #06b6d4;
  color: white;
}
.btn-confirm:hover { background-color: #0891b2; }

.btn-shipping {
  background-color: #f59e0b;
  color: white;
}
.btn-shipping:hover { background-color: #d97706; }

.btn-completed {
  background-color: #10b981;
  color: white;
}
.btn-completed:hover { background-color: #059669; }

.btn-cancel-order {
  background-color: rgba(239, 68, 68, 0.08);
  color: #ef4444;
  margin-top: 0.25rem;
}
.btn-cancel-order:hover {
  background-color: #ef4444;
  color: white;
}

/* Modal Footer */
.modal-footer {
  padding: 1rem 1.75rem;
  border-top: 1px solid #f1f5f9;
  display: flex;
  justify-content: flex-end;
  background-color: #f8fafc;
}

.btn-modal-cancel {
  background-color: #e2e8f0;
  color: #475569;
  padding: 0.55rem 1.25rem;
  font-weight: 600;
  border-radius: 10px;
  font-size: 0.85rem;
  border: none;
  cursor: pointer;
  transition: background-color 0.2s;
}

.btn-modal-cancel:hover {
  background-color: #cbd5e1;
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

.clickable-customer {
  cursor: pointer;
  transition: color 0.15s;
}
.clickable-customer:hover .cust-name {
  color: #2563eb;
  text-decoration: underline;
}

.clickable-badge {
  cursor: pointer;
  transition: all 0.15s;
}
.clickable-badge:hover {
  transform: scale(1.05);
  box-shadow: 0 2px 4px rgba(220, 53, 69, 0.15);
}

.btn-modal-submit {
  background-color: var(--accent-color);
  color: #ffffff;
  border: 1px solid var(--accent-color);
  padding: 0.55rem 1.2rem;
  border-radius: 10px;
  font-weight: 600;
  font-size: 0.85rem;
  cursor: pointer;
  transition: background-color 0.2s, border-color 0.2s;
}
.btn-modal-submit:hover {
  background-color: var(--accent-hover);
  border-color: var(--accent-hover);
}

/* 6-columns Stats Grid */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr) !important;
  gap: 1.25rem;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr) !important;
  }
}

@media (max-width: 640px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr) !important;
  }
}

.stat-icon-wrapper.cyan {
  background-color: rgba(6, 182, 212, 0.08);
  color: #06b6d4;
}
.text-cyan {
  color: #06b6d4 !important;
}
</style>
