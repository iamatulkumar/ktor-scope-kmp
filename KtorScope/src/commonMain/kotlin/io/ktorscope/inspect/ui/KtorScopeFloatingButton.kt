package io.ktorscope.inspect.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.ktorscope.inspect.ui.navigation.KtorScopeNavGraph
import io.ktorscope.inspect.utils.getAppName
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * A standalone composable that adds a draggable floating action button
 * that opens the KtorScope inspection screen in a bottom sheet.
 * 
 * This composable automatically uses the MaterialTheme from the composition.
 * Place this composable at the root of your screen (e.g., inside a Box that fills the screen).
 * 
 * @param enabled Whether the floating button is enabled and visible. Defaults to true.
 * @param modifier Modifier to be applied to the FAB container
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KtorScopeFloatingButton(
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    val appName = getAppName()
    
    // Observe the global state for visibility
    val fabVisible by KtorScopeFloatingButtonState.isVisible

    if (fabVisible) {
        Box(modifier = Modifier.fillMaxSize()) {
            DraggableMagneticFab(
                modifier = modifier,
                onClick = { showBottomSheet = true }
            )
        }
    }

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState,
            dragHandle = {}
        ) {
            KtorScopeNavGraph(
                onDismiss = { showBottomSheet = false },
                rootAppName = appName
            )
        }
    }
}

@Composable
private fun DraggableMagneticFab(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    onClick: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val scope = rememberCoroutineScope()
        val density = LocalDensity.current

        val fabSizePx = with(density) { size.toPx() }
        val paddingPx = with(density) { 16.dp.toPx() }

        val screenWidth = constraints.maxWidth.toFloat()
        val screenHeight = constraints.maxHeight.toFloat()

        val offset = remember {
            Animatable(
                Offset(
                    screenWidth - fabSizePx - paddingPx,
                    screenHeight / 2f
                ),
                Offset.VectorConverter
            )
        }

        // Observe the global state for visibility
        val visible by KtorScopeFloatingButtonState.isVisible

        // Safe vertical bounds
        val (minY, maxY) = rememberSafeVerticalBounds(
            fabSizePx,
            screenHeight,
            density
        )

        // Bottom-center hide zone (ABOVE bottom safe area)
        val hideZoneTop = maxY + fabSizePx * 0.4f
        val hideZoneLeft = (screenWidth - fabSizePx) / 2f
        val hideZoneRight = hideZoneLeft + fabSizePx

        if (visible) {
            FloatingActionButton(
                modifier = modifier
                    .offset {
                        IntOffset(
                            offset.value.x.roundToInt(),
                            offset.value.y.roundToInt()
                        )
                    }
                    .size(size)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    offset.snapTo(offset.value + dragAmount)
                                }
                            },
                            onDragEnd = {
                                val x = offset.value.x
                                val y = offset.value.y

                                // Hide if dropped in hide zone
                                if (
                                    y > hideZoneTop &&
                                    x in hideZoneLeft..hideZoneRight
                                ) {
                                    KtorScopeFloatingButtonState.isVisible.value = false
                                    return@detectDragGestures
                                }

                                // Snap safely
                                val snapped = snapToEdgeSafe(
                                    x = x,
                                    y = y,
                                    screenWidth = screenWidth,
                                    screenHeight = screenHeight,
                                    fabSizePx = fabSizePx,
                                    paddingPx = paddingPx,
                                    minY = minY,
                                    maxY = maxY
                                )

                                scope.launch {
                                    offset.animateTo(
                                        snapped,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessLow
                                        )
                                    )
                                }
                            }
                        )
                    },
                onClick = onClick
            ) {
                Icon(
                    imageVector = Icons.Filled.ExitToApp,
                    contentDescription = "Open KtorScope"
                )
            }
        }
    }
}

private fun snapToEdgeSafe(
    x: Float,
    y: Float,
    screenWidth: Float,
    screenHeight: Float,
    fabSizePx: Float,
    paddingPx: Float,
    minY: Float,
    maxY: Float
): Offset {
    // Clamp Y to safe vertical zone
    val clampedY = y.coerceIn(minY, maxY)

    val left = paddingPx
    val right = screenWidth - fabSizePx - paddingPx

    // Snap to nearest horizontal edge
    val snapX =
        if (x + fabSizePx / 2 < screenWidth / 2) left else right

    return Offset(snapX, clampedY)
}

@Composable
private fun rememberSafeVerticalBounds(
    fabSizePx: Float,
    screenHeight: Float,
    density: Density
): Pair<Float, Float> {
    // Safe defaults (CMP-friendly)
    val topSafePadding = with(density) { 72.dp.toPx() }     // status bar + toolbar
    val bottomSafePadding = with(density) { 96.dp.toPx() } // nav bar / home indicator

    val minY = topSafePadding
    val maxY = screenHeight - fabSizePx - bottomSafePadding

    return minY to maxY
}
