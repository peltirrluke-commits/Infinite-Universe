package com.example.data

import com.example.model.CraftRecipe
import com.example.model.DiscoveredElement
import com.example.model.EnrichedElement
import com.example.model.ForgeChamber
import com.example.model.ForgeCondition
import com.example.model.ForgeRoom
import com.example.model.ForgeWorlds
import com.example.model.GlobalElementStat
import com.example.model.GlobalRecipeStat
import com.example.model.ReactionOutcome
import com.example.model.RoomCatalyst
import com.example.model.SynthesisDraft
import com.example.model.ThematicLens
import com.example.model.UserUniverse
import com.example.model.WorldProfile
import kotlinx.coroutines.flow.Flow

interface ForgeDataSource {
    fun observeUserUniverse(userId: String): Flow<UserUniverse?>
    fun observeElements(userId: String): Flow<List<DiscoveredElement>>
    fun observeRecipes(userId: String): Flow<List<CraftRecipe>>
    suspend fun ensureUserUniverse(userId: String, displayName: String): Result<Unit>
    suspend fun triggerBigBang(userId: String, currentUniverse: UserUniverse): Result<Unit>
    suspend fun updateCosmicLens(userId: String, lens: ThematicLens, customInterests: String): Result<Unit>
    suspend fun getRecipe(userId: String, comboKey: String): Result<CraftRecipe?>
    suspend fun fetchGlobalStats(slugs: List<String>): Map<String, GlobalElementStat>
    suspend fun fetchGlobalRecipeStat(comboKey: String): GlobalRecipeStat?
    suspend fun seedCavemanGrunts(userId: String, existingSlugs: Set<String>): Result<Unit>
    suspend fun recordSynthesis(
        userId: String,
        universe: UserUniverse,
        existingElementSlugs: Set<String>,
        comboKey: String,
        condition: ForgeCondition,
        reactants: List<DiscoveredElement>,
        draft: SynthesisDraft,
        isMutationUpdate: Boolean,
        chamber: ForgeChamber = ForgeChamber.MATTER,
        room: ForgeRoom = ForgeRoom.MAIN,
        activeWorld: WorldProfile = ForgeWorlds.DEFAULT_WORLD,
        activeEpoch: Int = universe.activeEpoch,
        catalyst: RoomCatalyst = RoomCatalyst.fromLegacyCondition(condition, room)
    ): Result<ReactionOutcome>

    suspend fun renameElement(
        userId: String,
        universe: UserUniverse,
        element: DiscoveredElement,
        newName: String
    ): Result<EnrichedElement>
}
