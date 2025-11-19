package com.gmap.controller;

import com.gmap.dto.request.PlacesSearchRequest;
import com.gmap.dto.response.ApiResponse;
import com.gmap.dto.response.PlacesSearchResponse;
import com.gmap.service.PlacesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for places operations.
 */
@RestController
@RequestMapping("/api/v1/places")
@RequiredArgsConstructor
@Tag(name = "Places", description = "Search for places and points of interest")
public class PlacesController {

    private final PlacesService placesService;

    @PostMapping("/search")
    @Operation(summary = "Search for places",
               description = "Search for places by query or location")
    public ResponseEntity<ApiResponse<PlacesSearchResponse>> searchPlaces(
            @Valid @RequestBody PlacesSearchRequest request) {
        PlacesSearchResponse response = placesService.searchPlaces(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/text-search")
    @Operation(summary = "Text search for places",
               description = "Search for places using a text query")
    public ResponseEntity<ApiResponse<PlacesSearchResponse>> textSearch(
            @RequestParam String query,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Integer radius,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String pageToken) {

        PlacesSearchRequest request = PlacesSearchRequest.builder()
                .query(query)
                .latitude(latitude)
                .longitude(longitude)
                .radius(radius)
                .type(type)
                .language(language)
                .pageToken(pageToken)
                .build();

        PlacesSearchResponse response = placesService.textSearch(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Search for nearby places",
               description = "Search for places near a specific location")
    public ResponseEntity<ApiResponse<PlacesSearchResponse>> nearbySearch(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(required = false, defaultValue = "1000") Integer radius,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) Boolean openNow,
            @RequestParam(required = false) String pageToken) {

        PlacesSearchRequest request = PlacesSearchRequest.builder()
                .latitude(latitude)
                .longitude(longitude)
                .radius(radius)
                .keyword(keyword)
                .type(type)
                .language(language)
                .openNow(openNow)
                .pageToken(pageToken)
                .build();

        PlacesSearchResponse response = placesService.nearbySearch(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
