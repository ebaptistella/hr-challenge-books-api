package com.github.ebaptistella.books.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import com.github.ebaptistella.books.domain.BookStatus;
import com.github.ebaptistella.books.repository.BookRepository;

/**
 * Registers the custom metric "books.by.status" in Actuator (Gauge per status).
 */
@Component
public class MetricsConfig {

    private final MeterRegistry meterRegistry;
    private final BookRepository bookRepository;

    public MetricsConfig(MeterRegistry meterRegistry, BookRepository bookRepository) {
        this.meterRegistry = meterRegistry;
        this.bookRepository = bookRepository;
    }

    @PostConstruct
    public void registerMetrics() {
        for (BookStatus status : BookStatus.values()) {
            meterRegistry.gauge("books.by.status", Tags.of("status", status.name()),
                    bookRepository, repo -> repo.countByStatus(status));
        }
    }
}
