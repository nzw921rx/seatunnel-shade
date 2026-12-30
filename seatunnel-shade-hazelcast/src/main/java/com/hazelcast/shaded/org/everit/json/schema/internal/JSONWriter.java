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

package com.hazelcast.shaded.org.everit.json.schema.internal;

import com.hazelcast.shaded.org.json.JSONString;

/**
 * Delegates serialization to Hazelcast's public-domain JSON-java writer. The return type of each
 * fluent method is part of the JVM descriptor used by the precompiled Everit JSONPrinter.
 */
class JSONWriter extends com.hazelcast.shaded.org.json.JSONWriter {

    JSONWriter(Appendable output) {
        super(output);
    }

    static boolean implementsJSONString(Object value) {
        return value instanceof JSONString;
    }

    @Override
    public JSONWriter object() {
        super.object();
        return this;
    }

    @Override
    public JSONWriter endObject() {
        super.endObject();
        return this;
    }

    @Override
    public JSONWriter array() {
        super.array();
        return this;
    }

    @Override
    public JSONWriter endArray() {
        super.endArray();
        return this;
    }

    @Override
    public JSONWriter key(String name) {
        super.key(name);
        return this;
    }

    @Override
    public JSONWriter value(Object value) {
        super.value(value);
        return this;
    }

    @Override
    public JSONWriter value(boolean value) {
        super.value(value);
        return this;
    }

    @Override
    public JSONWriter value(long value) {
        super.value(value);
        return this;
    }

    @Override
    public JSONWriter value(double value) {
        super.value(value);
        return this;
    }
}
