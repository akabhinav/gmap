package com.gmap.service.impl;

import com.gmap.config.CacheConfig;
import com.gmap.dto.request.GeocodingRequest;
import com.gmap.dto.request.ReverseGeocodingRequest;
import com.gmap.dto.response.GeocodingResponse;
import com.gmap.exception.GoogleMapsApiException;
import com.gmap.service.GeocodingService;
import com.google.maps.GeoApiContext;
import com.google.maps.GeocodingApi;
import com.google.maps.model.GeocodingResult;
import com.google.maps.model.LatLng;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of GeocodingService with caching and circuit breaker support.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GeocodingServiceImpl implements GeocodingService {

    private final GeoApiContext geoApiContext;

    @Override
    @Cacheable(value = CacheConfig.GEOCODING_CACHE, key = "#request.address + '_' + #request.language + '_' + #request.region")
    @CircuitBreaker(name = "googleMaps", fallbackMethod = "geocodeFallback")
    @RateLimiter(name = "googleMaps")
    public GeocodingResponse geocode(GeocodingRequest request) {
        log.debug("Geocoding address: {}", request.getAddress());

        try {
            var apiRequest = GeocodingApi.geocode(geoApiContext, request.getAddress());

            if (request.getLanguage() != null) {
                apiRequest.language(request.getLanguage());
            }
            if (request.getRegion() != null) {
                apiRequest.region(request.getRegion());
            }

            GeocodingResult[] results = apiRequest.await();
            return mapToResponse(results);
        } catch (Exception e) {
            log.error("Error geocoding address: {}", request.getAddress(), e);
            throw new GoogleMapsApiException("Failed to geocode address: " + e.getMessage(), e);
        }
    }

    @Override
    @Cacheable(value = CacheConfig.REVERSE_GEOCODING_CACHE, key = "#request.latitude + '_' + #request.longitude + '_' + #request.language")
    @CircuitBreaker(name = "googleMaps", fallbackMethod = "reverseGeocodeFallback")
    @RateLimiter(name = "googleMaps")
    public GeocodingResponse reverseGeocode(ReverseGeocodingRequest request) {
        log.debug("Reverse geocoding coordinates: {}, {}", request.getLatitude(), request.getLongitude());

        try {
            LatLng latLng = new LatLng(request.getLatitude(), request.getLongitude());
            var apiRequest = GeocodingApi.reverseGeocode(geoApiContext, latLng);

            if (request.getLanguage() != null) {
                apiRequest.language(request.getLanguage());
            }

            GeocodingResult[] results = apiRequest.await();
            return mapToResponse(results);
        } catch (Exception e) {
            log.error("Error reverse geocoding coordinates: {}, {}", request.getLatitude(), request.getLongitude(), e);
            throw new GoogleMapsApiException("Failed to reverse geocode: " + e.getMessage(), e);
        }
    }

    private GeocodingResponse mapToResponse(GeocodingResult[] results) {
        List<GeocodingResponse.GeocodingResult> mappedResults = Arrays.stream(results)
                .map(this::mapResult)
                .collect(Collectors.toList());

        return GeocodingResponse.builder()
                .results(mappedResults)
                .status("OK")
                .build();
    }

    private GeocodingResponse.GeocodingResult mapResult(GeocodingResult result) {
        return GeocodingResponse.GeocodingResult.builder()
                .formattedAddress(result.formattedAddress)
                .location(GeocodingResponse.Location.builder()
                        .latitude(result.geometry.location.lat)
                        .longitude(result.geometry.location.lng)
                        .build())
                .placeId(result.placeId)
                .types(Arrays.stream(result.types)
                        .map(Enum::name)
                        .collect(Collectors.toList()))
                .addressComponents(Arrays.stream(result.addressComponents)
                        .map(ac -> GeocodingResponse.AddressComponent.builder()
                                .longName(ac.longName)
                                .shortName(ac.shortName)
                                .types(Arrays.stream(ac.types)
                                        .map(Enum::name)
                                        .collect(Collectors.toList()))
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }

    // Fallback methods for circuit breaker
    public GeocodingResponse geocodeFallback(GeocodingRequest request, Throwable t) {
        log.warn("Circuit breaker fallback for geocode: {}", t.getMessage());
        throw new GoogleMapsApiException("Google Maps service temporarily unavailable", t);
    }

    public GeocodingResponse reverseGeocodeFallback(ReverseGeocodingRequest request, Throwable t) {
        log.warn("Circuit breaker fallback for reverse geocode: {}", t.getMessage());
        throw new GoogleMapsApiException("Google Maps service temporarily unavailable", t);
    }
}
