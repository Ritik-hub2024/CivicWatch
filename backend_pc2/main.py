"""
CivicWatch Authority Backend Server (for PC 2)
FastAPI REST API connected to Authority Dashboard and Citizen Android App.
Includes permanent disk persistence to ensure all complaints submitted from
the Android phone survive server restarts, crashes, and system reboots.
"""

import sys
# Ensure Windows console handles UTF-8 safely
if sys.platform == "win32":
    try:
        if hasattr(sys.stdout, "reconfigure"):
            sys.stdout.reconfigure(encoding="utf-8")
        if hasattr(sys.stderr, "reconfigure"):
            sys.stderr.reconfigure(encoding="utf-8")
    except Exception:
        pass

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import HTMLResponse, FileResponse
from pydantic import BaseModel, Field, ConfigDict
from typing import List, Optional, Any
from datetime import datetime
import os
import json
import uvicorn

app = FastAPI(
    title="CivicWatch Authority & Citizen API",
    description="Real-time synchronization bridge between CivicWatch Android App and Authority Dashboard with persistent storage",
    version="2.1.0"
)

# Enable CORS for the Authority Web Dashboard running on any port/domain
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Persistent storage file path on PC2
DATA_FILE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "complaints_store.json")

# Data Models
class ComplaintModel(BaseModel):
    model_config = ConfigDict(extra="allow")

    id: str
    title: str
    category: str
    description: str = ""
    severity: str = "Medium"
    priority: str = "Medium"
    status: str = "Submitted"
    ward: str = "Ward K-West"
    locality: str = "Andheri West, Mumbai"
    latitude: float = 19.0760
    longitude: float = 72.8777
    createdAt: str = Field(default_factory=lambda: datetime.utcnow().isoformat())
    slaDays: int = 3
    aiConfidence: Any = 0.92
    aiTransparencyReason: str = "Verified by Gemini Vision & Municipal Hazard Rules"
    aiDetectionLabels: List[str] = []
    photoUris: List[str] = []
    upvotes: int = 1
    progressPercent: int = 10
    estimatedCompletion: str = "In 48-72 hours"
    subcategory: Optional[str] = None
    address: Optional[str] = None
    citizenEmail: Optional[str] = None

class ReopenRequest(BaseModel):
    reason: str

# Default initial seed data
DEFAULT_SEED_COMPLAINTS: List[dict] = [
    {
        "id": "CW-2026-0089",
        "title": "Major deep road crater near SV Road metro pillar",
        "category": "Roads & Footpaths",
        "description": "Hazardous crater approx 1.2m wide causing severe vehicular swerving.",
        "severity": "High",
        "priority": "High",
        "status": "InProgress",
        "ward": "Ward K-West",
        "locality": "SV Road, Andheri West",
        "latitude": 19.1197,
        "longitude": 72.8468,
        "createdAt": "2026-09-10T09:30:00Z",
        "slaDays": 2,
        "aiConfidence": 0.96,
        "aiTransparencyReason": "High traffic arterial road with critical depth measurement",
        "aiDetectionLabels": ["Pothole", "Asphalt Damage", "Traffic Hazard"],
        "photoUris": [],
        "progressPercent": 60,
        "estimatedCompletion": "Today by 18:00"
    },
    {
        "id": "CW-2026-0090",
        "title": "Exposed high-voltage conduit on pedestrian walkway",
        "category": "Electricity & Lighting",
        "description": "Live electrical wiring exposed after monsoon shower near school entrance.",
        "severity": "Critical",
        "priority": "Emergency",
        "status": "Assigned",
        "ward": "Ward G-South",
        "locality": "Worli Sea Face",
        "latitude": 19.0080,
        "longitude": 72.8150,
        "createdAt": "2026-09-11T08:15:00Z",
        "slaDays": 1,
        "aiConfidence": 0.98,
        "aiTransparencyReason": "Life safety hazard near pedestrian transit zone",
        "aiDetectionLabels": ["Exposed Wire", "Electrical Hazard"],
        "photoUris": [],
        "progressPercent": 30,
        "estimatedCompletion": "Within 4 hours"
    },
    {
        "id": "CW-2026-0091",
        "title": "Unsegregated solid waste overflow at community bin",
        "category": "Sanitation & Garbage",
        "description": "Bin overflowing onto roadway for over 48 hours creating health hazard.",
        "severity": "Medium",
        "priority": "Medium",
        "status": "Submitted",
        "ward": "Ward H-East",
        "locality": "Santacruz East",
        "latitude": 19.0833,
        "longitude": 72.8417,
        "createdAt": "2026-09-11T14:20:00Z",
        "slaDays": 3,
        "aiConfidence": 0.91,
        "aiTransparencyReason": "Standard municipal solid waste clearance schedule breach",
        "aiDetectionLabels": ["Overflowing Garbage", "Sanitation Breach"],
        "photoUris": [],
        "progressPercent": 15,
        "estimatedCompletion": "Tomorrow morning"
    }
]

def save_complaints_to_disk():
    """Atomically write all complaints to the complaints_store.json file."""
    try:
        data = [c.model_dump(mode="json") for c in complaints_db]
        temp_file = DATA_FILE + ".tmp"
        with open(temp_file, "w", encoding="utf-8") as f:
            json.dump(data, f, indent=2, ensure_ascii=False)
        if os.path.exists(DATA_FILE):
            os.replace(temp_file, DATA_FILE)
        else:
            os.rename(temp_file, DATA_FILE)
        print(f"[STORE] Successfully persisted {len(complaints_db)} complaints to {DATA_FILE}")
    except Exception as e:
        print(f"[ERROR] Error persisting complaints to disk: {e}")

def load_complaints_from_disk() -> List[ComplaintModel]:
    """Load complaints from complaints_store.json if it exists, or create from seed."""
    if os.path.exists(DATA_FILE):
        try:
            with open(DATA_FILE, "r", encoding="utf-8") as f:
                raw = json.load(f)
            if isinstance(raw, list) and len(raw) > 0:
                loaded = [ComplaintModel(**item) for item in raw]
                print(f"[STORE] Restored {len(loaded)} complaints from persistent storage: {DATA_FILE}")
                return loaded
        except Exception as e:
            print(f"[WARN] Error loading {DATA_FILE}: {e}. Initializing seed.")

    # Initialize from default seed
    initial = [ComplaintModel(**item) for item in DEFAULT_SEED_COMPLAINTS]
    try:
        data = [c.model_dump(mode="json") for c in initial]
        with open(DATA_FILE, "w", encoding="utf-8") as f:
            json.dump(data, f, indent=2, ensure_ascii=False)
        print(f"[STORE] Created initial persistent storage with {len(initial)} complaints: {DATA_FILE}")
    except Exception as e:
        print(f"[WARN] Could not initialize {DATA_FILE}: {e}")
    return initial

# Initialize database from persistent disk
complaints_db: List[ComplaintModel] = load_complaints_from_disk()

DASHBOARD_FILE = os.path.join(os.path.dirname(__file__), "dashboard.html")

@app.get("/", response_class=HTMLResponse)
@app.get("/dashboard", response_class=HTMLResponse)
def serve_dashboard():
    """Serve the complete Authority Web Dashboard directly at root."""
    if os.path.exists(DASHBOARD_FILE):
        return FileResponse(DASHBOARD_FILE)
    return HTMLResponse("<h1>CivicWatch Authority Backend Running</h1><p>Visit /api/complaints</p>")

@app.get("/health")
@app.get("/api/health")
def health_check():
    """Health check endpoint pinged by the Android app to test connectivity."""
    return {
        "status": "ok",
        "timestamp": datetime.utcnow().isoformat(),
        "message": "CivicWatch Authority Backend is online and accessible",
        "complaints_count": len(complaints_db),
        "persistence": "enabled",
        "storage_file": DATA_FILE
    }

@app.get("/api/complaints", response_model=List[ComplaintModel])
@app.get("/complaints", response_model=List[ComplaintModel])
def get_complaints():
    """Retrieve all complaints for citizen app and authority dashboard."""
    return complaints_db

@app.post("/api/complaints")
@app.post("/complaints")
def submit_complaint(complaint: ComplaintModel):
    """Receive a newly submitted civic complaint from the Android app and persist it."""
    # Check if ID already exists
    for idx, item in enumerate(complaints_db):
        if item.id == complaint.id:
            complaints_db[idx] = complaint
            save_complaints_to_disk()
            return {"status": "updated", "id": complaint.id, "complaint_id": complaint.id, "persisted": True}

    complaints_db.insert(0, complaint)
    save_complaints_to_disk()
    print(f"[NEW] Registered & persisted: [{complaint.id}] {complaint.title} ({complaint.ward})")
    return {"status": "created", "id": complaint.id, "complaint_id": complaint.id, "persisted": True}

@app.put("/api/complaints/{complaint_id}/verify")
@app.post("/complaints/{complaint_id}/verify")
def verify_complaint(complaint_id: str):
    """Citizen confirms work is completed satisfactorily."""
    for item in complaints_db:
        if item.id == complaint_id:
            item.status = "Verified"
            item.progressPercent = 100
            save_complaints_to_disk()
            print(f"[VERIFIED] Complaint verified by citizen: {complaint_id}")
            return {"status": "success", "id": complaint_id, "newStatus": "Verified", "persisted": True}
    raise HTTPException(status_code=404, detail="Complaint not found")

@app.post("/api/complaints/{complaint_id}/reopen")
@app.post("/complaints/{complaint_id}/reopen")
def reopen_complaint(complaint_id: str, request: ReopenRequest):
    """Citizen disputes resolution and reopens the complaint."""
    for item in complaints_db:
        if item.id == complaint_id:
            item.status = "Reopened"
            item.progressPercent = 40
            item.description = f"{item.description}\n[REOPENED NOTE: {request.reason}]"
            save_complaints_to_disk()
            print(f"[REOPEN] Complaint reopened: {complaint_id} - Reason: {request.reason}")
            return {"status": "success", "id": complaint_id, "newStatus": "Reopened", "persisted": True}
    raise HTTPException(status_code=404, detail="Complaint not found")

@app.put("/api/complaints/{complaint_id}/status")
@app.put("/complaints/{complaint_id}/status")
def update_complaint_status(complaint_id: str, status: str):
    """Authority updates the status of a complaint."""
    for item in complaints_db:
        if item.id == complaint_id:
            item.status = status
            if status == "Resolved":
                item.progressPercent = 100
            elif status == "InProgress":
                item.progressPercent = 60
            elif status == "Assigned":
                item.progressPercent = 30
            save_complaints_to_disk()
            print(f"[STATUS] Updated: {complaint_id} -> {status}")
            return {"status": "success", "id": complaint_id, "newStatus": status, "persisted": True}
    raise HTTPException(status_code=404, detail="Complaint not found")

@app.delete("/api/complaints/{complaint_id}")
@app.delete("/complaints/{complaint_id}")
def delete_complaint(complaint_id: str):
    """Delete a complaint from the database and persist the deletion."""
    global complaints_db
    initial_len = len(complaints_db)
    complaints_db = [c for c in complaints_db if c.id != complaint_id]
    if len(complaints_db) < initial_len:
        save_complaints_to_disk()
        print(f"[DELETE] Deleted: {complaint_id}")
        return {"status": "deleted", "id": complaint_id, "persisted": True}
    raise HTTPException(status_code=404, detail="Complaint not found")

@app.post("/api/complaints/reset")
def reset_database():
    """Reset the database to default demo complaints."""
    global complaints_db
    complaints_db = [ComplaintModel(**item) for item in DEFAULT_SEED_COMPLAINTS]
    save_complaints_to_disk()
    print("[RESET] Database reset to default seed data.")
    return {"status": "reset", "count": len(complaints_db), "persisted": True}

if __name__ == "__main__":
    print("=================================================================")
    print(" CivicWatch Authority Server Starting on http://0.0.0.0:8000")
    print(" Authority Web Dashboard available at: http://localhost:8000")
    print(f" Persistent Storage: {DATA_FILE}")
    print(" To connect with Android App across systems, run in a 2nd terminal:")
    print("      ngrok http 8000")
    print(" Then paste the https://xxxx.ngrok-free.app URL in the Android app:")
    print("      Profile -> Authority Sync Server -> Save & Sync")
    print("=================================================================")
    uvicorn.run(app, host="0.0.0.0", port=8000)
