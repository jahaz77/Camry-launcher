package com.camry.launcher

import android.content.Context
import android.location.Location
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.SystemClock
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Límite de velocidad de la calle por la que vas (de OpenStreetMap, servicio Overpass) y alerta si lo rebasas.
 * En Monterrey no todas las calles lo tienen capturado: si no se sabe, no se muestra nada.
 */
object SpeedLimit {
    @Volatile var limit: Int? = null; private set
    @Volatile var road: String? = null; private set
    private var lastQueryAt = 0L
    private var lastQueryLoc: Location? = null
    @Volatile private var busy = false
    private var overSince = 0L
    private var lastBeep = 0L

    fun enabled(ctx: Context) = ThemeManager.prefs(ctx).getBoolean("speed_limit", true)
    fun alertOn(ctx: Context) = ThemeManager.prefs(ctx).getBoolean("speed_alert", true)
    /** Tolerancia sobre el límite antes de avisar (km/h). */
    fun margin(ctx: Context) = ThemeManager.prefs(ctx).getInt("speed_margin", 10)

    private val servers = listOf("https://overpass-api.de/api/interpreter", "https://overpass.kumi.systems/api/interpreter")

    /** Lo llama el GPS. [done] se llama en otro hilo cuando cambia el límite. */
    fun onLocation(ctx: Context, l: Location, kmh: Float, done: () -> Unit) {
        if (!enabled(ctx)) { limit = null; return }
        val now = SystemClock.elapsedRealtime()
        val prev = lastQueryLoc
        if (!busy && now - lastQueryAt > 15_000L && (prev == null || prev.distanceTo(l) > 80f)) {
            busy = true; lastQueryAt = now; lastQueryLoc = l
            Thread {
                val r = query(l.latitude, l.longitude)
                busy = false
                if (r != null || prev == null || prev.distanceTo(l) > 300f) {
                    limit = r?.first; road = r?.second
                    done()
                }
            }.start()
        }
        // alerta: rebasar el límite + margen por más de 4 s, como máximo un aviso por minuto
        val lim = limit
        if (lim != null && alertOn(ctx) && kmh > lim + margin(ctx)) {
            if (overSince == 0L) overSince = now
            if (now - overSince > 4000L && now - lastBeep > 60_000L) {
                lastBeep = now
                runCatching {
                    val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
                    tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 400)
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ tg.release() }, 800)
                }
                EventLog.add(ctx, "Alerta de velocidad: ${kmh.toInt()} km/h en zona de $lim")
            }
        } else overSince = 0L
    }

    private fun query(lat: Double, lon: Double): Pair<Int, String?>? {
        val q = "[out:json][timeout:8];way(around:25,$lat,$lon)[highway][maxspeed];out tags 3;"
        for (s in servers) {
            val r = runCatching {
                val c = URL("$s?data=" + Uri.encode(q)).openConnection() as HttpURLConnection
                c.connectTimeout = 7000; c.readTimeout = 9000
                c.setRequestProperty("User-Agent", Commute.UA)
                val txt = c.inputStream.bufferedReader().use { it.readText() }; c.disconnect()
                val els = JSONObject(txt).getJSONArray("elements")
                if (els.length() == 0) return null
                val tags = els.getJSONObject(0).getJSONObject("tags")
                val ms = tags.optString("maxspeed")
                val v = Regex("(\\d+)").find(ms)?.value?.toIntOrNull() ?: return null
                val kmh = if (ms.contains("mph")) (v * 1.609).toInt() else v
                kmh to tags.optString("name").ifBlank { null }
            }
            if (r.isSuccess) return r.getOrNull()
        }
        return null
    }
}
