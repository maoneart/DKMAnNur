package id.maoneart.dkmannur.menu

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.maoneart.dkmannur.ui.theme.*

@Composable
fun AllMenusScreen(
    currentShortcutIds: List<String>,
    onShortcutsSaved: (List<String>) -> Unit,
    onOpenMenu: (DkmMenuItem) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var isEditMode by remember { mutableStateOf(false) }
    var draftIds by remember(currentShortcutIds) { mutableStateOf(currentShortcutIds) }

    BackHandler {
        if (isEditMode) {
            draftIds = currentShortcutIds
            isEditMode = false
        } else {
            onBack()
        }
    }

    val activePreviewIds = if (isEditMode) draftIds else currentShortcutIds

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintBackground)
            .navigationBarsPadding()
    ) {
        // Header
        Surface(
            color = Color.White,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        if (isEditMode) {
                            draftIds = currentShortcutIds
                            isEditMode = false
                        } else {
                            onBack()
                        }
                    },
                    shape = CircleShape,
                    color = EmeraldSoft,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = EmeraldDeep,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEditMode) "Atur Shortcut Beranda" else "Semua Layanan DKM",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isEditMode) {
                            "Centang hingga ${MenuCatalog.MAX_HOME_SHORTCUTS} menu untuk Beranda"
                        } else {
                            "Pilih layanan atau ubah shortcut Beranda"
                        },
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                }

                Surface(
                    onClick = {
                        if (isEditMode) {
                            draftIds = currentShortcutIds
                            isEditMode = false
                        } else {
                            draftIds = currentShortcutIds
                            isEditMode = true
                        }
                    },
                    shape = RoundedCornerShape(50),
                    color = if (isEditMode) Color(0xFFFEE2E2) else EmeraldSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isEditMode) Icons.Rounded.Close else Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = if (isEditMode) Color(0xFFDC2626) else EmeraldDeep,
                            modifier = Modifier.size(15.dp)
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
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Home Shortcuts Preview Card (ala Gojek Favorite Services)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isEditMode) 1.5.dp else 1.dp,
                        color = if (isEditMode) EmeraldPrimary else DividerLight,
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Shortcut di Beranda (${activePreviewIds.size}/${MenuCatalog.MAX_HOME_SHORTCUTS})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Slot ke-8 otomatis untuk tombol Lainnya",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        if (isEditMode) {
                            Text(
                                text = "Reset",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDeep,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(EmeraldSoft)
                                    .clickable {
                                        draftIds = MenuCatalog.defaultShortcutIds
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val previewSlots: List<DkmMenuItem?> =
                        (0 until MenuCatalog.MAX_HOME_SHORTCUTS).map { idx ->
                            activePreviewIds.getOrNull(idx)?.let { MenuCatalog.getById(it) }
                        }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // First row of 4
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
                                                draftIds = draftIds.filterNot { it == item.id }
                                            } else {
                                                onOpenMenu(item)
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        // Second row: 3 slots + locked "Lainnya"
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
                                                draftIds = draftIds.filterNot { it == item.id }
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
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(0xFFE2D9FB), Color(0xFFD2C4FA))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.GridView,
                                        contentDescription = "Lainnya",
                                        tint = Color(0xFF6B46E5),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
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
                    }
                }
            }

            // Categorized All Menus (Gojek-style sections)
            MenuCategory.entries.forEach { category ->
                val catItems = MenuCatalog.allMenus.filter { it.category == category }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = category.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            catItems.chunked(4).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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

        // Save Bar when in Edit / Checklist Mode
        AnimatedVisibility(visible = isEditMode) {
            Surface(
                color = Color.White,
                shadowElevation = 12.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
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
                            text = "Simpan Shortcut Beranda (${draftIds.size}/${MenuCatalog.MAX_HOME_SHORTCUTS})",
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
private fun PreviewSlotTile(
    item: DkmMenuItem?,
    isEditMode: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = item != null, onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (item != null) {
            Box(contentAlignment = Alignment.TopEnd) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(item.bgBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.fullTitle,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (isEditMode) {
                    Box(
                        modifier = Modifier
                            .offset(x = 4.dp, y = (-4).dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444)),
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
            Spacer(modifier = Modifier.height(4.dp))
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
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color(0xFFF3F6F4))
                    .border(1.dp, DividerLight, RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Kosong",
                    tint = TextSecondary.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Kosong",
                fontSize = 10.sp,
                color = TextSecondary.copy(alpha = 0.6f),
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
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(item.bgBrush)
                    .then(
                        if (isEditMode && isChecked) {
                            Modifier.border(2.dp, EmeraldDeep, RoundedCornerShape(14.dp))
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.fullTitle,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            if (isEditMode) {
                Box(
                    modifier = Modifier
                        .offset(x = 5.dp, y = (-5).dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (isChecked) EmeraldDeep else Color.White)
                        .border(
                            1.5.dp,
                            if (isChecked) Color.White else TextSecondary.copy(alpha = 0.5f),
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
