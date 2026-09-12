# CivicWatch Authority Backend & Cross-System Sync Guide

This directory contains the FastAPI backend and connection bridge that synchronizes the **CivicWatch Android Application** with the **Authority Web Dashboard** across different computers/networks.

---

## Architecture Overview

```
 [ Android Phone / PC 1 ]                  [ PC 2 (Backend & Dashboard) ]
   CivicWatch App                           FastAPI Server (Port 8000)
        │                                                ▲
        │ HTTPS POST/GET                                 │ Localhost
        ▼                                                ▼
  [ ngrok Tunnel ] ──────────────────────────► Authority Web Dashboard
 (https://xxxx.ngrok-free.app)
```

---

## Quick Start on PC 2 (The Server System)

### Step 1: Install Python Dependencies
Open PowerShell or Terminal on PC 2 in this folder:
```bash
pip install -r requirements.txt
```

### Step 2: Start the FastAPI Server
```bash
python main.py
```
*The server will start listening at `http://localhost:8000` (or `http://0.0.0.0:8000`).*
You can verify it by opening `http://localhost:8000/docs` or `http://localhost:8000/api/health` in your browser.

### Step 3: Expose via ngrok
Open a **new terminal window** on PC 2 and run:
```bash
ngrok http 8000
```

ngrok will display an HTTPS Forwarding URL, for example:
```
Forwarding                    https://a1b2-c3d4.ngrok-free.app -> http://localhost:8000
```
> 💡 **Copy this `https://...ngrok-free.app` URL.**

---

## Connect from the Android App (Phone / PC 1)

1. Open the **CivicWatch** app on your phone.
2. Tap the bottom navigation item: **Profile**.
3. Under **Settings**, tap **Authority Sync Server**.
4. In the dialog:
   - Toggle **Enable Remote Sync** to **ON**.
   - Paste your ngrok HTTPS URL in the **ngrok HTTPS Base URL** field (e.g. `https://a1b2-c3d4.ngrok-free.app`).
   - Tap **Test Ping**. You should see:
     `✓ Reachable! CivicWatch Authority Backend is online and accessible`.
   - Tap **Save**.

That's it! Every report filed on the phone will now immediately sync to the PC 2 backend and authority dashboard!

---

## Connecting the Authority Web Dashboard on PC 2

In your Authority Web Dashboard HTML or JavaScript, set your API base URL to:
```javascript
const API_BASE_URL = "http://localhost:8000/api";
```

### Dashboard Fetch Endpoints:
- `GET /api/complaints` - Fetch list of all civic complaints submitted by citizens.
- `PUT /api/complaints/{id}/verify` - Mark complaint as verified.
- `POST /api/complaints/{id}/reopen` - Flag complaint as reopened with a dispute reason.
- `GET /api/health` - Check backend service health status.
