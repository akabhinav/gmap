package com.gmap.controller;

import com.gmap.dto.request.DistanceMatrixRequest;
import com.gmap.dto.response.ApiResponse;
import com.gmap.dto.response.DistanceMatrixResponse;
import com.gmap.service.DistanceMatrixService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * REST controller for distance matrix operations.
 */
@RestController
@RequestMapping("/api/v1/distance-matrix")
@RequiredArgsConstructor
@Tag(name = "Distance Matrix", description = "Calculate distances and travel times for multiple origins/destinations")
public class DistanceMatrixController {

    private final DistanceMatrixService distanceMatrixService;

    @PostMapping
    @Operation(summary = "Get distance matrix",
               description = "Calculate distances and travel times between multiple origins and destinations")
    public ResponseEntity<ApiResponse<DistanceMatrixResponse>> getDistanceMatrix(
            @Valid @RequestBody DistanceMatrixRequest request) {
        DistanceMatrixResponse response = distanceMatrixService.getDistanceMatrix(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "Get distance matrix (GET)",
               description = "Calculate distances using query parameters (pipe-separated values)")
    public ResponseEntity<ApiResponse<DistanceMatrixResponse>> getDistanceMatrixGet(
            @RequestParam String origins,
            @RequestParam String destinations,
            @RequestParam(required = false, defaultValue = "driving") String mode,
            @RequestParam(required = false) String avoid,
            @RequestParam(required = false, defaultValue = "metric") String units,
            @RequestParam(required = false) String language) {

        List<String> originList = Arrays.asList(origins.split("\\|"));
        List<String> destinationList = Arrays.asList(destinations.split("\\|"));

        DistanceMatrixRequest request = DistanceMatrixRequest.builder()
                .origins(originList)
                .destinations(destinationList)
                .mode(mode)
                .avoid(avoid)
                .units(units)
                .language(language)
                .build();

        DistanceMatrixResponse response = distanceMatrixService.getDistanceMatrix(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
