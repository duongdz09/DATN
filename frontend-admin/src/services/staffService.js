import api from '../utils/api';

/**
 * Lấy danh sách nhân viên có phân trang, tìm kiếm
 * @param {Object} params Tham số truy vấn (page, size, keyword, etc.)
 */
export const getStaffs = (params) => {
  return api.get('/admin/staffs', { params });
};

/**
 * Thêm mới nhân viên
 * @param {Object} data Thông tin nhân viên
 */
export const createStaff = (data) => {
  return api.post('/admin/staffs', data);
};

/**
 * Cập nhật thông tin nhân viên
 * @param {number|string} id ID nhân viên
 * @param {Object} data Thông tin cập nhật
 */
export const updateStaff = (id, data) => {
  return api.put(`/admin/staffs/${id}`, data);
};

/**
 * Xóa nhân viên
 * @param {number|string} id ID nhân viên
 */
export const deleteStaff = (id) => {
  return api.delete(`/admin/staffs/${id}`);
};
