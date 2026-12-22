package com.orbitsync.music

import android.app.Application
import android.content.Context
import android.telephony.TelephonyManager
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.orbitsync.music.data.Ipv4FirstDns
import com.orbitsync.music.data.NewPipeClient
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import java.io.File
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class OrbitsyncApplication : Application(), ImageLoaderFactory {
    override fun onCreate() {
        System.setProperty("java.net.preferIPv4Stack", "true")
        super.onCreate()
        NewPipeClient.setRegion(detectCountryCode())
    }

    private fun detectCountryCode(): String {
        val tm = runCatching { getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager }.getOrNull()
        val networkIso = tm?.networkCountryIso?.trim()?.uppercase(Locale.US)
        if (!networkIso.isNullOrBlank() && networkIso.length == 2) return networkIso
        val simIso = tm?.simCountryIso?.trim()?.uppercase(Locale.US)
        if (!simIso.isNullOrBlank() && simIso.length == 2) return simIso

        val tzCountry = TIMEZONE_COUNTRY_MAP[TimeZone.getDefault().id]
        if (!tzCountry.isNullOrBlank()) return tzCountry

        val localeCountry = Locale.getDefault().country.trim().uppercase(Locale.US)
        if (localeCountry.length == 2) return localeCountry
        return "US"
    }

    override fun newImageLoader(): ImageLoader {
        val okHttp = OkHttpClient.Builder()
            .dns(Ipv4FirstDns)
            .connectionPool(ConnectionPool(12, 5, TimeUnit.MINUTES))
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(okHttp)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(cacheDir, "image_cache"))
                    .maxSizeBytes(80L * 1024L * 1024L)
                    .build()
            }
            .respectCacheHeaders(false)
            .crossfade(120)
            .build()
    }

    private companion object {
        val TIMEZONE_COUNTRY_MAP = mapOf(
            "Asia/Manila" to "PH",
            "Asia/Tokyo" to "JP",
            "Asia/Seoul" to "KR",
            "Asia/Jakarta" to "ID",
            "Asia/Makassar" to "ID",
            "Asia/Jayapura" to "ID",
            "Asia/Singapore" to "SG",
            "Asia/Kuala_Lumpur" to "MY",
            "Asia/Bangkok" to "TH",
            "Asia/Ho_Chi_Minh" to "VN",
            "Asia/Saigon" to "VN",
            "Asia/Kolkata" to "IN",
            "Asia/Calcutta" to "IN",
            "Asia/Taipei" to "TW",
            "Asia/Hong_Kong" to "HK",
            "Australia/Sydney" to "AU",
            "Australia/Melbourne" to "AU",
            "Europe/London" to "GB",
            "Europe/Paris" to "FR",
            "Europe/Berlin" to "DE",
            "Europe/Madrid" to "ES",
            "Europe/Rome" to "IT",
            "America/Sao_Paulo" to "BR",
            "America/Mexico_City" to "MX",
            "America/Toronto" to "CA",
            "America/Vancouver" to "CA",
            "America/New_York" to "US",
            "America/Los_Angeles" to "US",
            "America/Chicago" to "US",
        )
    }
}
