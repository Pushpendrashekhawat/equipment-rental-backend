package com.bidforsure.tools.cache;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class CacheController {
    private CacheService cacheService;

    @PostMapping("/cache/clear")
    public ResponseEntity<Void> clearCache() {
        cacheService.clearAllCaches();
        return ResponseEntity.ok().build();
    }
}
