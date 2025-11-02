package com.adsummarybeast.adsummarybeast.service.ai;

import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JsonUtilsTest {

    @Test
    void toJsonReturnsNullForNullInput() {
        assertNull(JsonUtils.toJson(null));
    }

    @Test
    void toJsonSerializesMap() {
        String json = JsonUtils.toJson(Collections.singletonMap("answer", "OK"));
        assertEquals("{\"answer\":\"OK\"}", json);
    }

    @Test
    void toJsonReturnsNullWhenSerializationFails() {
        Object failingObject = new Object() {
            private Object self = this;
        };

        assertNull(JsonUtils.toJson(failingObject));
    }
}
