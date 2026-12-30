
package com.example.boardlink.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import com.example.boardlink.R
import com.example.boardlink.models.HardwareItem
import com.google.firebase.firestore.FirebaseFirestore

class AddHardwareActivity : BaseActivity() {

    private val db = FirebaseFirestore.getInstance()

    private lateinit var etName: EditText
    private lateinit var etModel: EditText
    private lateinit var etSerial: EditText
    private lateinit var spinnerBoard: Spinner
    private lateinit var spinnerProtocol: Spinner
    private lateinit var spinnerAvailability: Spinner
    private lateinit var spinnerMaintenance: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_hardware)

        etName = findViewById(R.id.etHardwareName)
        etModel = findViewById(R.id.etModel)
        etSerial = findViewById(R.id.etSerialNumber)

        spinnerBoard = findViewById(R.id.spinnerBoardFamily)
        spinnerProtocol = findViewById(R.id.spinnerProtocol)
        spinnerAvailability = findViewById(R.id.spinnerAvailability)
        spinnerMaintenance = findViewById(R.id.spinnerMaintenance)

        setupSpinner(spinnerBoard, listOf(
            "Arduino",
            "ESP32",
            "Raspberry Pi",
            "STM32",
            "Other"
        ))

        setupSpinner(spinnerProtocol, listOf(
            "Wi-Fi", "Bluetooth", "BLE", "MQTT",
            "I2C", "SPI", "UART", "USB"
        ))

        setupSpinner(spinnerAvailability, listOf(
            "Available", "Unavailable", "Reserved"
        ))

        setupSpinner(spinnerMaintenance, listOf(
            "Operational",
            "Under Maintenance",
            "Maintenance Required"
        ))

        findViewById<Button>(R.id.btnSaveHardware)
            .setOnClickListener {
                validateAndSave()
            }
    }

    private fun setupSpinner(
        spinner: Spinner,
        values: List<String>
    ) {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            values
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinner.adapter = adapter
    }

    private fun validateAndSave() {

        val name = etName.text.toString().trim()
        val model = etModel.text.toString().trim()
        val serial = etSerial.text.toString().trim()

        if (name.isEmpty()) {
            etName.error = "Hardware name is required"
            etName.requestFocus()
            return
        }

        if (model.isEmpty()) {
            etModel.error = "Model is required"
            etModel.requestFocus()
            return
        }

        if (serial.isEmpty()) {
            etSerial.error = "Serial number is required"
            etSerial.requestFocus()
            return
        }

        val serialKey = serial.uppercase()

        val hardware = HardwareItem(
            hardwareName = name,
            model = model,
            boardFamily = spinnerBoard.selectedItem.toString(),
            protocol = spinnerProtocol.selectedItem.toString(),
            serialNumber = serial,
            availabilityStatus =
                spinnerAvailability.selectedItem.toString(),
            maintenanceStatus =
                spinnerMaintenance.selectedItem.toString()
        )

        val saveButton = findViewById<Button>(R.id.btnSaveHardware)
        saveButton.isEnabled = false

        db.collection("hardware_inventory")
            .whereEqualTo("serialNumberKey", serialKey)
            .get()
            .addOnSuccessListener { result ->

                if (!result.isEmpty) {
                    etSerial.error = "This hardware ID already exists"
                    saveButton.isEnabled = true
                    return@addOnSuccessListener
                }

                val data = hashMapOf(
                    "hardwareName" to hardware.hardwareName,
                    "model" to hardware.model,
                    "boardFamily" to hardware.boardFamily,
                    "protocol" to hardware.protocol,
                    "serialNumber" to hardware.serialNumber,
                    "serialNumberKey" to serialKey,
                    "availabilityStatus" to hardware.availabilityStatus,
                    "maintenanceStatus" to hardware.maintenanceStatus
                )

                db.collection("hardware_inventory")
                    .add(data)
                    .addOnSuccessListener {
                        Toast.makeText(
                            this,
                            "Hardware added successfully",
                            Toast.LENGTH_SHORT
                        ).show()

                        finish()
                    }
                    .addOnFailureListener { error ->
                        saveButton.isEnabled = true
                        Toast.makeText(
                            this,
                            "Save failed: ${error.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
            .addOnFailureListener { error ->
                saveButton.isEnabled = true
                Toast.makeText(
                    this,
                    "Unable to check duplicate ID: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
