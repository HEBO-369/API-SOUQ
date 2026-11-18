ALTER TABLE users
    ADD COLUMN password VARCHAR(255),
    ADD COLUMN email_verified BOOLEAN,
    ADD COLUMN auth_provider VARCHAR(255);

ALTER TABLE users
    DROP COLUMN username;
