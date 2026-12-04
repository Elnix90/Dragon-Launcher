plugins {
	alias(libs.plugins.dragon.library)
	alias(libs.plugins.dragon.serialization)
	alias(libs.plugins.dragon.hilt)
}

android {
	namespace = "org.elnix.dragonlauncher.services.usagestats"
}

dependencies {
	implementation(libs.kotlin.stdlib)
	implementation(libs.kotlinx.serialization.core)
	implementation(libs.kotlinx.serialization.json)
	implementation(libs.settings.core)
	implementation(libs.jakarta.inject)
	implementation(libs.hilt.core)
	implementation(libs.hilt.android)
	implementation(libs.dragon.logging)
	implementation(libs.timber)
	ksp(libs.hilt.compiler)

	api(libs.dagger)
	api(libs.kotlinx.coroutines.core)

	runtimeOnly(libs.kotlinx.coroutines.android)

	implementation(project(":core:ktx"))
	implementation(project(":core:base"))
	implementation(project(":core:settings"))

	testImplementation(libs.junit)
}
