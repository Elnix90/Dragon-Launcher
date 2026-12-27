package org.elnix.dragonlauncher.ui.settings.nests

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.AnimationVector2D
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceAtMost
import io.github.elnix90.annotations.SettingScreen
import io.github.elnix90.runtime.asMutableState
import io.github.elnix90.runtime.asState
import io.github.elnix90.shared.ui.base.asMutableState
import io.github.elnix90.shared.ui.base.asState
import io.github.elnix90.shared.ui.base.components.AnimatedFab
import io.github.elnix90.shared.ui.dragon.components.DragonButton
import io.github.elnix90.shared.ui.dragon.components.DragonModalBottomSheet
import io.github.elnix90.shared.ui.dragon.components.DragonSettingsGroup
import io.github.elnix90.shared.ui.dragon.components.SwitchRow
import io.github.elnix90.shared.ui.dragon.generic.MultiSelectConnectedButtonRow
import io.github.elnix90.ui.Setting
import kotlinx.coroutines.launch
import org.elnix.dragonlauncher.base.Constants.Settings.TOUCH_THRESHOLD_PX
import org.elnix.dragonlauncher.base.Constants.SettingsDocs
import org.elnix.dragonlauncher.base.model.enumsui.toggle.NestEditTools
import org.elnix.dragonlauncher.base.model.enumsui.toggle.NestEditTools.GoParentNest
import org.elnix.dragonlauncher.base.model.enumsui.toggle.NestEditTools.NestManagement
import org.elnix.dragonlauncher.base.model.enumsui.toggle.NestEditTools.ResetSystem
import org.elnix.dragonlauncher.base.model.enumsui.toggle.ShapesEditTools
import org.elnix.dragonlauncher.base.model.serializables.Action
import org.elnix.dragonlauncher.base.model.serializables.IntersectionShape
import org.elnix.dragonlauncher.base.model.serializables.IntersectionShape.Companion.highlightedIfSelected
import org.elnix.dragonlauncher.base.model.serializables.Nest
import org.elnix.dragonlauncher.base.model.serializables.Point
import org.elnix.dragonlauncher.base.navigation.ManipulationSystem
import org.elnix.dragonlauncher.base.navigation.NavigationRoute
import org.elnix.dragonlauncher.base.resolveShape
import org.elnix.dragonlauncher.base.theme.LocalExtraColors
import org.elnix.dragonlauncher.i18n.R
import org.elnix.dragonlauncher.ktx.alphaMultiplier
import org.elnix.dragonlauncher.ktx.distanceTo
import org.elnix.dragonlauncher.ktx.px
import org.elnix.dragonlauncher.ktx.rotateBy
import org.elnix.dragonlauncher.ktx.snapToGrid
import org.elnix.dragonlauncher.ktx.snapToRound
import org.elnix.dragonlauncher.ktx.toPath
import org.elnix.dragonlauncher.models.PointsViewModel
import org.elnix.dragonlauncher.settings.stores.map.DebugSettingsStore
import org.elnix.dragonlauncher.settings.stores.map.UiSettingsStore
import org.elnix.dragonlauncher.ui.base.activityViewModel
import org.elnix.dragonlauncher.ui.components.IntersectionShape
import org.elnix.dragonlauncher.ui.compositionslocals.LocalNavigator
import org.elnix.dragonlauncher.ui.dialogs.NestManagementSheet
import org.elnix.dragonlauncher.ui.dialogs.editors.IntersectionShapeEditor
import org.elnix.dragonlauncher.ui.dialogs.editors.NestEditor
import org.elnix.dragonlauncher.ui.helpers.DebugZone
import org.elnix.dragonlauncher.ui.helpers.UndoRedoBlock
import org.elnix.dragonlauncher.ui.helpers.detectTransformGesturesWithStartAndEnd
import org.elnix.dragonlauncher.ui.helpers.settings.SettingsScaffold
import org.elnix.dragonlauncher.ui.helpers.swipe.NestOverlay
import org.elnix.dragonlauncher.ui.helpers.swipe.backgroundCenteredSquareGrid
import org.elnix.dragonlauncher.ui.helpers.swipe.centerOfNest

@SuppressLint("ConfigurationScreenWidthHeight")
@OptIn(ExperimentalMaterial3Api::class)
@SettingScreen(NavigationRoute.NestEdit::class)
@Composable
fun NestEditTab(pointsViewModel: PointsViewModel = activityViewModel()) {
	val navigator = LocalNavigator.current
	val density = LocalDensity.current
	val scope = rememberCoroutineScope()

	val pointsService = pointsViewModel.pointsService

	val points by pointsService.points.collectAsState()
	val nestNavigation = pointsViewModel.nestsNavigationService

	val defaultShape by pointsService.defaultIntersectionShape.asState()
	val defaultNest by pointsService.defaultNest.asState()

	val nestId by nestNavigation.currentNestId.collectAsState()
	val currentNest = pointsService.findNestById(nestId)

	var snapShapesOffset by UiSettingsStore.snapShapesOffset.asMutableState()
	var snapShapesCenter by UiSettingsStore.snapShapesCenter.asMutableState()
//    var snapShapesScale by UiSettingsStore.snapShapesScale.asMutableState()
	var snapShapeAngle by UiSettingsStore.snapShapeAngle.asMutableState()

	val snapOffsetThreshold = 30.dp.px

	val cellSizeDp by UiSettingsStore.nestsCellSizeDp.asState()
	val cellSizePx = cellSizeDp.px
	val showGridWhenSnappingIsOn by UiSettingsStore.showGridWhenSnappingIsOn.asState()

	fun IntersectionShape.snap(): IntersectionShape {
		val offset = this.getOffset(defaultShape, false)

		val newOffset =
			when {
				snapShapesCenter && snapShapesOffset -> offset.snapToGrid(cellSizePx).snapToRound(Offset.Zero, snapOffsetThreshold)
				snapShapesCenter -> offset.snapToRound(Offset.Zero, snapOffsetThreshold)
				snapShapesOffset -> offset.snapToGrid(cellSizePx)
				else -> offset
			}
//        val newScale = if (snapShapesScale) {
//            val oldScale = this.scale
//            val newScale = oldScale.snapToRound(1f, 0.5f)
//
//            val scaleChange = newScale / oldScale
//
//            newOffset *= scaleChange
//
//            newScale
//        } else {
//            this.scale
//        }

		val newRotation = if (snapShapeAngle) this.getRotation(defaultShape, false).snapToRound(0, 20) else this.rotation

		return this.copy(
			offset = newOffset.takeIf { it != (defaultShape.offset ?: IntersectionShape.defaultOffset) },
//            scale = newScale,
			rotation = newRotation.takeIf { it != (defaultShape.rotation ?: IntersectionShape.defaultRotation) }
		)
	}

	var showEditCurrentNestSheet by remember { mutableStateOf(false) }
	var showMoreSheet by remember { mutableStateOf(false) }
	var showEditDefaultNestSheet by remember { mutableStateOf(false) }
	var showEditDefaultShapeDialog by remember { mutableStateOf(false) }

	var showNestManagementDialog by remember { mutableStateOf(false) }
	var center by remember { mutableStateOf(Offset.Zero) }

	var selectedShapeId: Int? by remember { mutableStateOf(null) }
	var draggingMode by remember { mutableStateOf(ShapeDraggingMode.None) }

	var tempCancelZone by remember { mutableStateOf(currentNest.getCancelZone(defaultNest, false)) }

	val shapes: SnapshotStateMap<IntersectionShape, Path> = remember { mutableStateMapOf() }

	fun addPath(shape: IntersectionShape) {
		shapes[shape] = shape.getShape(defaultShape, false).resolveShape().toPath(shape.getSize(density.density, defaultShape, false), density)
	}

	LaunchedEffect(defaultShape.offset, defaultShape, defaultNest.intersectionShapes, currentNest.intersectionShapes) {
		shapes.clear()
		currentNest.getInterSectionShapes(defaultNest, false).forEach { shape ->
			addPath(shape)
		}
		// Reset the selected shape. if you only added new ones, it'll resolve to the same as before, but if you removed the current selected one, it'll deselect cause it won't find it
		selectedShapeId = shapes.keys.find { it.id == selectedShapeId }?.id
	}

	var witnessShape: IntersectionShape? by remember { mutableStateOf(null) }
	var netOffsetChange by remember { mutableStateOf(Offset.Zero) }

	fun saveCurrentNest() {
		pointsService.updateNest(nestId) { old ->
			old.copy(
				intersectionShapes =
					shapes.keys
						.mapTo(mutableSetOf()) { it.snap() }
						.takeIf { it != (defaultNest.intersectionShapes ?: Nest.defaultIntersectionShapes) }
			)
		}
	}

	var recomposeTrigger by pointsService.recomposeTrigger.asMutableState()

	val manipulationSystem = remember { ManipulationSystem(center) }
	LaunchedEffect(center) {
		manipulationSystem.center = center
	}

	val offset: Animatable<Offset, AnimationVector2D> = manipulationSystem.offset
	val angle: Animatable<Float, AnimationVector1D> = manipulationSystem.angle
	val zoom: Animatable<Float, AnimationVector1D> = manipulationSystem.zoom

	val primaryColor = MaterialTheme.colorScheme.primary
	val onBackgroundColor = MaterialTheme.colorScheme.onBackground
	val extraColors = LocalExtraColors.current
	val config = LocalResources.current.configuration

	/**
	 * I am soooooooooooooo proud of this thing actually
	 */
	val cellNumber =
		remember(cellSizePx, zoom.value, offset.value) {
			val dist = offset.value.getDistance()
			val screenMaxDimension =
				with(density) {
					maxOf(config.screenHeightDp, config.screenWidthDp).dp.toPx()
				}

			(((dist + screenMaxDimension) / cellSizePx) * 1.5 * (1 / zoom.value)).toInt().fastCoerceAtMost(5000)
		}

	// Unwind an active shape selection before leaving; otherwise defer to NavDisplay so the
	// predictive-back gesture animates the pop (and onExit persists the nest).
	BackHandler(enabled = selectedShapeId != null) { selectedShapeId = null }

	SettingsScaffold(
		title = stringResource(R.string.edit_nest_arg, nestId),
		onExit = {
			saveCurrentNest()
			pointsService.persist()
		},
		onReset = null,
		resetText = null,
		helpText = stringResource(R.string.nest_editor_help),
		helpUrl = SettingsDocs.NEST_EDITOR,
		resetTitle = stringResource(R.string.reset_nest),
		horizontalPadding = 0.dp,
		scrollableContent = false,
		specialSettingsTitleContent = {
			AnimatedFab(
				onClick = { showMoreSheet = true },
				icon = R.drawable.more_horiz
			)
		},
		bottomContent = {
			Row(
				horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
			) {
				AnimatedFab(
					onClick = { showEditCurrentNestSheet = true },
					icon = R.drawable.edit_rounded,
					minSize = 70.dp,
					containerColor = MaterialTheme.colorScheme.secondary
				)

				AnimatedFab(
					onClick = {
						pointsService.deselectAll()
						navigator.navigate(NavigationRoute.PointsSettings)
						showMoreSheet = false
					},
					icon = R.drawable.edit_nest,
					minSize = 70.dp,
					containerColor = MaterialTheme.colorScheme.tertiary
				)

				Column(
					verticalArrangement = Arrangement.spacedBy(5.dp),
					horizontalAlignment = Alignment.CenterHorizontally
				) {
					UndoRedoBlock(pointsService.undoRedo)

					MultiSelectConnectedButtonRow(
						entries = NestEditTools.entries,
						enabled = {
							when (it) {
								NestManagement -> true
								GoParentNest -> nestId != 0
								ResetSystem -> manipulationSystem.canReset()
							}
						},
						checked = {
							when (it) {
								NestManagement -> true
								GoParentNest -> nestId != 0
								ResetSystem -> manipulationSystem.canReset()
							}
						}
					) { entry ->
						when (entry) {
							NestManagement -> {
								showNestManagementDialog = true
							}

							GoParentNest -> {
								nestNavigation.goBack()
							}

							ResetSystem -> {
								manipulationSystem.resetAnimated(scope)
							}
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
					.onSizeChanged { size ->
						// Updates the center and available width variables, that depends on the phone size and orientation.
						// Computes the larger size between width and height to ensure all points belongs to the hittable zone
						// The visual points and hitboxes are separated due to the need of a precise pointer input.
						// Should be synchronized using the [computePointPosition] function that relies on common
						// center to output the points position on screen

						val w = size.width.toFloat()
						val h = size.height.toFloat()
						center = Offset(w / 2f, h / 2f)
					}
		) {
			key(currentNest, recomposeTrigger, tempCancelZone) {
				Box(
					Modifier
						.fillMaxSize()
						.graphicsLayer {
							translationX = -offset.value.x * zoom.value
							translationY = -offset.value.y * zoom.value
							scaleX = zoom.value
							scaleY = zoom.value
							rotationZ = angle.value
							transformOrigin = TransformOrigin(0f, 0f)
						}
				) {
					Canvas(Modifier.fillMaxSize()) {
						if (snapShapesOffset && showGridWhenSnappingIsOn) {
							backgroundCenteredSquareGrid(
								cellSizePx = cellSizeDp,
								color = onBackgroundColor,
								center = center,
								cells = cellNumber
							)
						}

						shapes.forEach { (shape, path) ->
							val selected = shape.id == selectedShapeId
							this.IntersectionShape(
								path = path,
								shape = shape.snap().highlightedIfSelected(selected, primaryColor),
								defaultShape = defaultShape,
								center = center,
								extraColors = extraColors,
								erase = false,
								isDefaultEditing = false,
								eraseColor = null
							)
						}
					}

					NestOverlay(
						center = center,
						nest =
							currentNest.copy(
								intersectionShapes = shapes.keys.mapTo(mutableSetOf()) { it.snap() },
								cancelZone = tempCancelZone
							),
						depth = Int.MAX_VALUE,
						eraseColor = MaterialTheme.colorScheme.background.alphaMultiplier(0.5f),
						showCancelZone = true,
						hideShapes = true
					)

					Canvas(Modifier.fillMaxSize()) {
						centerOfNest(center)
					}
				}
			}

			Box(
				Modifier
					.fillMaxSize()
					.pointerInput(Unit, nestId) {
						fun findClosestShape(normalizedOffset: Offset): IntersectionShape? {
							if (shapes.isEmpty()) return null
							val threshold = TOUCH_THRESHOLD_PX / zoom.value
							val (minOffset, shape) =
								shapes.keys
									.map { shape ->
										pointsService.computePointOffsetRealTime(
											point = Point(
												id = -1,
												offset = normalizedOffset,
												action = Action.None,
												shapeId = shape.id,
												nestId = nestId
											),
											shape = shape
										) to shape
									}.minBy { (offset, _) -> offset distanceTo normalizedOffset }

							return if ((minOffset distanceTo normalizedOffset) <= threshold) shape else null
						}

						detectTransformGesturesWithStartAndEnd(
							panZoomLock = true,
							onGesture = { fingerNumber, centroid, pan, gestureZoom, gestureRotate ->
								if (!draggingMode.isDragging) {
									when (fingerNumber) {
										1 -> {
											val canvasCentroid = manipulationSystem.normalize(manipulationSystem.transform(centroid))
											val closestShape = findClosestShape(canvasCentroid)
											if (closestShape != null) {
												draggingMode = ShapeDraggingMode.Shape
												selectedShapeId = closestShape.id
												netOffsetChange = Offset.Zero
												witnessShape = closestShape.snap()
											} else {
												draggingMode = ShapeDraggingMode.Move
											}
										}

										else -> {
											val selectedShape = selectedShapeId?.let { id -> shapes.keys.find { it.id == id } }
											if (selectedShape != null) {
												draggingMode = ShapeDraggingMode.Shape
												netOffsetChange = Offset.Zero
												witnessShape = selectedShape.snap()
											} else {
												draggingMode = ShapeDraggingMode.Move
											}
										}
									}
								}

								@Suppress("UnusedExpression")
								when (draggingMode) {
									ShapeDraggingMode.Move -> {
										val oldScale = zoom.value
										val newScale = zoom.value * gestureZoom
										val newAngle = angle.value + gestureRotate

										val newOffset =
											(offset.value + centroid / oldScale).rotateBy(gestureRotate) - (centroid / newScale + pan / oldScale)

										// For natural zooming and rotating, the centroid of the gesture should
										// be the fixed point where zooming and rotating occurs.
										// We compute where the centroid was (in the pre-transformed coordinate
										// space), and then compute where it will be after this delta.
										// We then compute what the new offset should be to keep the centroid
										// visually stationary for rotating and zooming, and also apply the pan.
										scope.launch {
											offset.snapTo(newOffset)
											zoom.snapTo(newScale)
											angle.snapTo(newAngle)
										}
									}

									ShapeDraggingMode.Shape -> {
										val shapeId = selectedShapeId ?: return@detectTransformGesturesWithStartAndEnd
										val shape = shapes.keys.firstOrNull { it.id == shapeId } ?: return@detectTransformGesturesWithStartAndEnd

										val oldScale = shape.getScale(defaultShape, false)
										val newScale = oldScale * gestureZoom
										val newAngle = (shape.getRotation(defaultShape, false) + gestureRotate) % 360

										val canvasCentroid = manipulationSystem.normalize(manipulationSystem.transform(centroid))

										// Same thing as above but there's no need to apply the offset (and in fact it'll break the whole thing)
										// because the pan is the amount of drag
										val canvasPan = (pan / zoom.value).rotateBy(-angle.value)

										// Compute the new offset that keeps the gesture centroid
										// visually fixed during rotation and scaling.
										//
										// Derivation:
										//   C  = center + O + R(θ) * d       (pre-gesture)
										//   C' = center + N + R(θ+Δθ) * d'  (post-gesture)
										// where:
										//   C  = canvas centroid,
										//   O = old offset
										//   θ = old angle
										//   d  = local point offset from shape center
										//   N  = new offset, Δθ = rotation delta,
										//   d' = d * (newScale / oldScale) (path scales linearly)
										//
										// Solving for N with C' = C + pan:
										//   N = (C - center) + pan
										//       - R(Δθ) * (C - center - O) * (newScale / oldScale)
										val newOffset =
											canvasPan + canvasCentroid -
												(canvasCentroid - shape.getOffset(defaultShape, false)).rotateBy(gestureRotate) *
												(newScale / oldScale)

										val newShape =
											shape.copy(
												offset = newOffset,
												scale = newScale,
												rotation = newAngle.toInt()
											)

										val newSnappedShape = newShape.snap()

										netOffsetChange = newSnappedShape.getOffset(defaultShape, false) - witnessShape!!.getOffset(defaultShape, false)

										shapes -= shape
										addPath(newShape)

										points
											.filter { (_, point) -> point.nestId == nestId && point.shapeId == shapeId }
											.forEach { (_, point) ->
												point.pos =
													pointsService.computePointOffsetRealTime(
														point = point.copy(offset = point.offset + netOffsetChange),
														shape = newSnappedShape
													)
											}
									}

									ShapeDraggingMode.None -> {
										null
									}
								}
							},
							onGestureEnd = {
								if (draggingMode == ShapeDraggingMode.Shape) {
									witnessShape = null
									saveCurrentNest()
									pointsService.movePointsInShapeBy(
										netOffsetChange = netOffsetChange,
										nestId = nestId,
										shapeId = selectedShapeId
									)
								}
								draggingMode = ShapeDraggingMode.None
							}
						)
					}.pointerInput(Unit, nestId) {
						detectTapGestures(
							onTap = { tapOffset ->
								if (shapes.isEmpty()) {
									selectedShapeId = null
									return@detectTapGestures
								}
								val normalizedOffset = manipulationSystem.normalize(manipulationSystem.transform(tapOffset))
								val threshold = TOUCH_THRESHOLD_PX / zoom.value
								val (minOffset, closestShape) =
									shapes.keys
										.map { shape ->
											pointsService.computePointOffsetRealTime(
												point = Point(
													id = -1,
													offset = normalizedOffset,
													action = Action.None,
													shapeId = shape.id,
													nestId = nestId
												),
												shape = shape
											) to shape
										}.minBy { (offset, _) -> offset distanceTo normalizedOffset }

								selectedShapeId =
									if ((minOffset distanceTo normalizedOffset) <= threshold) {
										closestShape.id
									} else {
										null
									}
							}
						)
					}
			)
		}
	}

	if (showMoreSheet) {
		DragonModalBottomSheet(
			onDismissRequest = { showMoreSheet = false },
			skipPartiallyExpanded = true
		) {
			DragonSettingsGroup(R.string.nest_info) {
				DragonButton(
					onClick = { showEditDefaultNestSheet = true }
				) {
					Text(stringResource(R.string.edit_default_nest))
				}
				DragonButton(
					onClick = { showEditDefaultShapeDialog = true }
				) {
					Text(stringResource(R.string.edit_default_shape))
				}

				SwitchRow(
					state = snapShapesOffset,
					title = ShapesEditTools.SnapOffset.resId,
					icon = ShapesEditTools.SnapOffset.iconEnabled
				) { snapShapesOffset = it }
				Setting(UiSettingsStore.showGridWhenSnappingIsOn, enabled = snapShapesOffset)

				SwitchRow(
					state = snapShapesCenter,
					title = ShapesEditTools.SnapCenter.resId,
					icon = ShapesEditTools.SnapCenter.iconEnabled
				) { snapShapesCenter = it }
				SwitchRow(
					state = snapShapeAngle,
					title = ShapesEditTools.SnapAngle.resId,
					icon = ShapesEditTools.SnapAngle.iconEnabled
				) { snapShapeAngle = it }

				Setting(UiSettingsStore.nestsCellSizeDp)

				DragonButton(
					onClick = { pointsService.resetNest(nestId) },
					isCancel = true,
					needConfirm = true
				) {
					Text(stringResource(R.string.reset_nest))
				}
			}
		}
	}

	if (showEditCurrentNestSheet) {
		NestEditor(
			currentNest = currentNest,
			defaultNest = defaultNest,
			defaultShape = defaultShape,
			isDefaultEditing = false,
			tempCancelZone = tempCancelZone,
			onUpdateCancelZone = {
				tempCancelZone = it ?: defaultNest.cancelZone ?: Nest.defaultCancelZone
			},
			onUpdateShapes = { changedShapes ->
				shapes.clear()
				changedShapes.forEach { (shape, offset) ->
					addPath(shape)
					points
						.filter { (_, point) -> point.nestId == nestId && point.shapeId == shape.id }
						.forEach { (_, point) ->
							val pointChanged = point.copy(offset = point.offset + offset)
							point.pos = pointsService.computePointOffsetRealTime(pointChanged, shape.snap())
						}
				}
			}
		) { newNest, changedShapes ->
			pointsService.editNest(nestId) { newNest }

			changedShapes.forEach { (shape, offset) ->
				pointsService.movePointsInShapeBy(
					netOffsetChange = offset,
					nestId = nestId,
					shapeId = shape.id
				)
			}

			showEditCurrentNestSheet = false
		}
	}

	if (showEditDefaultNestSheet) {
		NestEditor(
			currentNest = defaultNest,
			defaultNest = defaultNest,
			defaultShape = defaultShape,
			isDefaultEditing = true,
			tempCancelZone = tempCancelZone,
			onUpdateShapes = { /* no-op */ },
			onUpdateCancelZone = {
				tempCancelZone = currentNest.getCancelZone(defaultNest, true)
			}
		) { newNest, _ ->
			pointsService.editDefaultNest(newNest)
			showEditDefaultNestSheet = false
		}
	}

	if (showEditDefaultShapeDialog) {
		IntersectionShapeEditor(
			shape = defaultShape,
			isDefaultEditing = true,
			defaultShape = defaultShape,
			onChangeShape = { new ->
				pointsService.editDefaultShape(new)
			},
			onReset = {
				pointsService.editDefaultShape(IntersectionShape(-1))
			}
		) { showEditDefaultShapeDialog = false }
	}

	if (showNestManagementDialog) {
		NestManagementSheet(
			onSelect = {
				saveCurrentNest()
				selectedShapeId = null
				nestNavigation.goToNest(it.id)
				showNestManagementDialog = false
			}
		) { showNestManagementDialog = false }
	}

	DebugZone(DebugSettingsStore.nestDebugInfo) {
		Text("Paths size: ${shapes.size}")
		Text("RecomposeTrigger: $recomposeTrigger")
		Text(currentNest.intersectionShapes?.toString() ?: "null")
	}
}

private enum class ShapeDraggingMode {
	None,
	Move,
	Shape;

	val isDragging: Boolean
		get() = this != None
}
