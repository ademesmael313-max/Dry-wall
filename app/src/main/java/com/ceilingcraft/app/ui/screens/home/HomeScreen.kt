package com.ceilingcraft.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ceilingcraft.app.R
import com.ceilingcraft.app.domain.model.CeilingDesign
import com.ceilingcraft.app.domain.model.CeilingStyle
import com.ceilingcraft.app.domain.model.RoomCategory
import com.ceilingcraft.app.ui.components.AnimatedFavoriteButton
import com.ceilingcraft.app.ui.components.CeilingDesignArtwork
import com.ceilingcraft.app.ui.theme.LocalSpacing
import com.ceilingcraft.app.ui.theme.rememberAnimationsEnabled
import kotlin.math.absoluteValue

@Composable
fun HomeScreen(
    onDesignClick: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spacing = LocalSpacing.current
    val animationsEnabled = rememberAnimationsEnabled()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = spacing.xl)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.md, vertical = spacing.md)
            ) {
                Text(
                    text = stringResource(R.string.home_greeting),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (uiState.featuredDesigns.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.home_featured),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.xs)
                )

                val pagerState = rememberPagerState(pageCount = { uiState.featuredDesigns.size })
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = spacing.md),
                    pageSpacing = spacing.sm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) { page ->
                    val design = uiState.featuredDesigns[page]
                    val pageOffset = (
                        (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                        ).absoluteValue

                    FeaturedDesignCard(
                        design = design,
                        onClick = { onDesignClick(design.id) },
                        onToggleFavorite = { viewModel.toggleFavorite(design.id) },
                        modifier = Modifier.graphicsLayer {
                            if (animationsEnabled) {
                                val scale = lerp(0.94f, 1f, 1f - pageOffset.coerceIn(0f, 1f))
                                scaleX = scale
                                scaleY = scale
                                alpha = lerp(0.8f, 1f, 1f - pageOffset.coerceIn(0f, 1f))
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(spacing.md))
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = spacing.md),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = uiState.selectedRoom == null,
                        onClick = { viewModel.selectRoom(null) },
                        label = { Text(stringResource(R.string.home_filter_all)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
                items(RoomCategory.entries) { room ->
                    FilterChip(
                        selected = uiState.selectedRoom == room,
                        onClick = { viewModel.selectRoom(room) },
                        label = { Text(room.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.xxs),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(CeilingStyle.entries) { style ->
                    FilterChip(
                        selected = uiState.selectedStyle == style,
                        onClick = { viewModel.selectStyle(style) },
                        label = { Text(style.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.md, vertical = spacing.sm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_browse_all),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = uiState.filteredDesigns.size.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (uiState.filteredDesigns.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.home_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(spacing.xs))
                    Text(
                        text = stringResource(R.string.home_empty_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(spacing.md))
                    Button(onClick = viewModel::resetFilters) {
                        Text(stringResource(R.string.home_reset_filters))
                    }
                }
            }
        } else {
            val rows = uiState.filteredDesigns.chunked(2)
            items(rows) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.md, vertical = spacing.xs),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    pair.forEachIndexed { colIndex, design ->
                        val cardHeight = if ((pair.size == 2) && colIndex == 1 && design.id.hashCode() % 2 == 0) {
                            155.dp
                        } else {
                            132.dp
                        }
                        DesignGridCard(
                            design = design,
                            imageHeight = cardHeight,
                            onClick = { onDesignClick(design.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(design.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedDesignCard(
    design: CeilingDesign,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            CeilingDesignArtwork(
                style = design.style,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC141311))
                        )
                    )
            )
            AnimatedFavoriteButton(
                isFavorite = design.isFavorite,
                onToggle = onToggleFavorite,
                inactiveTint = Color(0xFFFAF8F4),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = "${design.room.label} • ${design.style.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primaryContainer
                )
                Text(
                    text = design.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFFFAF8F4),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${design.difficulty.label} • ${design.estimatedTime}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD8D0C3)
                )
            }
        }
    }
}

@Composable
private fun DesignGridCard(
    design: CeilingDesign,
    imageHeight: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight)
            ) {
                CeilingDesignArtwork(
                    style = design.style,
                    modifier = Modifier.fillMaxSize(),
                    showSampleBadge = false
                )
                AnimatedFavoriteButton(
                    isFavorite = design.isFavorite,
                    onToggle = onToggleFavorite,
                    inactiveTint = Color(0xFFFAF8F4),
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = design.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${design.room.label} • ${design.estimatedTime}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = design.difficulty.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
