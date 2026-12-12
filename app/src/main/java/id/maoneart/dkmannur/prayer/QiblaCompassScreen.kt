package id.maoneart.dkmannur.prayer

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.maoneart.dkmannur.R
import id.maoneart.dkmannur.ui.theme.*
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaCompassScreen(
    location: SavedLocation,
    qiblaDegrees: Double,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showCalibrationInfo by remember { mutableStateOf(false) }
    var sensorAvailable by remember { mutableStateOf(true) }

    // Continuous unwrapped azimuth for smooth 360-degree rotation without jumping
    var continuousAzimuth by remember { mutableStateOf(0f) }
    var wasAligned by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotSensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accSensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotSensor == null && (accSensor == null || magSensor == null)) {
            sensorAvailable = false
        }

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMag = false
        val rotMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        fun updateAzimuth(rawDeg: Float) {
            val currentMod = ((continuousAzimuth % 360f) + 360f) % 360f
            var delta = rawDeg - currentMod
            if (delta > 180f) delta -= 360f
            if (delta < -180f) delta += 360f
            continuousAzimuth += delta * 0.25f
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        SensorManager.getOrientation(rotMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        updateAzimuth(deg)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                    }
                }
                if (rotSensor == null && hasGravity && hasMag) {
                    if (SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                        SensorManager.getOrientation(rotMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        updateAzimuth(deg)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (rotSensor != null) {
            sm.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accSensor?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magSensor?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }

        onDispose {
            sm.unregisterListener(listener)
        }
    }

    val animatedAzimuth by animateFloatAsState(
        targetValue = continuousAzimuth,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "azimuth"
    )

    val normAzimuth = ((animatedAzimuth % 360f) + 360f) % 360f
    val diffToQibla = abs(((qiblaDegrees.toFloat() - normAzimuth + 540f) % 360f) - 180f)
    val isAligned = sensorAvailable && diffToQibla <= 4.5f

    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    BackHandler { onBack() }

    Box(modifier = Modifier.fillMaxSize()) {
        // Responsive Masjid An-Nur background
        Image(
            painter = painterResource(id = R.drawable.bg_masjid_soft),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0E886D).copy(alpha = 0.78f),
                            Color(0xFF09755C).copy(alpha = 0.72f),
                            Color(0xFF065643).copy(alpha = 0.80f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Arah kiblat",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { showCalibrationInfo = true }) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Info Kalibrasi",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Location Pin + Name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFFFF5252),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = location.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Derajat Sudut Kiblat dari Utara",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.9f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = String.format(Locale.US, "%.2f°", qiblaDegrees),
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Spacer(modifier = Modifier.weight(0.5f))

            // Responsive Compass Dial
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(3f),
                contentAlignment = Alignment.Center
            ) {
                val dialSize = minOf(maxWidth * 0.80f, maxHeight * 0.90f, 295.dp)
                Box(
                    modifier = Modifier
                        .size(dialSize)
                        .shadow(20.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                // Rotating Compass Rose (ticks + U/T/S/B)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(-animatedAzimuth),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.minDimension / 2f

                        // Subtle center mandala ornament
                        for (i in 0 until 12) {
                            rotate(degrees = i * 30f, pivot = center) {
                                drawOval(
                                    color = Color(0xFFECEFF1),
                                    topLeft = Offset(center.x - 16.dp.toPx(), center.y - 68.dp.toPx()),
                                    size = Size(32.dp.toPx(), 68.dp.toPx()),
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                            }
                        }
                        drawCircle(
                            color = Color(0xFFE5ECE9),
                            radius = 34.dp.toPx(),
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Degree tick marks around outer edge
                        for (deg in 0 until 360 step 10) {
                            val rad = Math.toRadians(deg.toDouble() - 90.0)
                            val isMajor = deg % 30 == 0
                            val outerR = radius - 10.dp.toPx()
                            val innerR = outerR - (if (isMajor) 14.dp.toPx() else 8.dp.toPx())
                            drawLine(
                                color = if (isMajor) Color(0xFF1E293B) else Color(0xFFB0BEC5),
                                start = Offset(
                                    center.x + (innerR * cos(rad)).toFloat(),
                                    center.y + (innerR * sin(rad)).toFloat()
                                ),
                                end = Offset(
                                    center.x + (outerR * cos(rad)).toFloat(),
                                    center.y + (outerR * sin(rad)).toFloat()
                                ),
                                strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.8.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Cardinal direction letters U, T, S, B
                    Text(
                        text = "U",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldDeep,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 34.dp)
                    )
                    Text(
                        text = "S",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldDeep,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 34.dp)
                    )
                    Text(
                        text = "T",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldDeep,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 36.dp)
                    )
                    Text(
                        text = "B",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldDeep,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 36.dp)
                    )
                }

                // Qibla Needle + Kaaba Icon pointing to true Qibla direction
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(qiblaDegrees.toFloat() - animatedAzimuth),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f

                        // Red pointer toward Qibla (top)
                        val redPath = Path().apply {
                            moveTo(cx, cy - 82.dp.toPx())
                            lineTo(cx - 11.dp.toPx(), cy)
                            lineTo(cx + 11.dp.toPx(), cy)
                            close()
                        }
                        drawPath(redPath, color = Color(0xFFEA4335))

                        // White/Gray tail (bottom)
                        val tailPath = Path().apply {
                            moveTo(cx, cy + 82.dp.toPx())
                            lineTo(cx - 11.dp.toPx(), cy)
                            lineTo(cx + 11.dp.toPx(), cy)
                            close()
                        }
                        drawPath(tailPath, color = Color(0xFFE2E8F0))

                        // Center hub
                        drawCircle(color = Color(0xFFCBD5E1), radius = 11.dp.toPx(), center = Offset(cx, cy))
                        drawCircle(color = Color.White, radius = 6.dp.toPx(), center = Offset(cx, cy))
                    }

                    // Kaaba Badge at tip of red needle
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 34.dp)
                            .size(32.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Miniature Kaaba cube
                            drawRoundRect(
                                color = Color(0xFF1A1A1A),
                                topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                                size = Size(size.width - 4.dp.toPx(), size.height - 4.dp.toPx()),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            )
                            // Gold Kiswah band
                            drawRect(
                                color = Color(0xFFF5C518),
                                topLeft = Offset(2.dp.toPx(), 6.dp.toPx()),
                                size = Size(size.width - 4.dp.toPx(), 3.5.dp.toPx())
                            )
                        }
                    }
                }
            }
            }

            Spacer(modifier = Modifier.weight(0.5f))

            // Status / Guidance Pill (no camera button as requested)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isAligned) Color.White else Color.White.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isAligned) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldDeep,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Menghadap Arah Kiblat",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDeep
                        )
                    } else {
                        Text(
                            text = if (sensorAvailable) {
                                "Pegang ponsel mendatar & putar hingga Ka'bah mengarah ke atas"
                            } else {
                                "Sensor kompas tidak tersedia di perangkat ini"
                            },
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    if (showCalibrationInfo) {
        Dialog(
            onDismissRequest = { showCalibrationInfo = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { showCalibrationInfo = false }
                    )
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    shadowElevation = 16.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Kalibrasi Kompas",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Untuk akurasi maksimal, jauhkan ponsel dari benda logam atau magnet, lalu gerakkan ponsel membentuk angka 8 beberapa kali.",
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = { showCalibrationInfo = false },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text("Mengerti", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
