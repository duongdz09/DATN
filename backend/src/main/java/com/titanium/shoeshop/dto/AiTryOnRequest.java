package com.titanium.shoeshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiTryOnRequest {
    private String shoeImageUrl;
    private String modelPoseImageUrl;
    private Long sanPhamId;
    private Long bienTheId;
}
