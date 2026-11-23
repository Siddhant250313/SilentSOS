# SilentSOS 🚨
### AI-Powered Intelligent Personal Safety & Emergency Response Agent

SilentSOS is an academic prototype that combines an Android application with an intelligent Python-based safety assessment agent.

The system evaluates safety signals, calculates risk levels, recommends appropriate actions and stores event history.

## Features

- Native Android application using Kotlin and Jetpack Compose
- GPS location capture
- Emergency contact management
- Emergency contact calling
- AI-inspired rule-based risk assessment
- Context analysis and decision-making
- FastAPI backend integration
- SQLite event history
- Streamlit demonstration dashboard

## Technology Stack

| Component | Technologies |
|---|---|
| Android | Kotlin, Jetpack Compose |
| Backend | Python, FastAPI |
| Dashboard | Streamlit |
| Database | SQLite |
| API | REST API |
| Validation | Pydantic |

## Project Architecture

\\\	ext
Android Application
       |
       | HTTP Request
       v
FastAPI Backend
       |
       v
Input Handler
       |
       v
Context Analyzer
       |
       v
Risk Assessment Engine
       |
       v
Decision Agent
       |
       v
Action Handler
       |
       v
SQLite Database
\\\

## Repository Structure

\\\	ext
SilentSOS/
├── android/       # Native Android application
├── backend/       # Python agent and APIs
│   ├── modules/   # Intelligent agent components
│   ├── database/  # SQLite operations
│   ├── tests/     # Agent tests
│   ├── main.py    # Android-compatible FastAPI entry point
│   ├── api.py     # Alternative FastAPI entry point
│   └── app.py     # Streamlit dashboard
└── README.md
\\\

## Backend Setup

1. Navigate to backend:

\\\ash
cd backend
\\\

2. Create a virtual environment:

\\\ash
python -m venv venv
\\\

3. Install dependencies:

\\\ash
pip install -r requirements.txt
\\\

4. Start the API used by Android:

\\\ash
python -m uvicorn main:app --host 0.0.0.0 --port 8000
\\\

5. Open API documentation:

http://127.0.0.1:8000/docs

## Streamlit Dashboard

From the backend directory:

\\\ash
streamlit run app.py
\\\

## Android Setup

1. Open the android folder in Android Studio.
2. Allow Gradle synchronization.
3. Configure the API_BASE_URL in MainActivity.kt.
4. Use http://10.0.2.2:8000 for an Android emulator, or your computer's LAN IP for a physical phone.
5. Run the application.

## Project Limitations

- This is an academic prototype, not a validated emergency response product.
- Safety signals are currently simulated or manually entered.
- GPS uses a one-time location capture.
- Automatic background monitoring is not implemented.
- Real emergency-service notifications and SMS escalation are not implemented.
- Risk thresholds are illustrative and require further validation.

## Future Scope

- Automatic motion and activity detection
- Background safety monitoring
- Secure emergency notifications
- Improved risk prediction
- Cloud-based event storage
- Production-grade security and authentication

## Disclaimer

SilentSOS is developed for educational and demonstration purposes. It must not be relied upon for real-world emergency situations.

## Project Status

Academic Project | Under Development
