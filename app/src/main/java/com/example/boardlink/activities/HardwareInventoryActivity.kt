package com.example.boardlink.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.boardlink.adapters.HardwareAdapter
import com.example.boardlink.databinding.ActivityHardwareInventoryBinding
import com.example.boardlink.models.HardwareItem
import com.example.boardlink.utils.Permissions
import com.example.boardlink.utils.onSelect
import com.example.boardlink.utils.setItems
import com.example.boardlink.utils.show
import com.example.boardlink.utils.toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

/**
 * Hardware list for every role.
 * Developers see approved hardware. Admin and Lab Staff also see pending and archived hardware.
 */
class HardwareInventoryActivity : AppCompatActivity() {

    // binding gives direct access to every view in activity_hardware_inventory.xml
    private lateinit var binding: ActivityHardwareInventoryBinding
    private lateinit var adapter: HardwareAdapter

    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null

    private val shownList = mutableListOf<HardwareItem>() // rows on the screen
    private var allItems = listOf<HardwareItem>()         // everything from Firestore
    private val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    private var role = ""
    private var roleLoaded = false   // true when we know the user's role
    private var dataLoaded = false   // true when Firestore data has arrived

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHardwareInventoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // List: tapping a row opens the details screen
        adapter = HardwareAdapter(shownList) { item ->
            val intent = Intent(this, HardwareDetailsActivity::class.java)
            intent.putExtra("hardwareId", item.id)
            startActivity(intent)
        }
        binding.recyclerHardware.layoutManager = LinearLayoutManager(this)
        binding.recyclerHardware.adapter = adapter

        // Buttons
        binding.linkBack.setOnClickListener { finish() }
        binding.btnAddHardware.setOnClickListener {
            startActivity(Intent(this, AddHardwareActivity::class.java))
        }

        // Filters: the first item of each dropdown means "show everything"
        binding.spinnerFamilyFilter.setItems(listOf("All board families") + HardwareItem.FAMILIES)
        binding.spinnerProtocolFilter.setItems(listOf("All protocols") + HardwareItem.PROTOCOLS)
        binding.spinnerAvailabilityFilter.setItems(listOf("All availability") + HardwareItem.AVAILABILITY)
        binding.spinnerMaintenanceFilter.setItems(listOf("All maintenance") + HardwareItem.MAINTENANCE)

        // Every change in search or filters redraws the list
        binding.etSearch.doAfterTextChanged { applyFilters() }
        binding.checkArchived.setOnCheckedChangeListener { _, _ -> applyFilters() }
        binding.spinnerFamilyFilter.onSelect { applyFilters() }
        binding.spinnerProtocolFilter.onSelect { applyFilters() }
        binding.spinnerAvailabilityFilter.onSelect { applyFilters() }
        binding.spinnerMaintenanceFilter.onSelect { applyFilters() }

        // Find out the role first. It decides what the user may see.
        Permissions.loadRole { loadedRole ->
            role = loadedRole
            roleLoaded = true
            // only managers (Admin / Lab Staff) can see archived records
            binding.checkArchived.show(Permissions.canManage(role))
            applyFilters()
        }
    }

    // Start listening to Firestore when the screen becomes visible
    override fun onStart() {
        super.onStart()
        listener = db.collection(HardwareItem.COLLECTION)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    toast("Failed to load inventory: ${error?.message}")
                    return@addSnapshotListener
                }
                allItems = snapshot.documents
                    .mapNotNull { HardwareItem.from(it) }
                    .sortedBy { it.hardwareName.lowercase() }
                dataLoaded = true
                applyFilters()
            }
    }

    // Stop listening when the screen is hidden (saves battery and data)
    override fun onStop() {
        super.onStop()
        listener?.remove()
    }

    /** Step 1: what this role may see. Step 2: search and filters. Step 3: draw the list. */
    private fun applyFilters() {
        // wait until both the role and the data are ready
        if (!dataLoaded || !roleLoaded) return

        // Step 1: records this user is allowed to see
        val showArchived = Permissions.canManage(role) && binding.checkArchived.isChecked
        val visible = allItems.filter { it.visibleTo(role, uid) && (showArchived || !it.archived) }
        binding.tvSummary.text = HardwareItem.summary(visible)

        // Step 2: apply search text and dropdown filters (position 0 means "All")
        val query = binding.etSearch.text.toString().trim().lowercase()
        val family = binding.spinnerFamilyFilter.selectedItemPosition
        val protocol = binding.spinnerProtocolFilter.selectedItemPosition
        val availability = binding.spinnerAvailabilityFilter.selectedItemPosition
        val maintenance = binding.spinnerMaintenanceFilter.selectedItemPosition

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

        // Step 3: draw the list, or show the empty message
        shownList.clear()
        shownList.addAll(shown)
        adapter.notifyDataSetChanged()

        binding.recyclerHardware.show(shown.isNotEmpty())
        binding.tvEmpty.show(shown.isEmpty())
        binding.tvEmpty.text = if (visible.isEmpty()) {
            "No hardware available. Add your first hardware."
        } else {
            "No hardware matches your search or filters."
        }
    }
}