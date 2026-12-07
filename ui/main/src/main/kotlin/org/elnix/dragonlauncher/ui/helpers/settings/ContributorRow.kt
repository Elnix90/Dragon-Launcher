package org.elnix.dragonlauncher.ui.helpers.settings

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import io.github.elnix90.shared.ui.base.components.BoxedIcon
import io.github.elnix90.shared.ui.dragon.components.DragonGroupScope
import org.elnix.dragonlauncher.base.model.models.ContributorStats
import org.elnix.dragonlauncher.base.model.models.SocialLink
import org.elnix.dragonlauncher.ktx.alphaMultiplier

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DragonGroupScope.ContributorItem(
	name: String,
	shape: RoundedPolygon,
	@DrawableRes imageRes: Int,
	description: String,
	stats: ContributorStats? = null,
	vararg socialLinks: SocialLink
) {
	val uriHandler = LocalUriHandler.current

	Column(modifier = Modifier.dragonSettingGroup(padding = false)) {
		Row(
			modifier = Modifier.padding(14.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(14.dp)
		) {
			Image(
				painter = painterResource(imageRes),
				contentDescription = "$name profile picture",
				modifier =
					Modifier
						.size(48.dp)
						.clip(shape.toShape()),
				contentScale = ContentScale.Fit
			)

			TextWithDescriptions(
				text = name,
				description = description,
				modifier =
					Modifier
						.weight(1f),
				bottomContent = if (stats != null) {
					{
						Row(
							verticalAlignment = Alignment.CenterVertically,
							horizontalArrangement = Arrangement.spacedBy(8.dp)
						) {
							StatChip(
								text = "+${stats.added}",
								color = Color.Green
							)
							StatChip(
								text = "-${stats.removed}",
								color = Color.Red
							)
							/*StatChip(
								text = "${stats.commits} commits",
								color = MaterialTheme.colorScheme.outline
							)*/
						}
					}
				} else {
					null
				}
			)

			socialLinks.forEach {
				BoxedIcon(it.icon) {
					uriHandler.openUri(it.url)
				}
			}
		}
	}
}

@Composable
private fun StatChip(
	text: String,
	color: Color
) {
	Row(
		modifier =
			Modifier
				.clip(MaterialTheme.shapes.small)
				.background(color.alphaMultiplier(0.14f))
				.padding(horizontal = 8.dp, vertical = 3.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		Text(
			text = text,
			style = MaterialTheme.typography.labelSmall,
			color = color,
			fontWeight = FontWeight.Medium
		)
	}
}

@Composable
fun TextWithDescriptions(
	text: String,
	description: String,
	modifier: Modifier = Modifier,
	bottomContent: @Composable (ColumnScope.() -> Unit)?
) {
	Column(
		modifier = modifier,
		verticalArrangement = Arrangement.spacedBy(5.dp)
	) {
		Text(
			text = text,
			style = MaterialTheme.typography.titleMediumEmphasized
		)
		Text(
			text = description,
			style = MaterialTheme.typography.bodySmall
		)
		bottomContent?.invoke(this)
	}
}
