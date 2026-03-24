-- Migration for Recommendation System and Chatbot
-- Version 2.0 - Add user interactions, product similarities, and chat tables

-- Table: user_interactions
-- Tracks user behavior for ML recommendations
CREATE TABLE IF NOT EXISTS user_interactions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    product_id BIGINT REFERENCES products(id) ON DELETE CASCADE,
    interaction_type VARCHAR(50) NOT NULL CHECK (interaction_type IN ('VIEW', 'CART', 'PURCHASE', 'WISHLIST', 'RATING')),
    rating DECIMAL(3,2) CHECK (rating >= 0 AND rating <= 5),
    interaction_score DECIMAL(5,2) NOT NULL DEFAULT 1.0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_user_product_interaction UNIQUE (user_id, product_id, interaction_type, created_at)
);

CREATE INDEX idx_user_interactions_user ON user_interactions(user_id);
CREATE INDEX idx_user_interactions_product ON user_interactions(product_id);
CREATE INDEX idx_user_interactions_type ON user_interactions(interaction_type);
CREATE INDEX idx_user_interactions_created ON user_interactions(created_at DESC);

-- Table: product_similarities
-- Cache for ML-generated product similarities
CREATE TABLE IF NOT EXISTS product_similarities (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT REFERENCES products(id) ON DELETE CASCADE,
    similar_product_id BIGINT REFERENCES products(id) ON DELETE CASCADE,
    similarity_score DECIMAL(5,4) NOT NULL CHECK (similarity_score >= 0 AND similarity_score <= 1),
    algorithm VARCHAR(50) DEFAULT 'collaborative_filtering',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_product_similarity UNIQUE (product_id, similar_product_id)
);

CREATE INDEX idx_product_similarities_product ON product_similarities(product_id);
CREATE INDEX idx_product_similarities_score ON product_similarities(similarity_score DESC);

-- Table: chat_conversations
-- Stores chat sessions
CREATE TABLE IF NOT EXISTS chat_conversations (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    session_id VARCHAR(255) UNIQUE NOT NULL,
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_message_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50) DEFAULT 'active' CHECK (status IN ('active', 'closed', 'archived')),
    metadata JSONB DEFAULT '{}'::jsonb
);

CREATE INDEX idx_chat_conversations_user ON chat_conversations(user_id);
CREATE INDEX idx_chat_conversations_session ON chat_conversations(session_id);
CREATE INDEX idx_chat_conversations_status ON chat_conversations(status);

-- Table: chat_messages
-- Stores individual chat messages
CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGSERIAL PRIMARY KEY,
    conversation_id BIGINT REFERENCES chat_conversations(id) ON DELETE CASCADE,
    sender VARCHAR(50) NOT NULL CHECK (sender IN ('user', 'bot', 'system')),
    message TEXT NOT NULL,
    metadata JSONB DEFAULT '{}'::jsonb,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_chat_messages_conversation ON chat_messages(conversation_id);
CREATE INDEX idx_chat_messages_created ON chat_messages(created_at DESC);

-- Add comment documentation
COMMENT ON TABLE user_interactions IS 'Tracks user interactions with products for ML recommendations';
COMMENT ON TABLE product_similarities IS 'Cached product similarity scores from ML algorithms';
COMMENT ON TABLE chat_conversations IS 'Chat sessions between users and AI chatbot';
COMMENT ON TABLE chat_messages IS 'Individual messages within chat conversations';
