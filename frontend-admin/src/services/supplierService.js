import api from '../utils/api';

/**
 * Lấy danh sách nhà cung cấp có phân trang, tìm kiếm
 * @param {Object} params Tham số truy vấn (page, size, keyword, etc.)
 */
export const getSuppliers = (params) => {
  return api.get('/admin/suppliers', { params });
};

/**
 * Thêm mới nhà cung cấp
 * @param {Object} data Thông tin nhà cung cấp
 */
export const createSupplier = (data) => {
  return api.post('/admin/suppliers', data);
};

/**
 * Cập nhật thông tin nhà cung cấp
 * @param {number|string} id ID nhà cung cấp
 * @param {Object} data Thông tin cập nhật
 */
export const updateSupplier = (id, data) => {
  return api.put(`/admin/suppliers/${id}`, data);
};

/**
 * Xóa nhà cung cấp
 * @param {number|string} id ID nhà cung cấp
 */
export const deleteSupplier = (id) => {
  return api.delete(`/admin/suppliers/${id}`);
};
