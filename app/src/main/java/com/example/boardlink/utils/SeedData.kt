package com.example.boardlink.utils

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/** One-time helper: adds sample boards and requests. Run it as an admin. */
object SeedData {

    fun run(context: Context) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()
        val batch = db.batch()

        val boards = listOf<Map<String, Any>>(
            mapOf("name" to "Arduino Uno R3", "type" to "Microcontroller",
                "location" to "Lab A, Shelf 1", "quantity" to 10, "status" to "AVAILABLE"),
            mapOf("name" to "Raspberry Pi 4", "type" to "Single-board computer",
                "location" to "Lab A, Shelf 2", "quantity" to 5, "status" to "AVAILABLE"),
            mapOf("name" to "ESP32 DevKit", "type" to "Wi-Fi microcontroller",
                "location" to "Lab B, Shelf 1", "quantity" to 8, "status" to "IN_USE"),
            mapOf("name" to "STM32 Nucleo", "type" to "Microcontroller",
                "location" to "Lab B, Shelf 3", "quantity" to 2, "status" to "MAINTENANCE")
        )
        boards.forEachIndexed { i, data ->
            batch.set(db.collection("boards").document("board${i + 1}"), data)
        }

        val requests = listOf<Map<String, Any>>(
            mapOf("title" to "2 Arduino boards for sensor project", "board" to "Arduino Uno R3",
                "requestedBy" to uid, "requestedByName" to "Demo Developer", "status" to "PENDING"),
            mapOf("title" to "Raspberry Pi for camera test", "board" to "Raspberry Pi 4",
                "requestedBy" to uid, "requestedByName" to "Demo Developer", "status" to "APPROVED"),
            mapOf("title" to "ESP32 for Wi-Fi demo", "board" to "ESP32 DevKit",
                "requestedBy" to uid, "requestedByName" to "Demo Developer", "status" to "PENDING")
        )
        requests.forEachIndexed { i, data ->
            batch.set(db.collection("requests").document("request${i + 1}"), data)
        }

        batch.commit()
            .addOnSuccessListener { context.toast("Sample data added") }
            .addOnFailureListener { e -> context.toast("Error: ${e.message}") }
    }
}