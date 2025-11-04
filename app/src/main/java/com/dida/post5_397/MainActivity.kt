package com.dida.post5_397 // Ini adalah paket utama Anda

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.dida.post5_397.adapter.PostAdapter
import com.dida.post5_397.adapter.StoryAdapter
import com.dida.post5_397.model.Story
import com.dida.post5_397.ui.AddPostFragment
import com.dida.post5_397.ui.EditPostFragment
import com.dida.post5_397.viewmodel.PostViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.widget.Toast

class MainActivity : AppCompatActivity() {

    // --- Deklarasi View ---
    private lateinit var recyclerStories: RecyclerView
    private lateinit var recyclerPosts: RecyclerView
    private lateinit var fabAddPost: FloatingActionButton

    // --- Inisialisasi ViewModel ---
    // 'by viewModels()' adalah cara KTX untuk mengikat ViewModel ke Activity ini
    private val postViewModel: PostViewModel by viewModels()

    // --- Deklarasi Adapter ---
    private lateinit var postAdapter: PostAdapter
    private lateinit var storyAdapter: StoryAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Mengatur layout dari activity_main.xml

        // --- Menghubungkan View dari XML ---
        recyclerStories = findViewById(R.id.recycler_view_stories)
        recyclerPosts = findViewById(R.id.recycler_view_posts)
        fabAddPost = findViewById(R.id.fab_add_post)

        // --- Memanggil fungsi setup ---
        setupStoryRecyclerView()
        setupPostRecyclerView() // Ini akan setup adapter & observer

        // --- Mengatur Listener untuk Tombol FAB ---
        fabAddPost.setOnClickListener {
            // Membuat instance baru dari AddPostFragment
            // dan menampilkannya di atas activity
            AddPostFragment().show(supportFragmentManager, "AddPostDialog")
        }
    }

    /**
     * Mengatur RecyclerView untuk Stories (yang horizontal).
     */
    private fun setupStoryRecyclerView() {
        // (Data story tidak berubah, jadi kita biarkan statis)
        val sampleStories = listOf(
            Story("intan_dwi", "https://picsum.photos/id/11/200/200"),
            Story("minda_04", "https://picsum.photos/id/12/200/200"),
            Story("rubi_comm", "https://picsum.photos/id/13/200/200"),
            Story("rizka", "https://picsum.photos/id/14/200/200"),
            Story("amelia", "https://picsum.photos/id/15/200/200"),
            Story("yorsyd", "https://picsum.photos/id/16/200/200")
        )

        storyAdapter = StoryAdapter(sampleStories)
        recyclerStories.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerStories.adapter = storyAdapter
    }

    /**
     * Mengatur RecyclerView untuk Posts (yang vertikal).
     */
    private fun setupPostRecyclerView() {

        // --- INI ADALAH PERBAIKAN PENTING ---
        // Kita sekarang menyediakan KEDUA lambda yang diminta oleh constructor PostAdapter
        postAdapter = PostAdapter(
            posts = mutableListOf(),
            onEditClick = { post ->
                // 1. Beri tahu ViewModel post mana yang akan diedit
                postViewModel.startEditing(post)

                // 2. Tampilkan dialog Edit
                EditPostFragment().show(supportFragmentManager, "EditPostDialog")
            },
            onDeleteClick = { post ->
                // Ini adalah bagian yang hilang yang menyebabkan 'post' merah
                postViewModel.deletePost(post)
                Toast.makeText(this, "Hapus ${post.username}", Toast.LENGTH_SHORT).show()
            }
        )
        // --- AKHIR PERBAIKAN ---

        recyclerPosts.layoutManager = LinearLayoutManager(this)
        recyclerPosts.adapter = postAdapter

        // --- Inti dari LiveData ---
        // Kita "mengamati" properti 'posts' di dalam ViewModel.
        postViewModel.posts.observe(this, Observer { posts ->
            // Blok kode ini akan berjalan SETIAP KALI data di ViewModel berubah
            posts?.let {
                // Saat ada data baru, kirim ke adapter untuk ditampilkan
                postAdapter.updatePosts(it)
            }
        })
    }
}