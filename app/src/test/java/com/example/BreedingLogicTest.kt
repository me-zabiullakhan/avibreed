package com.example

import com.example.data.model.Bird
import com.example.data.model.BreedingPair
import com.example.data.model.Cage
import com.example.data.model.Chick
import com.example.data.model.Egg
import com.example.data.model.HealthRecord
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
        assertEquals(25.0, BreedingAnalytics.hatchabilityRatePct(eggs), 0.01)

        val fiveEggs = listOf(
            Egg(id = "f1", status = "Hatched", candlingResult = "Fertile"),
            Egg(id = "f2", status = "Hatched", candlingResult = "Fertile"),
            Egg(id = "f3", status = "Hatched", candlingResult = "Fertile"),
            Egg(id = "f4", status = "Infertile", candlingResult = "Infertile"),
            Egg(id = "f5", status = "Infertile", candlingResult = "Infertile"),
        )
        assertEquals(60.0, BreedingAnalytics.fertilityRatePct(fiveEggs), 0.01)
        assertEquals(60.0, BreedingAnalytics.hatchabilityRatePct(fiveEggs), 0.01)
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

    @Test
    fun `egg pipeline counts dead in shell, excludes hatched eggs from candling, and assigns ring tasks for parent-raised chicks`() {
        val today = BreedingAnalytics.todayIso()
        val sixDaysAgo = BreedingAnalytics.addDaysIso(today, -6)

        val hatchedPendingCandling = Egg(
            id = "e_hatched",
            eggNumber = "1",
            layingDate = sixDaysAgo,
            candlingResult = "Pending",
            status = "Hatched",
            actualHatchDate = today
        )
        val stillIncubating = Egg(
            id = "e_incub",
            eggNumber = "2",
            layingDate = sixDaysAgo,
            candlingResult = "Pending",
            status = "Incubation"
        )
        val deadInShell = Egg(
            id = "e_dis",
            eggNumber = "3",
            layingDate = sixDaysAgo,
            candlingResult = "Fertile",
            status = "Dead in shell"
        )
        val infertile = Egg(
            id = "e_inf",
            eggNumber = "4",
            layingDate = sixDaysAgo,
            candlingResult = "Infertile",
            status = "Infertile"
        )
        val activeFertile = Egg(
            id = "e_fert",
            eggNumber = "5",
            layingDate = sixDaysAgo,
            candlingResult = "Fertile",
            status = "Fertile"
        )

        val parentChickUnringed = Chick(
            id = "c_parent",
            chickCode = "CHK-P1",
            speciesName = "Zebra Finch",
            eggId = "e_hatched",
            hatchDate = today,
            status = "Newly Hatched",
            feedingSchedule = "Parent raised",
            ringNumber = ""
        )
        val handFedChick = Chick(
            id = "c_hand",
            chickCode = "CHK-H1",
            speciesName = "Cockatiel",
            hatchDate = today,
            status = "Hand Feeding",
            feedingSchedule = "Every 3 hours formula",
            ringNumber = "R-10"
        )

        val metrics = BreedingAnalytics.computeDashboardMetrics(
            birds = listOf(
                Bird(id = "b1", healthStatus = "Healthy"),
                Bird(id = "b2", healthStatus = "Healthy")
            ),
            speciesList = emptyList(),
            pairs = emptyList(),
            clutches = emptyList(),
            eggs = listOf(hatchedPendingCandling, stillIncubating, deadInShell, infertile, activeFertile),
            chicks = listOf(parentChickUnringed, handFedChick),
            cages = emptyList(),
            inventory = emptyList(),
            healthRecords = emptyList(),
            sales = emptyList(),
            income = emptyList(),
            expenses = emptyList(),
            tasks = emptyList()
        )

        assertEquals(1, metrics.incubatingEggs)
        assertEquals(1, metrics.activeFertileEggs)
        assertEquals(1, metrics.hatchedEggs)
        assertEquals(1, metrics.infertileEggs)
        assertEquals(1, metrics.deadInShellEggs)
        assertEquals(20.0, metrics.hatchabilityRatePct, 0.01)

        // Hatched egg must NOT create candling milestone; still-incubating egg MUST
        val candlingMilestones = metrics.autoMilestones.filter { it.category == "Candling" }
        assertEquals(1, candlingMilestones.size)
        assertTrue(candlingMilestones.first().id == "candle_e_incub")

        // Parent-raised chick gets "Add ring to chick" and NO "Weigh & Feed"; hand-fed chick gets "Weigh & Feed"
        val titles = metrics.autoMilestones.map { it.title }
        assertTrue(titles.any { it.contains("Add ring to chick CHK-P1") })
        assertTrue(titles.none { it.contains("Weigh & Feed Chick CHK-P1") })
        assertTrue(titles.any { it.contains("Weigh & Feed Chick CHK-H1") })

        // Healthy birds with unhatched eggs stay at 100 health score
        assertEquals(100, metrics.aviaryHealthScore)
        assertEquals("Optimal", metrics.aviaryHealthStatus)
    }

    @Test
    fun `aviary health score decreases appropriately with critical birds, quarantine, and overcrowded cages`() {
        val metrics = BreedingAnalytics.computeDashboardMetrics(
            birds = listOf(
                Bird(id = "b1", healthStatus = "Healthy", cageId = "c1"),
                Bird(id = "b2", healthStatus = "Critical", cageId = "c1"),
                Bird(id = "b3", healthStatus = "Quarantined", cageId = "c1"),
                Bird(id = "b4", healthStatus = "Healthy", cageId = "c1"),
            ),
            speciesList = emptyList(),
            pairs = emptyList(),
            clutches = emptyList(),
            eggs = emptyList(),
            chicks = emptyList(),
            cages = listOf(Cage(id = "c1", cageNumber = "C1", capacity = 2L)),
            inventory = emptyList(),
            healthRecords = listOf(HealthRecord(id = "hr1", subjectId = "b2", recoveryStatus = "Critical")),
            sales = emptyList(),
            income = emptyList(),
            expenses = emptyList(),
            tasks = emptyList()
        )
        assertTrue(metrics.aviaryHealthScore in 30..65)
        assertTrue(metrics.aviaryHealthStatus == "Attention Needed" || metrics.aviaryHealthStatus == "Critical Care")
    }

    @Test
    fun `wrights coi pedigree tree and smart mate finder compute accurate inbreeding and rankings`() {
        val ggSire = Bird(id = "gg1", birdCode = "GG1", name = "Founder Sire", gender = "Male", speciesName = "Zebra Finch")
        val ggDam = Bird(id = "gg2", birdCode = "GG2", name = "Founder Dam", gender = "Female", speciesName = "Zebra Finch")
        val grandpaA = Bird(id = "gpA", birdCode = "GPA", gender = "Male", speciesName = "Zebra Finch", fatherId = "gg1", motherId = "gg2")
        val grandmaA = Bird(id = "gmA", birdCode = "GMA", gender = "Female", speciesName = "Zebra Finch")
        val grandpaB = Bird(id = "gpB", birdCode = "GPB", gender = "Male", speciesName = "Zebra Finch", fatherId = "gg1", motherId = "gg2")
        val grandmaB = Bird(id = "gmB", birdCode = "GMB", gender = "Female", speciesName = "Zebra Finch")

        val father1 = Bird(id = "f1", birdCode = "F1", gender = "Male", speciesName = "Zebra Finch", fatherId = "gpA", motherId = "gmA")
        val mother1 = Bird(id = "m1", birdCode = "M1", gender = "Female", speciesName = "Zebra Finch")
        val son = Bird(id = "s1", birdCode = "S1", gender = "Male", speciesName = "Zebra Finch", fatherId = "f1", motherId = "m1", mutation = "Black Cheek", breedingStatus = "Ready")
        val fullSister = Bird(id = "sis1", birdCode = "SIS1", gender = "Female", speciesName = "Zebra Finch", fatherId = "f1", motherId = "m1", mutation = "Black Cheek", breedingStatus = "Ready")
        val halfSister = Bird(id = "hsis1", birdCode = "HSIS1", gender = "Female", speciesName = "Zebra Finch", fatherId = "f1", motherId = "otherM", mutation = "Normal", breedingStatus = "Ready")

        val cousinDamParent = Bird(id = "aunt1", birdCode = "AUNT1", gender = "Female", speciesName = "Zebra Finch", fatherId = "gpB", motherId = "gmB")
        val secondCousin = Bird(id = "sc1", birdCode = "SC1", gender = "Female", speciesName = "Zebra Finch", motherId = "aunt1", breedingStatus = "Ready")

        val outcrossHen = Bird(id = "out1", birdCode = "OUT1", gender = "Female", speciesName = "Zebra Finch", mutation = "Black Cheek", breedingStatus = "Ready")

        // Also test direct first cousins sharing gpA & gmA
        val uncle = Bird(id = "unc1", birdCode = "UNC1", gender = "Male", speciesName = "Zebra Finch", fatherId = "gpA", motherId = "gmA")
        val firstCousin = Bird(id = "fc1", birdCode = "FC1", gender = "Female", speciesName = "Zebra Finch", fatherId = "unc1", motherId = "m2", breedingStatus = "Ready")

        val allBirds = listOf(
            ggSire, ggDam, grandpaA, grandmaA, grandpaB, grandmaB,
            father1, mother1, son, fullSister, halfSister,
            cousinDamParent, secondCousin, outcrossHen, uncle, firstCousin
        )

        // Full siblings => COI = 25.0%
        val sibCoi = PedigreeAnalyzer.analyzeInbreeding(son, fullSister, allBirds)
        assertEquals(25.0, sibCoi.coiPercent, 0.2)
        assertEquals("Severe", sibCoi.riskTier)

        // Half siblings => COI = 12.5%
        val halfCoi = PedigreeAnalyzer.analyzeInbreeding(son, halfSister, allBirds)
        assertEquals(12.5, halfCoi.coiPercent, 0.2)
        assertEquals("High", halfCoi.riskTier)

        // Parent-offspring => COI = 25.0%
        val poCoi = PedigreeAnalyzer.analyzeInbreeding(father1, fullSister, allBirds)
        assertEquals(25.0, poCoi.coiPercent, 0.2)
        assertEquals("Severe", poCoi.riskTier)

        // First cousins => COI = 6.25%
        val cousinCoi = PedigreeAnalyzer.analyzeInbreeding(son, firstCousin, allBirds)
        assertEquals(6.25, cousinCoi.coiPercent, 0.2)
        assertEquals("Moderate", cousinCoi.riskTier)

        // Outcross => COI = 0.0%
        val outCoi = PedigreeAnalyzer.analyzeInbreeding(son, outcrossHen, allBirds)
        assertEquals(0.0, outCoi.coiPercent, 0.01)
        assertEquals("Outcross", outCoi.riskTier)

        // 4-Gen Pedigree Tree reaches ggSire (great-grandfather)
        val tree = PedigreeAnalyzer.buildPedigreeTree(son, allBirds, maxGenerations = 3)
        assertEquals("f1", tree.fatherNode?.bird?.id)
        assertEquals("gpA", tree.fatherNode?.fatherNode?.bird?.id)
        assertEquals("gg1", tree.fatherNode?.fatherNode?.fatherNode?.bird?.id)

        // Smart Mate ranking puts clean outcross with matching genetics above full sister
        val ranked = PedigreeAnalyzer.rankMatesForBird(
            focalBird = son,
            allBirds = allBirds,
            allPairs = emptyList(),
            targetTraitFilter = "Black Cheek"
        )
        assertTrue(ranked.isNotEmpty())
        assertEquals("out1", ranked.first().candidate.id)
        assertTrue(ranked.first().overallScore > ranked.last { it.candidate.id == "sis1" }.overallScore)
    }

    @Test
    fun `qr payload codec encodes and resolves bird, public code, cage, and raw fallback queries`() {
        val bird = Bird(
            id = "bird_101",
            birdCode = "ZF-09",
            ringNumber = "IN-26-44",
            speciesName = "Zebra Finch",
            publicCode = "AVM-7K9P"
        )
        val cage = Cage(
            id = "cage_12",
            cageNumber = "C-12",
            sectionName = "Main Room"
        )
        val birds = listOf(bird)
        val cages = listOf(cage)

        val birdQr = com.example.util.QrPayloadCodec.encodeBirdPayload(bird)
        val cageQr = com.example.util.QrPayloadCodec.encodeCagePayload(cage)

        val matchedBird = com.example.util.QrPayloadCodec.resolvePayload(birdQr, birds, cages)
        assertTrue(matchedBird is com.example.util.QrScanMatch.BirdMatch)
        assertEquals("bird_101", (matchedBird as com.example.util.QrScanMatch.BirdMatch).bird.id)

        val matchedPublic = com.example.util.QrPayloadCodec.resolvePayload("avm-7k9p", birds, cages)
        assertTrue(matchedPublic is com.example.util.QrScanMatch.BirdMatch)

        val matchedRing = com.example.util.QrPayloadCodec.resolvePayload("IN-26-44", birds, cages)
        assertTrue(matchedRing is com.example.util.QrScanMatch.BirdMatch)

        val matchedCage = com.example.util.QrPayloadCodec.resolvePayload(cageQr, birds, cages)
        assertTrue(matchedCage is com.example.util.QrScanMatch.CageMatch)
        assertEquals("cage_12", (matchedCage as com.example.util.QrScanMatch.CageMatch).cage.id)

        val matchedCageNum = com.example.util.QrPayloadCodec.resolvePayload("C-12", birds, cages)
        assertTrue(matchedCageNum is com.example.util.QrScanMatch.CageMatch)

        val unmatched = com.example.util.QrPayloadCodec.resolvePayload("UNKNOWN-999", birds, cages)
        assertTrue(unmatched is com.example.util.QrScanMatch.Unmatched)
    }

    @Test
    fun `cage occupancy resolves assigned breeding pairs and single birds without double counting`() {
        val cagePairOnly = Cage(id = "cg1", cageNumber = "C-1", capacity = 2L)
        val cageMixed = Cage(id = "cg2", cageNumber = "C-2", capacity = 4L)
        val cageSingleOnly = Cage(id = "cg3", cageNumber = "C-3", capacity = 2L)

        // Pair birds do NOT have bird.cageId set (pair.cageId only)
        val male1 = Bird(id = "m1", birdCode = "M1", gender = "Male", speciesName = "Zebra Finch")
        val female1 = Bird(id = "f1", birdCode = "F1", gender = "Female", speciesName = "Zebra Finch")
        val pair1 = BreedingPair(
            id = "p1",
            pairCode = "PAIR-1",
            maleBirdId = "m1",
            femaleBirdId = "f1",
            maleLabel = "M1",
            femaleLabel = "F1",
            status = "Breeding",
            cageId = "cg1",
            cageLabel = "C-1"
        )

        // Mixed cage: pair2 (with m2 also carrying cageId = cg2) + standalone single bird s1
        val male2 = Bird(id = "m2", birdCode = "M2", gender = "Male", speciesName = "Budgerigar", cageId = "cg2", cageLabel = "C-2")
        val female2 = Bird(id = "f2", birdCode = "F2", gender = "Female", speciesName = "Budgerigar")
        val single2 = Bird(id = "s1", birdCode = "S1", gender = "Female", speciesName = "Budgerigar", cageId = "cg2", cageLabel = "C-2")
        val pair2 = BreedingPair(
            id = "p2",
            pairCode = "PAIR-2",
            maleBirdId = "m2",
            femaleBirdId = "f2",
            maleLabel = "M2",
            femaleLabel = "F2",
            status = "Newly Paired",
            cageId = "cg2",
            cageLabel = "C-2"
        )

        // Single-only cage + separated pair that must NOT count
        val single3 = Bird(id = "s3", birdCode = "S3", gender = "Male", speciesName = "Cockatiel", cageId = "cg3", cageLabel = "C-3")
        val separatedPair = BreedingPair(
            id = "p3",
            pairCode = "PAIR-OLD",
            maleBirdId = "s3",
            femaleBirdId = "f1",
            status = "Separated",
            cageId = "cg3",
            cageLabel = "C-3"
        )

        val birds = listOf(male1, female1, male2, female2, single2, single3)
        val pairs = listOf(pair1, pair2, separatedPair)

        val occ1 = BreedingAnalytics.resolveCageOccupancy(cagePairOnly, birds, pairs)
        assertEquals(1, occ1.assignedPairs.size)
        assertTrue(occ1.singleBirds.isEmpty())
        assertEquals(2, occ1.totalCount)

        val occ2 = BreedingAnalytics.resolveCageOccupancy(cageMixed, birds, pairs)
        assertEquals(1, occ2.assignedPairs.size)
        assertEquals(1, occ2.singleBirds.size)
        assertEquals("s1", occ2.singleBirds.first().id)
        assertEquals(3, occ2.totalCount)

        val occ3 = BreedingAnalytics.resolveCageOccupancy(cageSingleOnly, birds, pairs)
        assertTrue(occ3.assignedPairs.isEmpty())
        assertEquals(1, occ3.singleBirds.size)
        assertEquals(1, occ3.totalCount)
    }

    @Test
    fun `qr payload codec resolves bird profile qr even when publicCode is blank`() {
        val bird = Bird(
            id = "b_qr_1",
            birdCode = "ZF-42",
            ringNumber = "R-42",
            speciesName = "Zebra Finch",
            publicCode = ""
        )
        val payload = com.example.util.QrPayloadCodec.encodeBirdPayload(bird)
        val resolved = com.example.util.QrPayloadCodec.resolvePayload(payload, listOf(bird), emptyList())
        assertTrue(resolved is com.example.util.QrScanMatch.BirdMatch)
        assertEquals("b_qr_1", (resolved as com.example.util.QrScanMatch.BirdMatch).bird.id)

        val resolvedSynthetic = com.example.util.QrPayloadCodec.resolvePayload("AVM-ZF-42", listOf(bird), emptyList())
        assertTrue(resolvedSynthetic is com.example.util.QrScanMatch.BirdMatch)
        assertEquals("b_qr_1", (resolvedSynthetic as com.example.util.QrScanMatch.BirdMatch).bird.id)
    }

    @Test
    fun `smart mate finder ranks candidate matching focal uploaded genetics above non-matching candidate`() {
        val focalMale = Bird(
            id = "m_focal",
            birdCode = "ZF-M1",
            gender = "Male",
            speciesName = "Zebra Finch",
            mutation = "Black Cheek",
            availabilityStatus = "Available"
        )
        val matchingHen = Bird(
            id = "f_match",
            birdCode = "ZF-F1",
            gender = "Female",
            speciesName = "Zebra Finch",
            mutation = "Black Cheek",
            availabilityStatus = "Available"
        )
        val differentHen = Bird(
            id = "f_diff",
            birdCode = "ZF-F2",
            gender = "Female",
            speciesName = "Zebra Finch",
            mutation = "Normal",
            availabilityStatus = "Available"
        )

        val ranked = PedigreeAnalyzer.rankMatesForBird(
            focalBird = focalMale,
            allBirds = listOf(focalMale, matchingHen, differentHen),
            allPairs = emptyList(),
            targetTraitFilter = ""
        )
        assertEquals(2, ranked.size)
        assertEquals("f_match", ranked.first().candidate.id)
        assertTrue(ranked.first().sameGeneticsMatchPct > ranked.last().sameGeneticsMatchPct)
        assertTrue(ranked.first().overallScore > ranked.last().overallScore)
    }

    @Test
    fun `dashboard metrics exposes activeEggs separately while counting totalEggs for rates`() {
        val eggs = listOf(
            Egg(id = "e1", status = "Incubating", candlingResult = "Pending"),
            Egg(id = "e2", status = "Fertile", candlingResult = "Fertile"),
            Egg(id = "e3", status = "Hatched", candlingResult = "Fertile"),
            Egg(id = "e4", status = "Infertile", candlingResult = "Infertile"),
            Egg(id = "e5", status = "Dead in shell", candlingResult = "Fertile"),
        )
        val metrics = BreedingAnalytics.computeDashboardMetrics(
            birds = emptyList(),
            speciesList = emptyList(),
            pairs = emptyList(),
            clutches = emptyList(),
            eggs = eggs,
            chicks = emptyList(),
            cages = emptyList(),
            inventory = emptyList(),
            healthRecords = emptyList(),
            sales = emptyList(),
            income = emptyList(),
            expenses = emptyList(),
            tasks = emptyList()
        )
        assertEquals(5, metrics.totalEggs)
        assertEquals(2, metrics.activeEggs)
        assertEquals(60.0, metrics.fertilityRatePct, 0.01)
        assertEquals(20.0, metrics.hatchabilityRatePct, 0.01)
    }

    @Test
    fun `smart daily alerts builder emits weather and milestone alerts without ai checklist`() {
        val today = BreedingAnalytics.todayIso()
        val sixDaysAgo = BreedingAnalytics.addDaysIso(today, -6)
        val workspace = com.example.viewmodel.AviaryWorkspaceData(
            activeAviary = com.example.data.model.Aviary(id = "av1", name = "Skyline Aviary"),
            eggs = listOf(Egg(id = "e1", layingDate = sixDaysAgo, status = "Incubating", candlingResult = "Pending")),
            metrics = BreedingAnalytics.computeDashboardMetrics(
                birds = listOf(Bird(id = "b1", healthStatus = "Healthy")),
                speciesList = emptyList(),
                pairs = emptyList(),
                clutches = emptyList(),
                eggs = listOf(Egg(id = "e1", layingDate = sixDaysAgo, status = "Incubating", candlingResult = "Pending")),
                chicks = emptyList(),
                cages = emptyList(),
                inventory = emptyList(),
                healthRecords = emptyList(),
                sales = emptyList(),
                income = emptyList(),
                expenses = emptyList(),
                tasks = emptyList()
            )
        )
        val weather = com.example.util.WeatherAirInfo(
            locationName = "Bengaluru",
            temperatureC = 36.0,
            feelsLikeC = 37.0,
            highC = 37.0,
            lowC = 24.0,
            conditionLabel = "Clear",
            weatherCode = 0,
            humidityPct = 30,
            nightLowC = 23.0,
            rainChancePct = 5,
            daylightText = "12h",
            aqiValue = 40,
            aqiLabel = "Good",
            advisory = "Hot afternoon",
            hourly = emptyList()
        )
        val alerts = com.example.util.EssentialAlertManager.buildSmartDailyAlerts(workspace, weather)
        assertTrue(alerts.isNotEmpty())
        assertTrue(alerts.all { it.category == "Smart Daily" })
        assertTrue(alerts.any { it.title.contains("Warm Weather Care") })
        assertTrue(alerts.any { it.title.contains("Check-In") })
    }
}
