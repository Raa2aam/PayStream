package com.paystream.payment_processor.controller;

import com.paystream.payment_processor.service.MetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/metrics")
@RequiredArgsConstructor
public class MetricsController {

    private final MetricsService metricsService;

    @GetMapping("/summary")
    public Map<String, Object> getSummary() {
        return Map.of(
                "totalProcessed", metricsService.getTotalProcessed(),
                "totalHeld",      metricsService.getTotalHeld(),
                "totalRejected",  metricsService.getTotalRejected(),
                "avgProcessingTimeMs",
                Math.round(metricsService.getAvgProcessingTimeMs())
        );
    }
}