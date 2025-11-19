package com.gmap.service.impl;

import com.gmap.config.CacheConfig;
import com.gmap.dto.request.DirectionsRequest;
import com.gmap.dto.response.DirectionsResponse;
import com.gmap.dto.response.GeocodingResponse;
import com.gmap.exception.GoogleMapsApiException;
import com.gmap.service.DirectionsService;
import com.google.maps.DirectionsApi;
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
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of DirectionsService with caching and circuit breaker support.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DirectionsServiceImpl implements DirectionsService {

    private final GeoApiContext geoApiContext;

    @Override
    @Cacheable(value = CacheConfig.DIRECTIONS_CACHE,
               key = "#request.origin + '_' + #request.destination + '_' + #request.mode + '_' + #request.alternatives")
    @CircuitBreaker(name = "googleMaps", fallbackMethod = "getDirectionsFallback")
    @RateLimiter(name = "googleMaps")
    public DirectionsResponse getDirections(DirectionsRequest request) {
        log.debug("Getting directions from {} to {}", request.getOrigin(), request.getDestination());

        try {
            var apiRequest = DirectionsApi.getDirections(geoApiContext, request.getOrigin(), request.getDestination());

            // Set travel mode
            if (request.getMode() != null) {
                apiRequest.mode(TravelMode.valueOf(request.getMode().toUpperCase()));
            }

            // Set alternatives
            if (request.getAlternatives() != null && request.getAlternatives()) {
                apiRequest.alternatives(true);
            }

            // Set avoid options
            if (request.getAvoid() != null) {
                apiRequest.avoid(parseAvoid(request.getAvoid()));
            }

            // Set units
            if (request.getUnits() != null) {
                apiRequest.units(Unit.valueOf(request.getUnits().toUpperCase()));
            }

            // Set language
            if (request.getLanguage() != null) {
                apiRequest.language(request.getLanguage());
            }

            // Set waypoints
            if (request.getWaypoints() != null && !request.getWaypoints().isEmpty()) {
                apiRequest.waypoints(request.getWaypoints().toArray(new String[0]));
            }

            // Set departure time
            if (request.getDepartureTime() != null) {
                apiRequest.departureTime(Instant.parse(request.getDepartureTime()));
            }

            DirectionsResult result = apiRequest.await();
            return mapToResponse(result);
        } catch (Exception e) {
            log.error("Error getting directions from {} to {}", request.getOrigin(), request.getDestination(), e);
            throw new GoogleMapsApiException("Failed to get directions: " + e.getMessage(), e);
        }
    }

    private DirectionsApiRequest.RouteRestriction parseAvoid(String avoid) {
        return switch (avoid.toLowerCase()) {
            case "tolls" -> DirectionsApiRequest.RouteRestriction.TOLLS;
            case "highways" -> DirectionsApiRequest.RouteRestriction.HIGHWAYS;
            case "ferries" -> DirectionsApiRequest.RouteRestriction.FERRIES;
            default -> null;
        };
    }

    private DirectionsResponse mapToResponse(DirectionsResult result) {
        List<DirectionsResponse.Route> routes = Arrays.stream(result.routes)
                .map(this::mapRoute)
                .collect(Collectors.toList());

        return DirectionsResponse.builder()
                .routes(routes)
                .status("OK")
                .build();
    }

    private DirectionsResponse.Route mapRoute(DirectionsRoute route) {
        return DirectionsResponse.Route.builder()
                .summary(route.summary)
                .overviewPolyline(route.overviewPolyline != null ? route.overviewPolyline.getEncodedPath() : null)
                .bounds(route.bounds != null ? DirectionsResponse.Bounds.builder()
                        .northeast(GeocodingResponse.Location.builder()
                                .latitude(route.bounds.northeast.lat)
                                .longitude(route.bounds.northeast.lng)
                                .build())
                        .southwest(GeocodingResponse.Location.builder()
                                .latitude(route.bounds.southwest.lat)
                                .longitude(route.bounds.southwest.lng)
                                .build())
                        .build() : null)
                .legs(Arrays.stream(route.legs)
                        .map(this::mapLeg)
                        .collect(Collectors.toList()))
                .warnings(route.warnings != null ? Arrays.asList(route.warnings) : Collections.emptyList())
                .copyrights(route.copyrights)
                .build();
    }

    private DirectionsResponse.Leg mapLeg(DirectionsLeg leg) {
        return DirectionsResponse.Leg.builder()
                .startAddress(leg.startAddress)
                .endAddress(leg.endAddress)
                .startLocation(GeocodingResponse.Location.builder()
                        .latitude(leg.startLocation.lat)
                        .longitude(leg.startLocation.lng)
                        .build())
                .endLocation(GeocodingResponse.Location.builder()
                        .latitude(leg.endLocation.lat)
                        .longitude(leg.endLocation.lng)
                        .build())
                .distance(leg.distance != null ? DirectionsResponse.Distance.builder()
                        .text(leg.distance.humanReadable)
                        .value(leg.distance.inMeters)
                        .build() : null)
                .duration(leg.duration != null ? DirectionsResponse.Duration.builder()
                        .text(leg.duration.humanReadable)
                        .value(leg.duration.inSeconds)
                        .build() : null)
                .durationInTraffic(leg.durationInTraffic != null ? DirectionsResponse.Duration.builder()
                        .text(leg.durationInTraffic.humanReadable)
                        .value(leg.durationInTraffic.inSeconds)
                        .build() : null)
                .steps(Arrays.stream(leg.steps)
                        .map(this::mapStep)
                        .collect(Collectors.toList()))
                .build();
    }

    private DirectionsResponse.Step mapStep(DirectionsStep step) {
        return DirectionsResponse.Step.builder()
                .htmlInstructions(step.htmlInstructions)
                .distance(step.distance != null ? DirectionsResponse.Distance.builder()
                        .text(step.distance.humanReadable)
                        .value(step.distance.inMeters)
                        .build() : null)
                .duration(step.duration != null ? DirectionsResponse.Duration.builder()
                        .text(step.duration.humanReadable)
                        .value(step.duration.inSeconds)
                        .build() : null)
                .startLocation(GeocodingResponse.Location.builder()
                        .latitude(step.startLocation.lat)
                        .longitude(step.startLocation.lng)
                        .build())
                .endLocation(GeocodingResponse.Location.builder()
                        .latitude(step.endLocation.lat)
                        .longitude(step.endLocation.lng)
                        .build())
                .travelMode(step.travelMode != null ? step.travelMode.name() : null)
                .polyline(step.polyline != null ? step.polyline.getEncodedPath() : null)
                .build();
    }

    // Fallback method for circuit breaker
    public DirectionsResponse getDirectionsFallback(DirectionsRequest request, Throwable t) {
        log.warn("Circuit breaker fallback for directions: {}", t.getMessage());
        throw new GoogleMapsApiException("Google Maps service temporarily unavailable", t);
    }
}
