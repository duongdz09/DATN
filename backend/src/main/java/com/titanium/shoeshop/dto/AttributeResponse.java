package com.titanium.shoeshop.dto;

import lombok.*;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttributeResponse {
    private List<Map<String, Object>> brands;
    private List<Map<String, Object>> categories;
    private List<Map<String, Object>> soles;
    private List<Map<String, Object>> materials;
    private List<Map<String, Object>> collars;
    private List<Map<String, Object>> sizes;
    private List<Map<String, Object>> colors;
}
