package com.unipma.nemu

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class ActivityFragment : Fragment() {

    private lateinit var rvActivity: RecyclerView
    private lateinit var adapterLaporan: ReportAdapter
    private lateinit var adapterChat: ChatListAdapter
    private var currentTab = 0

    // Simpan listener supaya bisa dilepas saat pindah tab / fragment ditutup
    private val listeners = mutableListOf<ListenerRegistration>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        return inflater.inflate(R.layout.activity_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val tabLayout = view.findViewById<TabLayout>(R.id.tabLayoutActivity)
        rvActivity = view.findViewById(R.id.rvActivity)
        rvActivity.layoutManager = LinearLayoutManager(requireContext())

        // Inisialisasi kedua adapter
        adapterLaporan = ReportAdapter(mutableListOf(), isFromActivity = true)
        adapterChat = ChatListAdapter(mutableListOf())

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTab = tab?.position ?: 0
                loadData()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        loadData()
    }

    private fun clearListeners() {
        listeners.forEach { it.remove() }
        listeners.clear()
    }

    private fun loadData() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()

        // Lepas listener tab sebelumnya
        clearListeners()

        if (currentTab == 0) {
            // TAB 1: Laporan Saya
            rvActivity.adapter = adapterLaporan
            listeners += db.collection("reports")
                .whereEqualTo("userId", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    val list = mutableListOf<Report>()
                    for (doc in snapshot.documents) {
                        val report = doc.toObject(Report::class.java)
                        if (report != null) {
                            report.id = doc.id
                            list.add(report)
                        }
                    }
                    adapterLaporan.setData(list)
                }
        } else {
            // TAB 2: Obrolan (sebagai pengirim ATAU penerima)
            rvActivity.adapter = adapterChat

            val sent = mutableMapOf<String, Chat>()
            val received = mutableMapOf<String, Chat>()

            fun refresh() {
                adapterChat.setData(
                    (sent.values + received.values).sortedByDescending { it.time }
                )
            }

            listeners += db.collection("chats")
                .whereEqualTo("senderId", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    sent.clear()
                    for (doc in snapshot.documents) {
                        doc.toObject(Chat::class.java)?.let {
                            it.chatId = doc.id
                            sent[doc.id] = it
                        }
                    }
                    refresh()
                }

            listeners += db.collection("chats")
                .whereEqualTo("receiverId", uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null) return@addSnapshotListener
                    received.clear()
                    for (doc in snapshot.documents) {
                        doc.toObject(Chat::class.java)?.let {
                            it.chatId = doc.id
                            received[doc.id] = it
                        }
                    }
                    refresh()
                }
        }
    }

    override fun onDestroyView() {
        clearListeners()
        super.onDestroyView()
    }
}