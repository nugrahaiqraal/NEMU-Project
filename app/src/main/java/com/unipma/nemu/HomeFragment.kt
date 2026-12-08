package com.unipma.nemu

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class HomeFragment : Fragment() {

    private lateinit var adapter: ReportAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- 1. SETUP RECYCLERVIEW (Ambil data dari Firebase) ---
        val rv = view.findViewById<RecyclerView>(R.id.rvReports)
        rv.layoutManager = LinearLayoutManager(requireContext())

        adapter = ReportAdapter(mutableListOf()) // Biarkan seperti ini
        rv.adapter = adapter

        FirebaseFirestore.getInstance().collection("reports")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val reportList = mutableListOf<Report>()
                    for (doc in snapshot.documents) {
                        val report = doc.toObject(Report::class.java)
                        if (report != null) {
                            report.id = doc.id // <--- INI SANGAT PENTING
                            reportList.add(report)
                        }
                    }
                    adapter.setData(reportList)
                }
            }

        // --- 2. SETUP KLIK TOMBOL KEHILANGAN & MENEMUKAN ---
        val cardHilang = view.findViewById<CardView>(R.id.cardHilang)
        val cardTemuan = view.findViewById<CardView>(R.id.cardTemuan)

        // Saat kartu biru diklik, pindah ke tab Lapor
        cardHilang.setOnClickListener {
            (activity as? MainActivity)?.navigateToReport()
        }

        // Saat kartu oranye diklik, pindah ke tab Lapor
        cardTemuan.setOnClickListener {
            (activity as? MainActivity)?.navigateToReport()
        }
    }
}