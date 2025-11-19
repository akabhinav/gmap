package com.gmap.service;

import com.gmap.dto.request.DirectionsRequest;
import com.gmap.dto.response.DirectionsResponse;

/**
 * Service interface for directions operations.
 */
public interface DirectionsService {

    /**
     * Get directions between two locations.
     *
     * @param request the directions request
     * @return the directions response with routes
     */
    DirectionsResponse getDirections(DirectionsRequest request);
}
