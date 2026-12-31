package com.example.boardlink.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.databinding.ActivityHardwareDetailsBinding
import com.example.boardlink.models.HardwareItem
import com.example.boardlink.utils.Permissions
import com.example.boardlink.utils.show
import com.example.boardlink.utils.toast
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

/** Details of one hardware record. Admin and Lab Staff also get action buttons. */
class HardwareDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHardwareDetailsBinding
    private val db = FirebaseFirestore.getInstance()

    private var hardwareId = ""
    private var role = ""
    private var item: HardwareItem? = null // the record being shown

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHardwareDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // The list screen sends us the id of the record to show
        hardwareId = intent.getStringExtra("hardwareId") ?: ""
        if (hardwareId.isBlank()) {
            toast("Hardware ID missing")
            finish()
            return
        }

        binding.linkBack.setOnClickListener { finish() }

        // Edit opens the same form used for adding, with this record's id
        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, AddHardwareActivity::class.java)
            intent.putExtra("hardwareId", hardwareId)
            startActivity(intent)
        }
        binding.btnApprove.setOnClickListener {
            updateFields(mapOf("approvalStatus" to "APPROVED"), "Hardware approved")
        }
        binding.btnMaintenance.setOnClickListener { chooseMaintenance() }
        binding.btnArchive.setOnClickListener { confirmArchive() }

        // The role decides which buttons are shown
        Permissions.loadRole { loadedRole ->
            role = loadedRole
            showButtons()
        }
    }

    // Load in onStart so the screen refreshes after coming back from Edit
    override fun onStart() {
        super.onStart()
        loadHardware()
    }

    /** Reads the record from Firestore and shows it on the screen. */
    private fun loadHardware() {
        db.collection(HardwareItem.COLLECTION).document(hardwareId).get()
            .addOnSuccessListener { doc ->
                val loaded = HardwareItem.from(doc)
                if (!doc.exists() || loaded == null) {
                    toast("Hardware record not found")
                    finish()
                    return@addOnSuccessListener
                }
                item = loaded

                binding.tvDetailName.text = loaded.hardwareName
                binding.tvDetailModel.text = "Model: ${loaded.model}"
                binding.tvDetailBoard.text = "Board family: ${loaded.boardFamily}"
                binding.tvDetailProtocol.text = "Protocol: ${loaded.protocol}"
                binding.tvDetailSerial.text = "Serial / ID: ${loaded.serialNumber}"
                binding.tvDetailAvailability.text = "Availability: ${loaded.availabilityStatus}"
                binding.tvDetailMaintenance.text = "Maintenance: ${loaded.maintenanceStatus}"

                var status = if (loaded.approvalStatus == "PENDING") "Waiting for approval" else "Approved"
                if (loaded.archived) status += " • Archived"
                binding.tvDetailStatus.text = "Status: $status"

                showButtons()
            }
            .addOnFailureListener { error ->
                toast("Unable to load details: ${error.message}")
            }
    }

    /** Buttons are shown only to Admin / Lab Staff, and only when they make sense. */
    private fun showButtons() {
        val current = item ?: return // wait until the record is loaded
        val manager = Permissions.canManage(role)

        binding.btnEdit.show(manager)
        binding.btnMaintenance.show(manager)
        binding.btnApprove.show(manager && current.approvalStatus != "APPROVED")
        binding.btnArchive.show(manager)
        binding.btnArchive.text = if (current.archived) "Restore hardware" else "Archive hardware"
    }

    /** Shows a list of maintenance statuses to choose from. */
    private fun chooseMaintenance() {
        AlertDialog.Builder(this)
            .setTitle("Maintenance status")
            .setItems(HardwareItem.MAINTENANCE.toTypedArray()) { _, which ->
                updateFields(
                    mapOf("maintenanceStatus" to HardwareItem.MAINTENANCE[which]),
                    "Maintenance status updated"
                )
            }
            .show()
    }

    /** Asks "are you sure?" before archiving or restoring. */
    private fun confirmArchive() {
        val archiving = item?.archived == false
        AlertDialog.Builder(this)
            .setTitle(if (archiving) "Archive this hardware?" else "Restore this hardware?")
            .setMessage(
                if (archiving) "Developers will no longer see it. You can restore it later."
                else "Developers will be able to see it again."
            )
            .setPositiveButton(if (archiving) "Archive" else "Restore") { _, _ ->
                updateFields(
                    mapOf("archived" to archiving),
                    if (archiving) "Hardware archived" else "Hardware restored"
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /** One helper for every change: saves the fields, then reloads the screen. */
    private fun updateFields(changes: Map<String, Any>, message: String) {
        val data = HashMap<String, Any>(changes)
        data["updatedAt"] = FieldValue.serverTimestamp()

        db.collection(HardwareItem.COLLECTION).document(hardwareId).update(data)
            .addOnSuccessListener {
                toast(message)
                loadHardware()
            }
            .addOnFailureListener { error ->
                toast("Action failed: ${error.message}")
            }
    }
}