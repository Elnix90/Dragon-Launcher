package org.elnix.dragonlauncher.ui.components

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.graphics.shapes.RoundedPolygon

/**
 * A selection of pretty [MaterialShapes]. Not all of the [MaterialShapes] fit
 * The selected ones are more rounded and not spiky
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val randomShapesSelection: Set<RoundedPolygon> =
	setOf(
		MaterialShapes.Slanted,
		MaterialShapes.Oval,
		MaterialShapes.Pill,
		MaterialShapes.Diamond,
		MaterialShapes.Pentagon,
		MaterialShapes.Gem,
		MaterialShapes.Cookie4Sided,
		MaterialShapes.Cookie7Sided,
		MaterialShapes.Cookie9Sided,
		MaterialShapes.Cookie12Sided,
		MaterialShapes.SoftBurst,
		MaterialShapes.Cookie12Sided,
		MaterialShapes.Flower,
		MaterialShapes.Clover4Leaf,
		MaterialShapes.Sunny,
		MaterialShapes.VerySunny,
		MaterialShapes.Clover4Leaf
	)
