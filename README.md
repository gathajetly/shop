# Kiln & Cord: e-commerce app

Spring Boot 3 + React (Vite) + MySQL 8, with Docker, Playwright and GitHub Actions.

## Run it
    docker compose up --build        # shop at http://localhost:3000, API at :8080/api/products

## Tests
    cd backend && mvn verify         # API + database tests (needs Docker for Testcontainers)
    cd e2e && npm install && npx playwright install chromium
    npx playwright test              # UI page tests + API tests against the running stack
    npx playwright show-report

## CI/CD (.github/workflows/ci.yml)
backend tests, frontend build, Playwright e2e on the docker stack, then images pushed to GHCR on main.

## Ideas to extend
User accounts + JWT, payment (Stripe test mode), Flyway migrations, Prometheus metrics, k6 load tests.
