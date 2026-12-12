package id.maoneart.dkmannur.prayer

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

object PrayerLocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): SavedLocation? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val bestLast = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).mapNotNull { provider ->
            try {
                if (lm.isProviderEnabled(provider)) lm.getLastKnownLocation(provider) else null
            } catch (_: Exception) {
                null
            }
        }.maxByOrNull { it.time }

        // Try fresh fix up to 5 seconds if last known is old or null
        val fresh: Location? = withTimeoutOrNull(5000L) {
            suspendCancellableCoroutine { cont ->
                val provider = when {
                    lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                    lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                    else -> null
                }
                if (provider == null) {
                    if (cont.isActive) cont.resume(bestLast)
                    return@suspendCancellableCoroutine
                }

                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        lm.removeUpdates(this)
                        if (cont.isActive) cont.resume(location)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                }

                try {
                    lm.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                    cont.invokeOnCancellation {
                        try {
                            lm.removeUpdates(listener)
                        } catch (_: Exception) {
                        }
                    }
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(bestLast)
                }
            }
        }

        val finalLoc = fresh ?: bestLast ?: return null
        val name = resolvePlaceName(context, finalLoc.latitude, finalLoc.longitude)
        PrayerPreferences.saveLocation(context, finalLoc.latitude, finalLoc.longitude, name)
        return SavedLocation(finalLoc.latitude, finalLoc.longitude, name)
    }

    @Suppress("DEPRECATION")
    private suspend fun resolvePlaceName(context: Context, lat: Double, lon: Double): String {
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale("id", "ID"))
                val list = geocoder.getFromLocation(lat, lon, 1)
                val addr = list?.firstOrNull()
                if (addr != null) {
                    val subLocality = addr.subLocality ?: addr.thoroughfare
                    val locality = addr.locality ?: addr.subAdminArea ?: addr.adminArea
                    when {
                        !subLocality.isNullOrBlank() && !locality.isNullOrBlank() -> "$subLocality, $locality"
                        !locality.isNullOrBlank() -> locality
                        !addr.adminArea.isNullOrBlank() -> addr.adminArea
                        else -> String.format(Locale.US, "%.4f, %.4f", lat, lon)
                    }
                } else {
                    String.format(Locale.US, "%.4f, %.4f", lat, lon)
                }
            } catch (_: Exception) {
                String.format(Locale.US, "%.4f, %.4f", lat, lon)
            }
        }
    }
}
