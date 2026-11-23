
package com.silentsos.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.UUID

@Composable
fun EmergencyContactsScreen(
    contacts: List<EmergencyContact>,
    onSave: (List<EmergencyContact>) -> Unit,
    onPickContact: () -> Unit,
    selectedContactName: String,
    selectedContactPhone: String,
    onClearSelectedContact: () -> Unit,
    onCallContact: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        Text(
            "Emergency Contacts",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            "Manage trusted people who can be contacted in an emergency."
        )

        // Manual contact entry
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Contact name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone number") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                val updated = contacts.toMutableList()

                if (editingId == null) {
                    updated.add(
                        EmergencyContact(
                            id = UUID.randomUUID().toString(),
                            name = name.trim(),
                            phone = phone.trim()
                        )
                    )
                } else {
                    val index = updated.indexOfFirst {
                        it.id == editingId
                    }

                    if (index >= 0) {
                        updated[index] = updated[index].copy(
                            name = name.trim(),
                            phone = phone.trim()
                        )
                    }
                }

                onSave(updated)
                name = ""
                phone = ""
                editingId = null
            },
            enabled = name.isNotBlank() && phone.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (editingId == null) "Add Contact"
                else "Save Changes"
            )
        }

        if (editingId != null) {
            TextButton(
                onClick = {
                    name = ""
                    phone = ""
                    editingId = null
                }
            ) {
                Text("Cancel Editing")
            }
        }

        HorizontalDivider()

        // Select from phone contacts
        OutlinedButton(
            onClick = onPickContact,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Select from Phone Contacts")
        }

        // Selected contact preview
        if (
            selectedContactName.isNotBlank() &&
            selectedContactPhone.isNotBlank()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Selected Phone Contact")

                    Text(selectedContactName)
                    Text(selectedContactPhone)

                    Button(
                        onClick = {
                            val alreadyExists = contacts.any {
                                it.phone == selectedContactPhone
                            }

                            if (!alreadyExists) {
                                onSave(
                                    contacts + EmergencyContact(
                                        id = UUID.randomUUID().toString(),
                                        name = selectedContactName,
                                        phone = selectedContactPhone
                                    )
                                )
                            }

                            onClearSelectedContact()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Selected Contact")
                    }

                    TextButton(
                        onClick = onClearSelectedContact
                    ) {
                        Text("Cancel")
                    }
                }
            }
        }

        HorizontalDivider()

        Text(
            "Saved Contacts (${contacts.size})",
            style = MaterialTheme.typography.titleMedium
        )

        if (contacts.isEmpty()) {
            Text("No emergency contacts added yet.")
        }

        // Contact cards
        contacts.forEach { contact ->

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        contact.name,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(contact.phone)

                    if (contact.isPrimary) {
                        Text(
                            "PRIMARY CONTACT",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Direct call button
                    Button(
                        onClick = {
                            onCallContact(contact.phone)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("📞 Call ${contact.name}")
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {

                        TextButton(
                            onClick = {
                                name = contact.name
                                phone = contact.phone
                                editingId = contact.id
                            }
                        ) {
                            Text("Edit")
                        }

                        TextButton(
                            onClick = {
                                onSave(
                                    contacts.filterNot {
                                        it.id == contact.id
                                    }
                                )

                                if (editingId == contact.id) {
                                    name = ""
                                    phone = ""
                                    editingId = null
                                }
                            }
                        ) {
                            Text("Delete")
                        }

                        TextButton(
                            onClick = {
                                onSave(
                                    contacts.map {
                                        it.copy(
                                            isPrimary = it.id == contact.id
                                        )
                                    }
                                )
                            }
                        ) {
                            Text("Make Primary")
                        }
                    }
                }
            }
        }
    }
}
