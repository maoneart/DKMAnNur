package id.maoneart.dkmannur.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmeraldDeep = Color(0xFF0B6E4F)
val EmeraldPrimary = Color(0xFF10966B)
val EmeraldSoft = Color(0xFFE6F5EE)
val MintBackground = Color(0xFFF3FAF7)
val GoldAccent = Color(0xFFF5C518)
val TextPrimary = Color(0xFF102A21)
val TextSecondary = Color(0xFF536B62)
val CardWhite = Color(0xFFFFFFFF)
val DividerLight = Color(0xFFE4EEE9)

private val LightColors = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    secondary = EmeraldPrimary,
    onSecondary = Color.White,
    background = MintBackground,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
)

@Composable
fun DKMAnNurTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
