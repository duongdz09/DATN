package com.titanium.shoeshop.service;

import com.titanium.shoeshop.dto.*;
import com.titanium.shoeshop.entity.*;
import com.titanium.shoeshop.repository.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public interface AnalyticsService {
    AnalyticsResponse getAnalyticsData();
    AnalyticsResponse getAnalyticsData(String period, String startDate, String endDate);
}
