
package com.skincancerdetector.service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skincancerdetector.config.AiServiceProperties;

@Service
public class AiServiceClient {

    private static final Logger log =
            LoggerFactory.getLogger(AiServiceClient.class);

    private final RestTemplate restTemplate;
    private final AiServiceProperties properties;
    private final ObjectMapper objectMapper;

    public AiServiceClient(
            AiServiceProperties properties,
            ObjectMapper objectMapper) {

        this.properties = properties;
        this.objectMapper = objectMapper;
        this.restTemplate = new RestTemplate();
    }

    /**
     * Sends the uploaded image to Python FastAPI.
     */
    public Map<String, Object> predict(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Please choose an image to analyze."
            );
        }

        byte[] imageBytes = resourceBytes(file);

        String filename = file.getOriginalFilename();

        if (filename == null || filename.isBlank()) {
            filename = "image.jpg";
        }

        MediaType imageType = MediaType.IMAGE_JPEG;

        try {
            if (file.getContentType() != null) {
                imageType = MediaType.parseMediaType(
                        file.getContentType()
                );
            }
        } catch (Exception ex) {
            log.warn("Invalid content type. Using JPEG.");
        }

        final String uploadedFilename = filename;

        ByteArrayResource imageResource =
                new ByteArrayResource(imageBytes) {
                    @Override
                    public String getFilename() {
                        return uploadedFilename;
                    }
                };

        HttpHeaders imageHeaders = new HttpHeaders();
        imageHeaders.setContentType(imageType);
        imageHeaders.setContentDispositionFormData(
                "file",
                uploadedFilename
        );

        HttpEntity<ByteArrayResource> imagePart =
                new HttpEntity<>(imageResource, imageHeaders);

        MultiValueMap<String, Object> multipartBody =
                new LinkedMultiValueMap<>();

        multipartBody.add("file", imagePart);

        HttpHeaders requestHeaders = new HttpHeaders();

        requestHeaders.setContentType(
                MediaType.MULTIPART_FORM_DATA
        );

        requestHeaders.setAccept(
                Collections.singletonList(
                        MediaType.APPLICATION_JSON
                )
        );

        HttpEntity<MultiValueMap<String, Object>> request =
                new HttpEntity<>(multipartBody, requestHeaders);

        String url = properties.getBaseUrl()
                + properties.getPredictPath();

        log.info("======================================");
        log.info("PYTHON AI PREDICTION REQUEST");
        log.info("URL: {}", url);
        log.info("Filename: {}", uploadedFilename);
        log.info("Image size: {} bytes", imageBytes.length);
        log.info("Multipart fields: {}", multipartBody.keySet());
        log.info("======================================");

        try {

            ResponseEntity<String> response =
                    restTemplate.exchange(
                            url,
                            HttpMethod.POST,
                            request,
                            String.class
                    );

            log.info(
                    "Python HTTP status: {}",
                    response.getStatusCode()
            );

            // Important: log the complete response from Python.
            log.info(
                    "RAW PYTHON AI RESPONSE: {}",
                    response.getBody()
            );

            return parseSuccess(response.getBody());

        } catch (HttpStatusCodeException ex) {

            log.error(
                    "Python HTTP error: {}",
                    ex.getStatusCode()
            );

            log.error(
                    "Python error response: {}",
                    ex.getResponseBodyAsString()
            );

            throw new ApiException(
                    HttpStatus.valueOf(
                            ex.getStatusCode().value()
                    ),
                    "Python AI service error: "
                            + ex.getResponseBodyAsString()
            );

        } catch (ResourceAccessException ex) {

            log.error("Python AI connection failed.", ex);

            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not connect to Python AI service at "
                            + url
            );

        } catch (RestClientException ex) {

            log.error("Python AI request failed.", ex);

            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Python AI communication failed: "
                            + ex.getMessage()
            );
        }
    }

    /**
     * Checks Python AI service health.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> health() {

        try {

            String url = properties.getBaseUrl()
                    + properties.getHealthPath();

            ResponseEntity<String> response =
                    restTemplate.getForEntity(
                            url,
                            String.class
                    );

            if (!response.getStatusCode().is2xxSuccessful()) {
                return null;
            }

            return objectMapper.readValue(
                    response.getBody(),
                    Map.class
            );

        } catch (Exception ex) {

            log.debug(
                    "AI health check failed: {}",
                    ex.getMessage()
            );

            return null;
        }
    }

    /**
     * Reads uploaded image bytes.
     */
    private byte[] resourceBytes(MultipartFile file) {

        try {

            byte[] bytes = file.getBytes();

            if (bytes.length == 0) {
                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "No image data received."
                );
            }

            return bytes;

        } catch (ApiException ex) {

            throw ex;

        } catch (Exception ex) {

            log.error("Unable to read uploaded image.", ex);

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "The image could not be read."
            );
        }
    }

    /**
     * Parses the real prediction returned by Python.
     */
    private Map<String, Object> parseSuccess(String body) {

        try {

            if (body == null || body.isBlank()) {
                throw new ApiException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Python AI returned an empty response."
                );
            }

            JsonNode node = objectMapper.readTree(body);

            log.info(
                    "Python response JSON fields: {}",
                    node.fieldNames()
            );

            String predictedClass =
                    node.path("predicted_class").asText("");

            String predictionStatus =
                    node.path("prediction_status").asText("");

            double confidenceScore =
                    node.path("confidence_score").asDouble(-1);

            JsonNode probabilityNode =
                    node.path("all_class_probabilities");

            log.info("Predicted class: {}", predictedClass);
            log.info("Prediction status: {}", predictionStatus);
            log.info("Confidence score: {}", confidenceScore);
            log.info("Probability object: {}", probabilityNode);

            if (!"success".equalsIgnoreCase(predictionStatus)) {

                log.error(
                        "Prediction status is not success. Actual status: {}",
                        predictionStatus
                );

                throw new ApiException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "The AI service could not analyze this image. "
                                + "Python status: " + predictionStatus
                );
            }

            if (predictedClass.isBlank()) {
                throw new ApiException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Python did not return a predicted class."
                );
            }

            if (confidenceScore < 0 || confidenceScore > 1) {
                throw new ApiException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Python returned an invalid confidence score."
                );
            }

            Map<String, Double> probabilities =
                    new HashMap<>();

            if (probabilityNode.isObject()) {

                probabilityNode.fields().forEachRemaining(entry -> {

                    if (entry.getValue().isNumber()) {
                        probabilities.put(
                                entry.getKey(),
                                entry.getValue().asDouble()
                        );
                    }
                });
            }

            if (probabilities.isEmpty()) {
                throw new ApiException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Python returned no class probabilities."
                );
            }

            Map<String, Object> result = new HashMap<>();

            result.put("predicted_class", predictedClass);
            result.put("confidence_score", confidenceScore);
            result.put("prediction_status", predictionStatus);
            result.put(
                    "all_class_probabilities",
                    probabilities
            );

            log.info(
                    "Successfully parsed Python prediction. Class: {}",
                    predictedClass
            );

            return result;

        } catch (ApiException ex) {

            throw ex;

        } catch (Exception ex) {

            log.error(
                    "Error parsing Python prediction response.",
                    ex
            );

            throw new ApiException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "The AI service returned an unexpected response."
            );
        }
    }
}
