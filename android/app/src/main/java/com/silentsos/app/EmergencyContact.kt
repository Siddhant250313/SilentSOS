package com.silentsos.app



import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class EmergencyContact(
    val id: String,
    val name: String,
    val phone: String,
    val isPrimary: Boolean = false
)

object EmergencyContactStorage {

    private const val PREFS_NAME = "silentsos_contacts"
    private const val CONTACTS_KEY = "emergency_contacts"

    fun getContacts(context: Context): List<EmergencyContact> {
        val prefs = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val json = prefs.getString(CONTACTS_KEY, "[]")
            ?: "[]"

        val array = JSONArray(json)
        val contacts = mutableListOf<EmergencyContact>()

        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)

            contacts.add(
                EmergencyContact(
                    id = item.getString("id"),
                    name = item.getString("name"),
                    phone = item.getString("phone"),
                    isPrimary = item.optBoolean("isPrimary", false)
                )
            )
        }

        return contacts
    }

    fun saveContacts(
        context: Context,
        contacts: List<EmergencyContact>
    ) {
        val array = JSONArray()

        contacts.forEach { contact ->
            array.put(
                JSONObject().apply {
                    put("id", contact.id)
                    put("name", contact.name)
                    put("phone", contact.phone)
                    put("isPrimary", contact.isPrimary)
                }
            )
        }

        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putString(CONTACTS_KEY, array.toString())
            .apply()
    }
}

