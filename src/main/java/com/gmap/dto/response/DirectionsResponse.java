package com.gmap.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for directions API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DirectionsResponse {

    private List<Route> routes;
    private String status;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Route {
        private String summary;
        private List<Leg> legs;
        private String overviewPolyline;
        private Bounds bounds;
        private List<String> warnings;
        private String copyrights;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Leg {
        private String startAddress;
        private String endAddress;
        private GeocodingResponse.Location startLocation;
        private GeocodingResponse.Location endLocation;
        private Distance distance;
        private Duration duration;
        private Duration durationInTraffic;
        private List<Step> steps;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Step {
        private String htmlInstructions;
        private Distance distance;
        private Duration duration;
        private GeocodingResponse.Location startLocation;
        private GeocodingResponse.Location endLocation;
        private String travelMode;
        private String polyline;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Distance {
        private String text;
        private Long value; // meters
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Duration {
        private String text;
        private Long value; // seconds
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Bounds {
        private GeocodingResponse.Location northeast;
        private GeocodingResponse.Location southwest;
    }
}
