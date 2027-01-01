package org.elnix.dragonlauncher.colors

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object ColorsModule {
	@Provides
	@Singleton
	fun provideColorService(): ColorService = ColorServiceImpl()
}
