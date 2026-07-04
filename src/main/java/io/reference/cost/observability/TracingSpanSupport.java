package io.reference.cost.observability;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;

import java.util.function.Supplier;

/** Thin helper for manual spans in Temporal activities and workflow starters. */
public final class TracingSpanSupport {

    private TracingSpanSupport() {
    }

    public static <T> T run(Tracer tracer, String spanName, Supplier<T> supplier) {
        Span span = tracer.nextSpan().name(spanName).start();
        try (Tracer.SpanInScope ignored = tracer.withSpan(span)) {
            return supplier.get();
        } catch (RuntimeException exception) {
            span.error(exception);
            throw exception;
        } finally {
            span.end();
        }
    }

    public static void run(Tracer tracer, String spanName, Runnable runnable) {
        run(tracer, spanName, () -> {
            runnable.run();
            return null;
        });
    }

    public static void tag(Tracer tracer, String key, String value) {
        Span current = tracer.currentSpan();
        if (current != null) {
            current.tag(key, value);
        }
    }
}
