package com.example.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CommissionedStarSystem
import com.example.model.CrucibleVisualAura
import com.example.model.DynamicAchievement
import com.example.model.PersistedIncidentState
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
    val highestSeenClearanceLevel: Int = 1,
    val starredSlugs: Set<String> = emptySet(),
    val commissionedSystems: List<CommissionedStarSystem> = emptyList(),
    val incidentStates: List<PersistedIncidentState> = emptyList(),
    val unlockedPacketChapters: Set<String> = emptySet(),
    val completedBounties: Set<String> = emptySet(),
    val quietIncidentsEnabled: Boolean = false,
    val audioHapticsEnabled: Boolean = true,
    val equippedRelicSlug: String? = null
)

class DossierProgressStore(context: Context) {
    private val appContext = context.applicationContext

    private fun dynamicKey(uid: String) = stringPreferencesKey("dyn_ach_${uid.take(40)}")
    private fun auraKey(uid: String) = stringPreferencesKey("aura_${uid.take(40)}")
    private fun seenKey(uid: String) = stringPreferencesKey("seen_unlocks_${uid.take(40)}")
    private fun levelKey(uid: String) = intPreferencesKey("seen_level_${uid.take(40)}")
    private fun starredKey(uid: String) = stringPreferencesKey("starred_${uid.take(40)}")
    private fun systemsKey(uid: String) = stringPreferencesKey("systems_${uid.take(40)}")
    private fun incidentsKey(uid: String) = stringPreferencesKey("incidents_${uid.take(40)}")
    private fun packetKey(uid: String) = stringPreferencesKey("packet_${uid.take(40)}")
    private fun bountiesKey(uid: String) = stringPreferencesKey("bounties_${uid.take(40)}")
    private fun quietIncidentsKey(uid: String) = booleanPreferencesKey("quiet_inc_${uid.take(40)}")
    private fun audioHapticsKey(uid: String) = booleanPreferencesKey("audio_hap_${uid.take(40)}")
    private fun relicKey(uid: String) = stringPreferencesKey("equipped_relic_${uid.take(40)}")

    fun observeDossierState(userId: String): Flow<PersistedDossierState> {
        return appContext.aetherDossierDataStore.data.map { prefs ->
            val dynJson = prefs[dynamicKey(userId)].orEmpty()
            val auraRaw = prefs[auraKey(userId)]
            val seenRaw = prefs[seenKey(userId)].orEmpty()
            val seenLevel = prefs[levelKey(userId)] ?: 1

            PersistedDossierState(
                dynamicAchievements = decodeDynamicAchievements(dynJson),
                selectedAura = CrucibleVisualAura.fromId(auraRaw),
                seenUnlockIds = decodePipeSet(seenRaw),
                highestSeenClearanceLevel = seenLevel.coerceAtLeast(1),
                starredSlugs = decodePipeSet(prefs[starredKey(userId)].orEmpty()),
                commissionedSystems = decodeCommissionedSystems(prefs[systemsKey(userId)].orEmpty()),
                incidentStates = decodeIncidentStates(prefs[incidentsKey(userId)].orEmpty()),
                unlockedPacketChapters = decodePipeSet(prefs[packetKey(userId)].orEmpty()),
                completedBounties = decodePipeSet(prefs[bountiesKey(userId)].orEmpty()),
                quietIncidentsEnabled = prefs[quietIncidentsKey(userId)] ?: false,
                audioHapticsEnabled = prefs[audioHapticsKey(userId)] ?: true,
                equippedRelicSlug = prefs[relicKey(userId)]?.takeIf { it.isNotBlank() }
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
            val currentSeen = decodePipeSet(prefs[seenKey(userId)].orEmpty())
            val merged = (currentSeen + unlockIds).take(120)
            prefs[seenKey(userId)] = merged.joinToString("|")
            val prevLevel = prefs[levelKey(userId)] ?: 1
            if (highestClearanceLevel > prevLevel) {
                prefs[levelKey(userId)] = highestClearanceLevel
            }
        }
    }

    suspend fun toggleStarredSlug(userId: String, slug: String): Boolean {
        var nowStarred = false
        appContext.aetherDossierDataStore.edit { prefs ->
            val current = decodePipeSet(prefs[starredKey(userId)].orEmpty()).toMutableSet()
            nowStarred = if (slug in current) {
                current.remove(slug)
                false
            } else {
                current.add(slug)
                true
            }
            prefs[starredKey(userId)] = current.joinToString("|")
        }
        return nowStarred
    }

    suspend fun saveCommissionedSystem(userId: String, system: CommissionedStarSystem) {
        appContext.aetherDossierDataStore.edit { prefs ->
            val key = systemsKey(userId)
            val existing = decodeCommissionedSystems(prefs[key].orEmpty())
            val updated = (listOf(system) + existing.filterNot { it.id == system.id }).take(24)
            prefs[key] = encodeCommissionedSystems(updated)
        }
    }

    suspend fun saveIncidentStates(userId: String, states: List<PersistedIncidentState>) {
        appContext.aetherDossierDataStore.edit { prefs ->
            prefs[incidentsKey(userId)] = encodeIncidentStates(states)
        }
    }

    suspend fun saveUnlockedPacketChapters(userId: String, chapterIds: Set<String>) {
        appContext.aetherDossierDataStore.edit { prefs ->
            val merged = decodePipeSet(prefs[packetKey(userId)].orEmpty()) + chapterIds
            prefs[packetKey(userId)] = merged.joinToString("|")
        }
    }

    suspend fun markBountyCompleted(userId: String, bountyId: String) {
        appContext.aetherDossierDataStore.edit { prefs ->
            val merged = decodePipeSet(prefs[bountiesKey(userId)].orEmpty()) + bountyId
            prefs[bountiesKey(userId)] = merged.joinToString("|")
        }
    }

    suspend fun setQuietIncidents(userId: String, enabled: Boolean) {
        appContext.aetherDossierDataStore.edit { prefs ->
            prefs[quietIncidentsKey(userId)] = enabled
        }
    }

    suspend fun setAudioHapticsEnabled(userId: String, enabled: Boolean) {
        appContext.aetherDossierDataStore.edit { prefs ->
            prefs[audioHapticsKey(userId)] = enabled
        }
    }

    suspend fun saveEquippedRelicSlug(userId: String, slug: String?) {
        appContext.aetherDossierDataStore.edit { prefs ->
            prefs[relicKey(userId)] = slug.orEmpty()
        }
    }

    private fun decodePipeSet(raw: String): Set<String> =
        raw.split('|').filter { it.isNotBlank() }.toSet()

    private fun encodeCommissionedSystems(list: List<CommissionedStarSystem>): String {
        val arr = JSONArray()
        list.forEach { sys ->
            arr.put(
                JSONObject().apply {
                    put("id", sys.id)
                    put("name", sys.name)
                    put("starName", sys.starName)
                    put("starEmoji", sys.starEmoji)
                    put("goldilocksPlanetName", sys.goldilocksPlanetName)
                    put("goldilocksPlanetEmoji", sys.goldilocksPlanetEmoji)
                    put("planetCount", sys.planetCount)
                    put("shieldedBiosphere", sys.shieldedBiosphere)
                    put("dominantSpecies", sys.dominantSpecies.orEmpty())
                    put("notableIncident", sys.notableIncident.orEmpty())
                    put("archivedSlugs", JSONArray(sys.archivedSlugs))
                    put("commissionedAtMs", sys.commissionedAtMs)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeCommissionedSystems(raw: String): List<CommissionedStarSystem> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    val name = obj.optString("name").trim()
                    if (id.isBlank() || name.isBlank()) continue
                    val slugArr = obj.optJSONArray("archivedSlugs")
                    val archivedSlugs = buildList {
                        if (slugArr != null) {
                            for (j in 0 until slugArr.length()) {
                                val s = slugArr.optString(j)
                                if (s.isNotBlank()) add(s)
                            }
                        }
                    }
                    add(
                        CommissionedStarSystem(
                            id = id,
                            name = name,
                            starName = obj.optString("starName", "Sol"),
                            starEmoji = obj.optString("starEmoji", "☀️"),
                            goldilocksPlanetName = obj.optString("goldilocksPlanetName", "Terra"),
                            goldilocksPlanetEmoji = obj.optString("goldilocksPlanetEmoji", "🌍"),
                            planetCount = obj.optInt("planetCount", 1),
                            shieldedBiosphere = obj.optBoolean("shieldedBiosphere", false),
                            dominantSpecies = obj.optString("dominantSpecies").takeIf { it.isNotBlank() },
                            notableIncident = obj.optString("notableIncident").takeIf { it.isNotBlank() },
                            archivedSlugs = archivedSlugs,
                            commissionedAtMs = obj.optLong("commissionedAtMs", 0L)
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w("DossierStore", "Failed to decode commissioned systems", e)
            emptyList()
        }
    }

    private fun encodeIncidentStates(list: List<PersistedIncidentState>): String {
        val arr = JSONArray()
        list.forEach { state ->
            arr.put(
                JSONObject().apply {
                    put("code", state.code)
                    put("triggered", state.triggered)
                    put("resolved", state.resolved)
                    put("notifiedOs", state.notifiedOs)
                    put("triggeredAtMs", state.triggeredAtMs)
                    put("resolvedAtMs", state.resolvedAtMs)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeIncidentStates(raw: String): List<PersistedIncidentState> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val code = obj.optString("code").trim()
                    if (code.isBlank()) continue
                    add(
                        PersistedIncidentState(
                            code = code,
                            triggered = obj.optBoolean("triggered", false),
                            resolved = obj.optBoolean("resolved", false),
                            notifiedOs = obj.optBoolean("notifiedOs", false),
                            triggeredAtMs = obj.optLong("triggeredAtMs", 0L),
                            resolvedAtMs = obj.optLong("resolvedAtMs", 0L)
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w("DossierStore", "Failed to decode incident states", e)
            emptyList()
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
