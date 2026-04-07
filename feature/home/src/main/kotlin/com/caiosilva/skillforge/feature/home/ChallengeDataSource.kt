package com.caiosilva.skillforge.feature.home

import com.caiosilva.skillforge.core.model.Category
import com.caiosilva.skillforge.core.model.Challenge

interface ChallengeDataSource {
    fun getAllCategories(): List<Category>
    fun getChallengeById(challengeId: String): Challenge?
    fun getCategoryById(categoryId: String): Category?
}
