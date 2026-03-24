-- Fix check constraints to match Java @Enumerated(EnumType.STRING) uppercase naming
-- chat_conversations.status was 'active'/'closed'/'archived' but Java enum stores 'ACTIVE'/'CLOSED'/'ARCHIVED'
ALTER TABLE chat_conversations
    DROP CONSTRAINT IF EXISTS chat_conversations_status_check;
ALTER TABLE chat_conversations
    ALTER COLUMN status SET DEFAULT 'ACTIVE';
ALTER TABLE chat_conversations
    ADD CONSTRAINT chat_conversations_status_check
    CHECK (status IN ('ACTIVE', 'CLOSED', 'ARCHIVED'));

-- chat_messages.sender was 'user'/'bot'/'system' but Java enum stores 'USER'/'BOT'/'SYSTEM'
ALTER TABLE chat_messages
    DROP CONSTRAINT IF EXISTS chat_messages_sender_check;
ALTER TABLE chat_messages
    ADD CONSTRAINT chat_messages_sender_check
    CHECK (sender IN ('USER', 'BOT', 'SYSTEM'));
