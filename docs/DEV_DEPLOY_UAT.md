# Developer deployment guide — UAT

Deploy **backend** and **frontend** to the UAT environment. This doc covers application deploy only — not server setup, DNS, TLS, or env-file changes (those are ops/`opsadmin`).

---

## Environment

| Item | Value |
|------|--------|
| **Server IP** | `168.144.26.65` |
| **Frontend URL** | `https://uat.offleet.com` |
| **API URL** | `https://uat-api.offleet.com` |
| **Spring profile** | `uat` (already set on server — do not change during deploy) |
| **Backend path on server** | `/opt/tomcat/webapps/ROOT.war` |
| **Frontend path on server** | `/home/fe-deploy/frontend` |
| **WAR upload staging** | `/home/be-deploy/ROOT.war` |
| **Tomcat scripts** | `/opt/tomcat/bin/startup.sh`, `/opt/tomcat/bin/shutdown.sh` |
| **Tomcat logs** | `/opt/tomcat/logs/catalina.out` |

---

## Prerequisites

1. **SSH key** on your Mac: `~/.ssh/id_ed25519_your_key_name` should be present on the server authorized keys(.ssh/authorized_keys) -- ask ops if missing.
2. **SSH config** (`~/.ssh/config`):

```sshconfig
Host offleet-uat-be
  HostName 168.144.26.65
  User be-deploy
  IdentityFile ~/.ssh/id_ed25519__your_key_name
  IdentitiesOnly yes

Host offleet-uat-fe
  HostName 168.144.26.65
  User fe-deploy
  IdentityFile ~/.ssh/id_ed25519__your_key_name
  IdentitiesOnly yes
```

3. **Local tools**
   - Backend: Java 17, run builds from `equipment-rental`
   - Frontend: Node.js 20+, run builds from `equipment-rental-frontend`

4. **Test access**

```bash
ssh offleet-uat-be 'whoami'
ssh offleet-uat-fe 'whoami'
```

5. **Windows** — use **WSL** for the steps below (same as Mac/Linux). SSH config: `C:\Users\<you>\.ssh\config`. Frontend upload without WSL `rsync`: run the rsync line from a WSL shell in the frontend repo, e.g. `wsl rsync -avz --delete --exclude node_modules ./ offleet-uat-fe:/home/fe-deploy/frontend/`

---

## Backend deploy (UAT)

**Repo:** `equipment-rental`  
**SSH user:** `be-deploy` (`offleet-uat-be`)

### 1. Build WAR locally

```bash
cd ~/equipment-rental
mvn clean package -DskipTests
```

Artifact: `target/tools-0.0.1-SNAPSHOT.war`

### 2. Upload WAR

```bash
scp target/tools-0.0.1-SNAPSHOT.war offleet-uat-be:/home/be-deploy/ROOT.war
```

### 3. Deploy to Tomcat

Backs up the current WAR on the server (timestamped) before replacing it.

```bash
ssh offleet-uat-be 'sudo cp /opt/tomcat/webapps/ROOT.war /opt/tomcat/webapps/ROOT.war.backup_$(date +%Y%m%d_%H%M%S) 2>/dev/null || true; sudo -u tomcat /opt/tomcat/bin/shutdown.sh || true; sleep 5; sudo rm -rf /opt/tomcat/webapps/ROOT; sudo cp ~/ROOT.war /opt/tomcat/webapps/ROOT.war; sudo chown tomcat:tomcat /opt/tomcat/webapps/ROOT.war; sudo -u tomcat /opt/tomcat/bin/startup.sh'
```

#### 3.1 If already on the server

```bash
sudo cp /opt/tomcat/webapps/ROOT.war /opt/tomcat/webapps/ROOT.war.backup_$(date +%Y%m%d_%H%M%S) 2>/dev/null || true
sudo -u tomcat /opt/tomcat/bin/shutdown.sh || true
sleep 5
sudo rm -rf /opt/tomcat/webapps/ROOT
sudo cp /home/be-deploy/ROOT.war /opt/tomcat/webapps/ROOT.war
sudo chown tomcat:tomcat /opt/tomcat/webapps/ROOT.war
sudo -u tomcat /opt/tomcat/bin/startup.sh
Wait ~15–30 seconds for Spring to start.
```

**Rollback (if needed):** pick a backup on the server, then redeploy that file as `ROOT.war` using the same stop → copy → start steps.

### 4. Verify

```bash
ssh offleet-uat-be 'curl -s -o /dev/null -w "%{http_code}\n" "http://127.0.0.1:8080/category/all?start=0&size=1"'
```

Expect: `200`

Public check:

```bash
curl -i "https://uat-api.offleet.com/category/all?start=0&size=1" | head -5
```

### 5. Logs (if deploy fails)

```bash
ssh offleet-uat-be 'sudo tail -n 80 /opt/tomcat/logs/catalina.out'
```

Look for: `The following 1 profile is active: "uat"`

---

## Frontend deploy (UAT)

**Repo:** `equipment-rental-frontend`  
**SSH user:** `fe-deploy` (`offleet-uat-fe`)

### 1. Set API URL before build

Edit `src/app/helper/constant.js` — **only this line** should be active for UAT:

```javascript
export const API_DOMAIN = "https://uat-api.offleet.com"
```

Comment out `localhost` and prod URLs. Rebuild every time you change this file.

### 2. Build locally

```bash
cd ~/equipment-rental-frontend
npm ci
npm run build
```

### 3. Upload to server

```bash
rsync -avz --delete --exclude node_modules ./ offleet-uat-fe:/home/fe-deploy/frontend/
```

### 4. Install prod deps and restart

```bash
ssh offleet-uat-fe 'cd ~/frontend && npm ci --omit=dev && pm2 restart frontend'
```

If PM2 has no process yet:

```bash
ssh offleet-uat-fe 'cd ~/frontend && npm ci --omit=dev && pm2 start "npm run start -- -p 3000" --name frontend && pm2 save'
```

### 5. Verify

```bash
curl -I https://uat.offleet.com
```

In the browser: open DevTools → Network → confirm API calls go to `uat-api.offleet.com`.

### 6. Logs (if deploy fails)

```bash
ssh offleet-uat-fe 'pm2 logs frontend --lines 50 --nostream'
```

---

## Quick reference

| Action | Command |
|--------|---------|
| BE build | `cd ~/equipment-rental && mvn clean package -DskipTests` |
| BE upload | `scp target/tools-0.0.1-SNAPSHOT.war offleet-uat-be:/home/be-deploy/ROOT.war` |
| FE build | `cd ~/equipment-rental-frontend && npm ci && npm run build` |
| FE upload | `rsync -avz --delete --exclude node_modules ./ offleet-uat-fe:/home/fe-deploy/frontend/` |

---

## Tomcat JVM memory

Keep the same heap/metaspace flags as prod (`MaxMetaspaceSize=256m`). See [deploy/tomcat-setenv.sh.example](../deploy/tomcat-setenv.sh.example) (`spring.profiles.active=uat`).

## Do not change (contact ops)

- `/etc/offleet-backend.env`
- `/opt/tomcat/bin/setenv.sh` except memory flags when applying the Metaspace fix
- Nginx / Certbot / firewall
- PostgreSQL data or credentials
- DNS records

---

## Troubleshooting

| Symptom | Check |
|---------|--------|
| API `502` / connection refused | Tomcat not up — BE deploy step 3 + logs |
| `OutOfMemoryError: Metaspace` | `MaxMetaspaceSize=256m` in `setenv.sh`; one Tomcat JVM only |
| Site `502` | FE not on port 3000 — `ssh offleet-uat-fe 'pm2 ls'` |
| FE calls wrong API | Rebuild FE with correct `API_DOMAIN` |
| `Permission denied (publickey)` | SSH key not in `authorized_keys` — ask ops |
| API `200` locally, fails in browser | CORS / wrong API URL in FE build |
