/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package org.wildfly.extension.opentelemetry;

import static org.jboss.as.controller.descriptions.ModelDescriptionConstants.ADD;
import static org.jboss.as.controller.descriptions.ModelDescriptionConstants.OP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.stream.XMLStreamException;

import org.jboss.as.subsystem.test.AbstractSubsystemSchemaTest;
import org.jboss.dmr.ModelNode;
import org.jboss.dmr.ModelType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedClass;
import org.junit.jupiter.params.provider.EnumSource;


/**
 * @author <a href="jasondlee@redhat.com">Jason Lee</a>
 */
@ParameterizedClass
@EnumSource(OpenTelemetrySubsystemSchema.class)
public class SubsystemParsingTestCase extends AbstractSubsystemSchemaTest<OpenTelemetrySubsystemSchema> {

    /**
     * Creates a parsing suite for a single OpenTelemetry schema version.
     *
     * @param schema the schema to validate and use for parsing
     */
    public SubsystemParsingTestCase(OpenTelemetrySubsystemSchema schema) {
        super(OpenTelemetryConfigurationConstants.SUBSYSTEM_NAME, new OpenTelemetrySubsystemExtension(), schema,
                OpenTelemetrySubsystemSchema.CURRENT);
    }

    /** Runs the WildFly Core parser setup for each Jupiter test. */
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

    /** Exercises the inherited subsystem round-trip test for each schema under Jupiter. */
    @Override
    @Test
    public void testSubsystem() throws Exception {
        super.testSubsystem();
    }

    /** Exercises the inherited XML validation test for each schema under Jupiter. */
    @Override
    @Test
    public void testSchema() throws Exception {
        super.testSchema();
    }

    @Test
    public void testInvalidExporter() {
        assertThrows(XMLStreamException.class, () -> this.parse(readResource("invalid-exporter.xml")));
    }

    @Test
    public void testInvalidSampler() throws Exception {
        assertThrows(XMLStreamException.class, () -> this.parse(readResource("invalid-sampler.xml")));
    }

    @Test
    public void testInvalidSpanProcessor() throws Exception {
        assertThrows(XMLStreamException.class, () -> this.parse(readResource("invalid-span-processor.xml")));
    }

    @Test
    public void testExpressions() throws IOException, XMLStreamException {
        String xml = readResource("expressions.xml");
        List<ModelNode> operations = this.parse(xml);

        assertEquals(1, operations.size());

        //Check that each operation has the correct content
        ModelNode addSubsystem = operations.get(0);
        assertEquals(ADD, addSubsystem.get(OP).asString());
        Map<String, String> values = new HashMap<>();
        values.put("service-name", "test-service");
        values.put("exporter-type", "otlp");
        values.put("endpoint", "http://localhost:4317");
        values.put("span-processor-type", "batch");
        values.put("batch-delay", "5000");
        values.put("max-queue-size", "2048");
        values.put("max-export-batch-size", "512");
        values.put("export-timeout", "30000");
        values.put("sampler-type", "on");
        values.put("ratio", "0.75");

        for (Map.Entry<String, String> entry : values.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            ModelNode node = addSubsystem.get(key);
            assertEquals(ModelType.EXPRESSION, node.getType());
            assertEquals("${test." + key + ":" + value + "}", node.asString());
            assertEquals(value, node.asExpression().resolveString());
        }
    }
}
