package com.gmap.controller;

import com.gmap.dto.request.DirectionsRequest;
import com.gmap.dto.response.ApiResponse;
import com.gmap.dto.response.DirectionsResponse;
import com.gmap.service.DirectionsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * REST controller for directions operations.
 */
@RestController
@RequestMapping("/api/v1/directions")
@RequiredArgsConstructor
@Tag(name = "Directions", description = "Get routes between locations")
public class DirectionsController {

    private final DirectionsService directionsService;

    @PostMapping
    @Operation(summary = "Get directions between locations",
               description = "Calculate routes between origin and destination with optional waypoints")
    public ResponseEntity<ApiResponse<DirectionsResponse>> getDirections(
            @Valid @RequestBody DirectionsRequest request) {
        DirectionsResponse response = directionsService.getDirections(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "Get directions (GET)",
               description = "Calculate routes using query parameters")
    public ResponseEntity<ApiResponse<DirectionsResponse>> getDirectionsGet(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam(required = false) String waypoints,
            @RequestParam(required = false, defaultValue = "driving") String mode,
            @RequestParam(required = false, defaultValue = "false") Boolean alternatives,
            @RequestParam(required = false) String avoid,
            @RequestParam(required = false, defaultValue = "metric") String units,
            @RequestParam(required = false) String language) {

        List<String> waypointList = waypoints != null ?
                Arrays.asList(waypoints.split("\\|")) : null;

        DirectionsRequest request = DirectionsRequest.builder()
                .origin(origin)
                .destination(destination)
                .waypoints(waypointList)
                .mode(mode)
                .alternatives(alternatives)
                .avoid(avoid)
                .units(units)
                .language(language)
                .build();

        DirectionsResponse response = directionsService.getDirections(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
