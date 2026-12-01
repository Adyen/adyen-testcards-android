package com.adyen.testcards.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith

/**
 * Material fade through: the outgoing content fades out quickly before the incoming content fades in.
 */
internal fun <S> AnimatedContentTransitionScope<S>.fadeThrough(): ContentTransform =
    fadeIn(tween(durationMillis = 210, delayMillis = 90)) togetherWith fadeOut(tween(durationMillis = 90))
