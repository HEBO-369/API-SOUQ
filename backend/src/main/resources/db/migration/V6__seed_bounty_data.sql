-- =====================================================================
-- V2__seed_bounty_data.sql
-- Dev/demo seed data for API Hub (API SOUQ): users, roles, bounties,
-- bounty submissions. Matches V1__initial_database.sql exactly.
--
-- Notes
--  * No hard-coded ids: rows are linked through username/title lookups,
--    so SERIAL sequences stay correct for future inserts.
--  * Users are fake (auth0_user_id = 'auth0|seed_*'): you can't log in as
--    them. They only exist so foreign keys are valid.
--  * Status values used (change them if your backend enums differ):
--      bounties.status            : OPEN | IN_REVIEW | FULFILLED | CLOSED
--      bounty_submissions.status  : PENDING | APPROVED | REJECTED
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. Users
-- ---------------------------------------------------------------------
INSERT INTO users (username, email, auth0_user_id, first_name, last_name) VALUES
    ('sara_buyer',   'sara.buyer@example.com',   'auth0|seed_buyer_1',  'Sara',   'Hassan'),
    ('omar_buyer',   'omar.buyer@example.com',   'auth0|seed_buyer_2',  'Omar',   'Khaled'),
    ('mona_buyer',   'mona.buyer@example.com',   'auth0|seed_buyer_3',  'Mona',   'Adel'),
    ('youssef_buyer','youssef.buyer@example.com','auth0|seed_buyer_4',  'Youssef','Nabil'),
    ('nour_dev',     'nour.dev@example.com',     'auth0|seed_seller_1', 'Nour',   'Ibrahim'),
    ('karim_dev',    'karim.dev@example.com',    'auth0|seed_seller_2', 'Karim',  'Samir'),
    ('hana_dev',     'hana.dev@example.com',     'auth0|seed_seller_3', 'Hana',   'Mostafa'),
    ('admin_marina', 'marina.admin@example.com', 'auth0|seed_admin_1',  'Marina', 'Zakaria')
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- 2. Role subtypes
-- ---------------------------------------------------------------------
INSERT INTO buyers (user_id)
SELECT id FROM users
WHERE username IN ('sara_buyer', 'omar_buyer', 'mona_buyer', 'youssef_buyer')
ON CONFLICT DO NOTHING;

INSERT INTO sellers (user_id, total_revenue)
SELECT id, 0.00 FROM users
WHERE username IN ('nour_dev', 'karim_dev', 'hana_dev')
ON CONFLICT DO NOTHING;

INSERT INTO admins (user_id, clearance_level)
SELECT id, '1' FROM users
WHERE username = 'admin_marina'
ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- 3. Bounties (the first three match the landing page cards)
-- ---------------------------------------------------------------------
INSERT INTO bounties (buyer_id, title, requirements, reward_amount, status, created_at, updated_at) VALUES
    ((SELECT id FROM users WHERE username = 'sara_buyer'),
     'Handwritten Arabic text to text, as an API.',
     'Accept a photo of handwritten Arabic (notes, forms, receipts) and return the recognized text as JSON. Must handle both Naskh and Ruqaa styles, return a confidence score per line, and respond in under 5 seconds for images up to 3 MB. Input: multipart image or base64. Output: { "text": string, "lines": [{ "text": string, "confidence": number }] }.',
     3000.00, 'OPEN', now() - interval '9 days', now() - interval '2 days'),

    ((SELECT id FROM users WHERE username = 'omar_buyer'),
     'Egyptian addresses to map coordinates.',
     'Convert free-text Egyptian addresses (Arabic or Franco-Arab, with landmarks and informal street names) into latitude/longitude. Return a match confidence and the normalized address. Should cope with spelling variations such as "El Tahrir" / "التحرير". Input: { "address": string }. Output: { "lat": number, "lng": number, "confidence": number, "normalized": string }.',
     1800.00, 'IN_REVIEW', now() - interval '14 days', now() - interval '1 day'),

    ((SELECT id FROM users WHERE username = 'mona_buyer'),
     'Detect profanity in Franco-Arab chat messages.',
     'Classify chat messages written in Franco-Arab (Arabic written with Latin letters and numbers, e.g. 3 / 7 / 5) as clean or profane, with a severity level from 0 to 3. Must catch obfuscated spellings and mixed Arabic/English messages. Input: { "message": string }. Output: { "profane": boolean, "severity": number }.',
     2200.00, 'OPEN', now() - interval '4 days', now() - interval '4 days'),

    ((SELECT id FROM users WHERE username = 'youssef_buyer'),
     'Egyptian national ID card data extraction.',
     'Read a photo of the front of an Egyptian national ID and return the full name, ID number, birth date, governorate and gender decoded from the number. Must reject blurry or cropped images with a clear error code. Images are processed in memory only and never stored.',
     2500.00, 'OPEN', now() - interval '6 days', now() - interval '3 days'),

    ((SELECT id FROM users WHERE username = 'sara_buyer'),
     'Extract tables from scanned Arabic invoices.',
     'Take a scanned or photographed Arabic invoice (PDF or image) and return line items (description, quantity, unit price, total) plus invoice total and tax as structured JSON. Right-to-left tables and Arabic-Indic digits must be supported.',
     1500.00, 'IN_REVIEW', now() - interval '20 days', now() - interval '2 days'),

    ((SELECT id FROM users WHERE username = 'omar_buyer'),
     'Arabic text diacritization (tashkeel).',
     'Add full diacritics to plain Arabic text. Input up to 2,000 characters. Option to choose between full diacritization and case-ending-only. Output must preserve original spacing and punctuation.',
     1200.00, 'OPEN', now() - interval '2 days', now() - interval '2 days'),

    ((SELECT id FROM users WHERE username = 'mona_buyer'),
     'Product photo background removal.',
     'Remove the background from a product photo and return a transparent PNG. Must keep fine edges (hair, fabric, glass) and process a 2000x2000 image in under 3 seconds.',
     900.00, 'FULFILLED', now() - interval '35 days', now() - interval '12 days'),

    ((SELECT id FROM users WHERE username = 'youssef_buyer'),
     'Egyptian Arabic speech to text (short clips).',
     'Transcribe clips up to 30 seconds of Egyptian dialect speech into Arabic text. Accept wav and mp3. Return word-level timestamps when requested.',
     4000.00, 'OPEN', now() - interval '1 day', now() - interval '1 day'),

    ((SELECT id FROM users WHERE username = 'sara_buyer'),
     'Black-market vs bank EGP rate comparison feed.',
     'Return the current bank rate and the parallel-market rate for EGP against USD, EUR and SAR, refreshed at least hourly, with a short history for the last 7 days. Sources must be documented.',
     700.00, 'CLOSED', now() - interval '60 days', now() - interval '45 days');

-- ---------------------------------------------------------------------
-- 4. Bounty submissions
-- ---------------------------------------------------------------------
INSERT INTO bounty_submissions (bounty_id, seller_id, code_payload, status, submission_date, updated_at) VALUES
    -- Handwritten Arabic OCR: 2 submissions
    ((SELECT id FROM bounties WHERE title = 'Handwritten Arabic text to text, as an API.'),
     (SELECT id FROM users WHERE username = 'nour_dev'),
     '# handwritten_ocr/main.py
# Tesseract (ara) + line segmentation, returns per-line confidence.
def recognize(image_bytes): ...',
     'PENDING', now() - interval '5 days', now() - interval '5 days'),

    ((SELECT id FROM bounties WHERE title = 'Handwritten Arabic text to text, as an API.'),
     (SELECT id FROM users WHERE username = 'karim_dev'),
     '// handwritten-ocr/index.js
// Calls a fine-tuned TrOCR model, supports Naskh and Ruqaa.
export async function recognize(imageBuffer) { /* ... */ }',
     'PENDING', now() - interval '3 days', now() - interval '3 days'),

    -- Egyptian addresses: 1 submission
    ((SELECT id FROM bounties WHERE title = 'Egyptian addresses to map coordinates.'),
     (SELECT id FROM users WHERE username = 'hana_dev'),
     '# geocoder/main.py
# Normalizes Arabic/Franco-Arab addresses, matches against landmark gazetteer.
def geocode(address): ...',
     'PENDING', now() - interval '2 days', now() - interval '2 days'),

    -- National ID extraction: 1 submission
    ((SELECT id FROM bounties WHERE title = 'Egyptian national ID card data extraction.'),
     (SELECT id FROM users WHERE username = 'nour_dev'),
     '# id_reader/main.py
# Detects card, crops, OCRs fields, decodes birth date/governorate from ID number.
def read_id(image_bytes): ...',
     'PENDING', now() - interval '1 day', now() - interval '1 day'),

    -- Invoice table extraction: 1 submission
    ((SELECT id FROM bounties WHERE title = 'Extract tables from scanned Arabic invoices.'),
     (SELECT id FROM users WHERE username = 'karim_dev'),
     '// invoice-parser/index.js
// Table detection + RTL cell ordering, Arabic-Indic digit normalization.
export async function parseInvoice(fileBuffer) { /* ... */ }',
     'PENDING', now() - interval '6 days', now() - interval '4 days'),

    -- Background removal (fulfilled): approved + rejected
    ((SELECT id FROM bounties WHERE title = 'Product photo background removal.'),
     (SELECT id FROM users WHERE username = 'hana_dev'),
     '# bg_remove/main.py
# U2-Net based matting with edge refinement.
def remove_background(image_bytes): ...',
     'APPROVED', now() - interval '25 days', now() - interval '12 days'),

    ((SELECT id FROM bounties WHERE title = 'Product photo background removal.'),
     (SELECT id FROM users WHERE username = 'karim_dev'),
     '// bg-remove/index.js
// Simple color-threshold approach, struggles with fine edges.
export async function removeBackground(buffer) { /* ... */ }',
     'REJECTED', now() - interval '28 days', now() - interval '20 days');

-- Bounties with no submissions (intentionally empty, for the "0 submissions" UI case):
--   'Detect profanity in Franco-Arab chat messages.'
--   'Arabic text diacritization (tashkeel).'
--   'Egyptian Arabic speech to text (short clips).'
--   'Black-market vs bank EGP rate comparison feed.' (closed)

-- ---------------------------------------------------------------------
-- 5. Index for the Bounty Board listing (filter by status, newest first)
-- ---------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_bounties_status_created ON bounties(status, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_bounty_submissions_bounty ON bounty_submissions(bounty_id);
