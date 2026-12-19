package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

data class NavTabItem(
    val routeObj: Any,
    val qualifiedName: String,
    val label: String,
    val kind: NavTabKind,
    val testTag: String,
    val tabIndex: Int
)

/**
 * Clean container wrapper for top-level tab routes; page-level slide/scale/fade and
 * single-pass motion blur transitions are owned by NavHost to avoid double GPU blur.
 */
@Composable
fun TabPerspectiveTurnContainer(
    tabIndex: Int,
    activeTabIndex: Int,
    tabDirection: Int,
    transitionStyle: String,
    animationsLevel: String,
    motionBlurEnabled: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    @Suppress("UNUSED_EXPRESSION")
    tabIndex + activeTabIndex + tabDirection + transitionStyle.length + animationsLevel.length + if (motionBlurEnabled) 1 else 0
    Box(modifier = modifier.fillMaxSize()) {
        content()
    }
}

/**
 * Pixel Player-inspired floating navigation pill with a steady outer capsule
 * and a smoothly gliding inner active-tab indicator.
 */
@Composable
fun FloatingPixelNavPill(
    items: List<NavTabItem>,
    currentRoute: String?,
    compact: Boolean,
    cornerRadius: Dp,
    animationsLevel: String,
    tapTickFor: (NavTabKind) -> Int,
    onNavigate: (Any) -> Unit,
    modifier: Modifier = Modifier,
    hasLiveBackdropBlur: Boolean = false,
    glassOpacity: Float = 0.72f,
    onPillBoundsInWindow: ((left: Float, top: Float, right: Float, bottom: Float) -> Unit)? = null
) {
    val density = LocalDensity.current
    val hostView = LocalView.current
    val windowLoc = remember { IntArray(2) }
    DisposableEffect(Unit) {
        onDispose { onPillBoundsInWindow?.invoke(0f, 0f, 0f, 0f) }
    }
    val pillShape = RoundedCornerShape(cornerRadius)
    val innerShape = RoundedCornerShape((cornerRadius - 4.dp).coerceAtLeast(10.dp))

    val selectedIndex = items.indexOfFirst { it.qualifiedName == currentRoute }.coerceAtLeast(0)
    var lastSelectedIndex by remember { mutableIntStateOf(selectedIndex) }
    val movingRight = selectedIndex >= lastSelectedIndex
    androidx.compose.runtime.SideEffect {
        if (selectedIndex != lastSelectedIndex) {
            lastSelectedIndex = selectedIndex
        }
    }
    val slotBounds = remember { mutableStateMapOf<Int, Pair<Int, Int>>() }
    val activeSlot = slotBounds[selectedIndex]
    val targetLeftPx = (activeSlot?.first ?: 0).toFloat()
    val targetRightPx = targetLeftPx + (activeSlot?.second ?: 0).toFloat()

    // Asymmetric springs create a liquid iOS-style stretch-and-glide capsule motion
    val leftSpring = if (animationsLevel == "minimal") {
        tween<Float>(85)
    } else if (!movingRight) {
        spring(dampingRatio = 0.78f, stiffness = 480f)
    } else {
        spring(dampingRatio = 0.80f, stiffness = 260f)
    }
    val rightSpring = if (animationsLevel == "minimal") {
        tween<Float>(85)
    } else if (movingRight) {
        spring(dampingRatio = 0.78f, stiffness = 480f)
    } else {
        spring(dampingRatio = 0.80f, stiffness = 260f)
    }

    val animLeftPx by animateFloatAsState(
        targetValue = targetLeftPx,
        animationSpec = leftSpring,
        label = "navPillIndicatorLeft"
    )
    val animRightPx by animateFloatAsState(
        targetValue = targetRightPx,
        animationSpec = rightSpring,
        label = "navPillIndicatorRight"
    )

    val pillHeight = if (compact) 46.dp else 52.dp
    val pillBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.34f)
    val indicatorFill = com.example.ui.theme.AccentBlueContainerDark
    val indicatorSheen = com.example.ui.theme.AccentBlueButtonDark.copy(alpha = 0.30f)

    Surface(
        shape = pillShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 6.dp,
        border = BorderStroke(
            width = 0.8.dp,
            color = pillBorder
        ),
        modifier = modifier
            .widthIn(min = 260.dp, max = 440.dp)
            .then(
                if (hasLiveBackdropBlur && onPillBoundsInWindow != null) {
                    Modifier.onGloballyPositioned { coords ->
                        if (coords.isAttached) {
                            val b = coords.boundsInRoot()
                            hostView.getLocationInWindow(windowLoc)
                            onPillBoundsInWindow.invoke(
                                windowLoc[0] + b.left,
                                windowLoc[1] + b.top,
                                windowLoc[0] + b.right,
                                windowLoc[1] + b.bottom
                            )
                        }
                    }
                } else Modifier
            )
            .testTag("floating_nav_pill")
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = if (compact) 4.dp else 5.dp)
        ) {
            if (activeSlot != null && animRightPx > animLeftPx + 1f) {
                val liveW = with(density) { (animRightPx - animLeftPx).coerceAtLeast(0f).toDp() }
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            translationX = animLeftPx
                        }
                        .width(liveW)
                        .height(pillHeight)
                        .clip(innerShape)
                        .background(indicatorFill)
                        .border(0.75.dp, indicatorSheen, innerShape)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items.forEachIndexed { index, item ->
                    val selected = currentRoute == item.qualifiedName
                    val interactionSource = remember { MutableInteractionSource() }
                    val tintColor by animateColorAsState(
                        targetValue = if (selected) {
                            com.example.ui.theme.AccentBlueOnContainerDark
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(160),
                        label = "pillTabTint"
                    )
                    val itemHighlightFallback = if (activeSlot == null && selected) {
                        com.example.ui.theme.AccentBlueContainerDark
                    } else {
                        Color.Transparent
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(pillHeight)
                            .onGloballyPositioned { coords ->
                                val x = coords.positionInParent().x.roundToInt()
                                val w = coords.size.width
                                if (slotBounds[index] != (x to w)) {
                                    slotBounds[index] = x to w
                                }
                            }
                            .clip(innerShape)
                            .background(itemHighlightFallback)
                            .expressivePressBounce(interactionSource, pressedScale = 1.06f)
                            .minimumInteractiveComponentSize()
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onNavigate(item.routeObj) }
                            )
                            .padding(horizontal = if (compact) 14.dp else 16.dp)
                            .testTag(item.testTag)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            AnimatedBottomNavIcon(
                                kind = item.kind,
                                selected = selected,
                                tapTick = tapTickFor(item.kind),
                                tint = tintColor,
                                animationsLevel = animationsLevel
                            )
                            if (!compact || selected) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = tintColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PixelNavigationRail(
    items: List<NavTabItem>,
    currentRoute: String?,
    animationsLevel: String,
    tapTickFor: (NavTabKind) -> Int,
    onNavigate: (Any) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 6.dp,
        border = BorderStroke(
            width = 0.8.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)
        ),
        modifier = modifier.testTag("pixel_navigation_rail")
    ) {
        androidx.compose.foundation.layout.Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp)
        ) {
            items.forEach { item ->
                val selected = currentRoute == item.qualifiedName
                val interactionSource = remember { MutableInteractionSource() }
                val cornerDp = rememberMorphCornerDp(
                    interactionSource = interactionSource,
                    idleCorner = 16.dp,
                    pressedCorner = 10.dp,
                    selected = selected,
                    selectedCorner = 22.dp,
                    label = "railCorner_${item.tabIndex}"
                )
                val bgColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                    animationSpec = tween(180),
                    label = "railBg"
                )
                val fgColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(180),
                    label = "railFg"
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(72.dp)
                        .clip(RoundedCornerShape(cornerDp))
                        .background(bgColor)
                        .expressivePressBounce(interactionSource, pressedScale = 1.06f)
                        .minimumInteractiveComponentSize()
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onNavigate(item.routeObj) }
                        )
                        .padding(vertical = 10.dp, horizontal = 6.dp)
                        .testTag("rail_${item.testTag}")
                ) {
                    androidx.compose.foundation.layout.Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AnimatedBottomNavIcon(
                            kind = item.kind,
                            selected = selected,
                            tapTick = tapTickFor(item.kind),
                            tint = fgColor,
                            animationsLevel = animationsLevel
                        )
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = fgColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}


