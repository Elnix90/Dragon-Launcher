package org.elnix.dragonlauncher.usagestats

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object UsageStatsModule {
	@Provides
	@Singleton
	fun provideUsageStatsService(): UsageStatsService = UsageStatsServiceImpl()
}
