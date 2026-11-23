import unittest

from modules.input_handler import normalize_event
from modules.context_analyzer import analyze_context
from modules.risk_engine import assess_risk
from modules.decision_agent import decide_action


def run_agent(**overrides):
    event = normalize_event({
        "sos_activated": False,
        "movement_status": "normal",
        "inactivity_minutes": 0,
        "user_confirmation": "pending",
        "location_label": "Test location",
        **overrides,
    })
    context = analyze_context(event)
    risk = assess_risk(event, context)
    decision = decide_action(event, risk)
    return event, risk, decision


class SilentSOSTests(unittest.TestCase):
    def test_low_risk(self):
        _, risk, decision = run_agent()
        self.assertEqual(risk["risk_level"], "Low")
        self.assertEqual(decision["decision"], "monitor")

    def test_medium_risk(self):
        _, risk, decision = run_agent(movement_status="unusual", inactivity_minutes=30)
        self.assertEqual(risk["risk_level"], "Medium")
        self.assertEqual(decision["decision"], "request_confirmation")

    def test_sos_forces_high(self):
        _, risk, decision = run_agent(sos_activated=True)
        self.assertEqual(risk["risk_level"], "High")
        self.assertEqual(decision["decision"], "prepare_alert")

    def test_safe_confirmation_cancels(self):
        _, _, decision = run_agent(sos_activated=True, user_confirmation="safe")
        self.assertEqual(decision["decision"], "cancelled")


if __name__ == "__main__":
    unittest.main()
