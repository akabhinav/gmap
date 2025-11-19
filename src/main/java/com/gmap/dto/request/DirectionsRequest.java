package com.gmap.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for directions API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DirectionsRequest {

    @NotBlank(message = "Origin is required")
    private String origin;

    @NotBlank(message = "Destination is required")
    private String destination;

    private List<String> waypoints;

    private String mode; // driving, walking, bicycling, transit

    private Boolean alternatives;

    private String avoid; // tolls, highways, ferries

    private String units; // metric, imperial

    private String language;

    private String departureTime;

    private String arrivalTime;
}
