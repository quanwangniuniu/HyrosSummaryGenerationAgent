package com.adsummarybeast.adsummarybeast.model;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter(autoApply = true)
public class AIConversationStatusConverter implements AttributeConverter<AIConversationStatus, String> {

    @Override
    public String convertToDatabaseColumn(AIConversationStatus attribute) {
        return attribute == null ? null : attribute.name();
    }

    @Override
    public AIConversationStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return AIConversationStatus.valueOf(dbData.toLowerCase());
    }
}
