<template>
  <AdminLayout>
    <div class="returns-container">
      <!-- Page Header -->
      <div class="page-header">
        <div class="header-info">
          <h1 class="page-title">Đổi / Trả hàng</h1>
          <p class="page-subtitle">Quản lý các yêu cầu đổi trả sản phẩm do sai lệch size hoặc lỗi sản xuất</p>
        </div>
        <button class="btn-primary-admin" @click="openCreateModal">
          <span class="btn-icon">➕</span> Tạo yêu cầu đổi trả
        </button>
      </div>

      <!-- Stats Grid -->
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon-wrapper return-all">🔄</div>
          <div class="stat-info">
            <span class="stat-label">Tổng yêu cầu</span>
            <span class="stat-value">{{ stats.total }}</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon-wrapper return-pending">⏳</div>
          <div class="stat-info">
            <span class="stat-label">Chờ xử lý</span>
            <span class="stat-value">{{ stats.pending }}</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon-wrapper return-completed">✅</div>
          <div class="stat-info">
            <span class="stat-label">Đã hoàn thành</span>
            <span class="stat-value">{{ stats.completed }}</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon-wrapper return-rejected">❌</div>
          <div class="stat-info">
            <span class="stat-label">Từ chối</span>
            <span class="stat-value">{{ stats.rejected }}</span>
          </div>
        </div>
      </div>

      <!-- Filter Card -->
      <div class="filter-card">
        <div class="search-box">
          <span class="search-icon">🔍</span>
          <input
            type="text"
            v-model="filters.keyword"
            placeholder="Tìm theo mã yêu cầu, mã hóa đơn, tên khách..."
            class="filter-input"
            @keyup.enter="handleSearch"
          />
        </div>
        <div class="filter-actions">
          <select v-model="filters.status" class="filter-select" @change="handleSearch">
            <option :value="null">Tất cả trạng thái</option>
            <option :value="0">Chờ xử lý</option>
            <option :value="1">Đang xử lý</option>
            <option :value="2">Đã hoàn thành</option>
            <option :value="3">Đã từ chối</option>
          </select>
          <button class="btn-secondary" @click="resetFilters">Làm mới</button>
        </div>
      </div>

      <!-- Returns Table Card -->
      <div class="table-card">
        <div class="table-responsive">
          <table class="data-table">
            <thead>
              <tr>
                <th>Mã yêu cầu</th>
                <th>Mã hóa đơn</th>
                <th>Khách hàng</th>
                <th>Sản phẩm gốc</th>
                <th>Kiểu yêu cầu</th>
                <th>Số tiền đổi/trả</th>
                <th>Ngày tạo</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="loading">
                <td colspan="9" class="text-center py-4">Đang tải dữ liệu...</td>
              </tr>
              <tr v-else-if="returns.length === 0">
                <td colspan="9" class="text-center py-4">Không tìm thấy yêu cầu đổi trả nào.</td>
              </tr>
              <tr v-for="item in returns" :key="item.id" v-else>
                <td class="font-semibold">{{ item.maYeuCau }}</td>
                <td>
                  <span class="order-code">{{ item.orderCode }}</span>
                </td>
                <td>
                  <div class="cust-info">
                    <span class="cust-name">{{ item.customerName }}</span>
                    <span class="cust-phone">{{ item.customerPhone }}</span>
                  </div>
                </td>
                <td>
                  <div class="product-info-cell">
                    <div class="prod-name">{{ item.productName }}</div>
                    <div class="prod-meta">
                      Size: <span class="badge-meta">{{ item.size }}</span> | 
                      Màu: <span class="badge-meta">{{ item.color }}</span> | 
                      SL: <span class="badge-meta">{{ item.quantity }}</span>
                    </div>
                  </div>
                </td>
                <td>
                  <span :class="['request-type-badge', item.requestType === 1 ? 'exchange' : 'return']">
                    {{ item.requestType === 1 ? '🔄 Đổi hàng' : '💵 Trả hàng' }}
                  </span>
                </td>
                <td class="font-semibold" :class="item.tienHoanTra >= 0 ? 'text-success' : 'text-danger'">
                  {{ formatPrice(item.tienHoanTra) }}
                  <div class="sub-price-fee" v-if="item.phiDoiTra > 0">
                    (Phí: {{ formatPrice(item.phiDoiTra) }})
                  </div>
                </td>
                <td class="text-muted">{{ formatDate(item.createdDate) }}</td>
                <td>
                  <span :class="['status-badge', getStatusClass(item.status)]">
                    {{ getStatusText(item.status) }}
                  </span>
                </td>
                <td>
                  <div class="table-actions">
                    <button class="btn-action view" title="Xem chi tiết" @click="openDetailModal(item)">
                      👁️
                    </button>
                    <button 
                      v-if="item.status === 0" 
                      class="btn-action delete" 
                      title="Xóa yêu cầu" 
                      @click="handleDelete(item.id)"
                    >
                      🗑️
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Pagination -->
        <div class="pagination-area" v-if="totalPages > 1">
          <button 
            class="btn-page" 
            :disabled="currentPage === 0"
            @click="changePage(currentPage - 1)"
          >
            ◀ Trước
          </button>
          <span class="page-indicator">Trang {{ currentPage + 1 }} / {{ totalPages }}</span>
          <button 
            class="btn-page" 
            :disabled="currentPage >= totalPages - 1"
            @click="changePage(currentPage + 1)"
          >
            Sau ▶
          </button>
        </div>
      </div>

      <!-- Modal: Tạo mới yêu cầu đổi trả -->
      <div v-if="showCreateModal" class="modal-backdrop">
        <div class="modal-card modal-large animate-slide-up">
          <div class="modal-header">
            <h3>Tạo mới yêu cầu đổi trả</h3>
            <button class="close-btn" @click="closeCreateModal">✕</button>
          </div>
          <div class="modal-body">
            <!-- Bước 1: Tìm hóa đơn -->
            <div class="form-section">
              <label class="form-label">Bước 1: Tìm hóa đơn đã hoàn thành</label>
              <div class="search-row">
                <input
                  type="text"
                  v-model="createForm.orderKeyword"
                  placeholder="Nhập mã hóa đơn cần đổi trả (Ví dụ: HD-POS-001)..."
                  class="form-control"
                  @keyup.enter="searchOrder"
                />
                <button class="btn-primary-admin" @click="searchOrder" :disabled="searchingOrder">
                  {{ searchingOrder ? 'Đang tìm...' : 'Tìm hóa đơn' }}
                </button>
              </div>
              <p class="help-text">Chỉ áp dụng với các hóa đơn trạng thái "Đã hoàn thành".</p>
            </div>

            <!-- Kết quả tìm kiếm hóa đơn -->
            <div v-if="foundOrder" class="order-result-box animate-fade-in">
              <div class="order-summary-row">
                <div>
                  <strong>Mã HĐ:</strong> <span class="order-code">{{ foundOrder.orderCode }}</span>
                </div>
                <div>
                  <strong>Khách hàng:</strong> {{ foundOrder.customerName }} ({{ foundOrder.customerPhone }})
                </div>
                <div>
                  <strong>Tổng tiền HĐ:</strong> {{ formatPrice(foundOrder.totalAmount) }}
                </div>
              </div>

              <!-- Bước 2: Chọn sản phẩm gốc cần đổi trả -->
              <div class="form-section mt-4">
                <label class="form-label">Bước 2: Chọn sản phẩm muốn đổi/trả</label>
                <div class="table-responsive select-table-wrapper">
                  <table class="select-table">
                    <thead>
                      <tr>
                        <th>Sản phẩm</th>
                        <th>Kích cỡ</th>
                        <th>Màu sắc</th>
                        <th>Mua</th>
                        <th>Đơn giá</th>
                        <th>Chọn đổi/trả</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr 
                        v-for="detail in foundOrder.orderDetails" 
                        :key="detail.id"
                        :class="{ selected: createForm.selectedOrderDetailId === detail.id }"
                        @click="selectOrderDetail(detail)"
                      >
                        <td>{{ detail.productName }}</td>
                        <td><span class="badge-meta">{{ detail.size }}</span></td>
                        <td>{{ detail.color }}</td>
                        <td>{{ detail.quantity }} đôi</td>
                        <td>{{ formatPrice(detail.unitPrice) }}</td>
                        <td class="text-center">
                          <input 
                            type="radio" 
                            name="selectedDetail" 
                            :value="detail.id" 
                            v-model="createForm.selectedOrderDetailId"
                          />
                        </td>
                      </tr>
                    </tbody>
                  </table>
                </div>
              </div>

              <!-- Bước 3: Cấu hình đổi trả -->
              <div v-if="selectedDetailObj" class="form-section mt-4 border-top pt-3 animate-fade-in">
                <label class="form-label">Bước 3: Chi tiết yêu cầu đổi trả</label>
                <div class="form-grid">
                  <div class="form-group">
                    <label class="field-label">Kiểu đổi trả <span class="text-danger">*</span></label>
                    <div class="radio-group-modern">
                      <label :class="['radio-label', createForm.requestType === 0 ? 'active' : '']">
                        <input type="radio" :value="0" v-model="createForm.requestType" @change="recalculateRefund" />
                        💵 Trả hàng hoàn tiền
                      </label>
                      <label :class="['radio-label', createForm.requestType === 1 ? 'active' : '']">
                        <input type="radio" :value="1" v-model="createForm.requestType" @change="loadExchangeVariants" />
                        🔄 Đổi sản phẩm khác
                      </label>
                    </div>
                  </div>

                  <div class="form-group">
                    <label class="field-label">Số lượng đổi/trả <span class="text-danger">*</span></label>
                    <select v-model="createForm.quantity" class="form-control" @change="recalculateRefund">
                      <option v-for="n in selectedDetailObj.quantity" :key="n" :value="n">{{ n }} đôi</option>
                    </select>
                  </div>
                </div>

                <!-- Nếu kiểu yêu cầu là ĐỔI HÀNG (1) -> hiển thị chọn sản phẩm mới -->
                <div v-if="createForm.requestType === 1" class="exchange-variant-select-box mt-3 animate-fade-in">
                  <label class="field-label">Chọn kích cỡ/màu sắc muốn đổi sang <span class="text-danger">*</span></label>
                  
                  <div class="loading-text" v-if="loadingVariants">Đang tải các size sẵn có...</div>
                  <div class="error-text" v-else-if="exchangeVariants.length === 0">
                    Không có biến thể khác cùng sản phẩm còn hàng trong kho.
                  </div>
                  <div class="variants-size-grid" v-else>
                    <div 
                      v-for="v in exchangeVariants" 
                      :key="v.id"
                      :class="['variant-option-card', createForm.newProductVariantId === v.id ? 'active' : '', v.soLuongTon === 0 ? 'disabled' : '']"
                      @click="selectNewVariant(v)"
                    >
                      <div class="opt-main">Size: {{ v.giaTriKichCo }} | Màu: {{ v.tenMauSac }}</div>
                      <div class="opt-stock">Còn: {{ v.soLuongTon }} đôi</div>
                      <div class="opt-price">{{ formatPrice(v.giaBan) }}</div>
                    </div>
                  </div>
                </div>

                <div class="form-grid mt-3">
                  <div class="form-group">
                    <label class="field-label">Phí dịch vụ đổi trả (nếu có)</label>
                    <input 
                      type="number" 
                      v-model.number="createForm.phiDoiTra" 
                      class="form-control" 
                      placeholder="0"
                      @input="recalculateRefund"
                    />
                  </div>

                  <div class="form-group">
                    <label class="field-label font-bold">Số tiền hoàn trả dự kiến</label>
                    <div class="refund-calc-display" :class="createForm.tienHoanTra >= 0 ? 'positive' : 'negative'">
                      {{ formatPrice(createForm.tienHoanTra) }}
                      <span class="calc-explain" v-if="createForm.tienHoanTra > 0">(Hoàn trả lại khách)</span>
                      <span class="calc-explain" v-else-if="createForm.tienHoanTra < 0">(Khách cần đóng thêm)</span>
                    </div>
                  </div>
                </div>

                <div class="form-group mt-3">
                  <label class="field-label">Lý do đổi trả <span class="text-danger">*</span></label>
                  <textarea 
                    v-model="createForm.reason" 
                    rows="2" 
                    placeholder="Điền lý do đổi hàng (Ví dụ: Chật chân, lỗi chỉ khâu...)" 
                    class="form-control text-area"
                  ></textarea>
                </div>

                <div class="form-group mt-3">
                  <label class="field-label">Ghi chú thêm</label>
                  <input 
                    type="text" 
                    v-model="createForm.note" 
                    placeholder="Ghi chú người duyệt..." 
                    class="form-control"
                  />
                </div>
              </div>
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn-secondary" @click="closeCreateModal">Hủy bỏ</button>
            <button 
              class="btn-primary-admin" 
              :disabled="!isFormValid || saving" 
              @click="submitCreateRequest"
            >
              {{ saving ? 'Đang tạo...' : 'Tạo phiếu đổi trả' }}
            </button>
          </div>
        </div>
      </div>

      <!-- Modal: Xem chi tiết & Duyệt yêu cầu đổi trả -->
      <div v-if="showDetailModal" class="modal-backdrop">
        <div class="modal-card animate-slide-up">
          <div class="modal-header">
            <h3>Chi tiết phiếu đổi trả {{ selectedReturn.maYeuCau }}</h3>
            <button class="close-btn" @click="closeDetailModal">✕</button>
          </div>
          <div class="modal-body font-sans text-sm">
            <div class="detail-section">
              <h4 class="section-title">Thông tin chung</h4>
              <table class="detail-table">
                <tr>
                  <td>Mã hóa đơn gốc:</td>
                  <td class="font-semibold">{{ selectedReturn.orderCode }}</td>
                </tr>
                <tr>
                  <td>Khách hàng:</td>
                  <td>{{ selectedReturn.customerName }} ({{ selectedReturn.customerPhone }})</td>
                </tr>
                <tr>
                  <td>Ngày tạo yêu cầu:</td>
                  <td>{{ formatDate(selectedReturn.createdDate) }}</td>
                </tr>
                <tr>
                  <td>Nhân viên tiếp nhận:</td>
                  <td>{{ selectedReturn.staffName || 'Hệ thống' }}</td>
                </tr>
                <tr v-if="selectedReturn.processedDate">
                  <td>Ngày xử lý:</td>
                  <td>{{ formatDate(selectedReturn.processedDate) }}</td>
                </tr>
              </table>
            </div>

            <div class="detail-section mt-4">
              <h4 class="section-title">Sản phẩm đổi trả</h4>
              <div class="item-diff-box">
                <div class="diff-side from-side">
                  <span class="diff-label">SẢN PHẨM TRẢ VỀ:</span>
                  <div class="diff-name">{{ selectedReturn.productName }}</div>
                  <div class="diff-meta">Size: {{ selectedReturn.size }} | Màu: {{ selectedReturn.color }}</div>
                  <div class="diff-price">Đơn giá: {{ formatPrice(selectedReturn.unitPrice) }}</div>
                  <div class="diff-qty font-semibold text-danger">Số lượng trả: {{ selectedReturn.quantity }} đôi</div>
                </div>

                <div class="diff-side to-side" v-if="selectedReturn.requestType === 1">
                  <span class="diff-label">SẢN PHẨM ĐỔI SANG:</span>
                  <div class="diff-name">{{ selectedReturn.newProductName }}</div>
                  <div class="diff-meta">Size: {{ selectedReturn.newSize }} | Màu: {{ selectedReturn.newColor }}</div>
                  <div class="diff-price">Đơn giá: {{ formatPrice(selectedReturn.newUnitPrice) }}</div>
                  <div class="diff-qty font-semibold text-success">Số lượng đổi: {{ selectedReturn.quantity }} đôi</div>
                </div>
              </div>
            </div>

            <div class="detail-section mt-4 bg-muted-box">
              <h4 class="section-title">Tính toán tài chính</h4>
              <table class="detail-table">
                <tr v-if="selectedReturn.phiDoiTra > 0">
                  <td>Phí dịch vụ đổi trả:</td>
                  <td class="text-danger font-semibold">{{ formatPrice(selectedReturn.phiDoiTra) }}</td>
                </tr>
                <tr>
                  <td>Tổng giá trị hoàn/thu:</td>
                  <td :class="['font-bold', selectedReturn.tienHoanTra >= 0 ? 'text-success' : 'text-danger']">
                    {{ formatPrice(selectedReturn.tienHoanTra) }}
                    <span v-if="selectedReturn.tienHoanTra > 0"> (Hoàn lại khách hàng)</span>
                    <span v-else-if="selectedReturn.tienHoanTra < 0"> (Cần thu thêm từ khách)</span>
                  </td>
                </tr>
                <tr>
                  <td>Lý do đổi trả:</td>
                  <td class="italic">"{{ selectedReturn.reason }}"</td>
                </tr>
                <tr v-if="selectedReturn.note">
                  <td>Ghi chú:</td>
                  <td>{{ selectedReturn.note }}</td>
                </tr>
                <tr>
                  <td>Trạng thái hiện tại:</td>
                  <td>
                    <span :class="['status-badge', getStatusClass(selectedReturn.status)]">
                      {{ getStatusText(selectedReturn.status) }}
                    </span>
                  </td>
                </tr>
              </table>
            </div>

            <!-- Panel xử lý duyệt dành cho Admin (nếu phiếu đang ở trạng thái 0 - Chờ xử lý) -->
            <div v-if="selectedReturn.status === 0" class="approve-action-box mt-4">
              <h4 class="section-title">Phê duyệt yêu cầu</h4>
              <div class="form-group">
                <label class="field-label">Ghi chú duyệt/từ chối</label>
                <input 
                  type="text" 
                  v-model="approvalNote" 
                  placeholder="Nhập lý do duyệt hoặc lý do từ chối..." 
                  class="form-control"
                />
              </div>
              <div class="approve-actions mt-3">
                <button 
                  class="btn-danger" 
                  @click="handleApprove(selectedReturn.id, 3)"
                  :disabled="processingStatus"
                >
                  ❌ Từ chối yêu cầu
                </button>
                <button 
                  class="btn-primary-admin" 
                  @click="handleApprove(selectedReturn.id, 2)"
                  :disabled="processingStatus"
                >
                  ✅ Phê duyệt &amp; Hoàn tất
                </button>
              </div>
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn-secondary" @click="closeDetailModal">Đóng</button>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import * as returnService from '../services/returnService';
import * as orderService from '../services/orderService';
import * as productService from '../services/productService';

const route = useRoute();

// State
const loading = ref(false);
const returns = ref([]);
const totalPages = ref(0);
const currentPage = ref(0);
const pageSize = ref(10);

const stats = reactive({
  total: 0,
  pending: 0,
  completed: 0,
  rejected: 0
});

const filters = reactive({
  keyword: '',
  status: null
});

// Modal create request
const showCreateModal = ref(false);
const searchingOrder = ref(false);
const foundOrder = ref(null);
const loadingVariants = ref(false);
const exchangeVariants = ref([]);
const saving = ref(false);

const createForm = reactive({
  orderKeyword: '',
  selectedOrderDetailId: null,
  requestType: 0, // 0: Trả hàng, 1: Đổi hàng
  quantity: 1,
  newProductVariantId: null,
  phiDoiTra: 0,
  tienHoanTra: 0,
  reason: '',
  note: '',
  staffUserId: 1 // Giả sử ID nhân viên
});

// Detail / Approval modal
const showDetailModal = ref(false);
const selectedReturn = ref(null);
const approvalNote = ref('');
const processingStatus = ref(false);

// Computed selected order detail
const selectedDetailObj = computed(() => {
  if (!foundOrder.value || !createForm.selectedOrderDetailId) return null;
  return foundOrder.value.orderDetails.find(d => d.id === createForm.selectedOrderDetailId);
});

// Validate Create Form
const isFormValid = computed(() => {
  if (!foundOrder.value || !createForm.selectedOrderDetailId) return false;
  if (!createForm.reason.trim()) return false;
  if (createForm.requestType === 1 && !createForm.newProductVariantId) return false;
  return true;
});

// Hooks
onMounted(async () => {
  await fetchReturns();
  await fetchStats();

  if (route.query.action === 'new') {
    showCreateModal.value = true;
    if (route.query.orderCode) {
      createForm.orderKeyword = route.query.orderCode;
      // Auto search order
      searchOrder();
    }
  }
});

// Methods
async function fetchReturns() {
  loading.value = true;
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      keyword: filters.keyword || undefined,
      status: filters.status !== null ? filters.status : undefined
    };
    const response = await returnService.getReturns(params);
    returns.value = response.data.content || [];
    totalPages.value = response.data.totalPages || 0;
  } catch (error) {
    console.error('Lỗi khi tải danh sách đổi trả:', error);
    alert('Không thể tải danh sách đổi trả. Vui lòng thử lại.');
  } finally {
    loading.value = false;
  }
}

async function fetchStats() {
  try {
    const resTotal = await returnService.getReturns({ page: 0, size: 1000 });
    const list = resTotal.data.content || [];
    stats.total = list.length;
    stats.pending = list.filter(item => item.status === 0).length;
    stats.completed = list.filter(item => item.status === 2).length;
    stats.rejected = list.filter(item => item.status === 3).length;
  } catch (err) {
    console.error(err);
  }
}

function handleSearch() {
  currentPage.value = 0;
  fetchReturns();
}

function resetFilters() {
  filters.keyword = '';
  filters.status = null;
  handleSearch();
}

function changePage(page) {
  if (page >= 0 && page < totalPages.value) {
    currentPage.value = page;
    fetchReturns();
  }
}

// Order Search
async function searchOrder() {
  if (!createForm.orderKeyword.trim()) {
    alert('Vui lòng nhập mã hóa đơn!');
    return;
  }
  searchingOrder.value = true;
  foundOrder.value = null;
  createForm.selectedOrderDetailId = null;
  createForm.newProductVariantId = null;
  createForm.tienHoanTra = 0;
  exchangeVariants.value = [];

  try {
    // Tìm hóa đơn bằng API. Do mock layer hỗ trợ tìm theo keyword, chỉ lấy các đơn hoàn thành
    const response = await orderService.getOrders({
      keyword: createForm.orderKeyword.trim(), page: 0, size: 10
    });
    
    const list = response.data.content || [];
    // Tìm đơn khớp chính xác mã hóa đơn
    const order = list.find(o => o.orderCode.toLowerCase() === createForm.orderKeyword.trim().toLowerCase());
    
    if (!order) {
      alert('Không tìm thấy hóa đơn hoặc hóa đơn chưa ở trạng thái hoàn thành!');
    } else if (order.status !== 3) {
      alert(`Hóa đơn này ở trạng thái "${getStatusText(order.status)}". Chỉ đơn hàng "Đã hoàn thành" mới được phép đổi trả.`);
    } else {
      foundOrder.value = order;
    }
  } catch (error) {
    console.error(error);
    alert('Có lỗi xảy ra khi tìm hóa đơn.');
  } finally {
    searchingOrder.value = false;
  }
}

// Select Original Order Detail
function selectOrderDetail(detail) {
  createForm.selectedOrderDetailId = detail.id;
  createForm.quantity = 1;
  createForm.newProductVariantId = null;
  exchangeVariants.value = [];
  recalculateRefund();
  
  if (createForm.requestType === 1) {
    loadExchangeVariants();
  }
}

// Load Variants of same product for exchange
async function loadExchangeVariants() {
  if (!selectedDetailObj.value) return;
  loadingVariants.value = true;
  exchangeVariants.value = [];
  createForm.newProductVariantId = null;

  try {
    // 1. Lấy tất cả sản phẩm để tìm sản phẩm tương ứng
    const resProducts = await productService.getProducts({ page: 0, size: 1000 });
    const products = resProducts.data.content || [];

    // 2. Tìm sản phẩm chứa variant mua gốc
    let currentProduct = null;
    for (const p of products) {
      const vList = p.bienTheList || [];
      if (vList.some(v => v.maSku === selectedDetailObj.value.sku)) {
        currentProduct = p;
        break;
      }
    }

    if (currentProduct) {
      // Lấy tất cả các biến thể khác của cùng sản phẩm này
      // Lọc bỏ biến thể hiện tại và lấy những biến thể còn hàng
      exchangeVariants.value = (currentProduct.bienTheList || []).filter(v => v.maSku !== selectedDetailObj.value.sku);
    }
  } catch (error) {
    console.error('Lỗi khi tải biến thể sản phẩm:', error);
  } finally {
    loadingVariants.value = false;
    recalculateRefund();
  }
}

// Recalculate refund amount
function selectNewVariant(v) {
  if (v.soLuongTon === 0) return; // Hết hàng
  createForm.newProductVariantId = v.id;
  recalculateRefund();
}

function recalculateRefund() {
  if (!selectedDetailObj.value) {
    createForm.tienHoanTra = 0;
    return;
  }

  const originalPrice = selectedDetailObj.value.unitPrice;
  const qty = createForm.quantity;
  const fee = createForm.phiDoiTra || 0;

  if (createForm.requestType === 0) { // Trả hàng - Hoàn tiền
    // Tự động phân bổ voucher (nếu đơn hàng gốc có dùng voucher)
    const orderTotal = foundOrder.value.totalAmount + (foundOrder.value.tienGiamGia || 0);
    const originalSubtotal = originalPrice * qty;
    const discountProportion = orderTotal > 0 && foundOrder.value.tienGiamGia ? (foundOrder.value.tienGiamGia * originalSubtotal) / orderTotal : 0;
    
    createForm.tienHoanTra = Math.max(0, originalSubtotal - discountProportion - fee);
  } else { // Đổi hàng
    // Đổi hàng thì so sánh chênh lệch giá gốc và giá sản phẩm mới
    if (createForm.newProductVariantId) {
      const selectedNewVariantObj = exchangeVariants.value.find(v => v.id === createForm.newProductVariantId);
      if (selectedNewVariantObj) {
        const newPrice = selectedNewVariantObj.giaBan;
        createForm.tienHoanTra = (originalPrice * qty) - (newPrice * qty) - fee;
        return;
      }
    }
    createForm.tienHoanTra = (originalPrice * qty) - fee;
  }
}

// Submitting Create Request
async function submitCreateRequest() {
  saving.value = true;
  try {
    const payload = {
      orderId: foundOrder.value.id,
      orderDetailId: createForm.selectedOrderDetailId,
      quantity: createForm.quantity,
      requestType: createForm.requestType,
      reason: createForm.reason,
      newProductVariantId: createForm.requestType === 1 ? createForm.newProductVariantId : null,
      phiDoiTra: createForm.phiDoiTra,
      tienHoanTra: createForm.tienHoanTra,
      note: createForm.note,
      staffUserId: createForm.staffUserId
    };

    await returnService.createReturn(payload);
    alert('Tạo yêu cầu đổi trả thành công!');
    closeCreateModal();
    fetchReturns();
    fetchStats();
  } catch (error) {
    console.error(error);
    const msg = error.response?.data?.message || 'Có lỗi xảy ra khi tạo yêu cầu đổi trả.';
    alert(msg);
  } finally {
    saving.value = false;
  }
}

// Delete request
async function handleDelete(id) {
  if (!confirm('Bạn có chắc chắn muốn xóa yêu cầu này?')) return;
  try {
    await returnService.deleteReturn(id);
    alert('Đã xóa yêu cầu thành công!');
    fetchReturns();
    fetchStats();
  } catch (error) {
    console.error(error);
    alert(error.response?.data?.message || 'Không thể xóa yêu cầu.');
  }
}

// Approval process
async function handleApprove(id, newStatus) {
  const actionText = newStatus === 2 ? 'PHÊ DUYỆT' : 'TỪ CHỐI';
  if (!confirm(`Bạn có chắc chắn muốn ${actionText} yêu cầu này?`)) return;

  processingStatus.value = true;
  try {
    const params = {
      status: newStatus,
      note: approvalNote.value || undefined,
      staffUserId: 1 // Admin
    };
    await returnService.updateReturnStatus(id, params);
    alert(`Đã ${actionText.toLowerCase()} yêu cầu thành công!`);
    closeDetailModal();
    fetchReturns();
    fetchStats();
  } catch (error) {
    console.error(error);
    alert(error.response?.data?.message || 'Có lỗi xảy ra khi xử lý trạng thái.');
  } finally {
    processingStatus.value = false;
  }
}

// Modal open/close actions
function openCreateModal() {
  showCreateModal.value = true;
  foundOrder.value = null;
  createForm.orderKeyword = '';
  createForm.selectedOrderDetailId = null;
  createForm.requestType = 0;
  createForm.newProductVariantId = null;
  createForm.phiDoiTra = 0;
  createForm.tienHoanTra = 0;
  createForm.reason = '';
  createForm.note = '';
}

function closeCreateModal() {
  showCreateModal.value = false;
}

function openDetailModal(item) {
  selectedReturn.value = item;
  approvalNote.value = '';
  showDetailModal.value = true;
}

function closeDetailModal() {
  showDetailModal.value = false;
}

// Utility formatting methods
function formatPrice(value) {
  if (value === null || value === undefined) return '0đ';
  return value.toLocaleString('vi-VN') + 'đ';
}

function formatDate(dateStr) {
  if (!dateStr) return '-';
  const d = new Date(dateStr);
  return d.toLocaleString('vi-VN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
}

function getStatusText(status) {
  switch (status) {
    case 0: return 'Chờ xử lý';
    case 1: return 'Đang xử lý';
    case 2: return 'Đã hoàn thành';
    case 3: return 'Bị từ chối';
    default: return 'Không xác định';
  }
}

function getStatusClass(status) {
  switch (status) {
    case 0: return 'pending';
    case 1: return 'processing';
    case 2: return 'completed';
    case 3: return 'rejected';
    default: return 'unknown';
  }
}
</script>

<style scoped>
.returns-container {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

/* Page Header */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  font-size: 1.75rem;
  font-weight: 800;
  color: var(--text-primary);
  letter-spacing: -0.5px;
}

.page-subtitle {
  font-size: 0.9rem;
  color: var(--text-secondary);
}

.btn-primary-admin {
  background: linear-gradient(135deg, var(--accent-color) 0%, var(--accent-hover) 100%);
  color: white;
  border: none;
  padding: 0.65rem 1.25rem;
  border-radius: 10px;
  font-weight: 600;
  font-size: 0.9rem;
  cursor: pointer;
  box-shadow: 0 4px 10px rgba(59, 130, 246, 0.2);
  transition: all 0.2s ease;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
}

.btn-primary-admin:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 6px 14px rgba(59, 130, 246, 0.3);
}

.btn-primary-admin:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-secondary {
  background: #ffffff;
  color: var(--text-secondary);
  border: 1px solid var(--glass-border);
  padding: 0.65rem 1.25rem;
  border-radius: 10px;
  font-weight: 600;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-secondary:hover {
  background: #f8fafc;
  color: var(--text-primary);
}

.btn-danger {
  background: #ef4444;
  color: white;
  border: none;
  padding: 0.65rem 1.25rem;
  border-radius: 10px;
  font-weight: 600;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-danger:hover {
  background: #dc2626;
}

/* Stats Grid */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1.25rem;
}

.stat-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 1.25rem;
  display: flex;
  align-items: center;
  gap: 1rem;
  box-shadow: var(--glass-shadow);
}

.stat-icon-wrapper {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
}

.return-all { background: rgba(59, 130, 246, 0.1); color: #3b82f6; }
.return-pending { background: rgba(245, 158, 11, 0.1); color: #f59e0b; }
.return-completed { background: rgba(16, 185, 129, 0.1); color: #10b981; }
.return-rejected { background: rgba(239, 68, 68, 0.1); color: #ef4444; }

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-label {
  font-size: 0.8rem;
  color: var(--text-secondary);
  font-weight: 550;
}

.stat-value {
  font-size: 1.5rem;
  font-weight: 700;
  color: var(--text-primary);
}

/* Filter Card */
.filter-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 1.25rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1rem;
  box-shadow: var(--glass-shadow);
}

.search-box {
  position: relative;
  flex-grow: 1;
  max-width: 450px;
}

.search-icon {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-muted);
}

.filter-input {
  width: 100%;
  padding: 0.65rem 1rem 0.65rem 2.5rem;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  outline: none;
  font-size: 0.9rem;
  transition: all 0.2s;
}

.filter-input:focus {
  border-color: var(--accent-color);
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.filter-actions {
  display: flex;
  gap: 0.75rem;
  align-items: center;
}

.filter-select {
  padding: 0.65rem 1.5rem 0.65rem 1rem;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  outline: none;
  font-size: 0.9rem;
  background-color: white;
  cursor: pointer;
}

/* Table Card */
.table-card {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 1.25rem;
  box-shadow: var(--glass-shadow);
}

.table-responsive {
  width: 100%;
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}

.data-table th {
  padding: 1rem;
  background-color: #f8fafc;
  color: var(--text-secondary);
  font-weight: 600;
  font-size: 0.88rem;
  border-bottom: 1px solid #e2e8f0;
}

.data-table td {
  padding: 1rem;
  border-bottom: 1px solid #e2e8f0;
  font-size: 0.9rem;
  vertical-align: middle;
}

.data-table tbody tr:hover {
  background-color: #f8fafc;
}

.order-code {
  background-color: #eff6ff;
  color: #1e40af;
  padding: 0.25rem 0.5rem;
  border-radius: 6px;
  font-weight: 600;
  font-size: 0.8rem;
}

.cust-info {
  display: flex;
  flex-direction: column;
}

.cust-name {
  font-weight: 600;
  color: var(--text-primary);
}

.cust-phone {
  font-size: 0.8rem;
  color: var(--text-secondary);
}

.product-info-cell {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.prod-name {
  font-weight: 550;
  color: var(--text-primary);
}

.prod-meta {
  font-size: 0.78rem;
  color: var(--text-secondary);
}

.badge-meta {
  font-weight: 600;
  color: var(--text-primary);
}

.request-type-badge {
  display: inline-block;
  padding: 0.25rem 0.5rem;
  border-radius: 6px;
  font-size: 0.8rem;
  font-weight: 600;
}

.request-type-badge.exchange {
  background-color: #f0fdf4;
  color: #166534;
}

.request-type-badge.return {
  background-color: #fef2f2;
  color: #991b1b;
}

.text-success { color: #10b981; }
.text-danger { color: #ef4444; }
.sub-price-fee { font-size: 0.75rem; color: var(--text-muted); font-weight: normal; }

.status-badge {
  display: inline-block;
  padding: 0.25rem 0.6rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
}

.status-badge.pending { background-color: #fffbeb; color: #d97706; }
.status-badge.processing { background-color: #eff6ff; color: #2563eb; }
.status-badge.completed { background-color: #ecfdf5; color: #059669; }
.status-badge.rejected { background-color: #fef2f2; color: #dc2626; }

.table-actions {
  display: flex;
  gap: 0.5rem;
}

.btn-action {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #e2e8f0;
  background-color: white;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 0.95rem;
}

.btn-action:hover {
  background-color: #f1f5f9;
  transform: scale(1.05);
}

.btn-action.delete:hover {
  background-color: #fef2f2;
  border-color: #fca5a5;
}

/* Pagination */
.pagination-area {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 1rem;
  margin-top: 1.25rem;
}

.btn-page {
  padding: 0.4rem 0.8rem;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: white;
  font-size: 0.85rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-page:hover:not(:disabled) {
  background-color: #f1f5f9;
}

.btn-page:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-indicator {
  font-size: 0.88rem;
  color: var(--text-secondary);
}

/* Modals */
.modal-backdrop {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background-color: rgba(15, 23, 42, 0.4);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-card {
  background-color: white;
  border-radius: 20px;
  width: 500px;
  max-width: 95%;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
}

.modal-large {
  width: 800px;
}

.modal-header {
  padding: 1.25rem 1.5rem;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  font-size: 1.2rem;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.1rem;
  color: var(--text-muted);
  cursor: pointer;
}

.close-btn:hover {
  color: var(--text-primary);
}

.modal-body {
  padding: 1.5rem;
  overflow-y: auto;
  flex-grow: 1;
}

.modal-footer {
  padding: 1rem 1.5rem;
  border-top: 1px solid #e2e8f0;
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
}

/* Form layouts */
.form-section {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-label {
  font-size: 0.95rem;
  font-weight: 700;
  color: var(--text-primary);
}

.search-row {
  display: flex;
  gap: 0.75rem;
}

.form-control {
  width: 100%;
  padding: 0.6rem 0.8rem;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  outline: none;
  font-size: 0.9rem;
  transition: all 0.2s;
}

.form-control:focus {
  border-color: var(--accent-color);
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.text-area {
  resize: vertical;
}

.help-text {
  font-size: 0.78rem;
  color: var(--text-muted);
  margin: 0;
}

.order-result-box {
  background-color: #f8fafc;
  border: 1px dashed #cbd5e1;
  border-radius: 12px;
  padding: 1rem;
  margin-top: 1rem;
}

.order-summary-row {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  font-size: 0.88rem;
  gap: 0.5rem;
}

.select-table-wrapper {
  max-height: 200px;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
}

.select-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.85rem;
  text-align: left;
}

.select-table th {
  padding: 0.6rem 0.8rem;
  background-color: #f1f5f9;
  border-bottom: 1px solid #e2e8f0;
  color: var(--text-secondary);
}

.select-table td {
  padding: 0.6rem 0.8rem;
  border-bottom: 1px solid #e2e8f0;
  cursor: pointer;
}

.select-table tr.selected {
  background-color: rgba(59, 130, 246, 0.06);
}

.select-table tr:hover:not(.selected) {
  background-color: #f8fafc;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.field-label {
  font-size: 0.85rem;
  font-weight: 600;
  color: var(--text-secondary);
}

.radio-group-modern {
  display: flex;
  gap: 0.75rem;
}

.radio-label {
  flex: 1;
  border: 1px solid #e2e8f0;
  padding: 0.6rem;
  border-radius: 10px;
  text-align: center;
  cursor: pointer;
  font-size: 0.85rem;
  font-weight: 600;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.25rem;
  background-color: white;
}

.radio-label input {
  display: none;
}

.radio-label.active {
  border-color: var(--accent-color);
  background-color: rgba(59, 130, 246, 0.06);
  color: var(--accent-color);
}

/* Size grid for exchange variants */
.variants-size-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 0.75rem;
  max-height: 180px;
  overflow-y: auto;
  border: 1px solid #e2e8f0;
  padding: 0.75rem;
  border-radius: 10px;
}

.variant-option-card {
  border: 1px solid #e2e8f0;
  padding: 0.5rem 0.75rem;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
  background-color: white;
}

.variant-option-card:hover:not(.disabled) {
  border-color: var(--text-primary);
  background-color: #f8fafc;
}

.variant-option-card.active {
  border-color: var(--accent-color);
  background-color: rgba(59, 130, 246, 0.08);
  color: var(--accent-color);
  font-weight: 600;
}

.variant-option-card.disabled {
  opacity: 0.4;
  cursor: not-allowed;
  background-color: #f1f5f9;
}

.opt-main { font-size: 0.82rem; }
.opt-stock { font-size: 0.75rem; color: var(--text-muted); }
.opt-price { font-size: 0.8rem; font-weight: bold; }

.refund-calc-display {
  background-color: #f1f5f9;
  border: 1px solid #cbd5e1;
  padding: 0.6rem;
  border-radius: 10px;
  font-size: 1.15rem;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.refund-calc-display.positive {
  background-color: #f0fdf4;
  border-color: #bbf7d0;
  color: #166534;
}

.refund-calc-display.negative {
  background-color: #fef2f2;
  border-color: #fca5a5;
  color: #991b1b;
}

.calc-explain {
  font-size: 0.75rem;
  font-weight: normal;
  color: var(--text-secondary);
}

.border-top {
  border-top: 1px solid #e2e8f0;
}

.mt-4 { margin-top: 1rem; }
.mt-3 { margin-top: 0.75rem; }
.pt-3 { padding-top: 0.75rem; }
.py-4 { padding-top: 1.5rem; padding-bottom: 1.5rem; }

/* Detail Modal Styles */
.detail-section {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.section-title {
  font-size: 0.85rem;
  font-weight: 800;
  text-transform: uppercase;
  color: var(--text-secondary);
  border-left: 3px solid var(--accent-color);
  padding-left: 0.5rem;
  margin: 0 0 0.5rem 0;
}

.detail-table {
  width: 100%;
}

.detail-table tr td {
  padding: 0.35rem 0;
}

.detail-table tr td:first-child {
  width: 140px;
  color: var(--text-secondary);
}

.item-diff-box {
  display: grid;
  grid-template-columns: 1fr;
  gap: 1rem;
}

@media (min-width: 600px) {
  .item-diff-box {
    grid-template-columns: 1fr 1fr;
  }
}

.diff-side {
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 0.85rem;
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.diff-side.from-side {
  background-color: #fff5f5;
  border-color: #fecaca;
}

.diff-side.to-side {
  background-color: #f0fdf4;
  border-color: #bbf7d0;
}

.diff-label {
  font-size: 0.7rem;
  font-weight: 800;
  color: var(--text-secondary);
  letter-spacing: 0.5px;
}

.diff-name {
  font-weight: 700;
  color: var(--text-primary);
}

.diff-meta {
  font-size: 0.8rem;
  color: var(--text-secondary);
}

.diff-price {
  font-size: 0.8rem;
}

.bg-muted-box {
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 1rem;
}

.approve-action-box {
  border-top: 1px dashed #cbd5e1;
  padding-top: 1rem;
}

.approve-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
}

/* Animations */
.animate-slide-up {
  animation: slideUp 0.25s cubic-bezier(0.16, 1, 0.3, 1);
}

.animate-fade-in {
  animation: fadeIn 0.2s ease-out;
}

@keyframes slideUp {
  from { transform: translateY(20px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.text-center { text-align: center; }
.font-semibold { font-weight: 600; }
.font-bold { font-weight: 700; }
.italic { font-style: italic; }
</style>
