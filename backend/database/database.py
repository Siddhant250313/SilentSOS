import json
import sqlite3
from pathlib import Path

DB_PATH = Path(__file__).resolve().parent / "silentsos.db"


def get_connection():
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    return conn


def initialize_database():
    with get_connection() as conn:
        conn.execute(
            """
            CREATE TABLE IF NOT EXISTS events (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                timestamp TEXT NOT NULL,
                sos_activated INTEGER NOT NULL,
                movement_status TEXT NOT NULL,
                inactivity_minutes INTEGER NOT NULL,
                user_confirmation TEXT NOT NULL,
                location_label TEXT NOT NULL,
                latitude REAL,
                longitude REAL,
                location_accuracy_m REAL,
                risk_score INTEGER NOT NULL,
                risk_level TEXT NOT NULL,
                decision TEXT NOT NULL,
                decision_label TEXT NOT NULL,
                recommended_action TEXT NOT NULL,
                context_summary TEXT NOT NULL,
                risk_reasons TEXT NOT NULL,
                action_message TEXT NOT NULL
            )
            """
        )
        # Migrate databases created by earlier project versions without deleting history.
        existing = {row[1] for row in conn.execute("PRAGMA table_info(events)").fetchall()}
        for column, sql_type in (("latitude", "REAL"), ("longitude", "REAL"), ("location_accuracy_m", "REAL")):
            if column not in existing:
                conn.execute(f"ALTER TABLE events ADD COLUMN {column} {sql_type}")


def save_event(record: dict) -> int:
    with get_connection() as conn:
        cursor = conn.execute(
            """
            INSERT INTO events (
                timestamp, sos_activated, movement_status, inactivity_minutes,
                user_confirmation, location_label, latitude, longitude, location_accuracy_m, risk_score, risk_level,
                decision, decision_label, recommended_action, context_summary,
                risk_reasons, action_message
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            (
                record["timestamp"],
                int(record["sos_activated"]),
                record["movement_status"],
                record["inactivity_minutes"],
                record["user_confirmation"],
                record["location_label"],
                record.get("latitude"),
                record.get("longitude"),
                record.get("location_accuracy_m"),
                record["risk_score"],
                record["risk_level"],
                record["decision"],
                record["decision_label"],
                record["recommended_action"],
                json.dumps(record["context_summary"]),
                json.dumps(record["risk_reasons"]),
                record["action_message"],
            ),
        )
        return int(cursor.lastrowid)


def get_recent_events(limit: int = 20) -> list[dict]:
    with get_connection() as conn:
        rows = conn.execute(
            """
            SELECT id, timestamp, location_label, latitude, longitude, risk_score, risk_level,
                   decision_label, recommended_action
            FROM events ORDER BY id DESC LIMIT ?
            """,
            (limit,),
        ).fetchall()
        return [dict(row) for row in rows]
