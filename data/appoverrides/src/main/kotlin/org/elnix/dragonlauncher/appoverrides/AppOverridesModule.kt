package org.elnix.dragonlauncher.appoverrides

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppOverridesModule {
	@Provides
	@Singleton
	fun provideAppOverrides(): AppOverridesManager = AppOverridesManager()
}
