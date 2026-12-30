
package com.example.boardlink.activities

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import com.example.boardlink.R
import com.google.firebase.firestore.FirebaseFirestore

class HardwareDetailsActivity : BaseActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hardware_details)

        val hardwareId = intent.getStringExtra("hardwareId")

        if (hardwareId.isNullOrBlank()) {
            Toast.makeText(this, "Hardware ID missing", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        db.collection("hardware_inventory")
            .document(hardwareId)
            .get()
            .addOnSuccessListener { document ->

                if (!document.exists()) {
                    Toast.makeText(
                        this,
                        "Hardware record not found",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                    return@addOnSuccessListener
                }

                findViewById<TextView>(R.id.tvDetailName).text =
                    document.getString("hardwareName") ?: "-"

                findViewById<TextView>(R.id.tvDetailModel).text =
                    document.getString("model") ?: "-"

                findViewById<TextView>(R.id.tvDetailBoard).text =
                    document.getString("boardFamily") ?: "-"

                findViewById<TextView>(R.id.tvDetailProtocol).text =
                    document.getString("protocol") ?: "-"

                findViewById<TextView>(R.id.tvDetailSerial).text =
                    document.getString("serialNumber") ?: "-"

                findViewById<TextView>(R.id.tvDetailAvailability).text =
                    document.getString("availabilityStatus") ?: "-"

                findViewById<TextView>(R.id.tvDetailMaintenance).text =
                    document.getString("maintenanceStatus") ?: "-"
            }
            .addOnFailureListener { error ->
                Toast.makeText(
                    this,
                    "Unable to load details: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
