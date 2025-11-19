package com.gmap.service;

import com.gmap.dto.request.DistanceMatrixRequest;
import com.gmap.dto.response.DistanceMatrixResponse;

/**
 * Service interface for distance matrix operations.
 */
public interface DistanceMatrixService {

    /**
     * Calculate distances and travel times for a matrix of origins and destinations.
     *
     * @param request the distance matrix request
     * @return the distance matrix response
     */
    DistanceMatrixResponse getDistanceMatrix(DistanceMatrixRequest request);
}
