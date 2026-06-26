package com.titanium.shoeshop.service.impl;

import com.titanium.shoeshop.service.AttributeService;

import com.titanium.shoeshop.dto.AttributeResponse;
import com.titanium.shoeshop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttributeServiceImpl implements AttributeService {

    private final ThuongHieuRepository thuongHieuRepository;
    private final DanhMucRepository danhMucRepository;
    private final DeGiayRepository deGiayRepository;
    private final ChatLieuRepository chatLieuRepository;
    private final CoGiayRepository coGiayRepository;
    private final KichCoRepository kichCoRepository;
    private final MauSacRepository mauSacRepository;

    public AttributeResponse getProductAttributes() {
        List<Map<String, Object>> brands = thuongHieuRepository.findAll().stream().map(b -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", b.getId());
            map.put("name", b.getTenThuongHieu());
            return map;
        }).collect(Collectors.toList());

        List<Map<String, Object>> categories = danhMucRepository.findAll().stream().map(c -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());
            map.put("name", c.getTenDanhMuc());
            return map;
        }).collect(Collectors.toList());

        List<Map<String, Object>> soles = deGiayRepository.findAll().stream().map(s -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", s.getId());
            map.put("name", s.getTenDeGiay());
            return map;
        }).collect(Collectors.toList());

        List<Map<String, Object>> materials = chatLieuRepository.findAll().stream().map(m -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", m.getId());
            map.put("name", m.getTenChatLieu());
            return map;
        }).collect(Collectors.toList());

        List<Map<String, Object>> collars = coGiayRepository.findAll().stream().map(c -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());
            map.put("name", c.getTenCoGiay());
            return map;
        }).collect(Collectors.toList());

        List<Map<String, Object>> sizes = kichCoRepository.findAll().stream().map(s -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", s.getId());
            map.put("value", s.getGiaTri());
            return map;
        }).collect(Collectors.toList());

        List<Map<String, Object>> colors = mauSacRepository.findAll().stream().map(c -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());
            map.put("name", c.getTenMau());
            map.put("hex", c.getMaHex());
            return map;
        }).collect(Collectors.toList());

        return AttributeResponse.builder()
                .brands(brands)
                .categories(categories)
                .soles(soles)
                .materials(materials)
                .collars(collars)
                .sizes(sizes)
                .colors(colors)
                .build();
    }
}
