# Email setup

Foodie Planner sends an email when someone signs up, changes their email address or forgets their password. The app
uses plain SMTP, so switching to another provider only means changing settings.

## On your own computer

Emails go to a test inbox (Mailpit). Nothing is really delivered, so you can use any address.

```
docker compose -f docker-compose.dev.yml up -d
```

Read the emails at http://localhost:8025.

## On the server

### 1. Create an account at an email provider

Any provider with SMTP works. The steps below use [Resend](https://resend.com). Create the account yourself and add
the domain `foodieplanner.net`.

### 2. Add the DNS records

The provider shows a few records for the domain. Copy them to Cloudflare, under DNS > Records, and set them to
"DNS only". They prove that the emails really come from you. Without them, most emails end up in spam.

- Keep the MX records that are already there: they forward incoming email.
- A name can only have one SPF record (a TXT record that starts with `v=spf1`). If the provider asks for one on
  exactly the same name as the existing one, combine the two instead of adding a second.
- Also add a DMARC record if there is none: a TXT record named `_dmarc` with the value `v=DMARC1; p=none`.

Wait until the provider shows the domain as verified.

### 3. Fill in the settings

Put these in the `.env` file next to `docker-compose.yml` on the server. Never commit that file.

| Setting | Value for Resend |
|---|---|
| `MAIL_HOST` | `smtp.resend.com` |
| `MAIL_USERNAME` | `resend` |
| `MAIL_PASSWORD` | an API key from Resend that can only send email |

`docker-compose.yml` passes these three on to the app. The other settings have defaults. To change one, add it under
`environment` in `docker-compose.yml` as well:

| Setting | Default |
|---|---|
| `MAIL_PORT` | `587` |
| `MAIL_FROM` | `noreply@foodieplanner.net` |
| `FRONTEND_URL` | `https://foodieplanner.net` (the links in the emails start with this, no slash at the end) |

### 4. Start the app and sign up once

The app logs in to the mail server when it starts. If a setting is wrong, it stops with a mail error in the log.

## When something goes wrong

| What you see | Likely cause |
|---|---|
| The app stops with `AuthenticationFailedException` | `MAIL_USERNAME` or `MAIL_PASSWORD` is wrong |
| The app stops with a connection error | `MAIL_HOST` or `MAIL_PORT` is wrong, or the network blocks outgoing email |
| Emails end up in spam | the DNS records are missing or not verified yet |
| No email, and `Email could not be sent` in the log | the mail server was unreachable or refused the email; the provider's own log says more |

## Good to know

- Accounts from before email verification have to confirm their address once. After logging in with the right
  password they get a link. Their recipes and week plans stay.
- An address gets at most one email per minute (`app.email.cooldown`), apart from the notice that an email address
  was changed.
