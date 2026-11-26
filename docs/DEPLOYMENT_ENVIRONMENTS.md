# Environment deployment guide (Tomcat + Spring profiles)

This document is a **reference template** for deploying the equipment-rental backend (`tools` WAR) to any server (UAT, production, or another region). It summarizes the approach used for UAT on Digital Ocean and should be repeated for **production** while replacing environment-specific values.

**Related docs**

- [PRODUCTION_SETUP.md](../PRODUCTION_SETUP.md) — Razorpay secrets patterns (still valid for env vars).
- [.env.example](../.env.example) — template of variable names (extend with Zoho / profile-specific URLs as needed).
- [SSH_CERTIFICATES_AND_KEYS.md](SSH_CERTIFICATES_AND_KEYS.md) — SSH **keys** vs **OpenSSH certificates** (CA); not the same as HTTPS/TLS.

---

## 1. Architecture snapshot

| Piece | Role |
|-------|------|
| **Build** | Maven WAR: `target/tools-0.0.1-SNAPSHOT.war` |
| **Runtime** | Java 17, Apache Tomcat 10, deployed as `ROOT.war` (app at `/`) |
| **Config** | `application.properties` (shared) + `application-{profile}.properties` (per env) |
| **Secrets** | Environment variables (never committed); Tomcat loads them via `bin/setenv.sh` |
| **Profile** | `spring.profiles.active=uat` or `prod` |

---

## 2. Build the WAR on your laptop

You **do not** edit `application.properties` or paste secrets for Maven. The WAR is just a package; Spring resolves `${…}` and env vars **when Tomcat starts**.

1. **Java 17** installed (`java -version`).

2. **Profile files inside the WAR**
   - **`application-uat.properties`** and **`application-prod.properties`** are **committed** (placeholders only; real credentials via env on the server). Any dev can run `./mvnw package` and both profile files are packaged.

3. **Build:**
   ```bash
   chmod +x mvnw   # if needed
   ./mvnw clean package -DskipTests
   ```

4. **Output:** `target/tools-0.0.1-SNAPSHOT.war` → upload as Tomcat `ROOT.war`.

**Verify the UAT file is inside the WAR** (Tomcat layout uses `WEB-INF/classes`, not `BOOT-INF`):

```bash
unzip -l tools-0.0.1-SNAPSHOT.war | grep application-uat
unzip -p tools-0.0.1-SNAPSHOT.war WEB-INF/classes/application-uat.properties | head -5
```

If `spring.profiles.active=uat` is set but **`application-uat.properties` is missing** from the WAR, Spring still logs profile `uat` as active but **applies no UAT overrides** — you get defaults from `application.properties` (e.g. database **`tools`** instead of **`uat`**).

---

## 3. Repository layout (config)

| File | Purpose |
|------|---------|
| [src/main/resources/application.properties](../src/main/resources/application.properties) | Defaults; placeholders `${VAR:default}` for DB, mail, Razorpay, MSG91, JWT |
| [application-uat.properties](../src/main/resources/application-uat.properties) | **Committed** — UAT overrides; secrets via env |
| [application-prod.properties](../src/main/resources/application-prod.properties) | **Committed** — prod overrides; secrets via env |
| `*.example` | Optional copies kept in sync for documentation |
| [.gitignore](../.gitignore) | Ignores `application-local.properties` only (local secrets) |

**Important property names**

- Razorpay API URL must be **`razorpay.api-url`** (matches `RazorpayConfig.java`), not `razorpay.url`.
- Mail: app uses **Zoho** SMTP — `spring.mail.host` must be `smtp.zoho.in` (or your Zoho region), not Gmail.

---

## 4. Local pre-deploy checklist

1. **Java / Maven**  
   - Java 17  
   - `./mvnw clean package -DskipTests`

2. **Profile file for the target environment**  
   - **UAT**: `ddl-auto=update` is acceptable to apply schema changes; use **test** Razorpay keys.  
   - **Prod**: prefer `ddl-auto=none` and apply schema changes via reviewed SQL or a migration tool; use **live** Razorpay keys.

3. **Spring Boot + Tomcat + mail**  
   - In some setups, `MailSenderValidatorAutoConfiguration` fails during startup (e.g. SMTP blocked or slow).  
   - **UAT** profile includes:
     - `spring.mail.test-connection=false`
     - `spring.autoconfigure.exclude=org.springframework.boot.mail.autoconfigure.MailSenderValidatorAutoConfiguration`  
   - For **prod**, either keep the same if you see startup failures, or fix SMTP/network so validation succeeds and remove the exclude.

4. **Artifact**  
   - Output: `target/tools-0.0.1-SNAPSHOT.war`  
   - Deploy to Tomcat as `webapps/ROOT.war` if the API is served at `/` (match existing prod layout).

---

## 5. Server prerequisites

- [ ] Java 17 installed (`java -version`)
- [ ] Tomcat 10 installed (document your `CATALINA_HOME` / install path, e.g. `/home/tomact10`)
- [ ] PostgreSQL reachable from the app host (`localhost` or explicit host)
- [ ] Nginx (optional) reverse proxy to Tomcat `8080`
- [ ] Firewall: allow 22 (SSH), 80/443 (HTTP/S), restrict 8080 if only nginx should talk to Tomcat

---

## 6. Secrets: `.env` on the server

Create a file **only on the server** (e.g. `/home/tomact10/.env`), mode `600`, owned by root or the Tomcat user.

**Pattern:** `export NAME=value` (one per line).

| Variable | Purpose |
|----------|---------|
| `DB_USERNAME` | PostgreSQL user |
| `DB_PASSWORD` | PostgreSQL password |
| `MAIL_HOST` | e.g. `smtp.zoho.in` |
| `MAIL_USERNAME` | SMTP login (e.g. sales@…) |
| `MAIL_PASSWORD` | SMTP / app password |
| `MAIL_ADMIN_EMAIL` | `app.mail.adminEmail` (inbound routing in app) |
| `MAIL_SALES_EMAIL` | Reserved for future use (`app.mail.salesEmail`) |
| `MAIL_SUPPORT_EMAIL` | Reserved for future use (`app.mail.supportEmail`) |
| `RAZORPAY_KEY_ID` | Test keys on UAT; live on prod |
| `RAZORPAY_KEY_SECRET` | Same |
| `RAZORPAY_CALLBACK_URL` | Frontend checkout URL for that environment |
| `MSG91_AUTH_KEY` | SMS gateway |
| `JWT_SECRET` | Signing secret for JWT |

**Profile-specific datasource URL**

- If `application-{profile}.properties` sets `spring.datasource.url` explicitly (as UAT does for `…/uat`), you do **not** need `DB_URL` unless you override via env.

Do **not** commit `.env`. Rotate all secrets if the host was ever compromised.

---

## 7. Tomcat: `setenv.sh` (critical)

Tomcat’s `catalina.sh` uses **`/bin/sh`**, not bash. Use POSIX syntax:

**File:** `{tomcat}/bin/setenv.sh`

Canonical example: [deploy/tomcat-setenv.sh.example](../deploy/tomcat-setenv.sh.example).

```sh
#!/bin/sh
. /etc/offleet-backend.env
export CATALINA_OPTS="-Dspring.profiles.active=prod -Dspring.mail.test-connection=false -Xms256m -Xmx512m -XX:+UseG1GC -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=256m -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/opt/tomcat/logs"
```

- Replace `prod` with `uat` on UAT. Use **`.`** to load `.env`, not `source`.
- **`MaxMetaspaceSize` must be at least 256m.** This app sits at ~118 MB metaspace after warmup. `128m` causes `OutOfMemoryError: Metaspace` (seen on prod Nov 2026). That is class metadata, not heap; do not raise `-Xmx` for that error.
- `chmod +x setenv.sh`
- After changing `setenv.sh`, restart **one** Tomcat JVM (`shutdown.sh` / confirm no leftover `java`, then `startup.sh` as the `tomcat` user). Two JVMs on a 4 GB droplet will OOM the box.

---

## 8. Deploy procedure (repeatable)

1. **On the server — backup and stop**
   ```bash
   {tomcat}/bin/shutdown.sh
   # wait until Java/Tomcat is down
   cp {tomcat}/webapps/ROOT.war {tomcat}/webapps/ROOT.war.backup_$(date +%Y%m%d_%H%M%S) 2>/dev/null || true
   ```

2. **Remove exploded app** (avoids stale classes)
   ```bash
   rm -rf {tomcat}/webapps/ROOT
   ```

3. **Ensure only one primary WAR**  
   - Remove stray apps that also boot Spring (e.g. old `uat.war` / `uat/` if they pointed at wrong DB or old config).

4. **From your laptop — upload**
   ```bash
   scp target/tools-0.0.1-SNAPSHOT.war user@HOST:{tomcat}/webapps/ROOT.war
   ```

5. **Start**
   ```bash
   {tomcat}/bin/startup.sh
   ```

6. **Verify**
   ```bash
   tail -f {tomcat}/logs/catalina.out
   ```
   - Look for: `The following 1 profile is active: "uat"` (or `prod`).
   - Look for: `Started ToolsApplication in … seconds`.
   - `curl -s -o /dev/null -w "%{http_code}\n" http://127.0.0.1:8080/` → often **403** if Spring Security blocks `/` without auth (expected).

---

## 9. Nginx + HTTPS (TLS)

**Prerequisites:** DNS **A record** for the API hostname must point at the droplet’s public IP before running Certbot.

1. **HTTP vhost** — each API hostname needs `listen 80;` and `server_name your-api.example.com;` plus `proxy_pass` to Tomcat (`127.0.0.1:8080`). Without `listen 80`, Certbot’s HTTP-01 challenge can fail.

2. **Obtain certificate and enable HTTPS** (example: UAT — already done on `uat-api.offleet.com`):
   ```bash
   nginx -t && systemctl reload nginx
   certbot --nginx -d uat-api.offleet.com --non-interactive --agree-tos --email you@yourdomain.com --redirect
   ```
   - Certbot writes certs under `/etc/letsencrypt/live/<domain>/` and patches the site file.
   - Renewal is handled by the system `certbot` timer/cron (package default).

3. **After any manual nginx edit:** `nginx -t && systemctl reload nginx`

Keep a **separate** `server { }` / site file per hostname (e.g. `uat-api.offleet.com` vs `api.offleet.com` for production).

**Useful checks**

```bash
curl -sI https://uat-api.offleet.com/    # expect 403 from app if / is secured
openssl s_client -connect uat-api.offleet.com:443 -servername uat-api.offleet.com </dev/null 2>/dev/null | openssl x509 -noout -dates
```

---

## 10. Hibernate / database notes

- With `ddl-auto=update`, Hibernate may log **warnings** when it cannot apply FKs (e.g. referenced table has **no primary key**). The app may still start; fix schema with proper PKs and FKs in a controlled migration for production.
- For **prod**, prefer explicit migrations over `update` unless you have a clear rollback plan.

---

## 11. Security hardening checklist (run on every server)

Use this after cloning a snapshot or if you suspect compromise.

| Check | What to look for |
|-------|------------------|
| **systemd** | `ls /etc/systemd/system/*.service` — inspect unknown units; `grep -r base64\|/tmp/\.\|curl.*\|.*sh` in unit files |
| **Cron** | `/etc/crontab`, `/etc/cron.d/*`, `crontab -l` — suspicious entries (e.g. `/.mod`, encoded one-liners) |
| **`/etc/rc.local`** | Should be minimal or empty; remove unknown background jobs |
| **`/etc/profile.d/`** | Only distribution scripts; remove unknown `*.sh` |
| **`/usr/sbin/`** | Binaries with misleading names (e.g. `*.cfg` as ELF) |
| **Listening ports** | `ss -tlnp` — unexpected high ports or non-standard services |
| **Secrets** | Rotate DB, SMTP, Razorpay, JWT, SSH keys if intrusion is possible |

**Legitimate on Digital Ocean:** `vpc-peering.service` + `/var/lib/cloud/scripts/peering.sh` (metadata / VPC routes) — verify content before deleting.

---

## 12. Production-specific differences (summary)

| Topic | UAT | Production |
|-------|-----|------------|
| Profile | `uat` | `prod` |
| `spring.profiles.active` | `-Dspring.profiles.active=uat` | `-Dspring.profiles.active=prod` |
| Razorpay | Test keys | Live keys |
| `spring.jpa.hibernate.ddl-auto` | Often `update` for speed | Prefer `none` + migrations |
| Callback URL | UAT frontend URL | Production frontend URL |
| DB name | e.g. `uat` | e.g. `prod` (align with `application-prod.properties` / `DB_URL`) |

---

## 13. Quick command reference

```bash
# Build
./mvnw clean package -DskipTests

# Deploy (adapt paths)
scp target/tools-0.0.1-SNAPSHOT.war root@SERVER:/path/to/tomcat/webapps/ROOT.war

# Tomcat
/path/to/tomcat/bin/shutdown.sh
rm -rf /path/to/tomcat/webapps/ROOT
/path/to/tomcat/bin/startup.sh
```

---

## 14. Troubleshooting

| Symptom | Likely cause |
|---------|----------------|
| `source: not found` in `setenv.sh` | Use `#!/bin/sh` and `. /path/.env` |
| `OutOfMemoryError: Metaspace` | `MaxMetaspaceSize` too low (128m). Set 256m in `setenv.sh` (see §7). Confirm with `jcmd <pid> VM.metaspace` — used ~118 MB at rest is expected. |
| API hung / pending with two `java` processes | Kill both Tomcats, start one as `tomcat`. `startup.sh` does not stop the previous JVM. |
| `MailSenderValidatorAutoConfiguration` / mail errors at startup | SMTP wrong or blocked; use UAT-style exclude + `test-connection=false`, or fix SMTP |
| Wrong database | Profile not active or wrong `spring.datasource.url` in profile file |
| Two apps fighting | Multiple WARs under `webapps/`; keep only `ROOT.war` unless you intend multiple contexts |

---

*Last updated from the UAT Digital Ocean deployment and incident cleanup (malware persistence removed). Update paths and hostnames when you apply this to production.*
