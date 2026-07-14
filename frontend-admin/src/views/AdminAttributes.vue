<template>
  <AdminLayout>
    <div class="admin-attributes-page">
      <!-- Page Header -->
      <div class="page-header">
        <div>
          <h1 class="page-title">Quản lý Thuộc tính</h1>
          <p class="page-subtitle">Quản lý các thuộc tính cơ bản của giày: thương hiệu, danh mục, chất liệu, đế giày, cổ giày, size và màu sắc</p>
        </div>
        <button @click="openCreateModal" class="btn-primary-admin">+ Thêm mới thuộc tính</button>
      </div>

      <!-- Tabs Navigation -->
      <div class="tabs-navigation">
        <button 
          v-for="t in tabs" 
          :key="t.key" 
          :class="['tab-btn', { active: activeTab === t.key }]"
          @click="selectTab(t.key)"
        >
          <span class="tab-icon">{{ t.icon }}</span>
          <span class="tab-text">{{ t.label }}</span>
        </button>
      </div>

      <!-- Tab Content Panel -->
      <div class="attributes-panel">
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải dữ liệu thuộc tính...</p>
        </div>
        <div v-else class="table-wrapper">
          <!-- 1. Bảng Thương Hiệu -->
          <table class="attrs-table" v-if="activeTab === 'brands'">
            <thead>
              <tr>
                <th class="col-id">ID</th>
                <th>TÊN THƯƠNG HIỆU</th>
                <th>XUẤT XỨ</th>
                <th>MÔ TẢ</th>
                <th class="col-actions">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in items" :key="item.id">
                <td>#{{ item.id }}</td>
                <td class="font-bold text-dark">{{ item.tenThuongHieu }}</td>
                <td><span class="badge-origin">{{ item.xuatXu || 'Chưa rõ' }}</span></td>
                <td class="text-muted text-truncate">{{ item.moTa || 'Không có mô tả' }}</td>
                <td class="col-actions-cell">
                  <button @click="openEditModal(item)" class="btn-action edit" title="Sửa">✏️</button>
                  <button @click="deleteItem(item.id)" class="btn-action delete" title="Xóa">🗑️</button>
                </td>
              </tr>
              <tr v-if="items.length === 0">
                <td colspan="5" class="empty-row">Không có dữ liệu thương hiệu nào.</td>
              </tr>
            </tbody>
          </table>

          <!-- 2. Bảng Danh Mục -->
          <table class="attrs-table" v-else-if="activeTab === 'categories'">
            <thead>
              <tr>
                <th class="col-id">ID</th>
                <th>TÊN DANH MỤC</th>
                <th>ĐƯỜNG DẪN TĨNH (SLUG)</th>
                <th class="col-actions">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in items" :key="item.id">
                <td>#{{ item.id }}</td>
                <td class="font-bold text-dark">{{ item.tenDanhMuc }}</td>
                <td class="text-slug">/{{ item.duongDanTinh }}</td>
                <td class="col-actions-cell">
                  <button @click="openEditModal(item)" class="btn-action edit" title="Sửa">✏️</button>
                  <button @click="deleteItem(item.id)" class="btn-action delete" title="Xóa">🗑️</button>
                </td>
              </tr>
              <tr v-if="items.length === 0">
                <td colspan="4" class="empty-row">Không có dữ liệu danh mục nào.</td>
              </tr>
            </tbody>
          </table>

          <!-- 3. Bảng Đế Giày -->
          <table class="attrs-table" v-else-if="activeTab === 'soles'">
            <thead>
              <tr>
                <th class="col-id">ID</th>
                <th>TÊN ĐẾ GIÀY</th>
                <th class="col-actions">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in items" :key="item.id">
                <td>#{{ item.id }}</td>
                <td class="font-bold text-dark">{{ item.tenDeGiay }}</td>
                <td class="col-actions-cell">
                  <button @click="openEditModal(item)" class="btn-action edit" title="Sửa">✏️</button>
                  <button @click="deleteItem(item.id)" class="btn-action delete" title="Xóa">🗑️</button>
                </td>
              </tr>
              <tr v-if="items.length === 0">
                <td colspan="3" class="empty-row">Không có dữ liệu đế giày nào.</td>
              </tr>
            </tbody>
          </table>

          <!-- 4. Bảng Chất Liệu -->
          <table class="attrs-table" v-else-if="activeTab === 'materials'">
            <thead>
              <tr>
                <th class="col-id">ID</th>
                <th>TÊN CHẤT LIỆU</th>
                <th class="col-actions">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in items" :key="item.id">
                <td>#{{ item.id }}</td>
                <td class="font-bold text-dark">{{ item.tenChatLieu }}</td>
                <td class="col-actions-cell">
                  <button @click="openEditModal(item)" class="btn-action edit" title="Sửa">✏️</button>
                  <button @click="deleteItem(item.id)" class="btn-action delete" title="Xóa">🗑️</button>
                </td>
              </tr>
              <tr v-if="items.length === 0">
                <td colspan="3" class="empty-row">Không có dữ liệu chất liệu nào.</td>
              </tr>
            </tbody>
          </table>

          <!-- 5. Bảng Cổ Giày -->
          <table class="attrs-table" v-else-if="activeTab === 'collars'">
            <thead>
              <tr>
                <th class="col-id">ID</th>
                <th>TÊN THIẾT KẾ CỔ GIÀY</th>
                <th class="col-actions">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in items" :key="item.id">
                <td>#{{ item.id }}</td>
                <td class="font-bold text-dark">{{ item.tenCoGiay }}</td>
                <td class="col-actions-cell">
                  <button @click="openEditModal(item)" class="btn-action edit" title="Sửa">✏️</button>
                  <button @click="deleteItem(item.id)" class="btn-action delete" title="Xóa">🗑️</button>
                </td>
              </tr>
              <tr v-if="items.length === 0">
                <td colspan="3" class="empty-row">Không có dữ liệu cổ giày nào.</td>
              </tr>
            </tbody>
          </table>

          <!-- 6. Bảng Kích Cỡ -->
          <table class="attrs-table" v-else-if="activeTab === 'sizes'">
            <thead>
              <tr>
                <th class="col-id">ID</th>
                <th>GIÁ TRỊ SIZE</th>
                <th class="col-actions">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in items" :key="item.id">
                <td>#{{ item.id }}</td>
                <td class="font-bold text-dark">Size {{ item.giaTri }}</td>
                <td class="col-actions-cell">
                  <button @click="openEditModal(item)" class="btn-action edit" title="Sửa">✏️</button>
                  <button @click="deleteItem(item.id)" class="btn-action delete" title="Xóa">🗑️</button>
                </td>
              </tr>
              <tr v-if="items.length === 0">
                <td colspan="3" class="empty-row">Không có dữ liệu kích cỡ nào.</td>
              </tr>
            </tbody>
          </table>

          <!-- 7. Bảng Màu Sắc -->
          <table class="attrs-table" v-else-if="activeTab === 'colors'">
            <thead>
              <tr>
                <th class="col-id">ID</th>
                <th>TÊN MÀU</th>
                <th>MÃ HEX</th>
                <th>BẢN XEM TRƯỚC</th>
                <th class="col-actions">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in items" :key="item.id">
                <td>#{{ item.id }}</td>
                <td class="font-bold text-dark">{{ item.tenMau }}</td>
                <td class="text-hex"><code>{{ item.maHex }}</code></td>
                <td>
                  <span class="color-preview-circle" :style="{ backgroundColor: item.maHex }"></span>
                </td>
                <td class="col-actions-cell">
                  <button @click="openEditModal(item)" class="btn-action edit" title="Sửa">✏️</button>
                  <button @click="deleteItem(item.id)" class="btn-action delete" title="Xóa">🗑️</button>
                </td>
              </tr>
              <tr v-if="items.length === 0">
                <td colspan="5" class="empty-row">Không có dữ liệu màu sắc nào.</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- Sleek Attribute Edit/Create Modal Overlay -->
      <div class="modal-overlay" v-if="showModal" @click.self="closeModal">
        <div class="modal-card">
          <div class="modal-header">
            <h3>{{ isEdit ? 'Cập nhật Thuộc tính' : 'Thêm mới Thuộc tính' }} ({{ currentTabLabel }})</h3>
            <button class="close-modal-btn" @click="closeModal">&times;</button>
          </div>
          
          <form @submit.prevent="submitForm">
            <div class="modal-body">
              <!-- Error message in modal -->
              <div class="modal-error" v-if="modalError">⚠️ {{ modalError }}</div>

              <!-- Fields for Brand -->
              <template v-if="activeTab === 'brands'">
                <div class="form-group">
                  <label class="form-label required">Tên thương hiệu</label>
                  <input type="text" v-model="form.tenThuongHieu" class="form-input" placeholder="Ví dụ: Nike, Adidas" required />
                </div>
                <div class="form-group">
                  <label class="form-label">Xuất xứ</label>
                  <input type="text" v-model="form.xuatXu" class="form-input" placeholder="Ví dụ: Mỹ, Đức, Việt Nam" />
                </div>
                <div class="form-group">
                  <label class="form-label">Mô tả chi tiết</label>
                  <textarea v-model="form.moTa" class="form-textarea" rows="3" placeholder="Thông tin giới thiệu về hãng..."></textarea>
                </div>
              </template>

              <!-- Fields for Category -->
              <template v-else-if="activeTab === 'categories'">
                <div class="form-group">
                  <label class="form-label required">Tên danh mục</label>
                  <input type="text" v-model="form.tenDanhMuc" class="form-input" placeholder="Ví dụ: Giày Chạy Bộ, Sneaker" required />
                </div>
                <div class="form-group">
                  <label class="form-label">Đường dẫn tĩnh (Slug) - Tự sinh nếu trống</label>
                  <input type="text" v-model="form.duongDanTinh" class="form-input" placeholder="Ví dụ: giay-chay-bo" />
                </div>
              </template>

              <!-- Fields for Sole -->
              <template v-else-if="activeTab === 'soles'">
                <div class="form-group">
                  <label class="form-label required">Tên loại đế giày</label>
                  <input type="text" v-model="form.tenDeGiay" class="form-input" placeholder="Ví dụ: Đế Cao su, Đế Carbon" required />
                </div>
              </template>

              <!-- Fields for Material -->
              <template v-else-if="activeTab === 'materials'">
                <div class="form-group">
                  <label class="form-label required">Tên chất liệu</label>
                  <input type="text" v-model="form.tenChatLieu" class="form-input" placeholder="Ví dụ: Da thật, Vải lưới (Mesh)" required />
                </div>
              </template>

              <!-- Fields for Collar -->
              <template v-else-if="activeTab === 'collars'">
                <div class="form-group">
                  <label class="form-label required">Tên kiểu cổ giày</label>
                  <input type="text" v-model="form.tenCoGiay" class="form-input" placeholder="Ví dụ: Cổ thấp (Low-top)" required />
                </div>
              </template>

              <!-- Fields for Size -->
              <template v-else-if="activeTab === 'sizes'">
                <div class="form-group">
                  <label class="form-label required">Giá trị Size (Số nguyên)</label>
                  <input type="number" v-model.number="form.giaTri" class="form-input" min="1" max="100" placeholder="Ví dụ: 40, 41" required />
                </div>
              </template>

              <!-- Fields for Color -->
              <template v-else-if="activeTab === 'colors'">
                <div class="form-group">
                  <label class="form-label required">Tên màu sắc</label>
                  <input type="text" v-model="form.tenMau" class="form-input" placeholder="Ví dụ: Đen, Trắng, Đỏ" required />
                </div>
                <div class="form-group">
                  <label class="form-label required">Mã màu HEX</label>
                  <div class="color-picker-group">
                    <input type="text" v-model="form.maHex" class="form-input color-hex-text" placeholder="Ví dụ: #FFFFFF" required />
                    <input type="color" v-model="form.maHex" class="color-picker-input" />
                  </div>
                </div>
              </template>
            </div>
            
            <div class="modal-footer">
              <button type="button" class="btn-modal-cancel" @click="closeModal">Hủy bỏ</button>
              <button type="submit" class="btn-modal-submit" :disabled="saving">
                {{ saving ? 'Đang lưu...' : 'Lưu lại' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import AdminLayout from '../components/AdminLayout.vue';
import * as attributeService from '../services/attributeService';

const activeTab = ref('brands');
const items = ref([]);
const loading = ref(true);
const saving = ref(false);

// Modal state
const showModal = ref(false);
const isEdit = ref(false);
const selectedItemId = ref(null);
const modalError = ref('');

const form = ref({});

const tabs = [
  { key: 'brands', label: 'Thương hiệu', icon: '🏷️' },
  { key: 'categories', label: 'Danh mục', icon: '📁' },
  { key: 'soles', label: 'Đế giày', icon: '👞' },
  { key: 'materials', label: 'Chất liệu', icon: '🧵' },
  { key: 'collars', label: 'Cổ giày', icon: '📐' },
  { key: 'sizes', label: 'Kích cỡ', icon: '📏' },
  { key: 'colors', label: 'Màu sắc', icon: '🎨' }
];

const currentTabLabel = computed(() => {
  const tab = tabs.find(t => t.key === activeTab.value);
  return tab ? tab.label : '';
});

onMounted(() => {
  fetchTabItems();
});

function selectTab(tabKey) {
  activeTab.value = tabKey;
  fetchTabItems();
}

async function fetchTabItems() {
  loading.value = true;
  try {
    const response = await attributeService.getAttributeItems(activeTab.value);
    items.value = response.data;
  } catch (error) {
    console.error(`Lỗi nạp thuộc tính ${activeTab.value}:`, error);
  } finally {
    loading.value = false;
  }
}

// Modal open/close
function openCreateModal() {
  isEdit.value = false;
  selectedItemId.value = null;
  modalError.value = '';
  
  // Set default values depending on activeTab
  if (activeTab.value === 'colors') {
    form.value = { tenMau: '', maHex: '#000000' };
  } else if (activeTab.value === 'sizes') {
    form.value = { giaTri: 40 };
  } else if (activeTab.value === 'categories') {
    form.value = { tenDanhMuc: '', duongDanTinh: '' };
  } else if (activeTab.value === 'brands') {
    form.value = { tenThuongHieu: '', xuatXu: '', moTa: '' };
  } else if (activeTab.value === 'soles') {
    form.value = { tenDeGiay: '' };
  } else if (activeTab.value === 'materials') {
    form.value = { tenChatLieu: '' };
  } else if (activeTab.value === 'collars') {
    form.value = { tenCoGiay: '' };
  }
  
  showModal.value = true;
}

function openEditModal(item) {
  isEdit.value = true;
  selectedItemId.value = item.id;
  modalError.value = '';
  
  // Deep clone to avoid editing items in list before saving
  form.value = JSON.parse(JSON.stringify(item));
  
  showModal.value = true;
}

function closeModal() {
  showModal.value = false;
  form.value = {};
  modalError.value = '';
}

// Submit Form
async function submitForm() {
  modalError.value = '';
  saving.value = true;
  
  try {
    if (isEdit.value) {
      await attributeService.updateAttributeItem(activeTab.value, selectedItemId.value, form.value);
      alert('Cập nhật thuộc tính thành công!');
    } else {
      await attributeService.createAttributeItem(activeTab.value, form.value);
      alert('Thêm mới thuộc tính thành công!');
    }
    
    closeModal();
    fetchTabItems();
  } catch (error) {
    console.error('Lỗi khi lưu thuộc tính:', error);
    if (error.response && error.response.data && error.response.data.message) {
      modalError.value = error.response.data.message;
    } else {
      modalError.value = 'Lỗi không xác định khi lưu. Vui lòng kiểm tra lại dữ liệu nhập.';
    }
  } finally {
    saving.value = false;
  }
}

// Delete Item
async function deleteItem(id) {
  if (confirm(`Bạn có chắc chắn muốn xóa thuộc tính này không? Hành động này sẽ xóa dữ liệu vĩnh viễn.`)) {
    try {
      await attributeService.deleteAttributeItem(activeTab.value, id);
      fetchTabItems();
      alert('Xóa thuộc tính thành công!');
    } catch (error) {
      console.error('Lỗi khi xóa thuộc tính:', error);
      // Give constraint warning in plain language
      alert('Không thể xóa thuộc tính này! Thuộc tính đang được sử dụng hoặc liên kết với một số sản phẩm tồn tại trong cửa hàng.');
    }
  }
}
</script>

<style scoped>
.admin-attributes-page {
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
  background-color: var(--accent-color);
  color: white;
  padding: 0.6rem 1.2rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.9rem;
}

.btn-primary-admin:hover {
  background-color: var(--accent-hover);
}

/* Tabs Navigation Styling */
.tabs-navigation {
  display: flex;
  background-color: #ffffff;
  border: 1px solid #e3e6f0;
  border-radius: 12px;
  padding: 0.5rem;
  gap: 0.5rem;
  overflow-x: auto;
  box-shadow: 0 2px 4px rgba(0,0,0,0.02);
}

.tab-btn {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  padding: 0.6rem 1.2rem;
  border-radius: 8px;
  color: #475569;
  background: transparent;
  font-weight: 600;
  font-size: 0.9rem;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.tab-btn:hover {
  background-color: #f1f5f9;
  color: #1e293b;
}

.tab-btn.active {
  background-color: #eaecf8;
  color: var(--accent-color);
}

.tab-icon {
  font-size: 1rem;
}

/* Attributes Panel Styling */
.attributes-panel {
  background-color: #ffffff;
  border: 1px solid #e3e6f0;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05);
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
  border-top-color: var(--accent-color);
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

.attrs-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.9rem;
}

.attrs-table th, .attrs-table td {
  padding: 1rem 1.5rem;
  text-align: left;
  border-bottom: 1px solid #f1f5f9;
}

.attrs-table th {
  background-color: #f8f9fc;
  color: #64748b;
  font-weight: 700;
  font-size: 0.75rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.col-id {
  width: 80px;
}

.col-actions {
  width: 150px;
  text-align: right;
  padding-right: 1.5rem !important;
}

.col-actions-cell {
  text-align: right;
  padding-right: 1.5rem !important;
}

.font-bold {
  font-weight: 600;
}

.text-dark {
  color: #1e293b;
}

.text-muted {
  color: #64748b;
  font-size: 0.85rem;
}

.text-truncate {
  max-width: 300px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.text-slug {
  font-family: monospace;
  color: #475569;
}

.text-hex {
  color: #475569;
}

.badge-origin {
  background-color: #eff6ff;
  color: #2563eb;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
  font-size: 0.75rem;
  font-weight: 700;
}

.color-preview-circle {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  border: 1px solid #cbd5e1;
  display: inline-block;
  vertical-align: middle;
}

.empty-row {
  text-align: center;
  padding: 3rem !important;
  color: #94a3b8;
}

/* Actions buttons */
.btn-action {
  padding: 0.35rem 0.7rem;
  border-radius: 6px;
  font-size: 0.8rem;
  font-weight: 600;
  margin-left: 0.4rem;
}

.btn-action.edit {
  background-color: rgba(78, 115, 223, 0.1);
  color: var(--accent-color);
}

.btn-action.edit:hover {
  background-color: var(--accent-color);
  color: white;
}

.btn-action.delete {
  background-color: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.btn-action.delete:hover {
  background-color: #ef4444;
  color: white;
}

/* Sleek Modal Overlay styling */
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
  max-width: 500px;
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
  font-size: 1.1rem;
  font-weight: 700;
  color: #1e293b;
}

.close-modal-btn {
  background: transparent;
  font-size: 1.5rem;
  color: #94a3b8;
  font-weight: bold;
}

.close-modal-btn:hover {
  color: #475569;
}

.modal-body {
  padding: 1.5rem;
}

.modal-error {
  background-color: #fef2f2;
  color: #991b1b;
  padding: 0.75rem 1rem;
  border-radius: 8px;
  margin-bottom: 1.2rem;
  font-size: 0.85rem;
  font-weight: 500;
}

.form-group {
  margin-bottom: 1.2rem;
}

.form-label {
  display: block;
  font-size: 0.85rem;
  font-weight: 600;
  color: #475569;
  margin-bottom: 0.4rem;
}

.form-label.required::after {
  content: ' *';
  color: #ef4444;
}

.form-input, .form-textarea {
  width: 100%;
  padding: 0.6rem 0.8rem;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 0.9rem;
  outline: none;
  background-color: #ffffff;
  color: #334155;
}

.form-input:focus, .form-textarea:focus {
  border-color: var(--accent-color);
  box-shadow: 0 0 0 3px rgba(78, 115, 223, 0.15);
}

.form-textarea {
  resize: vertical;
}

/* Color picker specific inline form group */
.color-picker-group {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}

.color-hex-text {
  flex-grow: 1;
}

.color-picker-input {
  width: 42px;
  height: 38px;
  padding: 0;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  cursor: pointer;
  background-color: transparent;
}

/* Footer of modal */
.modal-footer {
  padding: 1rem 1.5rem;
  border-top: 1px solid #f1f5f9;
  display: flex;
  justify-content: flex-end;
  gap: 0.8rem;
  background-color: #f8fafc;
}

.btn-modal-cancel {
  background-color: #e2e8f0;
  color: #475569;
  padding: 0.55rem 1.2rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.85rem;
}

.btn-modal-cancel:hover {
  background-color: #cbd5e1;
}

.btn-modal-submit {
  background-color: var(--accent-color);
  color: white;
  padding: 0.55rem 1.5rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.85rem;
}

.btn-modal-submit:hover:not(:disabled) {
  background-color: var(--accent-hover);
}

.btn-modal-submit:disabled {
  opacity: 0.7;
}
</style>
