package com.caiosilva.skillforge.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
data class CategoryRoute(val categoryId: String)

@Serializable
data class ChallengeRoute(val challengeId: String)
