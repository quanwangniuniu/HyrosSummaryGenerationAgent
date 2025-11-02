package com.adsummarybeast.adsummarybeast.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AIConversationStatusConverterTest {

    private final AIConversationStatusConverter converter = new AIConversationStatusConverter();

    @Test
    void testConvertToDatabaseColumn() {
        assertEquals("success", converter.convertToDatabaseColumn(AIConversationStatus.success));
        assertEquals("fallback", converter.convertToDatabaseColumn(AIConversationStatus.fallback));
        assertEquals("error", converter.convertToDatabaseColumn(AIConversationStatus.error));
        assertNull(converter.convertToDatabaseColumn(null));
    }

    @Test
    void testConvertToEntityAttribute() {
        assertEquals(AIConversationStatus.success, converter.convertToEntityAttribute("success"));
        assertEquals(AIConversationStatus.fallback, converter.convertToEntityAttribute("fallback"));
        assertEquals(AIConversationStatus.error, converter.convertToEntityAttribute("error"));
        assertNull(converter.convertToEntityAttribute(null));
    }

    @Test
    void testConvertToEntityAttributeIsCaseInsensitive() {
        assertEquals(AIConversationStatus.success, converter.convertToEntityAttribute("SUCCESS"));
        assertEquals(AIConversationStatus.fallback, converter.convertToEntityAttribute("FALLBACK"));
        assertEquals(AIConversationStatus.error, converter.convertToEntityAttribute("ERROR"));
    }
}
