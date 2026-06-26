import api from '../utils/api';

/**
 * Lấy danh sách chương trình khuyến mãi có phân trang, tìm kiếm
 * @param {Object} params Tham số truy vấn (page, size, keyword, etc.)
 */
export const getPromotions = (params) => {
  return api.get('/admin/promotions', { params });
};

/**
 * Lấy chi tiết chương trình khuyến mãi theo ID
 * @param {number|string} id ID chương trình khuyến mãi
 */
export const getPromotion = (id) => {
  return api.get(`/admin/promotions/${id}`);
};

/**
 * Thêm mới chương trình khuyến mãi
 * @param {Object} data Thông tin chương trình khuyến mãi
 */
export const createPromotion = (data) => {
  return api.post('/admin/promotions', data);
};

/**
 * Cập nhật thông tin chương trình khuyến mãi
 * @param {number|string} id ID chương trình khuyến mãi
 * @param {Object} data Thông tin cập nhật
 */
export const updatePromotion = (id, data) => {
  return api.put(`/admin/promotions/${id}`, data);
};

/**
 * Xóa/Hủy bỏ chương trình khuyến mãi
 * @param {number|string} id ID chương trình khuyến mãi
 */
export const deletePromotion = (id) => {
  return api.delete(`/admin/promotions/${id}`);
};
