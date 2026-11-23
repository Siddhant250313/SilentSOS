# SilentSOS
### Intelligent Personal Safety & Emergency Response Agent

SilentSOS is a classroom prototype implementing the architecture in the supplied system architecture document. It demonstrates a perception–reasoning–decision–action cycle using simulated safety inputs.

## Features
- Streamlit user interface for simulated SOS, movement, inactivity and user confirmation inputs.
- Input normalization and context analysis.
- Transparent weighted risk rules.
- Decision-making: monitor, request confirmation, prepare simulated alert, or record cancellation.
- SQLite event history.
- Visible explanations for risk scores and decisions.
- Unit tests for the core agent flow.

## Architecture
1. User interface — `app.py`
2. Input & signal processing — `modules/input_handler.py`
3. Context analysis — `modules/context_analyzer.py`
4. Risk assessment — `modules/risk_engine.py`
5. Decision-making — `modules/decision_agent.py`
6. Action module — `modules/action_handler.py`
7. Database / agent memory — `database/database.py`

## Risk policy
| Signal | Points |
|---|---:|
| SOS button activated | 70 |
| Unusual movement | 15 |
| Prolonged inactivity (30+ minutes) | 15 |

Thresholds: 0–29 Low, 30–59 Medium, 60–100 High. A direct SOS activation or explicit "need help" confirmation independently forces High priority.

These are illustrative prototype rules, not validated safety thresholds or a trained machine-learning model.

## Run locally

Recommended: Python 3.10 or newer.

### Windows PowerShell
```powershell
cd SilentSOS
py -m venv .venv
.venv\Scripts\Activate.ps1
pip install -r requirements.txt
streamlit run app.py
```

If PowerShell blocks activation, use:
```powershell
.venv\Scripts\python.exe -m pip install -r requirements.txt
.venv\Scripts\python.exe -m streamlit run app.py
```

### macOS / Linux
```bash
cd SilentSOS
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
streamlit run app.py
```

Open the local URL printed by Streamlit (normally `http://localhost:8501`).

## Test the agent logic
```bash
python -m unittest discover -s tests -v
```

## Suggested demo scenarios
1. **Low risk:** no SOS, normal movement, zero inactivity.
2. **Medium risk:** unusual movement plus 30 minutes inactivity.
3. **High risk:** activate the SOS toggle.
4. **Cancellation:** activate SOS and set user confirmation to "User confirms they are safe / cancels".

## Important safety limitation
All sensor inputs are simulated. This is an academic decision-support demonstration, not a validated personal-safety product. It does not contact emergency services, send SMS messages or place phone calls. Do not rely on it during a real emergency.
