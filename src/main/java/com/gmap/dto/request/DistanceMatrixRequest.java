package com.gmap.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for distance matrix API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DistanceMatrixRequest {

    @NotEmpty(message = "Origins are required")
    private List<String> origins;

    @NotEmpty(message = "Destinations are required")
    private List<String> destinations;

    private String mode; // driving, walking, bicycling, transit

    private String avoid; // tolls, highways, ferries

    private String units; // metric, imperial

    private String language;

    private String departureTime;
}
