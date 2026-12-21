package com.unipma.nemu

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.ChipGroup
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import java.util.Calendar

class HomeFragment : Fragment() {

    private lateinit var adapter: ReportAdapter
    private lateinit var notifAdapter: NotificationAdapter
    private lateinit var tvEmpty: TextView
    private var tvBadge: TextView? = null
    private var tvSheetEmpty: TextView? = null
    private var sheet: BottomSheetDialog? = null

    private val allReports = mutableListOf<Report>()
    private var selectedStatus: String? = null
    private var query = ""

    private val sentChats = mutableMapOf<String, Chat>()
    private val receivedChats = mutableMapOf<String, Chat>()
    private val nameCache = mutableMapOf<String, String>()
    private val requestedNames = mutableSetOf<String>()
    private val listeners = mutableListOf<ListenerRegistration>()
    private var myUid = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = FirebaseFirestore.getInstance()
        val user = FirebaseAuth.getInstance().currentUser
        myUid = user?.uid ?: ""

        val tvAvatar = view.findViewById<TextView>(R.id.tvAvatar)
        val tvGreeting = view.findViewById<TextView>(R.id.tvGreeting)
        val tvName = view.findViewById<TextView>(R.id.tvName)
        tvBadge = view.findViewById(R.id.tvNotifBadge)
        tvEmpty = view.findViewById(R.id.tvEmpty)

        // --- 1. Sapaan sesuai jam + nama akun ---
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        tvGreeting.text = when {
            hour < 11 -> "Selamat pagi"
            hour < 15 -> "Selamat siang"
            hour < 18 -> "Selamat sore"
            else -> "Selamat malam"
        }

        fun showName(nama: String) {
            tvName.text = "Halo, $nama!"
            tvAvatar.text = nama.trim().firstOrNull()?.uppercase() ?: "N"
        }
        val email = user?.email ?: ""
        showName(email.substringBefore("@").replaceFirstChar { it.uppercase() }.ifEmpty { "Pengguna" })

        if (myUid.isNotEmpty()) {
            db.collection("users").document(myUid).get().addOnSuccessListener { doc ->
                val nama = doc.getString("nama")
                if (isAdded && !nama.isNullOrBlank()) showName(nama)
            }
        }

        // --- 2. Daftar laporan ---
        val rv = view.findViewById<RecyclerView>(R.id.rvReports)
        rv.layoutManager = LinearLayoutManager(requireContext())
        adapter = ReportAdapter(mutableListOf())
        rv.adapter = adapter

        listeners += db.collection("reports")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                allReports.clear()
                for (doc in snapshot.documents) {
                    val report = doc.toObject(Report::class.java)
                    if (report != null) {
                        report.id = doc.id
                        allReports.add(report)
                    }
                }
                applyFilter()
            }

        // --- 3. Pencarian & filter ---
        view.findViewById<EditText>(R.id.etSearch).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                query = s?.toString() ?: ""
                applyFilter()
            }
        })

        view.findViewById<ChipGroup>(R.id.chipGroup).setOnCheckedStateChangeListener { _, ids ->
            selectedStatus = when (ids.firstOrNull()) {
                R.id.chipDicari -> "Dicari"
                R.id.chipDitemukan -> "Ditemukan"
                else -> null
            }
            applyFilter()
        }

        // --- 4. Kartu aksi ---
        view.findViewById<View>(R.id.cardHilang).setOnClickListener {
            (activity as? MainActivity)?.navigateToReport()
        }
        view.findViewById<View>(R.id.cardTemuan).setOnClickListener {
            (activity as? MainActivity)?.navigateToReport()
        }

        // --- 5. Notifikasi pesan baru (real-time) ---
        notifAdapter = NotificationAdapter(
            mutableListOf(),
            nameOf = { nameCache[it] ?: "Pengguna" },
            onClick = { chat ->
                sheet?.dismiss()
                val intent = Intent(requireContext(), ChatActivity::class.java)
                intent.putExtra("chatId", chat.chatId)
                intent.putExtra("receiverName", nameCache[chat.lastSenderId] ?: "Pengguna")
                startActivity(intent)
            }
        )
        view.findViewById<View>(R.id.btnNotif).setOnClickListener { showNotifSheet() }

        if (myUid.isNotEmpty()) {
            listenChats(db, "senderId", sentChats)
            listenChats(db, "receiverId", receivedChats)
        }
    }

    private fun applyFilter() {
        val q = query.trim().lowercase()
        val filtered = allReports.filter { r ->
            r.status != "Selesai" && // laporan selesai tidak ditampilkan di Beranda
                    (selectedStatus == null || r.status == selectedStatus) &&
                    (q.isEmpty() ||
                            r.itemName.lowercase().contains(q) ||
                            r.location.lowercase().contains(q) ||
                            r.category.lowercase().contains(q))
        }
        adapter.setData(filtered)
        tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun listenChats(db: FirebaseFirestore, field: String, target: MutableMap<String, Chat>) {
        listeners += db.collection("chats").whereEqualTo(field, myUid)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                target.clear()
                for (doc in snap.documents) {
                    doc.toObject(Chat::class.java)?.let {
                        it.chatId = doc.id
                        target[doc.id] = it
                    }
                }
                refreshNotif()
            }
    }

    private fun refreshNotif() {
        val unread = (sentChats.values + receivedChats.values)
            .distinctBy { it.chatId }
            .filter { it.unread && it.lastSenderId.isNotEmpty() && it.lastSenderId != myUid }
            .sortedByDescending { it.time }

        unread.forEach { loadName(it.lastSenderId) }
        notifAdapter.setData(unread)

        val count = unread.size
        tvBadge?.apply {
            visibility = if (count > 0) View.VISIBLE else View.GONE
            text = if (count > 9) "9+" else count.toString()
        }
        tvSheetEmpty?.visibility = if (count == 0) View.VISIBLE else View.GONE
    }

    private fun loadName(uid: String) {
        if (nameCache.containsKey(uid) || !requestedNames.add(uid)) return
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                nameCache[uid] = doc.getString("nama") ?: "Pengguna"
                if (isAdded) notifAdapter.notifyDataSetChanged()
            }
    }

    private fun showNotifSheet() {
        val dialog = BottomSheetDialog(requireContext())
        val v = layoutInflater.inflate(R.layout.sheet_notifications, null)
        val rvNotif = v.findViewById<RecyclerView>(R.id.rvNotif)
        rvNotif.layoutManager = LinearLayoutManager(requireContext())
        rvNotif.adapter = notifAdapter
        tvSheetEmpty = v.findViewById(R.id.tvNotifEmpty)
        tvSheetEmpty?.visibility = if (notifAdapter.itemCount == 0) View.VISIBLE else View.GONE
        dialog.setContentView(v)
        dialog.setOnDismissListener {
            tvSheetEmpty = null
            sheet = null
        }
        sheet = dialog
        dialog.show()
    }

    override fun onDestroyView() {
        sheet?.dismiss()
        listeners.forEach { it.remove() }
        listeners.clear()
        tvBadge = null
        super.onDestroyView()
    }
}