package com.example

import com.example.data.model.Bird
import com.example.data.model.BreedingPair
import com.example.data.model.Chick
import com.example.data.model.Egg
import com.example.data.model.InventoryItem
import com.example.data.model.LedgerEntry
import com.example.data.model.Sale
import com.example.data.repository.BreedingRepository
import com.example.data.repository.PredefinedSpeciesSeeder
import com.example.domain.BreedingAnalytics
import com.example.domain.PedigreeAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BreedingLogicTest {

    @Test
    fun `predefined species seeder creates core Indian pet birds and Jumbo Finch without animals`() {
        val list = PredefinedSpeciesSeeder.buildDefaultSpecies("av1", "u1", listOf("u1"))
        assertTrue(list.size >= 25)
        val names = list.map { it.second.name }
        assertTrue(names.containsAll(listOf(
            "Zebra Finch", "Society Finch", "Gouldian Finch", "Java Sparrow",
            "Budgerigar", "Cockatiel", "Lovebirds", "African Grey",
            "Canary", "Diamond Dove", "Chinese Painted Quail", "Japanese Quail",
            "Sun Conure", "Green-Cheeked Conure"
        )))
        val zebra = list.first { it.second.name == "Zebra Finch" }.second
        assertTrue(zebra.varieties.contains("Jumbo Finch"))
        assertTrue(zebra.varieties.contains("Exhibition Jumbo"))
        assertTrue(list.none { it.second.animalClass == "Animal" })
    }

    @Test
    fun `expected hatch date and egg analytics calculate accurately`() {
        assertEquals("2026-03-19", BreedingAnalytics.calculateExpectedHatchDate("2026-03-01", 18L))
        val eggs = listOf(
            Egg(id = "e1", status = "Hatched", candlingResult = "Fertile"),
            Egg(id = "e2", status = "Fertile", candlingResult = "Fertile"),
            Egg(id = "e3", status = "Infertile", candlingResult = "Infertile"),
            Egg(id = "e4", status = "Failed to Hatch", candlingResult = "Fertile")
        )
        assertEquals(75.0, BreedingAnalytics.fertilityRatePct(eggs), 0.01)
        assertEquals(33.33, BreedingAnalytics.hatchabilityRatePct(eggs), 0.1)
    }

    @Test
    fun `pedigree analyzer detects parent-offspring and full-sibling inbreeding`() {
        val sire = Bird(id = "b1", birdCode = "B1", gender = "Male")
        val dam = Bird(id = "b2", birdCode = "B2", gender = "Female")
        val son = Bird(id = "b3", birdCode = "B3", gender = "Male", fatherId = "b1", motherId = "b2")
        val daughter = Bird(id = "b4", birdCode = "B4", gender = "Female", fatherId = "b1", motherId = "b2")
        val unrelated = Bird(id = "b5", birdCode = "B5", gender = "Female")
        val all = listOf(sire, dam, son, daughter, unrelated)

        val poWarn = PedigreeAnalyzer.checkPairingRisk(sire, daughter, all)
        assertNotNull(poWarn)
        assertTrue(poWarn!!.title.contains("Parent-Offspring"))

        val sibWarn = PedigreeAnalyzer.checkPairingRisk(son, daughter, all)
        assertNotNull(sibWarn)
        assertTrue(sibWarn!!.title.contains("Full-Sibling"))

        assertNull(PedigreeAnalyzer.checkPairingRisk(son, unrelated, all))
    }

    @Test
    fun `dashboard metrics and feed forecasting compute financials and days remaining`() {
        val item = InventoryItem(
            id = "i1",
            productName = "Finch Seed",
            quantity = 10.0,
            unitPrice = 4.0,
            consumptionLogs = listOf(
                mapOf("date" to BreedingAnalytics.todayIso(), "quantity" to "2.0")
            )
        )
        val forecast = BreedingAnalytics.feedForecast(item)
        assertEquals(2.0, forecast.dailyUsage, 0.01)
        assertEquals(5, forecast.estimatedDaysRemaining)

        val today = BreedingAnalytics.todayIso()
        val metrics = BreedingAnalytics.computeDashboardMetrics(
            birds = listOf(Bird(id = "b1", speciesId = "s1", speciesName = "Canary", gender = "Male", availabilityStatus = "Available")),
            speciesList = emptyList(),
            pairs = listOf(
                BreedingPair(id = "p1", pairCode = "P1", status = "Incubating", pairingDate = today),
                BreedingPair(id = "p2", pairCode = "P2", status = "Not Breeding"),
                BreedingPair(id = "p3", pairCode = "P3", status = "Not Paired")
            ),
            clutches = emptyList(),
            eggs = listOf(Egg(id = "e1", status = "Hatched", candlingResult = "Fertile", pairId = "p1", layingDate = today)),
            chicks = listOf(Chick(id = "c1", status = "Growing", pairId = "p1", hatchDate = today)),
            cages = emptyList(),
            inventory = listOf(item),
            healthRecords = emptyList(),
            sales = listOf(Sale(id = "sa1", sellingPrice = 120.0, amountPaid = 120.0, purchaseCost = 40.0)),
            income = listOf(LedgerEntry(id = "in1", amount = 120.0, date = today)),
            expenses = listOf(LedgerEntry(id = "ex1", amount = 50.0, date = today)),
            tasks = emptyList()
        )
        assertEquals(120.0, metrics.totalRevenue, 0.01)
        assertEquals(50.0, metrics.totalExpenses, 0.01)
        assertEquals(80.0, metrics.grossProfit, 0.01)
        assertEquals(70.0, metrics.netProfit, 0.01)
        assertEquals(50.0, metrics.costPerSurvivingChick, 0.01)
        assertEquals(1, metrics.activePairs)
        assertEquals(3, metrics.weeklyActivityCount)
    }

    @Test
    fun `auto breeding status switches to Breeding when egg added and Not Breeding when all eggs hatched`() {
        val firstEgg = Egg(id = "e1", pairId = "p1", status = "Newly Laid")
        assertEquals(
            "Breeding",
            BreedingRepository.resolveAutoBreedingStatus(
                pairEggs = listOf(firstEgg),
                isNewEggAdded = true,
                newEggStatus = "Newly Laid"
            )
        )

        val secondEgg = Egg(id = "e2", pairId = "p1", status = "Incubating")
        assertEquals(
            "Breeding",
            BreedingRepository.resolveAutoBreedingStatus(
                pairEggs = listOf(firstEgg.copy(status = "Hatched"), secondEgg),
                isNewEggAdded = false,
                newEggStatus = "Hatched"
            )
        )

        assertEquals(
            "Not Breeding",
            BreedingRepository.resolveAutoBreedingStatus(
                pairEggs = listOf(
                    firstEgg.copy(status = "Hatched"),
                    secondEgg.copy(status = "Hatched")
                ),
                isNewEggAdded = false,
                newEggStatus = "Hatched"
            )
        )
    }

    @Test
    fun `bird detail date formatting, exact age, and aviary code generation work cleanly`() {
        assertEquals("Dec 05, 2025", BreedingAnalytics.formatBirthDateDisplay("2025-12-05"))
        assertEquals("5 months, 14 days", BreedingAnalytics.formatExactAge("2025-12-05", 0L, "2026-05-19"))
        assertEquals("11m", BreedingAnalytics.formatShortAge("2026-01-02", 0L, "2026-12-02"))
        val code = BreedingAnalytics.generateAviaryCode()
        assertTrue(code.startsWith("AV-"))
        assertEquals(9, code.length)
    }

    @Test
    fun `avian genetics engine correctly calculates sex-linked autosexing and compound varieties`() {
        // Sex-linked test: Zebra Finch Fawn Father (ZZ) x Normal Mother (ZW)
        val father = com.example.domain.ParentGenetics(visualGenes = listOf("Fawn"), splitGenes = emptyList())
        val mother = com.example.domain.ParentGenetics(visualGenes = emptyList(), splitGenes = emptyList())

        val result = com.example.domain.AvianGeneticsEngine.calculate("Zebra Finch", father, mother)

        // 100% daughters are visual Fawn
        assertTrue(result.femaleOutcomes.isNotEmpty())
        assertEquals(100.0, result.femaleOutcomes.first().percentage, 0.1)
        assertTrue(result.femaleOutcomes.first().visualTraits.contains("Fawn"))

        // 100% sons are Normal split for Fawn
        assertTrue(result.maleOutcomes.isNotEmpty())
        assertEquals(100.0, result.maleOutcomes.first().percentage, 0.1)
        assertTrue(result.maleOutcomes.first().splitTraits.contains("Fawn"))

        // Autosexing note was generated
        assertTrue(result.autosexingNotes.isNotEmpty())
        assertTrue(result.autosexingNotes.first().contains("Autosexing"))

        // Compound name resolution
        val albinoTiel = com.example.domain.AvianGeneticsEngine.resolveCompoundName("Cockatiel", listOf("Whiteface", "Lutino"), "Female")
        assertTrue(albinoTiel.contains("Albino"))

        val albinoBudgie = com.example.domain.AvianGeneticsEngine.resolveCompoundName("Budgerigar", listOf("Blue", "Ino (Lutino / Albino)"), "Male")
        assertTrue(albinoBudgie.contains("Albino"))

        // Female bird carrier validation (hens cannot carry sex-linked genes)
        val hen = Bird(id = "h1", gender = "Female", speciesName = "Zebra Finch", mutation = "Normal", splitFor = "Fawn, Black Cheek")
        val henGenetics = com.example.domain.AvianGeneticsEngine.extractGenetics(hen, isMale = false)
        assertTrue(henGenetics.splitGenes.contains("Black Cheek"))
        assertTrue("Hens cannot be split for sex-linked Fawn", !henGenetics.splitGenes.contains("Fawn"))
    }
}
