package com.gmap.service;

import com.gmap.dto.request.GeocodingRequest;
import com.gmap.dto.request.ReverseGeocodingRequest;
import com.gmap.dto.response.GeocodingResponse;

/**
 * Service interface for geocoding operations.
 */
public interface GeocodingService {

    /**
     * Convert address to geographic coordinates.
     *
     * @param request the geocoding request containing the address
     * @return the geocoding response with coordinates
     */
    GeocodingResponse geocode(GeocodingRequest request);

    /**
     * Convert geographic coordinates to address.
     *
     * @param request the reverse geocoding request containing coordinates
     * @return the geocoding response with address
     */
    GeocodingResponse reverseGeocode(ReverseGeocodingRequest request);
}
