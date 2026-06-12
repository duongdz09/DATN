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
      
      // 1. Endpoint thuộc tính (Attributes CRUD & dropdown list)
      if (url.includes('/admin/attributes')) {
        const attrTypeMatch = url.match(/\/admin\/attributes\/(brands|categories|soles|materials|collars|sizes|colors)(?:\/(\d+))?/);
        
        if (attrTypeMatch) {
          const type = attrTypeMatch[1];
          const id = attrTypeMatch[2] ? parseInt(attrTypeMatch[2]) : null;
          
          if (method === 'GET') {
            const db = initializeMockAttributes();
            if (id) {
              const item = db[type].find(x => x.id === id);
              if (item) {
                return {
                  data: item,
                  status: 200,
                  statusText: 'OK',
                  headers: {},
                  config
                };
              } else {
                return Promise.reject({
                  response: {
                    status: 404,
                    data: { message: `Không tìm thấy ${type} với ID: ${id}` }
                  }
                });
              }
            } else {
              return {
                data: db[type],
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            }
          }
          
          if (method === 'POST') {
            const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
            const db = initializeMockAttributes();
            const maxId = db[type].reduce((max, x) => x.id > max ? x.id : max, 0);
            const newId = maxId + 1;
            
            const newItem = { id: newId, ...payload };
            if (type === 'categories') {
              if (!newItem.duongDanTinh) {
                newItem.duongDanTinh = newItem.tenDanhMuc.toLowerCase().replace(/[^a-z0-9]/g, '-');
              }
            }
            
            db[type].push(newItem);
            localStorage.setItem('mock_attributes_db', JSON.stringify(db));
            return {
              data: newItem,
              status: 201,
              statusText: 'Created',
              headers: {},
              config
            };
          }
          
          if (method === 'PUT') {
            if (!id) {
              return Promise.reject({
                response: {
                  status: 400,
                  data: { message: 'Thiếu ID thuộc tính cần cập nhật' }
                }
              });
            }
            const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
            const db = initializeMockAttributes();
            const index = db[type].findIndex(x => x.id === id);
            if (index !== -1) {
              db[type][index] = { ...db[type][index], ...payload };
              db[type][index].id = id;
              localStorage.setItem('mock_attributes_db', JSON.stringify(db));
              return {
                data: db[type][index],
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } else {
              return Promise.reject({
                response: {
                  status: 404,
                  data: { message: `Không tìm thấy ${type} với ID: ${id}` }
                }
              });
            }
          }
          
          if (method === 'DELETE') {
            if (!id) {
              return Promise.reject({
                response: {
                  status: 400,
                  data: { message: 'Thiếu ID thuộc tính cần xóa' }
                }
              });
            }
            const products = initializeMockProducts();
            let inUse = false;
            if (type === 'brands') {
              inUse = products.some(p => p.idThuongHieu === id && p.trangThai !== 0);
            } else if (type === 'categories') {
              inUse = products.some(p => p.idDanhMuc === id && p.trangThai !== 0);
            } else if (type === 'soles') {
              inUse = products.some(p => p.idDeGiay === id && p.trangThai !== 0);
            } else if (type === 'materials') {
              inUse = products.some(p => p.idChatLieu === id && p.trangThai !== 0);
            } else if (type === 'collars') {
              inUse = products.some(p => p.idCoGiay === id && p.trangThai !== 0);
            } else if (type === 'sizes') {
              inUse = products.some(p => (p.bienTheList || []).some(v => v.idKichCo === id) && p.trangThai !== 0);
            } else if (type === 'colors') {
              inUse = products.some(p => (p.bienTheList || []).some(v => v.idMauSac === id) && p.trangThai !== 0);
            }
            
            if (inUse) {
              return Promise.reject({
                response: {
                  status: 400,
                  data: { message: 'Không thể xóa thuộc tính này! Thuộc tính đang được sử dụng hoặc liên kết với một số sản phẩm tồn tại trong cửa hàng.' }
                }
              });
            }
            
            const db = initializeMockAttributes();
            const index = db[type].findIndex(x => x.id === id);
            if (index !== -1) {
              db[type].splice(index, 1);
              localStorage.setItem('mock_attributes_db', JSON.stringify(db));
              return {
                status: 204,
                statusText: 'No Content',
                headers: {},
                config
              };
            } else {
              return Promise.reject({
                response: {
                  status: 404,
                  data: { message: `Không tìm thấy ${type} với ID: ${id}` }
                }
              });
            }
          }
        } else {
          return {
            data: getMockAttributes(),
            status: 200,
            statusText: 'OK',
            headers: {},
            config
          };
        }
      }
      
      // 1.5 Endpoint khách hàng (Customers CRUD)
      if (url.includes('/admin/customers')) {
        if (method === 'GET') {
          // Lấy chi tiết khách hàng: /admin/customers/:id
          const matchDetail = url.match(/\/admin\/customers\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            const list = initializeMockCustomers();
            const customer = list.find(c => c.id === id);
            if (customer) {
              return {
                data: customer,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } else {
              return Promise.reject({
                response: {
                  status: 404,
                  data: { message: 'Không tìm thấy khách hàng mock với ID: ' + id }
                }
              });
            }
          }
          
          // Lấy danh sách khách hàng phân trang & bộ lọc
          const keyword = config.params?.keyword || '';
          const active = config.params?.active !== undefined ? config.params.active : null;
          const page = config.params?.page || 0;
          const size = config.params?.size || 10;
          
          const result = getMockCustomersList(keyword, active, page, size);
          return {
            data: result,
            status: 200,
            statusText: 'OK',
            headers: {},
            config
          };
        }
        
        // Thêm mới khách hàng
        if (method === 'POST') {
          const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
          try {
            const newCustomer = createMockCustomer(payload);
            return {
              data: newCustomer,
              status: 201,
              statusText: 'Created',
              headers: {},
              config
            };
          } catch (err) {
            return Promise.reject(err);
          }
        }
        
        // Cập nhật khách hàng
        if (method === 'PUT') {
          const matchDetail = url.match(/\/admin\/customers\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
            try {
              const updated = updateMockCustomer(id, payload);
              return {
                data: updated,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } catch (err) {
              return Promise.reject(err);
            }
          }
        }
        
        // Xóa khách hàng
        if (method === 'DELETE') {
          const matchDetail = url.match(/\/admin\/customers\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            deleteMockCustomer(id);
            return {
              status: 204,
              statusText: 'No Content',
              headers: {},
              config
            };
          }
        }
      }
      
      // 1.7 Endpoint nhân viên (Staffs CRUD)
      if (url.includes('/admin/staffs')) {
        if (method === 'GET') {
          // Lấy chi tiết nhân viên: /admin/staffs/:id
          const matchDetail = url.match(/\/admin\/staffs\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            const list = initializeMockStaffs();
            const staff = list.find(s => s.id === id);
            if (staff) {
              return {
                data: staff,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } else {
              return Promise.reject({
                response: {
                  status: 404,
                  data: { message: 'Không tìm thấy nhân viên mock với ID: ' + id }
                }
              });
            }
          }
          
          // Lấy danh sách nhân viên phân trang & bộ lọc
          const keyword = config.params?.keyword || '';
          const active = config.params?.active !== undefined ? config.params.active : null;
          const page = config.params?.page || 0;
          const size = config.params?.size || 10;
          
          const result = getMockStaffsList(keyword, active, page, size);
          return {
            data: result,
            status: 200,
            statusText: 'OK',
            headers: {},
            config
          };
        }
        
        // Thêm mới nhân viên
        if (method === 'POST') {
          const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
          try {
            const newStaff = createMockStaff(payload);
            return {
              data: newStaff,
              status: 201,
              statusText: 'Created',
              headers: {},
              config
            };
          } catch (err) {
            return Promise.reject(err);
          }
        }
        
        // Cập nhật nhân viên
        if (method === 'PUT') {
          const matchDetail = url.match(/\/admin\/staffs\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
            try {
              const updated = updateMockStaff(id, payload);
              return {
                data: updated,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } catch (err) {
              return Promise.reject(err);
            }
          }
        }
        
        // Xóa nhân viên
        if (method === 'DELETE') {
          const matchDetail = url.match(/\/admin\/staffs\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            deleteMockStaff(id);
            return {
              status: 204,
              statusText: 'No Content',
              headers: {},
              config
            };
          }
        }
      }

      // 1.9 Endpoint đợt giảm giá (Promotions CRUD)
      if (url.includes('/admin/promotions')) {
        if (method === 'GET') {
          // Lấy chi tiết đợt giảm giá: /admin/promotions/:id
          const matchDetail = url.match(/\/admin\/promotions\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            const list = initializeMockPromotions();
            const promo = list.find(p => p.id === id);
            if (promo) {
              return {
                data: promo,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } else {
              return Promise.reject({
                response: {
                  status: 404,
                  data: { message: 'Không tìm thấy đợt giảm giá mock với ID: ' + id }
                }
              });
            }
          }
          
          // Lấy danh sách đợt giảm giá phân trang & bộ lọc
          const keyword = config.params?.keyword || '';
          const page = config.params?.page || 0;
          const size = config.params?.size || 10;
          
          const result = getMockPromotionsList(keyword, page, size);
          return {
            data: result,
            status: 200,
            statusText: 'OK',
            headers: {},
            config
          };
        }
        
        // Thêm mới đợt giảm giá
        if (method === 'POST') {
          const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
          try {
            const newPromo = createMockPromotion(payload);
            return {
              data: newPromo,
              status: 201,
              statusText: 'Created',
              headers: {},
              config
            };
          } catch (err) {
            return Promise.reject(err);
          }
        }
        
        // Cập nhật đợt giảm giá
        if (method === 'PUT') {
          const matchDetail = url.match(/\/admin\/promotions\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
            try {
              const updated = updateMockPromotion(id, payload);
              return {
                data: updated,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } catch (err) {
              return Promise.reject(err);
            }
          }
        }
        
        // Xóa đợt giảm giá
        if (method === 'DELETE') {
          const matchDetail = url.match(/\/admin\/promotions\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            deleteMockPromotion(id);
            return {
              status: 204,
              statusText: 'No Content',
              headers: {},
              config
            };
          }
        }
      }

      // 1.91 Endpoint mã giảm giá (Vouchers CRUD)
      if (url.includes('/admin/vouchers')) {
        if (method === 'GET') {
          // Lấy chi tiết voucher: /admin/vouchers/:id
          const matchDetail = url.match(/\/admin\/vouchers\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            const list = initializeMockVouchers();
            const voucher = list.find(v => v.id === id);
            if (voucher) {
              return {
                data: voucher,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } else {
              return Promise.reject({
                response: {
                  status: 404,
                  data: { message: 'Không tìm thấy voucher mock với ID: ' + id }
                }
              });
            }
          }
          
          // Lấy danh sách voucher phân trang & bộ lọc
          const keyword = config.params?.keyword || '';
          const status = config.params?.status !== undefined ? (config.params.status !== null ? parseInt(config.params.status) : null) : null;
          const page = config.params?.page || 0;
          const size = config.params?.size || 10;
          
          const result = getMockVouchersList(keyword, status, page, size);
          return {
            data: result,
            status: 200,
            statusText: 'OK',
            headers: {},
            config
          };
        }
        
        // Thêm mới voucher
        if (method === 'POST') {
          const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
          try {
            const newVoucher = createMockVoucher(payload);
            return {
              data: newVoucher,
              status: 201,
              statusText: 'Created',
              headers: {},
              config
            };
          } catch (err) {
            return Promise.reject(err);
          }
        }
        
        // Cập nhật voucher
        if (method === 'PUT') {
          const matchDetail = url.match(/\/admin\/vouchers\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
            try {
              const updated = updateMockVoucher(id, payload);
              return {
                data: updated,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } catch (err) {
              return Promise.reject(err);
            }
          }
        }
        
        // Xóa voucher
        if (method === 'DELETE') {
          const matchDetail = url.match(/\/admin\/vouchers\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            deleteMockVoucher(id);
            return {
              status: 204,
              statusText: 'No Content',
              headers: {},
              config
            };
          }
        }
      }

      // 1.92 Endpoint áp dụng voucher công khai
      if (url.includes('/vouchers/apply')) {
        if (method === 'GET') {
          const code = config.params?.code || '';
          const orderAmount = parseFloat(config.params?.orderAmount || 0);
          try {
            const voucher = applyMockVoucher(code, orderAmount);
            return {
              data: voucher,
              status: 200,
              statusText: 'OK',
              headers: {},
              config
            };
          } catch (err) {
            return Promise.reject(err);
          }
        }
      }

      // 1.98 Endpoint hóa đơn (Orders CRUD)
      if (url.includes('/admin/orders')) {
        if (method === 'GET') {
          // Lấy chi tiết đơn hàng: /admin/orders/:id
          const matchDetail = url.match(/\/admin\/orders\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            const list = initializeMockOrders();
            const order = list.find(o => o.id === id);
            if (order) {
              return {
                data: order,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } else {
              return Promise.reject({
                response: {
                  status: 404,
                  data: { message: 'Không tìm thấy hóa đơn mock với ID: ' + id }
                }
              });
            }
          }
          
          // Lấy danh sách đơn hàng phân trang & bộ lọc
          const keyword = config.params?.keyword || '';
          const status = config.params?.status !== undefined ? (config.params.status !== null ? parseInt(config.params.status) : null) : null;
          const orderType = config.params?.orderType || null;
          const page = config.params?.page || 0;
          const size = config.params?.size || 10;
          
          const result = getMockOrdersList(keyword, status, orderType, page, size);
          return {
            data: result,
            status: 200,
            statusText: 'OK',
            headers: {},
            config
          };
        }
        
        // Thêm mới đơn hàng (POS checkout hoặc Online Checkout)
        if (method === 'POST') {
          const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
          try {
            const newOrder = createMockOrder(payload);
            return {
              data: newOrder,
              status: 201,
              statusText: 'Created',
              headers: {},
              config
            };
          } catch (err) {
            return Promise.reject(err);
          }
        }
        
        // Cập nhật trạng thái đơn hàng
        if (method === 'PUT') {
          const matchStatus = url.match(/\/admin\/orders\/(\d+)\/status/);
          if (matchStatus) {
            const id = parseInt(matchStatus[1]);
            const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
            try {
              const updated = updateMockOrderStatus(id, payload.status);
              return {
                data: updated,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } catch (err) {
              return Promise.reject(err);
            }
          }
        }
      }

      // 1.99 Endpoint đổi trả hàng (Returns & Exchanges CRUD)
      if (url.includes('/admin/returns')) {
        if (method === 'GET') {
          const matchDetail = url.match(/\/admin\/returns\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            const list = initializeMockReturns();
            const ret = list.find(r => r.id === id);
            if (ret) {
              return {
                data: ret,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } else {
              return Promise.reject({
                response: {
                  status: 404,
                  data: { message: 'Không tìm thấy phiếu đổi trả với ID: ' + id }
                }
              });
            }
          }
          
          const keyword = config.params?.keyword || '';
          const status = config.params?.status !== undefined ? (config.params.status !== null ? parseInt(config.params.status) : null) : null;
          const page = config.params?.page || 0;
          const size = config.params?.size || 10;
          
          const result = getMockReturnsList(keyword, status, page, size);
          return {
            data: result,
            status: 200,
            statusText: 'OK',
            headers: {},
            config
          };
        }
        
        if (method === 'POST') {
          const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
          try {
            const newReturn = createMockReturn(payload);
            return {
              data: newReturn,
              status: 201,
              statusText: 'Created',
              headers: {},
              config
            };
          } catch (err) {
            return Promise.reject(err);
          }
        }
        
        if (method === 'PUT') {
          const matchStatus = url.match(/\/admin\/returns\/(\d+)\/status/);
          if (matchStatus) {
            const id = parseInt(matchStatus[1]);
            const status = config.params?.status !== undefined ? parseInt(config.params.status) : null;
            const note = config.params?.note || null;
            const staffUserId = config.params?.staffUserId || null;
            try {
              const updated = updateMockReturnStatus(id, status, note, staffUserId);
              return {
                data: updated,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } catch (err) {
              return Promise.reject(err);
            }
          }
        }
        
        if (method === 'DELETE') {
          const matchDetail = url.match(/\/admin\/returns\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            try {
              deleteMockReturn(id);
              return {
                status: 204,
                statusText: 'No Content',
                headers: {},
                config
              };
            } catch (err) {
              return Promise.reject(err);
            }
          }
        }
      }

      // 1.93 Endpoint nhà cung cấp (Suppliers CRUD)
      if (url.includes('/admin/suppliers')) {
        if (method === 'GET') {
          const matchDetail = url.match(/\/admin\/suppliers\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            const list = initializeMockSuppliers();
            const supplier = list.find(s => s.id === id);
            if (supplier) {
              return {
                data: supplier,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } else {
              return Promise.reject({
                response: {
                  status: 404,
                  data: { message: 'Không tìm thấy nhà cung cấp với ID: ' + id }
                }
              });
            }
          }
          
          const keyword = config.params?.keyword || '';
          const active = config.params?.active !== undefined ? config.params.active : null;
          const page = config.params?.page || 0;
          const size = config.params?.size || 10;
          const result = getMockSuppliersList(keyword, active, page, size);
          return {
            data: result,
            status: 200,
            statusText: 'OK',
            headers: {},
            config
          };
        }
        
        if (method === 'POST') {
          const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
          try {
            const newSupplier = createMockSupplier(payload);
            return {
              data: newSupplier,
              status: 201,
              statusText: 'Created',
              headers: {},
              config
            };
          } catch (err) {
            return Promise.reject(err);
          }
        }
        
        if (method === 'PUT') {
          const matchDetail = url.match(/\/admin\/suppliers\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
            try {
              const updated = updateMockSupplier(id, payload);
              return {
                data: updated,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } catch (err) {
              return Promise.reject(err);
            }
          }
        }
        
        if (method === 'DELETE') {
          const matchDetail = url.match(/\/admin\/suppliers\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            deleteMockSupplier(id);
            return {
              status: 204,
              statusText: 'No Content',
              headers: {},
              config
            };
          }
        }
      }

      // 1.94 Endpoint phiếu nhập kho (Imports / Goods Receipt Notes CRUD)
      if (url.includes('/admin/imports')) {
        if (method === 'GET') {
          const matchDetail = url.match(/\/admin\/imports\/(\d+)/);
          if (matchDetail) {
            const id = parseInt(matchDetail[1]);
            const list = initializeMockImports();
            const pnk = list.find(i => i.id === id);
            if (pnk) {
              return {
                data: pnk,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } else {
              return Promise.reject({
                response: {
                  status: 404,
                  data: { message: 'Không tìm thấy phiếu nhập kho với ID: ' + id }
                }
              });
            }
          }
          
          const keyword = config.params?.keyword || '';
          const status = config.params?.status !== undefined ? config.params.status : null;
          const page = config.params?.page || 0;
          const size = config.params?.size || 10;
          const result = getMockImportsList(keyword, status, page, size);
          return {
            data: result,
            status: 200,
            statusText: 'OK',
            headers: {},
            config
          };
        }
        
        if (method === 'POST') {
          const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
          try {
            const newImport = createMockImport(payload);
            return {
              data: newImport,
              status: 201,
              statusText: 'Created',
              headers: {},
              config
            };
          } catch (err) {
            return Promise.reject(err);
          }
        }
        
        if (method === 'PUT') {
          const matchStatus = url.match(/\/admin\/imports\/(\d+)\/status/);
          if (matchStatus) {
            const id = parseInt(matchStatus[1]);
            const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
            try {
              const updated = updateMockImportStatus(id, payload.status);
              return {
                data: updated,
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } catch (err) {
              return Promise.reject(err);
            }
          }
        }
      }

      // 1.95 Endpoint thống kê & báo cáo (Analytics / Dashboard Metrics)
      if (url.includes('/admin/analytics')) {
        if (method === 'GET') {
          const products = initializeMockProducts();
          const customers = initializeMockCustomers();
          
          let lowStockProducts = [];
          let lowStockCount = 0;
          
          products.forEach(p => {
            (p.bienTheList || []).forEach(v => {
              const stock = v.soLuongTon || 0;
              const minStock = v.mucTonKhoToiThieu || 5;
              if (stock <= minStock) {
                lowStockCount++;
                lowStockProducts.push({
                  variantId: v.id,
                  sku: v.maSku,
                  productName: p.tenSanPham,
                  size: v.giaTriKichCo || 40,
                  color: v.tenMauSac || 'Trắng',
                  stock: stock,
                  minStock: minStock
                });
              }
            });
          });
          
          let brandData = {};
          products.forEach(p => {
            const brand = p.tenThuongHieu || 'Khác';
            brandData[brand] = (brandData[brand] || 0) + 1;
          });
          
          let categoryData = {};
          products.forEach(p => {
            const category = p.tenDanhMuc || 'Khác';
            categoryData[category] = (categoryData[category] || 0) + 1;
          });
          
          const monthlyRevenue = [
            45000000.0, 52400000.0, 60100000.0, 48900000.0, 
            58200000.0, 65000000.0, 72100000.0, 80400000.0, 
            75200000.0, 85000000.0, 92500000.0, 105000000.0
          ];

          const monthlyProfit = monthlyRevenue.map(rev => rev * 0.4);
          
          const monthlyOrders = [
            150, 180, 210, 160, 195, 230, 250, 280, 260, 290, 320, 380
          ];
          
          const totalOrders = monthlyOrders.reduce((sum, val) => sum + val, 0);
          const totalRevenue = monthlyRevenue.reduce((sum, val) => sum + val, 0);
          const totalProfit = monthlyProfit.reduce((sum, val) => sum + val, 0);
          
          let topProducts = [];
          const activeProducts = products.filter(p => p.trangThai === 1).slice(0, 5);
          const mockQuantities = [120, 95, 80, 65, 50];
          const mockRevenues = [300000000.0, 237500000.0, 192000000.0, 149500000.0, 115000000.0];
          
          activeProducts.forEach((p, idx) => {
            topProducts.push({
              productId: p.id,
              productName: p.tenSanPham,
              brandName: p.tenThuongHieu || 'Khác',
              quantitySold: mockQuantities[idx % mockQuantities.length],
              revenue: mockRevenues[idx % mockRevenues.length]
            });
          });
          
          if (topProducts.length === 0) {
            topProducts.push({
              productId: 1,
              productName: "Giày Thể Thao Nike Air Max 90",
              brandName: "Nike",
              quantitySold: 150,
              revenue: 375000000.0
            });
          }
          
          const result = {
            totalProducts: products.length,
            totalOrders,
            totalCustomers: customers.length,
            totalRevenue,
            totalProfit,
            lowStockCount,
            brandData,
            categoryData,
            monthlyRevenue,
            monthlyProfit,
            monthlyOrders,
            topProducts,
            lowStockProducts,
            todayStats: {
              revenue: totalRevenue * 0.008,
              profit: totalProfit * 0.008,
              orders: Math.round(totalOrders * 0.008) || 1,
              customers: Math.round(customers.length * 0.05) || 1,
              shoesSold: Math.round(totalOrders * 1.25 * 0.008) || 1
            },
            last7DaysStats: {
              revenue: totalRevenue * 0.058,
              profit: totalProfit * 0.058,
              orders: Math.round(totalOrders * 0.058) || 10,
              customers: Math.round(customers.length * 0.15) || 1,
              shoesSold: Math.round(totalOrders * 1.25 * 0.058) || 12
            },
            thisMonthStats: {
              revenue: totalRevenue * 0.145,
              profit: totalProfit * 0.145,
              orders: Math.round(totalOrders * 0.145) || 40,
              customers: Math.round(customers.length * 0.45) || 2,
              shoesSold: Math.round(totalOrders * 1.25 * 0.145) || 50
            },
            thisYearStats: {
              revenue: totalRevenue,
              profit: totalProfit,
              orders: totalOrders,
              customers: customers.length,
              shoesSold: Math.round(totalOrders * 1.25)
            }
          };
          
          return {
            data: result,
            status: 200,
            statusText: 'OK',
            headers: {},
            config
          };
        }
      }

      // 1.93 Helper function to adjust mock variant stock
      function adjustMockVariantStock(variantId, change) {
        const products = initializeMockProducts();
        let found = false;
        for (const p of products) {
          const v = (p.bienTheList || []).find(x => x.id === variantId);
          if (v) {
            const newStock = v.soLuongTon + change;
            if (newStock < 0) {
              throw { response: { status: 400, data: { message: `Số lượng tồn kho không đủ. Biến thể SKU: ${v.maSku} chỉ còn ${v.soLuongTon} đôi.` } } };
            }
            v.soLuongTon = newStock;
            found = true;
            break;
          }
        }
        if (!found) {
          throw { response: { status: 404, data: { message: 'Không tìm thấy sản phẩm chi tiết ID: ' + variantId } } };
        }
        localStorage.setItem('mock_products_db', JSON.stringify(products));
      }

      // 1.95 Endpoint adjust stock for variants (real-time POS)
      if (url.includes('/admin/products/variants/') && url.includes('/adjust-stock')) {
        if (method === 'POST') {
          const match = url.match(/\/admin\/products\/variants\/(\d+)\/adjust-stock/);
          if (match) {
            const variantId = parseInt(match[1]);
            const payload = typeof config.data === 'string' ? JSON.parse(config.data) : config.data;
            try {
              adjustMockVariantStock(variantId, payload.quantity);
              return {
                data: { message: 'Success' },
                status: 200,
                statusText: 'OK',
                headers: {},
                config
              };
            } catch (err) {
              return Promise.reject(err);
            }
          }
        }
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
          const status = config.params?.status !== undefined ? config.params.status : null;
          const page = config.params?.page || 0;
          const size = config.params?.size || 10;
          
          const result = getMockProductsList(keyword, brandId, categoryId, status, page, size);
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
          const matchStatus = url.match(/\/admin\/products\/(\d+)\/status/);
          if (matchStatus) {
            const id = parseInt(matchStatus[1]);
            const statusVal = config.params?.status !== undefined ? parseInt(config.params.status) : 1;
            const list = initializeMockProducts();
            const index = list.findIndex(p => p.id === id);
            if (index !== -1) {
              list[index].trangThai = statusVal;
              localStorage.setItem('mock_products_db', JSON.stringify(list));
            }
            return {
              status: 200,
              statusText: 'OK',
              headers: {},
              config
            };
          }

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

const defaultAttributes = {
  brands: [
    { id: 1, tenThuongHieu: 'Nike', xuatXu: 'Mỹ', moTa: 'Thương hiệu thể thao hàng đầu' },
    { id: 2, tenThuongHieu: 'Adidas', xuatXu: 'Đức', moTa: 'Không gì là không thể' },
    { id: 3, tenThuongHieu: 'Puma', xuatXu: 'Đức', moTa: 'Nhanh như báo' },
    { id: 4, tenThuongHieu: "Biti's Hunter", xuatXu: 'Việt Nam', moTa: 'Nâng niu bàn chân Việt' }
  ],
  categories: [
    { id: 1, tenDanhMuc: 'Giày Chạy Bộ', duongDanTinh: 'giay-chay-bo' },
    { id: 2, tenDanhMuc: 'Giày Bóng Rổ', duongDanTinh: 'giay-bong-ro' },
    { id: 3, tenDanhMuc: 'Giày Sneaker', duongDanTinh: 'giay-sneaker' },
    { id: 4, tenDanhMuc: 'Giày Lười', duongDanTinh: 'giay-luoi' }
  ],
  soles: [
    { id: 1, tenDeGiay: 'Đế Cao Su' },
    { id: 2, tenDeGiay: 'Đế Phylon' },
    { id: 3, tenDeGiay: 'Đế Carbon' },
    { id: 4, tenDeGiay: 'Đế TPU' }
  ],
  materials: [
    { id: 1, tenChatLieu: 'Da Thật' },
    { id: 2, tenChatLieu: 'Vải Lưới (Mesh)' },
    { id: 3, tenChatLieu: 'Da Lộn (Suede)' },
    { id: 4, tenChatLieu: 'Canvas' }
  ],
  collars: [
    { id: 1, tenCoGiay: 'Cổ Thấp (Low-top)' },
    { id: 2, tenCoGiay: 'Cổ Trung (Mid-top)' },
    { id: 3, tenCoGiay: 'Cổ Cao (High-top)' }
  ],
  sizes: [
    { id: 1, giaTri: 38 },
    { id: 2, giaTri: 39 },
    { id: 3, giaTri: 40 },
    { id: 4, giaTri: 41 },
    { id: 5, giaTri: 42 },
    { id: 6, giaTri: 43 }
  ],
  colors: [
    { id: 1, tenMau: 'Trắng', maHex: '#FFFFFF' },
    { id: 2, tenMau: 'Đen', maHex: '#000000' },
    { id: 3, tenMau: 'Đỏ', maHex: '#FF0000' },
    { id: 4, tenMau: 'Xanh Dương', maHex: '#0000FF' },
    { id: 5, tenMau: 'Xám', maHex: '#808080' }
  ]
};

function initializeMockAttributes() {
  const existing = localStorage.getItem('mock_attributes_db');
  if (existing) return JSON.parse(existing);
  localStorage.setItem('mock_attributes_db', JSON.stringify(defaultAttributes));
  return defaultAttributes;
}

function getMockAttributes() {
  const db = initializeMockAttributes();
  return {
    brands: db.brands.map(b => ({ id: b.id, name: b.tenThuongHieu })),
    categories: db.categories.map(c => ({ id: c.id, name: c.tenDanhMuc })),
    soles: db.soles.map(s => ({ id: s.id, name: s.tenDeGiay })),
    materials: db.materials.map(m => ({ id: m.id, name: m.tenChatLieu })),
    collars: db.collars.map(c => ({ id: c.id, name: c.tenCoGiay })),
    sizes: db.sizes.map(s => ({ id: s.id, value: s.giaTri })),
    colors: db.colors.map(c => ({ id: c.id, name: c.tenMau, hex: c.maHex }))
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
          giaNhap: 1500000,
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
          giaNhap: 1400000,
          soLuongTon: 22,
          mucTonKhoToiThieu: 5
        },
        {
          id: 13,
          maSku: 'NKE-AM90-WHT-39',
          idKichCo: 2,
          giaTriKichCo: 39,
          idMauSac: 1,
          tenMauSac: 'Trắng',
          maHexMauSac: '#FFFFFF',
          giaNiemYet: 2800000,
          giaBan: 2500000,
          giaNhap: 1500000,
          soLuongTon: 3,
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
          giaNhap: 2300000,
          soLuongTon: 8,
          mucTonKhoToiThieu: 3
        },
        {
          id: 22,
          maSku: 'ADI-UB22-BLK-41',
          idKichCo: 4,
          giaTriKichCo: 41,
          idMauSac: 2,
          tenMauSac: 'Đen',
          maHexMauSac: '#000000',
          giaNiemYet: 4500000,
          giaBan: 3900000,
          giaNhap: 2300000,
          soLuongTon: 12,
          mucTonKhoToiThieu: 3
        },
        {
          id: 23,
          maSku: 'ADI-UB22-BLU-42',
          idKichCo: 5,
          giaTriKichCo: 42,
          idMauSac: 4,
          tenMauSac: 'Xanh Dương',
          maHexMauSac: '#0000FF',
          giaNiemYet: 4500000,
          giaBan: 3800000,
          giaNhap: 2200000,
          soLuongTon: 0,
          mucTonKhoToiThieu: 3
        }
      ]
    },
    {
      id: 3,
      tenSanPham: 'Giày Sneaker Puma Cali Classic',
      duongDanTinh: 'giay-sneaker-puma-cali-classic',
      idThuongHieu: 3,
      tenThuongHieu: 'Puma',
      idDanhMuc: 3,
      tenDanhMuc: 'Giày Sneaker',
      idDeGiay: 1,
      tenDeGiay: 'Đế Cao Su',
      idChatLieu: 1,
      tenChatLieu: 'Da Thật',
      idCoGiay: 1,
      tenCoGiay: 'Cổ Thấp (Low-top)',
      moTaChiTiet: 'Giày thời trang Puma Cali mang nét thiết kế cổ điển phong cách bờ Tây nước Mỹ năng động, thanh lịch.',
      khoiLuongGram: 340,
      tieuDeSeo: 'Giày Puma Cali Classic thời thượng',
      moTaSeo: 'Độc quyền giày Puma Cali chất liệu da thật cực mềm, đế cao su bám tốt, trẻ trung.',
      trangThai: 1,
      hinhAnhList: [
        'https://images.unsplash.com/photo-1608231387042-66d1773070a5'
      ],
      bienTheList: [
        {
          id: 31,
          maSku: 'PMA-CALI-WHT-40',
          idKichCo: 3,
          giaTriKichCo: 40,
          idMauSac: 1,
          tenMauSac: 'Trắng',
          maHexMauSac: '#FFFFFF',
          giaNiemYet: 2200000,
          giaBan: 1950000,
          giaNhap: 1150000,
          soLuongTon: 20,
          mucTonKhoToiThieu: 5
        },
        {
          id: 32,
          maSku: 'PMA-CALI-WHT-41',
          idKichCo: 4,
          giaTriKichCo: 41,
          idMauSac: 1,
          tenMauSac: 'Trắng',
          maHexMauSac: '#FFFFFF',
          giaNiemYet: 2200000,
          giaBan: 1950000,
          giaNhap: 1150000,
          soLuongTon: 18,
          mucTonKhoToiThieu: 5
        }
      ]
    },
    {
      id: 4,
      tenSanPham: 'Giày Đi Học Biti\'s Hunter Street',
      duongDanTinh: 'giay-di-hoc-bitis-hunter-street',
      idThuongHieu: 4,
      tenThuongHieu: 'Biti\'s Hunter',
      idDanhMuc: 3,
      tenDanhMuc: 'Giày Sneaker',
      idDeGiay: 1,
      tenDeGiay: 'Đế Cao Su',
      idChatLieu: 4,
      tenChatLieu: 'Canvas',
      idCoGiay: 1,
      tenCoGiay: 'Cổ Thấp (Low-top)',
      moTaChiTiet: 'Mẫu giày Hunter Street với chất liệu Canvas nhẹ, thoáng khí, cực bền phù hợp cho học sinh đi học và đi chơi hàng ngày.',
      khoiLuongGram: 300,
      tieuDeSeo: 'Biti\'s Hunter Street Canvas chính hãng',
      moTaSeo: 'Mua Biti\'s Hunter Street nhẹ, êm ái, giảm giá cực sâu tại ShoesShop.',
      trangThai: 1,
      hinhAnhList: [
        'https://images.unsplash.com/photo-1600185365483-26d7a4cc7519'
      ],
      bienTheList: [
        {
          id: 41,
          maSku: 'BTS-HTS-BLK-40',
          idKichCo: 3,
          giaTriKichCo: 40,
          idMauSac: 2,
          tenMauSac: 'Đen',
          maHexMauSac: '#000000',
          giaNiemYet: 950000,
          giaBan: 850000,
          giaNhap: 500000,
          soLuongTon: 30,
          mucTonKhoToiThieu: 10
        },
        {
          id: 42,
          maSku: 'BTS-HTS-WHT-42',
          idKichCo: 5,
          giaTriKichCo: 42,
          idMauSac: 1,
          tenMauSac: 'Trắng',
          maHexMauSac: '#FFFFFF',
          giaNiemYet: 950000,
          giaBan: 850000,
          giaNhap: 500000,
          soLuongTon: 25,
          mucTonKhoToiThieu: 10
        }
      ]
    }
  ];
  
  localStorage.setItem('mock_products_db', JSON.stringify(initial));
  return initial;
}

function getMockProductsList(keyword, brandId, categoryId, status, page, size) {
  let list = initializeMockProducts();
  
  // Lọc theo trạng thái nếu có
  if (status !== null && status !== undefined) {
    list = list.filter(p => p.trangThai === parseInt(status));
  }
  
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
  
  // Sắp xếp giảm dần theo ID (mới nhất lên đầu)
  list.sort((a, b) => b.id - a.id);
  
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
        giaNhap: v.giaNhap || Math.round((v.giaBan || 800000) * 0.6),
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
        giaNhap: v.giaNhap || Math.round((v.giaBan || 800000) * 0.6),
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

// --- MOCK CUSTOMERS DB IMPLEMENTATION ---

const defaultCustomers = [
  {
    id: 1,
    tenDangNhap: 'khiemnv',
    email: 'khiemnv@gmail.com',
    hoTen: 'Nguyễn Văn Khiêm',
    soDienThoai: '0912345678',
    anhDaiDien: '',
    diemTichLuy: 450,
    hangThanhVien: 'GOLD',
    trangThaiHoatDong: true,
    ngayTao: '2026-06-01T10:00:00'
  },
  {
    id: 2,
    tenDangNhap: 'hoangth',
    email: 'hoangth@gmail.com',
    hoTen: 'Trần Huy Hoàng',
    soDienThoai: '0987654321',
    anhDaiDien: '',
    diemTichLuy: 120,
    hangThanhVien: 'SILVER',
    trangThaiHoatDong: true,
    ngayTao: '2026-06-02T11:30:00'
  },
  {
    id: 3,
    tenDangNhap: 'phuongltt',
    email: 'phuongltt@gmail.com',
    hoTen: 'Lê Thị Thanh Phương',
    soDienThoai: '0934567890',
    anhDaiDien: '',
    diemTichLuy: 1200,
    hangThanhVien: 'DIAMOND',
    trangThaiHoatDong: true,
    ngayTao: '2026-06-03T09:15:00'
  }
];

function initializeMockCustomers() {
  const existing = localStorage.getItem('mock_customers_db');
  if (existing) return JSON.parse(existing);
  localStorage.setItem('mock_customers_db', JSON.stringify(defaultCustomers));
  return defaultCustomers;
}

function calculateMockMembershipRank(points) {
  if (points < 100) return 'BRONZE';
  if (points < 300) return 'SILVER';
  if (points < 800) return 'GOLD';
  return 'DIAMOND';
}

function getMockCustomersList(keyword, active, page, size) {
  let list = initializeMockCustomers();
  
  // Filter by active status
  if (active !== null && active !== undefined) {
    const isActive = active === 'true' || active === true;
    list = list.filter(c => c.trangThaiHoatDong === isActive);
  }
  
  // Filter by keyword
  if (keyword) {
    const kw = keyword.toLowerCase();
    list = list.filter(c => 
      c.hoTen.toLowerCase().includes(kw) || 
      c.email.toLowerCase().includes(kw) || 
      c.soDienThoai.includes(kw)
    );
  }
  
  // Sắp xếp giảm dần theo ID (mới nhất lên đầu)
  list.sort((a, b) => b.id - a.id);
  
  // Pagination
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

function createMockCustomer(data) {
  const list = initializeMockCustomers();
  
  // Check duplicates
  if (list.some(c => c.tenDangNhap === data.tenDangNhap)) {
    throw { response: { status: 400, data: { message: 'Tên đăng nhập đã tồn tại trong hệ thống' } } };
  }
  if (list.some(c => c.email === data.email)) {
    throw { response: { status: 400, data: { message: 'Email đã được đăng ký bởi tài khoản khác' } } };
  }
  
  const points = data.diemTichLuy || 0;
  const newCustomer = {
    id: Math.floor(100 + Math.random() * 900),
    tenDangNhap: data.tenDangNhap,
    email: data.email,
    hoTen: data.hoTen,
    soDienThoai: data.soDienThoai || '',
    anhDaiDien: data.anhDaiDien || '',
    diemTichLuy: points,
    hangThanhVien: calculateMockMembershipRank(points),
    trangThaiHoatDong: data.trangThaiHoatDong !== undefined ? data.trangThaiHoatDong : true,
    ngayTao: new Date().toISOString()
  };
  
  list.push(newCustomer);
  localStorage.setItem('mock_customers_db', JSON.stringify(list));
  return newCustomer;
}

function updateMockCustomer(id, data) {
  const list = initializeMockCustomers();
  const idx = list.findIndex(c => c.id === id);
  if (idx === -1) {
    throw { response: { status: 404, data: { message: 'Không tìm thấy khách hàng' } } };
  }
  
  // Check duplicates excluding current ID
  if (list.some(c => c.tenDangNhap === data.tenDangNhap && c.id !== id)) {
    throw { response: { status: 400, data: { message: 'Tên đăng nhập đã tồn tại trong hệ thống' } } };
  }
  if (list.some(c => c.email === data.email && c.id !== id)) {
    throw { response: { status: 400, data: { message: 'Email đã được đăng ký bởi tài khoản khác' } } };
  }
  
  const points = data.diemTichLuy || 0;
  const updated = {
    ...list[idx],
    tenDangNhap: data.tenDangNhap,
    email: data.email,
    hoTen: data.hoTen,
    soDienThoai: data.soDienThoai || '',
    anhDaiDien: data.anhDaiDien || '',
    diemTichLuy: points,
    hangThanhVien: calculateMockMembershipRank(points),
    trangThaiHoatDong: data.trangThaiHoatDong !== undefined ? data.trangThaiHoatDong : list[idx].trangThaiHoatDong
  };
  
  list[idx] = updated;
  localStorage.setItem('mock_customers_db', JSON.stringify(list));
  return updated;
}

function deleteMockCustomer(id) {
  const list = initializeMockCustomers();
  const index = list.findIndex(c => c.id === id);
  if (index !== -1) {
    list.splice(index, 1);
    localStorage.setItem('mock_customers_db', JSON.stringify(list));
  }
}

// --- MOCK STAFFS DB IMPLEMENTATION ---

const defaultStaffs = [
  {
    id: 1,
    tenDangNhap: 'staff1',
    email: 'staff1@shoeshop.com',
    hoTen: 'Nguyễn Văn Nhân',
    soDienThoai: '0988888888',
    anhDaiDien: '',
    trangThaiHoatDong: true,
    ngayTao: '2026-06-01T08:00:00'
  },
  {
    id: 2,
    tenDangNhap: 'staff2',
    email: 'staff2@shoeshop.com',
    hoTen: 'Lê Thị Viên',
    soDienThoai: '0977777777',
    anhDaiDien: '',
    trangThaiHoatDong: true,
    ngayTao: '2026-06-02T09:30:00'
  }
];

function initializeMockStaffs() {
  const existing = localStorage.getItem('mock_staffs_db');
  if (existing) return JSON.parse(existing);
  localStorage.setItem('mock_staffs_db', JSON.stringify(defaultStaffs));
  return defaultStaffs;
}

function getMockStaffsList(keyword, active, page, size) {
  let list = initializeMockStaffs();
  
  if (active !== null && active !== undefined) {
    const isActive = active === 'true' || active === true;
    list = list.filter(s => s.trangThaiHoatDong === isActive);
  }
  
  if (keyword) {
    const kw = keyword.toLowerCase();
    list = list.filter(s => 
      s.hoTen.toLowerCase().includes(kw) || 
      s.email.toLowerCase().includes(kw) || 
      s.soDienThoai.includes(kw)
    );
  }
  
  // Sắp xếp giảm dần theo ID (mới nhất lên đầu)
  list.sort((a, b) => b.id - a.id);
  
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

function createMockStaff(data) {
  const list = initializeMockStaffs();
  
  if (list.some(s => s.tenDangNhap === data.tenDangNhap)) {
    throw { response: { status: 400, data: { message: 'Tên đăng nhập đã tồn tại trong hệ thống' } } };
  }
  if (list.some(s => s.email === data.email)) {
    throw { response: { status: 400, data: { message: 'Email đã được đăng ký bởi tài khoản khác' } } };
  }
  
  const newStaff = {
    id: Math.floor(100 + Math.random() * 900),
    tenDangNhap: data.tenDangNhap,
    email: data.email,
    hoTen: data.hoTen,
    soDienThoai: data.soDienThoai || '',
    anhDaiDien: data.anhDaiDien || '',
    trangThaiHoatDong: data.trangThaiHoatDong !== undefined ? data.trangThaiHoatDong : true,
    ngayTao: new Date().toISOString()
  };
  
  list.push(newStaff);
  localStorage.setItem('mock_staffs_db', JSON.stringify(list));
  return newStaff;
}

function updateMockStaff(id, data) {
  const list = initializeMockStaffs();
  const idx = list.findIndex(s => s.id === id);
  if (idx === -1) {
    throw { response: { status: 404, data: { message: 'Không tìm thấy nhân viên' } } };
  }
  
  if (list.some(s => s.tenDangNhap === data.tenDangNhap && s.id !== id)) {
    throw { response: { status: 400, data: { message: 'Tên đăng nhập đã tồn tại trong hệ thống' } } };
  }
  if (list.some(s => s.email === data.email && s.id !== id)) {
    throw { response: { status: 400, data: { message: 'Email đã được đăng ký bởi tài khoản khác' } } };
  }
  
  const updated = {
    ...list[idx],
    tenDangNhap: data.tenDangNhap,
    email: data.email,
    hoTen: data.hoTen,
    soDienThoai: data.soDienThoai || '',
    anhDaiDien: data.anhDaiDien || '',
    trangThaiHoatDong: data.trangThaiHoatDong !== undefined ? data.trangThaiHoatDong : list[idx].trangThaiHoatDong
  };
  
  list[idx] = updated;
  localStorage.setItem('mock_staffs_db', JSON.stringify(list));
  return updated;
}

function deleteMockStaff(id) {
  const list = initializeMockStaffs();
  const index = list.findIndex(s => s.id === id);
  if (index !== -1) {
    list.splice(index, 1);
    localStorage.setItem('mock_staffs_db', JSON.stringify(list));
  }
}

// --- MOCK PROMOTIONS DB IMPLEMENTATION ---

const defaultPromotions = [
  {
    id: 1,
    tenChienDich: 'Khuyến mãi Chào Hè 2026',
    giaTriGiam: 15,
    ngayBatDau: new Date(Date.now() - 2 * 24 * 60 * 60 * 1000).toISOString().split('.')[0],
    ngayKetThuc: new Date(Date.now() + 28 * 24 * 60 * 60 * 1000).toISOString().split('.')[0],
    trangThai: 1,
    variantIds: [11, 21],
    variantNames: ['Giày Thể Thao Nike Air Max 90 [NKE-AM90-RED-40] (Đỏ - 40)', 'Giày Chạy Bộ Adidas Ultraboost 22 [ADI-UB22-WHT-39] (Trắng - 39)'],
    ngayTao: new Date().toISOString()
  },
  {
    id: 2,
    tenChienDich: 'Siêu Sale Mùa Thu 2026',
    giaTriGiam: 20,
    ngayBatDau: new Date(Date.now() + 10 * 24 * 60 * 60 * 1000).toISOString().split('.')[0],
    ngayKetThuc: new Date(Date.now() + 40 * 24 * 60 * 60 * 1000).toISOString().split('.')[0],
    trangThai: 1,
    variantIds: [31],
    variantNames: ['Giày Sneaker Puma Cali Classic [PMA-CALI-WHT-40] (Trắng - 40)'],
    ngayTao: new Date().toISOString()
  },
  {
    id: 3,
    tenChienDich: 'Khuyến mãi Tết Ất Tỵ 2025',
    giaTriGiam: 10,
    ngayBatDau: new Date(Date.now() - 90 * 24 * 60 * 60 * 1000).toISOString().split('.')[0],
    ngayKetThuc: new Date(Date.now() - 60 * 24 * 60 * 60 * 1000).toISOString().split('.')[0],
    trangThai: 1,
    variantIds: [41],
    variantNames: ['Giày Đi Học Biti\'s Hunter Street [BTS-HTS-BLK-40] (Đen - 40)'],
    ngayTao: new Date().toISOString()
  },
  {
    id: 4,
    tenChienDich: 'Sự kiện Chạy bộ 2026',
    giaTriGiam: 5,
    ngayBatDau: new Date().toISOString().split('.')[0],
    ngayKetThuc: new Date(Date.now() + 10 * 24 * 60 * 60 * 1000).toISOString().split('.')[0],
    trangThai: 0,
    variantIds: [22],
    variantNames: ['Giày Chạy Bộ Adidas Ultraboost 22 [ADI-UB22-BLK-41] (Đen - 41)'],
    ngayTao: new Date().toISOString()
  }
];

function initializeMockPromotions() {
  const existing = localStorage.getItem('mock_promotions_db');
  if (existing) return JSON.parse(existing);
  localStorage.setItem('mock_promotions_db', JSON.stringify(defaultPromotions));
  return defaultPromotions;
}

function getMockPromotionsList(keyword, page, size) {
  let list = initializeMockPromotions();
  
  if (keyword) {
    const kw = keyword.toLowerCase();
    list = list.filter(p => p.tenChienDich.toLowerCase().includes(kw));
  }
  
  // Sắp xếp giảm dần theo ID (mới nhất lên đầu)
  list.sort((a, b) => b.id - a.id);
  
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

function createMockPromotion(data) {
  const list = initializeMockPromotions();
  
  // Check duplicates
  if (list.some(p => p.tenChienDich.toLowerCase() === data.tenChienDich.toLowerCase())) {
    throw { response: { status: 400, data: { message: 'Tên chiến dịch đã tồn tại trong hệ thống' } } };
  }
  
  // Validate dates
  const start = new Date(data.ngayBatDau);
  const end = new Date(data.ngayKetThuc);
  if (end <= start) {
    throw { response: { status: 400, data: { message: 'Ngày kết thúc phải sau ngày bắt đầu' } } };
  }
  
  // Resolve variant names
  const products = initializeMockProducts();
  const variantIds = data.variantIds || [];
  const variantNames = variantIds.map(vid => {
    let foundVariant = null;
    let foundProduct = null;
    for (const p of products) {
      const v = (p.bienTheList || []).find(x => x.id === vid);
      if (v) {
        foundVariant = v;
        foundProduct = p;
        break;
      }
    }
    if (foundVariant && foundProduct) {
      return `${foundProduct.tenSanPham} [${foundVariant.maSku}] (${foundVariant.tenMauSac} - ${foundVariant.giaTriKichCo})`;
    }
    return 'Biến thể #' + vid;
  });
  
  const newPromo = {
    id: Math.floor(100 + Math.random() * 900),
    tenChienDich: data.tenChienDich,
    giaTriGiam: data.giaTriGiam,
    ngayBatDau: data.ngayBatDau,
    ngayKetThuc: data.ngayKetThuc,
    trangThai: data.trangThai !== undefined ? data.trangThai : 1,
    variantIds,
    variantNames,
    ngayTao: new Date().toISOString()
  };
  
  list.push(newPromo);
  localStorage.setItem('mock_promotions_db', JSON.stringify(list));
  return newPromo;
}

function updateMockPromotion(id, data) {
  const list = initializeMockPromotions();
  const idx = list.findIndex(p => p.id === id);
  if (idx === -1) {
    throw { response: { status: 404, data: { message: 'Không tìm thấy đợt giảm giá' } } };
  }
  
  // Check duplicates excluding current ID
  if (list.some(p => p.tenChienDich.toLowerCase() === data.tenChienDich.toLowerCase() && p.id !== id)) {
    throw { response: { status: 400, data: { message: 'Tên chiến dịch đã tồn tại trong hệ thống' } } };
  }
  
  // Validate dates
  const start = new Date(data.ngayBatDau);
  const end = new Date(data.ngayKetThuc);
  if (end <= start) {
    throw { response: { status: 400, data: { message: 'Ngày kết thúc phải sau ngày bắt đầu' } } };
  }
  
  // Resolve variant names
  const products = initializeMockProducts();
  const variantIds = data.variantIds || [];
  const variantNames = variantIds.map(vid => {
    let foundVariant = null;
    let foundProduct = null;
    for (const p of products) {
      const v = (p.bienTheList || []).find(x => x.id === vid);
      if (v) {
        foundVariant = v;
        foundProduct = p;
        break;
      }
    }
    if (foundVariant && foundProduct) {
      return `${foundProduct.tenSanPham} [${foundVariant.maSku}] (${foundVariant.tenMauSac} - ${foundVariant.giaTriKichCo})`;
    }
    return 'Biến thể #' + vid;
  });
  
  const updated = {
    ...list[idx],
    tenChienDich: data.tenChienDich,
    giaTriGiam: data.giaTriGiam,
    ngayBatDau: data.ngayBatDau,
    ngayKetThuc: data.ngayKetThuc,
    trangThai: data.trangThai !== undefined ? data.trangThai : list[idx].trangThai,
    variantIds,
    variantNames
  };
  
  list[idx] = updated;
  localStorage.setItem('mock_promotions_db', JSON.stringify(list));
  return updated;
}

function deleteMockPromotion(id) {
  const list = initializeMockPromotions();
  const index = list.findIndex(p => p.id === id);
  if (index !== -1) {
    list.splice(index, 1);
    localStorage.setItem('mock_promotions_db', JSON.stringify(list));
  }
}

// --- MOCK ORDERS DB IMPLEMENTATION ---

const defaultOrders = [
  {
    id: 1,
    orderCode: 'HD-POS-001',
    customerName: 'Nguyễn Văn Khiêm',
    customerPhone: '0912345678',
    deliveryAddress: 'Mua trực tiếp tại quầy POS',
    createdDate: new Date(Date.now() - 2 * 24 * 60 * 60 * 1000).toISOString(),
    totalAmount: 2500000,
    paymentMethod: 'Tiền mặt',
    status: 3, // Đã hoàn thành
    note: 'Khách mua lẻ thanh toán tiền mặt tại quầy',
    customerUsername: 'khiemnv',
    staffName: 'Nguyễn Văn Nhân',
    orderDetails: [
      {
        id: 101,
        productVariantId: 11,
        sku: 'NKE-AM90-RED-40',
        productName: 'Giày Thể Thao Nike Air Max 90',
        size: 40,
        color: 'Đỏ',
        quantity: 1,
        unitPrice: 2500000,
        subTotal: 2500000
      }
    ]
  },
  {
    id: 2,
    orderCode: 'HD-WEB-002',
    customerName: 'Trần Huy Hoàng',
    customerPhone: '0987654321',
    deliveryAddress: '456 Đường Lê Lợi, Quận Gò Vấp, TP. HCM',
    createdDate: new Date(Date.now() - 5 * 60 * 60 * 1000).toISOString(),
    totalAmount: 4800000,
    paymentMethod: 'COD',
    status: 2, // Đang giao hàng
    note: 'Khách yêu cầu giao giờ hành chính',
    customerUsername: 'hoangth',
    staffName: 'Hệ thống',
    orderDetails: [
      {
        id: 102,
        productVariantId: 12,
        sku: 'NKE-AM90-BLK-42',
        productName: 'Giày Thể Thao Nike Air Max 90',
        size: 42,
        color: 'Đen',
        quantity: 2,
        unitPrice: 2400000,
        subTotal: 4800000
      }
    ]
  },
  {
    id: 3,
    orderCode: 'HD-WEB-003',
    customerName: 'Lê Thị Thanh Phương',
    customerPhone: '0934567890',
    deliveryAddress: '789 Trần Hưng Đạo, Quận 1, TP. HCM',
    createdDate: new Date(Date.now() - 45 * 60 * 1000).toISOString(),
    totalAmount: 3900000,
    paymentMethod: 'COD',
    status: 0, // Chờ xác nhận
    note: 'Đơn đặt hàng trực tuyến mới tinh',
    customerUsername: 'phuongltt',
    staffName: 'Hệ thống',
    orderDetails: [
      {
        id: 103,
        productVariantId: 21,
        sku: 'ADI-UB22-WHT-39',
        productName: 'Giày Chạy Bộ Adidas Ultraboost 22',
        size: 39,
        color: 'Trắng',
        quantity: 1,
        unitPrice: 3900000,
        subTotal: 3900000
      }
    ]
  },
  {
    id: 4,
    orderCode: 'HD-WEB-004',
    customerName: 'Nguyễn Văn Khiêm',
    customerPhone: '0912345678',
    deliveryAddress: '123 Phố Huế, Quận Hai Bà Trưng, Hà Nội',
    createdDate: new Date(Date.now() - 24 * 60 * 60 * 1000).toISOString(),
    totalAmount: 1950000,
    paymentMethod: 'Chuyển khoản',
    status: 1, // Chờ giao hàng
    note: 'Đã chuyển khoản qua ngân hàng Techcombank',
    customerUsername: 'khiemnv',
    staffName: 'Lê Thị Viên',
    orderDetails: [
      {
        id: 104,
        productVariantId: 32,
        sku: 'PMA-CALI-WHT-41',
        productName: 'Giày Sneaker Puma Cali Classic',
        size: 41,
        color: 'Trắng',
        quantity: 1,
        unitPrice: 1950000,
        subTotal: 1950000
      }
    ]
  },
  {
    id: 5,
    orderCode: 'HD-WEB-005',
    customerName: 'Lê Thị Thanh Phương',
    customerPhone: '0934567890',
    deliveryAddress: '66 Đường số 9, Quận 7, TP. HCM',
    createdDate: new Date(Date.now() - 3 * 24 * 60 * 60 * 1000).toISOString(),
    totalAmount: 850000,
    paymentMethod: 'PayPal',
    status: 3, // Đã hoàn thành
    note: 'Đã thanh toán qua Paypal quốc tế',
    customerUsername: 'phuongltt',
    staffName: 'Nguyễn Văn Nhân',
    orderDetails: [
      {
        id: 105,
        productVariantId: 41,
        sku: 'BTS-HTS-BLK-40',
        productName: 'Giày Đi Học Biti\'s Hunter Street',
        size: 40,
        color: 'Đen',
        quantity: 1,
        unitPrice: 850000,
        subTotal: 850000
      }
    ]
  },
  {
    id: 6,
    orderCode: 'HD-WEB-006',
    customerName: 'Nguyễn Văn Khiêm',
    customerPhone: '0912345678',
    deliveryAddress: '123 Phố Huế, Quận Hai Bà Trưng, Hà Nội',
    createdDate: new Date(Date.now() - 5 * 24 * 60 * 60 * 1000).toISOString(),
    totalAmount: 2500000,
    paymentMethod: 'COD',
    status: 4, // Đã hủy
    note: 'Khách gọi điện xin hủy đơn do đi công tác đột xuất',
    customerUsername: 'khiemnv',
    staffName: 'Hệ thống',
    orderDetails: [
      {
        id: 106,
        productVariantId: 11,
        sku: 'NKE-AM90-RED-40',
        productName: 'Giày Thể Thao Nike Air Max 90',
        size: 40,
        color: 'Đỏ',
        quantity: 1,
        unitPrice: 2500000,
        subTotal: 2500000
      }
    ]
  }
];

function initializeMockOrders() {
  const existing = localStorage.getItem('mock_orders_db');
  if (existing) return JSON.parse(existing);
  localStorage.setItem('mock_orders_db', JSON.stringify(defaultOrders));
  return defaultOrders;
}

function getMockOrdersList(keyword, status, orderType, page, size) {
  let list = initializeMockOrders();
  
  if (orderType === 'POS') {
    list = list.filter(o => o.orderCode.startsWith('HD-POS-'));
  } else if (orderType === 'WEB') {
    list = list.filter(o => o.orderCode.startsWith('HD-WEB-'));
  }

  if (status !== null && status !== undefined) {
    list = list.filter(o => o.status === parseInt(status));
  }
  
  if (keyword) {
    const kw = keyword.toLowerCase();
    list = list.filter(o => 
      o.orderCode.toLowerCase().includes(kw) || 
      o.customerName.toLowerCase().includes(kw) ||
      o.customerPhone.includes(kw)
    );
  }
  
  // Sort descending by date
  list.sort((a, b) => new Date(b.createdDate) - new Date(a.createdDate));
  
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

function createMockOrder(data) {
  const list = initializeMockOrders();
  const products = initializeMockProducts();
  const customers = initializeMockCustomers();
  const staffs = initializeMockStaffs();
  
  const orderDetails = [];
  let totalAmount = 0;
  
  const isPos = data.staffUserId !== null && data.staffUserId !== undefined;
  const orderItems = data.orderDetails || [];
  
  // Check inventory first (only for WEB orders)
  if (!isPos) {
    for (const item of orderItems) {
      let foundVariant = null;
      let foundProduct = null;
      
      for (const p of products) {
        const v = (p.bienTheList || []).find(x => x.id === item.productVariantId);
        if (v) {
          foundVariant = v;
          foundProduct = p;
          break;
        }
      }
      
      if (!foundVariant) {
        throw { response: { status: 400, data: { message: 'Không tìm thấy sản phẩm chi tiết ID: ' + item.productVariantId } } };
      }
      
      if (foundVariant.soLuongTon < item.quantity) {
        throw { response: { status: 400, data: { message: `Sản phẩm '${foundProduct.tenSanPham}' chỉ còn ${foundVariant.soLuongTon} đôi trong kho.` } } };
      }
    }
  }
  
  // Deduct inventory and build details
  for (const item of orderItems) {
    let foundVariant = null;
    let foundProduct = null;
    
    for (const p of products) {
      const v = (p.bienTheList || []).find(x => x.id === item.productVariantId);
      if (v) {
        foundVariant = v;
        foundProduct = p;
        break;
      }
    }
    
    if (foundVariant && foundProduct) {
      if (!isPos) {
        // Subtract stock only for WEB orders
        foundVariant.soLuongTon -= item.quantity;
      }
      
      const subTotal = foundVariant.giaBan * item.quantity;
      totalAmount += subTotal;
      
      orderDetails.push({
        id: Math.floor(1000 + Math.random() * 9000),
        productVariantId: item.productVariantId,
        sku: foundVariant.maSku,
        productName: foundProduct.tenSanPham,
        size: foundVariant.giaTriKichCo || 40,
        color: foundVariant.tenMauSac || 'Màu',
        quantity: item.quantity,
        unitPrice: foundVariant.giaBan,
        subTotal
      });
    }
  }
  
  // Save updated products stock only if stock was changed (WEB order)
  if (!isPos) {
    localStorage.setItem('mock_products_db', JSON.stringify(products));
  }
  
  // Voucher application
  let tienGiamGia = 0;
  let voucherCode = null;
  if (data.voucherCode) {
    try {
      const voucher = applyMockVoucher(data.voucherCode, totalAmount);
      if (voucher.loaiVoucher === 1) { // Tiền mặt
        tienGiamGia = voucher.giaTriGiam;
      } else { // Phần trăm
        tienGiamGia = totalAmount * (voucher.giaTriGiam / 100);
        if (voucher.giaTriGiamToiDa && tienGiamGia > voucher.giaTriGiamToiDa) {
          tienGiamGia = voucher.giaTriGiamToiDa;
        }
      }
      if (tienGiamGia > totalAmount) {
        tienGiamGia = totalAmount;
      }
      voucherCode = voucher.maVoucher;

      // Deduct voucher quantity
      const vouchersList = initializeMockVouchers();
      const vIdx = vouchersList.findIndex(v => v.id === voucher.id);
      if (vIdx !== -1) {
        vouchersList[vIdx].soLuong -= 1;
        localStorage.setItem('mock_vouchers_db', JSON.stringify(vouchersList));
      }
    } catch (err) {
      throw err;
    }
  }

  const finalAmount = totalAmount - tienGiamGia;

  // Find customer username
  let customerUsername = 'Khách lẻ';
  if (data.customerUserId) {
    const cust = customers.find(c => c.id === data.customerUserId);
    if (cust) customerUsername = cust.tenDangNhap;
  }
  
  // Find staff name
  let staffName = 'Hệ thống';
  if (data.staffUserId) {
    const stf = staffs.find(s => s.id === data.staffUserId);
    if (stf) staffName = stf.hoTen;
  }
  
  const status = data.status !== undefined ? data.status : 3; // Default Completed for POS
  
  const newOrder = {
    id: Math.floor(100 + Math.random() * 900),
    orderCode: 'HD-' + Math.floor(100000 + Math.random() * 900000),
    customerName: data.customerName || 'Khách lẻ',
    customerPhone: data.customerPhone || '',
    deliveryAddress: data.deliveryAddress || 'Mua tại quầy',
    createdDate: new Date().toISOString(),
    totalAmount: finalAmount,
    tienGiamGia,
    voucherCode,
    paymentMethod: data.paymentMethod || 'Tiền mặt',
    status,
    note: data.note || '',
    customerUsername,
    staffName,
    orderDetails
  };
  
  list.push(newOrder);
  localStorage.setItem('mock_orders_db', JSON.stringify(list));
  return newOrder;
}

function updateMockOrderStatus(id, newStatus) {
  const list = initializeMockOrders();
  const idx = list.findIndex(o => o.id === id);
  if (idx === -1) {
    throw { response: { status: 404, data: { message: 'Không tìm thấy hóa đơn' } } };
  }
  
  const order = list[idx];
  const oldStatus = order.status;
  
  if (oldStatus === newStatus) return order;
  
  const products = initializeMockProducts();
  
  // If transitioning to cancelled (4) and not already cancelled
  if (newStatus === 4 && oldStatus !== 4) {
    for (const item of order.orderDetails) {
      for (const p of products) {
        const v = (p.bienTheList || []).find(x => x.id === item.productVariantId);
        if (v) {
          v.soLuongTon += item.quantity;
          break;
        }
      }
    }
    localStorage.setItem('mock_products_db', JSON.stringify(products));

    // Restore Voucher quantity
    if (order.voucherCode) {
      const vouchersList = initializeMockVouchers();
      const vIdx = vouchersList.findIndex(v => v.maVoucher === order.voucherCode);
      if (vIdx !== -1) {
        vouchersList[vIdx].soLuong += 1;
        localStorage.setItem('mock_vouchers_db', JSON.stringify(vouchersList));
      }
    }
  }
  // If restoring from cancelled
  else if (oldStatus === 4 && newStatus !== 4) {
    // Check inventory first
    for (const item of order.orderDetails) {
      let foundVariant = null;
      let foundProduct = null;
      for (const p of products) {
        const v = (p.bienTheList || []).find(x => x.id === item.productVariantId);
        if (v) {
          foundVariant = v;
          foundProduct = p;
          break;
        }
      }
      if (foundVariant && foundVariant.soLuongTon < item.quantity) {
        throw { response: { status: 400, data: { message: `Không thể phục hồi đơn hàng! Sản phẩm '${foundProduct.tenSanPham}' không đủ số lượng tồn trong kho.` } } };
      }
    }

    // Check voucher first
    if (order.voucherCode) {
      const vouchersList = initializeMockVouchers();
      const vIdx = vouchersList.findIndex(v => v.maVoucher === order.voucherCode);
      if (vIdx !== -1 && vouchersList[vIdx].soLuong <= 0) {
        throw { response: { status: 400, data: { message: 'Không thể phục hồi đơn hàng! Mã voucher đã hết lượt sử dụng.' } } };
      }
    }
    
    // Deduct inventory
    for (const item of order.orderDetails) {
      for (const p of products) {
        const v = (p.bienTheList || []).find(x => x.id === item.productVariantId);
        if (v) {
          v.soLuongTon -= item.quantity;
          break;
        }
      }
    }
    localStorage.setItem('mock_products_db', JSON.stringify(products));

    // Deduct voucher quantity
    if (order.voucherCode) {
      const vouchersList = initializeMockVouchers();
      const vIdx = vouchersList.findIndex(v => v.maVoucher === order.voucherCode);
      if (vIdx !== -1) {
        vouchersList[vIdx].soLuong -= 1;
        localStorage.setItem('mock_vouchers_db', JSON.stringify(vouchersList));
      }
    }
  }
  
  order.status = newStatus;
  list[idx] = order;
  localStorage.setItem('mock_orders_db', JSON.stringify(list));
  return order;
}

// --- VOUCHER MOCK DB IMPLEMENTATION ---
const defaultVouchers = [
  {
    id: 1,
    maVoucher: 'GIAM50K',
    tenVoucher: 'Giảm 50K đơn từ 350K',
    loaiVoucher: 1,
    giaTriGiam: 50000,
    giaTriGiamToiDa: null,
    donToiThieu: 350000,
    soLuong: 100,
    ngayBatDau: new Date(Date.now() - 5 * 24 * 60 * 60 * 1000).toISOString().split('.')[0],
    ngayKetThuc: new Date(Date.now() + 60 * 24 * 60 * 60 * 1000).toISOString().split('.')[0],
    trangThai: 1
  },
  {
    id: 2,
    maVoucher: 'HE2026',
    tenVoucher: 'Giảm 10% tối đa 100K đơn từ 500K',
    loaiVoucher: 0,
    giaTriGiam: 10,
    giaTriGiamToiDa: 100000,
    donToiThieu: 500000,
    soLuong: 50,
    ngayBatDau: new Date(Date.now() - 5 * 24 * 60 * 60 * 1000).toISOString().split('.')[0],
    ngayKetThuc: new Date(Date.now() + 90 * 24 * 60 * 60 * 1000).toISOString().split('.')[0],
    trangThai: 1
  },
  {
    id: 3,
    maVoucher: 'SVIP',
    tenVoucher: 'Khách hàng siêu VIP giảm 20%',
    loaiVoucher: 0,
    giaTriGiam: 20,
    giaTriGiamToiDa: null,
    donToiThieu: 0,
    soLuong: 10,
    ngayBatDau: new Date(Date.now() - 5 * 24 * 60 * 60 * 1000).toISOString().split('.')[0],
    ngayKetThuc: new Date(Date.now() + 365 * 24 * 60 * 60 * 1000).toISOString().split('.')[0],
    trangThai: 1
  },
  {
    id: 4,
    maVoucher: 'EXPIRED',
    tenVoucher: 'Mã giảm giá hết hạn',
    loaiVoucher: 1,
    giaTriGiam: 100000,
    giaTriGiamToiDa: null,
    donToiThieu: 200000,
    soLuong: 5,
    ngayBatDau: new Date(Date.now() - 90 * 24 * 60 * 60 * 1000).toISOString().split('.')[0],
    ngayKetThuc: new Date(Date.now() - 1 * 24 * 60 * 60 * 1000).toISOString().split('.')[0],
    trangThai: 1
  }
];

function initializeMockVouchers() {
  const existing = localStorage.getItem('mock_vouchers_db');
  if (existing) return JSON.parse(existing);
  localStorage.setItem('mock_vouchers_db', JSON.stringify(defaultVouchers));
  return defaultVouchers;
}

function getMockVouchersList(keyword, status, page, size) {
  let list = initializeMockVouchers();
  if (keyword) {
    const kw = keyword.toLowerCase();
    list = list.filter(v => v.maVoucher.toLowerCase().includes(kw) || v.tenVoucher.toLowerCase().includes(kw));
  }
  if (status !== null && status !== undefined) {
    list = list.filter(v => v.trangThai === status);
  }
  // Sắp xếp giảm dần theo ID (mới nhất lên đầu)
  list.sort((a, b) => b.id - a.id);
  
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

function createMockVoucher(data) {
  const list = initializeMockVouchers();
  const cleanCode = data.maVoucher.trim().toUpperCase();
  if (list.some(v => v.maVoucher.toUpperCase() === cleanCode)) {
    throw { response: { status: 400, data: { message: `Mã voucher '${cleanCode}' đã tồn tại trong hệ thống` } } };
  }
  const start = new Date(data.ngayBatDau);
  const end = new Date(data.ngayKetThuc);
  if (end <= start) {
    throw { response: { status: 400, data: { message: 'Ngày kết thúc phải sau ngày bắt đầu' } } };
  }
  const newVoucher = {
    id: Math.floor(100 + Math.random() * 900),
    maVoucher: cleanCode,
    tenVoucher: data.tenVoucher,
    loaiVoucher: parseInt(data.loaiVoucher),
    giaTriGiam: parseFloat(data.giaTriGiam),
    giaTriGiamToiDa: data.giaTriGiamToiDa ? parseFloat(data.giaTriGiamToiDa) : null,
    donToiThieu: data.donToiThieu ? parseFloat(data.donToiThieu) : 0,
    soLuong: parseInt(data.soLuong),
    ngayBatDau: data.ngayBatDau,
    ngayKetThuc: data.ngayKetThuc,
    trangThai: data.trangThai !== undefined ? parseInt(data.trangThai) : 1,
    ngayTao: new Date().toISOString()
  };
  list.push(newVoucher);
  localStorage.setItem('mock_vouchers_db', JSON.stringify(list));
  return newVoucher;
}

function updateMockVoucher(id, data) {
  const list = initializeMockVouchers();
  const idx = list.findIndex(v => v.id === id);
  if (idx === -1) {
    throw { response: { status: 404, data: { message: 'Không tìm thấy voucher với ID: ' + id } } };
  }
  const cleanCode = data.maVoucher.trim().toUpperCase();
  if (list.some((v, index) => v.maVoucher.toUpperCase() === cleanCode && index !== idx)) {
    throw { response: { status: 400, data: { message: `Mã voucher '${cleanCode}' đã tồn tại trong hệ thống` } } };
  }
  const start = new Date(data.ngayBatDau);
  const end = new Date(data.ngayKetThuc);
  if (end <= start) {
    throw { response: { status: 400, data: { message: 'Ngày kết thúc phải sau ngày bắt đầu' } } };
  }
  list[idx] = {
    ...list[idx],
    maVoucher: cleanCode,
    tenVoucher: data.tenVoucher,
    loaiVoucher: parseInt(data.loaiVoucher),
    giaTriGiam: parseFloat(data.giaTriGiam),
    giaTriGiamToiDa: data.giaTriGiamToiDa ? parseFloat(data.giaTriGiamToiDa) : null,
    donToiThieu: data.donToiThieu ? parseFloat(data.donToiThieu) : 0,
    soLuong: parseInt(data.soLuong),
    ngayBatDau: data.ngayBatDau,
    ngayKetThuc: data.ngayKetThuc,
    trangThai: data.trangThai !== undefined ? parseInt(data.trangThai) : 1
  };
  localStorage.setItem('mock_vouchers_db', JSON.stringify(list));
  return list[idx];
}

function deleteMockVoucher(id) {
  const list = initializeMockVouchers();
  const idx = list.findIndex(v => v.id === id);
  if (idx !== -1) {
    list.splice(idx, 1);
    localStorage.setItem('mock_vouchers_db', JSON.stringify(list));
  }
}

function applyMockVoucher(code, orderAmount) {
  const list = initializeMockVouchers();
  const cleanCode = code.trim().toUpperCase();
  const voucher = list.find(v => v.maVoucher.toUpperCase() === cleanCode && v.trangThai === 1);
  if (!voucher) {
    throw { response: { status: 400, data: { message: 'Mã voucher không tồn tại hoặc đã bị ngừng kích hoạt' } } };
  }
  const now = new Date();
  const start = new Date(voucher.ngayBatDau);
  const end = new Date(voucher.ngayKetThuc);
  if (now < start) {
    throw { response: { status: 400, data: { message: 'Mã giảm giá này chưa đến thời hạn áp dụng' } } };
  }
  if (now > end) {
    throw { response: { status: 400, data: { message: 'Mã giảm giá này đã hết hạn sử dụng' } } };
  }
  if (voucher.soLuong <= 0) {
    throw { response: { status: 400, data: { message: 'Mã giảm giá này đã hết lượt sử dụng' } } };
  }
  if (orderAmount < voucher.donToiThieu) {
    throw { response: { status: 400, data: { message: `Giá trị đơn hàng chưa đạt tối thiểu để áp dụng mã này (Tối thiểu: ${voucher.donToiThieu.toLocaleString()}đ)` } } };
  }
  return voucher;
}

// --- RETURNS & EXCHANGES MOCK DB IMPLEMENTATION ---
const defaultReturns = [
  {
    id: 1,
    maYeuCau: 'DT-00000001',
    orderId: 1,
    orderCode: 'HD-POS-001',
    customerName: 'Nguyễn Văn Khiêm',
    customerPhone: '0912345678',
    orderDetailId: 101,
    productName: 'Giày Thể Thao Nike Air Max 90',
    sku: 'NKE-AM90-RED-40',
    size: 40,
    color: 'Đỏ',
    quantity: 1,
    unitPrice: 2500000,
    requestType: 1, // Đổi hàng
    reason: 'Size 40 hơi chật, đổi sang size 41',
    createdDate: new Date(Date.now() - 24 * 60 * 60 * 1000).toISOString(),
    processedDate: new Date().toISOString(),
    status: 2, // Đã hoàn thành
    newProductVariantId: 13,
    newProductName: 'Giày Thể Thao Nike Air Max 90',
    newSku: 'NKE-AM90-RED-41',
    newSize: 41,
    newColor: 'Đỏ',
    newUnitPrice: 2500000,
    phiDoiTra: 0,
    tienHoanTra: 0,
    note: 'Đã đổi hàng thành công tại quầy',
    staffName: 'Nguyễn Văn Nhân'
  },
  {
    id: 2,
    maYeuCau: 'DT-00000002',
    orderId: 5,
    orderCode: 'HD-WEB-005',
    customerName: 'Lê Thị Thanh Phương',
    customerPhone: '0934567890',
    orderDetailId: 105,
    productName: "Giày Đi Học Biti's Hunter Street",
    sku: 'BTS-HTS-BLK-40',
    size: 40,
    color: 'Đen',
    quantity: 1,
    unitPrice: 850000,
    requestType: 0, // Trả hàng hoàn tiền
    reason: 'Đế giày bị bong keo nhẹ',
    createdDate: new Date(Date.now() - 4 * 60 * 60 * 1000).toISOString(),
    processedDate: null,
    status: 0, // Chờ xử lý
    newProductVariantId: null,
    newProductName: null,
    newSku: null,
    newSize: null,
    newColor: null,
    phiDoiTra: 0,
    tienHoanTra: 850000,
    note: 'Khách gửi bưu điện yêu cầu hoàn tiền',
    staffName: 'Hệ thống'
  }
];

function initializeMockReturns() {
  const existing = localStorage.getItem('mock_returns_db');
  if (existing) return JSON.parse(existing);
  localStorage.setItem('mock_returns_db', JSON.stringify(defaultReturns));
  return defaultReturns;
}

function getMockReturnsList(keyword, status, page, size) {
  let list = initializeMockReturns();
  if (keyword) {
    const kw = keyword.toLowerCase();
    list = list.filter(r => 
      r.maYeuCau.toLowerCase().includes(kw) || 
      r.orderCode.toLowerCase().includes(kw) ||
      r.customerName.toLowerCase().includes(kw) ||
      (r.customerPhone && r.customerPhone.includes(kw))
    );
  }
  if (status !== null && status !== undefined) {
    list = list.filter(r => r.status === status);
  }
  
  list.sort((a, b) => new Date(b.createdDate) - new Date(a.createdDate));
  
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

function createMockReturn(data) {
  const list = initializeMockReturns();
  const orders = initializeMockOrders();
  const products = initializeMockProducts();
  const staffs = initializeMockStaffs();

  const order = orders.find(o => o.id === data.orderId);
  if (!order) {
    throw { response: { status: 404, data: { message: 'Không tìm thấy hóa đơn ID: ' + data.orderId } } };
  }
  if (order.status !== 3) {
    throw { response: { status: 400, data: { message: 'Chỉ đơn hàng đã hoàn thành mới được phép thực hiện đổi trả!' } } };
  }

  const detail = order.orderDetails.find(d => d.id === data.orderDetailId);
  if (!detail) {
    throw { response: { status: 404, data: { message: 'Không tìm thấy chi tiết hóa đơn ID: ' + data.orderDetailId } } };
  }

  if (data.quantity > detail.quantity) {
    throw { response: { status: 400, data: { message: 'Số lượng đổi trả không được vượt quá số lượng đã mua (' + detail.quantity + ')!' } } };
  }

  let newProductVariantId = null;
  let newProductName = null;
  let newSku = null;
  let newSize = null;
  let newColor = null;
  let newUnitPrice = null;

  if (data.requestType === 1) { // Đổi hàng
    if (!data.newProductVariantId) {
      throw { response: { status: 400, data: { message: 'Vui lòng chọn sản phẩm biến thể mới để đổi!' } } };
    }
    let foundVar = null;
    let foundProd = null;
    for (const p of products) {
      const v = (p.bienTheList || []).find(x => x.id === data.newProductVariantId);
      if (v) {
        foundVar = v;
        foundProd = p;
        break;
      }
    }

    if (!foundVar) {
      throw { response: { status: 404, data: { message: 'Không tìm thấy sản phẩm chi tiết mới ID: ' + data.newProductVariantId } } };
    }
    if (foundVar.soLuongTon < data.quantity) {
      throw { response: { status: 400, data: { message: `Sản phẩm đổi mới '${foundProd.tenSanPham}' chỉ còn ${foundVar.soLuongTon} đôi trong kho, không đủ để đổi!` } } };
    }

    newProductVariantId = foundVar.id;
    newProductName = foundProd.tenSanPham;
    newSku = foundVar.maSku;
    newSize = foundVar.giaTriKichCo || 40;
    newColor = foundVar.tenMauSac || 'Màu';
    newUnitPrice = foundVar.giaBan;
  }

  let staffName = 'Hệ thống';
  if (data.staffUserId) {
    const staff = staffs.find(s => s.id === data.staffUserId);
    if (staff) staffName = staff.hoTen;
  }

  const phiDoiTra = data.phiDoiTra !== undefined ? parseFloat(data.phiDoiTra) : 0;
  let tienHoanTra = 0;

  if (data.tienHoanTra !== undefined) {
    tienHoanTra = parseFloat(data.tienHoanTra);
  } else {
    const originalAmount = detail.unitPrice * data.quantity;
    if (data.requestType === 0) { // Trả hàng - Hoàn tiền
      const totalOrderAmount = order.totalAmount + (order.tienGiamGia || 0);
      const voucherDiscountProportion = totalOrderAmount > 0 && order.tienGiamGia ? (order.tienGiamGia * originalAmount) / totalOrderAmount : 0;
      tienHoanTra = originalAmount - voucherDiscountProportion;
    } else { // Đổi hàng
      const newAmount = newUnitPrice * data.quantity;
      tienHoanTra = originalAmount - newAmount - phiDoiTra;
    }
  }

  const newReturn = {
    id: Math.floor(100 + Math.random() * 900),
    maYeuCau: 'DT-' + Math.floor(10000000 + Math.random() * 90000000),
    orderId: data.orderId,
    orderCode: order.orderCode,
    customerName: order.customerName,
    customerPhone: order.customerPhone,
    orderDetailId: data.orderDetailId,
    productName: detail.productName,
    sku: detail.sku,
    size: detail.size,
    color: detail.color,
    quantity: data.quantity,
    unitPrice: detail.unitPrice,
    requestType: data.requestType,
    reason: data.reason,
    createdDate: new Date().toISOString(),
    processedDate: null,
    status: 0,
    newProductVariantId,
    newProductName,
    newSku,
    newSize,
    newColor,
    newUnitPrice,
    phiDoiTra,
    tienHoanTra,
    note: data.note || '',
    staffName
  };

  list.push(newReturn);
  localStorage.setItem('mock_returns_db', JSON.stringify(list));
  return newReturn;
}

function updateMockReturnStatus(id, newStatus, note, staffUserId) {
  const list = initializeMockReturns();
  const idx = list.findIndex(r => r.id === id);
  if (idx === -1) {
    throw { response: { status: 404, data: { message: 'Không tìm thấy yêu cầu đổi trả' } } };
  }

  const request = list[idx];
  const oldStatus = request.status;

  if (oldStatus === newStatus) return request;

  if (oldStatus === 2) {
    throw { response: { status: 400, data: { message: 'Không thể cập nhật yêu cầu đổi trả đã hoàn thành!' } } };
  }
  if (oldStatus === 3) {
    throw { response: { status: 400, data: { message: 'Không thể cập nhật yêu cầu đổi trả đã từ chối!' } } };
  }

  const staffs = initializeMockStaffs();
  if (staffUserId) {
    const staff = staffs.find(s => s.id === parseInt(staffUserId));
    if (staff) request.staffName = staff.hoTen;
  }

  if (newStatus === 2) {
    const products = initializeMockProducts();

    // 1. Hoàn trả sản phẩm cũ về kho
    for (const p of products) {
      const v = (p.bienTheList || []).find(x => x.maSku === request.sku);
      if (v) {
        v.soLuongTon += request.quantity;
        break;
      }
    }

    // 2. Nếu là đổi hàng -> Trừ sản phẩm mới khỏi kho
    if (request.requestType === 1) {
      for (const p of products) {
        const v = (p.bienTheList || []).find(x => x.id === request.newProductVariantId);
        if (v) {
          if (v.soLuongTon < request.quantity) {
            throw { response: { status: 400, data: { message: 'Không thể hoàn thành! Sản phẩm mới không đủ tồn kho.' } } };
          }
          v.soLuongTon -= request.quantity;
          break;
        }
      }
    }

    localStorage.setItem('mock_products_db', JSON.stringify(products));
    request.processedDate = new Date().toISOString();
  } else if (newStatus === 3) {
    request.processedDate = new Date().toISOString();
  }

  request.status = newStatus;
  if (note) request.note = note;

  list[idx] = request;
  localStorage.setItem('mock_returns_db', JSON.stringify(list));
  return request;
}

function deleteMockReturn(id) {
  const list = initializeMockReturns();
  const idx = list.findIndex(r => r.id === id);
  if (idx !== -1) {
    if (list[idx].status === 2) {
      throw { response: { status: 400, data: { message: 'Không thể xóa yêu cầu đổi trả đã hoàn thành!' } } };
    }
    list.splice(idx, 1);
    localStorage.setItem('mock_returns_db', JSON.stringify(list));
  }
}

// --- MOCK SUPPLIERS & IMPORTS DB IMPLEMENTATION ---

const defaultSuppliers = [
  {
    id: 1,
    maNhaCungCap: 'NCC-NIKE-VN',
    tenNhaCungCap: 'Công ty TNHH Nike Việt Nam',
    soDienThoai: '02838248888',
    email: 'contact@nike.com.vn',
    diaChi: 'Lầu 8, Tòa nhà Metropolitan, 235 Đồng Khởi, Quận 1, TP. HCM',
    trangThai: 1
  },
  {
    id: 2,
    maNhaCungCap: 'NCC-ADI-SEA',
    tenNhaCungCap: 'Công ty TNHH Adidas Việt Nam',
    soDienThoai: '02839156000',
    email: 'contact@adidas.com.vn',
    diaChi: 'Tầng 22, Tòa nhà Deutsches Haus, 33 Lê Duẩn, Quận 1, TP. HCM',
    trangThai: 1
  }
];

const defaultImports = [
  {
    id: 1,
    maPhieuNhap: 'PNK-2026-0001',
    idNhaCungCap: 1,
    tenNhaCungCap: 'Công ty TNHH Nike Việt Nam',
    ngayNhap: new Date(Date.now() - 10 * 24 * 60 * 60 * 1000).toISOString(),
    tongTien: 29000000,
    trangThai: 1, // Đã nhập kho
    ghiChu: 'Nhập bổ sung kho đầu tháng',
    nhanVienName: 'Quản trị viên',
    chiTietPhieuNhaps: [
      {
        id: 1001,
        idSanPhamChiTiet: 11,
        sku: 'NKE-AM90-RED-40',
        productName: 'Giày Thể Thao Nike Air Max 90',
        size: 40,
        color: 'Đỏ',
        soLuong: 10,
        donGiaNhap: 1500000
      },
      {
        id: 1002,
        idSanPhamChiTiet: 12,
        sku: 'NKE-AM90-BLK-42',
        productName: 'Giày Thể Thao Nike Air Max 90',
        size: 42,
        color: 'Đen',
        soLuong: 10,
        donGiaNhap: 1400000
      }
    ]
  }
];

function initializeMockSuppliers() {
  const existing = localStorage.getItem('mock_suppliers_db');
  if (existing) return JSON.parse(existing);
  localStorage.setItem('mock_suppliers_db', JSON.stringify(defaultSuppliers));
  return defaultSuppliers;
}

function initializeMockImports() {
  const existing = localStorage.getItem('mock_imports_db');
  if (existing) return JSON.parse(existing);
  localStorage.setItem('mock_imports_db', JSON.stringify(defaultImports));
  return defaultImports;
}

function getMockSuppliersList(keyword, active, page, size) {
  let list = initializeMockSuppliers();
  if (active !== null && active !== undefined) {
    list = list.filter(s => s.trangThai === parseInt(active));
  }
  if (keyword) {
    const kw = keyword.toLowerCase();
    list = list.filter(s => 
      s.maNhaCungCap.toLowerCase().includes(kw) || 
      s.tenNhaCungCap.toLowerCase().includes(kw) || 
      s.soDienThoai.includes(kw)
    );
  }
  // Sắp xếp giảm dần theo ID (mới nhất lên đầu)
  list.sort((a, b) => b.id - a.id);
  
  const start = page * size;
  const end = start + size;
  const content = list.slice(start, end);
  return {
    content,
    totalPages: Math.ceil(list.length / size),
    totalElements: list.length,
    size,
    number: page
  };
}

function createMockSupplier(data) {
  const list = initializeMockSuppliers();
  const newSupplier = {
    id: Math.floor(100 + Math.random() * 900),
    maNhaCungCap: data.maNhaCungCap || `NCC-${Date.now()}`,
    tenNhaCungCap: data.tenNhaCungCap,
    soDienThoai: data.soDienThoai || '',
    email: data.email || '',
    diaChi: data.diaChi || '',
    trangThai: data.trangThai !== undefined ? data.trangThai : 1
  };
  list.push(newSupplier);
  localStorage.setItem('mock_suppliers_db', JSON.stringify(list));
  return newSupplier;
}

function updateMockSupplier(id, data) {
  const list = initializeMockSuppliers();
  const idx = list.findIndex(s => s.id === id);
  if (idx === -1) {
    throw { response: { status: 404, data: { message: 'Không tìm thấy nhà cung cấp' } } };
  }
  list[idx] = {
    ...list[idx],
    tenNhaCungCap: data.tenNhaCungCap,
    soDienThoai: data.soDienThoai,
    email: data.email,
    diaChi: data.diaChi,
    trangThai: data.trangThai !== undefined ? data.trangThai : list[idx].trangThai
  };
  localStorage.setItem('mock_suppliers_db', JSON.stringify(list));
  return list[idx];
}

function deleteMockSupplier(id) {
  const list = initializeMockSuppliers();
  const idx = list.findIndex(s => s.id === id);
  if (idx !== -1) {
    list.splice(idx, 1);
    localStorage.setItem('mock_suppliers_db', JSON.stringify(list));
  }
}

function getMockImportsList(keyword, status, page, size) {
  let list = initializeMockImports();
  if (status !== null && status !== undefined) {
    list = list.filter(i => i.trangThai === parseInt(status));
  }
  if (keyword) {
    const kw = keyword.toLowerCase();
    list = list.filter(i => 
      i.maPhieuNhap.toLowerCase().includes(kw) || 
      i.tenNhaCungCap.toLowerCase().includes(kw)
    );
  }
  // Sort descending
  list.sort((a, b) => new Date(b.ngayNhap) - new Date(a.ngayNhap));
  const start = page * size;
  const end = start + size;
  const content = list.slice(start, end);
  return {
    content,
    totalPages: Math.ceil(list.length / size),
    totalElements: list.length,
    size,
    number: page
  };
}

function createMockImport(data) {
  const list = initializeMockImports();
  const suppliers = initializeMockSuppliers();
  const supplier = suppliers.find(s => s.id === data.idNhaCungCap);
  if (!supplier) {
    throw { response: { status: 400, data: { message: 'Không tìm thấy nhà cung cấp' } } };
  }
  
  const products = initializeMockProducts();
  const chiTietPhieuNhaps = [];
  let tongTien = 0;
  
  const importItems = data.chiTietPhieuNhaps || [];
  for (const item of importItems) {
    let foundVariant = null;
    let foundProduct = null;
    for (const p of products) {
      const v = (p.bienTheList || []).find(x => x.id === item.idSanPhamChiTiet);
      if (v) {
        foundVariant = v;
        foundProduct = p;
        break;
      }
    }
    if (!foundVariant) {
      throw { response: { status: 400, data: { message: 'Không tìm thấy sản phẩm chi tiết ID: ' + item.idSanPhamChiTiet } } };
    }
    
    const qty = parseInt(item.soLuong);
    const cost = parseFloat(item.donGiaNhap);
    const subTotal = qty * cost;
    tongTien += subTotal;
    
    chiTietPhieuNhaps.push({
      id: Math.floor(1000 + Math.random() * 9000),
      idSanPhamChiTiet: item.idSanPhamChiTiet,
      sku: foundVariant.maSku,
      productName: foundProduct.tenSanPham,
      size: foundVariant.giaTriKichCo || 40,
      color: foundVariant.tenMauSac || 'Màu',
      soLuong: qty,
      donGiaNhap: cost
    });
  }
  
  const newImport = {
    id: Math.floor(100 + Math.random() * 900),
    maPhieuNhap: `PNK-${Date.now().toString().slice(-6)}`,
    idNhaCungCap: data.idNhaCungCap,
    tenNhaCungCap: supplier.tenNhaCungCap,
    ngayNhap: new Date().toISOString(),
    tongTien,
    trangThai: 0, // Chờ nhập kho
    ghiChu: data.ghiChu || '',
    nhanVienName: 'Quản trị viên',
    chiTietPhieuNhaps
  };
  
  list.push(newImport);
  localStorage.setItem('mock_imports_db', JSON.stringify(list));
  return newImport;
}

function updateMockImportStatus(id, status) {
  const list = initializeMockImports();
  const idx = list.findIndex(i => i.id === id);
  if (idx === -1) {
    throw { response: { status: 404, data: { message: 'Không tìm thấy phiếu nhập kho' } } };
  }
  
  const pnk = list[idx];
  if (pnk.trangThai !== 0) {
    throw { response: { status: 400, data: { message: 'Chỉ có thể cập nhật trạng thái phiếu Chờ nhập kho!' } } };
  }
  
  if (status === 1) {
    // Approve: add stock & update product cost prices
    const products = initializeMockProducts();
    for (const item of pnk.chiTietPhieuNhaps) {
      for (const p of products) {
        const v = (p.bienTheList || []).find(x => x.id === item.idSanPhamChiTiet);
        if (v) {
          v.soLuongTon = (v.soLuongTon || 0) + item.soLuong;
          v.giaNhap = item.donGiaNhap; // update variant cost price
          break;
        }
      }
    }
    localStorage.setItem('mock_products_db', JSON.stringify(products));
  }
  
  pnk.trangThai = status;
  list[idx] = pnk;
  localStorage.setItem('mock_imports_db', JSON.stringify(list));
  return pnk;
}

export default api;
