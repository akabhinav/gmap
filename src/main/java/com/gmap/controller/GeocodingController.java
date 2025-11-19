package com.gmap.controller;

import com.gmap.dto.request.GeocodingRequest;
import com.gmap.dto.request.ReverseGeocodingRequest;
import com.gmap.dto.response.ApiResponse;
import com.gmap.dto.response.GeocodingResponse;
import com.gmap.service.GeocodingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for geocoding operations.
 */
@RestController
@RequestMapping("/api/v1/geocoding")
@RequiredArgsConstructor
@Tag(name = "Geocoding", description = "Convert between addresses and geographic coordinates")
public class GeocodingController {

    private final GeocodingService geocodingService;

    @PostMapping("/geocode")
    @Operation(summary = "Convert address to coordinates",
               description = "Geocode an address to get its geographic coordinates (latitude/longitude)")
    public ResponseEntity<ApiResponse<GeocodingResponse>> geocode(
            @Valid @RequestBody GeocodingRequest request) {
        GeocodingResponse response = geocodingService.geocode(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/geocode")
    @Operation(summary = "Convert address to coordinates (GET)",
               description = "Geocode an address using query parameters")
    public ResponseEntity<ApiResponse<GeocodingResponse>> geocodeGet(
            @RequestParam String address,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String region) {
        GeocodingRequest request = GeocodingRequest.builder()
                .address(address)
                .language(language)
                .region(region)
                .build();
        GeocodingResponse response = geocodingService.geocode(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/reverse")
    @Operation(summary = "Convert coordinates to address",
               description = "Reverse geocode coordinates to get the address")
    public ResponseEntity<ApiResponse<GeocodingResponse>> reverseGeocode(
            @Valid @RequestBody ReverseGeocodingRequest request) {
        GeocodingResponse response = geocodingService.reverseGeocode(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/reverse")
    @Operation(summary = "Convert coordinates to address (GET)",
               description = "Reverse geocode using query parameters")
    public ResponseEntity<ApiResponse<GeocodingResponse>> reverseGeocodeGet(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(required = false) String language) {
        ReverseGeocodingRequest request = ReverseGeocodingRequest.builder()
                .latitude(latitude)
                .longitude(longitude)
                .language(language)
                .build();
        GeocodingResponse response = geocodingService.reverseGeocode(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
