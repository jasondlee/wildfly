/*
 * Copyright The WildFly Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package org.wildfly.extension.micrometer.prometheus;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

public class MediaTypeParsingTest {

    /** Supplies the scrape media type strings and their expected parsed values. */
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][] { { "", new MediaType("*", "*", Map.of("q", "1.0")) },
                { "text/plain; version=0.0.4; charset=utf-8",
                        new MediaType("text", "plain", Map.of("version", "0.0.4", "charset", "utf-8", "q", "1.0")) },
                { "application/openmetrics-text; version=1.0.0; charset=utf-8",
                        new MediaType("application", "openmetrics-text", Map.of("version", "1.0.0", "charset", "utf-8", "q", "1.0")) },
                { "application/vnd.google.protobuf; proto=io.prometheus.client.MetricFamily; encoding=delimited",
                        new MediaType("application", "vnd.google.protobuf", Map.of("proto", "io.prometheus.client.MetricFamily", "encoding", "delimited", "q", "1.0")) },
                { "application/vnd.google.protobuf; proto=io.prometheus.client.MetricFamily; encoding=delimited; q=0.8",
                        new MediaType("application", "vnd.google.protobuf", Map.of("proto", "io.prometheus.client.MetricFamily", "encoding", "delimited", "q", "0.8")) } });
    }

    /** Verifies that parsing a media type preserves its parameters and default quality. */
    @ParameterizedTest
    @MethodSource("data")
    public void testParsing(String mediaTypeString, MediaType expectedMediaType) {
        MediaType parsedMediaType = MediaType.parse(mediaTypeString);
        assertEquals(expectedMediaType, parsedMediaType);
    }

}
