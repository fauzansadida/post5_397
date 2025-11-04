package com.dida.post5_397.ui // <-- Ganti dengan paket Anda

import android.Manifest
import android.app.Dialog
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.bumptech.glide.Glide
import com.dida.post5_397.R
import com.dida.post5_397.viewmodel.PostViewModel
import com.google.android.material.textfield.TextInputEditText

class AddPostFragment : DialogFragment() {

    // Ambil ViewModel
    private val viewModel: PostViewModel by activityViewModels()

    // Launcher untuk Minta Izin
    private lateinit var permissionLauncher: ActivityResultLauncher<String>

    // Launcher untuk Ambil Gambar dari Galeri
    private lateinit var pickImageLauncher: ActivityResultLauncher<String>

    // Variabel untuk menyimpan URI gambar yang dipilih
    private var selectedImageUri: Uri? = null

    // Variabel untuk View
    private lateinit var etUsername: TextInputEditText
    private lateinit var etCaption: TextInputEditText
    private lateinit var btnSimpan: Button
    private lateinit var btnTambahGambar: Button
    private lateinit var imgPreview: ImageView

    // Tentukan izin yang benar berdasarkan versi Android
    private val permissionToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inisialisasi Launcher Izin
        permissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (isGranted) {
                // Izin diberikan, luncurkan galeri
                launchImagePicker()
            } else {
                // Izin ditolak
                Toast.makeText(requireContext(), "Izin galeri ditolak", Toast.LENGTH_SHORT).show()
            }
        }

        // Inisialisasi Launcher Galeri
        pickImageLauncher = registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            uri?.let {
                // Gambar berhasil dipilih
                selectedImageUri = it
                // Tampilkan preview
                imgPreview.visibility = View.VISIBLE
                Glide.with(this).load(it).into(imgPreview)
            }
        }
    }


    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        // Inflate layout kustom
        val view = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_post, null)

        // Hubungkan semua view
        etUsername = view.findViewById(R.id.et_username)
        etCaption = view.findViewById(R.id.et_caption)
        btnSimpan = view.findViewById(R.id.btn_simpan)
        btnTambahGambar = view.findViewById(R.id.btn_tambah_gambar)
        imgPreview = view.findViewById(R.id.img_preview)

        // Buat Dialog
        val builder = AlertDialog.Builder(requireContext())
            .setView(view)

        // Set listener untuk tombol TAMBAH GAMBAR
        btnTambahGambar.setOnClickListener {
            checkPermissionAndOpenGallery()
        }

        // Set listener untuk tombol SIMPAN
        btnSimpan.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val caption = etCaption.text.toString().trim()

            if (username.isNotEmpty() && caption.isNotEmpty()) {
                // Panggil fungsi di ViewModel
                viewModel.addPost(username, caption, selectedImageUri?.toString())
                Toast.makeText(requireContext(), "Berhasil upload", Toast.LENGTH_SHORT).show()
                dismiss() // Tutup dialog
            } else {
                // --- INI DIA TAMBAHANNYA ---
                // Tampilkan pop up dari bawah persis seperti di gambar Anda
                Toast.makeText(requireContext(), "Isi semua kolom dulu", Toast.LENGTH_SHORT).show()

                // (Kita tetap biarkan error di field-nya, itu bagus untuk UI)
                if (username.isEmpty()) etUsername.error = "Username tidak boleh kosong"
                if (caption.isEmpty()) etCaption.error = "Caption tidak boleh kosong"
            }
        }

        return builder.create()
    }

    private fun checkPermissionAndOpenGallery() {
        when {
            // Cek apakah izin sudah diberikan
            ContextCompat.checkSelfPermission(
                requireContext(),
                permissionToRequest
            ) == PackageManager.PERMISSION_GRANTED -> {
                // Izin sudah ada, langsung buka galeri
                launchImagePicker()
            }
            // (Opsional) Tampilkan penjelasan jika pengguna pernah menolak
            shouldShowRequestPermissionRationale(permissionToRequest) -> {
                Toast.makeText(requireContext(), "Izin diperlukan untuk memilih gambar", Toast.LENGTH_SHORT).show()
                permissionLauncher.launch(permissionToRequest)
            }
            // Minta izin
            else -> {
                permissionLauncher.launch(permissionToRequest)
            }
        }
    }

    // Fungsi untuk membuka galeri
    private fun launchImagePicker() {
        pickImageLauncher.launch("image/*") // Buka galeri untuk semua tipe gambar
    }
}