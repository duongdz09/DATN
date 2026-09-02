<template>
  <AdminLayout>
    <div class="admin-products-page">
      <!-- Page Header -->
      <div class="page-header">
        <div>
          <h1 class="page-title">Quản lý Sản phẩm</h1>
          <p class="page-subtitle">Xem, thêm mới, quản lý giá bán, tồn kho và các biến thể giày của bạn</p>
        </div>
        <div style="display: flex; gap: 0.5rem; align-items: center;">
          <router-link to="/admin/reviews" class="btn-secondary-admin" style="text-decoration: none; padding: 0.5rem 1rem; border-radius: 8px; font-weight: 700; background: #fff7ed; color: #ea580c; border: 1px solid #ffedd5; display: inline-flex; align-items: center; gap: 0.3rem;">⭐ Xem đánh giá</router-link>
          <router-link v-if="authStore.isAdmin" to="/admin/products/new" class="btn-primary-admin">+ Thêm sản phẩm</router-link>
        </div>
      </div>


      <!-- KPI Stats Summary Row -->
      <div class="kpi-grid">
        <div class="kpi-card" @click="quickFilter(null)" style="cursor: pointer;" title="Nhấn để xem tất cả sản phẩm">
          <div class="kpi-content">
            <span class="kpi-label">Tổng sản phẩm</span>
            <span class="kpi-value">{{ kpis.totalProducts }}</span>
            <span style="font-size: 0.75rem; color: #16a34a; margin-top: 0.25rem; font-weight: 600;">
              ● {{ kpis.activeProducts }} đang bán | {{ kpis.hiddenProducts }} ẩn
            </span>
          </div>
          <div class="kpi-icon bg-blue">👟</div>
        </div>

        <div class="kpi-card" @click="quickFilter('status_1')" style="cursor: pointer;" title="Nhấn để lọc sản phẩm đang bán">
          <div class="kpi-content">
            <span class="kpi-label">Đang kinh doanh</span>
            <span class="kpi-value" style="color: #16a34a;">{{ kpis.activeProducts }}</span>
            <span style="font-size: 0.75rem; color: #64748b; margin-top: 0.25rem;">Hiển thị tại POS & Web</span>
          </div>
          <div class="kpi-icon bg-green">🟢</div>
        </div>

        <div class="kpi-card">
          <div class="kpi-content">
            <span class="kpi-label">Tổng tồn kho toàn shop</span>
            <span class="kpi-value">{{ (kpis.totalStock || 0).toLocaleString('vi-VN') }} <small style="font-size: 0.8rem; font-weight: normal; color: #64748b;">đôi</small></span>
            <span style="font-size: 0.75rem; color: #64748b; margin-top: 0.25rem;">Tổng tồn tất cả biến thể</span>
          </div>
          <div class="kpi-icon bg-orange">📦</div>
        </div>

        <div class="kpi-card" @click="quickFilter('stock_low')" style="cursor: pointer;" title="Nhấn để lọc sản phẩm sắp hết hàng (&le;10 đôi)">
          <div class="kpi-content">
            <span class="kpi-label">Cảnh báo sắp hết</span>
            <span class="kpi-value text-warning">{{ kpis.lowStockCount }} <small style="font-size: 0.8rem; font-weight: normal; color: #64748b;">SP</small></span>
            <span style="font-size: 0.75rem; color: #ea580c; margin-top: 0.25rem; font-weight: 600;">Tồn kho &le; 10 đôi</span>
          </div>
          <div class="kpi-icon bg-orange">⚠️</div>
        </div>
      </div>

      <!-- Filters Panel -->
      <div class="filter-panel">
        <!-- Row 1: Search & Primary Filters -->
        <div class="filter-main-row" style="display: flex; gap: 0.75rem; width: 100%; align-items: center; flex-wrap: wrap;">
          <div class="search-box" style="flex: 1; min-width: 250px;">
            <input 
              type="text" 
              v-model="filters.keyword" 
              @input="handleSearch"
              placeholder="🔍 Tìm theo mã SP, tên giày, SKU..." 
              class="input-search"
              @keyup.enter="searchProducts"
            />
          </div>

          <select v-model="filters.brandId" class="select-filter" @change="searchProducts">
            <option :value="null">Tất cả thương hiệu</option>
            <option v-for="b in attributes.brands" :key="b.id" :value="b.id">{{ b.name || b.tenThuongHieu }}</option>
          </select>

          <select v-model="filters.categoryId" class="select-filter" @change="searchProducts">
            <option :value="null">Tất cả danh mục</option>
            <option v-for="c in attributes.categories" :key="c.id" :value="c.id">{{ c.name || c.tenDanhMuc }}</option>
          </select>

          <select v-model="filters.stockStatus" class="select-filter" @change="searchProducts">
            <option :value="null">Tất cả tồn kho</option>
            <option value="IN_STOCK">🟢 Còn hàng (>0)</option>
            <option value="LOW_STOCK">⚠️ Sắp hết (&le;10)</option>
            <option value="OUT_OF_STOCK">🔴 Hết hàng (=0)</option>
          </select>

          <select v-model="filters.status" class="select-filter" @change="searchProducts">
            <option :value="null">Tất cả trạng thái</option>
            <option :value="1">Đang kinh doanh</option>
            <option :value="0">Ngừng kinh doanh</option>
          </select>

          <button 
            type="button" 
            @click="showAdvancedFilters = !showAdvancedFilters" 
            class="btn-advanced-toggle"
            :style="{
              padding: '0.6rem 0.9rem',
              border: showAdvancedFilters ? '1.5px solid #2563eb' : '1px solid #cbd5e1',
              borderRadius: '8px',
              fontSize: '0.88rem',
              fontWeight: '700',
              background: showAdvancedFilters ? '#eff6ff' : '#f8fafc',
              color: showAdvancedFilters ? '#2563eb' : '#334155',
              cursor: 'pointer',
              display: 'flex',
              alignItems: 'center',
              gap: '0.35rem'
            }"
          >
            <span>⚙️ Nâng cao</span>
            <span v-if="activeAdvancedFilterCount > 0" style="background: #2563eb; color: white; border-radius: 50%; width: 18px; height: 18px; display: inline-flex; align-items: center; justify-content: center; font-size: 11px;">
              {{ activeAdvancedFilterCount }}
            </span>
          </button>

          <button @click="searchProducts" class="btn-search-trigger">Tìm kiếm</button>
          <button @click="resetFilters" class="btn-reset-filters" style="background: #f1f5f9; color: #475569; border: 1px solid #cbd5e1; padding: 0.6rem 0.9rem; border-radius: 8px; font-weight: 600; font-size: 0.88rem; cursor: pointer;">
            🔄 Đặt lại
          </button>
        </div>

        <!-- Row 2: Advanced Filters Drawer -->
        <div v-show="showAdvancedFilters" class="advanced-filter-row" style="display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 0.75rem; width: 100%; margin-top: 1rem; padding-top: 1rem; border-top: 1px dashed #e2e8f0;">
          <div>
            <label style="font-size: 0.78rem; font-weight: 700; color: #475569; display: block; margin-bottom: 0.3rem;">GIỚI TÍNH</label>
            <select v-model="filters.gender" class="select-filter" style="width: 100%;" @change="searchProducts">
              <option :value="null">Tất cả giới tính</option>
              <option value="NAM">Nam</option>
              <option value="NU">Nữ</option>
              <option value="UNISEX">Unisex</option>
            </select>
          </div>

          <div>
            <label style="font-size: 0.78rem; font-weight: 700; color: #475569; display: block; margin-bottom: 0.3rem;">CHẤT LIỆU</label>
            <select v-model="filters.materialId" class="select-filter" style="width: 100%;" @change="searchProducts">
              <option :value="null">Tất cả chất liệu</option>
              <option v-for="m in attributes.materials" :key="m.id" :value="m.id">{{ m.name || m.tenChatLieu }}</option>
            </select>
          </div>

          <div>
            <label style="font-size: 0.78rem; font-weight: 700; color: #475569; display: block; margin-bottom: 0.3rem;">ĐẾ GIÀY</label>
            <select v-model="filters.soleId" class="select-filter" style="width: 100%;" @change="searchProducts">
              <option :value="null">Tất cả đế giày</option>
              <option v-for="s in attributes.soles" :key="s.id" :value="s.id">{{ s.name || s.tenDeGiay }}</option>
            </select>
          </div>

          <div>
            <label style="font-size: 0.78rem; font-weight: 700; color: #475569; display: block; margin-bottom: 0.3rem;">CỔ GIÀY</label>
            <select v-model="filters.collarId" class="select-filter" style="width: 100%;" @change="searchProducts">
              <option :value="null">Tất cả cổ giày</option>
              <option v-for="col in attributes.collars" :key="col.id" :value="col.id">{{ col.name || col.tenCoGiay }}</option>
            </select>
          </div>

          <div>
            <label style="font-size: 0.78rem; font-weight: 700; color: #475569; display: block; margin-bottom: 0.3rem;">KÍCH CỠ (SIZE)</label>
            <select v-model="filters.sizeId" class="select-filter" style="width: 100%;" @change="searchProducts">
              <option :value="null">Tất cả size</option>
              <option v-for="sz in attributes.sizes" :key="sz.id" :value="sz.id">Size {{ sz.name || sz.value }}</option>
            </select>
          </div>

          <div>
            <label style="font-size: 0.78rem; font-weight: 700; color: #475569; display: block; margin-bottom: 0.3rem;">MÀU SẮC</label>
            <select v-model="filters.colorId" class="select-filter" style="width: 100%;" @change="searchProducts">
              <option :value="null">Tất cả màu sắc</option>
              <option v-for="cl in attributes.colors" :key="cl.id" :value="cl.id">{{ cl.name || cl.tenMau }}</option>
            </select>
          </div>

          <div>
            <label style="font-size: 0.78rem; font-weight: 700; color: #475569; display: block; margin-bottom: 0.3rem;">GIÁ TỪ (VNĐ)</label>
            <input 
              type="number" 
              v-model.number="filters.minPrice" 
              placeholder="0" 
              class="select-filter" 
              style="width: 100%;"
              @change="searchProducts"
            />
          </div>

          <div>
            <label style="font-size: 0.78rem; font-weight: 700; color: #475569; display: block; margin-bottom: 0.3rem;">GIÁ ĐẾN (VNĐ)</label>
            <input 
              type="number" 
              v-model.number="filters.maxPrice" 
              placeholder="Ví dụ: 3000000" 
              class="select-filter" 
              style="width: 100%;"
              @change="searchProducts"
            />
          </div>

          <div>
            <label style="font-size: 0.78rem; font-weight: 700; color: #475569; display: block; margin-bottom: 0.3rem;">SẮP XẾP</label>
            <select v-model="filters.sortBy" class="select-filter" style="width: 100%;" @change="searchProducts">
              <option value="id_desc">Mới nhất</option>
              <option value="id_asc">Cũ nhất</option>
              <option value="name_asc">Tên: A ➔ Z</option>
              <option value="name_desc">Tên: Z ➔ A</option>
            </select>
          </div>
        </div>
      </div>

      <!-- Table Actions Toolbar -->
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: -0.5rem; flex-wrap: wrap; gap: 0.75rem;">
        <div style="font-size: 0.9rem; color: #475569; font-weight: 600;">
          Tìm thấy <strong style="color: #0f172a;">{{ totalElements }}</strong> sản phẩm
          <span v-if="selectedVariantIds.length > 0" style="margin-left: 0.5rem; color: #2563eb;">
            (Đã chọn <strong>{{ selectedVariantIds.length }}</strong> biến thể)
          </span>
        </div>

        <div style="display: flex; gap: 0.75rem; align-items: center;">
          <div style="display: flex; align-items: center; gap: 0.35rem; font-size: 0.85rem; color: #64748b;">
            <span>Hiển thị:</span>
            <select v-model.number="filters.pageSize" @change="changePageSize" style="padding: 0.35rem 0.6rem; border: 1px solid #cbd5e1; border-radius: 6px; font-weight: 600; font-size: 0.85rem; outline: none; background: white;">
              <option :value="10">10 SP / trang</option>
              <option :value="20">20 SP / trang</option>
              <option :value="50">50 SP / trang</option>
              <option :value="100">100 SP / trang</option>
            </select>
          </div>

          <button 
            @click="exportToExcel" 
            style="padding: 0.45rem 0.9rem; background: #ecfdf5; color: #047857; border: 1px solid #a7f3d0; border-radius: 8px; font-weight: 700; font-size: 0.85rem; cursor: pointer; display: inline-flex; align-items: center; gap: 0.35rem; transition: background 0.15s;"
            title="Xuất toàn bộ danh sách sản phẩm và các biến thể ra file Excel"
          >
            📥 Xuất Excel
          </button>
        </div>
      </div>

      <!-- Products Table list with Accordion expansion -->
      <div class="panel-table">
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải danh sách sản phẩm...</p>
        </div>
        <div v-else-if="products.length === 0" class="empty-state">
          Không tìm thấy sản phẩm nào khớp bộ lọc.
        </div>
        <div v-else class="table-wrapper">
          <table class="products-table">
            <thead>
              <tr>
                <th class="col-exp"></th>
                <th>ẢNH</th>
                <th>MÃ SẢN PHẨM</th>
                <th>TÊN SẢN PHẨM</th>
                <th>THƯƠNG HIỆU / DANH MỤC</th>
                <th>ĐẾ / CHẤT LIỆU</th>
                <th>KHOẢNG GIÁ (VND)</th>
                <th>TỒN KHO</th>
                <th>TRẠNG THÁI</th>
                <th class="col-actions-head" v-if="authStore.isAdmin">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <template v-for="product in products" :key="product.id">
                <!-- Main Product Row -->
                <tr :class="{ 'row-expanded': expandedProductIds.includes(product.id) }">
                  <!-- Accordion Toggle Arrow -->
                  <td class="col-exp">
                    <button 
                      type="button" 
                      @click="toggleExpand(product.id)" 
                      class="btn-toggle-row"
                      :title="expandedProductIds.includes(product.id) ? 'Thu gọn' : 'Xem biến thể'"
                    >
                      {{ expandedProductIds.includes(product.id) ? '▼' : '▶' }}
                    </button>
                  </td>
                  <td class="col-image">
                    <div class="img-wrapper">
                      <img 
                        v-if="product.hinhAnhList && product.hinhAnhList.length > 0" 
                        :src="resolveImageUrl(typeof product.hinhAnhList[0] === 'object' ? (product.hinhAnhList[0].duongDanAnh || product.hinhAnhList[0].url) : product.hinhAnhList[0])" 
                        alt="Thumbnail" 
                        @error="handleImageError"
                      />
                      <div v-else class="img-placeholder">👟</div>
                    </div>
                  </td>
                  <td class="col-code">
                    <strong class="text-blue">{{ product.maSanPham }}</strong>
                  </td>
                  <td class="col-name">
                    <span class="product-title-text">{{ product.tenSanPham }}</span>
                    <span class="product-sku-count" v-if="product.bienTheList">
                      ({{ product.bienTheList.length }} biến thể)
                    </span>
                    <!-- Display overall active promotions on this product -->
                    <div class="product-active-promos" v-if="getProductActivePromotions(product).length > 0" style="margin-top: 4px; display: flex; flex-wrap: wrap; gap: 4px;">
                      <router-link 
                        v-for="promoName in getProductActivePromotions(product)" 
                        :key="promoName"
                        :to="`/admin/promotions?keyword=${encodeURIComponent(promoName)}`" 
                        class="promo-badge-tag-link"
                        style="font-size: 10px; color: #d97706; background: #fef3c7; border: 1px solid #fde68a; padding: 1px 6px; border-radius: 3px; text-decoration: none; font-weight: bold; display: inline-flex; align-items: center;"
                        title="Nhấn để xem đợt giảm giá này"
                      >
                        🔥 {{ promoName }}
                      </router-link>
                    </div>
                  </td>
                  <td>
                    <span class="badge-tag brand">{{ product.tenThuongHieu }}</span>
                    <span class="badge-tag category">{{ product.tenDanhMuc }}</span>
                  </td>
                  <td class="col-specs">
                    <span>{{ product.tenDeGiay }}</span><br>
                    <span class="sub-spec">{{ product.tenChatLieu }}</span>
                  </td>
                  <td class="col-price-range">
                    {{ getPriceRange(product) }}
                  </td>
                  <td>
                    <span :class="['stock-count-badge', getStockStatusClass(product)]">
                      {{ getSumAvailableStock(product) }} đôi
                    </span>
                  </td>
                  <td>
                    <span :class="['badge-status', product.trangThai === 1 ? 'active' : 'inactive']">
                      {{ product.trangThai === 1 ? 'Đang bán' : 'Ngừng kinh doanh' }}
                    </span>
                  </td>
                  <td class="col-actions" v-if="authStore.isAdmin">
                    <button @click="editProduct(product.id)" class="action-btn edit" title="Sửa thông tin">✏️</button>
                    <button 
                      @click="toggleStatus(product)" 
                      :class="['action-btn', product.trangThai === 1 ? 'delete' : 'restore']"
                      :title="product.trangThai === 1 ? 'Ngừng kinh doanh' : 'Kinh doanh lại'"
                    >
                      {{ product.trangThai === 1 ? '❌' : '✅' }}
                    </button>
                  </td>
                </tr>

                <!-- Expanded Sub-row showing variants details table -->
                <tr v-if="expandedProductIds.includes(product.id)">
                  <td :colspan="authStore.isAdmin ? 10 : 9" class="expanded-detail-cell">
                    <div class="variants-nested-card">
                      <div class="nested-header" style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px;">
                        <h4>Danh sách biến thể chi tiết của: <strong>{{ product.tenSanPham }}</strong></h4>
                        <button 
                          @click="printSelectedBarcodes(product)"
                          class="btn-primary-admin"
                          style="font-size: 13px; padding: 6px 12px; background-color: var(--accent-color); border: none; border-radius: 4px; color: #fff; cursor: pointer; display: inline-flex; align-items: center; gap: 4px;"
                        >
                          🖨️ In mã vạch đã chọn
                        </button>
                      </div>
                      
                      <table class="nested-variants-table" v-if="product.bienTheList && product.bienTheList.length > 0">
                        <thead>
                          <tr>
                            <th style="width: 40px; text-align: center;">
                              <input 
                                type="checkbox" 
                                @change="toggleSelectAllVariants(product, $event)" 
                                :checked="isAllVariantsSelected(product)" 
                              />
                            </th>
                            <th>MÃ SKU</th>
                            <th>MÀU SẮC</th>
                            <th>KÍCH CỠ (SIZE)</th>
                            <th v-if="authStore.isAdmin">GIÁ NHẬP</th>
                            <th>GIÁ NIÊM YẾT</th>
                            <th>GIÁ BÁN THỰC TẾ</th>
                            <th>TỒN KHO</th>
                            <th>TRẠNG THÁI</th>
                            <th>LIÊN KẾT LUỒNG</th>
                          </tr>
                        </thead>
                        <tbody>
                          <tr v-for="v in product.bienTheList" :key="v.id">
                            <td style="text-align: center;">
                               <input 
                                 type="checkbox" 
                                 v-model="selectedVariantIds" 
                                 :value="v.id" 
                               />
                             </td>
                             <td class="nested-sku code-font">{{ v.maSku }}</td>
                            <td>
                              <div class="nested-color">
                                <span class="color-dot" :style="{ backgroundColor: v.maHexMauSac }"></span>
                                {{ v.tenMauSac }}
                              </div>
                            </td>
                            <td><strong>Size {{ v.giaTriKichCo }}</strong></td>
                            <td class="cost-price" v-if="authStore.isAdmin">{{ formatPrice(v.giaNhap) }}</td>
                            <td class="strike-price">{{ formatPrice(v.giaNiemYet) }}</td>
                            <td class="sell-price font-bold">
                              {{ formatPrice(v.giaBan) }}
                              <span class="sale-badge-mini" v-if="v.giaBan < v.giaNiemYet">
                                -{{ Math.round((1 - v.giaBan / v.giaNiemYet) * 100) }}%
                              </span>
                              <!-- Display active promotion campaign name link -->
                              <div v-if="v.tenChienDich" class="active-promo-link-wrapper" style="margin-top: 4px;">
                                <router-link 
                                  :to="`/admin/promotions?keyword=${encodeURIComponent(v.tenChienDich)}`" 
                                  class="active-promo-badge-link"
                                  title="Nhấn để xem chi tiết đợt giảm giá này"
                                  style="font-size: 11px; color: #ef4444; background: #fee2e2; padding: 2px 6px; border-radius: 4px; display: inline-flex; align-items: center; text-decoration: none; border: 1px solid #fecaca; font-weight: bold;"
                                >
                                  ⚡ {{ v.tenChienDich }}
                                </router-link>
                              </div>
                            </td>
                            <td class="text-success font-bold">
                               <strong>{{ v.soLuongKhaDung }} đôi</strong>
                            </td>
                            <td>
                              <span 
                                :class="[
                                  'nested-stock-badge', 
                                  v.soLuongKhaDung === 0 ? 'out' : (v.soLuongKhaDung <= v.mucTonKhoToiThieu ? 'warn' : 'ok')
                                ]"
                              >
                                {{ v.soLuongKhaDung === 0 ? 'Hết hàng' : (v.soLuongKhaDung <= v.mucTonKhoToiThieu ? 'Sắp hết' : 'Sẵn sàng') }}
                              </span>
                            </td>
                            <td>
                              <div class="variant-actions">
                                <router-link 
                                  :to="`/admin/pos?sku=${v.maSku}`" 
                                  class="btn-variant-action pos"
                                  title="Thêm và bán sản phẩm này trực tiếp tại quầy POS"
                                >
                                  🛒 Bán POS
                                </router-link>
                                <button 
                                  @click="printBarcode(product, v)" 
                                  class="btn-variant-action print-barcode-btn"
                                  title="In nhãn tem mã vạch cho biến thể này"
                                  style="background-color: rgba(78, 115, 223, 0.1); color: var(--accent-color); border: none; cursor: pointer;"
                                >
                                  🖨️ In tem
                                </button>
                                <router-link 
                                  v-if="v.giaBan < v.giaNiemYet"
                                  :to="`/admin/promotions?keyword=${product.tenSanPham}`" 
                                  class="btn-variant-action promo"
                                  title="Xem chi tiết chiến dịch khuyến mại"
                                >
                                  ⚡ Khuyến mại
                                </router-link>
                              </div>
                            </td>
                          </tr>
                        </tbody>
                      </table>
                      <div class="nested-empty" v-else>
                        Sản phẩm này hiện chưa có biến thể chi tiết nào được cấu hình.
                      </div>
                    </div>
                  </td>
                </tr>
              </template>
            </tbody>
          </table>
        </div>

        <!-- Pagination -->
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
import { ref, onMounted, onActivated, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import * as XLSX from 'xlsx';
import AdminLayout from '../components/AdminLayout.vue';
import * as attributeService from '../services/attributeService';
import * as productService from '../services/productService';
import { useAuthStore } from '../stores/auth';
import { useAttributeStore } from '../stores/attributes';

const authStore = useAuthStore();
const attributeStore = useAttributeStore();
const isJsBarcodeLoaded = ref(false);

const router = useRouter();
const route = useRoute();
const products = ref([]);
const loading = ref(true);
const totalPages = ref(0);
const totalElements = ref(0);
const currentPage = ref(0);

const expandedProductIds = ref([]);
const selectedVariantIds = ref([]);
const showAdvancedFilters = ref(false);

const filters = ref({
  keyword: '',
  brandId: null,
  categoryId: null,
  soleId: null,
  materialId: null,
  collarId: null,
  gender: null,
  sizeId: null,
  colorId: null,
  minPrice: null,
  maxPrice: null,
  stockStatus: null,
  status: null,
  sortBy: 'id_desc',
  pageSize: 10
});

const attributes = computed(() => ({
  brands: attributeStore.brands || [],
  categories: attributeStore.categories || [],
  soles: attributeStore.soles || [],
  materials: attributeStore.materials || [],
  collars: attributeStore.collars || [],
  sizes: attributeStore.sizes || [],
  colors: attributeStore.colors || []
}));

const activeAdvancedFilterCount = computed(() => {
  let count = 0;
  if (filters.value.gender) count++;
  if (filters.value.materialId) count++;
  if (filters.value.soleId) count++;
  if (filters.value.collarId) count++;
  if (filters.value.sizeId) count++;
  if (filters.value.colorId) count++;
  if (filters.value.minPrice !== null && filters.value.minPrice !== '') count++;
  if (filters.value.maxPrice !== null && filters.value.maxPrice !== '') count++;
  if (filters.value.sortBy && filters.value.sortBy !== 'id_desc') count++;
  return count;
});

const kpis = ref({
  totalProducts: 0,
  activeProducts: 0,
  hiddenProducts: 0,
  totalStock: 0,
  lowStockCount: 0
});

onMounted(() => {
  if (route.query.keyword) {
    filters.value.keyword = route.query.keyword;
  }
  fetchAttributes();
  fetchStatistics();
  fetchProducts();

  if (!document.getElementById('jsbarcode-script')) {
    const script = document.createElement('script');
    script.id = 'jsbarcode-script';
    script.src = 'https://unpkg.com/jsbarcode@3.11.5/dist/JsBarcode.all.min.js';
    script.onload = () => {
      isJsBarcodeLoaded.value = true;
    };
    document.head.appendChild(script);
  } else if (window.JsBarcode) {
    isJsBarcodeLoaded.value = true;
  }
});

onActivated(() => {
  if (route.query.keyword && filters.value.keyword !== route.query.keyword) {
    filters.value.keyword = route.query.keyword;
    searchProducts();
  } else if (products.value.length === 0) {
    fetchProducts();
    fetchStatistics();
  } else {
    // Background refresh without spinner
    fetchProducts(true);
    fetchStatistics();
  }
});

// Accordion toggle
function toggleExpand(id) {
  const index = expandedProductIds.value.indexOf(id);
  if (index > -1) {
    expandedProductIds.value.splice(index, 1);
  } else {
    expandedProductIds.value.push(id);
  }
}

async function fetchAttributes() {
  try {
    await attributeStore.fetchAllAttributes();
  } catch (error) {
    console.error('Lỗi tải thuộc tính:', error);
  }
}

async function fetchStatistics() {
  try {
    const res = await productService.getProductStatistics();
    if (res && res.data) {
      kpis.value = {
        totalProducts: res.data.totalProducts || 0,
        activeProducts: res.data.activeProducts || 0,
        hiddenProducts: res.data.hiddenProducts || 0,
        totalStock: res.data.totalStock || 0,
        lowStockCount: res.data.lowStockCount || 0
      };
    }
  } catch (err) {
    console.error('Lỗi tải thống kê:', err);
  }
}

async function fetchProducts(isBackground = false) {
  if (!isBackground && products.value.length === 0) {
    loading.value = true;
  }
  try {
    const params = {
      page: currentPage.value,
      size: filters.value.pageSize || 10,
      sortBy: filters.value.sortBy || 'id_desc'
    };
    if (filters.value.keyword && filters.value.keyword.trim()) params.keyword = filters.value.keyword.trim();
    if (filters.value.brandId) params.brandId = filters.value.brandId;
    if (filters.value.categoryId) params.categoryId = filters.value.categoryId;
    if (filters.value.soleId) params.soleId = filters.value.soleId;
    if (filters.value.materialId) params.materialId = filters.value.materialId;
    if (filters.value.collarId) params.collarId = filters.value.collarId;
    if (filters.value.gender) params.gender = filters.value.gender;
    if (filters.value.sizeId) params.sizeId = filters.value.sizeId;
    if (filters.value.colorId) params.colorId = filters.value.colorId;
    if (filters.value.minPrice !== null && filters.value.minPrice !== '') params.minPrice = filters.value.minPrice;
    if (filters.value.maxPrice !== null && filters.value.maxPrice !== '') params.maxPrice = filters.value.maxPrice;
    if (filters.value.stockStatus) params.stockStatus = filters.value.stockStatus;
    if (filters.value.status !== null && filters.value.status !== '') params.status = filters.value.status;

    const response = await productService.getProducts(params);
    products.value = response.data.content || [];
    totalPages.value = response.data.totalPages || 0;
    totalElements.value = response.data.totalElements || 0;
  } catch (error) {
    console.error('Lỗi tải sản phẩm:', error);
  } finally {
    loading.value = false;
  }
}

let searchTimeout = null;
function handleSearch() {
  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    searchProducts();
  }, 400);
}

function searchProducts() {
  currentPage.value = 0;
  expandedProductIds.value = [];
  fetchProducts();
}

function changePage(page) {
  currentPage.value = page;
  expandedProductIds.value = [];
  fetchProducts();
}

function changePageSize() {
  currentPage.value = 0;
  fetchProducts();
}

function resetFilters() {
  filters.value = {
    keyword: '',
    brandId: null,
    categoryId: null,
    soleId: null,
    materialId: null,
    collarId: null,
    gender: null,
    sizeId: null,
    colorId: null,
    minPrice: null,
    maxPrice: null,
    stockStatus: null,
    status: null,
    sortBy: 'id_desc',
    pageSize: filters.value.pageSize || 10
  };
  searchProducts();
}

function quickFilter(type) {
  if (type === 'status_1') {
    filters.value.status = 1;
    filters.value.stockStatus = null;
  } else if (type === 'stock_low') {
    filters.value.stockStatus = 'LOW_STOCK';
    filters.value.status = null;
  } else {
    resetFilters();
    return;
  }
  searchProducts();
}

function exportToExcel() {
  if (!products.value || products.value.length === 0) {
    alert('Không có dữ liệu sản phẩm để xuất Excel!');
    return;
  }

  const exportData = [];
  products.value.forEach(p => {
    if (p.bienTheList && p.bienTheList.length > 0) {
      p.bienTheList.forEach(v => {
        exportData.push({
          'Mã Sản Phẩm': p.maSanPham,
          'Tên Sản Phẩm': p.tenSanPham,
          'Thương Hiệu': p.tenThuongHieu || '',
          'Danh Mục': p.tenDanhMuc || '',
          'Đế Giày': p.tenDeGiay || '',
          'Chất Liệu': p.tenChatLieu || '',
          'Cổ Giày': p.tenCoGiay || '',
          'Mã SKU': v.maSku || '',
          'Màu Sắc': v.tenMauSac || '',
          'Kích Cỡ (Size)': v.giaTriKichCo || '',
          'Giá Nhập (VNĐ)': v.giaNhap || 0,
          'Giá Niêm Yết (VNĐ)': v.giaNiemYet || 0,
          'Giá Bán Thực Tế (VNĐ)': v.giaBan || 0,
          'Tồn Kho Khả Dụng': v.soLuongKhaDung !== undefined ? v.soLuongKhaDung : (v.soLuongTon || 0),
          'Trạng Thái SP': p.trangThai === 1 ? 'Đang kinh doanh' : 'Ngừng kinh doanh'
        });
      });
    } else {
      exportData.push({
        'Mã Sản Phẩm': p.maSanPham,
        'Tên Sản Phẩm': p.tenSanPham,
        'Thương Hiệu': p.tenThuongHieu || '',
        'Danh Mục': p.tenDanhMuc || '',
        'Đế Giày': p.tenDeGiay || '',
        'Chất Liệu': p.tenChatLieu || '',
        'Cổ Giày': p.tenCoGiay || '',
        'Mã SKU': '',
        'Màu Sắc': '',
        'Kích Cỡ (Size)': '',
        'Giá Nhập (VNĐ)': 0,
        'Giá Niêm Yết (VNĐ)': 0,
        'Giá Bán Thực Tế (VNĐ)': 0,
        'Tồn Kho Khả Dụng': getSumAvailableStock(p),
        'Trạng Thái SP': p.trangThai === 1 ? 'Đang kinh doanh' : 'Ngừng kinh doanh'
      });
    }
  });

  const worksheet = XLSX.utils.json_to_sheet(exportData);
  const workbook = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(workbook, worksheet, 'DanhSachSanPham');
  XLSX.writeFile(workbook, `Danh_Sach_San_Pham_${new Date().toISOString().slice(0, 10)}.xlsx`);
}

function editProduct(id) {
  router.push(`/admin/products/${id}/edit`);
}

// Enable/Disable Status toggle helper
async function toggleStatus(product) {
  const isCurrentlyActive = product.trangThai === 1;
  const actionName = isCurrentlyActive ? 'ngừng kinh doanh' : 'kinh doanh lại';
  
  if (confirm(`Bạn có chắc chắn muốn ${actionName} sản phẩm này không?`)) {
    try {
      const targetStatus = isCurrentlyActive ? 0 : 1;
      await productService.updateProductStatus(product.id, targetStatus);
      alert(`Đã ${actionName} sản phẩm thành công!`);
      fetchProducts();
    } catch (error) {
      alert('Thao tác trạng thái thất bại. Vui lòng thử lại.');
      console.error(error);
    }
  }
}

import { formatPrice } from '../utils/format';

function getSumStock(product) {
  if (!product.bienTheList) return 0;
  return product.bienTheList.reduce((sum, v) => {
    const actual = v.soLuongTonThucTe !== undefined ? v.soLuongTonThucTe : (v.soLuongTon || 0);
    return sum + actual;
  }, 0);
}

function getSumAvailableStock(product) {
  if (!product.bienTheList) return 0;
  return product.bienTheList.reduce((sum, v) => {
    const avail = v.soLuongKhaDung !== undefined ? v.soLuongKhaDung : (v.soLuongTon || 0);
    return sum + avail;
  }, 0);
}

function getProductActivePromotions(product) {
  if (!product.bienTheList) return [];
  const promos = product.bienTheList
    .map(v => v.tenChienDich)
    .filter((value, index, self) => value && self.indexOf(value) === index);
  return promos;
}

function getPriceRange(product) {
  if (!product.bienTheList || product.bienTheList.length === 0) return 'Chưa có giá';
  const prices = product.bienTheList.map(v => v.giaBan).filter(p => p !== null);
  if (prices.length === 0) return 'Chưa có giá';
  const min = Math.min(...prices);
  const max = Math.max(...prices);
  if (min === max) return formatPrice(min);
  return `${formatPrice(min)} - ${formatPrice(max)}`;
}

function getStockStatusClass(product) {
  const sum = getSumAvailableStock(product);
  if (sum === 0) return 'stock-out';
  
  // check if any variant is low stock based on available stock
  const hasLow = product.bienTheList && product.bienTheList.some(v => {
    const avail = v.soLuongKhaDung !== undefined ? v.soLuongKhaDung : (v.soLuongTon || 0);
    return avail <= (v.mucTonKhoToiThieu || 5);
  });
  if (hasLow) return 'stock-warn';
  return 'stock-ok';
}

function resolveImageUrl(url) {
  if (!url) return 'https://placehold.co/48?text=Giay';
  if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('data:')) {
    return url;
  }
  const cleanPath = url.startsWith('/') ? url : '/' + url;
  return 'http://localhost:8080' + cleanPath;
}

function handleImageError(e) {
  e.target.src = 'https://placehold.co/48?text=Giay';
}

function printBarcode(product, variant) {
  if (!isJsBarcodeLoaded.value || !window.JsBarcode) {
    alert('Thư viện tạo mã vạch đang được tải, vui lòng thử lại sau vài giây.');
    return;
  }

  // Generate the barcode as a crisp vector SVG in the parent window
  let svgHtml = '';
  try {
    const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
    window.JsBarcode(svg, variant.maSku, {
      format: "CODE128",
      width: 1.5,
      height: 35,
      displayValue: true,
      fontSize: 10,
      margin: 0
    });
    svg.setAttribute("style", "width: 100%; height: auto; image-rendering: pixelated;");
    svgHtml = svg.outerHTML;
  } catch (err) {
    console.error("Lỗi vẽ mã vạch trên SVG:", err);
    alert(`Lỗi vẽ mã vạch cho sản phẩm này: ${err.message}`);
    return;
  }

  const printWindow = window.open('', '_blank', 'width=650,height=450');
  if (!printWindow) {
    alert('Không thể mở cửa sổ in. Vui lòng kiểm duyệt quyền mở popup trong trình duyệt.');
    return;
  }

  printWindow.document.write(`
    <html>
      <head>
        <title>In nhãn mã vạch SKU - ${variant.maSku}</title>
        <style>
          @page {
            size: 65mm 30mm;
            margin: 0;
          }
          body {
            font-family: 'Inter', system-ui, sans-serif;
            margin: 0;
            padding: 3px;
            width: 65mm;
            height: 30mm;
            box-sizing: border-box;
            background-color: #fff;
            display: flex;
            align-items: center;
            justify-content: center;
          }
          .label-container {
            display: flex;
            width: 100%;
            height: 100%;
            align-items: center;
            justify-content: space-between;
            box-sizing: border-box;
          }
          .info-panel {
            width: 44mm;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            text-align: center;
          }
          .title {
            font-size: 7.5px;
            font-weight: 700;
            margin: 0;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            width: 100%;
            text-transform: uppercase;
            color: #000;
          }
          .meta {
            font-size: 6.5px;
            color: #334155;
            margin: 1px 0;
            font-weight: 500;
          }
          .barcode-box {
            margin: 1px 0;
            width: 42mm;
            height: 12mm;
            display: flex;
            justify-content: center;
            align-items: center;
          }
          .barcode-box svg {
            width: 100% !important;
            height: 100% !important;
          }
          .price {
            font-size: 8px;
            font-weight: 800;
            color: #000;
            margin: 0;
          }
          .qr-panel {
            width: 16mm;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            border-left: 1px dashed #cbd5e1;
            padding-left: 4px;
            height: 85%;
          }
          .qr-code-img {
            width: 14mm !important;
            height: 14mm !important;
          }
          .qr-label {
            font-size: 5px;
            font-weight: 700;
            color: #475569;
            margin-top: 2px;
            letter-spacing: 0.5px;
          }
        </style>
      </head>
      <body>
        <div class="label-container">
          <!-- Left side: SKU Barcode & Info -->
          <div class="info-panel">
            <div class="title">${product.tenSanPham}</div>
            <div class="meta">Màu: ${variant.tenMauSac} | Size: ${variant.giaTriKichCo}</div>
            <div class="barcode-box">
              ${svgHtml}
            </div>
            <div class="price">Giá: ${new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(variant.giaBan)}</div>
          </div>
          
          <!-- Right side: QR Code for reliable webcam scanning -->
          <div class="qr-panel">
            <img class="qr-code-img" src="https://api.qrserver.com/v1/create-qr-code/?size=80x80&data=${encodeURIComponent(variant.maSku)}" alt="QR" />
            <div class="qr-label">QUÉT CAMERA</div>
          </div>
        </div>
        
        \u003cscript\u003e
          window.onload = function() {
            setTimeout(function() {
              window.print();
              window.close();
            }, 350);
          }
        \u003c\u002fscript\u003e
      </body>
    </html>
  `);
  printWindow.document.close();
}
function toggleSelectAllVariants(product, event) {
  if (!product.bienTheList) return;
  const ids = product.bienTheList.map(v => v.id);
  if (event.target.checked) {
    ids.forEach(id => {
      if (!selectedVariantIds.value.includes(id)) {
        selectedVariantIds.value.push(id);
      }
    });
  } else {
    selectedVariantIds.value = selectedVariantIds.value.filter(id => !ids.includes(id));
  }
}

function isAllVariantsSelected(product) {
  if (!product.bienTheList || product.bienTheList.length === 0) return false;
  return product.bienTheList.every(v => selectedVariantIds.value.includes(v.id));
}

function printSelectedBarcodes(product) {
  if (!isJsBarcodeLoaded.value || !window.JsBarcode) {
    alert('Thư viện tạo mã vạch đang được tải, vui lòng thử lại sau vài giây.');
    return;
  }

  if (!product.bienTheList || product.bienTheList.length === 0) {
    alert('Sản phẩm không có biến thể nào.');
    return;
  }

  const selectedVariants = product.bienTheList.filter(v => selectedVariantIds.value.includes(v.id));
  if (selectedVariants.length === 0) {
    alert('Vui lòng chọn ít nhất 1 biến thể sản phẩm chi tiết bằng checkbox để in!');
    return;
  }

  let pagesHtml = '';
  for (const variant of selectedVariants) {
    let svgHtml = '';
    try {
      const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
      window.JsBarcode(svg, variant.maSku, {
        format: "CODE128",
        width: 1.5,
        height: 35,
        displayValue: true,
        fontSize: 10,
        margin: 0
      });
      svg.setAttribute("style", "width: 100%; height: auto; image-rendering: pixelated;");
      svgHtml = svg.outerHTML;
    } catch (err) {
      console.error("Lỗi vẽ mã vạch trên SVG cho SKU:", variant.maSku, err);
      continue;
    }

    const priceText = new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(variant.giaBan);
    pagesHtml += `
      <div class="label-page">
        <div class="label-container">
          <div class="info-panel">
            <div class="title">${product.tenSanPham}</div>
            <div class="meta">Màu: ${variant.tenMauSac} | Size: ${variant.giaTriKichCo}</div>
            <div class="barcode-box">
              ${svgHtml}
            </div>
            <div class="price">Giá: ${priceText}</div>
          </div>
          <div class="qr-panel">
            <img class="qr-code-img" src="https://api.qrserver.com/v1/create-qr-code/?size=80x80&data=${encodeURIComponent(variant.maSku)}" alt="QR" />
            <div class="qr-label">QUÉT CAMERA</div>
          </div>
        </div>
      </div>
    `;
  }

  const printWindow = window.open('', '_blank', 'width=650,height=450');
  if (!printWindow) {
    alert('Không thể mở cửa sổ in. Vui lòng kiểm duyệt quyền mở popup trong trình duyệt.');
    return;
  }

  printWindow.document.write(`
    <html>
      <head>
        <title>In nhãn hàng loạt - ${product.tenSanPham}</title>
        <style>
          @page {
            size: 65mm 30mm;
            margin: 0;
          }
          body {
            font-family: 'Inter', system-ui, sans-serif;
            margin: 0;
            padding: 0;
            background-color: #fff;
          }
          .label-page {
            width: 65mm;
            height: 30mm;
            box-sizing: border-box;
            padding: 3px;
            display: flex;
            align-items: center;
            justify-content: center;
            page-break-after: always;
          }
          .label-page:last-child {
            page-break-after: avoid;
          }
          .label-container {
            display: flex;
            width: 100%;
            height: 100%;
            align-items: center;
            justify-content: space-between;
            box-sizing: border-box;
          }
          .info-panel {
            width: 44mm;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            text-align: center;
          }
          .title {
            font-size: 7.5px;
            font-weight: 700;
            margin: 0;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            width: 100%;
            text-transform: uppercase;
            color: #000;
          }
          .meta {
            font-size: 6.5px;
            color: #334155;
            margin: 1px 0;
            font-weight: 500;
          }
          .barcode-box {
            margin: 1px 0;
            width: 42mm;
            height: 12mm;
            display: flex;
            justify-content: center;
            align-items: center;
          }
          .barcode-box svg {
            width: 100% !important;
            height: 100% !important;
          }
          .price {
            font-size: 8px;
            font-weight: 800;
            color: #000;
            margin: 0;
          }
          .qr-panel {
            width: 16mm;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            border-left: 1px dashed #cbd5e1;
            padding-left: 4px;
            height: 85%;
          }
          .qr-code-img {
            width: 14mm !important;
            height: 14mm !important;
          }
          .qr-label {
            font-size: 5px;
            font-weight: 700;
            color: #475569;
            margin-top: 2px;
            letter-spacing: 0.5px;
          }
        </style>
      </head>
      <body>
        ${pagesHtml}
        \u003cscript\u003e
          window.onload = function() {
            setTimeout(function() {
              window.print();
              window.close();
            }, 350);
          }
        \u003c\u002fscript\u003e
      </body>
    </html>
  `);
  printWindow.document.close();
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

/* KPIs Top Row */
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.5rem;
}

@media (max-width: 1024px) {
  .kpi-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .kpi-grid {
    grid-template-columns: 1fr;
  }
}

.kpi-card {
  background-color: #ffffff;
  border: 1px solid #e3e6f0;
  border-radius: 12px;
  padding: 1.2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 4px rgba(0,0,0,0.02);
}

.kpi-content {
  display: flex;
  flex-direction: column;
}

.kpi-label {
  font-size: 0.8rem;
  font-weight: 600;
  color: #64748b;
  text-transform: uppercase;
  margin-bottom: 0.3rem;
}

.kpi-value {
  font-size: 1.5rem;
  font-weight: 700;
  color: #1e293b;
}

.kpi-value.text-warning {
  color: #f59e0b;
}

.kpi-value.text-muted {
  color: #94a3b8;
}

.kpi-icon {
  width: 38px;
  height: 38px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.2rem;
}

.kpi-icon.bg-blue { background-color: #eff6ff; }
.kpi-icon.bg-green { background-color: #ecfdf5; }
.kpi-icon.bg-orange { background-color: #fff7ed; }
.kpi-icon.bg-gray { background-color: #f1f5f9; }

/* Filters panel */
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
  max-width: 350px;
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
  border-color: var(--accent-color);
}

.filter-dropdowns {
  display: flex;
  gap: 0.8rem;
  align-items: center;
  flex-wrap: wrap;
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

.products-table {
  width: 100%;
  border-collapse: collapse;
}

.products-table th, .products-table td {
  padding: 1rem 1.2rem;
  text-align: left;
  border-bottom: 1px solid #f1f5f9;
  vertical-align: middle;
}

.products-table th {
  background-color: #f8f9fc;
  color: #64748b;
  font-weight: 700;
  font-size: 0.75rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

/* Rows expand styling */
.btn-toggle-row {
  background: transparent;
  color: #94a3b8;
  font-size: 0.8rem;
  padding: 0.4rem;
  border-radius: 4px;
}

.btn-toggle-row:hover {
  background-color: #f1f5f9;
  color: var(--accent-color);
}

.row-expanded td {
  background-color: #f8fafc;
}

.col-exp {
  width: 40px;
  text-align: center;
  padding-right: 0 !important;
}

.col-image {
  width: 70px;
}

.img-wrapper {
  width: 48px;
  height: 48px;
  background-color: #f8fafc;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border: 1px solid #e2e8f0;
}

.img-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.img-placeholder {
  font-size: 1.5rem;
}

.product-title-text {
  font-weight: 600;
  color: #1e293b;
  font-size: 0.95rem;
  display: block;
}

.product-sku-count {
  font-size: 0.75rem;
  color: #64748b;
}

.product-code-sub {
  font-size: 0.75rem;
  color: #64748b;
  margin-top: 0.15rem;
  margin-bottom: 0.15rem;
}

.product-code-sub .text-blue {
  color: #2563eb;
  font-family: monospace;
  font-weight: 700;
}

.badge-tag {
  font-size: 0.7rem;
  font-weight: 700;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
  margin-right: 0.3rem;
  display: inline-block;
}

.badge-tag.brand {
  background-color: #eff6ff;
  color: #2563eb;
}

.badge-tag.category {
  background-color: #f5f3ff;
  color: #7c3aed;
}

.col-specs {
  font-size: 0.85rem;
}

.sub-spec {
  color: #64748b;
  font-size: 0.8rem;
}

.col-price-range {
  font-weight: 600;
  color: #0f172a;
}

.stock-count-badge {
  font-size: 0.8rem;
  font-weight: 700;
  padding: 0.25rem 0.6rem;
  border-radius: 6px;
}

.stock-count-badge.stock-ok {
  background-color: #ecfdf5;
  color: #065f46;
}

.stock-count-badge.stock-warn {
  background-color: #fff7ed;
  color: #c2410c;
}

.stock-count-badge.stock-out {
  background-color: #fef2f2;
  color: #991b1b;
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
  background-color: rgba(148, 163, 184, 0.15);
  color: #64748b;
}

.col-actions-head {
  text-align: right;
  padding-right: 2rem !important;
}

.col-actions {
  display: flex;
  gap: 0.5rem;
  justify-content: flex-end;
  padding-right: 2rem !important;
}

.action-btn {
  padding: 0.4rem 0.8rem;
  border-radius: 6px;
  font-size: 0.85rem;
  font-weight: 600;
}

.action-btn.edit {
  background-color: rgba(78, 115, 223, 0.1);
  color: var(--accent-color);
}

.action-btn.edit:hover {
  background-color: var(--accent-color);
  color: white;
}

.action-btn.delete {
  background-color: rgba(239, 68, 68, 0.1) !important;
  color: #ef4444 !important;
  border-color: rgba(239, 68, 68, 0.2) !important;
}

.action-btn.delete:hover {
  background-color: #ef4444 !important;
  color: white !important;
  border-color: #ef4444 !important;
}

.action-btn.delete::before {
  -webkit-mask: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='currentColor' stroke-width='2.5'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' d='M5.636 5.636a9 9 0 1012.728 0M12 3v9'/%3E%3C/svg%3E") no-repeat center !important;
  mask: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='currentColor' stroke-width='2.5'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' d='M5.636 5.636a9 9 0 1012.728 0M12 3v9'/%3E%3C/svg%3E") no-repeat center !important;
  background-color: #ef4444 !important;
}

.action-btn.delete:hover::before {
  background-color: white !important;
}

.action-btn.restore {
  background-color: rgba(16, 185, 129, 0.1) !important;
  color: #10b981 !important;
  border-color: rgba(16, 185, 129, 0.2) !important;
}

.action-btn.restore:hover {
  background-color: #10b981 !important;
  color: white !important;
  border-color: #10b981 !important;
}

.action-btn.restore::before {
  -webkit-mask: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='currentColor' stroke-width='2.5'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' d='M5.636 5.636a9 9 0 1012.728 0M12 3v9'/%3E%3C/svg%3E") no-repeat center !important;
  mask: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 24 24' stroke='currentColor' stroke-width='2.5'%3E%3Cpath stroke-linecap='round' stroke-linejoin='round' d='M5.636 5.636a9 9 0 1012.728 0M12 3v9'/%3E%3C/svg%3E") no-repeat center !important;
  background-color: #10b981 !important;
}

.action-btn.restore:hover::before {
  background-color: white !important;
}

/* Expanded Detail Row card styling */
.expanded-detail-cell {
  padding: 1.5rem 2rem !important;
  background-color: #f8fafc;
  border-bottom: 1.5px solid #e2e8f0 !important;
}

.variants-nested-card {
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.02);
  overflow: hidden;
}

.nested-header {
  padding: 0.8rem 1.2rem;
  border-bottom: 1px solid #e2e8f0;
  background-color: #f1f5f9;
}

.nested-header h4 {
  font-size: 0.9rem;
  font-weight: 500;
  color: #475569;
}

.nested-variants-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.85rem;
}

.nested-variants-table th, .nested-variants-table td {
  padding: 0.8rem 1.2rem;
  border-bottom: 1px solid #f1f5f9;
}

.nested-variants-table th {
  background-color: #ffffff;
  color: #64748b;
  font-weight: 600;
  font-size: 0.75rem;
  text-transform: uppercase;
}

.nested-sku {
  font-family: monospace;
  font-weight: 600;
  color: #334155;
}

.nested-color {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.color-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  border: 1px solid #cbd5e1;
  display: inline-block;
}

.strike-price {
  color: #94a3b8;
  text-decoration: line-through;
}

.sell-price {
  color: #0f172a;
  font-weight: 700;
}

.cost-price {
  color: #475569;
  font-weight: 600;
}

.nested-stock-badge {
  font-size: 0.75rem;
  font-weight: 700;
  padding: 0.2rem 0.5rem;
  border-radius: 4px;
}

.nested-stock-badge.ok {
  background-color: #d1fae5;
  color: #065f46;
}

.nested-stock-badge.warn {
  background-color: #fff7ed;
  color: #c2410c;
}

.nested-stock-badge.out {
  background-color: #fef2f2;
  color: #991b1b;
}

.nested-empty {
  padding: 1.5rem;
  text-align: center;
  color: #64748b;
}

/* Pagination */
.pagination-bar {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1.5rem;
  padding: 1rem;
  border-top: 1px solid #f1f5f9;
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

/* Premium interactive additions */
.code-font {
  font-family: Consolas, Monaco, monospace;
  font-size: 0.82rem;
  background-color: #f8fafc;
  padding: 0.15rem 0.35rem;
  border-radius: 4px;
  border: 1px solid #e2e8f0;
}
.sale-badge-mini {
  background-color: #fee2e2;
  color: #ef4444;
  font-size: 0.7rem;
  font-weight: 700;
  padding: 0.1rem 0.3rem;
  border-radius: 4px;
  margin-left: 0.3rem;
  display: inline-block;
  vertical-align: middle;
  border: 1px solid rgba(239, 68, 68, 0.2);
}
.variant-actions {
  display: flex;
  gap: 0.4rem;
  justify-content: center;
}
.btn-variant-action {
  font-size: 0.72rem;
  font-weight: 700;
  padding: 0.25rem 0.5rem;
  border-radius: 6px;
  text-decoration: none;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  transition: all 0.15s ease;
}
.btn-variant-action.pos {
  background-color: #f0fdf4;
  color: #16a34a;
  border: 1px solid #bbf7d0;
}
.btn-variant-action.pos:hover {
  background-color: #16a34a;
  color: #ffffff;
  border-color: #16a34a;
}
.btn-variant-action.promo {
  background-color: #fffbeb;
  color: #d97706;
  border: 1px solid #fef3c7;
}
.btn-variant-action.promo:hover {
  background-color: #d97706;
  color: #ffffff;
  border-color: #d97706;
}
</style>
