def decide_action(event: dict, risk: dict) -> dict:
    """Choose an action based on risk and explicit user confirmation."""
    # An explicit safe/cancel response stops a pending simulated escalation.
    if event["user_confirmation"] == "safe":
        return {
            "decision": "cancelled",
            "decision_label": "Cancellation acknowledged",
            "recommended_action": "Record cancellation and stop simulated escalation",
            "requires_confirmation": False,
        }

    if event["user_confirmation"] == "needs_help":
        return {
            "decision": "prepare_alert",
            "decision_label": "User requested help",
            "recommended_action": "Prepare simulated emergency alert for review",
            "requires_confirmation": True,
        }

    if event["sos_activated"] or risk["risk_level"] == "High":
        return {
            "decision": "prepare_alert",
            "decision_label": "High-priority response selected",
            "recommended_action": "Prepare simulated emergency alert and display alert preview",
            "requires_confirmation": True,
        }

    if risk["risk_level"] == "Medium":
        return {
            "decision": "request_confirmation",
            "decision_label": "Caution state selected",
            "recommended_action": "Ask the user to confirm whether they are safe",
            "requires_confirmation": True,
        }

    return {
        "decision": "monitor",
        "decision_label": "Continue monitoring",
        "recommended_action": "Record event and continue monitoring simulated signals",
        "requires_confirmation": False,
    }
