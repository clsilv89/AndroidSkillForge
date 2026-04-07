package com.caiosilva.skillforge.core.model

data class Category(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val challenges: List<Challenge>,
)
