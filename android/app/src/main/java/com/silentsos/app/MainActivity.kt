
package com.silentsos.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val API_BASE_URL = "http://10.50.45.129:8000"

class MainActivity : ComponentActivity() {

    private var latitude by mutableStateOf<Double?>(null)
    private var longitude by mutableStateOf<Double?>(null)
    private var accuracy by mutableStateOf<Float?>(null)
    private var locationMessage by mutableStateOf("Location not captured yet")

    private var contacts by mutableStateOf<List<EmergencyContact>>(emptyList())

    private var selectedContactName by mutableStateOf("")
    private var selectedContactPhone by mutableStateOf("")

    private var showContactsScreen by mutableStateOf(false)

    private var pendingCallPhone: String? = null

    // GPS permission
    private val locationPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (
            grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            fetchLocation()
        }
    }

    // Phone contact picker
    private val contactPicker = registerForActivityResult(
        ActivityResultContracts.PickContact()
    ) { uri ->
        if (uri != null) {
            readSelectedContact(uri)
        }
    }

    // Phone call permission
    private val callPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->

        val phone = pendingCallPhone
        pendingCallPhone = null

        if (granted && phone != null) {
            placeEmergencyCall(phone)
        } else {
            Toast.makeText(
                this,
                "Phone call permission was denied",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        contacts = EmergencyContactStorage.getContacts(this)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFEF4444),
                    background = Color(0xFF111827),
                    surface = Color(0xFF1F2937)
                )
            ) {

                if (showContactsScreen) {

                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {

                        TextButton(
                            onClick = {
                                showContactsScreen = false
                                clearSelectedContact()
                            }
                        ) {
                            Text("← Back to SilentSOS")
                        }

                        EmergencyContactsScreen(
                            contacts = contacts,

                            onSave = { updated ->
                                contacts = updated

                                EmergencyContactStorage.saveContacts(
                                    this@MainActivity,
                                    updated
                                )
                            },

                            onPickContact = {
                                contactPicker.launch(null)
                            },

                            selectedContactName = selectedContactName,
                            selectedContactPhone = selectedContactPhone,

                            onClearSelectedContact = {
                                clearSelectedContact()
                            },

                            onCallContact = { phone ->
                                requestEmergencyCall(phone)
                            }
                        )
                    }

                } else {

                    SilentSOSScreen(
                        onGetLocation = {
                            requestLocation()
                        },

                        locationMessage = locationMessage,
                        latitude = latitude,
                        longitude = longitude,
                        accuracy = accuracy,

                        onOpenContacts = {
                            showContactsScreen = true
                        },

                        onAnalyze = {
                                sos, movement, inactivity, confirmation, callback ->

                            analyzeWithBackend(
                                sos,
                                movement,
                                inactivity,
                                confirmation,
                                callback
                            )
                        }
                    )
                }
            }
        }
    }

    // Clear selected contact
    private fun clearSelectedContact() {
        selectedContactName = ""
        selectedContactPhone = ""
    }

    // Read contact details from Android contact provider
    private fun readSelectedContact(uri: Uri) {
        try {
            val projection = arrayOf(
                ContactsContract.Contacts._ID,
                ContactsContract.Contacts.DISPLAY_NAME,
                ContactsContract.Contacts.HAS_PHONE_NUMBER
            )

            contentResolver.query(
                uri,
                projection,
                null,
                null,
                null
            )?.use { cursor ->

                if (cursor.moveToFirst()) {

                    val id = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                            ContactsContract.Contacts._ID
                        )
                    )

                    val name = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                            ContactsContract.Contacts.DISPLAY_NAME
                        )
                    ) ?: ""

                    val hasPhone = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                            ContactsContract.Contacts.HAS_PHONE_NUMBER
                        )
                    ) > 0

                    if (hasPhone) {

                        val phoneProjection = arrayOf(
                            ContactsContract.CommonDataKinds.Phone.NUMBER
                        )

                        contentResolver.query(
                            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                            phoneProjection,
                            "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                            arrayOf(id),
                            null
                        )?.use { phoneCursor ->

                            if (phoneCursor.moveToFirst()) {
                                selectedContactName = name
                                selectedContactPhone =
                                    phoneCursor.getString(0) ?: ""
                            } else {
                                Toast.makeText(
                                    this,
                                    "No phone number found",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }

                    } else {
                        Toast.makeText(
                            this,
                            "This contact has no phone number",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Could not read contact: ${e.localizedMessage}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Request location permission
    private fun requestLocation() {

        val fine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fine || coarse) {
            fetchLocation()
        } else {
            locationPermission.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Capture GPS location
    private fun fetchLocation() {

        locationMessage = "Getting location…"

        try {
            LocationServices.getFusedLocationProviderClient(this)
                .lastLocation
                .addOnSuccessListener { loc ->

                    if (loc != null) {

                        latitude = loc.latitude
                        longitude = loc.longitude
                        accuracy = loc.accuracy

                        locationMessage =
                            "Location captured successfully"

                    } else {

                        locationMessage =
                            "No recent fix. Turn on device location and try again outdoors."
                    }
                }
                .addOnFailureListener {
                    locationMessage =
                        "Location error: ${it.localizedMessage}"
                }

        } catch (e: SecurityException) {
            locationMessage = "Location permission is required"
        }
    }

    // Request permission before placing a direct call
    private fun requestEmergencyCall(phone: String) {

        if (phone.isBlank()) {
            Toast.makeText(
                this,
                "Invalid phone number",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val permissionGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED

        if (permissionGranted) {
            placeEmergencyCall(phone)
        } else {
            pendingCallPhone = phone

            callPermissionLauncher.launch(
                Manifest.permission.CALL_PHONE
            )
        }
    }

    // Initiate actual phone call
    private fun placeEmergencyCall(phone: String) {

        try {
            val callIntent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.fromParts("tel", phone, null)
            }

            startActivity(callIntent)

        } catch (e: SecurityException) {

            Toast.makeText(
                this,
                "Phone call permission denied",
                Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "Unable to place call: ${e.localizedMessage}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Send safety event to Python backend
    private fun analyzeWithBackend(
        sos: Boolean,
        movement: String,
        inactivity: Int,
        confirmation: String,
        callback: (String) -> Unit
    ) {

        val body = JSONObject().apply {

            put("sos_activated", sos)
            put("movement_status", movement)
            put("inactivity_minutes", inactivity)
            put("user_confirmation", confirmation)

            put(
                "location_label",
                if (latitude != null && longitude != null) {
                    "$latitude, $longitude"
                } else {
                    "Location unavailable"
                }
            )

            if (latitude != null && longitude != null) {
                put("latitude", latitude!!)
                put("longitude", longitude!!)
            }

            if (accuracy != null) {
                put("location_accuracy_m", accuracy!!.toDouble())
            }

        }.toString()

        Thread {

            try {

                val conn = (
                        URL("$API_BASE_URL/analyze").openConnection()
                                as HttpURLConnection
                        ).apply {

                        requestMethod = "POST"
                        connectTimeout = 8000
                        readTimeout = 8000
                        doOutput = true

                        setRequestProperty(
                            "Content-Type",
                            "application/json"
                        )
                    }

                conn.outputStream.use {
                    it.write(body.toByteArray(Charsets.UTF_8))
                }

                val responseCode = conn.responseCode

                val response = (
                        if (responseCode in 200..299) {
                            conn.inputStream
                        } else {
                            conn.errorStream
                        }
                        ).bufferedReader().use {
                        it.readText()
                    }

                conn.disconnect()

                if (responseCode in 200..299) {

                    val json = JSONObject(response)

                    runOnUiThread {
                        callback(formatResponse(json))
                    }

                } else {

                    runOnUiThread {
                        callback("Backend error ($responseCode): $response")
                    }
                }

            } catch (e: Exception) {

                runOnUiThread {
                    callback(
                        "Could not reach SilentSOS backend.\n" +
                                "${e.localizedMessage}"
                    )
                }
            }

        }.start()
    }
}

// Main SilentSOS screen
@Composable
fun SilentSOSScreen(
    onGetLocation: () -> Unit,
    locationMessage: String,
    latitude: Double?,
    longitude: Double?,
    accuracy: Float?,
    onOpenContacts: () -> Unit,
    onAnalyze: (
        Boolean,
        String,
        Int,
        String,
        (String) -> Unit
    ) -> Unit
) {

    var sos by remember { mutableStateOf(false) }
    var unusual by remember { mutableStateOf(false) }
    var inactivity by remember { mutableFloatStateOf(0f) }
    var confirmation by remember { mutableStateOf("pending") }

    var result by remember {
        mutableStateOf(
            "No analysis yet. Submit a safety event to consult the agent."
        )
    }

    var busy by remember { mutableStateOf(false) }

    val navy = Color(0xFF111827)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = navy
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                "SilentSOS",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White
            )

            Text(
                "Personal Safety • Intelligent Response",
                color = Color(0xFF9CA3AF)
            )

            OutlinedButton(
                onClick = onOpenContacts,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Manage Emergency Contacts")
            }

            // SOS section
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF7F1D1D)
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        "EMERGENCY SOS",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(Modifier.height(8.dp))

                    Button(
                        onClick = { sos = !sos },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (sos) {
                                Color(0xFF16A34A)
                            } else {
                                Color(0xFFDC2626)
                            }
                        )
                    ) {

                        Text(
                            if (sos) {
                                "SOS ACTIVE — TAP TO RESET"
                            } else {
                                "ACTIVATE SOS"
                            },
                            color = Color.White
                        )
                    }

                    Text(
                        "Demo only: this does not contact emergency services",
                        color = Color(0xFFFECACA),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Location section
            Card {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        "Device location",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )

                    Text(
                        locationMessage,
                        color = Color.LightGray
                    )

                    if (latitude != null && longitude != null) {

                        Text(
                            "${"%.5f".format(latitude)}, " +
                                    "${"%.5f".format(longitude)} " +
                                    "• ±${accuracy?.toInt() ?: "?"} m",
                            color = Color.White
                        )
                    }

                    OutlinedButton(onClick = onGetLocation) {
                        Text("Capture my GPS location")
                    }
                }
            }

            // Safety signals
            Card {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        "Safety signals",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Text(
                            "Unusual movement",
                            modifier = Modifier.weight(1f),
                            color = Color.White
                        )

                        Switch(
                            checked = unusual,
                            onCheckedChange = { unusual = it }
                        )
                    }

                    Text(
                        "Inactivity: ${inactivity.toInt()} minutes",
                        color = Color.White
                    )

                    Slider(
                        value = inactivity,
                        onValueChange = { inactivity = it },
                        valueRange = 0f..120f,
                        steps = 23
                    )

                    Text(
                        "User confirmation",
                        color = Color.White
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        FilterChip(
                            selected = confirmation == "pending",
                            onClick = { confirmation = "pending" },
                            label = { Text("Pending") }
                        )

                        FilterChip(
                            selected = confirmation == "safe",
                            onClick = { confirmation = "safe" },
                            label = { Text("I'm safe") }
                        )

                        FilterChip(
                            selected = confirmation == "needs_help",
                            onClick = { confirmation = "needs_help" },
                            label = { Text("Need help") }
                        )
                    }
                }
            }

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !busy,
                onClick = {

                    busy = true

                    onAnalyze(
                        sos,
                        if (unusual) "unusual" else "normal",
                        inactivity.toInt(),
                        confirmation
                    ) { response ->

                        result = response
                        busy = false
                    }
                }
            ) {

                Text(
                    if (busy) {
                        "Consulting agent…"
                    } else {
                        "ANALYSE WITH SILENTSOS AGENT"
                    }
                )
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1F2937)
                )
            ) {

                Column(Modifier.padding(16.dp)) {

                    Text(
                        "Agent response",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        result,
                        color = Color(0xFFE5E7EB)
                    )
                }
            }

            Text(
                "Academic prototype. Signals and risk rules are not " +
                        "validated for real-world emergency use.",
                color = Color(0xFF9CA3AF),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun formatResponse(json: JSONObject): String {

    val risk = json.optJSONObject("risk") ?: JSONObject()
    val decision = json.optJSONObject("decision") ?: JSONObject()
    val action = json.optJSONObject("action") ?: JSONObject()

    return "Risk: ${risk.optString("risk_level")} " +
            "(${risk.optInt("risk_score")}/100)\n\n" +

            "Decision: ${decision.optString("decision_label")}\n\n" +

            "Recommended action: " +
            "${decision.optString("recommended_action")}\n\n" +

            "${action.optString("action_message")}\n\n" +

            "Event ID: ${json.optInt("event_id")}"
}
