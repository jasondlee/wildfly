/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package org.wildfly.extension.opentelemetry.api;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.smallrye.opentelemetry.api.OpenTelemetryConfig;
import org.wildfly.extension.observability.shared.FilterModel;
import org.wildfly.service.descriptor.NullaryServiceDescriptor;

public final class WildFlyOpenTelemetryConfig implements OpenTelemetryConfig {
    public static final NullaryServiceDescriptor<WildFlyOpenTelemetryConfig> SERVICE_DESCRIPTOR =
            NullaryServiceDescriptor.of("org.wildfly.extension.opentelemetry.config",
                WildFlyOpenTelemetryConfig.class);

    public static final String OTEL_BSP_MAX_EXPORT_BATCH_SIZE = "otel.bsp.max.export.batch.size";
    public static final String OTEL_BSP_MAX_QUEUE_SIZE = "otel.bsp.max.queue.size";
    public static final String OTEL_BSP_SCHEDULE_DELAY = "otel.bsp.schedule.delay";
    public static final String OTEL_EXPORTER_OTLP_ENDPOINT = "otel.exporter.otlp.endpoint";
    public static final String OTEL_EXPORTER_OTLP_PROTOCOL = "otel.exporter.otlp.protocol";
    public static final String OTEL_EXPORTER_OTLP_TIMEOUT = "otel.exporter.otlp.timeout";
    public static final String OTEL_LOGS_EXPORTER = "otel.logs.exporter";
    public static final String OTEL_PROPAGATORS = "otel.propagators";
    public static final String OTEL_METRICS_EXPORTER = "otel.metrics.exporter";
    public static final String OTEL_SDK_DISABLED = "otel.sdk.disabled";
    public static final String OTEL_SERVICE_NAME = "otel.service.name";
    public static final String OTEL_TRACES_EXPORTER = "otel.traces.exporter";
    public static final String OTEL_TRACES_SAMPLER = "otel.traces.sampler";
    public static final String OTEL_TRACES_SAMPLER_ARG = "otel.traces.sampler.arg";

    private final Map<String, String> properties;
    private final List<FilterModel> filters;
    private final boolean systemMetrics;

    /**
     * Snapshots the resolved SDK properties and metric settings for the lifetime of the subsystem service.
     *
     * @param properties SDK configuration properties
     * @param filters filters for exported metrics
     * @param systemMetrics whether to collect JVM runtime metrics
     */
    WildFlyOpenTelemetryConfig(Map<String, String> properties, List<FilterModel> filters, boolean systemMetrics) {
        this.properties = Map.copyOf(properties);
        this.filters = List.copyOf(filters);
        this.systemMetrics = systemMetrics;
    }

    /** {@inheritDoc} */
    @Override
    public Map<String, String> properties() {
        return properties;
    }

    /**
     * Returns the subsystem's export filters for server and deployment metrics.
     *
     * @return the immutable list of filters
     */
    public List<FilterModel> getFilters() {
        return filters;
    }

    /**
     * Indicates whether the server SDK should register JVM runtime metrics.
     *
     * @return whether JVM runtime metrics are enabled
     */
    public boolean exposeSystemMetrics() {
        return systemMetrics;
    }

    public static class Builder {
        final Map<String, String> properties = new HashMap<>();
        private List<FilterModel> filters = List.of();
        private boolean systemMetrics = true;

        public Builder() {
            addValue(OTEL_EXPORTER_OTLP_PROTOCOL, "grpc");
            addValue(OTEL_PROPAGATORS, "tracecontext,baggage");
            addValue(OTEL_SDK_DISABLED, "false");

        }

        public Builder setServiceName(String serviceName) {
            addValue(OTEL_SERVICE_NAME, serviceName);
            return this;
        }

        public Builder setExporter(String exporter) {
            if (!exporter.equals("otlp")) {
                throw new IllegalArgumentException("An unexpected exporter type was found: " + exporter);
            }
            addValue(OTEL_TRACES_EXPORTER, exporter);
            addValue(OTEL_LOGS_EXPORTER, exporter);
            addValue(OTEL_METRICS_EXPORTER, exporter);

            return this;
        }

        public Builder setOtlpEndpoint(String endpoint) {
            addValue(OTEL_EXPORTER_OTLP_ENDPOINT, endpoint);
            return this;
        }

        public Builder setExportTimeout(long timeout) {
            addValue(OTEL_EXPORTER_OTLP_TIMEOUT, timeout);
            return this;
        }

        public Builder setExportInterval(Long interval) {
            addValue("otel.metric.export.interval", interval);
            return this;
        }

        public Builder setBatchDelay(long delay) {
            addValue(OTEL_BSP_SCHEDULE_DELAY, delay);
            return this;
        }

        public Builder setMaxQueueSize(long maxQueueSize) {
            addValue(OTEL_BSP_MAX_QUEUE_SIZE, maxQueueSize);
            return this;
        }

        public Builder setMaxExportBatchSize(long maxExportBatchSize) {
            addValue(OTEL_BSP_MAX_EXPORT_BATCH_SIZE, maxExportBatchSize);
            return this;
        }

        public Builder setSampler(String sampler) {
            if (sampler != null) {
                switch (sampler) {
                    case "on":
                        addValue(OTEL_TRACES_SAMPLER, "always_on");
                        break;
                    case "off":
                        addValue(OTEL_TRACES_SAMPLER, "always_off");
                        break;
                    case "ratio":
                        addValue(OTEL_TRACES_SAMPLER, "traceidratio");
                        break;
                }
            }
            return this;
        }

        public Builder setSamplerRatio(Double ratio) {
            addValue(OTEL_TRACES_SAMPLER_ARG, ratio);
            return this;
        }

        public Builder setInjectVertx(boolean injectVertx) {
            if (injectVertx) {
                addValue("otel.exporter.vertx.cdi.identifier", "vertx");
            }
            return this;
        }

        /**
         * Sets the filters applied before metrics are exported.
         *
         * @param filters the configured export filters
         * @return this builder
         */
        public Builder setFilters(List<FilterModel> filters) {
            this.filters = filters;
            return this;
        }

        /**
         * Enables or disables registering JVM runtime metrics on the server SDK.
         *
         * @param systemMetrics whether to register JVM runtime metrics
         * @return this builder
         */
        public Builder setSystemMetrics(boolean systemMetrics) {
            this.systemMetrics = systemMetrics;
            return this;
        }

        public WildFlyOpenTelemetryConfig build() {
            return new WildFlyOpenTelemetryConfig(properties, filters, systemMetrics);
        }

        /**
         * Only add the value to the config if it is non-null, and convert the type to String to
         * satisfy library requirements.
         */
        private void addValue(String key, Object value) {
            if (value != null) {
                properties.put(key, value.toString());
            }
        }
    }
}
