package com.ecommerce.backend.converter;

import com.ecommerce.backend.entity.ChatMessage;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class MessageSenderConverter implements AttributeConverter<ChatMessage.MessageSender, String> {

    @Override
    public String convertToDatabaseColumn(ChatMessage.MessageSender sender) {
        if (sender == null) return null;
        return sender.name().toLowerCase();
    }

    @Override
    public ChatMessage.MessageSender convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return ChatMessage.MessageSender.valueOf(dbData.toUpperCase());
    }
}
