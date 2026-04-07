package com.caiosilva.skillforge.feature.challenges.di

import com.caiosilva.skillforge.feature.challenges.registry.ChallengeRegistry
import com.caiosilva.skillforge.feature.home.ChallengeDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ChallengeModule {

    @Binds
    abstract fun bindChallengeDataSource(
        registry: ChallengeRegistry,
    ): ChallengeDataSource
}
