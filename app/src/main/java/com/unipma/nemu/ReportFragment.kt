package com.unipma.nemu

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.google.android.material.tabs.TabLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class ReportFragment : Fragment() {

    private var imageUri: Uri? = null
    private lateinit var ivPhotoPreview: ImageView
    private lateinit var etWaktu: EditText
    private var selectedType = "hilang" // Default

    // Launcher untuk memilih gambar dari galeri
    private val pickImage = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            imageUri = result.data?.data
            ivPhotoPreview.setImageURI(imageUri)
            // Agar gambar memenuhi kotak dengan rapi
            ivPhotoPreview.scaleType = ImageView.ScaleType.CENTER_CROP
            ivPhotoPreview.setPadding(0, 0, 0, 0)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        return inflater.inflate(R.layout.fragment_report, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        ivPhotoPreview = view.findViewById(R.id.ivPhotoPreview)
        val llUploadPhoto = view.findViewById<LinearLayout>(R.id.llUploadPhoto)
        etWaktu = view.findViewById(R.id.etWaktu)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmit)
        val etNama = view.findViewById<EditText>(R.id.etNama)
        val etDeskripsi = view.findViewById<EditText>(R.id.etDeskripsi)
        val spKategori = view.findViewById<Spinner>(R.id.spKategori)
        val spLokasi = view.findViewById<Spinner>(R.id.spLokasi)
        val tabLayout = view.findViewById<TabLayout>(R.id.tabLayout)

        // Setup Spinner Kategori & Lokasi
        spKategori.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item,
            listOf("Elektronik", "Dompet", "Kunci", "Buku", "Lainnya"))
        spLokasi.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item,
            listOf("Gedung Pusat", "Perpustakaan", "Kantin", "Parkiran", "Gedung A", "Gedung B"))

        // Setup Tab Layout (Toggle Hilang/Temuan)
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                selectedType = if (tab?.position == 0) "hilang" else "temuan"
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        // Klik kotak foto untuk membuka galeri
        llUploadPhoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            pickImage.launch(intent)
        }

        // Klik input waktu untuk memunculkan DatePicker & TimePicker
        etWaktu.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(requireContext(), { _, year, month, day ->
                calendar.set(year, month, day)
                val timePicker = TimePickerDialog(requireContext(), { _, hour, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                    calendar.set(Calendar.MINUTE, minute)
                    etWaktu.setText("$day/${month + 1}/$year $hour:$minute")
                }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true)
                timePicker.show()
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
            datePicker.show()
        }

        // Klik tombol Kirim
        btnSubmit.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val deskripsi = etDeskripsi.text.toString().trim()
            val waktu = etWaktu.text.toString().trim()

            if (nama.isEmpty() || deskripsi.isEmpty() || waktu.isEmpty()) {
                Toast.makeText(requireContext(), "Harap isi semua kolom!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return@setOnClickListener

            // Tampilkan loading
            Toast.makeText(requireContext(), "Sedang mengirim laporan...", Toast.LENGTH_SHORT).show()

            // --- PROSES UBAH GAMBAR KE BASE64 ---
            var imageString = ""
            if (imageUri != null) {
                try {
                    val inputStream = requireContext().contentResolver.openInputStream(imageUri!!)
                    val bytes = inputStream?.readBytes()
                    imageString = android.util.Base64.encodeToString(bytes, android.util.Base64.DEFAULT)
                    inputStream?.close()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), "Gagal memproses gambar", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            // --- SIMPAN KE FIRESTORE ---
            val data = hashMapOf(
                "userId" to userId,
                "type" to selectedType,
                "itemName" to nama,
                "category" to spKategori.selectedItem.toString(),
                "description" to deskripsi,
                "location" to spLokasi.selectedItem.toString(),
                "time" to waktu,
                "imageUrl" to imageString, // Menyimpan teks Base64
                "status" to "Dicari",
                "timestamp" to FieldValue.serverTimestamp()
            )

            FirebaseFirestore.getInstance().collection("reports").add(data)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Laporan berhasil dikirim!", Toast.LENGTH_SHORT).show()
                    // Bersihkan form
                    etNama.setText(""); etDeskripsi.setText(""); etWaktu.setText("")
                    ivPhotoPreview.setImageResource(android.R.drawable.ic_menu_camera)
                    ivPhotoPreview.scaleType = ImageView.ScaleType.CENTER_INSIDE
                    ivPhotoPreview.setPadding(12, 12, 12, 12)
                    imageUri = null
                }
                .addOnFailureListener { e ->
                    Toast.makeText(requireContext(), "Gagal mengirim laporan: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}