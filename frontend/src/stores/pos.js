import { defineStore } from 'pinia';
import { ref } from 'vue';

export const usePosStore = defineStore('pos', () => {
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

  return {
    activeTabId,
    tabs
  };
});
