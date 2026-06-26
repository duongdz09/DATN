import { defineStore } from 'pinia';
import { ref, computed } from 'vue';

export const useCartStore = defineStore('cart', () => {
  const items = ref(JSON.parse(localStorage.getItem('cart_items') || '[]'));

  const totalItemsCount = computed(() => {
    return items.value.reduce((total, item) => total + item.quantity, 0);
  });

  const totalPrice = computed(() => {
    return items.value.reduce((total, item) => total + (item.giaBan || item.price) * item.quantity, 0);
  });

  function addToCart(product, quantity = 1) {
    const key = product.variantId || product.id;
    const existingItem = items.value.find(item => (item.variantId || item.id) === key);
    if (existingItem) {
      existingItem.quantity += quantity;
    } else {
      items.value.push({
        id: product.id,
        variantId: product.variantId || null,
        tenSanPham: product.tenSanPham || product.name,
        maSku: product.maSku || product.sku,
        giaBan: product.giaBan || product.price,
        anhChinh: product.anhChinh || product.imageUrl || '',
        quantity: quantity
      });
    }
    saveToLocalStorage();
  }

  function updateQuantity(itemKey, quantity) {
    const item = items.value.find(item => (item.variantId || item.id) === itemKey);
    if (item) {
      item.quantity = quantity;
      if (item.quantity <= 0) {
        removeFromCart(itemKey);
      } else {
        saveToLocalStorage();
      }
    }
  }

  function removeFromCart(itemKey) {
    items.value = items.value.filter(item => (item.variantId || item.id) !== itemKey);
    saveToLocalStorage();
  }

  function clearCart() {
    items.value = [];
    saveToLocalStorage();
  }

  function saveToLocalStorage() {
    localStorage.setItem('cart_items', JSON.stringify(items.value));
  }

  return {
    items,
    totalItemsCount,
    totalPrice,
    addToCart,
    updateQuantity,
    removeFromCart,
    clearCart,
  };
});
