package com.dida.post5_397.model
import java.util.UUID

// data class agar kita bisa pakai fungsi .copy()
data class Post(
    // id unik untuk membedakan tiap post
    val id: String = UUID.randomUUID().toString(),
    val username: String,
    val avatarUrl: String,
    val postImageUrl: String,
    val caption: String
)