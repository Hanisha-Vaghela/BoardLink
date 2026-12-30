package com.example.boardlink.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.databinding.ActivityAddBoardFamilyBinding
import com.example.boardlink.models.BoardFamily
import com.example.boardlink.utils.Permissions
import com.example.boardlink.utils.Validator
import com.example.boardlink.utils.setItems
import com.example.boardlink.utils.show
import com.example.boardlink.utils.toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Form to add a board family, or to edit one when opened with an id.
 * Only Admin and Lab Staff can use it.
 */
class AddBoardFamilyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddBoardFamilyBinding
    private val db = FirebaseFirestore.getInstance()
    private var editId: String? = null // null = adding a new family

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddBoardFamilyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // The first protocol item is only a hint, so the user must choose a real one
        binding.spinnerProtocol.setItems(listOf("Select protocol") + BoardFamily.PROTOCOLS)
        binding.spinnerAvailability.setItems(BoardFamily.AVAILABILITY.map { BoardFamily.labelOf(it) })

        binding.linkBack.setOnClickListener { finish() }
        binding.buttonSave.setOnClickListener { save() }

        // Developers must not use this screen
        Permissions.loadRole { role ->
            if (!Permissions.canManage(role)) {
                toast("Only Admin or Lab Staff can do this")
                finish()
            }
        }

        editId = intent.getStringExtra(BoardFamily.EXTRA_ID)
        editId?.let {
            binding.textTitle.text = "Edit Board Family"
            binding.buttonSave.text = "Update board family"
            loadForEdit(it)
        }
    }

    /** Fills the form with the existing family. */
    private fun loadForEdit(id: String) {
        binding.loadingView.root.show(true)
        db.collection(BoardFamily.COLLECTION).document(id).get()
            .addOnSuccessListener { doc ->
                binding.loadingView.root.show(false)
                val family = BoardFamily.from(doc)
                binding.inputName.setText(family.name)
                binding.inputModel.setText(family.model)
                binding.inputDescription.setText(family.description)
                // +1 because item 0 of the protocol dropdown is the hint
                binding.spinnerProtocol.setSelection(BoardFamily.PROTOCOLS.indexOf(family.protocol) + 1)
                binding.spinnerAvailability.setSelection(
                    BoardFamily.AVAILABILITY.indexOf(family.availability).coerceAtLeast(0)
                )
            }
            .addOnFailureListener { e ->
                toast("Could not load: ${e.message}")
                finish()
            }
    }

    private fun save() {
        val name = Validator.text(binding.inputName)
        val model = Validator.text(binding.inputModel)
        val description = Validator.text(binding.inputDescription)

        if (name.length < 2) {
            binding.inputName.error = "Enter the board family name"
            binding.inputName.requestFocus()
            return
        }
        if (model.isEmpty()) {
            binding.inputModel.error = "Enter the model"
            binding.inputModel.requestFocus()
            return
        }
        if (binding.spinnerProtocol.selectedItemPosition == 0) {
            toast("Choose a protocol")
            return
        }
        if (description.isEmpty()) {
            binding.inputDescription.error = "Enter a short description"
            binding.inputDescription.requestFocus()
            return
        }

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val protocol = BoardFamily.PROTOCOLS[binding.spinnerProtocol.selectedItemPosition - 1]
        val availability = BoardFamily.AVAILABILITY[binding.spinnerAvailability.selectedItemPosition]

        setBusy(true) // also stops double taps on Save

        // Do not allow the same family name twice (the family being edited does not count)
        db.collection(BoardFamily.COLLECTION).whereEqualTo("nameLower", name.lowercase()).limit(2).get()
            .addOnSuccessListener { existing ->
                if (existing.documents.any { it.id != editId }) {
                    setBusy(false)
                    binding.inputName.error = "This board family already exists"
                    binding.inputName.requestFocus()
                    return@addOnSuccessListener
                }

                val id = editId
                if (id == null) {
                    val data = BoardFamily.newData(uid, name, model, protocol, description, availability)
                    db.collection(BoardFamily.COLLECTION).add(data)
                        .addOnSuccessListener {
                            toast("Board family added")
                            finish()
                        }
                        .addOnFailureListener { e -> saveFailed(e.message) }
                } else {
                    val changes = mapOf(
                        "name" to name,
                        "nameLower" to name.lowercase(),
                        "model" to model,
                        "protocol" to protocol,
                        "description" to description,
                        "availability" to availability,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    db.collection(BoardFamily.COLLECTION).document(id).update(changes)
                        .addOnSuccessListener {
                            toast("Board family updated")
                            finish()
                        }
                        .addOnFailureListener { e -> saveFailed(e.message) }
                }
            }
            .addOnFailureListener { e ->
                setBusy(false)
                toast("Error: ${e.message}")
            }
    }

    private fun saveFailed(message: String?) {
        setBusy(false)
        toast("Could not save: $message")
    }

    private fun setBusy(busy: Boolean) {
        binding.buttonSave.isEnabled = !busy
        binding.loadingView.root.show(busy)
    }
}
