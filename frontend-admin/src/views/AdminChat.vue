<template>
  <AdminLayout>
    <div class="admin-chat-page font-sans">
      <!-- Title & Header -->
      <div class="page-title-row">
        <div>
          <h2 class="page-title">Hỗ trợ khách hàng trực tuyến</h2>
          <p class="page-subtitle">Tương tác thời gian thực, tư vấn trực tiếp và chuyển tiếp tự động giữa Trợ lý AI và Nhân viên.</p>
        </div>
        <button @click="loadChannels" class="refresh-btn" title="Tải lại danh sách hội thoại">
          <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M21.5 2v6h-6M21.34 15.57a10 10 0 1 1-.57-8.38l5.67-5.67"></path>
          </svg>
          Tải lại danh sách
        </button>
      </div>

      <!-- Main Split Dashboard -->
      <div class="chat-dashboard-split">
        <!-- Left Column: Channel List Sidebar -->
        <div class="channels-sidebar-panel">
          <!-- Search Bar -->
          <div class="sidebar-search">
            <div class="search-input-wrapper">
              <span class="search-icon-svg">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="#94a3b8" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                  <circle cx="11" cy="11" r="8"></circle>
                  <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
                </svg>
              </span>
              <input 
                type="text" 
                v-model="searchQuery" 
                placeholder="Tìm khách hàng, SĐT..." 
                class="sidebar-search-input"
              />
            </div>
          </div>

          <!-- Active vs History Tabs -->
          <div class="sidebar-tabs-bar">
            <button 
              :class="['sidebar-tab-btn', { active: activeTab === 'active' }]"
              @click="activeTab = 'active'"
            >
              Đang hoạt động
              <span class="tab-badge-count">{{ activeChannelsCount }}</span>
            </button>
            <button 
              :class="['sidebar-tab-btn', { active: activeTab === 'history' }]"
              @click="activeTab = 'history'"
            >
              Lịch sử chat
              <span class="tab-badge-count">{{ historyChannelsCount }}</span>
            </button>
          </div>

          <!-- Channel Items List -->
          <div class="channels-list">
            <div 
              v-for="ch in filteredChannels" 
              :key="ch.id" 
              @click="selectChannel(ch)"
              :class="['channel-list-item', { active: selectedChannel && selectedChannel.id === ch.id }]"
            >
              <div class="channel-avatar">
                {{ getInitials(ch.tenKhachHang) }}
              </div>

              <div class="channel-info-summary">
                <div class="channel-info-header">
                  <span class="customer-name">{{ ch.tenKhachHang }}</span>
                  <span class="channel-date">{{ formatDate(ch.ngayTao) }}</span>
                </div>

                <div class="channel-phone-row text-xs text-muted" v-if="ch.soDienThoai">
                  📞 {{ ch.soDienThoai }}
                </div>

                <div class="channel-info-footer">
                  <span class="channel-id-tag">Phiên #{{ ch.id }}</span>
                  
                  <!-- Session Status Badges -->
                  <!-- 🔴 Cần hỗ trợ (Pulsing Red) -->
                  <span 
                    v-if="ch.canHoTro && ch.trangThai !== 'CLOSED'" 
                    class="status-badge badge-need-support"
                  >
                    🔴 Cần hỗ trợ
                  </span>

                  <!-- 🟢 Đang chat (Green) -->
                  <span 
                    v-else-if="ch.idNhanVien && ch.trangThai !== 'CLOSED'" 
                    class="status-badge badge-chatting"
                  >
                    🟢 Đang chat
                  </span>

                  <!-- ⚪ Đã đóng (Gray) -->
                  <span 
                    v-else-if="ch.trangThai === 'CLOSED'" 
                    class="status-badge badge-closed"
                  >
                    ⚪ Đã đóng
                  </span>

                  <!-- 🤖 AI Tự động -->
                  <span 
                    v-else 
                    class="status-badge badge-ai"
                  >
                    🤖 Trợ lý AI
                  </span>
                </div>
              </div>
            </div>

            <!-- Empty List State -->
            <div v-if="filteredChannels.length === 0" class="empty-channels">
              <span class="empty-icon-svg">
                <svg viewBox="0 0 24 24" width="48" height="48" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"></path>
                </svg>
              </span>
              <h4 class="empty-title">Không có cuộc trò chuyện nào</h4>
              <p class="empty-subtitle">
                {{ activeTab === 'active' ? 'Hiện không có khách hàng nào đang yêu cầu hỗ trợ trực tuyến.' : 'Chưa có lịch sử các phiên chat đã đóng.' }}
              </p>
            </div>
          </div>
        </div>

        <!-- Right Column: Realtime Chat Pane -->
        <div class="conversation-details-panel">
          <div v-if="selectedChannel" class="conversation-wrapper">
            <!-- Header bar -->
            <div class="conversation-header">
              <div class="client-profile-info">
                <div class="client-avatar">
                  {{ getInitials(selectedChannel.tenKhachHang) }}
                </div>
                <div>
                  <h3 class="client-name">{{ selectedChannel.tenKhachHang }}</h3>
                  <div class="client-meta-info">
                    <span v-if="selectedChannel.soDienThoai" class="client-phone">SĐT: {{ selectedChannel.soDienThoai }} | </span>
                    <span class="client-status">
                      Nhân viên hỗ trợ: <strong>{{ selectedChannel.tenNhanVien || 'Chưa gán (Trợ lý AI)' }}</strong>
                    </span>
                  </div>
                </div>
              </div>

              <!-- Action Controls -->
              <div class="chat-mode-actions">
                <!-- Nút Tiếp nhận hỗ trợ -->
                <button 
                  v-if="!selectedChannel.idNhanVien && selectedChannel.trangThai !== 'CLOSED'" 
                  @click="handleTakeOver" 
                  class="btn-action take-over"
                >
                  <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"></path>
                  </svg>
                  Tiếp nhận hỗ trợ
                </button>

                <!-- Nút Đóng phiên chat -->
                <button 
                  v-if="selectedChannel.trangThai !== 'CLOSED'" 
                  @click="handleCloseChannel" 
                  class="btn-action close-session"
                >
                  <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                    <circle cx="12" cy="12" r="10"></circle>
                    <line x1="15" y1="9" x2="9" y2="15"></line>
                    <line x1="9" y1="9" x2="15" y2="15"></line>
                  </svg>
                  Đóng phiên chat
                </button>

                <!-- Mở lại / Bàn giao cho AI nếu đã đóng -->
                <button 
                  v-if="selectedChannel.trangThai === 'CLOSED'" 
                  @click="handleRelease" 
                  class="btn-action release"
                >
                  🤖 Chuyển lại cho AI tư vấn
                </button>
              </div>
            </div>

            <!-- Messages Stream Body -->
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

                    <!-- Tin nhắn nội dung text / markdown -->
                    <div class="admin-message-content" v-html="formatMessageContent(msg.noiDungTinNhan)"></div>

                    <!-- Nếu AI gợi ý sản phẩm -->
                    <div v-if="msg.goiYSanPham && msg.goiYSanPham.length > 0" class="suggested-products-grid">
                      <div v-for="sp in msg.goiYSanPham" :key="sp.id" class="sp-card-mini">
                        <img :src="sp.duongDanAnh" alt="Giày" class="sp-img" />
                        <div class="sp-name">{{ sp.tenSanPham }}</div>
                        <div class="sp-price">{{ formatPrice(sp.giaMin) }}</div>
                      </div>
                    </div>

                    <span class="admin-message-time">{{ formatMsgTime(msg.ngayGui) }}</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- Footer Message Reply Field -->
            <div class="conversation-footer">
              <div v-if="selectedChannel.trangThai === 'CLOSED'" class="ai-only-overlay">
                <p>Phiên chat này <strong>đã đóng</strong>. Bấm nút <strong>Chuyển lại cho AI tư vấn</strong> để mở lại kênh cho trợ lý tự động.</p>
              </div>

              <div v-else-if="!selectedChannel.idNhanVien" class="ai-only-overlay">
                <p>Kênh đang ở chế độ <strong>AI trả lời tự động</strong>. Nhấn nút <strong>Tiếp nhận hỗ trợ</strong> phía trên để gửi tin nhắn trực tiếp cho khách hàng.</p>
              </div>

              <div v-else class="input-send-row">
                <input 
                  type="text" 
                  v-model="inputMsgText" 
                  @keyup.enter="handleSendAdminMsg"
                  placeholder="Nhập nội dung phản hồi khách hàng..." 
                  class="admin-chat-input"
                />
                <button 
                  @click="handleSendAdminMsg" 
                  :disabled="!inputMsgText.trim()"
                  class="admin-send-btn"
                >
                  <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" style="margin-right: 4px;">
                    <line x1="22" y1="2" x2="11" y2="13"></line>
                    <polygon points="22 2 15 22 11 13 2 9 22 2"></polygon>
                  </svg>
                  Gửi tin nhắn
                </button>
              </div>
            </div>
          </div>

          <!-- Unselected Chat State -->
          <div v-else class="unselected-state">
            <span class="unselected-icon-svg">
              <svg viewBox="0 0 24 24" width="64" height="64" fill="none" stroke="#cbd5e1" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"></path>
              </svg>
            </span>
            <h3 class="unselected-title">Hộp thư hỗ trợ trực tuyến</h3>
            <p class="unselected-desc">Hãy chọn một khách hàng đang cần hỗ trợ ở thanh bên trái để bắt đầu cuộc hội thoại.</p>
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
import * as chatService from '../services/chatService';
import { formatPrice } from '../utils/format';

const authStore = useAuthStore();

const channels = ref([]);
const messages = ref([]);
const selectedChannel = ref(null);
const searchQuery = ref('');
const inputMsgText = ref('');
const activeTab = ref('active');

const adminMsgContainer = ref(null);

const activeChannelsCount = computed(() => {
  return channels.value.filter(c => c.trangThai !== 'CLOSED').length;
});

const historyChannelsCount = computed(() => {
  return channels.value.filter(c => c.trangThai === 'CLOSED').length;
});

const filteredChannels = computed(() => {
  let list = channels.value;
  
  // Filter by Tab
  if (activeTab.value === 'active') {
    list = list.filter(c => c.trangThai !== 'CLOSED');
  } else {
    list = list.filter(c => c.trangThai === 'CLOSED');
  }

  // Filter by Search Query
  if (searchQuery.value.trim()) {
    const q = searchQuery.value.toLowerCase().trim();
    list = list.filter(c => 
      (c.tenKhachHang && c.tenKhachHang.toLowerCase().includes(q)) ||
      (c.soDienThoai && c.soDienThoai.includes(q))
    );
  }

  return list;
});

function getInitials(name) {
  if (!name) return 'KH';
  const parts = name.trim().split(' ');
  if (parts.length === 1) return parts[0].substring(0, 2).toUpperCase();
  return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
}

async function loadChannels() {
  try {
    const response = await chatService.getAllAdminChannels();
    channels.value = response.data || [];
    
    // Cập nhật selectedChannel nếu đang mở
    if (selectedChannel.value) {
      const updated = channels.value.find(c => c.id === selectedChannel.value.id);
      if (updated) {
        selectedChannel.value = updated;
      }
    }
  } catch (error) {
    console.error('Lỗi nạp danh sách kênh chat:', error);
  }
}

async function selectChannel(channel) {
  selectedChannel.value = channel;
  messages.value = [];
  await loadChannelMessages(channel.id);
}

async function loadChannelMessages(channelId) {
  try {
    const response = await chatService.getChannelMessages(channelId);
    messages.value = response.data || [];
    scrollToBottom();
  } catch (error) {
    console.error('Lỗi nạp tin nhắn kênh chat:', error);
  }
}

async function handleTakeOver() {
  if (!selectedChannel.value) return;
  try {
    let staffId = authStore.user?.id || 1;

    const response = await chatService.takeOverChannel({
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

async function handleCloseChannel() {
  if (!selectedChannel.value) return;
  if (!confirm('Bạn có chắc chắn muốn ĐÓNG phiên chat hỗ trợ này không?')) return;

  try {
    const response = await chatService.closeChannel({
      channelId: selectedChannel.value.id
    });

    selectedChannel.value = response.data;
    await loadChannels();
    await loadChannelMessages(selectedChannel.value.id);
  } catch (error) {
    alert('Không thể đóng phiên chat!');
  }
}

async function handleRelease() {
  if (!selectedChannel.value) return;
  try {
    const response = await chatService.releaseChannel({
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
    let staffId = authStore.user?.id || 1;

    const response = await chatService.sendAdminMessage({
      channelId: selectedChannel.value.id,
      nhanVienId: staffId,
      noiDung: text
    });

    messages.value = response.data || [];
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
  return 'Trợ lý AI';
}

function formatMessageContent(content) {
  if (!content) return '';
  // Basic markdown formatting
  let formatted = content
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    .replace(/\*(.*?)\*/g, '<em>$1</em>')
    .replace(/\n/g, '<br/>');
  return formatted;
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

// Fast Realtime polling loop
let timer = null;
onMounted(() => {
  loadChannels();
  
  timer = setInterval(() => {
    loadChannels();
    if (selectedChannel.value) {
      loadChannelMessagesSilently(selectedChannel.value.id);
    }
  }, 2000);
});

async function loadChannelMessagesSilently(channelId) {
  try {
    const response = await chatService.getChannelMessages(channelId);
    const newMsgs = response.data || [];
    if (JSON.stringify(newMsgs) !== JSON.stringify(messages.value)) {
      messages.value = newMsgs;
      scrollToBottom();
    }
  } catch (error) {
    // Silent
  }
}

onUnmounted(() => {
  if (timer) clearInterval(timer);
});
</script>

<style scoped>
.admin-chat-page {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 110px);
  gap: 1rem;
  font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
  color: #1e293b;
}

.page-title-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  margin: 0;
  font-size: 1.35rem;
  font-weight: 700;
  color: #0f172a;
}

.page-subtitle {
  margin: 2px 0 0;
  font-size: 0.85rem;
  color: #64748b;
}

.refresh-btn {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.5rem 1rem;
  background: #ffffff;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  font-size: 0.85rem;
  font-weight: 600;
  color: #475569;
  cursor: pointer;
  transition: all 0.2s ease;
}

.refresh-btn:hover {
  background: #f8fafc;
  border-color: #94a3b8;
}

/* Dashboard Split */
.chat-dashboard-split {
  display: flex;
  flex-grow: 1;
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  overflow: hidden;
  box-shadow: 0 4px 20px -2px rgba(0, 0, 0, 0.04);
}

/* Channels Sidebar */
.channels-sidebar-panel {
  width: 320px;
  border-right: 1px solid #e2e8f0;
  display: flex;
  flex-direction: column;
  background: #ffffff;
}

.sidebar-search {
  padding: 1rem;
  border-bottom: 1px solid #f1f5f9;
}

.search-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.search-icon-svg {
  position: absolute;
  left: 0.75rem;
  pointer-events: none;
  display: flex;
}

.sidebar-search-input {
  width: 100%;
  padding: 0.55rem 0.75rem 0.55rem 2.2rem;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 0.85rem;
  outline: none;
  transition: border-color 0.2s ease;
}

.sidebar-search-input:focus {
  border-color: #ef4444;
}

/* Sidebar Tabs Bar */
.sidebar-tabs-bar {
  display: flex;
  padding: 0.5rem;
  background-color: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
  gap: 0.25rem;
}

.sidebar-tab-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.35rem;
  padding: 0.45rem 0.6rem;
  border-radius: 6px;
  font-size: 0.825rem;
  font-weight: 600;
  color: #64748b;
  border: none;
  background: transparent;
  cursor: pointer;
  transition: all 0.2s ease;
}

.sidebar-tab-btn.active {
  background-color: #ffffff;
  color: #ef4444;
  box-shadow: 0 1px 3px rgba(0,0,0,0.08);
}

.tab-badge-count {
  font-size: 0.75rem;
  padding: 1px 6px;
  border-radius: 10px;
  background-color: #e2e8f0;
  color: #475569;
}

.sidebar-tab-btn.active .tab-badge-count {
  background-color: #fef2f2;
  color: #ef4444;
}

/* Channels List */
.channels-list {
  flex-grow: 1;
  overflow-y: auto;
}

.channel-list-item {
  display: flex;
  gap: 0.75rem;
  padding: 0.85rem 1rem;
  border-bottom: 1px solid #f1f5f9;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.channel-list-item:hover {
  background-color: #f8fafc;
}

.channel-list-item.active {
  background-color: #fef2f2;
  border-left: 3px solid #ef4444;
}

.channel-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #f1f5f9;
  color: #475569;
  font-weight: bold;
  font-size: 0.85rem;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.channel-info-summary {
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.channel-info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.customer-name {
  font-weight: 600;
  font-size: 0.875rem;
  color: #0f172a;
}

.channel-date {
  font-size: 0.7rem;
  color: #94a3b8;
}

.channel-phone-row {
  color: #64748b;
}

.channel-info-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 0.2rem;
}

.channel-id-tag {
  font-size: 0.75rem;
  color: #94a3b8;
}

/* Status Badges */
.status-badge {
  font-size: 0.7rem;
  font-weight: 700;
  padding: 0.15rem 0.5rem;
  border-radius: 12px;
}

.badge-need-support {
  background-color: #fee2e2;
  color: #dc2626;
  animation: pulse-red 1.5s infinite;
}

@keyframes pulse-red {
  0% { box-shadow: 0 0 0 0 rgba(239, 68, 68, 0.4); }
  70% { box-shadow: 0 0 0 6px rgba(239, 68, 68, 0); }
  100% { box-shadow: 0 0 0 0 rgba(239, 68, 68, 0); }
}

.badge-chatting {
  background-color: #dcfce7;
  color: #15803d;
}

.badge-closed {
  background-color: #f1f5f9;
  color: #64748b;
}

.badge-ai {
  background-color: #e0f2fe;
  color: #0369a1;
}

.empty-channels {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 3rem 1.5rem;
  text-align: center;
  color: #94a3b8;
}

.empty-title {
  font-size: 0.95rem;
  font-weight: 600;
  margin: 0.75rem 0 0.25rem 0;
  color: #475569;
}

.empty-subtitle {
  font-size: 0.8rem;
  margin: 0;
  line-height: 1.4;
}

/* Conversation Right Panel */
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

.conversation-header {
  padding: 1rem 1.5rem;
  border-bottom: 1px solid #f1f5f9;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #ffffff;
}

.client-profile-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.client-avatar {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  background: #ef4444;
  color: white;
  font-size: 0.9rem;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
}

.client-name {
  margin: 0;
  font-size: 1rem;
  font-weight: 700;
  color: #0f172a;
}

.client-meta-info {
  font-size: 0.775rem;
  color: #64748b;
  margin-top: 2px;
}

.chat-mode-actions {
  display: flex;
  gap: 0.6rem;
}

.btn-action {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.5rem 1rem;
  border-radius: 8px;
  font-size: 0.85rem;
  font-weight: 600;
  cursor: pointer;
  border: none;
  transition: all 0.2s ease;
}

.btn-action.take-over {
  background: #2563eb;
  color: white;
}

.btn-action.take-over:hover {
  background: #1d4ed8;
}

.btn-action.close-session {
  background: #ef4444;
  color: white;
}

.btn-action.close-session:hover {
  background: #dc2626;
}

.btn-action.release {
  background: #f1f5f9;
  color: #475569;
  border: 1px solid #cbd5e1;
}

.btn-action.release:hover {
  background: #e2e8f0;
}

/* Messages Stream */
.conversation-body {
  flex-grow: 1;
  padding: 1.25rem;
  overflow-y: auto;
  background: #f8fafc;
}

.messages-scroll-area {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.admin-message-row {
  display: flex;
  width: 100%;
}

.admin-message-bubble {
  max-width: 70%;
  padding: 0.75rem 1rem;
  border-radius: 12px;
  font-size: 0.875rem;
  line-height: 1.45;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.admin-message-meta {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  margin-bottom: 0.25rem;
}

.meta-name {
  font-size: 0.75rem;
  font-weight: 700;
  color: #475569;
}

.meta-badge {
  font-size: 0.65rem;
  font-weight: 800;
  padding: 1px 5px;
  border-radius: 4px;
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
  font-size: 0.7rem;
  color: #94a3b8;
  margin-top: 0.35rem;
  text-align: right;
}

/* Align Message Row Types */
.row-customer {
  justify-content: flex-start;
}
.row-customer .admin-message-bubble {
  background: #ffffff;
  color: #0f172a;
  border-bottom-left-radius: 2px;
  border: 1px solid #e2e8f0;
}

.row-staff {
  justify-content: flex-end;
}
.row-staff .admin-message-bubble {
  background: #ef4444;
  color: white;
  border-bottom-right-radius: 2px;
}
.row-staff .meta-name, .row-staff .admin-message-time {
  color: rgba(255, 255, 255, 0.85);
}

.row-ai {
  justify-content: flex-start;
}
.row-ai .admin-message-bubble {
  background: #fffbeb;
  color: #0f172a;
  border-bottom-left-radius: 2px;
  border: 1px solid #fde68a;
}

/* Recommended Products Grid */
.suggested-products-grid {
  display: flex;
  gap: 0.5rem;
  margin-top: 0.5rem;
  overflow-x: auto;
}

.sp-card-mini {
  background: #ffffff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 0.4rem;
  width: 100px;
  flex-shrink: 0;
  text-align: center;
}

.sp-img {
  width: 100%;
  height: 60px;
  object-fit: cover;
  border-radius: 6px;
}

.sp-name {
  font-size: 0.7rem;
  font-weight: 600;
  color: #0f172a;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-top: 0.2rem;
}

.sp-price {
  font-size: 0.7rem;
  font-weight: 700;
  color: #ef4444;
}

/* Conversation Footer */
.conversation-footer {
  border-top: 1px solid #f1f5f9;
  padding: 1rem 1.5rem;
  background: #ffffff;
}

.ai-only-overlay {
  background: #f8fafc;
  border: 1px dashed #cbd5e1;
  border-radius: 8px;
  padding: 0.85rem;
  text-align: center;
}

.ai-only-overlay p {
  margin: 0;
  font-size: 0.85rem;
  color: #475569;
}

.input-send-row {
  display: flex;
  gap: 0.75rem;
}

.admin-chat-input {
  flex-grow: 1;
  height: 42px;
  padding: 0 1rem;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  outline: none;
  font-size: 0.875rem;
  transition: border-color 0.2s ease;
}

.admin-chat-input:focus {
  border-color: #ef4444;
}

.admin-send-btn {
  display: inline-flex;
  align-items: center;
  padding: 0 1.25rem;
  background: #ef4444;
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  font-size: 0.875rem;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.admin-send-btn:hover:not(:disabled) {
  background: #dc2626;
}

.admin-send-btn:disabled {
  background: #cbd5e1;
  cursor: not-allowed;
}

/* Unselected State Pane */
.unselected-state {
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  text-align: center;
  padding: 3rem;
}

.unselected-icon-svg {
  margin-bottom: 1rem;
}

.unselected-title {
  margin: 0 0 0.5rem 0;
  font-size: 1.1rem;
  font-weight: 700;
  color: #475569;
}

.unselected-desc {
  max-width: 380px;
  font-size: 0.875rem;
  line-height: 1.5;
  margin: 0;
}
</style>
