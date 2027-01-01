/*
 * Copyright 2016 flipkart.com zjsonpatch.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.flipkart.zjsonpatch;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.BinaryNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BinaryNodeDiffTest {
    private static final ObjectMapper JACKSON_2 = new ObjectMapper();
    private static final JsonMapper JACKSON_3 = JsonMapper.builder().build();

    @Test
    void jackson2ReplacesChangedBinaryField() {
        ObjectNode source = JACKSON_2.createObjectNode();
        source.set("binary", BinaryNode.valueOf(new byte[] {1, 2}));
        ObjectNode target = JACKSON_2.createObjectNode();
        target.set("binary", BinaryNode.valueOf(new byte[] {3, 4}));

        JsonNode patch = JsonDiff.asJson(source, target);

        assertEquals(1, patch.size());
        assertEquals("replace", patch.get(0).get("op").textValue());
        assertEquals("/binary", patch.get(0).get("path").textValue());
        assertEquals(target.get("binary"), patch.get(0).get("value"));
        assertEquals(target, JsonPatch.apply(patch, source));
    }

    @Test
    void jackson2HandlesBinaryRootAndUnchangedBytes() {
        JsonNode source = BinaryNode.valueOf(new byte[] {1, 2});
        JsonNode identical = BinaryNode.valueOf(new byte[] {1, 2});
        JsonNode target = JACKSON_2.getNodeFactory().textNode("text");

        assertTrue(JsonDiff.asJson(source, identical).isEmpty());
        assertEquals(target, JsonPatch.apply(JsonDiff.asJson(source, target), source));
        assertEquals(source, JsonPatch.apply(JsonDiff.asJson(target, source), target));
    }

    @Test
    void jackson3ReplacesChangedBinaryField() {
        tools.jackson.databind.node.ObjectNode source = JACKSON_3.createObjectNode();
        source.set("binary", tools.jackson.databind.node.BinaryNode.valueOf(new byte[] {1, 2}));
        tools.jackson.databind.node.ObjectNode target = JACKSON_3.createObjectNode();
        target.set("binary", tools.jackson.databind.node.BinaryNode.valueOf(new byte[] {3, 4}));

        tools.jackson.databind.JsonNode patch = Jackson3JsonDiff.asJson(source, target);

        assertEquals(1, patch.size());
        assertEquals("replace", patch.get(0).get("op").asString());
        assertEquals("/binary", patch.get(0).get("path").asString());
        assertEquals(target.get("binary"), patch.get(0).get("value"));
        assertEquals(target, Jackson3JsonPatch.apply(patch, source));
    }

    @Test
    void jackson3HandlesBinaryRootAndUnchangedBytes() {
        tools.jackson.databind.JsonNode source = tools.jackson.databind.node.BinaryNode.valueOf(new byte[] {1, 2});
        tools.jackson.databind.JsonNode identical = tools.jackson.databind.node.BinaryNode.valueOf(new byte[] {1, 2});
        tools.jackson.databind.JsonNode target = JACKSON_3.getNodeFactory().stringNode("text");

        assertTrue(Jackson3JsonDiff.asJson(source, identical).isEmpty());
        assertEquals(target, Jackson3JsonPatch.apply(Jackson3JsonDiff.asJson(source, target), source));
        assertEquals(source, Jackson3JsonPatch.apply(Jackson3JsonDiff.asJson(target, source), target));
    }
}
