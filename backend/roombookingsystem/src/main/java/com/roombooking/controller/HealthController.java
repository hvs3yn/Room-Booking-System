package com.roombooking.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Simple endpoint used to check that the API is running. */
@RestController
@RequestMapping("/api/health")
@Tag(name = "Health", description = "API health check")
public class HealthController {

    /** Returns a small JSON object that confirms the API is up. */
    @GetMapping
    @Operation(summary = "Check that the API is running")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}
