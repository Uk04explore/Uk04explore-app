package com.uk04explore.app.ui.screens.home

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uk04explore.app.R
import com.uk04explore.app.data.remote.dto.*
import com.uk04explore.app.navigation.NavRoutes
import com.uk04explore.app.ui.components.*
import com.uk04explore.app.ui.theme.*
import com.uk04explore.app.viewmodel.AuthViewModel
import com.uk04explore.app.viewmodel.ContentViewModel
import com.uk04explore.app.viewmodel.UiState
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue

private val defaultSlides = listOf(
    HeroSlide(kind = "scene-mountain", eyebrow = "Explore Uttarakhand", title = "Your Gateway to", highlight = "the Himalayas",
        subtitle = "Book vehicles, trips and yatras across Uttarakhand, all in one place.", ctaLabel = "Book Now", ctaLink = "/daily-services"),
    HeroSlide(kind = "scene-temple", eyebrow = "Sacred Journeys", title = "Char Dham &", highlight = "Religious Yatras",
        subtitle = "Kedarnath, Badrinath, Gangotri, Yamunotri — with stays and caring drivers.", ctaLabel = "View Yatras", ctaLink = "/religious-tours"),
)

private val defaultStats = listOf(
    SiteStat("users", 5000.0, "+", "Happy Travellers"),
    SiteStat("map", 50.0, "+", "Destinations"),
    SiteStat("mountain", 4.0, "", "Char Dham Yatras"),
    SiteStat("star", 4.9, "★", "User Rating"),
)

private fun statIcon(name: String): ImageVector = when (name) {
    "users" -> Icons.Filled.Groups
    "map" -> Icons.Filled.Place
    "mountain" -> Icons.Filled.Landscape
    "award" -> Icons.Filled.EmojiEvents
    "car" -> Icons.Filled.DirectionsCar
    else -> Icons.Filled.Star
}

private fun statText(s: SiteStat): String {
    val v = s.value
    val num = when {
        v >= 1000 && v % 1000 == 0.0 -> "${(v / 1000).toInt()}K"
        v >= 1000 -> String.format("%.1fK", v / 1000)
        v % 1.0 == 0.0 -> v.toInt().toString()
        else -> v.toString()
    }
    return num + (s.suffix ?: "")
}

@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    contentViewModel: ContentViewModel,
    onNavigate: (String) -> Unit,
) {
    val user by authViewModel.currentUser.collectAsState()
    val siteState by contentViewModel.site.collectAsState()
    val galleryState by contentViewModel.gallery.collectAsState()
    val unread by contentViewModel.unread.collectAsState()
    val context = LocalContext.current

    val site = (siteState as? UiState.Success)?.data
    val gallery = (galleryState as? UiState.Success)?.data.orEmpty()
    val slides = site?.heroSlides?.takeIf { it.isNotEmpty() } ?: defaultSlides
    val whatsapp = (site?.contact?.whatsapp ?: "+918979836212").filter { it.isDigit() }
    val openWhatsApp = {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$whatsapp?text=" + Uri.encode("Hi UK04 Explore, I have a travel enquiry."))))
    }
    val go: (String?) -> Unit = { link -> NavRoutes.fromWebPath(link)?.let(onNavigate) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Uk04Backdrop)
            .verticalScroll(rememberScrollState()),
    ) {
        Box {
            HeroPager(slides, site?.heroIntervalMs ?: 6500L, onCta = go, onWhatsApp = openWhatsApp)
            TopBar(
                greeting = user?.name?.substringBefore(' '),
                unread = unread,
                onBell = { onNavigate(NavRoutes.NOTIFICATIONS) },
                onChat = openWhatsApp,
            )
        }

        // ── stats ──
        val stats = site?.stats?.takeIf { it.isNotEmpty() } ?: defaultStats
        GlassCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
            Row(Modifier.padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                stats.take(4).forEachIndexed { i, s ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(statIcon(s.icon), null, tint = if (s.icon == "star") Color(0xFFFFC233) else Lime, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.height(6.dp))
                        Text(statText(s), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                        Text(s.label, color = TextDim, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (i < stats.take(4).lastIndex) Box(Modifier.width(1.dp).height(56.dp).background(GlassBorder))
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        DarkSectionHeader("Our Services", "Everything you need for a smooth Uttarakhand trip.")
        Spacer(Modifier.height(14.dp))

        val photo = { i: Int -> gallery.getOrNull(i)?.image }
        val heroPhotos = slides.mapNotNull { it.image?.takeIf { url -> url.isNotBlank() } }
        val services = listOf(
            ServiceCard("Our Fleet", "Cars, SUVs & Tempo Travellers", Icons.Filled.DirectionsCar, NavRoutes.FLEET, heroPhotos.firstOrNull() ?: photo(5), Pine700),
            ServiceCard("Daily Services", "Shared rides & fixed routes", Icons.Filled.EventAvailable, NavRoutes.DAILY_SERVICES, site?.destinations?.getOrNull(1)?.image, Pine700),
            ServiceCard("Book a Trip", "Plan your next journey", Icons.Filled.Luggage, NavRoutes.TOUR_PACKAGES, site?.destinations?.getOrNull(2)?.image, Color(0xFF8A5A12)),
            ServiceCard("Group Travel", "Trips for friends, family & teams", Icons.Filled.Groups, NavRoutes.PLAN_TRIP, photo(0), Color(0xFF5B3A8C)),
        )
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            services.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { card -> ServiceTile(card, Modifier.weight(1f)) { onNavigate(card.route) } }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                Triple("Religious Tours", Icons.Filled.TempleHindu, NavRoutes.RELIGIOUS_TOURS),
                Triple("Hotels", Icons.Filled.Hotel, NavRoutes.HOTELS),
                Triple("Plan Your Trip", Icons.Filled.Map, NavRoutes.PLAN_TRIP),
                Triple("Contact Us", Icons.Filled.Mail, NavRoutes.CONTACT_US),
            ).forEach { (label, icon, route) ->
                Row(
                    Modifier.clip(RoundedCornerShape(50)).background(Glass).border(1.dp, GlassBorder, RoundedCornerShape(50))
                        .clickableNoRipple { onNavigate(route) }.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(icon, null, tint = Lime, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        // ── destinations ──
        val destinations = site?.destinations.orEmpty().filter { !it.image.isNullOrBlank() }
        if (destinations.isNotEmpty()) {
            Spacer(Modifier.height(28.dp))
            DarkSectionHeader("Popular Destinations", action = "View All") { onNavigate(NavRoutes.TOUR_PACKAGES) }
            Spacer(Modifier.height(12.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(destinations) { d ->
                    Box(Modifier.width(132.dp).height(170.dp).clip(RoundedCornerShape(18.dp)).border(1.dp, GlassBorder, RoundedCornerShape(18.dp)).clickableNoRipple { onNavigate(NavRoutes.TOUR_PACKAGES) }) {
                        RemoteImage(d.image, Modifier.matchParentSize(), description = d.name)
                        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD000000)))))
                        Column(Modifier.align(Alignment.BottomStart).padding(10.dp)) {
                            Text(d.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Place, null, tint = Lime, modifier = Modifier.size(12.dp))
                                Text(d.location ?: "", color = TextDim, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // ── founders teaser ──
        val founders = site?.founders.orEmpty()
        if (founders.isNotEmpty()) {
            Spacer(Modifier.height(28.dp))
            GlassCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth().clickableNoRipple { onNavigate(NavRoutes.ABOUT) }) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width((40 + 30 * (founders.size.coerceAtMost(3) - 1)).dp).height(56.dp)) {
                        founders.take(3).forEachIndexed { i, f ->
                            RemoteImage(f.photo, Modifier.offset(x = (30 * i).dp).size(56.dp).clip(CircleShape).border(2.dp, Lime, CircleShape), description = f.name)
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Meet our founders", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(founders.joinToString(" & ") { it.name }, color = TextDim, fontSize = 13.sp)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Lime)
                }
            }
        }

        // ── gallery strip ──
        if (gallery.isNotEmpty()) {
            Spacer(Modifier.height(28.dp))
            DarkSectionHeader("Our Gallery", "Real groups, real yatras.", action = "View All") { onNavigate(NavRoutes.ABOUT) }
            Spacer(Modifier.height(12.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(gallery.take(10), key = { it.id }) { g ->
                    RemoteImage(
                        g.image,
                        Modifier.width(220.dp).height(150.dp).clip(RoundedCornerShape(18.dp)).clickableNoRipple { onNavigate(NavRoutes.ABOUT) },
                        description = g.caption,
                    )
                }
            }
        }

        // ── plan CTA ──
        Spacer(Modifier.height(28.dp))
        Box(
            Modifier.padding(horizontal = 16.dp).fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(Pine700, Pine800, Color(0xFF2E7D3F))))
                .border(1.dp, GlassBorder, RoundedCornerShape(24.dp)).padding(22.dp),
        ) {
            Column {
                Text("Plan a custom trip", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                Spacer(Modifier.height(6.dp))
                Text("Tell us your dates, budget and places — we build the itinerary around you.", color = TextDim, fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                LimeButton("Get Started", icon = Icons.AutoMirrored.Filled.ArrowForward) { onNavigate(NavRoutes.PLAN_TRIP) }
            }
        }

        // ── testimonial ──
        site?.testimonials?.firstOrNull()?.let { t ->
            Spacer(Modifier.height(16.dp))
            GlassCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).clip(CircleShape).background(Lime), contentAlignment = Alignment.Center) {
                            Text(t.name.take(1), color = Pine950, fontWeight = FontWeight.Black)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(t.name, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(t.place ?: "", color = TextDim, fontSize = 12.sp)
                        }
                        Row { repeat(t.rating ?: 5) { Icon(Icons.Filled.Star, null, tint = Color(0xFFFFC233), modifier = Modifier.size(14.dp)) } }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("“${t.text}”", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                }
            }
        }
        Spacer(Modifier.height(28.dp))
    }
}

/* ─────────────────────────── pieces ─────────────────────────── */

@Composable
private fun TopBar(greeting: String?, unread: Int, onBell: () -> Unit, onChat: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(R.drawable.ic_logo), contentDescription = "UK04 Explore",
            modifier = Modifier.size(48.dp).clip(CircleShape).border(2.dp, Lime.copy(alpha = 0.6f), CircleShape),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("UK04 Explore", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Filled.Verified, null, tint = Lime, modifier = Modifier.size(16.dp))
            }
            Text(if (greeting != null) "Namaste, $greeting" else "Travel • Discover • Book", color = TextDim, fontSize = 12.sp)
        }
        CircleIcon(Icons.Filled.NotificationsNone, "Notifications", badge = unread, onClick = onBell)
        Spacer(Modifier.width(8.dp))
        CircleIcon(Icons.Filled.ChatBubbleOutline, "Chat on WhatsApp", onClick = onChat)
    }
}

@Composable
private fun CircleIcon(icon: ImageVector, description: String, badge: Int = 0, onClick: () -> Unit) {
    Box {
        Box(
            Modifier.size(42.dp).clip(CircleShape).background(Color(0x4D000000)).border(1.dp, GlassBorder, CircleShape).clickableNoRipple(onClick),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, description, tint = Color.White, modifier = Modifier.size(21.dp)) }
        if (badge > 0) {
            Box(
                Modifier.align(Alignment.TopEnd).size(18.dp).clip(CircleShape).background(Color(0xFFEF4444)).border(2.dp, Pine950, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Text(if (badge > 9) "9+" else "$badge", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun HeroPager(slides: List<HeroSlide>, intervalMs: Long, onCta: (String?) -> Unit, onWhatsApp: () -> Unit) {
    val pager = rememberPagerState(pageCount = { slides.size })
    val density = LocalDensity.current.density

    LaunchedEffect(pager.settledPage, slides.size) {
        if (slides.size > 1) {
            delay(intervalMs.coerceAtLeast(3000L))
            pager.animateScrollToPage((pager.currentPage + 1) % slides.size)
        }
    }

    Box(Modifier.fillMaxWidth().height(560.dp)) {
        HorizontalPager(state = pager, modifier = Modifier.matchParentSize(), beyondViewportPageCount = 1) { page ->
            val slide = slides[page]
            val offset = (pager.currentPage - page) + pager.currentPageOffsetFraction
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    // 3D cube-style turn between slides
                    cameraDistance = 14f * density
                    rotationY = (offset * -38f).coerceIn(-60f, 60f)
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(if (offset < 0) 0f else 1f, 0.5f)
                    alpha = 1f - (offset.absoluteValue * 0.35f).coerceAtMost(0.6f)
                },
            ) {
                when (slide.kind) {
                    "scene-mountain" -> MountainRoadScene(Modifier.matchParentSize())
                    "scene-temple" -> TempleScene(Modifier.matchParentSize())
                    else -> RemoteImage(slide.image, Modifier.matchParentSize())
                }
                Box(
                    Modifier.matchParentSize().background(
                        Brush.verticalGradient(0f to Color(0x99052E1A), 0.35f to Color(0x33052E1A), 0.62f to Color(0x66052E1A), 1f to Pine950)
                    )
                )
                Column(Modifier.align(Alignment.TopStart).padding(start = 20.dp, end = 20.dp, top = 132.dp)) {
                    if (!slide.eyebrow.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(slide.eyebrow, color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp, letterSpacing = 4.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.width(10.dp))
                            Box(Modifier.width(48.dp).height(1.dp).background(Color.White.copy(alpha = 0.6f)))
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    Text(slide.title ?: "", color = Color.White, fontWeight = FontWeight.Black, fontSize = 34.sp, lineHeight = 38.sp)
                    if (!slide.highlight.isNullOrBlank()) {
                        Text(slide.highlight, color = Lime, fontWeight = FontWeight.Black, fontSize = 34.sp, lineHeight = 38.sp)
                    }
                    if (!slide.subtitle.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(slide.subtitle, color = Color.White.copy(alpha = 0.88f), fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.fillMaxWidth(0.85f))
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LimeButton(slide.ctaLabel?.takeIf { it.isNotBlank() } ?: "Book Now", icon = Icons.Filled.DirectionsCar) { onCta(slide.ctaLink) }
                        OutlineGlassButton("WhatsApp", icon = Icons.Filled.ChatBubbleOutline, onClick = onWhatsApp)
                    }
                }
            }
        }
        Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 30.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(slides.size) { i ->
                Box(
                    Modifier.height(6.dp).width(if (i == pager.currentPage) 22.dp else 6.dp).clip(CircleShape)
                        .background(if (i == pager.currentPage) Lime else Color.White.copy(alpha = 0.45f))
                )
            }
        }
    }
}

private data class ServiceCard(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String,
    val image: String?,
    val tint: Color,
)

@Composable
private fun ServiceTile(card: ServiceCard, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(150.dp).clip(RoundedCornerShape(20.dp)).border(1.dp, GlassBorder, RoundedCornerShape(20.dp)).clickableNoRipple(onClick),
    ) {
        RemoteImage(card.image, Modifier.matchParentSize())
        Box(Modifier.matchParentSize().background(Brush.horizontalGradient(listOf(card.tint.copy(alpha = 0.95f), card.tint.copy(alpha = 0.55f), Color.Transparent))))
        Column(Modifier.padding(12.dp)) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(Color(0x33FFFFFF)).border(1.dp, Lime.copy(alpha = 0.5f), RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) {
                Icon(card.icon, null, tint = Lime, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(card.title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
            Text(card.subtitle, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, lineHeight = 15.sp, modifier = Modifier.fillMaxWidth(0.7f))
        }
        Box(
            Modifier.align(Alignment.BottomEnd).padding(10.dp).size(30.dp).clip(CircleShape).background(Color(0x66000000)).border(1.dp, GlassBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
    }
}
