package com.example.domain

import com.example.data.model.AviaryTask
import com.example.data.model.Bird
import com.example.data.model.BreedingPair
import com.example.data.model.Cage
import com.example.data.model.Chick
import com.example.data.model.Clutch
import com.example.data.model.Egg
import com.example.data.model.HealthRecord
import com.example.data.model.Incubator
import com.example.data.model.InventoryItem
import com.example.data.model.LedgerEntry
import com.example.data.model.Sale
import com.example.data.model.Species
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Currency
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class PairPerformanceStat(
    val pair: BreedingPair,
    val clutches: Int,
    val totalEggs: Int,
    val fertileEggs: Int,
    val hatchedEggs: Int,
    val survivingChicks: Int,
    val soldChicks: Int,
    val revenue: Double,
    val expenses: Double,
    val fertilityPct: Double,
    val hatchPct: Double,
    val survivalPct: Double,
    val productivityScore: Double,
)

data class SpeciesFinancialStat(
    val speciesId: String,
    val speciesName: String,
    val birdCount: Int,
    val pairCount: Int,
    val eggCount: Int,
    val hatchedCount: Int,
    val chickCount: Int,
    val revenue: Double,
    val expenses: Double,
    val netProfit: Double,
)

data class MonthlySeriesPoint(
    val monthKey: String,
    val label: String,
    val income: Double,
    val expenses: Double,
    val salesCount: Int,
    val eggsLaid: Int,
    val eggsHatched: Int,
    val chicksHatched: Int,
)

data class FeedForecast(
    val dailyUsage: Double,
    val weeklyUsage: Double,
    val monthlyUsage: Double,
    val estimatedDaysRemaining: Int?,
)

data class AutoMilestone(
    val id: String,
    val title: String,
    val category: String,
    val dueDate: String,
    val priority: String,
    val subtitle: String,
)

data class CageOccupancy(
    val assignedPairs: List<BreedingPair>,
    val singleBirds: List<Bird>,
    val totalBirds: List<Bird>,
) {
    val isEmpty: Boolean get() = assignedPairs.isEmpty() && singleBirds.isEmpty()
    val totalCount: Int get() = totalBirds.size
}

data class DashboardMetrics(
    val totalBirds: Int,
    val totalPairs: Int,
    val activePairs: Int,
    val totalEggs: Int,
    val incubatingEggs: Int,
    val activeFertileEggs: Int = 0,
    val fertileEggs: Int,
    val infertileEggs: Int,
    val hatchedEggs: Int,
    val deadInShellEggs: Int = 0,
    val brokenEggs: Int = 0,
    val failedEggs: Int,
    val totalChicks: Int,
    val juvenileBirds: Int,
    val adultBirds: Int,
    val availableForSale: Int,
    val reservedBirds: Int,
    val birdsRequiringAttention: Int,
    val todaysTasksCount: Int,
    val upcomingHatchesCount: Int,
    val upcomingClutchesCount: Int,
    val monthlyIncome: Double,
    val monthlyExpenses: Double,
    val totalRevenue: Double,
    val totalExpenses: Double,
    val grossProfit: Double,
    val netProfit: Double,
    val breedingSuccessRatePct: Double,
    val fertilityRatePct: Double,
    val hatchabilityRatePct: Double,
    val chickSurvivalRatePct: Double,
    val costPerEgg: Double,
    val costPerSurvivingChick: Double,
    val avgSellingPrice: Double,
    val speciesPopulation: Map<String, Int>,
    val maleCount: Int,
    val femaleCount: Int,
    val unknownGenderCount: Int,
    val speciesRevenue: Map<String, Double>,
    val monthlySeries: List<MonthlySeriesPoint>,
    val pairRankings: List<PairPerformanceStat>,
    val speciesFinancials: List<SpeciesFinancialStat>,
    val overcrowdedCages: List<Pair<Cage, Int>>,
    val lowStockItems: List<InventoryItem>,
    val quarantinedCount: Int,
    val mortalityCauses: Map<String, Int>,
    val autoMilestones: List<AutoMilestone>,
    val weeklyActivityCount: Int = 0,
    val aviaryHealthScore: Int = 100,
    val aviaryHealthStatus: String = "Optimal",
) {
    val activeEggs: Int
        get() = incubatingEggs + activeFertileEggs
}

object BreedingAnalytics {
    private val isoFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    private val monthLabelFormat get() = SimpleDateFormat("MMM", Locale.US)

    fun todayIso(): String = isoFormat.format(Date())

    fun currentMonthPrefix(): String = todayIso().take(7)

    fun parseIso(dateStr: String): Date? {
        if (dateStr.isBlank()) return null
        return runCatching { isoFormat.parse(dateStr.trim().take(10)) }.getOrNull()
    }

    fun addDaysIso(dateStr: String, days: Int): String {
        val base = parseIso(dateStr) ?: Date()
        val cal = Calendar.getInstance().apply {
            time = base
            add(Calendar.DAY_OF_YEAR, days)
        }
        return isoFormat.format(cal.time)
    }

    fun daysBetween(startDate: String, endDate: String): Long? {
        val d1 = parseIso(startDate) ?: return null
        val d2 = parseIso(endDate) ?: return null
        val diffMs = d2.time - d1.time
        return diffMs / (1000L * 60L * 60L * 24L)
    }

    fun calculateExpectedHatchDate(layingDate: String, incubationDays: Long): String {
        if (layingDate.isBlank()) return ""
        return addDaysIso(layingDate, incubationDays.coerceIn(5L, 120L).toInt())
    }

    fun formatBirthDateDisplay(isoDate: String): String {
        val d = parseIso(isoDate) ?: return isoDate.ifBlank { "Unknown" }
        return SimpleDateFormat("MMM dd, yyyy", Locale.US).format(d)
    }

    fun formatExactAge(
        birthDateIso: String,
        estimatedAgeMonths: Long = 0L,
        referenceIso: String = todayIso(),
    ): String {
        val start = parseIso(birthDateIso)
        val end = parseIso(referenceIso) ?: Date()
        if (start == null || start.after(end)) {
            return when {
                estimatedAgeMonths <= 0L -> "Age unknown"
                estimatedAgeMonths == 1L -> "1 month"
                estimatedAgeMonths < 12L -> "$estimatedAgeMonths months"
                else -> {
                    val yrs = estimatedAgeMonths / 12L
                    val mos = estimatedAgeMonths % 12L
                    val yStr = if (yrs == 1L) "1 year" else "$yrs years"
                    if (mos == 0L) yStr else "$yStr, $mos ${if (mos == 1L) "month" else "months"}"
                }
            }
        }
        val sCal = Calendar.getInstance().apply { time = start }
        val eCal = Calendar.getInstance().apply { time = end }
        var years = eCal.get(Calendar.YEAR) - sCal.get(Calendar.YEAR)
        var months = eCal.get(Calendar.MONTH) - sCal.get(Calendar.MONTH)
        var days = eCal.get(Calendar.DAY_OF_MONTH) - sCal.get(Calendar.DAY_OF_MONTH)
        if (days < 0) {
            val prevMonth = (eCal.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
            days += prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
            months -= 1
        }
        if (months < 0) {
            months += 12
            years -= 1
        }
        val parts = buildList {
            if (years > 0) add(if (years == 1) "1 year" else "$years years")
            if (months > 0) add(if (months == 1) "1 month" else "$months months")
            if (days > 0 || isEmpty()) add(if (days == 1) "1 day" else "$days days")
        }
        return parts.joinToString(", ")
    }

    fun formatShortAge(
        birthDateIso: String,
        estimatedAgeMonths: Long = 0L,
        referenceIso: String = todayIso(),
    ): String {
        val start = parseIso(birthDateIso)
        val end = parseIso(referenceIso) ?: Date()
        if (start == null || start.after(end)) {
            return when {
                estimatedAgeMonths <= 0L -> "Unknown"
                estimatedAgeMonths < 12L -> "${estimatedAgeMonths}m"
                else -> {
                    val yrs = estimatedAgeMonths / 12L
                    val mos = estimatedAgeMonths % 12L
                    if (mos == 0L) "${yrs}y" else "${yrs}y ${mos}m"
                }
            }
        }
        val sCal = Calendar.getInstance().apply { time = start }
        val eCal = Calendar.getInstance().apply { time = end }
        var years = eCal.get(Calendar.YEAR) - sCal.get(Calendar.YEAR)
        var months = eCal.get(Calendar.MONTH) - sCal.get(Calendar.MONTH)
        var days = eCal.get(Calendar.DAY_OF_MONTH) - sCal.get(Calendar.DAY_OF_MONTH)
        if (days < 0) {
            val prevMonth = (eCal.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
            days += prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
            months -= 1
        }
        if (months < 0) {
            months += 12
            years -= 1
        }
        return when {
            years > 0 && months > 0 -> "${years}y ${months}m"
            years > 0 -> "${years}y"
            months > 0 -> "${months}m"
            else -> "${days.coerceAtLeast(0)}d"
        }
    }

    fun generateAviaryCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val rng = java.security.SecureRandom()
        val suffix = buildString(6) {
            repeat(6) { append(chars[rng.nextInt(chars.length)]) }
        }
        return "AV-$suffix"
    }

    fun formatCurrency(amount: Double, currencyCode: String): String {
        return try {
            val fmt = NumberFormat.getCurrencyInstance(Locale.US)
            fmt.currency = Currency.getInstance(currencyCode.ifBlank { "USD" })
            fmt.format(amount)
        } catch (_: Exception) {
            "$currencyCode ${"%.2f".format(Locale.US, amount)}"
        }
    }

    fun formatWeight(grams: Double, useMetric: Boolean): String {
        return if (useMetric) {
            "${"%.1f".format(Locale.US, grams)} g"
        } else {
            val oz = grams * 0.035274
            "${"%.2f".format(Locale.US, oz)} oz"
        }
    }

    fun formatTemperature(celsius: Double, useMetric: Boolean): String {
        return if (useMetric) {
            "${"%.1f".format(Locale.US, celsius)} °C"
        } else {
            val f = celsius * 9.0 / 5.0 + 32.0
            "${"%.1f".format(Locale.US, f)} °F"
        }
    }

    private fun isEggHatched(egg: Egg): Boolean =
        egg.status.equals("Hatched", ignoreCase = true) || egg.chickId.isNotBlank()

    private fun isEggDeadInShell(egg: Egg): Boolean =
        !isEggHatched(egg) && (
            egg.status.equals("Dead in shell", ignoreCase = true) ||
                egg.status.equals("Dead In Shell", ignoreCase = true) ||
                egg.status.equals("DIS", ignoreCase = true)
            )

    private fun isEggBrokenOrFailed(egg: Egg): Boolean =
        !isEggHatched(egg) && !isEggDeadInShell(egg) &&
            egg.status.trim().lowercase() in setOf("failed to hatch", "broken", "removed")

    private fun isEggInfertile(egg: Egg): Boolean =
        !isEggHatched(egg) && !isEggDeadInShell(egg) && !isEggBrokenOrFailed(egg) && (
            egg.status.equals("Infertile", ignoreCase = true) ||
                (egg.candlingResult.equals("Infertile", ignoreCase = true) && !egg.status.equals("Fertile", ignoreCase = true))
            )

    private fun isEggActiveFertile(egg: Egg): Boolean =
        !isEggHatched(egg) && !isEggDeadInShell(egg) && !isEggBrokenOrFailed(egg) && !isEggInfertile(egg) && (
            egg.status.equals("Fertile", ignoreCase = true) || egg.candlingResult.equals("Fertile", ignoreCase = true)
            )

    private fun isEggActiveIncubating(egg: Egg): Boolean =
        !isEggHatched(egg) && !isEggDeadInShell(egg) && !isEggBrokenOrFailed(egg) && !isEggInfertile(egg) && !isEggActiveFertile(egg)

    fun fertilityRatePct(eggs: List<Egg>): Double {
        if (eggs.isEmpty()) return 0.0
        val fertile = eggs.count {
            isEggActiveFertile(it) || isEggHatched(it) || isEggDeadInShell(it) ||
                it.status.equals("Fertile", ignoreCase = true) || it.candlingResult.equals("Fertile", ignoreCase = true)
        }
        return (fertile * 100.0) / eggs.size
    }

    fun hatchabilityRatePct(eggs: List<Egg>): Double {
        if (eggs.isEmpty()) return 0.0
        val hatched = eggs.count(::isEggHatched)
        return (hatched * 100.0) / eggs.size
    }

    fun chickSurvivalRatePct(chicks: List<Chick>): Double {
        if (chicks.isEmpty()) return 0.0
        val deceased = chicks.count { it.status == "Deceased" }
        return ((chicks.size - deceased) * 100.0) / chicks.size
    }

    fun incubatorHatchRatePct(incubatorId: String, eggs: List<Egg>): Double {
        val incEggs = eggs.filter { it.incubatorId == incubatorId }
        return hatchabilityRatePct(incEggs)
    }

    fun isBirdJuvenile(bird: Bird): Boolean {
        if (bird.breedingStatus.contains("Juvenile", ignoreCase = true)) return true
        val birthDays = daysBetween(bird.birthDate, todayIso())
        return when {
            birthDays != null -> birthDays in 0L..180L
            bird.estimatedAgeMonths > 0 -> bird.estimatedAgeMonths < 6L
            else -> false
        }
    }

    fun feedForecast(item: InventoryItem): FeedForecast {
        val today = todayIso()
        val entries = item.consumptionLogs.mapNotNull { log ->
            val date = log["date"].orEmpty()
            val qty = log["quantity"]?.toDoubleOrNull() ?: return@mapNotNull null
            date to qty
        }
        if (entries.isEmpty()) return FeedForecast(0.0, 0.0, 0.0, null)
        val last30 = entries.filter { (d, _) ->
            val diff = daysBetween(d, today) ?: 999L
            diff in 0L..30L
        }
        val windowSum = if (last30.isNotEmpty()) last30.sumOf { it.second } else entries.sumOf { it.second }
        val windowDays = if (last30.isNotEmpty()) {
            val minDate = last30.minOf { it.first }
            ((daysBetween(minDate, today) ?: 0L) + 1L).coerceAtLeast(1L).toDouble()
        } else 30.0
        val daily = windowSum / windowDays
        val daysRem = if (daily > 0.001) (item.quantity / daily).roundToInt() else null
        return FeedForecast(
            dailyUsage = daily,
            weeklyUsage = daily * 7.0,
            monthlyUsage = daily * 30.0,
            estimatedDaysRemaining = daysRem
        )
    }

    fun resolveCageOccupancy(
        cage: Cage,
        birds: List<Bird>,
        pairs: List<BreedingPair>,
    ): CageOccupancy {
        val activeBirds = birds.filter {
            !it.archived && it.availabilityStatus !in listOf("Sold", "Deceased")
        }
        val activeById = activeBirds.associateBy { it.id }

        val assignedPairs = pairs.filter { pair ->
            pair.status !in listOf("Separated", "Retired") && (
                (pair.cageId.isNotBlank() && pair.cageId == cage.id) ||
                    (pair.cageId.isBlank() && cage.cageNumber.isNotBlank() &&
                        pair.cageLabel.equals(cage.cageNumber, ignoreCase = true))
                )
        }

        val pairMemberBirds = assignedPairs.flatMap { pair ->
            listOfNotNull(activeById[pair.maleBirdId], activeById[pair.femaleBirdId])
        }.distinctBy { it.id }
        val pairMemberIds = pairMemberBirds.map { it.id }.toSet()

        val directCageBirds = activeBirds.filter { bird ->
            (bird.cageId.isNotBlank() && bird.cageId == cage.id) ||
                (bird.cageId.isBlank() && cage.cageNumber.isNotBlank() &&
                    bird.cageLabel.equals(cage.cageNumber, ignoreCase = true))
        }
        val singleBirds = directCageBirds.filter { it.id !in pairMemberIds }
        val totalBirds = (pairMemberBirds + singleBirds).distinctBy { it.id }

        return CageOccupancy(
            assignedPairs = assignedPairs,
            singleBirds = singleBirds,
            totalBirds = totalBirds,
        )
    }

    fun computeDashboardMetrics(
        birds: List<Bird>,
        speciesList: List<Species>,
        pairs: List<BreedingPair>,
        clutches: List<Clutch>,
        eggs: List<Egg>,
        chicks: List<Chick>,
        cages: List<Cage>,
        inventory: List<InventoryItem>,
        healthRecords: List<HealthRecord>,
        sales: List<Sale>,
        income: List<LedgerEntry>,
        expenses: List<LedgerEntry>,
        tasks: List<AviaryTask>,
    ): DashboardMetrics {
        val today = todayIso()
        val monthPrefix = currentMonthPrefix()
        val activeBirds = birds.filter { !it.archived && it.availabilityStatus != "Deceased" && it.availabilityStatus != "Sold" }

        val activePairStatuses = setOf(
            "Newly Paired", "Bonding", "Breeding", "Nesting",
            "Egg Laying", "Incubating", "Hatching", "Feeding Chicks"
        )
        val activePairs = pairs.filter { it.status in activePairStatuses }

        val incubatingEggs = eggs.count(::isEggActiveIncubating)
        val activeFertileEggs = eggs.count(::isEggActiveFertile)
        val fertileEggs = eggs.count {
            isEggActiveFertile(it) || isEggHatched(it) || isEggDeadInShell(it) ||
                it.status.equals("Fertile", ignoreCase = true) || it.candlingResult.equals("Fertile", ignoreCase = true)
        }
        val infertileEggs = eggs.count(::isEggInfertile)
        val hatchedEggs = eggs.count(::isEggHatched)
        val deadInShellEggs = eggs.count(::isEggDeadInShell)
        val brokenEggs = eggs.count(::isEggBrokenOrFailed)
        val failedEggs = deadInShellEggs + brokenEggs

        val juvenileCount = activeBirds.count { isBirdJuvenile(it) }
        val adultCount = (activeBirds.size - juvenileCount).coerceAtLeast(0)
        val availableForSale = activeBirds.count { it.availabilityStatus == "Available" }
        val reservedBirds = activeBirds.count { it.availabilityStatus == "Reserved" }
        val quarantinedCount = activeBirds.count { it.healthStatus.equals("Quarantined", ignoreCase = true) }

        val overcrowdedCages = cages.mapNotNull { cage ->
            val occupancy = resolveCageOccupancy(cage, activeBirds, pairs)
            if (occupancy.totalCount > cage.capacity) cage to occupancy.totalCount else null
        }

        val attentionBirdIds = mutableSetOf<String>()
        val criticalSubjectIds = mutableSetOf<String>()
        val quarantinedSubjectIds = mutableSetOf<String>()
        val treatmentSubjectIds = mutableSetOf<String>()
        activeBirds.forEach { bird ->
            val hs = bird.healthStatus.trim()
            val avs = bird.availabilityStatus.trim()
            if (hs !in listOf("Healthy", "Recovered", "") || avs.equals("Quarantined", ignoreCase = true)) {
                attentionBirdIds.add(bird.id)
                when {
                    hs.equals("Critical", ignoreCase = true) -> criticalSubjectIds.add(bird.id)
                    hs.equals("Quarantined", ignoreCase = true) || avs.equals("Quarantined", ignoreCase = true) ->
                        quarantinedSubjectIds.add(bird.id)
                    else -> treatmentSubjectIds.add(bird.id)
                }
            }
        }
        healthRecords.filter {
            it.recoveryStatus in listOf("Under Observation", "In Treatment", "Critical") || it.quarantined
        }.forEach { hr ->
            val subj = hr.subjectId.ifBlank { hr.id }
            attentionBirdIds.add(subj)
            when {
                hr.recoveryStatus.equals("Critical", ignoreCase = true) -> criticalSubjectIds.add(subj)
                hr.quarantined -> quarantinedSubjectIds.add(subj)
                else -> treatmentSubjectIds.add(subj)
            }
        }

        val hatchedEggIds = chicks.mapNotNull { it.eggId.takeIf(String::isNotBlank) }.toSet()
        val upcomingHatches = eggs.filter { egg ->
            !isEggHatched(egg) &&
                egg.id !in hatchedEggIds &&
                egg.actualHatchDate.isBlank() &&
                !isEggInfertile(egg) &&
                !isEggDeadInShell(egg) &&
                !isEggBrokenOrFailed(egg) &&
                (daysBetween(today, egg.expectedHatchDate) ?: -1L) in 0L..7L
        }

        val upcomingClutches = pairs.filter { pair ->
            pair.status in setOf("Newly Paired", "Nesting")
        }

        val lowStockItems = inventory.filter { it.isLowStock }

        val monthlyIncome = income.filter { it.date.startsWith(monthPrefix) }.sumOf { it.amount }
        val monthlyExpenses = expenses.filter { it.date.startsWith(monthPrefix) }.sumOf { it.amount }
        val totalRevenue = income.sumOf { it.amount }
        val totalExpenses = expenses.sumOf { it.amount }

        val totalCostOfSales = sales.sumOf { it.purchaseCost }
        val grossProfit = sales.sumOf { it.sellingPrice - it.purchaseCost }
        val netProfit = totalRevenue - totalExpenses

        val fertPct = fertilityRatePct(eggs)
        val hatchPct = hatchabilityRatePct(eggs)
        val survPct = chickSurvivalRatePct(chicks)
        val breedingSuccessPct = if (eggs.isNotEmpty()) (hatchedEggs * 100.0) / eggs.size else 0.0

        val survivingChicksTotal = chicks.count { it.status != "Deceased" }
        val costPerEgg = if (eggs.isNotEmpty()) totalExpenses / eggs.size else 0.0
        val costPerSurvivingChick = if (survivingChicksTotal > 0) totalExpenses / survivingChicksTotal else 0.0
        val avgSellingPrice = if (sales.isNotEmpty()) sales.sumOf { it.sellingPrice } / sales.size else 0.0

        val speciesPop = activeBirds.groupBy { it.speciesName.ifBlank { "Unclassified" } }
            .mapValues { it.value.size }
        val maleCount = activeBirds.count { it.gender == "Male" }
        val femaleCount = activeBirds.count { it.gender == "Female" }
        val unknownGender = activeBirds.count { it.gender != "Male" && it.gender != "Female" }

        val speciesRevenue = sales.groupBy { it.speciesName.ifBlank { "Other" } }
            .mapValues { list -> list.value.sumOf { it.sellingPrice } }

        // Last 6 months series
        val cal = Calendar.getInstance()
        val monthKeys = (5 downTo 0).map { offset ->
            val c = (cal.clone() as Calendar).apply { add(Calendar.MONTH, -offset) }
            val key = SimpleDateFormat("yyyy-MM", Locale.US).format(c.time)
            val label = monthLabelFormat.format(c.time)
            key to label
        }
        val monthlySeries = monthKeys.map { (mk, label) ->
            MonthlySeriesPoint(
                monthKey = mk,
                label = label,
                income = income.filter { it.date.startsWith(mk) }.sumOf { it.amount },
                expenses = expenses.filter { it.date.startsWith(mk) }.sumOf { it.amount },
                salesCount = sales.count { it.saleDate.startsWith(mk) },
                eggsLaid = eggs.count { it.layingDate.startsWith(mk) },
                eggsHatched = eggs.count { it.actualHatchDate.startsWith(mk) },
                chicksHatched = chicks.count { it.hatchDate.startsWith(mk) },
            )
        }

        val pairRankings = pairs.map { pair ->
            val pClutches = clutches.count { it.pairId == pair.id }
            val pEggs = eggs.filter { it.pairId == pair.id }
            val pFertile = pEggs.count {
                isEggActiveFertile(it) || isEggHatched(it) || isEggDeadInShell(it) ||
                    it.status.equals("Fertile", ignoreCase = true) || it.candlingResult.equals("Fertile", ignoreCase = true)
            }
            val pHatched = pEggs.count(::isEggHatched)
            val pChicks = chicks.filter { it.pairId == pair.id }
            val pSurviving = pChicks.count { it.status != "Deceased" }
            val pSold = pChicks.count { it.status == "Sold" } + pair.chicksSoldCount.toInt()
            val pRevenue = sales.filter { s -> pChicks.any { it.id == s.subjectId } || s.subjectId == pair.id }
                .sumOf { it.sellingPrice }
            val pExpenses = expenses.filter { it.pairId == pair.id }.sumOf { it.amount }
            val fPct = if (pEggs.isNotEmpty()) (pFertile * 100.0) / pEggs.size else 0.0
            val hPct = if (pEggs.isNotEmpty()) (pHatched * 100.0) / pEggs.size else 0.0
            val sPct = if (pChicks.isNotEmpty()) (pSurviving * 100.0) / pChicks.size else 0.0
            val score = (pSurviving * 25.0) + (hPct * 0.4) + (fPct * 0.3) + (sPct * 0.3)
            PairPerformanceStat(
                pair = pair,
                clutches = maxOf(pClutches, pair.clutchesCount.toInt()),
                totalEggs = pEggs.size,
                fertileEggs = pFertile,
                hatchedEggs = pHatched,
                survivingChicks = pSurviving,
                soldChicks = pSold,
                revenue = pRevenue,
                expenses = pExpenses,
                fertilityPct = fPct,
                hatchPct = hPct,
                survivalPct = sPct,
                productivityScore = score
            )
        }.sortedByDescending { it.productivityScore }

        val speciesFinancials = speciesList.map { sp ->
            val spBirds = activeBirds.count { it.speciesId == sp.id }
            val spPairs = pairs.count { it.speciesId == sp.id }
            val spEggs = eggs.filter { it.speciesId == sp.id }
            val spHatched = spEggs.count { it.status == "Hatched" }
            val spChicks = chicks.count { it.speciesId == sp.id }
            val spRev = sales.filter { it.speciesId == sp.id }.sumOf { it.sellingPrice } +
                income.filter { it.speciesId == sp.id && it.saleId.isBlank() }.sumOf { it.amount }
            val spExp = expenses.filter { it.speciesId == sp.id }.sumOf { it.amount }
            SpeciesFinancialStat(
                speciesId = sp.id,
                speciesName = sp.name,
                birdCount = spBirds,
                pairCount = spPairs,
                eggCount = spEggs.size,
                hatchedCount = spHatched,
                chickCount = spChicks,
                revenue = spRev,
                expenses = spExp,
                netProfit = spRev - spExp
            )
        }.sortedByDescending { it.birdCount + it.eggCount }

        val mortalityMap = mutableMapOf<String, Int>()
        chicks.filter { it.status == "Deceased" }.forEach { c ->
            val reason = c.mortalityReason.ifBlank { "Unspecified chick loss" }
            mortalityMap[reason] = (mortalityMap[reason] ?: 0) + 1
        }
        birds.filter { it.availabilityStatus == "Deceased" }.forEach { b ->
            val reason = b.healthStatus.takeIf { it.isNotBlank() && it != "Healthy" } ?: "Adult mortality"
            mortalityMap[reason] = (mortalityMap[reason] ?: 0) + 1
        }

        // Auto-generated milestones across breeding, health, feed, cages, pairs, and sales
        val milestones = buildList {
            upcomingHatches.forEach { egg ->
                add(
                    AutoMilestone(
                        id = "hatch_${egg.id}",
                        title = "Expected Hatch: Egg ${egg.eggNumber}",
                        category = "Hatching",
                        dueDate = egg.expectedHatchDate,
                        priority = "High",
                        subtitle = "Check nest/incubator humidity"
                    )
                )
            }
            val eggById = eggs.associateBy { it.id }
            eggs.filter { egg ->
                val statusLower = egg.status.trim().lowercase()
                val isIncubatingStatus = statusLower in setOf(
                    "incubation", "incubating", "newly laid", "uncertain", "under observation"
                )
                val isPendingCandling = egg.candlingResult.isBlank() ||
                    egg.candlingResult.equals("Pending", ignoreCase = true) ||
                    egg.candlingResult.equals("Not Checked", ignoreCase = true)
                val alreadyHatched = isEggHatched(egg) ||
                    egg.id in hatchedEggIds ||
                    egg.actualHatchDate.isNotBlank() ||
                    egg.chickId.isNotBlank()
                isIncubatingStatus &&
                    isPendingCandling &&
                    egg.candlingDate.isBlank() &&
                    !alreadyHatched &&
                    (daysBetween(egg.layingDate, today) ?: 0L) >= 5L
            }.forEach { egg ->
                add(
                    AutoMilestone(
                        id = "candle_${egg.id}",
                        title = "Candling Due: Egg ${egg.eggNumber}",
                        category = "Candling",
                        dueDate = addDaysIso(egg.layingDate, 6),
                        priority = "Medium",
                        subtitle = "Verify fertility & embryo development"
                    )
                )
            }
            chicks.filter {
                it.status !in listOf("Deceased", "Sold", "Adult", "Weaned", "Juvenile", "Promoted to Bird")
            }.forEach { chick ->
                val schedLower = chick.feedingSchedule.trim().lowercase()
                val srcEgg = eggById[chick.eggId]
                val explicitParent = schedLower.contains("parent") && !schedLower.contains("formula / parent")
                val explicitHandFed = chick.status.equals("Hand Feeding", ignoreCase = true) ||
                    schedLower.contains("hand") ||
                    schedLower.contains("syringe") ||
                    (schedLower.contains("formula") && !schedLower.contains("parent")) ||
                    (schedLower == "every 3 hours formula / parent fed" &&
                        srcEgg?.incubationMode.equals("Incubator", ignoreCase = true))
                val isParentRaised = explicitParent || !explicitHandFed
                if (isParentRaised) {
                    if (chick.ringNumber.isBlank()) {
                        add(
                            AutoMilestone(
                                id = "ring_${chick.id}",
                                title = "Add ring to chick ${chick.chickCode}",
                                category = "Ringing",
                                dueDate = today,
                                priority = "Medium",
                                subtitle = "Parent-raised · Fit closed leg ring (${chick.speciesName.ifBlank { "check size" }})"
                            )
                        )
                    }
                } else {
                    add(
                        AutoMilestone(
                            id = "weigh_${chick.id}",
                            title = "Weigh & Feed Chick ${chick.chickCode}",
                            category = "Chick Care",
                            dueDate = today,
                            priority = "Medium",
                            subtitle = chick.feedingSchedule.ifBlank { "Record daily growth weight" }
                        )
                    )
                    if (chick.ringNumber.isBlank()) {
                        add(
                            AutoMilestone(
                                id = "ring_${chick.id}",
                                title = "Add ring to chick ${chick.chickCode}",
                                category = "Ringing",
                                dueDate = today,
                                priority = "Low",
                                subtitle = "Fit closed leg ring (${chick.speciesName.ifBlank { "check size" }})"
                            )
                        )
                    }
                }
            }
            healthRecords.filter { it.followUpDate.isNotBlank() && it.recoveryStatus != "Recovered" }.forEach { hr ->
                add(
                    AutoMilestone(
                        id = "health_${hr.id}",
                        title = "Health Follow-up: ${hr.subjectLabel.ifBlank { hr.subjectId }}",
                        category = "Health",
                        dueDate = hr.followUpDate,
                        priority = if (hr.quarantined) "Urgent" else "High",
                        subtitle = hr.medication.ifBlank { hr.diagnosis }
                    )
                )
            }
            lowStockItems.forEach { item ->
                add(
                    AutoMilestone(
                        id = "stock_${item.id}",
                        title = "Restock ${item.productName}",
                        category = "Feed Stock",
                        dueDate = today,
                        priority = "High",
                        subtitle = "Only ${item.quantity} ${item.unit} left (min ${item.minStockLevel})"
                    )
                )
            }
            pairs.filter { it.restUntilDate.isNotBlank() && (daysBetween(today, it.restUntilDate) ?: -1L) in 0L..7L }.forEach { pair ->
                add(
                    AutoMilestone(
                        id = "rest_${pair.id}",
                        title = "Pair ${pair.pairCode} Rest Period Ending",
                        category = "Breeding",
                        dueDate = pair.restUntilDate,
                        priority = "Low",
                        subtitle = "Review readiness before next clutch"
                    )
                )
            }
            sales.filter { it.balanceDue > 0.01 }.forEach { sale ->
                add(
                    AutoMilestone(
                        id = "pay_${sale.id}",
                        title = "Balance Follow-up: ${sale.customerName}",
                        category = "Sales",
                        dueDate = addDaysIso(sale.saleDate, 7),
                        priority = "Medium",
                        subtitle = "Invoice ${sale.invoiceNumber} pending"
                    )
                )
            }
        }.sortedBy { it.dueDate }

        val todaysManualTasks = tasks.count { !it.completed && it.dueDate == today }
        val todaysAutoTasks = milestones.count { it.dueDate == today }
        val weeklyEggs = eggs.count { (daysBetween(it.layingDate, today) ?: 999L) in 0L..7L }
        val weeklyChicks = chicks.count { (daysBetween(it.hatchDate, today) ?: 999L) in 0L..7L }
        val weeklyPairs = pairs.count { (daysBetween(it.pairingDate, today) ?: 999L) in 0L..7L }
        val weeklyActivity = weeklyEggs + weeklyChicks + weeklyPairs

        val unhealthyRatioPenalty = if (activeBirds.isNotEmpty()) {
            ((attentionBirdIds.size.toFloat() / activeBirds.size.toFloat()) * 45f).roundToInt()
        } else 0
        val pureQuarantineCount = (quarantinedSubjectIds - criticalSubjectIds).size
        val pureTreatmentCount = (treatmentSubjectIds - criticalSubjectIds - quarantinedSubjectIds).size
        val severityPenalty = (criticalSubjectIds.size * 12 + pureQuarantineCount * 8 + pureTreatmentCount * 4)
            .coerceAtMost(35)
        val overcrowdedPenalty = (overcrowdedCages.size * 5).coerceAtMost(15)
        val totalFlockAndChicks = activeBirds.size + chicks.size
        val mortalityCount = chicks.count { it.status == "Deceased" } + birds.count { it.availabilityStatus == "Deceased" }
        val mortalityPenalty = if (totalFlockAndChicks > 0) {
            ((mortalityCount.toFloat() / totalFlockAndChicks.toFloat()) * 20f).roundToInt().coerceAtMost(15)
        } else 0
        val aviaryHealthScore = (100 - unhealthyRatioPenalty - severityPenalty - overcrowdedPenalty - mortalityPenalty)
            .coerceIn(0, 100)
        val aviaryHealthStatus = when {
            aviaryHealthScore >= 90 -> "Optimal"
            aviaryHealthScore >= 75 -> "Good"
            aviaryHealthScore >= 55 -> "Attention Needed"
            else -> "Critical Care"
        }

        return DashboardMetrics(
            totalBirds = activeBirds.size,
            totalPairs = pairs.size,
            activePairs = activePairs.size,
            totalEggs = eggs.size,
            incubatingEggs = incubatingEggs,
            activeFertileEggs = activeFertileEggs,
            fertileEggs = fertileEggs,
            infertileEggs = infertileEggs,
            hatchedEggs = hatchedEggs,
            deadInShellEggs = deadInShellEggs,
            brokenEggs = brokenEggs,
            failedEggs = failedEggs,
            totalChicks = chicks.size,
            juvenileBirds = juvenileCount,
            adultBirds = adultCount,
            availableForSale = availableForSale,
            reservedBirds = reservedBirds,
            birdsRequiringAttention = attentionBirdIds.size,
            todaysTasksCount = todaysManualTasks + todaysAutoTasks,
            upcomingHatchesCount = upcomingHatches.size,
            upcomingClutchesCount = upcomingClutches.size,
            monthlyIncome = monthlyIncome,
            monthlyExpenses = monthlyExpenses,
            totalRevenue = totalRevenue,
            totalExpenses = totalExpenses,
            grossProfit = grossProfit,
            netProfit = netProfit,
            breedingSuccessRatePct = breedingSuccessPct,
            fertilityRatePct = fertPct,
            hatchabilityRatePct = hatchPct,
            chickSurvivalRatePct = survPct,
            costPerEgg = costPerEgg,
            costPerSurvivingChick = costPerSurvivingChick,
            avgSellingPrice = avgSellingPrice,
            speciesPopulation = speciesPop,
            maleCount = maleCount,
            femaleCount = femaleCount,
            unknownGenderCount = unknownGender,
            speciesRevenue = speciesRevenue,
            monthlySeries = monthlySeries,
            pairRankings = pairRankings,
            speciesFinancials = speciesFinancials,
            overcrowdedCages = overcrowdedCages,
            lowStockItems = lowStockItems,
            quarantinedCount = quarantinedCount,
            mortalityCauses = mortalityMap,
            autoMilestones = milestones,
            weeklyActivityCount = weeklyActivity,
            aviaryHealthScore = aviaryHealthScore,
            aviaryHealthStatus = aviaryHealthStatus,
        )
    }
}
