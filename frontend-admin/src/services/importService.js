import api from '../utils/api';

/**
 * Lấy danh sách phiếu nhập kho có phân trang, tìm kiếm
 * @param {Object} params Tham số truy vấn (page, size, etc.)
 */
export const getImports = (params) => {
  return api.get('/admin/imports', { params });
};

/**
 * Tạo phiếu nhập kho mới
 * @param {Object} data Thông tin phiếu nhập kho (nhà cung cấp, danh sách chi tiết)
 */
export const createImport = (data) => {
  return api.post('/admin/imports', data);
};

/**
 * Cập nhật trạng thái phiếu nhập kho
 * @param {number|string} id ID phiếu nhập
 * @param {Object} data Dữ liệu trạng thái (ví dụ: { status: 1 })
 */
export const updateImportStatus = (id, data) => {
  return api.put(`/admin/imports/${id}/status`, data);
};
