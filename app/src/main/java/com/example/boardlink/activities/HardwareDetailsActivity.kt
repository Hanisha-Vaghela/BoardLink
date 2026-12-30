package com.example.boardlink.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.boardlink.R
import com.example.boardlink.models.HardwareItem
import com.example.boardlink.utils.Permissions
import com.example.boardlink.utils.show
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

/** Details of one hardware record. Admin and Lab Staff also get action buttons. */
class HardwareDetailsActivity : BaseActivity() {

    private val db = FirebaseFirestore.getInstance()
    private var hardwareId = ""
    private var role = ""
    private var item: HardwareItem? = null

    private lateinit var btnEdit: Button
    private lateinit var btnApprove: Button
    private lateinit var btnMaintenance: Button
    private lateinit var btnArchive: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hardware_details)

        hardwareId = intent.getStringExtra("hardwareId") ?: ""
        if (hardwareId.isBlank()) {
            Toast.makeText(this, "Hardware ID missing", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        btnEdit = findViewById(R.id.btnEdit)
        btnApprove = findViewById(R.id.btnApprove)
        btnMaintenance = findViewById(R.id.btnMaintenance)
        btnArchive = findViewById(R.id.btnArchive)

        btnEdit.setOnClickListener {
            val intent = Intent(this, AddHardwareActivity::class.java)
            intent.putExtra("hardwareId", hardwareId)
            startActivity(intent)
        }
        btnApprove.setOnClickListener {
            updateFields(mapOf("approvalStatus" to "APPROVED"), "Hardware approved")
        }
        btnMaintenance.setOnClickListener { chooseMaintenance() }
        btnArchive.setOnClickListener { confirmArchive() }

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

    private fun loadHardware() {
        db.collection(HardwareItem.COLLECTION).document(hardwareId).get()
            .addOnSuccessListener { doc ->
                val loaded = HardwareItem.from(doc)
                if (!doc.exists() || loaded == null) {
                    Toast.makeText(this, "Hardware record not found", Toast.LENGTH_SHORT).show()
                    finish()
                    return@addOnSuccessListener
                }
                item = loaded

                findViewById<TextView>(R.id.tvDetailName).text = loaded.hardwareName
                findViewById<TextView>(R.id.tvDetailModel).text = "Model: ${loaded.model}"
                findViewById<TextView>(R.id.tvDetailBoard).text = "Board family: ${loaded.boardFamily}"
                findViewById<TextView>(R.id.tvDetailProtocol).text = "Protocol: ${loaded.protocol}"
                findViewById<TextView>(R.id.tvDetailSerial).text = "Serial / ID: ${loaded.serialNumber}"
                findViewById<TextView>(R.id.tvDetailAvailability).text = "Availability: ${loaded.availabilityStatus}"
                findViewById<TextView>(R.id.tvDetailMaintenance).text = "Maintenance: ${loaded.maintenanceStatus}"

                var status = if (loaded.approvalStatus == "PENDING") "Waiting for approval" else "Approved"
                if (loaded.archived) status += " • Archived"
                findViewById<TextView>(R.id.tvDetailStatus).text = "Status: $status"

                showButtons()
            }
            .addOnFailureListener { error ->
                Toast.makeText(this, "Unable to load details: ${error.message}", Toast.LENGTH_LONG).show()
            }
    }

    /** Buttons are shown only to Admin / Lab Staff, and only when they make sense. */
    private fun showButtons() {
        val current = item ?: return
        val manager = Permissions.canManage(role)

        btnEdit.show(manager)
        btnMaintenance.show(manager)
        btnApprove.show(manager && current.approvalStatus != "APPROVED")
        btnArchive.show(manager)
        btnArchive.text = if (current.archived) "Restore hardware" else "Archive hardware"
    }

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

    private fun updateFields(changes: Map<String, Any>, message: String) {
        val data = HashMap<String, Any>(changes)
        data["updatedAt"] = FieldValue.serverTimestamp()

        db.collection(HardwareItem.COLLECTION).document(hardwareId).update(data)
            .addOnSuccessListener {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                loadHardware()
            }
            .addOnFailureListener { error ->
                Toast.makeText(this, "Action failed: ${error.message}", Toast.LENGTH_LONG).show()
            }
    }
}
