
package com.example.boardlink.models

data class HardwareItem(
    var id: String = "",
    var hardwareName: String = "",
    var model: String = "",
    var boardFamily: String = "",
    var protocol: String = "",
    var serialNumber: String = "",
    var availabilityStatus: String = "Available",
    var maintenanceStatus: String = "Operational"
)
