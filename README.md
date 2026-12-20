# API Souq

API Souq is a marketplace where developers publish APIs and other developers subscribe to use them. Buyers can compare plans and call APIs through a shared gateway. If an API they need is missing, they can post a bounty and review submissions from sellers.

## How it works

1. **Sellers** create a project, connect their API, document endpoints, and set prices, rate limits, and quotas for each plan.
2. **Admins** review projects before publication. They also manage users and respond to support tickets.
3. **Buyers** browse the marketplace, inspect example requests and responses, and subscribe to a free or paid plan. Stripe handles paid checkout and seller onboarding.
4. **Subscribers** reveal their API key under **Profile → Subscriptions**. The key is shown only once, so save it when you reveal it.
5. **Sellers** use request logs and analytics to track traffic, response times, and errors.

## Calling an API

Send the subscription key in the `X-API-Key` header. For example, if a published project has the slug `weather` and a `GET /forecast` endpoint, set `API_KEY` in your shell and run

```bash
curl -H "X-API-Key: $API_KEY" \
  "http://localhost:8080/api/gateway/weather/forecast?city=Cairo"
```

The gateway checks the key, subscription, endpoint, rate limit, and remaining quota before forwarding the request to the seller's API. Only successful responses (HTTP 2xx) count toward the quota.

## Run locally

Install JDK 21, Node.js 22.12 or later in the 22.x series, and npm. Start PostgreSQL and Redis, then create an empty PostgreSQL database for local development.

### 1. Configure the backend

From the repository root, copy the [environment template](backend/.env.example) if you do not already have a local configuration.

```bash
cp -n backend/.env.example backend/.env
```

Edit `backend/.env` and keep it out of version control.

| Variables | What to set |
| --- | --- |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Your PostgreSQL connection, for example `jdbc:postgresql://localhost:5432/api_souq`, and database credentials. |
| `ADMIN_EMAIL`, `ADMIN_USERNAME`, `ADMIN_PASSWORD` | Credentials for the initial super admin. Use a local-only password because the current setup prints it to the console when creating the account. |
| `JWT_SECRET_KEY`, `GATEWAY_ENCRYPTION_KEY` | Run `openssl rand -base64 32` twice and use a different result for each key. |
| `REDIS_HOST`, `REDIS_PORT` | Defaults are `localhost` and `6379`. |
| `STRIPE_SECRET_KEY`, `STRIPE_WEBHOOK_SECRET` | For paid checkout, use Stripe test credentials and forward webhook events to `http://localhost:8080/api/v1/webhooks/stripe`. |

### 2. Start the Spring Boot backend

```bash
cd backend
./mvnw spring-boot:run
```

The backend listens on `http://localhost:8080`. Flyway applies the [database migrations](backend/src/main/resources/db/migration) on startup. The demo listings use placeholder domains ending in `.example.test`. You can browse them, but you'll need a project connected to a reachable API to try the gateway.

### 3. Start the Angular frontend

In a second terminal, start from the repository root.

```bash
cd frontend
npm ci
npm start
```

Open the [local marketplace](http://localhost:4200/marketplace) to explore listings, endpoints, and plans.

## Project structure

| Directory | Contents |
| --- | --- |
| [frontend/src/app](frontend/src/app) | Angular 20 application with TypeScript, Tailwind CSS, and Chart.js. |
| [backend/src/main/java/com/apisouq/backend](backend/src/main/java/com/apisouq/backend) | Spring Boot application with Spring Security, JWT authentication, and Spring Data JPA. Redis supports API key caching, rate limits, and quotas. |
| [backend/src/test](backend/src/test) | Backend unit and integration tests. |

## License

API Souq is released under the [MIT License](LICENSE).
