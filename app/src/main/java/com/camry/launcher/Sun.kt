package com.camry.launcher

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/** Amanecer y atardecer (fórmula de la NOAA) para cambiar el tema solo de día a noche. */
object Sun {
    private fun rad(d: Double) = Math.toRadians(d)
    private fun deg(r: Double) = Math.toDegrees(r)

    /** Minutos del día (hora local) del amanecer y del atardecer; null si no hay (polos). */
    fun times(lat: Double, lon: Double, cal: Calendar = Calendar.getInstance()): Pair<Double, Double>? {
        val n = cal.get(Calendar.DAY_OF_YEAR)
        val gamma = 2 * Math.PI / 365.0 * (n - 1)
        val eqTime = 229.18 * (0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma) - 0.014615 * cos(2 * gamma) - 0.040849 * sin(2 * gamma))
        val decl = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma) - 0.006758 * cos(2 * gamma) + 0.000907 * sin(2 * gamma) - 0.002697 * cos(3 * gamma) + 0.00148 * sin(3 * gamma)
        val x = cos(rad(90.833)) / (cos(rad(lat)) * cos(decl)) - tan(rad(lat)) * tan(decl)
        if (x < -1 || x > 1) return null
        val ha = deg(acos(x))
        val tzMin = TimeZone.getDefault().getOffset(cal.timeInMillis) / 60_000.0
        val rise = 720 - 4 * (lon + ha) - eqTime + tzMin
        val set = 720 - 4 * (lon - ha) - eqTime + tzMin
        return rise to set
    }

    fun isNight(lat: Double, lon: Double, cal: Calendar = Calendar.getInstance()): Boolean {
        val t = times(lat, lon, cal) ?: return false
        val m = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return m < t.first || m > t.second
    }

    fun fmt(min: Double): String = String.format("%d:%02d", (min / 60).toInt(), (min % 60).toInt())
}
