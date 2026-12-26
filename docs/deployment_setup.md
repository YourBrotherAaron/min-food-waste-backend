# Deployment setup

How to put Foodie Planner on a server. Everything runs in Docker:

```
visitor -> Cloudflare -> cloudflared -> nginx (frontend) -> backend -> PostgreSQL
```

The server only makes outgoing connections, so no port has to be opened on the router.

Always update the backend and frontend together, because they depend on each other.

## Before you start

You need:

- a server with Docker, Docker Compose and Git, and a terminal on it (usually over SSH). Put `sudo` in front of the
  `docker` commands if the server asks for it.
- a [Spoonacular](https://spoonacular.com/food-api) API key
- an email provider: do steps 1 and 2 of [Email setup](email_setup.md)
- the domain `foodieplanner.net` in Cloudflare

The server gets the code from the `main` branch, so first merge `dev` into `main` in both repos.

## 1. Get the code

```
mkdir foodieplanner
cd foodieplanner
git clone https://github.com/YourBrotherAaron/min-food-waste-backend.git
git clone https://github.com/YourBrotherAaron/min-food-waste-frontend.git
```

Keep these folder names. Docker uses the name of the backend folder for the place where the database is stored, so
with another name the app starts with an empty database.

All steps below start in this `foodieplanner` folder.

## 2. Fill in the settings

Create a file named `.env` in `min-food-waste-backend`. Never commit it.

```
POSTGRES_USER=foodieplanner
POSTGRES_PASSWORD=
JWT_SECRET=
SPOONACULAR_API_KEY=
MAIL_HOST=smtp.resend.com
MAIL_USERNAME=resend
MAIL_PASSWORD=
```

- `POSTGRES_PASSWORD` and `JWT_SECRET`: run `openssl rand -hex 32` twice and use a different result for each.
- `MAIL_...`: see [Email setup](email_setup.md).

Make the file readable only for you:

```
chmod 600 min-food-waste-backend/.env
```

Choose the database password before the first start. PostgreSQL only reads it when it creates the database, so
changing it here later doesn't change the real password.

## 3. Build

The first command builds the backend with Java 21 in a container, so Java doesn't have to be on the server.

```
cd min-food-waste-backend
docker run --rm -v "$PWD":/app -w /app eclipse-temurin:21-jdk ./gradlew --no-daemon bootJar
docker build -t foodieplanner-backend .
cd ../min-food-waste-frontend
docker build --build-arg NGINX_CONF=nginx.dev.conf -t foodieplanner-frontend .
cd ..
```

Don't leave out `nginx.dev.conf`, even though this is the real server. Cloudflare takes care of https. The default
`nginx.conf` does that itself and needs certificates that aren't there.

## 4. Start

Start the backend first, because it creates the network that the frontend uses:

```
cd min-food-waste-backend
docker compose up -d
cd ../min-food-waste-frontend
docker compose up -d
cd ..
```

After a crash or a restart of the server, the containers start again by themselves.

## 5. Check it on the server

```
docker logs foodieplanner-backend
curl -i http://localhost
curl -i http://localhost/api/users/me
```

- The log has a line with `Started MinFoodWasteBackendApplication`. This can take half a minute.
- The first `curl` answers `200`: the website works.
- The second one answers `401`: nginx reaches the backend, which refuses because you're not logged in.

## 6. Put it online

Follow [Cloudflare Tunnel setup](cloudflare_tunnel_setup.md). After that:

1. Sign up on https://foodieplanner.net and confirm your email address.
2. Request a new password with "forgot password".
3. Search for a recipe.
4. Do the rate limit check at the end of the tunnel guide.

## Install an update

Make a backup first (see below). Then get the new code:

```
git -C min-food-waste-backend pull
git -C min-food-waste-frontend pull
```

Repeat steps 3, 4 and 5. The website is offline for a moment while the containers are replaced. The database stays, and
the backend updates its tables by itself when it starts.

## Back up the database

```
docker exec foodieplanner-postgres sh -c 'pg_dump -U "$POSTGRES_USER" -Fc foodwaste' > foodwaste.dump
```

The file contains names and email addresses. Keep it private, and keep a copy somewhere other than the server.

## Restore a backup

**This replaces everything in the current database.** Also use it to move the data from an old server.

```
docker stop foodieplanner-backend
docker exec foodieplanner-postgres sh -c 'dropdb -U "$POSTGRES_USER" foodwaste && createdb -U "$POSTGRES_USER" foodwaste'
docker exec -i foodieplanner-postgres sh -c 'pg_restore -U "$POSTGRES_USER" --no-owner -d foodwaste' < foodwaste.dump
docker start foodieplanner-backend
```

## When something goes wrong

Look in the log first: `docker logs foodieplanner-backend`, or the same with `foodieplanner-frontend`.

| What you see | Likely cause |
|---|---|
| The backend keeps restarting, with a mail error in the log | the `MAIL_...` settings are wrong, see [Email setup](email_setup.md) |
| `password authentication failed` in the log | `POSTGRES_PASSWORD` was changed after the first start |
| `port is already allocated` or `address already in use` | another program on the server uses port 80 or 8080. In `docker-compose.yml`, change only the middle number, for example `127.0.0.1:3080:80`, and use that port in step 5. The tunnel doesn't use it. |
| `network foodieplanner-network declared as external, but could not be found` | the backend wasn't started first |
| The frontend keeps stopping with a certificate error | it was built without `nginx.dev.conf` |
| `502 Bad Gateway` | the backend isn't running, or is still starting |

Never run `docker compose down -v`: `-v` deletes the database.
