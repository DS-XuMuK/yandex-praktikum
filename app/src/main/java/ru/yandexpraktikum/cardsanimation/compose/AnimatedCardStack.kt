package ru.yandexpraktikum.cardsanimation.compose

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import ru.yandexpraktikum.cardsanimation.compose.CardSwapAnimationStep.NO_ANIMATION
import ru.yandexpraktikum.cardsanimation.compose.CardSwapAnimationStep.STEP_1
import ru.yandexpraktikum.cardsanimation.compose.CardSwapAnimationStep.STEP_2
import ru.yandexpraktikum.cardsanimation.compose.CardSwapAnimationStep.STEP_3
import ru.yandexpraktikum.cardsanimation.model.CardData
import kotlin.math.abs

private const val THRESHOLD = 100f

/**
 * Метод для вычисления поворота карты в конкретной позиции
 */
fun calculateCardRotation(
    cardIndex: Int,
    cardCount: Int,
    isRotated: Boolean
): Float {
    if (cardCount <= 1) return 0f

    return if (isRotated) {
        val angleStep = 180f / (cardCount - 1)
        90f - (cardIndex * angleStep)
    } else {
        val angleStep = 45f / (cardCount - 1)
        22.5f - (cardIndex * angleStep)
    }
}

@Composable
fun AnimatedCardStack(cards: List<CardData>) {
    val cardCount = cards.size
    var verticalDragOffset = 0f
    var horizontalDragOffset = 0f

    var isRotated by remember { mutableStateOf(false) }
    var currentCards by remember { mutableStateOf(cards) }
    var animationState by remember { mutableStateOf(CardSwapAnimationState()) }

    Box(
        modifier = Modifier
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        if (animationState.animationStep == NO_ANIMATION) {
                            val isVerticalDominant = abs(verticalDragOffset) > abs(horizontalDragOffset)
                            val isHorizontalDominant = abs(horizontalDragOffset) > abs(verticalDragOffset)

                            when {
                                isVerticalDominant && abs(verticalDragOffset) > THRESHOLD -> {
                                    isRotated = verticalDragOffset < 0
                                }
                                isHorizontalDominant && abs(horizontalDragOffset) > THRESHOLD -> {
                                    animationState = CardSwapAnimationState(STEP_1)
                                }
                            }
                        }
                        verticalDragOffset = 0f
                        horizontalDragOffset = 0f
                    }
                ) { change, dragAmount ->
                    verticalDragOffset += dragAmount.y
                    horizontalDragOffset += dragAmount.x
                    change.consume()
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        currentCards.forEachIndexed { index, cardData ->
            key(cardData.imageResId) {
                val targetRotation = calculateCardRotation(
                    cardIndex = index,
                    cardCount = cardCount,
                    isRotated = isRotated,
                )

                AnimatedCard(
                    cardIndex = index,
                    cardData = cardData,
                    animationStep = animationState.animationStep,
                    targetRotation = targetRotation,
                    onAnimationStepComplete = { finishedStep ->
                        when (finishedStep) {
                            STEP_1 -> animationState = CardSwapAnimationState(STEP_2)
                            STEP_2 -> {
                                currentCards = reorderCards(currentCards)
                                animationState = CardSwapAnimationState(STEP_3)
                            }
                            STEP_3 -> animationState = CardSwapAnimationState()
                            else -> {}
                        }
                    }
                )
            }
        }
    }
}

// Простая функция перестановки карт
fun reorderCards(cards: List<CardData>): List<CardData> {
    return cards.drop(1) + cards.first()
}

@Immutable
data class CardSwapAnimationState(
    val animationStep: CardSwapAnimationStep = NO_ANIMATION,
)

enum class CardSwapAnimationStep {
    NO_ANIMATION, STEP_1, STEP_2, STEP_3
}