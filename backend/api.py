
from datetime import datetime
from typing import Literal, Optional

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

from modules.input_handler import normalize_event
from modules.context_analyzer import analyze_context
from modules.risk_engine import assess_risk
from modules.decision_agent import decide_action
from modules.action_handler import prepare_action

from database.database import (
    initialize_database,
    save_event,
    get_recent_events,
)

app = FastAPI(
    title="SilentSOS API",
    description="API for the SilentSOS intelligent safety agent",
    version="1.0.0",
)

# Development configuration.
# Restrict origins before any production deployment.
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)


class SafetyEvent(BaseModel):
    sos_activated: bool = False
    movement_status: Literal["normal", "unusual"] = "normal"
    inactivity_minutes: int = Field(default=0, ge=0, le=120)
    user_confirmation: Literal[
        "pending", "safe", "needs_help"
    ] = "pending"
    location_label: str = Field(
        default="Unspecified",
        max_length=120
    )
    timestamp: Optional[str] = None


@app.on_event("startup")
def startup():
    initialize_database()


@app.get("/health")
def health():
    return {
        "status": "online",
        "service": "SilentSOS API",
    }


@app.post("/analyze")
def analyze_safety_event(payload: SafetyEvent):
    raw_event = payload.model_dump()

    if not raw_event["timestamp"]:
        raw_event["timestamp"] = (
            datetime.now()
            .astimezone()
            .isoformat(timespec="seconds")
        )

    # Reuse the existing Python agent.
    event = normalize_event(raw_event)
    context = analyze_context(event)
    risk = assess_risk(event, context)
    decision = decide_action(event, risk)
    action = prepare_action(decision)

    record = {
        **event,
        **context,
        **risk,
        **decision,
        **action,
    }

    event_id = save_event(record)

    return {
        "event_id": event_id,
        "event": event,
        "context": context,
        "risk": risk,
        "decision": decision,
        "action": action,
    }


@app.get("/events")
def recent_events():
    return {
        "events": get_recent_events(limit=20)
    }
