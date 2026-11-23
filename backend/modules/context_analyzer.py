def analyze_context(event: dict) -> dict:
    """Extract simple context features from the normalized event."""
    features = []
    if event["sos_activated"]:
        features.append("SOS button activation received")
    if event["movement_status"] == "unusual":
        features.append("Unusual movement signal received")
    if event["inactivity_minutes"] >= 30:
        features.append(f'Prolonged inactivity reported ({event["inactivity_minutes"]} minutes)')
    elif event["inactivity_minutes"] > 0:
        features.append(f'Inactivity reported ({event["inactivity_minutes"]} minutes)')
    if event["user_confirmation"] == "safe":
        features.append("User confirmed they are safe / cancelled the pending alert")
    elif event["user_confirmation"] == "needs_help":
        features.append("User confirmed they need help")
    if not features:
        features.append("No unusual safety signal reported")

    return {
        "context_summary": features,
        "has_distress_signal": event["sos_activated"] or event["user_confirmation"] == "needs_help",
        "has_unusual_activity": event["movement_status"] == "unusual",
        "has_prolonged_inactivity": event["inactivity_minutes"] >= 30,
    }
