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

public class MediaTypeMatchingTest {

    /** Supplies the media type pairs and their expected match results. */
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][] {
                { new MediaType("text", "plain", Map.of()), new MediaType("text", "plain", Map.of("q", "1.0")), true },
                // */plain -> invalid
                { new MediaType("*", "plain", Map.of()), new MediaType("text", "*", Map.of("q", "1.0")), true },
                { new MediaType("*", "*", Map.of()), new MediaType("application", "plain", Map.of("q", "1.0")), true },
                { new MediaType("text", "plain", Map.of()), new MediaType("text", "*", Map.of("q", "1.0")), true },
                { new MediaType("text", "*", Map.of()), new MediaType("text", "plain", Map.of("q", "1.0")), true },
                { new MediaType("text", "*", Map.of()), new MediaType("application", "plain", Map.of("q", "1.0")), false },
                { new MediaType("text", "plain", Map.of()), new MediaType("application", "vnd.google.protobuf", Map.of("q", "0.8")), false }
        });
    }

    /** Verifies how a media type matches the type and subtype of another media type. */
    @ParameterizedTest
    @MethodSource("data")
    public void testMatching(MediaType mediaType1, MediaType mediaType2, boolean expectedMatch) {
        boolean matching = mediaType1.matches(mediaType2.type(), mediaType2.subtype());
        assertEquals(expectedMatch, matching);
    }

}
