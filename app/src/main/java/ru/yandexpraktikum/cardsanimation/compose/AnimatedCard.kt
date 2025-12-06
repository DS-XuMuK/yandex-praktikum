package ru.yandexpraktikum.cardsanimation.compose

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import ru.yandexpraktikum.cardsanimation.model.CardData
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedCard(
    cardIndex: Int,
    cardData: CardData,
    animationStep: Int,
    targetRotation: Float,
    onAnimationStepComplete: (Int) -> Unit,
) {
    val moveDistance = with(LocalDensity.current) { 50.dp.toPx() }
    val animatedRotation by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = tween(durationMillis = 500),
        finishedListener = {
            if (animationStep == 3) onAnimationStepComplete.invoke(animationStep)
        },
        label = "rotation"
    )
    val animatedTranslationX by animateFloatAsState(
        targetValue = when {
            cardIndex == 0 && animationStep == 1 -> {
                val rotationRad = Math.toRadians(targetRotation.toDouble())
                moveDistance * cos(rotationRad).toFloat()
            }
            cardIndex == 0 && animationStep == 2 -> 0f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 300),
        finishedListener = {
            if (animationStep == 1 || animationStep == 2) onAnimationStepComplete.invoke(animationStep)
        },
        label = "translationX"
    )
    val animatedTranslationY by animateFloatAsState(
        targetValue = when {
            cardIndex == 0 && animationStep == 1 -> {
                val rotationRad = Math.toRadians(targetRotation.toDouble())
                moveDistance * sin(rotationRad).toFloat()
            }
            cardIndex == 0 && animationStep == 2 -> 0f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 300),
        label = "translationY"
    )
    val shouldBringToFront = animationStep == 2 && cardIndex == 0

    Card(
        modifier = Modifier
            .size(width = 100.dp, height = 160.dp)
            .graphicsLayer {
                translationX = animatedTranslationX
                translationY = animatedTranslationY
                rotationZ = animatedRotation
                transformOrigin = TransformOrigin(0.5f, 1.0f)
            }
            .let { modifier ->
                if (shouldBringToFront) {
                    modifier.zIndex(1000f)
                } else {
                    modifier
                }
            },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = (4 + cardIndex).dp
        )
    ) {
        Image(
            modifier = Modifier.fillMaxSize(),
            painter = painterResource(cardData.imageResId),
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
    }
}