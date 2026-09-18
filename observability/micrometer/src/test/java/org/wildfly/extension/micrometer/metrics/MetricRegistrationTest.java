/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package org.wildfly.extension.micrometer.metrics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.jboss.as.controller.PathAddress;
import org.jboss.as.controller.client.helpers.MeasurementUnit;
import org.jboss.as.test.shared.TimeoutUtil;
import org.junit.jupiter.api.Test;
import org.wildfly.extension.micrometer.registry.WildFlyCompositeRegistry;

/** Verifies Micrometer metric removal and registration-task synchronization. */
public class MetricRegistrationTest {
    private static final Duration TIMEOUT = TimeoutUtil.adjust(Duration.ofSeconds(20));

    /** Verifies removing a resource also removes meters for its children. */
    @Test
    public void unregistersMetricsForRemovedResourceAndChildren() {
        WildFlyCompositeRegistry registry = new WildFlyCompositeRegistry();
        MetricRegistration registration = new MetricRegistration(registry);
        PathAddress resource = PathAddress.pathAddress("subsystem", "test");

        registration.registerMetric(new WildFlyMetric(null, resource, "metric"), metadata(resource));
        registration.registerMetric(new WildFlyMetric(null, resource.append("child", "one"), "metric"),
                metadata(resource.append("child", "one")));
        assertEquals(2, registry.getMeters().size(), "Both resource meters should be registered");

        registration.unregister(resource);

        assertEquals(0, registry.getMeters().size(), "Removing the resource should remove its meters");
    }

    /** Verifies adding a registration task waits for an active registration pass. */
    @Test
    public void addingRegistrationTaskWaitsForRegistration() throws Exception {
        WildFlyCompositeRegistry registry = new WildFlyCompositeRegistry();
        MetricRegistration registration = new MetricRegistration(registry);
        CountDownLatch taskStarted = new CountDownLatch(1);
        CountDownLatch releaseTask = new CountDownLatch(1);
        CountDownLatch taskAdded = new CountDownLatch(1);

        registration.addRegistrationTask(() -> {
            taskStarted.countDown();
            try {
                releaseTask.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread registerThread = new Thread(registration::register);
        registerThread.start();
        assertTrue(taskStarted.await(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS), "Registration task did not start");

        Thread addThread = new Thread(() -> {
            registration.addRegistrationTask(() -> { });
            taskAdded.countDown();
        });
        addThread.start();

        try {
            assertFalse(taskAdded.await(100, TimeUnit.MILLISECONDS), "Adding a task should wait for registration");
        } finally {
            releaseTask.countDown();
        }

        assertTrue(taskAdded.await(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS), "Queued task was not added after registration");
        registerThread.join(TIMEOUT.toMillis());
        addThread.join(TIMEOUT.toMillis());
    }

    /** Creates metadata for a test meter at the supplied address. */
    private static WildFlyMetricMetadata metadata(PathAddress address) {
        return new WildFlyMetricMetadata("metric", address, "description", MeasurementUnit.NONE, MetricMetadata.Type.GAUGE);
    }
}
