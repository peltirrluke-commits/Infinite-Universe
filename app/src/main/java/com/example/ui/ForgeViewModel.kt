package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiSynthesisRepository
import com.example.data.DossierProgressStore
import com.example.data.ForgeDataSource
import com.example.data.OfflineReactionEngine
import com.example.data.ledger.ArchivedHistoryEntity
import com.example.data.ledger.ElementUsageStatEntity
import com.example.data.ledger.ItemDossierEntity
import com.example.data.ledger.LedgerRepository
import com.example.data.ledger.LedgerSortMode
import com.example.data.ledger.SynthesisEventEntity
import com.example.model.BureauBountyEvaluator
import com.example.model.BureauDossierEvaluator
import com.example.model.BureauIncidentItem
import com.example.model.BureauIncidentMonitor
import com.example.model.BureauIncidentSpec
import com.example.model.BureauPacketCatalog
import com.example.model.CivilizationCradleEvaluator
import com.example.model.CodexOrganizer
import com.example.model.CombineMode
import com.example.model.CommissionedStarSystem
import com.example.model.CompanionComboSuggestion
import com.example.model.CompanionResponse
import com.example.model.CornerAnchor
import com.example.model.CosmicProgressionEvaluator
import com.example.model.CraftRecipe
import com.example.model.CrucibleVisualAura
import com.example.model.DetectorTelemetry
import com.example.model.DiscoveredElement
import com.example.model.DiscoveryAchievement
import com.example.model.DynamicAchievement
import com.example.model.EnrichedElement
import com.example.model.EvolutionMetrics
import com.example.model.ForgeChamber
import com.example.model.ForgeCondition
import com.example.model.ForgeIds
import com.example.model.ForgeRoom
import com.example.model.ForgeWorlds
import com.example.model.GhostSlotStatus
import com.example.model.GlobalElementStat
import com.example.model.ItemDossierBlurb
import com.example.model.NovaContextCondenser
import com.example.model.NovaFieldAlert
import com.example.model.NovaTurnRecord
import com.example.model.NovaWindowState
import com.example.model.PersistedIncidentState
import com.example.model.PhilosophicalRelicEvaluator
import com.example.model.ProgressionSnapshot
import com.example.model.RarityTier
import com.example.model.ReactionAnimationType
import com.example.model.ReactionChoreographyEvaluator
import com.example.model.ReactionDirection
import com.example.model.ReactionOutcome
import com.example.model.RoomCatalyst
import com.example.model.ScaleTier
import com.example.model.ScpFieldDossier
import com.example.model.SolarSystemEvaluator
import com.example.model.ThematicLens
import com.example.model.TrayBucket
import com.example.model.UserUniverse
import com.example.model.WhatIfPreview
import com.example.model.WorldProfile
import com.example.platform.SoundHapticsEngine
import com.example.ui.theme.IonCyan
import com.example.ui.theme.MoltenGold
import com.example.ui.theme.PlasmaRose
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UniverseStreamState {
    data object Loading : UniverseStreamState
    data class Ready(
        val universe: UserUniverse,
        val elements: List<EnrichedElement>,
        val recipes: List<CraftRecipe>
    ) : UniverseStreamState
    data class Error(val message: String) : UniverseStreamState
}

data class ForgeInteractiveState(
    val combineMode: CombineMode = CombineMode.TWO,
    val selectedCondition: ForgeCondition = ForgeCondition.AMBIENT,
    val activeChamber: ForgeChamber = ForgeChamber.MATTER,
    val activeRoom: ForgeRoom = ForgeRoom.MAIN,
    val activeWorldSlug: String = ForgeWorlds.DEFAULT_WORLD.slug,
    val chainReactEnabled: Boolean = false,
    val selectedSlots: List<DiscoveredElement?> = listOf(null, null),
    val isSynthesizing: Boolean = false,
    val synthesizingLiveLabel: String? = null,
    val isTriggeringBigBang: Boolean = false,
    val latestOutcome: ReactionOutcome? = null,
    val transientError: String? = null,
    val searchQuery: String = "",
    val selectedTrayScaleFilter: ScaleTier? = null,
    val selectedRarityFilter: RarityTier? = null,
    val selectedScaleFilter: ScaleTier? = null,
    val selectedTagFilter: String? = null,
    val codexShowNewestFirst: Boolean = false,
    val trayShowNewestFirst: Boolean = false,
    val inspectedElement: EnrichedElement? = null,
    val showCosmicLensSheet: Boolean = false,
    val isSavingLens: Boolean = false,
    val showCompanionSheet: Boolean = false,
    val isCompanionThinking: Boolean = false,
    val companionResponse: CompanionResponse? = null,
    val companionError: String? = null,
    val showHistoryWallSheet: Boolean = false,
    val showWorkbenchSheet: Boolean = false,
    val workbenchBaseElement: DiscoveredElement? = null,
    val workbenchSelectedRelic: DiscoveryAchievement? = null,
    val dynamicAchievements: List<DynamicAchievement> = emptyList(),
    val activeVisualAura: CrucibleVisualAura = CrucibleVisualAura.STANDARD,
    val showBureauDossierSheet: Boolean = false,
    val showSqlLedgerSheet: Boolean = false,
    val ledgerSortMode: LedgerSortMode = LedgerSortMode.MOST_USED,
    val codexTimelineMode: Boolean = false,
    val collisionPulseKey: Int = 0,
    val improbabilitySpikePercent: Float = 0f,
    val lastDetectorTelemetry: DetectorTelemetry = DetectorTelemetry(),
    val novaFieldAlert: NovaFieldAlert? = null,
    val novaWindow: NovaWindowState = NovaWindowState(),
    val coiningTarget: EnrichedElement? = null,
    val isCoiningElement: Boolean = false,
    val selectedCatalystByRoom: Map<ForgeRoom, RoomCatalyst> = mapOf(
        ForgeRoom.MAIN to RoomCatalyst.MAIN_NORMAL,
        ForgeRoom.SOLAR_SYSTEM to RoomCatalyst.SOLAR_ORBITAL_RESONANCE,
        ForgeRoom.CIVILIZATION to RoomCatalyst.CIV_SURPLUS,
        ForgeRoom.CONCEPTS to RoomCatalyst.WORDS_LITERAL
    ),
    val equippedRelicSlug: String? = null,
    val commissionedSystems: List<CommissionedStarSystem> = emptyList(),
    val starredSlugs: Set<String> = emptySet(),
    val selectedTrayBucket: TrayBucket = TrayBucket.ALL,
    val selectedDynamicTopicTag: String? = null,
    val telemetryDrawerExpanded: Boolean = false,
    val audioHapticsEnabled: Boolean = true,
    val quietIncidentsEnabled: Boolean = false,
    val isDossierProbeArmed: Boolean = false,
    val activeDossierItem: ItemDossierBlurb? = null,
    val isGeneratingScpFile: Boolean = false,
    val whatIfPreview: WhatIfPreview? = null,
    val incidents: List<BureauIncidentItem> = emptyList(),
    val activeIncidentBanner: BureauIncidentSpec? = null,
    val pendingOsIncidentNotification: BureauIncidentSpec? = null,
    val showPacketSheet: Boolean = false,
    val showMuseumSheet: Boolean = false,
    val unlockedPacketChapters: Set<String> = setOf("pkt_basics", "pkt_naming"),
    val completedBounties: Set<String> = emptySet()
) {
    val activeCatalyst: RoomCatalyst
        get() = selectedCatalystByRoom[activeRoom] ?: RoomCatalyst.defaultForRoom(activeRoom)
}

@OptIn(ExperimentalCoroutinesApi::class)
class ForgeViewModel(
    private val forgeRepository: ForgeDataSource,
    private val aiRepository: AiSynthesisRepository,
    private val currentUserId: String,
    private val currentDisplayName: String,
    private val isSandbox: Boolean = false,
    private val isOnlineCheck: () -> Boolean = { true },
    private val dossierStore: DossierProgressStore? = null,
    private val ledgerRepository: LedgerRepository? = null
) : ViewModel() {

    private val globalStatsCache = MutableStateFlow<Map<String, GlobalElementStat>>(emptyMap())
    private val _interactive = MutableStateFlow(ForgeInteractiveState())
    val interactive: StateFlow<ForgeInteractiveState> = _interactive.asStateFlow()
    private val _ledgerSortMode = MutableStateFlow(LedgerSortMode.MOST_USED)

    val ledgerStats: StateFlow<List<ElementUsageStatEntity>> = _ledgerSortMode
        .flatMapLatest { sortMode ->
            ledgerRepository?.observeLedger(currentUserId, sortMode) ?: flowOf(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val ledgerEvents: StateFlow<List<SynthesisEventEntity>> = (
        ledgerRepository?.observeRecentEvents(currentUserId) ?: flowOf(emptyList())
        )
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val ledgerArchivedHistory: StateFlow<List<ArchivedHistoryEntity>> = (
        ledgerRepository?.observeArchivedHistory(currentUserId) ?: flowOf(emptyList())
        )
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    private var seenUnlockIds: MutableSet<String> = mutableSetOf()
    private var highestSeenClearanceLevel: Int = 1
    private var baselineProgressCaptured: Boolean = false
    private var cavemanGruntsSeedAttempted: Boolean = false
    private var modelWarmupDone: Boolean = false
    private var persistedIncidentStates: Map<String, PersistedIncidentState> = emptyMap()
    private var lastReactionReactants: List<DiscoveredElement> = emptyList()
    private var lastReactionCatalyst: RoomCatalyst? = null

    val universeState: StateFlow<UniverseStreamState> = combine(
        forgeRepository.observeUserUniverse(currentUserId),
        forgeRepository.observeElements(currentUserId),
        forgeRepository.observeRecipes(currentUserId),
        globalStatsCache
    ) { universe, rawElements, recipes, stats ->
        if (universe == null) {
            UniverseStreamState.Loading
        } else {
            val enriched = CodexOrganizer.chronologicalOrder(
                rawElements.map { el ->
                    val stat = stats[el.slug]
                    EnrichedElement(
                        element = el,
                        globalStat = stat,
                        rarity = RarityTier.fromGlobalStat(stat, currentUserId)
                    )
                }
            )
            UniverseStreamState.Ready(
                universe = universe,
                elements = enriched,
                recipes = recipes
            )
        }
    }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.e(TAG, "Error observing cosmic universe", root)
            emit(UniverseStreamState.Error(root.localizedMessage ?: "Failed to sync your cosmic universe."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UniverseStreamState.Loading
        )

    init {
        viewModelScope.launch {
            val initResult = forgeRepository.ensureUserUniverse(currentUserId, currentDisplayName)
            initResult.onFailure { err ->
                _interactive.update {
                    it.copy(transientError = err.localizedMessage ?: "Unable to initialize universe profile.")
                }
            }
        }
        viewModelScope.launch {
            forgeRepository.observeElements(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                }
                .collect { elements ->
                    val missing = elements.map { it.slug }.filter { it !in globalStatsCache.value }
                    if (missing.isNotEmpty()) {
                        val fetched = forgeRepository.fetchGlobalStats(missing)
                        if (fetched.isNotEmpty()) {
                            globalStatsCache.update { it + fetched }
                        }
                    }
                }
        }
        dossierStore?.let { store ->
            viewModelScope.launch {
                store.observeDossierState(currentUserId).collect { persisted ->
                    if (!baselineProgressCaptured) {
                        seenUnlockIds.addAll(persisted.seenUnlockIds)
                        highestSeenClearanceLevel = maxOf(highestSeenClearanceLevel, persisted.highestSeenClearanceLevel)
                        baselineProgressCaptured = true
                    }
                    persistedIncidentStates = persisted.incidentStates.associateBy { it.code }
                    SoundHapticsEngine.enabled = persisted.audioHapticsEnabled
                    _interactive.update {
                        it.copy(
                            dynamicAchievements = persisted.dynamicAchievements,
                            activeVisualAura = persisted.selectedAura,
                            starredSlugs = persisted.starredSlugs,
                            commissionedSystems = persisted.commissionedSystems,
                            unlockedPacketChapters = persisted.unlockedPacketChapters + setOf("pkt_basics", "pkt_naming"),
                            completedBounties = persisted.completedBounties,
                            quietIncidentsEnabled = persisted.quietIncidentsEnabled,
                            audioHapticsEnabled = persisted.audioHapticsEnabled,
                            equippedRelicSlug = persisted.equippedRelicSlug
                        )
                    }
                    val ready = universeState.value as? UniverseStreamState.Ready
                    if (ready != null && ready.universe.bigBangTriggered) {
                        evaluateIncidentsNow(
                            elements = ready.elements,
                            lastReactants = lastReactionReactants,
                            lastCatalyst = lastReactionCatalyst,
                            lastOutcome = _interactive.value.latestOutcome,
                            notifyOs = false
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            universeState.collect { stream ->
                if (stream is UniverseStreamState.Ready && stream.universe.bigBangTriggered) {
                    if (!modelWarmupDone) {
                        modelWarmupDone = true
                        viewModelScope.launch(Dispatchers.IO) {
                            aiRepository.warmUpSynthesisModel()
                        }
                    }
                    ledgerRepository?.syncUniverseIntoLedger(currentUserId, stream.elements, stream.recipes)
                    val progression = CosmicProgressionEvaluator.evaluate(stream.elements, stream.recipes)
                    if (progression.shouldAutoGrantCavemanGrunts && !cavemanGruntsSeedAttempted) {
                        cavemanGruntsSeedAttempted = true
                        val existingSlugs = stream.elements.map { it.element.slug }.toSet()
                        val seedRes = forgeRepository.seedCavemanGrunts(currentUserId, existingSlugs)
                        if (seedRes.isSuccess) {
                            _interactive.update { state ->
                                state.copy(
                                    novaFieldAlert = state.novaFieldAlert ?: NovaFieldAlert(
                                        id = "room_concepts_grunts",
                                        badge = "💬 WORDS & CONCEPTS OPEN",
                                        title = "Caveman Grunts Seeded",
                                        detail = "Swipe to Words & Concepts or combine Caveman Grunts with Mouth, Hands, or Minds!",
                                        emoji = "🗣️",
                                        accent = com.example.ui.theme.ScaleConsciousnessColor
                                    )
                                )
                            }
                        } else {
                            cavemanGruntsSeedAttempted = false
                        }
                    }

                    val relicCount = PhilosophicalRelicEvaluator.availableRelics(stream.elements).size
                    val unlockedChapters = BureauPacketCatalog.buildChapters(
                        progression = progression,
                        philosophicalRelicsCount = relicCount,
                        commissionedSystemsCount = _interactive.value.commissionedSystems.size,
                        incidentsSeenCount = persistedIncidentStates.values.count { it.triggered }
                    ).filter { it.unlocked }.map { it.id }.toSet()
                    if (!unlockedChapters.all { it in _interactive.value.unlockedPacketChapters }) {
                        _interactive.update { st ->
                            st.copy(unlockedPacketChapters = st.unlockedPacketChapters + unlockedChapters)
                        }
                        dossierStore?.saveUnlockedPacketChapters(currentUserId, unlockedChapters)
                    }

                    val todayBounty = BureauBountyEvaluator.evaluateToday(
                        elements = stream.elements,
                        commissionedSystems = _interactive.value.commissionedSystems,
                        completedIds = _interactive.value.completedBounties
                    )
                    if (todayBounty.completed && todayBounty.id !in _interactive.value.completedBounties) {
                        _interactive.update { st ->
                            st.copy(completedBounties = st.completedBounties + todayBounty.id)
                        }
                        dossierStore?.markBountyCompleted(currentUserId, todayBounty.id)
                    }

                    evaluateIncidentsNow(
                        elements = stream.elements,
                        lastReactants = lastReactionReactants,
                        lastCatalyst = lastReactionCatalyst,
                        lastOutcome = _interactive.value.latestOutcome,
                        notifyOs = false
                    )
                }
            }
        }
        ledgerRepository?.let { ledger ->
            viewModelScope.launch {
                val restored = ledger.getLatestNovaWindow(currentUserId)
                if (restored != null) {
                    _interactive.update { state ->
                        state.copy(
                            novaWindow = state.novaWindow.copy(
                                windowNumber = maxOf(1, restored.windowNumber),
                                condensedBrief = restored.condensedSummary,
                                lastHandoffNotice = if (restored.windowNumber > 1 && restored.condensationReason.isNotBlank()) {
                                    "Window #${restored.windowNumber} restored (${restored.condensationReason})"
                                } else {
                                    null
                                }
                            )
                        )
                    }
                }
            }
        }
    }

    fun triggerBigBang() {
        val ready = universeState.value as? UniverseStreamState.Ready ?: return
        if (_interactive.value.isTriggeringBigBang) return
        viewModelScope.launch {
            _interactive.update { it.copy(isTriggeringBigBang = true, transientError = null) }
            val result = forgeRepository.triggerBigBang(currentUserId, ready.universe)
            result.onFailure { err ->
                _interactive.update {
                    it.copy(
                        isTriggeringBigBang = false,
                        transientError = err.localizedMessage ?: "Big Bang initialization failed."
                    )
                }
            }.onSuccess {
                val starterStats = forgeRepository.fetchGlobalStats(
                    CornerAnchor.entries.map { it.id } + listOf("quark", "proton", "neutron", "electron", "photon")
                )
                globalStatsCache.update { it + starterStats }
                _interactive.update { it.copy(isTriggeringBigBang = false) }
            }
        }
    }

    private fun currentProgression(): ProgressionSnapshot? {
        val ready = universeState.value as? UniverseStreamState.Ready ?: return null
        return CosmicProgressionEvaluator.evaluate(ready.elements, ready.recipes)
    }

    fun selectRoom(room: ForgeRoom) {
        val progression = currentProgression()
        if (progression != null && !progression.isRoomUnlocked(room)) {
            _interactive.update {
                it.copy(transientError = CosmicProgressionEvaluator.roomLockedReason(room, progression))
            }
            return
        }
        _interactive.update { state ->
            val targetChamber = if (progression == null || room.defaultChamber in progression.currentEpoch.unlockedChambers) {
                room.defaultChamber
            } else {
                state.activeChamber
            }
            val roomCatalyst = state.selectedCatalystByRoom[room] ?: RoomCatalyst.defaultForRoom(room)
            state.copy(
                activeRoom = room,
                activeChamber = targetChamber,
                selectedCondition = roomCatalyst.legacyCondition,
                whatIfPreview = null,
                transientError = null
            )
        }
    }

    fun selectChamber(chamber: ForgeChamber) {
        val progression = currentProgression()
        if (progression != null && chamber !in progression.currentEpoch.unlockedChambers) {
            _interactive.update {
                it.copy(transientError = CosmicProgressionEvaluator.chamberLockedReason(chamber, progression))
            }
            return
        }
        _interactive.update { it.copy(activeChamber = chamber, whatIfPreview = null, transientError = null) }
    }

    fun selectActiveWorld(worldSlug: String) {
        _interactive.update { it.copy(activeWorldSlug = worldSlug, whatIfPreview = null, transientError = null) }
    }

    fun activatePlanetAndSwitchToCiv(worldElement: DiscoveredElement) {
        val progression = currentProgression()
        val civUnlocked = progression != null && ForgeChamber.CIVILIZATION in progression.currentEpoch.unlockedChambers
        val nextChamber = when {
            civUnlocked -> ForgeChamber.CIVILIZATION
            progression != null && ForgeChamber.LIFE_BIO in progression.currentEpoch.unlockedChambers -> ForgeChamber.LIFE_BIO
            else -> _interactive.value.activeChamber
        }
        val nextRoom = when {
            progression?.isRoomUnlocked(ForgeRoom.CIVILIZATION) == true -> ForgeRoom.CIVILIZATION
            progression?.isRoomUnlocked(ForgeRoom.SOLAR_SYSTEM) == true -> ForgeRoom.SOLAR_SYSTEM
            else -> _interactive.value.activeRoom
        }
        val notice = if (civUnlocked || progression == null) {
            null
        } else {
            "Active Planet set to ${worldElement.name}! ${progression.nextStepPrompt}"
        }
        _interactive.update { state ->
            val roomCatalyst = state.selectedCatalystByRoom[nextRoom] ?: RoomCatalyst.defaultForRoom(nextRoom)
            state.copy(
                activeWorldSlug = worldElement.slug,
                activeChamber = nextChamber,
                activeRoom = nextRoom,
                selectedCondition = roomCatalyst.legacyCondition,
                whatIfPreview = null,
                transientError = notice
            )
        }
    }

    fun selectTrayScaleFilter(scale: ScaleTier?) {
        _interactive.update { state ->
            state.copy(selectedTrayScaleFilter = if (state.selectedTrayScaleFilter == scale) null else scale)
        }
    }

    fun setCombineMode(mode: CombineMode) {
        val progression = currentProgression()
        if (progression != null && mode.slotCount > progression.maxSlots) {
            _interactive.update {
                it.copy(transientError = CosmicProgressionEvaluator.slotLockedReason(mode.slotCount, progression))
            }
            return
        }
        _interactive.update { state ->
            val current = state.selectedSlots
            val resized = List(mode.slotCount) { idx -> current.getOrNull(idx) }
            state.copy(combineMode = mode, selectedSlots = resized, whatIfPreview = null, transientError = null)
        }
    }

    fun selectCondition(condition: ForgeCondition) {
        _interactive.update { state ->
            val mapped = RoomCatalyst.fromLegacyCondition(condition, state.activeRoom)
            state.copy(
                selectedCondition = condition,
                selectedCatalystByRoom = state.selectedCatalystByRoom + (state.activeRoom to mapped),
                whatIfPreview = null,
                transientError = null
            )
        }
    }

    fun selectRoomCatalyst(catalyst: RoomCatalyst) {
        _interactive.update { state ->
            state.copy(
                selectedCatalystByRoom = state.selectedCatalystByRoom + (catalyst.room to catalyst),
                selectedCondition = catalyst.legacyCondition,
                whatIfPreview = null,
                transientError = null
            )
        }
    }

    fun toggleChainReact() {
        _interactive.update { it.copy(chainReactEnabled = !it.chainReactEnabled) }
    }

    fun dockElement(element: DiscoveredElement) {
        dockElementToSlot(element, slotIndex = null)
    }

    fun dockElementToSlot(element: DiscoveredElement, slotIndex: Int?) {
        val readyElements = (universeState.value as? UniverseStreamState.Ready)?.elements.orEmpty()
        val checkpoint = ForgeWorlds.evaluateCheckpoint(readyElements)
        val availableWorlds = ForgeWorlds.availableWorlds(readyElements)

        _interactive.update { state ->
            val activeWorld = availableWorlds.firstOrNull { it.slug == state.activeWorldSlug } ?: ForgeWorlds.DEFAULT_WORLD
            val incomingWorld = ForgeWorlds.extractWorldTag(element)

            if (!checkpoint.unlocked && incomingWorld != null) {
                if (state.activeChamber == ForgeChamber.CIVILIZATION && incomingWorld != activeWorld.slug) {
                    return@update state.copy(
                        transientError = "Interplanetary Gate Locked: '${element.name}' originates from another planet. Switch Active World or unlock ${checkpoint.unlockSourceLabel}."
                    )
                }
                val conflictingOtherWorld = state.selectedSlots
                    .filterIndexed { idx, _ -> idx != slotIndex }
                    .filterNotNull()
                    .mapNotNull { ForgeWorlds.extractWorldTag(it) }
                    .firstOrNull { it != incomingWorld }

                if (conflictingOtherWorld != null) {
                    return@update state.copy(
                        transientError = "Interplanetary Exchange Locked: Cross-planet concepts cannot fuse until unlocked (${checkpoint.unlockSourceLabel})."
                    )
                }
            }

            val mutable = state.selectedSlots.toMutableList()
            if (slotIndex != null && slotIndex in mutable.indices) {
                mutable[slotIndex] = element
            } else {
                val emptyIdx = mutable.indexOfFirst { it == null }
                if (emptyIdx != -1) {
                    mutable[emptyIdx] = element
                } else {
                    mutable[mutable.lastIndex] = element
                }
            }
            state.copy(selectedSlots = mutable, transientError = null)
        }
    }

    fun dockCornerAnchor(corner: CornerAnchor, slotIndex: Int? = null) {
        val ready = universeState.value as? UniverseStreamState.Ready
        val existing = ready?.elements?.firstOrNull {
            it.element.slug == corner.id || it.element.name.equals(corner.label, ignoreCase = true)
        }?.element
        dockElementToSlot(existing ?: corner.toDiscoveredElement(), slotIndex)
    }

    fun clearSlot(index: Int) {
        _interactive.update { state ->
            if (index !in state.selectedSlots.indices) return@update state
            val mutable = state.selectedSlots.toMutableList()
            mutable[index] = null
            state.copy(selectedSlots = mutable)
        }
    }

    fun clearAllSlots() {
        _interactive.update { state ->
            state.copy(
                selectedSlots = List(state.combineMode.slotCount) { null },
                transientError = null
            )
        }
    }

    fun synthesize(mutateVariant: Boolean = false) {
        val ready = universeState.value as? UniverseStreamState.Ready ?: return
        val state = _interactive.value
        if (state.isSynthesizing) return
        val reactants = state.selectedSlots.filterNotNull()
        if (reactants.size != state.combineMode.slotCount) {
            _interactive.update {
                it.copy(transientError = "Place ${state.combineMode.slotCount} reactants into the Crucible first.")
            }
            return
        }

        val catalyst = state.activeCatalyst
        val condition = catalyst.legacyCondition
        val chamber = state.activeChamber
        val room = state.activeRoom
        val availableWorlds = ForgeWorlds.availableWorlds(ready.elements)
        val activeWorld: WorldProfile = availableWorlds.firstOrNull { it.slug == state.activeWorldSlug }
            ?: ForgeWorlds.DEFAULT_WORLD
        val checkpoint = ForgeWorlds.evaluateCheckpoint(ready.elements)
        val progression = CosmicProgressionEvaluator.evaluate(ready.elements, ready.recipes)
        val excludedSlugs = state.commissionedSystems.flatMap { it.archivedSlugs }.toSet()
        val solarState = SolarSystemEvaluator.evaluate(ready.elements, excludedSlugs)
        val cradleState = CivilizationCradleEvaluator.evaluate(ready.elements, progression)
        val equippedRelic = if (room == ForgeRoom.MAIN && !state.equippedRelicSlug.isNullOrBlank()) {
            ready.elements.firstOrNull { it.element.slug == state.equippedRelicSlug }?.element
        } else {
            null
        }
        val comboKey = ForgeIds.buildComboKey(
            slugs = reactants.map { it.slug },
            condition = condition,
            chamber = chamber,
            activeWorldSlug = activeWorld.slug,
            room = room,
            catalyst = catalyst
        )

        lastReactionReactants = reactants
        lastReactionCatalyst = catalyst
        SoundHapticsEngine.playColliderHum()

        viewModelScope.launch {
            _interactive.update {
                it.copy(
                    isSynthesizing = true,
                    synthesizingLiveLabel = "Forging in ${room.shortLabel} • ${catalyst.label}...",
                    whatIfPreview = null,
                    transientError = null
                )
            }

            val existingRecipe = if (!mutateVariant) {
                ready.recipes.firstOrNull { it.comboKey == comboKey }
            } else {
                null
            }

            if (existingRecipe != null && !mutateVariant) {
                val allSlugs = listOf(existingRecipe.primarySlug) + existingRecipe.byproductSlugs
                val cachedStats = globalStatsCache.value

                val recalledCatalyst = RoomCatalyst.fromId(existingRecipe.condition, room)
                val primaryEl = ready.elements.firstOrNull { it.element.slug == existingRecipe.primarySlug }
                    ?: EnrichedElement(
                        element = DiscoveredElement(
                            slug = existingRecipe.primarySlug,
                            name = existingRecipe.primaryName,
                            emoji = existingRecipe.primaryEmoji,
                            lore = existingRecipe.reactionExplanation,
                            recipeFormula = "${existingRecipe.ingredientNames.joinToString(" + ")} (${recalledCatalyst.label})",
                            reactionDirection = existingRecipe.reactionDirection
                        ),
                        globalStat = cachedStats[existingRecipe.primarySlug],
                        rarity = RarityTier.fromGlobalStat(cachedStats[existingRecipe.primarySlug], currentUserId)
                    )

                val byproducts = existingRecipe.byproductSlugs.mapIndexed { idx, bpSlug ->
                    val found = ready.elements.firstOrNull { it.element.slug == bpSlug }
                        ?: EnrichedElement(
                            element = DiscoveredElement(
                                slug = bpSlug,
                                name = existingRecipe.byproductNames.getOrElse(idx) { bpSlug },
                                emoji = "✨"
                            ),
                            globalStat = cachedStats[bpSlug],
                            rarity = RarityTier.fromGlobalStat(cachedStats[bpSlug], currentUserId)
                        )
                    found to false
                }

                val direction = ReactionDirection.fromId(existingRecipe.reactionDirection)
                val telemetry = DetectorTelemetry.deterministicFor(
                    slug = primaryEl.element.slug,
                    direction = direction,
                    condition = recalledCatalyst.legacyCondition,
                    reactantCount = reactants.size
                )
                val animType = ReactionChoreographyEvaluator.classify(
                    reactants = reactants,
                    catalyst = recalledCatalyst,
                    room = room,
                    resultScale = primaryEl.scale,
                    direction = direction
                )

                val outcome = ReactionOutcome(
                    comboKey = comboKey,
                    condition = recalledCatalyst.legacyCondition,
                    ingredientNames = existingRecipe.ingredientNames,
                    primary = primaryEl,
                    primaryIsNew = false,
                    byproducts = byproducts,
                    chainSteps = existingRecipe.chainSteps,
                    direction = direction,
                    explanation = existingRecipe.reactionExplanation,
                    wasRecalled = true,
                    detectorTelemetry = telemetry,
                    globalRecipeStat = null,
                    catalyst = recalledCatalyst,
                    animationType = animType,
                    novaNote = "Recalled charted reaction -> ${primaryEl.element.name}."
                )

                SoundHapticsEngine.playDiscoveryChime(false)
                applyOutcomeToState(outcome)

                viewModelScope.launch {
                    val (freshStats, recipeStat) = coroutineScope {
                        val statsDef = async { forgeRepository.fetchGlobalStats(allSlugs) }
                        val recipeStatDef = async { forgeRepository.fetchGlobalRecipeStat(comboKey) }
                        statsDef.await() to recipeStatDef.await()
                    }
                    if (freshStats.isNotEmpty()) {
                        globalStatsCache.update { it + freshStats }
                    }
                    _interactive.update { cur ->
                        val currentOutcome = cur.latestOutcome
                        if (currentOutcome != null && currentOutcome.comboKey == comboKey) {
                            val updatedPrimaryStat = freshStats[existingRecipe.primarySlug] ?: currentOutcome.primary.globalStat
                            val updatedPrimary = currentOutcome.primary.copy(
                                globalStat = updatedPrimaryStat,
                                rarity = RarityTier.fromGlobalStat(updatedPrimaryStat, currentUserId)
                            )
                            val updatedBps = currentOutcome.byproducts.map { (bp, isNew) ->
                                val bpStat = freshStats[bp.element.slug] ?: bp.globalStat
                                bp.copy(
                                    globalStat = bpStat,
                                    rarity = RarityTier.fromGlobalStat(bpStat, currentUserId)
                                ) to isNew
                            }
                            cur.copy(
                                latestOutcome = currentOutcome.copy(
                                    primary = updatedPrimary,
                                    byproducts = updatedBps,
                                    globalRecipeStat = recipeStat ?: currentOutcome.globalRecipeStat
                                )
                            )
                        } else {
                            cur
                        }
                    }
                }
                viewModelScope.launch(Dispatchers.IO) {
                    ledgerRepository?.recordSynthesis(
                        userId = currentUserId,
                        comboKey = comboKey,
                        reactants = reactants,
                        primary = outcome.primary,
                        byproducts = outcome.byproducts.map { it.first },
                        condition = recalledCatalyst.legacyCondition,
                        chamber = chamber,
                        wasRecalled = true
                    )
                }
                evaluateIncidentsNow(
                    elements = ready.elements,
                    lastReactants = reactants,
                    lastCatalyst = recalledCatalyst,
                    lastOutcome = outcome,
                    notifyOs = true
                )
                return@launch
            }

            val excludedName = if (mutateVariant) {
                state.latestOutcome?.primary?.element?.name
                    ?: ready.recipes.firstOrNull { it.comboKey == comboKey }?.primaryName
            } else {
                null
            }

            val historyDigest = ledgerRepository?.buildSqlTelemetryDigest(currentUserId, progression)
                ?: buildFallbackSqlDigest(ready.elements, progression)

            val draftResult = if (isSandbox && !isOnlineCheck()) {
                Result.success(
                    OfflineReactionEngine.synthesizeOffline(
                        reactants = reactants,
                        condition = condition,
                        chamber = chamber,
                        activeWorld = activeWorld,
                        room = room,
                        catalyst = catalyst,
                        cradleState = cradleState,
                        equippedRelic = equippedRelic
                    )
                )
            } else {
                val aiAttempt = aiRepository.synthesize(
                    reactants = reactants,
                    condition = condition,
                    universe = ready.universe,
                    chamber = chamber,
                    room = room,
                    activeWorld = activeWorld,
                    interplanetaryUnlocked = checkpoint.unlocked,
                    progression = progression,
                    sqlHistoryDigest = historyDigest,
                    excludedResultName = excludedName,
                    isMutationUpdate = mutateVariant,
                    catalyst = catalyst,
                    solarSystemState = solarState,
                    civilizationCradle = cradleState,
                    equippedRelic = equippedRelic,
                    onPartialName = { forgedName ->
                        _interactive.update {
                            if (it.isSynthesizing) {
                                it.copy(synthesizingLiveLabel = "Forged $forgedName • Writing Codex...")
                            } else {
                                it
                            }
                        }
                    }
                )
                if (isSandbox && aiAttempt.isFailure && isLikelyOfflineFailure(aiAttempt.exceptionOrNull())) {
                    Result.success(
                        OfflineReactionEngine.synthesizeOffline(
                            reactants = reactants,
                            condition = condition,
                            chamber = chamber,
                            activeWorld = activeWorld,
                            room = room,
                            catalyst = catalyst,
                            cradleState = cradleState,
                            equippedRelic = equippedRelic
                        )
                    )
                } else {
                    aiAttempt
                }
            }

            draftResult.fold(
                onSuccess = { draft ->
                    val existingSlugs = ready.elements.map { it.element.slug }.toSet()
                    val isMutationUpdate = mutateVariant && ready.recipes.any { it.comboKey == comboKey }
                    val persistResult = forgeRepository.recordSynthesis(
                        userId = currentUserId,
                        universe = ready.universe,
                        existingElementSlugs = existingSlugs,
                        comboKey = comboKey,
                        condition = condition,
                        reactants = reactants,
                        draft = draft,
                        isMutationUpdate = isMutationUpdate,
                        chamber = chamber,
                        room = room,
                        activeWorld = activeWorld,
                        activeEpoch = progression.currentEpoch.level,
                        catalyst = catalyst
                    )
                    persistResult.fold(
                        onSuccess = { outcome ->
                            val statsUpdate = buildMap {
                                outcome.primary.globalStat?.let { put(outcome.primary.element.slug, it) }
                                outcome.byproducts.forEach { (bp, _) ->
                                    bp.globalStat?.let { put(bp.element.slug, it) }
                                }
                            }
                            globalStatsCache.update { it + statsUpdate }
                            SoundHapticsEngine.playDiscoveryChime(
                                outcome.primary.isPurpleMythical || outcome.primary.isGoldFirstDiscovery || outcome.primaryIsNew
                            )
                            applyOutcomeToState(outcome)
                            viewModelScope.launch(Dispatchers.IO) {
                                ledgerRepository?.recordSynthesis(
                                    userId = currentUserId,
                                    comboKey = comboKey,
                                    reactants = reactants,
                                    primary = outcome.primary,
                                    byproducts = outcome.byproducts.map { it.first },
                                    condition = condition,
                                    chamber = chamber,
                                    wasRecalled = false
                                )
                            }
                            val updatedElements = if (ready.elements.any { it.element.slug == outcome.primary.element.slug }) {
                                ready.elements
                            } else {
                                ready.elements + outcome.primary
                            }
                            evaluateIncidentsNow(
                                elements = updatedElements,
                                lastReactants = reactants,
                                lastCatalyst = catalyst,
                                lastOutcome = outcome,
                                notifyOs = true
                            )
                            evaluateUnlocksAndDynamicAchievement(
                                reactants = reactants,
                                outcome = outcome,
                                condition = condition,
                                chamber = chamber,
                                universe = ready.universe,
                                previousElements = ready.elements,
                                previousRecipes = ready.recipes
                            )
                        },
                        onFailure = { err ->
                            _interactive.update {
                                it.copy(
                                    isSynthesizing = false,
                                    synthesizingLiveLabel = null,
                                    transientError = err.localizedMessage ?: "Failed to save reaction to your Codex."
                                )
                            }
                        }
                    )
                },
                onFailure = { err ->
                    _interactive.update {
                        it.copy(
                            isSynthesizing = false,
                            synthesizingLiveLabel = null,
                            transientError = err.localizedMessage ?: "Crucible AI synthesis failed."
                        )
                    }
                }
            )
        }
    }

    private fun applyOutcomeToState(outcome: ReactionOutcome) {
        _interactive.update { state ->
            val nextSlots = if (state.chainReactEnabled) {
                List(state.combineMode.slotCount) { idx ->
                    if (idx == 0) outcome.primary.element else null
                }
            } else {
                List(state.combineMode.slotCount) { null }
            }
            val reactionSpike = when {
                outcome.primary.isPurpleMythical && outcome.primaryIsNew -> 14f
                outcome.primary.isGoldFirstDiscovery && outcome.primaryIsNew -> 10f
                outcome.condition == ForgeCondition.QUANTUM_CHAOS || state.activeChamber == ForgeChamber.PARADOX -> 18f
                outcome.primaryIsNew -> 7f
                else -> 0f
            }
            val nextSpike = if (reactionSpike > 0f) {
                (state.improbabilitySpikePercent * 0.55f + reactionSpike).coerceAtMost(35f)
            } else {
                (state.improbabilitySpikePercent * 0.5f).let { if (it < 0.8f) 0f else it }
            }
            state.copy(
                isSynthesizing = false,
                synthesizingLiveLabel = null,
                latestOutcome = outcome,
                selectedSlots = nextSlots,
                collisionPulseKey = state.collisionPulseKey + 1,
                improbabilitySpikePercent = nextSpike,
                lastDetectorTelemetry = outcome.detectorTelemetry,
                transientError = null
            )
        }
    }

    private fun evaluateUnlocksAndDynamicAchievement(
        reactants: List<DiscoveredElement>,
        outcome: ReactionOutcome,
        condition: ForgeCondition,
        chamber: ForgeChamber,
        universe: UserUniverse,
        previousElements: List<EnrichedElement>,
        previousRecipes: List<CraftRecipe>
    ) {
        val updatedElements = if (previousElements.any { it.element.slug == outcome.primary.element.slug }) {
            previousElements
        } else {
            previousElements + outcome.primary
        }
        val eval = EvolutionMetrics.evaluateEvolution(updatedElements, previousRecipes, outcome.primary)
        val milestoneAchievements = EvolutionMetrics.evaluateAchievements(updatedElements, previousRecipes, eval)
        val dynList = _interactive.value.dynamicAchievements
        val rank = BureauDossierEvaluator.evaluateClearanceRank(
            elements = updatedElements,
            recipes = previousRecipes,
            achievements = milestoneAchievements,
            dynamicAchievements = dynList,
            kardashev = eval
        )

        val newlyUnlocked = milestoneAchievements.filter { it.unlocked && it.id !in seenUnlockIds }
        val newlyPromoted = rank.level > highestSeenClearanceLevel

        if (newlyUnlocked.isNotEmpty()) {
            seenUnlockIds.addAll(newlyUnlocked.map { it.id })
        }
        if (newlyPromoted) {
            highestSeenClearanceLevel = rank.level
        }

        if (newlyUnlocked.isNotEmpty() || newlyPromoted) {
            viewModelScope.launch {
                dossierStore?.recordSeenProgress(currentUserId, seenUnlockIds, highestSeenClearanceLevel)
            }
            val egg = newlyUnlocked.firstOrNull { it.isEasterEgg }
            val topAch = egg ?: newlyUnlocked.firstOrNull()
            val alert = when {
                topAch != null -> NovaFieldAlert(
                    id = "alert_${topAch.id}",
                    badge = if (topAch.isEasterEgg) "🥚 SECRET EASTER EGG" else "🏆 ACHIEVEMENT UNLOCKED",
                    title = topAch.title,
                    detail = if (newlyPromoted) {
                        "Rank Up -> ${rank.badgeLabel} (${rank.rankTitle})! Relic ${topAch.relicEmoji} ${topAch.relicName} ready."
                    } else {
                        "Relic ${topAch.relicEmoji} ${topAch.relicName} unlocked for Workbench!"
                    },
                    emoji = topAch.emoji,
                    accent = topAch.accent
                )
                else -> NovaFieldAlert(
                    id = "rank_${rank.level}",
                    badge = "🎖️ CLEARANCE PROMOTION",
                    title = "${rank.badgeLabel} • ${rank.rankTitle}",
                    detail = "${rank.experimenterClass.emoji} Class: ${rank.experimenterClass.title} — New Bureau Dossier & UI privileges!",
                    emoji = rank.experimenterClass.emoji,
                    accent = MoltenGold
                )
            }
            _interactive.update { it.copy(novaFieldAlert = alert) }
        }

        // Trigger on-the-fly AI Dynamic Achievement for novel or cross-scale reactions
        val shouldAuditDynamic = !outcome.wasRecalled && (
            outcome.primaryIsNew ||
                reactants.map { it.scaleTier }.distinct().size >= 2 ||
                condition != ForgeCondition.AMBIENT ||
                chamber == ForgeChamber.PARADOX
            )
        if (shouldAuditDynamic) {
            viewModelScope.launch {
                val existingTitles = (dynList.map { it.title } + milestoneAchievements.map { it.title }).toSet()
                val dynamicResult = if (isSandbox && !isOnlineCheck()) {
                    Result.success(
                        OfflineReactionEngine.synthesizeOfflineDynamicAchievement(
                            reactants = reactants,
                            resultElement = outcome.primary.element,
                            chamber = chamber,
                            condition = condition,
                            comboKey = outcome.comboKey,
                            universeSeed = universe.universeSeed,
                            existingTitles = existingTitles
                        )
                    )
                } else {
                    val online = aiRepository.evaluateDynamicAchievement(
                        reactants = reactants,
                        resultElement = outcome.primary.element,
                        chamber = chamber,
                        condition = condition,
                        comboKey = outcome.comboKey,
                        universeSeed = universe.universeSeed,
                        discoveryTotal = updatedElements.size,
                        existingTitles = existingTitles
                    )
                    if (isSandbox && online.isFailure && isLikelyOfflineFailure(online.exceptionOrNull())) {
                        Result.success(
                            OfflineReactionEngine.synthesizeOfflineDynamicAchievement(
                                reactants = reactants,
                                resultElement = outcome.primary.element,
                                chamber = chamber,
                                condition = condition,
                                comboKey = outcome.comboKey,
                                universeSeed = universe.universeSeed,
                                existingTitles = existingTitles
                            )
                        )
                    } else {
                        online
                    }
                }
                dynamicResult.getOrNull()?.let { created ->
                    dossierStore?.appendDynamicAchievement(currentUserId, created)
                    _interactive.update { state ->
                        val deduped = if (state.dynamicAchievements.any { it.id == created.id || it.title.equals(created.title, ignoreCase = true) }) {
                            state.dynamicAchievements
                        } else {
                            (listOf(created) + state.dynamicAchievements).take(18)
                        }
                        val nextAlert = state.novaFieldAlert ?: NovaFieldAlert(
                            id = created.id,
                            badge = if (created.isAnomaly) "🌀 NOVA ANOMALY BADGE" else "✨ DYNAMIC ACHIEVEMENT",
                            title = created.title,
                            detail = "${created.description} Relic: ${created.relicEmoji} ${created.relicName}",
                            emoji = created.emoji,
                            accent = if (created.isAnomaly) PlasmaRose else IonCyan
                        )
                        state.copy(
                            dynamicAchievements = deduped,
                            novaFieldAlert = nextAlert
                        )
                    }
                }
            }
        }
    }

    fun dismissNovaAlert() {
        _interactive.update { it.copy(novaFieldAlert = null) }
    }

    fun setBureauDossierVisible(visible: Boolean) {
        _interactive.update { it.copy(showBureauDossierSheet = visible) }
    }

    fun setSqlLedgerVisible(visible: Boolean) {
        _interactive.update { it.copy(showSqlLedgerSheet = visible) }
    }

    fun setLedgerSortMode(sortMode: LedgerSortMode) {
        _ledgerSortMode.value = sortMode
        _interactive.update { it.copy(ledgerSortMode = sortMode) }
    }

    fun selectVisualAura(aura: CrucibleVisualAura) {
        _interactive.update { it.copy(activeVisualAura = aura) }
        viewModelScope.launch {
            dossierStore?.saveSelectedAura(currentUserId, aura)
        }
    }

    fun setCodexTimelineMode(timelineMode: Boolean) {
        _interactive.update { it.copy(codexTimelineMode = timelineMode) }
    }

    fun openCoinDialog(target: EnrichedElement) {
        _interactive.update { it.copy(coiningTarget = target, transientError = null) }
    }

    fun dismissCoinDialog() {
        _interactive.update { it.copy(coiningTarget = null, isCoiningElement = false) }
    }

    fun renameDiscoveredElement(target: EnrichedElement, newName: String) {
        val ready = universeState.value as? UniverseStreamState.Ready ?: return
        val cleanName = newName.trim().take(64)
        if (cleanName.isBlank() || _interactive.value.isCoiningElement) return
        viewModelScope.launch {
            _interactive.update { it.copy(isCoiningElement = true, transientError = null) }
            val result = forgeRepository.renameElement(
                userId = currentUserId,
                universe = ready.universe,
                element = target.element,
                newName = cleanName
            )
            result.fold(
                onSuccess = { updatedEnriched ->
                    updatedEnriched.globalStat?.let { stat ->
                        globalStatsCache.update { it + (updatedEnriched.element.slug to stat) }
                    }
                    ledgerRepository?.renameElementStat(
                        userId = currentUserId,
                        slug = updatedEnriched.element.slug,
                        newName = updatedEnriched.element.name
                    )
                    _interactive.update { state ->
                        val refreshedOutcome = state.latestOutcome?.let { out ->
                            if (out.primary.element.slug == updatedEnriched.element.slug) {
                                out.copy(primary = updatedEnriched)
                            } else {
                                out
                            }
                        }
                        val refreshedInspected = state.inspectedElement?.let { ins ->
                            if (ins.element.slug == updatedEnriched.element.slug) updatedEnriched else ins
                        }
                        val refreshedSlots = state.selectedSlots.map { slot ->
                            if (slot?.slug == updatedEnriched.element.slug) updatedEnriched.element else slot
                        }
                        state.copy(
                            isCoiningElement = false,
                            coiningTarget = null,
                            latestOutcome = refreshedOutcome,
                            inspectedElement = refreshedInspected,
                            selectedSlots = refreshedSlots
                        )
                    }
                },
                onFailure = { err ->
                    _interactive.update {
                        it.copy(
                            isCoiningElement = false,
                            transientError = err.localizedMessage ?: "Could not rename this discovery."
                        )
                    }
                }
            )
        }
    }

    fun loadRecipeIntoCrucible(recipe: CraftRecipe) {
        val ready = universeState.value as? UniverseStreamState.Ready ?: return
        val available = ready.elements.map { it.element }
        val resolved = recipe.ingredientNames.mapNotNull { req ->
            available.firstOrNull { it.name.equals(req, ignoreCase = true) }
                ?: available.firstOrNull { it.slug == ForgeIds.slugify(req) }
                ?: CornerAnchor.entries.firstOrNull { it.label.equals(req, ignoreCase = true) }?.toDiscoveredElement()
        }
        if (resolved.size < 2) {
            _interactive.update {
                it.copy(
                    inspectedElement = null,
                    transientError = "Could not load all reactants for ${recipe.primaryName}."
                )
            }
            return
        }

        val matchedRoom = ForgeRoom.entries.firstOrNull { rm ->
            rm != ForgeRoom.MAIN && recipe.comboKey.contains("__${rm.id}")
        } ?: ForgeRoom.MAIN
        val restoredCatalyst = RoomCatalyst.fromId(recipe.condition, matchedRoom)
        val condition = restoredCatalyst.legacyCondition
        val matchedChamber = ForgeChamber.entries.firstOrNull { ch ->
            ch != ForgeChamber.MATTER && recipe.comboKey.contains("__${ch.id}")
        } ?: ForgeChamber.MATTER
        val worldMatch = if (matchedChamber == ForgeChamber.CIVILIZATION) {
            val suffix = recipe.comboKey.substringAfter("__civilization__", "")
                .substringBefore("__")
            suffix.takeIf { it.isNotBlank() }
        } else {
            null
        }
        val progression = CosmicProgressionEvaluator.evaluate(ready.elements, ready.recipes)
        val rawMode = CombineMode.forSlotCount(resolved.size)
        if (rawMode.slotCount > progression.maxSlots) {
            _interactive.update {
                it.copy(
                    inspectedElement = null,
                    transientError = CosmicProgressionEvaluator.slotLockedReason(rawMode.slotCount, progression)
                )
            }
            return
        }
        val targetRoom = if (progression.isRoomUnlocked(matchedRoom)) matchedRoom else _interactive.value.activeRoom
        val targetChamber = if (matchedChamber in progression.currentEpoch.unlockedChambers) {
            matchedChamber
        } else {
            _interactive.value.activeChamber
        }

        _interactive.update { state ->
            state.copy(
                combineMode = rawMode,
                selectedSlots = resolved.take(rawMode.slotCount),
                selectedCondition = condition,
                selectedCatalystByRoom = state.selectedCatalystByRoom + (restoredCatalyst.room to restoredCatalyst),
                activeRoom = targetRoom,
                activeChamber = targetChamber,
                activeWorldSlug = worldMatch ?: state.activeWorldSlug,
                inspectedElement = null,
                whatIfPreview = null,
                transientError = null
            )
        }
    }

    fun dismissOutcome() {
        _interactive.update { it.copy(latestOutcome = null) }
    }

    fun dismissError() {
        _interactive.update { it.copy(transientError = null) }
    }

    fun updateSearchQuery(query: String) {
        _interactive.update { it.copy(searchQuery = query) }
    }

    fun selectRarityFilter(rarity: RarityTier?) {
        _interactive.update { state ->
            state.copy(selectedRarityFilter = if (state.selectedRarityFilter == rarity) null else rarity)
        }
    }

    fun selectScaleFilter(scale: ScaleTier?) {
        _interactive.update { state ->
            state.copy(selectedScaleFilter = if (state.selectedScaleFilter == scale) null else scale)
        }
    }

    fun selectTagFilter(tag: String?) {
        _interactive.update { state ->
            state.copy(selectedTagFilter = if (state.selectedTagFilter == tag) null else tag)
        }
    }

    fun clearCodexFilters() {
        _interactive.update { state ->
            state.copy(
                selectedRarityFilter = null,
                selectedScaleFilter = null,
                selectedTagFilter = null,
                searchQuery = ""
            )
        }
    }

    fun toggleCodexSortOrder() {
        _interactive.update { it.copy(codexShowNewestFirst = !it.codexShowNewestFirst) }
    }

    fun toggleTraySortOrder() {
        _interactive.update { it.copy(trayShowNewestFirst = !it.trayShowNewestFirst) }
    }

    fun sparkRandomCombo() {
        val ready = universeState.value as? UniverseStreamState.Ready ?: return
        val state = _interactive.value
        val checkpoint = ForgeWorlds.evaluateCheckpoint(ready.elements)
        val pool = if (checkpoint.unlocked) {
            ready.elements.map { it.element }
        } else {
            ready.elements.map { it.element }.filter { el ->
                val worldTag = ForgeWorlds.extractWorldTag(el)
                worldTag == null || worldTag == state.activeWorldSlug
            }
        }
        if (pool.size < 2) return
        val needed = state.combineMode.slotCount
        val shuffled = pool.shuffled()
        val picked = List(needed) { idx -> shuffled[idx % shuffled.size] }
        _interactive.update {
            it.copy(
                selectedSlots = picked,
                transientError = null
            )
        }
    }

    fun inspectElement(element: EnrichedElement?) {
        _interactive.update { it.copy(inspectedElement = element) }
    }

    fun setCosmicLensSheetVisible(visible: Boolean) {
        _interactive.update { it.copy(showCosmicLensSheet = visible) }
    }

    fun setHistoryWallVisible(visible: Boolean) {
        _interactive.update { it.copy(showHistoryWallSheet = visible) }
    }

    fun openWorkbench(baseElement: DiscoveredElement? = null, relic: DiscoveryAchievement? = null) {
        val ready = universeState.value as? UniverseStreamState.Ready
        val state = _interactive.value
        val fallbackBase = baseElement
            ?: state.selectedSlots.firstOrNull { it != null && !it.tags.contains("relic") }
            ?: ready?.elements?.lastOrNull()?.element
        val fallbackRelic = relic ?: state.workbenchSelectedRelic ?: ready?.let { r ->
            val eval = EvolutionMetrics.evaluateEvolution(r.elements, r.recipes, state.latestOutcome?.primary)
            val allAchievements = EvolutionMetrics.evaluateAchievements(r.elements, r.recipes, eval) +
                state.dynamicAchievements.map { it.toDiscoveryAchievement() }
            allAchievements.firstOrNull { it.unlocked }
        }
        _interactive.update {
            it.copy(
                showWorkbenchSheet = true,
                workbenchBaseElement = fallbackBase,
                workbenchSelectedRelic = fallbackRelic,
                transientError = null
            )
        }
    }

    fun closeWorkbench() {
        _interactive.update { it.copy(showWorkbenchSheet = false) }
    }

    fun selectWorkbenchBase(element: DiscoveredElement) {
        _interactive.update { it.copy(workbenchBaseElement = element) }
    }

    fun selectWorkbenchRelic(relic: DiscoveryAchievement) {
        _interactive.update { it.copy(workbenchSelectedRelic = relic) }
    }

    fun dockAchievementRelic(achievement: DiscoveryAchievement) {
        if (!achievement.unlocked) return
        dockElement(achievement.toRelicElement())
    }

    fun craftOnWorkbench(condition: ForgeCondition) {
        val state = _interactive.value
        val ready = universeState.value as? UniverseStreamState.Ready ?: return
        val base = state.workbenchBaseElement ?: ready.elements.lastOrNull()?.element ?: return
        val relic = state.workbenchSelectedRelic?.takeIf { it.unlocked } ?: return
        _interactive.update {
            it.copy(
                combineMode = CombineMode.TWO,
                selectedCondition = condition,
                selectedSlots = listOf(base, relic.toRelicElement()),
                showWorkbenchSheet = false,
                transientError = null
            )
        }
        synthesize(mutateVariant = false)
    }

    fun setCompanionSheetVisible(visible: Boolean) {
        _interactive.update { it.copy(showCompanionSheet = visible, companionError = null) }
    }

    fun rotateNovaWindowManually() {
        val ready = universeState.value as? UniverseStreamState.Ready ?: return
        val currentWindow = _interactive.value.novaWindow
        val progression = CosmicProgressionEvaluator.evaluate(ready.elements, ready.recipes)
        viewModelScope.launch {
            val digest = ledgerRepository?.buildSqlTelemetryDigest(currentUserId, progression)
                ?: buildFallbackSqlDigest(ready.elements, progression)
            val brief = if (isSandbox && !isOnlineCheck()) {
                NovaContextCondenser.buildDeterministicBrief(
                    priorBrief = currentWindow.condensedBrief,
                    turns = currentWindow.turns,
                    sqlTelemetryDigest = digest,
                    progression = progression
                )
            } else {
                aiRepository.condenseNovaContext(
                    windowNumber = currentWindow.windowNumber,
                    priorBrief = currentWindow.condensedBrief,
                    turns = currentWindow.turns,
                    sqlTelemetryDigest = digest,
                    progression = progression
                )
            }
            val nextWindowNumber = currentWindow.windowNumber + 1
            val reason = "Condensed via History Archive into Window #$nextWindowNumber"
            ledgerRepository?.archiveOlderEventsForWindow(currentUserId, nextWindowNumber)
            ledgerRepository?.saveNovaWindowSnapshot(
                userId = currentUserId,
                windowNumber = nextWindowNumber,
                condensedSummary = brief,
                turnCount = 0,
                reason = reason
            )
            _interactive.update { state ->
                state.copy(
                    novaWindow = state.novaWindow.copy(
                        windowNumber = nextWindowNumber,
                        turns = emptyList(),
                        condensedBrief = brief,
                        lastHandoffNotice = reason
                    ),
                    companionError = null
                )
            }
        }
    }

    fun askCompanion(question: String) {
        val ready = universeState.value as? UniverseStreamState.Ready ?: return
        val state = _interactive.value
        if (state.isCompanionThinking) return
        val availableWorlds = ForgeWorlds.availableWorlds(ready.elements)
        val activeWorld = availableWorlds.firstOrNull { it.slug == state.activeWorldSlug } ?: ForgeWorlds.DEFAULT_WORLD
        val checkpoint = ForgeWorlds.evaluateCheckpoint(ready.elements)
        val progression = CosmicProgressionEvaluator.evaluate(ready.elements, ready.recipes)
        val elementList = ready.elements.map { it.element }
        val dockedReactants = state.selectedSlots.filterNotNull()

        viewModelScope.launch {
            _interactive.update { it.copy(isCompanionThinking = true, companionError = null) }
            val sqlDigest = ledgerRepository?.buildSqlTelemetryDigest(currentUserId, progression)
                ?: buildFallbackSqlDigest(ready.elements, progression)

            var activeWindow = _interactive.value.novaWindow
            // Auto-condense when window hits turn ceiling so context never bloats
            if (activeWindow.turns.size >= activeWindow.maxTurnsPerWindow) {
                val brief = if (isSandbox && !isOnlineCheck()) {
                    NovaContextCondenser.buildDeterministicBrief(
                        priorBrief = activeWindow.condensedBrief,
                        turns = activeWindow.turns,
                        sqlTelemetryDigest = sqlDigest,
                        progression = progression
                    )
                } else {
                    aiRepository.condenseNovaContext(
                        windowNumber = activeWindow.windowNumber,
                        priorBrief = activeWindow.condensedBrief,
                        turns = activeWindow.turns,
                        sqlTelemetryDigest = sqlDigest,
                        progression = progression
                    )
                }
                val nextNum = activeWindow.windowNumber + 1
                val notice = "Session condensed via History Archive -> Window #$nextNum"
                ledgerRepository?.archiveOlderEventsForWindow(currentUserId, nextNum)
                ledgerRepository?.saveNovaWindowSnapshot(
                    userId = currentUserId,
                    windowNumber = nextNum,
                    condensedSummary = brief,
                    turnCount = 0,
                    reason = notice
                )
                activeWindow = activeWindow.copy(
                    windowNumber = nextNum,
                    turns = emptyList(),
                    condensedBrief = brief,
                    lastHandoffNotice = notice
                )
                _interactive.update { it.copy(novaWindow = activeWindow) }
            }

            val topUsedSlugs = ledgerStats.value
                .sortedByDescending { it.timesUsedAsReactant }
                .take(15)
                .map { it.slug }

            val result = if (isSandbox && !isOnlineCheck()) {
                Result.success(buildOfflineCompanionResponse(elementList, progression, state.activeRoom))
            } else {
                val firstAttempt = aiRepository.consultCompanion(
                    question = question,
                    availableElements = elementList,
                    dockedReactants = dockedReactants,
                    activeCondition = state.selectedCondition,
                    universe = ready.universe,
                    chamber = state.activeChamber,
                    room = state.activeRoom,
                    activeWorld = activeWorld,
                    interplanetaryUnlocked = checkpoint.unlocked,
                    progression = progression,
                    sqlTelemetryDigest = sqlDigest,
                    topUsedSlugs = topUsedSlugs,
                    windowNumber = activeWindow.windowNumber,
                    condensedBrief = activeWindow.condensedBrief,
                    recentTurns = activeWindow.turns
                )
                if (firstAttempt.isSuccess) {
                    firstAttempt
                } else if (isSandbox && isLikelyOfflineFailure(firstAttempt.exceptionOrNull())) {
                    Result.success(buildOfflineCompanionResponse(elementList, progression, state.activeRoom))
                } else {
                    // AI faltered: condense state deterministically via History summary and hand off to a clean fresh window
                    val recoveryBrief = NovaContextCondenser.buildDeterministicBrief(
                        priorBrief = activeWindow.condensedBrief,
                        turns = activeWindow.turns,
                        sqlTelemetryDigest = sqlDigest,
                        progression = progression
                    )
                    val nextNum = activeWindow.windowNumber + 1
                    val handoffNotice = "AI faltered — condensed via History into fresh Window #$nextNum"
                    ledgerRepository?.archiveOlderEventsForWindow(currentUserId, nextNum)
                    ledgerRepository?.saveNovaWindowSnapshot(
                        userId = currentUserId,
                        windowNumber = nextNum,
                        condensedSummary = recoveryBrief,
                        turnCount = 0,
                        reason = handoffNotice
                    )
                    activeWindow = activeWindow.copy(
                        windowNumber = nextNum,
                        turns = emptyList(),
                        condensedBrief = recoveryBrief,
                        lastHandoffNotice = handoffNotice
                    )
                    _interactive.update { it.copy(novaWindow = activeWindow) }

                    val retryAttempt = aiRepository.consultCompanion(
                        question = question,
                        availableElements = elementList,
                        dockedReactants = dockedReactants,
                        activeCondition = state.selectedCondition,
                        universe = ready.universe,
                        chamber = state.activeChamber,
                        room = state.activeRoom,
                        activeWorld = activeWorld,
                        interplanetaryUnlocked = checkpoint.unlocked,
                        progression = progression,
                        sqlTelemetryDigest = sqlDigest,
                        topUsedSlugs = topUsedSlugs,
                        windowNumber = activeWindow.windowNumber,
                        condensedBrief = activeWindow.condensedBrief,
                        recentTurns = emptyList()
                    )
                    if (retryAttempt.isFailure && isLikelyOfflineFailure(retryAttempt.exceptionOrNull())) {
                        Result.success(buildOfflineCompanionResponse(elementList, progression, state.activeRoom))
                    } else {
                        retryAttempt
                    }
                }
            }

            result.fold(
                onSuccess = { response ->
                    val ownedNames = elementList.map { it.name.lowercase() }.toSet() +
                        CornerAnchor.entries.map { it.label.lowercase() }
                    val ownedSlugs = elementList.map { it.slug }.toSet() +
                        CornerAnchor.entries.map { it.id }
                    val annotatedResponse = response.copy(
                        suggestions = response.suggestions.map { suggestion ->
                            val missing = suggestion.reactantNames.filter { req ->
                                req.lowercase() !in ownedNames && ForgeIds.slugify(req) !in ownedSlugs
                            }
                            suggestion.copy(missingReactants = missing)
                        }
                    )
                    val updatedTurns = activeWindow.turns + NovaTurnRecord(
                        question = question,
                        reply = annotatedResponse.reply
                    )
                    val updatedWindow = activeWindow.copy(turns = updatedTurns)
                    ledgerRepository?.saveNovaWindowSnapshot(
                        userId = currentUserId,
                        windowNumber = updatedWindow.windowNumber,
                        condensedSummary = updatedWindow.condensedBrief,
                        turnCount = updatedTurns.size,
                        reason = updatedWindow.lastHandoffNotice.orEmpty()
                    )
                    _interactive.update {
                        it.copy(
                            isCompanionThinking = false,
                            companionResponse = annotatedResponse,
                            novaWindow = updatedWindow
                        )
                    }
                },
                onFailure = { err ->
                    _interactive.update {
                        it.copy(
                            isCompanionThinking = false,
                            companionError = err.localizedMessage ?: "Companion request failed."
                        )
                    }
                }
            )
        }
    }

    private fun buildFallbackSqlDigest(
        elements: List<EnrichedElement>,
        progression: ProgressionSnapshot
    ): String {
        val sample = elements.takeLast(6).joinToString(", ") { it.element.name }
        return "Inventory(${elements.size} items) | Uncommon+:${progression.uncommonPlusCount}, Rare+:${progression.rarePlusCount} | Recent: $sample"
    }

    private fun isLikelyOfflineFailure(error: Throwable?): Boolean {
        if (!isOnlineCheck()) return true
        val chain = generateSequence(error) { it.cause }.toList()
        return chain.any { t ->
            val name = t::class.java.simpleName.lowercase()
            val msg = t.message.orEmpty().lowercase()
            t is TimeoutCancellationException ||
                t is java.io.IOException ||
                name.contains("unknownhost") ||
                name.contains("connect") ||
                name.contains("socket") ||
                name.contains("timeout") ||
                name.contains("eof") ||
                msg.contains("unable to resolve host") ||
                msg.contains("timed out") ||
                msg.contains("timeout") ||
                msg.contains("network") ||
                msg.contains("offline") ||
                msg.contains("connection reset")
        }
    }

    private fun buildOfflineCompanionResponse(
        available: List<DiscoveredElement>,
        progression: ProgressionSnapshot,
        activeRoom: ForgeRoom = ForgeRoom.MAIN
    ): CompanionResponse {
        val names = available.map { it.name.lowercase() }.toSet()
        val suggestions = buildList {
            if ("caveman grunts" in names && "mouth" in names) {
                add(
                    CompanionComboSuggestion(
                        title = "Invent Yelling!",
                        reactantNames = listOf("Caveman Grunts", "Mouth"),
                        recommendedCondition = ForgeCondition.AMBIENT,
                        reason = "Combine Caveman Grunts with Mouth to evolve from vocal grunts to pure Yelling."
                    )
                )
            }
            if ("hands" in names && ("human" in names || progression.foundingSentientBeing != null)) {
                val beingName = progression.foundingSentientBeing?.name ?: "Human"
                add(
                    CompanionComboSuggestion(
                        title = "First Gesture: Waving",
                        reactantNames = listOf("Hands", beingName),
                        recommendedCondition = ForgeCondition.AMBIENT,
                        reason = "Pair Hands with a Sentient Being to discover Waving."
                    )
                )
            }
            if (progression.maxSlots >= 3 && "fish" in names && "feet" in names && "shoes" in names) {
                add(
                    CompanionComboSuggestion(
                        title = "Mythical Bipedal Fish (3x)",
                        reactantNames = listOf("Fish", "Feet", "Shoes"),
                        recommendedCondition = ForgeCondition.AMBIENT,
                        reason = "Gives Fish a straight spine and stylish shoes — though gills still demand swimming!"
                    )
                )
            }
            if (progression.maxSlots >= 4 &&
                "carbon" in names && "hydrogen" in names && "nitrogen" in names && "oxygen" in names
            ) {
                add(
                    CompanionComboSuggestion(
                        title = "CHON Genesis (4x)",
                        reactantNames = listOf("Carbon", "Hydrogen", "Nitrogen", "Oxygen"),
                        recommendedCondition = ForgeCondition.AMBIENT,
                        reason = "Fuse all four organic CHON elements in 4-slot mode to synthesize Human."
                    )
                )
            }
            if ("proton" in names && "electron" in names) {
                add(
                    CompanionComboSuggestion(
                        title = "Forge Hydrogen Atom",
                        reactantNames = listOf("Proton", "Electron"),
                        recommendedCondition = ForgeCondition.AMBIENT,
                        reason = "Binds a proton and electron into Hydrogen plus a Photon byproduct."
                    )
                )
            }
            if ("atoms" in names && "matter" in names) {
                add(
                    CompanionComboSuggestion(
                        title = "Bond Molecular Matter",
                        reactantNames = listOf("Atoms", "Matter"),
                        recommendedCondition = ForgeCondition.AMBIENT,
                        reason = "In Matter it bonds Molecules; in Solar System / Planets (Epoch II+) it forms an Ocean World."
                    )
                )
            }
            if ("human" in names && "matter" in names) {
                add(
                    CompanionComboSuggestion(
                        title = "Measure Metric Walking (km)",
                        reactantNames = listOf("Human", "Matter"),
                        recommendedCondition = ForgeCondition.AMBIENT,
                        reason = "Switch to the Movement chamber to unlock Walking (~5 km/h) and Kilometer metrics."
                    )
                )
            }
        }
        val roomFlavor = when (activeRoom) {
            ForgeRoom.SOLAR_SYSTEM -> "Your Solar System bay is calibrated — toss Stars and Worlds into orbit!"
            ForgeRoom.CIVILIZATION -> "Founding society with ${progression.foundingSentientBeing?.name ?: "your beings"} — try limbs, tools, or goofy laws!"
            ForgeRoom.CONCEPTS -> "Words & Concepts is humming with Caveman Grunts — anything from Yelling to Bipedal Fish is fair game!"
            ForgeRoom.MAIN -> "Anything goes in the Main Room! Try real science, places, limbs, or culinary 5-slot combos."
        }
        return CompanionResponse(
            reply = "${progression.currentEpoch.shortLabel} (${progression.maxSlots} slots unlocked): ${progression.nextStepPrompt}\n\n$roomFlavor",
            suggestions = suggestions
        )
    }

    fun loadSuggestedCombo(suggestion: CompanionComboSuggestion) {
        val ready = universeState.value as? UniverseStreamState.Ready ?: return
        val progression = CosmicProgressionEvaluator.evaluate(ready.elements, ready.recipes)
        val available = ready.elements.map { it.element }
        val resolved = suggestion.reactantNames.mapNotNull { requested ->
            available.firstOrNull { it.name.equals(requested, ignoreCase = true) }
                ?: available.firstOrNull { it.slug == ForgeIds.slugify(requested) }
                ?: CornerAnchor.entries.firstOrNull { it.label.equals(requested, ignoreCase = true) }?.toDiscoveredElement()
        }
        if (suggestion.missingReactants.isNotEmpty() || resolved.size < suggestion.reactantNames.size || resolved.size < 2) {
            val missingLabel = suggestion.missingReactants.takeIf { it.isNotEmpty() }?.joinToString(", ")
                ?: "some suggested reactants"
            _interactive.update {
                it.copy(
                    showCompanionSheet = false,
                    transientError = "Craft $missingLabel first before loading '${suggestion.title}'."
                )
            }
            return
        }
        val mode = CombineMode.forSlotCount(resolved.size)
        if (mode.slotCount > progression.maxSlots) {
            _interactive.update {
                it.copy(
                    showCompanionSheet = false,
                    transientError = CosmicProgressionEvaluator.slotLockedReason(mode.slotCount, progression)
                )
            }
            return
        }
        val slots = resolved.take(mode.slotCount)
        _interactive.update {
            it.copy(
                combineMode = mode,
                selectedCondition = suggestion.recommendedCondition,
                selectedSlots = slots,
                showCompanionSheet = false,
                transientError = null
            )
        }
    }

    fun saveCosmicLens(lens: ThematicLens, interests: String) {
        viewModelScope.launch {
            _interactive.update { it.copy(isSavingLens = true) }
            val result = forgeRepository.updateCosmicLens(currentUserId, lens, interests)
            result.fold(
                onSuccess = {
                    _interactive.update { it.copy(isSavingLens = false, showCosmicLensSheet = false) }
                },
                onFailure = { err ->
                    _interactive.update {
                        it.copy(
                            isSavingLens = false,
                            transientError = err.localizedMessage ?: "Failed to update Cosmic Lens."
                        )
                    }
                }
            )
        }
    }

    fun toggleTelemetryDrawer() {
        _interactive.update { it.copy(telemetryDrawerExpanded = !it.telemetryDrawerExpanded) }
    }

    fun setAudioHapticsEnabled(enabled: Boolean) {
        SoundHapticsEngine.enabled = enabled
        _interactive.update { it.copy(audioHapticsEnabled = enabled) }
        viewModelScope.launch {
            dossierStore?.setAudioHapticsEnabled(currentUserId, enabled)
        }
    }

    fun setQuietIncidentsEnabled(enabled: Boolean) {
        _interactive.update { it.copy(quietIncidentsEnabled = enabled) }
        viewModelScope.launch {
            dossierStore?.setQuietIncidents(currentUserId, enabled)
        }
    }

    fun equipPhilosophicalRelic(slug: String?) {
        _interactive.update { it.copy(equippedRelicSlug = slug) }
        viewModelScope.launch {
            dossierStore?.saveEquippedRelicSlug(currentUserId, slug)
        }
    }

    fun toggleStarElement(slug: String) {
        _interactive.update { state ->
            val next = if (slug in state.starredSlugs) state.starredSlugs - slug else state.starredSlugs + slug
            state.copy(starredSlugs = next)
        }
        viewModelScope.launch {
            dossierStore?.toggleStarredSlug(currentUserId, slug)
        }
    }

    fun selectTrayBucket(bucket: TrayBucket) {
        _interactive.update { it.copy(selectedTrayBucket = bucket, selectedDynamicTopicTag = null) }
    }

    fun selectDynamicTopicTag(tag: String?) {
        _interactive.update { state ->
            val toggled = if (state.selectedDynamicTopicTag == tag) null else tag
            state.copy(selectedDynamicTopicTag = toggled)
        }
    }

    fun toggleDossierProbeArmed() {
        _interactive.update { it.copy(isDossierProbeArmed = !it.isDossierProbeArmed) }
    }

    fun openItemDossier(enriched: EnrichedElement) {
        _interactive.update { it.copy(isDossierProbeArmed = false) }
        viewModelScope.launch {
            val cachedEntity = ledgerRepository?.getItemDossier(enriched.element.slug)
            val cachedScp = cachedEntity?.let {
                ScpFieldDossier(
                    slug = it.slug,
                    elementName = it.elementName,
                    containmentClass = it.containmentClass,
                    observationProtocols = it.observationProtocols,
                    redactedTelemetry = it.redactedTelemetry,
                    interceptedLog = it.interceptedLog,
                    isAnomaly = it.isAnomaly,
                    generatedByModel = it.generatedByModel,
                    createdAtMs = it.createdAtMs
                )
            }
            val latestOutcome = _interactive.value.latestOutcome
            val noteFromOutcome = if (latestOutcome?.primary?.element?.slug == enriched.element.slug &&
                latestOutcome.novaNote.isNotBlank()
            ) {
                latestOutcome.novaNote
            } else {
                buildNovaDossierNote(enriched)
            }
            val credit = enriched.firstDiscovererLabel ?: "Cataloged by $currentDisplayName"
            val blurb = ItemDossierBlurb(
                element = enriched,
                lore = enriched.element.lore.ifBlank { "Cataloged specimen inside Observatory-09 Crucible." },
                recipeLineage = enriched.element.recipeFormula.ifBlank { "Primordial Origin" },
                discoveryCredit = credit,
                novaFieldNote = noteFromOutcome,
                scpFile = cachedScp
            )
            _interactive.update { it.copy(activeDossierItem = blurb, isGeneratingScpFile = false) }
        }
    }

    fun dismissItemDossier() {
        _interactive.update { it.copy(activeDossierItem = null, isGeneratingScpFile = false) }
    }

    fun commissionScpFieldFile(enriched: EnrichedElement) {
        val ready = universeState.value as? UniverseStreamState.Ready ?: return
        if (_interactive.value.isGeneratingScpFile) return
        val availableWorlds = ForgeWorlds.availableWorlds(ready.elements)
        val activeWorld = availableWorlds.firstOrNull { it.slug == _interactive.value.activeWorldSlug }
            ?: ForgeWorlds.DEFAULT_WORLD
        val reactantHint = enriched.element.recipeFormula.ifBlank { "Primordial Corner Origin" }

        viewModelScope.launch {
            _interactive.update { it.copy(isGeneratingScpFile = true) }
            val result = if (isSandbox && !isOnlineCheck()) {
                Result.success(
                    OfflineReactionEngine.buildOfflineScpFieldDossier(
                        element = enriched,
                        reactantHint = reactantHint,
                        activeWorld = activeWorld
                    )
                )
            } else {
                val aiAttempt = aiRepository.generateScpFieldDossier(
                    element = enriched,
                    universeSeed = ready.universe.universeSeed,
                    activeWorld = activeWorld,
                    reactantHint = reactantHint
                )
                if (isSandbox && aiAttempt.isFailure && isLikelyOfflineFailure(aiAttempt.exceptionOrNull())) {
                    Result.success(
                        OfflineReactionEngine.buildOfflineScpFieldDossier(
                            element = enriched,
                            reactantHint = reactantHint,
                            activeWorld = activeWorld
                        )
                    )
                } else {
                    aiAttempt
                }
            }
            result.fold(
                onSuccess = { scp ->
                    ledgerRepository?.saveItemDossier(
                        ItemDossierEntity(
                            slug = scp.slug,
                            elementName = scp.elementName,
                            containmentClass = scp.containmentClass,
                            observationProtocols = scp.observationProtocols,
                            redactedTelemetry = scp.redactedTelemetry,
                            interceptedLog = scp.interceptedLog,
                            isAnomaly = scp.isAnomaly,
                            generatedByModel = scp.generatedByModel,
                            createdAtMs = scp.createdAtMs
                        )
                    )
                    _interactive.update { st ->
                        val updatedBlurb = st.activeDossierItem?.takeIf { it.element.element.slug == enriched.element.slug }
                            ?.copy(scpFile = scp)
                        st.copy(activeDossierItem = updatedBlurb, isGeneratingScpFile = false)
                    }
                },
                onFailure = { err ->
                    _interactive.update {
                        it.copy(
                            isGeneratingScpFile = false,
                            transientError = err.localizedMessage ?: "Failed to declassify SCP file."
                        )
                    }
                }
            )
        }
    }

    fun computeGhostSlotStatus(): GhostSlotStatus {
        val ready = universeState.value as? UniverseStreamState.Ready ?: return GhostSlotStatus.EMPTY
        val state = _interactive.value
        val reactants = state.selectedSlots.filterNotNull()
        if (reactants.size < state.combineMode.slotCount) return GhostSlotStatus.EMPTY
        val catalyst = state.activeCatalyst
        val hazard = detectPredictedHazard(reactants, catalyst, ready)
        if (hazard != null) return GhostSlotStatus.HAZARD
        val comboKey = ForgeIds.buildComboKey(
            slugs = reactants.map { it.slug },
            condition = catalyst.legacyCondition,
            chamber = state.activeChamber,
            activeWorldSlug = state.activeWorldSlug,
            room = state.activeRoom,
            catalyst = catalyst
        )
        return if (ready.recipes.any { it.comboKey == comboKey }) GhostSlotStatus.CHARTED else GhostSlotStatus.UNCHARTED
    }

    fun runWhatIfPreview() {
        val ready = universeState.value as? UniverseStreamState.Ready ?: return
        val state = _interactive.value
        val reactants = state.selectedSlots.filterNotNull()
        if (reactants.size < 2) {
            _interactive.update {
                it.copy(transientError = "Dock at least 2 reactants before running a What If probe.")
            }
            return
        }
        val catalyst = state.activeCatalyst
        val comboKey = ForgeIds.buildComboKey(
            slugs = reactants.map { it.slug },
            condition = catalyst.legacyCondition,
            chamber = state.activeChamber,
            activeWorldSlug = state.activeWorldSlug,
            room = state.activeRoom,
            catalyst = catalyst
        )
        val known = ready.recipes.firstOrNull { it.comboKey == comboKey }
        val hazard = detectPredictedHazard(reactants, catalyst, ready)
        val advice = when {
            hazard != null -> "Caution: ${hazard.second} Proceeding may trigger Bureau Incident ${hazard.first}."
            known != null -> "Already charted -> yields ${known.primaryEmoji} ${known.primaryName}. Try Mutate Variant or another catalyst for a fresh outcome!"
            else -> "Uncharted combination under ${catalyst.label}! Safe to synthesize — no planetary wipe hazards detected."
        }
        _interactive.update {
            it.copy(
                whatIfPreview = WhatIfPreview(
                    reactantNames = reactants.map { r -> r.name },
                    catalystLabel = catalyst.label,
                    isKnown = known != null,
                    knownResultName = known?.primaryName,
                    knownResultEmoji = known?.primaryEmoji,
                    hazardWarning = hazard?.second,
                    predictedIncidentCode = hazard?.first,
                    adviceText = advice
                )
            )
        }
    }

    fun dismissWhatIfPreview() {
        _interactive.update { it.copy(whatIfPreview = null) }
    }

    fun commissionCurrentSolarSystem(customName: String? = null) {
        val ready = universeState.value as? UniverseStreamState.Ready ?: return
        val state = _interactive.value
        val excludedSlugs = state.commissionedSystems.flatMap { it.archivedSlugs }.toSet()
        val solar = SolarSystemEvaluator.evaluate(ready.elements, excludedSlugs)
        if (!solar.canCommissionSystem) {
            _interactive.update {
                it.copy(transientError = "Requires at least 1 Star and 1 Goldilocks Planet to commission a Star Chart.")
            }
            return
        }
        val star = solar.stars.first()
        val goldilocks = solar.goldilocksPlanets.first()
        val progression = CosmicProgressionEvaluator.evaluate(ready.elements, ready.recipes)
        val systemIndex = state.commissionedSystems.size + 1
        val systemName = customName?.trim()?.take(36)?.takeIf { it.isNotBlank() }
            ?: "${star.element.name} System #${systemIndex}"
        val archivedSlugs = (solar.stars.map { it.element.slug } + solar.planets.map { it.element.element.slug }).distinct()
        val notableIncident = state.incidents.firstOrNull { it.isActive || it.isResolved }?.spec?.title
        val system = CommissionedStarSystem(
            id = "sys_${System.currentTimeMillis()}",
            name = systemName,
            starName = star.element.name,
            starEmoji = star.element.emoji,
            goldilocksPlanetName = goldilocks.element.element.name,
            goldilocksPlanetEmoji = goldilocks.element.element.emoji,
            planetCount = solar.planets.size,
            shieldedBiosphere = solar.shieldedBiosphere,
            dominantSpecies = progression.foundingSentientBeing?.name,
            notableIncident = notableIncident,
            archivedSlugs = archivedSlugs
        )
        val nextSystems = listOf(system) + state.commissionedSystems
        _interactive.update { it.copy(commissionedSystems = nextSystems, transientError = null) }
        viewModelScope.launch {
            dossierStore?.saveCommissionedSystem(currentUserId, system)
        }
        evaluateIncidentsNow(
            elements = ready.elements,
            lastReactants = lastReactionReactants,
            lastCatalyst = lastReactionCatalyst,
            lastOutcome = state.latestOutcome,
            notifyOs = false,
            commissionedOverride = nextSystems
        )
    }

    fun dismissIncidentBanner() {
        _interactive.update { it.copy(activeIncidentBanner = null) }
    }

    fun consumePendingOsNotification(code: String) {
        val current = persistedIncidentStates[code]
        if (current != null && !current.notifiedOs) {
            val updatedMap = persistedIncidentStates.toMutableMap()
            updatedMap[code] = current.copy(notifiedOs = true)
            persistedIncidentStates = updatedMap
            val list = updatedMap.values.toList()
            viewModelScope.launch {
                dossierStore?.saveIncidentStates(currentUserId, list)
            }
        }
        _interactive.update { st ->
            st.copy(
                pendingOsIncidentNotification = st.pendingOsIncidentNotification?.takeIf { it.code != code }
            )
        }
    }

    fun setPacketSheetVisible(visible: Boolean) {
        _interactive.update { it.copy(showPacketSheet = visible) }
    }

    fun setMuseumSheetVisible(visible: Boolean) {
        _interactive.update { it.copy(showMuseumSheet = visible) }
    }

    private fun detectPredictedHazard(
        reactants: List<DiscoveredElement>,
        catalyst: RoomCatalyst,
        ready: UniverseStreamState.Ready
    ): Pair<String, String>? {
        val progression = CosmicProgressionEvaluator.evaluate(ready.elements, ready.recipes)
        val cradle = CivilizationCradleEvaluator.evaluate(ready.elements, progression)
        if (_interactive.value.activeRoom == ForgeRoom.CIVILIZATION &&
            CivilizationCradleEvaluator.isPrematureGovernanceAttempt(reactants, catalyst, cradle)
        ) {
            return "INC-219" to "Premature governance before Subsistence + Shelter causes Anarchy."
        }
        val texts = reactants.map { "${it.slug} ${it.name}".lowercase() }
        val hasFood = texts.any { t ->
            listOf("food", "bread", "cake", "meat", "fruit", "soup", "cheese", "fish", "coffee", "tea").any { t.contains(it) }
        }
        val hasVoid = texts.any { t ->
            listOf("void", "black_hole", "singularity", "antimatter", "oblivion").any { t.contains(it) }
        }
        if (hasFood && hasVoid) {
            return "INC-307" to "Mixing snacks with Void/Black Hole risks a Culinary Singularity."
        }
        if (reactants.size >= 5 && (catalyst == RoomCatalyst.MAIN_CHAOS || catalyst == RoomCatalyst.CIV_EXISTENTIAL_CRISIS)) {
            return "INC-404" to "5 reactants under Chaos/Crisis triggers a Causality Pileup."
        }
        val excluded = _interactive.value.commissionedSystems.flatMap { it.archivedSlugs }.toSet()
        val solar = SolarSystemEvaluator.evaluate(ready.elements, excluded)
        if (_interactive.value.activeRoom == ForgeRoom.SOLAR_SYSTEM &&
            solar.stars.isNotEmpty() &&
            texts.any { it.contains("star") || it.contains("sun") }
        ) {
            return "INC-104" to "Active orbital bay already hosts a Star (double-booking alert)."
        }
        return null
    }

    private fun evaluateIncidentsNow(
        elements: List<EnrichedElement>,
        lastReactants: List<DiscoveredElement>,
        lastCatalyst: RoomCatalyst?,
        lastOutcome: ReactionOutcome?,
        notifyOs: Boolean,
        commissionedOverride: List<CommissionedStarSystem>? = null
    ) {
        val state = _interactive.value
        val systems = commissionedOverride ?: state.commissionedSystems
        val excluded = systems.flatMap { it.archivedSlugs }.toSet()
        val solarState = SolarSystemEvaluator.evaluate(elements, excluded)
        val progression = CosmicProgressionEvaluator.evaluate(elements, emptyList())
        val cradle = CivilizationCradleEvaluator.evaluate(elements, progression)

        val previousMap = persistedIncidentStates
        val (evaluatedItems, nextStatesList) = BureauIncidentMonitor.evaluate(
            context = BureauIncidentMonitor.EvaluationContext(
                elements = elements,
                solarState = solarState,
                cradle = cradle,
                lastReactants = lastReactants,
                lastCatalyst = lastCatalyst,
                lastOutcome = lastOutcome,
                commissionedSystems = systems
            ),
            previousStates = previousMap
        )
        persistedIncidentStates = nextStatesList.associateBy { it.code }
        if (nextStatesList.isNotEmpty()) {
            viewModelScope.launch {
                dossierStore?.saveIncidentStates(currentUserId, nextStatesList)
            }
        }

        val newlyTriggered = evaluatedItems.firstOrNull { item ->
            item.isActive && previousMap[item.spec.code]?.triggered != true
        }
        if (newlyTriggered != null && notifyOs) {
            SoundHapticsEngine.playIncidentBeep()
        }
        val shouldQueueOs = notifyOs && !state.quietIncidentsEnabled && newlyTriggered != null && !newlyTriggered.notifiedOs
        _interactive.update { st ->
            st.copy(
                incidents = evaluatedItems,
                activeIncidentBanner = if (newlyTriggered != null && notifyOs) newlyTriggered.spec else st.activeIncidentBanner,
                pendingOsIncidentNotification = if (shouldQueueOs) newlyTriggered?.spec else st.pendingOsIncidentNotification
            )
        }
    }

    private fun buildNovaDossierNote(enriched: EnrichedElement): String {
        val name = enriched.element.name
        return when {
            enriched.element.slug.contains("bipedal_fish") ->
                "Still legally required to swim every ten minutes because gills, despite impeccable footwear."
            enriched.isPurpleMythical ->
                "Uncharted anomaly—Bureau archivists cleared the Gold-trim naming plaque for your signature."
            enriched.isGoldFirstDiscovery ->
                "Authentic phenomenon logged first on your watch; Observatory telemetry is glowing."
            else ->
                "Cataloged '$name' cleanly under Observatory-09 protocols."
        }
    }

    private companion object {
        const val TAG = "ForgeVM"
    }
}
