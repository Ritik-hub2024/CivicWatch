# CivicWatch

CivicWatch connects a citizen-facing Android app with a web dashboard for local authorities. A resident reports an issue, a crew receives an assignment, and the resident can verify the resolution or reopen the complaint with a reason.

**My contribution** — I worked on the authority dashboard, integrated it with the FastAPI backend, and tested status updates and synchronization. The Android client is part of the wider team project.

[Authority dashboard](backend_pc2/dashboard.html) · [FastAPI routes](backend_pc2/main.py) · [Android client](app/src/main/java/com/civicwatch/app)

## Run the dashboard locally

You can explore the dashboard without an Android device. Use Python 3.12 and a fresh working copy for the demo.

```sh
git clone https://github.com/Ritik-hub2024/CivicWatch.git
cd CivicWatch/backend_pc2
python -m venv .venv
```

Activate the environment with `.\.venv\Scripts\Activate.ps1` in Windows PowerShell or `source .venv/bin/activate` in macOS or Linux shells. Then run the following commands in the same terminal.

```sh
python -m pip install -r requirements.txt
python -m uvicorn main:app --host 127.0.0.1 --port 8000
```

Open the [authority dashboard](http://127.0.0.1:8000/dashboard). The [health check](http://127.0.0.1:8000/api/health) should return `"status": "ok"`. The dashboard loads Leaflet and map tiles from external sources, so the map needs internet access.

## Follow one complaint

1. Find a sample issue by ward, ID, or title. Select it to open its details.
2. Choose **Assign Crew**, then **In Progress**, then **Mark Resolved**. The API sets progress to 30%, 60%, and 100% respectively.
3. Refresh the page and find the same ID. The updated status should persist. The dashboard also polls the API every three seconds.
4. To explore the citizen side, open [the interactive API docs](http://127.0.0.1:8000/docs) and use a sample ID with one of the last two routes below.

| Action | Method and path | Input |
| --- | --- | --- |
| List complaints | `GET /api/complaints` | None |
| Update progress | `PUT /api/complaints/{complaint_id}/status` | Query parameter such as `status=InProgress` |
| Confirm a resolution | `PUT /api/complaints/{complaint_id}/verify` | Complaint ID in the path |
| Reopen an issue | `POST /api/complaints/{complaint_id}/reopen` | JSON body such as `{"reason":"The sample issue is still visible"}` |

## How the pieces connect

- **Web** — [dashboard.html](backend_pc2/dashboard.html) fetches complaints from the same server, filters the list, updates map markers, and supports CSV export.
- **Backend** — [main.py](backend_pc2/main.py) validates incoming data with Pydantic and writes updates to `backend_pc2/complaints_store.json`. When the file is absent, the server starts with sample records.
- **Android** — The [Kotlin app](app/build.gradle.kts) uses Jetpack Compose, targets SDK 37, and supports API 26 or higher. [CivicNetworkConfig](app/src/main/java/com/civicwatch/app/data/network/CivicNetworkConfig.kt) holds the server settings. The loopback address above is for a browser on the same computer as the API.

> [!NOTE]
> Keep the demo local and use fictional records. The API accepts changes without user authentication. Status changes write to the working copy, and resetting demo data replaces the current records. Avoid committing modified complaint data.
