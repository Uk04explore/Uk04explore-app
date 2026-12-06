package com.uk04explore.app.ui.screens.about

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.uk04explore.app.data.remote.dto.Founder
import com.uk04explore.app.data.remote.dto.GalleryItem
import com.uk04explore.app.ui.components.*
import com.uk04explore.app.ui.theme.*
import com.uk04explore.app.viewmodel.ContentViewModel
import com.uk04explore.app.viewmodel.UiState
import kotlin.math.absoluteValue

/** About Us: story, both founders (photo + name), and "Our Gallery" — all managed from the admin. */
@Composable
fun AboutScreen(contentViewModel: ContentViewModel) {
    val siteState by contentViewModel.site.collectAsState()
    val galleryState by contentViewModel.gallery.collectAsState()
    val site = (siteState as? UiState.Success)?.data
    val gallery = (galleryState as? UiState.Success)?.data.orEmpty()
    var viewerIndex by remember { mutableStateOf<Int?>(null) }

    Column(
        Modifier.fillMaxSize().background(Uk04Backdrop).verticalScroll(rememberScrollState()),
    ) {
        // cover
        Box(Modifier.fillMaxWidth().height(300.dp)) {
            RemoteImage(site?.about?.coverImage ?: gallery.firstOrNull()?.image, Modifier.matchParentSize())
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color(0x66052E1A), Color(0xAA052E1A), Pine950))))
            Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                Text(site?.brand?.tagline ?: "Think. Travel. Enjoy.", color = Lime, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    site?.about?.heading ?: "About UK04 Explore",
                    color = Color.White, fontWeight = FontWeight.Black, fontSize = 28.sp, lineHeight = 32.sp,
                )
            }
        }

        if (siteState is UiState.Loading && site == null) {
            Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Lime) }
        }

        site?.about?.intro?.takeIf { it.isNotBlank() }?.let {
            Text(it, color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp, lineHeight = 22.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        }
        site?.about?.story?.takeIf { it.isNotBlank() }?.let {
            Spacer(Modifier.height(12.dp))
            DarkSectionHeader("Our Story")
            Text(it, color = TextDim, fontSize = 14.sp, lineHeight = 21.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp))
        }
        site?.about?.mission?.takeIf { it.isNotBlank() }?.let {
            Row(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                Box(Modifier.width(3.dp).height(44.dp).background(Lime))
                Spacer(Modifier.width(12.dp))
                Text(it, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
        }

        // founders
        val founders = site?.founders.orEmpty()
        if (founders.isNotEmpty()) {
            Spacer(Modifier.height(26.dp))
            DarkSectionHeader("Meet the Founders", "The people who plan every trip.")
            Spacer(Modifier.height(14.dp))
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                founders.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { f -> FounderCard(f, Modifier.weight(1f)) }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // gallery
        Spacer(Modifier.height(28.dp))
        DarkSectionHeader("Our Gallery", "Tap a photo to view it full screen.")
        Spacer(Modifier.height(14.dp))
        when {
            gallery.isNotEmpty() -> Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Rhythm: one wide photo, then a pair — reads like a photo album.
                var i = 0
                while (i < gallery.size) {
                    val index = i
                    if (index % 3 == 0) {
                        GalleryTile(gallery[index], Modifier.fillMaxWidth().height(210.dp)) { viewerIndex = index }
                        i += 1
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GalleryTile(gallery[index], Modifier.weight(1f).height(150.dp)) { viewerIndex = index }
                            if (index + 1 < gallery.size) {
                                GalleryTile(gallery[index + 1], Modifier.weight(1f).height(150.dp)) { viewerIndex = index + 1 }
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                        i += 2
                    }
                }
            }
            galleryState is UiState.Loading -> Box(Modifier.fillMaxWidth().padding(30.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Lime) }
            else -> Text("Trip photos will appear here soon.", color = TextDim, modifier = Modifier.padding(horizontal = 20.dp))
        }

        // reviews
        site?.testimonials?.takeIf { it.isNotEmpty() }?.let { reviews ->
            Spacer(Modifier.height(28.dp))
            DarkSectionHeader("What travellers say")
            Spacer(Modifier.height(12.dp))
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                reviews.forEach { t ->
                    GlassCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(t.name, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                repeat(t.rating ?: 5) { Icon(Icons.Filled.Star, null, tint = Color(0xFFFFC233), modifier = Modifier.size(13.dp)) }
                            }
                            Text(t.place ?: "", color = TextDim, fontSize = 12.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("“${t.text}”", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }

    viewerIndex?.let { start ->
        GalleryViewer(gallery, start) { viewerIndex = null }
    }
}

@Composable
private fun FounderCard(f: Founder, modifier: Modifier) {
    val context = LocalContext.current
    Box(modifier.clip(RoundedCornerShape(24.dp)).border(1.dp, GlassBorder, RoundedCornerShape(24.dp)).background(Pine900)) {
        Column {
            Box(Modifier.fillMaxWidth().aspectRatio(0.82f)) {
                if (f.photo.isNullOrBlank()) {
                    Box(Modifier.matchParentSize().background(Brush.linearGradient(listOf(Pine700, Pine950))), contentAlignment = Alignment.Center) {
                        Text(f.name.split(' ').mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString(""), color = Lime, fontSize = 40.sp, fontWeight = FontWeight.Black)
                    }
                } else {
                    RemoteImage(f.photo, Modifier.matchParentSize(), description = f.name)
                }
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(0.55f to Color.Transparent, 1f to Pine900)))
            }
            Column(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 14.dp)) {
                Text(f.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text(f.role?.takeIf { it.isNotBlank() } ?: "Founder", color = Lime, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                if (!f.bio.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(f.bio, color = TextDim, fontSize = 12.sp, lineHeight = 16.sp, maxLines = 5)
                }
                if (!f.phone.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.clip(RoundedCornerShape(50)).background(Glass).clickableNoRipple {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${f.phone}")))
                        }.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Call, null, tint = Lime, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Call", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun GalleryTile(item: GalleryItem, modifier: Modifier, onClick: () -> Unit) {
    Box(modifier.clip(RoundedCornerShape(18.dp)).clickableNoRipple(onClick)) {
        RemoteImage(item.image, Modifier.matchParentSize(), description = item.caption)
        if (!item.caption.isNullOrBlank()) {
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(0.55f to Color.Transparent, 1f to Color(0xCC000000))))
            Column(Modifier.align(Alignment.BottomStart).padding(10.dp)) {
                Text(item.caption, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 2)
                if (!item.location.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Place, null, tint = Lime, modifier = Modifier.size(11.dp))
                        Text(item.location, color = TextDim, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

/** Full-screen swipeable viewer with a 3D page turn. */
@Composable
private fun GalleryViewer(items: List<GalleryItem>, start: Int, onClose: () -> Unit) {
    val pager = rememberPagerState(initialPage = start.coerceIn(0, (items.size - 1).coerceAtLeast(0)), pageCount = { items.size })
    val density = LocalDensity.current.density
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color(0xF0000000))) {
            HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                val offset = (pager.currentPage - page) + pager.currentPageOffsetFraction
                val item = items[page]
                Column(
                    Modifier.fillMaxSize().graphicsLayer {
                        cameraDistance = 12f * density
                        rotationY = (offset * -30f).coerceIn(-50f, 50f)
                        val s = 1f - (offset.absoluteValue * 0.12f).coerceAtMost(0.2f)
                        scaleX = s
                        scaleY = s
                    },
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    RemoteImage(item.image, Modifier.fillMaxWidth().weight(1f, fill = false).aspectRatio(0.8f), contentScale = ContentScale.Fit)
                    if (!item.caption.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(item.caption, color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 24.dp))
                    }
                    Text("${page + 1} / ${items.size}", color = TextDim, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                }
            }
            Box(
                Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(16.dp).size(42.dp).clip(CircleShape).background(Glass).clickableNoRipple(onClose),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Filled.Close, "Close", tint = Color.White) }
        }
    }
}
