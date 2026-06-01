import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
  withCredentials: true,
});

// Interceptor cho Request: đính kèm JWT token nếu có
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Interceptor cho Response: xử lý lỗi kết nối và lỗi 401
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const config = error.config;
    // Tự động kích hoạt Mock Data nếu backend offline (ERR_NETWORK / lỗi kết nối)
    const isNetworkError = !error.response || error.code === 'ERR_NETWORK';
    
    if (isNetworkError && config && config.url) {
      console.warn(`[API Mock Fallback] Backend offline. Sử dụng dữ liệu giả lập cho: ${config.url}`);
      
      const url = config.url;
      const method = config.method.toUpperCase();
      
      // 1. Endpoint lấy danh sách thuộc tính cho combobox
      if (url.includes('/admin/attributes')) {
        return {
          data: getMockAttributes(),
          status: 200,
          statusText: 'OK',
          headers: {},
          config
        };
      }
      
      // 2. Endpoint sản phẩm
      if (url.includes('/admin/products')) {
        if (method === 'GET') {
          // Lấy chi tiết sản phẩm: /admin/products/:id
          const matchDetail = url.match(/\/admin\/products\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            const product = getMockProductDetail(id);
            if (product) {
              return {
                data: product,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } else {
              return Promise.reject({
                response: {
                  status: 404,
                  data: { message: 'Không tìm thấy sản phẩm mock với ID: ' + id }
                }
              });
            }
          }
          
          // Lấy danh sách sản phẩm phân trang & bộ lọc
          const keyword = config.params?.keyword || '';
          const brandId = config.params?.brandId || null;
          const categoryId = config.params?.categoryId || null;
          const page = config.params?.page || 0;
          const size = config.params?.size || 10;
          
          const result = getMockProductsList(keyword, brandId, categoryId, page, size);
          return {
            data: result,
            status: 200,
            statusText: 'OK',
            headers: {},
            config
          };
        }
        
        // Thêm mới sản phẩm
        if (method === 'POST') {
          const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
          const newProduct = createMockProduct(payload);
          return {
            data: newProduct,
            status: 201,
            statusText: 'Created',
            headers: {},
            config
          };
        }
        
        // Cập nhật sản phẩm
        if (method === 'PUT') {
          const matchDetail = url.match(/\/admin\/products\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
            const updated = updateMockProduct(id, payload);
            return {
              data: updated,
              status: 200,
              statusText: 'OK',
              headers: {},
              config
            };
          }
        }
        
        // Ẩn (Xóa mềm) sản phẩm
        if (method === 'DELETE') {
          const matchDetail = url.match(/\/admin\/products\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            deleteMockProduct(id);
            return {
              status: 204,
              statusText: 'No Content',
              headers: {},
              config
            };
          }
        }
      }
    }
    
    // Xử lý lỗi hệ thống thông thường
    const status = error.response ? error.response.status : null;
    if (status === 401) {
      console.warn('Phiên đăng nhập hết hạn hoặc không có quyền truy cập.');
      localStorage.removeItem('token');
      localStorage.removeItem('user');
    }
    return Promise.reject(error);
  }
);

// --- CƠ SỞ DỮ LIỆU GIẢ LẬP LƯU TRÊN LOCALSTORAGE ---

function getMockAttributes() {
  return {
    brands: [
      { id: 1, name: 'Nike' },
      { id: 2, name: 'Adidas' },
      { id: 3, name: 'Puma' },
      { id: 4, name: "Biti's Hunter" }
    ],
    categories: [
      { id: 1, name: 'Giày Chạy Bộ' },
      { id: 2, name: 'Giày Bóng Rổ' },
      { id: 3, name: 'Giày Sneaker' },
      { id: 4, name: 'Giày Lười' }
    ],
    soles: [
      { id: 1, name: 'Đế Cao Su' },
      { id: 2, name: 'Đế Phylon' },
      { id: 3, name: 'Đế Carbon' },
      { id: 4, name: 'Đế TPU' }
    ],
    materials: [
      { id: 1, name: 'Da Thật' },
      { id: 2, name: 'Vải Lưới (Mesh)' },
      { id: 3, name: 'Da Lộn (Suede)' },
      { id: 4, name: 'Canvas' }
    ],
    collars: [
      { id: 1, name: 'Cổ Thấp (Low-top)' },
      { id: 2, name: 'Cổ Trung (Mid-top)' },
      { id: 3, name: 'Cổ Cao (High-top)' }
    ],
    sizes: [
      { id: 1, value: 38 },
      { id: 2, value: 39 },
      { id: 3, value: 40 },
      { id: 4, value: 41 },
      { id: 5, value: 42 },
      { id: 6, value: 43 }
    ],
    colors: [
      { id: 1, name: 'Trắng', hex: '#FFFFFF' },
      { id: 2, name: 'Đen', hex: '#000000' },
      { id: 3, name: 'Đỏ', hex: '#FF0000' },
      { id: 4, name: 'Xanh Dương', hex: '#0000FF' },
      { id: 5, name: 'Xám', hex: '#808080' }
    ]
  };
}

function initializeMockProducts() {
  const existing = localStorage.getItem('mock_products_db');
  if (existing) return JSON.parse(existing);
  
  const initial = [
    {
      id: 1,
      tenSanPham: 'Giày Thể Thao Nike Air Max 90',
      duongDanTinh: 'giay-the-thao-nike-air-max-90',
      idThuongHieu: 1,
      tenThuongHieu: 'Nike',
      idDanhMuc: 3,
      tenDanhMuc: 'Giày Sneaker',
      idDeGiay: 1,
      tenDeGiay: 'Đế Cao Su',
      idChatLieu: 2,
      tenChatLieu: 'Vải Lưới (Mesh)',
      idCoGiay: 1,
      tenCoGiay: 'Cổ Thấp (Low-top)',
      moTaChiTiet: 'Giày thể thao chạy bộ Nike Air Max 90 cao cấp, đệm khí êm ái, thích hợp hoạt động thể thao ngoài trời và đi làm hàng ngày.',
      khoiLuongGram: 380,
      tieuDeSeo: 'Giày Nike Air Max 90 Chính Hãng, Giá Tốt',
      moTaSeo: 'Mua Giày Nike Air Max 90 Chính Hãng đệm khí siêu êm ái, hỗ trợ vận chuyển nhanh toàn quốc.',
      trangThai: 1,
      hinhAnhList: [
        'https://images.unsplash.com/photo-1542291026-7eec264c27ff'
      ],
      bienTheList: [
        {
          id: 11,
          maSku: 'NKE-AM90-RED-40',
          idKichCo: 3,
          giaTriKichCo: 40,
          idMauSac: 3,
          tenMauSac: 'Đỏ',
          maHexMauSac: '#FF0000',
          giaNiemYet: 2800000,
          giaBan: 2500000,
          soLuongTon: 15,
          mucTonKhoToiThieu: 5
        },
        {
          id: 12,
          maSku: 'NKE-AM90-BLK-42',
          idKichCo: 5,
          giaTriKichCo: 42,
          idMauSac: 2,
          tenMauSac: 'Đen',
          maHexMauSac: '#000000',
          giaNiemYet: 2800000,
          giaBan: 2400000,
          soLuongTon: 22,
          mucTonKhoToiThieu: 5
        }
      ]
    },
    {
      id: 2,
      tenSanPham: 'Giày Chạy Bộ Adidas Ultraboost 22',
      duongDanTinh: 'giay-chay-bo-adidas-ultraboost-22',
      idThuongHieu: 2,
      tenThuongHieu: 'Adidas',
      idDanhMuc: 1,
      tenDanhMuc: 'Giày Chạy Bộ',
      idDeGiay: 2,
      tenDeGiay: 'Đế Phylon',
      idChatLieu: 2,
      tenChatLieu: 'Vải Lưới (Mesh)',
      idCoGiay: 1,
      tenCoGiay: 'Cổ Thấp (Low-top)',
      moTaChiTiet: 'Giày chạy bộ chuyên nghiệp Adidas Ultraboost 22 nâng tầm trải nghiệm chạy bộ hàng ngày của bạn.',
      khoiLuongGram: 310,
      tieuDeSeo: 'Giày Adidas Ultraboost 22 chính hãng',
      moTaSeo: 'Giày Adidas Ultraboost 22 đế Boost phản hồi lực cực tốt.',
      trangThai: 1,
      hinhAnhList: [
        'https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a'
      ],
      bienTheList: [
        {
          id: 21,
          maSku: 'ADI-UB22-WHT-39',
          idKichCo: 2,
          giaTriKichCo: 39,
          idMauSac: 1,
          tenMauSac: 'Trắng',
          maHexMauSac: '#FFFFFF',
          giaNiemYet: 4500000,
          giaBan: 3900000,
          soLuongTon: 8,
          mucTonKhoToiThieu: 3
        }
      ]
    }
  ];
  
  localStorage.setItem('mock_products_db', JSON.stringify(initial));
  return initial;
}

function getMockProductsList(keyword, brandId, categoryId, page, size) {
  let list = initializeMockProducts();
  
  // Lọc sản phẩm đang hoạt động
  list = list.filter(p => p.trangThai === 1);
  
  // Lọc theo từ khóa tìm kiếm
  if (keyword) {
    const kw = keyword.toLowerCase();
    list = list.filter(p => p.tenSanPham.toLowerCase().includes(kw));
  }
  
  // Lọc theo thương hiệu
  if (brandId) {
    list = list.filter(p => p.idThuongHieu === parseInt(brandId));
  }
  
  // Lọc theo danh mục
  if (categoryId) {
    list = list.filter(p => p.idDanhMuc === parseInt(categoryId));
  }
  
  // Phân trang
  const start = page * size;
  const end = start + size;
  const content = list.slice(start, end);
  const totalPages = Math.ceil(list.length / size);
  
  return {
    content,
    totalPages,
    totalElements: list.length,
    size,
    number: page
  };
}

function getMockProductDetail(id) {
  const list = initializeMockProducts();
  return list.find(p => p.id === id);
}

function createMockProduct(data) {
  const list = initializeMockProducts();
  const attrs = getMockAttributes();
  
  const brand = attrs.brands.find(b => b.id === data.idThuongHieu) || {};
  const cat = attrs.categories.find(c => c.id === data.idDanhMuc) || {};
  const sole = attrs.soles.find(s => s.id === data.idDeGiay) || {};
  const mat = attrs.materials.find(m => m.id === data.idChatLieu) || {};
  const collar = attrs.collars.find(c => c.id === data.idCoGiay) || {};
  
  const newProduct = {
    id: Math.floor(100 + Math.random() * 900),
    tenSanPham: data.tenSanPham,
    duongDanTinh: data.tenSanPham.toLowerCase().replace(/[^a-z0-9]/g, '-'),
    idThuongHieu: data.idThuongHieu,
    tenThuongHieu: brand.name || 'Khác',
    idDanhMuc: data.idDanhMuc,
    tenDanhMuc: cat.name || 'Khác',
    idDeGiay: data.idDeGiay,
    tenDeGiay: sole.name || 'Đế Cao Su',
    idChatLieu: data.idChatLieu,
    tenChatLieu: mat.name || 'Da Thật',
    idCoGiay: data.idCoGiay,
    tenCoGiay: collar.name || 'Cổ Thấp',
    moTaChiTiet: data.moTaChiTiet,
    khoiLuongGram: data.khoiLuongGram || 350,
    tieuDeSeo: data.tieuDeSeo,
    moTaSeo: data.moTaSeo,
    trangThai: data.trangThai || 1,
    hinhAnhList: data.hinhAnhList || [],
    bienTheList: (data.bienTheList || []).map((v, i) => {
      const sizeObj = attrs.sizes.find(s => s.id === v.idKichCo) || {};
      const colorObj = attrs.colors.find(c => c.id === v.idMauSac) || {};
      return {
        id: Math.floor(1000 + Math.random() * 9000),
        maSku: v.maSku || `SKU-${Date.now()}-${i}`,
        idKichCo: v.idKichCo,
        giaTriKichCo: sizeObj.value || 40,
        idMauSac: v.idMauSac,
        tenMauSac: colorObj.name || 'Màu',
        maHexMauSac: colorObj.hex || '#000000',
        giaNiemYet: v.giaNiemYet || 1000000,
        giaBan: v.giaBan || 800000,
        soLuongTon: v.soLuongTon || 10,
        mucTonKhoToiThieu: v.mucTonKhoToiThieu || 5
      };
    })
  };
  
  list.push(newProduct);
  localStorage.setItem('mock_products_db', JSON.stringify(list));
  return newProduct;
}

function updateMockProduct(id, data) {
  const list = initializeMockProducts();
  const index = list.findIndex(p => p.id === id);
  if (index === -1) return null;
  
  const attrs = getMockAttributes();
  const brand = attrs.brands.find(b => b.id === data.idThuongHieu) || {};
  const cat = attrs.categories.find(c => c.id === data.idDanhMuc) || {};
  const sole = attrs.soles.find(s => s.id === data.idDeGiay) || {};
  const mat = attrs.materials.find(m => m.id === data.idChatLieu) || {};
  const collar = attrs.collars.find(c => c.id === data.idCoGiay) || {};
  
  const updatedProduct = {
    ...list[index],
    tenSanPham: data.tenSanPham,
    idThuongHieu: data.idThuongHieu,
    tenThuongHieu: brand.name || list[index].tenThuongHieu,
    idDanhMuc: data.idDanhMuc,
    tenDanhMuc: cat.name || list[index].tenDanhMuc,
    idDeGiay: data.idDeGiay,
    tenDeGiay: sole.name || list[index].tenDeGiay,
    idChatLieu: data.idChatLieu,
    tenChatLieu: mat.name || list[index].tenChatLieu,
    idCoGiay: data.idCoGiay,
    tenCoGiay: collar.name || list[index].tenCoGiay,
    moTaChiTiet: data.moTaChiTiet,
    khoiLuongGram: data.khoiLuongGram,
    tieuDeSeo: data.tieuDeSeo,
    moTaSeo: data.moTaSeo,
    trangThai: data.trangThai,
    hinhAnhList: data.hinhAnhList || [],
    bienTheList: (data.bienTheList || []).map((v, i) => {
      const sizeObj = attrs.sizes.find(s => s.id === v.idKichCo) || {};
      const colorObj = attrs.colors.find(c => c.id === v.idMauSac) || {};
      return {
        id: v.id || Math.floor(1000 + Math.random() * 9000),
        maSku: v.maSku,
        idKichCo: v.idKichCo,
        giaTriKichCo: sizeObj.value || 40,
        idMauSac: v.idMauSac,
        tenMauSac: colorObj.name || 'Màu',
        maHexMauSac: colorObj.hex || '#000000',
        giaNiemYet: v.giaNiemYet,
        giaBan: v.giaBan,
        soLuongTon: v.soLuongTon,
        mucTonKhoToiThieu: v.mucTonKhoToiThieu
      };
    })
  };
  
  list[index] = updatedProduct;
  localStorage.setItem('mock_products_db', JSON.stringify(list));
  return updatedProduct;
}

function deleteMockProduct(id) {
  const list = initializeMockProducts();
  const index = list.findIndex(p => p.id === id);
  if (index !== -1) {
    list[index].trangThai = 0; // Ẩn sản phẩm
    localStorage.setItem('mock_products_db', JSON.stringify(list));
  }
}

export default api;
