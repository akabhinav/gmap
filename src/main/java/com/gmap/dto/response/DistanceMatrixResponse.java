package com.gmap.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for distance matrix API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DistanceMatrixResponse {

    private List<String> originAddresses;
    private List<String> destinationAddresses;
    private List<Row> rows;
    private String status;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Row {
        private List<Element> elements;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Element {
        private String status;
        private DirectionsResponse.Distance distance;
        private DirectionsResponse.Duration duration;
        private DirectionsResponse.Duration durationInTraffic;
        private String fare;
    }
}
