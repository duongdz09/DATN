<template>
  <AdminLayout>
    <div class="admin-invoices-page">
      <!-- Page Header -->
      <div class="page-header">
        <div>
          <h1 class="page-title">Quản lý Hóa Đơn</h1>
          <p class="page-subtitle">Tra cứu, xem chi tiết và in ấn chứng từ thanh toán bán lẻ tại quầy hoặc giao hàng trực tuyến thành công.</p>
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
            placeholder="Tìm theo mã hóa đơn, tên khách hàng, SĐT..." 
            class="filter-input-search"
          />
        </div>
        
        <div class="filter-actions">
          <div class="filter-group">
            <label class="filter-label">Nguồn bán:</label>
            <select v-model="filters.channel" @change="fetchInvoices" class="filter-select">
              <option value="all">Tất cả nguồn</option>
              <option value="pos">Bán lẻ tại quầy</option>
              <option value="web">Đặt trực tuyến</option>
            </select>
          </div>

          <div class="filter-group">
            <label class="filter-label">Thanh toán:</label>
            <select v-model="filters.paymentMethod" @change="fetchInvoices" class="filter-select">
              <option value="all">Tất cả phương thức</option>
              <option value="Tiền mặt">Tiền mặt</option>
              <option value="Chuyển khoản">Chuyển khoản</option>
              <option value="COD">COD (Giao hàng thu tiền)</option>
              <option value="PayPal">PayPal</option>
            </select>
          </div>
        </div>
      </div>

      <!-- Invoices Table List -->
      <div class="invoices-panel">
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải danh sách hóa đơn...</p>
        </div>
        
        <div v-else class="table-wrapper">
          <table class="invoices-table">
            <thead>
              <tr>
                <th class="col-code">MÃ HÓA ĐƠN</th>
                <th>KHÁCH HÀNG</th>
                <th>SỐ ĐIỆN THOẠI</th>
                <th>NGUỒN BÁN</th>
                <th>THANH TOÁN</th>
                <th>NGÀY TẠO</th>
                <th class="text-right">TỔNG TIỀN</th>
                <th class="col-actions">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="inv in invoices" :key="inv.id">
                <td class="col-code-val">
                  <span class="code-link clickable-badge" @click="viewOrderDetails(inv.orderCode)" style="cursor: pointer; color: #2563eb; text-decoration: underline;">
                    #{{ inv.orderCode }}
                  </span>
                </td>
                <td>
                  <div class="customer-info-cell clickable-customer" @click="viewCustomerDetails(inv.customerPhone || inv.customerName)">
                    <div class="cust-name font-bold text-dark">{{ inv.customerName }}</div>
                    <div class="cust-username text-muted">@{{ inv.customerUsername || 'Khách lẻ' }}</div>
                  </div>
                </td>
                <td>{{ inv.customerPhone || 'Không có' }}</td>
                <td>
                  <span :class="['channel-badge', inv.orderCode.startsWith('HD-POS-') ? 'pos' : 'web']">
                    {{ inv.orderCode.startsWith('HD-POS-') ? 'Quầy POS' : 'Website' }}
                  </span>
                </td>
                <td>{{ inv.paymentMethod }}</td>
                <td class="text-muted">{{ formatDateTime(inv.createdDate) }}</td>
                <td class="text-right font-bold text-dark">{{ formatPrice(inv.totalAmount) }}</td>
                <td class="col-actions-cell">
                  <button @click="openInvoiceModal(inv)" class="btn-action view" title="Xem chi tiết hóa đơn">👁️</button>
                  <button @click="printInvoiceDirect(inv)" class="btn-action print" title="In hóa đơn">🖨️</button>
                </td>
              </tr>
              <tr v-if="invoices.length === 0">
                <td colspan="8" class="empty-row">Không tìm thấy hóa đơn nào khớp với bộ lọc của bạn.</td>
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

      <!-- Invoice Details & Print Modal -->
      <div class="modal-overlay" v-if="showModal" @click.self="closeModal">
        <div class="modal-card">
          <div class="modal-header">
            <h3>Chi tiết Hóa Đơn #{{ selectedInvoice.orderCode }}</h3>
            <button class="close-modal-btn" @click="closeModal">&times;</button>
          </div>
          
          <div class="modal-body" id="print-area">
            <div class="receipt-container">
              <div class="receipt-header">
                <h2 class="receipt-shop-name">SHOESSOP ADMIN</h2>
                <p class="receipt-shop-addr">Tầng 5, Tòa nhà Titanium, Cầu Giấy, Hà Nội</p>
                <p class="receipt-shop-phone">Hotline: 1900.6868</p>
                <div class="receipt-divider"></div>
                <h3 class="receipt-title">HÓA ĐƠN THANH TOÁN</h3>
                <p class="receipt-meta">Mã HĐ: {{ selectedInvoice.orderCode }}</p>
                <p class="receipt-meta">Ngày mua: {{ formatDateTime(selectedInvoice.createdDate) }}</p>
              </div>

              <div class="receipt-info-section">
                <div class="receipt-info-row">
                  <span class="receipt-lbl">Khách hàng:</span>
                  <span class="receipt-val">{{ selectedInvoice.customerName }}</span>
                </div>
                <div class="receipt-info-row" v-if="selectedInvoice.customerPhone">
                  <span class="receipt-lbl">Số điện thoại:</span>
                  <span class="receipt-val">{{ selectedInvoice.customerPhone }}</span>
                </div>
                <div class="receipt-info-row">
                  <span class="receipt-lbl">Thu ngân:</span>
                  <span class="receipt-val">{{ selectedInvoice.staffName || 'Hệ thống' }}</span>
                </div>
                <div class="receipt-info-row">
                  <span class="receipt-lbl">Hình thức:</span>
                  <span class="receipt-val">{{ selectedInvoice.paymentMethod }}</span>
                </div>
                <div class="receipt-info-row" v-if="selectedInvoice.deliveryAddress && !selectedInvoice.orderCode.startsWith('HD-POS-')">
                  <span class="receipt-lbl">Địa chỉ:</span>
                  <span class="receipt-val text-xs">{{ selectedInvoice.deliveryAddress }}</span>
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
                  <tr v-for="item in selectedInvoice.orderDetails" :key="item.id">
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
                  <span>{{ formatPrice(getInvoiceOriginalTotal(selectedInvoice)) }}</span>
                </div>
                
                <div class="receipt-sum-row text-red">
                  <span>2. Giảm KM sản phẩm:</span>
                  <span>- {{ formatPrice(getInvoiceCampaignDiscount(selectedInvoice)) }}</span>
                </div>

                <div class="receipt-sum-row font-bold" style="border-top: 1px dashed #ddd; border-bottom: 1px dashed #ddd; padding: 4px 0;">
                  <span>3. Tạm tính (Giá bán):</span>
                  <span>{{ formatPrice(getInvoiceSubtotal(selectedInvoice)) }}</span>
                </div>

                <div class="receipt-sum-row text-red">
                  <span>
                    4. Giảm thành viên
                    <strong class="text-xs font-bold" style="background-color: #e0f2fe; color: #0369a1; padding: 0.1rem 0.3rem; border-radius: 3px; margin-left: 0.25rem;" v-if="selectedInvoice.hangThanhVien">
                      {{ selectedInvoice.hangThanhVien }}
                    </strong>:
                  </span>
                  <span>- {{ formatPrice(selectedInvoice.tienGiamGiaThanhVien || 0) }}</span>
                </div>

                <div class="receipt-sum-row text-red">
                  <span>
                    5. Giảm Voucher
                    <span class="voucher-code-badge clickable-badge" v-if="selectedInvoice.voucherCode" @click="viewVoucherDetails(selectedInvoice.voucherCode)" style="background-color: #fee2e2; color: #ef4444; padding: 0.1rem 0.3rem; border-radius: 3px; margin-left: 0.25rem;">
                      {{ selectedInvoice.voucherCode }}
                    </span>:
                  </span>
                  <span>- {{ formatPrice(getInvoiceVoucherDiscount(selectedInvoice)) }}</span>
                </div>

                <div class="receipt-sum-row text-red">
                  <span>6. Giảm giá thủ công:</span>
                  <span>- {{ formatPrice(getInvoiceManualDiscount(selectedInvoice)) }}</span>
                </div>

                <div class="receipt-sum-row highlight" style="border-top: 2px solid #333; padding-top: 8px; margin-top: 6px;">
                  <span class="font-bold text-base">7. Khách phải trả (Thực tế):</span>
                  <span class="font-bold text-xl" style="color: var(--accent-color);">{{ formatPrice(selectedInvoice.totalAmount) }}</span>
                </div>
              </div>

              <div class="receipt-footer">
                <p>Cảm ơn Quý khách đã mua hàng!</p>
                <p>Hẹn gặp lại quý khách.</p>
              </div>
            </div>
          </div>
          
          <div class="modal-footer print-hide">
            <button type="button" class="btn-modal-cancel" @click="closeModal">Đóng</button>
            <button type="button" class="btn-modal-submit" @click="printInvoice">In biên lai 🖨️</button>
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
import { useAuthStore } from '../stores/auth';

const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();

const invoices = ref([]);
const totalPages = ref(0);
const pageIndex = ref(0);
const pageSize = ref(10);
const loading = ref(true);
const showModal = ref(false);
const selectedInvoice = ref({});

const stats = ref({
  totalRevenue: 0,
  totalCount: 0,
  posCount: 0,
  webCount: 0
});

const filters = ref({
  keyword: '',
  channel: 'all', // all, pos, web
  paymentMethod: 'all'
});

let searchTimeout = null;
let adminDataBcChannel = null;

onMounted(() => {
  try {
    adminDataBcChannel = new BroadcastChannel('admin_data_channel');
    adminDataBcChannel.onmessage = async (event) => {
      if (event.data.type === 'ORDER_UPDATED' || event.data.type === 'INVOICE_UPDATED' || event.data.type === 'CUSTOMER_UPDATED') {
        console.log('[Invoices] Data changed broadcast received. Refreshing...');
        await fetchInvoices();
      }
    };
  } catch (err) {
    console.error('Lỗi khi thiết lập BroadcastChannel cho Admin Invoices:', err);
  }

  if (route.query.keyword) {
    filters.value.keyword = route.query.keyword;
  }
  fetchInvoices();
});

onBeforeUnmount(() => {
  if (adminDataBcChannel) {
    adminDataBcChannel.close();
  }
});

watch(() => route.query.keyword, (newVal) => {
  filters.value.keyword = newVal || '';
  pageIndex.value = 0;
  fetchInvoices();
});

// Fetch Invoices List from Backend API
async function fetchInvoices() {
  loading.value = true;
  try {
    const params = {
      page: pageIndex.value,
      size: pageSize.value,
      status: 3 // Only completed invoices
    };
    
    // Set orderType based on sales channel
    if (filters.value.channel === 'pos') {
      params.orderType = 'POS';
      delete params.status; 
    } else if (filters.value.channel === 'web') {
      params.orderType = 'WEB';
      params.status = 3; 
    }

    if (filters.value.keyword) params.keyword = filters.value.keyword;
    if (filters.value.paymentMethod !== 'all') params.paymentMethod = filters.value.paymentMethod;

    const response = await orderService.getOrders(params);
    invoices.value = response.value ? response.value.content : (response.data ? response.data.content : []);
    totalPages.value = response.value ? response.value.totalPages : (response.data ? response.data.totalPages : 0);
    
      } catch (error) {
    console.error('Lỗi khi nạp danh sách hóa đơn:', error);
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

function viewOrderDetails(code) {
  if (!code) return;
  router.push(`/admin/orders?keyword=${code}&orderCode=${code}`);
}

// Handle debounced search input
function handleSearch() {
  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    pageIndex.value = 0;
    fetchInvoices();
  }, 400);
}

function goToPage(pIdx) {
  pageIndex.value = pIdx;
  fetchInvoices();
}

// Open Invoice detail modal
async function openInvoiceModal(invoice) {
  try {
    const response = await orderService.getOrder(invoice.id);
    selectedInvoice.value = response.value ? response.value : (response.data ? response.data : invoice);
    showModal.value = true;
  } catch (error) {
    console.error('Lỗi nạp chi tiết hóa đơn:', error);
    alert('Không thể mở thông tin chi tiết hóa đơn.');
  }
}

function closeModal() {
  showModal.value = false;
  selectedInvoice.value = {};
}

// Direct print helper
async function printInvoiceDirect(invoice) {
  await openInvoiceModal(invoice);
  // Give time for DOM rendering
  setTimeout(() => {
    printInvoice();
  }, 300);
}

// Open printer layout dialog
function printInvoice() {
  const printContent = document.getElementById('print-area').innerHTML;
  const originalContent = document.body.innerHTML;
  
  // Custom print styling header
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

import { formatPrice, formatDateTime } from '../utils/format';

function getInvoiceOriginalTotal(inv) {
  if (!inv || !inv.orderDetails) return 0;
  return inv.orderDetails.reduce((sum, item) => sum + (item.giaNiemYet || item.unitPrice) * item.quantity, 0);
}

function getInvoiceCampaignDiscount(inv) {
  if (!inv || !inv.orderDetails) return 0;
  return inv.orderDetails.reduce((sum, item) => sum + (Math.max(0, (item.giaNiemYet || item.unitPrice) - item.unitPrice)) * item.quantity, 0);
}

function getInvoiceVoucherDiscount(inv) {
  if (!inv) return 0;
  if (!inv.voucherCode) return 0;
  const subtotal = getInvoiceSubtotal(inv);
  let disc = 0;
  if (inv.voucherLoaiVoucher == 1) {
    disc = inv.voucherGiaTriGiam;
  } else if (inv.voucherLoaiVoucher == 0) {
    disc = subtotal * (inv.voucherGiaTriGiam / 100);
  }
  const maxVoucherDisc = Math.max(0, (inv.tienGiamGia || 0) - (inv.tienGiamGiaThanhVien || 0));
  return Math.min(disc, maxVoucherDisc);
}

function getInvoiceManualDiscount(inv) {
  if (!inv) return 0;
  const totalGiam = inv.tienGiamGia || 0;
  const memberGiam = inv.tienGiamGiaThanhVien || 0;
  const voucherGiam = getInvoiceVoucherDiscount(inv);
  return Math.max(0, totalGiam - memberGiam - voucherGiam);
}

function getInvoiceSubtotal(inv) {
  if (!inv) return 0;
  if (inv.orderDetails && inv.orderDetails.length > 0) {
    return inv.orderDetails.reduce((sum, item) => sum + (item.subTotal || (item.unitPrice * item.quantity)), 0);
  }
  return (inv.totalAmount || 0) + (inv.tienGiamGia || 0);
}

function getMemberRankPercent(rank) {
  if (!rank) return '';
  const r = rank.toUpperCase();
  if (r === 'SILVER') return 'Giảm 2%';
  if (r === 'GOLD') return 'Giảm 5%';
  if (r === 'DIAMOND') return 'Giảm 10%';
  return '';
}
</script>

<style scoped>
.admin-invoices-page {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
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
  grid-template-columns: repeat(4, 1fr);
  gap: 1.25rem;
}

@media (max-width: 992px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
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
.stat-icon-wrapper.green { background-color: rgba(16, 185, 129, 0.08); color: #10b981; }
.stat-icon-wrapper.yellow { background-color: rgba(245, 158, 11, 0.08); color: #f59e0b; }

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

/* Invoices Panel */
.invoices-panel {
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

.invoices-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.88rem;
}

.invoices-table th, .invoices-table td {
  padding: 1rem 1.25rem;
  text-align: left;
  border-bottom: 1px solid #f1f5f9;
}

.invoices-table th {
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
.col-actions { width: 150px; text-align: right; }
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

.channel-badge {
  font-size: 0.7rem;
  font-weight: 700;
  padding: 0.2rem 0.5rem;
  border-radius: 6px;
}

.channel-badge.pos {
  background-color: rgba(16, 185, 129, 0.08);
  color: #10b981;
}

.channel-badge.web {
  background-color: rgba(37, 99, 235, 0.08);
  color: #2563eb;
}

.text-dark { color: #0f172a; }
.font-bold { font-weight: 600; }
.text-muted { color: #64748b; }

.empty-row {
  text-align: center;
  padding: 3rem !important;
  color: #94a3b8;
}

.btn-action {
  padding: 0.4rem 0.65rem;
  border-radius: 8px;
  font-size: 0.78rem;
  font-weight: 600;
  transition: all 0.2s;
  cursor: pointer;
  border: none;
  margin-left: 0.35rem;
}

.btn-action.view {
  background-color: rgba(37, 99, 235, 0.08);
  color: #2563eb;
}

.btn-action.view:hover {
  background-color: #2563eb;
  color: white;
}

.btn-action.print {
  background-color: rgba(16, 185, 129, 0.08);
  color: #10b981;
}

.btn-action.print:hover {
  background-color: #10b981;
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
  border-color: #cbd5e1;
}

.pagination-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination-info {
  font-size: 0.82rem;
  color: #64748b;
  font-weight: 500;
}

/* Modal Overlay & Modal Card */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(15, 23, 42, 0.3);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.2s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.modal-card {
  background-color: #ffffff;
  border-radius: 14px;
  width: 100%;
  max-width: 480px;
  box-shadow: 0 20px 25px -5px rgba(0,0,0,0.1), 0 10px 10px -5px rgba(0,0,0,0.04);
  overflow: hidden;
  animation: scaleIn 0.2s cubic-bezier(0.34, 1.56, 0.64, 1);
}

@keyframes scaleIn {
  from { transform: scale(0.95); opacity: 0; }
  to { transform: scale(1); opacity: 1; }
}

.modal-header {
  padding: 1.2rem 1.5rem;
  border-bottom: 1px solid #f1f5f9;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #f8fafc;
}

.modal-header h3 {
  font-size: 1rem;
  font-weight: 700;
  color: #0f172a;
}

.close-modal-btn {
  background: transparent;
  border: none;
  font-size: 1.5rem;
  color: #94a3b8;
  cursor: pointer;
  transition: color 0.15s;
}

.close-modal-btn:hover {
  color: #0f172a;
}

.modal-body {
  padding: 1.5rem;
  max-height: 70vh;
  overflow-y: auto;
}

.modal-footer {
  padding: 1rem 1.5rem;
  border-top: 1px solid #f1f5f9;
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  background-color: #f8fafc;
}

.btn-modal-cancel {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  color: #475569;
  padding: 0.55rem 1.2rem;
  border-radius: 10px;
  font-weight: 600;
  font-size: 0.85rem;
  cursor: pointer;
}

.btn-modal-cancel:hover {
  background-color: #f8fafc;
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
}

.btn-modal-submit:hover {
  background-color: var(--accent-hover);
  border-color: var(--accent-hover);
}

/* Receipt Styling */
.receipt-container {
  font-family: 'Courier New', Courier, monospace;
  color: #000;
}

.receipt-header {
  text-align: center;
  margin-bottom: 1.25rem;
}

.receipt-shop-name {
  font-size: 1.25rem;
  font-weight: 800;
  margin: 0;
  letter-spacing: -0.5px;
}

.receipt-shop-addr, .receipt-shop-phone {
  font-size: 0.75rem;
  margin: 2px 0;
  color: #475569;
}

.receipt-title {
  font-size: 1rem;
  font-weight: 700;
  margin: 10px 0 5px;
  letter-spacing: 0.5px;
}

.receipt-meta {
  font-size: 0.75rem;
  margin: 1px 0;
  color: #475569;
}

.receipt-divider {
  border-top: 1px dashed #cbd5e1;
  margin: 10px 0;
}

.receipt-info-section {
  font-size: 0.78rem;
  margin-bottom: 10px;
}

.receipt-info-row {
  display: flex;
  justify-content: space-between;
  margin: 3px 0;
}

.receipt-lbl {
  font-weight: bold;
  color: #475569;
}

.receipt-val {
  text-align: right;
  font-weight: 600;
  color: #0f172a;
}

.receipt-items-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.78rem;
  margin: 10px 0;
}

.receipt-items-table th {
  border-bottom: 1px solid #0f172a;
  padding: 4px 0;
  text-align: left;
  color: #475569;
}

.receipt-items-table td {
  padding: 5px 0;
  vertical-align: top;
}

.receipt-item-name {
  font-weight: bold;
  color: #0f172a;
}

.receipt-item-meta {
  font-size: 0.68rem;
  color: #64748b;
}

.receipt-summary-block {
  font-size: 0.8rem;
  margin: 10px 0;
}

.receipt-sum-row {
  display: flex;
  justify-content: space-between;
  margin: 3px 0;
}

.receipt-sum-row.text-red {
  color: #dc3545;
  font-weight: bold;
}

.receipt-sum-row.highlight {
  border-top: 1px solid #0f172a;
  padding-top: 6px;
  font-size: 0.9rem;
}

.receipt-footer {
  text-align: center;
  font-size: 0.75rem;
  margin-top: 20px;
  color: #64748b;
}

.clickable-customer {
  cursor: pointer;
  transition: color 0.15s;
}
.clickable-customer:hover .cust-name {
  color: var(--accent-color);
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
</style>
