package com.agam.disastershield.data.repository

import com.agam.disastershield.data.local.dao.EmergencyContactDao
import com.agam.disastershield.data.local.mapper.toEmergencyContact
import com.agam.disastershield.data.local.mapper.toEntity
import com.agam.disastershield.data.model.EmergencyContact
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class EmergencyContactRepository(
    private val contactDao: EmergencyContactDao,
    private val firestore: FirebaseFirestore
) {
    fun getAllContacts(): Flow<List<EmergencyContact>> {
        return contactDao.getAllContacts().map { entities ->
            entities.map { it.toEmergencyContact() }
        }
    }

    suspend fun insertContact(contact: EmergencyContact) {
        contactDao.insertContact(contact.toEntity())
    }

    suspend fun updateContact(contact: EmergencyContact) {
        contactDao.updateContact(contact.toEntity())
    }

    suspend fun deleteContact(contactId: String) {
        contactDao.deleteContact(contactId)
    }

    suspend fun syncWithFirebase(userId: String) {
        try {
            // Fetch contacts from Firebase
            val contactsSnapshot = firestore.collection("users")
                .document(userId)
                .collection("emergency_contacts")
                .get()
                .await()

            val contacts = contactsSnapshot.documents.map { doc ->
                val data = doc.data ?: return@map null
                EmergencyContact(
                    id = doc.id,
                    name = data["name"] as? String ?: "",
                    phoneNumber = data["phoneNumber"] as? String ?: "",
                    relationship = data["relationship"] as? String,
                    isPrimary = data["isPrimary"] as? Boolean ?: false,
                    synced = true
                )
            }.filterNotNull()

            // Insert into local database
            contactDao.insertContacts(contacts.map { it.toEntity() })

            // Upload unsynced local contacts
            val unsyncedContacts = contactDao.getUnsyncedContacts()
            unsyncedContacts.forEach { entity ->
                val contact = entity.toEmergencyContact()
                firestore.collection("users")
                    .document(userId)
                    .collection("emergency_contacts")
                    .document(contact.id)
                    .set(mapOf(
                        "name" to contact.name,
                        "phoneNumber" to contact.phoneNumber,
                        "relationship" to contact.relationship,
                        "isPrimary" to contact.isPrimary
                    ))
                    .await()
                
                // Mark as synced
                contactDao.updateContact(entity.copy(synced = true))
            }
        } catch (e: Exception) {
            // Handle offline scenario
        }
    }
}

