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

package com.hazelcast.shaded.org.everit.json.schema;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Adapts Hazelcast's public-domain JSON-java to Everit's pointer API. Schema locations need the
 * individual reference tokens, and validation messages also escape quotes and backslashes.
 */
public class JSONPointer {
    private final List<String> tokens;

    public JSONPointer(String pointer) {
        // Let JSON-java validate the pointer and decode URI fragments before splitting the path.
        String path = new com.hazelcast.shaded.org.json.JSONPointer(pointer).toString();
        tokens =
                path.isEmpty()
                        ? Collections.emptyList()
                        : Arrays.stream(path.substring(1).split("/", -1))
                                .map(JSONPointer::unescape)
                                .collect(Collectors.toList());
    }

    public JSONPointer(List<String> tokens) {
        this.tokens = new ArrayList<>(tokens);
    }

    List<String> getRefTokens() {
        return tokens;
    }

    static String escape(String token) {
        return token.replace("\\", "\\\\").replace("\"", "\\\"").replace("~", "~0").replace("/", "~1");
    }

    static String unescape(String token) {
        // Decode ~1 before ~0 so that ~01 still denotes a literal ~1.
        return token.replace("~1", "/").replace("~0", "~").replace("\\\"", "\"").replace("\\\\", "\\");
    }

    public Object queryFrom(Object document) {
        try {
            return new com.hazelcast.shaded.org.json.JSONPointer(tokens).queryFrom(document);
        } catch (com.hazelcast.shaded.org.json.JSONPointerException e) {
            throw new JSONPointerException(e.getMessage(), e);
        }
    }

    public String toURIFragment() {
        return new com.hazelcast.shaded.org.json.JSONPointer(tokens).toURIFragment();
    }

    @Override
    public String toString() {
        StringBuilder path = new StringBuilder();
        tokens.forEach(token -> path.append('/').append(escape(token)));
        return path.toString();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final List<String> tokens = new ArrayList<>();

        public Builder append(String token) {
            tokens.add(Objects.requireNonNull(token, "token cannot be null"));
            return this;
        }

        public Builder append(int index) {
            return append(Integer.toString(index));
        }

        public JSONPointer build() {
            return new JSONPointer(tokens);
        }
    }
}
