package com.gmap.service;

import com.gmap.dto.request.PlacesSearchRequest;
import com.gmap.dto.response.PlacesSearchResponse;

/**
 * Service interface for places operations.
 */
public interface PlacesService {

    /**
     * Search for places nearby or by text query.
     *
     * @param request the places search request
     * @return the places search response
     */
    PlacesSearchResponse searchPlaces(PlacesSearchRequest request);

    /**
     * Search for places using text query.
     *
     * @param request the places search request with query
     * @return the places search response
     */
    PlacesSearchResponse textSearch(PlacesSearchRequest request);

    /**
     * Search for nearby places.
     *
     * @param request the places search request with location
     * @return the places search response
     */
    PlacesSearchResponse nearbySearch(PlacesSearchRequest request);
}
