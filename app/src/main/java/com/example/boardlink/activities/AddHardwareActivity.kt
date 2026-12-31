package com.example.boardlink.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.databinding.ActivityAddHardwareBinding
import com.example.boardlink.models.HardwareItem
import com.example.boardlink.utils.Permissions
import com.example.boardlink.utils.setItems
import com.example.boardlink.utils.toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

/**
 * One form for adding and editing hardware.
 * If the screen is opened with a "hardwareId", it is in edit mode (managers only).
 */
class AddHardwareActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddHardwareBinding
    private val db = FirebaseFirestore.getInstance()

    private var editId: String? = null // null = adding a new record
    private var role = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddHardwareBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Fill the dropdowns
        binding.spinnerBoardFamily.setItems(HardwareItem.FAMILIES)
        binding.spinnerProtocol.setItems(HardwareItem.PROTOCOLS)
        binding.spinnerAvailability.setItems(HardwareItem.AVAILABILITY)
        binding.spinnerMaintenance.setItems(HardwareItem.MAINTENANCE)

        binding.linkBack.setOnClickListener { finish() }

        // If an id was sent to this screen, we are editing an existing record
        editId = intent.getStringExtra("hardwareId")
        val id = editId
        if (id != null) {
            binding.tvTitle.text = "Edit Hardware"
            binding.btnSaveHardware.text = "Update hardware"
            loadForEdit(id)
        }

        // Save stays disabled until we know the role (it decides if approval is needed)
        binding.btnSaveHardware.isEnabled = false
        Permissions.loadRole { loadedRole ->
            role = loadedRole
            if (id != null && !Permissions.canManage(role)) {
                toast("Only Admin or Lab Staff can edit hardware")
                finish()
            } else {
                binding.btnSaveHardware.isEnabled = true
            }
        }

        binding.btnSaveHardware.setOnClickListener { validateAndSave() }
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
                binding.etHardwareName.setText(item.hardwareName)
                binding.etModel.setText(item.model)
                binding.etSerialNumber.setText(item.serialNumber)
                // indexOf finds the position of the saved value in the dropdown list
                binding.spinnerBoardFamily.setSelection(
                    HardwareItem.FAMILIES.indexOf(item.boardFamily).coerceAtLeast(0)
                )
                binding.spinnerProtocol.setSelection(
                    HardwareItem.PROTOCOLS.indexOf(item.protocol).coerceAtLeast(0)
                )
                binding.spinnerAvailability.setSelection(
                    HardwareItem.AVAILABILITY.indexOf(item.availabilityStatus).coerceAtLeast(0)
                )
                binding.spinnerMaintenance.setSelection(
                    HardwareItem.MAINTENANCE.indexOf(item.maintenanceStatus).coerceAtLeast(0)
                )
            }
            .addOnFailureListener { error ->
                toast("Unable to load record: ${error.message}")
                finish()
            }
    }

    /** Step 1: check the fields. Step 2: check for a duplicate serial number. Step 3: save. */
    private fun validateAndSave() {
        val name = binding.etHardwareName.text.toString().trim()
        val model = binding.etModel.text.toString().trim()
        val serial = binding.etSerialNumber.text.toString().trim()

        // Step 1: required fields
        if (name.isEmpty()) {
            binding.etHardwareName.error = "Hardware name is required"
            binding.etHardwareName.requestFocus()
            return
        }
        if (model.isEmpty()) {
            binding.etModel.error = "Model is required"
            binding.etModel.requestFocus()
            return
        }
        if (serial.isEmpty()) {
            binding.etSerialNumber.error = "Serial number is required"
            binding.etSerialNumber.requestFocus()
            return
        }

        val serialKey = serial.uppercase() // "esp-1" and "ESP-1" count as the same
        binding.btnSaveHardware.isEnabled = false // stops double taps

        // Step 2: duplicate check. When editing, the record itself does not count.
        db.collection(HardwareItem.COLLECTION)
            .whereEqualTo("serialNumberKey", serialKey)
            .get()
            .addOnSuccessListener { result ->
                if (result.documents.any { it.id != editId }) {
                    binding.etSerialNumber.error = "This hardware ID already exists"
                    binding.btnSaveHardware.isEnabled = true
                    return@addOnSuccessListener
                }

                // Step 3: the data to save
                val data = hashMapOf<String, Any>(
                    "hardwareName" to name,
                    "model" to model,
                    "boardFamily" to binding.spinnerBoardFamily.selectedItem.toString(),
                    "protocol" to binding.spinnerProtocol.selectedItem.toString(),
                    "serialNumber" to serial,
                    "serialNumberKey" to serialKey,
                    "availabilityStatus" to binding.spinnerAvailability.selectedItem.toString(),
                    "maintenanceStatus" to binding.spinnerMaintenance.selectedItem.toString(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )

                val id = editId
                if (id == null) saveNew(data) else saveChanges(id, data)
            }
            .addOnFailureListener { error ->
                binding.btnSaveHardware.isEnabled = true
                toast("Unable to check duplicate ID: ${error.message}")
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
                toast(if (approved) "Hardware added successfully" else "Hardware added. Waiting for approval")
                finish()
            }
            .addOnFailureListener { error -> saveFailed(error.message) }
    }

    private fun saveChanges(id: String, data: HashMap<String, Any>) {
        db.collection(HardwareItem.COLLECTION).document(id).update(data)
            .addOnSuccessListener {
                toast("Hardware updated")
                finish()
            }
            .addOnFailureListener { error -> saveFailed(error.message) }
    }

    private fun saveFailed(message: String?) {
        binding.btnSaveHardware.isEnabled = true
        toast("Save failed: $message")
    }
}