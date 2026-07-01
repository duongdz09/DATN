import api from '../utils/api';

/**
 * Lấy danh sách khách hàng có phân trang, tìm kiếm
 * @param {Object} params Tham số truy vấn (page, size, keyword, etc.)
 */
export const getCustomers = (params) => {
  return api.get('/admin/customers', { params });
};

/**
 * Thêm mới khách hàng
 * @param {Object} data Thông tin khách hàng
 */
export const createCustomer = (data) => {
  return api.post('/admin/customers', data);
};

/**
 * Cập nhật thông tin khách hàng
 * @param {number|string} id ID khách hàng
 * @param {Object} data Thông tin cập nhật
 */
export const updateCustomer = (id, data) => {
  return api.put(`/admin/customers/${id}`, data);
};

/**
 * Xóa khách hàng (xóa mềm hoặc xóa vật lý)
 * @param {number|string} id ID khách hàng
 */
export const deleteCustomer = (id) => {
  return api.delete(`/admin/customers/${id}`);
};

/**
 * Lấy thông tin chi tiết một khách hàng theo ID
 * @param {number|string} id ID khách hàng
 */
export const getCustomer = (id) => {
  return api.get(`/admin/customers/${id}`);
};
