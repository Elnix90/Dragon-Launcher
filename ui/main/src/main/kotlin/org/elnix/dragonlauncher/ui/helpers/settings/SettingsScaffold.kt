package org.elnix.dragonlauncher.ui.helpers.settings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.elnix90.shared.ui.base.components.AnimatedFab
import io.github.elnix90.shared.ui.base.components.Spacer
import io.github.elnix90.shared.ui.base.modifiers.conditional
import io.github.elnix90.shared.ui.dragon.components.DragonButton
import io.github.elnix90.shared.ui.dragon.dialogs.UserValidation
import io.github.elnix90.shared.ui.dragon.text.DialogDescription
import io.github.elnix90.shared.ui.dragon.text.DialogTitle
import org.elnix.dragonlauncher.i18n.R
import org.elnix.dragonlauncher.ui.components.burger.MoreOptions
import org.elnix.dragonlauncher.ui.compositionslocals.LocalNavigator

@Composable
fun SettingsScaffold(
	title: String,
	helpText: String,
	helpUrl: String,
	resetTitle: String = stringResource(R.string.reset_default_settings),
	resetText: String?,
	onReset: (() -> Unit)?,
	onExit: (() -> Unit)? = null,
	moreOptions: ((() -> Unit) -> List<MoreOptions>)? = null,
	horizontalPadding: Dp = 16.dp,
	applyPadding: Boolean = true,
	scrollableContent: Boolean = true,
	imePadding: Boolean = true,
	lazyListState: LazyListState? = null,
	scrollState: ScrollState? = null,
	topContent: @Composable (ColumnScope.() -> Unit)? = null,
	bottomContent: @Composable (ColumnScope.() -> Unit)? = null,
	overlayContent: (@Composable BoxScope.() -> Unit)? = null,
	specialSettingsTitleContent: @Composable (() -> Unit)? = null,
	lazyContent: (LazyListScope.() -> Unit)? = null,
	content: @Composable (ColumnScope.() -> Unit)? = null
) {
	var showHelpDialog by remember { mutableStateOf(false) }
	var showResetDialog by remember { mutableStateOf(false) }

	requireNotNull(
		content ?: lazyContent
	) { "Must provide exactly one of content or lazyContent, not both or neither" }

	val navigator = LocalNavigator.current

	// Exit hook: runs whenever this screen leaves composition
	DisposableEffect(Unit) {
		onDispose { onExit?.invoke() }
	}

	@Composable
	fun ResetIcon() {
		if (onReset != null) {
			AnimatedFab(
				onClick = { showResetDialog = true },
				icon = R.drawable.reset,
				minSize = 50.dp,
				containerColor = MaterialTheme.colorScheme.secondary
			)
		}
	}

	@Composable
	fun HelpIcon() {
		AnimatedFab(
			onClick = { showHelpDialog = true },
			icon = R.drawable.help,
			minSize = 50.dp,
			containerColor = MaterialTheme.colorScheme.tertiary
		)
	}

	BoxWithConstraints {
		if (maxWidth <= maxHeight) {
			Scaffold(
				containerColor = Color.Transparent,
				modifier =
					Modifier
						.fillMaxSize()
						.conditional(imePadding) {
							imePadding()
						},
				contentWindowInsets =
					WindowInsets.safeDrawing.add(
						WindowInsets(
							top = 8.dp,
							left = horizontalPadding,
							right = horizontalPadding
						)
					),
				bottomBar = {
					val insets = WindowInsets.systemBars.only(WindowInsetsSides.Bottom)
					Column(
						modifier =
							Modifier
								.fillMaxWidth()
								.windowInsetsPadding(insets)
					) {
						if (bottomContent != null) {
							bottomContent()
							Spacer(5.dp)
						}

						SettingsTitleRow(
							title = title,
							moreOptions = moreOptions,
							onBack = navigator::onBack
						) {
							specialSettingsTitleContent?.invoke()
							ResetIcon()
							HelpIcon()
						}
					}
				}
			) { paddingValues ->

				Column(
					modifier =
						Modifier
							.conditional(applyPadding) {
								padding(paddingValues)
							}.fillMaxSize()
				) {
					if (topContent != null) {
						topContent()
					}

					if (lazyContent != null) {
						LazyColumn(
							verticalArrangement = Arrangement.spacedBy(16.dp),
							horizontalAlignment = Alignment.CenterHorizontally,
							modifier = Modifier.fillMaxSize(),
							state = lazyListState ?: rememberLazyListState()
						) { lazyContent() }
					} else {
						Column(
							verticalArrangement = Arrangement.spacedBy(16.dp),
							horizontalAlignment = Alignment.CenterHorizontally,
							modifier =
								Modifier
									.fillMaxSize()
									.conditional(scrollableContent) {
										verticalScroll(scrollState ?: rememberScrollState())
									}
						) { content!!() }
					}
				}
			}
		} else {
			Scaffold(
				containerColor = Color.Transparent,
				modifier =
					Modifier
						.fillMaxSize()
						.conditional(imePadding) {
							imePadding()
						},
				contentWindowInsets =
					WindowInsets.safeDrawing.add(
						WindowInsets(
							top = 8.dp,
							left = horizontalPadding,
							right = horizontalPadding
						)
					)
			) { paddingValues ->

				Row(
					modifier = Modifier
						.conditional(applyPadding) {
							padding(paddingValues)
						}.fillMaxSize(),
					horizontalArrangement = Arrangement.spacedBy(12.dp)
				) {
					SettingsTitleColumn(
						title = title,
						moreOptions = moreOptions,
						modifier = Modifier.fillMaxWidth(0.2f),
						onBack = navigator::onBack,
						resetAndHelp = {
							ResetIcon()
							HelpIcon()
						},
						specialContent = {
							specialSettingsTitleContent?.invoke()
						}
					)

					Column(Modifier.fillMaxSize()) {
						if (topContent != null) {
							topContent()
						}

						if (lazyContent != null) {
							LazyColumn(
								verticalArrangement = Arrangement.spacedBy(16.dp),
								horizontalAlignment = Alignment.CenterHorizontally,
								modifier = Modifier.weight(1f),
								state = lazyListState ?: rememberLazyListState()
							) { lazyContent() }
						} else {
							Column(
								verticalArrangement = Arrangement.spacedBy(16.dp),
								horizontalAlignment = Alignment.CenterHorizontally,
								modifier =
									Modifier
										.weight(1f)
										.conditional(scrollableContent) {
											verticalScroll(scrollState ?: rememberScrollState())
										}
							) { content!!() }
						}

						if (bottomContent != null) {
							bottomContent()
							Spacer(5.dp)
						}
					}
				}
			}
		}
		overlayContent?.invoke(this)
	}

	if (showHelpDialog) {
		SettingsHelpDialog(
			title = "$title ${stringResource(R.string.help)}",
			description = helpText,
			learnMoreUrl = helpUrl,
			onDismiss = { showHelpDialog = false }
		)
	}
	if (showResetDialog && resetText != null && onReset != null) {
		UserValidation(
			title = resetTitle,
			message = resetText,
			onDismiss = { showResetDialog = false }
		) {
			onReset()
			showResetDialog = false
		}
	}
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsHelpDialog(
	title: String,
	description: String,
	learnMoreUrl: String,
	onDismiss: () -> Unit
) {
	val uriHandler = LocalUriHandler.current

	AlertDialog(
		onDismissRequest = onDismiss,
		confirmButton = {
			DragonButton(
				onClick = {
					uriHandler.openUri(learnMoreUrl)
					onDismiss()
				},
				modifier = Modifier.fillMaxWidth()
			) {
				Icon(
					painter = painterResource(R.drawable.open_in_new),
					contentDescription = null
				)
				Spacer(5.dp)
				Text(stringResource(R.string.learn_more))
			}
		},
		icon = {
			Box(
				contentAlignment = Alignment.Center,
				modifier =
					Modifier
						.size(48.dp)
						.background(
							color = Color(0xFF1E7000),
							shape = MaterialShapes.Pill.toShape()
						)
			) {
				Icon(
					painter = painterResource(R.drawable.help),
					contentDescription = null,
					tint = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
		},
		title = {
			DialogTitle(
				text = title,
				modifier =
					Modifier
						.fillMaxWidth()
						.padding(bottom = 4.dp)
						.clip(MaterialTheme.shapes.large)
						.background(MaterialTheme.colorScheme.surface)
						.padding(8.dp)
			)
		},
		text = {
			DialogDescription(
				text = description,
				modifier =
					Modifier
						.padding(top = 8.dp)
						.verticalScroll(rememberScrollState())
			)
		},
		containerColor = MaterialTheme.colorScheme.surface,
		tonalElevation = 6.dp,
		shape = MaterialTheme.shapes.large
	)
}
