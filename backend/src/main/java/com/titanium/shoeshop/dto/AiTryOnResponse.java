package com.titanium.shoeshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiTryOnResponse {
    private String predictionId;
    private String status;
    private String outputImageUrl;
    private String transparentShoeImageUrl;
    private String message;
    private String maBoThu;
    private String tenBoThu;
    private Long sanPhamId;
}
