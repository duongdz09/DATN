import { defineStore } from 'pinia';
import { ref, computed, watch } from 'vue';
import { useAuthStore } from './auth';

export const createDefaultTab = (id = 1, name = 'Hóa đơn 1') => ({
  id,
  name,
  cart: [],
  selectedCustomerId: null,
  customerCash: null,
  customerType: 'guest',
  guestName: '',
  guestPhone: '',
  billingForm: {
    paymentMethod: 'Tiền mặt', // 'Tiền mặt' | 'Chuyển khoản VietQR' | 'Kết hợp (Tiền mặt + Chuyển khoản)'
    splitCashAmount: null,
    note: '',
    discount: 0,
    voucherCode: '',
    appliedVoucher: null
  },
  shipping: {
    isDelivery: false,
    receiverName: '',
    receiverPhone: '',
    receiverEmail: '',
    selectedProvince: null,
    selectedWard: null,
    streetAddress: '',
    fullAddress: '',
    shippingCarrier: 'GHTK', // 'GHTK' | 'GHN'
    shippingFee: 30000,
    isManualShippingFee: false,
    shippingNote: '',
    paymentMode: 'PAID_COUNTER' // 'PAID_COUNTER' (Đã thanh toán tại quầy) | 'COD' (Thu tiền khi nhận hàng)
  }
});

export const usePosStore = defineStore('pos', () => {
  const authStore = useAuthStore();
  const username = computed(() => authStore.user?.tenDangNhap || 'guest');

  const activeTabId = ref(1);
  const tabs = ref([createDefaultTab(1, 'Hóa đơn 1')]);

  const saveTabs = () => {
    const key = `pos_tabs_${username.value}`;
    const activeKey = `pos_active_tab_id_${username.value}`;
    localStorage.setItem(key, JSON.stringify(tabs.value));
    localStorage.setItem(activeKey, activeTabId.value.toString());
  };

  const loadTabs = () => {
    const key = `pos_tabs_${username.value}`;
    const activeKey = `pos_active_tab_id_${username.value}`;
    const savedTabs = localStorage.getItem(key);
    const savedActiveTabId = localStorage.getItem(activeKey);

    if (savedTabs) {
      try {
        const parsed = JSON.parse(savedTabs);
        tabs.value = parsed.map((t, idx) => ({
          ...createDefaultTab(t.id || (idx + 1), t.name || `Hóa đơn ${idx + 1}`),
          ...t,
          billingForm: {
            ...createDefaultTab().billingForm,
            ...(t.billingForm || {})
          },
          shipping: {
            ...createDefaultTab().shipping,
            ...(t.shipping || {})
          }
        }));
      } catch (e) {
        tabs.value = [createDefaultTab(1, 'Hóa đơn 1')];
      }
    } else {
      // Initialize with a default clean tab
      tabs.value = [createDefaultTab(1, 'Hóa đơn 1')];
    }

    if (savedActiveTabId) {
      activeTabId.value = parseInt(savedActiveTabId);
    } else {
      activeTabId.value = tabs.value[0]?.id || 1;
    }
  };

  // Watch username changes to load corresponding user's tabs
  watch(username, () => {
    loadTabs();
  }, { immediate: true });

  // Watch tabs and activeTabId changes to persist to localStorage
  watch([tabs, activeTabId], () => {
    saveTabs();
  }, { deep: true });

  return {
    activeTabId,
    tabs,
    loadTabs,
    saveTabs
  };
});
