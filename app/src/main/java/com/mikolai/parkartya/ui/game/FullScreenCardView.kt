package com.mikolai.parkartya.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.mikolai.parkartya.domain.model.Card
import com.mikolai.parkartya.domain.model.CardRarity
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

    val offsetX = remember(card) { Animatable(0f) }
    val offsetY = remember(card) { Animatable(0f) }
    val rotationY = remember(card) { Animatable(180f) }
    val rotationZ = remember(card) { Animatable(0f) }

    val frontBackgroundBrush = when (card.rarity) {
        CardRarity.LEGENDARY -> Brush.linearGradient(listOf(Color(0xFFFFD700), Color(0xFFFF8C00)))
        CardRarity.EPIC -> Brush.linearGradient(listOf(Color(0xFF9C27B0), Color(0xFF4A148C)))
        CardRarity.RARE -> Brush.linearGradient(listOf(Color(0xFF2196F3), Color(0xFF0D47A1)))
        else -> Brush.linearGradient(listOf(Color.White, Color(0xFFF5F5F5)))
    }

    val frontTextColor = when (card.rarity) {
        CardRarity.LEGENDARY -> Color.Black
        CardRarity.EPIC -> Color.White
        CardRarity.RARE -> Color.White
        else -> Color.Black
    }

    val borderColor = when (card.rarity) {
        CardRarity.LEGENDARY -> Color(0xFFFFF176)
        CardRarity.EPIC -> Color(0xFFEA80FC)
        CardRarity.RARE -> Color(0xFF90CAF9)
        else -> Color.LightGray
    }

    val frontBorder = when (card.rarity) {
        CardRarity.LEGENDARY -> BorderStroke(4.dp, borderColor)
        CardRarity.EPIC -> BorderStroke(3.dp, borderColor)
        CardRarity.RARE -> BorderStroke(2.dp, borderColor)
        else -> BorderStroke(1.dp, borderColor)
    }

    val backBackgroundColor = Color.LightGray
    val backBorder = BorderStroke(1.dp, Color.Gray)

    LaunchedEffect(card) {
        rotationY.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(interactionState) {
        if (interactionState == CardInteractionState.SWIPING_OUT) {
            val jobX = launch { offsetX.animateTo(screenWidth + 200f, tween(400, easing = FastOutLinearInEasing)) }
            val jobY = launch { offsetY.animateTo(screenHeight / 4, tween(400, easing = FastOutLinearInEasing)) }
            val jobZ = launch { rotationZ.animateTo(20f, tween(400, easing = FastOutLinearInEasing)) }

            jobX.join()
            jobY.join()
            jobZ.join()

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
                    this.rotationZ = rotationZ.value
                    cameraDistance = 12f * density.density
                }
                .pointerInput(interactionState) {
                    if (interactionState == CardInteractionState.FLIPPED_FULLSCREEN) {
                        detectDragGestures(
                            onDragEnd = {
                                val targetX = when {
                                    offsetX.value > screenWidth / 3 -> screenWidth + 200f
                                    offsetX.value < -screenWidth / 3 -> -(screenWidth + 200f)
                                    else -> 0f
                                }
                                val targetY = when {
                                    offsetY.value > screenHeight / 3 -> screenHeight + 200f
                                    offsetY.value < -screenHeight / 3 -> -(screenHeight + 200f)
                                    else -> 0f
                                }

                                if (targetX != 0f || targetY != 0f) {
                                    scope.launch {
                                        val jZ = launch { rotationZ.animateTo(if (targetX > 0) 20f else -20f, tween(300)) }
                                        val jX = launch { offsetX.animateTo(targetX, tween(300)) }
                                        val jY = launch { offsetY.animateTo(targetY, tween(300)) }

                                        jZ.join()
                                        jX.join()
                                        jY.join()

                                        onDismissed()
                                    }
                                } else {
                                    scope.launch {
                                        launch { rotationZ.animateTo(0f, tween(300)) }
                                        launch { offsetX.animateTo(0f, tween(300)) }
                                        launch { offsetY.animateTo(0f, tween(300)) }
                                    }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    offsetX.snapTo(offsetX.value + dragAmount.x)
                                    offsetY.snapTo(offsetY.value + dragAmount.y)
                                    rotationZ.snapTo(offsetX.value / 30f)
                                }
                            }
                        )
                    }
                }
                .clickable(
                    enabled = interactionState == CardInteractionState.FLIPPED_FULLSCREEN,
                    onClick = { onClick() }
                ),
            shape = RoundedCornerShape(24.dp),
            border = if (rotationY.value > 90f) backBorder else frontBorder,
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (rotationY.value > 90f) Brush.linearGradient(listOf(backBackgroundColor, backBackgroundColor)) else frontBackgroundBrush)
            ) {
                if (rotationY.value <= 90f) {
                    Text(
                        text = card.content,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.headlineMedium,
                        color = frontTextColor,
                        modifier = Modifier
                            .padding(horizontal = 24.dp, vertical = 64.dp)
                            .align(Alignment.Center)
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp)
                            .background(
                                color = borderColor,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = card.rarity.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}