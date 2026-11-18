-- V3__insert_mock_users.sql

-- 1. Users
INSERT INTO users (email, password, auth0_user_id, first_name, last_name, email_verified, auth_provider)
VALUES
    -- Registered through Auth0 (no password stored locally)
    ('alice.auth0@example.com', NULL, 'auth0|64f1a2b3c4d5e6f7a8b9c0d1', 'Alice', 'Johnson', TRUE, 'EXTERNAL'),
    ('bob.google@example.com', NULL, 'google-oauth2|112233445566778899001', 'Bob', 'Smith', TRUE, 'EXTERNAL'),

    -- Registered with email and password (BCrypt hash)
    ('carol.local@example.com', '$2a$10$REPLACE_WITH_REAL_BCRYPT_HASH_FOR_CAROL_XXXXXXXXXXXXXXXXXX', 'local|carol-0001', 'Carol', 'Williams', FALSE, 'LOCAL'),
    ('dave.local@example.com', '$2a$10$REPLACE_WITH_REAL_BCRYPT_HASH_FOR_DAVE_XXXXXXXXXXXXXXXXXXXX', 'local|dave-0002', 'Dave', 'Brown', TRUE, 'LOCAL')
ON CONFLICT (email) DO NOTHING;

