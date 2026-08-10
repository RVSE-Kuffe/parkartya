package com.mikolai.parkartya.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.mikolai.parkartya.domain.model.Card
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun FullscreenCardView(
    card: Card,
    interactionState: CardInteractionState,
    onClick: () -> Unit,
    onDismissed: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenWidth = with(density) { configuration.screenWidthDp.dp.toPx() }
    val screenHeight = with(density) { configuration.screenHeightDp.dp.toPx() }

    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val rotationY = remember { Animatable(180f) }
    val rotationZ = remember { Animatable(0f) }

    LaunchedEffect(card) {
        rotationY.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(interactionState) {
        if (interactionState == CardInteractionState.SWIPING_OUT) {
            kotlinx.coroutines.coroutineScope {
                launch {
                    offsetX.animateTo(
                        targetValue = screenWidth,
                        animationSpec = tween(durationMillis = 400, easing = FastOutLinearInEasing)
                    )
                }
                launch {
                    rotationZ.animateTo(
                        targetValue = 20f,
                        animationSpec = tween(durationMillis = 400, easing = FastOutLinearInEasing)
                    )
                }
                launch {
                    offsetY.animateTo(
                        targetValue = screenHeight / 4,
                        animationSpec = tween(durationMillis = 400, easing = FastOutLinearInEasing)
                    )
                }
            }

            onDismissed()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                .graphicsLayer {
                    this.rotationY = rotationY.value
                    cameraDistance = 12f * density.density
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = {
                            val targetX = when {
                                offsetX.value > screenWidth / 3 -> screenWidth
                                offsetX.value < -screenWidth / 3 -> -screenWidth
                                else -> 0f
                            }
                            val targetY = when {
                                offsetY.value > screenHeight / 3 -> screenHeight
                                offsetY.value < -screenHeight / 3 -> -screenHeight
                                else -> 0f
                            }

                            if (targetX != 0f || targetY != 0f) {
                                scope.launch {
                                    if (targetX != 0f) {
                                        offsetX.animateTo(targetX, tween(300))
                                    } else {
                                        offsetY.animateTo(targetY, tween(300))
                                    }
                                    onDismissed()
                                }
                            } else {
                                scope.launch {
                                    offsetX.animateTo(0f, tween(300))
                                    offsetY.animateTo(0f, tween(300))
                                }
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo(offsetX.value + dragAmount.x)
                                offsetY.snapTo(offsetY.value + dragAmount.y)
                            }
                        }
                    )
                }
                .clickable {
                    if (interactionState == CardInteractionState.FLIPPED_FULLSCREEN) {
                        onClick()
                    }
                },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (rotationY.value > 90f) Color.LightGray else Color.White
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (rotationY.value <= 90f) {
                    Text(
                        text = card.content,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.Black
                    )
                }
            }
        }
    }
}