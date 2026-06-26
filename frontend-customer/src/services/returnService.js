import api from '../utils/api';

/**
 * Lấy danh sách phiếu đổi trả hàng có phân trang, tìm kiếm
 * @param {Object} params Tham số truy vấn (page, size, etc.)
 */
export const getReturns = (params) => {
  return api.get('/admin/returns', { params });
};

/**
 * Tạo phiếu đổi trả hàng mới
 * @param {Object} data Thông tin phiếu đổi trả
 */
export const createReturn = (data) => {
  return api.post('/admin/returns', data);
};

/**
 * Cập nhật trạng thái phiếu đổi trả
 * @param {number|string} id ID phiếu đổi trả
 * @param {Object} params Tham số truy vấn (ví dụ: { status: 'DA_HOAN_TIEN' })
 */
export const updateReturnStatus = (id, params) => {
  return api.put(`/admin/returns/${id}/status`, null, { params });
};

/**
 * Hủy bỏ/Xóa phiếu đổi trả
 * @param {number|string} id ID phiếu đổi trả
 */
export const deleteReturn = (id) => {
  return api.delete(`/admin/returns/${id}`);
};
