import api from '../utils/api';

/**
 * Lấy danh sách hóa đơn/đơn hàng với các bộ lọc và phân trang
 * @param {Object} params Bộ lọc phân trang, tìm kiếm
 */
export const getOrders = (params) => {
  return api.get('/admin/orders', { params });
};

/**
 * Lấy số lượng hóa đơn theo từng 11 trạng thái tab
 * @param {Object} params Bộ lọc (keyword, orderType, startDate, endDate)
 */
export const getStatusCounts = (params) => {
  return api.get('/admin/orders/status-counts', { params });
};

/**
 * Lấy chi tiết đơn hàng theo ID
 * @param {number|string} id ID đơn hàng
 */
export const getOrder = (id) => {
  return api.get(`/admin/orders/${id}`);
};

/**
 * Tạo đơn hàng mới (Dùng cho cả POS và Checkout)
 * @param {Object} data Thông tin đơn hàng
 */
export const createOrder = (data) => {
  return api.post('/admin/orders', data);
};

/**
 * Cập nhật trạng thái đơn hàng (Ví dụ: Chờ xác nhận, Đã thanh toán, v.v...)
 * @param {number|string} id ID đơn hàng
 * @param {Object} data Chứa thuộc tính status (ví dụ: { status: 'DA_THANH_TOAN' })
 */
export const updateOrderStatus = (id, data) => {
  return api.put(`/admin/orders/${id}/status`, data);
};

/**
 * Cập nhật phương thức thanh toán cho đơn hàng
 * @param {number|string} id ID đơn hàng
 * @param {Object} data Chứa thuộc tính paymentMethod (ví dụ: { paymentMethod: 'Tiền mặt' })
 */
export const updateOrderPaymentMethod = (id, data) => {
  return api.put(`/admin/orders/${id}/payment-method`, data);
};
