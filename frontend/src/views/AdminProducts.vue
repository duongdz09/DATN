<template>
  <AdminLayout>
    <div class="admin-products-page">
      <div class="page-header">
        <div>
          <h1 class="page-title">Quản lý Sản phẩm</h1>
          <p class="page-subtitle">Xem, thêm mới và cập nhật biến thể sản phẩm giày của bạn</p>
        </div>
        <router-link to="/admin/products/new" class="btn-primary-admin">+ Thêm sản phẩm</router-link>
      </div>

      <!-- Khung lọc và tìm kiếm -->
      <div class="filter-panel">
        <div class="search-box">
          <input 
            type="text" 
            v-model="filters.keyword" 
            placeholder="Tìm kiếm theo tên sản phẩm..." 
            class="input-search"
            @keyup.enter="searchProducts"
          />
        </div>
        <div class="filter-dropdowns">
          <select v-model="filters.brandId" class="select-filter" @change="searchProducts">
            <option :value="null">Tất cả thương hiệu</option>
            <option v-for="b in attributes.brands" :key="b.id" :value="b.id">{{ b.name }}</option>
          </select>

          <select v-model="filters.categoryId" class="select-filter" @change="searchProducts">
            <option :value="null">Tất cả danh mục</option>
            <option v-for="c in attributes.categories" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>
          
          <button @click="searchProducts" class="btn-search-trigger">Tìm kiếm</button>
        </div>
      </div>

      <!-- Danh sách sản phẩm -->
      <div class="panel-table">
        <div v-if="loading" class="loading-state">
          Đang tải danh sách...
        </div>
        <div v-else-if="products.length === 0" class="empty-state">
          Không tìm thấy sản phẩm nào.
        </div>
        <div v-else class="table-wrapper">
          <table class="products-table">
            <thead>
              <tr>
                <th>ẢNH</th>
                <th>TÊN SẢN PHẨM</th>
                <th>THƯƠNG HIỆU</th>
                <th>DANH MỤC</th>
                <th>ĐẾ / CHẤT LIỆU</th>
                <th>TRẠNG THÁI</th>
                <th>THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="product in products" :key="product.id">
                <td class="col-image">
                  <div class="img-placeholder">
                    <svg viewBox="0 0 100 100" width="36" height="36">
                      <path d="M15 65 L45 65 L75 55 L85 35 L75 25 L55 35 L40 50 Z" fill="#4e73df" stroke="#ffffff" stroke-width="1.5" />
                    </svg>
                  </div>
                </td>
                <td class="col-name">
                  <span class="product-title-text">{{ product.tenSanPham }}</span>
                </td>
                <td>{{ product.tenThuongHieu }}</td>
                <td>{{ product.tenDanhMuc }}</td>
                <td class="col-specs">
                  <span>{{ product.tenDeGiay }}</span><br>
                  <span class="sub-spec">{{ product.tenChatLieu }}</span>
                </td>
                <td>
                  <span :class="['badge-status', product.trangThai === 1 ? 'active' : 'inactive']">
                    {{ product.trangThai === 1 ? 'Đang bán' : 'Tạm ẩn' }}
                  </span>
                </td>
                <td class="col-actions">
                  <button @click="editProduct(product.id)" class="action-btn edit">Sửa</button>
                  <button @click="deleteProduct(product.id)" class="action-btn delete">Ẩn</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Phân trang -->
        <div class="pagination-bar" v-if="totalPages > 1">
          <button 
            :disabled="currentPage === 0" 
            @click="changePage(currentPage - 1)" 
            class="pag-btn"
          >
            Trước
          </button>
          <span class="pag-info">Trang {{ currentPage + 1 }} / {{ totalPages }}</span>
          <button 
            :disabled="currentPage === totalPages - 1" 
            @click="changePage(currentPage + 1)" 
            class="pag-btn"
          >
            Sau
          </button>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import api from '../utils/api';

const router = useRouter();
const products = ref([]);
const loading = ref(true);
const totalPages = ref(0);
const currentPage = ref(0);

const filters = ref({
  keyword: '',
  brandId: null,
  categoryId: null
});

const attributes = ref({
  brands: [],
  categories: []
});

onMounted(() => {
  fetchAttributes();
  fetchProducts();
});

async function fetchAttributes() {
  try {
    const response = await api.get('/admin/attributes');
    attributes.value.brands = response.data.brands;
    attributes.value.categories = response.data.categories;
  } catch (error) {
    console.error('Lỗi tải thuộc tính:', error);
  }
}

async function fetchProducts() {
  loading.value = true;
  try {
    const response = await api.get('/admin/products', {
      params: {
        keyword: filters.value.keyword || undefined,
        brandId: filters.value.brandId || undefined,
        categoryId: filters.value.categoryId || undefined,
        page: currentPage.value,
        size: 10
      }
    });
    products.value = response.data.content;
    totalPages.value = response.data.totalPages;
  } catch (error) {
    console.error('Lỗi tải sản phẩm:', error);
  } finally {
    loading.value = false;
  }
}

function searchProducts() {
  currentPage.value = 0;
  fetchProducts();
}

function changePage(page) {
  currentPage.value = page;
  fetchProducts();
}

function editProduct(id) {
  router.push(`/admin/products/${id}/edit`);
}

async function deleteProduct(id) {
  if (confirm('Bạn có chắc chắn muốn ẩn sản phẩm này không?')) {
    try {
      await api.delete(`/admin/products/${id}`);
      alert('Đã ẩn sản phẩm thành công!');
      fetchProducts();
    } catch (error) {
      alert('Không thể xóa sản phẩm. Vui lòng thử lại.');
    }
  }
}
</script>

<style scoped>
.admin-products-page {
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
  color: #1e293b;
}

.page-subtitle {
  font-size: 0.9rem;
  color: #64748b;
}

.btn-primary-admin {
  background-color: #4e73df;
  color: white;
  padding: 0.6rem 1.2rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.9rem;
  transition: all 0.2s ease;
}

.btn-primary-admin:hover {
  background-color: #2e59d9;
  box-shadow: 0 4px 12px rgba(78, 115, 223, 0.2);
}

/* Filter panel */
.filter-panel {
  background-color: white;
  border: 1px solid #e3e6f0;
  padding: 1.2rem;
  border-radius: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.search-box {
  flex-grow: 1;
  max-width: 400px;
}

.input-search {
  width: 100%;
  padding: 0.6rem 1rem;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  outline: none;
  font-size: 0.9rem;
}

.input-search:focus {
  border-color: #4e73df;
}

.filter-dropdowns {
  display: flex;
  gap: 0.8rem;
  align-items: center;
}

.select-filter {
  padding: 0.6rem 1rem;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  outline: none;
  font-size: 0.9rem;
  background-color: #ffffff;
}

.btn-search-trigger {
  background-color: #1e293b;
  color: white;
  padding: 0.6rem 1.2rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.9rem;
}

.btn-search-trigger:hover {
  background-color: #0f172a;
}

/* Panel Table */
.panel-table {
  background-color: white;
  border: 1px solid #e3e6f0;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
}

.loading-state, .empty-state {
  text-align: center;
  padding: 4rem 2rem;
  color: #64748b;
  font-weight: 500;
}

.table-wrapper {
  overflow-x: auto;
}

.products-table {
  width: 100%;
  border-collapse: collapse;
}

.products-table th, .products-table td {
  padding: 1rem 1.2rem;
  text-align: left;
  border-bottom: 1px solid #e3e6f0;
}

.products-table th {
  background-color: #f8f9fc;
  color: #64748b;
  font-weight: 700;
  font-size: 0.75rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.col-image {
  width: 80px;
}

.img-placeholder {
  width: 48px;
  height: 48px;
  background-color: #f1f5f9;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.product-title-text {
  font-weight: 600;
  color: #1e293b;
  font-size: 0.95rem;
}

.col-specs {
  font-size: 0.85rem;
  font-weight: 500;
}

.sub-spec {
  color: #64748b;
  font-size: 0.8rem;
}

.badge-status {
  font-size: 0.75rem;
  font-weight: 700;
  padding: 0.25rem 0.6rem;
  border-radius: 50px;
}

.badge-status.active {
  background-color: rgba(16, 185, 129, 0.12);
  color: #10b981;
}

.badge-status.inactive {
  background-color: rgba(239, 68, 68, 0.12);
  color: #ef4444;
}

.col-actions {
  display: flex;
  gap: 0.5rem;
}

.action-btn {
  padding: 0.4rem 0.8rem;
  border-radius: 6px;
  font-size: 0.85rem;
  font-weight: 600;
}

.action-btn.edit {
  background-color: rgba(78, 115, 223, 0.1);
  color: #4e73df;
}

.action-btn.edit:hover {
  background-color: #4e73df;
  color: white;
}

.action-btn.delete {
  background-color: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.action-btn.delete:hover {
  background-color: #ef4444;
  color: white;
}

/* Pagination */
.pagination-bar {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1.5rem;
  padding: 1rem;
  border-top: 1px solid #e3e6f0;
}

.pag-btn {
  background-color: #f1f5f9;
  color: #334155;
  padding: 0.4rem 1rem;
  font-weight: 600;
  border-radius: 6px;
  font-size: 0.85rem;
}

.pag-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pag-info {
  font-size: 0.85rem;
  color: #64748b;
  font-weight: 500;
}
</style>
