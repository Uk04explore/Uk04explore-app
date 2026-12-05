package com.uk04explore.app.ui.screens.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uk04explore.app.R
import com.uk04explore.app.ui.theme.*
import com.uk04explore.app.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    authViewModel: AuthViewModel,
    onReady: (isLoggedIn: Boolean) -> Unit,
) {
    val sessionChecked by authViewModel.sessionChecked.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    val infinite = rememberInfiniteTransition(label = "pulse")
    val scale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scale",
    )
    val sunScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(2500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sun",
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow",
    )

    LaunchedEffect(sessionChecked) {
        if (sessionChecked) {
            onReady(currentUser != null)
        } else {
            delay(4000)
            onReady(currentUser != null)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to HeroDeepBlue,
                    0.35f to HeroViolet,
                    0.7f to HeroMagenta,
                    1f to HeroOrange,
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Pulsing sun in top-right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 48.dp, top = 80.dp)
                .size((140 * sunScale).dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        0f to Color(0xFFFFF4C7),
                        0.4f to Color(0xFFFFB347),
                        1f to Color(0x00FF6B35),
                    )
                ),
        )

        // Mountain silhouette at bottom
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(200.dp)
        ) {
            val w = size.width
            val h = size.height
            val back = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.5f)
                lineTo(w * 0.2f, h * 0.3f)
                lineTo(w * 0.35f, h * 0.55f)
                lineTo(w * 0.55f, h * 0.2f)
                lineTo(w * 0.72f, h * 0.45f)
                lineTo(w * 0.9f, h * 0.25f)
                lineTo(w, h * 0.4f)
                lineTo(w, h)
                close()
            }
            drawPath(back, Color(0xCC3D1555))

            val front = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.7f)
                lineTo(w * 0.15f, h * 0.65f)
                lineTo(w * 0.3f, h * 0.85f)
                lineTo(w * 0.45f, h * 0.5f)
                lineTo(w * 0.6f, h * 0.75f)
                lineTo(w * 0.78f, h * 0.45f)
                lineTo(w, h * 0.8f)
                lineTo(w, h)
                close()
            }
            drawPath(front, Color(0xFF080418))
        }

        // Centered content
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Glow ring behind logo
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = glowAlpha * 0.35f))
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_logo),
                    contentDescription = "UK04 Explore",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(150.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(Color.White),
                )
            }
            Spacer(Modifier.height(28.dp))
            Text(
                "UK04 Explore",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 32.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Think. Travel. Enjoy.",
                color = Color(0xFFFFE28A),
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
            Spacer(Modifier.height(32.dp))
            CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp)
        }
    }
}
