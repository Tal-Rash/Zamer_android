package ru.depo.zamerykp.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.depo.zamerykp.R

/**
 * Анимированная заставка при запуске приложения:
 * показывает колёсную пару целиком с плавным уменьшением размера,
 * затем проявляет надпись «ТУ-18» и мягко скрывается.
 */
@Composable
fun LaunchSplashOverlay(
    onFinished: () -> Unit
) {
    // Масштаб колёсной пары: стартует крупнее и плавно уменьшается
    val logoScale = remember { Animatable(1.35f) }
    // Прозрачность логотипа при появлении
    val logoAlpha = remember { Animatable(0f) }
    // Прозрачность и вертикальный сдвиг надписи «ТУ-18»
    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(28f) }
    // Общая прозрачность заставки для плавного исчезновения в конце
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Плавно проявляем крупную колёсную пару и даём короткую паузу перед уменьшением
        logoAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
        )
        delay(200)

        // Запускаем плавное неспешное уменьшение колёсной пары
        val scaleJob = launch {
            logoScale.animateTo(
                targetValue = 0.78f,
                animationSpec = tween(durationMillis = 1600, easing = FastOutSlowInEasing)
            )
        }

        // Ближе к завершению уменьшения плавно проявляем надпись «ТУ-18»
        delay(1000)
        val titleFadeJob = launch {
            titleAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
            )
        }
        val titleSlideJob = launch {
            titleOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
            )
        }
        scaleJob.join()
        titleFadeJob.join()
        titleSlideJob.join()

        // Пауза в конце, чтобы спокойно читалась надпись «ТУ-18»
        delay(850)

        // Плавно растворяем заставку и открываем основной интерфейс
        overlayAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.zamer_icon),
                contentDescription = "Замеры КП",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(220.dp)
                    .graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        alpha = logoAlpha.value
                    }
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "ТУ-18",
                color = Color(0xFF1F364D),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha.value
                    translationY = titleOffsetY.value
                }
            )
        }
    }
}
