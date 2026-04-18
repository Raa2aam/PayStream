package com.paystream.payment_processor.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicLong;

@Service
public class MetricsService {

    private final AtomicLong totalProcessed = new AtomicLong(0);
    private final AtomicLong totalHeld      = new AtomicLong(0);
    private final AtomicLong totalRejected  = new AtomicLong(0);
    private final AtomicLong totalTimeMs    = new AtomicLong(0);
    private final AtomicLong totalCount     = new AtomicLong(0);

    public void recordProcessed(long processingTimeMs) {
        totalProcessed.incrementAndGet();
        record(processingTimeMs);
    }

    public void recordHeld(long processingTimeMs) {
        totalHeld.incrementAndGet();
        record(processingTimeMs);
    }

    public void recordRejected(long processingTimeMs) {
        totalRejected.incrementAndGet();
        record(processingTimeMs);
    }

    private void record(long processingTimeMs) {
        totalTimeMs.addAndGet(processingTimeMs);
        totalCount.incrementAndGet();
    }

    public long getTotalProcessed() { return totalProcessed.get(); }
    public long getTotalHeld()      { return totalHeld.get(); }
    public long getTotalRejected()  { return totalRejected.get(); }

    public double getAvgProcessingTimeMs() {
        long count = totalCount.get();
        return count == 0 ? 0 : (double) totalTimeMs.get() / count;
    }
}