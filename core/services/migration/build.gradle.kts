plugins {
	alias(libs.plugins.dragon.library)
	alias(libs.plugins.dragon.hilt)
}

android {
	namespace = "org.elnix.dragonlauncher.services.migration"
}

dependencies {
	implementation(libs.kotlin.stdlib)
	implementation(libs.kotlinx.coroutines.core)
	implementation(libs.androidx.datastore.preferences.core)
	implementation(libs.timber)
	implementation(libs.dragon.logging)
	implementation(libs.settings.core)

	api(libs.dagger)
	api(libs.hilt.android)
	ksp(libs.hilt.compiler)

	implementation(project(":core:i18n"))
	implementation(project(":core:settings"))
	implementation(project(":data:database"))

	testImplementation(libs.junit)
	testImplementation(libs.robolectric)
}
