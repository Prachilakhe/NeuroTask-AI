package com.backend.taskmanagementsystem.service;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TaskPrioritizationService {

    private final RestTemplate restTemplate = new RestTemplate();

    // This method calls the Flask prioritization endpoint
    public List<Map<String, Object>> getPrioritizedTasks(List<Map<String, Object>> tasksList) {
        String url = "http://localhost:5000/prioritize"; // Flask API endpoint

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> requestPayload = new HashMap<>();
        requestPayload.put("tasks", tasksList);

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestPayload, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(url, requestEntity, Map.class);

        // Assuming the Flask API returns a JSON object with key "results"
        return (List<Map<String, Object>>) ((Map) response.getBody()).get("results");
    }
}

