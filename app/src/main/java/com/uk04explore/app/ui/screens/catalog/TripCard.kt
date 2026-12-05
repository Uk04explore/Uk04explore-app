package com.uk04explore.app.ui.screens.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.uk04explore.app.ui.components.NetworkImage
import com.uk04explore.app.ui.components.Pill
import com.uk04explore.app.ui.components.clickableNoRipple
import com.uk04explore.app.ui.components.formatInr
import com.uk04explore.app.ui.theme.Brand700
import com.uk04explore.app.ui.theme.Slate500

/** Shared card used by both the Tour Packages and Religious Tours lists - the two catalog
 * types share the same nights/days/price-with-discount shape, only the subtitle differs. */
@Composable
fun TripCard(
    title: String,
    subtitle: String,
    image: String?,
    nights: Int,
    days: Int,
    price: Double,
    discountPrice: Double?,
    isFeatured: Boolean,
    onClick: () -> Unit,
) {
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.clickableNoRipple(onClick)) {
        Box {
            NetworkImage(image, modifier = Modifier.fillMaxWidth().height(150.dp))
            if (isFeatured) {
                Box(Modifier.padding(10.dp)) { Pill("Featured") }
            }
        }
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1)
            if (subtitle.isNotBlank()) {
                Text(subtitle, color = Slate500, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
            }
            Spacer(Modifier.height(6.dp))
            Text("$nights nights / $days days", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                if (discountPrice != null && discountPrice < price) {
                    Text(formatInr(price), style = MaterialTheme.typography.bodyMedium, textDecoration = TextDecoration.LineThrough, color = Slate500)
                    Spacer(Modifier.width(8.dp))
                    Text(formatInr(discountPrice), fontWeight = FontWeight.Bold, color = Brand700)
                } else {
                    Text(formatInr(price), fontWeight = FontWeight.Bold, color = Brand700)
                }
                Text(" / person", style = MaterialTheme.typography.bodyMedium, color = Slate500)
            }
        }
    }
}
