# Cloudflare Tunnel setup

The tunnel connects the server to Cloudflare. A small program on the server, `cloudflared`, opens the connection from
the inside, so no port has to be opened on the router and your home address stays hidden.

First do steps 1 to 5 of [Deployment setup](deployment_setup.md). The website has to work on the server itself.

`cloudflared` is already in the `docker-compose.yml` of the frontend repo. It is off until you start it in step 2.

The menu names below are from the Cloudflare dashboard in December 2026.

## 1. Create the tunnel

1. Open the [Cloudflare dashboard](https://dash.cloudflare.com) and go to **Networking > Tunnels**.
2. Select **Create Tunnel**, name it `foodieplanner` and select **Create Tunnel** again.
3. Cloudflare shows a command to install `cloudflared`. Don't run it. Only copy the token from it: the long text that
   starts with `eyJ`.

The token works like a password. Anyone who has it can run your tunnel.

## 2. Start the tunnel on the server

Create a file named `.env` in `min-food-waste-frontend`. Never commit it.

```
TUNNEL_TOKEN=eyJ...
```

Then, in the `min-food-waste-frontend` folder:

```
chmod 600 .env
docker compose --profile tunnel up -d
docker logs foodieplanner-cloudflared
```

The log shows `Registered tunnel connection` a few times, and the dashboard shows the tunnel as **Healthy**.

## 3. Connect the domain

1. In the dashboard, open the domain `foodieplanner.net` and go to **DNS > Records**. Delete the old A, AAAA or CNAME
   record named `foodieplanner.net`, if there is one. It points to the old server. **Keep the MX and TXT records**:
   they are for email.
2. Go back to **Networking > Tunnels** and select the tunnel.
3. Under **Routes**, select **Add route** and then **Published application**.
4. Leave the subdomain empty and choose `foodieplanner.net`.
5. Enter `http://foodieplanner-frontend:80` as the **Service URL**. Use `http`, not `https`: this part stays inside the
   server.
6. Select **Add route**. Cloudflare adds the DNS record itself.

## 4. Always use https

1. Go to **SSL/TLS > Overview** and check that the encryption mode is not **Off**.
2. Go to **SSL/TLS > Edge Certificates** and turn on **Always Use HTTPS**.

Don't skip this: our nginx doesn't redirect to https itself.

## 5. Send www to the main address

1. In **DNS > Records**, delete the old record named `www`, if there is one. Add an A record named `www` with the
   address `192.0.2.1` and the proxy turned on. That address doesn't exist: Cloudflare answers before it is used.
2. Go to **Rules**, select **Create rule > Redirect Rule** and choose the template **Redirect from WWW to root**.
3. Select **Deploy**.

## 6. Check it

- https://foodieplanner.net opens the website.
- http://foodieplanner.net goes to https.
- https://www.foodieplanner.net goes to https://foodieplanner.net.

Then check that every visitor has their own rate limit:

1. On your computer, log in with a wrong password four times in a row. The fourth time you see "Too many
   attempts".
2. On your phone, **with wifi off**, log in with the right password. That has to work.

If the phone is blocked too, all visitors share one limit. See the table below.

If the old server had ports 80 and 443 opened on the router, close them now.

## When something goes wrong

Look in the log first: `docker logs foodieplanner-cloudflared`.

| What you see | Likely cause |
|---|---|
| `requires the ID or name of the tunnel` in the log | `TUNNEL_TOKEN` is empty, or `.env` is not in the frontend folder |
| `Provided Tunnel token is not valid` in the log | the token wasn't copied completely |
| The tunnel stays down, with `failed to dial` or `i/o timeout` in the log | the network blocks outgoing traffic on port 7844 |
| Cloudflare says a DNS record already exists | the old record from step 3 is still there |
| `502` from Cloudflare | the frontend isn't running, or the Service URL is wrong |
| "Too many redirects" | the frontend was built without `nginx.dev.conf` |
| All visitors share one rate limit | `cloudflared` doesn't have the address `10.77.0.10`. It has to be the same in `docker-compose.yml` and `nginx.dev.conf`, and `cloudflared` has to be started with the command from step 2. |

## Good to know

- **Stop the website for visitors:** `docker stop foodieplanner-cloudflared`. To go online again, use `docker start`.
- **The token leaked:** open the tunnel in the dashboard and select **Rotate token**, with **Also disconnect existing
  replicas** turned on. Put the new token in `.env` and run the command from step 2 again.
- **Update `cloudflared`:** change the version in the frontend's `docker-compose.yml` and run the command from step 2
  again.
