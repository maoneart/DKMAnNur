package id.maoneart.dkmannur.menu

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.maoneart.dkmannur.ui.theme.*

private val IosGroupedBg = Color(0xFFF2F5F4)
private val IosHairline = Color(0xFFE4ECE8)
private val IosSearchFill = Color(0xFFE9F0ED)

@Composable
fun AllMenusScreen(
    currentShortcutIds: List<String>,
    onShortcutsSaved: (List<String>) -> Unit,
    onOpenMenu: (DkmMenuItem) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var isEditMode by remember { mutableStateOf(false) }
    var draftIds by remember(currentShortcutIds) { mutableStateOf(currentShortcutIds) }
    var searchQuery by remember { mutableStateOf("") }

    val trimmedQuery = searchQuery.trim()
    val filteredMenus = remember(trimmedQuery) {
        if (trimmedQuery.isEmpty()) {
            MenuCatalog.allMenus
        } else {
            MenuCatalog.allMenus.filter { item ->
                item.fullTitle.contains(trimmedQuery, ignoreCase = true) ||
                    item.gridLabel.replace("\n", " ").contains(trimmedQuery, ignoreCase = true) ||
                    item.category.title.contains(trimmedQuery, ignoreCase = true) ||
                    item.comingSoonDesc.contains(trimmedQuery, ignoreCase = true)
            }
        }
    }

    val toggleDraftItem: (DkmMenuItem) -> Unit = { item ->
        val isChecked = item.id in draftIds
        if (isChecked) {
            if (draftIds.size <= 1) {
                Toast.makeText(
                    context,
                    "Minimal 1 shortcut harus dipilih",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                draftIds = draftIds.filterNot { it == item.id }
            }
        } else {
            if (draftIds.size >= MenuCatalog.MAX_HOME_SHORTCUTS) {
                Toast.makeText(
                    context,
                    "Maksimal ${MenuCatalog.MAX_HOME_SHORTCUTS} shortcut di Beranda",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                draftIds = draftIds + item.id
            }
        }
    }

    BackHandler {
        when {
            searchQuery.isNotEmpty() -> {
                searchQuery = ""
                focusManager.clearFocus()
            }
            isEditMode -> {
                draftIds = currentShortcutIds
                isEditMode = false
            }
            else -> onBack()
        }
    }

    val activePreviewIds = if (isEditMode) draftIds else currentShortcutIds

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IosGroupedBg)
            .navigationBarsPadding()
    ) {
        // Frosted iOS-style Navigation Header + Integrated Search Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.96f))
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(IosSearchFill)
                        .clickable {
                            if (isEditMode) {
                                draftIds = currentShortcutIds
                                isEditMode = false
                            } else {
                                onBack()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = EmeraldDeep,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEditMode) "Atur Shortcut" else "Semua Layanan",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.3).sp,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isEditMode) {
                            "Pilih hingga ${MenuCatalog.MAX_HOME_SHORTCUTS} menu untuk Beranda"
                        } else {
                            "DKM Masjid An-Nur • ${MenuCatalog.allMenus.size} layanan"
                        },
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (isEditMode) Color(0xFFFEE2E2) else EmeraldSoft
                        )
                        .clickable {
                            if (isEditMode) {
                                draftIds = currentShortcutIds
                                isEditMode = false
                            } else {
                                draftIds = currentShortcutIds
                                isEditMode = true
                            }
                        }
                        .padding(horizontal = 13.dp, vertical = 7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isEditMode) Icons.Rounded.Close else Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = if (isEditMode) Color(0xFFDC2626) else EmeraldDeep,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isEditMode) "Batal" else "Ubah",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isEditMode) Color(0xFFDC2626) else EmeraldDeep
                        )
                    }
                }
            }

            // iOS Capsule Search Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                    .height(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(IosSearchFill)
                    .border(
                        width = 1.dp,
                        color = if (searchQuery.isNotEmpty()) {
                            EmeraldPrimary.copy(alpha = 0.45f)
                        } else {
                            Color.Transparent
                        },
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Cari",
                    tint = if (searchQuery.isNotEmpty()) EmeraldDeep else TextSecondary.copy(alpha = 0.75f),
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Cari layanan, ratib, maulid, zakat...",
                            fontSize = 13.5.sp,
                            color = TextSecondary.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        ),
                        cursorBrush = SolidColor(EmeraldDeep),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = { focusManager.clearFocus() }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(TextSecondary.copy(alpha = 0.22f))
                            .clickable { searchQuery = "" },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Hapus pencarian",
                            tint = TextPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            // Crisp iOS Hairline Divider
            HorizontalDivider(thickness = 0.8.dp, color = IosHairline)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (trimmedQuery.isNotEmpty()) {
                // iOS Spotlight / Settings Search Results
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "HASIL PENCARIAN",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "${filteredMenus.size} ditemukan",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldDeep
                        )
                    }

                    if (filteredMenus.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color.White)
                                .border(1.dp, IosHairline, RoundedCornerShape(22.dp))
                                .padding(horizontal = 20.dp, vertical = 30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(IosSearchFill),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SearchOff,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Layanan tidak ditemukan",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tidak ada menu yang cocok dengan \"$trimmedQuery\"",
                                    fontSize = 12.5.sp,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(EmeraldSoft)
                                        .clickable { searchQuery = "" }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "Reset Pencarian",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldDeep
                                    )
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color.White)
                                .border(1.dp, IosHairline, RoundedCornerShape(22.dp))
                        ) {
                            filteredMenus.forEachIndexed { index, item ->
                                val isChecked = item.id in draftIds
                                SearchResultRow(
                                    item = item,
                                    isEditMode = isEditMode,
                                    isChecked = isChecked,
                                    onClick = {
                                        if (isEditMode) {
                                            toggleDraftItem(item)
                                        } else {
                                            focusManager.clearFocus()
                                            onOpenMenu(item)
                                        }
                                    }
                                )
                                if (index < filteredMenus.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 68.dp),
                                        thickness = 0.7.dp,
                                        color = IosHairline
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Home Shortcuts Preview Card (iOS Widget / Control Center style)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "SHORTCUT BERANDA",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(EmeraldSoft)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${activePreviewIds.size}/${MenuCatalog.MAX_HOME_SHORTCUTS}",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDeep
                                )
                            }
                        }
                        if (isEditMode) {
                            Text(
                                text = "Reset",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDeep,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(EmeraldSoft)
                                    .clickable {
                                        draftIds = MenuCatalog.defaultShortcutIds
                                    }
                                    .padding(horizontal = 11.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = if (isEditMode) 6.dp else 2.dp,
                                shape = RoundedCornerShape(24.dp),
                                ambientColor = EmeraldDeep.copy(alpha = 0.08f),
                                spotColor = EmeraldDeep.copy(alpha = 0.08f)
                            )
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White)
                            .border(
                                width = if (isEditMode) 1.4.dp else 1.dp,
                                color = if (isEditMode) EmeraldPrimary else IosHairline,
                                shape = RoundedCornerShape(24.dp)
                            )
                            .padding(16.dp)
                    ) {
                        val previewSlots: List<DkmMenuItem?> =
                            (0 until MenuCatalog.MAX_HOME_SHORTCUTS).map { idx ->
                                activePreviewIds.getOrNull(idx)?.let { MenuCatalog.getById(it) }
                            }

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Row 1 (4 slots)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                previewSlots.take(4).forEach { item ->
                                    PreviewSlotTile(
                                        item = item,
                                        isEditMode = isEditMode,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            if (item != null) {
                                                if (isEditMode) {
                                                    if (draftIds.size <= 1) {
                                                        Toast.makeText(
                                                            context,
                                                            "Minimal 1 shortcut harus dipilih",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    } else {
                                                        draftIds = draftIds.filterNot { it == item.id }
                                                    }
                                                } else {
                                                    onOpenMenu(item)
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            // Row 2 (3 slots + locked "Lainnya")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                previewSlots.drop(4).forEach { item ->
                                    PreviewSlotTile(
                                        item = item,
                                        isEditMode = isEditMode,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            if (item != null) {
                                                if (isEditMode) {
                                                    if (draftIds.size <= 1) {
                                                        Toast.makeText(
                                                            context,
                                                            "Minimal 1 shortcut harus dipilih",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    } else {
                                                        draftIds = draftIds.filterNot { it == item.id }
                                                    }
                                                } else {
                                                    onOpenMenu(item)
                                                }
                                            }
                                        }
                                    )
                                }

                                // Locked 8th slot ("Lainnya")
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    IosSquircleIcon(
                                        brush = Brush.linearGradient(
                                            listOf(Color(0xFFEDE9FE), Color(0xFFDDD6FE))
                                        ),
                                        icon = Icons.Rounded.GridView,
                                        contentDescription = "Lainnya",
                                        iconTint = Color(0xFF6D28D9),
                                        size = 46.dp,
                                        cornerRadius = 15.dp,
                                        iconSize = 22.dp
                                    )
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = "Lainnya",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }

                            Text(
                                text = "Slot ke-8 terkunci untuk tombol Lainnya • Ketuk Ubah untuk mengatur",
                                fontSize = 10.5.sp,
                                color = TextSecondary.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp)
                            )
                        }
                    }
                }

                // Categorized iOS Inset Grouped Sections
                MenuCategory.entries.forEach { category ->
                    val catItems = MenuCatalog.allMenus.filter { it.category == category }
                    if (catItems.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = category.title.uppercase(),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "${catItems.size} menu",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextSecondary.copy(alpha = 0.75f)
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(
                                        elevation = 2.dp,
                                        shape = RoundedCornerShape(24.dp),
                                        ambientColor = Color.Black.copy(alpha = 0.04f),
                                        spotColor = Color.Black.copy(alpha = 0.04f)
                                    )
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Color.White)
                                    .border(1.dp, IosHairline, RoundedCornerShape(24.dp))
                                    .padding(horizontal = 12.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                catItems.chunked(4).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        rowItems.forEach { item ->
                                            val isChecked = item.id in draftIds
                                            CatalogMenuTile(
                                                item = item,
                                                isEditMode = isEditMode,
                                                isChecked = isChecked,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    if (isEditMode) {
                                                        toggleDraftItem(item)
                                                    } else {
                                                        onOpenMenu(item)
                                                    }
                                                }
                                            )
                                        }
                                        repeat(4 - rowItems.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        // Frosted iOS Save Bar when in Edit Mode
        AnimatedVisibility(
            visible = isEditMode,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.96f))
            ) {
                HorizontalDivider(thickness = 0.8.dp, color = IosHairline)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            onShortcutsSaved(draftIds)
                            isEditMode = false
                            Toast.makeText(
                                context,
                                "Shortcut Beranda diperbarui",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Simpan Shortcut (${draftIds.size}/${MenuCatalog.MAX_HOME_SHORTCUTS})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IosSquircleIcon(
    brush: Brush,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    iconTint: Color = Color.White,
    size: Dp = 48.dp,
    cornerRadius: Dp = 15.dp,
    iconSize: Dp = 24.dp,
    isHighlighted: Boolean = false
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = Modifier
            .size(size)
            .shadow(
                elevation = 4.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.12f),
                spotColor = Color.Black.copy(alpha = 0.12f)
            )
            .clip(shape)
            .background(brush)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.22f),
                        Color.Transparent
                    )
                )
            )
            .border(
                width = if (isHighlighted) 2.dp else 0.8.dp,
                color = if (isHighlighted) EmeraldDeep else Color.White.copy(alpha = 0.35f),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun SearchResultRow(
    item: DkmMenuItem,
    isEditMode: Boolean,
    isChecked: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IosSquircleIcon(
            brush = item.bgBrush,
            icon = item.icon,
            contentDescription = item.fullTitle,
            size = 42.dp,
            cornerRadius = 13.dp,
            iconSize = 21.dp,
            isHighlighted = isEditMode && isChecked
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.fullTitle,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = item.category.title,
                fontSize = 11.5.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (isEditMode) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (isChecked) EmeraldDeep else Color.Transparent)
                    .border(
                        width = 1.6.dp,
                        color = if (isChecked) EmeraldDeep else TextSecondary.copy(alpha = 0.45f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isChecked) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Dipilih",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        } else {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = TextSecondary.copy(alpha = 0.55f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun PreviewSlotTile(
    item: DkmMenuItem?,
    isEditMode: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = item != null, onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (item != null) {
            Box(contentAlignment = Alignment.TopEnd) {
                IosSquircleIcon(
                    brush = item.bgBrush,
                    icon = item.icon,
                    contentDescription = item.fullTitle,
                    size = 46.dp,
                    cornerRadius = 15.dp,
                    iconSize = 22.dp
                )
                if (isEditMode) {
                    Box(
                        modifier = Modifier
                            .offset(x = 4.dp, y = (-4).dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Hapus",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = item.gridLabel.replace("\n", " "),
                fontSize = 10.5.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(IosGroupedBg)
                    .border(1.dp, IosHairline, RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Kosong",
                    tint = TextSecondary.copy(alpha = 0.45f),
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "Kosong",
                fontSize = 10.sp,
                color = TextSecondary.copy(alpha = 0.55f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CatalogMenuTile(
    item: DkmMenuItem,
    isEditMode: Boolean,
    isChecked: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tileScale by animateFloatAsState(
        targetValue = if (isEditMode && isChecked) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
        label = "menuTileScale"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.TopEnd,
            modifier = Modifier.graphicsLayer(
                scaleX = tileScale,
                scaleY = tileScale
            )
        ) {
            IosSquircleIcon(
                brush = item.bgBrush,
                icon = item.icon,
                contentDescription = item.fullTitle,
                size = 48.dp,
                cornerRadius = 15.dp,
                iconSize = 24.dp,
                isHighlighted = isEditMode && isChecked
            )

            if (isEditMode) {
                Box(
                    modifier = Modifier
                        .offset(x = 5.dp, y = (-5).dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (isChecked) EmeraldDeep else Color.White)
                        .border(
                            1.5.dp,
                            if (isChecked) Color.White else TextSecondary.copy(alpha = 0.45f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isChecked) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Dipilih",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = item.gridLabel,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
