package com.unipma.nemu

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class ProfileFragment : Fragment() {

    private var reportListener: ListenerRegistration? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val tvAvatar = view.findViewById<TextView>(R.id.tvAvatar)
        val tvName = view.findViewById<TextView>(R.id.tvName)
        val tvEmail = view.findViewById<TextView>(R.id.tvEmail)
        val tvTotal = view.findViewById<TextView>(R.id.tvStatTotal)
        val tvActive = view.findViewById<TextView>(R.id.tvStatActive)
        val tvDone = view.findViewById<TextView>(R.id.tvStatDone)
        val tvVersion = view.findViewById<TextView>(R.id.tvVersion)

        val user = FirebaseAuth.getInstance().currentUser
        val email = user?.email ?: "-"
        tvEmail.text = email

        fun showName(name: String) {
            tvName.text = name
            tvAvatar.text = name.trim().firstOrNull()?.uppercase() ?: "N"
        }

        // Nama sementara dari email, lalu diganti nama asli dari Firestore
        showName(email.substringBefore("@").replaceFirstChar { it.uppercase() })

        val db = FirebaseFirestore.getInstance()
        val uid = user?.uid
        if (uid != null) {
            db.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    val nama = doc.getString("nama")
                    if (isAdded && !nama.isNullOrBlank()) showName(nama)
                }

            // Statistik laporan milik user (real-time)
            reportListener = db.collection("reports")
                .whereEqualTo("userId", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    val total = snapshot.size()
                    val done = snapshot.documents.count { it.getString("status") == "Selesai" }
                    tvTotal.text = total.toString()
                    tvDone.text = done.toString()
                    tvActive.text = (total - done).toString()
                }
        }

        // Versi aplikasi
        val versionName = try {
            requireContext().packageManager
                .getPackageInfo(requireContext().packageName, 0).versionName
        } catch (e: Exception) {
            null
        }
        tvVersion.text = "NEMU • Versi ${versionName ?: "1.0"}"

        // Tentang Aplikasi
        view.findViewById<View>(R.id.rowAbout).setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Tentang NEMU")
                .setMessage(
                    "NEMU adalah Sistem Informasi Barang Hilang untuk lingkungan kampus UNIPMA. " +
                            "Laporkan barang yang hilang atau ditemukan, lalu hubungi pemilik atau penemunya melalui obrolan."
                )
                .setPositiveButton("Tutup", null)
                .show()
        }

        // Tips Keamanan
        view.findViewById<View>(R.id.rowSafety).setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Tips Keamanan")
                .setMessage(
                    "• Jangan transfer uang kepada siapa pun.\n" +
                            "• Verifikasi ciri khusus barang sebelum bertemu.\n" +
                            "• Bertemu di area kampus yang ramai.\n" +
                            "• Jangan membagikan data pribadi atau password."
                )
                .setPositiveButton("Mengerti", null)
                .show()
        }

        // Logout dengan konfirmasi
        view.findViewById<View>(R.id.btnLogout).setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Keluar")
                .setMessage("Yakin ingin keluar dari akun ini?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Keluar") { _, _ ->
                    FirebaseAuth.getInstance().signOut()
                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                    requireActivity().finish()
                }
                .show()
        }
    }

    override fun onDestroyView() {
        reportListener?.remove()
        reportListener = null
        super.onDestroyView()
    }
}