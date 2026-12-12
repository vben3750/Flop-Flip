package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AchievementDef
import com.example.data.AchievementsCatalog
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AccentPurple
import com.example.ui.theme.AccentSky
import com.example.ui.theme.BorderLight
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceSubtle
import com.example.viewmodel.GameUiState
import com.example.viewmodel.GameViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ACH_CATEGORIES = listOf("All", "Mastery", "Tricks", "Mechanics", "Collection", "Secret")

@Composable
fun AchievementsShowcaseModalCard(uiState: GameUiState, viewModel: GameViewModel) {
    var selectedCategory by remember { mutableStateOf("All") }
    val allAchievements = AchievementsCatalog.ACHIEVEMENTS
    val unlockedCount = uiState.save.unlockedAchievements.size
    val overallPct = (unlockedCount.toFloat() / allAchievements.size.coerceAtLeast(1)).coerceIn(0f, 1f)

    val filtered = remember(selectedCategory) {
        if (selectedCategory == "All") allAchievements
        else allAchievements.filter { it.category == selectedCategory }
    }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFFFFFDF9),
        border = BorderStroke(1.5.dp, Color(0xFFFDE68A)),
        shadowElevation = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 500.dp)
            .fillMaxHeight(0.90f)
            .clickable(enabled = false) {}
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Warm Kitchen-Trophy Showcase Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1E293B), Color(0xFF242F41), Color(0xFF334155))
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            SkilletEmblemBadge(category = "Mastery", unlocked = true, secretHidden = false, sizeDp = 44)
                            Column {
                                Text(
                                    text = "CHEF HALL OF FAME",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFDE047),
                                    letterSpacing = 1.2.sp
                                )
                                Text(
                                    text = "$unlockedCount / ${allAchievements.size} Awards Earned",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                    color = Color.White
                                )
                            }
                        }
                        IconButton(
                            onClick = { viewModel.closeModals() },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x28FFFFFF))
                                .testTag("close_modal_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close_modal), tint = Color.White)
                        }
                    }

                    // Stats strip + overall progress bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BannerStatPill("★ ${uiState.save.totalStars} Stars", Color(0x33FBBF24), Color(0xFFFDE047), Modifier.weight(1f))
                        BannerStatPill("Best Streak x${maxOf(1, uiState.save.bestTrickStreak)}", Color(0x3338BDF8), Color(0xFF7DD3FC), Modifier.weight(1f))
                        BannerStatPill("Endless #${uiState.save.endlessBestStage}", Color(0x33A855F7), Color(0xFFD8B4FE), Modifier.weight(1f))
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(Color(0x33FFFFFF))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(overallPct)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(AccentAmber, AccentOrange)))
                        )
                    }
                }
            }

            // Category Filter Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ACH_CATEGORIES.forEach { cat ->
                    val active = selectedCategory == cat
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) Color(0xFF242F41) else SurfaceSubtle,
                        border = BorderStroke(1.dp, if (active) AccentAmber else BorderLight),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedCategory = cat }
                            .testTag("ach_cat_$cat")
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) Color(0xFFFDE047) else InkSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = SurfaceSubtle)

            // Achievement Cards List
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.id }) { ach ->
                    val unlocked = ach.id in uiState.save.unlockedAchievements
                    val prog = ach.getProgress(uiState.save)
                    val pct = (prog.cur.toFloat() / prog.max.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val hiddenSecret = ach.secret && !unlocked
                    AchievementEmblemCard(ach, unlocked, hiddenSecret, prog.cur, prog.max, pct)
                }
            }
        }
    }
}

@Composable
private fun BannerStatPill(text: String, bg: Color, fg: Color, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(10.dp), color = bg, modifier = modifier) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)) {
            Text(text, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AchievementEmblemCard(
    ach: AchievementDef,
    unlocked: Boolean,
    hiddenSecret: Boolean,
    cur: Int,
    max: Int,
    pct: Float
) {
    val accent = categoryColor(ach.category)
    val bgColor = when {
        unlocked -> Color(0xFFFFFBEB)
        hiddenSecret -> Color(0xFFF4F4F5)
        else -> Color.White
    }
    val borderColor = when {
        unlocked -> AccentAmber
        hiddenSecret -> BorderLight
        else -> Color(0xFFE4E4E7)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(if (unlocked) 1.5.dp else 1.dp, borderColor),
        shadowElevation = if (unlocked) 2.dp else 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SkilletEmblemBadge(
                category = ach.category,
                unlocked = unlocked,
                secretHidden = hiddenSecret,
                sizeDp = 48
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (hiddenSecret) "??? · Secret Award" else ach.title,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = CircleShape,
                        color = if (unlocked) accent.copy(alpha = 0.16f) else SurfaceSubtle
                    ) {
                        Text(
                            text = if (hiddenSecret) "???" else ach.rewardName,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = if (unlocked) accent else InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (hiddenSecret) ach.hint else ach.desc,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = InkMuted
                )

                if (!hiddenSecret) {
                    Spacer(Modifier.height(7.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE4E4E7))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(pct)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(if (unlocked) AccentEmerald else accent)
                            )
                        }
                        Text(
                            text = if (unlocked) "DONE" else "$cur/$max",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (unlocked) AccentEmerald else InkMuted
                        )
                    }
                }
            }
        }
    }
}

private fun categoryColor(cat: String): Color = when (cat) {
    "Mastery" -> AccentOrange
    "Tricks" -> Color(0xFFEC4899)
    "Mechanics" -> AccentSky
    "Collection" -> AccentEmerald
    "Secret" -> AccentPurple
    else -> AccentAmber
}

/**
 * Custom vector emblem medallion matching Flop & Flip's playful skillet & model art style.
 */
@Composable
private fun SkilletEmblemBadge(
    category: String,
    unlocked: Boolean,
    secretHidden: Boolean,
    sizeDp: Int
) {
    val accent = categoryColor(category)
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.46f

        // Outer scalloped / shield medallion
        drawCircle(
            color = if (unlocked) Color(0xFF242F41) else Color(0xFFE4E4E7),
            radius = r,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = if (unlocked) accent else Color(0xFFCBD5E1),
            radius = r - 2.5f,
            center = Offset(cx, cy),
            style = Stroke(width = 2.6f)
        )

        if (secretHidden) {
            // Question mark glyph
            drawCircle(Color(0xFF94A3B8), radius = r * 0.24f, center = Offset(cx, cy - r * 0.14f), style = Stroke(width = 2.6f))
            drawCircle(Color(0xFF94A3B8), radius = r * 0.08f, center = Offset(cx, cy + r * 0.32f))
            return@Canvas
        }

        val iconCol = if (unlocked) Color(0xFFFDE047) else Color(0xFF94A3B8)
        when (category) {
            "Mastery" -> {
                // 5-point Mastery Star over mini skillet rim
                val star = Path()
                for (i in 0 until 10) {
                    val ang = -PI / 2.0 + i * PI / 5.0
                    val rr = if (i % 2 == 0) r * 0.52f else r * 0.23f
                    val px = cx + cos(ang).toFloat() * rr
                    val py = cy + sin(ang).toFloat() * rr
                    if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
                }
                star.close()
                drawPath(star, iconCol)
            }
            "Tricks" -> {
                // Twin lightning / spin rings
                drawArc(
                    color = if (unlocked) Color(0xFFF472B6) else Color(0xFF94A3B8),
                    startAngle = -30f,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 0.45f, cy - r * 0.45f),
                    size = Size(r * 0.9f, r * 0.9f),
                    style = Stroke(width = 3f, cap = StrokeCap.Round)
                )
                drawCircle(iconCol, radius = r * 0.16f, center = Offset(cx, cy))
            }
            "Mechanics" -> {
                // Gear / portal vortex rings
                drawCircle(
                    color = if (unlocked) Color(0xFF38BDF8) else Color(0xFF94A3B8),
                    radius = r * 0.44f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.8f)
                )
                drawCircle(
                    color = if (unlocked) Color(0xFFA855F7) else Color(0xFF94A3B8),
                    radius = r * 0.20f,
                    center = Offset(cx, cy)
                )
            }
            "Collection" -> {
                // Mini stylized skillet silhouette
                drawRoundRect(
                    color = if (unlocked) Color(0xFF34D399) else Color(0xFF94A3B8),
                    topLeft = Offset(cx - r * 0.52f, cy - r * 0.08f),
                    size = Size(r * 0.34f, r * 0.16f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                drawRoundRect(
                    color = iconCol,
                    topLeft = Offset(cx - r * 0.18f, cy - r * 0.22f),
                    size = Size(r * 0.68f, r * 0.42f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
            else -> {
                // Secret diamond prism
                val diamond = Path().apply {
                    moveTo(cx, cy - r * 0.50f)
                    lineTo(cx + r * 0.42f, cy)
                    lineTo(cx, cy + r * 0.50f)
                    lineTo(cx - r * 0.42f, cy)
                    close()
                }
                drawPath(diamond, if (unlocked) Color(0xFFC084FC) else Color(0xFF94A3B8))
            }
        }
    }
}
