-- API Souq | local development only, after Flyway has applied V1.

DO $seed$
DECLARE
    seeded_at CONSTANT timestamp := now() AT TIME ZONE 'UTC';
    demo_password CONSTANT text := '$2a$10$ZqvY.ri.mCsOjC6yhEi8qOruQHKKCiMFtR8UoSF797XKwfSZaOQ6.';
    reviewer_id integer;
    ahmed_id integer;
    sara_id integer;
    nour_id integer;
    karim_id integer;
    project record;
    project_id integer;
    purchase record;
    subscription subscriptions%ROWTYPE;
    issued_key_id integer;
    started_at timestamp;
    open_bounty_id integer;
BEGIN
    IF EXISTS (SELECT FROM users WHERE email = 'admin@apisouq.test') THEN
        RAISE NOTICE 'Demo admin already exists. Skipping seed data.';
        RETURN;
    END IF;

    -- Use database-generated IDs so the application can create its super admin first.
    INSERT INTO users (username, email, password, role, auth_provider, first_name, last_name, created_at)
    VALUES
        ('demo_admin', 'admin@apisouq.test', demo_password, 'ADMIN', 'LOCAL', 'Omar', 'Hassan', seeded_at - interval '120 days'),
        ('demo_ahmed', 'seller@apisouq.test', demo_password, 'USER', 'LOCAL', 'Ahmed', 'Mostafa', seeded_at - interval '100 days'),
        ('demo_sara', 'sara@apisouq.test', demo_password, 'USER', 'LOCAL', 'Sara', 'Khaled', seeded_at - interval '100 days'),
        ('demo_nour', 'buyer@apisouq.test', demo_password, 'USER', 'LOCAL', 'Nour', 'Ibrahim', seeded_at - interval '80 days'),
        ('demo_karim', 'karim@apisouq.test', demo_password, 'USER', 'LOCAL', 'Karim', 'Samir', seeded_at - interval '80 days');

    SELECT id INTO reviewer_id FROM users WHERE username = 'demo_admin';
    SELECT id INTO ahmed_id FROM users WHERE username = 'demo_ahmed';
    SELECT id INTO sara_id FROM users WHERE username = 'demo_sara';
    SELECT id INTO nour_id FROM users WHERE username = 'demo_nour';
    SELECT id INTO karim_id FROM users WHERE username = 'demo_karim';

    INSERT INTO admins (user_id, clearance_level, created_at)
    VALUES (reviewer_id, 'NORMAL_ADMIN', seeded_at - interval '120 days');

    INSERT INTO sellers (user_id, created_at)
    SELECT id, created_at FROM users WHERE id IN (ahmed_id, sara_id);

    -- Seller signups also receive buyer profiles.
    INSERT INTO buyers (user_id, created_at)
    SELECT id, created_at FROM users WHERE id IN (ahmed_id, sara_id, nour_id, karim_id);

    -- Marketplace listings, filters and endpoint documentation.
    FOR project IN
        SELECT * FROM (VALUES
            (ahmed_id, 'demo-weather', 'Weather Forecast', 'PUBLISHED', 'Weather', 'Python', 'FastAPI',
             'Current conditions and daily forecasts for cities worldwide.',
             '/current', 'Current weather', 'city', 'Cairo', '{"temperatureC":27,"conditions":"Clear"}'),
            (ahmed_id, 'demo-currency', 'Currency Converter', 'PUBLISHED', 'Finance', 'Java', 'Spring Boot',
             'Look up exchange rates for a currency pair using ISO currency codes.',
             '/rate', 'Exchange rate', 'pair', 'USD-EGP', '{"base":"USD","quote":"EGP","rate":49.75}'),
            (ahmed_id, 'demo-air', 'Air Quality Index', 'PUBLISHED', 'Weather', 'Python', 'Flask',
             'Check city air quality and the main pollutant behind each reading.',
             '/air', 'Air quality', 'city', 'Alexandria', '{"aqi":63,"pollutant":"PM2.5"}'),
            (sara_id, 'demo-sentiment', 'English Sentiment Analysis', 'PUBLISHED', 'AI', 'Python', 'FastAPI',
             'Classify English reviews as positive, negative or neutral with a confidence score.',
             '/sentiment', 'Classify review', 'text', 'Excellent service', '{"sentiment":"positive","confidence":0.97}'),
            (sara_id, 'demo-postcode', 'Postal Code Lookup', 'PUBLISHED', 'Location', 'JavaScript', 'Express.js',
             'Find the city and governorate for an Egyptian postal code.',
             '/lookup', 'Find city', 'postcode', '11511', '{"city":"Cairo","governorate":"Cairo"}'),
            (sara_id, 'demo-calendar', 'Public Holidays', 'PUBLISHED', 'Utilities', 'Java', 'Spring Boot',
             'Look up the next public holiday by country code.',
             '/next', 'Next holiday', 'country', 'EG', '{"name":"Sinai Liberation Day","month":4,"day":25}'),
            (ahmed_id, 'demo-shipping', 'Parcel Tracking', 'PENDING_REVIEW', 'Logistics', 'Java', 'Spring Boot',
             'Follow a parcel from dispatch through delivery using its tracking number.',
             '/track', 'Track parcel', 'tracking', 'EG1234', '{"status":"In transit","city":"Giza"}'),
            (ahmed_id, 'demo-tax', 'VAT Calculator', 'DRAFT', 'Finance', 'Python', 'Flask',
             'Look up the standard VAT rate for a country.',
             '/vat', 'VAT rate', 'country', 'EG', '{"percent":14}'),
            (sara_id, 'demo-language', 'Language Detector', 'REJECTED', 'AI', 'Python', 'FastAPI',
             'Identify the language of a short message.',
             '/detect', 'Detect language', 'text', 'Bonjour', '{"language":"fr"}')
        ) AS p(owner_id, slug, title, state, category, language, framework,
               description, path, operation, param, example, result)
    LOOP
        INSERT INTO api_projects (
            seller_id, title, slug, short_description, description, state, status,
            hosting_type, external_base_url, gateway_secret, created_at,
            published_at, reviewed_at, reviewed_by, rejection_reason
        ) VALUES (
            project.owner_id, project.title, project.slug, project.description, project.description,
            project.state, project.state, 'EXTERNAL', 'https://' || project.slug || '.example.test',
            gen_random_uuid()::text, seeded_at - interval '75 days',
            CASE WHEN project.state = 'PUBLISHED' THEN seeded_at - interval '60 days' END,
            CASE WHEN project.state IN ('PUBLISHED', 'REJECTED') THEN seeded_at - interval '60 days' END,
            CASE WHEN project.state IN ('PUBLISHED', 'REJECTED') THEN reviewer_id END,
            CASE WHEN project.state = 'REJECTED' THEN 'Document the supported languages and input length limit.' END
        ) RETURNING id INTO project_id;

        INSERT INTO categories (name, type)
        SELECT project.category, 'industry'
        WHERE NOT EXISTS (SELECT FROM categories WHERE name = project.category);

        INSERT INTO frameworks (name, type)
        SELECT project.framework, 'backend'
        WHERE NOT EXISTS (SELECT FROM frameworks WHERE name = project.framework);

        INSERT INTO programming_languages (name) VALUES (project.language) ON CONFLICT (name) DO NOTHING;

        INSERT INTO api_categories (api_id, category_id)
        SELECT project_id, min(id) FROM categories WHERE name = project.category;
        INSERT INTO api_frameworks (api_id, framework_id)
        SELECT project_id, min(id) FROM frameworks WHERE name = project.framework;
        INSERT INTO api_languages (api_id, language_id)
        SELECT project_id, id FROM programming_languages WHERE name = project.language;

        INSERT INTO api_endpoints (
            api_id, http_method, path, normalized_path, name, description,
            io_schema, dummy_input_data, dummy_output, created_at
        ) VALUES (
            project_id, 'GET', project.path, ltrim(project.path, '/'), project.operation, project.description,
            jsonb_build_object(
                'pathParams', '[]'::jsonb, 'headers', '[]'::jsonb,
                'queryParams', jsonb_build_array(jsonb_build_object(
                    'name', project.param, 'type', 'string', 'required', true,
                    'description', 'Example: ' || project.example)),
                'body', '{"type":"NONE"}'::jsonb,
                'responses', '[{"status":200,"description":"OK","headers":[],
                              "body":{"type":"JSON","contentType":"application/json"}}]'::jsonb
            ),
            jsonb_build_object('queryParams', jsonb_build_object(project.param, project.example)),
            jsonb_build_object('200', jsonb_build_object('body', project.result::jsonb)),
            seeded_at - interval '70 days'
        );

        INSERT INTO subscription_plans (api_id, name, price, request_limit, rate_limit_per_minute, duration_days, created_at)
        VALUES
            (project_id, 'Starter', 5.00, 1000, 30, 30, seeded_at - interval '70 days'),
            (project_id, 'Pro', 25.00, 50000, 300, 30, seeded_at - interval '70 days');
    END LOOP;

    -- Each purchase snapshots the plan terms. The demo buyer's weather key is sk_test_key_01.
    FOR purchase IN
        SELECT d.*, p.id AS plan_id, p.api_id, p.price, p.request_limit, p.rate_limit_per_minute, p.duration_days
        FROM (VALUES
            (nour_id,  'demo-weather',   'Pro',     21, 420, 'sk_test_key_01'),
            (nour_id,  'demo-sentiment', 'Starter', 12, 156, 'sk_test_key_02'),
            (nour_id,  'demo-currency',  'Starter', 40, 240, 'sk_test_key_03'),
            (karim_id, 'demo-weather',   'Starter',  8,  72, 'sk_test_key_04'),
            (karim_id, 'demo-currency',  'Pro',     25, 625, 'sk_test_key_05'),
            (karim_id, 'demo-postcode',  'Starter',  5,  40, 'sk_test_key_06')
        ) AS d(buyer_id, slug, plan_name, days_ago, calls, raw_key)
        JOIN api_projects a ON a.slug = d.slug
        JOIN subscription_plans p ON p.api_id = a.id AND p.name = d.plan_name
    LOOP
        started_at := seeded_at - make_interval(days => purchase.days_ago);
        INSERT INTO subscriptions (
            buyer_id, api_id, plan_id, start_date, end_date, requests_used, status,
            request_limit, rate_limit_per_minute, purchased_price, duration_days, created_at
        ) VALUES (
            purchase.buyer_id, purchase.api_id, purchase.plan_id, started_at,
            started_at + make_interval(days => purchase.duration_days), purchase.calls,
            CASE WHEN purchase.days_ago >= purchase.duration_days THEN 'EXPIRED' ELSE 'ACTIVE' END,
            purchase.request_limit, purchase.rate_limit_per_minute, purchase.price, purchase.duration_days, started_at
        ) RETURNING * INTO subscription;

        INSERT INTO api_keys (subscription_id, key_hash, status, created_at)
        VALUES (subscription.id, encode(sha256(convert_to(purchase.raw_key, 'UTF8')), 'hex'),
                subscription.status, started_at)
        RETURNING id INTO issued_key_id;

        -- Mirror the default 10% platform fee without creating real Stripe sessions.
        INSERT INTO payment_transactions (
            buyer_id, subscription_id, amount, platform_fee, seller_amount, external_reference, payment_date, status
        ) VALUES (
            purchase.buyer_id, subscription.id, purchase.price, purchase.price * 0.10, purchase.price * 0.90,
            'demo_payment_' || subscription.id, started_at, 'COMPLETED'
        );

        INSERT INTO api_request_logs (
            buyer_id, subscription_id, api_key_id, api_id, endpoint_id, http_method,
            request_id, status_code, error_type, latency_ms, response_size_bytes, country_code, created_at
        )
        SELECT purchase.buyer_id, subscription.id, issued_key_id, purchase.api_id, e.id, e.http_method,
               'demo-' || subscription.id || '-' || n,
               CASE WHEN n % 23 = 0 THEN 504 ELSE 200 END,
               CASE WHEN n % 23 = 0 THEN 'UPSTREAM_TIMEOUT' END,
               CASE WHEN n % 23 = 0 THEN 5000 ELSE 35 + (n * 17) % 160 END,
               250 + (n * 43) % 2000,
               (ARRAY['EG','EG','SA','AE','DE','GB'])[1 + n % 6],
               started_at + (least(subscription.end_date, seeded_at) - started_at) * n / (purchase.calls + 1)
        FROM generate_series(1, purchase.calls) AS calls(n)
        CROSS JOIN (
            SELECT id, http_method FROM api_endpoints WHERE api_id = purchase.api_id ORDER BY id LIMIT 1
        ) e;
    END LOOP;

    -- Compute totals only for the new sellers. PostgreSQL generates success_rate.
    INSERT INTO api_analytics (
        api_id, total_requests, successful_requests, failed_requests,
        average_latency_ms, total_response_size_bytes
    )
    SELECT l.api_id, count(*), count(*) FILTER (WHERE l.status_code BETWEEN 200 AND 399),
           count(*) FILTER (WHERE l.status_code >= 400), avg(l.latency_ms), sum(l.response_size_bytes)
    FROM api_request_logs l
    JOIN api_projects a ON a.id = l.api_id
    WHERE a.seller_id IN (ahmed_id, sara_id)
    GROUP BY l.api_id;

    UPDATE api_projects a SET total_revenue = totals.revenue
    FROM (
        SELECT s.api_id, sum(t.seller_amount) AS revenue
        FROM subscriptions s JOIN payment_transactions t ON t.subscription_id = s.id
        WHERE s.buyer_id IN (nour_id, karim_id)
        GROUP BY s.api_id
    ) totals
    WHERE a.id = totals.api_id;

    UPDATE sellers s SET total_revenue = (
        SELECT sum(a.total_revenue) FROM api_projects a WHERE a.seller_id = s.user_id
    ) WHERE s.user_id IN (ahmed_id, sara_id);

    -- Buyer requests, a linked submission and tickets for the support queue.
    INSERT INTO bounties (buyer_id, title, requirements, reward_amount, status, created_at)
    VALUES (nour_id, 'English review classifier',
            'Return the sentiment and confidence score for short English product reviews.',
            350.00, 'OPEN', seeded_at - interval '7 days')
    RETURNING id INTO open_bounty_id;

    INSERT INTO bounty_submissions (bounty_id, seller_id, api_id, status, submission_date)
    SELECT open_bounty_id, sara_id, id, 'PENDING', seeded_at - interval '2 days'
    FROM api_projects WHERE slug = 'demo-sentiment';

    INSERT INTO bounties (buyer_id, title, requirements, reward_amount, status)
    VALUES
        (karim_id, 'Delivery estimates', 'Estimate delivery time between two Egyptian postal codes.', 500.00, 'OPEN'),
        (nour_id, 'Invoice reader', 'Extract the date, currency and total from a scanned invoice.', 750.00, 'PENDING');

    INSERT INTO support_tickets (
        user_id, api_id, admin_id, category, subject, message, status, created_at, admin_response, resolved_at
    )
    SELECT nour_id, id, NULL, 'QUESTION', 'Forecast range', 'Can I request a seven-day forecast?',
           'OPEN', seeded_at - interval '6 hours', NULL, NULL
    FROM api_projects WHERE slug = 'demo-weather';

    INSERT INTO support_tickets (
        user_id, api_id, admin_id, category, subject, message, status, created_at, admin_response, resolved_at
    )
    SELECT karim_id, id, reviewer_id, 'BILLING', 'Plan duration', 'How long is the Pro plan valid?',
           'RESOLVED', seeded_at - interval '3 days', 'Your plan runs for 30 days from purchase.', seeded_at - interval '2 days'
    FROM api_projects WHERE slug = 'demo-currency';
END
$seed$;
