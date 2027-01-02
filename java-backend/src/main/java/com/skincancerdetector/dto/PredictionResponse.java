
package com.skincancerdetector.dto;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PredictionResponse(

        @JsonProperty("predicted_class")
        String predictedClass,

        @JsonProperty("confidence_score")
        double confidenceScore,

        @JsonProperty("all_class_probabilities")
        Map<String, Double> allClassProbabilities,

        @JsonProperty("prediction_status")
        String predictionStatus,

        @JsonProperty("history_id")
        Long historyId

) {
}
