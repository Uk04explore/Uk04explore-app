package com.uk04explore.app.ui.screens.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.uk04explore.app.ui.components.EmptyState
import com.uk04explore.app.ui.components.FullScreenError
import com.uk04explore.app.ui.components.FullScreenLoading
import com.uk04explore.app.viewmodel.CatalogViewModel
import com.uk04explore.app.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TourPackagesScreen(
    catalogViewModel: CatalogViewModel,
    onBack: () -> Unit,
    onOpenPackage: (String) -> Unit,
) {
    val state by catalogViewModel.packages.collectAsState()

    LaunchedEffect(Unit) { catalogViewModel.loadPackages() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tour Packages") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (val s = state) {
                is UiState.Loading, UiState.Idle -> FullScreenLoading()
                is UiState.Error -> FullScreenError(s.message, onRetry = { catalogViewModel.loadPackages() })
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        EmptyState("No tour packages available right now.")
                    } else {
                        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            items(s.data) { pkg ->
                                TripCard(
                                    title = pkg.title,
                                    subtitle = pkg.destinations.joinToString(", "),
                                    image = pkg.images.firstOrNull(),
                                    nights = pkg.nights,
                                    days = pkg.days,
                                    price = pkg.price,
                                    discountPrice = pkg.discountPrice,
                                    isFeatured = pkg.isFeatured,
                                    onClick = { onOpenPackage(pkg.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
