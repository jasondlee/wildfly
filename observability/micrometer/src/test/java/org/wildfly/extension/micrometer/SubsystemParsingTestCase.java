/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package org.wildfly.extension.micrometer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.xml.stream.XMLStreamException;

import org.jboss.as.subsystem.test.AbstractSubsystemSchemaTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedClass;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Verifies parsing against each Micrometer subsystem namespace.
 *
 * @author <a href="jasondlee@redhat.com">Jason Lee</a>
 */
@ParameterizedClass
@EnumSource(MicrometerSubsystemSchema.class)
public class SubsystemParsingTestCase extends AbstractSubsystemSchemaTest<MicrometerSubsystemSchema> {
    private final MicrometerSubsystemSchema schema;

    /**
     * Creates the parser test for the given namespace.
     *
     * @param schema the namespace whose XML representation is under test
     */
    public SubsystemParsingTestCase(MicrometerSubsystemSchema schema) {
        super(MicrometerConfigurationConstants.NAME, new MicrometerExtension(), schema, MicrometerSubsystemSchema.CURRENT);
        this.schema = schema;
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

    /**
     * Ensures Prometheus XML is accepted only by the community schema that introduced it.
     *
     * @throws XMLStreamException if parsing community XML fails
     */
    @Test
    public void testPrometheusRegistryNamespace() throws XMLStreamException {
        String xml = String.format("<subsystem xmlns=\"%s\"><otlp-registry/><prometheus-registry/></subsystem>",
                this.schema.getNamespace().getUri());
        if (this.schema.since(MicrometerSubsystemSchema.VERSION_2_0_COMMUNITY)) {
            assertEquals(3, this.parse(xml).size());
        } else {
            XMLStreamException exception = assertThrows(XMLStreamException.class, () -> this.parse(xml));
            assertTrue(exception.getMessage().contains("prometheus-registry"), exception::getMessage);
        }
    }
}
