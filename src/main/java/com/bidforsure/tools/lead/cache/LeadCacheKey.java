package com.bidforsure.tools.lead.cache;

import com.bidforsure.tools.lead.dtos.LeadSearchFilterDTO;

public record LeadCacheKey(
    LeadSearchFilterDTO filter,
    int page,
    int size,
    String sort
) {
}
