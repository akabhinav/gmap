package com.gmap.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for places search API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlacesSearchRequest {

    private String query;

    private Double latitude;

    private Double longitude;

    @Min(value = 1, message = "Radius must be at least 1 meter")
    @Max(value = 50000, message = "Radius cannot exceed 50000 meters")
    private Integer radius;

    private String type; // restaurant, cafe, hospital, etc.

    private String keyword;

    private String language;

    private Boolean openNow;

    private String minPrice;

    private String maxPrice;

    private String pageToken;
}
