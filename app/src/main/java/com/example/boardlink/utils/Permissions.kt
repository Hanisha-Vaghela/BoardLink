package com.example.boardlink.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Who is allowed to do what.
 *
 *  Action                                              Admin  Lab Staff  Developer
 *  View records                                        yes    yes        yes
 *  Add / edit / archive board family                   yes    yes        no
 *  Add hardware                                        yes    yes        yes (waits for approval)
 *  Edit hardware, update maintenance, approve, archive yes    yes        no
 *
 * So there are really two groups: "managers" (Admin and Lab Staff) and everyone else.
 * The same rules are repeated in the Firestore security rules, because hiding a
 * button in the app is not real protection.
 */
object Permissions {

    fun canManage(role: String) = role == "ADMIN" || role == "LAB_STAFF"

    /** Reads the logged-in user's role from users/{uid}.role and passes it to onRole. */
    fun loadRole(onRole: (String) -> Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
            .addOnSuccessListener { doc -> onRole(doc.getString("role") ?: "") }
    }
}
