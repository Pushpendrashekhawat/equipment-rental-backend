# Developer deployment guide — Production

Deploy **backend** and **frontend** to production. Application deploy only — server setup, secrets, DNS, and TLS are ops/`opsadmin`.

**Deploy to prod only when changes are tested on UAT.**

---

## Environment

| Item | Value |
|------|--------|
| **Server IP** | `68.183.91.218` |
| **Frontend URL** | `https://offleet.com` |
| **API URL** | `https://api.offleet.com` |
| **Spring profile** | `prod` (already set on server — do not change during deploy) |
| **Backend path on server** | `/opt/tomcat/webapps/ROOT.war` |
| **Frontend path on server** | `/home/fe-deploy/frontend` |
| **WAR upload staging** | `/home/be-deploy/ROOT.war` |
| **Tomcat scripts** | `/opt/tomcat/bin/startup.sh`, `/opt/tomcat/bin/shutdown.sh` |
| **Tomcat logs** | `/opt/tomcat/logs/catalina.out` |

---

## Prerequisites

1. **SSH key** on your Mac: should be present on the server authorized keys(.ssh/authorized_keys) -- ask ops if missing.
2. **SSH config** (`~/.ssh/config`):

```sshconfig
Host offleet-prod-be
  HostName 68.183.91.218
  User be-deploy
  IdentityFile ~/.ssh/id_ed25519_your_key_name
  IdentitiesOnly yes

Host offleet-prod-fe
  HostName 68.183.91.218
  User fe-deploy
  IdentityFile ~/.ssh/id_ed25519_your_key_name
  IdentitiesOnly yes
```

3. **Local tools**
   - Backend: Java 17, `equipment-rental`
   - Frontend: Node.js 20+, `equipment-rental-frontend`

4. **Test access**

```bash
ssh offleet-prod-be 'whoami'
ssh offleet-prod-fe 'whoami'
```

5. **Windows** — use **WSL** for the steps below (same as Mac/Linux). SSH config: `C:\Users\<you>\.ssh\config`. Frontend upload without WSL `rsync`: run the rsync line from a WSL shell in the frontend repo, e.g. `wsl rsync -avz --delete --exclude node_modules ./ offleet-prod-fe:/home/fe-deploy/frontend/`

If deploy commands fail with `sudo` errors, contact ops — prod may use tighter sudo rules than UAT.

---

## Pre-deploy checklist

- [ ] Change tested on **UAT** (`https://uat.offleet.com` / `https://uat-api.offleet.com`)
- [ ] No debug logging or test-only code left in the branch
- [ ] Frontend built with **`https://api.offleet.com`** (not UAT or localhost)
- [ ] Coordinate with team if another prod deploy is in progress

---

## Backend deploy (Production)

**Repo:** `equipment-rental`  
**SSH user:** `be-deploy` (`offleet-prod-be`)

### 1. Build WAR locally

```bash
cd ~/equipment-rental
mvn clean package -DskipTests
```

Artifact: `target/tools-0.0.1-SNAPSHOT.war`

### 2. Upload WAR

```bash
scp target/tools-0.0.1-SNAPSHOT.war offleet-prod-be:/home/be-deploy/ROOT.war
```

### 3. Deploy to Tomcat

Backs up the current WAR on the server (timestamped) before replacing it.

```bash
ssh offleet-prod-be 'sudo cp /opt/tomcat/webapps/ROOT.war /opt/tomcat/webapps/ROOT.war.backup_$(date +%Y%m%d_%H%M%S) 2>/dev/null || true; sudo -u tomcat /opt/tomcat/bin/shutdown.sh || true; sleep 5; sudo rm -rf /opt/tomcat/webapps/ROOT; sudo cp ~/ROOT.war /opt/tomcat/webapps/ROOT.war; sudo chown tomcat:tomcat /opt/tomcat/webapps/ROOT.war; sudo -u tomcat /opt/tomcat/bin/startup.sh'
```

Wait ~15–30 seconds for Spring to start.

**Rollback (if needed):** pick a backup on the server, then redeploy that file as `ROOT.war` using the same stop → copy → start steps.

### 4. Verify

```bash
ssh offleet-prod-be 'curl -s -o /dev/null -w "%{http_code}\n" "http://127.0.0.1:8080/category/all?start=0&size=1"'
```

Expect: `200`

Public check:

```bash
curl -i "https://api.offleet.com/category/all?start=0&size=1" | head -5
```

### 5. Logs (if deploy fails)

```bash
ssh offleet-prod-be 'sudo tail -n 80 /opt/tomcat/logs/catalina.out'
```

Look for: `The following 1 profile is active: "prod"`

---

## Frontend deploy (Production)

**Repo:** `equipment-rental-frontend`  
**SSH user:** `fe-deploy` (`offleet-prod-fe`)

### 1. Set API URL before build

Edit `src/app/helper/constant.js` — **only this line** should be active for prod:

```javascript
export const API_DOMAIN = "https://api.offleet.com"
```

Comment out UAT and localhost. **Rebuild required** after any change.

### 2. Build locally

```bash
cd ~/equipment-rental-frontend
npm ci
npm run build
```

### 3. Upload to server

```bash
rsync -avz --delete --exclude node_modules ./ offleet-prod-fe:/home/fe-deploy/frontend/
```

### 4. Install prod deps and restart

```bash
ssh offleet-prod-fe 'cd ~/frontend && npm ci --omit=dev && pm2 restart frontend'
```

If PM2 has no process yet:

```bash
ssh offleet-prod-fe 'cd ~/frontend && npm ci --omit=dev && pm2 start "npm run start -- -p 3000" --name frontend && pm2 save'
```

### 5. Verify

```bash
curl -I https://offleet.com
```

In the browser: login smoke test; Network tab must show `api.offleet.com` only.

### 6. Logs (if deploy fails)

```bash
ssh offleet-prod-fe 'pm2 logs frontend --lines 50 --nostream'
```

---

## Quick reference

| Action | Command |
|--------|---------|
| BE build | `cd ~/equipment-rental && mvn clean package -DskipTests` |
| BE upload | `scp target/tools-0.0.1-SNAPSHOT.war offleet-prod-be:/home/be-deploy/ROOT.war` |
| FE build | `cd ~/equipment-rental-frontend && npm ci && npm run build` |
| FE upload | `rsync -avz --delete --exclude node_modules ./ offleet-prod-fe:/home/fe-deploy/frontend/` |

---

## Tomcat JVM memory (ops)

Prod OOM (Nov 2026) was **`OutOfMemoryError: Metaspace`**, not heap. `jcmd <pid> VM.metaspace` showed ~118 MB used against `MaxMetaspaceSize=128m`.

Required flags (see [deploy/tomcat-setenv.sh.example](../deploy/tomcat-setenv.sh.example)):

`-Xms256m -Xmx512m -XX:+UseG1GC -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=256m`

Apply on the server, then restart a **single** JVM as `tomcat`. Do not run `startup.sh` while another Bootstrap process is still alive.

## Do not change (contact ops)

- `/etc/offleet-backend.env` (DB, JWT, Razorpay **live** keys, mail)
- Nginx / Certbot / firewall
- PostgreSQL
- DNS records
- `/opt/tomcat/bin/setenv.sh` secrets/profile wiring — **except** the memory flags above when ops is applying the Metaspace fix

---

## Troubleshooting

| Symptom | Check |
|---------|--------|
| API `502` | Tomcat down — BE deploy step 3 + `catalina.out` |
| `OutOfMemoryError: Metaspace` | Raise `MaxMetaspaceSize` to 256m in `setenv.sh` (see JVM memory section). Kill duplicate `java` processes before restart. |
| Site `502` | `ssh offleet-prod-fe 'pm2 ls'` — frontend on port 3000 |
| FE hits UAT API | Wrong `API_DOMAIN` — rebuild with prod URL |
| Payments wrong env | Backend env / Razorpay keys — **ops only** |
| `sudo` denied on prod | Contact ops; use approved deploy path |

---

## UAT vs Prod

| | UAT | Prod |
|---|-----|------|
| API in FE build | `https://uat-api.offleet.com` | `https://api.offleet.com` |
| SSH BE host | `offleet-uat-be` | `offleet-prod-be` |
| SSH FE host | `offleet-uat-fe` | `offleet-prod-fe` |
| Guide | [DEV_DEPLOY_UAT.md](DEV_DEPLOY_UAT.md) | this doc |
