package com.gmap.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for places search API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlacesSearchResponse {

    private List<Place> results;
    private String nextPageToken;
    private String status;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Place {
        private String placeId;
        private String name;
        private String formattedAddress;
        private String vicinity;
        private GeocodingResponse.Location location;
        private List<String> types;
        private Double rating;
        private Integer userRatingsTotal;
        private Integer priceLevel;
        private Boolean openNow;
        private String businessStatus;
        private String iconUrl;
        private List<Photo> photos;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Photo {
        private String photoReference;
        private Integer height;
        private Integer width;
        private List<String> htmlAttributions;
    }
}
