package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppConstants
import com.example.data.DemoSeedData
import com.example.data.GalleryItem
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.HospitalityImage
import com.example.ui.components.StatusPill
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.DeepPine
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmCream

@Composable
fun GalleryScreen(
    items: List<GalleryItem>,
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var viewerIndex by remember { mutableIntStateOf(-1) }

    val source = if (items.isNotEmpty()) items else DemoSeedData.demoGallery
    val filtered = remember(source, selectedCategory) {
        if (selectedCategory == "All") source else source.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
    ) {
        Column(
            modifier = Modifier.padding(top = 16.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("VISUAL TOUR", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
            Text("Property Gallery", style = MaterialTheme.typography.displayMedium, color = DeepPine)
            if (items.isEmpty()) {
                DemoNoticeBanner(text = "Illustrative demo photos shown until owner uploads verified Live Inn Stay photography.")
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            items(AppConstants.GALLERY_CATEGORIES) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ForestGreen,
                        selectedLabelColor = WarmCream,
                    ),
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
        ) {
            itemsIndexed(filtered, key = { _, item -> item.id }) { idx, item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(if (idx % 3 == 0) 0.85f else 1.0f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { viewerIndex = idx },
                ) {
                    HospitalityImage(
                        imageRef = item.imageRef,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)), startY = 120f))
                    )
                    if (item.demoContent) {
                        StatusPill(label = "Demo", modifier = Modifier.align(Alignment.TopEnd).padding(8.dp))
                    }
                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                        Text(item.category, style = MaterialTheme.typography.labelSmall, color = AntiqueBrass)
                        Text(item.title, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 2)
                    }
                }
            }
        }
    }

    if (viewerIndex in filtered.indices) {
        val current = filtered[viewerIndex]
        Dialog(
            onDismissRequest = { viewerIndex = -1 },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.96f))
                    .padding(16.dp),
            ) {
                IconButton(
                    onClick = { viewerIndex = -1 },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .background(Color.White.copy(alpha = 0.14f), CircleShape),
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close viewer", tint = Color.White)
                }

                HospitalityImage(
                    imageRef = current.imageRef,
                    contentDescription = current.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .align(Alignment.Center),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { if (viewerIndex > 0) viewerIndex-- },
                        enabled = viewerIndex > 0,
                        modifier = Modifier.background(Color.White.copy(alpha = 0.15f), CircleShape),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous", tint = Color.White)
                    }
                    Surface(
                        color = Color.Black.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${current.category} · ${viewerIndex + 1}/${filtered.size}", style = MaterialTheme.typography.labelSmall, color = AntiqueBrass)
                            Text(current.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            if (current.caption.isNotBlank()) {
                                Text(current.caption, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                    }
                    IconButton(
                        onClick = { if (viewerIndex < filtered.lastIndex) viewerIndex++ },
                        enabled = viewerIndex < filtered.lastIndex,
                        modifier = Modifier.background(Color.White.copy(alpha = 0.15f), CircleShape),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next", tint = Color.White)
                    }
                }
            }
        }
    }
}
