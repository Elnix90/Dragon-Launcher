package org.elnix.dragonlauncher.recents

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton
import org.elnix.dragonlauncher.applications.AppRepository

@Module
@InstallIn(SingletonComponent::class)
internal object RecentsModule {
	@Provides
	@Singleton
	fun provideRecentsService(
		applicationRepository: AppRepository
	): RecentsService = RecentsServiceImpl(applicationRepository)
}
