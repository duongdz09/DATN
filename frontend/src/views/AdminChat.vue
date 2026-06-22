<template>
  <AdminLayout>
    <div class="admin-chat-view-container">
      <!-- Title & Header -->
      <div class="page-title-row">
        <div>
          <h2 class="page-title">Hỗ trợ Chat Trực tuyến</h2>
          <p class="page-subtitle">Hệ thống chăm sóc khách hàng Hybrid (AI kết hợp Nhân viên hỗ trợ)</p>
        </div>
        <button @click="loadChannels" class="refresh-btn">🔄 Làm mới danh sách</button>
      </div>

      <!-- Main Split Layout -->
      <div class="chat-dashboard-split">
        <!-- Left Column: Channel List -->
        <div class="channels-sidebar-panel">
          <div class="sidebar-search">
            <input 
              type="text" 
              v-model="searchQuery" 
              placeholder="Tìm khách hàng..." 
              class="sidebar-search-input" 
            />
          </div>

          <div class="channels-list">
            <div 
              v-for="ch in filteredChannels" 
              :key="ch.id" 
              @click="selectChannel(ch)"
              :class="['channel-list-item', { active: selectedChannel && selectedChannel.id === ch.id }]"
            >
              <div class="channel-avatar">👤</div>
              <div class="channel-info-summary">
                <div class="channel-info-header">
                  <span class="customer-name">{{ ch.tenKhachHang }}</span>
                  <span class="channel-date">{{ formatDate(ch.ngayTao) }}</span>
                </div>
                <div class="channel-info-footer">
                  <span class="channel-id-tag">Kênh #{{ ch.id }}</span>
                  <span 
                    :class="['bot-indicator-badge', ch.idNhanVien ? 'staff' : 'ai']"
                  >
                    {{ ch.idNhanVien ? 'Đang hỗ trợ' : 'AI tự động' }}
                  </span>
                </div>
              </div>
            </div>

            <!-- Empty State -->
            <div v-if="filteredChannels.length === 0" class="empty-channels">
              <span class="empty-icon">📭</span>
              <p>Không có kênh chat nào đang hoạt động</p>
            </div>
          </div>
        </div>

        <!-- Right Column: Conversation Details -->
        <div class="conversation-details-panel">
          <div v-if="selectedChannel" class="conversation-wrapper">
            <!-- Header bar -->
            <div class="conversation-header">
              <div class="client-profile-info">
                <div class="client-avatar">👤</div>
                <div>
                  <h3 class="client-name">{{ selectedChannel.tenKhachHang }}</h3>
                  <p class="client-status">
                    Trạng thái kênh: <strong>{{ selectedChannel.trangThai }}</strong>
                  </p>
                </div>
              </div>
              
              <!-- Hybrid Switch Actions -->
              <div class="chat-mode-actions">
                <button 
                  v-if="!selectedChannel.idNhanVien" 
                  @click="handleTakeOver" 
                  class="btn-action take-over"
                >
                  📞 Tiếp nhận hỗ trợ (Nhân viên)
                </button>
                <button 
                  v-else 
                  @click="handleRelease" 
                  class="btn-action release"
                >
                  🤖 Chuyển lại cho AI tư vấn
                </button>
              </div>
            </div>

            <!-- Messages List -->
            <div class="conversation-body" ref="adminMsgContainer">
              <div class="messages-scroll-area">
                <div 
                  v-for="msg in messages" 
                  :key="msg.id" 
                  :class="['admin-message-row', getMsgRowClass(msg.loaiNguoiGui)]"
                >
                  <div class="admin-message-bubble">
                    <div class="admin-message-meta">
                      <span class="meta-name">{{ msg.tenNguoiGui }}</span>
                      <span :class="['meta-badge', msg.loaiNguoiGui.toLowerCase()]">
                        {{ getBadgeText(msg.loaiNguoiGui) }}
                      </span>
                    </div>
                    <div class="admin-message-content">{{ msg.noiDungTinNhan }}</div>
                    <span class="admin-message-time">{{ formatMsgTime(msg.ngayGui) }}</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- Footer Message Sender -->
            <div class="conversation-footer">
              <div v-if="!selectedChannel.idNhanVien" class="ai-only-overlay">
                <p>Kênh đang ở chế độ <strong>AI trả lời tự động</strong>. Để gửi tin nhắn trực tiếp, vui lòng nhấn nút <strong>Tiếp nhận hỗ trợ</strong> phía trên.</p>
              </div>
              <div v-else class="input-send-row">
                <input 
                  type="text" 
                  v-model="inputMsgText" 
                  @keyup.enter="handleSendAdminMsg"
                  placeholder="Nhập nội dung tin nhắn gửi khách hàng..." 
                  class="admin-chat-input"
                />
                <button 
                  @click="handleSendAdminMsg" 
                  :disabled="!inputMsgText.trim()"
                  class="admin-send-btn"
                >
                  Gửi tin nhắn
                </button>
              </div>
            </div>
          </div>

          <!-- Unselected state -->
          <div v-else class="unselected-state">
            <span class="unselected-icon">💬</span>
            <h3>Hệ thống Chat Tư vấn</h3>
            <p>Vui lòng chọn một kênh chat ở danh sách bên trái để bắt đầu xem chi tiết cuộc hội thoại và tiếp nhận hỗ trợ khách hàng.</p>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue';
import AdminLayout from '../components/AdminLayout.vue';
import { useAuthStore } from '../stores/auth';
import api from '../utils/api';

const authStore = useAuthStore();

const channels = ref([]);
const messages = ref([]);
const selectedChannel = ref(null);
const searchQuery = ref('');
const inputMsgText = ref('');
const isPolling = ref(false);

const adminMsgContainer = ref(null);

const filteredChannels = computed(() => {
  if (!searchQuery.value.trim()) return channels.value;
  const q = searchQuery.value.toLowerCase();
  return channels.value.filter(c => c.tenKhachHang.toLowerCase().includes(q));
});

async function loadChannels() {
  try {
    const response = await api.get('/chat/admin/channels');
    channels.value = response.data;
    
    // Nếu đang chọn một kênh, cập nhật trạng thái của kênh đó
    if (selectedChannel.value) {
      const updated = channels.value.find(c => c.id === selectedChannel.value.id);
      if (updated) {
        selectedChannel.value = updated;
      }
    }
  } catch (error) {
    console.error('Không thể lấy danh sách kênh chat:', error);
  }
}

async function selectChannel(channel) {
  selectedChannel.value = channel;
  messages.value = [];
  await loadChannelMessages(channel.id);
}

async function loadChannelMessages(channelId) {
  try {
    const response = await api.get(`/chat/admin/channels/${channelId}/messages`);
    messages.value = response.data;
    scrollToBottom();
  } catch (error) {
    console.error('Không thể tải tin nhắn kênh chat:', error);
  }
}

async function handleTakeOver() {
  if (!selectedChannel.value) return;
  try {
    let staffId = authStore.user?.id;
    if (!staffId) {
      staffId = authStore.user?.vaiTro === 'STAFF' ? 2 : 1; // Fallback to 2 (staff) or 1 (admin)
    }

    const response = await api.post('/chat/admin/take-over', {
      channelId: selectedChannel.value.id,
      nhanVienId: staffId
    });

    selectedChannel.value = response.data;
    await loadChannels();
    await loadChannelMessages(selectedChannel.value.id);
  } catch (error) {
    alert('Không thể tiếp nhận hỗ trợ kênh này!');
  }
}

async function handleRelease() {
  if (!selectedChannel.value) return;
  try {
    const response = await api.post('/chat/admin/release', {
      channelId: selectedChannel.value.id
    });

    selectedChannel.value = response.data;
    await loadChannels();
    await loadChannelMessages(selectedChannel.value.id);
  } catch (error) {
    alert('Không thể chuyển lại kênh cho AI!');
  }
}

async function handleSendAdminMsg() {
  const text = inputMsgText.value.trim();
  if (!text || !selectedChannel.value) return;

  inputMsgText.value = '';

  try {
    let staffId = authStore.user?.id;
    if (!staffId) {
      staffId = authStore.user?.vaiTro === 'STAFF' ? 2 : 1;
    }

    const response = await api.post('/chat/admin/send', {
      channelId: selectedChannel.value.id,
      nhanVienId: staffId,
      noiDung: text
    });

    messages.value = response.data;
    scrollToBottom();
  } catch (error) {
    alert('Không thể gửi tin nhắn!');
  }
}

function getMsgRowClass(role) {
  if (role === 'KHACH_HANG') return 'row-customer';
  if (role === 'NHAN_VIEN') return 'row-staff';
  return 'row-ai';
}

function getBadgeText(role) {
  if (role === 'KHACH_HANG') return 'Khách hàng';
  if (role === 'NHAN_VIEN') return 'Nhân viên';
  return 'AI Consultant';
}

function formatDate(dateStr) {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return date.toLocaleDateString('vi-VN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' });
}

function formatMsgTime(dateStr) {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return date.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' });
}

function scrollToBottom() {
  nextTick(() => {
    if (adminMsgContainer.value) {
      adminMsgContainer.value.scrollTop = adminMsgContainer.value.scrollHeight;
    }
  });
}

// Polling loop for active admin chat
let timer = null;
onMounted(() => {
  loadChannels();
  
  timer = setInterval(() => {
    loadChannels();
    if (selectedChannel.value) {
      loadChannelMessages(selectedChannel.value.id);
    }
  }, 4000);
});

onUnmounted(() => {
  if (timer) clearInterval(timer);
});
</script>

<style scoped>
.admin-chat-view-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 120px);
  gap: 15px;
}

.page-title-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  margin: 0;
  font-size: 24px;
  font-weight: 800;
  color: #0f172a;
}

.page-subtitle {
  margin: 5px 0 0;
  font-size: 13px;
  color: #64748b;
}

.refresh-btn {
  padding: 8px 16px;
  background: #ffffff;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  color: #475569;
  cursor: pointer;
  transition: all 0.2s;
}

.refresh-btn:hover {
  background: #f1f5f9;
  border-color: #94a3b8;
}

/* Split panel layout */
.chat-dashboard-split {
  display: flex;
  flex-grow: 1;
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05);
}

/* Sidebar List */
.channels-sidebar-panel {
  width: 300px;
  border-right: 1px solid #e2e8f0;
  display: flex;
  flex-direction: column;
  background: #f8fafc;
}

.sidebar-search {
  padding: 15px;
  border-bottom: 1px solid #e2e8f0;
}

.sidebar-search-input {
  width: 100%;
  height: 38px;
  padding: 0 12px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  font-size: 13px;
  outline: none;
  background: #ffffff;
  box-sizing: border-box;
}

.sidebar-search-input:focus {
  border-color: #3b82f6;
}

.channels-list {
  flex-grow: 1;
  overflow-y: auto;
}

.channel-list-item {
  display: flex;
  gap: 12px;
  padding: 15px;
  border-bottom: 1px solid #f1f5f9;
  cursor: pointer;
  transition: background-color 0.2s;
}

.channel-list-item:hover {
  background-color: #eff6ff;
}

.channel-list-item.active {
  background-color: #dbeafe;
}

.channel-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #e2e8f0;
  color: #475569;
  font-size: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.channel-info-summary {
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.channel-info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.customer-name {
  font-weight: 700;
  font-size: 13.5px;
  color: #0f172a;
}

.channel-date {
  font-size: 10px;
  color: #94a3b8;
}

.channel-info-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.channel-id-tag {
  font-size: 11px;
  color: #64748b;
}

.bot-indicator-badge {
  font-size: 10px;
  font-weight: 700;
  padding: 2px 6px;
  border-radius: 4px;
}

.bot-indicator-badge.ai {
  background: #dbeafe;
  color: #1e40af;
}

.bot-indicator-badge.staff {
  background: #fef3c7;
  color: #92400e;
}

.empty-channels {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 50px 20px;
  color: #94a3b8;
  text-align: center;
}

.empty-icon {
  font-size: 36px;
  margin-bottom: 10px;
}

.empty-channels p {
  font-size: 13px;
  margin: 0;
}

/* Chat Pane */
.conversation-details-panel {
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  background: #ffffff;
}

.conversation-wrapper {
  display: flex;
  flex-direction: column;
  height: 100%;
}

/* Header */
.conversation-header {
  padding: 15px 20px;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #ffffff;
}

.client-profile-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.client-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: #3b82f6;
  color: white;
  font-size: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.client-name {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: #0f172a;
}

.client-status {
  margin: 2px 0 0;
  font-size: 11px;
  color: #64748b;
}

.chat-mode-actions {
  display: flex;
  gap: 10px;
}

.btn-action {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  font-size: 12.5px;
  font-weight: 700;
  cursor: pointer;
  transition: background-color 0.2s;
}

.btn-action.take-over {
  background: #3b82f6;
  color: white;
}

.btn-action.take-over:hover {
  background: #2563eb;
}

.btn-action.release {
  background: #ef4444;
  color: white;
}

.btn-action.release:hover {
  background: #dc2626;
}

/* Body */
.conversation-body {
  flex-grow: 1;
  padding: 20px;
  overflow-y: auto;
  background: #f1f5f9;
}

.messages-scroll-area {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.admin-message-row {
  display: flex;
  width: 100%;
}

.admin-message-bubble {
  max-width: 70%;
  padding: 12px 16px;
  border-radius: 12px;
  font-size: 13.5px;
  line-height: 1.45;
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
}

.admin-message-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;
}

.meta-name {
  font-size: 10.5px;
  font-weight: 700;
  color: #475569;
}

.meta-badge {
  font-size: 8px;
  font-weight: 800;
  padding: 1px 4px;
  border-radius: 3px;
  text-transform: uppercase;
}

.meta-badge.khach_hang {
  background: #dbeafe;
  color: #1e40af;
}

.meta-badge.nhan_vien {
  background: #fef3c7;
  color: #92400e;
}

.meta-badge.ai {
  background: #e2e8f0;
  color: #475569;
}

.admin-message-time {
  display: block;
  font-size: 9px;
  color: #94a3b8;
  margin-top: 5px;
  text-align: right;
}

/* Align messages */
.row-customer {
  justify-content: flex-start;
}
.row-customer .admin-message-bubble {
  background: #ffffff;
  color: #0f172a;
  border-bottom-left-radius: 2px;
  border: 1px solid #cbd5e1;
}

.row-staff {
  justify-content: flex-end;
}
.row-staff .admin-message-bubble {
  background: #3b82f6;
  color: white;
  border-bottom-right-radius: 2px;
}
.row-staff .meta-name, .row-staff .admin-message-time {
  color: rgba(255, 255, 255, 0.8);
}

.row-ai {
  justify-content: flex-end;
}
.row-ai .admin-message-bubble {
  background: #fffbeb;
  color: #0f172a;
  border-bottom-right-radius: 2px;
  border: 1px solid #fde68a;
}

/* Footer / Input area */
.conversation-footer {
  border-top: 1px solid #e2e8f0;
  padding: 15px 20px;
  background: #ffffff;
}

.ai-only-overlay {
  background: #f8fafc;
  border: 1px dashed #cbd5e1;
  border-radius: 8px;
  padding: 15px;
  text-align: center;
}

.ai-only-overlay p {
  margin: 0;
  font-size: 13px;
  color: #475569;
  line-height: 1.5;
}

.input-send-row {
  display: flex;
  gap: 15px;
}

.admin-chat-input {
  flex-grow: 1;
  height: 40px;
  padding: 0 15px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  outline: none;
  font-size: 13.5px;
}

.admin-chat-input:focus {
  border-color: #3b82f6;
}

.admin-send-btn {
  padding: 0 20px;
  background: #3b82f6;
  color: white;
  border: none;
  border-radius: 6px;
  font-weight: 700;
  cursor: pointer;
  transition: background-color 0.2s;
}

.admin-send-btn:hover {
  background: #2563eb;
}

.admin-send-btn:disabled {
  background: #cbd5e1;
  cursor: not-allowed;
}

/* Unselected panel */
.unselected-state {
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  text-align: center;
  padding: 50px;
}

.unselected-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.unselected-state h3 {
  margin: 0 0 10px;
  color: #475569;
}

.unselected-state p {
  max-width: 400px;
  font-size: 13.5px;
  line-height: 1.5;
  margin: 0;
}
</style>
