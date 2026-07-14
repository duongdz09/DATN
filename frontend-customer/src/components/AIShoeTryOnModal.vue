<template>
  <transition name="fade">
    <div v-if="modelValue" class="ai-modal-overlay">
      <div class="ai-modal-container">
        <!-- Close Button -->
        <button @click="closeModal" class="ai-close-btn" :disabled="loading">&times;</button>

        <!-- Modal Header -->
        <div class="ai-modal-header">
          <h2 class="ai-title">✨ THỬ GIÀY TRÊN MODEL AI</h2>
          <p class="ai-subtitle">Ướm thử đôi giày lên các góc chụp người mẫu thực tế bằng công nghệ AI sinh ảnh</p>
        </div>

        <!-- Scanning Overlay -->
        <div v-if="loading" class="ai-scanning-overlay">
          <div class="radar-scan-line"></div>
          <div class="scan-box">
            <div class="scan-spinner"></div>
            <h3 class="scan-status-title">🤖 AI Stylist đang làm việc...</h3>
            <p class="scan-status-text">{{ currentScanMessage }}</p>
          </div>
        </div>

        <!-- Result View -->
        <div v-else-if="resultImage" class="ai-result-view">
          <div class="result-layout">
            <div class="result-image-wrapper">
              <!-- If mock result, render overlay composition -->
              <template v-if="isMockResult && activeResult">
                <div class="mock-tryon-container">
                  <img :src="activeResult.modelPoseImageUrl" alt="Model Pose" class="mock-pose-bg" />
                  <!-- Left Shoe -->
                  <img 
                    :src="activeResult.transparentShoeImageUrl || activeResult.shoeImageUrl" 
                    class="mock-shoe-overlay left-shoe" 
                    :style="leftShoeStyle"
                    @mousedown="startDrag($event, 'left')"
                    @touchstart="startDrag($event, 'left')"
                  />
                  <!-- Right Shoe -->
                  <img 
                    :src="activeResult.transparentShoeImageUrl || activeResult.shoeImageUrl" 
                    class="mock-shoe-overlay right-shoe" 
                    :style="rightShoeStyle"
                    @mousedown="startDrag($event, 'right')"
                    @touchstart="startDrag($event, 'right')"
                  />
                </div>
              </template>
              <!-- If real AI result, render directly -->
              <template v-else-if="activeResult">
                <img :src="activeResult.resultImage" alt="Kết quả thử giày AI" class="result-img" />
              </template>
              <div class="result-success-badge">✓ {{ isMockResult ? 'Tổng hợp giả lập' : 'AI Rendered' }}</div>
            </div>
            
            <div class="result-info-panel">
              <!-- Results Gallery -->
              <div class="results-gallery-container">
                <h4 class="gallery-title">📂 KẾT QUẢ THỬ ĐỒ ({{ tryOnResults.length }} ảnh)</h4>
                <div class="results-gallery-grid">
                  <div 
                    v-for="(res, idx) in tryOnResults" 
                    :key="idx"
                    class="gallery-thumb-card"
                    :class="{ active: activeResultIndex === idx }"
                    @click="setActiveResult(idx)"
                  >
                    <div class="gallery-thumb-wrapper">
                      <img :src="res.modelPoseImageUrl" class="gallery-thumb-bg" />
                      <img :src="res.transparentShoeImageUrl || res.shoeImageUrl" class="gallery-thumb-shoe" />
                    </div>
                    <div class="gallery-thumb-info">
                      <span>Mẫu {{ idx + 1 }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <h3 class="panel-title">🔧 CĂN CHỈNH CHI TIẾT (MẪU {{ activeResultIndex + 1 }})</h3>
              <p class="panel-desc">Kéo trực tiếp chiếc giày trên hình hoặc dùng các thanh trượt bên dưới để ướm giày vừa vặn.</p>

              <!-- Target Foot Selector -->
              <div class="editor-row">
                <label>Bàn chân cần chỉnh:</label>
                <div class="foot-selector-btns">
                  <button 
                    class="foot-btn" 
                    :class="{ active: selectedFoot === 'left' }" 
                    @click="selectedFoot = 'left'"
                  >
                    🦶 Chân Trái
                  </button>
                  <button 
                    class="foot-btn" 
                    :class="{ active: selectedFoot === 'right' }" 
                    @click="selectedFoot = 'right'"
                  >
                    🦶 Chân Phải
                  </button>
                </div>
              </div>

              <!-- Controls Sliders -->
              <div class="editor-sliders" v-if="activeFootData">
                <!-- Size / Scale -->
                <div class="slider-item">
                  <div class="slider-label">
                    <span>📏 Kích thước giày:</span>
                    <strong>{{ activeFootData.scale }}x</strong>
                  </div>
                  <input type="range" v-model.number="activeFootData.scale" min="0.5" max="2.0" step="0.05" class="editor-slider" />
                </div>

                <!-- Rotation -->
                <div class="slider-item">
                  <div class="slider-label">
                    <span>🔄 Góc xoay giày:</span>
                    <strong>{{ activeFootData.rotate }}°</strong>
                  </div>
                  <input type="range" v-model.number="activeFootData.rotate" min="-90" max="90" step="1" class="editor-slider" />
                </div>

                <!-- Horizontal Position (X) -->
                <div class="slider-item">
                  <div class="slider-label">
                    <span>↔️ Vị trí Ngang (X):</span>
                    <strong>{{ activeFootData.x }}%</strong>
                  </div>
                  <input type="range" v-model.number="activeFootData.x" min="0" max="100" step="0.5" class="editor-slider" />
                </div>

                <!-- Vertical Position (Y) -->
                <div class="slider-item">
                  <div class="slider-label">
                    <span>↕️ Vị trí Dọc (Y):</span>
                    <strong>{{ activeFootData.y }}%</strong>
                  </div>
                  <input type="range" v-model.number="activeFootData.y" min="0" max="100" step="0.5" class="editor-slider" />
                </div>
              </div>

              <div class="result-actions" style="margin-top: 15px;">
                <button @click="handleDownloadComposite" class="ai-btn-primary">
                  📥 Tải ảnh mẫu này
                </button>
                <button @click="resetTryOn" class="ai-btn-secondary">
                  🔄 Thử dáng khác
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Main Workspace (Selection Mode) -->
        <div v-else class="ai-workspace-layout">
          <!-- Left Panel: Select Shoe Angle -->
          <div class="ai-selection-panel shoe-panel">
            <h3 class="panel-section-title">1. Góc chụp giày đầu vào (Tự động khớp góc):</h3>
            <div class="shoe-gallery-grid">
              <div 
                v-for="(img, idx) in formattedShoeImages" 
                :key="idx"
                class="shoe-gallery-item active"
              >
                <img :src="img" alt="Shoe angle" class="shoe-gallery-img" />
                <span class="check-badge">✓ Input</span>
              </div>
            </div>
          </div>

          <!-- Right Panel: Select Model Pose -->
          <div class="ai-selection-panel model-panel">
            <h3 class="panel-section-title">2. Chọn tư thế người mẫu (Có thể chọn nhiều):</h3>
            
            <!-- Category Tabs -->
            <div class="model-tabs">
              <button 
                v-for="tab in tabs" 
                :key="tab.value"
                class="tab-btn"
                :class="{ active: activeTab === tab.value }"
                @click="activeTab = tab.value"
              >
                {{ tab.label }}
              </button>
            </div>

            <!-- Model Grid -->
            <div class="model-grid">
              <div 
                v-for="model in filteredModels" 
                :key="model.id"
                class="model-card"
                :class="{ active: isModelSelected(model) }"
                @click="toggleModelSelection(model)"
              >
                <div class="model-img-wrapper">
                  <img :src="formatImageUrl(model.duongDanAnh)" :alt="model.tenModel" class="model-card-img" />
                </div>
                <div class="model-card-info">
                  <span class="model-tag">{{ formatCategory(model.danhMuc) }}</span>
                  <span class="model-gender">{{ model.gioiTinh === 'MALE' ? 'Nam' : 'Nữ' }}</span>
                  <h4 class="model-card-title">{{ model.tenModel }}</h4>
                </div>
                <span v-if="isModelSelected(model)" class="check-badge">✓</span>
              </div>
            </div>
          </div>
        </div>

        <!-- Footer Control Bar (Only shown in selection mode) -->
        <div v-if="!loading && !resultImage" class="ai-modal-footer">
          <div class="selected-summary-preview">
            <!-- Selected shoes thumbs -->
            <div class="preview-thumbs-row">
              <div v-for="(img, idx) in formattedShoeImages.slice(0, 3)" :key="idx" class="preview-thumb-box">
                <img :src="img" class="preview-thumb" />
              </div>
              <span v-if="formattedShoeImages.length > 3" class="more-badge">+{{ formattedShoeImages.length - 3 }}</span>
              <div v-if="formattedShoeImages.length === 0" class="preview-thumb-placeholder">👟</div>
            </div>
            <div class="preview-plus">+</div>
            <!-- Selected models thumbs -->
            <div class="preview-thumbs-row">
              <div v-for="(m, idx) in selectedModels.slice(0, 3)" :key="idx" class="preview-thumb-box">
                <img :src="formatImageUrl(m.duongDanAnh)" class="preview-thumb" />
              </div>
              <span v-if="selectedModels.length > 3" class="more-badge">+{{ selectedModels.length - 3 }}</span>
              <div v-if="selectedModels.length === 0" class="preview-thumb-placeholder">👤</div>
            </div>
            <div class="preview-details">
              <strong>Đang cấu hình phối đồ nhóm</strong>
              <span v-if="selectedModels.length > 0">
                Đã chọn {{ selectedModels.length }} dáng người mẫu. Hệ thống tự động khớp góc giày phù hợp cho từng dáng chân.
              </span>
              <span v-else>Vui lòng chọn ít nhất 1 tư thế người mẫu</span>
            </div>
          </div>

          <button 
            @click="handleStartTryOn" 
            class="ai-btn-launch" 
            :disabled="selectedModels.length === 0"
          >
            ⚡ Tạo Ảnh Thử Giày <span class="credit-badge">({{ selectedModels.length * 10 }} Pcoins)</span>
          </button>
        </div>
      </div>
    </div>
  </transition>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue';
import api from '../utils/api';

const props = defineProps({
  modelValue: {
    type: Boolean,
    required: true
  },
  shoeImages: {
    type: Array,
    default: () => []
  }
});

const emit = defineEmits(['update:modelValue']);

// State variables
const models = ref([]);
const activeTab = ref('ALL');
const selectedShoes = ref([]);
const selectedModels = ref([]);
const loading = ref(false);
const resultImage = ref(null);
const isMockResult = ref(false);
const currentScanMessage = ref('Đang nhận diện phom chân...');

// Batch results list
const tryOnResults = ref([]);
const activeResultIndex = ref(0);

const activeResult = computed(() => {
  if (tryOnResults.value.length === 0) return null;
  return tryOnResults.value[activeResultIndex.value];
});

// Interactive drag/drop and fit alignment states
const selectedFoot = ref('left');
const shoeLeft = ref({ x: 32, y: 78, scale: 1.0, rotate: -15 });
const shoeRight = ref({ x: 48, y: 77, scale: 1.0, rotate: 12 });

const activeFootData = computed({
  get() {
    return selectedFoot.value === 'left' ? shoeLeft.value : shoeRight.value;
  },
  set(val) {
    if (selectedFoot.value === 'left') {
      shoeLeft.value = val;
    } else {
      shoeRight.value = val;
    }
  }
});

const leftShoeStyle = computed(() => {
  return {
    left: `${shoeLeft.value.x}%`,
    top: `${shoeLeft.value.y}%`,
    width: `${18 * shoeLeft.value.scale}%`,
    transform: `translate(-50%, -50%) rotate(${shoeLeft.value.rotate}deg)`
  };
});

const rightShoeStyle = computed(() => {
  return {
    left: `${shoeRight.value.x}%`,
    top: `${shoeRight.value.y}%`,
    width: `${18 * shoeRight.value.scale}%`,
    transform: `translate(-50%, -50%) rotate(${shoeRight.value.rotate}deg) scaleX(-1)`
  };
});

// Helper to format image URLs
const formatImageUrl = (img) => {
  if (!img) return '';
  if (img.startsWith('http://') || img.startsWith('https://')) {
    return img;
  }
  const apiBase = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
  return `${apiBase.replace(/\/api$/, '')}/${img.replace(/^\//, '')}`;
};

// Selection handlers
const toggleShoeSelection = (img) => {
  const idx = selectedShoes.value.indexOf(img);
  if (idx > -1) {
    if (selectedShoes.value.length > 1) {
      selectedShoes.value.splice(idx, 1);
    }
  } else {
    selectedShoes.value.push(img);
  }
};

const isModelSelected = (model) => {
  return selectedModels.value.some(m => m.id === model.id);
};

const toggleModelSelection = (model) => {
  const idx = selectedModels.value.findIndex(m => m.id === model.id);
  if (idx > -1) {
    if (selectedModels.value.length > 1) {
      selectedModels.value.splice(idx, 1);
    }
  } else {
    selectedModels.value.push(model);
  }
};

const setActiveResult = (idx) => {
  if (activeResult.value) {
    activeResult.value.shoeLeft = { ...shoeLeft.value };
    activeResult.value.shoeRight = { ...shoeRight.value };
  }
  activeResultIndex.value = idx;
  const newActive = tryOnResults.value[idx];
  shoeLeft.value = { ...newActive.shoeLeft };
  shoeRight.value = { ...newActive.shoeRight };
};

// Drag and drop logic
const isDragging = ref(false);
const dragFoot = ref(null);
let startX = 0;
let startY = 0;
let initialX = 0;
let initialY = 0;
let containerRect = null;

const startDrag = (event, foot) => {
  selectedFoot.value = foot;
  isDragging.value = true;
  dragFoot.value = foot;

  const target = foot === 'left' ? shoeLeft.value : shoeRight.value;
  initialX = target.x;
  initialY = target.y;

  const clientX = event.touches ? event.touches[0].clientX : event.clientX;
  const clientY = event.touches ? event.touches[0].clientY : event.clientY;
  startX = clientX;
  startY = clientY;

  const wrapper = event.target.closest('.result-image-wrapper');
  if (wrapper) {
    containerRect = wrapper.getBoundingClientRect();
  }

  window.addEventListener('mousemove', onDrag);
  window.addEventListener('touchmove', onDrag, { passive: false });
  window.addEventListener('mouseup', endDrag);
  window.addEventListener('touchend', endDrag);
};

const onDrag = (event) => {
  if (!isDragging.value || !containerRect) return;
  if (event.cancelable) event.preventDefault();

  const clientX = event.touches ? event.touches[0].clientX : event.clientX;
  const clientY = event.touches ? event.touches[0].clientY : event.clientY;

  const deltaX = clientX - startX;
  const deltaY = clientY - startY;

  const percentageX = (deltaX / containerRect.width) * 100;
  const percentageY = (deltaY / containerRect.height) * 100;

  const target = dragFoot.value === 'left' ? shoeLeft.value : shoeRight.value;
  target.x = Math.max(0, Math.min(100, parseFloat((initialX + percentageX).toFixed(1))));
  target.y = Math.max(0, Math.min(100, parseFloat((initialY + percentageY).toFixed(1))));
};

const endDrag = () => {
  isDragging.value = false;
  dragFoot.value = null;
  window.removeEventListener('mousemove', onDrag);
  window.removeEventListener('touchmove', onDrag);
  window.removeEventListener('mouseup', endDrag);
  window.removeEventListener('touchend', endDrag);
};

// Canvas drawing and download
const handleDownloadComposite = () => {
  if (!activeResult.value) return;

  const canvas = document.createElement('canvas');
  const ctx = canvas.getContext('2d');
  
  const bgImg = new Image();
  const shoeImg = new Image();
  
  bgImg.crossOrigin = 'anonymous';
  shoeImg.crossOrigin = 'anonymous';
  
  bgImg.src = activeResult.value.modelPoseImageUrl;
  bgImg.onload = () => {
    canvas.width = bgImg.naturalWidth || 800;
    canvas.height = bgImg.naturalHeight || 800;
    
    ctx.drawImage(bgImg, 0, 0, canvas.width, canvas.height);
    
    shoeImg.src = activeResult.value.transparentShoeImageUrl || activeResult.value.shoeImageUrl;
    shoeImg.onload = () => {
      drawShoeOnCanvas(ctx, shoeImg, shoeLeft.value, false, canvas.width, canvas.height);
      drawShoeOnCanvas(ctx, shoeImg, shoeRight.value, true, canvas.width, canvas.height);
      
      const link = document.createElement('a');
      link.download = `try-on-${activeResult.value.modelName.replace(/\s+/g, '-')}.png`;
      link.href = canvas.toDataURL('image/png');
      link.click();
    };
  };
};

const drawShoeOnCanvas = (ctx, img, data, isMirrored, canvasWidth, canvasHeight) => {
  ctx.save();
  
  const pxX = (data.x / 100) * canvasWidth;
  const pxY = (data.y / 100) * canvasHeight;
  
  const pxWidth = (18 * data.scale / 100) * canvasWidth;
  const pxHeight = pxWidth * (img.naturalHeight / img.naturalWidth || 1);
  
  ctx.translate(pxX, pxY);
  ctx.rotate((data.rotate * Math.PI) / 180);
  
  if (isMirrored) {
    ctx.scale(-1, 1);
  }
  
  ctx.drawImage(img, -pxWidth / 2, -pxHeight / 2, pxWidth, pxHeight);
  
  ctx.restore();
};

const getDefaultCoordinates = (poseUrl) => {
  if (poseUrl.includes('photo-1509631179647-0177331693ae')) {
    return {
      left: { x: 31, y: 78, scale: 1.1, rotate: -25 },
      right: { x: 47, y: 76, scale: 1.1, rotate: 15 }
    };
  } else if (poseUrl.includes('photo-1479064555552-3ef4979f8908')) {
    return {
      left: { x: 35, y: 74, scale: 0.9, rotate: -10 },
      right: { x: 49, y: 74, scale: 0.9, rotate: 10 }
    };
  } else if (poseUrl.includes('photo-1503342217505-b0a15ec3261c')) {
    return {
      left: { x: 28, y: 82, scale: 1.0, rotate: -15 },
      right: { x: 54, y: 81, scale: 1.0, rotate: 15 }
    };
  } else if (poseUrl.includes('photo-1512436991641-6745cdb1723f')) {
    return {
      left: { x: 35, y: 82, scale: 0.85, rotate: -5 },
      right: { x: 50, y: 82, scale: 0.85, rotate: 5 }
    };
  }
  return {
    left: { x: 32, y: 78, scale: 1.0, rotate: -15 },
    right: { x: 48, y: 77, scale: 1.0, rotate: 12 }
  };
};

const tabs = [
  { label: 'Tất cả', value: 'ALL' },
  { label: 'Cổ thấp (Sneakers)', value: 'LOW_TOP' },
  { label: 'Cổ cao', value: 'HIGH_TOP' },
  { label: 'Xăng-đan', value: 'SANDALS' },
  { label: 'Cao gót', value: 'HIGH_HEELS' }
];

const messages = [
  'Đang nhận diện phom chân...',
  'Đang phân tích cấu trúc đôi giày sản phẩm...',
  'Đang thiết lập hệ thống ánh sáng 3D chân thực...',
  'Đang khử nhiễu và đổ bóng tự nhiên...',
  'Đang tối ưu hóa độ phân giải...'
];

const formattedShoeImages = computed(() => {
  const images = props.shoeImages && props.shoeImages.length > 0
    ? props.shoeImages
    : ['https://images.unsplash.com/photo-1542291026-7eec264c27ff?q=80&w=600'];

  return images.map(img => {
    if (img.startsWith('http://') || img.startsWith('https://')) {
      return img;
    }
    const apiBase = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
    return `${apiBase.replace(/\/api$/, '')}/${img.replace(/^\//, '')}`;
  });
});

const filteredModels = computed(() => {
  if (activeTab.value === 'ALL') {
    return models.value;
  }
  return models.value.filter(m => m.danhMuc === activeTab.value);
});

const fetchModels = async () => {
  try {
    const response = await api.get('/customer/ai-try-on/models');
    models.value = response.data;
    if (models.value.length > 0) {
      selectedModels.value = [models.value[0]];
    }
  } catch (error) {
    console.error('Error fetching model poses:', error);
    models.value = [
      { id: 1, tenModel: 'Model Low-top 01', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/10f6d89416464212a798d1ae3e06c6bf.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 2, tenModel: 'Model Low-top 02', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/14d21ebc8a76479298e82548bd7baf2f.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISHEX' },
      { id: 3, tenModel: 'Model Low-top 03', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/17ef96b0965c419bbbdddb9adf4d899d.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 4, tenModel: 'Model Low-top 04', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/204d2d272ab245eaba598706783a3bd5.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 5, tenModel: 'Model Low-top 05', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/25a1a5a81ea443a4b0d3ce9cc6ece852.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 6, tenModel: 'Model Low-top 06', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/3d2b07c37619497090416046de028233.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 7, tenModel: 'Model Low-top 07', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/43b0e313d3d84bd4b889d1a2e85c263b.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 8, tenModel: 'Model Low-top 08', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/5845e781fd0549978222a4bf47a21261.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 9, tenModel: 'Model Low-top 09', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/7d5c164e27f047bbaa68ad4a746a4677.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 10, tenModel: 'Model Low-top 10', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/8687732ab0a549d8aa3065e8d7f2dd67.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 11, tenModel: 'Model Low-top 11', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/a5d1fcd0e2374b239bc9903f9c45c859.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 12, tenModel: 'Model Low-top 12', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/ad8415419a5f46ea989e2aaacf5c4b38.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 13, tenModel: 'Model Low-top 13', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/b599e76933d94c5c8bf3888d9c0cce52.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 14, tenModel: 'Model Low-top 14', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/b930c57f83de4885a8286ee3ac7710dc.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 15, tenModel: 'Model Low-top 15', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/bc1a32ea1c3a4ba8884be6da2350f720.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 16, tenModel: 'Model Low-top 16', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/c6b4d31339684278837eb29136f00ee8.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 17, tenModel: 'Model Low-top 17', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/ca95ad5fd6e34866a8412d75d0ad5310.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 18, tenModel: 'Model Low-top 18', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/d5b1f02bc3aa426c8383ab3f44dc236f.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 19, tenModel: 'Model Low-top 19', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/e683ec95e135419c8f0e86ed158744ea.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 20, tenModel: 'Model Low-top 20', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/eab8f828e9d44fe499dde628643f1c3c.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 21, tenModel: 'Model Low-top 21', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/f0e245a5cf6840aea7c588a576d5de4d.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 22, tenModel: 'Model Low-top 22', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/f4aa424ba48346f0b4628d18f0cadf98.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 23, tenModel: 'Model Low-top 23', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/f92a407d8d2b4f14847eb05b0e98e799.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 24, tenModel: 'Model Low-top 24', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/fb2087e46fd34d3ca7abdbdc3cded72c.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' },
      { id: 25, tenModel: 'Model Low-top 25', duongDanAnh: '/uploads/images/models_pose/low-top_shoes/fd5a52f3b3e24d9d91336e1585642ebc.avif', danhMuc: 'LOW_TOP', gioiTinh: 'UNISEX' }
    ];
    selectedModels.value = [models.value[0]];
  }
};

const formatCategory = (cat) => {
  switch (cat) {
    case 'LOW_TOP': return 'Cổ thấp';
    case 'HIGH_TOP': return 'Cổ cao';
    case 'SANDALS': return 'Xăng-đan';
    case 'HIGH_HEELS': return 'Cao gót';
    default: return cat;
  }
};

const resetTryOn = () => {
  resultImage.value = null;
  tryOnResults.value = [];
  activeResultIndex.value = 0;
  loading.value = false;
};

const closeModal = () => {
  emit('update:modelValue', false);
  resetTryOn();
};

let scanInterval = null;
const startScanTextAnimation = () => {
  let idx = 0;
  currentScanMessage.value = messages[0];
  scanInterval = setInterval(() => {
    idx = (idx + 1) % messages.length;
    currentScanMessage.value = messages[idx];
  }, 2000);
};

const stopScanTextAnimation = () => {
  if (scanInterval) {
    clearInterval(scanInterval);
    scanInterval = null;
  }
};

const processImageBackground = (imgUrl) => {
  return new Promise((resolve) => {
    const img = new Image();
    img.crossOrigin = 'anonymous';
    // Add cors parameter to bypass cached non-CORS responses
    img.src = imgUrl.includes('?') ? `${imgUrl}&cors=true` : `${imgUrl}?cors=true`;
    img.onload = () => {
      const canvas = document.createElement('canvas');
      const ctx = canvas.getContext('2d');
      canvas.width = img.naturalWidth;
      canvas.height = img.naturalHeight;
      ctx.drawImage(img, 0, 0);
      
      const imgData = ctx.getImageData(0, 0, canvas.width, canvas.height);
      const data = imgData.data;
      const width = canvas.width;
      const height = canvas.height;
      
      // Flood fill queue
      const visited = new Uint8Array(width * height);
      const queue = [];
      
      const isWhite = (r, g, b) => {
        return r > 240 && g > 240 && b > 240;
      };
      
      // Push four corners
      const corners = [
        [0, 0],
        [width - 1, 0],
        [0, height - 1],
        [width - 1, height - 1]
      ];
      
      corners.forEach(([cx, cy]) => {
        const idx = cy * width + cx;
        if (!visited[idx]) {
          const pixelIdx = idx * 4;
          if (isWhite(data[pixelIdx], data[pixelIdx + 1], data[pixelIdx + 2])) {
            queue.push([cx, cy]);
            visited[idx] = 1;
          }
        }
      });
      
      while (queue.length > 0) {
        const [x, y] = queue.shift();
        const idx = y * width + x;
        const pixelIdx = idx * 4;
        
        // Make transparent
        data[pixelIdx + 3] = 0;
        
        // Check 4 neighbors
        const neighbors = [
          [x + 1, y],
          [x - 1, y],
          [x, y + 1],
          [x, y - 1]
        ];
        
        for (const [nx, ny] of neighbors) {
          if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
            const nIdx = ny * width + nx;
            if (!visited[nIdx]) {
              const npIdx = nIdx * 4;
              if (isWhite(data[npIdx], data[npIdx + 1], data[npIdx + 2])) {
                queue.push([nx, ny]);
                visited[nIdx] = 1;
              }
            }
          }
        }
      }
      
      ctx.putImageData(imgData, 0, 0);
      resolve(canvas.toDataURL('image/png'));
    };
    img.onerror = () => {
      resolve(imgUrl);
    };
  });
};

const findBestShoeImage = (model) => {
  const images = formattedShoeImages.value;
  if (!images || images.length === 0) {
    return 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?q=80&w=600';
  }
  if (images.length === 1) {
    return images[0];
  }

  // Model pose foot angles map
  // Some poses show side profile, others show front/diagonal profiles.
  // We decice if it's a SIDE or FRONT view based on the model ID.
  const isSide = model.id % 2 === 0;

  if (isSide) {
    // Try to find image with "-2" (standard side view in Biti's naming)
    const sideImg = images.find(img => img.toLowerCase().includes('-2') || img.toLowerCase().includes('xam-2') || img.toLowerCase().includes('trang-2'));
    if (sideImg) return sideImg;
    // Fallback to index 1 (usually first detailed single shoe view)
    return images[1] || images[0];
  } else {
    // Try to find image with "-6" or "-3" (diagonal/front-side view in Biti's naming)
    const frontImg = images.find(img => img.toLowerCase().includes('-6') || img.toLowerCase().includes('-3') || img.toLowerCase().includes('xam-6') || img.toLowerCase().includes('trang-6'));
    if (frontImg) return frontImg;
    // Fallback to index 2 or 1
    return images[2] || images[1] || images[0];
  }
};

const handleStartTryOn = async () => {
  if (selectedModels.value.length === 0) return;

  loading.value = true;
  isMockResult.value = false;
  startScanTextAnimation();

  // Create list of combinations - automatically matching shoe images to model poses
  const combos = [];
  selectedModels.value.forEach(model => {
    const matchedShoeUrl = findBestShoeImage(model);
    const formattedPoseUrl = formatImageUrl(model.duongDanAnh);
    const defaults = getDefaultCoordinates(formattedPoseUrl);
    combos.push({
      shoeImageUrl: matchedShoeUrl,
      modelPoseImageUrl: formattedPoseUrl,
      modelName: model.tenModel,
      modelId: model.id,
      shoeLeft: { ...defaults.left },
      shoeRight: { ...defaults.right },
      resultImage: null,
      isMock: false
    });
  });

  try {
    const promises = combos.map(async (combo) => {
      try {
        const response = await api.post('/customer/ai-try-on/generate', {
          shoeImageUrl: combo.shoeImageUrl,
          modelPoseImageUrl: combo.modelPoseImageUrl
        });
        return {
          ...combo,
          predictionId: response.data.predictionId,
          status: 'pending'
        };
      } catch (err) {
        return {
          ...combo,
          predictionId: `mock-${Math.random().toString(36).substr(2, 9)}`,
          status: 'succeeded',
          resultImage: combo.shoeImageUrl,
          isMock: true
        };
      }
    });

    const results = await Promise.all(promises);
    const allMock = results.every(r => r.isMock);
    
    if (allMock) {
      setTimeout(async () => {
        const processedResults = await Promise.all(results.map(async (item) => {
          try {
            const transparentUrl = await processImageBackground(item.shoeImageUrl);
            return {
              ...item,
              transparentShoeImageUrl: transparentUrl
            };
          } catch (e) {
            console.error('Error processing background for shoe:', item.shoeImageUrl, e);
            return item;
          }
        }));

        tryOnResults.value = processedResults;
        isMockResult.value = true;
        activeResultIndex.value = 0;
        shoeLeft.value = { ...processedResults[0].shoeLeft };
        shoeRight.value = { ...processedResults[0].shoeRight };
        resultImage.value = processedResults[0].resultImage;
        loading.value = false;
        stopScanTextAnimation();
      }, 5000);
    } else {
      pollResultsBatch(results);
    }
  } catch (error) {
    console.error('Error starting try on:', error);
    loading.value = false;
    stopScanTextAnimation();
  }
};

const pollResultsBatch = (resultsList) => {
  const checkInterval = setInterval(async () => {
    try {
      let allFinished = true;
      for (let i = 0; i < resultsList.length; i++) {
        const item = resultsList[i];
        if (item.status === 'pending') {
          allFinished = false;
          try {
            const response = await api.get(`/customer/ai-try-on/status/${item.predictionId}`);
            if (response.data.status === 'succeeded') {
              item.status = 'succeeded';
              item.resultImage = response.data.outputImageUrl;
              item.isMock = item.predictionId.startsWith('mock-');
            } else if (response.data.status === 'failed') {
              item.status = 'failed';
              item.resultImage = item.shoeImageUrl;
              item.isMock = true;
            }
          } catch (err) {
            console.error('Error polling status for item:', item.predictionId, err);
          }
        }
      }
      
      if (allFinished) {
        clearInterval(checkInterval);
        
        // Process background transparency in parallel for all results
        const processedResults = await Promise.all(resultsList.map(async (item) => {
          try {
            const transparentUrl = await processImageBackground(item.shoeImageUrl);
            return {
              ...item,
              transparentShoeImageUrl: transparentUrl
            };
          } catch (e) {
            console.error('Error processing background for shoe:', item.shoeImageUrl, e);
            return item;
          }
        }));

        tryOnResults.value = processedResults;
        isMockResult.value = processedResults.some(r => r.isMock);
        activeResultIndex.value = 0;
        shoeLeft.value = { ...processedResults[0].shoeLeft };
        shoeRight.value = { ...processedResults[0].shoeRight };
        resultImage.value = processedResults[0].resultImage || processedResults[0].shoeImageUrl;
        loading.value = false;
        stopScanTextAnimation();
      }
    } catch (error) {
      console.error('Error in batch polling:', error);
      clearInterval(checkInterval);
      loading.value = false;
      stopScanTextAnimation();
    }
  }, 2000);
};

// Listeners
watch(() => props.modelValue, (newVal) => {
  if (newVal) {
    fetchModels();
    if (formattedShoeImages.value.length > 0) {
      selectedShoes.value = [formattedShoeImages.value[0]];
    }
  }
});

onMounted(() => {
  if (props.modelValue) {
    fetchModels();
  }
});
</script>

<style scoped>
/* Glassmorphism Styling for AI Try-On Modal */
.fade-enter-active, .fade-leave-active {
  transition: opacity 0.35s ease;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}

.ai-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(10, 15, 30, 0.75);
  backdrop-filter: blur(12px);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 99999;
  padding: 20px;
}

.ai-modal-container {
  width: 100%;
  max-width: 1100px;
  height: 80vh;
  min-height: 550px;
  background: rgba(17, 24, 39, 0.9);
  border: 1px solid rgba(59, 130, 246, 0.3);
  box-shadow: 0 15px 40px rgba(0, 0, 0, 0.6), 0 0 15px rgba(59, 130, 246, 0.2);
  border-radius: 20px;
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
  color: #f3f4f6;
  font-family: 'Inter', sans-serif;
}

.ai-close-btn {
  position: absolute;
  top: 15px;
  right: 20px;
  background: transparent;
  border: none;
  font-size: 28px;
  color: rgba(156, 163, 175, 0.8);
  cursor: pointer;
  transition: color 0.2s;
  z-index: 10;
}
.ai-close-btn:hover {
  color: #ef4444;
}

.ai-modal-header {
  padding: 20px 30px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}
.ai-title {
  font-size: 20px;
  font-weight: 800;
  letter-spacing: 1px;
  background: linear-gradient(90deg, #3b82f6, #60a5fa, #10b981);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin: 0 0 4px 0;
}
.ai-subtitle {
  font-size: 13px;
  color: #9ca3af;
  margin: 0;
}

.ai-workspace-layout {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.ai-selection-panel {
  flex: 1;
  padding: 20px 30px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}
.shoe-panel {
  border-right: 1px solid rgba(255, 255, 255, 0.08);
  max-width: 350px;
}
.panel-section-title {
  font-size: 15px;
  font-weight: 700;
  margin-top: 0;
  margin-bottom: 15px;
  color: #3b82f6;
}

.shoe-gallery-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}
.shoe-gallery-item {
  aspect-ratio: 1;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.shoe-gallery-item:hover {
  transform: translateY(-2px);
  border-color: rgba(59, 130, 246, 0.5);
  background: rgba(255, 255, 255, 0.05);
}
.shoe-gallery-item.active {
  border-color: #3b82f6;
  box-shadow: 0 0 10px rgba(59, 130, 246, 0.3);
  background: rgba(59, 130, 246, 0.05);
}
.shoe-gallery-img {
  width: 100%;
  height: 100%;
  object-fit: contain;
  padding: 8px;
}

.check-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background: #3b82f6;
  color: white;
  width: 20px;
  height: 20px;
  font-size: 12px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  font-weight: bold;
  box-shadow: 0 2px 4px rgba(0,0,0,0.3);
}

/* Right Panel Poses */
.model-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 15px;
  flex-wrap: wrap;
}
.tab-btn {
  padding: 6px 12px;
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  background: rgba(255, 255, 255, 0.03);
  color: #d1d5db;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}
.tab-btn:hover {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255,255,255,0.2);
}
.tab-btn.active {
  background: #3b82f6;
  color: white;
  border-color: #3b82f6;
}

.model-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}
.model-card {
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  flex-direction: column;
}
.model-card:hover {
  transform: translateY(-2px);
  border-color: rgba(16, 185, 129, 0.4);
  background: rgba(255, 255, 255, 0.04);
}
.model-card.active {
  border-color: #10b981;
  box-shadow: 0 0 10px rgba(16, 185, 129, 0.25);
  background: rgba(16, 185, 129, 0.03);
}
.model-img-wrapper {
  aspect-ratio: 1.1;
  background: #0f172a;
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
}
.model-card-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}
.model-card:hover .model-card-img {
  transform: scale(1.05);
}
.model-card-info {
  padding: 10px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.model-tag {
  font-size: 10px;
  font-weight: 600;
  text-transform: uppercase;
  color: #60a5fa;
}
.model-gender {
  font-size: 10px;
  color: #9ca3af;
  position: absolute;
  top: 10px;
  left: 10px;
  background: rgba(0,0,0,0.6);
  padding: 2px 6px;
  border-radius: 4px;
}
.model-card-title {
  font-size: 12px;
  font-weight: 600;
  margin: 0;
  color: #e5e7eb;
  line-height: 1.4;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* Radar Scan Scanning Overlay */
.ai-scanning-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(15, 23, 42, 0.95);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 100;
}
.radar-scan-line {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, transparent, rgba(59, 130, 246, 0.8), transparent);
  box-shadow: 0 0 12px #3b82f6;
  animation: scan 2.5s infinite linear;
}
@keyframes scan {
  0% { top: 0%; }
  50% { top: 100%; }
  100% { top: 0%; }
}
.scan-box {
  text-align: center;
  max-width: 400px;
}
.scan-spinner {
  width: 60px;
  height: 60px;
  border: 4px solid rgba(59, 130, 246, 0.1);
  border-left-color: #3b82f6;
  border-radius: 50%;
  margin: 0 auto 20px auto;
  animation: spin 1.2s infinite linear;
}
@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
.scan-status-title {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 8px;
  color: #3b82f6;
}
.scan-status-text {
  font-size: 13px;
  color: #9ca3af;
  margin: 0;
}

/* Result View */
.ai-result-view {
  flex: 1;
  padding: 20px 30px;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow-y: auto;
  overflow-x: hidden;
}
.result-layout {
  display: flex;
  gap: 30px;
  max-width: 1000px;
  width: 100%;
  box-sizing: border-box;
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 18px;
  padding: 24px;
  min-width: 0;
}
.result-image-wrapper {
  flex: 1.2;
  min-width: 320px;
  aspect-ratio: 1.1;
  background: #0b0f19;
  border-radius: 12px;
  overflow: hidden;
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  border: 1px solid rgba(59, 130, 246, 0.2);
}
.result-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.result-success-badge {
  position: absolute;
  bottom: 12px;
  right: 12px;
  background: rgba(16, 185, 129, 0.95);
  color: white;
  padding: 4px 10px;
  font-size: 10px;
  font-weight: 700;
  border-radius: 20px;
  box-shadow: 0 2px 5px rgba(0,0,0,0.3);
}
.result-info-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-width: 0;
}
.result-info-panel h3 {
  font-size: 22px;
  font-weight: 800;
  margin-top: 0;
  margin-bottom: 12px;
  background: linear-gradient(90deg, #10b981, #34d399);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
.result-info-panel p {
  color: #9ca3af;
  font-size: 14px;
  line-height: 1.6;
  margin-top: 0;
  margin-bottom: 24px;
}
.result-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* Buttons Styling */
.ai-btn-primary {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 12px 20px;
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  color: white;
  font-weight: 600;
  border-radius: 10px;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
  text-decoration: none;
  font-size: 14px;
  text-align: center;
}
.ai-btn-primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 5px 15px rgba(59, 130, 246, 0.4);
}
.ai-btn-secondary {
  padding: 12px 20px;
  background: rgba(255, 255, 255, 0.05);
  color: #e5e7eb;
  font-weight: 600;
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
}
.ai-btn-secondary:hover {
  background: rgba(255, 255, 255, 0.08);
}

/* Footer control bar */
.ai-modal-footer {
  padding: 15px 30px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: rgba(10, 15, 30, 0.4);
}
.selected-summary-preview {
  display: flex;
  align-items: center;
  gap: 10px;
}
.preview-thumb-box {
  width: 44px;
  height: 44px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.1);
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
}
.preview-thumb {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.preview-thumb-placeholder {
  font-size: 16px;
  opacity: 0.4;
}
.preview-plus {
  font-size: 16px;
  color: #6b7280;
  font-weight: bold;
}
.preview-details {
  display: flex;
  flex-direction: column;
}
.preview-details strong {
  font-size: 11px;
  text-transform: uppercase;
  color: #3b82f6;
  letter-spacing: 0.5px;
}
.preview-details span {
  font-size: 13px;
  color: #e5e7eb;
}

.ai-btn-launch {
  padding: 12px 24px;
  background: linear-gradient(135deg, #10b981, #059669);
  color: white;
  border: none;
  border-radius: 10px;
  font-weight: 700;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 10px rgba(16, 185, 129, 0.2);
}
.ai-btn-launch:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 6px 15px rgba(16, 185, 129, 0.4);
}
.ai-btn-launch:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background: #4b5563;
  box-shadow: none;
}
.credit-badge {
  font-size: 11px;
  opacity: 0.85;
  margin-left: 4px;
  background: rgba(0,0,0,0.25);
  padding: 2px 6px;
  border-radius: 4px;
}

/* Mock tryon composition overlay styles */
.mock-tryon-container {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #0f172a;
}
.mock-pose-bg {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.mock-shoe-overlay {
  position: absolute;
  pointer-events: auto;
  cursor: move;
  filter: drop-shadow(0 4px 6px rgba(0, 0, 0, 0.35));
  transform-origin: center center;
  transition: box-shadow 0.15s;
}

/* Fitting Editor Styling */
.panel-title {
  font-size: 15px;
  font-weight: 800;
  color: #3b82f6;
  margin-top: 0;
  margin-bottom: 8px;
}
.panel-desc {
  font-size: 12px;
  color: #9ca3af;
  margin-top: 0;
  margin-bottom: 18px;
  line-height: 1.5;
}
.editor-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 15px;
  font-size: 13px;
}
.foot-selector-btns {
  display: flex;
  gap: 8px;
}
.foot-btn {
  padding: 6px 12px;
  border-radius: 6px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  background: rgba(255, 255, 255, 0.03);
  color: #d1d5db;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}
.foot-btn:hover {
  background: rgba(255, 255, 255, 0.08);
}
.foot-btn.active {
  background: #3b82f6;
  color: white;
  border-color: #3b82f6;
}
.editor-sliders {
  display: flex;
  flex-direction: column;
  gap: 12px;
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.04);
  padding: 12px;
  border-radius: 10px;
}
.slider-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.slider-label {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
}
.slider-label span {
  color: #9ca3af;
}
.slider-label strong {
  color: #60a5fa;
}
.editor-slider {
  width: 100%;
  height: 4px;
  border-radius: 2px;
  background: rgba(255, 255, 255, 0.1);
  outline: none;
}
.editor-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #3b82f6;
  cursor: pointer;
}

/* Multi-selection footer styles */
.preview-thumbs-row {
  display: flex;
  gap: 6px;
  align-items: center;
}
.more-badge {
  font-size: 11px;
  background: rgba(255,255,255,0.15);
  padding: 2px 6px;
  border-radius: 4px;
  color: #d1d5db;
  font-weight: 700;
}

/* Results Gallery styles */
.results-gallery-container {
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  padding-bottom: 12px;
  margin-bottom: 12px;
}
.gallery-title {
  font-size: 13px;
  font-weight: 700;
  color: #3b82f6;
  margin: 0 0 8px 0;
}
.results-gallery-grid {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 6px;
}
.gallery-thumb-card {
  flex: 0 0 75px;
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 6px;
  padding: 4px;
  cursor: pointer;
  text-align: center;
  transition: all 0.2s;
}
.gallery-thumb-card:hover {
  background: rgba(255, 255, 255, 0.06);
}
.gallery-thumb-card.active {
  border-color: #3b82f6;
  background: rgba(59, 130, 246, 0.1);
}
.gallery-thumb-wrapper {
  position: relative;
  width: 100%;
  height: 55px;
  border-radius: 4px;
  overflow: hidden;
  background: #0f172a;
}
.gallery-thumb-bg {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.gallery-thumb-shoe {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 50%;
}
.gallery-thumb-info {
  font-size: 10px;
  margin-top: 3px;
  color: #9ca3af;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
