<template>
  <AdminLayout>
    <div class="admin-product-form-page">
      <!-- Page Header -->
      <div class="page-header">
        <div>
          <h1 class="page-title">{{ isEdit ? 'Cập nhật Sản phẩm' : 'Thêm Sản phẩm Mới' }}</h1>
          <p class="page-subtitle">
            {{ isEdit ? 'Cập nhật thông tin chi tiết và biến thể của sản phẩm' : 'Tạo sản phẩm mới cùng các tùy chọn biến thể' }}
          </p>
        </div>
        <router-link to="/admin/products" class="btn-secondary-admin">
          ← Quay lại danh sách
        </router-link>
      </div>

      <!-- Main Form Container -->
      <form @submit.prevent="saveProduct" class="form-container" v-if="!loadingInit">
        <!-- Error & Alert Alert Banner -->
        <div v-if="errorMessage" class="error-banner">
          <span class="error-icon">⚠️</span>
          <span class="error-text">{{ errorMessage }}</span>
          <button type="button" class="close-error" @click="errorMessage = ''">&times;</button>
        </div>

        <div class="form-grid">
          <!-- Left Column: Product Info -->
          <div class="form-left-col">
            <!-- Basic Details Card -->
            <div class="form-card">
              <h2 class="card-title">Thông tin cơ bản</h2>
              
              <div class="form-row">
                <div class="form-group col-half">
                  <label class="form-label required">Tên sản phẩm</label>
                  <input 
                    type="text" 
                    v-model="productForm.tenSanPham" 
                    placeholder="Ví dụ: Giày Sneaker Nam Thể Thao Nike Air Max"
                    class="form-input" 
                    :class="{'form-input-error': errors.tenSanPham}"
                    @input="validateTenSanPham"
                    @blur="onTenSanPhamBlur"
                    required
                  />
                  <span v-if="errors.tenSanPham" class="error-text-inline">{{ errors.tenSanPham }}</span>
                </div>
                <div class="form-group col-half">
                  <label class="form-label">Mã sản phẩm</label>
                  <input 
                    type="text" 
                    v-model="productForm.maSanPham" 
                    placeholder="Ví dụ: SP-AM90 (Tự sinh nếu để trống)"
                    class="form-input" 
                    :class="{'form-input-error': errors.maSanPham}"
                    @input="validateMaSanPham"
                    @blur="onMaSanPhamBlur"
                  />
                  <span v-if="errors.maSanPham" class="error-text-inline">{{ errors.maSanPham }}</span>
                </div>
              </div>

              <div class="form-row">
                <div class="form-group col-half">
                  <label class="form-label required">Thương hiệu</label>
                  <select v-model="productForm.idThuongHieu" class="form-select" :class="{'form-input-error': errors.idThuongHieu}" @change="validateIdThuongHieu" required>
                    <option :value="null" disabled>Chọn thương hiệu</option>
                    <option v-for="b in attributes.brands" :key="b.id" :value="b.id">{{ b.name }}</option>
                  </select>
                  <span v-if="errors.idThuongHieu" class="error-text-inline">{{ errors.idThuongHieu }}</span>
                </div>
                <div class="form-group col-half">
                  <label class="form-label required">Danh mục</label>
                  <select v-model="productForm.idDanhMuc" class="form-select" :class="{'form-input-error': errors.idDanhMuc}" @change="validateIdDanhMuc" required>
                    <option :value="null" disabled>Chọn danh mục</option>
                    <option v-for="c in attributes.categories" :key="c.id" :value="c.id">{{ c.name }}</option>
                  </select>
                  <span v-if="errors.idDanhMuc" class="error-text-inline">{{ errors.idDanhMuc }}</span>
                </div>
              </div>

              <div class="form-row-triple">
                <div class="form-group">
                  <label class="form-label required">Đế giày</label>
                  <select v-model="productForm.idDeGiay" class="form-select" :class="{'form-input-error': errors.idDeGiay}" @change="validateIdDeGiay" required>
                    <option :value="null" disabled>Chọn loại đế</option>
                    <option v-for="s in attributes.soles" :key="s.id" :value="s.id">{{ s.name }}</option>
                  </select>
                  <span v-if="errors.idDeGiay" class="error-text-inline">{{ errors.idDeGiay }}</span>
                </div>
                <div class="form-group">
                  <label class="form-label required">Chất liệu</label>
                  <select v-model="productForm.idChatLieu" class="form-select" :class="{'form-input-error': errors.idChatLieu}" @change="validateIdChatLieu" required>
                    <option :value="null" disabled>Chọn chất liệu</option>
                    <option v-for="m in attributes.materials" :key="m.id" :value="m.id">{{ m.name }}</option>
                  </select>
                  <span v-if="errors.idChatLieu" class="error-text-inline">{{ errors.idChatLieu }}</span>
                </div>
                <div class="form-group">
                  <label class="form-label required">Cổ giày</label>
                  <select v-model="productForm.idCoGiay" class="form-select" :class="{'form-input-error': errors.idCoGiay}" @change="validateIdCoGiay" required>
                    <option :value="null" disabled>Chọn loại cổ</option>
                    <option v-for="c in attributes.collars" :key="c.id" :value="c.id">{{ c.name }}</option>
                  </select>
                  <span v-if="errors.idCoGiay" class="error-text-inline">{{ errors.idCoGiay }}</span>
                </div>
              </div>

              <div class="form-row-triple">
                <div class="form-group">
                  <label class="form-label required">Khối lượng (Gram)</label>
                  <input 
                    type="number" 
                    v-model.number="productForm.khoiLuongGram" 
                    placeholder="Ví dụ: 350"
                    class="form-input" 
                    :class="{'form-input-error': errors.khoiLuongGram}"
                    min="1"
                    @input="validateKhoiLuongGram"
                    @blur="validateKhoiLuongGram"
                    required
                  />
                  <span v-if="errors.khoiLuongGram" class="error-text-inline">{{ errors.khoiLuongGram }}</span>
                </div>
                <div class="form-group">
                  <label class="form-label required">Đối tượng (Giới tính)</label>
                  <select v-model="productForm.gioiTinh" class="form-select" required>
                    <option value="UNISEX">Unisex (Cả nam và nữ)</option>
                    <option value="NAM">Giày Nam</option>
                    <option value="NU">Giày Nữ</option>
                  </select>
                </div>
                <div class="form-group">
                  <label class="form-label">Trạng thái kinh doanh</label>
                  <select v-model.number="productForm.trangThai" class="form-select">
                    <option :value="1">Đang bán (Hiển thị)</option>
                    <option :value="0">Tạm ẩn (Nháp / Ngừng bán)</option>
                  </select>
                </div>
              </div>

              <div class="form-group">
                <label class="form-label required">Mô tả sản phẩm</label>
                <textarea 
                  v-model="productForm.moTaChiTiet" 
                  placeholder="Nhập thông số kỹ thuật, chất liệu, tính năng nổi bật..."
                  class="form-textarea"
                  :class="{'form-input-error': errors.moTaChiTiet}"
                  rows="5"
                  @input="validateMoTaChiTiet"
                  @blur="onMoTaChiTietBlur"
                  required
                ></textarea>
                <span v-if="errors.moTaChiTiet" class="error-text-inline">{{ errors.moTaChiTiet }}</span>
              </div>
            </div>

            <!-- SEO Settings Card -->
            <div class="form-card">
              <h2 class="card-title">Cấu hình SEO (Tùy chọn hiển thị Google)</h2>
              <div class="form-group">
                <label class="form-label">Tiêu đề SEO</label>
                <input 
                  type="text" 
                  v-model="productForm.tieuDeSeo" 
                  placeholder="Nhập tiêu đề hiển thị trên kết quả tìm kiếm..."
                  class="form-input"
                  :class="{'form-input-error': errors.tieuDeSeo}"
                  @input="validateTieuDeSeo"
                  @blur="onTieuDeSeoBlur"
                />
                <span v-if="errors.tieuDeSeo" class="error-text-inline">{{ errors.tieuDeSeo }}</span>
              </div>
              <div class="form-group">
                <label class="form-label">Mô tả SEO</label>
                <textarea 
                  v-model="productForm.moTaSeo" 
                  placeholder="Mô tả ngắn gọn về sản phẩm để tăng tỷ lệ click (dưới 160 ký tự)..."
                  class="form-textarea"
                  :class="{'form-input-error': errors.moTaSeo}"
                  rows="2"
                  @input="validateMoTaSeo"
                  @blur="onMoTaSeoBlur"
                ></textarea>
                <span v-if="errors.moTaSeo" class="error-text-inline">{{ errors.moTaSeo }}</span>
              </div>
            </div>
          </div>

          <!-- Right Column: Media Management -->
          <div class="form-right-col">
            <div class="form-card">
              <h2 class="card-title">Hình ảnh sản phẩm</h2>
              
              <!-- File Upload and URL Section -->
              <div class="file-upload-wrapper">
                <input 
                  type="file" 
                  multiple 
                  accept="image/*" 
                  @change="onFileUploaded" 
                  class="file-upload-input" 
                  id="fileUpload" 
                  style="display: none;" 
                />
                <label for="fileUpload" class="btn-upload-file-label">
                  <span class="upload-icon">📁</span> Chọn ảnh từ máy tính (Có thể chọn nhiều)
                </label>
              </div>

              <div class="image-input-wrapper" style="margin-top: 1rem;">
                <input 
                  type="text" 
                  v-model="newImageUrl" 
                  placeholder="Hoặc nhập link hình ảnh (URL)..."
                  class="form-input text-url"
                  @keyup.enter="addImage"
                />
                <button type="button" @click="addImage" class="btn-add-image">Thêm</button>
              </div>
              
              <p class="image-tip">Cho phép tải lên nhiều file cùng lúc từ máy tính hoặc nhập liên kết hình ảnh trực tiếp.</p>

              <!-- Image Previews -->
              <div class="image-gallery-custom" v-if="productForm.hinhAnhList.length > 0">
                <div 
                  v-for="(img, idx) in productForm.hinhAnhList" 
                  :key="idx" 
                  class="image-item-custom"
                >
                  <div class="image-preview-wrapper">
                    <img :src="typeof img === 'object' ? img.duongDanAnh : img" alt="Product Image Preview" @error="handleImageError" />
                    <span class="badge-main-img" v-if="idx === 0">Ảnh chính</span>
                    <button type="button" @click="removeImage(idx)" class="btn-remove-image-custom" title="Xóa ảnh">&times;</button>
                  </div>
                  
                  <div class="image-color-selector">
                    <select 
                      v-model="img.idMauSac"
                      class="form-select-mini"
                    >
                      <option :value="null">Ảnh dùng chung</option>
                      <option 
                        v-for="color in productColors" 
                        :key="color.id" 
                        :value="color.id"
                      >
                        Màu: {{ color.tenMau }}
                      </option>
                    </select>
                  </div>
                </div>
              </div>
              
              <div class="image-empty" v-else>
                <div class="empty-icon">🖼️</div>
                <p>Chưa có hình ảnh nào được thêm.</p>
              </div>
            </div>
          </div>
        </div>

        <!-- Section: Dynamic Variants Configuration -->
        <div class="form-card variants-card">
          <div class="variants-header">
            <div>
              <h2 class="card-title">Biến thể sản phẩm</h2>
              <p class="card-subtitle">Mỗi đôi giày có thể gồm nhiều sự kết hợp giữa kích cỡ (size) và màu sắc khác nhau.</p>
            </div>
            <div class="variant-actions-top">
              <button 
                type="button" 
                @click="openBulkGenModal" 
                class="btn-outline-admin"
              >
                ⚡ Tạo nhanh ma trận biến thể
              </button>
              <button 
                type="button" 
                @click="addBlankVariant" 
                class="btn-primary-admin"
              >
                + Thêm biến thể thủ công
              </button>
            </div>
          </div>

          <!-- Bulk Generation Section (Collapsible Accordion-style panel) -->
          <div class="bulk-generation-panel" v-if="showBulkGen">
            <div class="bulk-header">
              <h3>Bảng Tạo Nhanh Biến Thể</h3>
              <button type="button" class="close-bulk" @click="showBulkGen = false">&times;</button>
            </div>
            
            <div class="bulk-body">
              <div class="bulk-selection-grid">
                <!-- Color Checkboxes -->
                <div class="bulk-group">
                  <h4>Chọn màu sắc:</h4>
                  <div class="checkbox-grid">
                    <label v-for="c in attributes.colors" :key="c.id" class="checkbox-label">
                      <input type="checkbox" :value="c.id" v-model="bulkForm.selectedColors" />
                      <span class="color-dot-inline" :style="{ backgroundColor: c.hex }"></span>
                      {{ c.name }}
                    </label>
                  </div>
                </div>

                <!-- Size Checkboxes -->
                <div class="bulk-group">
                  <h4>Chọn kích cỡ (Size):</h4>
                  <div class="checkbox-grid">
                    <label v-for="s in attributes.sizes" :key="s.id" class="checkbox-label">
                      <input type="checkbox" :value="s.id" v-model="bulkForm.selectedSizes" />
                      {{ s.value }}
                    </label>
                  </div>
                </div>
              </div>

              <!-- Default parameters for created variants -->
              <div class="bulk-defaults-row">
                <div class="form-group inline-field">
                  <label class="form-label">Giá nhập mặc định</label>
                  <input type="number" v-model.number="bulkForm.defaultGiaNhap" class="form-input" placeholder="VND" />
                </div>
                <div class="form-group inline-field">
                  <label class="form-label">Giá niêm yết mặc định</label>
                  <input type="number" v-model.number="bulkForm.defaultGiaNiemYet" class="form-input" placeholder="VND" />
                </div>
                <div class="form-group inline-field">
                  <label class="form-label">Giá bán mặc định</label>
                  <input type="number" v-model.number="bulkForm.defaultGiaBan" class="form-input" placeholder="VND" />
                </div>
                <div class="form-group inline-field">
                  <label class="form-label">Số lượng tồn kho</label>
                  <input type="number" v-model.number="bulkForm.defaultSoLuong" class="form-input" placeholder="Cái" />
                </div>
              </div>

              <div v-if="bulkForm.defaultGiaNhap > bulkForm.defaultGiaBan" class="bulk-warning-message">
                ⚠️ Giá nhập lớn hơn giá bán
              </div>

              <div class="bulk-actions">
                <button 
                  type="button" 
                  @click="generateVariantMatrix" 
                  class="btn-apply-bulk"
                  :disabled="bulkForm.defaultGiaNhap > bulkForm.defaultGiaBan"
                >
                  Khởi tạo biến thể & Thêm vào bảng
                </button>
              </div>
            </div>
          </div>

          <!-- Variants Table List -->
          <div class="variants-table-wrapper" v-if="productForm.bienTheList.length > 0">
            <table class="variants-table">
              <thead>
                <tr>
                  <th class="col-color">Màu sắc *</th>
                  <th class="col-size">Kích cỡ *</th>
                  <th class="col-sku">Mã SKU *</th>
                  <th class="col-price">Giá nhập (VND) *</th>
                  <th class="col-price">Giá niêm yết (VND) *</th>
                  <th class="col-price">Giá bán (VND) *</th>
                  <th class="col-stock">Tồn kho *</th>
                  <th class="col-alert">Hạn mức báo yếu</th>
                  <th class="col-action">Thao tác</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(v, index) in productForm.bienTheList" :key="index">
                  <td>
                    <select v-model="v.idMauSac" class="table-select" :class="{'form-input-error': errors.bienTheList[index] && errors.bienTheList[index].idMauSac}" @change="() => { generateSkuForIndex(index); validateVariant(index); }">
                      <option :value="null" disabled>Chọn màu</option>
                      <option v-for="c in attributes.colors" :key="c.id" :value="c.id">
                        {{ c.name }}
                      </option>
                    </select>
                    <span v-if="errors.bienTheList[index] && errors.bienTheList[index].idMauSac" class="error-text-inline">{{ errors.bienTheList[index].idMauSac }}</span>
                  </td>
                  <td>
                    <select v-model="v.idKichCo" class="table-select" :class="{'form-input-error': errors.bienTheList[index] && errors.bienTheList[index].idKichCo}" @change="() => { generateSkuForIndex(index); validateVariant(index); }">
                      <option :value="null" disabled>Chọn size</option>
                      <option v-for="s in attributes.sizes" :key="s.id" :value="s.id">
                        {{ s.value }}
                      </option>
                    </select>
                    <span v-if="errors.bienTheList[index] && errors.bienTheList[index].idKichCo" class="error-text-inline">{{ errors.bienTheList[index].idKichCo }}</span>
                  </td>
                  <td>
                    <div class="sku-input-wrapper">
                      <input 
                        type="text" 
                        v-model="v.maSku" 
                        class="table-input sku-input" 
                        :class="{'form-input-error': errors.bienTheList[index] && errors.bienTheList[index].maSku}"
                        placeholder="Ví dụ: NKE-AM-BLK-42"
                        @input="validateVariant(index)"
                        @blur="onVariantSkuBlur(index)"
                      />
                      <button 
                        type="button" 
                        class="btn-gen-sku-single" 
                        title="Tự động tạo mã SKU"
                        @click="() => { generateSkuForIndex(index); validateVariant(index); }"
                      >
                        ⚡
                      </button>
                    </div>
                    <span v-if="errors.bienTheList[index] && errors.bienTheList[index].maSku" class="error-text-inline">{{ errors.bienTheList[index].maSku }}</span>
                  </td>
                  <td>
                    <input 
                      type="number" 
                      v-model.number="v.giaNhap" 
                      class="table-input" 
                      :class="{'form-input-error': errors.bienTheList[index] && errors.bienTheList[index].giaNhap}"
                      min="0"
                      placeholder="0"
                      @input="validateVariant(index)"
                      @blur="validateVariant(index)"
                    />
                    <span v-if="errors.bienTheList[index] && errors.bienTheList[index].giaNhap" class="error-text-inline">{{ errors.bienTheList[index].giaNhap }}</span>
                  </td>
                  <td>
                    <input 
                      type="number" 
                      v-model.number="v.giaNiemYet" 
                      class="table-input" 
                      :class="{'form-input-error': errors.bienTheList[index] && errors.bienTheList[index].giaNiemYet}"
                      min="0"
                      placeholder="0"
                      @input="validateVariant(index)"
                      @blur="validateVariant(index)"
                    />
                    <span v-if="errors.bienTheList[index] && errors.bienTheList[index].giaNiemYet" class="error-text-inline">{{ errors.bienTheList[index].giaNiemYet }}</span>
                  </td>
                  <td>
                    <input 
                      type="number" 
                      v-model.number="v.giaBan" 
                      class="table-input" 
                      :class="{'form-input-error': errors.bienTheList[index] && errors.bienTheList[index].giaBan}"
                      min="0"
                      placeholder="0"
                      @input="validateVariant(index)"
                      @blur="validateVariant(index)"
                    />
                    <span v-if="errors.bienTheList[index] && errors.bienTheList[index].giaBan" class="error-text-inline">{{ errors.bienTheList[index].giaBan }}</span>
                  </td>
                  <td>
                    <input 
                      type="number" 
                      v-model.number="v.soLuongTon" 
                      class="table-input" 
                      :class="{'form-input-error': errors.bienTheList[index] && errors.bienTheList[index].soLuongTon}"
                      min="0"
                      placeholder="0"
                      @input="validateVariant(index)"
                      @blur="validateVariant(index)"
                    />
                    <span v-if="errors.bienTheList[index] && errors.bienTheList[index].soLuongTon" class="error-text-inline">{{ errors.bienTheList[index].soLuongTon }}</span>
                  </td>
                  <td>
                    <input 
                      type="number" 
                      v-model.number="v.mucTonKhoToiThieu" 
                      class="table-input" 
                      :class="{'form-input-error': errors.bienTheList[index] && errors.bienTheList[index].mucTonKhoToiThieu}"
                      min="0"
                      placeholder="5"
                      @input="validateVariant(index)"
                      @blur="validateVariant(index)"
                    />
                    <span v-if="errors.bienTheList[index] && errors.bienTheList[index].mucTonKhoToiThieu" class="error-text-inline">{{ errors.bienTheList[index].mucTonKhoToiThieu }}</span>
                  </td>
                  <td class="col-action-cell">
                    <button 
                      type="button" 
                      @click="removeVariant(index)" 
                      class="btn-delete-row"
                      title="Xóa dòng"
                    >
                      &times; Xóa
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div class="variants-empty" v-else>
            <div class="empty-icon">⚙️</div>
            <p>Sản phẩm này chưa có biến thể nào. Vui lòng bấm tạo nhanh hoặc thêm biến thể thủ công.</p>
          </div>
        </div>

        <!-- Form Actions Footer -->
        <div class="form-actions-footer">
          <router-link to="/admin/products" class="btn-cancel">Hủy bỏ</router-link>
          <button type="submit" class="btn-save" :disabled="saving">
            <span v-if="saving">Đang xử lý lưu dữ liệu...</span>
            <span v-else>{{ isEdit ? 'Lưu cập nhật' : 'Đăng bán sản phẩm' }}</span>
          </button>
        </div>
      </form>

      <!-- Skeleton/Loading state -->
      <div class="loading-init-state" v-else>
        <div class="spinner"></div>
        <p>Đang tải thông tin sản phẩm và thuộc tính...</p>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import AdminLayout from '../components/AdminLayout.vue';
import * as attributeService from '../services/attributeService';
import * as productService from '../services/productService';

const router = useRouter();
const route = useRoute();

// States
const isEdit = computed(() => !!route.params.id);
const productId = computed(() => route.params.id);

const loadingInit = ref(true);
const saving = ref(false);
const errorMessage = ref('');

const errors = ref({
  tenSanPham: '',
  maSanPham: '',
  idThuongHieu: '',
  idDanhMuc: '',
  idDeGiay: '',
  idChatLieu: '',
  idCoGiay: '',
  khoiLuongGram: '',
  hinhAnhList: '',
  moTaChiTiet: '',
  tieuDeSeo: '',
  moTaSeo: '',
  bienTheList: []
});

function clearErrors() {
  errors.value = {
    tenSanPham: '',
    maSanPham: '',
    idThuongHieu: '',
    idDanhMuc: '',
    idDeGiay: '',
    idChatLieu: '',
    idCoGiay: '',
    khoiLuongGram: '',
    hinhAnhList: '',
    moTaChiTiet: '',
    tieuDeSeo: '',
    moTaSeo: '',
    bienTheList: productForm.value.bienTheList.map(() => ({
      idMauSac: '',
      idKichCo: '',
      maSku: '',
      giaNhap: '',
      giaNiemYet: '',
      giaBan: '',
      soLuongTon: '',
      mucTonKhoToiThieu: ''
    }))
  };
}

// Image logic
const newImageUrl = ref('');

// Dynamic variant list generator helper
const showBulkGen = ref(false);

const productForm = ref({
  tenSanPham: '',
  maSanPham: '',
  idThuongHieu: null,
  idDanhMuc: null,
  idDeGiay: null,
  idChatLieu: null,
  idCoGiay: null,
  moTaChiTiet: '',
  khoiLuongGram: null,
  tieuDeSeo: '',
  moTaSeo: '',
  trangThai: 1,
  gioiTinh: 'UNISEX',
  hinhAnhList: [],
  bienTheList: []
});

const attributes = ref({
  brands: [],
  categories: [],
  soles: [],
  materials: [],
  collars: [],
  sizes: [],
  colors: []
});

const bulkForm = ref({
  selectedColors: [],
  selectedSizes: [],
  defaultGiaNhap: 720000,
  defaultGiaNiemYet: 1500000,
  defaultGiaBan: 1500000,
  defaultSoLuong: 10
});

// Sync defaultGiaBan when defaultGiaNiemYet changes
watch(() => bulkForm.value.defaultGiaNiemYet, (newVal) => {
  bulkForm.value.defaultGiaBan = newVal;
});

// Fetch on mount
onMounted(async () => {
  try {
    await fetchAttributes();
    if (isEdit.value) {
      await fetchProductDetails();
    } else {
      // Pre-add a blank variant for convenience
      addBlankVariant();
    }
  } catch (error) {
    errorMessage.value = 'Lỗi khởi tạo màn hình thuộc tính. Vui lòng tải lại trang.';
    console.error(error);
  } finally {
    loadingInit.value = false;
  }
});

// Methods
async function fetchAttributes() {
  const response = await attributeService.getAllAttributes();
  attributes.value = response.data;
}

async function fetchProductDetails() {
  try {
    const response = await productService.getProduct(productId.value);
    const data = response.data;
    
    // Mapping product properties
    productForm.value.tenSanPham = data.tenSanPham;
    productForm.value.maSanPham = data.maSanPham || '';
    productForm.value.idThuongHieu = data.idThuongHieu;
    productForm.value.idDanhMuc = data.idDanhMuc;
    productForm.value.idDeGiay = data.idDeGiay;
    productForm.value.idChatLieu = data.idChatLieu;
    productForm.value.idCoGiay = data.idCoGiay;
    productForm.value.moTaChiTiet = data.moTaChiTiet;
    productForm.value.khoiLuongGram = data.khoiLuongGram;
    productForm.value.tieuDeSeo = data.tieuDeSeo;
    productForm.value.moTaSeo = data.moTaSeo;
    productForm.value.trangThai = data.trangThai;
    productForm.value.gioiTinh = data.gioiTinh || 'UNISEX';
    productForm.value.hinhAnhList = data.hinhAnhList || [];
    
    // Mapping variants list
    productForm.value.bienTheList = (data.bienTheList || []).map(v => ({
      id: v.id,
      maSku: v.maSku,
      idKichCo: v.idKichCo,
      idMauSac: v.idMauSac,
      giaNhap: v.giaNhap,
      giaNiemYet: v.giaNiemYet,
      giaBan: v.giaBan,
      // Sử dụng tồn kho thực tế khi chỉnh sửa
      soLuongTon: v.soLuongTonThucTe !== undefined ? v.soLuongTonThucTe : v.soLuongTon,
      mucTonKhoToiThieu: v.mucTonKhoToiThieu
    }));
  } catch (error) {
    errorMessage.value = 'Không tìm thấy sản phẩm hoặc lỗi nạp thông tin.';
    console.error(error);
  }
}

function handleImageError(e) {
  e.target.src = 'https://placehold.co/120?text=Loi+Anh';
}

function addImage() {
  if (!newImageUrl.value.trim()) return;
  
  // Validate basic URL regex pattern
  const urlPattern = /^(https?:\/\/)?([\w.-]+)+([\w\-_.~:/?#[\]@!$&'()*+,;=.]+)+$/;
  if (!urlPattern.test(newImageUrl.value)) {
    alert('Đường dẫn hình ảnh không hợp lệ.');
    return;
  }
  
  productForm.value.hinhAnhList.push({
    duongDanAnh: newImageUrl.value.trim(),
    idMauSac: null
  });
  newImageUrl.value = '';
}

function removeImage(idx) {
  productForm.value.hinhAnhList.splice(idx, 1);
}

const productColors = computed(() => {
  if (!productForm.value.bienTheList) return [];
  const colorIds = [...new Set(productForm.value.bienTheList.map(v => v.idMauSac).filter(Boolean))];
  return colorIds.map(id => {
    const c = attributes.value.colors.find(x => x.id == id);
    return c ? { id: c.id, tenMau: c.name } : null;
  }).filter(Boolean);
});

async function onFileUploaded(event) {
  const files = event.target.files;
  if (!files || files.length === 0) return;

  for (let i = 0; i < files.length; i++) {
    const file = files[i];
    const formData = new FormData();
    formData.append('file', file);

    try {
      const response = await productService.uploadImages(formData);
      productForm.value.hinhAnhList.push({
        duongDanAnh: response.data.url,
        idMauSac: null
      });
    } catch (error) {
      console.error('Lỗi khi tải ảnh lên:', error);
      alert(`Không thể tải lên ảnh ${file.name}. Lỗi: ${error.response?.data || error.message}`);
    }
  }
  event.target.value = '';
}

// Add dynamic rows for variants
function addBlankVariant() {
  productForm.value.bienTheList.push({
    id: null,
    maSku: '',
    idKichCo: null,
    idMauSac: null,
    giaNhap: null,
    giaNiemYet: null,
    giaBan: null,
    soLuongTon: 0,
    mucTonKhoToiThieu: 5
  });
}

function removeVariant(index) {
  productForm.value.bienTheList.splice(index, 1);
}

// Generate SKU code based on properties helper
function generateSkuForIndex(idx) {
  const v = productForm.value.bienTheList[idx];
  if (!productForm.value.tenSanPham) return;
  
  const sizeObj = attributes.value.sizes.find(s => s.id === v.idKichCo);
  const colorObj = attributes.value.colors.find(c => c.id === v.idMauSac);
  
  // Base name prefix (split words, take first characters or slug)
  const cleanName = toSimpleSlug(productForm.value.tenSanPham).substring(0, 8).toUpperCase();
  const sizeVal = sizeObj ? sizeObj.value : 'XX';
  const colorVal = colorObj ? toSimpleSlug(colorObj.name).substring(0, 3).toUpperCase() : 'COL';
  const randomSuffix = Math.floor(100 + Math.random() * 900); // 3-digit randomness
  
  v.maSku = `${cleanName}-${colorVal}-${sizeVal}-${randomSuffix}`;
}

function toSimpleSlug(str) {
  if (!str) return '';
  return str
    .toLowerCase()
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "")
    .replace(/[đĐ]/g, "d")
    .replace(/[^a-z0-9]/g, "-")
    .replace(/-+/g, "-")
    .replace(/^-|-$/g, "");
}

// Bulk matrix operations
function openBulkGenModal() {
  showBulkGen.value = !showBulkGen.value;
}

function generateVariantMatrix() {
  if (bulkForm.value.defaultGiaNhap > bulkForm.value.defaultGiaBan) {
    alert('Giá nhập không được lớn hơn giá bán!');
    return;
  }
  if (bulkForm.value.selectedColors.length === 0 || bulkForm.value.selectedSizes.length === 0) {
    alert('Vui lòng chọn ít nhất 1 màu sắc và 1 kích cỡ!');
    return;
  }
  
  let count = 0;
  bulkForm.value.selectedColors.forEach(colorId => {
    bulkForm.value.selectedSizes.forEach(sizeId => {
      // Check if this size + color combo already exists in bienTheList
      const exists = productForm.value.bienTheList.some(v => v.idMauSac === colorId && v.idKichCo === sizeId);
      
      if (!exists) {
        const sizeObj = attributes.value.sizes.find(s => s.id === sizeId);
        const colorObj = attributes.value.colors.find(c => c.id === colorId);
        
        const cleanName = toSimpleSlug(productForm.value.tenSanPham || 'SHO').substring(0, 8).toUpperCase();
        const sizeVal = sizeObj ? sizeObj.value : 'XX';
        const colorVal = colorObj ? toSimpleSlug(colorObj.name).substring(0, 3).toUpperCase() : 'COL';
        const sku = `${cleanName}-${colorVal}-${sizeVal}-${Math.floor(100 + Math.random() * 900)}`;

        productForm.value.bienTheList.push({
          id: null,
          maSku: sku,
          idKichCo: sizeId,
          idMauSac: colorId,
          giaNhap: bulkForm.value.defaultGiaNhap || Math.round(bulkForm.value.defaultGiaBan * 0.6),
          giaNiemYet: bulkForm.value.defaultGiaNiemYet,
          giaBan: bulkForm.value.defaultGiaBan,
          soLuongTon: bulkForm.value.defaultSoLuong,
          mucTonKhoToiThieu: 5
        });
        count++;
      }
    });
  });
  
  alert(`Đã khởi tạo thành công ${count} biến thể mới vào bảng danh sách.`);
  showBulkGen.value = false;
  
  // Reset checkboxes
  bulkForm.value.selectedColors = [];
  bulkForm.value.selectedSizes = [];
}

// Real-time validation helper methods
async function validateTenSanPham() {
  const ten = (productForm.value.tenSanPham || '').trim().replace(/\s+/g, ' ');
  if (!ten) {
    errors.value.tenSanPham = 'Tên sản phẩm không được để trống!';
    return;
  }
  if (ten.length < 5) {
    errors.value.tenSanPham = 'Tên sản phẩm phải có ít nhất 5 ký tự!';
    return;
  }
  if (ten.length > 100) {
    errors.value.tenSanPham = 'Tên sản phẩm không được vượt quá 100 ký tự!';
    return;
  }
  
  const pattern = /^[a-z0-9\s\/\-()\p{L}\p{M}]+$/iu;
  if (!pattern.test(ten)) {
    errors.value.tenSanPham = 'Chỉ cho phép chữ cái, chữ số, khoảng trắng và các ký tự: -, /, (, )';
    return;
  }
  
  errors.value.tenSanPham = '';
  
  try {
    const res = await productService.checkUnique('tenSanPham', ten, isEdit.value ? productId.value : null);
    if (!res.data.unique) {
      errors.value.tenSanPham = 'Tên sản phẩm này đã tồn tại trong hệ thống!';
    }
  } catch (err) {
    console.error(err);
  }
}

async function validateMaSanPham() {
  const maSp = (productForm.value.maSanPham || '').trim().toUpperCase();
  if (maSp) {
    const codePattern = /^[A-Z0-9-_]+$/i;
    if (!codePattern.test(maSp)) {
      errors.value.maSanPham = 'Mã sản phẩm chỉ gồm chữ không dấu, số, - và _';
      return;
    }
    errors.value.maSanPham = '';
    
    try {
      const res = await productService.checkUnique('maSanPham', maSp, isEdit.value ? productId.value : null);
      if (!res.data.unique) {
        errors.value.maSanPham = 'Mã sản phẩm này đã tồn tại trong hệ thống!';
      }
    } catch (err) {
      console.error(err);
    }
  } else {
    errors.value.maSanPham = '';
  }
}

function validateIdThuongHieu() {
  errors.value.idThuongHieu = !productForm.value.idThuongHieu ? 'Vui lòng chọn Thương hiệu!' : '';
}

function validateIdDanhMuc() {
  errors.value.idDanhMuc = !productForm.value.idDanhMuc ? 'Vui lòng chọn Danh mục!' : '';
}

function validateIdDeGiay() {
  errors.value.idDeGiay = !productForm.value.idDeGiay ? 'Vui lòng chọn Loại đế giày!' : '';
}

function validateIdChatLieu() {
  errors.value.idChatLieu = !productForm.value.idChatLieu ? 'Vui lòng chọn Chất liệu!' : '';
}

function validateIdCoGiay() {
  errors.value.idCoGiay = !productForm.value.idCoGiay ? 'Vui lòng chọn Loại cổ giày!' : '';
}

function validateKhoiLuongGram() {
  const weight = productForm.value.khoiLuongGram;
  if (weight === null || weight === undefined || isNaN(weight) || weight <= 0 || !Number.isInteger(weight)) {
    errors.value.khoiLuongGram = 'Khối lượng phải là số nguyên dương lớn hơn 0!';
  } else {
    errors.value.khoiLuongGram = '';
  }
}

function validateMoTaChiTiet() {
  const desc = (productForm.value.moTaChiTiet || '').trim();
  if (!desc) {
    errors.value.moTaChiTiet = 'Mô tả chi tiết không được để trống!';
  } else if (desc.length < 10) {
    errors.value.moTaChiTiet = 'Mô tả chi tiết phải có ít nhất 10 ký tự!';
  } else if (desc.length > 5000) {
    errors.value.moTaChiTiet = 'Mô tả chi tiết không được vượt quá 5000 ký tự!';
  } else {
    errors.value.moTaChiTiet = '';
  }
}

function validateTieuDeSeo() {
  const title = (productForm.value.tieuDeSeo || '').trim();
  if (title && title.length > 100) {
    errors.value.tieuDeSeo = 'Tiêu đề SEO không được vượt quá 100 ký tự!';
  } else {
    errors.value.tieuDeSeo = '';
  }
}

function validateMoTaSeo() {
  const desc = (productForm.value.moTaSeo || '').trim();
  if (desc && desc.length > 200) {
    errors.value.moTaSeo = 'Mô tả SEO không được vượt quá 200 ký tự!';
  } else {
    errors.value.moTaSeo = '';
  }
}

async function validateVariant(index) {
  const v = productForm.value.bienTheList[index];
  if (!v) return;
  
  if (!errors.value.bienTheList[index]) {
    errors.value.bienTheList[index] = {
      idMauSac: '',
      idKichCo: '',
      maSku: '',
      giaNhap: '',
      giaNiemYet: '',
      giaBan: '',
      soLuongTon: '',
      mucTonKhoToiThieu: ''
    };
  }
  
  const err = errors.value.bienTheList[index];
  
  // Màu sắc
  err.idMauSac = !v.idMauSac ? 'Yêu cầu chọn màu!' : '';
  
  // Kích cỡ
  err.idKichCo = !v.idKichCo ? 'Yêu cầu chọn size!' : '';
  
  // SKU
  const sku = (v.maSku || '').trim().toUpperCase();
  if (!sku) {
    err.maSku = 'Yêu cầu SKU!';
  } else {
    const skuPattern = /^[A-Z0-9-_]+$/i;
    if (!skuPattern.test(sku)) {
      err.maSku = 'SKU không hợp lệ!';
    } else {
      err.maSku = '';
      
      // Check trùng SKU trên danh sách FE hiện tại
      const hasDuplicateSku = productForm.value.bienTheList.some((item, idx) => 
        idx !== index && (item.maSku || '').trim().toUpperCase() === sku
      );
      if (hasDuplicateSku) {
        err.maSku = 'Mã SKU đã bị trùng trong danh sách!';
      } else {
        // Check trùng SKU với DB
        try {
          const res = await productService.checkUnique('maSku', sku, v.id || null);
          if (!res.data.unique) {
            err.maSku = 'Mã SKU này đã tồn tại trong hệ thống!';
          }
        } catch (dbErr) {
          console.error(dbErr);
        }
      }
    }
  }
  
  // Trùng tổ hợp Màu & Size trong danh sách
  if (v.idMauSac && v.idKichCo) {
    const hasDuplicateCombo = productForm.value.bienTheList.some((item, idx) => 
      idx !== index && item.idMauSac === v.idMauSac && item.idKichCo === v.idKichCo
    );
    if (hasDuplicateCombo) {
      err.idMauSac = 'Trùng tổ hợp Màu & Size!';
      err.idKichCo = 'Trùng tổ hợp Màu & Size!';
    }
  }
  
  // Giá nhập
  if (v.giaNhap === null || v.giaNhap === undefined || isNaN(v.giaNhap) || v.giaNhap < 0) {
    err.giaNhap = 'Phải >= 0!';
  } else if (v.giaNhap > 1000000000) {
    err.giaNhap = 'Tối đa 1 tỷ VND!';
  } else {
    err.giaNhap = '';
  }
  
  // Giá niêm yết
  if (v.giaNiemYet === null || v.giaNiemYet === undefined || isNaN(v.giaNiemYet) || v.giaNiemYet < 0) {
    err.giaNiemYet = 'Phải >= 0!';
  } else if (v.giaNiemYet > 1000000000) {
    err.giaNiemYet = 'Tối đa 1 tỷ VND!';
  } else {
    err.giaNiemYet = '';
  }
  
  // Giá bán
  if (v.giaBan === null || v.giaBan === undefined || isNaN(v.giaBan) || v.giaBan < 0) {
    err.giaBan = 'Phải >= 0!';
  } else if (v.giaBan > 1000000000) {
    err.giaBan = 'Tối đa 1 tỷ VND!';
  } else {
    err.giaBan = '';
  }
  
  // Pricing relations logical checks
  if (v.giaBan !== null && v.giaNiemYet !== null && Number(v.giaBan) > Number(v.giaNiemYet)) {
    err.giaBan = 'Không được > Giá niêm yết!';
  } else if (v.giaBan !== null && v.giaNhap !== null && Number(v.giaBan) < Number(v.giaNhap)) {
    err.giaBan = 'Không được < Giá nhập!';
  }
  
  // Tồn kho
  if (v.soLuongTon === null || v.soLuongTon === undefined || isNaN(v.soLuongTon) || v.soLuongTon < 0 || !Number.isInteger(Number(v.soLuongTon))) {
    err.soLuongTon = 'Yêu cầu số nguyên!';
  } else if (v.soLuongTon > 1000000) {
    err.soLuongTon = 'Tối đa 1 triệu sản phẩm!';
  } else {
    err.soLuongTon = '';
  }
  
  // Mức tối thiểu
  if (v.mucTonKhoToiThieu === null || v.mucTonKhoToiThieu === undefined || isNaN(v.mucTonKhoToiThieu) || v.mucTonKhoToiThieu < 0 || !Number.isInteger(Number(v.mucTonKhoToiThieu))) {
    err.mucTonKhoToiThieu = 'Yêu cầu số nguyên!';
  } else if (v.mucTonKhoToiThieu > 1000000) {
    err.mucTonKhoToiThieu = 'Tối đa 1 triệu sản phẩm!';
  } else {
    err.mucTonKhoToiThieu = '';
  }
}
// Blur handlers that perform auto-trimming and normalization
function onTenSanPhamBlur() {
  productForm.value.tenSanPham = (productForm.value.tenSanPham || '').trim().replace(/\s+/g, ' ');
  validateTenSanPham();
}

function onMaSanPhamBlur() {
  productForm.value.maSanPham = (productForm.value.maSanPham || '').trim().toUpperCase();
  validateMaSanPham();
}

function onMoTaChiTietBlur() {
  productForm.value.moTaChiTiet = (productForm.value.moTaChiTiet || '').trim();
  validateMoTaChiTiet();
}

function onTieuDeSeoBlur() {
  productForm.value.tieuDeSeo = (productForm.value.tieuDeSeo || '').trim();
  validateTieuDeSeo();
}

function onMoTaSeoBlur() {
  productForm.value.moTaSeo = (productForm.value.moTaSeo || '').trim();
  validateMoTaSeo();
}

function onVariantSkuBlur(index) {
  const v = productForm.value.bienTheList[index];
  if (v) {
    v.maSku = (v.maSku || '').trim().toUpperCase();
  }
  validateVariant(index);
}

// Final Save Submitter
async function saveProduct() {
  errorMessage.value = '';
  
  // Run all real-time validation helpers
  await validateTenSanPham();
  await validateMaSanPham();
  validateIdThuongHieu();
  validateIdDanhMuc();
  validateIdDeGiay();
  validateIdChatLieu();
  validateIdCoGiay();
  validateKhoiLuongGram();
  validateMoTaChiTiet();
  validateTieuDeSeo();
  validateMoTaSeo();
  
  if (productForm.value.bienTheList) {
    for (let i = 0; i < productForm.value.bienTheList.length; i++) {
      await validateVariant(i);
    }
  }

  // Check if any errors are present
  const hasError = !!errors.value.tenSanPham || 
                    !!errors.value.maSanPham || 
                    !!errors.value.idThuongHieu || 
                    !!errors.value.idDanhMuc || 
                    !!errors.value.idDeGiay || 
                    !!errors.value.idChatLieu || 
                    !!errors.value.idCoGiay || 
                    !!errors.value.khoiLuongGram || 
                    !!errors.value.hinhAnhList ||
                    !!errors.value.moTaChiTiet ||
                    !!errors.value.tieuDeSeo ||
                    !!errors.value.moTaSeo ||
                    (errors.value.bienTheList && errors.value.bienTheList.some(err => err && Object.values(err).some(msg => !!msg)));

  if (!productForm.value.hinhAnhList || productForm.value.hinhAnhList.length === 0) {
    errors.value.hinhAnhList = 'Sản phẩm phải có ít nhất 1 hình ảnh!';
    errorMessage.value = 'Vui lòng thêm ít nhất 1 hình ảnh!';
  }

  if (!productForm.value.bienTheList || productForm.value.bienTheList.length === 0) {
    errorMessage.value = 'Sản phẩm phải có ít nhất 1 biến thể!';
  }

  if (hasError) {
    errorMessage.value = 'Vui lòng kiểm tra và sửa các lỗi nhập liệu được đánh dấu màu đỏ dưới các ô nhập!';
    window.scrollTo({ top: 0, behavior: 'smooth' });
    return;
  }

  saving.value = true;
  try {
    if (isEdit.value) {
      await productService.updateProduct(productId.value, productForm.value);
      alert('Cập nhật sản phẩm thành công!');
    } else {
      await productService.createProduct(productForm.value);
      alert('Tạo sản phẩm mới thành công!');
    }
    router.push('/admin/products');
  } catch (error) {
    console.error('Lỗi khi lưu sản phẩm:', error);
    if (error.response && error.response.data && error.response.data.message) {
      errorMessage.value = `Lỗi hệ thống: ${error.response.data.message}`;
    } else if (error.response && error.response.data) {
      errorMessage.value = `Lỗi hệ thống: ${error.response.data}`;
    } else {
      errorMessage.value = 'Có lỗi xảy ra trong quá trình lưu dữ liệu. Kiểm tra trùng lặp mã SKU và thử lại.';
    }
  } finally {
    saving.value = false;
  }
}
</script>

<style scoped>
.admin-product-form-page {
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

.btn-secondary-admin {
  background-color: #ffffff;
  color: #475569;
  border: 1px solid #cbd5e1;
  padding: 0.6rem 1.2rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.9rem;
}

.btn-secondary-admin:hover {
  background-color: #f8fafc;
  color: #1e293b;
}

/* Grid layout */
.form-container {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.error-banner {
  background-color: #fef2f2;
  border: 1px solid #fca5a5;
  color: #991b1b;
  padding: 1rem;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 0.8rem;
  position: relative;
  animation: slideInDown 0.3s ease;
}

@keyframes slideInDown {
  from { transform: translateY(-10px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

.error-text {
  font-size: 0.9rem;
  font-weight: 500;
  flex-grow: 1;
}

.close-error {
  background: none;
  border: none;
  font-size: 1.2rem;
  font-weight: bold;
  color: #991b1b;
  cursor: pointer;
}

.form-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 1.5rem;
}

@media (max-width: 1024px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}

.form-left-col {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form-right-col {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form-card {
  background-color: #ffffff;
  border: 1px solid #e3e6f0;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
}

.card-title {
  font-size: 1.1rem;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 1.2rem;
  border-bottom: 1.5px solid #f1f5f9;
  padding-bottom: 0.6rem;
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
  content: " *";
  color: #ef4444;
}

.form-input, .form-select, .form-textarea {
  width: 100%;
  padding: 0.65rem 1rem;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 0.9rem;
  outline: none;
  background-color: #ffffff;
  color: #334155;
  transition: all 0.2s ease;
}

.form-input:focus, .form-select:focus, .form-textarea:focus {
  border-color: var(--accent-color);
  box-shadow: 0 0 0 3px rgba(78, 115, 223, 0.15);
}

.form-row {
  display: flex;
  gap: 1rem;
}

.col-half {
  flex: 1;
}

.form-row-triple {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
}

@media (max-width: 640px) {
  .form-row-triple {
    grid-template-columns: 1fr;
  }
}

.form-textarea {
  resize: vertical;
}

/* Image section */
.image-input-wrapper {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 0.5rem;
}

.text-url {
  flex-grow: 1;
}

.btn-add-image {
  background-color: #1e293b;
  color: white;
  padding: 0.6rem 1.2rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.85rem;
}

.btn-add-image:hover {
  background-color: #0f172a;
}

.image-tip {
  font-size: 0.75rem;
  color: #64748b;
  margin-bottom: 1.2rem;
}

.image-gallery {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  gap: 0.8rem;
  margin-top: 1rem;
}

.image-item {
  position: relative;
  aspect-ratio: 1;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  overflow: hidden;
  background-color: #f8fafc;
}

.image-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.badge-main-img {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: rgba(78, 115, 223, 0.85);
  color: white;
  text-align: center;
  font-size: 0.65rem;
  font-weight: 700;
  padding: 0.15rem 0;
}

.btn-remove-image {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background-color: rgba(239, 68, 68, 0.9);
  color: white;
  font-size: 1rem;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 4px rgba(0,0,0,0.2);
}

.btn-remove-image:hover {
  background-color: #ef4444;
}

.image-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 2px dashed #cbd5e1;
  border-radius: 8px;
  padding: 2rem;
  color: #64748b;
  text-align: center;
}

.empty-icon {
  font-size: 2rem;
  margin-bottom: 0.5rem;
}

/* Variant card specific style */
.variants-card {
  margin-top: 0.5rem;
}

.variants-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1.5px solid #f1f5f9;
  padding-bottom: 0.8rem;
  margin-bottom: 1.2rem;
  flex-wrap: wrap;
  gap: 1rem;
}

.variant-actions-top {
  display: flex;
  gap: 0.8rem;
}

.btn-outline-admin {
  background-color: #ffffff;
  color: var(--accent-color);
  border: 1px solid var(--accent-color);
  padding: 0.6rem 1.2rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.9rem;
}

.btn-outline-admin:hover {
  background-color: rgba(78, 115, 223, 0.05);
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

/* Bulk matrix panel */
.bulk-generation-panel {
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  margin-bottom: 1.5rem;
  animation: slideInDown 0.3s ease;
}

.bulk-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.8rem 1.2rem;
  border-bottom: 1px solid #e2e8f0;
  background-color: #eaecf0;
  border-top-left-radius: 8px;
  border-top-right-radius: 8px;
}

.bulk-header h3 {
  font-size: 0.95rem;
  font-weight: 700;
  color: #1e293b;
}

.close-bulk {
  background: none;
  font-size: 1.3rem;
  font-weight: bold;
  color: #64748b;
}

.bulk-body {
  padding: 1.2rem;
  display: flex;
  flex-direction: column;
  gap: 1.2rem;
}

.bulk-selection-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
}

@media (max-width: 640px) {
  .bulk-selection-grid {
    grid-template-columns: 1fr;
  }
}

.bulk-group h4 {
  font-size: 0.85rem;
  font-weight: 700;
  color: #334155;
  margin-bottom: 0.6rem;
}

.checkbox-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(110px, 1fr));
  gap: 0.5rem;
  max-height: 150px;
  overflow-y: auto;
  background: #ffffff;
  padding: 0.6rem;
  border-radius: 6px;
  border: 1px solid #e2e8f0;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  font-size: 0.8rem;
  color: #475569;
  cursor: pointer;
}

.color-dot-inline {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  border: 1px solid #cbd5e1;
}

.bulk-defaults-row {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.bulk-defaults-row .inline-field {
  flex: 1;
  min-width: 150px;
}

.bulk-actions {
  display: flex;
  justify-content: flex-end;
}

.btn-apply-bulk {
  background-color: #10b981;
  color: white;
  padding: 0.6rem 1.2rem;
  border-radius: 8px;
  font-weight: 600;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-apply-bulk:hover:not(:disabled) {
  background-color: #059669;
}

.btn-apply-bulk:disabled {
  background-color: #cbd5e1;
  color: #64748b;
  cursor: not-allowed;
  opacity: 0.6;
}

.bulk-warning-message {
  color: #ef4444;
  font-size: 0.85rem;
  font-weight: 600;
  margin-bottom: 0.75rem;
  text-align: right;
}

/* Variant Table styling */
.variants-table-wrapper {
  overflow-x: auto;
}

.variants-table {
  width: 100%;
  border-collapse: collapse;
}

.variants-table th {
  padding: 0.8rem 1rem;
  background-color: #f8f9fc;
  color: #475569;
  font-weight: 700;
  font-size: 0.75rem;
  text-transform: uppercase;
  border-bottom: 1.5px solid #e3e6f0;
  text-align: left;
}

.variants-table td {
  padding: 0.8rem 1rem;
  border-bottom: 1px solid #e3e6f0;
  vertical-align: middle;
}

.col-color { width: 140px; }
.col-size { width: 100px; }
.col-sku { width: 220px; }
.col-price { width: 140px; }
.col-stock { width: 100px; }
.col-alert { width: 100px; }
.col-action { width: 90px; }

.table-select, .table-input {
  width: 100%;
  padding: 0.45rem 0.6rem;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  font-size: 0.85rem;
  outline: none;
  background-color: #ffffff;
}

.table-select:focus, .table-input:focus {
  border-color: var(--accent-color);
}

.sku-input-wrapper {
  display: flex;
  gap: 0.25rem;
}

.btn-gen-sku-single {
  background-color: #f1f5f9;
  color: var(--accent-color);
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  padding: 0 0.5rem;
  font-size: 0.8rem;
}

.btn-gen-sku-single:hover {
  background-color: #eaecf8;
}

.btn-delete-row {
  background-color: rgba(239, 68, 68, 0.1);
  color: #ef4444;
  padding: 0.4rem 0.6rem;
  border-radius: 6px;
  font-size: 0.8rem;
  font-weight: 600;
}

.btn-delete-row:hover {
  background-color: #ef4444;
  color: white;
}

.col-action-cell {
  text-align: center;
}

.variants-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 3rem;
  color: #64748b;
}

/* Actions footer */
.form-actions-footer {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 1rem;
  border-top: 1.5px solid #e3e6f0;
  padding-top: 1.5rem;
}

.btn-cancel {
  background-color: #f1f5f9;
  color: #475569;
  padding: 0.7rem 1.5rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.9rem;
  display: flex;
  align-items: center;
}

.btn-cancel:hover {
  background-color: #e2e8f0;
}

.btn-save {
  background-color: var(--accent-color);
  color: white;
  padding: 0.7rem 2rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.9rem;
  box-shadow: 0 4px 6px -1px rgba(78, 115, 223, 0.2);
}

.btn-save:hover:not(:disabled) {
  background-color: var(--accent-hover);
}

.btn-save:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* Init spinner */
.loading-init-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 8rem 2rem;
  color: #64748b;
  gap: 1rem;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f1f5f9;
  border-top: 4px solid var(--accent-color);
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* Custom Image Uploader & Gallery Styles */
.file-upload-wrapper {
  width: 100%;
}
.btn-upload-file-label {
  display: block;
  text-align: center;
  padding: 0.8rem 1rem;
  background-color: #f1f5f9;
  color: #1e293b;
  border: 2px dashed #cbd5e1;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  font-size: 0.9rem;
  transition: all 0.2s ease;
}
.btn-upload-file-label:hover {
  background-color: #e2e8f0;
  border-color: var(--accent-color);
}
.image-gallery-custom {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(110px, 1fr));
  gap: 1rem;
  margin-top: 1rem;
}
.image-item-custom {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 0.4rem;
  position: relative;
}
.image-preview-wrapper {
  width: 100%;
  aspect-ratio: 1;
  position: relative;
  overflow: hidden;
  border-radius: 6px;
  background-color: white;
}
.image-preview-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.btn-remove-image-custom {
  position: absolute;
  top: 4px;
  right: 4px;
  background-color: rgba(239, 68, 68, 0.9);
  color: white;
  border: none;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  font-size: 14px;
  line-height: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 5;
}
.btn-remove-image-custom:hover {
  background-color: #ef4444;
}
.image-color-selector {
  width: 100%;
}
.form-select-mini {
  width: 100%;
  padding: 0.25rem;
  font-size: 0.75rem;
  border: 1px solid #cbd5e1;
  border-radius: 4px;
  background-color: white;
}
.error-text-inline {
  color: #ef4444;
  font-size: 0.75rem;
  margin-top: 0.25rem;
  display: block;
}
.form-input-error {
  border-color: #ef4444 !important;
  background-color: #fef2f2 !important;
}
</style>
