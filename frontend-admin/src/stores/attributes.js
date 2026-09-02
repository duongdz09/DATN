import { defineStore } from 'pinia';
import { ref } from 'vue';
import api from '../utils/api';

export const useAttributeStore = defineStore('attributes', () => {
  const brands = ref([]);
  const categories = ref([]);
  const soles = ref([]);
  const materials = ref([]);
  const collars = ref([]);
  const sizes = ref([]);
  const colors = ref([]);
  
  const isLoaded = ref(false);
  const loading = ref(false);

  async function fetchAllAttributes(forceRefresh = false) {
    if (isLoaded.value && !forceRefresh) {
      return {
        brands: brands.value,
        categories: categories.value,
        soles: soles.value,
        materials: materials.value,
        collars: collars.value,
        sizes: sizes.value,
        colors: colors.value,
      };
    }

    loading.value = true;
    try {
      const [
        brandsRes,
        categoriesRes,
        solesRes,
        materialsRes,
        collarsRes,
        sizesRes,
        colorsRes,
      ] = await Promise.allSettled([
        api.get('/admin/attributes/brands'),
        api.get('/admin/attributes/categories'),
        api.get('/admin/attributes/soles'),
        api.get('/admin/attributes/materials'),
        api.get('/admin/attributes/collars'),
        api.get('/admin/attributes/sizes'),
        api.get('/admin/attributes/colors'),
      ]);

      if (brandsRes.status === 'fulfilled') {
        const raw = Array.isArray(brandsRes.value.data) ? brandsRes.value.data : [];
        brands.value = raw.map(b => ({ ...b, id: b.id, name: b.name || b.tenThuongHieu || 'Chưa đặt tên' }));
      }
      if (categoriesRes.status === 'fulfilled') {
        const raw = Array.isArray(categoriesRes.value.data) ? categoriesRes.value.data : [];
        categories.value = raw.map(c => ({ ...c, id: c.id, name: c.name || c.tenDanhMuc || 'Chưa đặt tên' }));
      }
      if (solesRes.status === 'fulfilled') {
        const raw = Array.isArray(solesRes.value.data) ? solesRes.value.data : [];
        soles.value = raw.map(s => ({ ...s, id: s.id, name: s.name || s.tenDeGiay || 'Chưa đặt tên' }));
      }
      if (materialsRes.status === 'fulfilled') {
        const raw = Array.isArray(materialsRes.value.data) ? materialsRes.value.data : [];
        materials.value = raw.map(m => ({ ...m, id: m.id, name: m.name || m.tenChatLieu || 'Chưa đặt tên' }));
      }
      if (collarsRes.status === 'fulfilled') {
        const raw = Array.isArray(collarsRes.value.data) ? collarsRes.value.data : [];
        collars.value = raw.map(col => ({ ...col, id: col.id, name: col.name || col.tenCoGiay || 'Chưa đặt tên' }));
      }
      if (sizesRes.status === 'fulfilled') {
        const raw = Array.isArray(sizesRes.value.data) ? sizesRes.value.data : [];
        sizes.value = raw.map(sz => ({ ...sz, id: sz.id, value: sz.value !== undefined ? sz.value : sz.giaTri, name: String(sz.value !== undefined ? sz.value : sz.giaTri) }));
      }
      if (colorsRes.status === 'fulfilled') {
        const raw = Array.isArray(colorsRes.value.data) ? colorsRes.value.data : [];
        colors.value = raw.map(cl => ({ ...cl, id: cl.id, name: cl.name || cl.tenMau || 'Chưa đặt tên', hex: cl.hex || cl.maHex }));
      }

      isLoaded.value = true;
    } catch (err) {
      console.error('Lỗi tải danh mục thuộc tính:', err);
    } finally {
      loading.value = false;
    }

    return {
      brands: brands.value,
      categories: categories.value,
      soles: soles.value,
      materials: materials.value,
      collars: collars.value,
      sizes: sizes.value,
      colors: colors.value,
    };
  }

  return {
    brands,
    categories,
    soles,
    materials,
    collars,
    sizes,
    colors,
    isLoaded,
    loading,
    fetchAllAttributes,
  };
});
