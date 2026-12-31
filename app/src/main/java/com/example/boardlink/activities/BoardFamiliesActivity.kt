package com.example.boardlink.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.boardlink.adapters.BoardFamilyAdapter
import com.example.boardlink.databinding.ActivityBoardFamiliesBinding
import com.example.boardlink.models.BoardFamily
import com.example.boardlink.utils.Permissions
import com.example.boardlink.utils.onSelect
import com.example.boardlink.utils.setItems
import com.example.boardlink.utils.show
import com.example.boardlink.utils.toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

 // Everyone can view. Only Admin and Lab Staff can add, and see archived families.

class BoardFamiliesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBoardFamiliesBinding
    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null

    private var allFamilies = listOf<BoardFamily>() // everything from Firestore
    private var role = ""
    private var roleLoaded = false
    private var dataLoaded = false

    private val adapter = BoardFamilyAdapter { family ->
        val intent = Intent(this, BoardFamilyDetailActivity::class.java)
        intent.putExtra(BoardFamily.EXTRA_ID, family.id)
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBoardFamiliesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerFamilies.layoutManager = LinearLayoutManager(this) //vertically
        binding.recyclerFamilies.adapter = adapter

        binding.linkBack.setOnClickListener { finish() }
        binding.buttonAdd.setOnClickListener {
            startActivity(Intent(this, AddBoardFamilyActivity::class.java))
        }
        binding.buttonSample.setOnClickListener { addSampleData() }

        // Filters: the first item of each dropdown means "show everything"
        binding.spinnerProtocol.setItems(listOf("All protocols") + BoardFamily.PROTOCOLS)
        binding.spinnerAvailability.setItems(
            listOf("All availability") + BoardFamily.AVAILABILITY.map { BoardFamily.labelOf(it) }
        )
        binding.inputSearch.doAfterTextChanged { applyFilters() }
        binding.checkArchived.setOnCheckedChangeListener { _, _ -> applyFilters() } // Receives two parameter but we are not using them
        binding.spinnerProtocol.onSelect { applyFilters() }
        binding.spinnerAvailability.onSelect { applyFilters() }

        Permissions.loadRole { loadedRole ->
            role = loadedRole
            roleLoaded = true
            binding.buttonAdd.show(Permissions.canManage(role))
            binding.checkArchived.show(Permissions.canManage(role))
            applyFilters()
        }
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
            allFamilies = snap.documents.map { BoardFamily.from(it) }.sortedBy { it.name.lowercase() }
            dataLoaded = true
            applyFilters()
        }
    }

    override fun onStop() {
        super.onStop()
        listener?.remove()
    }

    /** Step 1: what this role may see. Step 2: search and filters. Step 3: draw the list. */
    private fun applyFilters() {
        if (!dataLoaded || !roleLoaded) return

        val manager = Permissions.canManage(role)
        val showArchived = manager && binding.checkArchived.isChecked
        val visible = allFamilies.filter { showArchived || !it.archived }

        val query = binding.inputSearch.text.toString().trim().lowercase()
        val protocol = binding.spinnerProtocol.selectedItemPosition       // 0 means "All"
        val availability = binding.spinnerAvailability.selectedItemPosition

        val shown = visible.filter { family ->
            val matchesSearch = query.isEmpty() ||
                    family.name.lowercase().contains(query) ||
                    family.model.lowercase().contains(query)
            matchesSearch &&
                    (protocol == 0 || family.protocol == BoardFamily.PROTOCOLS[protocol - 1]) &&
                    (availability == 0 || family.availability == BoardFamily.AVAILABILITY[availability - 1])
        }

        adapter.submit(shown)
        val availableCount = visible.count { it.availability == "AVAILABLE" }
        binding.textCount.text = "${shown.size} of ${visible.size} board families • $availableCount available"
        binding.recyclerFamilies.show(shown.isNotEmpty())
        binding.layoutEmpty.show(shown.isEmpty())

        // Empty state: different message when there is no data and when nothing matches
        if (visible.isEmpty()) {
            binding.textEmptyTitle.text = "No board families yet"
            binding.textEmptyHint.text =
                if (manager) "Tap “+ Add board family” to create one, or load a few samples."
                else "Admin or Lab Staff will add board families here."
            binding.buttonSample.show(manager)
        } else {
            binding.textEmptyTitle.text = "No matching board families"
            binding.textEmptyHint.text = "Try a different search or filter."
            binding.buttonSample.show(false)
        }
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
            .addOnSuccessListener {
                binding.buttonSample.isEnabled = true
                toast("Sample data added")
            }
            .addOnFailureListener { e ->
                binding.buttonSample.isEnabled = true
                toast("Error: ${e.message}")
            }
    }
}
