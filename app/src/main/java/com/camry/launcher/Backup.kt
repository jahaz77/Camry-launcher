package com.camry.launcher

import android.content.Context
import android.os.Environment
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Respaldo de todo (perfiles, lugares, mantenimiento, viajes, ajustes) en /sdcard/CamryLauncher/respaldo.json. */
object Backup {
    fun file(): File = File(Environment.getExternalStorageDirectory(), "CamryLauncher/respaldo.json")

    fun export(ctx: Context): String = runCatching {
        val o = JSONObject()
        for ((k, v) in ThemeManager.prefs(ctx).all) {
            val e = JSONObject()
            when (v) {
                is Boolean -> { e.put("t", "b"); e.put("v", v) }
                is Int -> { e.put("t", "i"); e.put("v", v) }
                is Long -> { e.put("t", "l"); e.put("v", v) }
                is Float -> { e.put("t", "f"); e.put("v", v.toDouble()) }
                is String -> { e.put("t", "s"); e.put("v", v) }
                is Set<*> -> { e.put("t", "set"); e.put("v", JSONArray(v.map { it.toString() })) }
                else -> continue
            }
            o.put(k, e)
        }
        val f = file(); f.parentFile?.mkdirs()
        f.writeText(JSONObject().put("app", "CamryLauncher").put("version", BuildConfigVersion.name(ctx)).put("fecha", System.currentTimeMillis()).put("datos", o).toString(1))
        "Respaldo guardado en ${f.absolutePath}"
    }.getOrElse { "No pude guardar el respaldo: ${it.message}" }

    fun import(ctx: Context): String = runCatching {
        val f = file()
        if (!f.exists()) return "No encontré ${f.absolutePath}"
        val d = JSONObject(f.readText()).getJSONObject("datos")
        val ed = ThemeManager.prefs(ctx).edit()
        for (k in d.keys()) {
            val e = d.getJSONObject(k)
            when (e.getString("t")) {
                "b" -> ed.putBoolean(k, e.getBoolean("v"))
                "i" -> ed.putInt(k, e.getInt("v"))
                "l" -> ed.putLong(k, e.getLong("v"))
                "f" -> ed.putFloat(k, e.getDouble("v").toFloat())
                "s" -> ed.putString(k, e.getString("v"))
                "set" -> { val a = e.getJSONArray("v"); ed.putStringSet(k, (0 until a.length()).map { a.getString(it) }.toSet()) }
            }
        }
        ed.commit()
        "Respaldo cargado (${d.length()} datos). Se va a reiniciar la pantalla."
    }.getOrElse { "No pude cargar el respaldo: ${it.message}" }
}
