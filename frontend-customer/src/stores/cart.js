import { defineStore } from 'pinia';
import { ref, computed } from 'vue';

export const useCartStore = defineStore('cart', () => {
  const items = ref(JSON.parse(localStorage.getItem('cart_items') || '[]'));
  
  // Unique persistent session ID for the shopping cart
  const cartSessionId = ref(localStorage.getItem('cart_session_id') || '');
  if (!cartSessionId.value) {
    cartSessionId.value = 'session_' + Math.random().toString(36).substring(2, 15) + '_' + Date.now();
    localStorage.setItem('cart_session_id', cartSessionId.value);
  }

  // Map of total reserved quantities for each variant across all customer sessions
  const totalReservedMap = ref({});

  const totalItemsCount = computed(() => {
    return items.value.reduce((total, item) => total + item.quantity, 0);
  });

  const totalPrice = computed(() => {
    return items.value.reduce((total, item) => total + (item.giaBan || item.price) * item.quantity, 0);
  });

  // Connect to SSE stock stream
  let eventSource = null;
  function initStockStream() {
    if (eventSource) return;
    
    try {
      eventSource = new EventSource(`http://localhost:8080/api/online-cart/stock-stream?sessionId=${cartSessionId.value}`, { withCredentials: true });
      
      eventSource.addEventListener('initial-state', (event) => {
        try {
          const data = JSON.parse(event.data);
          console.log('[SSE] Nhận dữ liệu tồn kho khởi tạo:', data);
          totalReservedMap.value = data;
        } catch (err) {
          console.error('Error parsing initial stock state:', err);
        }
      });

      eventSource.addEventListener('stock-update', (event) => {
        try {
          const data = JSON.parse(event.data);
          console.log('[SSE] Cập nhật số lượng giữ hàng:', data);
          totalReservedMap.value = {
            ...totalReservedMap.value,
            [data.variantId]: data.totalReserved
          };
        } catch (err) {
          console.error('Error parsing stock update event:', err);
        }
      });

      eventSource.onerror = (err) => {
        console.warn('SSE stock connection lost. Reconnecting in 5 seconds...', err);
        if (eventSource) {
          eventSource.close();
          eventSource = null;
        }
        setTimeout(initStockStream, 5000);
      };

      // Register existing cart items with the backend on startup
      if (Array.isArray(items.value)) {
        items.value.forEach(item => {
          if (item) {
            reserveStock(item.variantId || item.id, item.quantity);
          }
        });
      }
    } catch (e) {
      console.error('Failed to initialize EventSource stock stream:', e);
      setTimeout(initStockStream, 5000);
    }
  }

  // API Call to reserve stock in backend
  async function reserveStock(variantId, quantity) {
    if (!variantId) return;
    try {
      await fetch('http://localhost:8080/api/online-cart/reserve', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          sessionId: cartSessionId.value,
          variantId: variantId,
          quantity: quantity
        })
      });
    } catch (err) {
      console.error('Error reserving stock in backend:', err);
    }
  }

  // API Call to release stock in backend
  async function releaseStock(variantId) {
    if (!variantId) return;
    try {
      await fetch('http://localhost:8080/api/online-cart/release', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          sessionId: cartSessionId.value,
          variantId: variantId
        })
      });
    } catch (err) {
      console.error('Error releasing stock in backend:', err);
    }
  }

  // API Call to release entire cart session
  async function releaseSession() {
    try {
      await fetch('http://localhost:8080/api/online-cart/release-session', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          sessionId: cartSessionId.value
        })
      });
    } catch (err) {
      console.error('Error releasing session in backend:', err);
    }
  }

  function addToCart(product, quantity = 1) {
    const key = product.variantId || product.id;
    const existingItem = items.value.find(item => (item.variantId || item.id) == key);
    const stock = product.soLuongTon !== undefined ? product.soLuongTon : 9999;
    
    let finalQty = quantity;
    if (existingItem) {
      const newQty = existingItem.quantity + quantity;
      if (newQty > stock) {
        existingItem.quantity = stock;
        finalQty = stock;
        alert(`Số lượng sản phẩm trong giỏ hàng đã được tự động điều chỉnh về giới hạn tồn kho tối đa (${stock} sản phẩm).`);
      } else {
        existingItem.quantity = newQty;
        finalQty = newQty;
      }
    } else {
      finalQty = Math.min(quantity, stock);
      items.value.unshift({
        id: product.id,
        variantId: product.variantId || null,
        tenSanPham: product.tenSanPham || product.name,
        maSku: product.maSku || product.sku,
        giaBan: product.giaBan || product.price,
        anhChinh: product.anhChinh || product.imageUrl || '',
        quantity: finalQty,
        soLuongTon: stock
      });
    }
    saveToLocalStorage();
    reserveStock(key, finalQty);
  }

  function updateQuantity(itemKey, quantity) {
    const item = items.value.find(item => (item.variantId || item.id) == itemKey);
    if (item) {
      const stock = item.soLuongTon !== undefined ? item.soLuongTon : 9999;
      let finalQty = quantity;
      if (quantity > stock) {
        alert(`Rất tiếc! Số lượng hàng khả dụng không đủ. Sản phẩm này chỉ còn tối đa ${stock} sản phẩm trong kho.`);
        item.quantity = stock;
        finalQty = stock;
      } else {
        item.quantity = quantity;
      }
      if (item.quantity <= 0) {
        removeFromCart(itemKey);
      } else {
        saveToLocalStorage();
        reserveStock(itemKey, finalQty);
      }
    }
  }

  function updateStock(variantId, stock) {
    const item = items.value.find(item => item.variantId == variantId);
    if (item) {
      item.soLuongTon = stock;
      if (item.quantity > stock) {
        item.quantity = stock;
      }
      saveToLocalStorage();
    }
  }

  function removeFromCart(itemKey) {
    items.value = items.value.filter(item => (item.variantId || item.id) != itemKey);
    saveToLocalStorage();
    releaseStock(itemKey);
  }

  function clearCart() {
    items.value = [];
    saveToLocalStorage();
    releaseSession();
  }

  function saveToLocalStorage() {
    localStorage.setItem('cart_items', JSON.stringify(items.value));
  }

  return {
    items,
    cartSessionId,
    totalReservedMap,
    totalItemsCount,
    totalPrice,
    initStockStream,
    reserveStock,
    releaseStock,
    releaseSession,
    addToCart,
    updateQuantity,
    updateStock,
    removeFromCart,
    clearCart,
  };
});
