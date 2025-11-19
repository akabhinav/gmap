package com.gmap.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for geocoding (address to coordinates).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeocodingRequest {

    @NotBlank(message = "Address is required")
    private String address;

    private String language;

    private String region;
}
