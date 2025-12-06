package ru.yandexpraktikum.cardsanimation.compose

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import ru.yandexpraktikum.cardsanimation.model.CardData
import kotlin.math.abs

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
                        if (animationState.animationStep == 0) {
                            val threshold = 100f
                            val isVerticalDominant = abs(verticalDragOffset) > abs(horizontalDragOffset)
                            val isHorizontalDominant = abs(horizontalDragOffset) > abs(verticalDragOffset)

                            when {
                                isVerticalDominant && abs(verticalDragOffset) > threshold -> {
                                    isRotated = verticalDragOffset < 0
                                }
                                isHorizontalDominant && abs(horizontalDragOffset) > threshold -> {
                                    animationState = CardSwapAnimationState(1)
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
                            2 -> {
                                currentCards = reorderCards(currentCards)
                                animationState = CardSwapAnimationState(3)
                            }
                            3 -> animationState = CardSwapAnimationState()
                            else -> animationState = CardSwapAnimationState(finishedStep + 1)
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

data class CardSwapAnimationState(
    val animationStep: Int = 0
)