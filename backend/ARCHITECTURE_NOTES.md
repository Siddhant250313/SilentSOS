# Architecture notes

The code follows the architecture PDF:

- UI: Streamlit (`app.py`)
- Input and signal processing: `modules/input_handler.py`
- Context analysis: `modules/context_analyzer.py`
- Risk assessment: `modules/risk_engine.py`
- Decision-making: `modules/decision_agent.py`
- Action module: `modules/action_handler.py`
- Database / agent memory: `database/database.py`

The current agent is a transparent rule-based decision agent. It is not represented as a trained ML model.
