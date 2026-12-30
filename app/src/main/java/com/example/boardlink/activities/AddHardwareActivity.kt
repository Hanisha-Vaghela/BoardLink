package com.example.boardlink.activities

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import com.example.boardlink.R
import com.example.boardlink.models.HardwareItem
import com.example.boardlink.utils.Permissions
import com.example.boardlink.utils.setItems
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

/**
 * One form for adding and editing hardware.
 * If the screen is opened with a "hardwareId", it is in edit mode (managers only).
 */
class AddHardwareActivity : BaseActivity() {

    private val db = FirebaseFirestore.getInstance()

    private lateinit var etName: EditText
    private lateinit var etModel: EditText
    private lateinit var etSerial: EditText
    private lateinit var spinnerBoard: Spinner
    private lateinit var spinnerProtocol: Spinner
    private lateinit var spinnerAvailability: Spinner
    private lateinit var spinnerMaintenance: Spinner
    private lateinit var saveButton: Button

    private var editId: String? = null // null = adding a new record
    private var role = ""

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
        saveButton = findViewById(R.id.btnSaveHardware)

        spinnerBoard.setItems(HardwareItem.FAMILIES)
        spinnerProtocol.setItems(HardwareItem.PROTOCOLS)
        spinnerAvailability.setItems(HardwareItem.AVAILABILITY)
        spinnerMaintenance.setItems(HardwareItem.MAINTENANCE)

        editId = intent.getStringExtra("hardwareId")
        val id = editId
        if (id != null) {
            findViewById<TextView>(R.id.tvTitle).text = "Edit Hardware"
            saveButton.text = "Update Hardware"
            loadForEdit(id)
        }

        // Save stays disabled until we know the role (it decides if approval is needed)
        saveButton.isEnabled = false
        Permissions.loadRole { loadedRole ->
            role = loadedRole
            if (id != null && !Permissions.canManage(role)) {
                Toast.makeText(this, "Only Admin or Lab Staff can edit hardware", Toast.LENGTH_LONG).show()
                finish()
            } else {
                saveButton.isEnabled = true
            }
        }

        saveButton.setOnClickListener { validateAndSave() }
    }

    /** Fills the form with the existing record. */
    private fun loadForEdit(id: String) {
        db.collection(HardwareItem.COLLECTION).document(id).get()
            .addOnSuccessListener { doc ->
                val item = HardwareItem.from(doc)
                if (item == null) {
                    finish()
                    return@addOnSuccessListener
                }
                etName.setText(item.hardwareName)
                etModel.setText(item.model)
                etSerial.setText(item.serialNumber)
                spinnerBoard.setSelection(HardwareItem.FAMILIES.indexOf(item.boardFamily).coerceAtLeast(0))
                spinnerProtocol.setSelection(HardwareItem.PROTOCOLS.indexOf(item.protocol).coerceAtLeast(0))
                spinnerAvailability.setSelection(HardwareItem.AVAILABILITY.indexOf(item.availabilityStatus).coerceAtLeast(0))
                spinnerMaintenance.setSelection(HardwareItem.MAINTENANCE.indexOf(item.maintenanceStatus).coerceAtLeast(0))
            }
            .addOnFailureListener { error ->
                Toast.makeText(this, "Unable to load record: ${error.message}", Toast.LENGTH_LONG).show()
                finish()
            }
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
        saveButton.isEnabled = false // stops double taps

        // Duplicate check. When editing, the record itself does not count as a duplicate.
        db.collection(HardwareItem.COLLECTION)
            .whereEqualTo("serialNumberKey", serialKey)
            .get()
            .addOnSuccessListener { result ->
                if (result.documents.any { it.id != editId }) {
                    etSerial.error = "This hardware ID already exists"
                    saveButton.isEnabled = true
                    return@addOnSuccessListener
                }

                val data = hashMapOf<String, Any>(
                    "hardwareName" to name,
                    "model" to model,
                    "boardFamily" to spinnerBoard.selectedItem.toString(),
                    "protocol" to spinnerProtocol.selectedItem.toString(),
                    "serialNumber" to serial,
                    "serialNumberKey" to serialKey,
                    "availabilityStatus" to spinnerAvailability.selectedItem.toString(),
                    "maintenanceStatus" to spinnerMaintenance.selectedItem.toString(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )

                val id = editId
                if (id == null) saveNew(data) else saveChanges(id, data)
            }
            .addOnFailureListener { error ->
                saveButton.isEnabled = true
                Toast.makeText(this, "Unable to check duplicate ID: ${error.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun saveNew(data: HashMap<String, Any>) {
        // Hardware added by a Developer waits for approval. Admin / Lab Staff are approved at once.
        val approved = Permissions.canManage(role)
        data["approvalStatus"] = if (approved) "APPROVED" else "PENDING"
        data["archived"] = false
        data["createdBy"] = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        data["createdAt"] = FieldValue.serverTimestamp()

        db.collection(HardwareItem.COLLECTION).add(data)
            .addOnSuccessListener {
                val message = if (approved) "Hardware added successfully" else "Hardware added. Waiting for approval"
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                finish()
            }
            .addOnFailureListener { error -> saveFailed(error.message) }
    }

    private fun saveChanges(id: String, data: HashMap<String, Any>) {
        db.collection(HardwareItem.COLLECTION).document(id).update(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Hardware updated", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { error -> saveFailed(error.message) }
    }

    private fun saveFailed(message: String?) {
        saveButton.isEnabled = true
        Toast.makeText(this, "Save failed: $message", Toast.LENGTH_LONG).show()
    }
}
