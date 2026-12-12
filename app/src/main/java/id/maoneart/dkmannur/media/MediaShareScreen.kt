package id.maoneart.dkmannur.media

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import id.maoneart.dkmannur.R
import id.maoneart.dkmannur.ui.theme.*
import java.io.File
import java.io.FileOutputStream

data class MediaShareItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val drawableRes: Int
)

private val mediaShareItems = listOf(
    MediaShareItem(
        id = "ms_1",
        title = "Sifat Syukur",
        subtitle = "Al Habib Hasan bin Abdullah Asy Syathiri",
        drawableRes = R.drawable.media_share_1
    ),
    MediaShareItem(
        id = "ms_2",
        title = "Pahala Jariyah",
        subtitle = "HR. Muslim — DKM An-Nur",
        drawableRes = R.drawable.media_share_2
    ),
    MediaShareItem(
        id = "ms_3",
        title = "Rezeki Tak Tertukar",
        subtitle = "Tidak akan mungkin tertukar apa yang telah Allah takar",
        drawableRes = R.drawable.media_share_3
    ),
    MediaShareItem(
        id = "ms_4",
        title = "Untaian Mutiara",
        subtitle = "Bentuk cinta yang sesungguhnya — Khidmatul Islam",
        drawableRes = R.drawable.media_share_4
    )
)

@Composable
fun MediaShareScreen(onBackToHome: () -> Unit) {
    val context = LocalContext.current
    var selectedItem by remember { mutableStateOf<MediaShareItem?>(null) }

    BackHandler {
        if (selectedItem != null) {
            selectedItem = null
        } else {
            onBackToHome()
        }
    }

    val active = selectedItem
    if (active != null) {
        MediaZoomShareView(
            item = active,
            onShareTo = { targetPkg, appLabel ->
                shareDrawableImage(context, active, targetPkg, appLabel)
            },
            onBack = { selectedItem = null }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintBackground)
            .navigationBarsPadding()
    ) {
        // Header
        Surface(
            color = Color(0xFF0B856A),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackToHome) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Media Share Dakwah",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Ketuk gambar untuk zoom & bagikan ke WA, IG, FB",
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(mediaShareItems, key = { it.id }) { item ->
                Surface(
                    onClick = { selectedItem = item },
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .background(Color(0xFFF3F6F4))
                        ) {
                            Image(
                                painter = painterResource(id = item.drawableRes),
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.48f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ZoomIn,
                                    contentDescription = "Zoom",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = item.title,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.subtitle,
                                fontSize = 11.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaZoomShareView(
    item: MediaShareItem,
    onShareTo: (String?, String) -> Unit,
    onBack: () -> Unit
) {
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1412))
            .navigationBarsPadding()
    ) {
        // Top Overlay Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Color.White
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Cubit atau ketuk 2x untuk zoom",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }
            if (scale > 1.05f) {
                TextButton(onClick = {
                    scale = 1f
                    offset = Offset.Zero
                }) {
                    Text("Reset", color = GoldAccent, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Zoomable Fullscreen Image
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val newScale = (scale * zoom).coerceIn(1f, 4f)
                        scale = newScale
                        offset = if (newScale > 1f) {
                            Offset(
                                x = (offset.x + pan.x).coerceIn(-500f, 500f),
                                y = (offset.y + pan.y).coerceIn(-650f, 650f)
                            )
                        } else {
                            Offset.Zero
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            if (scale > 1.1f) {
                                scale = 1f
                                offset = Offset.Zero
                            } else {
                                scale = 2.2f
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = item.drawableRes),
                contentDescription = item.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
            )
        }

        // Bottom Direct Share Bar (WA Status, Instagram, Facebook, Lainnya)
        Surface(
            color = Color(0xFF17211E),
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "Bagikan Langsung Ke:",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ShareLogoButton(
                        label = "Status WA",
                        onClick = { onShareTo("com.whatsapp", "WhatsApp") },
                        modifier = Modifier.weight(1f),
                        logoContent = { WhatsAppLogoIcon() }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ShareLogoButton(
                        label = "Instagram",
                        onClick = { onShareTo("com.instagram.android", "Instagram") },
                        modifier = Modifier.weight(1f),
                        logoContent = { InstagramLogoIcon() }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ShareLogoButton(
                        label = "Facebook",
                        onClick = { onShareTo("com.facebook.katana", "Facebook") },
                        modifier = Modifier.weight(1f),
                        logoContent = { FacebookLogoIcon() }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ShareLogoButton(
                        label = "Lainnya",
                        onClick = { onShareTo(null, "Aplikasi Lain") },
                        modifier = Modifier.weight(1f),
                        logoContent = {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0B856A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Lainnya",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShareLogoButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    logoContent: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        logoContent()
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

@Composable
private fun WhatsAppLogoIcon() {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(Color(0xFF25D366)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(28.dp)) {
            val w = size.width
            val h = size.height
            // White speech bubble outline
            drawCircle(
                color = Color.White,
                radius = w * 0.42f,
                center = Offset(w * 0.52f, h * 0.48f),
                style = Stroke(width = 2.3.dp.toPx())
            )
            // Tail at bottom-left
            val tail = Path().apply {
                moveTo(w * 0.22f, h * 0.72f)
                lineTo(w * 0.12f, h * 0.90f)
                lineTo(w * 0.34f, h * 0.82f)
                close()
            }
            drawPath(tail, color = Color.White)
            // Phone receiver inside
            drawArc(
                color = Color.White,
                startAngle = 30f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(w * 0.34f, h * 0.30f),
                size = Size(w * 0.36f, h * 0.36f),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun InstagramLogoIcon() {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFFF58529),
                        Color(0xFFDD2A7B),
                        Color(0xFF8134AF),
                        Color(0xFF515BD4)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(26.dp)) {
            val w = size.width
            val h = size.height
            // Outer rounded square
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.08f, h * 0.08f),
                size = Size(w * 0.84f, h * 0.84f),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                style = Stroke(width = 2.2.dp.toPx())
            )
            // Inner camera lens circle
            drawCircle(
                color = Color.White,
                radius = w * 0.21f,
                center = Offset(w * 0.5f, h * 0.5f),
                style = Stroke(width = 2.2.dp.toPx())
            )
            // Top-right flash dot
            drawCircle(
                color = Color.White,
                radius = 1.8.dp.toPx(),
                center = Offset(w * 0.74f, h * 0.26f)
            )
        }
    }
}

@Composable
private fun FacebookLogoIcon() {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(Color(0xFF1877F2)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "f",
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
    }
}

private fun shareDrawableImage(
    context: Context,
    item: MediaShareItem,
    targetPackage: String?,
    appLabel: String
) {
    try {
        val dir = File(context.cacheDir, "shared_images").apply { mkdirs() }
        val file = File(dir, "${item.id}.jpg")
        val bmp = BitmapFactory.decodeResource(context.resources, item.drawableRes)
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
        }
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val caption = "${item.title} — ${item.subtitle}\nDKM Masjid An-Nur PT. Indonesia Chemi-Con"

        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        if (targetPackage != null) {
            val targeted = Intent(baseIntent).apply { setPackage(targetPackage) }
            try {
                context.startActivity(targeted)
                return
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    "$appLabel tidak ditemukan, membuka pilihan bagikan...",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        context.startActivity(Intent.createChooser(baseIntent, "Bagikan Poster Dakwah"))
    } catch (e: Exception) {
        Toast.makeText(context, "Gagal membagikan gambar", Toast.LENGTH_SHORT).show()
    }
}
