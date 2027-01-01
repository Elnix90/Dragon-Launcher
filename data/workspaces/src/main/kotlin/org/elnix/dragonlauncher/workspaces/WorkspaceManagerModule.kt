package org.elnix.dragonlauncher.workspaces

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object WorkspaceManagerModule {
	@Provides
	@Singleton
	fun provideWorkspaceManager(): WorkspacesManager = WorkspacesManager()
}
