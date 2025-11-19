package com.gmap.service.impl;

import com.gmap.config.CacheConfig;
import com.gmap.dto.request.DistanceMatrixRequest;
import com.gmap.dto.response.DirectionsResponse;
import com.gmap.dto.response.DistanceMatrixResponse;
import com.gmap.exception.GoogleMapsApiException;
import com.gmap.service.DistanceMatrixService;
import com.google.maps.DistanceMatrixApi;
import com.google.maps.GeoApiContext;
import com.google.maps.model.*;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of DistanceMatrixService with caching and circuit breaker support.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DistanceMatrixServiceImpl implements DistanceMatrixService {

    private final GeoApiContext geoApiContext;

    @Override
    @Cacheable(value = CacheConfig.DISTANCE_MATRIX_CACHE,
               key = "T(java.lang.String).join(',', #request.origins) + '_' + T(java.lang.String).join(',', #request.destinations) + '_' + #request.mode")
    @CircuitBreaker(name = "googleMaps", fallbackMethod = "getDistanceMatrixFallback")
    @RateLimiter(name = "googleMaps")
    public DistanceMatrixResponse getDistanceMatrix(DistanceMatrixRequest request) {
        log.debug("Getting distance matrix for {} origins and {} destinations",
                request.getOrigins().size(), request.getDestinations().size());

        try {
            String[] origins = request.getOrigins().toArray(new String[0]);
            String[] destinations = request.getDestinations().toArray(new String[0]);

            var apiRequest = DistanceMatrixApi.getDistanceMatrix(geoApiContext, origins, destinations);

            // Set travel mode
            if (request.getMode() != null) {
                apiRequest.mode(TravelMode.valueOf(request.getMode().toUpperCase()));
            }

            // Set units
            if (request.getUnits() != null) {
                apiRequest.units(Unit.valueOf(request.getUnits().toUpperCase()));
            }

            // Set language
            if (request.getLanguage() != null) {
                apiRequest.language(request.getLanguage());
            }

            // Set departure time
            if (request.getDepartureTime() != null) {
                apiRequest.departureTime(Instant.parse(request.getDepartureTime()));
            }

            DistanceMatrix result = apiRequest.await();
            return mapToResponse(result);
        } catch (Exception e) {
            log.error("Error getting distance matrix", e);
            throw new GoogleMapsApiException("Failed to get distance matrix: " + e.getMessage(), e);
        }
    }

    private DistanceMatrixResponse mapToResponse(DistanceMatrix result) {
        List<DistanceMatrixResponse.Row> rows = Arrays.stream(result.rows)
                .map(this::mapRow)
                .collect(Collectors.toList());

        return DistanceMatrixResponse.builder()
                .originAddresses(Arrays.asList(result.originAddresses))
                .destinationAddresses(Arrays.asList(result.destinationAddresses))
                .rows(rows)
                .status("OK")
                .build();
    }

    private DistanceMatrixResponse.Row mapRow(DistanceMatrixRow row) {
        List<DistanceMatrixResponse.Element> elements = Arrays.stream(row.elements)
                .map(this::mapElement)
                .collect(Collectors.toList());

        return DistanceMatrixResponse.Row.builder()
                .elements(elements)
                .build();
    }

    private DistanceMatrixResponse.Element mapElement(DistanceMatrixElement element) {
        return DistanceMatrixResponse.Element.builder()
                .status(element.status != null ? element.status.name() : null)
                .distance(element.distance != null ? DirectionsResponse.Distance.builder()
                        .text(element.distance.humanReadable)
                        .value(element.distance.inMeters)
                        .build() : null)
                .duration(element.duration != null ? DirectionsResponse.Duration.builder()
                        .text(element.duration.humanReadable)
                        .value(element.duration.inSeconds)
                        .build() : null)
                .durationInTraffic(element.durationInTraffic != null ? DirectionsResponse.Duration.builder()
                        .text(element.durationInTraffic.humanReadable)
                        .value(element.durationInTraffic.inSeconds)
                        .build() : null)
                .build();
    }

    // Fallback method for circuit breaker
    public DistanceMatrixResponse getDistanceMatrixFallback(DistanceMatrixRequest request, Throwable t) {
        log.warn("Circuit breaker fallback for distance matrix: {}", t.getMessage());
        throw new GoogleMapsApiException("Google Maps service temporarily unavailable", t);
    }
}
