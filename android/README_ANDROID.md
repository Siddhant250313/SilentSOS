# SilentSOS Native Android Starter

This package keeps the existing Python agent modules and adds a native Kotlin/Jetpack Compose Android client plus a FastAPI bridge.

## Architecture
- `android/`: native Android application (Kotlin + Jetpack Compose)
- `backend/`: FastAPI API and the original SilentSOS `modules/` and `database/` packages
- Android collects a one-time GPS fix with Android location permission. SOS, unusual movement and inactivity are user-controlled demo inputs in this starter; automatic motion-sensor classification and background monitoring are not implemented yet.

## Requirements
- Android Studio (current stable) with Android SDK 35 and JDK 17
- Python 3.10+
- Android emulator or Android phone

## 1. Start the Python agent API on Windows
Open CMD in `SilentSOS_Android\backend`:

```cmd
python -m venv venv
venv\Scripts\activate
python -m pip install -r requirements.txt
python -m uvicorn main:app --host 0.0.0.0 --port 8000
```

Keep this terminal running. Test `http://127.0.0.1:8000/health` in your computer browser.

## 2. Open Android project
1. Open Android Studio.
2. Choose **Open** and select the `android` folder from this package.
3. Let Gradle sync and install any SDK components Android Studio requests.
4. Start an Android emulator (recommended first) and press Run.

The app is configured for the Android emulator with `http://10.0.2.2:8000` as the backend URL. This special address reaches the host computer from the emulator.

## 3. Use a physical Android phone instead
- Connect phone and computer to the same Wi-Fi network.
- Find your computer's LAN IPv4 address using `ipconfig`.
- In `android/app/src/main/java/com/silentsos/app/MainActivity.kt`, change `API_BASE_URL` from `http://10.0.2.2:8000` to `http://YOUR_COMPUTER_LAN_IP:8000`.
- Keep the backend running with `--host 0.0.0.0`; allow Python through Windows Firewall on a private network if prompted.
- USB debugging / developer options must be enabled to install from Android Studio.

## What works in this starter
- Native Android UI with SOS toggle, unusual movement toggle, inactivity slider and user confirmation.
- Runtime location permission request and one-time GPS capture using Google's Fused Location Provider.
- Sends event JSON to the existing Python agent through FastAPI.
- Uses the existing input, context, risk, decision, action and SQLite persistence modules.
- Displays risk level, score, decision, recommended action and event ID.

## Current limitations
- This is a development starter, not a production personal-safety application.
- SOS is a local demo toggle; it does not call emergency services or send SMS.
- Movement is currently a manual demo signal; accelerometer/gyroscope-based classification is a next development step.
- GPS is a one-time last-known location request, not continuous/background tracking. Android may return no fix until location has been acquired by the device.
- The backend URL uses plain HTTP for local development. Do not expose it to the public internet; production requires HTTPS, authentication, secure storage and abuse protections.
- Risk thresholds are illustrative and not validated. Do not rely on this prototype in a real emergency.
