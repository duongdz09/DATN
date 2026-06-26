import api from '../utils/api';

/**
 * Lấy dữ liệu phân tích thống kê doanh thu, sản phẩm bán chạy, v.v...
 * @param {Object} params Tham số lọc (ví dụ: startDate, endDate, range)
 */
export const getAnalytics = (params) => {
  return api.get('/admin/analytics', { params });
};
