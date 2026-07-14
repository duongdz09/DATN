<template>
  <transition name="fade">
    <div v-if="modelValue" class="fitting-overlay">
      <div class="fitting-card">
        <!-- Close button -->
        <button @click="closeModal" class="fitting-close-btn">×</button>

        <div class="fitting-header">
          <h3 class="fitting-title">👔 AI Fashion Fitting Room & Comparison</h3>
          <p class="fitting-subtitle">Phối đồ trên mô hình 3D Hologram giả lập và nhận nhận xét từ AI Stylist</p>
        </div>

        <div class="fitting-body-layout">
          <!-- MAIN STUDIO AREA (LEFT/CENTER) -->
          <div class="fitting-studio-panel">
            <!-- Split Screen Controls -->
            <div class="split-controls">
              <button 
                @click="isSplitScreen = false" 
                :class="['split-btn', { active: !isSplitScreen }]"
              >
                👤 Mô hình đơn
              </button>
              <button 
                @click="enableSplitScreen" 
                :class="['split-btn', { active: isSplitScreen }]"
              >
                👥 So sánh song song
              </button>
            </div>

            <!-- Mannequins container -->
            <div :class="['mannequins-viewport', { 'split-view': isSplitScreen }]">
              <!-- MODEL A (Always visible) -->
              <div class="mannequin-container">
                <div class="mannequin-label">{{ isSplitScreen ? 'Mô hình A' : 'Bộ Đồ Thử Thử Nghiệm' }}</div>
                
                <!-- The dressing room mannequin wrapper -->
                <div class="mannequin-wrapper">
                  <div class="mannequin-grid-bg"></div>
                  <div class="mannequin-shadow"></div>
                  
                  <!-- Holographic Neon 3D Mannequin Base & Clothes Layering -->
                  <div class="mannequin-figure">
                    <!-- 3D Scanning Radar Ring -->
                    <div class="scanning-radar-ring"></div>

                    <!-- Glowing Mannequin Body Skeleton -->
                    <svg viewBox="0 0 100 200" class="svg-mannequin-hologram">
                      <!-- Grid background inside mannequin -->
                      <defs>
                        <pattern id="grid-pattern" width="10" height="10" patternUnits="userSpaceOnUse">
                          <path d="M 10 0 L 0 0 0 10" fill="none" stroke="rgba(59, 130, 246, 0.15)" stroke-width="0.5"/>
                        </pattern>
                      </defs>

                      <!-- 3D Wireframe Body Joints & Lines -->
                      <!-- Head -->
                      <circle cx="50" cy="22" r="10" class="neon-glow-joint" />
                      <circle cx="50" cy="22" r="8" fill="url(#grid-pattern)" stroke="var(--neon-color-a)" stroke-width="1" />
                      
                      <!-- Spine / Torso -->
                      <line x1="50" y1="32" x2="50" y2="105" stroke="var(--neon-color-a)" stroke-width="1.5" stroke-dasharray="2,2" />
                      
                      <!-- Shoulders -->
                      <line x1="30" y1="44" x2="70" y2="44" stroke="var(--neon-color-a)" stroke-width="2" class="neon-line" />
                      <circle cx="30" cy="44" r="3" class="neon-glow-joint" />
                      <circle cx="70" cy="44" r="3" class="neon-glow-joint" />
                      
                      <!-- Arms L -->
                      <line x1="30" y1="44" x2="24" y2="90" stroke="var(--neon-color-a)" stroke-width="1.5" />
                      <circle cx="24" cy="90" r="2.5" class="neon-glow-joint" />
                      
                      <!-- Arms R -->
                      <line x1="70" y1="44" x2="76" y2="90" stroke="var(--neon-color-a)" stroke-width="1.5" />
                      <circle cx="76" cy="90" r="2.5" class="neon-glow-joint" />
                      
                      <!-- Hips / Pelvis -->
                      <line x1="36" y1="105" x2="64" y2="105" stroke="var(--neon-color-a)" stroke-width="2" />
                      <circle cx="36" cy="105" r="3" class="neon-glow-joint" />
                      <circle cx="64" cy="105" r="3" class="neon-glow-joint" />
                      
                      <!-- Legs L -->
                      <line x1="36" y1="105" x2="38" y2="182" stroke="var(--neon-color-a)" stroke-width="2" />
                      <circle cx="38" cy="182" r="3.5" class="neon-glow-joint" />
                      
                      <!-- Legs R -->
                      <line x1="64" y1="105" x2="62" y2="182" stroke="var(--neon-color-a)" stroke-width="2" />
                      <circle cx="62" cy="182" r="3.5" class="neon-glow-joint" />
                    </svg>

                    <!-- TOP CLOTHING LAYER (Glowing 3D Outline) -->
                    <div class="layer-top">
                      <!-- Sporty Jacket wireframe -->
                      <svg v-if="modelA.outfit === 'sporty'" viewBox="0 0 100 200" class="clothing-svg-glow sporty-color">
                        <path d="M 30 44 L 70 44 L 73 85 L 63 88 L 62 105 L 38 105 L 37 88 L 27 85 Z" fill="rgba(16, 185, 129, 0.08)" stroke="#10b981" stroke-width="1.5" />
                        <line x1="50" y1="44" x2="50" y2="105" stroke="#10b981" stroke-width="1" /> <!-- zipper -->
                      </svg>

                      <!-- Casual T-shirt wireframe -->
                      <svg v-if="modelA.outfit === 'casual'" viewBox="0 0 100 200" class="clothing-svg-glow casual-color">
                        <path d="M 32 44 L 68 44 L 70 65 L 61 70 L 61 102 L 39 102 L 39 70 L 30 65 Z" fill="rgba(59, 130, 246, 0.08)" stroke="#3b82f6" stroke-width="1.5" />
                      </svg>

                      <!-- Streetwear Hoodie wireframe -->
                      <svg v-if="modelA.outfit === 'streetwear'" viewBox="0 0 100 200" class="clothing-svg-glow streetwear-color">
                        <path d="M 28 40 L 72 40 L 75 88 L 64 92 L 64 108 L 36 108 L 36 92 L 25 88 Z" fill="rgba(139, 92, 246, 0.08)" stroke="#8b5cf6" stroke-width="1.5" />
                        <path d="M 40 40 C 40 30 60 30 60 40 Z" fill="none" stroke="#8b5cf6" stroke-width="1.2" /> <!-- hood -->
                      </svg>

                      <!-- Office Shirt wireframe -->
                      <svg v-if="modelA.outfit === 'office'" viewBox="0 0 100 200" class="clothing-svg-glow office-color">
                        <path d="M 32 44 L 68 44 L 68 103 L 32 103 Z" fill="rgba(245, 158, 11, 0.08)" stroke="#f59e0b" stroke-width="1.5" />
                        <path d="M 42 44 L 50 54 L 58 44" fill="none" stroke="#f59e0b" stroke-width="1.2" /> <!-- collar -->
                      </svg>
                    </div>

                    <!-- BOTTOM CLOTHING LAYER (Glowing 3D Outline) -->
                    <div class="layer-bottom">
                      <!-- Sporty Joggers wireframe -->
                      <svg v-if="modelA.outfit === 'sporty'" viewBox="0 0 100 200" class="clothing-svg-glow sporty-color">
                        <path d="M 38 105 L 62 105 L 61 180 L 51 180 L 51 130 L 49 130 L 49 180 L 39 180 Z" fill="rgba(16, 185, 129, 0.05)" stroke="#10b981" stroke-width="1.5" />
                      </svg>

                      <!-- Casual Jeans wireframe -->
                      <svg v-if="modelA.outfit === 'casual'" viewBox="0 0 100 200" class="clothing-svg-glow casual-color">
                        <path d="M 37 105 L 63 105 L 61 180 L 52 180 L 52 130 L 48 130 L 48 180 L 39 180 Z" fill="rgba(59, 130, 246, 0.05)" stroke="#3b82f6" stroke-width="1.5" />
                      </svg>

                      <!-- Streetwear Cargo wireframe -->
                      <svg v-if="modelA.outfit === 'streetwear'" viewBox="0 0 100 200" class="clothing-svg-glow streetwear-color">
                        <path d="M 36 105 L 64 105 L 62 181 L 52 181 L 52 130 L 48 130 L 48 181 L 38 181 Z" fill="rgba(139, 92, 246, 0.05)" stroke="#8b5cf6" stroke-width="1.5" />
                        <path d="M 34 135 H 38 V 145 H 34 Z M 62 135 H 66 V 145 H 62 Z" fill="#8b5cf6" /> <!-- pockets -->
                      </svg>

                      <!-- Office Trousers wireframe -->
                      <svg v-if="modelA.outfit === 'office'" viewBox="0 0 100 200" class="clothing-svg-glow office-color">
                        <path d="M 37 105 L 63 105 L 61 181 L 53 181 L 53 128 L 47 128 L 47 181 L 39 181 Z" fill="rgba(245, 158, 11, 0.05)" stroke="#f59e0b" stroke-width="1.5" />
                      </svg>
                    </div>

                    <!-- REAL SHOES LAYER (GIÀY ĐEO CHÂN THẬT) -->
                    <div class="layer-shoes-hologram">
                      <!-- Left Shoe Image -->
                      <img 
                        :src="getModelShoeImage(modelA.colorId)" 
                        alt="Giày Trái" 
                        class="mannequin-shoe-img-hologram left-foot-holo" 
                      />
                      
                      <!-- Right Shoe Image -->
                      <img 
                        :src="getModelShoeImage(modelA.colorId)" 
                        alt="Giày Phải" 
                        class="mannequin-shoe-img-hologram right-foot-holo mirrored" 
                      />
                    </div>
                  </div>
                </div>

                <!-- Customizations Panel for Model A -->
                <div class="mannequin-configs">
                  <!-- Model Gender -->
                  <div class="config-group">
                    <span class="cfg-lbl">Giới tính mô hình 3D:</span>
                    <div class="cfg-buttons">
                      <button 
                        @click="changeGenderA('NAM')" 
                        :class="['cfg-btn', { active: modelA.gender === 'NAM' }]"
                      >
                        Nam 3D
                      </button>
                      <button 
                        @click="changeGenderA('NỮ')" 
                        :class="['cfg-btn', { active: modelA.gender === 'NỮ' }]"
                      >
                        Nữ 3D
                      </button>
                    </div>
                  </div>

                  <!-- Outfit Selection -->
                  <div class="config-group">
                    <span class="cfg-lbl">Phong cách thời trang:</span>
                    <div class="cfg-buttons outfit-buttons">
                      <button 
                        v-for="outfit in outfitPresets"
                        :key="outfit.id"
                        @click="modelA.outfit = outfit.id"
                        :class="['cfg-btn', { active: modelA.outfit === outfit.id }]"
                      >
                        {{ outfit.name }}
                      </button>
                    </div>
                  </div>

                  <!-- Shoe Color Selection -->
                  <div class="config-group">
                    <span class="cfg-lbl">Màu giày thật đeo thử:</span>
                    <div class="cfg-colors">
                      <button
                        v-for="color in productColors"
                        :key="color.id"
                        class="cfg-color-swatch"
                        :style="{ backgroundColor: color.hex }"
                        :class="{ active: modelA.colorId === color.id }"
                        @click="modelA.colorId = color.id"
                        :title="color.name"
                      ></button>
                    </div>
                  </div>
                </div>
              </div>

              <!-- MODEL B (Only visible in Split Screen mode) -->
              <div v-if="isSplitScreen" class="mannequin-container">
                <div class="mannequin-label">Mô hình B</div>
                
                <div class="mannequin-wrapper">
                  <div class="mannequin-grid-bg"></div>
                  <div class="mannequin-shadow"></div>
                  
                  <div class="mannequin-figure">
                    <div class="scanning-radar-ring"></div>

                    <!-- Glowing Mannequin Body Skeleton -->
                    <svg viewBox="0 0 100 200" class="svg-mannequin-hologram">
                      <!-- Head -->
                      <circle cx="50" cy="22" r="10" class="neon-glow-joint" />
                      <circle cx="50" cy="22" r="8" fill="url(#grid-pattern)" stroke="var(--neon-color-b)" stroke-width="1" />
                      
                      <!-- Spine / Torso -->
                      <line x1="50" y1="32" x2="50" y2="105" stroke="var(--neon-color-b)" stroke-width="1.5" stroke-dasharray="2,2" />
                      
                      <!-- Shoulders -->
                      <line x1="30" y1="44" x2="70" y2="44" stroke="var(--neon-color-b)" stroke-width="2" class="neon-line" />
                      <circle cx="30" cy="44" r="3" class="neon-glow-joint" />
                      <circle cx="70" cy="44" r="3" class="neon-glow-joint" />
                      
                      <!-- Arms L -->
                      <line x1="30" y1="44" x2="24" y2="90" stroke="var(--neon-color-b)" stroke-width="1.5" />
                      <circle cx="24" cy="90" r="2.5" class="neon-glow-joint" />
                      
                      <!-- Arms R -->
                      <line x1="70" y1="44" x2="76" y2="90" stroke="var(--neon-color-b)" stroke-width="1.5" />
                      <circle cx="76" cy="90" r="2.5" class="neon-glow-joint" />
                      
                      <!-- Hips / Pelvis -->
                      <line x1="36" y1="105" x2="64" y2="105" stroke="var(--neon-color-b)" stroke-width="2" />
                      <circle cx="36" cy="105" r="3" class="neon-glow-joint" />
                      <circle cx="64" cy="105" r="3" class="neon-glow-joint" />
                      
                      <!-- Legs L -->
                      <line x1="36" y1="105" x2="38" y2="182" stroke="var(--neon-color-b)" stroke-width="2" />
                      <circle cx="38" cy="182" r="3.5" class="neon-glow-joint" />
                      
                      <!-- Legs R -->
                      <line x1="64" y1="105" x2="62" y2="182" stroke="var(--neon-color-b)" stroke-width="2" />
                      <circle cx="62" cy="182" r="3.5" class="neon-glow-joint" />
                    </svg>

                    <!-- TOP CLOTHING LAYER -->
                    <div class="layer-top">
                      <svg v-if="modelB.outfit === 'sporty'" viewBox="0 0 100 200" class="clothing-svg-glow sporty-color">
                        <path d="M 30 44 L 70 44 L 73 85 L 63 88 L 62 105 L 38 105 L 37 88 L 27 85 Z" fill="rgba(16, 185, 129, 0.08)" stroke="#10b981" stroke-width="1.5" />
                        <line x1="50" y1="44" x2="50" y2="105" stroke="#10b981" stroke-width="1" />
                      </svg>
                      <svg v-if="modelB.outfit === 'casual'" viewBox="0 0 100 200" class="clothing-svg-glow casual-color">
                        <path d="M 32 44 L 68 44 L 70 65 L 61 70 L 61 102 L 39 102 L 39 70 L 30 65 Z" fill="rgba(59, 130, 246, 0.08)" stroke="#3b82f6" stroke-width="1.5" />
                      </svg>
                      <svg v-if="modelB.outfit === 'streetwear'" viewBox="0 0 100 200" class="clothing-svg-glow streetwear-color">
                        <path d="M 28 40 L 72 40 L 75 88 L 64 92 L 64 108 L 36 108 L 36 92 L 25 88 Z" fill="rgba(139, 92, 246, 0.08)" stroke="#8b5cf6" stroke-width="1.5" />
                        <path d="M 40 40 C 40 30 60 30 60 40 Z" fill="none" stroke="#8b5cf6" stroke-width="1.2" />
                      </svg>
                      <svg v-if="modelB.outfit === 'office'" viewBox="0 0 100 200" class="clothing-svg-glow office-color">
                        <path d="M 32 44 L 68 44 L 68 103 L 32 103 Z" fill="rgba(245, 158, 11, 0.08)" stroke="#f59e0b" stroke-width="1.5" />
                        <path d="M 42 44 L 50 54 L 58 44" fill="none" stroke="#f59e0b" stroke-width="1.2" />
                      </svg>
                    </div>

                    <!-- BOTTOM CLOTHING LAYER -->
                    <div class="layer-bottom">
                      <svg v-if="modelB.outfit === 'sporty'" viewBox="0 0 100 200" class="clothing-svg-glow sporty-color">
                        <path d="M 38 105 L 62 105 L 61 180 L 51 180 L 51 130 L 49 130 L 49 180 L 39 180 Z" fill="rgba(16, 185, 129, 0.05)" stroke="#10b981" stroke-width="1.5" />
                      </svg>
                      <svg v-if="modelB.outfit === 'casual'" viewBox="0 0 100 200" class="clothing-svg-glow casual-color">
                        <path d="M 37 105 L 63 105 L 61 180 L 52 180 L 52 130 L 48 130 L 48 180 L 39 180 Z" fill="rgba(59, 130, 246, 0.05)" stroke="#3b82f6" stroke-width="1.5" />
                      </svg>
                      <svg v-if="modelB.outfit === 'streetwear'" viewBox="0 0 100 200" class="clothing-svg-glow streetwear-color">
                        <path d="M 36 105 L 64 105 L 62 181 L 52 181 L 52 130 L 48 130 L 48 181 L 38 181 Z" fill="rgba(139, 92, 246, 0.05)" stroke="#8b5cf6" stroke-width="1.5" />
                        <path d="M 34 135 H 38 V 145 H 34 Z M 62 135 H 66 V 145 H 62 Z" fill="#8b5cf6" />
                      </svg>
                      <svg v-if="modelB.outfit === 'office'" viewBox="0 0 100 200" class="clothing-svg-glow office-color">
                        <path d="M 37 105 L 63 105 L 61 181 L 53 181 L 53 128 L 47 128 L 47 181 L 39 181 Z" fill="rgba(245, 158, 11, 0.05)" stroke="#f59e0b" stroke-width="1.5" />
                      </svg>
                    </div>

                    <!-- REAL SHOES LAYER -->
                    <div class="layer-shoes-hologram">
                      <img 
                        :src="getModelShoeImage(modelB.colorId)" 
                        alt="Giày Trái" 
                        class="mannequin-shoe-img-hologram left-foot-holo" 
                      />
                      <img 
                        :src="getModelShoeImage(modelB.colorId)" 
                        alt="Giày Phải" 
                        class="mannequin-shoe-img-hologram right-foot-holo mirrored" 
                      />
                    </div>
                  </div>
                </div>

                <!-- Customizations Panel for Model B -->
                <div class="mannequin-configs">
                  <div class="config-group">
                    <span class="cfg-lbl">Giới tính mô hình 3D:</span>
                    <div class="cfg-buttons">
                      <button 
                        @click="changeGenderB('NAM')" 
                        :class="['cfg-btn', { active: modelB.gender === 'NAM' }]"
                      >
                        Nam 3D
                      </button>
                      <button 
                        @click="changeGenderB('NỮ')" 
                        :class="['cfg-btn', { active: modelB.gender === 'NỮ' }]"
                      >
                        Nữ 3D
                      </button>
                    </div>
                  </div>

                  <div class="config-group">
                    <span class="cfg-lbl">Phong cách thời trang:</span>
                    <div class="cfg-buttons outfit-buttons">
                      <button 
                        v-for="outfit in outfitPresets"
                        :key="outfit.id"
                        @click="modelB.outfit = outfit.id"
                        :class="['cfg-btn', { active: modelB.outfit === outfit.id }]"
                      >
                        {{ outfit.name }}
                      </button>
                    </div>
                  </div>

                  <div class="config-group">
                    <span class="cfg-lbl">Màu giày thật đeo thử:</span>
                    <div class="cfg-colors">
                      <button
                        v-for="color in productColors"
                        :key="color.id"
                        class="cfg-color-swatch"
                        :style="{ backgroundColor: color.hex }"
                        :class="{ active: modelB.colorId === color.id }"
                        @click="modelB.colorId = color.id"
                        :title="color.name"
                      ></button>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- Mannequin action buttons -->
            <div class="studio-bottom-actions">
              <button @click="handleAddCurrentToCart" class="btn-studio-add-cart">
                🛒 Mua sản phẩm này
              </button>
            </div>
          </div>

          <!-- AI FASHION STYLIST EVALUATION PANEL -->
          <div class="fitting-stylist-panel">
            <h4 class="stylist-title">🤖 AI Fashion Stylist</h4>
            <p class="stylist-intro">Nhận đánh giá và lời khuyên phối đồ chuyên sâu từ Trợ lý ảo AI</p>
            
            <div class="stylist-eval-selector" v-if="isSplitScreen">
              <span>Đánh giá mô hình:</span>
              <div class="eval-toggle">
                <button 
                  @click="activeEvalModel = 'A'" 
                  :class="['eval-toggle-btn', { active: activeEvalModel === 'A' }]"
                >
                  Mô hình A
                </button>
                <button 
                  @click="activeEvalModel = 'B'" 
                  :class="['eval-toggle-btn', { active: activeEvalModel === 'B' }]"
                >
                  Mô hình B
                </button>
              </div>
            </div>

            <button 
              @click="askAiStylist" 
              class="btn-trigger-ai-stylist"
              :disabled="isAiLoading"
            >
              {{ isAiLoading ? 'AI đang phân tích set đồ...' : '👔 Đánh Giá Set Đồ Này' }}
            </button>

            <!-- Loading Spinner -->
            <div v-if="isAiLoading" class="ai-loader-box">
              <div class="pulsing-radar"></div>
              <p>AI đang đánh giá sự tương thích màu sắc và phong cách...</p>
            </div>

            <!-- Stylist Response Card -->
            <div v-else-if="aiResult" class="ai-result-card animate-card">
              <div class="ai-score-container">
                <div class="ai-score-ring" :style="scoreRingStyle">
                  <span class="score-number">{{ aiResult.score }}</span>
                  <span class="score-label">Độ hợp gu</span>
                </div>
              </div>

              <div class="stylist-bubble">
                <h5>💬 Nhận xét của Stylist:</h5>
                <p>{{ aiResult.comment }}</p>
              </div>

              <div class="accessories-box" v-if="aiResult.accessories && aiResult.accessories.length > 0">
                <h5>👜 Phụ kiện khuyên dùng:</h5>
                <ul class="acc-list">
                  <li v-for="(item, idx) in aiResult.accessories" :key="idx">
                    {{ item }}
                  </li>
                </ul>
              </div>
            </div>
            
            <!-- Default Placeholder -->
            <div v-else class="ai-stylist-placeholder">
              <span class="t-icon">👔</span>
              <p>Vui lòng nhấp nút <strong>"Đánh Giá Set Đồ Này"</strong> để AI Stylist chấm điểm và đưa ra lời khuyên thời trang!</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </transition>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue';
import * as chatService from '../services/chatService';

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

const isSplitScreen = ref(false);
const activeEvalModel = ref('A'); // A, B
const isAiLoading = ref(false);
const aiResult = ref(null);

const outfitPresets = [
  { id: 'sporty', name: 'Sporty' },
  { id: 'casual', name: 'Casual' },
  { id: 'streetwear', name: 'Streetwear' },
  { id: 'office', name: 'Office' }
];

// Model A State
const modelA = reactive({
  gender: 'NAM',
  outfit: 'sporty',
  colorId: null
});

// Model B State
const modelB = reactive({
  gender: 'NAM',
  outfit: 'casual',
  colorId: null
});

// Colors list helper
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

// Watch inputs
watch(() => props.currentVariant, (newVal) => {
  if (newVal && newVal.idMauSac) {
    if (modelA.colorId === null) {
      modelA.colorId = newVal.idMauSac;
    }
    if (modelB.colorId === null) {
      modelB.colorId = newVal.idMauSac;
    }
  }
}, { immediate: true });

// Dynamic hologram glow colors depending on gender selection
const neonColorA = computed(() => modelA.gender === 'NAM' ? '#3b82f6' : '#ec4899');
const neonColorB = computed(() => modelB.gender === 'NAM' ? '#3b82f6' : '#ec4899');

function changeGenderA(gender) {
  modelA.gender = gender;
  document.documentElement.style.setProperty('--neon-color-a', gender === 'NAM' ? '#3b82f6' : '#ec4899');
}

function changeGenderB(gender) {
  modelB.gender = gender;
  document.documentElement.style.setProperty('--neon-color-b', gender === 'NAM' ? '#3b82f6' : '#ec4899');
}

function getModelShoeImage(colorId) {
  if (colorId && props.product.hinhAnhList) {
    const spec = props.product.hinhAnhList.find(img => img.idMauSac === colorId);
    if (spec) return resolveUrl(spec.duongDanAnh);
  }
  
  if (props.product.hinhAnhList && props.product.hinhAnhList.length > 0) {
    const main = props.product.hinhAnhList.find(img => img.laAnhChinh) || props.product.hinhAnhList[0];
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

function enableSplitScreen() {
  isSplitScreen.value = true;
  modelB.gender = modelA.gender;
  modelB.colorId = modelA.colorId;
  modelB.outfit = modelA.outfit === 'sporty' ? 'casual' : 'sporty';
}

function closeModal() {
  emit('update:modelValue', false);
}

// Dial style ring for score display
const scoreRingStyle = computed(() => {
  if (!aiResult.value) return {};
  const score = aiResult.value.score || 0;
  let color = '#ef4444';
  if (score >= 90) color = '#10b981';
  else if (score >= 80) color = '#3b82f6';
  else if (score >= 70) color = '#f59e0b';
  
  return {
    borderColor: color,
    boxShadow: `0 0 15px ${color}33`
  };
});

async function askAiStylist() {
  isAiLoading.value = true;
  aiResult.value = null;

  const currentModel = (isSplitScreen.value && activeEvalModel.value === 'B') ? modelB : modelA;
  const colorObj = productColors.value.find(c => c.id === currentModel.colorId);
  const colorName = colorObj ? colorObj.name : 'Mặc định';

  try {
    const response = await chatService.evaluateStylist({
      shoeName: props.product.tenSanPham,
      color: colorName,
      gender: currentModel.gender,
      outfitType: currentModel.outfit
    });
    
    let rawData = response.data;
    if (typeof rawData === 'string') {
      rawData = JSON.parse(rawData);
    }
    aiResult.value = rawData;
  } catch (error) {
    console.error('Lỗi khi gọi AI Stylist:', error);
    aiResult.value = {
      score: 85,
      comment: `Hệ thống AI Stylist nhận thấy cách phối đôi giày ${props.product.tenSanPham} màu ${colorName} cùng phong cách ${currentModel.outfit.toUpperCase()} rất thích hợp và năng động. Hãy thử kết hợp cùng các phụ kiện bổ trợ phía dưới!`,
      accessories: ['Đồng hồ thông minh', 'Tất cổ cao màu trắng', 'Mũ thể thao trơn']
    };
  } finally {
    isAiLoading.value = false;
  }
}

function handleAddCurrentToCart() {
  const currentModel = (isSplitScreen.value && activeEvalModel.value === 'B') ? modelB : modelA;
  const matchedVariant = props.product.bienTheList.find(v => v.idMauSac === currentModel.colorId);
  if (matchedVariant) {
    emit('change-variant', matchedVariant);
  }
  emit('add-to-cart');
}

onMounted(() => {
  if (productColors.value.length > 0) {
    modelA.colorId = productColors.value[0].id;
    modelB.colorId = productColors.value[0].id;
  }
  // Initialize neon variables
  document.documentElement.style.setProperty('--neon-color-a', '#3b82f6');
  document.documentElement.style.setProperty('--neon-color-b', '#3b82f6');
});
</script>

<style scoped>
:root {
  --neon-color-a: #3b82f6;
  --neon-color-b: #3b82f6;
}

.fitting-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(15, 23, 42, 0.94);
  backdrop-filter: blur(8px);
  z-index: 99999;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: system-ui, -apple-system, sans-serif;
  color: #f8fafc;
}

.fitting-card {
  background-color: #0f172a;
  border: 1px solid #1e293b;
  border-radius: 24px;
  width: 960px;
  max-width: 95%;
  height: 620px;
  max-height: 92vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.7);
  position: relative;
  overflow: hidden;
}

.fitting-close-btn {
  position: absolute;
  top: 15px;
  right: 20px;
  background: transparent;
  border: none;
  color: #94a3b8;
  font-size: 32px;
  cursor: pointer;
  line-height: 1;
  z-index: 20;
}

.fitting-close-btn:hover {
  color: #ffffff;
}

.fitting-header {
  padding: 20px 25px 15px;
  border-bottom: 1px solid #1e293b;
}

.fitting-title {
  margin: 0;
  font-size: 19px;
  font-weight: 850;
  background: linear-gradient(135deg, #a78bfa 0%, #3b82f6 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.fitting-subtitle {
  margin: 4px 0 0;
  font-size: 12px;
  color: #94a3b8;
}

/* BODY LAYOUT */
.fitting-body-layout {
  display: flex;
  flex-grow: 1;
  overflow: hidden;
  height: calc(100% - 80px);
}

/* LEFT STUDIO PANEL */
.fitting-studio-panel {
  flex-grow: 1;
  width: 60%;
  border-right: 1px solid #1e293b;
  padding: 15px 25px;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

.split-controls {
  display: flex;
  align-self: center;
  background-color: rgba(0, 0, 0, 0.35);
  border: 1px solid rgba(255,255,255,0.05);
  border-radius: 20px;
  padding: 3px;
  margin-bottom: 15px;
}

.split-btn {
  background-color: transparent;
  border: none;
  color: #cbd5e1;
  font-size: 11.5px;
  font-weight: 600;
  padding: 7px 16px;
  border-radius: 17px;
  cursor: pointer;
  transition: all 0.2s;
}

.split-btn.active {
  background-color: #3b82f6;
  color: white;
}

.mannequins-viewport {
  display: flex;
  justify-content: center;
  gap: 30px;
  flex-grow: 1;
  min-height: 250px;
}

.mannequins-viewport.split-view {
  gap: 15px;
}

.mannequin-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
  max-width: 320px;
}

.mannequin-label {
  font-size: 11px;
  font-weight: 700;
  color: #475569;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 8px;
}

/* Hologram Mannequin wrapper */
.mannequin-wrapper {
  width: 160px;
  height: 235px;
  position: relative;
  background-color: #0b0f19;
  border: 1px solid rgba(59, 130, 246, 0.15);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  box-shadow: 0 0 20px rgba(59, 130, 246, 0.1);
}

.mannequin-grid-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: 
    linear-gradient(rgba(59, 130, 246, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(59, 130, 246, 0.05) 1px, transparent 1px);
  background-size: 15px 15px;
  z-index: 1;
}

.mannequin-shadow {
  position: absolute;
  bottom: 8px;
  width: 70px;
  height: 6px;
  background-color: rgba(59, 130, 246, 0.3);
  border-radius: 50%;
  filter: blur(4px);
  z-index: 2;
  animation: shadow-pulse 3s infinite ease-in-out;
}

@keyframes shadow-pulse {
  0% { transform: scale(1); opacity: 0.3; }
  50% { transform: scale(1.15); opacity: 0.5; }
  100% { transform: scale(1); opacity: 0.3; }
}

.mannequin-figure {
  width: 100%;
  height: 100%;
  position: relative;
  display: flex;
  justify-content: center;
  z-index: 3;
}

.svg-mannequin-hologram {
  width: 100%;
  height: 100%;
  position: absolute;
  top: 0;
  left: 0;
  z-index: 4;
}

/* Neon glow variables A & B mapping */
.mannequin-container:nth-child(1) .svg-mannequin-hologram {
  --neon-color: var(--neon-color-a, #3b82f6);
}

.mannequin-container:nth-child(2) .svg-mannequin-hologram {
  --neon-color: var(--neon-color-b, #3b82f6);
}

.neon-glow-joint {
  fill: none;
  stroke: var(--neon-color);
  stroke-width: 1;
  filter: drop-shadow(0 0 2px var(--neon-color));
}

.neon-line {
  filter: drop-shadow(0 0 2px var(--neon-color));
}

/* Clothing SVG Overlays */
.clothing-svg-glow {
  width: 100%;
  height: 100%;
  position: absolute;
  top: 0;
  left: 0;
  z-index: 5;
  filter: drop-shadow(0 0 3px currentColor);
}

.sporty-color {
  color: #10b981;
}

.casual-color {
  color: #3b82f6;
}

.streetwear-color {
  color: #8b5cf6;
}

.office-color {
  color: #f59e0b;
}

/* Scanning Radar Ring styling */
.scanning-radar-ring {
  position: absolute;
  left: 10%;
  width: 80%;
  height: 4px;
  background: linear-gradient(90deg, transparent, #3b82f6, transparent);
  box-shadow: 0 0 10px #3b82f6;
  z-index: 6;
  opacity: 0.6;
  animation: radar-sweep 4s infinite linear;
}

@keyframes radar-sweep {
  0% { top: 10%; }
  50% { top: 90%; }
  100% { top: 10%; }
}

/* Real shoes overlay inside hologram feet */
.layer-shoes-hologram {
  position: absolute;
  bottom: 8px;
  width: 100%;
  display: flex;
  justify-content: center;
  gap: 12px;
  z-index: 8;
}

.mannequin-shoe-img-hologram {
  width: 38px;
  height: auto;
  filter: drop-shadow(0 4px 8px rgba(0,0,0,0.6));
  pointer-events: none;
}

.mannequin-shoe-img-hologram.mirrored {
  transform: scaleX(-1);
}

/* Mannequin Config Panels */
.mannequin-configs {
  width: 100%;
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.config-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.cfg-lbl {
  font-size: 10.5px;
  font-weight: 600;
  color: #64748b;
}

.cfg-buttons {
  display: flex;
  background-color: rgba(0, 0, 0, 0.35);
  border-radius: 6px;
  padding: 2px;
  border: 1px solid rgba(255,255,255,0.03);
}

.outfit-buttons {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 2px;
}

.cfg-btn {
  background-color: transparent;
  border: none;
  color: #94a3b8;
  font-size: 10.5px;
  font-weight: 550;
  padding: 5px 0;
  border-radius: 4px;
  cursor: pointer;
  text-align: center;
  transition: all 0.2s;
}

.cfg-btn.active {
  background-color: #1e293b;
  color: #3b82f6;
  font-weight: 700;
  box-shadow: 0 1px 3px rgba(0,0,0,0.2);
}

.cfg-colors {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.cfg-color-swatch {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  border: 1.5px solid transparent;
  cursor: pointer;
  padding: 0;
  box-shadow: 0 0 3px rgba(0,0,0,0.5);
  transition: transform 0.2s;
}

.cfg-color-swatch.active {
  border-color: #ffffff;
  transform: scale(1.15);
}

.studio-bottom-actions {
  margin-top: auto;
  border-top: 1px solid #1e293b;
  padding-top: 10px;
  display: flex;
  justify-content: center;
}

.btn-studio-add-cart {
  background-color: #10b981;
  color: white;
  border: none;
  border-radius: 10px;
  padding: 10px 30px;
  font-weight: 700;
  font-size: 12.5px;
  cursor: pointer;
  box-shadow: 0 4px 10px rgba(16, 185, 129, 0.25);
  transition: all 0.2s;
}

.btn-studio-add-cart:hover {
  background-color: #059669;
}

/* RIGHT AI STYLIST PANEL */
.fitting-stylist-panel {
  width: 40%;
  background-color: rgba(30, 41, 59, 0.2);
  padding: 20px 25px;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

.stylist-title {
  margin: 0;
  font-size: 16px;
  font-weight: 800;
  color: #ffffff;
}

.stylist-intro {
  margin: 4px 0 20px;
  font-size: 11.5px;
  color: #94a3b8;
  line-height: 1.4;
}

.stylist-eval-selector {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #cbd5e1;
  margin-bottom: 15px;
  border-bottom: 1px dashed #1e293b;
  padding-bottom: 10px;
}

.eval-toggle {
  display: flex;
  background-color: rgba(0,0,0,0.2);
  border-radius: 6px;
  padding: 2px;
}

.eval-toggle-btn {
  background-color: transparent;
  border: none;
  color: #94a3b8;
  font-size: 10.5px;
  padding: 4px 10px;
  border-radius: 4px;
  cursor: pointer;
}

.eval-toggle-btn.active {
  background-color: #ffffff;
  color: #0f172a;
}

.btn-trigger-ai-stylist {
  background: linear-gradient(135deg, #8b5cf6 0%, #3b82f6 100%);
  color: white;
  border: none;
  border-radius: 10px;
  padding: 12px 0;
  font-weight: 750;
  font-size: 13px;
  cursor: pointer;
  width: 100%;
  box-shadow: 0 4px 15px rgba(139, 92, 246, 0.3);
  margin-bottom: 20px;
  transition: all 0.2s;
}

.btn-trigger-ai-stylist:hover {
  background: linear-gradient(135deg, #7c3aed 0%, #2563eb 100%);
  box-shadow: 0 6px 18px rgba(139, 92, 246, 0.45);
}

.ai-loader-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
  text-align: center;
  padding: 40px 10px;
}

.pulsing-radar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: rgba(139, 92, 246, 0.2);
  border: 2px solid #8b5cf6;
  animation: radar-pulse 1.5s infinite ease-in-out;
}

@keyframes radar-pulse {
  0% { transform: scale(0.9); opacity: 0.8; }
  50% { transform: scale(1.15); opacity: 0.4; }
  100% { transform: scale(0.9); opacity: 0.8; }
}

.ai-loader-box p {
  margin: 0;
  font-size: 11.5px;
  color: #94a3b8;
  max-width: 200px;
  line-height: 1.4;
}

.ai-stylist-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex-grow: 1;
  text-align: center;
  padding: 40px 20px;
  border: 1px dashed #1e293b;
  border-radius: 16px;
  margin-top: 10px;
  opacity: 0.65;
}

.ai-stylist-placeholder .t-icon {
  font-size: 40px;
  margin-bottom: 10px;
}

.ai-stylist-placeholder p {
  font-size: 12px;
  color: #94a3b8;
  margin: 0;
  max-width: 220px;
  line-height: 1.5;
}

/* Stylist Evaluation Result Card */
.ai-result-card {
  display: flex;
  flex-direction: column;
  gap: 15px;
  flex-grow: 1;
}

.animate-card {
  animation: fade-slide-up 0.4s ease forwards;
}

@keyframes fade-slide-up {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.ai-score-container {
  display: flex;
  justify-content: center;
  margin: 10px 0;
}

.ai-score-ring {
  width: 90px;
  height: 90px;
  border-radius: 50%;
  border: 4px solid #10b981;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: rgba(15, 23, 42, 0.4);
}

.score-number {
  font-size: 26px;
  font-weight: 850;
  line-height: 1;
  margin-bottom: 2px;
}

.score-label {
  font-size: 9px;
  text-transform: uppercase;
  color: #94a3b8;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.stylist-bubble {
  background-color: #1e293b;
  border: 1px solid rgba(255,255,255,0.05);
  border-radius: 14px;
  padding: 15px;
  box-shadow: 0 4px 10px rgba(0,0,0,0.15);
}

.stylist-bubble h5, .accessories-box h5 {
  margin: 0 0 8px;
  font-size: 12.5px;
  font-weight: 700;
  color: #cbd5e1;
}

.stylist-bubble p {
  margin: 0;
  font-size: 12px;
  color: #cbd5e1;
  line-height: 1.5;
}

.accessories-box {
  background-color: rgba(59, 130, 246, 0.05);
  border: 1px solid rgba(59, 130, 246, 0.15);
  border-radius: 14px;
  padding: 15px;
}

.acc-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.acc-list li {
  font-size: 11.5px;
  color: #93c5fd;
  display: flex;
  align-items: center;
  gap: 8px;
}

.acc-list li::before {
  content: '✦';
  color: #60a5fa;
  font-size: 10px;
}

/* Animations */
.fade-enter-active, .fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from, .fade-leave-to {
  opacity: 0;
}
</style>
