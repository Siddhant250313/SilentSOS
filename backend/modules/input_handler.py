from datetime import datetime


def normalize_event(raw_event: dict) -> dict:
    """Validate and standardize the simulated user/sensor input."""
    movement = str(raw_event.get("movement_status", "normal")).lower()
    if movement not in {"normal", "unusual"}:
        movement = "normal"

    confirmation = str(raw_event.get("user_confirmation", "pending")).lower()
    if confirmation not in {"pending", "safe", "needs_help"}:
        confirmation = "pending"

    try:
        inactivity = int(raw_event.get("inactivity_minutes", 0))
    except (TypeError, ValueError):
        inactivity = 0

    inactivity = max(0, min(inactivity, 120))
    timestamp = raw_event.get("timestamp") or datetime.now().astimezone().isoformat(timespec="seconds")

    return {
        "timestamp": str(timestamp),
        "sos_activated": bool(raw_event.get("sos_activated", False)),
        "movement_status": movement,
        "inactivity_minutes": inactivity,
        "user_confirmation": confirmation,
        "location_label": str(raw_event.get("location_label", "Unspecified (simulated)"))[:120],
        "latitude": _optional_float(raw_event.get("latitude"), -90, 90),
        "longitude": _optional_float(raw_event.get("longitude"), -180, 180),
        "location_accuracy_m": _optional_float(raw_event.get("location_accuracy_m"), 0, 100000),
    }


def _optional_float(value, minimum: float, maximum: float):
    """Return a bounded float or None for absent/invalid optional sensor data."""
    if value is None:
        return None
    try:
        number = float(value)
    except (TypeError, ValueError):
        return None
    if not minimum <= number <= maximum:
        return None
    return number
