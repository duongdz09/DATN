import * as yup from 'yup';

// Định nghĩa regex cho số điện thoại Việt Nam
const phoneRegExp = /^(03|05|07|08|09|01[2|6|8|9])([0-9]{8})$/;

// Schema validation đăng nhập
export const loginSchema = yup.object().shape({
  identifier: yup.string()
    .required('Tên đăng nhập, Email hoặc SĐT không được để trống')
    .min(3, 'Tên đăng nhập phải chứa ít nhất 3 ký tự'),
  password: yup.string()
    .required('Mật khẩu không được để trống')
    .min(6, 'Mật khẩu phải chứa ít nhất 6 ký tự')
});

// Schema validation đăng ký
export const signupSchema = yup.object().shape({
  fullName: yup.string()
    .required('Họ và tên không được để trống')
    .min(2, 'Họ và tên phải chứa ít nhất 2 ký tự')
    .max(100, 'Họ và tên không được dài quá 100 ký tự'),
  identifier: yup.string()
    .required('Email hoặc Số điện thoại không được để trống')
    .test('emailOrPhone', 'Email hoặc Số điện thoại không hợp lệ', function (value) {
      if (!value) return false;
      const isEmail = yup.string().email().isValidSync(value);
      const isPhone = phoneRegExp.test(value);
      return isEmail || isPhone;
    }),
  password: yup.string()
    .required('Mật khẩu không được để trống')
    .min(6, 'Mật khẩu phải chứa ít nhất 6 ký tự')
    .matches(/^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,}$/, 'Mật khẩu phải bao gồm cả chữ và số'),
  confirmPassword: yup.string()
    .required('Xác nhận mật khẩu không được để trống')
    .oneOf([yup.ref('password'), null], 'Mật khẩu xác nhận không trùng khớp')
});
