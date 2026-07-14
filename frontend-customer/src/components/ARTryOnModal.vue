<template>
  <transition name="fade">
    <div v-if="modelValue" class="ar-tryon-overlay">
      <!-- 1. DESKTOP QR HANDOFF INTERFACE -->
      <div v-if="!showCameraView && !isMobile" class="ar-desktop-card">
        <button @click="closeModal" class="ar-close-btn-desktop">×</button>
        
        <div class="ar-desktop-layout">
          <!-- Left side: QR Code -->
          <div class="ar-qr-section">
            <h3 class="ar-desktop-title">📸 Thử Giày Ảo Thời Gian Thực</h3>
            <p class="ar-desktop-desc">
              Quét mã QR dưới đây bằng điện thoại của bạn để bật Camera và ướm giày lên chân bạn theo thời gian thực!
            </p>
            
            <div class="qr-code-wrapper">
              <div class="qr-scan-line"></div>
              <img :src="qrCodeImageSrc" alt="Mã QR AR Try-On" class="qr-code-image" />
            </div>
            
            <div class="ip-config-container">
              <label class="ip-label">Cấu hình IP mạng nội bộ (Wi-Fi):</label>
              <div class="ip-input-row">
                <input 
                  type="text" 
                  v-model="computerIp" 
                  placeholder="Nhập IP máy tính (Ví dụ: 192.168.1.7)" 
                  class="ip-input-field" 
                />
                <button @click="saveIp" class="ip-save-btn">Lưu</button>
              </div>
              <small class="ip-help">
                *Đảm bảo điện thoại và máy tính kết nối cùng một mạng Wi-Fi. Tìm IP máy tính của bạn bằng lệnh <code>ipconfig</code> trong cmd.
              </small>
            </div>
          </div>
          
          <!-- Right side: Instructions & Fallback -->
          <div class="ar-instructions-section">
            <h4>Hướng Dẫn Trải Nghiệm 🚀</h4>
            <ul class="ar-steps">
              <li>
                <span class="step-num">1</span>
                <div>
                  <strong>Kết nối Wi-Fi:</strong>
                  <p>Kết nối điện thoại của bạn vào cùng mạng Wi-Fi của máy tính đang chạy server này.</p>
                </div>
              </li>
              <li>
                <span class="step-num">2</span>
                <div>
                  <strong>Quét mã QR:</strong>
                  <p>Dùng camera của điện thoại quét mã QR bên cạnh để mở trang web trên điện thoại.</p>
                </div>
              </li>
              <li>
                <span class="step-num">3</span>
                <div>
                  <strong>Trải nghiệm camera AR:</strong>
                  <p>Bấm chọn nút "Thử Giày Ảo" trên điện thoại để bắt đầu tự động quét chân và ướm giày ảo.</p>
                </div>
              </li>
            </ul>

            <div class="ar-desktop-fallback">
              <span class="divider-text">Hoặc trải nghiệm trực tiếp</span>
              <button @click="activateCameraFallback" class="btn-activate-webcam">
                🖥️ Thử trên máy tính (Webcam / Tải Video chân)
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- 2. MOBILE / WEBCAM LIVE CAMERA & VIDEO TRY-ON INTERFACE -->
      <div v-else class="ar-camera-container">
        <!-- Close Camera View Button -->
        <button @click="handleBackOrClose" class="ar-back-btn">
          {{ isMobile ? '✕ Đóng' : '← Quay lại' }}
        </button>

        <!-- Toggle Split Screen AR Comparison -->
        <button @click="toggleSplitArMode" :class="['ar-split-toggle-btn', { active: isSplitArMode }]">
          {{ isSplitArMode ? '👤 Xem đơn' : '👥 So sánh 2 giày' }}
        </button>

        <!-- Quick Cart Add Button -->
        <button @click="handleQuickAddToCart" class="ar-quick-cart-btn" :disabled="isAddingToCart">
          {{ isAddingToCart ? 'Đang thêm...' : '🛒 Mua nhanh' }}
        </button>

        <!-- Camera / Video Viewport -->
        <div :class="['ar-viewport', { 'split-view-ar': isSplitArMode }]" ref="viewportContainer">
          
          <!-- SINGLE VIEWPORT MODE -->
          <template v-if="!isSplitArMode">
            <!-- Video background uploader mode -->
            <video 
              v-if="uploadedVideoUrl"
              ref="uploadedVideoElement" 
              :src="uploadedVideoUrl" 
              autoplay 
              loop 
              muted 
              playsinline 
              class="ar-video-feed"
            ></video>
            
            <!-- Live Camera stream mode -->
            <video 
              v-else
              ref="videoElement" 
              autoplay 
              playsinline 
              muted 
              class="ar-video-feed"
              :class="{ 'video-error': cameraError }"
            ></video>

            <!-- Guide Foot Stencil Outline -->
            <div v-if="!cameraError && !isScanning && !showAiScannerModal" class="ar-foot-stencil-overlay">
              <div class="foot-stencil-outline">👣</div>
              <span class="stencil-text">Đặt bàn chân khớp vào viền để hiệu chỉnh</span>
            </div>

            <!-- Drag container L -->
            <div 
              v-if="!isScanning && !showAiScannerModal"
              class="ar-shoe-drag-container"
              @mousedown="handleStart"
              @mousemove="handleMove"
              @mouseup="handleEnd"
              @mouseleave="handleEnd"
              @touchstart="handleStart"
              @touchmove="handleMove"
              @touchend="handleEnd"
            >
              <div class="floating-shoe-wrapper" :style="shoeTransformStyle">
                <img 
                  v-if="tryOnMode !== 'BOTH'"
                  :src="currentShoeImageA" 
                  alt="Giày Thử Ảo" 
                  class="floating-shoe-ar" 
                  :class="{ 'mirrored': isFlipped }"
                />
                <div v-else class="double-shoes-ar-row">
                  <img :src="currentShoeImageA" alt="Giày Trái" class="floating-shoe-ar left-foot-ar" />
                  <img :src="currentShoeImageA" alt="Giày Phải" class="floating-shoe-ar right-foot-ar mirrored" />
                </div>
              </div>
            </div>
          </template>

          <!-- SPLIT VIEWPORT COMPARISON MODE -->
          <template v-else>
            <!-- Panel Left (Model A) -->
            <div class="ar-split-panel" :class="{ active: activePanel === 'L' }" @click="activePanel = 'L'">
              <div class="panel-tag">Giày A (Trái)</div>
              
              <video v-if="uploadedVideoUrl" :src="uploadedVideoUrl" autoplay loop muted playsinline class="ar-video-feed"></video>
              <video v-else ref="videoElementL" autoplay playsinline muted class="ar-video-feed"></video>

              <div class="ar-shoe-drag-container"
                @mousedown="handleStart" @mousemove="handleMove" @mouseup="handleEnd" @mouseleave="handleEnd"
                @touchstart="handleStart" @touchmove="handleMove" @touchend="handleEnd"
              >
                <div class="floating-shoe-wrapper" :style="shoeTransformStyle">
                  <img :src="currentShoeImageA" alt="Giày A" class="floating-shoe-ar" :class="{ 'mirrored': isFlipped }" />
                </div>
              </div>
            </div>

            <!-- Panel Right (Model B) -->
            <div class="ar-split-panel" :class="{ active: activePanel === 'R' }" @click="activePanel = 'R'">
              <div class="panel-tag">Giày B (Phải)</div>
              
              <video v-if="uploadedVideoUrl" :src="uploadedVideoUrl" autoplay loop muted playsinline class="ar-video-feed"></video>
              <video v-else ref="videoElementR" autoplay playsinline muted class="ar-video-feed"></video>

              <div class="ar-shoe-drag-container"
                @mousedown="handleStart" @mousemove="handleMove" @mouseup="handleEnd" @mouseleave="handleEnd"
                @touchstart="handleStart" @touchmove="handleMove" @touchend="handleEnd"
              >
                <div class="floating-shoe-wrapper" :style="shoeTransformStyle">
                  <img :src="currentShoeImageB" alt="Giày B" class="floating-shoe-ar" :class="{ 'mirrored': isFlipped }" />
                </div>
              </div>
            </div>
          </template>

          <!-- AI Scanning Pulse Overlay -->
          <div v-if="isScanning" class="ar-scan-overlay">
            <div class="laser-scanner-line"></div>
            <div class="scan-processing-box">
              <div class="scan-spinner"></div>
              <p class="scan-text">{{ scanProgressText }}</p>
            </div>
          </div>

          <!-- Camera Error / Fallback Panel -->
          <div v-if="cameraError && !uploadedVideoUrl" class="ar-camera-error-panel">
            <span class="error-icon">⚠️</span>
            <p>{{ cameraError }}</p>
            <button @click="startCamera" class="btn-retry-camera">Mở lại camera</button>
            <button @click="triggerVideoUpload" class="btn-use-upload">
              🎞️ Tải video chân của bạn lên
            </button>
          </div>
        </div>

        <!-- Snapshot Flash Effect -->
        <div v-if="flashActive" class="ar-flash-overlay"></div>

        <!-- AI Size Scanner Modal Overlay -->
        <div v-if="showAiScannerModal" class="ai-size-advisor-modal">
          <div class="ai-size-card">
            <h4>🤖 AI Size Advisor - Đo Kích Cỡ Chân</h4>
            
            <div v-if="aiScanState === 'INTRO'" class="ai-scan-step">
              <p class="ai-step-desc">
                Đặt chân của bạn cạnh một chiếc thẻ nhựa tiêu chuẩn (thẻ ATM/Thẻ thành viên) để AI tính toán tỉ lệ kích thước chân.
              </p>
              <div class="ai-scan-guide-graphics">
                <div class="guide-foot">👣 Chân</div>
                <div class="guide-card">💳 Thẻ ATM</div>
              </div>
              <button @click="runAiSizeAnalysis" class="btn-start-ai-measure">
                ⚡ Quét và Tính Toán Size
              </button>
            </div>
            
            <div v-else-if="aiScanState === 'MEASURING'" class="ai-scan-step measuring-animation">
              <div class="ai-measurement-bar"></div>
              <p>Hệ thống AI đang đo chiều dài chân...</p>
            </div>
            
            <div v-else-if="aiScanState === 'RESULT'" class="ai-scan-step">
              <div class="ai-result-box">
                <div class="result-item">
                  <span>Chiều dài chân:</span>
                  <strong>{{ footMeasurements.length }} cm</strong>
                </div>
                <div class="result-item">
                  <span>Chiều rộng chân:</span>
                  <strong>{{ footMeasurements.width }} cm</strong>
                </div>
                <div class="result-item suggested-size-item">
                  <span>Kích cỡ phù hợp gợi ý:</span>
                  <strong class="highlight-size">SIZE {{ footMeasurements.size }}</strong>
                </div>
              </div>
              
              <div class="ai-buttons-row">
                <button @click="applyAiSuggestedSize" class="btn-apply-ai-size">
                  Áp dụng & Cập nhật AR
                </button>
                <button @click="showAiScannerModal = false" class="btn-cancel-ai-size">
                  Hủy bỏ
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- AR CONTROL PANEL (BOTTOM OVERLAY) -->
        <div class="ar-controls-panel" v-if="!isScanning && !showAiScannerModal">
          <!-- Row 1: Shoe Catalog Selector Carousel (CHỌN GIÀY BẤT KỲ ĐỂ THỬ) -->
          <div class="catalog-carousel-section">
            <span class="carousel-title">👟 Chọn giày để thử (từ cửa hàng):</span>
            <div class="catalog-carousel">
              <div 
                v-for="p in allProducts" 
                :key="p.id" 
                class="catalog-item"
                :class="{ active: isSplitArMode ? (activePanel === 'R' ? selectedShoeIdB === p.id : selectedShoeIdA === p.id) : selectedShoeIdA === p.id }"
                @click="selectCatalogShoe(p.id)"
              >
                <img :src="getProductImage(p)" class="catalog-img" />
                <span class="catalog-name">{{ p.tenSanPham }}</span>
              </div>
            </div>
          </div>

          <!-- Row 2: Slider Controls -->
          <div class="control-sliders-grid">
            <div class="slider-group">
              <span class="slider-icon">📏 Kích cỡ</span>
              <input type="range" v-model.number="scaleValue" min="0.5" max="2.0" step="0.05" class="ar-slider" />
            </div>
            
            <div class="slider-group">
              <span class="slider-icon">🔄 Xoay</span>
              <input type="range" v-model.number="rotateValue" min="-180" max="180" step="2" class="ar-slider" />
            </div>
          </div>

          <!-- Row 3: Modes & Actions Row -->
          <div class="control-actions-row">
            <div class="mode-toggle-group">
              <button 
                @click="tryOnMode = 'LEFT'; isFlipped = false" 
                :class="['mode-btn', { active: tryOnMode === 'LEFT' }]"
                title="Thử chân Trái"
              >
                Trái
              </button>
              <button 
                @click="tryOnMode = 'RIGHT'; isFlipped = true" 
                :class="['mode-btn', { active: tryOnMode === 'RIGHT' }]"
                title="Thử chân Phải"
              >
                Phải
              </button>
              <button 
                @click="tryOnMode = 'BOTH'" 
                :class="['mode-btn', { active: tryOnMode === 'BOTH' }]"
                title="Thử cả hai chân"
              >
                Cả đôi
              </button>
            </div>

            <!-- AI Size trigger -->
            <button @click="openAiSizeAdvisor" class="ar-ai-advisor-trigger">
              🤖 Đo Size AI
            </button>

            <!-- Reset -->
            <button @click="resetARTransform" class="ar-reset-btn" title="Khôi phục mặc định">
              ↺ Reset
            </button>
          </div>

          <!-- Row 4: Colors list picker, Snapshot & Video Upload trigger -->
          <div class="ar-variants-snapshot-row">
            <!-- Small round color selectors -->
            <div class="ar-color-picker">
              <button
                v-for="color in productColors"
                :key="color.id"
                class="ar-color-swatch"
                :style="{ backgroundColor: color.hex }"
                :class="{ active: selectedColorId === color.id }"
                @click="selectColor(color.id)"
                :title="color.name"
              ></button>
            </div>

            <!-- Camera Snapshot button -->
            <button @click="takeSnapshot" class="ar-snapshot-btn" title="Chụp ảnh ướm thử">
              <div class="snapshot-inner-circle">📸</div>
            </button>

            <!-- Uploader options -->
            <div class="upload-options-group">
              <!-- Video upload button -->
              <label for="feet-video-upload" class="ar-video-upload-label" title="Tải video chân đang đi của bạn">
                🎞️ Tải Video
              </label>
              <input 
                type="file" 
                id="feet-video-upload" 
                accept="video/*" 
                @change="handleVideoUploaded" 
                style="display: none;" 
              />
            </div>
          </div>
        </div>
      </div>

      <!-- Hidden canvas for capturing snapshot -->
      <canvas ref="hiddenCanvas" style="display: none;"></canvas>
    </div>
  </transition>
</template>

<script setup>
import { ref, watch, computed, onMounted, onUnmounted } from 'vue';
import * as productService from '../services/productService';

const props = defineProps({
  modelValue: {
    type: Boolean,
    required: true
  },
  product: {
    type: Object,
    required: true
  },
  currentVariant: {
    type: Object,
    default: () => null
  }
});

const emit = defineEmits(['update:modelValue', 'change-variant', 'add-to-cart']);

// UI device detection uploader
const isMobile = ref(false);
const showCameraView = ref(false);

// IP config for QR code
const computerIp = ref(localStorage.getItem('ar_computer_ip') || '192.168.1.7');

// AR values
const scaleValue = ref(1.0);
const rotateValue = ref(0);
const opacityValue = ref(1.0);
const isFlipped = ref(false);
const tryOnMode = ref('LEFT'); // LEFT, RIGHT, BOTH

// Drag variables
const position = ref({ x: 0, y: 0 });
const isDragging = ref(false);
const dragStart = ref({ x: 0, y: 0 });

// Camera states
const videoElement = ref(null);
const videoElementL = ref(null);
const videoElementR = ref(null);
const uploadedVideoElement = ref(null);
const hiddenCanvas = ref(null);
const viewportContainer = ref(null);
const mediaStream = ref(null);
const cameraActive = ref(false);
const cameraError = ref('');
const flashActive = ref(false);

// Video Upload properties
const uploadedVideoUrl = ref('');

// Split Screen AR Mode
const isSplitArMode = ref(false);
const activePanel = ref('L'); // L (Left), R (Right)

// Catalog Products
const allProducts = ref([]);
const selectedShoeIdA = ref(null); // Left panel or single shoe ID
const selectedShoeIdB = ref(null); // Right panel shoe ID

// AI scan animation states
const isScanning = ref(false);
const scanProgressText = ref('');

// AI Size Advisor state
const showAiScannerModal = ref(false);
const aiScanState = ref('INTRO');
const footMeasurements = ref({ length: 0, width: 0, size: 39 });

// Variant selection
const selectedColorId = ref(null);
const isAddingToCart = ref(false);

function checkDevice() {
  isMobile.value = window.innerWidth < 768 || /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(navigator.userAgent);
}

// Compute URL for QR code
const qrUrl = computed(() => {
  const currentPath = window.location.pathname;
  const port = window.location.port || '5173';
  const ip = computerIp.value.trim() || 'localhost';
  return `http://${ip}:${port}${currentPath}`;
});

const qrCodeImageSrc = computed(() => {
  return `https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=${encodeURIComponent(qrUrl.value)}`;
});

// Extract colors from variants
const productColors = computed(() => {
  if (!props.product || !props.product.bienTheList) return [];
  const map = new Map();
  props.product.bienTheList.forEach(v => {
    if (v.idMauSac && v.tenMauSac) {
      map.set(v.idMauSac, {
        id: v.idMauSac,
        name: v.tenMauSac,
        hex: v.maHexMauSac || '#FFFFFF'
      });
    }
  });
  return Array.from(map.values());
});

// Resolve the current shoe images L and R
const currentShoeImageA = computed(() => {
  if (selectedShoeIdA.value) {
    return resolveCatalogShoeImage(selectedShoeIdA.value);
  }
  return getDefaultShoeImage();
});

const currentShoeImageB = computed(() => {
  if (selectedShoeIdB.value) {
    return resolveCatalogShoeImage(selectedShoeIdB.value);
  }
  // Default fallback to A if L not chosen
  if (selectedShoeIdA.value) {
    return resolveCatalogShoeImage(selectedShoeIdA.value);
  }
  return getDefaultShoeImage();
});

function getDefaultShoeImage() {
  if (selectedColorId.value && props.product.hinhAnhList) {
    const spec = props.product.hinhAnhList.find(img => img.idMauSac === selectedColorId.value);
    if (spec) return resolveUrl(spec.duongDanAnh);
  }
  
  if (props.product.hinhAnhList && props.product.hinhAnhList.length > 0) {
    const main = props.product.hinhAnhList.find(img => img.laAnhChinh) || props.product.hinhAnhList[0];
    return resolveUrl(main.duongDanAnh);
  }
  return '/gofit_default_shoe.png';
}

function resolveCatalogShoeImage(shoeId) {
  const prod = allProducts.value.find(p => p.id === shoeId);
  if (prod && prod.hinhAnhList && prod.hinhAnhList.length > 0) {
    const main = prod.hinhAnhList.find(img => img.laAnhChinh) || prod.hinhAnhList[0];
    return resolveUrl(main.duongDanAnh);
  }
  return '/gofit_default_shoe.png';
}

function getProductImage(p) {
  if (p && p.hinhAnhList && p.hinhAnhList.length > 0) {
    const main = p.hinhAnhList.find(img => img.laAnhChinh) || p.hinhAnhList[0];
    return resolveUrl(main.duongDanAnh);
  }
  return '/gofit_default_shoe.png';
}

function resolveUrl(url) {
  if (!url) return '/gofit_default_shoe.png';
  if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('data:')) {
    return url;
  }
  const cleanPath = url.startsWith('/') ? url : '/' + url;
  return 'http://localhost:8080' + cleanPath;
}

// Transform style for shoe overlay placement
const shoeTransformStyle = computed(() => {
  return {
    transform: `translate(${position.value.x}px, ${position.value.y}px) scale(${scaleValue.value}) rotate(${rotateValue.value}deg)`,
    opacity: opacityValue.value,
    transition: isDragging.value ? 'none' : 'transform 0.1s ease-out'
  };
});

// Watch variants to match selected color initially
watch(() => props.currentVariant, (newVal) => {
  if (newVal && newVal.idMauSac) {
    selectedColorId.value = newVal.idMauSac;
  }
}, { immediate: true });

// Match scale factor to size value
watch(() => props.currentVariant?.giaTriKichCo, (newSize) => {
  if (newSize) {
    const baseSize = 38;
    const diff = newSize - baseSize;
    scaleValue.value = 0.95 + diff * 0.025;
  }
}, { immediate: true });

function saveIp() {
  localStorage.setItem('ar_computer_ip', computerIp.value.trim());
  alert('Đã lưu cấu hình IP! Mã QR đã được làm mới.');
}

function activateCameraFallback() {
  showCameraView.value = true;
  startCamera();
}

function handleBackOrClose() {
  if (!isMobile.value && showCameraView.value) {
    stopCamera();
    showCameraView.value = false;
  } else {
    closeModal();
  }
}

function closeModal() {
  stopCamera();
  if (uploadedVideoUrl.value) {
    URL.revokeObjectURL(uploadedVideoUrl.value);
    uploadedVideoUrl.value = '';
  }
  emit('update:modelValue', false);
}

// Drag & Drop event handlers
function handleStart(e) {
  isDragging.value = true;
  const clientX = e.touches ? e.touches[0].clientX : e.clientX;
  const clientY = e.touches ? e.touches[0].clientY : e.clientY;
  dragStart.value = {
    x: clientX - position.value.x,
    y: clientY - position.value.y
  };
}

function handleMove(e) {
  if (!isDragging.value) return;
  const clientX = e.touches ? e.touches[0].clientX : e.clientX;
  const clientY = e.touches ? e.touches[0].clientY : e.clientY;
  position.value = {
    x: clientX - dragStart.value.x,
    y: clientY - dragStart.value.y
  };
}

function handleEnd() {
  isDragging.value = false;
}

function resetARTransform() {
  position.value = { x: 0, y: 0 };
  rotateValue.value = 0;
  opacityValue.value = 1.0;
  isFlipped.value = tryOnMode.value === 'RIGHT';
  
  if (props.currentVariant?.giaTriKichCo) {
    const baseSize = 38;
    const diff = props.currentVariant.giaTriKichCo - baseSize;
    scaleValue.value = 0.95 + diff * 0.025;
  } else {
    scaleValue.value = 1.0;
  }
}

function selectColor(colorId) {
  selectedColorId.value = colorId;
  const variant = props.product.bienTheList.find(v => v.idMauSac === colorId);
  if (variant) {
    emit('change-variant', variant);
  }
}

// Camera control
async function startCamera() {
  cameraError.value = '';
  try {
    const constraints = {
      video: {
        facingMode: 'environment',
        width: { ideal: 1280 },
        height: { ideal: 720 }
      },
      audio: false
    };
    
    const stream = await navigator.mediaDevices.getUserMedia(constraints);
    mediaStream.value = stream;
    
    // Assign stream to correct video element refs
    if (isSplitArMode.value) {
      setTimeout(() => {
        if (videoElementL.value) videoElementL.value.srcObject = stream;
        if (videoElementR.value) videoElementR.value.srcObject = stream;
      }, 300);
    } else {
      setTimeout(() => {
        if (videoElement.value) videoElement.value.srcObject = stream;
      }, 300);
    }

    cameraActive.value = true;
    startAiScan();
  } catch (err) {
    console.error('Lỗi camera:', err);
    cameraError.value = 'Không mở được camera. Vui lòng cấp quyền camera hoặc tải video chân lên thay thế.';
  }
}

function stopCamera() {
  if (mediaStream.value) {
    mediaStream.value.getTracks().forEach(track => track.stop());
    mediaStream.value = null;
  }
  cameraActive.value = false;
}

function startAiScan() {
  isScanning.value = true;
  scanProgressText.value = 'Đang bật AI quét bề mặt...';
  
  setTimeout(() => {
    scanProgressText.value = 'Đang nhận diện vị trí bàn chân...';
  }, 900);
  
  setTimeout(() => {
    scanProgressText.value = `Hiệu chuẩn giày theo Size ${props.currentVariant?.giaTriKichCo || 39}...`;
  }, 1800);
  
  setTimeout(() => {
    isScanning.value = false;
  }, 2500);
}

// AI size advisor simulation
function openAiSizeAdvisor() {
  showAiScannerModal.value = true;
  aiScanState.value = 'INTRO';
}

function runAiSizeAnalysis() {
  aiScanState.value = 'MEASURING';
  setTimeout(() => {
    const length = parseFloat((24.5 + Math.random() * 2).toFixed(1));
    const width = parseFloat((9.2 + Math.random() * 1).toFixed(1));
    
    let size = 40;
    if (length <= 24.7) size = 39;
    else if (length <= 25.2) size = 40;
    else if (length <= 25.7) size = 41;
    else if (length <= 26.2) size = 42;
    else size = 43;

    footMeasurements.value = { length, width, size };
    aiScanState.value = 'RESULT';
  }, 2000);
}

function applyAiSuggestedSize() {
  const matched = props.product.bienTheList.find(
    v => v.giaTriKichCo === footMeasurements.value.size && v.idMauSac === selectedColorId.value
  ) || props.product.bienTheList.find(v => v.giaTriKichCo === footMeasurements.value.size);

  if (matched) {
    emit('change-variant', matched);
    alert(`Đã chọn kích cỡ Size ${footMeasurements.value.size} cho đôi giày của bạn!`);
  } else {
    alert(`Size ${footMeasurements.value.size} của sản phẩm này hiện đã hết hàng. Vui lòng chọn size khác!`);
  }
  showAiScannerModal.value = false;
}

// Upload video foot uploader logic
function triggerVideoUpload() {
  document.getElementById('feet-video-upload').click();
}

function handleVideoUploaded(event) {
  const file = event.target.files[0];
  if (file) {
    stopCamera();
    if (uploadedVideoUrl.value) {
      URL.revokeObjectURL(uploadedVideoUrl.value);
    }
    uploadedVideoUrl.value = URL.createObjectURL(file);
  }
}

// Split Screen AR Mode Toggle
function toggleSplitArMode() {
  isSplitArMode.value = !isSplitArMode.value;
  // Restart camera to apply streams to two split feeds L and R
  if (cameraActive.value) {
    stopCamera();
    startCamera();
  }
}

function selectCatalogShoe(shoeId) {
  if (isSplitArMode.value && activePanel.value === 'R') {
    selectedShoeIdB.value = shoeId;
  } else {
    selectedShoeIdA.value = shoeId;
  }
}

// Load products catalog list on mount
async function fetchCatalogProducts() {
  try {
    const response = await productService.getProducts({ page: 0, size: 20 });
    // Spring Boot Page object list holds content in data.content or direct data array
    allProducts.value = response.data.content || response.data || [];
    
    // Set default selected A to current product ID
    if (props.product && props.product.id) {
      selectedShoeIdA.value = props.product.id;
      selectedShoeIdB.value = props.product.id;
    }
  } catch (err) {
    console.error('Không tải được danh sách giày:', err);
    // Add current product as fallback uploader list
    if (props.product) {
      allProducts.value = [props.product];
      selectedShoeIdA.value = props.product.id;
      selectedShoeIdB.value = props.product.id;
    }
  }
}

// Snapshot save logic
function takeSnapshot() {
  // Flash UI
  flashActive.value = true;
  setTimeout(() => {
    flashActive.value = false;
  }, 150);

  const canvas = hiddenCanvas.value;
  const ctx = canvas.getContext('2d');
  
  // Decide active background video feed to capture
  let activeVideo = videoElement.value;
  if (isSplitArMode.value) {
    activeVideo = videoElementL.value || videoElementR.value;
  }
  if (uploadedVideoUrl.value) {
    activeVideo = uploadedVideoElement.value;
  }

  if (!activeVideo) return;

  canvas.width = activeVideo.videoWidth || 640;
  canvas.height = activeVideo.videoHeight || 480;

  // 1. Draw video background frame uploader
  ctx.drawImage(activeVideo, 0, 0, canvas.width, canvas.height);

  // 2. Draw shoe overlay
  const container = activeVideo.parentElement;
  if (!container) return;

  const containerWidth = container.clientWidth;
  const containerHeight = container.clientHeight;

  const scaleX = canvas.width / containerWidth;
  const scaleY = canvas.height / containerHeight;

  const shoeImg = document.querySelector('.floating-shoe-ar');
  if (!shoeImg) return;

  const shoeWidth = shoeImg.clientWidth;
  const shoeHeight = shoeImg.clientHeight;

  const centerX = containerWidth / 2 + position.value.x;
  const centerY = containerHeight / 2 + position.value.y;

  ctx.save();
  ctx.translate(centerX * scaleX, centerY * scaleY);
  
  const angleRad = (rotateValue.value * Math.PI) / 180;
  ctx.rotate(angleRad);

  if (isFlipped.value) {
    ctx.scale(-1, 1);
  }

  const targetWidth = shoeWidth * scaleValue.value * scaleX;
  const targetHeight = shoeHeight * scaleValue.value * scaleY;

  ctx.globalAlpha = opacityValue.value;

  const img = new Image();
  img.crossOrigin = "anonymous";
  img.src = currentShoeImageA.value;
  img.onload = () => {
    if (tryOnMode.value !== 'BOTH') {
      ctx.drawImage(img, -targetWidth / 2, -targetHeight / 2, targetWidth, targetHeight);
    } else {
      const offset = 40 * scaleX;
      ctx.drawImage(img, -targetWidth - offset/2, -targetHeight / 2, targetWidth, targetHeight);
      ctx.save();
      ctx.scale(-1, 1);
      ctx.drawImage(img, -targetWidth - offset/2, -targetHeight / 2, targetWidth, targetHeight);
      ctx.restore();
    }
    ctx.restore();

    try {
      const dataUrl = canvas.toDataURL('image/png');
      const link = document.createElement('a');
      link.download = `gofit-ar-snapshot-${Date.now()}.png`;
      link.href = dataUrl;
      link.click();
    } catch (err) {
      console.error(err);
      alert('Không thể xuất tệp ảnh trực tiếp do bảo mật CORS ảnh Unsplash. Bạn hãy chụp ảnh màn hình điện thoại để lưu lại nhé! 📸');
    }
  };
}

function handleQuickAddToCart() {
  isAddingToCart.value = true;
  
  // Determine variant ID to add to cart
  const currentShoeId = isSplitArMode.value ? (activePanel.value === 'R' ? selectedShoeIdB.value : selectedShoeIdA.value) : selectedShoeIdA.value;
  const selectedProd = allProducts.value.find(p => p.id === currentShoeId) || props.product;
  
  // Find variant in matched product
  let matchedVar = null;
  if (selectedProd.bienTheList) {
    matchedVar = selectedProd.bienTheList.find(v => v.idMauSac === selectedColorId.value) || selectedProd.bienTheList[0];
  }

  if (matchedVar) {
    emit('change-variant', matchedVar);
  }
  emit('add-to-cart');
  
  setTimeout(() => {
    isAddingToCart.value = false;
    alert(`Đã thêm giày "${selectedProd.tenSanPham}" vào giỏ hàng thành công! 🛒`);
  }, 1000);
}

// Lifecycle
onMounted(() => {
  checkDevice();
  window.addEventListener('resize', checkDevice);
  fetchCatalogProducts();
  if (isMobile.value) {
    showCameraView.value = true;
    startCamera();
  }
});

onUnmounted(() => {
  window.removeEventListener('resize', checkDevice);
  stopCamera();
  if (uploadedVideoUrl.value) {
    URL.revokeObjectURL(uploadedVideoUrl.value);
  }
});
</script>

<style scoped>
.ar-tryon-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(15, 23, 42, 0.95);
  backdrop-filter: blur(10px);
  z-index: 99999;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: system-ui, -apple-system, sans-serif;
  color: #f8fafc;
}

/* DESKTOP QR CARD STYLING */
.ar-desktop-card {
  background-color: #1e293b;
  border: 1px solid #334155;
  border-radius: 20px;
  width: 780px;
  max-width: 90%;
  padding: 30px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
  position: relative;
  overflow: hidden;
}

.ar-close-btn-desktop {
  position: absolute;
  top: 15px;
  right: 20px;
  background: transparent;
  border: none;
  color: #94a3b8;
  font-size: 32px;
  cursor: pointer;
  line-height: 1;
}

.ar-close-btn-desktop:hover {
  color: #ffffff;
}

.ar-desktop-layout {
  display: grid;
  grid-template-columns: 1.1fr 1fr;
  gap: 30px;
}

.ar-qr-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  border-right: 1px solid #334155;
  padding-right: 20px;
}

.ar-desktop-title {
  margin: 0 0 10px;
  font-size: 20px;
  font-weight: 800;
  background: linear-gradient(135deg, #a78bfa 0%, #3b82f6 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.ar-desktop-desc {
  font-size: 13px;
  color: #94a3b8;
  margin: 0 0 20px;
  line-height: 1.5;
}

.qr-code-wrapper {
  position: relative;
  background: #ffffff;
  padding: 15px;
  border-radius: 12px;
  box-shadow: 0 10px 15px -3px rgba(0,0,0,0.3);
  margin-bottom: 20px;
  width: 200px;
  height: 200px;
  overflow: hidden;
}

.qr-code-image {
  width: 100%;
  height: 100%;
  display: block;
}

.qr-scan-line {
  position: absolute;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, transparent, #3b82f6, transparent);
  animation: scan-line 3s infinite linear;
}

@keyframes scan-line {
  0% { top: 0px; }
  50% { top: 200px; }
  100% { top: 0px; }
}

.ip-config-container {
  width: 100%;
  text-align: left;
}

.ip-label {
  font-size: 12px;
  font-weight: 600;
  color: #cbd5e1;
  display: block;
  margin-bottom: 5px;
}

.ip-input-row {
  display: flex;
  gap: 8px;
}

.ip-input-field {
  flex-grow: 1;
  background-color: #0f172a;
  border: 1px solid #334155;
  border-radius: 8px;
  padding: 8px 12px;
  color: #ffffff;
  font-size: 13px;
  outline: none;
}

.ip-input-field:focus {
  border-color: #3b82f6;
}

.ip-save-btn {
  background-color: #3b82f6;
  color: white;
  border: none;
  border-radius: 8px;
  padding: 0 16px;
  font-weight: 600;
  font-size: 13px;
  cursor: pointer;
}

.ip-save-btn:hover {
  background-color: #2563eb;
}

.ip-help {
  font-size: 10.5px;
  color: #64748b;
  display: block;
  margin-top: 5px;
  line-height: 1.4;
}

/* Instructions on Right side */
.ar-instructions-section {
  display: flex;
  flex-direction: column;
}

.ar-instructions-section h4 {
  margin: 0 0 20px;
  font-size: 15px;
  font-weight: 700;
  color: #ffffff;
}

.ar-steps {
  list-style: none;
  padding: 0;
  margin: 0 0 25px;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.ar-steps li {
  display: flex;
  gap: 15px;
  align-items: flex-start;
}

.step-num {
  background: #3b82f6;
  color: white;
  font-weight: 700;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 13px;
}

.ar-steps li strong {
  font-size: 13px;
  color: #f1f5f9;
  display: block;
  margin-bottom: 2px;
}

.ar-steps li p {
  margin: 0;
  font-size: 12px;
  color: #94a3b8;
  line-height: 1.4;
}

.ar-desktop-fallback {
  margin-top: auto;
  border-top: 1px solid #334155;
  padding-top: 15px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.divider-text {
  font-size: 11px;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.btn-activate-webcam {
  background-color: transparent;
  border: 1px dashed #475569;
  color: #cbd5e1;
  border-radius: 8px;
  padding: 10px 20px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
  width: 100%;
}

.btn-activate-webcam:hover {
  background-color: rgba(255,255,255,0.03);
  border-color: #3b82f6;
  color: #ffffff;
}

/* MOBILE CAMERA/VIDEO VIEWPORT STYLING */
.ar-camera-container {
  width: 100%;
  height: 100%;
  position: relative;
  overflow: hidden;
  background-color: #000000;
  display: flex;
  flex-direction: column;
}

.ar-back-btn {
  position: absolute;
  top: 15px;
  left: 15px;
  z-index: 1000;
  background-color: rgba(15, 23, 42, 0.7);
  border: 1px solid rgba(255,255,255,0.1);
  color: white;
  border-radius: 30px;
  padding: 8px 16px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  backdrop-filter: blur(5px);
}

.ar-split-toggle-btn {
  position: absolute;
  top: 15px;
  left: 120px;
  z-index: 1000;
  background-color: rgba(15, 23, 42, 0.7);
  border: 1px solid rgba(255,255,255,0.15);
  color: #cbd5e1;
  border-radius: 30px;
  padding: 8px 16px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  backdrop-filter: blur(5px);
}

.ar-split-toggle-btn.active {
  background-color: #3b82f6;
  border-color: #3b82f6;
  color: white;
}

.ar-quick-cart-btn {
  position: absolute;
  top: 15px;
  right: 15px;
  z-index: 1000;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border: none;
  color: white;
  border-radius: 30px;
  padding: 8px 18px;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
  box-shadow: 0 4px 10px rgba(16, 185, 129, 0.3);
}

.ar-viewport {
  flex-grow: 1;
  position: relative;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

/* Split screen AR */
.ar-viewport.split-view-ar {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 6px;
  background-color: #000000;
}

.ar-split-panel {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  border: 2px solid transparent;
  box-sizing: border-box;
}

.ar-split-panel.active {
  border-color: #3b82f6;
  box-shadow: inset 0 0 10px rgba(59, 130, 246, 0.5);
}

.panel-tag {
  position: absolute;
  top: 60px;
  left: 15px;
  background-color: rgba(15, 23, 42, 0.85);
  border: 1px solid rgba(255,255,255,0.1);
  color: #ffffff;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 10px;
  font-weight: 700;
  z-index: 15;
}

.ar-video-feed {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.video-error {
  background-color: #090d16;
}

/* Guide Foot Stencil */
.ar-foot-stencil-overlay {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  pointer-events: none;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  z-index: 20;
}

.foot-stencil-outline {
  font-size: 120px;
  opacity: 0.25;
  filter: drop-shadow(0 0 5px rgba(59, 130, 246, 0.5));
  animation: stencil-pulse 2s infinite ease-in-out;
}

@keyframes stencil-pulse {
  0% { transform: scale(1); opacity: 0.2; }
  50% { transform: scale(1.05); opacity: 0.4; }
  100% { transform: scale(1); opacity: 0.2; }
}

.stencil-text {
  background-color: rgba(15, 23, 42, 0.8);
  border: 1px solid rgba(255,255,255,0.1);
  color: #cbd5e1;
  padding: 5px 12px;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 500;
  white-space: nowrap;
}

/* Floating Shoe Overlay Drag Area */
.ar-shoe-drag-container {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 30;
  display: flex;
  align-items: center;
  justify-content: center;
}

.floating-shoe-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
}

.floating-shoe-ar {
  width: 165px;
  height: auto;
  pointer-events: none;
  filter: drop-shadow(0 8px 16px rgba(0,0,0,0.5));
  user-select: none;
}

.floating-shoe-ar.mirrored {
  transform: scaleX(-1);
}

.double-shoes-ar-row {
  display: flex;
  gap: 30px;
  pointer-events: none;
}

.left-foot-ar, .right-foot-ar {
  width: 120px;
}

/* AI Laser Scanning Effect Overlay */
.ar-scan-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 40;
  pointer-events: none;
  background-color: rgba(0,0,0,0.3);
  display: flex;
  align-items: center;
  justify-content: center;
}

.laser-scanner-line {
  position: absolute;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, transparent, #22c55e, transparent);
  box-shadow: 0 0 15px #22c55e, 0 0 30px #22c55e;
  animation: laser-scan 2.5s infinite linear;
}

@keyframes laser-scan {
  0% { top: 0%; }
  50% { top: 100%; }
  100% { top: 0%; }
}

.scan-processing-box {
  background-color: rgba(15, 23, 42, 0.85);
  border: 1px solid rgba(34, 197, 94, 0.2);
  border-radius: 12px;
  padding: 20px;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.5);
  width: 220px;
}

.scan-spinner {
  width: 35px;
  height: 35px;
  border: 3px solid rgba(34, 197, 94, 0.1);
  border-top: 3px solid #22c55e;
  border-radius: 50%;
  animation: spin 1s infinite linear;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.scan-text {
  margin: 0;
  font-size: 12px;
  color: #f8fafc;
  line-height: 1.4;
}

/* Camera Error Panel styling */
.ar-camera-error-panel {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 45;
  background-color: #0f172a;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 20px;
}

.error-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.ar-camera-error-panel p {
  font-size: 14px;
  color: #cbd5e1;
  margin: 0 0 20px;
  max-width: 280px;
  line-height: 1.5;
}

.btn-retry-camera {
  background-color: #3b82f6;
  color: white;
  border: none;
  border-radius: 8px;
  padding: 10px 24px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  margin-bottom: 10px;
  width: 220px;
}

.btn-use-upload {
  background-color: transparent;
  border: 1px dashed #475569;
  color: #cbd5e1;
  border-radius: 8px;
  padding: 10px 24px;
  font-size: 13px;
  cursor: pointer;
  width: 220px;
}

/* Snapshot Capture Flash animation */
.ar-flash-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: #ffffff;
  z-index: 999;
  pointer-events: none;
  animation: flash-animation 0.15s ease-out forwards;
}

@keyframes flash-animation {
  from { opacity: 0.9; }
  to { opacity: 0; }
}

/* AI Size Scanner Modal Panel */
.ai-size-advisor-modal {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 50;
  background-color: rgba(15, 23, 42, 0.85);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.ai-size-card {
  background-color: #1e293b;
  border: 1px solid #334155;
  border-radius: 16px;
  padding: 25px;
  width: 100%;
  max-width: 320px;
  box-shadow: 0 20px 25px -5px rgba(0,0,0,0.5);
  text-align: center;
}

.ai-size-card h4 {
  margin: 0 0 15px;
  font-size: 16px;
  font-weight: 750;
  color: #ffffff;
}

.ai-step-desc {
  font-size: 12px;
  color: #cbd5e1;
  line-height: 1.5;
  margin: 0 0 20px;
}

.ai-scan-guide-graphics {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 20px;
}

.guide-foot, .guide-card {
  padding: 10px 15px;
  border-radius: 8px;
  font-size: 11px;
  font-weight: 600;
}

.guide-foot {
  background-color: rgba(59, 130, 246, 0.1);
  border: 1px dashed #3b82f6;
  color: #3b82f6;
}

.guide-card {
  background-color: rgba(16, 185, 129, 0.1);
  border: 1px dashed #10b981;
  color: #10b981;
}

.btn-start-ai-measure {
  background: linear-gradient(135deg, #a78bfa 0%, #3b82f6 100%);
  color: white;
  border: none;
  border-radius: 8px;
  padding: 10px 0;
  width: 100%;
  font-weight: 700;
  font-size: 13px;
  cursor: pointer;
}

.measuring-animation {
  padding: 30px 0;
}

.ai-measurement-bar {
  width: 100%;
  height: 4px;
  background-color: rgba(255,255,255,0.1);
  border-radius: 2px;
  overflow: hidden;
  position: relative;
  margin-bottom: 15px;
}

.ai-measurement-bar::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 40%;
  height: 100%;
  background: linear-gradient(90deg, #3b82f6, #a78bfa);
  animation: loading-bar-flow 1.5s infinite ease-in-out;
}

.ai-result-box {
  background-color: #0f172a;
  border: 1px solid #334155;
  border-radius: 10px;
  padding: 15px;
  margin-bottom: 20px;
}

.result-item {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #94a3b8;
  margin-bottom: 8px;
}

.result-item strong {
  color: #ffffff;
}

.suggested-size-item {
  border-top: 1px solid #334155;
  padding-top: 10px;
  margin-top: 10px;
  margin-bottom: 0;
  align-items: center;
}

.highlight-size {
  font-size: 18px !important;
  color: #22c55e !important;
  font-weight: 800;
}

.ai-buttons-row {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.btn-apply-ai-size {
  background-color: #10b981;
  color: white;
  border: none;
  border-radius: 8px;
  padding: 10px 0;
  font-weight: 700;
  font-size: 13px;
  cursor: pointer;
}

.btn-cancel-ai-size {
  background-color: transparent;
  border: 1px solid #475569;
  color: #cbd5e1;
  border-radius: 8px;
  padding: 8px 0;
  font-size: 12px;
  cursor: pointer;
}

/* AR CONTROL PANEL STYLING */
.ar-controls-panel {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: linear-gradient(0deg, rgba(15, 23, 42, 0.98) 0%, rgba(15, 23, 42, 0.85) 85%, transparent 100%);
  padding: 15px 15px 25px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* Shoe Selector Catalog Carousel styling */
.catalog-carousel-section {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.carousel-title {
  font-size: 11px;
  font-weight: 700;
  color: #3b82f6;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.catalog-carousel {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  padding: 2px 4px 6px;
  scrollbar-width: thin;
  scrollbar-color: #475569 transparent;
}

.catalog-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  background-color: rgba(30, 41, 59, 0.6);
  border: 1.5px solid transparent;
  border-radius: 8px;
  padding: 6px;
  min-width: 75px;
  max-width: 80px;
  cursor: pointer;
  transition: all 0.2s;
  flex-shrink: 0;
}

.catalog-item:hover {
  background-color: rgba(30, 41, 59, 0.85);
  transform: translateY(-2px);
}

.catalog-item.active {
  border-color: #3b82f6;
  background-color: rgba(59, 130, 246, 0.15);
}

.catalog-img {
  width: 50px;
  height: 38px;
  object-fit: contain;
  border-radius: 4px;
}

.catalog-name {
  font-size: 9px;
  color: #cbd5e1;
  text-align: center;
  white-space: nowrap;
  text-overflow: ellipsis;
  overflow: hidden;
  width: 100%;
  margin-top: 4px;
}

.control-sliders-grid {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.slider-group {
  display: flex;
  align-items: center;
  gap: 10px;
}

.slider-icon {
  font-size: 10.5px;
  font-weight: 600;
  color: #cbd5e1;
  width: 55px;
  flex-shrink: 0;
}

.ar-slider {
  flex-grow: 1;
  height: 4px;
  border-radius: 2px;
  outline: none;
  background-color: rgba(255,255,255,0.18);
  accent-color: #3b82f6;
  -webkit-appearance: none;
}

.ar-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 13px;
  height: 13px;
  border-radius: 50%;
  background-color: #ffffff;
  cursor: pointer;
  box-shadow: 0 0 5px rgba(0,0,0,0.5);
}

.control-actions-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
}

.mode-toggle-group {
  display: flex;
  background-color: rgba(0,0,0,0.35);
  border: 1px solid rgba(255,255,255,0.06);
  border-radius: 20px;
  padding: 2px;
}

.mode-btn {
  background-color: transparent;
  border: none;
  color: #cbd5e1;
  font-size: 11px;
  font-weight: 600;
  padding: 5px 11px;
  border-radius: 18px;
  cursor: pointer;
  transition: all 0.2s;
}

.mode-btn.active {
  background-color: #ffffff;
  color: #0f172a;
}

.ar-ai-advisor-trigger {
  background-color: rgba(139, 92, 246, 0.18);
  border: 1px solid rgba(139, 92, 246, 0.35);
  color: #c084fc;
  border-radius: 20px;
  padding: 5px 12px;
  font-size: 11px;
  font-weight: 700;
  cursor: pointer;
}

.ar-reset-btn {
  background-color: transparent;
  border: 1px solid rgba(255,255,255,0.15);
  color: #94a3b8;
  border-radius: 20px;
  padding: 5px 12px;
  font-size: 11px;
  cursor: pointer;
}

.ar-reset-btn:hover {
  color: white;
  border-color: white;
}

/* Variants snapshot row styles */
.ar-variants-snapshot-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 3px;
}

.ar-color-picker {
  display: flex;
  gap: 6px;
  flex-grow: 1;
}

.ar-color-swatch {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  border: 2px solid transparent;
  cursor: pointer;
  padding: 0;
  box-shadow: 0 0 4px rgba(0,0,0,0.5);
}

.ar-color-swatch.active {
  border-color: #ffffff;
  transform: scale(1.15);
}

.ar-snapshot-btn {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background-color: #ffffff;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 15px rgba(255,255,255,0.3);
  margin: 0 15px;
}

.snapshot-inner-circle {
  font-size: 20px;
  color: #0f172a;
}

.upload-options-group {
  flex-grow: 1;
  display: flex;
  justify-content: flex-end;
}

.ar-video-upload-label {
  background-color: rgba(255,255,255,0.08);
  border: 1px solid rgba(255,255,255,0.12);
  color: #cbd5e1;
  border-radius: 20px;
  padding: 5px 12px;
  font-size: 10.5px;
  font-weight: 550;
  cursor: pointer;
  transition: all 0.2s;
}

.ar-video-upload-label:hover {
  background-color: rgba(255,255,255,0.15);
  color: #ffffff;
}

/* Animations */
.fade-enter-active, .fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from, .fade-leave-to {
  opacity: 0;
}
</style>
