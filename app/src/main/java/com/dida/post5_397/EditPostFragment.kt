package com.dida.post5_397.ui // Pastikan ini sesuai dengan package Anda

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
import com.dida.post5_397.model.Post // Pastikan import Post Anda benar
import com.dida.post5_397.viewmodel.PostViewModel // Pastikan import PostViewModel Anda benar
import com.google.android.material.textfield.TextInputEditText

class EditPostFragment : DialogFragment() {

    private val viewModel: PostViewModel by activityViewModels()

    // --- BAGIAN BARU: Launcher dan Variabel Gambar ---
    private lateinit var permissionLauncher: ActivityResultLauncher<String>
    private lateinit var pickImageLauncher: ActivityResultLauncher<String>
    private var selectedImageUri: Uri? = null // Untuk menyimpan URI gambar yang baru dipilih
    private var currentPostImageUrl: String? = null // Untuk menyimpan URL gambar post saat ini

    private val permissionToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    // --- AKHIR BAGIAN BARU ---

    // Variabel untuk View
    private lateinit var etUsername: TextInputEditText
    private lateinit var etCaption: TextInputEditText
    private lateinit var varBtnTambahGambar: Button // <-- BARU
    private lateinit var imgPreview: ImageView // <-- BARU
    private lateinit var btnSimpan: Button

    // Variabel untuk menyimpan post yang sedang diedit
    private var postToEdit: Post? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- BAGIAN BARU: Inisialisasi Launcher ---
        permissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            if (isGranted) {
                launchImagePicker()
            } else {
                Toast.makeText(requireContext(), "Izin galeri ditolak", Toast.LENGTH_SHORT).show()
            }
        }

        pickImageLauncher = registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                imgPreview.visibility = View.VISIBLE
                Glide.with(this).load(it).into(imgPreview)
            }
        }
        // --- AKHIR BAGIAN BARU ---
    }


    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val view = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_edit_post, null)

        // Hubungkan View
        etUsername = view.findViewById(R.id.et_username)
        etCaption = view.findViewById(R.id.et_caption)
        varBtnTambahGambar = view.findViewById(R.id.btn_tambah_gambar) // <-- BARU
        imgPreview = view.findViewById(R.id.img_preview) // <-- BARU
        btnSimpan = view.findViewById(R.id.btn_simpan)

        // Ambil post yang dipilih dari ViewModel
        postToEdit = viewModel.editingPost.value

        // Isi form dengan data yang ada
        etUsername.setText(postToEdit?.username)
        etCaption.setText(postToEdit?.caption)

        // --- BAGIAN BARU: Tampilkan Preview Gambar Lama ---
        postToEdit?.postImageUrl?.let { imageUrl ->
            currentPostImageUrl = imageUrl
            imgPreview.visibility = View.VISIBLE
            Glide.with(this).load(imageUrl).into(imgPreview)
        }
        // --- AKHIR BAGIAN BARU ---

        val builder = AlertDialog.Builder(requireContext())
            .setView(view)

        // --- BAGIAN BARU: Listener untuk Tambah Gambar ---
        varBtnTambahGambar.setOnClickListener {
            checkPermissionAndOpenGallery()
        }
        // --- AKHIR BAGIAN BARU ---

        btnSimpan.setOnClickListener {
            val newUsername = etUsername.text.toString().trim()
            val newCaption = etCaption.text.toString().trim()

            if (newUsername.isNotEmpty() && newCaption.isNotEmpty()) {
                postToEdit?.let {
                    // Tentukan URL gambar yang akan disimpan
                    // Jika ada gambar baru yang dipilih (selectedImageUri), gunakan itu.
                    // Jika tidak, gunakan URL gambar yang sudah ada (currentPostImageUrl).
                    val finalImageUrl = selectedImageUri?.toString() ?: it.postImageUrl

                    val updatedPost = it.copy(
                        username = newUsername,
                        caption = newCaption,
                        postImageUrl = finalImageUrl // <-- UPDATE URL GAMBAR DI SINI
                    )
                    Toast.makeText(requireContext(), "Post diperbarui", Toast.LENGTH_SHORT).show()
                    viewModel.updatePost(updatedPost)
                    dismiss()
                }
            } else {
                Toast.makeText(requireContext(), "Isi semua kolom dulu", Toast.LENGTH_SHORT).show()
                if (newUsername.isEmpty()) etUsername.error = "Username tidak boleh kosong"
                if (newCaption.isEmpty()) etCaption.error = "Caption tidak boleh kosong"
            }
        }

        return builder.create()
    }

    // --- FUNGSI BARU ---
    private fun checkPermissionAndOpenGallery() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                permissionToRequest
            ) == PackageManager.PERMISSION_GRANTED -> {
                launchImagePicker()
            }
            shouldShowRequestPermissionRationale(permissionToRequest) -> {
                Toast.makeText(requireContext(), "Izin diperlukan untuk memilih gambar", Toast.LENGTH_SHORT).show()
                permissionLauncher.launch(permissionToRequest)
            }
            else -> {
                permissionLauncher.launch(permissionToRequest)
            }
        }
    }

    private fun launchImagePicker() {
        pickImageLauncher.launch("image/*")
    }
    // --- AKHIR FUNGSI BARU ---
}