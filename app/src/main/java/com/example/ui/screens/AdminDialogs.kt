package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppConstants
import com.example.data.GalleryItem
import com.example.data.LocalMediaStore
import com.example.data.RoomItem
import com.example.ui.components.HospitalityImage
import com.example.ui.theme.DeepPine
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.WarmCream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun RoomEditorDialog(
    initial: RoomItem?,
    onDismiss: () -> Unit,
    onSave: (RoomItem, Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isNew = initial == null
    var roomName by remember { mutableStateOf(initial?.roomName.orEmpty()) }
    var roomType by remember { mutableStateOf(initial?.roomType ?: "Deluxe") }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var bedConfig by remember { mutableStateOf(initial?.bedConfig.orEmpty()) }
    var priceText by remember { mutableStateOf((initial?.pricePerNight ?: 2500L).toString()) }
    var capacityText by remember { mutableStateOf((initial?.capacity ?: 2L).toString()) }
    var amenitiesText by remember { mutableStateOf(initial?.amenities?.joinToString(", ").orEmpty()) }
    var imagesList by remember {
        mutableStateOf(
            initial?.images?.filter { it.isNotBlank() }?.ifEmpty { listOf("img_room_deluxe") }
                ?: listOf("img_room_deluxe"),
        )
    }
    var customUrlInput by remember { mutableStateOf("") }
    var isImportingPhoto by remember { mutableStateOf(false) }
    var active by remember { mutableStateOf(initial?.active ?: true) }
    var demoContent by remember { mutableStateOf(initial?.demoContent ?: false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            isImportingPhoto = true
            scope.launch {
                val importedKey = withContext(Dispatchers.IO) {
                    LocalMediaStore.importPhotoFromUri(context, uri)
                }
                isImportingPhoto = false
                if (importedKey != null) {
                    imagesList = (listOf(importedKey) + imagesList).distinct()
                    Toast.makeText(context, "Photo added offline.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Could not import selected photo.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add Room Listing" else "Edit Room Listing", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(value = roomName, onValueChange = { roomName = it }, label = { Text("Room Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Deluxe", "Suite", "Standard")) { t ->
                        FilterChip(selected = roomType == t, onClick = { roomType = t }, label = { Text(t) })
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bedConfig, onValueChange = { bedConfig = it }, label = { Text("Bed Configuration") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter(Char::isDigit) },
                        label = { Text("₹ / night") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = capacityText,
                        onValueChange = { capacityText = it.filter(Char::isDigit) },
                        label = { Text("Max Guests") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(value = amenitiesText, onValueChange = { amenitiesText = it }, label = { Text("Amenities (comma separated)") }, modifier = Modifier.fillMaxWidth())

                // Room Photos section with zero-permission Android Photo Picker
                Text("Room Photos (${imagesList.size})", style = MaterialTheme.typography.labelLarge, color = DeepPine, fontWeight = FontWeight.SemiBold)
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    enabled = !isImportingPhoto,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_room_photo_button"),
                    border = BorderStroke(1.dp, ForestGreen),
                ) {
                    if (isImportingPhoto) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ForestGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("Importing photo...", color = ForestGreen)
                    } else {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Pick Photo from Device", color = ForestGreen)
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(imagesList, key = { it }) { imgRef ->
                        Box(modifier = Modifier.size(width = 104.dp, height = 78.dp)) {
                            HospitalityImage(
                                imageRef = imgRef,
                                contentDescription = "Room photo preview",
                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)),
                            )
                            IconButton(
                                onClick = {
                                    val updated = imagesList.filterNot { it == imgRef }
                                    imagesList = updated.ifEmpty { listOf("img_room_deluxe") }
                                },
                                modifier = Modifier.align(Alignment.TopEnd),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(DeepPine.copy(alpha = 0.8f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove photo",
                                        tint = WarmCream,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AppConstants.BUNDLED_IMAGE_KEYS) { key ->
                        val attached = imagesList.contains(key)
                        FilterChip(
                            selected = attached,
                            onClick = {
                                imagesList = if (attached && imagesList.size > 1) {
                                    imagesList.filterNot { it == key }
                                } else {
                                    (imagesList + key).distinct()
                                }
                            },
                            label = { Text(key.removePrefix("img_").replace('_', ' ')) },
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedTextField(
                        value = customUrlInput,
                        onValueChange = { customUrlInput = it },
                        label = { Text("Or paste HTTPS image URL") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = {
                            val clean = customUrlInput.trim()
                            if (clean.isNotBlank()) {
                                imagesList = (listOf(clean) + imagesList).distinct()
                                customUrlInput = ""
                            }
                        },
                        enabled = customUrlInput.trim().isNotBlank(),
                    ) {
                        Text("Add", color = ForestGreen)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Active (visible to guests)")
                    Switch(checked = active, onCheckedChange = { active = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Mark as Demo content")
                    Switch(checked = demoContent, onCheckedChange = { demoContent = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val room = RoomItem(
                        id = initial?.id.orEmpty(),
                        roomName = roomName.trim(),
                        roomType = roomType,
                        description = description.trim(),
                        bedConfig = bedConfig.trim(),
                        pricePerNight = priceText.toLongOrNull() ?: 0L,
                        capacity = (capacityText.toLongOrNull() ?: 2L).coerceIn(1L, 20L),
                        amenities = amenitiesText.split(",").map { it.trim() }.filter { it.isNotBlank() },
                        images = imagesList.filter { it.isNotBlank() }.ifEmpty { listOf("img_room_deluxe") },
                        active = active,
                        demoContent = demoContent,
                    )
                    onSave(room, isNew)
                },
                enabled = !isImportingPhoto && roomName.trim().length >= 2 && description.trim().length >= 5,
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) {
                Text("Save Room")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun GalleryEditorDialog(
    initial: GalleryItem?,
    onDismiss: () -> Unit,
    onSave: (GalleryItem, Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isNew = initial == null
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category ?: "Property") }
    var imageRef by remember { mutableStateOf(initial?.imageRef ?: "img_hero_property") }
    var caption by remember { mutableStateOf(initial?.caption.orEmpty()) }
    var sortText by remember { mutableStateOf((initial?.sortOrder ?: 10L).toString()) }
    var demoContent by remember { mutableStateOf(initial?.demoContent ?: false) }
    var isImportingPhoto by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            isImportingPhoto = true
            scope.launch {
                val importedKey = withContext(Dispatchers.IO) {
                    LocalMediaStore.importPhotoFromUri(context, uri)
                }
                isImportingPhoto = false
                if (importedKey != null) {
                    imageRef = importedKey
                    Toast.makeText(context, "Photo selected offline.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Could not import selected photo.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add Gallery Photo" else "Edit Gallery Photo", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Live preview card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                        HospitalityImage(
                            imageRef = imageRef,
                            contentDescription = "Gallery preview",
                            modifier = Modifier.fillMaxSize(),
                        )
                        Surface(
                            color = DeepPine.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                        ) {
                            Text(
                                text = LocalMediaStore.formatDisplayLabel(imageRef),
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmCream,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    enabled = !isImportingPhoto,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_gallery_photo_button"),
                    border = BorderStroke(1.dp, ForestGreen),
                ) {
                    if (isImportingPhoto) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ForestGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("Importing photo...", color = ForestGreen)
                    } else {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Pick Photo from Device", color = ForestGreen)
                    }
                }

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Rooms", "Property", "Common Areas", "Food")) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                Text("Or choose a preset photo", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AppConstants.BUNDLED_IMAGE_KEYS) { key ->
                        FilterChip(
                            selected = imageRef == key,
                            onClick = { imageRef = key },
                            label = { Text(key.removePrefix("img_").replace('_', ' ')) },
                        )
                    }
                }
                OutlinedTextField(
                    value = if (LocalMediaStore.isLocalImageRef(imageRef)) "" else imageRef,
                    onValueChange = { if (it.isNotBlank()) imageRef = it },
                    label = { Text("Or HTTPS URL / key") },
                    placeholder = {
                        Text(if (LocalMediaStore.isLocalImageRef(imageRef)) "Using custom device photo" else "https://...")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(value = caption, onValueChange = { caption = it }, label = { Text("Caption") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = sortText, onValueChange = { sortText = it.filter(Char::isDigit) }, label = { Text("Sort order") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Mark as Demo")
                    Switch(checked = demoContent, onCheckedChange = { demoContent = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        GalleryItem(
                            id = initial?.id.orEmpty(),
                            title = title.trim(),
                            category = category,
                            imageRef = imageRef.trim(),
                            caption = caption.trim(),
                            sortOrder = sortText.toLongOrNull() ?: 10L,
                            demoContent = demoContent,
                        ),
                        isNew,
                    )
                },
                enabled = !isImportingPhoto && title.trim().length >= 2 && imageRef.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) {
                Text("Save Photo")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
