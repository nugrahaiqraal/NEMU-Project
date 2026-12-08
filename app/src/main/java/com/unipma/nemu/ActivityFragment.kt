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

class ActivityFragment : Fragment() {

    private lateinit var rvActivity: RecyclerView
    private lateinit var adapterLaporan: ReportAdapter
    private lateinit var adapterChat: ChatListAdapter
    private var currentTab = 0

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

    private fun loadData() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        if (currentTab == 0) {
            // TAB 1: Laporan Saya
            rvActivity.adapter = adapterLaporan
            FirebaseFirestore.getInstance().collection("reports")
                .whereEqualTo("userId", uid)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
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
                }
        } else {
            // TAB 2: Klaim / Obrolan
            rvActivity.adapter = adapterChat
            // Ambil data chat dari Firestore di mana kita sebagai sender atau receiver
            FirebaseFirestore.getInstance().collection("chats")
                .whereEqualTo("senderId", uid) // Sementara kita filter sebagai sender
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        val list = mutableListOf<Chat>()
                        for (doc in snapshot.documents) {
                            val chat = doc.toObject(Chat::class.java)
                            if (chat != null) {
                                chat.chatId = doc.id
                                list.add(chat)
                            }
                        }
                        adapterChat.setData(list)
                    }
                }
        }
    }
}