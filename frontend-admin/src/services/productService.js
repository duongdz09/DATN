import api from '../utils/api';

/**
 * Lấy danh sách sản phẩm với các tham số tìm kiếm, phân trang
 * @param {Object} params Tham số lọc (page, size, keyword, brandId, categoryId, etc.)
 */
export const getProducts = (params) => {
  return api.get('/admin/products', { params });
};

/**
 * Lấy số liệu thống kê tổng quan sản phẩm (tổng SP, tồn kho, sắp hết hàng, v.v.)
 */
export const getProductStatistics = () => {
  return api.get('/admin/products/statistics');
};

/**
 * Chi tiết sản phẩm theo ID
 * @param {number|string} id ID sản phẩm
 */
export const getProduct = (id) => {
  return api.get(`/admin/products/${id}`);
};

/**
 * Tạo sản phẩm mới
 * @param {Object} data Thông tin sản phẩm
 */
export const createProduct = (data) => {
  return api.post('/admin/products', data);
};

/**
 * Cập nhật thông tin sản phẩm
 * @param {number|string} id ID sản phẩm
 * @param {Object} data Thông tin sản phẩm cập nhật
 */
export const updateProduct = (id, data) => {
  return api.put(`/admin/products/${id}`, data);
};

/**
 * Cập nhật trạng thái sản phẩm (Kinh doanh/Ngừng kinh doanh)
 * @param {number|string} id ID sản phẩm
 * @param {string} status Trạng thái mới
 */
export const updateProductStatus = (id, status) => {
  return api.put(`/admin/products/${id}/status`, null, { params: { status } });
};

/**
 * Điều chỉnh số lượng tồn kho của một biến thể sản phẩm
 * @param {number|string} variantId ID biến thể
 * @param {number} quantity Số lượng cần điều chỉnh (dương để cộng, âm để trừ)
 */
export const adjustStock = (variantId, quantity) => {
  return api.post(`/admin/products/variants/${variantId}/adjust-stock`, { quantity });
};

export const syncPosReservations = (activeReservations) => {
  return api.post('/admin/products/variants/sync-pos-reservations', activeReservations);
};

export const uploadImages = (formData) => {
  return api.post('/images/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  });
};

/**
 * Kiểm tra trùng lặp thông tin sản phẩm (tên, mã, SKU)
 */
export const checkUnique = (type, value, excludeId) => {
  return api.get('/admin/products/check-unique', { params: { type, value, excludeId } });
};

