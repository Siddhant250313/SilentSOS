def assess_risk(event: dict, context: dict) -> dict:
    """
    Transparent weighted-rule risk policy from the project architecture:
    SOS = 70, unusual movement = 15, prolonged inactivity = 15.
    Direct SOS / explicit need-help confirmation independently forces High.
    """
    score = 0
    reasons = []

    if event["sos_activated"]:
        score += 70
        reasons.append("SOS activation: +70 points")
    if event["movement_status"] == "unusual":
        score += 15
        reasons.append("Unusual movement: +15 points")
    if event["inactivity_minutes"] >= 30:
        score += 15
        reasons.append("Prolonged inactivity (30+ minutes): +15 points")

    score = min(score, 100)

    if event["sos_activated"] or event["user_confirmation"] == "needs_help":
        level = "High"
        reasons.append("Direct distress signal takes priority and triggers High risk.")
    elif score >= 60:
        level = "High"
    elif score >= 30:
        level = "Medium"
    else:
        level = "Low"

    if not reasons:
        reasons.append("No configured risk indicators detected.")

    return {
        "risk_score": score,
        "risk_level": level,
        "risk_reasons": reasons,
    }
