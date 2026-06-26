import { defineStore } from 'pinia';
import { ref, computed, watch } from 'vue';
import { useAuthStore } from './auth';

export const usePosStore = defineStore('pos', () => {
  const authStore = useAuthStore();
  const username = computed(() => authStore.user?.tenDangNhap || 'guest');

  const activeTabId = ref(1);
  const tabs = ref([
    {
      id: 1,
      name: 'Hóa đơn 1',
      cart: [],
      selectedCustomerId: null,
      customerCash: null,
      customerType: 'guest',
      guestName: '',
      guestPhone: '',
      billingForm: {
        paymentMethod: 'Tiền mặt',
        note: '',
        discount: 0,
        voucherCode: '',
        appliedVoucher: null
      }
    }
  ]);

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
      tabs.value = JSON.parse(savedTabs);
    } else {
      // Initialize with a default clean tab
      tabs.value = [
        {
          id: 1,
          name: 'Hóa đơn 1',
          cart: [],
          selectedCustomerId: null,
          customerCash: null,
          customerType: 'guest',
          guestName: '',
          guestPhone: '',
          billingForm: {
            paymentMethod: 'Tiền mặt',
            note: '',
            discount: 0,
            voucherCode: '',
            appliedVoucher: null
          }
        }
      ];
    }

    if (savedActiveTabId) {
      activeTabId.value = parseInt(savedActiveTabId);
    } else {
      activeTabId.value = 1;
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
