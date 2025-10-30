package com.nashtech.knolx_demo.service;

import io.micrometer.core.instrument.*;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class DemoService {

    private final Counter requestCounter;
    private final AtomicInteger currentQueueSize;
    private final Timer processingTimer;
    private final DistributionSummary payloadSizeSummary;
    private final ObservationRegistry observationRegistry;

    public DemoService(MeterRegistry meterRegistry, ObservationRegistry observationRegistry) {
        this.observationRegistry = observationRegistry;

        this.requestCounter = Counter.builder("app.requests.count")
                .description("Total number of requests processed")
                .register(meterRegistry);

        this.currentQueueSize = new AtomicInteger(0);
        Gauge.builder("app.queue.size", currentQueueSize, AtomicInteger::get)
                .description("Current size of the processing queue")
                .register(meterRegistry);

        this.processingTimer = Timer.builder("app.processing.duration")
                .description("Duration of processing each request")
                .register(meterRegistry);

        this.payloadSizeSummary = DistributionSummary.builder("app.payload.size")
                .description("Distribution of payload sizes in bytes")
                .register(meterRegistry);
    }

    public String processRequest(String payload) {
        currentQueueSize.incrementAndGet();

        // Create a root observation (span) for distributed tracing simulation
        return Observation.createNotStarted("root-operation", observationRegistry)
                .observe(() -> {
                    // Time the main processing
                    return processingTimer.record(() -> {
                        try {
                            // Simulate variable processing delay
                            Thread.sleep(ThreadLocalRandom.current().nextInt(1000, 5000));
                            // Record payload size for metrics
                            payloadSizeSummary.record(payload.length());
                            // Increment the request counter
                            requestCounter.increment();
                            // Call downstream service simulation with child span
                            return simulateDownstreamCall();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            throw new RuntimeException(e);
                        } finally {
                            currentQueueSize.decrementAndGet();
                        }
                    });
                });
    }

    private String simulateDownstreamCall() {
        // Child observation for downstream call tracing
        return Observation.createNotStarted("downstream-service-call", observationRegistry)
                .observe(() -> {
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    return "Processed downstream successfully";
                });
    }
}
