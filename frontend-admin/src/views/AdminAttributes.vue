<template>
  <AdminLayout>
    <div class="admin-attributes-page">
      <!-- Filter Card Section ("Bộ lọc") -->
      <div class="card-panel filter-panel">
        <div class="card-header">
          <div class="card-title-group">
            <span class="filter-icon-svg">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="#475569" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3"></polygon>
              </svg>
            </span>
            <h2 class="card-title">Bộ lọc</h2>
          </div>
        </div>

        <div class="filter-grid">
          <!-- Input Tìm kiếm -->
          <div class="filter-item flex-1">
            <label class="filter-label">Tìm kiếm</label>
            <div class="search-input-wrapper">
              <span class="search-icon-svg">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="#94a3b8" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <circle cx="11" cy="11" r="8"></circle>
                  <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
                </svg>
              </span>
              <input 
                type="text" 
                v-model="keyword" 
                @input="pageIndex = 0"
                placeholder="Tìm kiếm theo tên thuộc tính, mã màu, xuất xứ..." 
                class="form-control input-with-icon"
              />
            </div>
          </div>

          <!-- Select Loại thuộc tính -->
          <div class="filter-item">
            <label class="filter-label">Loại thuộc tính</label>
            <div class="select-wrapper">
              <select :value="activeTab" @change="selectTab($event.target.value)" class="form-control select-control">
                <option v-for="t in tabs" :key="t.key" :value="t.key">
                  {{ t.label }}
                </option>
              </select>
            </div>
          </div>

          <!-- Filter Action Buttons -->
          <div class="filter-actions-group">
            <button type="button" @click="resetFilters" class="btn btn-outline-danger btn-filter-action" title="Xóa bộ lọc">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8"></path>
                <path d="M3 3v5h5"></path>
              </svg>
              Đặt lại
            </button>

            <button type="button" @click="openCreateModal" class="btn btn-outline-rose btn-filter-action" title="Thêm thuộc tính mới">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="12" y1="5" x2="12" y2="19"></line>
                <line x1="5" y1="12" x2="19" y2="12"></line>
              </svg>
              Thêm mới
            </button>
          </div>
        </div>
      </div>

      <!-- Tabs Navigation Bar -->
      <div class="status-tabs-container">
        <button 
          v-for="t in tabs" 
          :key="t.key" 
          :class="['status-tab-btn', { active: activeTab === t.key }]"
          @click="selectTab(t.key)"
        >
          <span class="tab-icon-svg" v-html="t.svgIcon"></span>
          <span class="tab-text">{{ t.label }}</span>
          <span class="tab-badge" v-if="activeTab === t.key">{{ filteredItems.length }}</span>
        </button>
      </div>

      <!-- Main Attributes Table Panel -->
      <div class="card-panel table-panel">
        <div class="panel-header-row">
          <div class="card-title-group">
            <span class="panel-icon-svg">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"></path>
              </svg>
            </span>
            <h2 class="card-title">Danh sách {{ currentTabLabel }}</h2>
          </div>
          <div class="panel-header-actions">
            <button type="button" @click="openCreateModal" class="btn-create-header">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.2">
                <line x1="12" y1="5" x2="12" y2="19"></line>
                <line x1="5" y1="12" x2="19" y2="12"></line>
              </svg>
              Thêm {{ currentTabLabel.toLowerCase() }}
            </button>
          </div>
        </div>

        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>Đang tải dữ liệu {{ currentTabLabel.toLowerCase() }}...</p>
        </div>

        <div v-else class="table-wrapper">
          <!-- 1. Bảng Thương Hiệu -->
          <table class="attrs-table" v-if="activeTab === 'brands'">
            <thead>
              <tr>
                <th class="col-id">STT</th>
                <th>TÊN THƯƠNG HIỆU</th>
                <th>XUẤT XỨ</th>
                <th>MÔ TẢ</th>
                <th class="col-actions text-center">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in paginatedItems" :key="item.id" class="attr-row">
                <td class="col-stt-val">{{ pageIndex * pageSize + index + 1 }}</td>
                <td class="font-bold text-dark">{{ item.tenThuongHieu }}</td>
                <td><span class="badge-origin">{{ item.xuatXu || 'Chưa rõ' }}</span></td>
                <td class="text-muted text-truncate">{{ item.moTa || 'Không có mô tả' }}</td>
                <td class="col-actions-cell text-center">
                  <button @click="openEditModal(item)" class="btn-action-round edit" title="Sửa">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#2563eb" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                      <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                    </svg>
                  </button>
                  <button @click="deleteItem(item.id)" class="btn-action-round delete" title="Xóa">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <polyline points="3 6 5 6 21 6"></polyline>
                      <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                      <line x1="10" y1="11" x2="10" y2="17"></line>
                      <line x1="14" y1="11" x2="14" y2="17"></line>
                    </svg>
                  </button>
                </td>
              </tr>
              <tr v-if="paginatedItems.length === 0">
                <td colspan="5" class="empty-row">
                  <div class="empty-state">
                    <span class="empty-icon-svg">
                      <svg viewBox="0 0 24 24" width="40" height="40" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M22 12h-6l-2 3h-4l-2-3H2v10a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V12z"></path>
                        <path d="M5.45 5.11L2 12v0h20v0l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z"></path>
                      </svg>
                    </span>
                    <p>Không tìm thấy thương hiệu nào phù hợp.</p>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <!-- 2. Bảng Danh Mục -->
          <table class="attrs-table" v-else-if="activeTab === 'categories'">
            <thead>
              <tr>
                <th class="col-id">STT</th>
                <th>TÊN DANH MỤC</th>
                <th>ĐƯỜNG DẪN TĨNH (SLUG)</th>
                <th class="col-actions text-center">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in paginatedItems" :key="item.id" class="attr-row">
                <td class="col-stt-val">{{ pageIndex * pageSize + index + 1 }}</td>
                <td class="font-bold text-dark">{{ item.tenDanhMuc }}</td>
                <td class="text-slug"><code>/{{ item.duongDanTinh }}</code></td>
                <td class="col-actions-cell text-center">
                  <button @click="openEditModal(item)" class="btn-action-round edit" title="Sửa">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#2563eb" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                      <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                    </svg>
                  </button>
                  <button @click="deleteItem(item.id)" class="btn-action-round delete" title="Xóa">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <polyline points="3 6 5 6 21 6"></polyline>
                      <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                      <line x1="10" y1="11" x2="10" y2="17"></line>
                      <line x1="14" y1="11" x2="14" y2="17"></line>
                    </svg>
                  </button>
                </td>
              </tr>
              <tr v-if="paginatedItems.length === 0">
                <td colspan="4" class="empty-row">
                  <div class="empty-state">
                    <span class="empty-icon-svg">
                      <svg viewBox="0 0 24 24" width="40" height="40" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M22 12h-6l-2 3h-4l-2-3H2v10a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V12z"></path>
                        <path d="M5.45 5.11L2 12v0h20v0l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z"></path>
                      </svg>
                    </span>
                    <p>Không tìm thấy danh mục nào phù hợp.</p>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <!-- 3. Bảng Đế Giày -->
          <table class="attrs-table" v-else-if="activeTab === 'soles'">
            <thead>
              <tr>
                <th class="col-id">STT</th>
                <th>TÊN ĐẾ GIÀY</th>
                <th class="col-actions text-center">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in paginatedItems" :key="item.id" class="attr-row">
                <td class="col-stt-val">{{ pageIndex * pageSize + index + 1 }}</td>
                <td class="font-bold text-dark">{{ item.tenDeGiay }}</td>
                <td class="col-actions-cell text-center">
                  <button @click="openEditModal(item)" class="btn-action-round edit" title="Sửa">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#2563eb" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                      <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                    </svg>
                  </button>
                  <button @click="deleteItem(item.id)" class="btn-action-round delete" title="Xóa">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <polyline points="3 6 5 6 21 6"></polyline>
                      <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                      <line x1="10" y1="11" x2="10" y2="17"></line>
                      <line x1="14" y1="11" x2="14" y2="17"></line>
                    </svg>
                  </button>
                </td>
              </tr>
              <tr v-if="paginatedItems.length === 0">
                <td colspan="3" class="empty-row">
                  <div class="empty-state">
                    <span class="empty-icon-svg">
                      <svg viewBox="0 0 24 24" width="40" height="40" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M22 12h-6l-2 3h-4l-2-3H2v10a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V12z"></path>
                        <path d="M5.45 5.11L2 12v0h20v0l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z"></path>
                      </svg>
                    </span>
                    <p>Không tìm thấy đế giày nào phù hợp.</p>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <!-- 4. Bảng Chất Liệu -->
          <table class="attrs-table" v-else-if="activeTab === 'materials'">
            <thead>
              <tr>
                <th class="col-id">STT</th>
                <th>TÊN CHẤT LIỆU</th>
                <th class="col-actions text-center">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in paginatedItems" :key="item.id" class="attr-row">
                <td class="col-stt-val">{{ pageIndex * pageSize + index + 1 }}</td>
                <td class="font-bold text-dark">{{ item.tenChatLieu }}</td>
                <td class="col-actions-cell text-center">
                  <button @click="openEditModal(item)" class="btn-action-round edit" title="Sửa">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#2563eb" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                      <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                    </svg>
                  </button>
                  <button @click="deleteItem(item.id)" class="btn-action-round delete" title="Xóa">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <polyline points="3 6 5 6 21 6"></polyline>
                      <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                      <line x1="10" y1="11" x2="10" y2="17"></line>
                      <line x1="14" y1="11" x2="14" y2="17"></line>
                    </svg>
                  </button>
                </td>
              </tr>
              <tr v-if="paginatedItems.length === 0">
                <td colspan="3" class="empty-row">
                  <div class="empty-state">
                    <span class="empty-icon-svg">
                      <svg viewBox="0 0 24 24" width="40" height="40" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M22 12h-6l-2 3h-4l-2-3H2v10a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V12z"></path>
                        <path d="M5.45 5.11L2 12v0h20v0l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z"></path>
                      </svg>
                    </span>
                    <p>Không tìm thấy chất liệu nào phù hợp.</p>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <!-- 5. Bảng Cổ Giày -->
          <table class="attrs-table" v-else-if="activeTab === 'collars'">
            <thead>
              <tr>
                <th class="col-id">STT</th>
                <th>TÊN THIẾT KẾ CỔ GIÀY</th>
                <th class="col-actions text-center">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in paginatedItems" :key="item.id" class="attr-row">
                <td class="col-stt-val">{{ pageIndex * pageSize + index + 1 }}</td>
                <td class="font-bold text-dark">{{ item.tenCoGiay }}</td>
                <td class="col-actions-cell text-center">
                  <button @click="openEditModal(item)" class="btn-action-round edit" title="Sửa">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#2563eb" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                      <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                    </svg>
                  </button>
                  <button @click="deleteItem(item.id)" class="btn-action-round delete" title="Xóa">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <polyline points="3 6 5 6 21 6"></polyline>
                      <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                      <line x1="10" y1="11" x2="10" y2="17"></line>
                      <line x1="14" y1="11" x2="14" y2="17"></line>
                    </svg>
                  </button>
                </td>
              </tr>
              <tr v-if="paginatedItems.length === 0">
                <td colspan="3" class="empty-row">
                  <div class="empty-state">
                    <span class="empty-icon-svg">
                      <svg viewBox="0 0 24 24" width="40" height="40" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M22 12h-6l-2 3h-4l-2-3H2v10a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V12z"></path>
                        <path d="M5.45 5.11L2 12v0h20v0l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z"></path>
                      </svg>
                    </span>
                    <p>Không tìm thấy cổ giày nào phù hợp.</p>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <!-- 6. Bảng Kích Cỡ -->
          <table class="attrs-table" v-else-if="activeTab === 'sizes'">
            <thead>
              <tr>
                <th class="col-id">STT</th>
                <th>GIÁ TRỊ SIZE</th>
                <th class="col-actions text-center">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in paginatedItems" :key="item.id" class="attr-row">
                <td class="col-stt-val">{{ pageIndex * pageSize + index + 1 }}</td>
                <td>
                  <span class="badge-size-pill">Size {{ item.giaTri }}</span>
                </td>
                <td class="col-actions-cell text-center">
                  <button @click="openEditModal(item)" class="btn-action-round edit" title="Sửa">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#2563eb" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                      <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                    </svg>
                  </button>
                  <button @click="deleteItem(item.id)" class="btn-action-round delete" title="Xóa">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <polyline points="3 6 5 6 21 6"></polyline>
                      <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                      <line x1="10" y1="11" x2="10" y2="17"></line>
                      <line x1="14" y1="11" x2="14" y2="17"></line>
                    </svg>
                  </button>
                </td>
              </tr>
              <tr v-if="paginatedItems.length === 0">
                <td colspan="3" class="empty-row">
                  <div class="empty-state">
                    <span class="empty-icon-svg">
                      <svg viewBox="0 0 24 24" width="40" height="40" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M22 12h-6l-2 3h-4l-2-3H2v10a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V12z"></path>
                        <path d="M5.45 5.11L2 12v0h20v0l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z"></path>
                      </svg>
                    </span>
                    <p>Không tìm thấy kích cỡ nào phù hợp.</p>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <!-- 7. Bảng Màu Sắc -->
          <table class="attrs-table" v-else-if="activeTab === 'colors'">
            <thead>
              <tr>
                <th class="col-id">STT</th>
                <th>TÊN MÀU</th>
                <th>MÃ HEX</th>
                <th>BẢN XEM TRƯỚC</th>
                <th class="col-actions text-center">THAO TÁC</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in paginatedItems" :key="item.id" class="attr-row">
                <td class="col-stt-val">{{ pageIndex * pageSize + index + 1 }}</td>
                <td class="font-bold text-dark">{{ item.tenMau }}</td>
                <td class="text-hex"><code>{{ item.maHex }}</code></td>
                <td>
                  <div class="color-preview-wrapper">
                    <span class="color-preview-circle" :style="{ backgroundColor: item.maHex }"></span>
                    <span class="color-hex-sub">{{ item.maHex }}</span>
                  </div>
                </td>
                <td class="col-actions-cell text-center">
                  <button @click="openEditModal(item)" class="btn-action-round edit" title="Sửa">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#2563eb" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                      <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                    </svg>
                  </button>
                  <button @click="deleteItem(item.id)" class="btn-action-round delete" title="Xóa">
                    <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <polyline points="3 6 5 6 21 6"></polyline>
                      <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                      <line x1="10" y1="11" x2="10" y2="17"></line>
                      <line x1="14" y1="11" x2="14" y2="17"></line>
                    </svg>
                  </button>
                </td>
              </tr>
              <tr v-if="paginatedItems.length === 0">
                <td colspan="5" class="empty-row">
                  <div class="empty-state">
                    <span class="empty-icon-svg">
                      <svg viewBox="0 0 24 24" width="40" height="40" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M22 12h-6l-2 3h-4l-2-3H2v10a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V12z"></path>
                        <path d="M5.45 5.11L2 12v0h20v0l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z"></path>
                      </svg>
                    </span>
                    <p>Không tìm thấy màu sắc nào phù hợp.</p>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>

          <!-- Pagination & Controls Footer -->
          <div class="table-pagination-footer">
            <div class="pagination-left">
              <span class="total-info">Tổng số: <strong>{{ filteredItems.length }}</strong> {{ currentTabLabel.toLowerCase() }}</span>
              <div class="page-size-selector">
                <label class="text-muted">Hiển thị:</label>
                <select v-model="pageSize" @change="handlePageSizeChange" class="select-pagesize">
                  <option :value="5">5 / trang</option>
                  <option :value="10">10 / trang</option>
                  <option :value="20">20 / trang</option>
                  <option :value="50">50 / trang</option>
                </select>
              </div>
            </div>

            <div class="pagination-right">
              <button 
                :disabled="pageIndex === 0" 
                @click="goToPage(pageIndex - 1)" 
                class="pg-btn" 
                title="Trang trước"
              >
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="15 18 9 12 15 6"></polyline>
                </svg>
              </button>

              <span class="pg-number">Trang {{ pageIndex + 1 }} / {{ totalPages }}</span>

              <button 
                :disabled="pageIndex >= totalPages - 1" 
                @click="goToPage(pageIndex + 1)" 
                class="pg-btn" 
                title="Trang sau"
              >
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <polyline points="9 18 15 12 9 6"></polyline>
                </svg>
              </button>

              <button @click="fetchTabItems" class="pg-btn refresh-btn" title="Tải lại dữ liệu">
                <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M21.5 2v6h-6M21.34 15.57a10 10 0 1 1-.57-8.38l5.67-5.67"></path>
                </svg>
              </button>
            </div>
          </div>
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
const keyword = ref('');
const loading = ref(true);
const saving = ref(false);

const pageIndex = ref(0);
const pageSize = ref(10);

// Modal state
const showModal = ref(false);
const isEdit = ref(false);
const selectedItemId = ref(null);
const modalError = ref('');

const form = ref({});

const tabs = [
  { key: 'brands', label: 'Thương hiệu', svgIcon: '<svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"></path><line x1="7" y1="7" x2="7.01" y2="7"></line></svg>' },
  { key: 'categories', label: 'Danh mục', svgIcon: '<svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"></path></svg>' },
  { key: 'soles', label: 'Đế giày', svgIcon: '<svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><ellipse cx="12" cy="12" rx="9" ry="5"></ellipse></svg>' },
  { key: 'materials', label: 'Chất liệu', svgIcon: '<svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect><line x1="3" y1="9" x2="21" y2="9"></line><line x1="9" y1="21" x2="9" y2="9"></line></svg>' },
  { key: 'collars', label: 'Cổ giày', svgIcon: '<svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"></path><path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"></path></svg>' },
  { key: 'sizes', label: 'Kích cỡ', svgIcon: '<svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="2" y="7" width="20" height="10" rx="2"></rect><line x1="6" y1="7" x2="6" y2="12"></line><line x1="10" y1="7" x2="10" y2="10"></line><line x1="14" y1="7" x2="14" y2="12"></line><line x1="18" y1="7" x2="18" y2="10"></line></svg>' },
  { key: 'colors', label: 'Màu sắc', svgIcon: '<svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"></circle><path d="M12 3a9 9 0 0 1 9 9 9 9 0 0 1-9 9V3z" fill="currentColor"></path></svg>' }
];

const currentTabLabel = computed(() => {
  const tab = tabs.find(t => t.key === activeTab.value);
  return tab ? tab.label : '';
});

// Client-side search computed
const filteredItems = computed(() => {
  if (!keyword.value) return items.value;
  const kw = keyword.value.toLowerCase().trim();
  return items.value.filter(item => {
    if (activeTab.value === 'brands') {
      return (item.tenThuongHieu && item.tenThuongHieu.toLowerCase().includes(kw)) ||
             (item.xuatXu && item.xuatXu.toLowerCase().includes(kw)) ||
             (item.moTa && item.moTa.toLowerCase().includes(kw));
    }
    if (activeTab.value === 'categories') {
      return (item.tenDanhMuc && item.tenDanhMuc.toLowerCase().includes(kw)) ||
             (item.duongDanTinh && item.duongDanTinh.toLowerCase().includes(kw));
    }
    if (activeTab.value === 'soles') {
      return item.tenDeGiay && item.tenDeGiay.toLowerCase().includes(kw);
    }
    if (activeTab.value === 'materials') {
      return item.tenChatLieu && item.tenChatLieu.toLowerCase().includes(kw);
    }
    if (activeTab.value === 'collars') {
      return item.tenCoGiay && item.tenCoGiay.toLowerCase().includes(kw);
    }
    if (activeTab.value === 'sizes') {
      return String(item.giaTri).includes(kw);
    }
    if (activeTab.value === 'colors') {
      return (item.tenMau && item.tenMau.toLowerCase().includes(kw)) ||
             (item.maHex && item.maHex.toLowerCase().includes(kw));
    }
    return true;
  });
});

const totalPages = computed(() => {
  return Math.ceil(filteredItems.value.length / pageSize.value) || 1;
});

const paginatedItems = computed(() => {
  const start = pageIndex.value * pageSize.value;
  return filteredItems.value.slice(start, start + pageSize.value);
});

onMounted(() => {
  fetchTabItems();
});

function selectTab(tabKey) {
  activeTab.value = tabKey;
  pageIndex.value = 0;
  keyword.value = '';
  fetchTabItems();
}

function resetFilters() {
  keyword.value = '';
  pageIndex.value = 0;
}

function goToPage(pIdx) {
  if (pIdx >= 0 && pIdx < totalPages.value) {
    pageIndex.value = pIdx;
  }
}

function handlePageSizeChange() {
  pageIndex.value = 0;
}

async function fetchTabItems() {
  loading.value = true;
  try {
    const response = await attributeService.getAttributeItems(activeTab.value);
    items.value = response.data || [];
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
      alert('Không thể xóa thuộc tính này! Thuộc tính đang được sử dụng hoặc liên kết với một số sản phẩm tồn tại trong cửa hàng.');
    }
  }
}
</script>

<style scoped>
.admin-attributes-page {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  padding-bottom: 2rem;
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
  color: #1e293b;
}

/* Card Panel Base Styling */
.card-panel {
  background: #ffffff;
  border-radius: 14px;
  box-shadow: 0 4px 20px -2px rgba(0, 0, 0, 0.04), 0 2px 6px -1px rgba(0, 0, 0, 0.02);
  border: 1px solid #f1f5f9;
  padding: 1.25rem 1.5rem;
}

.card-header, .panel-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.25rem;
}

.card-title-group {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.filter-icon-svg, .panel-icon-svg {
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.card-title {
  font-size: 1.1rem;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

/* Filter Grid & Inputs */
.filter-grid {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 1rem;
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  min-width: 170px;
}

.filter-item.flex-1 {
  flex: 1;
  min-width: 250px;
}

.filter-label {
  font-size: 0.85rem;
  font-weight: 500;
  color: #64748b;
}

.form-control {
  width: 100%;
  padding: 0.6rem 0.85rem;
  font-size: 0.875rem;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background-color: #ffffff;
  color: #0f172a;
  transition: all 0.2s ease;
  outline: none;
}

.form-control:focus {
  border-color: #f43f5e;
  box-shadow: 0 0 0 3px rgba(244, 63, 94, 0.12);
}

.search-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  width: 100%;
}

.search-input-wrapper .search-icon-svg {
  position: absolute;
  left: 0.85rem;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  align-items: center;
  justify-content: center;
  pointer-events: none;
  z-index: 2;
}

.search-input-wrapper input.form-control,
.search-input-wrapper .input-with-icon {
  padding-left: 2.6rem !important;
}

.select-wrapper {
  position: relative;
}

.filter-actions-group {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-left: auto;
}

.btn-filter-action {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  padding: 0.58rem 1.1rem;
  font-size: 0.875rem;
  font-weight: 500;
  border-radius: 8px;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s ease;
  background: transparent;
}

.btn-outline-danger {
  border: 1px solid #fecdd3;
  color: #e11d48;
}

.btn-outline-danger:hover {
  background-color: #fff1f2;
}

.btn-outline-rose {
  border: 1px solid #fecdd3;
  color: #e11d48;
}

.btn-outline-rose:hover {
  background-color: #fff1f2;
}

/* Status Tabs Navigation Bar */
.status-tabs-container {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  overflow-x: auto;
  padding-bottom: 0.25rem;
  margin-bottom: 0.25rem;
  scrollbar-width: thin;
}

.status-tab-btn {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  padding: 0.55rem 1.1rem;
  border-radius: 20px;
  background-color: #ffffff;
  border: 1px solid #e2e8f0;
  color: #64748b;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s ease;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.02);
}

.status-tab-btn:hover {
  background-color: #f8fafc;
  color: #1e293b;
  border-color: #cbd5e1;
}

.status-tab-btn.active {
  background-color: #fef2f2;
  border-color: #fca5a5;
  color: #ef4444;
  font-weight: 600;
}

.tab-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  font-size: 0.75rem;
  border-radius: 10px;
  background-color: rgba(239, 68, 68, 0.12);
  color: #ef4444;
  font-weight: 700;
}

/* Attributes Table */
.table-wrapper {
  overflow-x: auto;
}

.attrs-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}

.attrs-table th {
  padding: 0.85rem 0.9rem;
  font-size: 0.825rem;
  font-weight: 600;
  color: #64748b;
  border-bottom: 2px solid #f1f5f9;
  white-space: nowrap;
}

.attrs-table td {
  padding: 0.9rem;
  font-size: 0.875rem;
  color: #334155;
  border-bottom: 1px solid #f8fafc;
  vertical-align: middle;
}

.attr-row:hover td {
  background-color: #f8fafc;
}

.col-stt-val {
  font-weight: 500;
  color: #94a3b8;
}

.font-bold {
  font-weight: 600;
}

.text-dark {
  color: #0f172a;
}

.text-muted {
  color: #64748b;
}

.text-truncate {
  max-width: 340px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.text-slug code {
  background-color: #f1f5f9;
  color: #475569;
  padding: 0.2rem 0.5rem;
  border-radius: 6px;
  font-size: 0.82rem;
}

.text-hex code {
  font-family: Consolas, Monaco, monospace;
  background-color: #f8fafc;
  color: #334155;
  padding: 0.2rem 0.5rem;
  border-radius: 6px;
  border: 1px solid #e2e8f0;
  font-size: 0.82rem;
}

.badge-origin {
  display: inline-block;
  background-color: #eff6ff;
  color: #2563eb;
  padding: 0.25rem 0.6rem;
  border-radius: 6px;
  font-size: 0.8rem;
  font-weight: 600;
}

.badge-size-pill {
  display: inline-block;
  background-color: #f1f5f9;
  color: #0f172a;
  padding: 0.3rem 0.8rem;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 600;
  border: 1px solid #e2e8f0;
}

.color-preview-wrapper {
  display: flex;
  align-items: center;
  gap: 0.6rem;
}

.color-preview-circle {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  border: 2px solid #ffffff;
  box-shadow: 0 0 0 1px #cbd5e1, 0 2px 4px rgba(0, 0, 0, 0.08);
  display: inline-block;
}

.color-hex-sub {
  font-size: 0.8rem;
  color: #64748b;
}

/* Action Buttons */
.btn-action-round {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 1px solid #e2e8f0;
  background: #ffffff;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  margin: 0 2px;
}

.btn-action-round:hover {
  background-color: #f1f5f9;
  border-color: #cbd5e1;
}

.btn-create-header {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  padding: 0.5rem 1rem;
  background-color: #ef4444;
  color: #ffffff;
  font-size: 0.85rem;
  font-weight: 600;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-create-header:hover {
  background-color: #dc2626;
}

/* Empty state */
.empty-row {
  padding: 3rem 1rem !important;
  text-align: center;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0.75rem;
  color: #94a3b8;
  font-size: 0.9rem;
}

.empty-icon-svg {
  font-size: 2rem;
}

/* Pagination Footer */
.table-pagination-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 1.25rem;
  margin-top: 0.5rem;
  border-top: 1px solid #f1f5f9;
}

.pagination-left {
  display: flex;
  align-items: center;
  gap: 1.25rem;
  font-size: 0.875rem;
}

.page-size-selector {
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.select-pagesize {
  padding: 0.3rem 0.5rem;
  border-radius: 6px;
  border: 1px solid #cbd5e1;
  background-color: #ffffff;
  font-size: 0.85rem;
  outline: none;
}

.pagination-right {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.pg-btn {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  background-color: #ffffff;
  color: #334155;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
}

.pg-btn:hover:not(:disabled) {
  background-color: #f8fafc;
  border-color: #cbd5e1;
}

.pg-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.pg-number {
  font-size: 0.85rem;
  color: #64748b;
  padding: 0 0.5rem;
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
  border-top-color: #ef4444;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* Modal Styling */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(15, 23, 42, 0.4);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-card {
  background-color: #ffffff;
  border-radius: 14px;
  width: 100%;
  max-width: 520px;
  box-shadow: 0 20px 25px -5px rgba(0,0,0,0.1), 0 10px 10px -5px rgba(0,0,0,0.04);
  overflow: hidden;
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
  margin: 0;
}

.close-modal-btn {
  background: transparent;
  font-size: 1.5rem;
  color: #94a3b8;
  font-weight: bold;
  border: none;
  cursor: pointer;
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
  font-size: 0.82rem;
  font-weight: 500;
}

.form-group {
  margin-bottom: 1rem;
}

.form-label {
  display: block;
  font-size: 0.82rem;
  font-weight: 600;
  color: #475569;
  margin-bottom: 0.35rem;
}

.form-label.required::after {
  content: ' *';
  color: #ef4444;
}

.form-input, .form-textarea {
  width: 100%;
  padding: 0.55rem 0.8rem;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 0.88rem;
  outline: none;
  background-color: #ffffff;
  color: #334155;
  box-sizing: border-box;
}

.form-input:focus, .form-textarea:focus {
  border-color: #f43f5e;
  box-shadow: 0 0 0 3px rgba(244, 63, 94, 0.12);
}

.form-textarea {
  resize: vertical;
}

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

.modal-footer {
  padding: 1rem 1.5rem;
  border-top: 1px solid #f1f5f9;
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  background-color: #f8fafc;
}

.btn-modal-cancel {
  background-color: #e2e8f0;
  color: #475569;
  padding: 0.5rem 1.2rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.85rem;
  border: none;
  cursor: pointer;
}

.btn-modal-cancel:hover {
  background-color: #cbd5e1;
}

.btn-modal-submit {
  background-color: #ef4444;
  color: white;
  padding: 0.5rem 1.5rem;
  font-weight: 600;
  border-radius: 8px;
  font-size: 0.85rem;
  border: none;
  cursor: pointer;
}

.btn-modal-submit:hover:not(:disabled) {
  background-color: #dc2626;
}

.btn-modal-submit:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}
</style>
