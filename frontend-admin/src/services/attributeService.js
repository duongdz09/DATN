import api from '../utils/api';

/**
 * Lấy tất cả thuộc tính (gồm nhãn hiệu, danh mục, cổ giày, đế, kích cỡ, màu sắc, chất liệu) phục vụ cho form bộ lọc/dropdown
 */
export const getAllAttributes = () => {
  return api.get('/admin/attributes');
};

/**
 * Lấy danh sách chi tiết của một loại thuộc tính cụ thể
 * @param {string} type Loại thuộc tính (brands, categories, soles, materials, collars, sizes, colors)
 */
export const getAttributeItems = (type) => {
  return api.get(`/admin/attributes/${type}`);
};

/**
 * Thêm mới một mục thuộc tính
 * @param {string} type Loại thuộc tính
 * @param {Object} data Dữ liệu thuộc tính mới
 */
export const createAttributeItem = (type, data) => {
  return api.post(`/admin/attributes/${type}`, data);
};

/**
 * Cập nhật thuộc tính
 * @param {string} type Loại thuộc tính
 * @param {number|string} id ID của mục thuộc tính
 * @param {Object} data Dữ liệu cập nhật
 */
export const updateAttributeItem = (type, id, data) => {
  return api.put(`/admin/attributes/${type}/${id}`, data);
};

/**
 * Xóa một mục thuộc tính
 * @param {string} type Loại thuộc tính
 * @param {number|string} id ID của mục thuộc tính
 */
export const deleteAttributeItem = (type, id) => {
  return api.delete(`/admin/attributes/${type}/${id}`);
};
