package com.titanium.shoeshop.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiaChiKhachHangDTO {
    private Long id;
    
    private Long idNguoiDung;
    
    private String tenNguoiNhan;
    
    private String soDienThoaiNhan;
    
    private String tinhThanhPho;
    
    private String quanHuyen;
    
    private String phuongXa;
    
    private String diaChiChiTiet;
    
    private String diaChiDayDu;
    
    @Builder.Default
    private String tenGoiNho = "Nhà riêng";
    
    @Builder.Default
    private Boolean laMacDinh = false;
    
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;

    // Aliases for convenient frontend binding
    @JsonProperty("name")
    public String getName() {
        return this.tenNguoiNhan;
    }

    @JsonProperty("phone")
    public String getPhone() {
        return this.soDienThoaiNhan;
    }

    @JsonProperty("address")
    public String getAddress() {
        return this.diaChiDayDu;
    }

    @JsonProperty("label")
    public String getLabel() {
        return this.tenGoiNho;
    }

    @JsonProperty("isDefault")
    public Boolean getIsDefault() {
        return this.laMacDinh;
    }

    @JsonProperty("receiverName")
    public String getReceiverName() {
        return this.tenNguoiNhan;
    }

    @JsonProperty("receiverPhone")
    public String getReceiverPhone() {
        return this.soDienThoaiNhan;
    }

    @JsonProperty("fullAddress")
    public String getFullAddress() {
        return this.diaChiDayDu;
    }
}
