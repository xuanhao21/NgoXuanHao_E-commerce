package com.ecommerce.backend.converter;

import com.ecommerce.backend.entity.ChatConversation;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class ConversationStatusConverter implements AttributeConverter<ChatConversation.ConversationStatus, String> {

    @Override
    public String convertToDatabaseColumn(ChatConversation.ConversationStatus status) {
        if (status == null) return null;
        return status.name().toLowerCase();
    }

    @Override
    public ChatConversation.ConversationStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return ChatConversation.ConversationStatus.valueOf(dbData.toUpperCase());
    }
}
