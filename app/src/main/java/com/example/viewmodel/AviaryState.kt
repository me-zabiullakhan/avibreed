package com.example.viewmodel

import com.example.data.model.ActivityLog
import com.example.data.model.Aviary
import com.example.data.model.AviaryAlarm
import com.example.data.model.AviaryMember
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
import com.example.data.model.UserProfile
import com.example.domain.BreedingAnalytics
import com.example.domain.DashboardMetrics

data class ConsolidatedSummary(
    val aviaryCount: Int = 0,
    val totalBirds: Int = 0,
    val totalPairs: Int = 0,
    val totalEggs: Int = 0,
    val totalChicks: Int = 0,
    val totalIncome: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val perAviaryRows: List<AviarySummaryRow> = emptyList(),
)

data class AviarySummaryRow(
    val aviaryId: String,
    val aviaryName: String,
    val currencyCode: String,
    val birdCount: Int,
    val activePairs: Int,
    val totalIncome: Double,
    val totalExpenses: Double,
)

data class AviaryWorkspaceData(
    val userProfile: UserProfile? = null,
    val aviaries: List<Aviary> = emptyList(),
    val activeAviary: Aviary? = null,
    val members: List<AviaryMember> = emptyList(),
    val staffInvites: List<StaffInvite> = emptyList(),
    val myPendingStaffInvites: List<StaffInvite> = emptyList(),
    val currentMember: AviaryMember? = null,
    val species: List<Species> = emptyList(),
    val birds: List<Bird> = emptyList(),
    val animals: List<PetAnimal> = emptyList(),
    val pairs: List<BreedingPair> = emptyList(),
    val clutches: List<Clutch> = emptyList(),
    val eggs: List<Egg> = emptyList(),
    val incubators: List<Incubator> = emptyList(),
    val chicks: List<Chick> = emptyList(),
    val cages: List<Cage> = emptyList(),
    val inventory: List<InventoryItem> = emptyList(),
    val suppliers: List<Supplier> = emptyList(),
    val healthRecords: List<HealthRecord> = emptyList(),
    val customers: List<Customer> = emptyList(),
    val sales: List<Sale> = emptyList(),
    val income: List<LedgerEntry> = emptyList(),
    val expenses: List<LedgerEntry> = emptyList(),
    val tasks: List<AviaryTask> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val alarms: List<AviaryAlarm> = emptyList(),
    val myShowcase: AviaryShowcase? = null,
    val publicShowcases: List<AviaryShowcase> = emptyList(),
    val sharedShowcases: List<AviaryShowcase> = emptyList(),
    val incomingTransfers: List<BirdTransferRequest> = emptyList(),
    val outgoingTransfers: List<BirdTransferRequest> = emptyList(),
    val activityLogs: List<ActivityLog> = emptyList(),
    val metrics: DashboardMetrics = BreedingAnalytics.computeDashboardMetrics(
        emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(),
        emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
    ),
    val consolidated: ConsolidatedSummary = ConsolidatedSummary(),
) {
    val currencyCode: String
        get() = activeAviary?.currencyCode?.ifBlank { null }
            ?: userProfile?.preferredCurrency?.ifBlank { null }
            ?: "USD"

    val useMetricUnits: Boolean
        get() = activeAviary?.useMetricUnits ?: userProfile?.useMetricUnits ?: true

    val canManageBirds: Boolean get() = currentMember?.canManageBirds ?: true
    val canManageBreeding: Boolean get() = currentMember?.canManageBreeding ?: true
    val canManageHealth: Boolean get() = currentMember?.canManageHealth ?: true
    val canManageFinance: Boolean get() = currentMember?.canManageFinance ?: true
    val canManageTeam: Boolean get() = currentMember?.canManageTeam ?: true
    val isReadOnlyViewer: Boolean get() = currentMember?.role == "Viewer"
}
