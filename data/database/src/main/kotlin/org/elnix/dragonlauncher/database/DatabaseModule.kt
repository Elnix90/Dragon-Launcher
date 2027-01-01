package org.elnix.dragonlauncher.database
import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.elnix90.core.settings.SettingDao
import io.github.elnix90.core.settings.SettingsRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
	@Provides
	@Singleton
	fun provideAppDatabase(
		@ApplicationContext ctx: Context
	): AppDatabase =
		AppDatabase.getInstance(ctx)

	@Provides
	@Singleton
	fun provideSettingDao(db: AppDatabase): SettingDao = db.settingDao()

	@Provides
	@Singleton
	fun provideSettingsRepository(dao: SettingDao): SettingsRepository = SettingsRepository(dao)
}
