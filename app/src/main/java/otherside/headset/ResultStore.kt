package otherside.headset

import android.content.SharedPreferences
import otherside.core.Ear
import otherside.core.HeadsetCsv
import otherside.core.HeadsetResult
import otherside.core.HearingSetup
import java.io.File

/** Every answer ever given, kept as CSV in the app's own storage. Nothing leaves the headset. */
class ResultStore(private val file: File) {
    @Synchronized
    fun load(): List<HeadsetResult> = if (file.exists()) HeadsetCsv.read(file.readText()) else emptyList()

    /** Adds results, writing to a side file first so a crash mid-write never loses what was there. */
    @Synchronized
    fun append(results: List<HeadsetResult>) {
        if (results.isEmpty()) return
        val all = load() + results
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(HeadsetCsv.write(all))
        if (!tmp.renameTo(file)) {
            file.writeText(tmp.readText())
            tmp.delete()
        }
    }

    @Synchronized
    fun clear() { file.delete() }

    fun csv(): String = HeadsetCsv.write(load())
}

/** A tiny key-value store, so the setup can be kept in SharedPreferences on the headset and in a map in tests. */
interface KeyValue {
    operator fun get(key: String): String?
    operator fun set(key: String, value: String)
}

class PrefsKeyValue(private val prefs: SharedPreferences) : KeyValue {
    override fun get(key: String): String? = prefs.getString(key, null)
    override fun set(key: String, value: String) { prefs.edit().putString(key, value).apply() }
}

/** Which ear the person cannot hear with, and whether they are simulating it. */
class SetupStore(private val kv: KeyValue) {
    fun load(): HearingSetup? {
        val ear = kv[KEY_EAR] ?: return null
        return runCatching { HearingSetup(Ear.valueOf(ear), kv[KEY_SIM] != "0") }.getOrNull()
    }

    fun save(s: HearingSetup) {
        kv[KEY_EAR] = s.deafEar.name
        kv[KEY_SIM] = if (s.simulate) "1" else "0"
    }

    private companion object {
        const val KEY_EAR = "deaf_ear"
        const val KEY_SIM = "simulate"
    }
}
