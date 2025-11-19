package com.gmap.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.concurrent.TimeUnit;

/**
 * Cache configuration for Google Maps API responses.
 * Uses Caffeine for high-performance in-memory caching.
 */
@Configuration
public class CacheConfig {

    public static final String GEOCODING_CACHE = "geocodingCache";
    public static final String REVERSE_GEOCODING_CACHE = "reverseGeocodingCache";
    public static final String DIRECTIONS_CACHE = "directionsCache";
    public static final String DISTANCE_MATRIX_CACHE = "distanceMatrixCache";
    public static final String PLACES_CACHE = "placesCache";

    @Bean
    @Primary
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .initialCapacity(100)
                .maximumSize(10000)
                .expireAfterWrite(1, TimeUnit.HOURS)
                .recordStats());
        cacheManager.setCacheNames(java.util.List.of(
                GEOCODING_CACHE,
                REVERSE_GEOCODING_CACHE,
                DIRECTIONS_CACHE,
                DISTANCE_MATRIX_CACHE,
                PLACES_CACHE
        ));
        return cacheManager;
    }
}
