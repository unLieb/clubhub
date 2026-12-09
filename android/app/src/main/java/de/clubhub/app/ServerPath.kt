package de.clubhub.app

import android.content.Context
import android.net.Uri
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Welche Adresse eines Servers gerade genutzt wird: die externe (immer vorhanden) oder - falls hinterlegt - die interne
 * Adresse im Firmennetz. Die interne wird nur als Rueckfall genommen, wenn die externe nicht erreichbar ist UND der
 * Standort nicht klar dagegen spricht (Arbeit gesetzt und woanders = kein Rueckfall; unbekannter Standort = erlaubt).
 */
object ServerPath {
    private val active = ConcurrentHashMap<String, String>()

    /** Die aktuell genutzte Basisadresse (ohne abschliessenden Schraegstrich). */
    fun base(server: Server): String = active[server.id] ?: server.url

    fun set(server: Server, base: String) {
        if (base == server.url) active.remove(server.id) else active[server.id] = base
    }

    fun isInternal(server: Server) = server.internalUrl.isNotEmpty() && base(server) == server.internalUrl

    /** Gehoert die Adresse zu diesem Server (extern oder intern)? Vergleich ueber Host und Port. */
    fun owns(server: Server, url: Uri): Boolean = listOf(server.url, server.internalUrl).any {
        if (it.isEmpty()) return@any false
        val b = Uri.parse(it)
        b.host != null && b.host.equals(url.host, ignoreCase = true) && (b.port == url.port || b.port == -1 || url.port == -1)
    }

    /** Blockierend: kommt unter dieser Adresse irgendeine HTTP-Antwort? Nur Verbindungsfehler/Zeitueberschreitung zaehlen als "nicht erreichbar". */
    fun reachable(base: String, timeoutMs: Int = 3000): Boolean = try {
        val conn = URL("$base/api/live-version").openConnection() as HttpURLConnection
        conn.connectTimeout = timeoutMs
        conn.readTimeout = timeoutMs
        conn.instanceFollowRedirects = false
        conn.setRequestProperty("User-Agent", AppInfo.userAgent())
        try {
            conn.responseCode
            true
        } finally {
            conn.disconnect()
        }
    } catch (e: Exception) {
        false
    }

    /**
     * Blockierend (nicht auf dem UI-Thread): waehlt die erreichbare Adresse. Externe und interne werden gleichzeitig
     * geprueft (hoechstens ca. 3,5 s); die externe hat Vorrang. Sind beide nicht erreichbar, bleibt es bei der externen
     * (die normale Fehleransicht erscheint).
     */
    fun resolve(ctx: Context, server: Server): String {
        if (server.internalUrl.isEmpty()) return server.url
        val allow = Places.allowInternalFallback(ctx)
        var extOk = false
        var intOk = false
        val extDone = CountDownLatch(1)
        val intDone = CountDownLatch(1)
        Thread { extOk = reachable(server.url); extDone.countDown() }.start()
        if (allow) Thread { intOk = reachable(server.internalUrl); intDone.countDown() }.start() else intDone.countDown()
        extDone.await(3500, TimeUnit.MILLISECONDS)
        if (extOk) return server.url
        intDone.await(1500, TimeUnit.MILLISECONDS)
        return if (allow && intOk) server.internalUrl else server.url
    }

    /** Blockierend: Rueckfall auf die interne Adresse nach einem Fehler der externen (z.B. mitten in der Sitzung). */
    fun tryInternal(ctx: Context, server: Server): Boolean {
        if (server.internalUrl.isEmpty() || isInternal(server)) return false
        if (!Places.allowInternalFallback(ctx)) return false
        if (!reachable(server.internalUrl)) return false
        set(server, server.internalUrl)
        return true
    }

    /** Fuer den Hintergrunddienst nach einem Fehler: zwischen extern und intern wechseln (intern nur, wenn der Standort es erlaubt). */
    fun toggle(ctx: Context, server: Server) {
        if (server.internalUrl.isEmpty()) return
        if (isInternal(server)) set(server, server.url)
        else if (Places.allowInternalFallback(ctx)) set(server, server.internalUrl)
    }
}
