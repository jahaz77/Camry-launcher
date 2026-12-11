package com.camry.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.os.Parcel

/**
 * Estéreos Topway / "TW" (como tu TS18 con UIS8581A). El Bluetooth del celular va por un módulo aparte que
 * maneja la app de fábrica com.tw.bt, y Android no ve la música. Esa app solo cuenta qué suena si se le pregunta:
 *  - se le manda "com.unisound.intent.action.GET_ID3_INFO" y responde "com.unisound.intent.action.SEND_ID3_INFO"
 *    (musicTitle, musicArtist, musicProgress, musicDuration) y sigue avisando cada segundo;
 *  - al conectarse un celular avisa "com.android.bt.connected" (sin datos): hay que volver a preguntar.
 *  - los botones van por el servicio del equipo com.tw.service.xt (23 play/pausa, 24 anterior, 25 siguiente).
 * (Lo descubrió el proyecto StradaOS; aquí está escrito de nuevo para nuestro launcher.)
 */
object TwBt {
    const val PKG = "com.tw.bt"
    const val GET_ID3 = "com.unisound.intent.action.GET_ID3_INFO"
    const val SEND_ID3 = "com.unisound.intent.action.SEND_ID3_INFO"
    const val BT_CONNECTED = "com.android.bt.connected"
    private const val XT_PKG = "com.tw.service.xt"
    private const val XT_CLS = "com.tw.service.xt.CommandService"
    private const val XT_IFACE = "com.tw.service.xt.aidl.ITWCommandAidl"

    @Volatile var asked = 0; private set
    @Volatile var got = 0
    @Volatile var buttons = "sin conectar"; private set
    @Volatile private var binder: IBinder? = null
    @Volatile private var binding = false

    fun present(ctx: Context): Boolean = runCatching { ctx.packageManager.getPackageInfo(PKG, 0); true }.getOrDefault(false)

    /** Le pide a com.tw.bt la canción (y que siga avisando). */
    fun ask(ctx: Context) {
        if (!present(ctx)) return
        runCatching { ctx.sendBroadcast(Intent(GET_ID3).setPackage(PKG)); asked++ }
    }

    fun bind(ctx: Context) {
        if (binding || binder?.isBinderAlive == true || !present(ctx)) return
        binding = true
        runCatching {
            val i = Intent("com.tw.service.xt.CommandService.Bind").setClassName(XT_PKG, XT_CLS)
            if (!ctx.applicationContext.bindService(i, conn, Context.BIND_AUTO_CREATE)) { buttons = "no disponible"; binding = false }
        }.onFailure { buttons = "sin permiso"; binding = false }
    }

    private val conn = object : ServiceConnection {
        override fun onServiceConnected(n: ComponentName, s: IBinder) { binder = s; binding = false; buttons = "conectado" }
        override fun onServiceDisconnected(n: ComponentName) { binder = null; binding = false; buttons = "desconectado" }
    }

    /** which: 1 siguiente, -1 anterior, 0 play/pausa. false si no se pudo (entonces se usan las teclas de siempre). */
    fun command(ctx: Context, which: Int): Boolean {
        val b = binder
        if (b == null || !b.isBinderAlive) { binder = null; bind(ctx); return false }
        val d = Parcel.obtain(); val r = Parcel.obtain()
        return try {
            d.writeInterfaceToken(XT_IFACE)
            b.transact(if (which > 0) 25 else if (which < 0) 24 else 23, d, r, 0)
            r.readException()
            true
        } catch (e: Throwable) {
            buttons = "error ${e.javaClass.simpleName}"; false
        } finally { d.recycle(); r.recycle() }
    }

    fun report(ctx: Context): String =
        if (!present(ctx)) "Pantalla TW (com.tw.bt): no está instalada"
        else "Pantalla TW (com.tw.bt): pedidos $asked · respuestas $got · botones: $buttons"
}
