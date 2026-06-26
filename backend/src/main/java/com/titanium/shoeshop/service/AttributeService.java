package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.AttributeResponse;
import com.titanium.shoeshop.repository.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public interface AttributeService {
    public AttributeResponse getProductAttributes();

}
