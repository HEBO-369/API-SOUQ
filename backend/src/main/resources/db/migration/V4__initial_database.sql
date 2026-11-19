ALTER TABLE admins DROP COLUMN clearance_level;

ALTER TABLE admins
    ADD COLUMN clearance_level VARCHAR(30);

ALTER TABLE admins
    ADD COLUMN admin_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE';
