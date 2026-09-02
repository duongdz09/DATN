<script setup>
import { ref, computed, onMounted, watch } from 'vue';
import AdminLayout from '../components/AdminLayout.vue';

// Loading & UI States
const loading = ref(true);
const loadingReviews = ref(false);
const viewMode = ref('product'); // 'product' (Xem theo sản phẩm) | 'all' (Xem tất cả đánh giá)

// Search & Filter state
const keyword = ref('');
const starFilter = ref(''); // '' for all, or 1..5
const statusFilter = ref(''); // '' for all, 1: Hiển thị, 0: Đã ẩn
const replyFilter = ref(''); // '' for all, 'replied', 'unreplied'
const sortBy = ref('newest'); // 'newest', 'oldest', 'rating_desc', 'rating_asc', 'count_desc'

// Data collections
const summaryList = ref([]);
const allReviewsList = ref([]);
const kpiStats = ref({
  tongSoDanhGia: 0,
  diemTrungBinhToanSan: 5.0,
  soDanhGia5Sao: 0,
  tyLe5Sao: 100.0,
  soDanhGiaChuaPhanHoi: 0,
  soSanPhamCoDanhGia: 0,
  soDanhGiaCoHinhAnh: 0
});

// Detail Modal state
const showDetailModal = ref(false);
const selectedProduct = ref(null);
const productReviews = ref([]);
const modalStarFilter = ref(0); // 0: All, 1..5, -1: Có ảnh, -2: Chưa phản hồi
const productDetailStats = ref(null);

// Admin response form state
const replyingReviewId = ref(null);
const replyText = ref('');
const submittingReply = ref(false);

// Image Lightbox Modal state
const lightboxImage = ref(null);

// Toast notification state
const toastMessage = ref('');
const toastType = ref('success');
let toastTimer = null;

function showToast(msg, type = 'success') {
  toastMessage.value = msg;
  toastType.value = type;
  if (toastTimer) clearTimeout(toastTimer);
  toastTimer = setTimeout(() => {
    toastMessage.value = '';
  }, 3500);
}

onMounted(async () => {
  await Promise.all([
    fetchKPIStats(),
    fetchSummaryData(),
    fetchAllReviewsData()
  ]);
});

watch(viewMode, () => {
  if (viewMode.value === 'all') {
    fetchAllReviewsData();
  } else {
    fetchSummaryData();
  }
});

// 1. Fetch KPI overview
async function fetchKPIStats() {
  try {
    const res = await fetch('/api/admin/danh-gia/tong-quan');
    if (res.ok) {
      kpiStats.value = await res.json();
    }
  } catch (e) {
    console.error('Lỗi lấy thống kê KPI đánh giá:', e);
  }
}

// 2. Fetch summary list by product
async function fetchSummaryData() {
  try {
    loading.value = true;
    let url = `/api/admin/danh-gia/thong-ke`;
    if (keyword.value.trim()) {
      url += `?keyword=${encodeURIComponent(keyword.value.trim())}`;
    }
    const res = await fetch(url);
    if (res.ok) {
      summaryList.value = await res.json();
    }
  } catch (e) {
    console.error('Lỗi lấy thống kê theo sản phẩm:', e);
  } finally {
    loading.value = false;
  }
}

// 3. Fetch all reviews list
async function fetchAllReviewsData() {
  try {
    loading.value = true;
    let params = new URLSearchParams();
    if (keyword.value.trim()) params.append('keyword', keyword.value.trim());
    if (starFilter.value) params.append('soSao', starFilter.value);
    if (statusFilter.value !== '') params.append('trangThai', statusFilter.value);
    if (replyFilter.value === 'replied') params.append('daPhanHoi', 'true');
    if (replyFilter.value === 'unreplied') params.append('daPhanHoi', 'false');

    const res = await fetch(`/api/admin/danh-gia?${params.toString()}`);
    if (res.ok) {
      allReviewsList.value = await res.json();
    }
  } catch (e) {
    console.error('Lỗi lấy danh sách tất cả đánh giá:', e);
  } finally {
    loading.value = false;
  }
}

function handleSearch() {
  if (viewMode.value === 'all') {
    fetchAllReviewsData();
  } else {
    fetchSummaryData();
  }
}

function resetFilters() {
  keyword.value = '';
  starFilter.value = '';
  statusFilter.value = '';
  replyFilter.value = '';
  sortBy.value = 'newest';
  handleSearch();
}

// Computed & Sorted Product Summary
const sortedSummaryList = computed(() => {
  let list = [...summaryList.value];
  
  if (starFilter.value) {
    const targetStar = parseInt(starFilter.value);
    list = list.filter(item => {
      if (targetStar === 5) return (item.soSao5 || 0) > 0;
      if (targetStar === 4) return (item.soSao4 || 0) > 0;
      if (targetStar === 3) return (item.soSao3 || 0) > 0;
      if (targetStar === 2) return (item.soSao2 || 0) > 0;
      if (targetStar === 1) return (item.soSao1 || 0) > 0;
      return true;
    });
  }

  if (replyFilter.value === 'unreplied') {
    list = list.filter(item => (item.chuaPhanHoi || 0) > 0);
  }

  list.sort((a, b) => {
    if (sortBy.value === 'count_desc') {
      return (b.soDanhGia || 0) - (a.soDanhGia || 0);
    }
    if (sortBy.value === 'rating_desc') {
      return (b.diemTrungBinh || 0) - (a.diemTrungBinh || 0);
    }
    if (sortBy.value === 'rating_asc') {
      return (a.diemTrungBinh || 0) - (b.diemTrungBinh || 0);
    }
    if (sortBy.value === 'oldest') {
      if (!a.moiNhat) return 1;
      if (!b.moiNhat) return -1;
      return new Date(a.moiNhat) - new Date(b.moiNhat);
    }
    // Default newest
    if (!a.moiNhat) return 1;
    if (!b.moiNhat) return -1;
    return new Date(b.moiNhat) - new Date(a.moiNhat);
  });

  return list;
});

// Computed & Sorted All Reviews
const sortedAllReviewsList = computed(() => {
  let list = [...allReviewsList.value];
  list.sort((a, b) => {
    if (sortBy.value === 'rating_desc') return (b.soSao || 0) - (a.soSao || 0);
    if (sortBy.value === 'rating_asc') return (a.soSao || 0) - (b.soSao || 0);
    if (sortBy.value === 'oldest') return new Date(a.ngayTao) - new Date(b.ngayTao);
    return new Date(b.ngayTao) - new Date(a.ngayTao);
  });
  return list;
});

// Detail Modal Actions
async function openDetailModal(item) {
  selectedProduct.value = item;
  showDetailModal.value = true;
  modalStarFilter.value = 0;
  await Promise.all([
    fetchProductReviews(item.idSanPham),
    fetchProductDetailStats(item.idSanPham)
  ]);
}

async function fetchProductReviews(idSanPham) {
  try {
    loadingReviews.value = true;
    const res = await fetch(`/api/admin/danh-gia/san-pham/${idSanPham}`);
    if (res.ok) {
      productReviews.value = await res.json();
    }
  } catch (e) {
    console.error('Lỗi lấy chi tiết đánh giá sản phẩm:', e);
  } finally {
    loadingReviews.value = false;
  }
}

async function fetchProductDetailStats(idSanPham) {
  try {
    const res = await fetch(`/api/customer/danh-gia/san-pham/${idSanPham}/thong-ke`);
    if (res.ok) {
      productDetailStats.value = await res.json();
    }
  } catch (e) {
    console.error('Lỗi lấy thống kê chi tiết sản phẩm:', e);
  }
}

// Filtered reviews inside Product Detail Modal
const filteredProductReviews = computed(() => {
  if (modalStarFilter.value === 0) return productReviews.value;
  if (modalStarFilter.value === -1) {
    // Có hình ảnh
    return productReviews.value.filter(r => parseImages(r.hinhAnh).length > 0);
  }
  if (modalStarFilter.value === -2) {
    // Chưa phản hồi
    return productReviews.value.filter(r => !r.phanHoiAdmin || !r.phanHoiAdmin.trim());
  }
  return productReviews.value.filter(r => r.soSao === modalStarFilter.value);
});

function filterModalStar(star) {
  modalStarFilter.value = star;
}

// Reply Management
function startReply(review) {
  replyingReviewId.value = review.id;
  replyText.value = review.phanHoiAdmin || '';
}

function cancelReply() {
  replyingReviewId.value = null;
  replyText.value = '';
}

async function submitReply(reviewId) {
  if (!replyText.value.trim()) {
    showToast('Vui lòng nhập nội dung phản hồi!', 'error');
    return;
  }
  try {
    submittingReply.value = true;
    const res = await fetch(`/api/admin/danh-gia/${reviewId}/phan-hoi`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ phanHoiAdmin: replyText.value.trim() })
    });
    if (res.ok) {
      showToast('Đã lưu phản hồi của cửa hàng thành công!');
      cancelReply();
      if (selectedProduct.value) {
        await fetchProductReviews(selectedProduct.value.idSanPham);
        await fetchProductDetailStats(selectedProduct.value.idSanPham);
      }
      await Promise.all([
        fetchKPIStats(),
        fetchSummaryData(),
        fetchAllReviewsData()
      ]);
    } else {
      showToast('Không thể gửi phản hồi, vui lòng thử lại!', 'error');
    }
  } catch (e) {
    console.error('Lỗi gửi phản hồi đánh giá:', e);
    showToast('Đã xảy ra lỗi khi gửi phản hồi!', 'error');
  } finally {
    submittingReply.value = false;
  }
}

async function deleteReply(reviewId) {
  if (!confirm('Bạn có chắc chắn muốn xóa phản hồi này?')) return;
  try {
    const res = await fetch(`/api/admin/danh-gia/${reviewId}/phan-hoi`, {
      method: 'DELETE'
    });
    if (res.ok) {
      showToast('Đã xóa phản hồi thành công!');
      if (selectedProduct.value) {
        await fetchProductReviews(selectedProduct.value.idSanPham);
        await fetchProductDetailStats(selectedProduct.value.idSanPham);
      }
      await Promise.all([
        fetchKPIStats(),
        fetchSummaryData(),
        fetchAllReviewsData()
      ]);
    }
  } catch (e) {
    console.error('Lỗi xóa phản hồi:', e);
  }
}

// Toggle Visibility (Hiển thị / Ẩn)
async function toggleReviewStatus(review) {
  try {
    const newStatus = review.trangThai === 1 ? 0 : 1;
    const res = await fetch(`/api/admin/danh-gia/${review.id}/trang-thai?trangThai=${newStatus}`, {
      method: 'PATCH'
    });
    if (res.ok) {
      showToast(newStatus === 1 ? 'Đã hiển thị lại đánh giá!' : 'Đã ẩn đánh giá khỏi cửa hàng!');
      review.trangThai = newStatus;
      if (selectedProduct.value) {
        await fetchProductReviews(selectedProduct.value.idSanPham);
      }
      await Promise.all([
        fetchKPIStats(),
        fetchSummaryData(),
        fetchAllReviewsData()
      ]);
    }
  } catch (e) {
    console.error('Lỗi đổi trạng thái đánh giá:', e);
  }
}

// Delete Review
async function deleteReview(reviewId) {
  if (!confirm('Bạn có chắc chắn muốn xóa vĩnh viễn đánh giá này không? Hành động này không thể hoàn tác!')) {
    return;
  }
  try {
    const res = await fetch(`/api/admin/danh-gia/${reviewId}`, {
      method: 'DELETE'
    });
    if (res.ok) {
      showToast('Đã xóa đánh giá thành công!');
      if (selectedProduct.value) {
        await fetchProductReviews(selectedProduct.value.idSanPham);
        await fetchProductDetailStats(selectedProduct.value.idSanPham);
      }
      await Promise.all([
        fetchKPIStats(),
        fetchSummaryData(),
        fetchAllReviewsData()
      ]);
    } else {
      showToast('Không thể xóa đánh giá, vui lòng thử lại!', 'error');
    }
  } catch (e) {
    console.error('Lỗi xóa đánh giá:', e);
    showToast('Lỗi hệ thống khi xóa đánh giá!', 'error');
  }
}

// Image Utilities
function resolveImageUrl(url) {
  if (!url) return '/gofit_default_shoe.png';
  if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('data:')) {
    return url;
  }
  const clean = url.startsWith('/') ? url : '/' + url;
  return clean;
}

function handleImgError(e) {
  e.target.src = 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400';
}

function parseImages(imgJsonStr) {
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

function openLightbox(imgUrl) {
  lightboxImage.value = imgUrl;
}

function closeLightbox() {
  lightboxImage.value = null;
}

// Date Formatter
function formatDate(dateStr) {
  if (!dateStr) return '---';
  const d = new Date(dateStr);
  if (isNaN(d.getTime())) return dateStr;
  const hours = String(d.getHours()).padStart(2, '0');
  const mins = String(d.getMinutes()).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const year = d.getFullYear();
  return `${hours}:${mins} ${day}/${month}/${year}`;
}
</script>

<template>
  <AdminLayout>
    <div class="reviews-page">
      <!-- Toast Alert Notification -->
      <transition name="fade">
        <div v-if="toastMessage" :class="['toast-notification', toastType]">
          <span class="toast-icon">{{ toastType === 'success' ? '✓' : '⚠️' }}</span>
          <span>{{ toastMessage }}</span>
        </div>
      </transition>

      <!-- Breadcrumb Bar -->
      <div class="breadcrumb-bar">
        <span class="crumb-sub">Sản phẩm & Khuyến mãi</span> / <span class="crumb-active">Quản lý đánh giá</span>
      </div>

      <!-- 4 KPI DASHBOARD CARDS -->
      <div class="kpi-grid">
        <div class="kpi-card card-total">
          <div class="kpi-icon-box">⭐</div>
          <div class="kpi-content">
            <span class="kpi-label">Tổng số đánh giá</span>
            <div class="kpi-value">{{ kpiStats.tongSoDanhGia }}</div>
            <span class="kpi-sub">Trên {{ kpiStats.soSanPhamCoDanhGia }} sản phẩm có phản hồi</span>
          </div>
        </div>

        <div class="kpi-card card-avg">
          <div class="kpi-icon-box">🏆</div>
          <div class="kpi-content">
            <span class="kpi-label">Điểm TB toàn cửa hàng</span>
            <div class="kpi-value rating-highlight">
              {{ kpiStats.diemTrungBinhToanSan }} <span class="star-gold">★</span>
            </div>
            <span class="kpi-sub">Chất lượng dịch vụ xuất sắc</span>
          </div>
        </div>

        <div class="kpi-card card-five-star">
          <div class="kpi-icon-box">💖</div>
          <div class="kpi-content">
            <span class="kpi-label">Đánh giá 5 sao</span>
            <div class="kpi-value">{{ kpiStats.soDanhGia5Sao }} <span class="kpi-badge-pct">{{ kpiStats.tyLe5Sao }}%</span></div>
            <span class="kpi-sub">{{ kpiStats.soDanhGiaCoHinhAnh }} đánh giá có ảnh chụp thực tế</span>
          </div>
        </div>

        <div class="kpi-card card-pending" :class="{ 'has-pending': kpiStats.soDanhGiaChuaPhanHoi > 0 }">
          <div class="kpi-icon-box">💬</div>
          <div class="kpi-content">
            <span class="kpi-label">Cần phản hồi</span>
            <div class="kpi-value">{{ kpiStats.soDanhGiaChuaPhanHoi }}</div>
            <span class="kpi-sub">Đánh giá chưa có phản hồi từ Shop</span>
          </div>
        </div>
      </div>

      <!-- MAIN REVIEWS CONTAINER -->
      <div class="reviews-card-wrapper">
        <!-- Top Toolbar: Title + Search + Mode Switcher + Multi Filters -->
        <div class="reviews-top-bar">
          <div class="header-left-col">
            <h1 class="page-title">Quản lý đánh giá</h1>
            <span class="header-count-tag" v-if="viewMode === 'product'">
              {{ sortedSummaryList.length }} sản phẩm
            </span>
            <span class="header-count-tag" v-else>
              {{ sortedAllReviewsList.length }} bình luận
            </span>
          </div>

          <div class="header-controls-col">
            <!-- Search Input -->
            <div class="search-box-wrapper">
              <span class="search-icon">🔍</span>
              <input 
                type="text" 
                v-model="keyword" 
                @input="handleSearch" 
                @keyup.enter="handleSearch"
                placeholder="Tìm sản phẩm, khách hàng, nội dung..." 
                class="search-input"
              />
              <button v-if="keyword" @click="keyword = ''; handleSearch()" class="btn-clear-search">×</button>
            </div>

            <!-- View Mode Switcher Dropdown (Matching Screenshot Style) -->
            <select v-model="viewMode" class="mode-select">
              <option value="product">Xem theo sản phẩm</option>
              <option value="all">Xem tất cả đánh giá</option>
            </select>
          </div>
        </div>

        <!-- Filter Sub-Bar -->
        <div class="filter-sub-bar">
          <div class="filter-group">
            <label class="filter-lbl">Số sao:</label>
            <select v-model="starFilter" @change="handleSearch" class="filter-dropdown">
              <option value="">Tất cả số sao</option>
              <option value="5">5 sao (★★★★★)</option>
              <option value="4">4 sao (★★★★☆)</option>
              <option value="3">3 sao (★★★☆☆)</option>
              <option value="2">2 sao (★★☆☆☆)</option>
              <option value="1">1 sao (★☆☆☆☆)</option>
            </select>
          </div>

          <div class="filter-group" v-if="viewMode === 'all'">
            <label class="filter-lbl">Trạng thái:</label>
            <select v-model="statusFilter" @change="handleSearch" class="filter-dropdown">
              <option value="">Tất cả trạng thái</option>
              <option value="1">👁️ Đang hiển thị</option>
              <option value="0">🙈 Đã ẩn</option>
            </select>
          </div>

          <div class="filter-group">
            <label class="filter-lbl">Phản hồi:</label>
            <select v-model="replyFilter" @change="handleSearch" class="filter-dropdown">
              <option value="">Tất cả</option>
              <option value="replied">Đã phản hồi</option>
              <option value="unreplied">Chưa phản hồi ({{ kpiStats.soDanhGiaChuaPhanHoi }})</option>
            </select>
          </div>

          <div class="filter-group">
            <label class="filter-lbl">Sắp xếp:</label>
            <select v-model="sortBy" class="filter-dropdown">
              <option value="newest">Đánh giá mới nhất</option>
              <option value="oldest">Cũ nhất</option>
              <option value="rating_desc">Điểm sao cao nhất</option>
              <option value="rating_asc">Điểm sao thấp nhất</option>
              <option value="count_desc" v-if="viewMode === 'product'">Nhiều đánh giá nhất</option>
            </select>
          </div>

          <button v-if="keyword || starFilter || statusFilter || replyFilter || sortBy !== 'newest'" 
                  @click="resetFilters" 
                  class="btn-reset-filters"
                  title="Đặt lại tất cả bộ lọc"
          >
            ↺ Đặt lại
          </button>
        </div>

        <!-- MODE 1: XEM THEO SẢN PHẨM (Matching exact layout from reference screenshot) -->
        <div v-if="viewMode === 'product'" class="table-container">
          <table class="custom-data-table">
            <thead>
              <tr>
                <th style="width: 42%;">Sản phẩm</th>
                <th style="width: 14%; text-align: center;">Số đánh giá</th>
                <th style="width: 14%; text-align: center;">Điểm TB</th>
                <th style="width: 16%;">Mới nhất</th>
                <th style="width: 14%; text-align: center;">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="loading">
                <td colspan="5" class="loading-td">
                  <div class="spinner-inline"></div>
                  <span>Đang tải dữ liệu đánh giá sản phẩm...</span>
                </td>
              </tr>
              <tr v-else-if="sortedSummaryList.length === 0">
                <td colspan="5" class="empty-td">
                  <div class="empty-state-icon">👟</div>
                  <p>Không tìm thấy sản phẩm nào khớp với điều kiện lọc.</p>
                  <button @click="resetFilters" class="btn-retry">Xóa bộ lọc</button>
                </td>
              </tr>
              <tr v-else v-for="item in sortedSummaryList" :key="item.idSanPham" class="table-row">
                <!-- Product Thumbnail + Name + Code -->
                <td>
                  <div class="product-cell-info">
                    <img 
                      :src="resolveImageUrl(item.anhSanPham)" 
                      alt="Thumbnail" 
                      class="product-thumb-img" 
                      @error="handleImgError"
                    />
                    <div class="product-text-details">
                      <h4 class="product-name-title" @click="openDetailModal(item)" :title="item.tenSanPham">
                        {{ item.tenSanPham }}
                      </h4>
                      <div class="product-meta-row">
                        <span class="product-code-sub">{{ item.maSanPham || 'SP-N/A' }}</span>
                        <span v-if="item.chuaPhanHoi > 0" class="badge-unreplied-mini" title="Có đánh giá chưa phản hồi">
                          {{ item.chuaPhanHoi }} chưa rep
                        </span>
                      </div>
                    </div>
                  </div>
                </td>

                <!-- Review Count -->
                <td class="text-center">
                  <span class="badge-count-pill" :class="{ 'has-count': item.soDanhGia > 0 }">
                    {{ item.soDanhGia }}
                  </span>
                </td>

                <!-- Average Rating Score Badge (Orange Star + Score e.g. 5★) -->
                <td class="text-center">
                  <div class="star-rating-pill" :class="{ 'five-star': item.diemTrungBinh >= 4.8 }">
                    <span class="score-val">{{ item.diemTrungBinh }}</span>
                    <span class="star-icon">★</span>
                  </div>
                </td>

                <!-- Newest Date -->
                <td class="text-date-col">
                  {{ formatDate(item.moiNhat) }}
                </td>

                <!-- Action Button 👁️ -->
                <td class="text-center">
                  <button 
                    @click="openDetailModal(item)" 
                    class="btn-action-view" 
                    title="Xem chi tiết các đánh giá của sản phẩm này"
                  >
                    👁️
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- MODE 2: XEM TẤT CẢ ĐÁNH GIÁ (Full flat review feed) -->
        <div v-else class="table-container">
          <table class="custom-data-table">
            <thead>
              <tr>
                <th style="width: 25%;">Sản phẩm</th>
                <th style="width: 20%;">Khách hàng</th>
                <th style="width: 30%;">Đánh giá & Nội dung</th>
                <th style="width: 13%;">Trạng thái</th>
                <th style="width: 12%; text-align: center;">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="loading">
                <td colspan="5" class="loading-td">
                  <div class="spinner-inline"></div>
                  <span>Đang tải danh sách toàn bộ đánh giá...</span>
                </td>
              </tr>
              <tr v-else-if="sortedAllReviewsList.length === 0">
                <td colspan="5" class="empty-td">
                  <div class="empty-state-icon">💬</div>
                  <p>Không có đánh giá nào phù hợp với bộ lọc.</p>
                  <button @click="resetFilters" class="btn-retry">Xóa bộ lọc</button>
                </td>
              </tr>
              <tr 
                v-else 
                v-for="rev in sortedAllReviewsList" 
                :key="'all-' + rev.id" 
                class="table-row"
                :class="{ 'row-hidden': rev.trangThai === 0 }"
              >
                <!-- Product Column -->
                <td>
                  <div class="product-cell-info">
                    <img 
                      :src="resolveImageUrl(rev.anhSanPham)" 
                      alt="Thumbnail" 
                      class="product-thumb-img" 
                      @error="handleImgError"
                    />
                    <div class="product-text-details">
                      <h4 class="product-name-title" :title="rev.tenSanPham">{{ rev.tenSanPham }}</h4>
                      <span class="product-code-sub">{{ rev.maSanPham }}</span>
                    </div>
                  </div>
                </td>

                <!-- Customer Column -->
                <td>
                  <div class="customer-cell">
                    <div class="user-avatar-sm">
                      {{ rev.tenNguoiDung ? rev.tenNguoiDung.charAt(0).toUpperCase() : 'U' }}
                    </div>
                    <div class="customer-info-col">
                      <span class="customer-name font-semibold">{{ rev.tenNguoiDung || 'Khách hàng' }}</span>
                      <span v-if="rev.maHoaDon" class="order-link-badge">
                        🛒 {{ rev.maHoaDon }}
                      </span>
                      <span class="text-xs text-slate-400">{{ formatDate(rev.ngayTao) }}</span>
                    </div>
                  </div>
                </td>

                <!-- Review Content Column -->
                <td>
                  <div class="review-preview-cell">
                    <div class="stars-gold-mini">
                      <span v-for="s in 5" :key="s" :class="['star-sm', s <= rev.soSao ? 'active' : '']">★</span>
                      <span class="score-number font-bold ml-1">({{ rev.soSao }}/5)</span>
                    </div>
                    <p class="review-snippet-text">{{ rev.noiDung || 'Khách hàng không để lại nhận xét bằng chữ.' }}</p>
                    
                    <!-- Attached Photos -->
                    <div v-if="parseImages(rev.hinhAnh).length > 0" class="review-photos-mini-row">
                      <img 
                        v-for="(img, idx) in parseImages(rev.hinhAnh)" 
                        :key="idx" 
                        :src="resolveImageUrl(img)" 
                        alt="Photo" 
                        class="thumb-photo-clickable"
                        @click="openLightbox(resolveImageUrl(img))"
                        @error="handleImgError"
                      />
                    </div>

                    <!-- Store Reply Preview -->
                    <div v-if="rev.phanHoiAdmin" class="store-reply-preview-box">
                      <span class="reply-tag-admin">💬 Phản hồi GOFIT:</span>
                      <span class="reply-text-short">{{ rev.phanHoiAdmin }}</span>
                    </div>
                  </div>
                </td>

                <!-- Status Column -->
                <td>
                  <button 
                    @click="toggleReviewStatus(rev)" 
                    :class="['btn-status-pill', rev.trangThai === 1 ? 'status-visible' : 'status-hidden']"
                    :title="rev.trangThai === 1 ? 'Click để ẩn đánh giá' : 'Click để hiển thị lại'"
                  >
                    {{ rev.trangThai === 1 ? '👁️ Đang hiển thị' : '🙈 Đã ẩn' }}
                  </button>
                </td>

                <!-- Action Column -->
                <td class="text-center">
                  <div class="action-buttons-group">
                    <button 
                      @click="startReply(rev)" 
                      class="btn-icon-action btn-reply" 
                      :title="rev.phanHoiAdmin ? 'Sửa phản hồi shop' : 'Thêm phản hồi cho khách'"
                    >
                      💬
                    </button>
                    <button 
                      @click="deleteReview(rev.id)" 
                      class="btn-icon-action btn-delete" 
                      title="Xóa đánh giá này"
                    >
                      🗑️
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- PRODUCT REVIEW DETAIL MODAL -->
    <div v-if="showDetailModal" class="modal-backdrop-overlay" @click.self="showDetailModal = false">
      <div class="modal-content-card">
        <!-- Modal Header -->
        <div class="modal-header">
          <div class="header-prod-info">
            <img 
              :src="resolveImageUrl(selectedProduct?.anhSanPham)" 
              class="modal-prod-img" 
              @error="handleImgError"
            />
            <div>
              <h3 class="modal-prod-title">{{ selectedProduct?.tenSanPham }}</h3>
              <div class="modal-meta-row">
                <span class="modal-prod-code">Mã SP: {{ selectedProduct?.maSanPham }}</span>
                <span class="modal-rating-badge">
                  {{ productDetailStats?.diemTrungBinh || selectedProduct?.diemTrungBinh || 5.0 }} ★ ({{ productDetailStats?.soDanhGia || selectedProduct?.soDanhGia || 0 }} lượt đánh giá)
                </span>
              </div>
            </div>
          </div>
          <button @click="showDetailModal = false" class="btn-modal-close">×</button>
        </div>

        <div class="modal-body-scrollable">
          <!-- Rating Breakdown Progress Card -->
          <div class="rating-breakdown-card" v-if="productDetailStats">
            <div class="breakdown-score-col">
              <div class="score-large">{{ productDetailStats.diemTrungBinh }}</div>
              <div class="stars-gold-row">
                <span v-for="s in 5" :key="s" :class="{ active: s <= Math.round(productDetailStats.diemTrungBinh) }">★</span>
              </div>
              <span class="breakdown-total">{{ productDetailStats.soDanhGia }} đánh giá</span>
            </div>

            <div class="breakdown-bars-col">
              <div v-for="star in [5, 4, 3, 2, 1]" :key="star" class="bar-row">
                <span class="bar-lbl">{{ star }} ★</span>
                <div class="bar-track">
                  <div 
                    class="bar-fill" 
                    :style="{ width: ((productDetailStats['soSao' + star] || 0) / (productDetailStats.soDanhGia || 1) * 100) + '%' }"
                  ></div>
                </div>
                <span class="bar-val">{{ productDetailStats['soSao' + star] || 0 }}</span>
              </div>
            </div>
          </div>

          <!-- Star Filter Tabs Bar -->
          <div class="filter-star-bar">
            <span class="filter-lbl">Lọc đánh giá:</span>
            <button 
              :class="['star-filter-btn', { active: modalStarFilter === 0 }]" 
              @click="filterModalStar(0)"
            >
              Tất cả ({{ productReviews.length }})
            </button>
            <button 
              v-for="star in [5, 4, 3, 2, 1]" 
              :key="star"
              :class="['star-filter-btn', { active: modalStarFilter === star }]"
              @click="filterModalStar(star)"
            >
              {{ star }} ★ ({{ productReviews.filter(r => r.soSao === star).length }})
            </button>
            <button 
              :class="['star-filter-btn', { active: modalStarFilter === -1 }]" 
              @click="filterModalStar(-1)"
            >
              📷 Có hình ảnh ({{ productReviews.filter(r => parseImages(r.hinhAnh).length > 0).length }})
            </button>
            <button 
              :class="['star-filter-btn', { active: modalStarFilter === -2 }]" 
              @click="filterModalStar(-2)"
            >
              💬 Chưa phản hồi ({{ productReviews.filter(r => !r.phanHoiAdmin || !r.phanHoiAdmin.trim()).length }})
            </button>
          </div>

          <!-- Reviews List -->
          <div v-if="loadingReviews" class="loading-box">
            <div class="spinner-inline"></div>
            <span>Đang tải danh sách đánh giá...</span>
          </div>
          <div v-else-if="filteredProductReviews.length === 0" class="empty-reviews-box">
            <span class="empty-icon">💬</span>
            <p>Không có đánh giá nào tương ứng với bộ lọc này.</p>
          </div>
          <div v-else class="reviews-list-container">
            <div 
              v-for="r in filteredProductReviews" 
              :key="r.id" 
              class="review-item-card"
              :class="{ hidden: r.trangThai === 0 }"
            >
              <!-- Review Item Header -->
              <div class="review-item-top">
                <div class="user-meta">
                  <div class="user-avatar-circle">
                    {{ r.tenNguoiDung ? r.tenNguoiDung.charAt(0).toUpperCase() : 'U' }}
                  </div>
                  <div>
                    <h5 class="user-name-title">{{ r.tenNguoiDung || 'Khách hàng' }}</h5>
                    <div class="user-sub-info">
                      <span class="review-date-stamp">{{ formatDate(r.ngayTao) }}</span>
                      <span v-if="r.maHoaDon" class="order-code-badge">Mã đơn: {{ r.maHoaDon }}</span>
                    </div>
                  </div>
                </div>

                <div class="star-badge-right">
                  <div class="stars-row">
                    <span v-for="s in 5" :key="s" :class="['star-item', s <= r.soSao ? 'active' : '']">★</span>
                  </div>
                  <div class="card-top-actions">
                    <button 
                      @click="toggleReviewStatus(r)" 
                      :class="['btn-toggle-status', r.trangThai === 1 ? 'visible' : 'hidden']"
                      :title="r.trangThai === 1 ? 'Ẩn đánh giá này khỏi cửa hàng' : 'Hiển thị đánh giá này'"
                    >
                      {{ r.trangThai === 1 ? '👁️ Đang hiển thị' : '🙈 Đã ẩn' }}
                    </button>
                    <button 
                      @click="deleteReview(r.id)" 
                      class="btn-delete-review-sm" 
                      title="Xóa đánh giá này"
                    >
                      🗑️
                    </button>
                  </div>
                </div>
              </div>

              <!-- Review Content -->
              <div class="review-body-text">
                <p class="comment-p">{{ r.noiDung || 'Khách hàng không để lại lời nhắn.' }}</p>
                
                <!-- Review Photos Gallery -->
                <div v-if="parseImages(r.hinhAnh).length > 0" class="review-photos-grid">
                  <img 
                    v-for="(imgUrl, idx) in parseImages(r.hinhAnh)" 
                    :key="idx" 
                    :src="resolveImageUrl(imgUrl)" 
                    alt="Customer photo" 
                    class="customer-photo-thumb" 
                    @click="openLightbox(resolveImageUrl(imgUrl))"
                    @error="handleImgError"
                  />
                </div>
              </div>

              <!-- Store Reply Section -->
              <div class="store-reply-container">
                <div v-if="r.phanHoiAdmin && replyingReviewId !== r.id" class="existing-reply-box">
                  <div class="reply-header">
                    <span class="store-badge">🏬 Phản hồi từ GOFIT Store:</span>
                    <span class="reply-time">{{ formatDate(r.thoiGianPhanHoi) }}</span>
                    <div class="reply-actions-right">
                      <button @click="startReply(r)" class="btn-edit-reply">✏️ Sửa</button>
                      <button @click="deleteReply(r.id)" class="btn-delete-reply">🗑️ Xóa</button>
                    </div>
                  </div>
                  <p class="reply-text-val">{{ r.phanHoiAdmin }}</p>
                </div>

                <div v-else-if="replyingReviewId === r.id" class="reply-input-form">
                  <textarea 
                    v-model="replyText" 
                    placeholder="Nhập nội dung phản hồi của cửa hàng cho khách hàng..." 
                    class="reply-textarea"
                    rows="3"
                  ></textarea>
                  <div class="reply-form-actions">
                    <button @click="cancelReply" class="btn-cancel-reply">Hủy</button>
                    <button 
                      @click="submitReply(r.id)" 
                      class="btn-submit-reply" 
                      :disabled="submittingReply"
                    >
                      {{ submittingReply ? 'Đang gửi...' : 'Gửi phản hồi' }}
                    </button>
                  </div>
                </div>

                <div v-else class="no-reply-row">
                  <button @click="startReply(r)" class="btn-add-reply">+ Phản hồi khách hàng</button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="modal-footer">
          <button @click="showDetailModal = false" class="btn-close-modal-footer">Đóng</button>
        </div>
      </div>
    </div>

    <!-- IMAGE LIGHTBOX VIEWER -->
    <div v-if="lightboxImage" class="lightbox-overlay" @click.self="closeLightbox">
      <div class="lightbox-content">
        <button @click="closeLightbox" class="btn-lightbox-close">×</button>
        <img :src="lightboxImage" alt="Zoomed review photo" class="lightbox-img" />
      </div>
    </div>
  </AdminLayout>
</template>

<style scoped>
.reviews-page {
  padding: 1.5rem 2rem;
  background-color: #f8fafc;
  min-height: calc(100vh - 70px);
}

.breadcrumb-bar {
  font-size: 0.85rem;
  margin-bottom: 1.25rem;
}
.crumb-sub { color: #64748b; }
.crumb-active { color: #0f172a; font-weight: 700; }

/* 4 KPI CARDS GRID */
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 1.25rem;
  margin-bottom: 1.75rem;
}

.kpi-card {
  background: #ffffff;
  border-radius: 16px;
  border: 1px solid #e2e8f0;
  padding: 1.25rem 1.5rem;
  display: flex;
  align-items: center;
  gap: 1.25rem;
  box-shadow: 0 2px 4px rgba(0,0,0,0.03);
  transition: transform 0.2s, box-shadow 0.2s;
}

.kpi-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(0,0,0,0.06);
}

.kpi-icon-box {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  background: #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.6rem;
  flex-shrink: 0;
}

.card-total .kpi-icon-box { background: #eff6ff; }
.card-avg .kpi-icon-box { background: #fffbeb; }
.card-five-star .kpi-icon-box { background: #fdf2f8; }
.card-pending .kpi-icon-box { background: #f0fdf4; }
.card-pending.has-pending .kpi-icon-box { background: #fef2f2; }

.kpi-content {
  display: flex;
  flex-direction: column;
}

.kpi-label {
  font-size: 0.82rem;
  font-weight: 600;
  color: #64748b;
  margin-bottom: 0.2rem;
}

.kpi-value {
  font-size: 1.5rem;
  font-weight: 900;
  color: #0f172a;
  line-height: 1.2;
  display: flex;
  align-items: baseline;
  gap: 0.4rem;
}

.rating-highlight {
  color: #ea580c;
}

.star-gold {
  color: #f59e0b;
  font-size: 1.25rem;
}

.kpi-badge-pct {
  font-size: 0.8rem;
  font-weight: 700;
  color: #10b981;
  background: #ecfdf5;
  padding: 0.1rem 0.45rem;
  border-radius: 6px;
}

.kpi-sub {
  font-size: 0.75rem;
  color: #94a3b8;
  margin-top: 0.25rem;
}

/* MAIN CARD CONTAINER */
.reviews-card-wrapper {
  background: #ffffff;
  border-radius: 20px;
  border: 1px solid #e2e8f0;
  padding: 1.75rem 2rem;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
}

.reviews-top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.25rem;
  gap: 1.5rem;
  flex-wrap: wrap;
}

.header-left-col {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.page-title {
  font-size: 1.5rem;
  font-weight: 800;
  color: #0f172a;
  margin: 0;
}

.header-count-tag {
  background: #eff6ff;
  color: #2563eb;
  font-size: 0.8rem;
  font-weight: 700;
  padding: 0.25rem 0.65rem;
  border-radius: 12px;
}

.header-controls-col {
  display: flex;
  align-items: center;
  gap: 1rem;
}

/* Search Box matching Screenshot */
.search-box-wrapper {
  position: relative;
  width: 320px;
}

.search-icon {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 0.9rem;
  opacity: 0.5;
}

.search-input {
  width: 100%;
  padding: 0.6rem 2.2rem 0.6rem 2.4rem;
  border-radius: 20px;
  border: 1px solid #cbd5e1;
  font-size: 0.88rem;
  outline: none;
  background: #ffffff;
  transition: all 0.2s;
}

.search-input:focus {
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.btn-clear-search {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  background: transparent;
  border: none;
  font-size: 1.1rem;
  color: #94a3b8;
  cursor: pointer;
}

/* Dropdown Mode Select matching Screenshot */
.mode-select {
  padding: 0.6rem 1.25rem;
  border-radius: 20px;
  border: 1px solid #cbd5e1;
  font-size: 0.88rem;
  font-weight: 700;
  color: #334155;
  outline: none;
  background: #ffffff;
  cursor: pointer;
  box-shadow: 0 1px 2px rgba(0,0,0,0.05);
}

/* Filter Sub-Bar */
.filter-sub-bar {
  display: flex;
  align-items: center;
  gap: 1.25rem;
  padding: 0.85rem 1.25rem;
  background: #f8fafc;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  margin-bottom: 1.5rem;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.filter-lbl {
  font-size: 0.82rem;
  font-weight: 700;
  color: #475569;
}

.filter-dropdown {
  padding: 0.4rem 0.75rem;
  border-radius: 8px;
  border: 1px solid #cbd5e1;
  font-size: 0.82rem;
  font-weight: 600;
  color: #334155;
  outline: none;
  background: #ffffff;
  cursor: pointer;
}

.btn-reset-filters {
  background: #ffffff;
  border: 1px solid #cbd5e1;
  color: #64748b;
  padding: 0.4rem 0.85rem;
  border-radius: 8px;
  font-size: 0.8rem;
  font-weight: 700;
  cursor: pointer;
  margin-left: auto;
}

.btn-reset-filters:hover {
  background: #f1f5f9;
  color: #0f172a;
}

/* DATA TABLE */
.table-container {
  overflow-x: auto;
}

.custom-data-table {
  width: 100%;
  border-collapse: collapse;
}

.custom-data-table th {
  text-align: left;
  font-size: 0.82rem;
  font-weight: 700;
  color: #64748b;
  padding: 1rem;
  border-bottom: 1.5px solid #e2e8f0;
  background: #fafafa;
}

.custom-data-table td {
  padding: 1.1rem 1rem;
  border-bottom: 1px solid #f1f5f9;
  font-size: 0.9rem;
  color: #1e293b;
  vertical-align: middle;
}

.table-row:hover {
  background-color: #f8fafc;
}

.table-row.row-hidden {
  opacity: 0.6;
  background: #fafafa;
}

/* Product Info Cell matching Screenshot */
.product-cell-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.product-thumb-img {
  width: 52px;
  height: 52px;
  border-radius: 10px;
  object-fit: cover;
  border: 1px solid #e2e8f0;
  background: #ffffff;
  padding: 2px;
  flex-shrink: 0;
}

.product-text-details {
  display: flex;
  flex-direction: column;
}

.product-name-title {
  font-size: 0.92rem;
  font-weight: 700;
  color: #0f172a;
  margin: 0 0 0.25rem;
  line-height: 1.35;
  cursor: pointer;
}

.product-name-title:hover {
  color: #2563eb;
}

.product-meta-row {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.product-code-sub {
  font-size: 0.78rem;
  color: #64748b;
  font-weight: 600;
}

.badge-unreplied-mini {
  background: #fef2f2;
  color: #ef4444;
  border: 1px solid #fecaca;
  font-size: 0.7rem;
  font-weight: 700;
  padding: 0.05rem 0.4rem;
  border-radius: 4px;
}

.badge-count-pill {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.85rem;
  font-weight: 700;
  background: #f1f5f9;
  color: #64748b;
}

.badge-count-pill.has-count {
  background: #eff6ff;
  color: #2563eb;
}

/* Star Rating Pill matching Screenshot (e.g. 5★) */
.star-rating-pill {
  display: inline-flex;
  align-items: center;
  gap: 0.25rem;
  font-weight: 900;
  color: #ea580c;
  font-size: 0.95rem;
  background: #fff7ed;
  padding: 0.25rem 0.65rem;
  border-radius: 12px;
  border: 1px solid #ffedd5;
}

.star-rating-pill.five-star {
  color: #d97706;
  background: #fef3c7;
  border-color: #fde68a;
}

.star-icon {
  color: #f59e0b;
}

.text-date-col {
  font-size: 0.85rem;
  color: #64748b;
}

.btn-action-view {
  background: #f1f5f9;
  border: 1px solid #cbd5e1;
  border-radius: 50%;
  width: 36px;
  height: 36px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 1rem;
  transition: all 0.15s;
}

.btn-action-view:hover {
  background: #2563eb;
  color: #ffffff;
  border-color: #2563eb;
  transform: scale(1.1);
}

/* Customer Cell in All Reviews View */
.customer-cell {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.user-avatar-sm {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #3b82f6;
  color: #ffffff;
  font-weight: 800;
  font-size: 0.9rem;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.customer-info-col {
  display: flex;
  flex-direction: column;
}

.customer-name {
  font-size: 0.88rem;
  font-weight: 700;
  color: #0f172a;
}

.order-link-badge {
  font-size: 0.75rem;
  background: #eff6ff;
  color: #2563eb;
  padding: 0.1rem 0.4rem;
  border-radius: 4px;
  font-weight: 600;
  margin: 0.15rem 0;
  display: inline-block;
}

/* Review Preview Cell */
.review-preview-cell {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.stars-gold-mini {
  color: #cbd5e1;
  font-size: 0.85rem;
}

.star-sm.active {
  color: #f59e0b;
}

.review-snippet-text {
  margin: 0;
  font-size: 0.88rem;
  color: #334155;
  line-height: 1.4;
}

.review-photos-mini-row {
  display: flex;
  gap: 0.4rem;
  margin-top: 0.25rem;
}

.thumb-photo-clickable {
  width: 44px;
  height: 44px;
  border-radius: 6px;
  object-fit: cover;
  border: 1px solid #e2e8f0;
  cursor: pointer;
  transition: transform 0.15s;
}

.thumb-photo-clickable:hover {
  transform: scale(1.1);
  border-color: #2563eb;
}

.store-reply-preview-box {
  background: #f0f9ff;
  border-left: 3px solid #0284c7;
  padding: 0.35rem 0.6rem;
  border-radius: 4px;
  font-size: 0.8rem;
  color: #0369a1;
  margin-top: 0.25rem;
}

.reply-tag-admin {
  font-weight: 800;
  margin-right: 0.35rem;
}

/* Status Pill */
.btn-status-pill {
  padding: 0.3rem 0.75rem;
  border-radius: 20px;
  font-size: 0.78rem;
  font-weight: 700;
  cursor: pointer;
  border: 1px solid transparent;
  transition: all 0.2s;
}

.status-visible {
  background: #ecfdf5;
  color: #059669;
  border-color: #a7f3d0;
}

.status-hidden {
  background: #f1f5f9;
  color: #64748b;
  border-color: #cbd5e1;
}

/* Action Buttons Group */
.action-buttons-group {
  display: flex;
  justify-content: center;
  gap: 0.4rem;
}

.btn-icon-action {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  border: 1px solid #cbd5e1;
  background: #ffffff;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 0.85rem;
  transition: all 0.15s;
}

.btn-icon-action:hover {
  background: #f1f5f9;
  transform: scale(1.1);
}

.btn-delete:hover {
  background: #fef2f2;
  border-color: #f87171;
}

/* LOADING & EMPTY STATES */
.loading-td, .empty-td {
  text-align: center;
  padding: 3.5rem 1rem;
  color: #64748b;
}

.spinner-inline {
  width: 24px;
  height: 24px;
  border: 3px solid #e2e8f0;
  border-top-color: #2563eb;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin: 0 auto 0.75rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-state-icon {
  font-size: 2.5rem;
  margin-bottom: 0.5rem;
}

.btn-retry {
  background: #2563eb;
  color: #ffffff;
  border: none;
  padding: 0.45rem 1rem;
  border-radius: 8px;
  font-weight: 700;
  font-size: 0.85rem;
  cursor: pointer;
  margin-top: 0.5rem;
}

/* DETAIL MODAL STYLING */
.modal-backdrop-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(15, 23, 42, 0.6);
  backdrop-filter: blur(4px);
  z-index: 999;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1.5rem;
}

.modal-content-card {
  background: #ffffff;
  border-radius: 20px;
  width: 100%;
  max-width: 850px;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.15);
  overflow: hidden;
}

.modal-header {
  padding: 1.25rem 1.75rem;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #f8fafc;
}

.header-prod-info {
  display: flex;
  align-items: center;
  gap: 1.25rem;
}

.modal-prod-img {
  width: 58px;
  height: 58px;
  border-radius: 10px;
  object-fit: cover;
  border: 1px solid #e2e8f0;
}

.modal-prod-title {
  margin: 0 0 0.25rem;
  font-size: 1.15rem;
  font-weight: 800;
  color: #0f172a;
}

.modal-meta-row {
  display: flex;
  align-items: center;
  gap: 0.85rem;
}

.modal-prod-code {
  font-size: 0.82rem;
  color: #64748b;
  font-weight: 600;
}

.modal-rating-badge {
  font-size: 0.82rem;
  font-weight: 800;
  color: #ea580c;
  background: #fff7ed;
  padding: 0.15rem 0.5rem;
  border-radius: 6px;
}

.btn-modal-close {
  background: transparent;
  border: none;
  font-size: 1.75rem;
  color: #64748b;
  cursor: pointer;
}

.modal-body-scrollable {
  padding: 1.5rem 1.75rem;
  overflow-y: auto;
  flex-grow: 1;
}

/* Rating Breakdown Card inside Modal */
.rating-breakdown-card {
  display: flex;
  align-items: center;
  gap: 2rem;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 1.25rem 1.5rem;
  margin-bottom: 1.5rem;
}

.breakdown-score-col {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-right: 2rem;
  border-right: 1px solid #cbd5e1;
  min-width: 140px;
}

.breakdown-score-col .score-large {
  font-size: 2.75rem;
  font-weight: 900;
  color: #ea580c;
  line-height: 1;
}

.stars-gold-row {
  color: #cbd5e1;
  font-size: 1.1rem;
  margin: 0.35rem 0;
}

.stars-gold-row .active {
  color: #f59e0b;
}

.breakdown-total {
  font-size: 0.8rem;
  color: #64748b;
  font-weight: 600;
}

.breakdown-bars-col {
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.bar-row {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  font-size: 0.82rem;
}

.bar-lbl {
  width: 32px;
  font-weight: 700;
  color: #475569;
}

.bar-track {
  flex-grow: 1;
  height: 8px;
  background: #e2e8f0;
  border-radius: 4px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: #f59e0b;
  border-radius: 4px;
  transition: width 0.3s;
}

.bar-val {
  width: 24px;
  text-align: right;
  font-weight: 700;
  color: #64748b;
}

/* Modal Star Filters */
.filter-star-bar {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1.25rem;
  flex-wrap: wrap;
}

.star-filter-btn {
  background: #ffffff;
  border: 1px solid #cbd5e1;
  padding: 0.4rem 0.85rem;
  border-radius: 16px;
  font-size: 0.82rem;
  font-weight: 700;
  color: #475569;
  cursor: pointer;
}

.star-filter-btn.active {
  background: #2563eb;
  color: #ffffff;
  border-color: #2563eb;
}

.review-item-card {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  padding: 1.25rem;
  margin-bottom: 1.25rem;
  transition: all 0.2s;
}

.review-item-card.hidden {
  opacity: 0.5;
  background: #f8fafc;
}

.review-item-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 0.85rem;
}

.user-meta {
  display: flex;
  gap: 0.75rem;
  align-items: center;
}

.user-avatar-circle {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  background: #3b82f6;
  color: #ffffff;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-name-title {
  margin: 0 0 0.15rem;
  font-size: 0.95rem;
  font-weight: 800;
  color: #0f172a;
}

.user-sub-info {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.review-date-stamp {
  font-size: 0.78rem;
  color: #64748b;
}

.order-code-badge {
  font-size: 0.75rem;
  background: #eff6ff;
  color: #2563eb;
  padding: 0.1rem 0.4rem;
  border-radius: 4px;
  font-weight: 600;
}

.star-badge-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 0.35rem;
}

.star-item {
  color: #cbd5e1;
  font-size: 1.05rem;
}

.star-item.active {
  color: #f59e0b;
}

.card-top-actions {
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.btn-toggle-status {
  font-size: 0.75rem;
  padding: 0.2rem 0.6rem;
  border-radius: 12px;
  border: 1px solid #cbd5e1;
  cursor: pointer;
  background: #ffffff;
}

.btn-toggle-status.visible {
  color: #059669;
  border-color: #a7f3d0;
  background: #ecfdf5;
}

.btn-toggle-status.hidden {
  color: #64748b;
}

.btn-delete-review-sm {
  background: transparent;
  border: none;
  cursor: pointer;
  font-size: 0.9rem;
  padding: 0.2rem;
}

.comment-p {
  margin: 0 0 0.85rem;
  font-size: 0.92rem;
  color: #334155;
  line-height: 1.5;
}

.review-photos-grid {
  display: flex;
  gap: 0.6rem;
  flex-wrap: wrap;
  margin-bottom: 0.75rem;
}

.customer-photo-thumb {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  border: 1px solid #e2e8f0;
  cursor: pointer;
  transition: transform 0.15s;
}

.customer-photo-thumb:hover {
  transform: scale(1.06);
  border-color: #2563eb;
}

/* Store Reply Section */
.store-reply-container {
  margin-top: 1rem;
  padding-top: 0.85rem;
  border-top: 1px dashed #e2e8f0;
}

.existing-reply-box {
  background: #f0f9ff;
  border: 1px solid #bae6fd;
  border-radius: 10px;
  padding: 0.85rem 1rem;
}

.reply-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 0.35rem;
}

.store-badge {
  font-weight: 800;
  font-size: 0.85rem;
  color: #0284c7;
}

.reply-time {
  font-size: 0.75rem;
  color: #64748b;
  margin-left: 0.75rem;
}

.reply-actions-right {
  display: flex;
  gap: 0.5rem;
  margin-left: auto;
}

.reply-text-val {
  margin: 0.35rem 0 0;
  font-size: 0.88rem;
  color: #0c4a6e;
  line-height: 1.45;
}

.btn-edit-reply, .btn-delete-reply, .btn-add-reply {
  background: transparent;
  border: none;
  color: #2563eb;
  font-weight: 700;
  font-size: 0.8rem;
  cursor: pointer;
  padding: 0;
}

.btn-delete-reply {
  color: #ef4444;
}

.reply-textarea {
  width: 100%;
  border-radius: 10px;
  border: 1px solid #cbd5e1;
  padding: 0.65rem;
  font-size: 0.88rem;
  outline: none;
}

.reply-textarea:focus {
  border-color: #2563eb;
}

.reply-form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.5rem;
  margin-top: 0.5rem;
}

.btn-cancel-reply {
  background: #f1f5f9;
  border: 1px solid #cbd5e1;
  padding: 0.35rem 0.85rem;
  border-radius: 8px;
  font-size: 0.8rem;
  cursor: pointer;
}

.btn-submit-reply {
  background: #2563eb;
  color: #ffffff;
  border: none;
  padding: 0.35rem 1rem;
  border-radius: 8px;
  font-size: 0.8rem;
  font-weight: 700;
  cursor: pointer;
}

.modal-footer {
  padding: 1rem 1.75rem;
  border-top: 1px solid #e2e8f0;
  display: flex;
  justify-content: flex-end;
  background: #fafafa;
}

.btn-close-modal-footer {
  background: #f1f5f9;
  border: 1px solid #cbd5e1;
  padding: 0.5rem 1.25rem;
  border-radius: 10px;
  font-weight: 700;
  cursor: pointer;
}

/* LIGHTBOX OVERLAY */
.lightbox-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(0, 0, 0, 0.85);
  backdrop-filter: blur(5px);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
}

.lightbox-content {
  position: relative;
  max-width: 90vw;
  max-height: 90vh;
}

.lightbox-img {
  max-width: 100%;
  max-height: 85vh;
  border-radius: 12px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
  object-fit: contain;
}

.btn-lightbox-close {
  position: absolute;
  top: -40px;
  right: 0;
  background: transparent;
  border: none;
  color: #ffffff;
  font-size: 2rem;
  cursor: pointer;
}

/* TOAST NOTIFICATION */
.toast-notification {
  position: fixed;
  top: 24px;
  right: 24px;
  padding: 0.75rem 1.25rem;
  border-radius: 10px;
  display: flex;
  align-items: center;
  gap: 0.6rem;
  font-size: 0.88rem;
  font-weight: 700;
  z-index: 1001;
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
}

.toast-notification.success {
  background: #10b981;
  color: #ffffff;
}

.toast-notification.error {
  background: #ef4444;
  color: #ffffff;
}

.toast-icon {
  font-size: 1.1rem;
}

.fade-enter-active, .fade-leave-active {
  transition: opacity 0.3s, transform 0.3s;
}

.fade-enter-from, .fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>
