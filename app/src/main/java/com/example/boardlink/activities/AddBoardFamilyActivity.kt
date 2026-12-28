package com.example.boardlink.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.databinding.ActivityAddBoardFamilyBinding
import com.example.boardlink.models.BoardFamily
import com.example.boardlink.utils.Validator
import com.example.boardlink.utils.show
import com.example.boardlink.utils.toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/** Form to add a new board family. */
class AddBoardFamilyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddBoardFamilyBinding
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddBoardFamilyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // The first protocol item is only a hint, so the user must choose a real one
        fillSpinner(binding.spinnerProtocol, listOf("Select protocol") + BoardFamily.PROTOCOLS)
        fillSpinner(binding.spinnerAvailability, BoardFamily.AVAILABILITY.map { BoardFamily.labelOf(it) })

        binding.linkBack.setOnClickListener { finish() }
        binding.buttonSave.setOnClickListener { save() }
    }

    private fun fillSpinner(spinner: Spinner, items: List<String>) {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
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

        // Do not allow the same family name twice
        db.collection(BoardFamily.COLLECTION).whereEqualTo("nameLower", name.lowercase()).limit(1).get()
            .addOnSuccessListener { existing ->
                if (!existing.isEmpty) {
                    setBusy(false)
                    binding.inputName.error = "This board family already exists"
                    binding.inputName.requestFocus()
                    return@addOnSuccessListener
                }
                val data = BoardFamily.newData(uid, name, model, protocol, description, availability)
                db.collection(BoardFamily.COLLECTION).add(data)
                    .addOnSuccessListener {
                        toast("Board family added")
                        finish()
                    }
                    .addOnFailureListener { e ->
                        setBusy(false)
                        toast("Could not save: ${e.message}")
                    }
            }
            .addOnFailureListener { e ->
                setBusy(false)
                toast("Error: ${e.message}")
            }
    }

    private fun setBusy(busy: Boolean) {
        binding.buttonSave.isEnabled = !busy
        binding.loadingView.root.show(busy)
    }
}
