package com.example.boardlink.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.boardlink.R
import com.example.boardlink.adapters.HardwareAdapter
import com.example.boardlink.models.HardwareItem
import com.example.boardlink.utils.Permissions
import com.example.boardlink.utils.onSelect
import com.example.boardlink.utils.setItems
import com.example.boardlink.utils.show
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

/**
 * Hardware list for every role.
 * Developers see approved hardware. Admin and Lab Staff also see pending and archived hardware.
 */
class HardwareInventoryActivity : BaseActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var tvSummary: TextView
    private lateinit var etSearch: EditText
    private lateinit var checkArchived: CheckBox
    private lateinit var spinnerFamily: Spinner
    private lateinit var spinnerProtocol: Spinner
    private lateinit var spinnerAvailability: Spinner
    private lateinit var spinnerMaintenance: Spinner
    private lateinit var adapter: HardwareAdapter

    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null

    private val shownList = mutableListOf<HardwareItem>() // rows on the screen
    private var allItems = listOf<HardwareItem>()         // everything from Firestore
    private val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    private var role = ""
    private var roleLoaded = false
    private var dataLoaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hardware_inventory)

        recyclerView = findViewById(R.id.recyclerHardware)
        tvEmpty = findViewById(R.id.tvEmpty)
        tvSummary = findViewById(R.id.tvSummary)
        etSearch = findViewById(R.id.etSearch)
        checkArchived = findViewById(R.id.checkArchived)
        spinnerFamily = findViewById(R.id.spinnerFamilyFilter)
        spinnerProtocol = findViewById(R.id.spinnerProtocolFilter)
        spinnerAvailability = findViewById(R.id.spinnerAvailabilityFilter)
        spinnerMaintenance = findViewById(R.id.spinnerMaintenanceFilter)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = HardwareAdapter(shownList) { item ->
            val intent = Intent(this, HardwareDetailsActivity::class.java)
            intent.putExtra("hardwareId", item.id)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        findViewById<Button>(R.id.btnAddHardware).setOnClickListener {
            startActivity(Intent(this, AddHardwareActivity::class.java))
        }

        // Filters: the first item of each dropdown means "show everything"
        spinnerFamily.setItems(listOf("All board families") + HardwareItem.FAMILIES)
        spinnerProtocol.setItems(listOf("All protocols") + HardwareItem.PROTOCOLS)
        spinnerAvailability.setItems(listOf("All availability") + HardwareItem.AVAILABILITY)
        spinnerMaintenance.setItems(listOf("All maintenance") + HardwareItem.MAINTENANCE)

        etSearch.doAfterTextChanged { applyFilters() }
        checkArchived.setOnCheckedChangeListener { _, _ -> applyFilters() }
        spinnerFamily.onSelect { applyFilters() }
        spinnerProtocol.onSelect { applyFilters() }
        spinnerAvailability.onSelect { applyFilters() }
        spinnerMaintenance.onSelect { applyFilters() }

        Permissions.loadRole { loadedRole ->
            role = loadedRole
            roleLoaded = true
            checkArchived.show(Permissions.canManage(role)) // only managers can see archived records
            applyFilters()
        }
    }

    override fun onStart() {
        super.onStart()
        listener = db.collection(HardwareItem.COLLECTION)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    Toast.makeText(this, "Failed to load inventory: ${error?.message}", Toast.LENGTH_LONG).show()
                    return@addSnapshotListener
                }
                allItems = snapshot.documents
                    .mapNotNull { HardwareItem.from(it) }
                    .sortedBy { it.hardwareName.lowercase() }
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

        val showArchived = Permissions.canManage(role) && checkArchived.isChecked
        val visible = allItems.filter { it.visibleTo(role, uid) && (showArchived || !it.archived) }
        tvSummary.text = HardwareItem.summary(visible)

        val query = etSearch.text.toString().trim().lowercase()
        val family = spinnerFamily.selectedItemPosition   // 0 means "All"
        val protocol = spinnerProtocol.selectedItemPosition
        val availability = spinnerAvailability.selectedItemPosition
        val maintenance = spinnerMaintenance.selectedItemPosition

        val shown = visible.filter { item ->
            val matchesSearch = query.isEmpty() ||
                    item.hardwareName.lowercase().contains(query) ||
                    item.model.lowercase().contains(query) ||
                    item.serialNumber.lowercase().contains(query)
            matchesSearch &&
                    (family == 0 || item.boardFamily == HardwareItem.FAMILIES[family - 1]) &&
                    (protocol == 0 || item.protocol == HardwareItem.PROTOCOLS[protocol - 1]) &&
                    (availability == 0 || item.availabilityStatus == HardwareItem.AVAILABILITY[availability - 1]) &&
                    (maintenance == 0 || item.maintenanceStatus == HardwareItem.MAINTENANCE[maintenance - 1])
        }

        shownList.clear()
        shownList.addAll(shown)
        adapter.notifyDataSetChanged()

        recyclerView.show(shown.isNotEmpty())
        tvEmpty.show(shown.isEmpty())
        tvEmpty.text = if (visible.isEmpty()) {
            "No hardware available. Add your first hardware."
        } else {
            "No hardware matches your search or filters."
        }
    }
}
