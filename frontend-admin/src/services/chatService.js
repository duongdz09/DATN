import api from '../utils/api';

/**
 * Lấy hoặc tạo kênh chat của khách hàng hiện tại
 * @param {number|string} userId ID của khách hàng
 */
export const getMyChannel = (userId) => {
  return api.get(`/chat/my-channel`, { params: { userId } });
};

/**
 * Gửi tin nhắn từ phía khách hàng (hoặc AI bot)
 * @param {Object} data Tin nhắn chứa content, channelId, senderId, v.v...
 */
export const sendMessage = (data) => {
  return api.post('/chat/send', data);
};

/**
 * Lấy danh sách tất cả các kênh chat đang hoạt động (dành cho Admin/Staff quản lý)
 */
export const getAdminChannels = () => {
  return api.get('/chat/admin/channels');
};

/**
 * Lấy lịch sử tin nhắn trong một kênh chat cụ thể
 * @param {number|string} channelId ID kênh chat
 */
export const getChannelMessages = (channelId) => {
  return api.get(`/chat/admin/channels/${channelId}/messages`);
};

/**
 * Admin tiếp quản kênh chat (Chuyển từ chế độ AI tự động sang nhân viên hỗ trợ)
 * @param {Object} data Chứa channelId và adminId
 */
export const takeOverChannel = (data) => {
  return api.post('/chat/admin/take-over', data);
};

/**
 * Admin giải phóng kênh chat (Chuyển ngược lại về chế độ AI tự động trả lời)
 * @param {Object} data Chứa channelId
 */
export const releaseChannel = (data) => {
  return api.post('/chat/admin/release', data);
};

/**
 * Lấy danh sách tất cả các kênh chat bao gồm cả kênh đã đóng
 */
export const getAllAdminChannels = () => {
  return api.get('/chat/admin/all-channels');
};

/**
 * Đóng phiên chat hỗ trợ (Chuyển trạng thái sang CLOSED và trả về AI)
 * @param {Object} data Chứa channelId
 */
export const closeChannel = (data) => {
  return api.post('/chat/admin/close', data);
};

/**
 * Nhân viên hỗ trợ gửi tin nhắn vào kênh chat của khách hàng
 * @param {Object} data Tin nhắn chứa channelId, content, senderId, v.v...
 */
export const sendAdminMessage = (data) => {
  return api.post('/chat/admin/send', data);
};
