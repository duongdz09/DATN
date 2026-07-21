package com.titanium.shoeshop;

import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

public class TestRestClient {
    public static void main(String[] args) {
        String key = "75336545-15f7-4819-b12f-5c562ba7230e:6c0b69ea58c8fd9d43755b289a9f70b9";
        String statusUrl = "https://queue.fal.run/fal-ai/fashn/requests/019f6b2f-3245-7783-8193-498730a8c937/status";
        
        System.out.println("Starting RestTemplate test...");
        RestTemplate restTemplate = new RestTemplate();
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Key " + key);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        
        try {
            System.out.println("Sending GET request to: " + statusUrl);
            ResponseEntity<Map> response = restTemplate.exchange(
                    statusUrl,
                    HttpMethod.GET,
                    entity,
                    Map.class
            );
            System.out.println("Response Status Code: " + response.getStatusCode());
            System.out.println("Response Body: " + response.getBody());
        } catch (Exception e) {
            System.out.println("Exception occurred: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
        }
    }
}
