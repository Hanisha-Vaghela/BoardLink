package com.example.boardlink.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.boardlink.databinding.ActivityBoardFamilyDetailBinding
import com.example.boardlink.models.BoardFamily
import com.example.boardlink.utils.show
import com.example.boardlink.utils.toast
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

/** Shows all details of one board family. */
class BoardFamilyDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBoardFamilyDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBoardFamilyDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.linkBack.setOnClickListener { finish() }

        val id = intent.getStringExtra(BoardFamily.EXTRA_ID)
        if (id == null) {
            finish()
            return
        }

        binding.loadingView.root.show(true)
        FirebaseFirestore.getInstance().collection(BoardFamily.COLLECTION).document(id).get()
            .addOnSuccessListener { doc ->
                binding.loadingView.root.show(false)
                if (!doc.exists()) {
                    toast("This board family no longer exists")
                    finish()
                    return@addOnSuccessListener
                }
                val family = BoardFamily.from(doc)
                binding.textName.text = family.name
                binding.textAvailability.text = family.availabilityLabel
                binding.textAvailability.setTextColor(family.availabilityColor(this))
                binding.textModel.text = family.model
                binding.textProtocol.text = family.protocol
                binding.textDescription.text = family.description

                val created = doc.getTimestamp("createdAt")
                binding.textAdded.show(created != null)
                if (created != null) binding.textAdded.text = "Added on ${formatDate(created)}"
            }
            .addOnFailureListener { e ->
                binding.loadingView.root.show(false)
                toast("Could not load details: ${e.message}")
            }
    }

    private fun formatDate(time: Timestamp): String =
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(time.toDate())
}
