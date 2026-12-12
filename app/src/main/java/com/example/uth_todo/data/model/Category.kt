package com.example.uth_todo.data.model

data class Category(
    val id: Int,
    val name: String
)

// Hai danh mục dùng chung
val studyCategory = Category(
    id = 1,
    name = "Học tập"
)

val lifeCategory = Category(
    id = 2,
    name = "Cuộc sống"
)
