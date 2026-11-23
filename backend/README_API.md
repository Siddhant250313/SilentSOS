# SilentSOS FastAPI backend
Run from this folder: `python -m uvicorn main:app --host 0.0.0.0 --port 8000`.
- `GET /health`: health check
- `POST /analyze`: run the original Python agent pipeline and save event to SQLite
- `GET /events?limit=20`: recent event history
