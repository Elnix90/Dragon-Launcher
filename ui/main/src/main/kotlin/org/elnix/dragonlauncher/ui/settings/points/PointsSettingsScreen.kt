package org.elnix.dragonlauncher.ui.settings.points

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.elnix90.annotations.SettingScreen
import io.github.elnix90.runtime.asMutableStateNull
import io.github.elnix90.runtime.asState
import io.github.elnix90.shared.theme.AppObjectsColors
import io.github.elnix90.shared.ui.animation.bouncySpec
import io.github.elnix90.shared.ui.base.asState
import io.github.elnix90.shared.ui.base.components.AnimatedFab
import io.github.elnix90.shared.ui.base.components.RowWithScrollIndicator
import io.github.elnix90.shared.ui.base.components.Spacer
import io.github.elnix90.shared.ui.base.modifiers.selfAlignHorizontally
import io.github.elnix90.shared.ui.base.remember.rememberInteractionSource
import io.github.elnix90.shared.ui.dragon.components.DragonButton
import io.github.elnix90.shared.ui.dragon.components.DragonGroupScope
import io.github.elnix90.shared.ui.dragon.components.DragonModalBottomSheet
import io.github.elnix90.shared.ui.dragon.components.DragonSettingsGroup
import io.github.elnix90.shared.ui.dragon.components.ValidateCancelButtons
import io.github.elnix90.shared.ui.dragon.dialogs.CustomAlertDialog
import io.github.elnix90.shared.ui.dragon.generic.MultiSelectConnectedButtonRow
import io.github.elnix90.shared.ui.dragon.text.DialogTitle
import io.github.elnix90.ui.Setting
import io.github.elnix90.ui.SettingAction
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.elnix.dragonlauncher.base.Constants
import org.elnix.dragonlauncher.base.Constants.Settings.TOUCH_THRESHOLD_PX
import org.elnix.dragonlauncher.base.cache.NestIntersectionShapesPathCache
import org.elnix.dragonlauncher.base.model.enumsui.toggle.NestEditTools
import org.elnix.dragonlauncher.base.model.enumsui.toggle.NestEditTools.EnterNest
import org.elnix.dragonlauncher.base.model.enumsui.toggle.NestEditTools.GoParentNest
import org.elnix.dragonlauncher.base.model.enumsui.toggle.NestEditTools.NestManagement
import org.elnix.dragonlauncher.base.model.enumsui.toggle.NestEditTools.ResetSystem
import org.elnix.dragonlauncher.base.model.enumsui.toggle.SelectedPointEditTools
import org.elnix.dragonlauncher.base.model.serializables.Action
import org.elnix.dragonlauncher.base.model.serializables.CustomGlow
import org.elnix.dragonlauncher.base.model.serializables.Point
import org.elnix.dragonlauncher.base.navigation.NavigationRoute
import org.elnix.dragonlauncher.base.theme.LocalExtraColors
import org.elnix.dragonlauncher.i18n.R
import org.elnix.dragonlauncher.ktx.alphaMultiplier
import org.elnix.dragonlauncher.ktx.distanceTo
import org.elnix.dragonlauncher.ktx.px
import org.elnix.dragonlauncher.ktx.rotateBy
import org.elnix.dragonlauncher.ktx.snapToGrid
import org.elnix.dragonlauncher.models.DrawerViewModel
import org.elnix.dragonlauncher.models.IconsViewModel
import org.elnix.dragonlauncher.models.PointsViewModel
import org.elnix.dragonlauncher.settings.stores.map.BehaviorSettingsStore.createLiveNestByDefaultWhenCreatingOpenCircleNestPoint
import org.elnix.dragonlauncher.settings.stores.map.DebugSettingsStore
import org.elnix.dragonlauncher.settings.stores.map.PrivateSettingsStore
import org.elnix.dragonlauncher.settings.stores.map.UiSettingsStore
import org.elnix.dragonlauncher.ui.base.activityViewModel
import org.elnix.dragonlauncher.ui.components.ActionPlacementTopBar
import org.elnix.dragonlauncher.ui.components.IntersectionShape
import org.elnix.dragonlauncher.ui.components.SelectedPointsTopBar
import org.elnix.dragonlauncher.ui.composition.LocalNestDebugOverlay
import org.elnix.dragonlauncher.ui.compositionslocals.LocalNavigator
import org.elnix.dragonlauncher.ui.dialogs.ActionPickerSheet
import org.elnix.dragonlauncher.ui.dialogs.GamblingInputDialog
import org.elnix.dragonlauncher.ui.dialogs.InitializationSheet
import org.elnix.dragonlauncher.ui.dialogs.NestManagementSheet
import org.elnix.dragonlauncher.ui.dialogs.editors.PointEditor
import org.elnix.dragonlauncher.ui.helpers.DebugZone
import org.elnix.dragonlauncher.ui.helpers.UndoRedoBlock
import org.elnix.dragonlauncher.ui.helpers.customobjects.GlowOverlay
import org.elnix.dragonlauncher.ui.helpers.customobjects.prewarmPathGlows
import org.elnix.dragonlauncher.ui.helpers.detectTransformGesturesWithStartAndEnd
import org.elnix.dragonlauncher.ui.helpers.settings.SettingsScaffold
import org.elnix.dragonlauncher.ui.helpers.swipe.NestOverlay
import org.elnix.dragonlauncher.ui.helpers.swipe.PointIcon
import org.elnix.dragonlauncher.ui.helpers.swipe.backgroundCenteredSquareGrid
import org.elnix.dragonlauncher.ui.helpers.swipe.rememberDrawParams
import org.elnix.dragonlauncher.ui.settings.points.PointsSettingsViewModel.TransformedOffset
import kotlin.time.Duration.Companion.milliseconds

@SuppressLint("ConfigurationScreenWidthHeight")
@OptIn(ExperimentalMaterial3Api::class)
@SettingScreen(NavigationRoute.PointsSettings::class)
@Composable
fun PointsSettingsScreen(
	viewModel: PointsSettingsViewModel,
	iconsViewModel: IconsViewModel = activityViewModel(),
	pointsViewModel: PointsViewModel = activityViewModel(),
	drawerViewModel: DrawerViewModel = activityViewModel()
) {
	val navigator = LocalNavigator.current
	val density = LocalDensity.current
	val extraColors = LocalExtraColors.current
	val config = LocalResources.current.configuration
	val scope = rememberCoroutineScope()

	val pointsService = pointsViewModel.pointsService
	val defaultPoint by pointsService.defaultPoint.asState()
	val defaultNest by pointsService.defaultNest.asState()
	val defaultIntersectionShape by pointsService.defaultIntersectionShape.asState()

	val points by pointsService.points.collectAsState()
	val nests by pointsService.nests.collectAsState()

	val primaryColor = MaterialTheme.colorScheme.primary

	var hasInitialized by PrivateSettingsStore.hasInitialized.asMutableStateNull()

	val snapPointsAngle by UiSettingsStore.snapPointsAngle.asState()
	val snapPointAngleThreshold by UiSettingsStore.snapPointAngleThreshold.asState()
	val showSnapPointAngleLines by UiSettingsStore.showSnapPointAngleLines.asState()
	val snapPointAngleLinesStartAngle by UiSettingsStore.snapPointAngleLinesStartAngle.asState()

	val allowFreePoints by UiSettingsStore.allowFreePoints.asState()
	val autoSeparatePoints by UiSettingsStore.autoSeparatePoints.asState()
	val autoMerge by UiSettingsStore.autoMerge.asState()

	val cellSizeDp by UiSettingsStore.pointsCellSizeDp.asState()
	val cellSizePx = cellSizeDp.px
	val showGridWhenSnappingIsOn by UiSettingsStore.showGridWhenSnappingIsOn.asState()

	val snapPoints by viewModel.snapPoints.collectAsState()

	fun Offset.snap(): Offset = if (snapPoints && allowFreePoints) this.snapToGrid(cellSizePx) else this

	/**
	 * Applies the full snapping settings to a point offset that is about to be committed/added:
	 * - the angle-snapping lines (when the point belongs to a shape and the setting is on)
	 * - the grid (when free points + grid snapping are on)
	 *
	 * Order matters: angle lines are computed relative to the shape center, then the grid snap aligns
	 * the final position onto the cell grid.
	 */
	fun Offset.snapWithSettings(shape: org.elnix.dragonlauncher.base.model.serializables.IntersectionShape?): Offset {
		val angleSnapped = viewModel.snapAngleToShape(this, shape?.getOffset(defaultIntersectionShape, false))
			?: this
		return angleSnapped.snap()
	}

	val createLiveNestByDefaultWhenCreatingOpenCircleNestPoint by createLiveNestByDefaultWhenCreatingOpenCircleNestPoint.asState()

	val selectedPointsIds: List<Int> by pointsService.selectedPointsIds.asState()
	val aSinglePointIsSelected = selectedPointsIds.size == 1

	var closestHoveredPoint by viewModel.closestHoveredPoint
	var closestHoveredTempOffset by viewModel.closestHoveredTempOffset
	var ableToLaunchHoverAction by viewModel.ableToLaunchHoverAction

	var showMoreSheet by viewModel.showMoreSheet
	var showGambleDialog by viewModel.showGambleDialog
	var showEditDefaultPoint by viewModel.showEditDefaultPoint
	var showAddDialog by viewModel.showAddDialog
	var showEditDialog by viewModel.showEditDialog
	var showNestManagementDialog by viewModel.showNestManagementDialog
	var showResetPointsAndNestsDialog by viewModel.showResetPointsAndNestsDialog

	// Manual placement mode state (multi-select "Place one by one")
	val manualPlacementQueue = viewModel.manualPlacementQueue
	val isInPlacementMode = manualPlacementQueue.isNotEmpty()

	var draggingMode by viewModel.draggingMode

	val nestsNavigationService = pointsViewModel.nestsNavigationService
	val nestId by nestsNavigationService.currentNestId.collectAsState()
	val currentNest = pointsService.findNestById(nestId)
	val shapes = remember(currentNest, defaultNest) { currentNest.getInterSectionShapes(defaultNest, false) }
	val shapePathsTrigger by NestIntersectionShapesPathCache.cacheTrigger.asState()
	LaunchedEffect(shapes, defaultIntersectionShape, shapePathsTrigger, primaryColor, density.density) {
		val paths =
			shapes.mapNotNull { shape ->
				val path = NestIntersectionShapesPathCache[shape] ?: return@mapNotNull null
				val size = shape.getSize(density.density, defaultIntersectionShape, false)
				(shape.getShape(defaultIntersectionShape, false) to size) to path
			}
		if (paths.size == shapes.size) {
			prewarmPathGlows(paths, primaryColor, with(density) { 30.dp.toPx() })
		}
	}
	val eraseColor = MaterialTheme.colorScheme.background.alphaMultiplier(0.5f)
	val draggedPointDrawParams =
		rememberDrawParams(
			eraseColor = eraseColor,
			isDefaultEditing = false,
			allowShowPointCenter = false,
			pointSettingsDisplay = true,
			showCancelZone = false,
			hideShapes = false,
			skipSelected = false,
			isTopPoint = false
		)

	val center by viewModel.center.asState()
	val manipulationSystem = viewModel.manipulationSystem

	LaunchedEffect(center) {
		manipulationSystem.center = center
	}
	LaunchedEffect(nestId) {
		manipulationSystem.reset()
	}

	val onBackgroundColor = MaterialTheme.colorScheme.onBackground

	/**
	 * I am soooooooooooooo proud of this thing actually
	 */
	val screenMaxDimensionPx =
		with(density) {
			maxOf(config.screenHeightDp, config.screenWidthDp).dp.toPx()
		}
	val cellNumber = viewModel.computeCellNumber(cellSizePx, screenMaxDimensionPx)

	fun Offset.toTr(): TransformedOffset = viewModel.TransformedOffset(this)

	/**
	 * Compute position of a point in the screen.
	 *
	 * ### NEVER TOUCH THAT AGAIN IT WORKS!!
	 * Mb I touched it but it still works :)
	 * @return the `transformed offset` of the point.
	 */
	fun Point.computePosition(): Offset = manipulationSystem.undoBoth(this.getPos())

	val selectedPointTempOffset = viewModel.selectedPointTempOffset
	var canvasOriginInRoot by remember { mutableStateOf(Offset.Zero) }

	val recomposeTrigger by pointsService.recomposeTrigger.asState()
	LaunchedEffect(recomposeTrigger, selectedPointsIds) {
		// First Delete all the keys that aren't selected anymore
		selectedPointTempOffset.keys.forEach { key ->
			if (key !in selectedPointsIds) {
				selectedPointTempOffset.remove(key)
			}
		}

		// Then:
		// - If the id is already in the list, animate it towards its required position
		// - If it is not present, add it
		selectedPointsIds.forEach { id ->
			val point = pointsService.findPointById(id) ?: return@forEach
			val pointPos = point.computePosition()
			val selected = selectedPointTempOffset[id]

			selected?.apply {
				this@apply.shapeId.value = point.shapeId

				// Another coroutine to avoid them to be launched one after another
				this@LaunchedEffect.launch {
					this@apply.offset.animateTo(
						targetValue = pointPos,
						animationSpec = bouncySpec()
					)
				}
			} ?: run {
				selectedPointTempOffset[id] =
					TempPos(
						shapeId = mutableStateOf(point.shapeId),
						offset = Animatable(pointPos, Offset.VectorConverter)
					)
			}
		}
	}

	LaunchedEffect(closestHoveredPoint) {
		ableToLaunchHoverAction = false
		closestHoveredPoint?.let {
			closestHoveredTempOffset = it.computePosition()
			delay(Constants.Settings.HOVER_POINT_DURATION.milliseconds)
			ableToLaunchHoverAction = true
		}
	}

	BackHandler(
		enabled = isInPlacementMode || selectedPointsIds.isNotEmpty() || nestId != 0
	) {
		when {
			isInPlacementMode -> manualPlacementQueue.clear()
			selectedPointsIds.isNotEmpty() -> pointsService.deselectAll()
			else -> nestsNavigationService.goBack()
		}
	}

	SettingsScaffold(
		title = stringResource(R.string.points_settings),
		onExit = { pointsService.persist() },
		helpText = null,
		onReset = null,
		resetText = null,
		horizontalPadding = 0.dp,
		scrollableContent = false,
		imePadding = false,
		specialSettingsTitleContent = {
			AnimatedFab(
				onClick = { showMoreSheet = true },
				icon = R.drawable.more_horiz
			)

			AnimatedFab(
				onClick = {
					pointsService.persist()
					navigator.navigate(NavigationRoute.Settings)
				},
				icon = R.drawable.settings
			)
		},
		bottomContent = {
			RowWithScrollIndicator(rememberScrollState()) {
				AnimatedFab(
					onClick = { showAddDialog = true },
					icon = R.drawable.add,
					minSize = 70.dp,
					containerColor = MaterialTheme.colorScheme.secondary
				)

				Column(
					verticalArrangement = Arrangement.spacedBy(5.dp),
					horizontalAlignment = Alignment.CenterHorizontally
				) {
					UndoRedoBlock(pointsService.undoRedo)

					val nestToGo =
						if (selectedPointsIds.size == 1) {
							val point = pointsService.findPointById(selectedPointsIds.first())
							if (point != null && point.action is Action.OpenNest) (point.action as Action.OpenNest).nestId else null
						} else {
							null
						}

					val canGoNest = nestToGo != null
					val canGoback = nestId != 0

					MultiSelectConnectedButtonRow(
						entries = NestEditTools.entries,
						enabled = {
							when (it) {
								NestManagement -> true
								GoParentNest -> canGoback
								EnterNest -> canGoNest
								ResetSystem -> manipulationSystem.canReset()
							}
						},
						checked = {
							when (it) {
								NestManagement -> true
								GoParentNest -> canGoback
								EnterNest -> canGoNest
								ResetSystem -> manipulationSystem.canReset()
							}
						}
					) { entry ->
						when (entry) {
							NestManagement -> {
								showNestManagementDialog = true
							}

							GoParentNest -> {
								nestsNavigationService.goBack()
								pointsService.deselectAll()
							}

							EnterNest -> {
								nestToGo?.let {
									nestsNavigationService.goToNest(it)
									pointsService.deselectAll()
								}
							}

							ResetSystem -> {
								manipulationSystem.resetAnimated(scope)
							}
						}
					}

					MultiSelectConnectedButtonRow(
						entries = SelectedPointEditTools.entries,
						checked = {
							when (it) {
								SelectedPointEditTools.Edit -> aSinglePointIsSelected
								SelectedPointEditTools.Duplicate -> selectedPointsIds.isNotEmpty()
								SelectedPointEditTools.Remove -> selectedPointsIds.isNotEmpty()
							}
						},
						enabled = {
							when (it) {
								SelectedPointEditTools.Edit -> aSinglePointIsSelected
								SelectedPointEditTools.Duplicate -> selectedPointsIds.isNotEmpty()
								SelectedPointEditTools.Remove -> selectedPointsIds.isNotEmpty()
							}
						}
					) { option ->
						when (option) {
							SelectedPointEditTools.Edit -> {
								showEditDialog = selectedPointsIds.firstOrNull() ?: return@MultiSelectConnectedButtonRow
							}

							SelectedPointEditTools.Remove -> {
								selectedPointsIds.forEach { id ->
									pointsService.removePoint(id)
								}
								pointsService.deselectAll()
							}

							SelectedPointEditTools.Duplicate -> {
								selectedPointsIds.forEach { id ->
									val oldPoint = pointsService.findPointById(id) ?: return@MultiSelectConnectedButtonRow
									val newId =
										pointsService.addPoint { newId ->
											oldPoint.copy(id = newId)
										}
									viewModel.select(newId)
									pointsService.autoSeparate(nestId, newId)
								}
							}
						}
					}
				}
			}
		},
		overlayContent = {
			if (selectedPointsIds.isNotEmpty() && draggingMode == DraggingMode.Point) {
				Canvas(
					Modifier
						.fillMaxSize()
						.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
				) {
					selectedPointsIds.forEach { id ->
						val point = pointsService.findPointById(id) ?: return@forEach
						if (point.nestId != nestId) return@forEach
						val pointCenter = canvasOriginInRoot + (selectedPointTempOffset[id]?.offset?.value ?: point.computePosition())
						withTransform({
							scale(viewModel.zoom.value, viewModel.zoom.value, pivot = pointCenter)
							rotate(viewModel.angle.value, pivot = pointCenter)
						}) {
							this.PointIcon(
								point = point,
								depth = 1,
								center = pointCenter,
								selected = true,
								drawParams = draggedPointDrawParams
							)
						}
					}
				}

				Canvas(
					Modifier
						.fillMaxSize()
						.graphicsLayer { alpha = 0.4f }
				) {
					selectedPointsIds.forEach { id ->
						val point = pointsService.findPointById(id) ?: return@forEach
						if (point.nestId != nestId) return@forEach
						val liveTargetId = point.liveNestTargetNestId ?: return@forEach
						val openNest = point.action as? Action.OpenNest
						if (openNest?.nestId == liveTargetId) return@forEach
						val nestedNest = pointsService.findNestById(liveTargetId)
						val pointCenter = canvasOriginInRoot + (selectedPointTempOffset[id]?.offset?.value ?: point.computePosition())
						withTransform({
							scale(viewModel.zoom.value, viewModel.zoom.value, pivot = pointCenter)
							rotate(viewModel.angle.value, pivot = pointCenter)
						}) {
							this.NestOverlay(
								nest = nestedNest,
								depth = 1,
								center = pointCenter,
								drawParams = draggedPointDrawParams
							)
						}
					}
				}
			}
		}
	) {
		Box(
			modifier =
				Modifier
					.fillMaxSize()
					.onGloballyPositioned { canvasOriginInRoot = it.positionInRoot() }
					.onSizeChanged { size ->
						// Updates the center and available width variables, that depends on the phone size and orientation.
						// Computes the larger size between width and height to ensure all points belongs to the hittable zone
						// The visual points and hitboxes are separated due to the need of a precise pointer input.
						// Should be synchronized using the [computePointPosition] function that relies on common
						// center to output the points position on screen

						val w = size.width.toFloat()
						val h = size.height.toFloat()
						viewModel.center.value = Offset(w / 2f, h / 2f)
					}
		) {
			/*
			 * Main Canva, draws the circles, and sub nests by recursivity.
			 *
			 * Uses [graphicsLayer] to apply transformation of [offset], [zoom] and [angle] and provide an easy way to navigate in the canvas
			 *
			 * - If the user drags a point, I draw it in the offset of where the finger is.
			 * - If the user has hovered a point for more than 500ms, a radial circle overlay spawns and indicates
			 *   that it can release to merge the 2 points
			 * - If the selected point is a live nest, it is drawn in transparency on top of it.
			 *   **Only if the nest isn't a OpenCircleNest that points to the same nest action**
			 */
			key(recomposeTrigger, selectedPointsIds, points.size, defaultPoint) {
				Box(
					Modifier
						.fillMaxSize()
						.graphicsLayer {
							translationX = -viewModel.offset.value.x * viewModel.zoom.value
							translationY = -viewModel.offset.value.y * viewModel.zoom.value
							scaleX = viewModel.zoom.value
							scaleY = viewModel.zoom.value
							rotationZ = viewModel.angle.value
							transformOrigin = TransformOrigin(0f, 0f)
						}
				) {
					Canvas(Modifier.fillMaxSize()) {
						if (allowFreePoints && snapPoints && showGridWhenSnappingIsOn) {
							backgroundCenteredSquareGrid(
								cellSizePx = cellSizeDp,
								color = onBackgroundColor,
								center = center,
								cells = cellNumber
							)
						}

						if (showSnapPointAngleLines && snapPointsAngle) {
							var a = snapPointAngleLinesStartAngle
							val finalAngle = 360 + snapPointAngleLinesStartAngle
							val defaultOffset = Offset(5000f, 0f)
							while (a < finalAngle) {
								val endPos = defaultOffset.rotateBy(a.toFloat())
								drawLine(
									start = center,
									end = center + endPos,
									color = onBackgroundColor.alphaMultiplier(0.5f)
								)

								a += snapPointAngleThreshold
							}
						}
					}

					NestOverlay(
						center = center,
						nest = currentNest,
						eraseColor = eraseColor,
						hideShapes = false,
						skipSelected = true
					)

					if (draggingMode == DraggingMode.Point) {
						// Draws the currently dragged point(s) on the screen,
						Canvas(Modifier.fillMaxSize()) {
							selectedPointTempOffset
								.values
								.mapNotNullTo(mutableSetOf()) { it.shapeId.value }
								.forEach { shapeId ->
									val shape = shapes.firstOrNull { it.id == shapeId } ?: return@Canvas
									val path = NestIntersectionShapesPathCache[shape] ?: return@Canvas

									this.IntersectionShape(
										path = path,
										shape =
											shape.copy(
												borderStroke = Dp.Unspecified,
												glow = CustomGlow(color = primaryColor, radius = 30.dp),
												color = Color.Transparent
											),
										defaultShape = defaultIntersectionShape,
										center = center,
										extraColors = extraColors,
										erase = false,
										isDefaultEditing = false,
										eraseColor = null
									)
								}
						}
					}

					// Animated Selected points
					selectedPointTempOffset.forEach { (id, tempPos) ->
						if (id !in selectedPointsIds) return@forEach
						val shapeId = tempPos.shapeId.value
						val pointOffset = tempPos.offset.value
							.toTr()
							.transformedOffset

						if (LocalNestDebugOverlay.current) {
							Canvas(Modifier.fillMaxSize()) {
								val endOffset: Offset =
									if (shapeId == null) {
										center
									} else {
										shapes.firstOrNull { it.id == shapeId }?.let { shape ->
											center + shape.getOffset(defaultIntersectionShape, false)
										} ?: center
									}

								drawLine(
									color = Color.White,
									start = endOffset,
									end = pointOffset
								)
							}
						}
					}
				}
			}

			Box(
				Modifier
					.fillMaxSize()
					.pointerInput(shapes) {
						detectTransformGesturesWithStartAndEnd(
							panZoomLock = true,
							onGesture = { fingerNumber, centroid, pan, gestureZoom, gestureRotate ->
								if (!draggingMode.isDragging) {
									when (fingerNumber) {
										1 -> {
											draggingMode = DraggingMode.Point

											// When only 1 finger is down, the centroid is the position of the finger
											val tr = centroid.toTr()
											val newSelectedPoint = (tr ifDistanceIsSmallEnough { tr.bestP })

											// Only select if not already
											if (newSelectedPoint != null && newSelectedPoint.id !in selectedPointsIds) {
												viewModel.select(newSelectedPoint.id)
											}
										}

										else -> {
											draggingMode = DraggingMode.Move
											pointsService.deselectAll()
										}
									}
								}

								if (fingerNumber > 1 && draggingMode == DraggingMode.Point) {
									draggingMode = DraggingMode.Move
									pointsService.deselectAll()
								}

								when (draggingMode) {
									DraggingMode.Move -> {
										val oldScale = viewModel.zoom.value
										val newScale = viewModel.zoom.value * gestureZoom

										// For natural zooming and rotating, the centroid of the gesture should
										// be the fixed point where zooming and rotating occurs.
										// We compute where the centroid was (in the pre-transformed coordinate
										// space), and then compute where it will be after this delta.
										// We then compute what the new offset should be to keep the centroid
										// visually stationary for rotating and zooming, and also apply the pan.
										scope.launch {
											viewModel.offset.snapTo(
												(viewModel.offset.value + centroid / oldScale).rotateBy(gestureRotate) -
													(centroid / newScale + pan / oldScale)
											)
											viewModel.zoom.snapTo(newScale)
											viewModel.angle.snapTo(viewModel.angle.value + gestureRotate)
										}
									}

									DraggingMode.Point -> {
										// 1. the selected points are updated in real time to provide visual feedback.
										//    If snapShapes is enabled, the closest shape should light up to indicate
										//    that when the user releases its finger, the point snaps to the shape
										selectedPointsIds.forEach { id ->
											val (_, previousOffset) = selectedPointTempOffset[id] ?: return@forEach
											val point = pointsService.findPointById(id) ?: return@forEach

											val tr = previousOffset.value.toTr()
											val newShapeId = viewModel.computePointMoved(point, tr.normalizedOffset, shapes, !allowFreePoints)

											selectedPointTempOffset[id]?.apply {
												this@apply.shapeId.value = newShapeId
												val oldOffset = this@apply.offset.value
												scope.launch {
													this@apply.offset.snapTo(oldOffset + pan)
												}
											}
										}

										// 2. If autoMerge is enabled, the closest point is analyzed and optionally light up
										//    to indicate a merge with the current dragged point
										if (autoMerge) {
											val tr = pan.toTr()
											val bestPExcept =
												pointsService.computeClosestExcept(
													ignoredPointId = selectedPointsIds.toSet(),
													normalizedPos = tr.normalizedOffset,
													nestId = nestId
												) ?: return@detectTransformGesturesWithStartAndEnd

											closestHoveredPoint =
												if (bestPExcept.getPos() distanceTo tr.normalizedOffset <= TOUCH_THRESHOLD_PX) {
													bestPExcept
												} else {
													null
												}
										}
									}

									else -> {
										error("Here the dragging mode is either Point or Move")
									}
								}
							},
							onGestureEnd = {
								if (draggingMode == DraggingMode.Point) {
									// 1) On finger release; if the user has hovered another point for long enough, (the glow overlay)
									//    do the computation to merge the 2 points
									if (ableToLaunchHoverAction && closestHoveredPoint != null) {
										val closest = closestHoveredPoint!!

										// When the action is to open a nest, put the point in that Nest
										if (closest.action is Action.OpenNest) {
											// Put all selected points into that nest
											selectedPointTempOffset.forEach { (id, _) ->
												pointsService.editPoint(id) { old ->
													val targetNestId = (closest.action as Action.OpenNest).nestId
													old.copy(nestId = targetNestId)
												}
											}
											pointsService.deselectAll()
										} else {
											val newNestId = pointsService.addNest()

											// Creates a new nest point, to open the newly created Nest
											val newNestPointId =
												pointsService.addPoint(false) { id ->
													Point(
														offset = closest.offset.snap(),
														shapeId = closest.shapeId,
														nestId = nestId,
														action =
															Action.OpenNest(
																newNestId
															),
														id = id,
														liveNestTargetNestId =
															if (createLiveNestByDefaultWhenCreatingOpenCircleNestPoint) {
																newNestId
															} else {
																null
															}
													)
												}

											// Creates a new go parent nest that'll be put on top of the nest, to easily exit this nest
											pointsService.addPoint(false) { id ->
												Point(
													offset = Offset(0f, -150f).snap(),
													nestId = newNestId,
													shapeId = 0,
													action = Action.GoParentNest,
													id = id
												)
											}

											selectedPointTempOffset.forEach { (id, _) ->
												pointsService.editPoint(id) { old ->
													old.copy(nestId = newNestId)
												}
											}
											pointsService.editPoint(closest.id) { old -> old.copy(nestId = newNestId) }

											pointsService.deselectAll()
											// Select here bc it adds it to the selectedPointTempOffset map
											viewModel.select(newNestPointId)
										}
									} else {
										// 2) No merging, just normal dragging and dropping
										selectedPointTempOffset.forEach { (id, tempPos) ->
											val finalPos =
												tempPos.offset.value
													.toTr()
													.normalizedOffset

											val shape = shapes.firstOrNull { it.id == tempPos.shapeId.value }

											pointsService.editPoint(id) { old ->
												old.copy(
													offset = finalPos.snapWithSettings(shape),
													shapeId = tempPos.shapeId.value
												)
											}

											if (autoSeparatePoints) {
												pointsService.autoSeparate(nestId, draggedPointId = id)
											}
										}
									}
								}
								closestHoveredPoint = null
								ableToLaunchHoverAction = false
								draggingMode = DraggingMode.None
							}
						)
					}.pointerInput(isInPlacementMode, nestId) {
						detectTapGestures(
							onTap = { tapOffset ->
								val tr = tapOffset.toTr()

								// Manual placement mode: place the current queued app where user tapped
								if (isInPlacementMode) {
									val action = manualPlacementQueue.removeAt(0)

									val newLiveNest =
										if (action is Action.OpenNest && createLiveNestByDefaultWhenCreatingOpenCircleNestPoint) {
											action.nestId
										} else {
											null
										}

									val newPoint =
										Point(
											id = -1,
											offset = tr.normalizedOffset,
											action = action,
											nestId = nestId,
											liveNestTargetNestId = newLiveNest
										)
									val shapeId = viewModel.computePointMoved(newPoint, tr.normalizedOffset, shapes, !allowFreePoints)
									val shape = shapes.firstOrNull { it.id == shapeId }

									val newPointId =
										pointsService.addPoint(false) { id ->
											newPoint.copy(
												id = id,
												shapeId = shapeId,
												offset = tr.normalizedOffset.snapWithSettings(shape)
											)
										}

									if (autoSeparatePoints) {
										pointsService.autoSeparate(nestId, newPointId)
									}
								} else {
									val bestP = tr ifDistanceIsSmallEnough { tr.bestP }

									if (bestP == null) {
										pointsService.deselectAll()
									} else {
										val id = bestP.id

										// Checks whether if there are only 1 point selected, and if it is the case, open its editor or nest
										if (selectedPointsIds.size == 1 && id in selectedPointsIds) {
											// Same point tapped -> if circle nest, open it, else edit point
											if (bestP.action is Action.OpenNest) {
												pointsService.deselectAll()
												nestsNavigationService.goToNest((bestP.action as Action.OpenNest).nestId)
											} else {
												showEditDialog = bestP.id
											}
										} else {
											// If the point is already selected, it'll deselect
											viewModel.select(id)
										}
									}
								}
							}
						)
					}
			)
			if (selectedPointsIds.isNotEmpty() && draggingMode != DraggingMode.Point) {
				Canvas(
					Modifier
						.fillMaxSize()
						.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
				) {
					selectedPointsIds.forEach { id ->
						val point = pointsService.findPointById(id) ?: return@forEach
						if (point.nestId != nestId) return@forEach
						val pointCenter = selectedPointTempOffset[id]?.offset?.value ?: point.computePosition()
						withTransform({
							scale(viewModel.zoom.value, viewModel.zoom.value, pivot = pointCenter)
							rotate(viewModel.angle.value, pivot = pointCenter)
						}) {
							this.PointIcon(
								point = point,
								depth = 1,
								center = pointCenter,
								selected = true,
								drawParams = draggedPointDrawParams
							)
						}
					}
				}

				Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = 0.4f }) {
					selectedPointsIds.forEach { id ->
						val point = pointsService.findPointById(id) ?: return@forEach
						if (point.nestId != nestId) return@forEach
						val liveTargetId = point.liveNestTargetNestId ?: return@forEach
						val openNest = point.action as? Action.OpenNest
						if (openNest?.nestId == liveTargetId) return@forEach
						val nestedNest = pointsService.findNestById(liveTargetId)
						val pointCenter = selectedPointTempOffset[id]?.offset?.value ?: point.computePosition()
						withTransform({
							scale(viewModel.zoom.value, viewModel.zoom.value, pivot = pointCenter)
							rotate(viewModel.angle.value, pivot = pointCenter)
						}) {
							this.NestOverlay(
								nest = nestedNest,
								depth = 1,
								center = pointCenter,
								drawParams = draggedPointDrawParams
							)
						}
					}
				}
			}

			val hoveredPointRadialGradientProgress by animateFloatAsState(if (ableToLaunchHoverAction) 1f else 0f)
			if (closestHoveredTempOffset != null && ableToLaunchHoverAction && hoveredPointRadialGradientProgress > 0f) {
				GlowOverlay(
					center = closestHoveredTempOffset!!,
					progress = hoveredPointRadialGradientProgress
				)
			}
		}
	}

	if (showMoreSheet) {
		DragonModalBottomSheet(
			onDismissRequest = { showMoreSheet = false },
			skipPartiallyExpanded = true
		) {
			Column(
				modifier =
					Modifier
						.heightIn(max = 600.dp)
						.verticalScroll(rememberScrollState()),
				verticalArrangement = Arrangement.spacedBy(5.dp)
			) {
				val interactionSources = remember { List(2) { MutableInteractionSource() } }

				ButtonGroup(
					overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) },
					modifier = Modifier.fillMaxWidth()
				) {
					customItem(
						buttonGroupContent = {
							SettingAction(
								title = R.string.edit_nest,
								icon = R.drawable.edit_nest
							) {
								DragonButton(
									onClick = {
										pointsService.deselectAll()
										navigator.navigate(NavigationRoute.NestEdit)
										showMoreSheet = false
									},
									modifier =
										Modifier
											.weight(1f)
											.animateWidth(interactionSources[0]),
									interactionSource = interactionSources[0]
								) {
									Icon(painter = painterResource(R.drawable.edit_nest), null)
									Spacer(5.dp)
									Text(stringResource(R.string.edit_nest_arg, nestId))
								}
							}
						},
						menuContent = {}
					)

					customItem(
						buttonGroupContent = {
							SettingAction(
								title = R.string.edit_default_point,
								icon = R.drawable.edit_rounded
							) {
								DragonButton(
									onClick = { showEditDefaultPoint = true },
									modifier =
										Modifier
											.weight(1f)
											.animateWidth(interactionSources[1]),
									interactionSource = interactionSources[1]
								) {
									Icon(painter = painterResource(R.drawable.edit_rounded), null)
									Spacer(5.dp)
									Text(stringResource(R.string.edit_default_point))
								}
							}
						},
						menuContent = { }
					)
				}

				DragonSettingsGroup(R.string.snapping) {
					Setting(UiSettingsStore.snapPointsAngle)
					AnimatedVisibility(snapPointsAngle) {
						Setting(UiSettingsStore.snapPointAngleThreshold)
					}
					AnimatedVisibility(snapPointsAngle) {
						Setting(UiSettingsStore.snapPointAngleLinesStartAngle)
					}
					AnimatedVisibility(snapPointsAngle) {
						Setting(UiSettingsStore.showSnapPointAngleLines)
					}
				}

				DragonSettingsGroup {
					Setting(UiSettingsStore.autoMerge)
					Setting(UiSettingsStore.multiSelectPoints)
//                    Setting(UiSettingsStore.autoSeparatePoints)
				}

				DragonSettingsGroup(R.string.advanced) {
					Setting(UiSettingsStore.allowFreePoints)
					AnimatedVisibility(allowFreePoints) {
						Column(
							verticalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
						) {
							this@DragonSettingsGroup.Setting(UiSettingsStore.snapPoints)
							this@DragonSettingsGroup.Setting(UiSettingsStore.snapPointsToShapes)
							this@DragonSettingsGroup.Setting(UiSettingsStore.pointsCellSizeDp)
							this@DragonSettingsGroup.Setting(UiSettingsStore.showGridWhenSnappingIsOn)
						}
					}
				}

				DragonSettingsGroup(R.string.miscellaneous) {
					SettingAction(
						title = R.string.select_all,
						icon = R.drawable.select_all
					) {
						DragonButton(
							onClick = {
								pointsService.selectAll(nestId)
								showMoreSheet = false
							}
						) {
							Icon(painter = painterResource(R.drawable.select_all), null)
							Spacer(5.dp)
							Text(stringResource(R.string.select_all))
						}
					}
					SettingAction(
						title = R.string.gamble_apps,
						icon = R.drawable.casino
					) {
						DragonButton(onClick = { showGambleDialog = true }) {
							Icon(painter = painterResource(R.drawable.casino), null)
							Spacer(5.dp)
							Text(stringResource(R.string.gamble_apps))
						}
					}
				}

				DragonSettingsGroup(R.string.dangerous_actions) {
					SettingAction(
						title = R.string.has_initialized_desc,
						icon = R.drawable.start
					) {
						DragonButton(
							onClick = {
								hasInitialized = false
								showMoreSheet = false
							}
						) {
							Icon(painter = painterResource(R.drawable.start), null)
							Spacer(5.dp)
							Text(stringResource(R.string.has_initialized_desc))
						}
					}
					SettingAction(
						title = R.string.point_reset_options,
						icon = R.drawable.delete_forever
					) {
						DragonButton(
							onClick = { showResetPointsAndNestsDialog = true },
							isCancel = true
						) {
							Icon(painter = painterResource(R.drawable.delete_forever), null)
							Spacer(5.dp)
							Text(stringResource(R.string.point_reset_options))
						}
					}
				}
			}
		}

		if (showGambleDialog) {
			GamblingInputDialog(
				initialSnap = snapPoints,
				onSelect = { number, snapToShapes ->
					repeat(number) {
						pointsService.addPoint(false) { id ->
							val newOffset =
								Offset(
									x = (-1000..1000).random().toFloat(),
									y = (-1000..1000).random().toFloat()
								)
							val newAction = Action.LaunchApp(drawerViewModel.userApps.value.random())

							val point =
								Point(
									id = id,
									offset = newOffset,
									nestId = nestId,
									action = newAction,
									shapeId = null
								)

							if (snapToShapes) {
								val shapeId =
									viewModel.computePointMoved(
										point = point,
										normalizedOffset = point.offset,
										shapes = shapes,
										forceSnap = true
									)
								point.copy(shapeId = shapeId)
							} else {
								point
							}
						}
					}
				}
			) {
				showMoreSheet = false
				showGambleDialog = false
			}
		}
	}

	if (showAddDialog) {
		ActionPickerSheet(
			onDismiss = {
				showAddDialog = false
			},
			onMultipleActionsSelected = { actions ->
				manualPlacementQueue.addAll(actions)
				showAddDialog = false
			}
		)
	}

	if (showEditDialog != null) {
		val editPointId = showEditDialog!!
		val editPoint = pointsService.findPointById(editPointId)

		editPoint?.let {
			PointEditor(
				point = editPoint,
				defaultPoint = defaultPoint,
				isDefaultEditing = false
			) { newPoint ->
				pointsService.editPoint(newPoint.id) { newPoint }

				viewModel.select(newPoint.id)
				showEditDialog = null
			}
		}
	}

	if (showNestManagementDialog) {
		NestManagementSheet(
			onSelect = {
				nestsNavigationService.goToNest(it.id)
				pointsService.deselectAll()
				showNestManagementDialog = false
			}
		) { showNestManagementDialog = false }
	}

	SelectedPointsTopBar(
		modifier = Modifier.selfAlignHorizontally(),
		points = points,
		selectedPointsIds = selectedPointsIds,
		onDeselect = { id -> viewModel.select(id) },
		onInvert = { pointsService.invertSelection(nestId) },
		onSelectAll = { pointsService.selectAll(nestId) },
		onDeselectAll = { pointsService.deselectAll() }
	)

	if (isInPlacementMode) {
		val remaining = manualPlacementQueue.size
		val currentPoint = Point.dummySwipePoint(manualPlacementQueue.first())
		ActionPlacementTopBar(remaining, currentPoint)
	}

	if (showEditDefaultPoint) {
		PointEditor(
			point = defaultPoint.copy(id = 0),
			defaultPoint = defaultPoint,
			isDefaultEditing = true
		) {
			pointsService.editDefaultPoint(newDefaultPoint = it)
			iconsViewModel.reloadAllPointsIcons()

			showEditDefaultPoint = false
		}
	}

	if (showResetPointsAndNestsDialog) {
		ResetPointsDialog(
			onDismiss = {
				showResetPointsAndNestsDialog = false
			}
		) { resetPoints, resetNests, resetDefaultPoint, resetDefaultNest, resetDefaultShape ->
			pointsService.reset(
				resetPoints = resetPoints,
				resetNests = resetNests,
				resetDefaultPoint = resetDefaultPoint,
				resetDefaultNest = resetDefaultNest,
				resetDefaultShape = resetDefaultShape
			)

			hasInitialized = false
			showResetPointsAndNestsDialog = false
		}
	}

	if (hasInitialized == false) {
		InitializationSheet {
			hasInitialized = true
		}
	}

	/*
	 * Debug Infos section
	 * Shows various information about the current settings state, may be unreadable when lots of points
	 */
	DebugZone(DebugSettingsStore.settingsDebugInfo) {
		Text("current nest: $currentNest")
		Text("Points number: ${points.size}")
		Text("Nests number: ${nests.size}")
		Text("current Nest shapes number: ${shapes.size}")
		val firstPoint =
			selectedPointsIds.firstOrNull()?.let {
				pointsService.findPointById(it)
			}
		Text("first selected point: $firstPoint")
	}
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ResetPointsDialog(
	onDismiss: () -> Unit,
	onReset: (
		resetPoints: Boolean,
		resetNests: Boolean,
		resetDefaultPoint: Boolean,
		resetDefaultNest: Boolean,
		resetDefaultShape: Boolean
	) -> Unit
) {
	var resetPoints by rememberSaveable { mutableStateOf(true) }
	var resetNests by rememberSaveable { mutableStateOf(true) }
	var resetDefaultPoint by rememberSaveable { mutableStateOf(true) }
	var resetDefaultNest by rememberSaveable { mutableStateOf(true) }
	var resetDefaultShape by rememberSaveable { mutableStateOf(true) }

	CustomAlertDialog(
		onDismissRequest = onDismiss,
		alignment = Alignment.Center,
		modifier = Modifier.padding(16.dp),
		confirmButton = {
			ValidateCancelButtons(
				confirmText = stringResource(R.string.ok),
				cancelText = stringResource(R.string.cancel),
				onCancel = onDismiss,
				validateEnabled = resetPoints || resetNests || resetDefaultPoint || resetDefaultNest || resetDefaultShape,
				onConfirm = {
					onReset(resetPoints, resetNests, resetDefaultPoint, resetDefaultNest, resetDefaultShape)
					onDismiss()
				}
			)
		},
		icon = {
			Box(
				contentAlignment = Alignment.Center,
				modifier =
					Modifier
						.size(48.dp)
						.background(
							color = MaterialTheme.colorScheme.errorContainer,
							shape = MaterialShapes.Pill.toShape()
						)
			) {
				Icon(
					painter = painterResource(R.drawable.warning),
					contentDescription = null,
					tint = MaterialTheme.colorScheme.onErrorContainer,
					modifier = Modifier.padding(5.dp)
				)
			}
		},
		title = {
			DialogTitle(
				text = stringResource(R.string.point_reset_options),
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
			DragonSettingsGroup {
				ResetOption(R.string.reset_points, resetPoints) { resetPoints = !resetPoints }
				ResetOption(R.string.reset_nests, resetNests) { resetNests = !resetNests }
				ResetOption(R.string.reset_default_point, resetDefaultPoint) { resetDefaultPoint = !resetDefaultPoint }
				ResetOption(R.string.reset_default_nest, resetDefaultNest) { resetDefaultNest = !resetDefaultNest }
				ResetOption(R.string.reset_default_shape, resetDefaultShape) { resetDefaultShape = !resetDefaultShape }
			}
		}
	)
}

@Composable
private fun DragonGroupScope.ResetOption(
	text: Int,
	checked: Boolean,
	onCheckedChange: () -> Unit
) {
	val interactionSource = rememberInteractionSource()
	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		modifier = Modifier
			.dragonSettingGroup {
				clickable(interactionSource = interactionSource, onClick = onCheckedChange)
			}
	) {
		Checkbox(
			checked = checked,
			onCheckedChange = null,
			interactionSource = interactionSource,
			colors = AppObjectsColors.checkboxColors()
		)
		Text(
			text = stringResource(text),
			style = MaterialTheme.typography.bodySmall,
			color = MaterialTheme.colorScheme.onSurface,
			modifier = Modifier.padding(end = 8.dp)
		)
	}
}
