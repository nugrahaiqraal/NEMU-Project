package com.unipma.nemu

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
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
        if (result.resultCode != Activity.RESULT_OK) return@registerForActivityResult
        val uri = result.data?.data ?: return@registerForActivityResult
        val ctx = context ?: return@registerForActivityResult

        // Muat versi kecil saja, bukan foto ukuran penuh
        val bmp = ImageUtils.loadBitmap(ctx, uri, 1000)
        if (bmp == null) {
            Toast.makeText(ctx, "Gambar tidak bisa dibuka, coba foto lain", Toast.LENGTH_SHORT).show()
            return@registerForActivityResult
        }
        imageUri = uri
        if (::ivPhotoPreview.isInitialized) showPreview(bmp)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        return inflater.inflate(R.layout.fragment_report, container, false)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable("imageUri", imageUri)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val appCtx = requireContext().applicationContext

        ivPhotoPreview = view.findViewById(R.id.ivPhotoPreview)
        val llUploadPhoto = view.findViewById<LinearLayout>(R.id.llUploadPhoto)
        etWaktu = view.findViewById(R.id.etWaktu)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmit)
        val etNama = view.findViewById<EditText>(R.id.etNama)
        val etDeskripsi = view.findViewById<EditText>(R.id.etDeskripsi)
        val spKategori = view.findViewById<Spinner>(R.id.spKategori)
        val spLokasi = view.findViewById<Spinner>(R.id.spLokasi)
        val tabLayout = view.findViewById<TabLayout>(R.id.tabLayout)

        // Pulihkan foto jika aplikasi sempat dimatikan sistem saat membuka galeri
        savedInstanceState?.getParcelable<Uri>("imageUri")?.let { uri ->
            ImageUtils.loadBitmap(requireContext(), uri, 1000)?.let { bmp ->
                imageUri = uri
                showPreview(bmp)
            }
        }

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
                    etWaktu.setText(
                        String.format(Locale.getDefault(), "%d/%d/%d %02d:%02d", day, month + 1, year, hour, minute)
                    )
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
                Toast.makeText(appCtx, "Harap isi semua kolom!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return@setOnClickListener

            // --- Perkecil & ubah gambar ke Base64 ---
            var imageString = ""
            val uri = imageUri
            if (uri != null) {
                val b64 = ImageUtils.uriToBase64(appCtx, uri)
                if (b64 == null) {
                    Toast.makeText(appCtx, "Gagal memproses gambar, coba pilih foto lain", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                imageString = b64
            }

            // Cegah kirim ganda
            btnSubmit.isEnabled = false
            Toast.makeText(appCtx, "Sedang mengirim laporan...", Toast.LENGTH_SHORT).show()

            val data = hashMapOf(
                "userId" to userId,
                "type" to selectedType,
                "itemName" to nama,
                "category" to spKategori.selectedItem.toString(),
                "description" to deskripsi,
                "location" to spLokasi.selectedItem.toString(),
                "time" to waktu,
                "imageUrl" to imageString,
                "status" to "Dicari",
                "timestamp" to FieldValue.serverTimestamp()
            )

            FirebaseFirestore.getInstance().collection("reports").add(data)
                .addOnSuccessListener {
                    Toast.makeText(appCtx, "Laporan berhasil dikirim!", Toast.LENGTH_SHORT).show()
                    if (isAdded) {
                        btnSubmit.isEnabled = true
                        etNama.setText(""); etDeskripsi.setText(""); etWaktu.setText("")
                        resetPreview()
                        imageUri = null
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(appCtx, "Gagal mengirim laporan: ${e.message}", Toast.LENGTH_LONG).show()
                    if (isAdded) btnSubmit.isEnabled = true
                }
        }
    }

    // Tampilkan foto terpilih memenuhi kotak upload (tanpa tint dan teks petunjuk)
    private fun showPreview(bmp: Bitmap) {
        ivPhotoPreview.imageTintList = null
        ivPhotoPreview.background = null
        ivPhotoPreview.setPadding(0, 0, 0, 0)
        ivPhotoPreview.scaleType = ImageView.ScaleType.CENTER_CROP
        ivPhotoPreview.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        )
        ivPhotoPreview.setImageBitmap(bmp)
        (ivPhotoPreview.parent as? View)?.findViewById<View>(R.id.llUploadHint)?.visibility = View.GONE
    }

    // Kembalikan kotak upload ke tampilan awal (ikon kamera + teks petunjuk)
    private fun resetPreview() {
        val d = resources.displayMetrics.density
        val size = (56 * d).toInt()
        val pad = (14 * d).toInt()
        ivPhotoPreview.layoutParams = LinearLayout.LayoutParams(size, size)
        ivPhotoPreview.setBackgroundResource(R.drawable.bg_icon_box)
        ivPhotoPreview.setPadding(pad, pad, pad, pad)
        ivPhotoPreview.scaleType = ImageView.ScaleType.CENTER_INSIDE
        ivPhotoPreview.setImageResource(R.drawable.ic_camera)
        ivPhotoPreview.imageTintList =
            ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.primary))
        (ivPhotoPreview.parent as? View)?.findViewById<View>(R.id.llUploadHint)?.visibility = View.VISIBLE
    }
}
