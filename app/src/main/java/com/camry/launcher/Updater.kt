package com.camry.launcher

import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.os.SystemClock
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Actualizaciones desde tu GitHub (jahaz77/Camry-launcher): revisa si hay versión nueva, la descarga
 * y le pide a Android instalarla. Android solo acepta la actualización si viene firmada con tu misma llave.
 */
object Updater {
    private const val API = "https://api.github.com/repos/jahaz77/Camry-launcher/releases/latest"
    private const val ACTION = "com.camry.launcher.INSTALL_RESULT"
    data class Release(val number: Int, val url: String, val notes: String)

    private var lastCheck = 0L

    fun current(ctx: Context): Int = runCatching {
        @Suppress("DEPRECATION") ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionCode
    }.getOrDefault(0)

    /** Revisa en otro hilo; [found] solo si hay versión más nueva. */
    fun check(ctx: Context, force: Boolean = false, found: (Release?) -> Unit) {
        val now = SystemClock.elapsedRealtime()
        if (!force && lastCheck != 0L && now - lastCheck < 6 * 3_600_000L) return
        lastCheck = now
        Thread {
            val r = runCatching {
                val c = URL(API).openConnection() as HttpURLConnection
                c.connectTimeout = 8000; c.readTimeout = 10_000
                c.setRequestProperty("Accept", "application/vnd.github+json")
                c.setRequestProperty("User-Agent", Commute.UA)
                val o = JSONObject(c.inputStream.bufferedReader().use { it.readText() }); c.disconnect()
                val n = o.getString("tag_name").trimStart('v', 'V').toInt()
                val assets = o.getJSONArray("assets")
                val url = (0 until assets.length()).map { assets.getJSONObject(it) }
                    .firstOrNull { it.getString("name").endsWith(".apk") }?.getString("browser_download_url") ?: return@runCatching null
                Release(n, url, o.optString("body"))
            }.getOrNull()
            found(r?.takeIf { it.number > current(ctx) })
        }.start()
    }

    /** Descarga e instala (Android muestra su confirmación). */
    fun install(act: Activity, r: Release, status: (String) -> Unit) {
        Thread {
            try {
                status("Descargando v${r.number}…")
                var u = URL(r.url)
                var c: HttpURLConnection
                var hops = 0
                while (true) {   // GitHub redirige a otro dominio
                    c = u.openConnection() as HttpURLConnection
                    c.instanceFollowRedirects = false
                    c.connectTimeout = 10_000; c.readTimeout = 30_000
                    c.setRequestProperty("User-Agent", Commute.UA)
                    val code = c.responseCode
                    if (code in 300..399 && hops++ < 5) { u = URL(u, c.getHeaderField("Location")); c.disconnect(); continue }
                    if (code != 200) throw IllegalStateException("HTTP $code")
                    break
                }
                val pi = act.packageManager.packageInstaller
                val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
                val id = pi.createSession(params)
                pi.openSession(id).use { s ->
                    s.openWrite("CamryLauncher.apk", 0, -1).use { out -> c.inputStream.use { it.copyTo(out) }; s.fsync(out) }
                    c.disconnect()
                    act.applicationContext.registerReceiver(object : BroadcastReceiver() {
                        override fun onReceive(ctx: Context, i: Intent) {
                            when (i.getIntExtra(PackageInstaller.EXTRA_STATUS, -99)) {
                                PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                                    @Suppress("DEPRECATION") val confirm = i.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
                                    confirm?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)?.let { runCatching { ctx.startActivity(it) } }
                                }
                                PackageInstaller.STATUS_SUCCESS -> status("Actualizado")
                                else -> status("No se instaló: " + (i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE) ?: "?"))
                            }
                        }
                    }, IntentFilter(ACTION))
                    val pending = PendingIntent.getBroadcast(act, id, Intent(ACTION).setPackage(act.packageName), PendingIntent.FLAG_UPDATE_CURRENT)
                    status("Instalando…")
                    s.commit(pending.intentSender)
                }
            } catch (e: Throwable) {
                status("No pude actualizar: ${e.message ?: e.javaClass.simpleName}. Si Android lo pide, permite \"Instalar apps desconocidas\" para Camry Launcher.")
            }
        }.start()
    }
}
