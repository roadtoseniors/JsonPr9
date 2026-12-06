package com.example.jsonpr9

data class Care(
    val water: String,
    val light: String
)

data class Plant(
    val id: Int,
    val name: String,
    val heightCm: Int,
    val flowering: Boolean,
    val care: Care?,          // может отсутствовать или быть null
    val colors: List<String>
)
