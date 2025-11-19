package com.gmap.exception;

/**
 * Custom exception for Google Maps API errors.
 */
public class GoogleMapsApiException extends RuntimeException {

    public GoogleMapsApiException(String message) {
        super(message);
    }

    public GoogleMapsApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
