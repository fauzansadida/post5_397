package com.dida.post5_397.adapter // Pastikan paket Anda benar

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.dida.post5_397.R
import com.dida.post5_397.model.Post // <-- Pastikan import model ini benar
import com.google.android.material.imageview.ShapeableImageView

// --- INI ADALAH BARIS YANG PERLU DIPERBAIKI ---
// Kita tambahkan 'onDeleteClick' di sini
class PostAdapter(
    private var posts: MutableList<Post>,
    private val onEditClick: (Post) -> Unit,
    private val onDeleteClick: (Post) -> Unit // <-- TAMBAHKAN INI
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val postAvatar: ShapeableImageView = view.findViewById(R.id.img_post_avatar)
        val postUsername: TextView = view.findViewById(R.id.tv_post_username)
        val postImage: ImageView = view.findViewById(R.id.img_post_main)
        val postCaption: TextView = view.findViewById(R.id.tv_post_caption)
        val postMenu: ImageView = view.findViewById(R.id.img_post_menu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.postUsername.text = post.username
        holder.postCaption.text = post.caption

        Glide.with(holder.itemView.context).load(post.avatarUrl).circleCrop().into(holder.postAvatar)
        Glide.with(holder.itemView.context).load(post.postImageUrl).into(holder.postImage)

        holder.postMenu.setOnClickListener { view ->
            showPopupMenu(view, post)
        }
    }

    private fun showPopupMenu(view: View, post: Post) {
        val popup = PopupMenu(view.context, view)
        popup.menu.add("Edit")
        popup.menu.add("Hapus")

        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.title) {
                "Edit" -> {
                    onEditClick(post)
                    true
                }
                "Hapus" -> {
                    onDeleteClick(post) // Panggil lambda hapus
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    override fun getItemCount() = posts.size

    fun updatePosts(newPosts: MutableList<Post>) {
        posts = newPosts
        notifyDataSetChanged()
    }
}