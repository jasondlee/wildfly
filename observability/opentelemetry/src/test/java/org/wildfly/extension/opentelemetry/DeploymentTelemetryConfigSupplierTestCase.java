/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package org.wildfly.extension.opentelemetry;

import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

/** Verifies deployment configuration remains available when it is attached after OpenTelemetry setup. */
public class DeploymentTelemetryConfigSupplierTestCase {

    /** Verifies the supplier observes an attachment added after the supplier is created. */
    @Test
    public void testReadsConfigurationAttachedAfterCreation() {
        DeploymentTelemetryConfig initialConfig = new DeploymentTelemetryConfig(false);
        DeploymentTelemetryConfig laterConfig = new DeploymentTelemetryConfig(true);
        DeploymentTelemetryConfig[] attachedConfiguration = {initialConfig, laterConfig};
        int[] lookupCount = {0};

        DeploymentTelemetryConfigSupplier supplier = new DeploymentTelemetryConfigSupplier(
                () -> attachedConfiguration[lookupCount[0]++]);

        assertSame(initialConfig, supplier.get(), "The first lookup should observe the initial attachment");
        assertSame(laterConfig, supplier.get(), "The later lookup should observe the replacement attachment");
    }
}
