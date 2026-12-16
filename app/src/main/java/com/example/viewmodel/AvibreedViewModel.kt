package com.example.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Aviary
import com.example.data.model.AviaryAlarm
import com.example.data.model.AviaryShowcase
import com.example.data.model.AviaryTask
import com.example.data.model.Bird
import com.example.data.model.BirdTransferRequest
import com.example.data.model.BreedingPair
import com.example.data.model.Cage
import com.example.data.model.Chick
import com.example.data.model.Clutch
import com.example.data.model.Customer
import com.example.data.model.Egg
import com.example.data.model.HealthRecord
import com.example.data.model.Incubator
import com.example.data.model.InventoryItem
import com.example.data.model.LedgerEntry
import com.example.data.model.NotificationItem
import com.example.data.model.PetAnimal
import com.example.data.model.Sale
import com.example.data.model.Species
import com.example.data.model.StaffInvite
import com.example.data.model.Supplier
import com.example.data.model.UiState
import com.example.data.repository.AviaryCoreRepository
import com.example.data.repository.BreedingRepository
import com.example.data.repository.CommunityAndAnimalsRepository
import com.example.data.repository.FirestoreProvider
import com.example.data.repository.OperationsRepository
import com.example.data.repository.toUserFriendlyMessage
import com.example.domain.BreedingAnalytics
import com.example.util.AiVisionAnalyzerService
import com.example.util.AiVisionUiState
import com.example.util.AlarmScheduler
import com.example.util.BirdPhotoAnalysisResult
import com.example.util.EggCandlingAnalysisResult
import com.example.util.EssentialAlertManager
import com.example.util.NotificationHelper
import com.example.util.WeatherService
import com.example.util.WeatherUiState
import java.util.Calendar
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalCoroutinesApi::class)
class AvibreedViewModel(
    private val appContext: Context,
    private val userId: String,
    private val coreRepo: AviaryCoreRepository,
    private val breedingRepo: BreedingRepository,
    private val opsRepo: OperationsRepository,
    private val communityRepo: CommunityAndAnimalsRepository,
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val events = _events.asSharedFlow()

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _birdPhotoAnalysisState = MutableStateFlow<AiVisionUiState<BirdPhotoAnalysisResult>>(AiVisionUiState.Idle)
    val birdPhotoAnalysisState: StateFlow<AiVisionUiState<BirdPhotoAnalysisResult>> = _birdPhotoAnalysisState.asStateFlow()

    private val _eggCandlingAnalysisState = MutableStateFlow<AiVisionUiState<EggCandlingAnalysisResult>>(AiVisionUiState.Idle)
    val eggCandlingAnalysisState: StateFlow<AiVisionUiState<EggCandlingAnalysisResult>> = _eggCandlingAnalysisState.asStateFlow()

    private val backfilledAviaryIds = mutableSetOf<String>()
    private val reconciledTransferIds = mutableSetOf<String>()
    private val syncedTeamKeys = mutableSetOf<String>()
    private val autoDisabledOnceAlarmIds = mutableSetOf<String>()
    private var lastSmartDailyKey: String = ""
    private var smartDailySyncRunning = false

    init {
        viewModelScope.launch {
            if (WeatherService.hasLocationPermission(appContext)) {
                _weatherState.value = WeatherService.fetchCurrentLocationWeather(appContext)
            } else {
                _weatherState.value = WeatherService.fetchWeatherByCity("Bengaluru")
            }
        }
    }

    private val _retryTrigger = MutableStateFlow(0)

    fun retryWorkspaceLoad() {
        _retryTrigger.value += 1
    }

    private val _optimisticWidgets = MutableStateFlow<List<String>?>(
        runCatching {
            appContext.getSharedPreferences("avibreed_prefs", Context.MODE_PRIVATE)
                .getString("dashboard_widgets_$userId", null)
                ?.split("|")
                ?.filter { it.isNotBlank() }
        }.getOrNull()
    )

    private val profileAndAviaries = combine(
        coreRepo.observeUserProfile(userId),
        coreRepo.observeAviaries(userId),
        _optimisticWidgets
    ) { profile, aviaries, optWidgets ->
        val effectiveProfile = if (profile != null && optWidgets != null) {
            profile.copy(dashboardWidgets = optWidgets)
        } else {
            profile
        }
        val active = aviaries.firstOrNull { it.id == effectiveProfile?.activeAviaryId } ?: aviaries.firstOrNull()
        aviaries.filter { it.aviaryCode.isBlank() && it.ownerId == userId }.forEach { av ->
            if (backfilledAviaryIds.add(av.id)) {
                viewModelScope.launch { coreRepo.ensureAviaryCode(av) }
            }
        }
        Triple(effectiveProfile, aviaries, active)
    }

    private fun observeConsolidated(aviaries: List<Aviary>): Flow<ConsolidatedSummary> {
        if (aviaries.isEmpty()) return flowOf(ConsolidatedSummary())
        val perAviaryFlows = aviaries.map { av ->
            combine(
                coreRepo.observeBirds(av.id, userId),
                breedingRepo.observePairs(av.id, userId),
                breedingRepo.observeEggs(av.id, userId),
                breedingRepo.observeChicks(av.id, userId),
                opsRepo.observeIncome(av.id, userId),
                opsRepo.observeExpenses(av.id, userId),
            ) { arr ->
                @Suppress("UNCHECKED_CAST")
                val birds = arr[0] as List<Bird>
                @Suppress("UNCHECKED_CAST")
                val pairs = arr[1] as List<BreedingPair>
                @Suppress("UNCHECKED_CAST")
                val eggs = arr[2] as List<Egg>
                @Suppress("UNCHECKED_CAST")
                val chicks = arr[3] as List<Chick>
                @Suppress("UNCHECKED_CAST")
                val income = arr[4] as List<LedgerEntry>
                @Suppress("UNCHECKED_CAST")
                val expenses = arr[5] as List<LedgerEntry>
                val activeBirds = birds.count { !it.archived && it.availabilityStatus != "Sold" && it.availabilityStatus != "Deceased" }
                val activePairs = pairs.count { it.status !in listOf("Separated", "Retired", "Resting", "Not Breeding", "Not Paired") }
                Pair(
                    AviarySummaryRow(
                        aviaryId = av.id,
                        aviaryName = av.name,
                        currencyCode = av.currencyCode,
                        birdCount = activeBirds,
                        activePairs = activePairs,
                        totalIncome = income.sumOf { it.amount },
                        totalExpenses = expenses.sumOf { it.amount }
                    ),
                    Pair(eggs.size, chicks.size)
                )
            }
        }
        return combine(perAviaryFlows) { results ->
            val rows = results.map { it.first }
            val totalEggs = results.sumOf { it.second.first }
            val totalChicks = results.sumOf { it.second.second }
            ConsolidatedSummary(
                aviaryCount = rows.size,
                totalBirds = rows.sumOf { it.birdCount },
                totalPairs = rows.sumOf { it.activePairs },
                totalEggs = totalEggs,
                totalChicks = totalChicks,
                totalIncome = rows.sumOf { it.totalIncome },
                totalExpenses = rows.sumOf { it.totalExpenses },
                perAviaryRows = rows
            )
        }
    }

    val uiState: StateFlow<UiState<AviaryWorkspaceData>> = _retryTrigger
        .flatMapLatest {
            profileAndAviaries
                .flatMapLatest { (profile, aviaries, active) ->
                    if (active == null) {
                        flowOf<UiState<AviaryWorkspaceData>>(
                            UiState.Success(
                                AviaryWorkspaceData(userProfile = profile, aviaries = aviaries, activeAviary = null)
                            )
                        )
                    } else {
                val id = active.id
                val coreStreams = combine(
                    coreRepo.observeMembers(id, userId),
                    coreRepo.observeSpecies(id, userId),
                    coreRepo.observeBirds(id, userId),
                    breedingRepo.observePairs(id, userId),
                    breedingRepo.observeClutches(id, userId),
                    breedingRepo.observeEggs(id, userId),
                    breedingRepo.observeIncubators(id, userId),
                    breedingRepo.observeChicks(id, userId),
                ) { arr -> arr }

                val opsStreams = combine(
                    opsRepo.observeCages(id, userId),
                    opsRepo.observeInventory(id, userId),
                    opsRepo.observeSuppliers(id, userId),
                    opsRepo.observeHealthRecords(id, userId),
                    opsRepo.observeCustomers(id, userId),
                    opsRepo.observeSales(id, userId),
                    opsRepo.observeIncome(id, userId),
                    opsRepo.observeExpenses(id, userId),
                ) { arr -> arr }

                val resolvedEmail = Firebase.auth.currentUser?.email
                val metaStreams = combine(
                    opsRepo.observeTasks(id, userId),
                    opsRepo.observeNotifications(id, userId),
                    coreRepo.observeActivityLogs(id, userId),
                    observeConsolidated(aviaries),
                    coreRepo.observeAviaryStaffInvites(id, userId),
                    coreRepo.observePendingStaffInvitesForEmail(resolvedEmail),
                ) { arr -> arr }

                val communityStreams = combine(
                    communityRepo.observeAnimals(id, userId),
                    communityRepo.observeAlarms(id, userId).onEach { rawAlarms ->
                        runCatching {
                            val filtered = AlarmScheduler.filterOutDeleted(appContext, rawAlarms)
                            AlarmScheduler.syncAlarms(appContext, filtered)
                            filtered.forEach { alarm ->
                                if (alarm.enabled &&
                                    alarm.scheduleMode() == "Once" &&
                                    AlarmScheduler.wasOnceAlarmFired(appContext, alarm.id) &&
                                    autoDisabledOnceAlarmIds.add(alarm.id)
                                ) {
                                    viewModelScope.launch {
                                        communityRepo.toggleAlarm(id, alarm.id, false)
                                    }
                                }
                            }
                        }
                    },
                    communityRepo.observeMyShowcase(id),
                    communityRepo.observePublicShowcases(),
                    communityRepo.observeSharedWithMeShowcases(userId),
                    coreRepo.observeIncomingTransfers(userId),
                    coreRepo.observeOutgoingTransfers(userId),
                ) { arr -> arr }

                combine(coreStreams, opsStreams, metaStreams, communityStreams) { core, ops, meta, comm ->
                    @Suppress("UNCHECKED_CAST")
                    val members = core[0] as List<com.example.data.model.AviaryMember>
                    @Suppress("UNCHECKED_CAST")
                    val species = (core[1] as List<Species>).filter { it.animalClass != "Animal" }
                    @Suppress("UNCHECKED_CAST")
                    val birds = core[2] as List<Bird>
                    @Suppress("UNCHECKED_CAST")
                    val pairs = core[3] as List<BreedingPair>
                    @Suppress("UNCHECKED_CAST")
                    val clutches = core[4] as List<Clutch>
                    @Suppress("UNCHECKED_CAST")
                    val eggs = core[5] as List<Egg>
                    @Suppress("UNCHECKED_CAST")
                    val incubators = core[6] as List<Incubator>
                    @Suppress("UNCHECKED_CAST")
                    val chicks = core[7] as List<Chick>

                    @Suppress("UNCHECKED_CAST")
                    val cages = ops[0] as List<Cage>
                    @Suppress("UNCHECKED_CAST")
                    val inventory = ops[1] as List<InventoryItem>
                    @Suppress("UNCHECKED_CAST")
                    val suppliers = ops[2] as List<Supplier>
                    @Suppress("UNCHECKED_CAST")
                    val health = ops[3] as List<HealthRecord>
                    @Suppress("UNCHECKED_CAST")
                    val customers = ops[4] as List<Customer>
                    @Suppress("UNCHECKED_CAST")
                    val sales = ops[5] as List<Sale>
                    @Suppress("UNCHECKED_CAST")
                    val income = ops[6] as List<LedgerEntry>
                    @Suppress("UNCHECKED_CAST")
                    val expenses = ops[7] as List<LedgerEntry>

                    @Suppress("UNCHECKED_CAST")
                    val tasks = meta[0] as List<AviaryTask>
                    @Suppress("UNCHECKED_CAST")
                    val notifications = meta[1] as List<NotificationItem>
                    @Suppress("UNCHECKED_CAST")
                    val logs = meta[2] as List<com.example.data.model.ActivityLog>
                    val consolidated = meta[3] as ConsolidatedSummary
                    @Suppress("UNCHECKED_CAST")
                    val staffInvites = meta[4] as List<StaffInvite>
                    @Suppress("UNCHECKED_CAST")
                    val myPendingStaffInvites = meta[5] as List<StaffInvite>

                    @Suppress("UNCHECKED_CAST")
                    val animals = comm[0] as List<PetAnimal>
                    @Suppress("UNCHECKED_CAST")
                    val rawAlarms = comm[1] as List<AviaryAlarm>
                    val alarms = AlarmScheduler.filterOutDeleted(appContext, rawAlarms).map { alarm ->
                        if (alarm.enabled && alarm.scheduleMode() == "Once" && AlarmScheduler.wasOnceAlarmFired(appContext, alarm.id)) {
                            alarm.copy(enabled = false)
                        } else {
                            alarm
                        }
                    }
                    val myShowcase = comm[2] as AviaryShowcase?
                    @Suppress("UNCHECKED_CAST")
                    val publicShowcases = comm[3] as List<AviaryShowcase>
                    @Suppress("UNCHECKED_CAST")
                    val sharedShowcases = comm[4] as List<AviaryShowcase>
                    @Suppress("UNCHECKED_CAST")
                    val incomingTransfers = comm[5] as List<BirdTransferRequest>
                    @Suppress("UNCHECKED_CAST")
                    val outgoingTransfers = comm[6] as List<BirdTransferRequest>

                    outgoingTransfers
                        .filter { it.sourceAviaryId == active.id && !it.sourceSynced && it.status in listOf("Accepted", "Declined") }
                        .forEach { tr ->
                            if (reconciledTransferIds.add(tr.id)) {
                                viewModelScope.launch {
                                    coreRepo.reconcileOutgoingTransfer(active, tr, birds)
                                }
                            }
                        }

                    val currentMember = members.firstOrNull { it.userId == userId }
                    if (active.memberUids.size > 1 && (active.ownerId == userId || currentMember?.canManageTeam == true)) {
                        val syncKey = "${active.id}:${active.memberUids.sorted().joinToString(",")}"
                        if (syncedTeamKeys.add(syncKey)) {
                            viewModelScope.launch {
                                coreRepo.syncAllMemberUids(active)
                            }
                        }
                    }

                    val metrics = BreedingAnalytics.computeDashboardMetrics(
                        birds = birds,
                        speciesList = species,
                        pairs = pairs,
                        clutches = clutches,
                        eggs = eggs,
                        chicks = chicks,
                        cages = cages,
                        inventory = inventory,
                        healthRecords = health,
                        sales = sales,
                        income = income,
                        expenses = expenses,
                        tasks = tasks
                    )
                    val workspaceData = AviaryWorkspaceData(
                        userProfile = profile,
                        aviaries = aviaries,
                        activeAviary = active,
                        members = members,
                        staffInvites = staffInvites,
                        myPendingStaffInvites = myPendingStaffInvites,
                        currentMember = currentMember,
                        species = species.sortedBy { it.name },
                        birds = birds,
                        animals = animals,
                        pairs = pairs,
                        clutches = clutches,
                        eggs = eggs,
                        incubators = incubators,
                        chicks = chicks,
                        cages = cages,
                        inventory = inventory,
                        suppliers = suppliers,
                        healthRecords = health,
                        customers = customers,
                        sales = sales,
                        income = income,
                        expenses = expenses,
                        tasks = tasks,
                        notifications = notifications,
                        alarms = alarms,
                        myShowcase = myShowcase,
                        publicShowcases = publicShowcases,
                        sharedShowcases = sharedShowcases,
                        incomingTransfers = incomingTransfers,
                        outgoingTransfers = outgoingTransfers,
                        activityLogs = logs,
                        metrics = metrics,
                        consolidated = consolidated
                    )
                    runCatching {
                        EssentialAlertManager.updateAviarySnapshot(
                            context = appContext,
                            data = workspaceData,
                            weatherInfo = (_weatherState.value as? WeatherUiState.Ready)?.info
                        )
                    }
                    val todayKey = "${active.id}_${BreedingAnalytics.todayIso()}"
                    if (lastSmartDailyKey != todayKey && !smartDailySyncRunning) {
                        lastSmartDailyKey = todayKey
                        viewModelScope.launch {
                            syncSmartDailyNotificationsInternal(workspaceData, force = false)
                        }
                    }
                    UiState.Success(workspaceData)
                }
            }
                }
                .onStart<UiState<AviaryWorkspaceData>> { emit(UiState.Loading) }
                .catch { error ->
                    emit(UiState.Error(error.toUserFriendlyMessage()))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    private fun currentData(): AviaryWorkspaceData? = (uiState.value as? UiState.Success)?.data
    private fun activeAviary(): Aviary? = currentData()?.activeAviary

    private fun emitMessage(msg: String) {
        _events.tryEmit(msg)
    }

    private fun <T> runAction(successMessage: String?, block: suspend (Aviary, AviaryWorkspaceData) -> Result<T>) {
        val data = currentData() ?: return
        val aviary = data.activeAviary ?: run {
            emitMessage("No active aviary selected.")
            return
        }
        viewModelScope.launch {
            val res = block(aviary, data)
            res.onSuccess {
                if (!successMessage.isNullOrBlank()) emitMessage(successMessage)
            }.onFailure { err ->
                emitMessage(err.toUserFriendlyMessage())
            }
        }
    }

    fun switchAviary(aviaryId: String) {
        val data = currentData() ?: return
        viewModelScope.launch {
            coreRepo.updateUserPreferences(
                preferredCurrency = data.currencyCode,
                useMetricUnits = data.useMetricUnits,
                activeAviaryId = aviaryId
            ).onSuccess { emitMessage("Switched active aviary") }
                .onFailure { emitMessage(it.toUserFriendlyMessage()) }
        }
    }

    fun updateDashboardWidgets(widgets: List<String>) {
        val clean = widgets.distinct().take(20)
        _optimisticWidgets.value = clean
        appContext.getSharedPreferences("avibreed_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("dashboard_widgets_$userId", clean.joinToString("|"))
            .apply()
        viewModelScope.launch {
            coreRepo.updateDashboardWidgets(clean)
                .onSuccess { emitMessage("Dashboard widgets updated") }
                .onFailure { err ->
                    _optimisticWidgets.value = null
                    appContext.getSharedPreferences("avibreed_prefs", Context.MODE_PRIVATE)
                        .edit()
                        .remove("dashboard_widgets_$userId")
                        .apply()
                    emitMessage(err.toUserFriendlyMessage())
                }
        }
    }

    fun updatePreferences(
        currency: String,
        useMetric: Boolean,
        widgets: List<String>? = null,
        notificationsEnabled: Boolean? = null,
        themeMode: String? = null,
    ) {
        if (widgets != null) {
            _optimisticWidgets.value = widgets.distinct().take(20)
        }
        val aviary = activeAviary()
        viewModelScope.launch {
            val userRes = coreRepo.updateUserPreferences(
                preferredCurrency = currency,
                useMetricUnits = useMetric,
                dashboardWidgets = widgets,
                notificationsEnabled = notificationsEnabled,
                themeMode = themeMode
            )
            userRes.onFailure {
                if (widgets != null) _optimisticWidgets.value = null
                emitMessage(it.toUserFriendlyMessage())
                return@launch
            }
            if (aviary != null && aviary.ownerId == userId) {
                coreRepo.updateAviary(
                    aviaryId = aviary.id,
                    name = aviary.name,
                    address = aviary.address,
                    phone = aviary.contactPhone,
                    email = aviary.contactEmail,
                    currencyCode = currency,
                    useMetricUnits = useMetric,
                    logoPath = aviary.logoPath
                )
            }
            emitMessage("Preferences updated")
        }
    }

    fun updateThemeMode(themeMode: String) {
        viewModelScope.launch {
            coreRepo.updateThemeMode(themeMode)
                .onSuccess {
                    val label = when (themeMode) {
                        "White" -> "White theme"
                        "Black" -> "Black theme"
                        "Sunset" -> "Sunset theme"
                        "Auto" -> "Auto (Day · Sunset · Night)"
                        else -> themeMode
                    }
                    emitMessage("Theme: $label")
                }
                .onFailure { emitMessage(it.toUserFriendlyMessage()) }
        }
    }

    fun updateExperienceMode(mode: String, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            coreRepo.updateExperienceMode(mode)
                .onSuccess {
                    val label = if (mode == "Simple") "Simplified Mode" else "Advanced Mode"
                    emitMessage("Switched to $label")
                    onComplete(true)
                }
                .onFailure {
                    emitMessage(it.toUserFriendlyMessage())
                    onComplete(false)
                }
        }
    }

    fun createNewAviary(name: String, address: String, phone: String, email: String, currency: String, metric: Boolean, logo: String) {
        viewModelScope.launch {
            coreRepo.createAviary(name, address, phone, email, currency, metric, logo)
                .onSuccess { emitMessage("Created aviary $name") }
                .onFailure { emitMessage(it.toUserFriendlyMessage()) }
        }
    }

    fun updateActiveAviary(name: String, address: String, phone: String, email: String, currency: String, metric: Boolean, logo: String) {
        runAction("Aviary details updated") { aviary, _ ->
            coreRepo.updateAviary(aviary.id, name, address, phone, email, currency, metric, logo)
        }
    }

    fun saveTeamMember(uid: String, displayName: String, email: String, role: String, perms: Map<String, Boolean>) {
        runAction("Saved team member $displayName") { aviary, _ ->
            coreRepo.saveTeamMember(aviary, uid, displayName, email, role, perms)
        }
    }

    fun createStaffInvite(
        displayName: String,
        email: String,
        password: String,
        role: String,
        perms: Map<String, Boolean>,
        onResult: (Result<StaffInvite>) -> Unit = {},
    ) {
        val aviary = activeAviary() ?: run {
            val err = IllegalStateException("No active aviary selected.")
            emitMessage(err.localizedMessage ?: "No active aviary.")
            onResult(Result.failure(err))
            return
        }
        viewModelScope.launch {
            val res = coreRepo.createOrUpdateStaffInvite(aviary, displayName, email, password, role, perms)
            res.onSuccess { invite ->
                emitMessage("Created staff access for ${invite.email} (Code: ${invite.aviaryCode})")
            }.onFailure { err ->
                emitMessage(err.toUserFriendlyMessage())
            }
            onResult(res)
        }
    }

    fun resetStaffInvitePassword(
        invite: StaffInvite,
        newPassword: String,
        onResult: (Result<Unit>) -> Unit = {},
    ) {
        val aviary = activeAviary() ?: return
        viewModelScope.launch {
            val res = coreRepo.resetStaffInvitePassword(aviary, invite, newPassword)
            res.onSuccess { emitMessage("Updated password for ${invite.email}") }
                .onFailure { emitMessage(it.toUserFriendlyMessage()) }
            onResult(res)
        }
    }

    fun revokeStaffInvite(invite: StaffInvite) {
        runAction("Removed staff invite for ${invite.email}") { aviary, _ ->
            coreRepo.revokeStaffInvite(aviary, invite)
        }
    }

    fun joinAviaryAsStaff(
        aviaryCode: String,
        email: String,
        password: String,
        preloadedInvite: StaffInvite? = null,
        onResult: (Result<StaffInvite>) -> Unit = {},
    ) {
        viewModelScope.launch {
            val res = coreRepo.claimStaffInviteWithCredentials(aviaryCode, email, password, preloadedInvite)
            res.onSuccess { invite ->
                emitMessage("Joined ${invite.aviaryName} as ${invite.role}")
            }.onFailure { err ->
                emitMessage(err.toUserFriendlyMessage())
            }
            onResult(res)
        }
    }

    fun syncTeamAccess() {
        runAction("Synced team access across aviary records") { aviary, _ ->
            coreRepo.syncAllMemberUids(aviary)
        }
    }

    fun saveSpecies(species: Species) {
        runAction("Saved species ${species.name}") { aviary, _ -> coreRepo.saveSpecies(aviary, species) }
    }

    fun deleteSpecies(speciesId: String) {
        runAction("Deleted species") { aviary, _ -> coreRepo.deleteSpecies(aviary.id, speciesId) }
    }

    fun saveBird(bird: Bird) {
        runAction("Saved bird ${bird.displayTitle()}") { aviary, _ -> coreRepo.saveBird(aviary, bird) }
    }

    fun saveBirdWithMate(bird: Bird, mateBird: Bird?) {
        val aviary = activeAviary() ?: run {
            emitMessage("No active aviary selected.")
            return
        }
        val data = currentData()
        viewModelScope.launch {
            coreRepo.saveBird(aviary, bird)
                .onSuccess { savedBirdId ->
                    val shouldAutoPair = bird.availabilityStatus == "Paired" &&
                        mateBird != null &&
                        mateBird.id.isNotBlank() &&
                        mateBird.id != savedBirdId
                    if (shouldAutoPair && mateBird != null) {
                        val existingActivePair = data?.pairs?.any { p ->
                            p.status !in listOf("Separated", "Retired") &&
                                ((p.maleBirdId == savedBirdId && p.femaleBirdId == mateBird.id) ||
                                    (p.femaleBirdId == savedBirdId && p.maleBirdId == mateBird.id))
                        } == true
                        if (existingActivePair) {
                            emitMessage("Saved ${bird.displayTitle()}")
                        } else {
                            val savedBird = bird.copy(id = savedBirdId)
                            val (male, female) = if (
                                savedBird.gender == "Female" ||
                                (savedBird.gender != "Male" && mateBird.gender == "Male")
                            ) {
                                mateBird to savedBird
                            } else {
                                savedBird to mateBird
                            }
                            val pair = BreedingPair(
                                pairCode = "P-${(data?.pairs?.size ?: 0) + 1}",
                                maleBirdId = male.id,
                                femaleBirdId = female.id,
                                maleLabel = male.displayTitle(),
                                femaleLabel = female.displayTitle(),
                                speciesId = savedBird.speciesId.ifBlank { mateBird.speciesId },
                                speciesName = savedBird.speciesName.ifBlank { mateBird.speciesName },
                                pairingDate = BreedingAnalytics.todayIso(),
                                cageId = savedBird.cageId.ifBlank { mateBird.cageId },
                                cageLabel = savedBird.cageLabel.ifBlank { mateBird.cageLabel },
                                status = "Newly Paired"
                            )
                            breedingRepo.savePair(aviary, pair)
                                .onSuccess {
                                    emitMessage("Saved ${savedBird.displayTitle()} & paired with ${mateBird.displayTitle()}")
                                }
                                .onFailure { err ->
                                    emitMessage("Bird saved, could not auto-pair: ${err.toUserFriendlyMessage()}")
                                }
                        }
                    } else {
                        emitMessage("Saved bird ${bird.displayTitle()}")
                    }
                }
                .onFailure { emitMessage(it.toUserFriendlyMessage()) }
        }
    }

    fun bulkSaveBirds(birds: List<Bird>) {
        runAction("Registered ${birds.size} birds") { aviary, _ -> coreRepo.bulkSaveBirds(aviary, birds) }
    }

    fun transferBirdCage(bird: Bird, cageId: String, cageLabel: String, dateStr: String, reason: String) {
        runAction("Transferred ${bird.displayTitle()} to $cageLabel") { aviary, _ ->
            coreRepo.transferBirdCage(aviary, bird, cageId, cageLabel, dateStr, reason)
        }
    }

    fun transferBirdToAviary(bird: Bird, targetAviary: Aviary, dateStr: String, note: String) {
        runAction("Transferred ${bird.displayTitle()} to ${targetAviary.name}") { source, _ ->
            coreRepo.transferBirdBetweenAviaries(source, targetAviary, bird, dateStr, note)
        }
    }

    fun requestBirdTransferByCode(bird: Bird, targetAviaryCode: String, note: String) {
        runAction("Transfer request sent to $targetAviaryCode") { source, _ ->
            coreRepo.requestBirdTransferByCode(source, targetAviaryCode, bird, note)
        }
    }

    fun respondToBirdTransfer(transfer: BirdTransferRequest, targetAviary: Aviary, accept: Boolean) {
        val data = currentData() ?: return
        val matchingSpeciesId = data.species
            .firstOrNull { it.name.equals(transfer.speciesName, ignoreCase = true) }
            ?.id
        viewModelScope.launch {
            coreRepo.respondToBirdTransfer(transfer, targetAviary, accept, matchingSpeciesId)
                .onSuccess {
                    emitMessage(
                        if (accept) "Accepted ${transfer.birdTitle} into ${targetAviary.name}"
                        else "Declined transfer for ${transfer.birdTitle}"
                    )
                }
                .onFailure { emitMessage(it.toUserFriendlyMessage()) }
        }
    }

    fun deleteBird(bird: Bird) {
        runAction("Removed ${bird.displayTitle()}") { aviary, _ -> coreRepo.deleteBird(aviary, bird) }
    }

    fun savePair(pair: BreedingPair) {
        runAction("Saved breeding pair ${pair.pairCode}") { aviary, _ -> breedingRepo.savePair(aviary, pair) }
    }

    fun updatePairStatus(pair: BreedingPair, newStatus: String, dateStr: String, note: String) {
        runAction("Updated pair ${pair.pairCode} -> $newStatus") { aviary, _ ->
            breedingRepo.separateOrReactivatePair(aviary, pair, newStatus, dateStr, note)
        }
    }

    fun deletePair(pair: BreedingPair) {
        runAction("Deleted pair ${pair.pairCode}") { aviary, _ ->
            breedingRepo.deletePair(aviary, pair)
        }
    }

    fun saveClutch(clutch: Clutch) {
        runAction("Saved clutch ${clutch.clutchCode}") { aviary, _ -> breedingRepo.saveClutch(aviary, clutch) }
    }

    fun addEggToPair(pair: BreedingPair, egg: Egg) {
        runAction("Added egg ${egg.eggNumber} to ${pair.pairCode}") { aviary, data ->
            val pairEggs = data.eggs.filter { it.pairId == pair.id }
            breedingRepo.addEggForPair(aviary, pair, egg, data.clutches, pairEggs)
        }
    }

    fun saveEgg(egg: Egg) {
        runAction("Saved egg ${egg.eggNumber}") { aviary, data ->
            val clutchEggs = data.eggs.filter { it.clutchId == egg.clutchId }
            val pairEggs = data.eggs.filter { it.pairId == egg.pairId }
            val pair = data.pairs.firstOrNull { it.id == egg.pairId }
            breedingRepo.saveEgg(aviary, egg, clutchEggs, pairEggs, pair)
        }
    }

    fun deleteEgg(egg: Egg) {
        runAction("Deleted egg ${egg.eggNumber}") { aviary, _ ->
            breedingRepo.deleteEgg(aviary, egg)
        }
    }

    fun hatchEggToChick(egg: Egg, hatchDate: String, weightGrams: Double, ringNumber: String, chickCode: String, schedule: String) {
        runAction("Hatched egg ${egg.eggNumber} into chick!") { aviary, data ->
            val pair = data.pairs.firstOrNull { it.id == egg.pairId }
            val spName = data.species.firstOrNull { it.id == egg.speciesId }?.name ?: pair?.speciesName ?: "Bird"
            val clutchEggs = data.eggs.filter { it.clutchId == egg.clutchId }
            val pairEggs = data.eggs.filter { it.pairId == egg.pairId }
            breedingRepo.hatchEggAndCreateChick(aviary, egg, pair, spName, hatchDate, weightGrams, ringNumber, chickCode, schedule, clutchEggs, pairEggs)
        }
    }

    fun saveIncubator(incubator: Incubator) {
        runAction("Saved incubator ${incubator.name}") { aviary, _ -> breedingRepo.saveIncubator(aviary, incubator) }
    }

    fun saveChick(chick: Chick) {
        runAction("Saved chick ${chick.chickCode}") { aviary, _ -> breedingRepo.saveChick(aviary, chick) }
    }

    fun deleteChick(chick: Chick) {
        runAction("Deleted ${chick.chickCode}") { aviary, _ -> breedingRepo.deleteChick(aviary, chick) }
    }

    fun promoteChick(chick: Chick, birdCode: String, cageId: String, cageLabel: String, sellingPrice: Double) {
        runAction("Graduated ${chick.chickCode} to Bird Registry") { aviary, _ ->
            breedingRepo.promoteChickToAdultBird(aviary, chick, birdCode, cageId, cageLabel, sellingPrice)
        }
    }

    fun saveCage(cage: Cage) {
        runAction("Saved cage ${cage.cageNumber}") { aviary, _ -> opsRepo.saveCage(aviary, cage) }
    }

    fun saveSupplier(supplier: Supplier) {
        runAction("Saved supplier ${supplier.name}") { aviary, _ -> opsRepo.saveSupplier(aviary, supplier) }
    }

    fun saveInventoryItem(item: InventoryItem) {
        runAction("Saved inventory ${item.productName}") { aviary, _ -> opsRepo.saveInventoryItem(aviary, item) }
    }

    fun saveHealthRecord(record: HealthRecord, alsoLogExpense: Boolean) {
        runAction("Saved health record") { aviary, _ -> opsRepo.saveHealthRecord(aviary, record, alsoLogExpense) }
    }

    fun saveCustomer(customer: Customer) {
        runAction("Saved customer ${customer.name}") { aviary, _ -> opsRepo.saveCustomer(aviary, customer) }
    }

    fun completeSale(sale: Sale, bird: Bird? = null, chick: Chick? = null, animal: PetAnimal? = null) {
        runAction("Completed sale ${sale.invoiceNumber}") { aviary, _ -> opsRepo.completeSale(aviary, sale, bird, chick, animal) }
    }

    fun addSalePayment(sale: Sale, amount: Double, method: String, dateStr: String) {
        runAction("Recorded payment for ${sale.invoiceNumber}") { aviary, _ ->
            opsRepo.updateSalePayment(aviary, sale, amount, method, dateStr)
        }
    }

    fun saveExpense(entry: LedgerEntry) {
        runAction("Saved expense ${entry.title}") { aviary, _ -> opsRepo.saveExpense(aviary, entry) }
    }

    fun saveIncome(entry: LedgerEntry) {
        runAction("Saved income ${entry.title}") { aviary, _ -> opsRepo.saveIncome(aviary, entry) }
    }

    fun saveTask(task: AviaryTask) {
        runAction("Saved task ${task.title}") { aviary, _ -> opsRepo.saveTask(aviary, task) }
    }

    fun toggleTask(taskId: String, completed: Boolean) {
        runAction(null) { aviary, _ -> opsRepo.toggleTask(aviary.id, taskId, completed) }
    }

    fun logNotification(title: String, message: String, category: String) {
        runAction(null) { aviary, _ ->
            opsRepo.saveNotification(aviary, NotificationItem(title = title, message = message, category = category))
        }
    }

    fun markNotificationRead(id: String) {
        val data = currentData() ?: return
        val aviary = data.activeAviary ?: return
        val notif = data.notifications.firstOrNull { it.id == id }
        viewModelScope.launch {
            if (notif != null) {
                rememberDismissedNotificationTitle(aviary.id, notif.title)
            }
            communityRepo.deleteNotification(aviary.id, id)
                .onSuccess {
                    val remaining = data.notifications.filterNot { it.id == id }
                    syncSmartDailyNotificationsInternal(data.copy(notifications = remaining), force = false)
                }
                .onFailure { emitMessage(it.toUserFriendlyMessage()) }
        }
    }

    fun markAllNotificationsRead() {
        val data = currentData() ?: return
        val aviary = data.activeAviary ?: return
        val allIds = data.notifications.map { it.id }.filter { it.isNotBlank() }
        if (allIds.isEmpty()) return
        viewModelScope.launch {
            data.notifications.forEach { rememberDismissedNotificationTitle(aviary.id, it.title) }
            communityRepo.deleteNotifications(aviary.id, allIds)
                .onSuccess {
                    syncSmartDailyNotificationsInternal(data.copy(notifications = emptyList()), force = true)
                    emitMessage("Notifications cleared · Showing latest updates")
                }
                .onFailure { emitMessage(it.toUserFriendlyMessage()) }
        }
    }

    fun deleteNotification(id: String) {
        val data = currentData() ?: return
        val aviary = data.activeAviary ?: return
        val notif = data.notifications.firstOrNull { it.id == id }
        viewModelScope.launch {
            if (notif != null) {
                rememberDismissedNotificationTitle(aviary.id, notif.title)
            }
            communityRepo.deleteNotification(aviary.id, id)
                .onSuccess {
                    val remaining = data.notifications.filterNot { it.id == id }
                    syncSmartDailyNotificationsInternal(data.copy(notifications = remaining), force = false)
                }
                .onFailure { emitMessage(it.toUserFriendlyMessage()) }
        }
    }

    fun convertNotificationToTask(notif: NotificationItem) {
        val data = currentData() ?: return
        val aviary = data.activeAviary ?: return
        viewModelScope.launch {
            val task = AviaryTask(
                title = notif.title.take(140),
                category = when (notif.category) {
                    "Health" -> "Health"
                    "Inventory" -> "Feed Stock"
                    "Breeding", "Smart Daily" -> "Breeding"
                    else -> "Cleaning"
                },
                dueDate = BreedingAnalytics.todayIso(),
                priority = if (notif.title.contains("Urgent", ignoreCase = true) || notif.title.contains("Watch", ignoreCase = true)) "Urgent" else "High",
                notes = notif.message
            )
            opsRepo.saveTask(aviary, task)
                .onSuccess {
                    emitMessage("Added to today's tasks")
                    rememberDismissedNotificationTitle(aviary.id, notif.title)
                    communityRepo.deleteNotification(aviary.id, notif.id)
                    val remaining = data.notifications.filterNot { it.id == notif.id }
                    syncSmartDailyNotificationsInternal(data.copy(notifications = remaining), force = false)
                }
                .onFailure { emitMessage(it.toUserFriendlyMessage()) }
        }
    }

    // -------------------- WEATHER & AIR QUALITY --------------------

    fun refreshWeather() {
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading
            val fetched = WeatherService.fetchCurrentLocationWeather(appContext)
            _weatherState.value = fetched
            val data = currentData()
            if (data != null && fetched is WeatherUiState.Ready) {
                EssentialAlertManager.updateAviarySnapshot(appContext, data, fetched.info)
            }
        }
    }

    fun searchCityWeather(city: String) {
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading
            _weatherState.value = WeatherService.fetchWeatherByCity(city)
        }
    }

    // -------------------- SMART DAILY NOTIFICATIONS --------------------

    fun refreshSmartDailyNotifications() {
        val data = currentData() ?: return
        viewModelScope.launch {
            syncSmartDailyNotificationsInternal(data, force = true)
            emitMessage("Smart daily notifications updated")
        }
    }

    private fun dismissedTitlesPrefKey(aviaryId: String): String =
        "smart_dismissed_${aviaryId}_${BreedingAnalytics.todayIso()}"

    private fun getDismissedTitlesToday(aviaryId: String): Set<String> =
        appContext.getSharedPreferences("avibreed_prefs", Context.MODE_PRIVATE)
            .getStringSet(dismissedTitlesPrefKey(aviaryId), emptySet())
            ?.toSet()
            .orEmpty()

    private fun rememberDismissedNotificationTitle(aviaryId: String, title: String) {
        val clean = title.trim()
        if (clean.isBlank()) return
        val prefs = appContext.getSharedPreferences("avibreed_prefs", Context.MODE_PRIVATE)
        val key = dismissedTitlesPrefKey(aviaryId)
        val next = getDismissedTitlesToday(aviaryId).toMutableSet().apply { add(clean) }
        prefs.edit().putStringSet(key, next).apply()
    }

    private suspend fun syncSmartDailyNotificationsInternal(
        data: AviaryWorkspaceData,
        force: Boolean,
    ) {
        val aviary = data.activeAviary ?: return
        if (smartDailySyncRunning) return
        smartDailySyncRunning = true
        try {
            val todayStartMs = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            val staleOrRead = data.notifications.filter { n ->
                val isLegacyAi = n.category.equals("AI Checklist", ignoreCase = true)
                val isOlderThanToday = n.createdAt != null && n.createdAt.toDate().time < todayStartMs
                n.id.isNotBlank() && (n.read || isLegacyAi || (isOlderThanToday && n.category != "Account"))
            }
            if (staleOrRead.isNotEmpty()) {
                communityRepo.deleteNotifications(aviary.id, staleOrRead.map { it.id })
            }

            val remaining = data.notifications.filterNot { n -> staleOrRead.any { it.id == n.id } }
            val existingTitles = remaining.map { it.title.trim().lowercase() }.toSet()
            val prefs = appContext.getSharedPreferences("avibreed_prefs", Context.MODE_PRIVATE)
            if (force) {
                prefs.edit().remove(dismissedTitlesPrefKey(aviary.id)).apply()
            }
            val dismissedTitles = if (force) emptySet() else getDismissedTitlesToday(aviary.id).map { it.trim().lowercase() }.toSet()

            val weather = (_weatherState.value as? WeatherUiState.Ready)?.info
            val candidates = EssentialAlertManager.buildSmartDailyAlerts(data, weather)
            val toInsert = candidates.filter { c ->
                val t = c.title.trim().lowercase()
                t !in existingTitles && t !in dismissedTitles
            }.take(3)

            if (toInsert.isNotEmpty() && (remaining.size < 3 || force)) {
                communityRepo.saveSmartDailyNotifications(aviary, toInsert)
            }

            if ((data.userProfile?.notificationsEnabled ?: true) && !force) {
                EssentialAlertManager.evaluateAndNotify(appContext, forceCheck = false)
            }
        } finally {
            smartDailySyncRunning = false
        }
    }

    // -------------------- AI VISION (BIRD MUTATION & EGG CANDLING) --------------------

    fun analyzeBirdPhoto(
        imageUri: Uri? = null,
        existingPhotoPath: String? = null,
        speciesHint: String = "",
    ) {
        viewModelScope.launch {
            _birdPhotoAnalysisState.value = AiVisionUiState.Loading
            val res = AiVisionAnalyzerService.analyzeBirdPhoto(
                context = appContext,
                imageUri = imageUri,
                imagePath = existingPhotoPath,
                speciesHint = speciesHint
            )
            _birdPhotoAnalysisState.value = res.fold(
                onSuccess = { (result, path) -> AiVisionUiState.Success(result, path) },
                onFailure = { err -> AiVisionUiState.Error(err.localizedMessage ?: "Failed to analyze bird photo.") }
            )
        }
    }

    fun analyzeEggCandlingPhoto(
        imageUri: Uri? = null,
        existingPhotoPath: String? = null,
        speciesHint: String = "",
        daysIncubated: Long? = null,
    ) {
        viewModelScope.launch {
            _eggCandlingAnalysisState.value = AiVisionUiState.Loading
            val res = AiVisionAnalyzerService.analyzeEggCandlingPhoto(
                context = appContext,
                imageUri = imageUri,
                imagePath = existingPhotoPath,
                speciesHint = speciesHint,
                daysIncubated = daysIncubated
            )
            _eggCandlingAnalysisState.value = res.fold(
                onSuccess = { (result, path) -> AiVisionUiState.Success(result, path) },
                onFailure = { err -> AiVisionUiState.Error(err.localizedMessage ?: "Failed to analyze candling photo.") }
            )
        }
    }

    fun clearBirdPhotoAnalysis() {
        _birdPhotoAnalysisState.value = AiVisionUiState.Idle
    }

    fun clearEggCandlingAnalysis() {
        _eggCandlingAnalysisState.value = AiVisionUiState.Idle
    }

    // -------------------- CATALOG SYNC & PET ANIMALS --------------------

    fun syncSpeciesCatalog() {
        runAction(null) { aviary, _ ->
            coreRepo.syncPredefinedCatalog(aviary).onSuccess { added ->
                emitMessage(
                    if (added > 0) "Added $added bird species (including Jumbo Finch)"
                    else "Bird species & Jumbo Finch catalog is up to date"
                )
            }
        }
    }

    fun saveAnimal(animal: PetAnimal) {
        runAction("Saved animal ${animal.displayTitle()}") { aviary, _ ->
            communityRepo.saveAnimal(aviary, animal)
        }
    }

    fun deleteAnimal(animal: PetAnimal) {
        runAction("Removed ${animal.displayTitle()}") { aviary, _ ->
            communityRepo.deleteAnimal(aviary, animal)
        }
    }

    // -------------------- CUSTOM ALARMS --------------------

    fun runEssentialAlertCheckNow() {
        viewModelScope.launch {
            val data = currentData()
            if (data != null) {
                EssentialAlertManager.updateAviarySnapshot(
                    context = appContext,
                    data = data,
                    weatherInfo = (_weatherState.value as? WeatherUiState.Ready)?.info
                )
            }
            if (!NotificationHelper.hasNotificationPermission(appContext)) {
                emitMessage("Allow notifications permission first to receive mobile alerts.")
                return@launch
            }
            val countBefore = EssentialAlertManager.getDailyEssentialCountToday(appContext)
            if (countBefore >= EssentialAlertManager.MAX_DAILY_ESSENTIAL_ALERTS) {
                emitMessage("Smart aviary alerts are up to date for today.")
                return@launch
            }
            val sent = EssentialAlertManager.evaluateAndNotify(appContext, forceCheck = true)
            if (sent) {
                emitMessage("Smart aviary alert sent to your device.")
            } else {
                emitMessage("No urgent temperature, egg, ringing, or weaning alerts right now.")
            }
        }
    }

    fun saveAlarm(alarm: AviaryAlarm) {
        val data = currentData() ?: return
        val aviary = data.activeAviary ?: return
        viewModelScope.launch {
            if (alarm.id.isNotBlank()) {
                AlarmScheduler.unblockAlarm(appContext, alarm.id)
                autoDisabledOnceAlarmIds.remove(alarm.id)
            }
            communityRepo.saveAlarm(aviary, alarm)
                .onSuccess { saved ->
                    AlarmScheduler.unblockAlarm(appContext, saved.id)
                    if (saved.enabled) AlarmScheduler.scheduleAlarm(appContext, saved)
                    else AlarmScheduler.cancelAlarm(appContext, saved.id)
                    emitMessage("Saved reminder · ${saved.scheduleSummary()}")
                }
                .onFailure { emitMessage(it.toUserFriendlyMessage()) }
        }
    }

    fun toggleAlarm(alarm: AviaryAlarm, enabled: Boolean) {
        val aviary = activeAviary() ?: return
        viewModelScope.launch {
            if (enabled) {
                AlarmScheduler.unblockAlarm(appContext, alarm.id)
                autoDisabledOnceAlarmIds.remove(alarm.id)
            }
            communityRepo.toggleAlarm(aviary.id, alarm.id, enabled)
                .onSuccess {
                    if (enabled) AlarmScheduler.scheduleAlarm(appContext, alarm.copy(enabled = true))
                    else AlarmScheduler.cancelAlarm(appContext, alarm.id)
                }
                .onFailure { emitMessage(it.toUserFriendlyMessage()) }
        }
    }

    fun deleteAlarm(alarmId: String) {
        val aviary = activeAviary() ?: return
        AlarmScheduler.markAlarmDeleted(appContext, alarmId)
        viewModelScope.launch {
            communityRepo.deleteAlarm(aviary.id, alarmId)
                .onSuccess {
                    AlarmScheduler.markAlarmDeleted(appContext, alarmId)
                    emitMessage("Alarm removed")
                }
                .onFailure { emitMessage(it.toUserFriendlyMessage()) }
        }
    }

    // -------------------- AVIARY SHOWCASE --------------------

    fun saveShowcase(showcase: AviaryShowcase) {
        runAction("Updated aviary showcase (${showcase.visibility})") { aviary, _ ->
            communityRepo.saveShowcase(aviary, showcase)
        }
    }

    fun lookupPrivateShowcase(
        showcaseId: String,
        accessCode: String,
        onResult: (Result<AviaryShowcase>) -> Unit,
    ) {
        viewModelScope.launch {
            onResult(communityRepo.fetchShowcaseById(showcaseId, accessCode))
        }
    }

    // -------------------- USER PROFILE & ACCOUNT --------------------

    fun updateUserProfileDetails(
        displayName: String,
        phoneNumber: String,
        bio: String,
        photoUrl: String,
        preferredLanguage: String,
    ) {
        viewModelScope.launch {
            coreRepo.updateUserProfileDetails(displayName, phoneNumber, bio, photoUrl, preferredLanguage)
                .onSuccess { emitMessage("Profile updated") }
                .onFailure { emitMessage(it.toUserFriendlyMessage()) }
        }
    }

    fun deleteUserAccount(onDone: () -> Unit) {
        viewModelScope.launch {
            val user = Firebase.auth.currentUser
            if (user == null) {
                emitMessage("No signed-in user.")
                return@launch
            }
            coreRepo.deleteUserProfileDoc(user.uid)
            runCatching { user.delete().await() }
                .onSuccess {
                    emitMessage("Account deleted")
                    onDone()
                }
                .onFailure { err ->
                    emitMessage(err.localizedMessage ?: "Please re-authenticate recently to delete your account.")
                }
        }
    }

    fun exportBackup(onReady: (String) -> Unit) {
        val aviary = activeAviary() ?: return
        viewModelScope.launch {
            opsRepo.exportBackupJson(aviary.id)
                .onSuccess { onReady(it) }
                .onFailure { emitMessage(it.toUserFriendlyMessage()) }
        }
    }

    fun restoreBackup(jsonString: String) {
        runAction("Backup restored") { aviary, _ -> opsRepo.restoreBackupJson(aviary, jsonString) }
    }

    companion object {
        fun factory(context: Context, userId: String): ViewModelProvider.Factory {
            val appCtx = context.applicationContext
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = FirestoreProvider.getDatabase(appCtx)
                    val coreRepo = AviaryCoreRepository(db)
                    val breedingRepo = BreedingRepository(db, coreRepo)
                    val opsRepo = OperationsRepository(db, coreRepo)
                    val communityRepo = CommunityAndAnimalsRepository(db, coreRepo)
                    return AvibreedViewModel(appCtx, userId, coreRepo, breedingRepo, opsRepo, communityRepo) as T
                }
            }
        }
    }
}
