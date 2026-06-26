import api from '../utils/api';

/**
 * Lấy danh sách voucher quản trị có phân trang, tìm kiếm
 * @param {Object} params Tham số truy vấn (page, size, keyword, etc.)
 */
export const getVouchers = (params) => {
  return api.get('/admin/vouchers', { params });
};

/**
 * Thêm mới voucher
 * @param {Object} data Thông tin voucher
 */
export const createVoucher = (data) => {
  return api.post('/admin/vouchers', data);
};

/**
 * Cập nhật thông tin voucher
 * @param {number|string} id ID voucher
 * @param {Object} data Thông tin cập nhật
 */
export const updateVoucher = (id, data) => {
  return api.put(`/admin/vouchers/${id}`, data);
};

/**
 * Xóa voucher
 * @param {number|string} id ID voucher
 */
export const deleteVoucher = (id) => {
  return api.delete(`/admin/vouchers/${id}`);
};

/**
 * Lấy danh sách voucher khả dụng đối với giá trị đơn hàng (dành cho người dùng checkout)
 * @param {Object} params Tham số truy vấn chứa `orderAmount`
 */
export const getAvailableVouchers = (params) => {
  return api.get('/vouchers/available', { params });
};

/**
 * Áp dụng voucher bằng mã và tổng giá trị đơn hàng
 * @param {Object} params Tham số truy vấn chứa `code` và `orderAmount`
 */
export const applyVoucher = (params) => {
  return api.get('/vouchers/apply', { params });
};
