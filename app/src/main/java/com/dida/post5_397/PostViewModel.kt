package com.dida.post5_397.viewmodel // <-- Ganti dengan paket Anda

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.dida.post5_397.model.Post

class PostViewModel : ViewModel() {

    private val _posts = MutableLiveData<MutableList<Post>>()
    val posts: LiveData<MutableList<Post>> = _posts

    private val _editingPost = MutableLiveData<Post?>()
    val editingPost: LiveData<Post?> = _editingPost

    init {
        loadSamplePosts()
    }

    private fun loadSamplePosts() {
        val samplePosts = mutableListOf(
            Post(
                username = "intan_dwi",
                avatarUrl = "https://picsum.photos/id/11/200/200",
                postImageUrl = "https://picsum.photos/id/101/600/400",
                caption = "Liburan ke pantai 🌊"
            ),
            Post(
                username = "minda_04",
                avatarUrl = "https://picsum.photos/id/12/200/200",
                postImageUrl = "https://picsum.photos/id/102/600/400",
                caption = "Hari yang menyenangkan! ☀️"
            ),
            Post(
                username = "rubi_comm",
                avatarUrl = "https://picsum.photos/id/13/200/200",
                postImageUrl = "https://picsum.photos/id/103/600/400",
                caption = "Edukasi anak SD 💚"
            )
        )
        _posts.value = samplePosts
    }

    /**
     * FUNGSI YANG DIMODIFIKASI
     * Sekarang menerima imageUri sebagai string.
     */
    fun addPost(username: String, caption: String, imageUri: String?) {
        // Tentukan URL gambar: pakai URI pilihan pengguna,
        // atau jika null, pakai placeholder.
        val imageUrl = if (!imageUri.isNullOrEmpty()) {
            imageUri
        } else {
            "https://picsum.photos/id/41/600/400" // Gambar placeholder
        }

        val newPost = Post(
            username = username,
            avatarUrl = "https://picsum.photos/id/40/200/200", // Placeholder avatar
            postImageUrl = imageUrl, // <-- Gunakan imageUrl yang sudah ditentukan
            caption = caption
        )

        val currentList = _posts.value ?: mutableListOf()
        currentList.add(0, newPost) // Tambah di paling atas
        _posts.value = currentList
    }

    fun startEditing(post: Post) {
        _editingPost.value = post
    }

    fun updatePost(updatedPost: Post) {
        val currentList = _posts.value ?: return
        val index = currentList.indexOfFirst { it.id == updatedPost.id }
        if (index != -1) {
            currentList[index] = updatedPost
            _posts.value = currentList
        }
    }

    /**
     * Fungsi Hapus (dari permintaan sebelumnya)
     */
    fun deletePost(postToDelete: Post) {
        val currentList = _posts.value ?: return
        currentList.removeAll { it.id == postToDelete.id }
        _posts.value = currentList
    }
}