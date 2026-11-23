import streamlit as st
from datetime import datetime

from modules.input_handler import normalize_event
from modules.context_analyzer import analyze_context
from modules.risk_engine import assess_risk
from modules.decision_agent import decide_action
from modules.action_handler import prepare_action
from database.database import initialize_database, save_event, get_recent_events

st.set_page_config(page_title="SilentSOS", page_icon="🛟", layout="wide")
initialize_database()

st.title("🛟 SilentSOS")
st.subheader("Intelligent Personal Safety & Emergency Response Agent")
st.caption("Academic prototype • Simulated signals only • No real calls, SMS or emergency-service notifications")

with st.sidebar:
    st.header("Simulated safety inputs")
    st.write("Use these controls to submit a test event to the agent.")
    sos_pressed = st.toggle("SOS button activated", value=False)
    movement = st.selectbox(
        "Movement status",
        ["normal", "unusual"],
        format_func=lambda x: "Normal" if x == "normal" else "Unusual movement",
    )
    inactivity = st.slider("Inactivity duration (minutes)", min_value=0, max_value=120, value=0, step=5)
    confirmation = st.selectbox(
        "User confirmation",
        ["pending", "safe", "needs_help"],
        format_func=lambda x: {
            "pending": "No response yet",
            "safe": "User confirms they are safe / cancels",
            "needs_help": "User confirms they need help",
        }[x],
    )
    location_label = st.text_input("Simulated location label", value="Campus Gate")
    submit = st.button("Analyse safety event", type="primary", use_container_width=True)

if submit:
    raw_event = {
        "timestamp": datetime.now().astimezone().isoformat(timespec="seconds"),
        "sos_activated": sos_pressed,
        "movement_status": movement,
        "inactivity_minutes": inactivity,
        "user_confirmation": confirmation,
        "location_label": location_label.strip() or "Unspecified (simulated)",
    }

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
    st.session_state["last_result"] = {**record, "event_id": event_id}

result = st.session_state.get("last_result")

if result:
    st.divider()
    st.header("Agent assessment")
    risk_level = result["risk_level"]
    if result["decision"] == "cancelled":
        st.warning("Cancellation recorded — simulated escalation stopped.")
    elif risk_level == "High":
        st.error("HIGH RISK — simulated emergency alert prepared")
    elif risk_level == "Medium":
        st.warning("MEDIUM RISK — user confirmation requested")
    else:
        st.success("LOW RISK — continue monitoring")

    c1, c2, c3 = st.columns(3)
    c1.metric("Risk score", f'{result["risk_score"]}/100')
    c2.metric("Risk level", risk_level)
    c3.metric("Event ID", str(result["event_id"]))

    st.subheader("What the agent observed")
    for item in result["context_summary"]:
        st.write(f"• {item}")

    st.subheader("Why the agent made this decision")
    for reason in result["risk_reasons"]:
        st.write(f"• {reason}")

    st.subheader("Decision and action")
    st.write(f'**Decision:** {result["decision_label"]}')
    st.write(f'**Recommended action:** {result["recommended_action"]}')
    st.info(result["action_message"])

    with st.expander("View normalized event and agent output"):
        st.json(result)

else:
    st.info("Set simulated signals in the sidebar and select **Analyse safety event** to run the agent.")
    st.write("The agent will process the input, assess risk, select an action and store the event.")

st.divider()
st.header("Event history")
history = get_recent_events(limit=20)
if history:
    st.dataframe(history, use_container_width=True, hide_index=True)
else:
    st.caption("No events recorded yet. Submit a simulated event to populate history.")

st.caption(
    "Safety note: SilentSOS is a classroom demonstration, not a validated safety product. "
    "Sensor inputs are simulated. Never rely on this prototype for real emergencies."
)
