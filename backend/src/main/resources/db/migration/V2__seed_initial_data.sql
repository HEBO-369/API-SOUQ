-- =====================================================================
-- Seed Data (DEV / TEST ONLY)
-- Test API keys: 'sk_test_key_01' .. 'sk_test_key_10' (SHA-256 hashed)
-- =====================================================================

-- 1. Core Users & Subtypes
INSERT INTO users (id, username, email, role, auth_provider, auth0_user_id, first_name, last_name) VALUES
(1, 'admin_omar',    'admin@apimarket.test',        'NORMAL_ADMIN', 'EXTERNAL', 'auth0|seed_admin_001',  'Omar',    'Hassan'),
(2, 'ahmed_dev',     'ahmed.mostafa@example.com',   'USER',  'EXTERNAL', 'auth0|seed_seller_001', 'Ahmed',   'Mostafa'),
(3, 'sara_dev',      'sara.khaled@example.com',     'USER',  'EXTERNAL', 'auth0|seed_seller_002', 'Sara',    'Khaled'),
(4, 'youssef_dev',   'youssef.adel@example.com',    'USER',  'EXTERNAL', 'auth0|seed_seller_003', 'Youssef', 'Adel'),
(5, 'mohamed_buyer', 'mohamed.ali@example.com',     'USER',  'EXTERNAL', 'auth0|seed_buyer_001',  'Mohamed', 'Ali'),
(6, 'nour_buyer',    'nour.ibrahim@example.com',    'USER',  'EXTERNAL', 'auth0|seed_buyer_002',  'Nour',    'Ibrahim'),
(7, 'karim_buyer',   'karim.samir@example.com',     'USER',  'EXTERNAL', 'auth0|seed_buyer_003',  'Karim',   'Samir'),
(8, 'hana_buyer',    'hana.tarek@example.com',      'USER',  'EXTERNAL', 'auth0|seed_buyer_004',  'Hana',    'Tarek'),
(9, 'omar_buyer',    'omar.fathy@example.com',      'USER',  'EXTERNAL', 'auth0|seed_buyer_005',  'Omar',    'Fathy');

INSERT INTO admins (user_id, clearance_level, admin_status) VALUES (1, 'NORMAL_ADMIN', 'ACTIVE');
INSERT INTO sellers (user_id) VALUES (2), (3), (4);
INSERT INTO buyers (user_id) VALUES (5), (6), (7), (8), (9);

-- Reset users sequence immediately so subsequent inserts without explicit IDs work cleanly
SELECT setval(pg_get_serial_sequence('users', 'id'), (SELECT MAX(id) FROM users));

-- Additional Bounty Demo Users
INSERT INTO users (username, email, role, auth_provider, auth0_user_id, first_name, last_name) VALUES
    ('sara_buyer',   'sara.buyer@example.com',   'USER',  'EXTERNAL', 'auth0|seed_buyer_1',  'Sara',   'Hassan'),
    ('mona_buyer',   'mona.buyer@example.com',   'USER',  'EXTERNAL', 'auth0|seed_buyer_3',  'Mona',   'Adel'),
    ('youssef_buyer','youssef.buyer@example.com','USER',  'EXTERNAL', 'auth0|seed_buyer_4',  'Youssef','Nabil'),
    ('nour_dev',     'nour.dev@example.com',     'USER',  'EXTERNAL', 'auth0|seed_seller_1', 'Nour',   'Ibrahim'),
    ('karim_dev',    'karim.dev@example.com',    'USER',  'EXTERNAL', 'auth0|seed_seller_2', 'Karim',  'Samir'),
    ('hana_dev',     'hana.dev@example.com',     'USER',  'EXTERNAL', 'auth0|seed_seller_3', 'Hana',   'Mostafa'),
    ('admin_marina', 'marina.admin@example.com', 'NORMAL_ADMIN', 'EXTERNAL', 'auth0|seed_admin_1',  'Marina', 'Zakaria')
ON CONFLICT (username) DO NOTHING;

INSERT INTO buyers (user_id)
SELECT id FROM users WHERE username IN ('sara_buyer', 'omar_buyer', 'mona_buyer', 'youssef_buyer')
ON CONFLICT DO NOTHING;

INSERT INTO sellers (user_id, total_revenue)
SELECT id, 0.00 FROM users WHERE username IN ('nour_dev', 'karim_dev', 'hana_dev')
ON CONFLICT DO NOTHING;

INSERT INTO admins (user_id, clearance_level, admin_status)
SELECT id, 'MODERATOR', 'ACTIVE' FROM users WHERE username = 'admin_marina'
ON CONFLICT DO NOTHING;

-- 2. Lookups
INSERT INTO categories (id, name, type) VALUES
(1, 'Weather',          'Data'),
(2, 'Finance',          'Business'),
(3, 'Artificial Intelligence', 'AI'),
(4, 'Natural Language Processing', 'AI'),
(5, 'Utilities',        'Tools'),
(6, 'Image Processing', 'Media'),
(7, 'Validation',       'Tools');

INSERT INTO programming_languages (id, name) VALUES
(1, 'Python'), (2, 'JavaScript'), (3, 'Java'), (4, 'Go'), (5, 'C#'), (6, 'PHP');

INSERT INTO frameworks (id, name, type) VALUES
(1, 'Spring Boot', 'Backend'),
(2, 'FastAPI',     'Backend'),
(3, 'Express.js',  'Backend'),
(4, 'Flask',       'Backend'),
(5, 'Django',      'Backend'),
(6, 'NestJS',      'Backend');

-- 3. API Projects
INSERT INTO api_projects
(id, seller_id, title, description, hosting_type, external_base_url, slug, gateway_secret, status, thumbnail_url) VALUES
(1, 2, 'Weather Forecast API',
   'Current weather and 5-day forecast for any city worldwide.',
   'PLATFORM_HOSTED', NULL, 'weather-forecast-api', 'gw_secret_weather_9f3a', 'ACTIVE',
   'https://example.com/thumbs/weather.png'),
(2, 2, 'Currency Converter API',
   'Real-time exchange rates and conversion between 150+ currencies.',
   'EXTERNAL', 'https://api.ahmed-fx.example.com', 'currency-converter-api', 'gw_secret_fx_71bc', 'ACTIVE',
   'https://example.com/thumbs/currency.png'),
(3, 3, 'Sentiment Analysis API',
   'Detects positive, negative and neutral sentiment in English and Arabic text.',
   'PLATFORM_HOSTED', NULL, 'sentiment-analysis-api', 'gw_secret_nlp_2d8e', 'ACTIVE',
   'https://example.com/thumbs/sentiment.png'),
(4, 3, 'QR Code Generator API',
   'Generate customizable QR codes as PNG or SVG.',
   'PLATFORM_HOSTED', NULL, 'qr-code-generator-api', 'gw_secret_qr_a45c', 'ACTIVE',
   'https://example.com/thumbs/qr.png'),
(5, 4, 'Image Resizer API',
   'Resize and compress images on the fly with quality control.',
   'PLATFORM_HOSTED', NULL, 'image-resizer-api', 'gw_secret_img_c0de', 'PENDING_REVIEW',
   'https://example.com/thumbs/resizer.png'),
(6, 4, 'Email Validator API',
   'Checks email syntax, domain MX records and disposable providers.',
   'EXTERNAL', 'https://validator.youssef.example.com', 'email-validator-api', 'gw_secret_mail_5b1f', 'REJECTED',
   'https://example.com/thumbs/email.png');

INSERT INTO api_categories (api_id, category_id) VALUES
(1, 1), (2, 2), (3, 3), (3, 4), (4, 5), (5, 6), (6, 7), (6, 5);

INSERT INTO api_languages (api_id, language_id) VALUES
(1, 1), (2, 3), (3, 1), (4, 2), (5, 1), (6, 2);

INSERT INTO api_frameworks (api_id, framework_id) VALUES
(1, 2), (2, 1), (3, 2), (4, 3), (5, 4), (6, 3);

-- 4. Deployments, Media, Endpoints, Reviews
INSERT INTO api_deployments
(api_id, image_file_key, image_url, cloud_function_name, status, last_error, created_at, deployed_at) VALUES
(1, 'images/weather-v1.tar',   'https://registry.example.com/weather:1.0',   'fn-weather-forecast', 'DEPLOYED', NULL,
    NOW() - INTERVAL '60 days', NOW() - INTERVAL '60 days' + INTERVAL '5 minutes'),
(3, 'images/sentiment-v1.tar', 'https://registry.example.com/sentiment:1.0', 'fn-sentiment-analysis', 'DEPLOYED', NULL,
    NOW() - INTERVAL '50 days', NOW() - INTERVAL '50 days' + INTERVAL '7 minutes'),
(4, 'images/qr-v1.tar',        'https://registry.example.com/qr:1.0',        'fn-qr-generator', 'DEPLOYED', NULL,
    NOW() - INTERVAL '40 days', NOW() - INTERVAL '40 days' + INTERVAL '4 minutes'),
(5, 'images/resizer-v0.tar',   'https://registry.example.com/resizer:0.9',   'fn-image-resizer', 'FAILED',
    'Container failed health check: port 8080 not responding',
    NOW() - INTERVAL '9 days', NULL),
(5, 'images/resizer-v1.tar',   'https://registry.example.com/resizer:1.0',   'fn-image-resizer', 'DEPLOYED', NULL,
    NOW() - INTERVAL '6 days', NOW() - INTERVAL '6 days' + INTERVAL '6 minutes');

INSERT INTO api_media (api_id, media_url, media_type) VALUES
(1, 'https://example.com/media/weather-1.png',   'IMAGE'),
(1, 'https://example.com/media/weather-2.png',   'IMAGE'),
(2, 'https://example.com/media/currency-1.png',  'IMAGE'),
(3, 'https://example.com/media/sentiment-1.png', 'IMAGE'),
(3, 'https://example.com/media/sentiment-demo.mp4', 'VIDEO'),
(4, 'https://example.com/media/qr-1.png',        'IMAGE'),
(5, 'https://example.com/media/resizer-1.png',   'IMAGE');

INSERT INTO api_endpoints (id, api_id, http_method, path, io_schema, dummy_input_data) VALUES
(1, 1, 'GET',  '/weather/current',
   '{"input":{"city":"string"},"output":{"city":"string","temp_c":"number","condition":"string"}}',
   '{"city":"Alexandria"}'),
(2, 1, 'GET',  '/weather/forecast',
   '{"input":{"city":"string","days":"integer"},"output":{"city":"string","forecast":"array"}}',
   '{"city":"Cairo","days":5}'),
(3, 2, 'GET',  '/convert',
   '{"input":{"from":"string","to":"string","amount":"number"},"output":{"result":"number","rate":"number"}}',
   '{"from":"USD","to":"EGP","amount":100}'),
(4, 2, 'GET',  '/rates',
   '{"input":{"base":"string"},"output":{"base":"string","rates":"object"}}',
   '{"base":"USD"}'),
(5, 3, 'POST', '/sentiment/analyze',
   '{"input":{"text":"string"},"output":{"sentiment":"string","score":"number"}}',
   '{"text":"The service was excellent and fast!"}'),
(6, 3, 'POST', '/sentiment/batch',
   '{"input":{"texts":"array"},"output":{"results":"array"}}',
   '{"texts":["Great product","Terrible support"]}'),
(7, 4, 'POST', '/qr/generate',
   '{"input":{"data":"string","size":"integer","format":"string"},"output":{"qr_id":"string","url":"string"}}',
   '{"data":"https://example.com","size":256,"format":"png"}'),
(8, 4, 'GET',  '/qr/{id}',
   '{"input":{"id":"string"},"output":{"image":"binary"}}',
   '{"id":"qr_12345"}'),
(9, 5, 'POST', '/image/resize',
   '{"input":{"image_url":"string","width":"integer","height":"integer"},"output":{"url":"string"}}',
   '{"image_url":"https://example.com/photo.jpg","width":800,"height":600}'),
(10, 6, 'GET', '/validate',
   '{"input":{"email":"string"},"output":{"valid":"boolean","disposable":"boolean"}}',
   '{"email":"test@example.com"}');

INSERT INTO code_reviews (admin_id, api_id, decision, comments, review_date) VALUES
(1, 1, 'APPROVED', 'Clean code, proper error handling. Approved.', NOW() - INTERVAL '59 days'),
(1, 2, 'APPROVED', 'External API reachable and responds correctly.', NOW() - INTERVAL '55 days'),
(1, 3, 'CHANGES_REQUESTED', 'Please add input length validation to /sentiment/batch.', NOW() - INTERVAL '49 days'),
(1, 3, 'APPROVED', 'Validation added. Approved.', NOW() - INTERVAL '47 days'),
(1, 4, 'APPROVED', 'Looks good.', NOW() - INTERVAL '39 days'),
(1, 6, 'REJECTED', 'External endpoint returns inconsistent responses and has no rate limiting.', NOW() - INTERVAL '4 days');

-- 5. Plans, Subscriptions, API Keys
INSERT INTO subscription_plans
(id, api_id, name, price, request_limit, rate_limit_per_minute, duration_days, is_active) VALUES
(1, 1, 'Free',     0.00,    1000,   10,  30, TRUE),
(2, 1, 'Pro',      29.99,   50000,  100, 30, TRUE),
(3, 2, 'Free',     0.00,    500,    5,   30, TRUE),
(4, 2, 'Basic',    9.99,    10000,  30,  30, TRUE),
(5, 3, 'Starter',  14.99,   5000,   20,  30, TRUE),
(6, 3, 'Business', 79.00,   100000, 200, 30, TRUE),
(7, 4, 'Free',     0.00,    300,    5,   30, TRUE),
(8, 4, 'Pro',      19.99,   20000,  60,  30, TRUE),
(9, 5, 'Free',     0.00,    100,    5,   30, TRUE);

INSERT INTO subscriptions (id, buyer_id, api_id, plan_id, start_date, end_date, status) VALUES
(1,  5, 1, 2, NOW() - INTERVAL '20 days', NOW() + INTERVAL '10 days', 'ACTIVE'),
(2,  5, 3, 5, NOW() - INTERVAL '10 days', NOW() + INTERVAL '20 days', 'ACTIVE'),
(3,  6, 1, 1, NOW() - INTERVAL '15 days', NOW() + INTERVAL '15 days', 'ACTIVE'),
(4,  6, 2, 4, NOW() - INTERVAL '45 days', NOW() - INTERVAL '15 days', 'EXPIRED'),
(5,  7, 3, 6, NOW() - INTERVAL '5 days',  NOW() + INTERVAL '25 days', 'ACTIVE'),
(6,  7, 4, 8, NOW() - INTERVAL '12 days', NOW() + INTERVAL '18 days', 'ACTIVE'),
(7,  8, 2, 3, NOW() - INTERVAL '8 days',  NOW() + INTERVAL '22 days', 'ACTIVE'),
(8,  8, 4, 7, NOW() - INTERVAL '30 days', NOW() - INTERVAL '10 days', 'CANCELLED'),
(9,  9, 1, 2, NOW() - INTERVAL '35 days', NOW() - INTERVAL '5 days',  'EXPIRED'),
(10, 9, 2, 4, NOW() - INTERVAL '3 days',  NOW() + INTERVAL '27 days', 'ACTIVE');

INSERT INTO api_keys (id, subscription_id, key_hash, status) VALUES
(1,  1,  encode(sha256('sk_test_key_01'::bytea), 'hex'), 'ACTIVE'),
(2,  2,  encode(sha256('sk_test_key_02'::bytea), 'hex'), 'ACTIVE'),
(3,  3,  encode(sha256('sk_test_key_03'::bytea), 'hex'), 'ACTIVE'),
(4,  4,  encode(sha256('sk_test_key_04'::bytea), 'hex'), 'EXPIRED'),
(5,  5,  encode(sha256('sk_test_key_05'::bytea), 'hex'), 'ACTIVE'),
(6,  6,  encode(sha256('sk_test_key_06'::bytea), 'hex'), 'ACTIVE'),
(7,  7,  encode(sha256('sk_test_key_07'::bytea), 'hex'), 'ACTIVE'),
(8,  8,  encode(sha256('sk_test_key_08'::bytea), 'hex'), 'REVOKED'),
(9,  9,  encode(sha256('sk_test_key_09'::bytea), 'hex'), 'EXPIRED'),
(10, 10, encode(sha256('sk_test_key_10'::bytea), 'hex'), 'ACTIVE'),
(11, 1,  encode(sha256('sk_test_key_old_01'::bytea), 'hex'), 'REVOKED');

-- 6. Payments (10% platform fee)
INSERT INTO payment_methods (id, user_id, purpose, provider, account_details, is_default) VALUES
(1, 5, 'PAYMENT', 'Stripe',  'Visa **** 4242', TRUE),
(2, 6, 'PAYMENT', 'Paymob',  'Mastercard **** 1881', TRUE),
(3, 7, 'PAYMENT', 'Stripe',  'Visa **** 0005', TRUE),
(4, 8, 'PAYMENT', 'Paymob',  'Visa **** 9012', TRUE),
(5, 9, 'PAYMENT', 'Stripe',  'Mastercard **** 5555', TRUE),
(6, 2, 'PAYOUT',  'PayPal',  'ahmed.mostafa@example.com', TRUE),
(7, 3, 'PAYOUT',  'Bank Transfer', 'Bank Misr - ending 7788', TRUE),
(8, 4, 'PAYOUT',  'PayPal',  'youssef.adel@example.com', TRUE);

INSERT INTO payment_transactions
(buyer_id, subscription_id, payment_method_id, amount, platform_fee, seller_amount, external_reference, payment_date, status) VALUES
(5, 1,  1, 29.99, 3.00, 26.99, 'pi_seed_001', NOW() - INTERVAL '20 days', 'COMPLETED'),
(5, 2,  1, 14.99, 1.50, 13.49, 'pi_seed_002', NOW() - INTERVAL '10 days', 'COMPLETED'),
(6, 4,  2,  9.99, 1.00,  8.99, 'pi_seed_003', NOW() - INTERVAL '45 days', 'COMPLETED'),
(7, 5,  3, 79.00, 7.90, 71.10, 'pi_seed_004', NOW() - INTERVAL '5 days',  'COMPLETED'),
(7, 6,  3, 19.99, 2.00, 17.99, 'pi_seed_005', NOW() - INTERVAL '12 days', 'COMPLETED'),
(9, 9,  5, 29.99, 3.00, 26.99, 'pi_seed_006', NOW() - INTERVAL '35 days', 'COMPLETED'),
(9, 10, 5,  9.99, 1.00,  8.99, 'pi_seed_007_failed', NOW() - INTERVAL '3 days' - INTERVAL '10 minutes', 'FAILED'),
(9, 10, 5,  9.99, 1.00,  8.99, 'pi_seed_008', NOW() - INTERVAL '3 days', 'COMPLETED');

-- 7. Bounties & Submissions (Core + Demo)
INSERT INTO bounties (id, buyer_id, title, requirements, reward_amount, status) VALUES
(1, 5, 'Arabic Text Summarization API',
   'REST API that accepts Arabic text (up to 5000 chars) and returns a short summary. Must respond in under 2 seconds.',
   500.00, 'OPEN'),
(2, 7, 'Barcode Scanner API',
   'API that accepts an image and returns the decoded barcode value and type (EAN-13, Code128).',
   300.00, 'OPEN'),
(3, 6, 'PDF to Text API',
   'API that extracts text from PDF files up to 10MB, preserving paragraph order.',
   400.00, 'FULFILLED');

INSERT INTO bounty_submissions (bounty_id, seller_id, code_payload, status, submission_date) VALUES
(1, 3, 'def summarize(text):\n    # transformer-based Arabic summarizer\n    return model.generate(text, max_length=120)', 'PENDING', NOW() - INTERVAL '3 days'),
(1, 4, 'def summarize(text):\n    # extractive approach using TF-IDF\n    return " ".join(top_sentences(text, 3))', 'PENDING', NOW() - INTERVAL '2 days'),
(3, 2, 'def extract(pdf_bytes):\n    reader = PdfReader(io.BytesIO(pdf_bytes))\n    return "\\n".join(p.extract_text() for p in reader.pages)', 'ACCEPTED', NOW() - INTERVAL '20 days'),
(3, 4, 'def extract(pdf):\n    return pdf.read().decode("utf-8", errors="ignore")', 'REJECTED', NOW() - INTERVAL '22 days');

-- Reset bounties sequence before inserting additional bounties without explicit IDs
SELECT setval(pg_get_serial_sequence('bounties', 'id'), (SELECT MAX(id) FROM bounties));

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

INSERT INTO bounty_submissions (bounty_id, seller_id, code_payload, status, submission_date, updated_at) VALUES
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

    ((SELECT id FROM bounties WHERE title = 'Egyptian addresses to map coordinates.'),
     (SELECT id FROM users WHERE username = 'hana_dev'),
     '# geocoder/main.py
# Normalizes Arabic/Franco-Arab addresses, matches against landmark gazetteer.
def geocode(address): ...',
     'PENDING', now() - interval '2 days', now() - interval '2 days'),

    ((SELECT id FROM bounties WHERE title = 'Egyptian national ID card data extraction.'),
     (SELECT id FROM users WHERE username = 'nour_dev'),
     '# id_reader/main.py
# Detects card, crops, OCRs fields, decodes birth date/governorate from ID number.
def read_id(image_bytes): ...',
     'PENDING', now() - interval '1 day', now() - interval '1 day'),

    ((SELECT id FROM bounties WHERE title = 'Extract tables from scanned Arabic invoices.'),
     (SELECT id FROM users WHERE username = 'karim_dev'),
     '// invoice-parser/index.js
// Table detection + RTL cell ordering, Arabic-Indic digit normalization.
export async function parseInvoice(fileBuffer) { /* ... */ }',
     'PENDING', now() - interval '6 days', now() - interval '4 days'),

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

-- 8. Support Tickets
INSERT INTO support_tickets
(user_id, api_id, admin_id, category, subject, message, admin_response, status, created_at, resolved_at) VALUES
(5, 1, 1, 'BUG', 'Forecast returns wrong city',
   'When I request /weather/forecast for "Cairo" I sometimes get results for Cairo, Illinois.',
   'Fixed by the seller: the city lookup now prefers the most populated match. Please retry.',
   'RESOLVED', NOW() - INTERVAL '9 days', NOW() - INTERVAL '7 days'),
(6, 2, NULL, 'BILLING', 'Charged after plan expired',
   'My Basic plan expired but I think I was charged again. Can you check?',
   NULL, 'OPEN', NOW() - INTERVAL '2 days', NULL),
(7, 3, 1, 'QUESTION', 'Does sentiment support Egyptian Arabic?',
   'Does the API handle Egyptian dialect, or only Modern Standard Arabic?',
   'Forwarded to the seller. Partial dialect support is available; accuracy is lower than MSA.',
   'IN_PROGRESS', NOW() - INTERVAL '3 days', NULL),
(8, 4, NULL, 'FEATURE_REQUEST', 'Add logo overlay to QR codes',
   'It would be great to place a custom logo in the center of the QR code.',
   NULL, 'OPEN', NOW() - INTERVAL '1 day', NULL);

-- 9. Request Logs
INSERT INTO api_request_logs
(buyer_id, subscription_id, api_key_id, api_id, endpoint_id, status_code, latency_ms, response_size_bytes, error_type, created_at) VALUES
-- Sub 1: Mohamed -> Weather (Pro)
(5, 1, 1, 1, 1, 200,  85, 1240, NULL,             NOW() - INTERVAL '19 days'),
(5, 1, 1, 1, 2, 200, 120, 2350, NULL,             NOW() - INTERVAL '17 days'),
(5, 1, 1, 1, 1, 200,  95, 1180, NULL,             NOW() - INTERVAL '14 days'),
(5, 1, 1, 1, 2, 500, 310,  150, 'UPSTREAM_ERROR', NOW() - INTERVAL '12 days'),
(5, 1, 1, 1, 1, 200,  70, 1210, NULL,             NOW() - INTERVAL '9 days'),
(5, 1, 1, 1, 2, 200, 140, 2400, NULL,             NOW() - INTERVAL '6 days'),
(5, 1, 1, 1, 1, 400,  25,   90, 'INVALID_INPUT',  NOW() - INTERVAL '3 days'),
(5, 1, 1, 1, 2, 200, 110, 2290, NULL,             NOW() - INTERVAL '1 day'),
-- Sub 2: Mohamed -> Sentiment (Starter)
(5, 2, 2, 3, 5, 200, 180,  420, NULL,             NOW() - INTERVAL '9 days'),
(5, 2, 2, 3, 6, 200, 420, 1850, NULL,             NOW() - INTERVAL '8 days'),
(5, 2, 2, 3, 5, 200, 165,  410, NULL,             NOW() - INTERVAL '6 days'),
(5, 2, 2, 3, 5, 400,  30,  110, 'INVALID_INPUT',  NOW() - INTERVAL '5 days'),
(5, 2, 2, 3, 6, 200, 390, 1790, NULL,             NOW() - INTERVAL '3 days'),
(5, 2, 2, 3, 5, 200, 170,  430, NULL,             NOW() - INTERVAL '1 day'),
-- Sub 3: Nour -> Weather (Free)
(6, 3, 3, 1, 1, 200,  90, 1220, NULL,             NOW() - INTERVAL '14 days'),
(6, 3, 3, 1, 2, 200, 130, 2380, NULL,             NOW() - INTERVAL '11 days'),
(6, 3, 3, 1, 1, 429,  10,   80, 'RATE_LIMITED',   NOW() - INTERVAL '8 days'),
(6, 3, 3, 1, 1, 200,  80, 1195, NULL,             NOW() - INTERVAL '5 days'),
(6, 3, 3, 1, 2, 200, 125, 2310, NULL,             NOW() - INTERVAL '2 days'),
-- Sub 4: Nour -> Currency (Basic, expired)
(6, 4, 4, 2, 3, 200,  60,  310, NULL,             NOW() - INTERVAL '43 days'),
(6, 4, 4, 2, 4, 200,  75, 1900, NULL,             NOW() - INTERVAL '38 days'),
(6, 4, 4, 2, 3, 200,  55,  305, NULL,             NOW() - INTERVAL '32 days'),
(6, 4, 4, 2, 3, 500, 400,  140, 'UPSTREAM_ERROR', NOW() - INTERVAL '25 days'),
(6, 4, 4, 2, 4, 200,  70, 1880, NULL,             NOW() - INTERVAL '18 days'),
-- Sub 5: Karim -> Sentiment (Business)
(7, 5, 5, 3, 5, 200, 175,  415, NULL,             NOW() - INTERVAL '4 days 20 hours'),
(7, 5, 5, 3, 6, 200, 410, 1820, NULL,             NOW() - INTERVAL '4 days 2 hours'),
(7, 5, 5, 3, 5, 200, 160,  405, NULL,             NOW() - INTERVAL '3 days 18 hours'),
(7, 5, 5, 3, 6, 200, 395, 1800, NULL,             NOW() - INTERVAL '3 days'),
(7, 5, 5, 3, 5, 400,  28,  105, 'INVALID_INPUT',  NOW() - INTERVAL '2 days 6 hours'),
(7, 5, 5, 3, 5, 200, 168,  420, NULL,             NOW() - INTERVAL '1 day 12 hours'),
(7, 5, 5, 3, 6, 200, 405, 1835, NULL,             NOW() - INTERVAL '20 hours'),
(7, 5, 5, 3, 5, 200, 172,  425, NULL,             NOW() - INTERVAL '3 hours'),
-- Sub 6: Karim -> QR (Pro)
(7, 6, 6, 4, 7, 200,  50, 2100, NULL,             NOW() - INTERVAL '11 days'),
(7, 6, 6, 4, 8, 200,  35, 2050, NULL,             NOW() - INTERVAL '10 days'),
(7, 6, 6, 4, 7, 200,  48, 2120, NULL,             NOW() - INTERVAL '8 days'),
(7, 6, 6, 4, 7, 400,  20,   95, 'INVALID_INPUT',  NOW() - INTERVAL '6 days'),
(7, 6, 6, 4, 8, 200,  38, 2060, NULL,             NOW() - INTERVAL '4 days'),
(7, 6, 6, 4, 7, 200,  52, 2090, NULL,             NOW() - INTERVAL '2 days'),
-- Sub 7: Hana -> Currency (Free)
(8, 7, 7, 2, 3, 200,  58,  300, NULL,             NOW() - INTERVAL '7 days'),
(8, 7, 7, 2, 4, 200,  72, 1890, NULL,             NOW() - INTERVAL '5 days'),
(8, 7, 7, 2, 3, 500, 380,  140, 'UPSTREAM_ERROR', NOW() - INTERVAL '3 days'),
(8, 7, 7, 2, 3, 200,  62,  308, NULL,             NOW() - INTERVAL '1 day'),
-- Sub 9: Omar -> Weather (Pro, expired)
(9, 9, 9, 1, 1, 200,  88, 1230, NULL,             NOW() - INTERVAL '33 days'),
(9, 9, 9, 1, 2, 200, 135, 2370, NULL,             NOW() - INTERVAL '28 days'),
(9, 9, 9, 1, 1, 200,  82, 1200, NULL,             NOW() - INTERVAL '20 days'),
(9, 9, 9, 1, 2, 200, 128, 2340, NULL,             NOW() - INTERVAL '10 days'),
-- Sub 10: Omar -> Currency (Basic)
(9, 10, 10, 2, 3, 200,  59,  306, NULL,           NOW() - INTERVAL '2 days'),
(9, 10, 10, 2, 4, 200,  74, 1895, NULL,           NOW() - INTERVAL '1 day'),
(9, 10, 10, 2, 3, 200,  61,  309, NULL,           NOW() - INTERVAL '5 hours');

-- 10. Aggregated Stats & Revenues (success_rate is auto-generated by PostgreSQL)
INSERT INTO api_analytics
(api_id, total_requests, successful_requests, failed_requests, average_latency_ms, total_response_size_bytes)
SELECT
    p.id,
    COUNT(l.id),
    COUNT(l.id) FILTER (WHERE l.status_code < 400),
    COUNT(l.id) FILTER (WHERE l.status_code >= 400),
    COALESCE(ROUND(AVG(l.latency_ms), 2), 0),
    COALESCE(SUM(l.response_size_bytes), 0)
FROM api_projects p
LEFT JOIN api_request_logs l ON l.api_id = p.id
GROUP BY p.id;

UPDATE subscriptions s
SET requests_used = (SELECT COUNT(*) FROM api_request_logs l WHERE l.subscription_id = s.id);

UPDATE api_projects p
SET total_revenue = COALESCE((
    SELECT SUM(t.seller_amount)
    FROM payment_transactions t
    JOIN subscriptions s ON s.id = t.subscription_id
    WHERE s.api_id = p.id AND t.status = 'COMPLETED'), 0);

UPDATE sellers se
SET total_revenue = COALESCE((SELECT SUM(p.total_revenue) FROM api_projects p WHERE p.seller_id = se.user_id), 0);

-- 11. Reset All Sequences
SELECT setval(pg_get_serial_sequence('users', 'id'),                 (SELECT MAX(id) FROM users));
SELECT setval(pg_get_serial_sequence('categories', 'id'),            (SELECT MAX(id) FROM categories));
SELECT setval(pg_get_serial_sequence('programming_languages', 'id'), (SELECT MAX(id) FROM programming_languages));
SELECT setval(pg_get_serial_sequence('frameworks', 'id'),            (SELECT MAX(id) FROM frameworks));
SELECT setval(pg_get_serial_sequence('api_projects', 'id'),          (SELECT MAX(id) FROM api_projects));
SELECT setval(pg_get_serial_sequence('api_endpoints', 'id'),         (SELECT MAX(id) FROM api_endpoints));
SELECT setval(pg_get_serial_sequence('subscription_plans', 'id'),    (SELECT MAX(id) FROM subscription_plans));
SELECT setval(pg_get_serial_sequence('subscriptions', 'id'),         (SELECT MAX(id) FROM subscriptions));
SELECT setval(pg_get_serial_sequence('api_keys', 'id'),              (SELECT MAX(id) FROM api_keys));
SELECT setval(pg_get_serial_sequence('payment_methods', 'id'),       (SELECT MAX(id) FROM payment_methods));
SELECT setval(pg_get_serial_sequence('bounties', 'id'),              (SELECT MAX(id) FROM bounties));
SELECT setval(pg_get_serial_sequence('bounty_submissions', 'id'),    (SELECT MAX(id) FROM bounty_submissions));