package de.clubhub.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class Server(val id: String, val name: String, val url: String, val internalUrl: String = "")

/** Speichert die vom Nutzer hinterlegten Server (JSON in SharedPreferences). */
object ServerStore {
    private const val PREFS = "clubhub"
    private const val KEY_SERVERS = "servers"
    private const val KEY_CURRENT = "current"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(ctx: Context): List<Server> {
        val raw = prefs(ctx).getString(KEY_SERVERS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                Server(o.getString("id"), o.getString("name"), o.getString("url"), o.optString("internal", ""))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun save(ctx: Context, list: List<Server>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("id", it.id).put("name", it.name).put("url", it.url).put("internal", it.internalUrl))
        }
        prefs(ctx).edit().putString(KEY_SERVERS, arr.toString()).apply()
    }

    fun current(ctx: Context): Server? {
        val list = load(ctx)
        val id = prefs(ctx).getString(KEY_CURRENT, null)
        return list.firstOrNull { it.id == id } ?: list.firstOrNull()
    }

    fun setCurrent(ctx: Context, id: String) {
        prefs(ctx).edit().putString(KEY_CURRENT, id).apply()
    }

    /** id == null legt einen neuen Server an; der erste angelegte wird automatisch ausgewaehlt. */
    fun upsert(ctx: Context, id: String?, name: String, url: String, internalUrl: String = "") {
        val list = load(ctx).toMutableList()
        if (id == null) {
            val s = Server(UUID.randomUUID().toString(), name, url, internalUrl)
            list.add(s)
            if (list.size == 1) setCurrent(ctx, s.id)
        } else {
            val i = list.indexOfFirst { it.id == id }
            if (i >= 0) list[i] = Server(id, name, url, internalUrl)
        }
        save(ctx, list)
    }

    fun delete(ctx: Context, id: String) {
        Snapshot.delete(ctx, id)
        save(ctx, load(ctx).filter { it.id != id })
    }

    fun notificationsEnabled(ctx: Context) = prefs(ctx).getBoolean("notify", true)

    fun setNotificationsEnabled(ctx: Context, on: Boolean) {
        prefs(ctx).edit().putBoolean("notify", on).apply()
    }

    /** Zufaellige, dauerhafte Geraete-ID (identifiziert die App-Installation gegenueber dem Server). */
    fun deviceId(ctx: Context): String {
        var id = prefs(ctx).getString("device", null)
        if (id == null) {
            id = UUID.randomUUID().toString()
            prefs(ctx).edit().putString("device", id).apply()
        }
        return id
    }

    /** Arbeitszeiten der Gruppen des Nutzers auf diesem Server als JSON [[start,end],...]; "[]" = keine Einschraenkung. */
    fun setWorkHours(ctx: Context, serverId: String, json: String) {
        prefs(ctx).edit().putString("hours_$serverId", json).apply()
    }

    fun workHours(ctx: Context, serverId: String): String? = prefs(ctx).getString("hours_$serverId", null)

    fun lastInboxId(ctx: Context, serverId: String) = prefs(ctx).getInt("inbox_$serverId", -1)

    fun setLastInboxId(ctx: Context, serverId: String, id: Int) {
        prefs(ctx).edit().putInt("inbox_$serverId", id).apply()
    }

    /** Interne Adresse: ohne Schema wird "http://" ergaenzt (im Firmennetz meist ohne Zertifikat); leer = keine. */
    fun normalizeInternalUrl(input: String): String {
        var u = input.trim()
        if (u.isEmpty()) return ""
        if (!u.contains("://")) u = "http://$u"
        return u.trimEnd('/')
    }

    /** Ergaenzt fehlendes Schema (https) und entfernt abschliessende Schraegstriche. */
    fun normalizeUrl(input: String): String {
        var u = input.trim()
        if (!u.contains("://")) u = "https://$u"
        return u.trimEnd('/')
    }
}
