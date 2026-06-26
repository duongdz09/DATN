import api from '../utils/api';

/**
 * Đăng nhập người dùng
 * @param {string} username Tên đăng nhập
 * @param {string} password Mật khẩu
 * @returns {Promise} Phản hồi từ server chứa token và thông tin user
 */
export const login = (username, password) => {
  return api.post('/auth/login', { username, password });
};
