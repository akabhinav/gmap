package com.gmap.service.impl;

import com.gmap.config.CacheConfig;
import com.gmap.dto.request.PlacesSearchRequest;
import com.gmap.dto.response.GeocodingResponse;
import com.gmap.dto.response.PlacesSearchResponse;
import com.gmap.exception.GoogleMapsApiException;
import com.gmap.service.PlacesService;
import com.google.maps.GeoApiContext;
import com.google.maps.NearbySearchRequest;
import com.google.maps.PlacesApi;
import com.google.maps.TextSearchRequest;
import com.google.maps.model.*;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of PlacesService with caching and circuit breaker support.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PlacesServiceImpl implements PlacesService {

    private final GeoApiContext geoApiContext;

    @Override
    @CircuitBreaker(name = "googleMaps", fallbackMethod = "searchPlacesFallback")
    @RateLimiter(name = "googleMaps")
    public PlacesSearchResponse searchPlaces(PlacesSearchRequest request) {
        if (request.getQuery() != null && !request.getQuery().isEmpty()) {
            return textSearch(request);
        } else if (request.getLatitude() != null && request.getLongitude() != null) {
            return nearbySearch(request);
        } else {
            throw new GoogleMapsApiException("Either query or location (latitude/longitude) is required");
        }
    }

    @Override
    @Cacheable(value = CacheConfig.PLACES_CACHE,
               key = "'text_' + #request.query + '_' + #request.latitude + '_' + #request.longitude + '_' + #request.radius")
    @CircuitBreaker(name = "googleMaps", fallbackMethod = "textSearchFallback")
    @RateLimiter(name = "googleMaps")
    public PlacesSearchResponse textSearch(PlacesSearchRequest request) {
        log.debug("Text searching places with query: {}", request.getQuery());

        try {
            TextSearchRequest apiRequest = PlacesApi.textSearchQuery(geoApiContext, request.getQuery());

            // Set location bias
            if (request.getLatitude() != null && request.getLongitude() != null) {
                LatLng location = new LatLng(request.getLatitude(), request.getLongitude());
                apiRequest.location(location);

                if (request.getRadius() != null) {
                    apiRequest.radius(request.getRadius());
                }
            }

            // Set language
            if (request.getLanguage() != null) {
                apiRequest.language(request.getLanguage());
            }

            // Set type
            if (request.getType() != null) {
                apiRequest.type(PlaceType.valueOf(request.getType().toUpperCase()));
            }

            // Set page token for pagination
            if (request.getPageToken() != null) {
                apiRequest.pageToken(request.getPageToken());
            }

            PlacesSearchResult[] results = apiRequest.await().results;
            return mapToResponse(results, null);
        } catch (Exception e) {
            log.error("Error text searching places with query: {}", request.getQuery(), e);
            throw new GoogleMapsApiException("Failed to search places: " + e.getMessage(), e);
        }
    }

    @Override
    @Cacheable(value = CacheConfig.PLACES_CACHE,
               key = "'nearby_' + #request.latitude + '_' + #request.longitude + '_' + #request.radius + '_' + #request.type")
    @CircuitBreaker(name = "googleMaps", fallbackMethod = "nearbySearchFallback")
    @RateLimiter(name = "googleMaps")
    public PlacesSearchResponse nearbySearch(PlacesSearchRequest request) {
        log.debug("Nearby searching places at: {}, {}", request.getLatitude(), request.getLongitude());

        try {
            LatLng location = new LatLng(request.getLatitude(), request.getLongitude());
            NearbySearchRequest apiRequest = PlacesApi.nearbySearchQuery(geoApiContext, location);

            // Set radius
            if (request.getRadius() != null) {
                apiRequest.radius(request.getRadius());
            } else {
                apiRequest.radius(1000); // Default 1km radius
            }

            // Set keyword
            if (request.getKeyword() != null) {
                apiRequest.keyword(request.getKeyword());
            }

            // Set language
            if (request.getLanguage() != null) {
                apiRequest.language(request.getLanguage());
            }

            // Set type
            if (request.getType() != null) {
                apiRequest.type(PlaceType.valueOf(request.getType().toUpperCase()));
            }

            // Set open now filter
            if (request.getOpenNow() != null && request.getOpenNow()) {
                apiRequest.openNow(true);
            }

            // Set page token for pagination
            if (request.getPageToken() != null) {
                apiRequest.pageToken(request.getPageToken());
            }

            PlacesSearchResponse result = mapToResponse(apiRequest.await().results, null);
            return result;
        } catch (Exception e) {
            log.error("Error nearby searching places at: {}, {}", request.getLatitude(), request.getLongitude(), e);
            throw new GoogleMapsApiException("Failed to search nearby places: " + e.getMessage(), e);
        }
    }

    private PlacesSearchResponse mapToResponse(PlacesSearchResult[] results, String nextPageToken) {
        List<PlacesSearchResponse.Place> places = Arrays.stream(results)
                .map(this::mapPlace)
                .collect(Collectors.toList());

        return PlacesSearchResponse.builder()
                .results(places)
                .nextPageToken(nextPageToken)
                .status("OK")
                .build();
    }

    private PlacesSearchResponse.Place mapPlace(PlacesSearchResult result) {
        return PlacesSearchResponse.Place.builder()
                .placeId(result.placeId)
                .name(result.name)
                .formattedAddress(result.formattedAddress)
                .vicinity(result.vicinity)
                .location(result.geometry != null ? GeocodingResponse.Location.builder()
                        .latitude(result.geometry.location.lat)
                        .longitude(result.geometry.location.lng)
                        .build() : null)
                .types(result.types != null ? Arrays.stream(result.types)
                        .map(String::valueOf)
                        .collect(Collectors.toList()) : Collections.emptyList())
                .rating((double) result.rating)
                .userRatingsTotal(result.userRatingsTotal)
                .priceLevel(result.priceLevel != null ? result.priceLevel.ordinal() : null)
                .openNow(result.openingHours != null ? result.openingHours.openNow : null)
                .businessStatus(result.businessStatus != null ? result.businessStatus.name() : null)
                .iconUrl(result.icon != null ? result.icon.toString() : null)
                .photos(result.photos != null ? Arrays.stream(result.photos)
                        .map(this::mapPhoto)
                        .collect(Collectors.toList()) : Collections.emptyList())
                .build();
    }

    private PlacesSearchResponse.Photo mapPhoto(Photo photo) {
        return PlacesSearchResponse.Photo.builder()
                .photoReference(photo.photoReference)
                .height(photo.height)
                .width(photo.width)
                .htmlAttributions(photo.htmlAttributions != null ?
                        Arrays.asList(photo.htmlAttributions) : Collections.emptyList())
                .build();
    }

    // Fallback methods for circuit breaker
    public PlacesSearchResponse searchPlacesFallback(PlacesSearchRequest request, Throwable t) {
        log.warn("Circuit breaker fallback for search places: {}", t.getMessage());
        throw new GoogleMapsApiException("Google Maps service temporarily unavailable", t);
    }

    public PlacesSearchResponse textSearchFallback(PlacesSearchRequest request, Throwable t) {
        log.warn("Circuit breaker fallback for text search: {}", t.getMessage());
        throw new GoogleMapsApiException("Google Maps service temporarily unavailable", t);
    }

    public PlacesSearchResponse nearbySearchFallback(PlacesSearchRequest request, Throwable t) {
        log.warn("Circuit breaker fallback for nearby search: {}", t.getMessage());
        throw new GoogleMapsApiException("Google Maps service temporarily unavailable", t);
    }
}
