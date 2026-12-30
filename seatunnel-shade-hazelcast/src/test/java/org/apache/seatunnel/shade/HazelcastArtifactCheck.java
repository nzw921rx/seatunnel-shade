/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.seatunnel.shade;

import com.hazelcast.config.YamlConfigBuilder;
import com.hazelcast.internal.config.SchemaViolationConfigurationException;
import com.hazelcast.shaded.org.everit.json.schema.JSONPointer;
import com.hazelcast.shaded.org.everit.json.schema.JSONPointerException;
import com.hazelcast.shaded.org.everit.json.schema.SchemaLocation;
import com.hazelcast.shaded.org.everit.json.schema.loader.SchemaLoader;
import com.hazelcast.shaded.org.json.JSONArray;
import com.hazelcast.shaded.org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

/** Checks both release artifacts in a JVM without the original Hazelcast dependency. */
public final class HazelcastArtifactCheck {
    private static final String SCHEMA = "com/hazelcast/shaded/org/everit/json/schema/";

    private HazelcastArtifactCheck() {}

    public static void main(String[] args) throws IOException {
        verifyEntries(
                Paths.get(args[0] + ".jar"),
                Paths.get(args[1]),
                "JSONPointer.class",
                "JSONPointer$Builder.class",
                "JSONPointerException.class",
                "internal/JSONWriter.class");
        verifyEntries(
                Paths.get(args[0] + "-sources.jar"),
                Paths.get(args[2]),
                "JSONPointer.java",
                "JSONPointerException.java",
                "internal/JSONWriter.java");
        checkPointersAndSchemaOutput();
        checkYamlValidation();
    }

    private static void verifyEntries(Path jar, Path local, String... entries) throws IOException {
        try (FileSystem archive = FileSystems.newFileSystem(jar, (ClassLoader) null)) {
            for (String entry : entries) {
                String name = SCHEMA + entry;
                if (!Arrays.equals(
                        Files.readAllBytes(local.resolve(name)),
                        Files.readAllBytes(archive.getPath(name)))) {
                    throw new AssertionError(jar + " does not contain the local " + name);
                }
            }
        }
    }

    private static void checkPointersAndSchemaOutput() {
        String path = "#/a~1b/~0//";
        if (!path.equals(SchemaLocation.parseURI(path).toString())) {
            throw new AssertionError("Schema location lost an escaped or empty token");
        }
        JSONPointer pointer = JSONPointer.builder().append("a/b").append(0).build();
        JSONObject document = new JSONObject().put("a/b", new JSONArray().put("value"));
        if (!"value".equals(pointer.queryFrom(document))) {
            throw new AssertionError("Failed to resolve an escaped key and array index");
        }
        try {
            pointer.queryFrom(new JSONObject());
            throw new AssertionError("Expected an Everit pointer exception");
        } catch (JSONPointerException expected) {
            // The loader catches the Everit exception type.
        }
        JSONObject definition = new JSONObject("{\"type\":\"object\",\"required\":[\"key\"]}");
        JSONObject result = new JSONObject(SchemaLoader.load(definition).toString());
        if (!"key".equals(result.getJSONArray("required").getString(0))) {
            throw new AssertionError("Schema serialization lost a required key");
        }
    }

    private static void checkYamlValidation() {
        yaml("hazelcast:\n  cluster-name: example\n").build();
        try {
            yaml("hazelcast:\n  map:\n    a/b~c:\n      backup-count: 42\n").build();
            throw new AssertionError("Expected schema validation to reject invalid backup-count");
        } catch (SchemaViolationConfigurationException e) {
            if (!"#/hazelcast/map/a~1b~0c/backup-count".equals(e.getInstanceLocation())) {
                throw e;
            }
        }
    }

    private static YamlConfigBuilder yaml(String text) {
        return new YamlConfigBuilder(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }
}
