plugins {
	alias(libs.plugins.dragon.library)
	alias(libs.plugins.dragon.serialization)
	alias(libs.plugins.dragon.hilt)
}

android {
	namespace = "org.elnix.dragonlauncher.models"

	packaging {
		jniLibs.pickFirsts += "META-INF/gradle/incremental.annotation.processors"
	}
}

dependencies {
	implementation(libs.kotlin.stdlib)
	implementation(libs.kotlin.reflect)
	implementation(libs.timber)
	implementation(libs.androidx.compose.ui.unit)
	implementation(libs.androidx.compose.ui.geometry)
	implementation(libs.settings.core)

	implementation(libs.hilt.core)
	implementation(libs.hilt.android)
	ksp(libs.hilt.compiler)

	api(libs.dagger)
	api(libs.javax.inject)
	api(libs.androidx.appcompat)
	api(libs.androidx.compose.material3)
	api(libs.androidx.navigation3.runtime)
	api(libs.androidx.ui.graphics)
	api(libs.androidx.compose.runtime)
	api(libs.androidx.compose.ui.text)
	api(libs.androidx.fragment)
	implementation(libs.dragon.logging)
	api(libs.kotlinx.coroutines.core)

	runtimeOnly(libs.kotlinx.coroutines.android)

	implementation(project(":core:settings"))
	implementation(project(":core:i18n"))
	api(project(":core:services:timer"))
	implementation(project(":core:ktx"))

	api(project(":core:base"))
	api(project(":core:shizuku"))
	api(project(":core:permissions"))

	api(project(":core:services:logs"))
	api(project(":core:services:icons"))
	api(project(":core:services:fonts"))
	api(project(":core:services:backup"))
	api(project(":core:services:migration"))
	api(project(":core:services:swipe"))
	api(project(":core:services:colors"))
	api(project(":core:services:points"))
	api(project(":core:services:badges"))
	api(project(":core:services:widgets"))
	api(project(":core:services:recents"))
	api(project(":core:services:security"))
	api(project(":core:services:lifecycle"))
	api(project(":core:services:applaunch"))
	api(project(":core:services:compat"))

	implementation(project(":data:notifications"))
	api(project(":data:applications"))
	api(project(":data:workspaces"))
	api(project(":data:appoverrides"))
	api(project(":core:profiles"))
	implementation(libs.androidx.compose.runtime.annotation)
	implementation(libs.kotlinx.collections.immutable)
	api(project(":core:services:appshortcuts"))
}
