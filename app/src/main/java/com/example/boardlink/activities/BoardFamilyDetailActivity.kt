package com.example.boardlink.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.databinding.ActivityBoardFamilyDetailBinding
import com.example.boardlink.models.BoardFamily
import com.example.boardlink.utils.Permissions
import com.example.boardlink.utils.show
import com.example.boardlink.utils.toast
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

/** Shows all details of one board family. Admin and Lab Staff also get Edit and Archive. */
class BoardFamilyDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBoardFamilyDetailBinding
    private val db = FirebaseFirestore.getInstance()
    private var familyId = ""
    private var role = ""
    private var family: BoardFamily? = null

    //run once setup the screen
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBoardFamilyDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.linkBack.setOnClickListener { finish() }

        familyId = intent.getStringExtra(BoardFamily.EXTRA_ID) ?: ""
        if (familyId.isEmpty()) {
            finish()
            return
        }

        binding.buttonEdit.setOnClickListener {
            val intent = Intent(this, AddBoardFamilyActivity::class.java)
            intent.putExtra(BoardFamily.EXTRA_ID, familyId)
            startActivity(intent)
        }
        binding.buttonArchive.setOnClickListener { confirmArchive() }

        Permissions.loadRole { loadedRole ->
            role = loadedRole
            showButtons()
        }
    }

    // Load in onStart so the screen refreshes after coming back from Edit
    override fun onStart() {
        super.onStart()
        loadFamily()
    }

    private fun loadFamily() {
        binding.loadingView.root.show(true)
        db.collection(BoardFamily.COLLECTION).document(familyId).get()
            .addOnSuccessListener { doc ->
                binding.loadingView.root.show(false)
                if (!doc.exists()) {
                    toast("This board family no longer exists")
                    finish()
                    return@addOnSuccessListener
                }
                val loaded = BoardFamily.from(doc)
                family = loaded
                binding.textName.text = loaded.name + if (loaded.archived) " (archived)" else ""
                binding.textAvailability.text = loaded.availabilityLabel
                binding.textAvailability.setTextColor(loaded.availabilityColor(this))
                binding.textModel.text = loaded.model
                binding.textProtocol.text = loaded.protocol
                binding.textDescription.text = loaded.description

                val created = doc.getTimestamp("createdAt")
                binding.textAdded.show(created != null)
                if (created != null) binding.textAdded.text = "Added on ${formatDate(created)}"

                showButtons()
            }
            .addOnFailureListener { e ->
                binding.loadingView.root.show(false)
                toast("Could not load details: ${e.message}")
            }
    }

    /** Edit and Archive are shown only to Admin and Lab Staff. */
    private fun showButtons() {
        val current = family ?: return
        val manager = Permissions.canManage(role)
        binding.buttonEdit.show(manager)
        binding.buttonArchive.show(manager)
        binding.buttonArchive.text = if (current.archived) "Restore board family" else "Archive board family"
    }

    private fun confirmArchive() {
        val archiving = family?.archived == false
        AlertDialog.Builder(this)
            .setTitle(if (archiving) "Archive this board family?" else "Restore this board family?")
            .setMessage(
                if (archiving) "Developers will no longer see it. You can restore it later."
                else "Developers will be able to see it again."
            )
            .setPositiveButton(if (archiving) "Archive" else "Restore") { _, _ -> setArchived(archiving) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setArchived(archived: Boolean) {
        db.collection(BoardFamily.COLLECTION).document(familyId)
            .update("archived", archived, "updatedAt", FieldValue.serverTimestamp())
            .addOnSuccessListener {
                toast(if (archived) "Board family archived" else "Board family restored")
                loadFamily()
            }
            .addOnFailureListener { e -> toast("Action failed: ${e.message}") }
    }

    private fun formatDate(time: Timestamp): String =
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(time.toDate())
}
