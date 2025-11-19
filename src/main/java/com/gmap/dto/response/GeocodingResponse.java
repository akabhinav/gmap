package com.gmap.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for geocoding API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeocodingResponse {

    private List<GeocodingResult> results;
    private String status;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GeocodingResult {
        private String formattedAddress;
        private Location location;
        private String placeId;
        private List<String> types;
        private List<AddressComponent> addressComponents;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Location {
        private Double latitude;
        private Double longitude;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddressComponent {
        private String longName;
        private String shortName;
        private List<String> types;
    }
}
