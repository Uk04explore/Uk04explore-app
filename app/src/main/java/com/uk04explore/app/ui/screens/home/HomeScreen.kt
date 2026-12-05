package com.uk04explore.app.ui.screens.home

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uk04explore.app.R
import com.uk04explore.app.navigation.NavRoutes
import com.uk04explore.app.ui.components.clickableNoRipple
import com.uk04explore.app.ui.theme.*
import com.uk04explore.app.viewmodel.AuthViewModel

@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    onNavigate: (String) -> Unit,
) {
    val user by authViewModel.currentUser.collectAsState()
    val context = LocalContext.current
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(scroll),
    ) {
        // ───────────── GRADIENT HERO ─────────────
        HeroHeader(
            userName = user?.name?.split(" ")?.first(),
            onPlanTrip = { onNavigate(NavRoutes.PLAN_TRIP) },
            onWhatsApp = {
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://wa.me/918979836212?text=" + Uri.encode("Hi UK04 Explore, I have a travel enquiry."))
                )
                context.startActivity(intent)
            },
        )

        // ───────────── STATS STRIP ─────────────
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .offset(y = (-28).dp)
                .shadow(14.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatPill(Icons.Filled.People, "5K+", "Travellers", Brand700)
            StatDivider()
            StatPill(Icons.Filled.Map, "50+", "Destinations", Sunset500)
            StatDivider()
            StatPill(Icons.Filled.Terrain, "4", "Char Dham", TilePurpleA)
            StatDivider()
            StatPill(Icons.Filled.Star, "4.9", "Rating", TileAmberA)
        }

        // ───────────── OUR SERVICES ─────────────
        Column(Modifier.padding(horizontal = 16.dp).offset(y = (-10).dp)) {
            Text(
                "Our Services",
                color = Brand950,
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
            )
            Text(
                "Tap to explore",
                color = Slate500,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(14.dp))

            // 2-column tile grid
            val chunked = homeMenuItems.chunked(2)
            chunked.forEach { row ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    row.forEach { item ->
                        ServiceTile(
                            item = item,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(item.route) },
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        // ───────────── BIG CTA BAND ─────────────
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth()
                .shadow(10.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Brand900, Brand700, Brand500),
                    )
                )
                .clickableNoRipple { onNavigate(NavRoutes.PLAN_TRIP) }
                .padding(24.dp),
        ) {
            Column {
                Text(
                    "Plan a Custom Trip",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Tell us your dates, budget and places — we'll build the itinerary around you.",
                    color = Color.White.copy(alpha = 0.92f),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Accent500)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Get Started", color = Brand900, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = Brand900, modifier = Modifier.size(18.dp))
                }
            }
        }

        // ───────────── TESTIMONIAL ─────────────
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(TileAmberA, TileAmberB))
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("R", color = Color.White, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Rohit Sharma", fontWeight = FontWeight.Bold, color = Brand950)
                    Text("Delhi NCR", color = Slate500, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.weight(1f))
                Row { repeat(5) { Icon(Icons.Filled.Star, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp)) } }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "\"Did the Char Dham yatra with UK04 Explore last season. Driver was super patient, the Innova was spotless, and the hotels were way better than I expected for the price.\"",
                color = Slate600,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Spacer(Modifier.height(20.dp))
    }
}

/* ────────────────────────────────────────────────────────────────────────── */

@Composable
private fun HeroHeader(
    userName: String?,
    onPlanTrip: () -> Unit,
    onWhatsApp: () -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "sun")
    val sunScale by transition.animateFloat(
        initialValue = 1f, targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(3500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sunScale",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
            .background(
                Brush.verticalGradient(
                    0f to HeroDeepBlue,
                    0.35f to HeroViolet,
                    0.7f to HeroMagenta,
                    1f to HeroOrange,
                )
            ),
    ) {
        // Sun (pulsing)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 40.dp, top = 50.dp)
                .size((120 * sunScale).dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        0f to Color(0xFFFFF4C7),
                        0.4f to Color(0xFFFFB347),
                        1f to Color(0x00FF6B35),
                    )
                ),
        )

        // Mountain silhouette
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(120.dp)
        ) {
            val w = size.width
            val h = size.height
            // Back mountains (purple)
            val back = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.55f)
                lineTo(w * 0.15f, h * 0.35f)
                lineTo(w * 0.28f, h * 0.55f)
                lineTo(w * 0.45f, h * 0.2f)
                lineTo(w * 0.6f, h * 0.45f)
                lineTo(w * 0.75f, h * 0.25f)
                lineTo(w * 0.9f, h * 0.5f)
                lineTo(w, h * 0.4f)
                lineTo(w, h)
                close()
            }
            drawPath(back, Color(0xCC3D1555))
            // Front mountains (near-black)
            val front = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.75f)
                lineTo(w * 0.1f, h * 0.7f)
                lineTo(w * 0.22f, h * 0.9f)
                lineTo(w * 0.35f, h * 0.55f)
                lineTo(w * 0.5f, h * 0.8f)
                lineTo(w * 0.65f, h * 0.5f)
                lineTo(w * 0.78f, h * 0.75f)
                lineTo(w * 0.92f, h * 0.65f)
                lineTo(w, h * 0.85f)
                lineTo(w, h)
                close()
            }
            drawPath(front, Color(0xFF080418))
        }

        // Content on top
        Column(
            modifier = Modifier
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_logo),
                    contentDescription = "UK04 Explore",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(4.dp),
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        "Namaste${userName?.let { ", $it" } ?: ""} 👋",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                    Text(
                        "UK04 Explore",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Spacer(Modifier.weight(1f))
                // WhatsApp mini chip
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(WhatsAppGreen)
                        .clickableNoRipple(onWhatsApp)
                        .padding(10.dp),
                ) {
                    Icon(Icons.Filled.ChatBubble, contentDescription = "WhatsApp", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(32.dp))

            Text(
                "Explore World",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 36.sp,
                lineHeight = 40.sp,
            )
            Text(
                "with UK04 Explore",
                color = Color(0xFFFFE28A),
                fontWeight = FontWeight.Black,
                fontSize = 28.sp,
                lineHeight = 32.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Think. Travel. Enjoy.",
                color = Color.White.copy(alpha = 0.95f),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun StatPill(icon: ImageVector, value: String, label: String, tint: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(value, color = Brand950, fontWeight = FontWeight.Black, fontSize = 15.sp)
        Text(label, color = Slate500, fontSize = 10.sp)
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier.width(1.dp).height(36.dp).background(Color(0xFFE2E8F0))
    )
}

@Composable
private fun ServiceTile(
    item: HomeMenuItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val grad = item.gradient
    Column(
        modifier = modifier
            .height(140.dp)
            .shadow(10.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    start = Offset(0f, 0f),
                    end = Offset.Infinite,
                    colors = listOf(grad.first, grad.second),
                )
            )
            .clickableNoRipple(onClick)
            .padding(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(item.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.weight(1f))
        Text(
            item.title,
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 15.sp,
        )
        Text(
            item.subtitle,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 10.sp,
            maxLines = 1,
        )
    }
}
