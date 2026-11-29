package com.example.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CrucibleVisualAura
import com.example.model.DynamicAchievement
import com.example.model.ScaleTier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.aetherDossierDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "aether_dossier_prefs"
)

data class PersistedDossierState(
    val dynamicAchievements: List<DynamicAchievement> = emptyList(),
    val selectedAura: CrucibleVisualAura = CrucibleVisualAura.STANDARD,
    val seenUnlockIds: Set<String> = emptySet(),
    val highestSeenClearanceLevel: Int = 1
)

class DossierProgressStore(context: Context) {
    private val appContext = context.applicationContext

    private fun dynamicKey(uid: String) = stringPreferencesKey("dyn_ach_${uid.take(40)}")
    private fun auraKey(uid: String) = stringPreferencesKey("aura_${uid.take(40)}")
    private fun seenKey(uid: String) = stringPreferencesKey("seen_unlocks_${uid.take(40)}")
    private fun levelKey(uid: String) = intPreferencesKey("seen_level_${uid.take(40)}")

    fun observeDossierState(userId: String): Flow<PersistedDossierState> {
        return appContext.aetherDossierDataStore.data.map { prefs ->
            val dynJson = prefs[dynamicKey(userId)].orEmpty()
            val auraRaw = prefs[auraKey(userId)]
            val seenRaw = prefs[seenKey(userId)].orEmpty()
            val seenLevel = prefs[levelKey(userId)] ?: 1

            PersistedDossierState(
                dynamicAchievements = decodeDynamicAchievements(dynJson),
                selectedAura = CrucibleVisualAura.fromId(auraRaw),
                seenUnlockIds = seenRaw.split('|').filter { it.isNotBlank() }.toSet(),
                highestSeenClearanceLevel = seenLevel.coerceAtLeast(1)
            )
        }
    }

    suspend fun appendDynamicAchievement(userId: String, achievement: DynamicAchievement) {
        appContext.aetherDossierDataStore.edit { prefs ->
            val key = dynamicKey(userId)
            val existing = decodeDynamicAchievements(prefs[key].orEmpty())
            if (existing.none { it.id == achievement.id || it.title.equals(achievement.title, ignoreCase = true) }) {
                val updated = (listOf(achievement) + existing).take(18)
                prefs[key] = encodeDynamicAchievements(updated)
            }
        }
    }

    suspend fun saveSelectedAura(userId: String, aura: CrucibleVisualAura) {
        appContext.aetherDossierDataStore.edit { prefs ->
            prefs[auraKey(userId)] = aura.id
        }
    }

    suspend fun recordSeenProgress(userId: String, unlockIds: Set<String>, highestClearanceLevel: Int) {
        appContext.aetherDossierDataStore.edit { prefs ->
            val currentSeen = prefs[seenKey(userId)].orEmpty().split('|').filter { it.isNotBlank() }.toSet()
            val merged = (currentSeen + unlockIds).take(120)
            prefs[seenKey(userId)] = merged.joinToString("|")
            val prevLevel = prefs[levelKey(userId)] ?: 1
            if (highestClearanceLevel > prevLevel) {
                prefs[levelKey(userId)] = highestClearanceLevel
            }
        }
    }

    private fun encodeDynamicAchievements(list: List<DynamicAchievement>): String {
        val arr = JSONArray()
        list.forEach { ach ->
            arr.put(
                JSONObject().apply {
                    put("id", ach.id)
                    put("title", ach.title)
                    put("description", ach.description)
                    put("emoji", ach.emoji)
                    put("category", ach.category)
                    put("isAnomaly", ach.isAnomaly)
                    put("relicName", ach.relicName)
                    put("relicSymbol", ach.relicSymbol)
                    put("relicEmoji", ach.relicEmoji)
                    put("relicScaleTier", ach.relicScaleTier.id)
                    put("relicLore", ach.relicLore)
                    put("triggerElementName", ach.triggerElementName)
                    put("triggerComboKey", ach.triggerComboKey)
                    put("createdAtEpochMs", ach.createdAtEpochMs)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeDynamicAchievements(raw: String): List<DynamicAchievement> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    val title = obj.optString("title").trim()
                    if (id.isBlank() || title.isBlank()) continue
                    add(
                        DynamicAchievement(
                            id = id,
                            title = title,
                            description = obj.optString("description", "Emergent Bureau discovery milestone."),
                            emoji = obj.optString("emoji", "🎖️"),
                            category = obj.optString("category", "Dynamic AI"),
                            isAnomaly = obj.optBoolean("isAnomaly", false),
                            relicName = obj.optString("relicName", "Field Resonance Core"),
                            relicSymbol = obj.optString("relicSymbol", "Φ"),
                            relicEmoji = obj.optString("relicEmoji", "💠"),
                            relicScaleTier = ScaleTier.fromId(obj.optString("relicScaleTier", ScaleTier.MATERIAL.id)),
                            relicLore = obj.optString("relicLore", "Synthesized field relic ready for the Engineering Workbench."),
                            triggerElementName = obj.optString("triggerElementName", ""),
                            triggerComboKey = obj.optString("triggerComboKey", ""),
                            createdAtEpochMs = obj.optLong("createdAtEpochMs", 0L)
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w("DossierStore", "Failed to decode dynamic achievements", e)
            emptyList()
        }
    }
}
