ALTER TABLE oauth2account
    MODIFY COLUMN provider ENUM('GOOGLE', 'KAKAO', 'APPLE') NOT NULL,
    ADD CONSTRAINT uk_oauth2_account_provider_social_id UNIQUE (provider, social_id);
