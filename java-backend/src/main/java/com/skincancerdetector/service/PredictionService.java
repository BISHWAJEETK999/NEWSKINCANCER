
package com.skincancerdetector.service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skincancerdetector.dto.PredictionResponse;

@Service
public class PredictionService {

    private static final long MAX_SIZE = 10L * 1024 * 1024;

    private final AiServiceClient aiServiceClient;
    private final ObjectMapper objectMapper;

    public PredictionService(
            AiServiceClient aiServiceClient,
            ObjectMapper objectMapper) {

        this.aiServiceClient = aiServiceClient;
        this.objectMapper = objectMapper;
    }

    public PredictionResponse predict(MultipartFile file) {

        validate(file);

        Map<String, Object> raw = aiServiceClient.predict(file);

        String predictedClass =
                (String) raw.get("predicted_class");

        Object confidenceValue =
                raw.get("confidence_score");

        String predictionStatus =
                (String) raw.get("prediction_status");

        if (predictedClass == null ||
                confidenceValue == null ||
                !"success".equalsIgnoreCase(predictionStatus)) {

            throw new ApiException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "The AI service returned an incomplete prediction."
            );
        }

        double confidenceScore =
                ((Number) confidenceValue).doubleValue();

        Map<String, Double> probabilities =
                new HashMap<>();

        Object probabilityObject =
                raw.get("all_class_probabilities");

        if (probabilityObject instanceof Map<?, ?> probabilityMap) {

            for (Map.Entry<?, ?> entry : probabilityMap.entrySet()) {

                if (entry.getKey() instanceof String key &&
                        entry.getValue() instanceof Number value) {

                    probabilities.put(
                            key,
                            value.doubleValue()
                    );
                }
            }
        }

        if (probabilities.isEmpty()) {
            throw new ApiException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No prediction probabilities were returned."
            );
        }

        return new PredictionResponse(
                predictedClass,
                confidenceScore,
                probabilities,
                predictionStatus,
                null
        );
    }

    private void validate(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Please choose an image to analyze."
            );
        }

        String name = file.getOriginalFilename() != null
                ? file.getOriginalFilename().toLowerCase()
                : "";

        String contentType = file.getContentType() != null
                ? file.getContentType().toLowerCase()
                : "";

        boolean typeOk =
                contentType.equals("image/jpeg") ||
                contentType.equals("image/jpg") ||
                contentType.equals("image/png") ||
                name.endsWith(".jpg") ||
                name.endsWith(".jpeg") ||
                name.endsWith(".png");

        if (!typeOk) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported file type. Upload JPG, JPEG, or PNG."
            );
        }

        if (file.getSize() > MAX_SIZE) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "File is too large. Maximum size is 10 MB."
            );
        }
    }

    public String scoresToJson(
            Map<String, Double> probabilities) {

        try {
            return objectMapper.writeValueAsString(
                    probabilities != null
                            ? probabilities
                            : Collections.emptyMap()
            );

        } catch (Exception ex) {
            return "{}";
        }
    }
}
