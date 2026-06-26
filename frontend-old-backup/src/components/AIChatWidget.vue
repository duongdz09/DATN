<template>
  <div class="ai-chat-widget-container">
    <!-- Floating Chat Button -->
    <button @click="toggleChat" class="chat-bubble-btn" :class="{ 'btn-open': isOpen }">
      <span v-if="!isOpen" class="chat-icon">💬</span>
      <span v-else class="chat-icon">✖</span>
      <span v-if="unreadCount > 0 && !isOpen" class="badge">{{ unreadCount }}</span>
    </button>

    <!-- Chat Window Dialog -->
    <transition name="slide-up">
      <div v-if="isOpen" class="chat-window">
        <!-- Chat Header -->
        <div class="chat-header">
          <div class="chat-header-info">
            <div class="bot-avatar">🤖</div>
            <div class="bot-info">
              <h4 class="bot-name">TitaniumBot</h4>
              <span class="bot-status">
                <span class="status-dot"></span>
                {{ isHandledByStaff ? 'Hỗ trợ bởi: ' + staffName : 'Tư vấn AI tự động' }}
              </span>
            </div>
          </div>
          <button @click="isOpen = false" class="close-btn">×</button>
        </div>

        <!-- Chat Body -->
        <div class="chat-body" ref="messageContainer">
          <!-- Not Logged In Prompt -->
          <div v-if="!isAuthenticated" class="auth-prompt-card">
            <div class="prompt-icon">🔒</div>
            <h4>Tư vấn mua sắm cùng AI</h4>
            <p>Vui lòng đăng nhập tài khoản thành viên để bắt đầu chat tư vấn chọn giày và kiểm tra tồn kho trực tuyến.</p>
            <router-link to="/login" @click="isOpen = false" class="auth-btn">Đăng nhập / Đăng ký</router-link>
          </div>

          <!-- Message History -->
          <div v-else class="messages-list">
            <div 
              v-for="msg in messages" 
              :key="msg.id" 
              :class="['message-row', getMessageClass(msg.loaiNguoiGui)]"
            >
              <div class="message-bubble">
                <div class="message-meta" v-if="msg.loaiNguoiGui !== 'KHACH_HANG'">
                  <span class="sender-name">{{ msg.tenNguoiGui }}</span>
                  <span class="role-badge" :class="msg.loaiNguoiGui.toLowerCase()">
                    {{ msg.loaiNguoiGui === 'AI' ? 'AI' : 'Nhân viên' }}
                  </span>
                </div>
                <div class="message-content">{{ msg.noiDungTinNhan }}</div>
                <span class="message-time">{{ formatTime(msg.ngayGui) }}</span>
              </div>
            </div>

            <!-- Typing Indicator -->
            <div v-if="isTyping" class="message-row system-typing">
              <div class="message-bubble typing-bubble">
                <span class="typing-dot"></span>
                <span class="typing-dot"></span>
                <span class="typing-dot"></span>
              </div>
            </div>
          </div>
        </div>

        <!-- Chat Footer (Input Area) -->
        <div v-if="isAuthenticated" class="chat-footer">
          <input 
            type="text" 
            v-model="inputMessage" 
            @keyup.enter="handleSendMessage"
            placeholder="Hỏi về sản phẩm, size giày, màu sắc..."
            :disabled="isTyping"
            class="chat-input"
          />
          <button 
            @click="handleSendMessage" 
            :disabled="!inputMessage.trim() || isTyping" 
            class="send-btn"
          >
            ✈
          </button>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, watch, nextTick, computed, onMounted } from 'vue';
import { useAuthStore } from '../stores/auth';
import * as chatService from '../services/chatService';

const authStore = useAuthStore();
const isAuthenticated = computed(() => authStore.isAuthenticated);

const isOpen = ref(false);
const isTyping = ref(false);
const inputMessage = ref('');
const messages = ref([]);
const unreadCount = ref(0);
const channelId = ref(null);
const isHandledByStaff = ref(false);
const staffName = ref('');

const messageContainer = ref(null);

function toggleChat() {
  isOpen.value = !isOpen.value;
  if (isOpen.value) {
    unreadCount.value = 0;
    if (isAuthenticated.value) {
      loadChatHistory();
    }
  }
}

async function loadChatHistory() {
  try {
    // Lấy ID người dùng (nếu login mock admin/staff không có ID, dùng ID mặc định là 3 để test như khách hàng)
    let userId = authStore.user?.id;
    if (!userId) {
      userId = authStore.user?.vaiTro === 'ADMIN' ? 1 : 3;
    }

    const response = await chatService.getMyChannel(userId);
    channelId.value = response.data.channelId;
    messages.value = response.data.tinNhanList;
    isHandledByStaff.value = response.data.idNhanVien != null;
    staffName.value = response.data.tenNhanVien || '';
    
    scrollToBottom();
  } catch (error) {
    console.error('Không thể tải lịch sử chat:', error);
  }
}

async function handleSendMessage() {
  const text = inputMessage.value.trim();
  if (!text || isTyping.value) return;

  inputMessage.value = '';
  
  // Tạm thời hiển thị tin nhắn của khách hàng trên UI ngay lập tức
  const tempMsgId = Date.now();
  messages.value.push({
    id: tempMsgId,
    loaiNguoiGui: 'KHACH_HANG',
    tenNguoiGui: authStore.user?.hoTen || 'Khách Hàng',
    noiDungTinNhan: text,
    ngayGui: new Date().toISOString()
  });
  
  scrollToBottom();
  
  // Hiển thị trạng thái AI đang gõ nếu kênh chat thuộc quyền quản lý của AI
  if (!isHandledByStaff.value) {
    isTyping.value = true;
  }

  try {
    let userId = authStore.user?.id;
    if (!userId) {
      userId = authStore.user?.vaiTro === 'ADMIN' ? 1 : 3;
    }

    const response = await chatService.sendMessage({
      channelId: channelId.value,
      nguoiGuiId: userId,
      noiDung: text
    });

    // Cập nhật lại toàn bộ lịch sử tin nhắn mới nhất
    messages.value = response.data;
  } catch (error) {
    console.error('Gửi tin nhắn thất bại:', error);
    // Xoá tin nhắn lỗi ra khỏi UI hoặc báo lỗi
    messages.value = messages.value.filter(m => m.id !== tempMsgId);
    alert('Không thể gửi tin nhắn. Vui lòng thử lại!');
  } finally {
    isTyping.value = false;
    scrollToBottom();
  }
}

function getMessageClass(senderType) {
  if (senderType === 'KHACH_HANG') return 'msg-customer';
  if (senderType === 'NHAN_VIEN') return 'msg-staff';
  return 'msg-ai';
}

function formatTime(dateTimeStr) {
  if (!dateTimeStr) return '';
  const date = new Date(dateTimeStr);
  return date.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' });
}

function scrollToBottom() {
  nextTick(() => {
    if (messageContainer.value) {
      messageContainer.value.scrollTop = messageContainer.value.scrollHeight;
    }
  });
}

// Lắng nghe thay đổi trạng thái đăng nhập để tự động tải lịch sử
watch(isAuthenticated, (newVal) => {
  if (newVal && isOpen.value) {
    loadChatHistory();
  } else if (!newVal) {
    messages.value = [];
    channelId.value = null;
  }
});

// Định kỳ kiểm tra tin nhắn mới từ nhân viên nếu có
let pollTimer = null;
onMounted(() => {
  pollTimer = setInterval(() => {
    if (isOpen.value && isAuthenticated.value && channelId.value) {
      loadNewMessagesSilently();
    }
  }, 4000);
});

async function loadNewMessagesSilently() {
  try {
    let userId = authStore.user?.id;
    if (!userId) {
      userId = authStore.user?.vaiTro === 'ADMIN' ? 1 : 3;
    }
    const response = await chatService.getMyChannel(userId);
    const updatedMessages = response.data.tinNhanList;
    
    // Nếu có tin nhắn mới thì cập nhật
    if (updatedMessages.length > messages.value.length) {
      const oldLen = messages.value.length;
      messages.value = updatedMessages;
      isHandledByStaff.value = response.data.idNhanVien != null;
      staffName.value = response.data.tenNhanVien || '';
      
      // Phát âm thanh nhẹ hoặc cuộn xuống nếu có tin nhắn mới
      scrollToBottom();
    }
  } catch (err) {
    // Lỗi mạng hoặc offline, bỏ qua silently
  }
}
</script>

<style scoped>
.ai-chat-widget-container {
  position: fixed;
  bottom: 25px;
  right: 25px;
  z-index: 9999;
  font-family: system-ui, -apple-system, sans-serif;
}

/* Floating button */
.chat-bubble-btn {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  border: none;
  color: #ffffff;
  font-size: 24px;
  cursor: pointer;
  box-shadow: 0 4px 15px rgba(29, 78, 216, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.chat-bubble-btn:hover {
  transform: scale(1.1) rotate(5deg);
  box-shadow: 0 6px 20px rgba(29, 78, 216, 0.6);
}

.chat-bubble-btn.btn-open {
  background: #ef4444;
  box-shadow: 0 4px 15px rgba(239, 68, 68, 0.4);
  transform: rotate(90deg);
}

.chat-icon {
  display: inline-block;
}

.badge {
  position: absolute;
  top: -2px;
  right: -2px;
  background: #ef4444;
  color: white;
  font-size: 10px;
  font-weight: bold;
  padding: 3px 7px;
  border-radius: 10px;
  border: 2px solid white;
}

/* Chat window dialog */
.chat-window {
  position: absolute;
  bottom: 75px;
  right: 0;
  width: 380px;
  height: 520px;
  border-radius: 16px;
  background: #ffffff;
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.15);
  border: 1px solid #e2e8f0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* Header */
.chat-header {
  background: linear-gradient(135deg, #1e293b 0%, #0f172a 100%);
  padding: 15px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #ffffff;
}

.chat-header-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.bot-avatar {
  font-size: 24px;
  background: rgba(255, 255, 255, 0.1);
  width: 42px;
  height: 42px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.bot-info {
  display: flex;
  flex-direction: column;
}

.bot-name {
  margin: 0;
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.bot-status {
  font-size: 11px;
  color: #94a3b8;
  display: flex;
  align-items: center;
  gap: 5px;
}

.status-dot {
  width: 7px;
  height: 7px;
  background: #22c55e;
  border-radius: 50%;
  display: inline-block;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.3); opacity: 0.5; }
  100% { transform: scale(1); opacity: 1; }
}

.close-btn {
  background: transparent;
  border: none;
  color: #94a3b8;
  font-size: 24px;
  cursor: pointer;
  padding: 0;
  line-height: 1;
}

.close-btn:hover {
  color: #ffffff;
}

/* Body */
.chat-body {
  flex-grow: 1;
  padding: 20px;
  overflow-y: auto;
  background: #f8fafc;
}

/* Prompt Card */
.auth-prompt-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 30px 20px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.02);
  border: 1px solid #e2e8f0;
  margin-top: 50px;
}

.prompt-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.auth-prompt-card h4 {
  margin: 0 0 10px;
  font-size: 16px;
  color: #0f172a;
}

.auth-prompt-card p {
  font-size: 13px;
  color: #64748b;
  line-height: 1.5;
  margin: 0 0 20px;
}

.auth-btn {
  display: inline-block;
  width: 100%;
  padding: 10px;
  background: #3b82f6;
  color: white;
  text-decoration: none;
  font-size: 14px;
  font-weight: 700;
  border-radius: 8px;
  transition: background-color 0.2s;
}

.auth-btn:hover {
  background: #2563eb;
}

/* Messages */
.messages-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.message-row {
  display: flex;
  width: 100%;
}

.message-bubble {
  max-width: 80%;
  padding: 12px 16px;
  border-radius: 14px;
  font-size: 13.5px;
  line-height: 1.45;
  position: relative;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.message-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;
}

.sender-name {
  font-size: 10.5px;
  font-weight: 700;
  color: #475569;
}

.role-badge {
  font-size: 8px;
  font-weight: 800;
  padding: 1px 4px;
  border-radius: 4px;
  text-transform: uppercase;
}

.role-badge.ai {
  background: #dbeafe;
  color: #1e40af;
}

.role-badge.nhan_vien {
  background: #fef3c7;
  color: #92400e;
}

.message-time {
  display: block;
  font-size: 9px;
  color: #94a3b8;
  margin-top: 5px;
  text-align: right;
}

/* Customer message (Right) */
.msg-customer {
  justify-content: flex-end;
}

.msg-customer .message-bubble {
  background: #3b82f6;
  color: #ffffff;
  border-bottom-right-radius: 2px;
}

.msg-customer .message-time {
  color: rgba(255, 255, 255, 0.7);
}

/* AI / Staff message (Left) */
.msg-ai, .msg-staff {
  justify-content: flex-start;
}

.msg-ai .message-bubble {
  background: #ffffff;
  color: #0f172a;
  border-bottom-left-radius: 2px;
  border: 1px solid #e2e8f0;
}

.msg-staff .message-bubble {
  background: #fffbeb;
  color: #0f172a;
  border-bottom-left-radius: 2px;
  border: 1px solid #fde68a;
}

/* Typing Bubble */
.typing-bubble {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  padding: 12px 18px;
  display: flex;
  gap: 4px;
  align-items: center;
}

.typing-dot {
  width: 6px;
  height: 6px;
  background: #94a3b8;
  border-radius: 50%;
  animation: typing 1s infinite alternate;
}

.typing-dot:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  from { transform: translateY(0px); opacity: 0.4; }
  to { transform: translateY(-5px); opacity: 1; }
}

/* Footer Input Area */
.chat-footer {
  padding: 15px;
  background: #ffffff;
  border-top: 1px solid #e2e8f0;
  display: flex;
  gap: 10px;
  align-items: center;
}

.chat-input {
  flex-grow: 1;
  height: 40px;
  padding: 0 15px;
  border: 1px solid #cbd5e1;
  border-radius: 20px;
  outline: none;
  font-size: 13.5px;
  transition: border-color 0.2s;
}

.chat-input:focus {
  border-color: #3b82f6;
}

.send-btn {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #3b82f6;
  border: none;
  color: white;
  font-size: 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.2s;
}

.send-btn:hover {
  background: #2563eb;
}

.send-btn:disabled {
  background: #cbd5e1;
  cursor: not-allowed;
}

/* Animation */
.slide-up-enter-active, .slide-up-leave-active {
  transition: all 0.3s cubic-bezier(0.165, 0.84, 0.44, 1);
}

.slide-up-enter-from, .slide-up-leave-to {
  transform: translateY(30px);
  opacity: 0;
}

@media (max-width: 480px) {
  .chat-window {
    width: 320px;
    height: 460px;
    bottom: 70px;
  }
}
</style>
