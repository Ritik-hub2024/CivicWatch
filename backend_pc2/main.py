"""
CivicWatch Authority Backend Server (for PC 2)
FastAPI REST API connected to Authority Dashboard and Citizen Android App.
"""

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import HTMLResponse, FileResponse
from pydantic import BaseModel, Field
from typing import List, Optional
from datetime import datetime
import os
import uvicorn

app = FastAPI(
    title="CivicWatch Authority & Citizen API",
    description="Real-time synchronization bridge between CivicWatch Android App and Authority Dashboard",
    version="2.0.0"
)

# Enable CORS for the Authority Web Dashboard running on any port/domain
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Data Models
class ComplaintModel(BaseModel):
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
    aiConfidence: float = 0.92
    aiTransparencyReason: str = "Verified by Gemini Vision & Municipal Hazard Rules"
    aiDetectionLabels: List[str] = []
    photoUris: List[str] = []
    upvotes: int = 1
    progressPercent: int = 10
    estimatedCompletion: str = "In 48-72 hours"

class ReopenRequest(BaseModel):
    reason: str

# In-Memory Database (Pre-seeded with demo municipal data)
complaints_db: List[ComplaintModel] = [
    ComplaintModel(
        id="CW-2026-0089",
        title="Major deep road crater near SV Road metro pillar",
        category="Roads & Footpaths",
        description="Hazardous crater approx 1.2m wide causing severe vehicular swerving.",
        severity="High",
        priority="High",
        status="InProgress",
        ward="Ward K-West",
        locality="SV Road, Andheri West",
        latitude=19.1197,
        longitude=72.8468,
        createdAt="2026-09-10T09:30:00Z",
        slaDays=2,
        aiConfidence=0.96,
        aiTransparencyReason="High traffic arterial road with critical depth measurement",
        aiDetectionLabels=["Pothole", "Asphalt Damage", "Traffic Hazard"],
        progressPercent=60,
        estimatedCompletion="Today by 18:00"
    ),
    ComplaintModel(
        id="CW-2026-0090",
        title="Exposed high-voltage conduit on pedestrian walkway",
        category="Electricity & Lighting",
        description="Live electrical wiring exposed after monsoon shower near school entrance.",
        severity="Critical",
        priority="Emergency",
        status="Assigned",
        ward="Ward G-South",
        locality="Worli Sea Face",
        latitude=19.0080,
        longitude=72.8150,
        createdAt="2026-09-11T08:15:00Z",
        slaDays=1,
        aiConfidence=0.98,
        aiTransparencyReason="Life safety hazard near pedestrian transit zone",
        aiDetectionLabels=["Exposed Wire", "Electrical Hazard"],
        progressPercent=30,
        estimatedCompletion="Within 4 hours"
    ),
    ComplaintModel(
        id="CW-2026-0091",
        title="Unsegregated solid waste overflow at community bin",
        category="Sanitation & Garbage",
        description="Bin overflowing onto roadway for over 48 hours creating health hazard.",
        severity="Medium",
        priority="Medium",
        status="Submitted",
        ward="Ward H-East",
        locality="Santacruz East",
        latitude=19.0833,
        longitude=72.8417,
        createdAt="2026-09-11T14:20:00Z",
        slaDays=3,
        aiConfidence=0.91,
        aiTransparencyReason="Standard municipal solid waste clearance schedule breach",
        aiDetectionLabels=["Overflowing Garbage", "Sanitation Breach"],
        progressPercent=15,
        estimatedCompletion="Tomorrow morning"
    )
]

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
        "complaints_count": len(complaints_db)
    }

@app.get("/api/complaints", response_model=List[ComplaintModel])
@app.get("/complaints", response_model=List[ComplaintModel])
def get_complaints():
    """Retrieve all complaints for citizen app and authority dashboard."""
    return complaints_db

@app.post("/api/complaints")
@app.post("/complaints")
def submit_complaint(complaint: ComplaintModel):
    """Receive a newly submitted civic complaint from the Android app."""
    # Check if ID already exists
    for idx, item in enumerate(complaints_db):
        if item.id == complaint.id:
            complaints_db[idx] = complaint
            return {"status": "updated", "id": complaint.id, "complaint_id": complaint.id}

    complaints_db.insert(0, complaint)
    print(f"[*] New complaint registered: [{complaint.id}] {complaint.title} ({complaint.ward})")
    return {"status": "created", "id": complaint.id, "complaint_id": complaint.id}

@app.put("/api/complaints/{complaint_id}/verify")
@app.post("/complaints/{complaint_id}/verify")
def verify_complaint(complaint_id: str):
    """Citizen confirms work is completed satisfactorily."""
    for item in complaints_db:
        if item.id == complaint_id:
            item.status = "Verified"
            item.progressPercent = 100
            print(f"[✓] Complaint verified by citizen: {complaint_id}")
            return {"status": "success", "id": complaint_id, "newStatus": "Verified"}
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
            print(f"[!] Complaint reopened: {complaint_id} - Reason: {request.reason}")
            return {"status": "success", "id": complaint_id, "newStatus": "Reopened"}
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
            print(f"[⇄] Complaint status updated: {complaint_id} -> {status}")
            return {"status": "success", "id": complaint_id, "newStatus": status}
    raise HTTPException(status_code=404, detail="Complaint not found")

if __name__ == "__main__":
    # Listen on all interfaces so it's accessible locally and over tunnel
    print("=================================================================")
    print("🚀 CivicWatch Authority Server Starting on http://0.0.0.0:8000")
    print("🖥️  Authority Web Dashboard available at: http://localhost:8000")
    print("👉 To connect with Android App across systems, run in a 2nd terminal:")
    print("      ngrok http 8000")
    print("👉 Then paste the https://xxxx.ngrok-free.app URL in the Android app:")
    print("      Profile -> Authority Sync Server -> Save & Sync")
    print("=================================================================")
    uvicorn.run(app, host="0.0.0.0", port=8000)
