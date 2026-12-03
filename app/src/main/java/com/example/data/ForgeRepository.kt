package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.CornerAnchor
import com.example.model.CosmicProgressionEvaluator
import com.example.model.CraftRecipe
import com.example.model.DiscoveredElement
import com.example.model.EnrichedElement
import com.example.model.ForgeChamber
import com.example.model.ForgeCondition
import com.example.model.ForgeIds
import com.example.model.ForgeRoom
import com.example.model.ForgeWorlds
import com.example.model.GlobalElementStat
import com.example.model.GlobalRecipeStat
import com.example.model.RarityTier
import com.example.model.ReactionChoreographyEvaluator
import com.example.model.ReactionDirection
import com.example.model.ReactionOutcome
import com.example.model.RoomCatalyst
import com.example.model.ScaleTier
import com.example.model.SynthesisDraft
import com.example.model.SynthesizedItemDraft
import com.example.model.ThematicLens
import com.example.model.UserUniverse
import com.example.model.WorldProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ForgeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) : ForgeDataSource {
    constructor(context: Context, auth: FirebaseAuth) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        auth
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    override fun observeUserUniverse(userId: String): Flow<UserUniverse?> {
        val docPath = "users/$userId"
        return db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(
                    UserUniverse::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val toLog = firestoreError ?: (error as? Exception)
                if (toLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(toLog, OperationType.GET, docPath)
                }
                throw error
            }
    }

    override fun observeElements(userId: String): Flow<List<DiscoveredElement>> {
        val path = "users/$userId/elements"
        return db.collection("users").document(userId).collection("elements")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    DiscoveredElement::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val toLog = firestoreError ?: (error as? Exception)
                if (toLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(toLog, OperationType.LIST, path)
                }
                throw error
            }
    }

    override fun observeRecipes(userId: String): Flow<List<CraftRecipe>> {
        val path = "users/$userId/recipes"
        return db.collection("users").document(userId).collection("recipes")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CraftRecipe::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val toLog = firestoreError ?: (error as? Exception)
                if (toLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(toLog, OperationType.LIST, path)
                }
                throw error
            }
    }

    override suspend fun ensureUserUniverse(userId: String, displayName: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val ref = db.collection("users").document(uid)
            val existing = ref.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "bigBangTriggered" to false,
                    "universeSeed" to ForgeIds.seedForUid(uid),
                    "thematicLens" to ThematicLens.BALANCED.id,
                    "customInterests" to "",
                    "discoveryCount" to 0L,
                    "uniqueCount" to 0L,
                    "coinedCount" to 0L,
                    "activeEpoch" to 1,
                    "unlockedCorners" to CornerAnchor.entries.map { it.id },
                    "recentElementNames" to emptyList<String>(),
                    "dominantTags" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun triggerBigBang(userId: String, currentUniverse: UserUniverse): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val starters = listOf(
                SynthesizedItemDraft(
                    slug = "quark",
                    name = "Quark",
                    symbolOrFormula = "q",
                    emoji = "✨",
                    scaleTier = ScaleTier.SUBATOMIC,
                    lore = "Fundamental building block bound by the strong nuclear force at the dawn of time.",
                    tags = listOf("quantum", "primordial")
                ),
                SynthesizedItemDraft(
                    slug = "proton",
                    name = "Proton",
                    symbolOrFormula = "p⁺",
                    emoji = "🔴",
                    scaleTier = ScaleTier.SUBATOMIC,
                    lore = "Positively charged baryon defining the atomic number of every chemical element.",
                    tags = listOf("nuclear", "charge")
                ),
                SynthesizedItemDraft(
                    slug = "neutron",
                    name = "Neutron",
                    symbolOrFormula = "n⁰",
                    emoji = "⚪",
                    scaleTier = ScaleTier.SUBATOMIC,
                    lore = "Neutral nucleon stabilizing atomic nuclei against electrostatic repulsion.",
                    tags = listOf("nuclear", "isotope")
                ),
                SynthesizedItemDraft(
                    slug = "electron",
                    name = "Electron",
                    symbolOrFormula = "e⁻",
                    emoji = "⚡",
                    scaleTier = ScaleTier.SUBATOMIC,
                    lore = "Agile lepton whose quantum orbitals govern chemical bonding and electricity.",
                    tags = listOf("quantum", "chemistry")
                ),
                SynthesizedItemDraft(
                    slug = "photon",
                    name = "Photon",
                    symbolOrFormula = "γ",
                    emoji = "🌟",
                    scaleTier = ScaleTier.SUBATOMIC,
                    lore = "Massless quantum packet of electromagnetic radiation released in cosmic reactions.",
                    tags = listOf("light", "energy")
                )
            )

            val cornerStarters = CornerAnchor.entries.map { corner ->
                SynthesizedItemDraft(
                    slug = corner.id,
                    name = corner.label,
                    symbolOrFormula = corner.symbol,
                    emoji = corner.emoji,
                    scaleTier = corner.scaleTier,
                    lore = corner.lore,
                    tags = listOf("base", corner.scaleTier.id)
                )
            }
            val allStarters = cornerStarters + starters

            val batch = db.batch()
            val userRef = db.collection("users").document(uid)
            allStarters.forEach { item ->
                val elRef = userRef.collection("elements").document(item.slug)
                batch.set(
                    elRef,
                    mapOf(
                        "name" to item.name,
                        "symbolOrFormula" to item.symbolOrFormula,
                        "emoji" to item.emoji,
                        "scaleTier" to item.scaleTier.id,
                        "lore" to item.lore,
                        "tags" to item.tags,
                        "recipeFormula" to "Big Bang Singularity",
                        "reactionDirection" to ReactionDirection.ORIGIN.id,
                        "starter" to true,
                        "discoveredAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.update(
                userRef,
                mapOf(
                    "bigBangTriggered" to true,
                    "discoveryCount" to maxOf(currentUniverse.discoveryCount, allStarters.size.toLong()),
                    "uniqueCount" to currentUniverse.uniqueCount,
                    "unlockedCorners" to CornerAnchor.entries.map { it.id },
                    "recentElementNames" to starters.map { it.name },
                    "dominantTags" to listOf("quantum", "primordial", "nuclear", "light"),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            // Register/increment global discovery counts safely
            val creatorName = currentUniverse.displayName.ifBlank { "Explorer" }.take(40)
            allStarters.forEach { registerGlobalDiscovery(uid, creatorName, it) }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateCosmicLens(
        userId: String,
        lens: ThematicLens,
        customInterests: String
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            db.collection("users").document(uid).update(
                mapOf(
                    "thematicLens" to lens.id,
                    "customInterests" to customInterests.trim().take(120),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun getRecipe(userId: String, comboKey: String): Result<CraftRecipe?> {
        val docPath = "users/$userId/recipes/$comboKey"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val snap = db.collection("users").document(uid)
                .collection("recipes").document(comboKey)
                .get().await()
            val recipe = snap.toObject(
                CraftRecipe::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(recipe)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    override suspend fun fetchGlobalStats(slugs: List<String>): Map<String, GlobalElementStat> = coroutineScope {
        if (auth.currentUser == null || slugs.isEmpty()) return@coroutineScope emptyMap()
        val distinct = slugs.distinct().take(60)
        distinct.map { slug ->
            async {
                val path = "globalElements/$slug"
                try {
                    val snap = db.collection("globalElements").document(slug).get().await()
                    val stat = snap.toObject(
                        GlobalElementStat::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    if (stat != null) slug to stat else null
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    handleFirestoreError(e, OperationType.GET, path)
                    null
                }
            }
        }.awaitAll().filterNotNull().toMap()
    }

    override suspend fun fetchGlobalRecipeStat(comboKey: String): GlobalRecipeStat? {
        if (auth.currentUser == null || comboKey.isBlank()) return null
        val path = "globalRecipes/$comboKey"
        return try {
            val snap = db.collection("globalRecipes").document(comboKey).get().await()
            snap.toObject(
                GlobalRecipeStat::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            null
        }
    }

    override suspend fun seedCavemanGrunts(userId: String, existingSlugs: Set<String>): Result<Unit> {
        if ("caveman_grunts" in existingSlugs) return Result.success(Unit)
        val seed = CosmicProgressionEvaluator.cavemanGruntsSeedElement()
        val path = "users/$userId/elements/${seed.slug}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val ref = db.collection("users").document(uid).collection("elements").document(seed.slug)
            val snap = ref.get().await()
            if (!snap.exists()) {
                ref.set(
                    mapOf(
                        "name" to seed.name,
                        "symbolOrFormula" to seed.symbolOrFormula,
                        "emoji" to seed.emoji,
                        "scaleTier" to seed.scaleTier,
                        "lore" to seed.lore,
                        "tags" to seed.tags.take(5),
                        "recipeFormula" to seed.recipeFormula,
                        "reactionDirection" to seed.reactionDirection,
                        "starter" to false,
                        "coinedByPlayer" to false,
                        "isRealWorldConcept" to true,
                        "discoveredByName" to "AetherForge",
                        "discoveredAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun recordSynthesis(
        userId: String,
        universe: UserUniverse,
        existingElementSlugs: Set<String>,
        comboKey: String,
        condition: ForgeCondition,
        reactants: List<DiscoveredElement>,
        draft: SynthesisDraft,
        isMutationUpdate: Boolean,
        chamber: ForgeChamber,
        room: ForgeRoom,
        activeWorld: WorldProfile,
        activeEpoch: Int,
        catalyst: RoomCatalyst
    ): Result<ReactionOutcome> {
        val userPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }

            val attachWorldTag = chamber == ForgeChamber.CIVILIZATION ||
                draft.primary.scaleTier == ScaleTier.CIVILIZATION ||
                (chamber == ForgeChamber.LIFE_BIO && activeWorld.slug != ForgeWorlds.DEFAULT_WORLD.slug)
            val normalizedPrimary = if (attachWorldTag) {
                draft.primary.copy(tags = ForgeWorlds.withWorldTag(draft.primary.tags, activeWorld.slug))
            } else {
                draft.primary
            }

            val recipeFormula = "${reactants.joinToString(" + ") { it.name }} (${catalyst.label})"
            val userRef = db.collection("users").document(uid)
            val recipeRef = userRef.collection("recipes").document(comboKey)

            val newlyDiscoveredDrafts = mutableListOf<SynthesizedItemDraft>()
            if (normalizedPrimary.slug !in existingElementSlugs) {
                newlyDiscoveredDrafts.add(normalizedPrimary)
            }
            draft.byproducts.forEach { bp ->
                if (bp.slug !in existingElementSlugs && newlyDiscoveredDrafts.none { it.slug == bp.slug }) {
                    newlyDiscoveredDrafts.add(bp)
                }
            }

            // Update global stats and recipe usage in parallel to minimize synthesis latency
            val discovererName = universe.displayName.trim().ifBlank { "Explorer" }.take(40)
            val allDrafts = listOf(normalizedPrimary) + draft.byproducts
            val (globalStatsMap, globalRecipeStat) = coroutineScope {
                val itemStatDeferreds = allDrafts.map { item ->
                    val isNew = newlyDiscoveredDrafts.any { it.slug == item.slug }
                    async {
                        val stat = if (isNew) {
                            registerGlobalDiscovery(uid, discovererName, item)
                        } else {
                            fetchSingleGlobalStat(item.slug)
                        }
                        item.slug to stat
                    }
                }
                val recipeStatDeferred = async {
                    recordGlobalRecipeUsage(
                        uid = uid,
                        discovererName = discovererName,
                        comboKey = comboKey,
                        primary = normalizedPrimary,
                        reactants = reactants,
                        room = room
                    )
                }
                val resolvedStats = itemStatDeferreds.awaitAll()
                    .mapNotNull { (slug, stat) -> stat?.let { slug to it } }
                    .toMap()
                resolvedStats to recipeStatDeferred.await()
            }

            val newUniquesGained = newlyDiscoveredDrafts.count { item ->
                val stat = globalStatsMap[item.slug]
                stat != null && stat.discoveryCount <= 1L && stat.firstDiscovererUid == uid
            }.toLong()

            val unlockedCornerNow: CornerAnchor? = null
            val updatedCorners = CornerAnchor.entries.map { it.id }

            val updatedRecent = (universe.recentElementNames + normalizedPrimary.name)
                .distinct()
                .takeLast(12)
            val mergedTags = (normalizedPrimary.tags + universe.dominantTags)
                .map { it.trim().lowercase().take(24) }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(8)

            val batch = db.batch()
            if (isMutationUpdate) {
                batch.update(
                    recipeRef,
                    mapOf(
                        "primarySlug" to normalizedPrimary.slug,
                        "primaryName" to normalizedPrimary.name,
                        "primaryEmoji" to normalizedPrimary.emoji,
                        "byproductSlugs" to draft.byproducts.map { it.slug },
                        "byproductNames" to draft.byproducts.map { it.name },
                        "chainSteps" to draft.chainSteps,
                        "reactionDirection" to draft.reactionDirection.id,
                        "reactionExplanation" to draft.reactionExplanation,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    recipeRef,
                    mapOf(
                        "condition" to catalyst.id,
                        "ingredientNames" to reactants.map { it.name },
                        "primarySlug" to normalizedPrimary.slug,
                        "primaryName" to normalizedPrimary.name,
                        "primaryEmoji" to normalizedPrimary.emoji,
                        "byproductSlugs" to draft.byproducts.map { it.slug },
                        "byproductNames" to draft.byproducts.map { it.name },
                        "chainSteps" to draft.chainSteps,
                        "reactionDirection" to draft.reactionDirection.id,
                        "reactionExplanation" to draft.reactionExplanation,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            newlyDiscoveredDrafts.forEach { item ->
                val elRef = userRef.collection("elements").document(item.slug)
                val firstFinder = globalStatsMap[item.slug]?.firstDiscovererName?.takeIf { it.isNotBlank() } ?: discovererName
                batch.set(
                    elRef,
                    mapOf(
                        "name" to item.name,
                        "symbolOrFormula" to item.symbolOrFormula,
                        "emoji" to item.emoji,
                        "scaleTier" to item.scaleTier.id,
                        "lore" to item.lore,
                        "tags" to item.tags.take(5),
                        "recipeFormula" to recipeFormula.take(180),
                        "reactionDirection" to draft.reactionDirection.id,
                        "starter" to false,
                        "coinedByPlayer" to false,
                        "isRealWorldConcept" to item.isRealWorldConcept,
                        "discoveredByName" to firstFinder,
                        "discoveredAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.update(
                userRef,
                mapOf(
                    "bigBangTriggered" to true,
                    "discoveryCount" to (universe.discoveryCount + newlyDiscoveredDrafts.size.toLong()),
                    "uniqueCount" to (universe.uniqueCount + newUniquesGained),
                    "activeEpoch" to maxOf(universe.activeEpoch, activeEpoch.coerceIn(1, 5)),
                    "unlockedCorners" to updatedCorners.take(4),
                    "recentElementNames" to updatedRecent,
                    "dominantTags" to mergedTags,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()

            val primaryStat = globalStatsMap[normalizedPrimary.slug]
            val primaryModel = DiscoveredElement(
                slug = normalizedPrimary.slug,
                name = normalizedPrimary.name,
                symbolOrFormula = normalizedPrimary.symbolOrFormula,
                emoji = normalizedPrimary.emoji,
                scaleTier = normalizedPrimary.scaleTier.id,
                lore = normalizedPrimary.lore,
                tags = normalizedPrimary.tags,
                recipeFormula = recipeFormula,
                reactionDirection = draft.reactionDirection.id,
                starter = false,
                isRealWorldConcept = normalizedPrimary.isRealWorldConcept,
                discoveredByName = primaryStat?.firstDiscovererName?.takeIf { it.isNotBlank() } ?: discovererName
            )
            val primaryEnriched = EnrichedElement(
                element = primaryModel,
                globalStat = primaryStat,
                rarity = RarityTier.fromGlobalStat(primaryStat, uid)
            )

            val enrichedByproducts = draft.byproducts.map { bp ->
                val bpStat = globalStatsMap[bp.slug]
                val bpModel = DiscoveredElement(
                    slug = bp.slug,
                    name = bp.name,
                    symbolOrFormula = bp.symbolOrFormula,
                    emoji = bp.emoji,
                    scaleTier = bp.scaleTier.id,
                    lore = bp.lore,
                    tags = bp.tags,
                    recipeFormula = recipeFormula,
                    reactionDirection = draft.reactionDirection.id,
                    starter = false,
                    isRealWorldConcept = bp.isRealWorldConcept,
                    discoveredByName = bpStat?.firstDiscovererName?.takeIf { it.isNotBlank() } ?: discovererName
                )
                val bpEnriched = EnrichedElement(
                    element = bpModel,
                    globalStat = bpStat,
                    rarity = RarityTier.fromGlobalStat(bpStat, uid)
                )
                bpEnriched to newlyDiscoveredDrafts.any { it.slug == bp.slug }
            }

            val resolvedAnim = draft.animationType ?: ReactionChoreographyEvaluator.classify(
                reactants = reactants,
                catalyst = catalyst,
                room = room,
                resultScale = draft.primary.scaleTier,
                direction = draft.reactionDirection
            )
            Result.success(
                ReactionOutcome(
                    comboKey = comboKey,
                    condition = condition,
                    ingredientNames = reactants.map { it.name },
                    primary = primaryEnriched,
                    primaryIsNew = newlyDiscoveredDrafts.any { it.slug == draft.primary.slug },
                    byproducts = enrichedByproducts,
                    chainSteps = draft.chainSteps,
                    direction = draft.reactionDirection,
                    explanation = draft.reactionExplanation,
                    wasRecalled = false,
                    unlockedCornerNow = unlockedCornerNow,
                    detectorTelemetry = draft.detectorTelemetry,
                    globalRecipeStat = globalRecipeStat,
                    catalyst = catalyst,
                    animationType = resolvedAnim,
                    novaNote = draft.novaNote
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    override suspend fun renameElement(
        userId: String,
        universe: UserUniverse,
        element: DiscoveredElement,
        newName: String
    ): Result<EnrichedElement> {
        val cleanName = newName.trim().take(64)
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Name cannot be empty."))
        }
        if (element.starter || element.isRealWorldConcept) {
            return Result.failure(
                IllegalArgumentException("Real-world discoveries keep their official name. Only Mythical uncharted concepts can be coined!")
            )
        }
        val docPath = "users/$userId/elements/${element.slug}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val userRef = db.collection("users").document(uid)
            val elRef = userRef.collection("elements").document(element.slug)
            val updatedTags = (element.tags + "coined").distinct().take(5)
            val nextRecent = (universe.recentElementNames.filterNot { it == element.name } + cleanName)
                .distinct()
                .takeLast(12)
            val nextCoinedCount = if (element.coinedByPlayer) universe.coinedCount else universe.coinedCount + 1L

            val batch = db.batch()
            batch.update(
                elRef,
                mapOf(
                    "name" to cleanName,
                    "coinedByPlayer" to true,
                    "tags" to updatedTags
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "coinedCount" to nextCoinedCount,
                    "recentElementNames" to nextRecent,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            var stat = fetchSingleGlobalStat(element.slug)
            if (stat != null && stat.discoveryCount <= 1L && stat.firstDiscovererUid == uid) {
                try {
                    db.collection("globalElements").document(element.slug)
                        .update(
                            mapOf(
                                "name" to cleanName,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        .await()
                    stat = stat.copy(name = cleanName)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Best-effort global rename; personal universe rename already persisted
                }
            }

            val updatedEl = element.copy(
                name = cleanName,
                coinedByPlayer = true,
                tags = updatedTags
            )
            Result.success(
                EnrichedElement(
                    element = updatedEl,
                    globalStat = stat,
                    rarity = RarityTier.fromGlobalStat(stat, uid)
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun fetchSingleGlobalStat(slug: String): GlobalElementStat? {
        val path = "globalElements/$slug"
        return try {
            val snap = db.collection("globalElements").document(slug).get().await()
            snap.toObject(
                GlobalElementStat::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            null
        }
    }

    private suspend fun registerGlobalDiscovery(
        uid: String,
        discovererName: String,
        item: SynthesizedItemDraft
    ): GlobalElementStat? {
        val path = "globalElements/${item.slug}"
        val ref = db.collection("globalElements").document(item.slug)
        val safeName = discovererName.trim().ifBlank { "Explorer" }.take(40)
        return try {
            db.runTransaction { tx ->
                val snap = tx.get(ref)
                if (!snap.exists()) {
                    tx.set(
                        ref,
                        mapOf(
                            "name" to item.name,
                            "symbolOrFormula" to item.symbolOrFormula,
                            "emoji" to item.emoji,
                            "scaleTier" to item.scaleTier.id,
                            "discoveryCount" to 1L,
                            "firstDiscovererUid" to uid,
                            "firstDiscovererName" to safeName,
                            "isRealWorldConcept" to item.isRealWorldConcept,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    GlobalElementStat(
                        slug = item.slug,
                        name = item.name,
                        symbolOrFormula = item.symbolOrFormula,
                        emoji = item.emoji,
                        scaleTier = item.scaleTier.id,
                        discoveryCount = 1L,
                        firstDiscovererUid = uid,
                        firstDiscovererName = safeName,
                        isRealWorldConcept = item.isRealWorldConcept
                    )
                } else {
                    val currentCount = (snap.getLong("discoveryCount") ?: 1L)
                    val nextCount = currentCount + 1L
                    tx.update(
                        ref,
                        mapOf(
                            "discoveryCount" to nextCount,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    GlobalElementStat(
                        slug = item.slug,
                        name = snap.getString("name") ?: item.name,
                        symbolOrFormula = snap.getString("symbolOrFormula") ?: item.symbolOrFormula,
                        emoji = snap.getString("emoji") ?: item.emoji,
                        scaleTier = snap.getString("scaleTier") ?: item.scaleTier.id,
                        discoveryCount = nextCount,
                        firstDiscovererUid = snap.getString("firstDiscovererUid") ?: "",
                        firstDiscovererName = snap.getString("firstDiscovererName") ?: safeName,
                        isRealWorldConcept = snap.getBoolean("isRealWorldConcept") ?: item.isRealWorldConcept
                    )
                }
            }.await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            null
        }
    }

    private suspend fun recordGlobalRecipeUsage(
        uid: String,
        discovererName: String,
        comboKey: String,
        primary: SynthesizedItemDraft,
        reactants: List<DiscoveredElement>,
        room: ForgeRoom
    ): GlobalRecipeStat? {
        val path = "globalRecipes/$comboKey"
        val ref = db.collection("globalRecipes").document(comboKey)
        val safeName = discovererName.trim().ifBlank { "Explorer" }.take(40)
        val ingredientNames = reactants.map { it.name.take(40) }.take(5)
        return try {
            db.runTransaction { tx ->
                val snap = tx.get(ref)
                if (!snap.exists()) {
                    tx.set(
                        ref,
                        mapOf(
                            "primarySlug" to primary.slug,
                            "primaryName" to primary.name,
                            "ingredientNames" to ingredientNames,
                            "roomId" to room.id,
                            "craftCount" to 1L,
                            "firstDiscovererUid" to uid,
                            "firstDiscovererName" to safeName,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    GlobalRecipeStat(
                        comboKey = comboKey,
                        primarySlug = primary.slug,
                        primaryName = primary.name,
                        ingredientNames = ingredientNames,
                        roomId = room.id,
                        craftCount = 1L,
                        firstDiscovererUid = uid,
                        firstDiscovererName = safeName
                    )
                } else {
                    val nextCount = (snap.getLong("craftCount") ?: 1L) + 1L
                    tx.update(
                        ref,
                        mapOf(
                            "craftCount" to nextCount,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    GlobalRecipeStat(
                        comboKey = comboKey,
                        primarySlug = snap.getString("primarySlug") ?: primary.slug,
                        primaryName = snap.getString("primaryName") ?: primary.name,
                        ingredientNames = ingredientNames,
                        roomId = snap.getString("roomId") ?: room.id,
                        craftCount = nextCount,
                        firstDiscovererUid = snap.getString("firstDiscovererUid") ?: uid,
                        firstDiscovererName = snap.getString("firstDiscovererName") ?: safeName
                    )
                }
            }.await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Non-blocking community recipe telemetry
            null
        }
    }
}
