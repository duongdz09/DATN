package com.titanium.shoeshop.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoucherRequest {

    @NotBlank(message = "Mã voucher không được để trống")
    @Size(max = 50, message = "Mã voucher tối đa 50 ký tự")
    private String maVoucher;

    @NotBlank(message = "Tên voucher không được để trống")
    @Size(max = 150, message = "Tên voucher tối đa 150 ký tự")
    private String tenVoucher;

    @NotNull(message = "Loại voucher không được để trống")
    private Integer loaiVoucher; // 0: Phần trăm (%), 1: Tiền mặt (VND)

    @NotNull(message = "Giá trị giảm không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá trị giảm phải lớn hơn 0")
    private BigDecimal giaTriGiam;

    private BigDecimal giaTriGiamToiDa; // nullable

    @NotNull(message = "Giá trị đơn tối thiểu không được để trống")
    @DecimalMin(value = "0.0", message = "Giá trị đơn tối thiểu phải từ 0 trở lên")
    private BigDecimal donToiThieu;

    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 0, message = "Số lượng không được âm")
    private Integer soLuong;

    @NotNull(message = "Ngày bắt đầu không được để trống")
    private LocalDateTime ngayBatDau;

    @NotNull(message = "Ngày kết thúc không được để trống")
    private LocalDateTime ngayKetThuc;

    @NotNull(message = "Trạng thái không được để trống")
    private Integer trangThai; // 1: Active, 0: Disabled

    private String hangThanhVienApDung; // ALL, BRONZE, SILVER, GOLD, DIAMOND
}
