package org.elnix.dragonlauncher.ui

import android.app.Application
import androidx.compose.runtime.Stable
import androidx.lifecycle.AndroidViewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import dagger.hilt.android.lifecycle.HiltViewModel
import org.elnix.dragonlauncher.base.navigation.NavigationRoute
import javax.inject.Inject

@Stable
@HiltViewModel
class MainAppUiViewModel
	@Inject
	constructor(
		application: Application
	) : AndroidViewModel(application) {
		// Held in the ViewModel so configuration changes keep the screen, but process death returns home.
		val backStack: NavBackStack<NavKey> = NavBackStack(NavigationRoute.Main)
	}
