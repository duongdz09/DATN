package com.titanium.shoeshop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoiTraHangRequest {

    @NotNull(message = "ID hóa đơn không được để trống")
    private Long orderId;

    @NotNull(message = "ID chi tiết hóa đơn không được để trống")
    private Long orderDetailId;

    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 1, message = "Số lượng phải lớn hơn hoặc bằng 1")
    private Integer quantity;

    @NotNull(message = "Kiểu yêu cầu không được để trống (0: Trả hàng, 1: Đổi hàng)")
    private Integer requestType; // 0: Trả hàng, 1: Đổi hàng

    @NotBlank(message = "Lý do đổi trả không được để trống")
    private String reason;

    private Long newProductVariantId; // Bắt buộc nếu requestType = 1

    private BigDecimal phiDoiTra; // Phí đổi trả nếu có

    private BigDecimal tienHoanTra; // Số tiền hoàn hoặc cần đóng thêm

    private String note;

    private Long staffUserId;
}
