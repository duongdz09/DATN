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

/**
 * Lấy danh sách sổ địa chỉ của một khách hàng
 * @param {number|string} customerId ID khách hàng
 */
export const getCustomerAddresses = (customerId) => {
  return api.get(`/customers/${customerId}/addresses`);
};

/**
 * Thêm một địa chỉ mới cho khách hàng
 * @param {number|string} customerId ID khách hàng
 * @param {Object} data Thông tin địa chỉ
 */
export const createCustomerAddress = (customerId, data) => {
  return api.post(`/customers/${customerId}/addresses`, data);
};

/**
 * Cập nhật địa chỉ của khách hàng
 * @param {number|string} customerId ID khách hàng
 * @param {number|string} addressId ID địa chỉ
 * @param {Object} data Thông tin cập nhật
 */
export const updateCustomerAddress = (customerId, addressId, data) => {
  return api.put(`/customers/${customerId}/addresses/${addressId}`, data);
};

/**
 * Đặt địa chỉ làm mặc định
 * @param {number|string} customerId ID khách hàng
 * @param {number|string} addressId ID địa chỉ
 */
export const setDefaultCustomerAddress = (customerId, addressId) => {
  return api.put(`/customers/${customerId}/addresses/${addressId}/default`);
};

/**
 * Xóa địa chỉ của khách hàng
 * @param {number|string} customerId ID khách hàng
 * @param {number|string} addressId ID địa chỉ
 */
export const deleteCustomerAddress = (customerId, addressId) => {
  return api.delete(`/customers/${customerId}/addresses/${addressId}`);
};

/**
 * Lấy danh sách voucher ưu đãi độc quyền dành cho khách hàng theo hạng
 * @param {number|string} customerId ID khách hàng
 */
export const getExclusiveVouchers = (customerId) => {
  return api.get(`/admin/customers/${customerId}/exclusive-vouchers`);
};

/**
 * Kích hoạt quét và tính toán lại hạng thành viên cho toàn bộ khách hàng
 */
export const recalculateCustomerRanks = () => {
  return api.post('/admin/customers/recalculate-ranks');
};

