/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package org.wildfly.extension.microprofile.telemetry;

import org.jboss.as.subsystem.test.AbstractSubsystemSchemaTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedClass;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Unit test for MicroProfile Telemetry subsystem.
 * @author Jason Lee
 */
@ParameterizedClass
@EnumSource(MicroProfileTelemetrySubsystemSchema.class)
public class MicroProfileTelemetrySubsystemTestCase extends AbstractSubsystemSchemaTest<MicroProfileTelemetrySubsystemSchema> {

    /**
     * Creates the parser test for the given namespace.
     * @param schema the namespace whose XML representation is under test
     */
    public MicroProfileTelemetrySubsystemTestCase(MicroProfileTelemetrySubsystemSchema schema) {
        super(MicroProfileTelemetryExtension.SUBSYSTEM_NAME, new MicroProfileTelemetryExtension(), schema, MicroProfileTelemetrySubsystemSchema.CURRENT);
    }

    /** Sets up the WildFly Core parser for each Jupiter test. */
    @Override
    @BeforeEach
    public void initializeParser() throws Exception {
        super.initializeParser();
    }

    /** Releases the WildFly Core parser and services after each Jupiter test. */
    @Override
    @AfterEach
    public void cleanup() throws Exception {
        super.cleanup();
    }

    /** Runs the inherited subsystem round-trip test for the selected namespace. */
    @Override
    @Test
    public void testSubsystem() throws Exception {
        super.testSubsystem();
    }

    /** Validates the XML fixture against the selected schema. */
    @Override
    @Test
    public void testSchema() throws Exception {
        super.testSchema();
    }

    @Override
    protected String getSubsystemXmlPathPattern() {
        return "%s_%d_%d.xml";
    }
}
