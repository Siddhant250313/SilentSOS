def prepare_action(decision: dict) -> dict:
    """Prepare a visible in-app action; no external message is sent."""
    action = decision["decision"]

    messages = {
        "cancelled": "The user marked themselves safe. The simulated escalation has been stopped and the cancellation is recorded.",
        "prepare_alert": "SIMULATED ALERT PREVIEW ONLY. No SMS, phone call or emergency-service request has been sent.",
        "request_confirmation": "A caution prompt is displayed. The system is waiting for the user's confirmation.",
        "monitor": "No escalation is required under the current prototype rules. The event has been logged.",
    }

    return {
        "action_status": "prepared",
        "action_message": messages[action],
    }
