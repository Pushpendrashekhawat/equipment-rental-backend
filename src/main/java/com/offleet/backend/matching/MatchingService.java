package com.offleet.backend.matching;

/**
 * Orchestrates matching between leads (rental requests) and suppliers.
 * This service does NOT own lead or supplier persistence directly —
 * it delegates read/write operations to LeadService and SupplierService.
 */
public interface MatchingService {

    // TODO: Define matching contract once lead/supplier models are finalized
}
