package com.gmap.config;

import com.google.maps.GeoApiContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Configuration class for Google Maps API client.
 * Provides a reusable GeoApiContext bean with configurable timeouts and retry settings.
 */
@Configuration
public class GoogleMapsConfig {

    @Value("${google.maps.api-key}")
    private String apiKey;

    @Value("${google.maps.connect-timeout:5000}")
    private int connectTimeout;

    @Value("${google.maps.read-timeout:10000}")
    private int readTimeout;

    @Value("${google.maps.write-timeout:10000}")
    private int writeTimeout;

    @Value("${google.maps.retry-timeout:60000}")
    private int retryTimeout;

    @Value("${google.maps.max-retries:3}")
    private int maxRetries;

    @Bean
    public GeoApiContext geoApiContext() {
        return new GeoApiContext.Builder()
                .apiKey(apiKey)
                .connectTimeout(connectTimeout, TimeUnit.MILLISECONDS)
                .readTimeout(readTimeout, TimeUnit.MILLISECONDS)
                .writeTimeout(writeTimeout, TimeUnit.MILLISECONDS)
                .retryTimeout(retryTimeout, TimeUnit.MILLISECONDS)
                .maxRetries(maxRetries)
                .build();
    }
}
