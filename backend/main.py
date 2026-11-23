from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field
from typing import Optional, Literal
from modules.input_handler import normalize_event
from modules.context_analyzer import analyze_context
from modules.risk_engine import assess_risk
from modules.decision_agent import decide_action
from modules.action_handler import prepare_action
from database.database import initialize_database, save_event, get_recent_events

app = FastAPI(title="SilentSOS Agent API", version="1.0.0")
app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_credentials=False, allow_methods=["*"], allow_headers=["*"])

class SafetyEvent(BaseModel):
    sos_activated: bool = False
    movement_status: Literal["normal", "unusual"] = "normal"
    inactivity_minutes: int = Field(default=0, ge=0, le=120)
    user_confirmation: Literal["pending", "safe", "needs_help"] = "pending"
    location_label: str = "Location unavailable"
    latitude: Optional[float] = Field(default=None, ge=-90, le=90)
    longitude: Optional[float] = Field(default=None, ge=-180, le=180)
    location_accuracy_m: Optional[float] = None

@app.on_event("startup")
def startup():
    initialize_database()

@app.get("/health")
def health():
    return {"status": "ok", "service": "SilentSOS Agent API"}

@app.post("/analyze")
def analyze(payload: SafetyEvent):
    event = normalize_event(payload.model_dump())
    context = analyze_context(event)
    risk = assess_risk(event, context)
    decision = decide_action(event, risk)
    action = prepare_action(decision)
    record = {**event, **risk, **decision, **context, **action}
    event_id = save_event(record)
    return {"event_id": event_id, "event": event, "context": context, "risk": risk, "decision": decision, "action": action}

@app.get("/events")
def events(limit: int = 20):
    if not 1 <= limit <= 100:
        raise HTTPException(status_code=400, detail="limit must be between 1 and 100")
    return {"events": get_recent_events(limit)}
