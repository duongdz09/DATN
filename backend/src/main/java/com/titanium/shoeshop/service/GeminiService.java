package com.titanium.shoeshop.service;

import com.titanium.shoeshop.entity.SanPham;
import com.titanium.shoeshop.entity.SanPhamChiTiet;
import com.titanium.shoeshop.entity.TinNhanChat;
import com.titanium.shoeshop.repository.SanPhamChiTietRepository;
import com.titanium.shoeshop.repository.SanPhamRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import java.util.*;

public interface GeminiService {
    public String getAiResponse(String customerName, List<TinNhanChat> history);
    public String evaluateFashionStyle(String shoeName, String color, String gender, String outfitType);
}
