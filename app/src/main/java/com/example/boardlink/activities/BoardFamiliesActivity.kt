package com.example.boardlink.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.boardlink.adapters.BoardFamilyAdapter
import com.example.boardlink.databinding.ActivityBoardFamiliesBinding
import com.example.boardlink.models.BoardFamily
import com.example.boardlink.utils.show
import com.example.boardlink.utils.toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

/** List of all board families. Updates by itself when the data changes. */
class BoardFamiliesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBoardFamiliesBinding
    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null

    private val adapter = BoardFamilyAdapter { family ->
        val intent = Intent(this, BoardFamilyDetailActivity::class.java)
        intent.putExtra(BoardFamily.EXTRA_ID, family.id)
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBoardFamiliesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerFamilies.layoutManager = LinearLayoutManager(this)
        binding.recyclerFamilies.adapter = adapter

        binding.linkBack.setOnClickListener { finish() }
        binding.buttonAdd.setOnClickListener {
            startActivity(Intent(this, AddBoardFamilyActivity::class.java))
        }
        binding.buttonSample.setOnClickListener { addSampleData() }
    }

    // Listen only while the screen is visible
    override fun onStart() {
        super.onStart()
        binding.loadingView.root.show(true)
        listener = db.collection(BoardFamily.COLLECTION).addSnapshotListener { snap, e ->
            binding.loadingView.root.show(false)
            if (e != null || snap == null) {
                toast("Could not load board families: ${e?.message}")
                return@addSnapshotListener
            }
            val list = snap.documents.map { BoardFamily.from(it) }.sortedBy { it.name.lowercase() }
            adapter.submit(list)
            binding.textCount.text = "${list.size} board families"
            binding.recyclerFamilies.show(list.isNotEmpty())
            binding.layoutEmpty.show(list.isEmpty())
        }
    }

    override fun onStop() {
        super.onStop()
        listener?.remove()
    }

    /** Adds 4 example families so the screens can be tried quickly. */
    private fun addSampleData() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val samples = listOf(
            listOf("Arduino", "Uno R3", "UART", "Beginner board for sensors and small projects.", "AVAILABLE"),
            listOf("Raspberry Pi", "Pi 4 Model B", "SPI", "Small Linux computer for cameras and servers.", "LIMITED"),
            listOf("ESP32", "DevKit V1", "Wi-Fi", "Wi-Fi and Bluetooth board for IoT demos.", "AVAILABLE"),
            listOf("STM32", "Nucleo F401RE", "CAN", "ARM board for motor and automotive work.", "UNAVAILABLE")
        )
        val batch = db.batch()
        for (s in samples) {
            val data = BoardFamily.newData(uid, s[0], s[1], s[2], s[3], s[4])
            batch.set(db.collection(BoardFamily.COLLECTION).document(), data)
        }
        binding.buttonSample.isEnabled = false
        batch.commit()
            .addOnSuccessListener { toast("Sample data added") }
            .addOnFailureListener { e ->
                binding.buttonSample.isEnabled = true
                toast("Error: ${e.message}")
            }
    }
}
