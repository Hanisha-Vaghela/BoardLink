package com.example.boardlink.models

import android.content.Context
import androidx.core.content.ContextCompat
import com.example.boardlink.R
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue

/** One board family, stored in Firestore: boardFamilies/{id} */
data class BoardFamily(
    val id: String,
    val name: String,
    val model: String,
    val protocol: String,
    val description: String,
    val availability: String,
    val archived: Boolean = false
) {
    val availabilityLabel get() = labelOf(availability)

    /** Green, orange or red text colour for the availability. */
    fun availabilityColor(context: Context): Int {
        val color = when (availability) {
            "AVAILABLE" -> R.color.status_available
            "LIMITED" -> R.color.status_limited
            else -> R.color.status_unavailable
        }
        return ContextCompat.getColor(context, color)
    }

    companion object {
        const val COLLECTION = "boardFamilies"
        const val EXTRA_ID = "board_family_id"

        val PROTOCOLS = listOf("UART", "I2C", "SPI", "CAN", "USB", "Wi-Fi", "Bluetooth", "Ethernet")
        val AVAILABILITY = listOf("AVAILABLE", "LIMITED", "UNAVAILABLE")

        /** "AVAILABLE" -> "Available" */
        fun labelOf(key: String) = key.lowercase().replaceFirstChar { it.uppercase() }

        fun from(doc: DocumentSnapshot) = BoardFamily(
            id = doc.id,
            name = doc.getString("name") ?: "",
            model = doc.getString("model") ?: "",
            protocol = doc.getString("protocol") ?: "",
            description = doc.getString("description") ?: "",
            availability = doc.getString("availability") ?: "AVAILABLE",
            archived = doc.getBoolean("archived") ?: false
        )

        /** The data saved for a new board family (used by the form and the sample data). */
        fun newData(
            ownerId: String, name: String, model: String, protocol: String,
            description: String, availability: String
        ): Map<String, Any> = mapOf(
            "name" to name,
            "nameLower" to name.lowercase(), // used to find duplicates
            "model" to model,
            "protocol" to protocol,
            "description" to description,
            "availability" to availability,
            "archived" to false,
            "createdBy" to ownerId,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}
