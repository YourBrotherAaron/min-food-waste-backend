# Foodie Planner (backend)

Foodie Planner helps households plan their meals and waste less food. You choose the recipes you like, combine them into a week plan and get one grocery list for everything. Amounts are rounded to what you can buy in a shop.

This is the API. The website is in [min-food-waste-frontend](https://github.com/YourBrotherAaron/min-food-waste-frontend).

## What it does

- **Accounts:** signing up with email verification, signing in, and resetting a forgotten password
- **Taste:** cuisines, diet, allergies and disliked ingredients, used to recommend recipes
- **Recipes:** searching and recommending recipes from [Spoonacular](https://spoonacular.com/food-api), and saving favourites
- **Week plans:** saved with ingredients and steps, in metric or US units

Built with Java 21, Spring Boot 4, PostgreSQL 16 and Flyway.

## Requirements

- Java 21
- Docker, for the database, the local test inbox and the tests
- A Spoonacular API key. The free plan is enough for development.

## Run it locally

1. Start a database and the test inbox:

   ```bash
   docker run -d --name foodieplanner-dev-db -p 127.0.0.1:5432:5432 -e POSTGRES_DB=foodwaste -e POSTGRES_USER=foodie -e POSTGRES_PASSWORD=foodie postgres:16
   docker compose -f docker-compose.dev.yml up -d
   ```

2. Set these environment variables, for example in the run configuration of your IDE:

   | Variable | Example | Needed |
   |---|---|---|
   | `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/foodwaste` | yes |
   | `SPRING_DATASOURCE_USERNAME` | `foodie` | yes |
   | `SPRING_DATASOURCE_PASSWORD` | `foodie` | yes |
   | `JWT_SECRET` | a long random text: `openssl rand -base64 48` | yes |
   | `SPOONACULAR_API_KEY` | your own key | for recipes |
   | `FRONTEND_URL` | `http://localhost:3060` (default) | no |

3. Start the app:

   ```bash
   ./gradlew bootRun
   ```

The API runs on http://localhost:8080. Flyway creates the tables at the first start. Emails are not really sent: read them on http://localhost:8025.

Never commit your keys. A `.env` file is ignored by Git, but only Docker Compose reads it.

## Run the tests

```bash
./gradlew test
```

Docker has to be running, because the tests start their own PostgreSQL. They don't use your Spoonacular key.

## Run it on a server

- [Deployment](docs/deployment_setup.md)
- [Email](docs/email_setup.md)
- [Cloudflare Tunnel](docs/cloudflare_tunnel_setup.md)
