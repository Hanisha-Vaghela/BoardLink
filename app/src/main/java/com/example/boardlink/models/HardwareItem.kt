package com.example.boardlink.models

import com.example.boardlink.utils.Permissions
import com.google.firebase.firestore.DocumentSnapshot

/** One hardware record, stored in Firestore: hardware_inventory/{id} */
data class HardwareItem(
    var id: String = "",
    var hardwareName: String = "",
    var model: String = "",
    var boardFamily: String = "",
    var protocol: String = "",
    var serialNumber: String = "",
    var availabilityStatus: String = "Available",
    var maintenanceStatus: String = "Operational",
    // Added in Day 3. Older records without these fields count as approved and not archived.
    var approvalStatus: String = "APPROVED",   // PENDING until Admin / Lab Staff approves
    var archived: Boolean = false,
    var createdBy: String = ""
) {
    /**
     * Managers see everything. Developers do not see archived records, and see
     * a pending record only if they added it themselves.
     */
    fun visibleTo(role: String, uid: String): Boolean {
        if (Permissions.canManage(role)) return true
        if (archived) return false
        return approvalStatus == "APPROVED" || createdBy == uid
    }

    companion object {
        const val COLLECTION = "hardware_inventory"

        val FAMILIES = listOf("Arduino", "ESP32", "Raspberry Pi", "STM32", "Other")
        val PROTOCOLS = listOf("Wi-Fi", "Bluetooth", "BLE", "MQTT", "I2C", "SPI", "UART", "USB")
        val AVAILABILITY = listOf("Available", "Unavailable", "Reserved")
        val MAINTENANCE = listOf("Operational", "Under Maintenance", "Maintenance Required")

        fun from(doc: DocumentSnapshot): HardwareItem? =
            doc.toObject(HardwareItem::class.java)?.also { it.id = doc.id }

        /** "12 total • 8 available • 2 need maintenance • 1 pending approval" */
        fun summary(items: List<HardwareItem>): String {
            val available = items.count { it.availabilityStatus == "Available" }
            val needMaintenance = items.count { it.maintenanceStatus != "Operational" }
            val pending = items.count { it.approvalStatus == "PENDING" }
            var text = "${items.size} total • $available available • $needMaintenance need maintenance"
            if (pending > 0) text += " • $pending pending approval"
            return text
        }
    }
}
